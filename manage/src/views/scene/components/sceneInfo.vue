<template>
    <div class="step-div">
        <div class="step-header-con"><span class="stepTit">场景信息</span></div>
        <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="120">
            <FormItem label="场景名称：" prop="situationName">
                <Input v-model.trim="step.situationName" type="text" @on-keyup="stopSpecial" :disabled="isDisabled"
                    placeholder="请输入会议名称" :readonly="noEdit" clearable />
            </FormItem>
            <FormItem label="状态："
                      prop="mStatus">
              <Select v-model.trim="step.controlSwitch" placeholder="请选择状态">
                <Option v-for="item in statusList"
                        :value="item.value"
                        :key="item.value">{{ item.label }}
                </Option>
              </Select>
            </FormItem>
            <FormItem label="时间段：">
                <Row type="flex" justify="start">
                    <div class="dateDiv">
                        <FormItem prop="openDateTime">
                            <DatePicker :value="step.openDateTime" @on-change="changeOpenDate" type="date"
                                format="yyyy-MM-dd" :options="startTimeOptions" :clearable="false" :editable="false"
                                :readonly="isDisabled?true:noEdit" placeholder="请选择开会日期" style="width: 215px" :disabled="isDisabled">
                            </DatePicker>
                        </FormItem>
                        <div class="timerBox">
                            <FormItem prop="openDefTime">
                                <TimePicker v-model.trim="step.openDefTime" @on-change="changeOpenDefTime" format="HH:mm"
                                    placeholder="请选择开会时间" :clearable="false" :editable="false" :readonly="isDisabled?true:noEdit"
                                    style="width: 215px" :class="{ item_error: openTimeVaildate }"
                                    :disabled-hours="disAbleHour" :disabled-minutes="disAbleMin" :disabled="isDisabled">
                                </TimePicker>
                                <span class="errorTxt" v-if="openTimeVaildate">开始时间不得晚于结束时间</span>
                            </FormItem>
                        </div>
                    </div>
                    <div class="line">——</div>
                    <div class="dateDiv">
                        <FormItem prop="closeDateTime">
                            <DatePicker :value="step.closeDateTime" @on-change="changeCloseDate" type="date"
                                format="yyyy-MM-dd" :options="startTimeOptions" :clearable="false" :editable="false"
                                :readonly="isDisabled?true:noEdit" placeholder="请选择闭会日期" style="width: 215px" :disabled="isDisabled">
                            </DatePicker>
                        </FormItem>
                        <div class="timerBox">
                            <FormItem prop="closeDefTime">
                                <TimePicker v-model.trim="step.closeDefTime" format="HH:mm" placeholder="请选择闭会时间"
                                    :clearable="false" :editable="false" style="width: 215px"
                                    :class="{ item_error: closeTimeVaildate }" :readonly="isDisabled?true:noEdit"
                                    :disabled-hours="disAbleHour" :disabled-minutes="disAbleMin1" :disabled="isDisabled">
                                </TimePicker>
                                <span class="errorTxt" v-if="closeTimeVaildate">结束时间不得早于开始时间</span>
                            </FormItem>
                        </div>
                    </div>
                </Row>
            </FormItem>
             
            <FormItem label="终端设备：">
                <Button type="primary" @click="handleNodes(1)">选择终端</Button>
                <Button type="success" style="margin-left: 10px;" @click="handleNodes(2)">选择终端分组</Button>
                <div v-if="nodes.length > 0">
                    <p><span style="color: #9ea7b4;">已选 ：</span>{{ nodes.length }}</p>
                    <div class="borderBox">
                        <Tag v-for="(item, index) in nodes" :key="index" closable @on-close="handleClose(item.pkid)">{{
                            item.tempName }}</Tag>
                    </div>
                </div>
            </FormItem>
        </Form>
        <div class="wizardBottom">
            <Button @click="pageBack">返回</Button>
            <Button @click="handleSubmit('next')" style="float:right;" type="primary">下一步</Button>
        </div>
        <Modal v-model="groupModal" :title="title" :mask-closable="false" @on-ok="saveSelect"
            @on-cancel="groupModal = false" width="780">
            <Row type="flex" justify="end" style="margin-bottom: 20px">
                <Input v-if="seletType == 1" v-model.trim="tempName" placeholder="请输入终端别名" clearable style="width: 220px"
                    @on-change="searchNodeList" />
                <Select v-if="seletType == 2" v-model="groupId" style="width:200px" clearable placeholder="请选择人员分组"
                    @on-change="searchGroupList">
                    <Option v-for="item in groupList" :value="item.pkid" :key="item.pkid">{{ item.gName }}
                    </Option>
                </Select>
            </Row>
            <Table stripe :columns="tableColumns1" :data="tableData1" @on-selection-change="handleChange">
            </Table>
            <Row type="flex" justify="end" style="margin-top: 20px">
                <Page :total="dataTotal" :current="pageNo" :page-size="pageSize" @on-change="changePage"></Page>
            </Row>
        </Modal>
    </div>
</template>
<script>
export default {
    props: {
        stepNum: {
            type: Number
        },
    },
    data() {
        const validateOpenDate = (rule, value, callback) => {
            if (!value) {
                return callback(new Error("请选择日期时间"));
            } else {
                return callback();
            }
        }
        return {
            step: {
                pkid: null,
                // wifiSwitch: 1,
                // blueToothSwitch: 1,
                controlSwitch: 0,
            },
            controlSwitch:null, //保存原状态
            pageNo: 1,
            pageSize: 12,
            tempName: '',
            dataTotal: 0,
            groupId: null,
            groupList: [],
            seletType: null,
            title: '选择终端',
            noEdit: false,
            openTimeVaildate: false,
            closeTimeVaildate: false,
            isDisabled: false,
            nodeData1: [],
            nodeData2: [],
            nodes: [],
            nodeIds: [],
            disAbleHour: [],
            disAbleMin1: [], //结束分钟限制
            disAbleMin: [],
            statusList: [
                {
                    value: 0,
                    label: '未开启'
                }, 
                {
                    value: 1,
                    label: '开启'
                },
                {
                    value: -1,
                    label: '已过期'
                }
            ],
            startTimeOptions: {
                disabledDate(date) {
                    return date.valueOf() < Date.now() - 86400000;
                },
            }, //开始日期设置
            endTimeOptions: {
                disabledDate(date) {
                    return date.valueOf() < Date.now() - 86400000;
                },
            }, //结束日期设置
            stepRules: {
                situationName: [
                    { required: true, message: '请输入场景名称', trigger: 'blur' },
                    { type: 'string', max: 100, message: '最多100字', trigger: 'blur' },
                    { trigger: 'blur', validator: this.$misc.validateInput },
                ],
                openDateTime: [
                    { required: true, type: 'date', message: '请选择开会日期', validator: validateOpenDate, trigger: 'change' }
                ],
                openDefTime: [
                    { required: true, type: 'date', message: '请选择开会时间', validator: validateOpenDate, trigger: 'change' }
                ],
                closeDateTime: [
                    { required: true, type: 'date', message: '请选择闭会日期', validator: validateOpenDate, trigger: 'change' }
                ],
                closeDefTime: [
                    { required: true, type: 'date', message: '请选择闭会时间', validator: validateOpenDate, trigger: 'change' }
                ]
            },
            groupModal: false,
            tableData1: [],
            endSelectData: [], //选中的终端
            tableColumns1: [
                {
                    type: 'selection',
                    width: 60,
                    align: "center",
                },
                {
                    title: "人员名称",
                    key: "userName",
                    minWidth: 130,
                },
                {
                    title: "终端别名",
                    key: "tempName",
                    minWidth: 130,
                },
                {
                    title: "升降编号",
                    key: "eqNo",
                    width: 150,
                    ellipsis: true,
                },
                {
                    title: "终端编号",
                    width: 120,
                    key: "nodeNo",
                },
                {
                    title: "终端mac",
                    key: "mac",
                    minWidth: 150,
                },

            ]
        }
    },
    computed: {
        getMeetingRoomNo() {
            return this.$store.state.app.meetingRoomNo;
        },
    },
    created() {
        // 判断当前页面是否为编辑状态
        if (this.$route.query.noEdit != undefined) {
            this.noEdit = JSON.parse(this.$route.query.noEdit);
        }
        if (this.$route.query.id || this.$store.state.app.klksituationId) {
            this.step.pkid = this.$route.query.id ? this.$route.query.id : this.$store.state.app.klksituationId
            // this.step.pkid && this.step.controlSwitch == 1 ? this.isDisabled = true : this.isDisabled = false
            // this.getNodeList()
        }
        this.step.pkid = this.$route.query.id ? this.$route.query.id : this.$store.state.app.klksituationId ? this.$store.state.app.klksituationId : null
        if(this.step.pkid){
            this.getNodeList()
            this.findSituation()
        }
      
        this.getUserGroupList()
    },
    methods: {
        //特殊字符验证
        stopSpecial(e) {
            let reg = new RegExp(this.$misc.reg);
            e.target.value = e.target.value.replace(reg, "");
        },

        changeOpenDate(val) {
            this.step.openDateTime = val
        },
        changeCloseDate(val) {
            this.step.closeDateTime = val
        },
        changeOpenDefTime() {

        },
        handleNodes(type) {
            this.seletType = type
            this.groupModal = true
            if (type == 1) {
                this.title = '选择终端'
                this.selectNodes()
            } else {
                this.title = '选择终端分组'
                this.selectGroup()
            }
        },
        searchNodeList() {
            this.pageNo = 1
            this.selectNodes()
        },
        searchGroupList() {
            this.pageNo = 1
            this.selectGroup()
        },
        // 终端列表 全部
        selectNodes() {
            const params = {
                pageNo: this.pageNo,
                pageSize: this.pageSize,
                inBorrowed: true, //全部
                tempName: this.tempName
            }
            this.$app.post("/borrowReturn/selectRoomNodeRel", params).then(res => {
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
                        this.nodes.forEach(ele => {
                            if (item.nodeId == ele.nodeId) {
                                this.$set(item, "_checked", true);
                            }
                        })
                    });

                }
            })

        },

        // 终端列表 搜索组
        selectGroup() {
            const params = {
                pageNo: this.pageNo,
                pageSize: this.pageSize,
                groupId: this.groupId, //根据组搜索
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
                        // this.$set(item, "_checked", false);
                        this.nodes.forEach(ele => {
                            if (item.nodeId == ele.nodeId) {
                                this.$set(item, "_checked", true);
                            }
                        })
                    });
                }
            })
        },
        // 获取分组
        getUserGroupList() {
            this.$app.post("/klk/imqttUserGroupList", {}).then(res => {
                if (res.data.code == 0) {
                    this.groupList = res.data.data.records
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        // 去重
        unique(arr) {
            const res = new Map();
            return arr.filter((arr) => !res.has(arr.tempName) && res.set(arr.tempName, 1))
        },
        //终端列表选中数据
        handleChange(selection) {
            if (this.seletType == 1) {
                this.nodeData1 = selection
            } else if (this.seletType == 2) {
                this.nodeData2 = selection
            }
            this.nodeIds = this.nodeData1.concat(this.nodeData2)
        },

        saveSelect() {
            this.nodes = this.unique(this.nodeIds)
            this.step.nodeIds = this.nodes.map(item => item.nodeId).join(",")
        },
        // 删除终端
        handleClose(id) {
            const index = this.nodes.findIndex(item => {
                return item.pkid == id
             });
            this.nodes.splice(index, 1);
            this.step.nodeIds = this.nodes.map(item => item.nodeId).join(",")
        },
        // 场景详情
        findSituation() {
            this.$app.post("/klk/findSituation", { pkid: this.step.pkid }).then(res => {
                if (res.data.code == 0) {
                    this.step = res.data.data
                    this.controlSwitch = res.data.data.controlSwitch
                    this.step.openDateTime = this.step.openTime.split(" ")[0]
                    this.step.openDefTime = this.step.openTime.split(" ")[1]
                    this.step.closeDateTime = this.step.closeTime.split(" ")[0]
                    this.step.closeDefTime = this.step.closeTime.split(" ")[1]
                }
            })
        },
        // 查询场景下的终端
        getNodeList() {
            this.$app.post("/klk/imqttABSituationNodeList", { situationId: this.step.pkid }).then(res => {
                if (res.data.code == 0) {
                    this.nodes = res.data.data.records
                }
            })
        },

        changePage(val) {
            this.pageNo = val
            this.selectNodes()
        },
        // 返回
        pageBack() {
            this.$router.push({
                name: "scene"
            });
        },
        sendMqttNotice(param) {
            let that = this;
            this.$misc.sendMqttNotice(that,param,(res) =>{
                if(res.code==0){
                     console.log("已通知客户端")
                }
            })
        },
        // 下一步
        handleSubmit(type) {
            this.$refs["step"].validate(valid => {
                this.step.roomNo = this.getMeetingRoomNo
                this.step.openTime = this.step.openDateTime + ' ' + this.step.openDefTime
                this.step.closeTime = this.step.closeDateTime + ' ' + this.step.closeDefTime
                if (valid) {
                    if (this.step.pkid) {
                        this.$app.post("/klk/editSituation", this.step).then(res => {
                            if (res.data.code == 0) {
                                if(this.controlSwitch != this.step.controlSwitch){
                                      this.sendMqttNotice({ param: 'SystemSituationReload' })
                                } else {
                                    this.sendMqttNotice({ param: 'SystemSituationUpdate',situationId: this.step.pkid })
                                }
                                let stepTemp = this.$store.state.sceneStepNumTemp;
                                if (stepTemp > this.stepNum) {
                                    //事件监听到父级执行
                                    this.$emit("submitFun", stepTemp);
                                } else {
                                    //事件监听到父级执行
                                    this.$emit("submitFun", type);
                                }
                            } else {

                                this.$Message.error(res.data.msg)
                            }
                        })
                    } else {
                        this.$app.post("/klk/addSituation", this.step).then(res => {
                            if (res.data.code == 0) {
                                // this.pkid = res.data.data.pkid
                                sessionStorage.setItem('pkid', res.data.data.pkid)
                                this.$store.commit("setKlksituationId", res.data.data.pkid);
                                let stepTemp = this.$store.state.sceneStepNumTemp;
                                if (stepTemp > this.stepNum) {
                                    //事件监听到父级执行
                                    this.$emit("submitFun", stepTemp);
                                } else {
                                    //事件监听到父级执行
                                    this.$emit("submitFun", type);
                                }
                            } else {

                                this.$Message.error(res.data.msg)
                            }
                        })
                    }


                }
            });
        }
    }
}
</script>
<style lang="less" scoped>
.dateDiv{
    display: flex;
    flex-wrap: nowrap;
}
.line{
    text-align: center; display: inline-block;margin:0 10px
}
.timerBox {
    display: inline-block;
    position: relative;
    margin-left: 15px;

    .errorTxt {
        position: absolute;
        bottom: -30px;
        left: 0;
        color: #ed3f14;
    }
}
.borderBox {
    border: 1px solid #dddee1;
    padding: 0px 7px;
    border-radius: 4px;
    max-width: 932px;
}
</style>