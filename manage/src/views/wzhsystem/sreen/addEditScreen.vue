<style lang="less">
@import "system.less";
</style>

<template>
  <!-- 添加修改前后屏模板 -->
  <div id="addEditScreen">
    <Card>
      <Steps :current="currentStep" class="stepDiv">
        <Step
          v-for="(item,index) in stepList1"
          :title="item.title"
          @on-click="submitNext(index)"
          :key="index"
        ></Step>
      </Steps>
      <div id="systemDiv">
        <template-info
          v-if="currentStep=='0'"
          @submitFun="submitNext"
          @childByValue="childByValue"
          :pkID="pkID"
          :editStep="step"
          @removeKey= 'removeKey'
          :step-num="currentStep"
        ></template-info>
        <upload-bg
                name="图片"
          v-if="currentStep=='1'"
          @submitFun="submitNext"
          @childByValue="childByValue"
          :step="step"
          :pkID="pkID"
          :step-num="currentStep"
        ></upload-bg>
        <adjust-position
          v-if="currentStep=='2'"
          @submitFun="submitNext"
          @childByValue="childByValue"
          :step="step"
          :pkID="pkID"
          :step-num="currentStep"
        ></adjust-position>
        <end-page
          v-if="currentStep=='3'"
          @submitFun="submitNext"
          @childByValue="childByValue"
          :step="step"
          :pkID="pkID"
          :step-num="currentStep"
        ></end-page>
      </div>
    </Card>
  </div>
</template>

<script>
import templateInfo from "./addEditStep/info.vue";
import uploadBg from "./addEditStep/upload.vue";
import adjustPosition from "./addEditStep/position.vue";
import endPage from "./addEditStep/end.vue";
export default {
  components: {
    templateInfo,
    uploadBg,
    adjustPosition,
    endPage
  },
  data() {
    return {
      currentStep: -1, //当前步骤
      stepList1: [
        //步骤标题
        { title: "填写模板信息" },
        { title: "上传背景" },
        { title: "调整位置" },
        { title: "完成向导" }
      ],
      step: {}, //需要提交的数据
      editStep: {},
      mode: "", //添加或者编辑模式
      pkID: "",
    };
  },
  methods: {
    submitNext(e) {
      if (e == "prev") {
        this.currentStep--;
      } else if (e == "next") {
        this.currentStep++;
      } else {
        if (this.step.noValidate && e == 3) {
          this.currentStep = 2;
          return
        }
        if (e != 1 && !this.step.backgroundimg && this.currentStep == 0 && this.pkID == "") {
          this.currentStep = 1;
          this.$store.state.systemStepNumTemp = 0; //重置头部点击
          this.$Message.error("请先选择背景图片");
          return;
        }
        if (!this.step.TempScheme && this.currentStep == 1 && e == 3) {
          this.$store.state.systemStepNumTemp = 0; //重置头部点击
          this.currentStep = 2;
          this.$Message.error("请先调整模板样式");
          return;
        }
        this.currentStep = e;
      }
      this.$store.state.systemStepNumTemp = 0; //重置头部点击
    },
    //保存每个步骤的数据
    childByValue(childValue, page) {
      // childValue就是子组件传过来的值
      // this.layoutID = childValue
      if (page == "info") {
        //证明是新增  新增一个一个赋值原因是因为不会影响其余的key值 导致在其他步骤页面中丢失数据
        if(this.pkID == ""){
          this.step.LTisdefault = childValue.LTisdefault;
          this.step.createtype = childValue.createtype;
          this.step.showelementcolll = childValue.showelementcolll;
          this.step.tempname = childValue.tempname;
          this.step.temptype = childValue.temptype;
        }else{ //证明是修改 ， 修改直接赋值即可。
          this.step = childValue;
        }
      } else if (page == "upload") {
        if(childValue.img == undefined){
          this.step.backgroundimg = childValue;
        }else{
          this.step.backgroundimg = childValue.img;
          this.step.dpiType = childValue.dpiType;
          this.step.height = childValue.height
          this.step.width = childValue.width
        }
      } else if (page == "position") {
        this.step.TempScheme = [];
        this.step.TempScheme = childValue;
      } else if (page == "uploadUrl"){
        // 设置图片访问图片地址
        this.step.uploadUrl = childValue;
      }

      // var LayoutTempDetailList=this.step.TempScheme[0].LayoutTempDetailList

      // for(var i=0;i<LayoutTempDetailList.length;i++){

        // LayoutTempDetailList[i].elestartpoint[0]=LayoutTempDetailList[i].elestartpoint[0]+10
        // LayoutTempDetailList[i].elestartpoint[1]=LayoutTempDetailList[i].elestartpoint[1]+10
      // }
      //console.log("到时候给后台的值", this.step);
      // console.log(LayoutTempDetailList)

    },
    removeKey(val){
      if (this.step.hasOwnProperty("TempScheme")) {
        delete this.step["TempScheme"];
      }
      if (this.step.hasOwnProperty("backgroundimg")) {
        delete this.step["backgroundimg"];
      }
    }
  },
  mounted() {
    //console.log(this.$route.query.id);
    //编辑时为PKid赋值
    if (this.$route.query.id !== undefined) {
      this.pkID = this.$route.query.id;
    }
    this.currentStep = 0;

    //内容区域变化
    $("#systemDiv").height($(".single-page-con").height() - 213);
    $(".systemMain").height($(".single-page-con").height() - 260);
    $(window).resize(function() {
      $("#systemDiv").height($(".single-page-con").height() - 213);
      $(".systemMain").height($(".single-page-con").height() - 260);
    });
    //步骤条点击事件
    var that = this;
    $(".ivu-steps-item").each(function(index) {
      $(this)
        .unbind()
        .bind("click", function() {
            if (that.currentStep == index) {
              return
            }
            if (that.currentStep >= index && that.currentStep != 0) {
              if (that.currentStep == 2) {
              $(".systemBottom button")
                .eq(0)
                .click();
              that.$store.state.systemStepNumTemp = index;
            }
            that.submitNext(index);
          } else {
            that.$store.state.systemStepNumTemp = index;
            $(".systemBottom button")
              .eq(1)
              .click();
          }
        });
    });
  }
};
</script>


