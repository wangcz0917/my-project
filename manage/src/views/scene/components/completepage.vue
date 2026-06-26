<template>
    <div class="step-div">
        <div class="step-header-con">
            <span class="stepTit">场景配置</span>
            <Button type="success" class="policy-template" @click="selectGroup">按组选择</Button>
        </div>
        <Form class="step-form wizardMain" ref="step" :model="step" :rules="stepRules" :label-width="120">
            <FormItem label="WiFi白名单：">
                <i-switch v-model="wifiSwitch" :true-value="0" :false-value="1" size="large">
                    <span slot="open">开启</span>
                    <span slot="close">关闭</span>
                </i-switch>
                <p class="margT10"><Button type="primary" icon="plus" @click="safeData(2)">添加</Button></p>
                <div v-if="wifiData.length > 0">
                    <p><span style="color: #9ea7b4;">已选 ：</span>{{ wifiData.length }}</p>
                    <div class="borderBox">
                        <Tag v-for="(item, index) in wifiData" :key="index" ref="" :name="item.pkid" closable @on-close="handleClose($event,2,item.pkid)">
                            {{item.sName }}</Tag>
                    </div>
                </div>
            </FormItem>
            <FormItem label="电子围栏监控：">
                <i-switch v-model="blueToothSwitch" :true-value="0" :false-value="1" size="large">
                    <span slot="open">开启</span>
                    <span slot="close">关闭</span>
                </i-switch>
                <p class="margT10"><Button type="primary" icon="plus" @click="safeData(1)">添加</Button></p>
                <div v-if="bluetoothData.length > 0">
                    <p><span style="color: #9ea7b4;">已选 ：</span>{{ bluetoothData.length }}</p>
                    <div class="borderBox">
                        <Tag v-for="(item, index) in bluetoothData" :data-current="1" :name="item.pkid" :key="index" closable
                            @on-close="handleClose($event,1,item.pkid)">{{item.sName }}</Tag>
                    </div>
                </div>
            </FormItem>
        </Form>
        <div class="wizardBottom">
            <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
            <Button @click="handleEnd()" style="float:right;" type="primary">完成</Button>
        </div>
        <Modal :mask-closable="false" :title="title" v-model="visible">
            <Table stripe :columns="type == 2 ? tableColumns1 : tableColumns2" :data="type == 2 ? tableData1 : tableData2"
                @on-selection-change="handleChange">
            </Table>
            <div slot="footer">
                <Button type="text" @click="visible = false">关闭</Button>
                <Button type="primary" @click="handleTemplate">确定</Button>
            </div>
        </Modal>
        <Modal :mask-closable="false" title="按组选择" v-model="groupModal" width="720">
            <Row type="flex" justify="end" style="margin-bottom: 20px">
                <Select v-model="groupId" clearable placeholder="请选择人员分组" @on-change="getGroupRel">
                    <Option v-for="item in groupList" :value="item.pkid" :key="item.pkid">{{ item.sName }}
                    </Option>
                </Select>
            </Row>
            <Row :gutter="16" class="rowTitle">
                <Col span="12">
                <h4>wifi白名单</h4>
                <Table stripe :columns="wifiColumns" :data="tableWifi" @on-selection-change="chooseGroup($event, 2)">
                </Table>
                </Col>
                <Col span="12">
                <h4>电子围栏</h4>
                <Table stripe :columns="blueColumns" :data="tableBlue" @on-selection-change="chooseGroup($event, 1)">
                </Table>
                </Col>
            </Row>

            <div slot="footer">
                <Button type="text" @click="groupModal = false">关闭</Button>
                <Button type="primary" @click="handleGroup">确定</Button>
            </div>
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
        return {
            visible: false,
            groupModal: false,
            title: 'WiFi列表',
            wifiSwitch: 1,
            blueToothSwitch: 1,
            step: {
                sStatus: 1,
                pkid: this.$route.query.id,
            },
            pageSize: 12,
            groupId: null,
            pageNo: 1,
            type: null,
            wifiColumns: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                {
                    title: "名称",
                    key: "sName",
                },
            ],
            blueColumns: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                {
                    title: "名称",
                    key: "sName",
                },
            ],
            tableData1: [],
            tableWifi: [],
            tableBlue: [],
            tableColumns1: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                {
                    title: "名称",
                    key: "sName",
                },
                {
                    title: "密码",
                    key: "sPassword",
                },
            ],
            // 蓝牙
            tableData2: [],
            tableColumns2: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                {
                    title: "名称",
                    key: "sName",
                },

                {
                    title: "版本",
                    key: "deviceVersion",
                },
            ],
            // 按组
            tableData: [],
            tableColumns: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                // {
                //     title: "名称",
                //     width: 180,
                //     key: "sName",
                // },
                {
                    title: "WiFi白名单",
                    minWidth: 220,
                    key: "wifiNames",
                },
                {
                    title: "电子围栏",
                    minWidth: 220,
                    key: "bluetoothNames",
                },

            ],
            groupArr1: [],
            groupArr2: [],
            selData1: [],
            selData2: [],
            bluetoothData: [],
            wifiData: [],
            groupList: [],
            stepRules: {}
        }
    },
    mounted() {
        this.findSituation()
        this.getGroupList()
        if (this.$route.query.id) {
            this.step.pkid = this.$route.query.id
        } else {
            this.step.pkid = sessionStorage.getItem("pkid")
        }
        this.initSituationScanSafeList()
    },
    methods: {
        // 场景详情
        findSituation() {
            this.$app.post("/klk/findSituation", { pkid: this.step.pkid }).then(res => {
                if (res.data.code == 0) {
                    let data = res.data.data
                    this.wifiSwitch = data.wifiSwitch
                    this.blueToothSwitch = data.blueToothSwitch

                }
            })
        },
        // 初始化安全扫描列表
        initSituationScanSafeList() {
            const params = {
                situationId: this.step.pkid
            }
            this.$app.post("klk/imqttABSituationScanSafeList", params).then(res => {
                if (res.data.code == 0) {
                    let data = []
                    let list = res.data.data.records
                    data = list.map(item => {
                        return item.imqttScanSafe
                    })
                    this.bluetoothData = data.filter(item => {
                        return item.sType == 1
                    })
                    this.wifiData = data.filter(item => {
                        return item.sType == 2
                    })

                }
            })
        },
        // 安全扫描列表
        getList() {
            const params = {
                pageNo: this.pageNo,
                pageSize: this.pageSize,
                type: this.type
            }
            this.$app.post("klk/imqttScanSafeList", params).then(res => {
                if (res.data.code == 0) {
                    let list = res.data.data.records
                    this.tableData1 = list.filter(item => {
                        return item.sType == 2
                    })
                    this.tableData2 = list.filter(item => {
                        return item.sType == 1
                    })
                    this.tableData2.forEach(item => {
                        this.$set(item, "_checked", false);
                        this.bluetoothData.forEach(ele => {
                            if (item.pkid == ele.pkid) {
                                this.$set(item, "_checked", true);
                            }
                        })
                    })
                    this.tableData1.forEach(item => {
                        this.$set(item, "_checked", false);
                        this.wifiData.forEach(ele => {
                            if (item.pkid == ele.pkid) {
                                this.$set(item, "_checked", true);
                            }
                        })
                    })
                    this.dataTotal = res.data.data.total
                }
            })
        },
        getGroupList() {
            const data = {
                pageNo: this.pageNo,
                pageSize: this.pageSize,
            }
            this.$app.post("klk/imqttScanSafeGroupList", data).then(res => {
                if (res.data.code == 0) {
                    this.groupList = res.data.data.records
                    this.groupId = this.groupList[0].pkid
                    this.getGroupRel()
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        getGroupRel() {
            const data = {
                pageNo: this.pageNo,
                pageSize: this.pageSize,
                groupId: this.groupId
            }
            this.$app.post("klk/imqttScanSafeGroupRelList", data).then(res => {
                if (res.data.code == 0) {
                    let data = []
                    let list = res.data.data.records
                    data = list.map(item => {
                        return item.imqttScanSafe
                    })
                    this.tableBlue = data.filter(item => {
                        return item.sType == 1
                    })
                    this.tableWifi = data.filter(item => {
                        return item.sType == 2
                    })
                    this.tableBlue.forEach(item => {
                        this.$set(item, "_checked", false);
                        this.bluetoothData.forEach(ele => {
                            if (item.pkid == ele.pkid) {
                                this.$set(item, "_checked", true);
                            }
                        })
                    })
                    this.tableWifi.forEach(item => {
                        this.$set(item, "_checked", false);
                        this.wifiData.forEach(ele => {
                            if (item.pkid == ele.pkid) {
                                this.$set(item, "_checked", true);
                            }
                        })
                    })
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        // 通知客户端刷新
        sendMqttNotice(param) {
            let that = this;
            this.$misc.sendMqttNotice(that,param,(res) =>{
                if(res.code==0){
                     console.log("已通知客户端")
                }
            })
        },
        handleSubmit(num) {
            //跳转到指定位置
            let stepTemp = this.$store.state.app.sceneStepNumTemp;
            if (stepTemp > this.stepNum) {
                //事件监听到父级执行
                this.$emit("submitFun", stepTemp);
            } else {
                //事件监听到父级执行
                this.$emit("submitFun", num);
            }
        },
        safeData(type) {
            this.type = type
            this.title = type == 1 ? '蓝牙列表' : 'WiFi列表'
            this.visible = true
            this.getList()
        },
        // 去重
        unique(arr) {
            const res = new Map();
            return arr.filter((arr) => !res.has(arr.pkid) && res.set(arr.pkid, 1))
        },
        // 完成
        completeScene() {
            this.step.wifiSwitch = this.wifiSwitch
            this.step.blueToothSwitch = this.blueToothSwitch
            this.$app.post("/klk/editSituation", this.step).then(res => {
                if (res.data.code == 0) {
                    this.sendMqttNotice({ param: 'SystemSituationUpdate',situationId: this.step.pkid })
                    this.$Message.success("操作成功")
                    this.$router.push({
                        name: 'scene'
                    })
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        handleEnd(){
            this.completeScene();
        },
        handleTemplate() {
            if (this.type == 1) {
                this.bluetoothData = this.unique(this.selData1)
            } else {
                this.wifiData = this.unique(this.selData2)
            }
            let newArray = this.bluetoothData.concat(this.wifiData)
            this.step.scanSafeIds = newArray.map(item => item.pkid).join(",")
            this.visible = false

        },
        // 确定按组选择
        handleGroup() {
            this.bluetoothData = this.groupArr1.length > 0 ? this.unique(this.groupArr1) : this.bluetoothData
            this.wifiData = this.groupArr2.length > 0 ? this.unique(this.groupArr2) : this.wifiData
            let newArray = this.bluetoothData.concat(this.wifiData)
            this.step.scanSafeIds = newArray.map(item => item.pkid).join(",")
            this.groupModal = false
        },
        // wifi 电子围栏
        handleChange(selection) {
            if (this.type == 1) {
                this.selData1 = selection
            } else if (this.type == 2) {
                this.selData2 = selection
            }
        },
        // 按组选择
        selectGroup() {
            this.groupModal = true
            this.getGroupList()
        },
        // 按组选择
        chooseGroup(selection, type) {
            if (type == 1) {
                this.groupArr1 = selection
            } else if (type == 2) {
                this.groupArr2 = selection
            }
        },
        // 关闭标签
        handleClose(event,type,id) {
            if (type == 2) {
                const index = this.wifiData.findIndex(item => {
                    return item.pkid == id
                });
                this.wifiData.splice(index, 1);
            } else {
                const index = this.wifiData.findIndex(item => {
                    return item.pkid == id
                });
                this.bluetoothData.splice(index, 1);
            }
            let newArray = this.bluetoothData.concat(this.wifiData)
            this.step.scanSafeIds = newArray.map(item => item.pkid).join(",")
        },
    }
}
</script>
<style lang="less" scoped>
.margT10 {
    margin-top: 10px;
}

.borderBox {
    border: 1px solid #dddee1;
    padding: 0 7px;
    border-radius: 4px;
    max-width: 932px;
}

.rowTitle h4 {
    margin-bottom: 10px;
}
</style>