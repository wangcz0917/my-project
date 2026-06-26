<template>
    <div class="keliControl">
        <!-- <Card :shadow="false"> -->
        <Form class="params-form" ref="paramsData" :model="paramsData" inline>
            <div class="params-formCon">
                <div class="params-formTit">
                    网络类：
                    <!-- <div class="confidentialityImg"><Icon type="ios-information"></Icon>不可修改</div> -->
                </div>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">WIFI</p>
                        <div slot="extra">
                            <div class="paramsYes" v-if="paramsData.setWifiDisabled"><span></span>已开启</div>
                            <div class="paramsNo" v-else><span></span>已关闭</div>
                        </div>
                        <p class="cardTitle">设置禁止/允许使用WLAN功能</p>
                    </Card>
                </Form-item>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">飞行模式</p>
                        <i-switch slot="extra" v-model="paramsData.setAirplaneModeDisabled" size="large"
                            class="config-switch">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用飞行模式</p>
                    </Card>
                </Form-item>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">网络定位</p>
                        <i-switch slot="extra" v-model="paramsData.setNetworkLocationDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用网络定位功能</p>
                    </Card>
                </Form-item>
            </div>


            <div class="params-formCon">

                <div class="params-formTit">
                    <div class="confidentialityBtn">
                        控制类：
                    </div>
                    <!-- <div class="confidentialityImg">
                        <Icon type="ios-information"></Icon>重要及以上密级会议强制管控，开启后将不能对以下功能进行操作
                    </div> -->
                </div>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">Home、返回键等</p>
                       
                        <i-switch slot="extra"  v-model="paramsData.setTaskButtonDisabled" @on-change="changesSetTask" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁用/允许使用导航栏、任务键、Home键、返回键等</p>
                    </Card>
                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">进入关机界面</p>
                        <i-switch slot="extra" v-model="paramsData.setPowerDisabled" 
                            size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许通过电源键进入关机界面</p>
                    </Card>
                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">音量键</p>
                        <i-switch slot="extra" v-model="paramsData.setVolumeAdjustDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用音量键功能</p>
                    </Card>
                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">电源键休眠</p>
                        <i-switch slot="extra" v-model="paramsData.setSleepByPowerButtonDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许亮屏状态下按电源键休眠</p>
                    </Card>

                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">USB数据功能</p>
                        <i-switch slot="extra"  v-model="paramsData.setUSBDataDisabled"  size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用USB数据功能（禁止后，可防止平板被恶意破解）</p>
                    </Card>

                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">顶部下拉状态栏</p>
                        <i-switch slot="extra" v-model="paramsData.setStatusBarDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用顶部下拉状态栏（禁止后，可防止在后台运行应用程序收到信息时弹出通知栏）</p>
                    </Card>

                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">顶部控制中心</p>
                        <i-switch slot="extra"  v-model="paramsData.setStatusBarExpandPanelDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许顶部控制中心（禁止后，可防止使用人员调用下拉控制中心）</p>
                    </Card>

                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">语音助手</p>
                        <i-switch slot="extra"  v-model="paramsData.setVoiceAssistantButtonDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用语音助手按键功能</p>
                    </Card>
                </Form-item>
                
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">文件分享</p>
                        <i-switch slot="extra" v-model="paramsData.setFileShareDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用文件分享功能</p>
                    </Card>
                </Form-item>
            </div>


            <div class="params-formCon">
                <div class="params-formTit">
                    系统设置类：
                    <!-- <div class="confidentialityImg">
                        <Icon type="ios-information"></Icon>根据日常会议需求，选择开启和关闭
                    </div> -->
                </div>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">GPS</p>
                        <div slot="extra">
                            <div class="paramsYes" v-if="paramsData.setGPSDisabled"><span></span>已开启</div>
                            <div class="paramsNo" v-else><span></span>已关闭</div>
                        </div>
                        <p class="cardTitle">设置禁止/允许使用GPS功能</p>
                    </Card>
                    </Form-item>
                <Form-item>

                    <Card class="cardCon">
                        <p slot="title">护眼模式</p>
                        <i-switch slot="extra" v-model="paramsData.turnOnEyeComfort" size="large">
                            <span slot="open">打开</span>
                            <span slot="close">关闭</span>
                        </i-switch>

                        <p class="cardTitle">关闭/打开护眼模式（统一实现打开和关闭护眼模式）</p>
                    </Card>
                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">截屏</p>
                        <i-switch slot="extra" v-model="paramsData.setScreenCaptureDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用系统截屏功能</p>
                    </Card>
                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">平板录音</p>
                        <i-switch slot="extra" v-model="paramsData.setMicrophoneDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用录音功能</p>
                    </Card>

                </Form-item>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">NFC</p>
                        <i-switch slot="extra"  v-model="paramsData.setNFCDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用NFC功能</p>
                    </Card>

                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">应用发送通知</p>
                        <i-switch slot="extra" v-model="paramsData.setSendNotificationDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许应用发送通知功能</p>
                    </Card>

                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">闹钟</p>
                        <i-switch slot="extra" v-model="paramsData.setAlarmDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用闹钟功能</p>
                    </Card>

                </Form-item>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">滑动锁屏</p>
                        <i-switch slot="extra"  v-model="paramsData.setKeyguardDisabled" size="large">
                            <span slot="open">启用</span>
                            <span slot="close">禁用</span>
                        </i-switch>
                        <p class="cardTitle">只支持无锁屏密码时，禁用/启用滑动锁屏</p>
                    </Card>
                </Form-item>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">多窗口</p>
                        <i-switch slot="extra"  v-model="paramsData.setMultiWindowDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用系统多窗口功能</p>
                    </Card>
                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">悬浮球</p>
                        <i-switch slot="extra"  v-model="paramsData.setFloatTaskDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许快捷开关中使用悬浮导航（悬浮球）功能</p>
                    </Card>
                </Form-item>

                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">拨打电话</p>
                        <i-switch slot="extra" v-model="paramsData.setVoiceOutgoingDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许拨打电话功能</p>
                    </Card>
                </Form-item>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">蓝牙被搜索</p>
                        <i-switch slot="extra" v-model="paramsData.setDiscoverableDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁用/允许平板被蓝牙搜索功能发现</p>
                    </Card>
                </Form-item>
                <Form-item>
                    <Card class="cardCon">
                        <p slot="title">安全模式</p>
                        <i-switch slot="extra" v-model="paramsData.setSafeModeDisabled" size="large">
                            <span slot="open">允许</span>
                            <span slot="close">禁止</span>
                        </i-switch>
                        <p class="cardTitle">设置禁止/允许使用安全模式</p>
                    </Card>
                </Form-item>
            </div>
            <!-- <Form-item style="width: 100%;text-align:right">
                <Button type="primary" style="width:100px;" @click="handleSubmit('paramsData')">保存</Button>
                <Button type="warning" style="width: 100px;margin-left: 20px" @click="applyNow">立即应用</Button>
            </Form-item> -->
        </Form>
        <!-- </Card> -->
    </div>
</template>
<script>
export default {
    props: {
        isShow: {
            type: Boolean,
            default: false
        },
    },
    data() {
        return {
            controlName: 'hemSettingFlag',
            // 是否高等级
            isConfidentiality: false,
            paramsData: {
                // isOpen: false,
                // setTaskLock: true,
                setDiscoverableDisabled: true,
                setNetworkLocationDisabled: true,
                setAirplaneModeDisabled: true,
                setScreenCaptureDisabled: true,
                setNavigationBarDisabled: true,
                setTaskButtonDisabled: true,
                setHomeButtonDisabled: true,
                setMicrophoneDisabled: true,
                setSendNotificationDisabled: true,
                setPowerDisabled: true,
                setAlarmDisabled: true,
                setMultiWindowDisabled: true,
                setVoiceAssistantButtonDisabled: true,
                setSafeModeDisabled: true,
                setFloatTaskDisabled: true,
                setFileShareDisabled: true,
                setSleepByPowerButtonDisabled: true,
                setGPSDisabled: true,
                setNFCDisabled: true,
                setVoiceOutgoingDisabled: true,
                setUSBDataDisabled: true,
                setWifiDisabled: true,
                turnOnEyeComfort: true,
                setBackButtonDisabled: true,
                setStatusBarDisabled: true,
                setStatusBarExpandPanelDisabled: true,
                setVolumeAdjustDisabled: true,
                setKeyguardDisabled: true
            }
        }
    },
    methods: {
        // 获取策略配置
        getSystemAttr() {
            var param={}
            param.systemConfigList=[this.controlName]
            this.$app.getSourceAndValue(param).then(res => {
                if (res.data.code == 0) {

                    var systemConfigList=res.data.data.systemConfigList
                    systemConfigList.map(item=>{
                        if(param.systemConfigList.indexOf(item.configNo)>-1){
                            if(item && item.value!=""){
                                var value = JSON.parse(item.value)
                                this.paramsData = value
                            }
                            this.$emit('reloadGet', 1);
                        }
                    }) 

                    
                } else {
                    console.log(res.data.msg)
                }
            });
        },

        changesSetTask(value) {
            // 导航栏
            this.paramsData.setNavigationBarDisabled = value;
            // Home键
            this.paramsData.setHomeButtonDisabled = value;
            // 返回键
            this.paramsData.setBackButtonDisabled = value;
        },
     

    },
    watch: {
        'paramsData': function (val) {
            this.$emit('onSave', this.paramsData);
        },
    },
    mounted() {
        this.getSystemAttr()
    }
}
</script>



<style lang="less">
.keliControl {
    .params-form .cardCon {
        width: 250px;

        .ivu-card-body {
            padding: 12px;
        }
    }

    .params-form .ivu-card-head {
        display: flex;
        align-items: center;
        justify-content: center;

        p {
            font-size: 16px
        }
    }

    .params-formCon {
        padding-left: 30px;
        margin-bottom: 14px;

        .ivu-card-extra {
            top: 7px;
        }
    }

    .params-formTit{
        // font-size: 16px;
        font-weight: bold;
        margin-bottom: 0.5rem;
    }

    .paramsYes span,
    .paramsNo span {
        margin-right: 5px;
        border-radius: 50%;
        height: 8px;
        width: 8px;
        display: inline-block;
    }

    .paramsYes {
        color: #3399ff;
    }

    .paramsNo {
        color: #c3cbd6;
    }

    .paramsYes span {
        background: #3399ff;
    }

    .paramsNo span {
        background: #c3cbd6;
    }

    .cardTitle {
        height: 3rem;
        display: flex;
        align-items: center;
        line-height: 1.2rem;
        color: #9ea7b4;
    }

    .confidentialityBtn {
        display: flex;
        align-content: center;
    }

    .confidentialityImg {
        margin: 0.6rem 0;
        font-size: 0.8rem;
        color: #ddd;

        i {
            color: #ff9900;
            margin-right: 6px;
        }
    }

    .params-formCon .ivu-form-item {
        margin-bottom: 10px;
    }

}</style>
