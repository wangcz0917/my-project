<template>
  <div>
    <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">LOGO配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">LOGO配置</p>
    </Card>
  </Card>

    <!--上传logo弹框-->
    <Modal :mask-closable="false"
           v-model.trim="uploadModal"
           width="450"
           class-name="vertical-center-modal"
    >
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="information-circled"></Icon>
        <span>上传客户端LOGO</span>
      </p>
      <p v-if="!option.img" style="margin-bottom: 10px;font-weight: bold;text-align: center">请上传宽高在500px以内的图片</p>
      <p v-if="option.img" style="margin-bottom: 10px;font-weight: bold;text-align: center">拖动或鼠标滚轮调整位置及缩放大小以截取显示部分</p>
      <upload-files
        ref="upload"
        name="图片"
        :formatArr="[4]"
        :multiple="false"
        @beforeUpload="beforeUpload"
        :fileWidth="fileWidth"
        :fileHeight="fileHeight"
        :editData="editData"
        @onRemove="editRembeFile"
        :max-size="512"
      ></upload-files>
      <div :class="[ activeCropper?'cropper-content-common':'cropper-content-active']" v-if="isCropperDiv" @click="activeCropperClick">
        <div class="cropper-content">
          <div class="cropper" style="text-align:center;height: 200px;">
            <vue-cropper
              ref="cropper"
              :img="option.img"
              :outputSize="option.size"
              :outputType="option.outputType"
              :info="true"
              :full="option.full"
              :canMove="option.canMove"
              :canMoveBox="option.canMoveBox"
              :original="option.original"
              :autoCrop="option.autoCrop"
              :fixedBox="option.fixedBox"
              :fixed="option.fixed"
              :fixedNumber="option.fixedNumber"
              :cropmove="option.cropmove"
              :zoomable="option.zoomable"
              :cropBoxResizable="option.cropBoxResizable"
              :minCanvasWidth="option.minCanvasWidth"
              :minCanvasHeight="option.minCanvasHeight"
              :minCropBoxWidth="option.minCropBoxWidth"
              :minCropBoxHight="option.minCropBoxHeight"
              :background="option.background"
              :canScale="option.canScale"
              :autoCropWidth="option.autoCropWidth"
              :autoCropHeight="option.autoCropHeight"
              infoTrue
              mode
            ></vue-cropper>
          </div>
        </div>
      </div>
      <div slot="footer">
        <Button @click="uploadModal = false">取消</Button>
        <Button type="primary" @click="finish">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
  import UploadFiles from '@/components/upload-files/upload-files';
  import {VueCropper} from 'vue-cropper';
  export default {
    name: "Config",
    components: {
      UploadFiles,
      VueCropper
    },
    computed: {
      userImgUrl() {
        return this.$store.state.app.userImgUrl;
      },
    },
    data() {
      return {
        isCropperDiv:false,
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 组织id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "LOGO配置",// 配置名称
          configValue: "",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },

        logoDisplay:false,
        imgSrc: "",
        uploadModal: false,
        uploadFile: "",
        fileWidth: 300,
        fileHeight: 80,
        editData: {},
        // 样式显示
        activeCropper: true,
        option: {
          img: "",
          outputSize: 1,            //剪切后的图片质量（0.1-1）
          full: false,              //输出原图比例截图 props名full
          outputType: "png",        // 导出文件格式
          canMove: true,            // 画布移动
          cropmove: false,
          original: false,
          centerBoxL: false,        // 截图框是否限制在图片内
          height: true,
          mode: 'cover',            // 图片默认渲染方式
          maxImgSize: 600,          // 限制图片最大的宽度和高度
          infoTrue: true,           // 展示真实的宽高
          canMoveBox: false,        // 截图框是否允许拖动
          canScale: true,           // 滚动缩放
          autoCrop: true,           // 生成默认截图框
          autoCropWidth: 300,       // 生成默认截图框宽度
          autoCropHeight: 80,       // 生成默认截图框宽度
          fixedBox: true,           // 固定截图框大小，不可改变
          minCanvasWidth: 320,      // 最小画布宽度
          minCanvasHeight: 100,     // 最小画布高度
          background: false,        // 显示网格背景
          cropBoxResizable: false,  // 可调整大小的
          zoomable: true,           // 可缩放的
          fixed: true,              // 宽高固定比
          maxImgSize: 3000,         // 图片最大像素
          fixedNumber: [300, 85],   // 截图大小
        },
      }
    },
    props: {
    },
    watch: {
      "uploadModal": function(val) {
        if(!val) {
          document.getElementById('uploadFiles').style.display="block";
          this.isCropperDiv = false;
        }
      }
    },
    methods: {
      // 点击编辑
      changEdit(){
        this.getLogo();
      },
      // --------- 客户端logo上传部分 ----------
      beforeUpload(file) {
        let that = this;
        this.checkedImgWidthHeight(file, function (width, height) {
          if (width > 510 || height > 510) {
            that.$Message.warning('请上传宽度和高度在500px以内的图片！');
            that.$refs.upload.clearFiles();
          } else {
            that.uploadFile = file;
            that.fileWidth = width;
            that.fileHeight = height;
            document.getElementById('uploadFiles').style.display="none";
            // document.getElementById('cropperDiv').style.display="flex";
            that.isCropperDiv = true;
          }
        })
      },
      editRembeFile() {
        this.editData = {};
        this.uploadFile = null;
      },
      checkedImgWidthHeight(file, whenReady) {
        let reader = new FileReader;
        const that = this;
        reader.onload = function (evt) {
          let image = new Image();
          image.onload = function () {
            let width = this.width;
            let height = this.height;
            //待加载完成后，再回调
            if (whenReady) whenReady(width, height);
          };
          image.src = evt.target.result;
          let str = image.src.toString();
          that.option.img = str;
        };
        reader.readAsDataURL(file);
      },
      openUploadModal() {
        this.option.img="";
        this.uploadModal = true;
        this.$refs.upload.clearFiles();
      },
      confirmUpload(data) {
        if(data) {
          this.UploadFiles=data;
        }
        if (this.uploadFile != null) {
          let formData = new FormData();
          formData.append("businessType", this.boardroomConfiguration.businessType);
          formData.append("configNo", this.boardroomConfiguration.configNo);
          formData.append("businessId", this.boardroomConfiguration.businessId);
          formData.append("file", data);

          this.$app.post("/paramBusiness/uploadConfigFile", formData).then(res => {
            // 判断获取数据是否成功
            if (res.data.code == 0) {
              this.logoDisplay = true;
              this.imgSrc = res.data.data.fileUrl;
              this.$Message.success("上传成功！");
            } else {
              this.logoDisplay = false;
              this.$Message.warning(res.data.msg);
            }
            this.uploadModal = false;
          });
        } else if (this.uploadFile == null && Object.keys(this.editData).length > 0) {
          this.uploadModal = false;
        } else {
          this.$Message.warning("请先选择要上传的文件！");
        }
      },
      getLogo(){
        // 客户端logo
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if(res.data.code == 0){

            if (res.data.data) {
              if(res.data.data.configValue){
                this.logoDisplay = true;
                this.imgSrc = this.userImgUrl + res.data.data.configValue;
                this.editData = {
                  name:"",
                  src: this.imgSrc,
                };
              }
            }

            this.uploadModal = true;
          }
        });
      },
      // 确认截图
      finish() {
        const that = this;
        if(this.option.img){
          this.$refs.cropper.getCropBlob(data => {
            let reader = new window.FileReader();
            reader.readAsDataURL(data);
            reader.onloadend = function() {
                let dataFile = reader.result;
                let arr = dataFile.split(','), type = arr[0].match(/:(.*?);/)[1], bstr = atob(arr[1]), n = bstr.length, u8arr = new Uint8Array(n);
                while(n--) {
                  u8arr[n] = bstr.charCodeAt(n)
                }
                let files = new File([u8arr], 'logo.png', {type});
                that.confirmUpload(files);
            }
            this.$refs.cropper.stopCrop()
          });
        }
        else{
          this.$Message.warning("请先选择要上传的文件！");
        }
      },
      // 点击修改样式
      activeCropperClick() {
        this.activeCropper = !this.activeCropper;
      }
    },
    created() {
    },
    mounted() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.tenant_logo_config;
      // 提前赋值display属性，防止后面属性赋值失败导致样式问题
      document.getElementById('uploadFiles').style.display="block";
    }
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
