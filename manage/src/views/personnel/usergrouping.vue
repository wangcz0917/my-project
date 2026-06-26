<template>
    <div class="userGroup">
        <Card>
            <div class="groupManage">
                <div class="nameList">
                    <Collapse accordion v-model.trim="groupId">
                        <Card dis-hover :bordered="false" class="leftMenu">
                            <p slot="title" class="groupTitle">分组列表</p>
                            <span slot="extra">
                                <Button type="primary" icon="plus" @click="addGroup(null, 'add')">添加</Button>
                            </span>
                            <div class="cardContent overY">
                                <div v-if="groupList.length > 0">
                                    <div class="leftMenuList" v-for="(item, index) in groupList" :key="index"
                                        :class="{ actived: leftIndex == index }"
                                        @click="selectUser(item.pkid, item.gName, index)">
                                        <span style="font-size: 12px">{{ item.gName }}</span>
                                        <div>
                                            <Button icon="edit" type="success" size="small"
                                                @click="addGroup(item.pkid, item.gName)"></Button>
                                            <Button icon="trash-b" type="error" size="small"
                                                @click="trashList(item.pkid, item.gName)"></Button>
                                        </div>
                                    </div>
                                </div>
                                <div v-else> 请先添加分组</div>
                            </div>

                        </Card>
                    </Collapse>
                </div>
                <!-- 人员列表 -->
                <div class="rightUsers">
                    <Card>
                        <Row slot="title" class="mainHeader">
                            <Col span="6"> <span style="font-weight:700;">{{ groupName }}</span> </Col>
                            <Col :span="groupName ? 18 : 24">
                            <Row type="flex" justify="end" class="mainHeaderL">
                                <Button type="primary" icon="plus" @click="addUsers">添加</Button>
                            </Row>
                            </Col>
                        </Row>
                        <DragableTable ref="T1" v-model="tableData1" :columns-list="tableColumns1"
                            @on-selection-change="changeChose" stripe :nodragable=false></DragableTable>
                        <Row class="mainFooter" type="flex" align="middle" justify="center">
                            <Col span="6">
                            <Row type="flex" justify="start" class="mainFooterL">
                                <Poptip confirm placement="top-start" title="是否删除所选分组用户？" @on-ok="ok" @on-cancel="cancel">
                                    <Button type="error" :disabled="endSelectData.length == 0" icon="trash-a">删除</Button>
                                </Poptip>
                            </Row>
                            </Col>
                            <Col span="10">
                            <Row type="flex" justify="center" class="mainFooterC">
                                <!-- 文字描述 -->
                                <!-- 用户可通过表单、表格等多种方式添加用户，对用户进行组织结构、密码等设置 -->
                            </Row>
                            </Col>
                            <Col span="8">
                            <Row type="flex" justify="end" class="mainFooterR">
                                <Page :total="dataTotal" :current="pageNo" :pageSize="pageSize" @on-change="changePage">
                                </Page>
                            </Row>
                            </Col>
                        </Row>
                    </Card>
                </div>

                <!-- 添加分组 -->
                <Modal :mask-closable="false" title="添加分组" v-model="groupModal">
                    <Form :label-width="90" label-position="right">
                        <FormItem label="分组名称：" prop="mName">
                            <Input v-model.trim="groupName" placeholder="请选输入分组名称"></Input>
                        </FormItem>
                    </Form>
                    <div slot="footer">
                        <Button type="text" @click="groupModal = false">关闭</Button>
                        <Button type="primary" @click="handleSubmit">确定</Button>
                    </div>
                </Modal>
                <!--删除-->
                <Modal :mask-closable="false" v-model.trim="trashModal" width="360">
                    <p slot="header" style="color: #f60; text-align: center">
                        <Icon type="information-circled"></Icon>
                        <span>确认删除</span>
                    </p>
                    <div style="text-align: center">
                        <p>删除{{ groupName }}后将无法恢复</p>
                    </div>
                    <div slot="footer">
                        <Button type="error" size="large" long :loading="delLoading" @click="delGroup">删除</Button>
                    </div>
                </Modal>
                <!--终端列表-->
                <Modal :mask-closable="false" @on-ok="handleNodes" title="终端列表" @on-cancel="cancelNodeModal"
                    v-model.trim="nodeListModal" width="580">
                    <!--搜索-->
                    <Row type="flex" justify="end" style="margin-bottom:16px ;">
                        <Input v-model.trim="searchVal" placeholder="请输入终端编号、mac或IP" clearable style="width: 220px"
                            @on-change="searchNodeList" />
                    </Row>
                    <Table stripe border class="controlAuthorization" :columns="tableColumns" :data="nodeListData"
                        :loading="loading" @on-selection-change="outHandleRowChange" height="521"></Table>
                    <div style="margin: 10px 10px 0; overflow: hidden">
                        <div style="float: left">
                        </div>
                        <div style="float: right">
                            <Page :total="nodePage.dataTotal" :current="nodePage.pageNo" :pageSize="nodePage.pageSize"
                                @on-change="changeNodePage"></Page>
                        </div>
                    </div>
                    <!-- <div slot="footer">
        <Button type="text" @click="nodeListModal = false">关闭</Button>
      </div> -->
                </Modal>
            </div>
        </Card>
    </div>
</template>
<script>
// import SelectPersonnel from "../../components/select-personnel/SelectPersonnel";
import DragableTable from "@/components/dragable-table/dragable-table";
export default {
    components: {
        // SelectPersonnel,
        DragableTable
    },
    data() {
        return {
            pageSize: 12,
            pageNo: 1,
            dataTotal: 0,
            leftIndex: -1, //左边选择的样式
            groupModal: false,
            trashModal: false,
            delLoading: false,
            loading: false,
            nodeListModal: false,
            groupList: [],
            groupName: "",
            groupId: null,
            deleteId: null,
            // componentType: 'multiple',
            // allCellSec: false, // 表格全选
            // perPeopleModal: false, //人员选择框
            // chooseChanceMore: 0,//记录当前选择的choosePerson
            // chooseChance: 0, //实现数据回显
            // attendRecord: [], //添加人员记录
            checkAllRecord: {}, //记录是否全选
            tableData1: [],
            endSelectData: [],
            tableColumns1: [
                {
                    renderHeader: (h, params) => {
                        return h("Checkbox", {
                            props: {
                                value: this.allCellSec,
                                disabled: this.tableData1.filter((item) => !item.isPermission).length == 0,
                            },
                            on: {
                                "on-change": (value) => {
                                    this.allCellSec = !this.allCellSec;
                                    this.endSelectData = [];
                                    this.tableData1.forEach((item) => {
                                        if (!item.isPermission) {
                                            item._checked = value;
                                            if (value) {
                                                this.endSelectData.push(item);
                                            }
                                        }
                                    });
                                },
                            },
                        });
                    },
                    width: 60,
                    align: "center",
                    render: (h, params) => {
                        return h("Tooltip",
                            {
                                props: {
                                    transfer: true,
                                    content: "没有操作权限",
                                    placement: "right",
                                    disabled: !params.row.isPermission,
                                },
                            },
                            [
                                h("Checkbox", {
                                    props: {
                                        value: params.row._checked,
                                        disabled: params.row.isPermission,
                                    },
                                    on: {
                                        "on-change": (value) => {
                                            //与数据双向绑定
                                            params.row._checked = value;
                                            this.tableData1[params.index]._checked = params.row._checked;
                                            if (value) {
                                                this.addChose(params.row);
                                            } else {
                                                this.removeChose(params.row);
                                            }
                                            let flag = true; //默认全部选中
                                            //判断全选
                                            this.tableData1.forEach((item) => {
                                                if (!item._checked && !item.isPermission) {
                                                    flag = false;
                                                }
                                            });
                                            this.allCellSec = flag;
                                        },
                                    },
                                }),
                            ]
                        );
                    },
                },

                {
                    title: "人员名称",
                    key: "userName",
                    // sortable: true,
                    ellipsis: true,
                },
                {
                    title: "终端别名",
                    key: "tempName",
                    // sortable: true,
                    ellipsis: true, // 超出宽度部分省略
                },
                {
                    title: "终端编号",
                    key: "nodeNo",
                    ellipsis: true,
                },
                {
                    title: "升降编号",
                    key: "eqNo",
                    ellipsis: true,
                },
                {
                    title: "终端地址",
                    key: "mac",
                    // sortable: true,
                    ellipsis: true,
                },
            ],
            searchVal: '',
            nodeIds: [],       //选中的终端id
            // 终端列表列字段
            tableColumns: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                {
                    title: "终端编号",
                    key: "nodeNo",
                    align: "center",
                    width: 95,
                    ellipsis: true,
                },
                {
                    title: "升降编号",
                    key: "eqNo",
                    align: "center",
                    width: 95,
                    ellipsis: true,
                },
                {
                    title: "MAC地址",
                    key: "mac",
                    align: "center",
                    ellipsis: true,
                },
            ],
            // 终端列表
            nodeListData: [],
            nodePage: {
                pageNo: 1,
                pageSize: 10,
            },
        }
    },
    created() {
        this.getList()
    },
    methods: {
        getList() {
            this.$app.post("/klk/imqttUserGroupList", {}).then(res => {
                if (res.data.code == 0) {
                    this.groupList = res.data.data.records
                    if (this.groupList.length > 0) {
                        this.leftIndex = 0
                        this.groupId = (this.groupList[0].pkid).toString()
                        this.groupName = this.groupList[0].gName
                        this.getUserGroup()
                    }
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        addGroup(id, name) {
            this.groupId = id ? id.toString() : null;
            this.groupName = name == 'add' ? '' : name
            this.groupModal = true
        },
        handleSubmit() {
            // 修改
            if (this.groupId) {
                this.$app.post("/klk/updateIMqttUserGroup", { pkid: this.groupId, gName: this.groupName }).then(res => {
                    if (res.data.code == 0) {
                        this.$Message.success("修改成功")
                        this.groupModal = false
                        this.getList()
                    } else {
                        this.$Message.error(res.data.msg)
                    }
                })
            } else {
                this.$app.post("/klk/saveIMqttUserGroup", { gName: this.groupName }).then(res => {
                    if (res.data.code == 0) {
                        this.$Message.success("添加成功")
                        this.groupModal = false
                        this.getList()
                    } else {
                        this.$Message.error(res.data.msg)
                    }
                })
            }

        },
        addChose(data) {
            // console.log(data)
            //选项发生变化的时候使用
            this.endSelectData.push(data);
        },
        getUserGroup() {
            const params = {
                pageSize: this.pageSize,
                pageNo: this.pageNo,
                groupId: this.groupId
            }
            this.$app.post("/klk/imqttUserGroupRelList", params).then(res => {
                if (res.data.code == 0) {
                    this.tableData1 = res.data.data.records
                    this.dataTotal = res.data.data.total;
                    this.tableData1.forEach((item) => {
                        item.mac = item.borrowReturnRegister.node.mac;
                        item.nodeNo = item.borrowReturnRegister.node.nodeNo
                        item.eqNo = item.borrowReturnRegister.node.eqNo
                        // 人员
                        item.userName = item.borrowReturnRegister.user.userName
                        item.tempName = item.borrowReturnRegister.tempName
                        this.$set(item, "_checked", false);
                    });
                }
            })
        },
        removeChose(data) {
            // if(data.pkid == this.endSelectDatad)
            this.endSelectData.forEach((item, index) => {
                if (item.pkid == data.pkid) {
                    this.endSelectData.splice(index, 1);
                }
            });
        },
        // 添加组下人员
        addUsers() {
            this.nodeListModal = true
            this.getNodeList()
        },
        // 保存人员分组关联
        handleNodes() {
            this.$app.post('/klk/saveIMqttUserGroupRel', { groupId: this.groupId, nodeIds: this.nodeIds.toString() }).then(res => {
                if (res.data.code == 0) {
                    this.$Message.success("添加成功")
                    this.nodeListModal = false
                    this.getUserGroup()
                }
            })
        },
        //终端列表选中数据
        outHandleRowChange(selection) {
            this.nodeIds = selection.map((item) => item.nodeId);
        },
        closeUser() {
            this.perPeopleModal = false;
            this.chooseChanceMore = 0;
        },
        changeNodePage(val) {
            this.nodePage.pageNo = val
            this.getNodeList()
        },
        selectUser(id, name, index) {
            this.groupId = id.toString()
            this.groupName = name
            this.leftIndex = index;
            this.getUserGroup()
        },
        // 删除
        trashList(id, name) {
            this.trashModal = true;
            this.groupName = name
            this.deleteId = id;
        },
        delGroup() {
            this.$app.post("/klk/deleteIMqttUserGroup", { deletes: this.deleteId }).then(res => {
                if (res.data.code == 0) {
                    this.trashModal = false
                    this.$Message.success("删除成功")
                    this.getList()
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        changeChose(data) {
            //选项发生变化的时候使用
            this.endSelectData = data;
        },
        // 翻页
        changePage(pageNo) {
            this.pageNo = pageNo; // 更改当前页
            this.tableLoading = true; // 开启加载动画
            this.getUserGroup(); // 重新获取数据
            // 搜索时取消全选的
            this.allCellSec = false;
        },
        cancelNodeModal() {
            this.nodeListModal = false
        },
        // 显示终端列表
        getNodeList() {
            this.loading = true;
            this.$app.post("/borrowReturn/selectRoomNodeRel", {
                pageNo: this.nodePage.pageNo,
                pageSize: this.nodePage.pageSize,
                searchVal: this.searchVal,
                inBorrowed: true
            })
                .then((res) => {
                    if (res.data.code == 0) {
                        this.nodeListData = res.data.data.records;
                        this.nodeListData.forEach((item) => {
                            item.mac = item.borrowReturnRegister.node.mac;
                            item.nodeNo = item.borrowReturnRegister.node.nodeNo
                            item.eqNo = item.borrowReturnRegister.node.eqNo
                        });
                        this.nodePage.dataTotal = res.data.data.total;
                        this.loading = false;
                    } else {
                        this.$Message.error(res.data.msg);
                    }
                });
        },
        //搜索
        searchNodeList() {
            this.nodePage.pageNo = 1;
            this.getNodeList();
        },
        // 选择删除
        ok() {
            let delUserIds = new Array();
            if (this.endSelectData.length == 0) {
                this.$Message.warning("请选择需要删除项！");
                return false;
            }
            for (let i = 0; i < this.endSelectData.length; i++) {
                delUserIds.push(this.endSelectData[i].pkid);
            }
            if (delUserIds.length > 0) {
                this.modal_loading = true;
                this.$app
                    .post("/klk/deleteIMqttUserGroupRel", { groupId: this.groupId, deletes: delUserIds.toString() })
                    .then((res) => {
                        if (res.data.code == 0) {
                            this.modal_loading = false;
                            this.$Message.success("删除成功");
                            this.changePage(1);
                            this.allCellSec = false;
                        } else {
                            this.$Message.error(res.data.msg);
                        }
                    });
            } else {
                this.$Message.warning("请选择需要删除项！");
                return false;
            }
        },
        // 删除取消
        cancel() {
            this.endSelectData = [];
            this.getUserGroup();
        },
    }
}
</script>
<style lang="less" >
.userGroup {
    .groupTitle {
        height: 34px;
        line-height: 34px;
    }

    .leftMenu {
        .ivu-card-body {
            padding: 0;
            padding-bottom: 10px;

            .leftMenuList {
                padding: 0 13px 0 0;
                display: flex;
                justify-content: space-between;
                align-items: center;
                line-height: 36px;
                border-bottom: 1px dotted #e5e5e5;
                cursor: pointer;

                &:last-child {
                    border-bottom: none;
                }

                span {
                    margin-left: 21px;
                    padding-left: 20px;
                    border-left: 1px dotted #9dbdd6;
                    position: relative;
                    font-size: 14px;
                    text-overflow: ellipsis;
                    overflow: hidden;
                    white-space: nowrap;

                    &:before {
                        content: "";
                        display: block;
                        width: 10px;
                        position: absolute;
                        z-index: 1;
                        left: 0;
                        top: 50%;
                        border: 1px dotted #9dbdd6;
                        border-width: 1px 0 0;
                    }
                }

                a {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;

                    i {
                        padding-right: 20px;
                    }
                }

                &:hover {
                    background: #deeefa;
                }

                &.actived {
                    background: #deeefa;
                }
            }
        }
    }

    .groupManage {
        display: flex;
    }

    .nameList {
        width: 380px;

    }

    .cardContent {
        height: 580px;
    }


    .rightUsers {
        flex: 1;
        margin-left: 15px;
    }
}</style>
