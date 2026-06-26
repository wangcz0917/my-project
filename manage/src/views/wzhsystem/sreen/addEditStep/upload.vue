<style lang="less" scoped>
.step-div{
  height: calc(100% - 50px);
  overflow: auto;
}
</style>
<template>
  <div class="step-div">
    <div class="systemMain">
      <upload-files
              name="图片"
        :formatArr="[4]"
        ref="upload"
        @beforeUpload="handleUpload"
        :boxHeight="510"
        :fileWidth="661"
        :fileHeight="490"
        @onRemove="onRemove"
        :max-size="1024"
        :isScreen="true"
        :editData="imgData"
        :isOnRemove="isOnRemove"
        :isLargeImg="true"
      ></upload-files>
      <div class="systemBottom">
        <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
        <Button @click="handleSubmit('next')" style="float:right;" type="primary">下一步</Button>
      </div>
    </div>
  </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";
export default {
  props: {
    stepNum: {
      type: Number
    },
    layoutID: {
      type: String
    },
    step: {
      type: Object
    },
    pkID: String
  },
  components: {
    UploadFiles
  },
  data() {
    return {
      previewImg: "",
      // actionURL:ajaxUrl + "/file/uploadystemLayoutTemplateIco",
      datumInfos: new Array(),
      waitUploadFile: null,
      isEdit: false,
      isError: false,
      imgSrc: "",
      backSrc: "",
      imgData: {name: '', src: ""},
      isOnRemove:false, //是否为png图片
    };
  },
  methods: {
    handleSubmit(num) {
      let stepTemp = this.$store.state.systemStepNumTemp;

      if (num == "next") {
        this.saveTemplateBackground();
      } else {
        //事件监听到父级执行
        //that.$emit("submitFun",stepTemp);
        if (stepTemp > this.stepNum) {
          this.$emit("submitFun", stepTemp);
        } else {
          //事件监听到父级执行
          this.$emit("submitFun", num);
        }
      }
    },

    //文件上传回调
    uploadBack(res) {
      //console.log("上传成功回调");
      // if(res.code == 1){
      //     this.$Message.error(res.msg);
      // }else{

      //     this.datumInfos.push(res.data);

      //     this.saveTemplateBackground();
      // }
    },
    handleUpload(file) {
      if (file.type !== "image/png") {
        this.$Message.error(`只支持png格式的图片文件`);
        this.imgData = {name: '', src: ""};
        this.isOnRemove = !this.isOnRemove
      } else {
        //预览图片
        this.backSrc = "";
        this.waitUploadFile = file;
        return false;
      }
    },
    limitImg(img){
      if (img.height > img.width) {
        this.$Message.error("图片高度不能大于宽度");
        this.$store.commit('changeShowLoading', {status:false,text:""}); // 显示加载
        return false
      } else if ((img.width < 500) && this.step.temptype != 3) {
        this.$Message.error("图片宽度不能小于500px");
        this.$store.commit('changeShowLoading', {status:false,text:""}); // 显示加载
        return false
      } else if ((img.width < 960) && this.step.temptype == 3) { //大屏图片背景最低960px
        this.$Message.error("大屏图片宽度不能小于960px");
        this.$store.commit('changeShowLoading', {status:false,text:""}); // 显示加载
        return false
      } else{
        return true
      }
    },
    //删除模板数据
    onRemove() {
      this.waitUploadFile = null;
      this.backSrc = "";
      this.step.backgroundimg = "";
      if (this.step.TempScheme) {
        delete this.step.TempScheme
      }
    },
    //保存模板背景图片
    saveTemplateBackground() {
      let stepTemp = this.$store.state.systemStepNumTemp;
      if (this.backSrc != "") {
        let img = new Image()
        img.src = this.step.uploadUrl + this.backSrc
        img.onload = ()=>{
          this.step.height = img.height
          this.step.width = img.width
          if (stepTemp > this.stepNum) {
            this.$emit("submitFun", stepTemp);
          } else {
            //事件监听到父级执行
            this.$emit("submitFun", "next");
          }
          this.$emit("childByValue", this.backSrc, "upload");
          this.$emit("childByValue", this.step.uploadUrl, "uploadUrl");
        }
      } else {
        if (this.waitUploadFile == null) {
          this.$Message.error("请先选择背景图片");
          return;
        }
        this.$store.commit('changeShowLoading', {status:true,text:"图片上传中"}); // 显示加载
        let formData = new FormData();
        formData.append("imgfile", this.waitUploadFile);
        formData.append("TempType", parseInt(this.step.temptype));
        // //console.log(obj);
        this.$app.post("/sreen/UpImg", formData).then(res => {
          if (res.data.code == 0) {
            let data = res.data.data;
            let img = new Image()
            img.src = data.uploadUrl + data.img
            img.onload = ()=> {
              if (this.limitImg(img)) {
                this.$emit("childByValue", data, "upload");
                this.$emit("childByValue", data.uploadUrl, "uploadUrl");
                this.$store.commit('changeShowLoading', {status:false,text:""}); // 显示加载
                //事件监听到父级执行
                if (stepTemp > this.stepNum) {
                  this.$emit("submitFun", stepTemp);
                } else {
                  //事件监听到父级执行
                  this.$emit("submitFun", "next");
                }
              }
            }
          } else {
            this.$Message.error("上传失败，请检查网络或稍后再试");
            this.$store.commit('changeShowLoading', {status:false,text:""}); // 显示加载
          }
        });
      }
    }
  },
  watch: {
    pkID(val) {
      //console.log("图片上传", val);
    }
  },
  mounted() {
    if (this.step.hasOwnProperty("backgroundimg")) {
      this.imgData = {name: '', src: this.step.uploadUrl + this.step.backgroundimg};
    }
    if (this.pkID !== "") {
      this.$app
        .post("/sreen/getLayoutTempAllByTempId", {
          layoutID: this.pkID
        })
        .then(res => {
          if (res.data.code == 0) {
            let backgroundimg = res.data.data.backgroundimg;
            this.imgData = {name: '', src: res.data.data.uploadUrl + backgroundimg};
            this.backSrc = backgroundimg;
          } else {
            this.$Message.error("请求失败，请联系管理员");
          }
        });
    } else {
      if (this.step.hasOwnProperty("backgroundimg")) {
        this.imgData = {name: '', src: this.step.backgroundimg};
        this.backSrc = this.step.backgroundimg;
      }
    }

    // if (this.layoutID != 0){
    //     this.$app.post("/sreen/get",{"layoutID":this.layoutID}).then(res => {
    //         if(res.data.code == 0) {
    //             if (res.data.data.path !="") {
    //                 this.datumInfos = new Array();
    //                 this.isEdit = true;
    //                 this.previewImg = ajaxUrl + res.data.data.path;
    //             }
    //         }
    //     });
    // }
  }
};
</script>
