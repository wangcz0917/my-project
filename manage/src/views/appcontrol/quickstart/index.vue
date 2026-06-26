<template>
    <Card>
        <Row slot="title" class="mainHeader">
            <Col span="12">
            <Row type="flex" justify="start" class="mainHeaderL">
                <Button type="primary" icon="plus" @click="addApp">添加</Button>
            </Row>
            </Col>
            <Col span="12">
            <Row type="flex" justify="end" class="mainHeaderR">
                <Select v-model.trim="pageData.aType" style="width: 180px" @on-change="searchAppList" clearable
                    placeholder="请选择类型">
                    <Option v-for="item in typeList" :value="item.value" :key="item.value">{{ item.label }}</Option>
                </Select>
                <Input placeholder="请输入名称查询" v-model="pageData.aName" @on-change="searchAppList" style="width: 200px"
                    clearable />
            </Row>
            </Col>
        </Row>
        <Table ref="T1" :data="tableData" :columns="tableColumns" @on-selection-change="changeChose"
            @on-select-all="selectAll" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="5">
            <Row type="flex" justify="start" class="mainFooterL">
                <Poptip confirm placement="top-start" title="是否删除所选应用？" @on-ok="ok" @on-cancel="cancel">
                    <Button type="error" :disabled="endSelectData.length == 0" icon="trash-a">删除</Button>
                </Poptip>
                <Button type="success" :disabled="endSelectData.length == 0" icon="compose" @click="updateType">修改类型</Button>
            </Row>
            </Col>
            <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->
                预设应用：系统录入的基础应用数据; 普通应用：不参与功能，默认的应用类型;
                必装应用：终端可立控必要的应用，会自动安装; 选装应用：终端可以手动安装的应用;
                禁用应用：禁止终端使用的应用，终端会自动卸载
            </Row>
            </Col>
            <Col span="9">
            <Row type="flex" justify="end" class="mainFooterR">
                <Page :total="dataTotal" :page-size="pageData.pageSize" :current="pageData.pageNo" @on-change="changePage">
                </Page>
            </Row>
            </Col>
        </Row>
        <!-- 修改类型 -->
        <Modal v-model="visibleModal"  title="修改类型" @on-ok="batchUpdate" @on-cancel="cancel" width="360">
                <div style="margin: 20px 0 ;">
                    <Select v-model.trim="aType"   placeholder="请选择类型">
                        <Option v-for="item in typeList" :value="item.value" :key="item.value">{{ item.label }}</Option>
                    </Select>
                </div>
            </Modal>
    </Card>
</template>
<script>
export default {
    data() {
        return {
            pageData: {
                pageNo: 1,
                pageSize: 10,
                aName: "",
                aType: null
            },
            aType:null,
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
                    title: "名称",
                    width: 150,
                    key: "aName",
                },
                {
                    title: "包名",
                    minWidth: 150,
                    key: "packageName",
                },
                {
                    title: "版本名称",
                    minWidth: 150,
                    key: "versionName",
                },
                {
                    title: "版本号",
                    width: 100,
                    key: "versionCode",
                },
                {
                    title: "快速启动",
                    width: 110,
                    key: "fastRun",
                    render: (h, params) => {
                        return h("span", params.row.fastRun == 0 ? '否' : '是')
                    }
                },
                {
                    title: "类型",
                    width: 110,
                    key: "aType",
                    render: (h, params) => {
                        return h("span",  params.row.aType == 0 ? '预设应用' : params.row.aType == 1 ? '普通应用' : params.row.aType == 2 ? "必装应用" : params.row.aType == 3 ? "选装应用" : "禁用应用")
                    }
                },
                {
                    title: "应用大小",
                    width: 100,
                    key: "fileSize",
                    render: (h, params) => {
                        const row = params.row;
                        if (row.fileSize != '') {
                            return h("span", this.$misc.formatSize(row.fileSize));
                        }
                    }
                },
                // {
                //     title: "下载路径",
                //     width: 200,
                //     key: "path",
                // },

                {
                    title: "详情描述",
                    minWidth: 200,
                    key: "xq",
                },
                {
                    title: "操作",
                    width: 100,
                    key: "action",
                    align: "center",
                    fixed: window.isFixedOperate? 'right': false,
                    render: (h, params) => {
                        return h("div", [
                            h("Button", {
                                props: {
                                    type: "success",
                                    icon: "edit",
                                    size: "small",
                                },
                                style: {
                                    margin: "0 2px",
                                },
                                on: {
                                    click: () => {
                                        let query = { id: params.row.pkid };
                                        this.$router.push({
                                            name: "add_app",
                                            query: query,
                                        });
                                    },
                                },
                            }, '修改'),
                        ])
                    },
                }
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
                    this.tableData = res.data.data.records
                    this.dataTotal = res.data.data.total;
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        //添加
        addApp() {
            this.$router.push({
                name: "add_app",
            });
        },
        searchAppList(){
            this.changePage(1)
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
        updateType(){
            this.visibleModal = true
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
                    .post("/mqtt/deleteIMqttApps", {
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
        //选择批量修改类型
        batchUpdate() {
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