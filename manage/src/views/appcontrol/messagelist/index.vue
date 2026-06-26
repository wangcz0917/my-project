<template>
    <Card>
        <Row slot="title" class="mainHeader">
            <Col span="5">
            <Row type="flex" justify="start" class="mainHeaderL">
                <Button type="primary" icon="plus" @click="addMessage">添加</Button>
            </Row>
            </Col>
            <Col span="19">
            <Row type="flex" justify="end" class="mainHeaderR">
                <Select
                  v-model.trim="pageData.mType"
                  transfer
                  style="width: 150px"
                  @on-change="getMessageList"
                  clearable
                  placeholder="请选择消息类型"
                >
                  <Option value="1">系统消息</Option>
                  <Option value="2">普通消息</Option>
                </Select>
                <Input placeholder="请输入标题查询" v-model="pageData.mTitle" @on-change="getMessageList" style="width: 200px" clearable />
            </Row>
            </Col>
        </Row>
        <Table ref="T1" :data="tableData" :columns="tableColumns" @on-selection-change="changeChose"
            @on-select-all="selectAll" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
                <Poptip confirm placement="top-start" title="是否删除所选消息？" @on-ok="ok" @on-cancel="cancel">
                    <Button type="error" :disabled="endSelectData.length == 0" icon="trash-a">删除</Button>
                </Poptip>
            </Row>
            </Col>
            <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->
            </Row>
            </Col>
            <Col span="7">
            <Row type="flex" justify="end" class="mainFooterR">
                <Page :total="dataTotal" :page-size="pageData.pageSize" :current="pageData.pageNo" @on-change="changePage">
                </Page>
            </Row>
            </Col>
        </Row>
        <Modal :mask-closable="false" width="750" v-model.trim="showCurrentTableData" title="查看接收终端">
            <Table :data="tableData2" :columns="tableColumns2" stripe></Table>
            <div style="overflow: hidden; margin-top: 10px">
                <div style="float: right">
                    <Page :total="receiverTotal" :page-size="receiverPageSize" :current="receiverPageNum"
                        @on-change="changeReceiverPage"></Page>
                </div>
            </div>
            <div slot="footer"></div>
        </Modal>
    </Card>
</template>
<script>
export default {
    data() {
        return {
            pageData: {
                pageNo: 1,
                pageSize: 12,
                mTitle:'',
                mType:null,
            },
            dataTotal: 0,
            endSelectData: [],
            tableColumns: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                {
                    title: "标题",
                    minWidth: 120,
                    key: "mTitle",
                },
                {
                    title: "文本内容",
                    minWidth: 180,
                    key: "mContent",
                },
                {
                    title: "类型",
                    width: 110,
                    key: "mType",
                    render: (h, params) => {
                        return h("span", params.row.mType == 1 ? '系统消息' : "普通消息")
                    }
                },
                {
                    title: "时间",
                    width: 200,
                    key: "fillTime",
                },
                {
                    title: "操作",
                    width: 130,
                    key: "action",
                    align: "center",
                    fixed: window.isFixedOperate? 'right': false,
                    render: (h, params) => {
                        return h("div", [
                            h("Button", {
                                props: {
                                    type: "info",
                                    icon: "person",
                                    size: "small",
                                },
                                style: {
                                    margin: "0 2px",
                                },
                                on: {
                                    click: () => {
                                        this.showID = params.row.pkid;
                                        this.receiverPageNum = 1
                                        this.dataList2();
                                    },
                                },
                            }, '接收终端'),
                        ])
                    },
                }
            ],
            tableData: [],
            receiverPageSize: 12,
            receiverPageNum: 1,
            receiverSize: 0,
            receiverTotal: 0,
            showID: "",
            showCurrentTableData: false, //隐藏接收人员弹框
            tableColumns2: [
                {
                    title:"终端地址",
                    key:"receiverMac",
                    width: 180,
                },
                {
                    title: "人员名称",
                    key: "receiverUserName",
                    render:(h, params) =>{
                        return h("span",params.row.receiverUserName==""?"--":params.row.receiverUserName)
                    }
                },
                {
                    title: "终端别名",
                    key: "receiverTempName",
                    render:(h, params) =>{
                        return h("span",params.row.receiverTempName==""?"--":params.row.receiverTempName)
                    }
                },
              
                {
                    title: "是否已读",
                    key: "isRead",
                    width: 110,
                    sortable: false,
                    render: (h, params) => {
                        const row = params.row;
                        const color = row.isRead ? "#82af6f" : "#abbac3";
                        const text = row.isRead? "已读" : "未读";
                        return h(
                            "Tag",
                            {
                                props: {
                                    type: "border",
                                    color: color,
                                },
                                style: {
                                    cursor: "default",
                                },
                            },
                            text
                        );
                    },
                },
                {
                    title: "操作时间",
                    key: "fillTime",
                    sortable: false,
                },
            ],
            tableData2: [],
        }
    },
    mounted() {
        this.getMessageList()
    },
    methods: {
        getMessageList() {
            this.$app.post("mqtt/imqttMessageList", this.pageData).then(res => {
                if (res.data.code == 0) {
                    this.tableData = res.data.data.records
                    this.dataTotal = res.data.data.total;
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        // 消息阅读列表
        dataList2() {
            this.modal_loading = true;
            this.$app
                .post("/mqtt/imqttMessageReadList", {
                mqttMessageID: this.showID,
                 pageNo: this.receiverPageNum,
                 pageSize: this.receiverPageSize
                })
                .then((res) => {
                if (res.data.code == 0) {
                    this.tableData2 = res.data.data.records;
                    this.receiverSize = res.data.data.pageSize;
                    this.receiverTotal = res.data.data.total;
                }
                });
            this.showCurrentTableData = true;
            this.modal_loading = false;
        },
        //添加
        addMessage() {
            this.$router.push({
                name: "add_message",
            });
        },
        //翻页
        changePage(page) {
            this.pageData.pageNo = page;
            this.getMessageList();
        },
        //接收人员翻页
        changeReceiverPage(page) {
        this.receiverPageNum = page;
        this.dataList2();
        },
        changeChose(data) {
            //选项发生变化的时候使用
            this.endSelectData = data;
        },
        selectAll(selection) {
            //全选
            this.selectall = true;
            this.SelectedDatas = selection;
        },
        //删除取消
        cancel() {
            this.endSelectData = [];
            this.$refs.T1.selectAll(false);
        },
        //选择删除
        ok() {
            if (this.endSelectData == null || this.endSelectData.length == 0) {
                this.$Message.warning("请选择需要删除项！");
                return;
            }

            let delIds = "";
            for (let i = 0; i < this.endSelectData.length; i++) {
                delIds += this.endSelectData[i].pkid + ",";
            }
            if (delIds.length > 0) {
                delIds = delIds.substring(0, delIds.length - 1);
                this.$app
                    .post("/mqtt/deleteIMqttMessages", {
                        deletes: delIds,
                    })
                    .then((res) => {
                        if (res.data.code == 0) {
                            this.$Message.success("删除成功");
                            this.changePage(1);
                        } else {
                            this.$Message.error("删除失败");
                        }
                    });
            }
        },
    }
}
</script>