<style lang="less">
/*步骤*/
.stepDiv {
    height: 28px;
    line-height: 28px !important;
    // padding: 20px 10px 30px 10px;
    display: flex !important;
    justify-content: center !important;
    box-sizing: border-box;

    .ivu-steps-item:last-child {
        width: auto !important;
    }
}

.step {
    &-header-con {
        height: 60px;
        line-height: 60px;
        margin-top: 10px;
        border-top: 1px solid #dbdddf;

        button {
            margin-top: 14px;
            float: left;
        }

        h2 {
            width: 50%;
            margin: 0 auto;
            text-align: center;
        }

        &>div {
            position: absolute;
            right: 0;
            margin-top: 14px;
            width: 200px;
        }
    }
}


#klkScene {
    position: relative;
    height: 100%;
    overflow: auto;

    .step-header-con {
        position: relative;
        &::before {
            content: "";
            margin-left: 31px;
            width: 2px;
            height: 12px;
            background: #2097F3;
            display: inline-block;
            vertical-align: middle;
        }
        .stepTit {
            margin-left: 5px;
            font-size: 14px;
            font-weight: bold;
            vertical-align: middle;
        }
    }

    .policy-template {
        position: absolute;
        right: 0;
    }
}

#klkScene>div {
    // position: absolute;
    width: 100%;
    min-height: 670px
}


// /*底部按钮*/
.wizardBottom {
    width: 100%;
    position: absolute;
    bottom: 0;

    button {
        width: 100px;
    }
}

/* 可以设置不同的进入和离开动画 */
/* 设置持续时间和动画函数 */
.slide-fade-enter-active {
    transition: all .3s ease;
}

.slide-fade-leave-active {
    transition: all .3s cubic-bezier(1.0, 0.5, 0.8, 1.0);
}

.slide-fade-enter,
.slide-fade-leave-to {
    transform: translateX(10px);
    opacity: 0;
}
</style>
<template>
    <div>
        <meet-select></meet-select>
        <Card>
            <Steps :current="currentStep" class="stepDiv">
                <Step v-for="(item, index) in stepList" :title="item.title" @click.native="submitNext(index)" :key="index">
                </Step>
            </Steps>
            <div id="klkScene">
                <scene-info @submitFun="submitNext" v-if="currentStep == '0'" :step-num="currentStep">
                </scene-info>
                <policy-temp @submitFun="submitNext" v-if="currentStep == '1'" :step-num="currentStep">
                </policy-temp>
                <complete-page @submitFun="submitNext" v-if="currentStep == '2'" :step-num="currentStep">
                </complete-page>
            </div>
        </Card>
    </div>
</template>
<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
import SceneInfo from './components/sceneInfo'
import PolicyTemp from './components/policyTemp'
import CompletePage from './components/completepage'
export default {
    components: {
        MeetSelect,
        SceneInfo,
        PolicyTemp,
        CompletePage
    },
    data() {
        return {
            currentStep: 0,
            stepList: [
                //步骤标题
                { title: "场景信息" },
                { title: "策略设置" },
                { title: "场景配置" },
            ],
            step: {},
            pkid: null,
        }
    },
    mounted() {
       
    },
    methods: {
        submitNext(e) {
            if (e == "prev") {
                this.currentStep--;
            } else if (e == "next") {
                this.currentStep++;
            } else {
                this.currentStep = e
            }
            this.$store.state.sceneStepNumTemp = 0; //重置头部点击
        },
        windowSize() {
            //内容区域变化
            $('#klkScene').height($('.single-page-con').height() - 183);
            $('.wizardMain').height($('.single-page-con').height() - 290);
            $(window).resize(function () {
                $('#klkScene').height($('.single-page-con').height() - 183);
                $('.wizardMain').height($('.single-page-con').height() - 290);
            });

        },
    }

}
</script>