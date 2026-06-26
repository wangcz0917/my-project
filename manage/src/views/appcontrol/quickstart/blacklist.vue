<template>
    <div>
        
    <Card>
        <Row slot="title" class="mainHeader">
            <Col span="24">
            <Row type="flex" justify="end" class="mainHeaderR">
                
                <Input placeholder="请输入名称查询" v-model="pageData.aName" @on-change="getAppList" style="width: 200px"
                    clearable />
            </Row>
            </Col>
        </Row>
        <Table ref="T1" :data="tableData" :columns="tableColumns" @on-selection-change="changeChose"
            @on-select-all="selectAll" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
                <Button type="error" :disabled="endSelectData.length == 0" icon="trash-a" @click="removeBlack">移除黑名单</Button>
            </Row>
            </Col>
            <Col span="8">
            <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->
            </Row>
            </Col>
            <Col span="9">
            <Row type="flex" justify="end" class="mainFooterR">
                <Page :total="dataTotal" :page-size="pageData.pageSize" :current="pageData.pageNo" @on-change="changePage">
                </Page>
            </Row>
            </Col>
        </Row>
    </Card>
        <!-- 移除黑名单 -->
        <Modal v-model="visibleModal"  title="移除黑名单" @on-ok="ok" @on-cancel="cancel" >
                <div>
                    <div style="font-size:16px" class="textStyle">
            <p style="margin-bottom:10px"> <Icon type="information-circled" color="#ff9900" size="40"></Icon> </p>
            确认将黑名单（禁用应用）统一改成普通应用?</div>
                </div>
            </Modal>
    </div>
</template>
<script>
export default {
    data() {
        return {
            pageData: {
                pageNo: 1,
                pageSize: 12,
                aName: "",
                aType: 4
            },
            aType:1,
            visibleModal:false,
            dataTotal: 0,
            typeList: [
                {
                    value: 0,
                    label: '预设应用'
                },
                {
                    value: 1,
                    label: '普通应用'
                },
                {
                    value: 2,
                    label: '必装应用'
                },
                {
                    value: 3,
                    label: '选装应用'
                },
                {
                    value: 4,
                    label: '禁用应用'
                },
            ],
            tableColumns: [
                {
                    type: "selection",
                    width: 50,
                    align: "center",
                },
                // {
                //     title: "应用编号",
                //     key: "pkid",
                //     width: 120,
                // },
                {
                    title: "图标",
                    width: 130,
                    key: "iconPath",
                    align: "center",
                    render: (h, params) => {
                        const row = params.row;
                        let iconPath = row.iconPath;
                        return h("img", {
                            attrs: {
                                src: ajaxUrl + iconPath,
                            },
                            on: {
                                error: e => {
                                    e.target.src = require("../../../images/errorImg1.png");
                                }
                            },
                            style: {
                                width: "auto",
                                height: "42px",
                                marginTop: "6px",
                            },
                        });
                    }
                },
                
                {
                    title: "应用名称",
                    key: "aName",
                },
                {
                    title: "应用包名",
                    minWidth: 150,
                    key: "packageName",
                },

                {
                    title: "详情描述",
                    minWidth: 200,
                    key: "xq",
                },
                // {
                //     title: "应用类型",
                //     key: "aType",
                //     render: (h, params) => {
                //         return h("span", "禁用应用")
                //     }
                // },
                
                // {
                //     title: "操作",
                //     width: 100,
                //     key: "action",
                //     align: "center",
                //     render: (h, params) => {
                //         return h("div", [
                //             h("Button", {
                //                 props: {
                //                     type: "success",
                //                     icon: "edit",
                //                     size: "small",
                //                 },
                //                 style: {
                //                     margin: "0 2px",
                //                 },
                //                 on: {
                //                     click: () => {
                //                         let query = { id: params.row.pkid };
                //                         this.$router.push({
                //                             name: "add_app",
                //                             query: query,
                //                         });
                //                     },
                //                 },
                //             }, '修改'),
                //         ])
                //     },
                // }
            ],
            tableData: [],
            endSelectData: [],
        }
    },
    mounted() {
        this.getAppList()
    },
    methods: {
        getAppList() {
            this.$app.post("mqtt/imqttAppList", this.pageData).then(res => {
                if (res.data.code == 0) {
                    let list =  res.data.data.records
                    this.tableData = list
                    this.dataTotal = list.total;
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        removeBlack(){
            this.visibleModal = true
        },
        //翻页
        changePage(page) {
            this.pageData.pageNo = page;
            this.getAppList();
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
        //选择批量修改类型
        ok() {
            if (this.endSelectData == null || this.endSelectData.length == 0) {
                this.$Message.warning("请选择需要修改的项！");
                return;
            }

            let ids = "";
            for (let i = 0; i < this.endSelectData.length; i++) {
                ids += this.endSelectData[i].pkid + ",";
            }
            if (ids.length > 0) {
                ids = ids.substring(0, ids.length - 1);
                this.$app
                    .post("/mqtt/changeTypeByIds", {
                        ids: ids,
                        aType:this.aType
                    })
                    .then((res) => {
                        if (res.data.code == 0) {
                            this.$Message.success("操作成功");
                            this.visibleModal = false
                            this.getAppList();
                        } else {
                            this.$Message.error("操作失败");
                        }
                    });
            }
        },
    }
}
</script>