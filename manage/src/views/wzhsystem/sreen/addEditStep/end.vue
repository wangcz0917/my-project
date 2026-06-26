<style lang="less">
.green {
  color: #69aa46;
  text-align: center;
  font-size: 22px;
}
.back {
  text-align: center;
  font-size: 14px;
}
</style>

<template>
  <div class="step-div">
    <div class="systemMain">
      <div id>
        <h3 class="green">您的模板已设置成功，点击"完成"进行确认!</h3>
        <p class="back">返回前后屏模板列表进行查看！</p>
      </div>
      <div class="systemBottom">
        <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
        <Button :loading="endLoading" @click="gotoEnd" style="float:right;" type="primary">完成</Button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    stepNum: Number,
    step: Object,
    pkID: String
  },
  data() {
    return {
      endLoading:false,
    };
  },
  methods: {
    handleSubmit(num) {
      //事件监听到父级执行
      let stepTemp = this.$store.state.systemStepNumTemp;

      if (stepTemp > this.stepNum) {
        //事件监听到父级执行
        this.$emit("submitFun", stepTemp);
      } else {
        //事件监听到父级执行
        this.$emit("submitFun", num);
      }
    },
    gotoEnd() {
      if(this.endLoading){
        return
      }
      this.step.showelementcolll = this.step.showelementcolll.reduce(function(
        prev,
        next
      ) {
        return parseInt(prev) + parseInt(next); //本次的返回值会变为下一次循环的Prev  数组求和
      });
      // 计算与真实照片的比例
      let proportionWidth = this.step.width / this.step.imgWidth
      let proportionHeight = this.step.height / this.step.imgHeight
      // 加上空白区域的left、top值
      this.step.TempScheme.forEach(item => {
        item.LayoutTempDetailList.map((list)=>{
          list.elestartpoint = parseInt(parseInt(list.elestartpoint.split(',')[0]) + parseInt(10 * proportionWidth)) + ',' + parseInt(parseInt(list.elestartpoint.split(',')[1]) + parseInt(10 * proportionHeight))
        })
      });
      this.endLoading=true
      this.$app.post("sreen/addOrEditSreen", this.step).then(res => {
        //console.log("请求成功返回", res);
        if(res.data.code != 0){
          this.$Message.error(res.data.msg)
        }
        this.endLoading=false
        this.$router.push({
          name: "system-sreen"
        });
     
      }).catch(ero =>{this.endLoading=false});
    }
  },
  mounted() {
    if (this.pkID != "") {
      //console.log(this.step);
    }
  }
};
</script>
