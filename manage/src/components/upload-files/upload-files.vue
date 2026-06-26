<template>
  <div id="uploadFiles">
    <Upload
      :action="url"
      :multiple="multiple"
      :data="extraData"
      type="drag"
      :before-upload="beforeUpload"
      :on-success="onSuccess"
      :show-upload-list="false"
      ref="uploadFiles"
      :on-format-error="handleFormatError"
      name="name"
      :accept="accept"
      :format="format"
      :default-file-list="defaultList"
    >
      <div v-if="isShowPreview">
        <div
          class="uploadBox"
          style="width:100%"
          :style="{'height':boxHeight+'px'}"
          v-if="fileDatas.length<=0"
        >
          <Icon type="ios-cloud-upload" size="52" style="color: #3399ff"></Icon>
          <p>
            请上传{{name}}文件
            <span v-if="maxSize<40960">(最大{{ultimatelyMax}}MB）</span>
          </p>
        </div>
        <!-- 图片 -->
        <!-- :style="initial ? {'height':fileHeight + 58 + 'px'} : {'height':fileHeight + 10 + 'px'}" -->
        <div style="width:100%" class="fileBox"  v-else>
          <div
            class="fileBoxOne"
            :class="initial ? 'initialClass':'changeClass'"
            :style="isLargeImg? 'height: 490px;':'height: 130px;'"
            @click.stop
            v-for="(item,index) in fileDatas"
            :key="index"
          >
            <div
              class="fileBoxImg"
              :style="isScreen ?'' : {'justify-content':'start'}"
              v-if="item.src&&(item.src.indexOf('data:image/png;base64,')===0||item.src.indexOf('blob')===0||item.src.toLowerCase().indexOf('jpg')===item.src.length-3||item.src.toLowerCase().indexOf('png')===item.src.length-3||item.src.toLowerCase().indexOf('bmp')===item.src.length-3)"
            >
              <img
                :src="getImgSrc(item)"
                :onerror="defaultImg"
              >
              <div class="fileBoxOneName">
                <p v-if="item.name.length<8">{{item.name}}</p>
                <p
                  v-else
                  :title="item.name"
                >{{item.name.substring(0,8)+'...'+item.name.split('.')[item.name.split('.').length-1]}}</p>
              </div>
              <div class="fileBoxOneClose" @click="delImg($event,index,item)">
                <Icon type="close-round" color="red" size="18"/>
              </div>
            </div>
            <div class="fileBoxFiles" v-else>
              <img
                :src="getImgSrc(item)"
                alt
              >
              <!-- <Tooltip :content="item.name" placement="top" transfer style="display:block"> -->
              <div v-if="item.name">
                <p v-if="item.name.length<5">{{item.name}}</p>
                <p
                  v-else
                  :title="item.name"
                >{{item.name.substring(0,5)+'...'+item.name.split('.')[item.name.split('.').length-1]}}</p>
              </div>
              <!-- </Tooltip> -->
              <div class="fileBoxOneClose" @click="delImg($event,index,item)">
                <Icon type="close-round" color="red" size="18"/>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Upload>
    <div class="custom-upload-list" v-if="fileDatas.length > 0 && isShowFileList && $misc.getSecrecySystem()">
      <div v-for="(file, index) in fileDatas" :key="index" class="file-item">
        <div class="file-info">
          <Select :disabled="file.isDisabled" @on-change="changeFileLevel" transfer v-model="file.encryptLevel" style="width:70px;margin-right: 15px;">
            <Option 
              v-for="item,index in encryptLevelList" 
              :value="item.optionValue"
              :key="index" 
              :disabled="item.isDisabled" 
              :label="item.optionName"
            >
              {{ item.optionName }}
            </Option>
          </Select>
          <span>{{ file.name }}</span>
        </div>
      </div>
    </div>
  </div>
</template>
<script>
export default {
  data() {
    return {
      fileDatas: [],
      defaultImg: 'this.src="' + require("../../images/errorImg.png") + '"',
      allFileFormats: [],
      format: [],
      accept: "",
      ultimatelyMax: "", //上传文件的格式大小
      supportImgFormats: ['jpg','png','bmp','gif'],
    };
  },
  props: {
    isShowFileList:{
      type: Boolean,
      default: false
    },
    name: {
      type: String,
      default: ""
    },
    url: {
      type: String,
      default: ""
    }, //路径
    multiple: {
      type: Boolean,
      default: false
    }, //是否多选
    // accept: {
    //   type: String,
    //   default:
    //     ".docx,.pptx,.doc,.ppt,.png,.mp4,.jpg,.gif,.xls,.xlsx,.pdf,.OTHER,.bmp"
    // }, //接受上传的文件类型 string
    // format: {
    //   type: Array,
    //   default: () => [
    //     "docx",
    //     "pptx",
    //     "doc",
    //     "ppt",
    //     "png",
    //     "mp4",
    //     "jpg",
    //     "gif",
    //     "xls",
    //     "xlsx",
    //     "pdf",
    //     "OTHER",
    //     "bmp"
    //   ]
    // },
    extraData: {
      type: Object,
      default: () => {}
    }, //额外参数
    //编辑时的数据
    editData: {
      type: Object,
      default: () => {}
    },
    maxSize: {
      type: Number,
      default: 1000000
    },
    //最外层Box的高度
    boxHeight: {
      type: Number,
      default: 200
    },
    //每个FilesBox的宽高
    fileWidth: {
      type: Number,
      default: 127
    },
    fileHeight: {
      type: Number,
      default: 130
    },
    initial: {
      type: Boolean,
      default: false
    },
    isScreen:{
      type: Boolean,
      default: false
    },
    formatArr: {
      type: Array,
      default: () => [1, 2, 3, 4, 5]
    },
    defaultList:{
      type: Array,
      default: () => []
    },
    isOnRemove: {
      type:Boolean,
      default:true,
    },
    // 前后屏图片展示
    isLargeImg: {
      type: Boolean,
      default: false
    },
    // 是否加载赋值defaultList
    isInitDefaultList:{
      type: Boolean,
      default: true
    },
    // 一个页面多次使用组件时，不去多次调用文件限制接口
    isNotRequest:{
      type: Boolean,
      default: true
    },
    // 一个页面多次使用组件时，外部传入限制文件格式接口
    formatData:{
      type: Object,
      default: () => {}
    },
    // 是否预览上传的文件
    isShowPreview:{
      type: Boolean,
      default: true,
    },
    encryptLevelList:{
      type: Array,
      default: () => []
    },
    // 是否直接去除文件名包含资料等级的文件
    isRemoveFile:{
      type: Boolean,
      default: false,
    },
    
  },
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  watch: {
    //当编辑数据有时push到里面显示内容
    editData: {
      immediate: true, // 很重要！！
      handler(val) {
        if (
          val.src == "" ||
          val.src == undefined ||
          val.src.indexOf("undefined") >= 0
        ) {
          // this.fileDatas = [];
          return;
        } else {
          if (val.src.indexOf("http") == -1 && val.src.indexOf("data:image/png;base64,") == -1) {
            val.src =  this.userImgUrl + val.src;
          }
        }
        if (this.multiple) {
          this.fileDatas = [];
          this.fileDatas.push(val);
        } else {
          this.fileDatas = [];
          this.fileDatas.push(val);
        }
      }

    },
    formatArr: {
      immediate: true, // 很重要！！
      deep:true,
      handler(val, oldVal) {
        if (JSON.stringify(val) != JSON.stringify(oldVal)) {
          this.askFormat(val);
        }
      }
    },
    isOnRemove: {
      deep:true,
      handler(val, oldVal) {
        this.delImg(false,0)
      }
    },
    formatData: {
      immediate: true, // 很重要！！
      deep:true,
      handler(val, oldVal) {
        if (this.formatData && this.formatData.format) {
          this.format = this.formatData.format.split(",");
          this.accept = this.formatData.accept;
        }
      }
    }
  },
  methods: {
    getImgSrc(item) {
      try {
        if (item.name !== undefined) {
          //图片直接显示
          if (
            item.src !== undefined &&
            (item.src.indexOf("blob") !== -1 ||
              item.src.indexOf("Navigation") !== -1 ||
              item.src.indexOf("data:image/png;base64,") != -1)
          ) {

            return item.src;
          } else {
            //判断文件格式
            let name =
              item.src && item.src.indexOf(".") !== -1 ? item.src : item.name;
            let suffix = name.split(".")[name.split(".").length - 1].toLocaleLowerCase();
            if (this.supportImgFormats.indexOf(suffix.toLowerCase()) != -1) {
              var imgUrl = item.src?item.src:item.url;
              return imgUrl;
            } else {
              return require("../../images/index/" + suffix + ".png");
            }
          }
        }
      } catch (e) {
        //未知文件
        return require("../../images/file.png");
      }
    },
    getFileType(filePath) {
      var startIndex = filePath.lastIndexOf(".");
      if (startIndex != -1)
        return filePath
          .substring(startIndex + 1, filePath.length)
          .toLowerCase();
      else return "";
    },
    // 设置文件等级
    setFlieLevel(obj){
      // 是否直接去除文件名包含资料等级的文件
      if (this.isRemoveFile) {
        let allEncryptLevelList = JSON.parse(JSON.stringify(this.$store.state.app.allEncryptLevelList));

        for (let index = 0; index < allEncryptLevelList.length; index++) {
          // 文件名是否包含资料等级
          if (obj.name.indexOf(allEncryptLevelList[index].optionName) != -1) {
            this.$Message.warning({
              content: "文件包含密级，已移除",
              duration: 3,
            });
            return false;
          }
        }
      }

      if (this.isShowFileList) {
        try {
          let allEncryptLevelList = JSON.parse(JSON.stringify(this.$store.state.app.allEncryptLevelList));

          allEncryptLevelList.map((item)=>{
            // 文件名是否包含资料等级
            if (obj.name.indexOf(item.optionName) != -1) {
              obj.isExceedLevel = 1;
            }
          })
          obj.encryptLevel = this.encryptLevelList.find(item => item.isDisabled == false).optionValue;
          this.encryptLevelList.map((item)=>{
            // 是否未禁选,以及文件名是否包含资料等级
            if (!item.isDisabled && obj.name.indexOf(item.optionName) != -1) {
              obj.encryptLevel = item.optionValue;
              obj.isDisabled = true;
              obj.isExceedLevel = 2;
            }
          })

          if (obj.isExceedLevel == 1) {
            let text = "文件包含密级，已移除";
            if (this.$misc.getSecrecySystem()) {
              text = "文件密级已超出当前会议密级，已移除";
            }
            this.$Message.warning({
              content: text,
              duration: 3,
            });
            return false;
          }

          return true;

        } catch (error) {
          
        }
      } else{
        return true;
      }
    },
    beforeUpload(file) {
      if(this.format.indexOf(this.getFileType(file.name)) == -1){
         this.$Message.error("暂不支持此格式");
         return true;
      }
      // if(file.size>this.maxSize*1024){
      //   this.$Message.error(`只支持上传${this.maxSize}kB以下的文件`);
      //   return true;
      // }
      if(file.name.length>100){
        this.$Message.warning({
          content: "文件名超过100个字符，已移除",
          duration: 3,
        });
        return false;
      }
      if (this.multiple) {
        if (file.type.indexOf("image") > -1) {
          //证明是img文件
          let [imgSrc, imgName] = [window.URL.createObjectURL(file), file.name];
          let obj = {
            src: imgSrc,
            name: imgName
          };
          
          if (!this.setFlieLevel(obj)) {
            return false;
          }
            this.fileDatas.push(obj);
        } else {
          let fileObj = {
            name: file.name
          };

          if (!this.setFlieLevel(fileObj)) {
            return false;
          }
          this.fileDatas.push(fileObj);
        }
      } else {
        if (file.type.indexOf("image") > -1) {
          let [imgSrc, imgName] = [window.URL.createObjectURL(file), file.name];
          let obj = {
            src: imgSrc,
            name: imgName
          };
          this.fileDatas = [];
          
          if (!this.setFlieLevel(obj)) {
            return false;
          }
          this.fileDatas.push(obj);
        } else {
          let fileObj = {
            name: file.name
          };
          this.fileDatas = [];
          if (!this.setFlieLevel(fileObj)) {
            return false;
          }
          this.fileDatas.push(fileObj);
        }
      }
      this.$emit("beforeUpload", file , this.fileDatas);
      // this.$emit("beforeUpload", $event ,this.fileDatas );
      return false;
    },
    changeFileLevel(){
      this.$emit("changeFileLevel", this.fileDatas);
    },
    askFormat(val) {
      // format和accept有数据时不请求
      if(this.format.length == 0 || this.accept.length == 0){
        if (this.isNotRequest) {
          this.$app.post("/file/getFileFormatsByModel", val).then(res => {
            if (res.data.code == 0) {
              this.format = res.data.data.format.split(",");
              ////console.log(this.format)
              this.accept = res.data.data.accept;
            }
          });
        }
      }
    },
    askSize() {
      this.$app.post("/file/getAllFileFormats").then(res => {
        if (res.data.code == 0) {
          this.allFileFormats = res.data.data; //所有文件格式的大小;
        }
      });
    },
    onSuccess(res) {
      this.$emit("onSuccess", res);
    },
    delImg(e, i, item) {
      if (e) {
      e.stopPropagation();
      }
      this.fileDatas.splice(i, 1);
      this.$emit("onRemove", i, item);
    },
    delImg1(i) {
      this.fileDatas.splice(i, 1);
    },
    // 清空资料
    clearFiles() {
      this.fileDatas = [];
    },
    //上传文件
    postFiles(file) {
      ////console.log(file, this.$refs.uploadFiles);
      this.$refs.uploadFiles.post(file);
    },
    //验证是否是图片格式
    valudateImgUrl(url) {
      return url.match(/\.(jpeg|jpg|gif|bmp|png)$/) != null;
    },
    //上传文件超出大小
    handleMaxSize(file) {
      this.$emit("on-exceeded-size", file);
    },
    handleFormatError(file) {
      this.$emit("on-format-error", file);
    },
    // 重新加载页面图片（根据数据）
    loadfiles(files){
      this.fileDatas=files
    }
  },
  mounted() {
    //得到限制的大小
    let maxSize = this.maxSize;
    //KB转换成MB
    maxSize = Number(maxSize / 1024);
    //保留两位小数
    let max = maxSize.toFixed(2);
    //以“.”截取保留的值，用于去零 如：5.00MB 则显示为5MB; 如：5.21MB 则显示为5.21MB
    let maxArray = max.split(".");
    //"."的右边的值
    let maxSplit = maxArray[1] * 1;
    //声明一个最终的值变量
    let ultimatelyMax;
    //判断右边的值是否大于等于零
    if (maxSplit <= 0) {
      //大于等于零则只显示左边的值
      ultimatelyMax = maxArray[0];
    } else {
      //否则显示全部保留两位的值
      ultimatelyMax = max;
    }
    //得到最终的值赋值给全局变量
    this.ultimatelyMax = ultimatelyMax;
    // this.askSize();
    if (this.isInitDefaultList) {
      this.fileDatas = this.defaultList
    }
  },
  created() {
    
  },
};
</script>
<style lang="less" scoped>
@import url("./upload-files");

.custom-upload-list {
  margin-top: 15px;
  border: 1px dashed #dcdee2;
  border-radius: 4px;
  padding: 10px;
}

.file-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.file-item:last-child {
  border-bottom: none;
}

.file-info {
  display: flex;
  align-items: center;
}
</style>
