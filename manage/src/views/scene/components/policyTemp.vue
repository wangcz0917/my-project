<template>
    <div class="step-div">
        <div class="step-header-con">
            <span class="stepTit">策略设置</span>
            <Button type="success" class="policy-template" @click="groupModal = true">策略模板</Button>
        </div>
        <div style="height:580px;overflow: auto ;">
            <mdm-strategy ref="policyChild" @reloadGet="reloadGet"></mdm-strategy>
        </div>
        <div class="wizardBottom">
            <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
            <Button @click="handleSubmit('next')" style="float:right;" type="primary">下一步</Button>
        </div>
        <!--策略模板分组-->
        <Modal :mask-closable="false" title="策略模板" v-model="groupModal" width="658">
            <Row type="flex" justify="center" style="margin-bottom: 16px;">
                <Col span="4">
                <Icon type="record" size="12" color="#3091f2"></Icon> 已开启</Col>
                <Col span="4">
                <Icon type="record" size="12" color="red"></Icon> 已关闭</Col>
            </Row>
            <Collapse accordion class="collapseBox" v-model="mdmGroup">
                <Card v-for="(item, index) in tableData" :key="index" @click.native="changeCard(item.pkid)">
                    <Radio-group v-model="templateId" @on-change="changePolicyTemplate(item.mValue)">
                        <Radio :label="item.pkid"> {{ item.mName }}</Radio>
                    </Radio-group>
                    <div class="tempContent" v-show="item.isShow">
                        <ul class="goupData">
                            <li v-for="(items, idx) in  JSON.parse(item.mValue)" :key="idx"
                                :class="items.value ? 'blueTag' : 'redTag'"><span
                                    :class="['dot', items.value ? 'blueDot' : 'redDot']"></span>{{ items.name }}</li>
                        </ul>
                    </div>
                </Card>
            </Collapse>
            <div slot="footer">
                <Button type="text" @click="groupModal = false">关闭</Button>
                <Button type="primary" @click="handleTemplate">确定</Button>
            </div>
        </Modal>
    </div>
</template>
<script>
import MdmStrategy from '../../../components/mdm-strategy/index';
export default {
    components: {
        MdmStrategy
    },
    props: {
        stepNum: {
            type: Number
        },
    },
    data() {
        return {
            pkid: null,
            templateId: null,
            currIndex: null,
            groupModal: false,
            tableData: [], //策略模板
            mdmGroup: '',
            templateValue:[], //选中的模板
        }
    },
    mounted() {
        if (this.$route.query.id) {
            this.pkid = this.$route.query.id
        } else {
            this.pkid = sessionStorage.getItem("pkid")
        }
        this.getPolicyList()

    },
    methods: {
        reloadGet() {
            if (this.pkid) {
                this.findSituation();
            }

        },
        // 策略列表
        getPolicyList() {
            const params = {
                pageNo: null,
                pageSize: null,
                mName: ''
            }
            this.$app.post("klk/imqttMdmGroupList", params).then(res => {
                if (res.data.code == 0) {
                    this.tableData = res.data.data.records
                    this.tableData.forEach(item => {
                        this.$set(item, 'isShow', false)
                    })
                }
            })
        },

        // 展开收起
        changeCard(id) {
            this.tableData.forEach(item => {
                if (item.pkid == id) {
                    item.isShow = true
                } else {
                    item.isShow = false
                }
                this.templateId = null
            })
        },
        changePolicyTemplate(value) {
            this.templateValue = JSON.parse(value)
        },
        // 模板参数覆盖系统参数
        handleTemplate(){
            let policyChild = this.$refs.policyChild.paramsData
            this.templateValue.forEach(item =>{
                for(let key in policyChild){
                    if(item.key == key){
                        policyChild[key] = item.value
                    }
                }
            })
            this.groupModal = false
        },
        handleSubmit(num) {
            //跳转到指定位置
            let stepTemp = this.$store.state.app.sceneStepNumTemp;
            if (stepTemp > this.stepNum) {
                //事件监听到父级执行
                this.$emit("submitFun", stepTemp);
            } else {
                if (num == "next") {
                    this.nextConfigSave();
                    this.applyNow()
                }
                //事件监听到父级执行
                this.$emit("submitFun", num);
            }
        },

        nextConfigSave() {
            this.$app.post("klk/saveIMqttABSituationMDM", {
                pkid: this.pkid,
                hemSettingFlag: this.$refs.policyChild.paramsData ? this.$refs.policyChild.paramsData : "",
            }).then(res => {
                if (res.data.code == 0) {
                    this.$Message.success("保存成功");
                } else {
                    this.$Message.error(res.data.msg);
                }
            })
        },
        // 场景详情
        findSituation() {
            this.$app.post("/klk/findSituation", { pkid: this.pkid }).then(res => {
                if (res.data.code == 0) {
                    let hemSettingFlag = res.data.data.hemSettingFlag
                    this.$refs.policyChild.paramsData = hemSettingFlag ? JSON.parse(res.data.data.hemSettingFlag) : {}

                }
            })
        },
        // 应用
        applyNow() {
            this.$app.post("/mqtt/controlMDMs", { situationId: this.pkid, hemSettingFlag: this.$refs.policyChild.paramsData }).then(res => {
                if (res.data.code == 0) {
                    // this.$Message.success("命令发送成功");
                }
            })
        }
    }
}
</script>
<style lang="less" scoped>
.goupData {
    list-style-type: none;
    display: flex;
    flex-wrap: wrap;

    li {
        padding: 5px 10px;
        margin: 5px;
        border-radius: 4px;
    }

    .dot {
        width: 5px;
        height: 5px;
        display: inline-block;
        border-radius: 100%;
        vertical-align: middle;
        margin-right: 8px;
    }

    .blueDot {
        background: #2D8CF0;
    }

    .redDot {
        background: #FF9494;
    }

    .blueTag {
        background-color: rgba(45, 140, 240, 0.1);
    }

    .redTag {
        background-color: rgba(255, 89, 89, 0.1);
    }
}
</style>
<style lang="less">
.collapseBox {
    border: none;
    background-color: #fff;

    .ivu-card {
        margin-bottom: 15px;
    }

    .ivu-card-body {
        padding: 10px;
    }

    .tempContent {
        margin-top: 10px;
        padding-top: 10px;
        border-top: 1px solid #F3F3F3;
    }
}</style>