<template>
  <div>
    <Card shadow="" class="base-config-card" >
      <div style="height:34px;">
        <span class="base-config-name">电子白板背景图</span>
        <Button
          type="success"
          @click="openUploadModalWhiteBoard"
          style="float:right;width:100px;"
        >上传电子白板
        </Button>
      </div>
      <div style="width:100%;">
        <img v-if="logoDisplay" :src="imgSrcWhiteBoard" :onerror="noImg" style="margin:0 auto;display: block;width: 10%">
      </div>
    </Card>

    <!--上传电子白板背景图-->
    <Modal :mask-closable="false"
           v-model.trim="whiteBoardModal"
           width="460"
           class-name="vertical-center-modal"
    >
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="information-circled"></Icon>
        <span>上传电子白板背景图</span>
      </p>
      <p style="margin-bottom: 10px;font-weight: bold;text-align: center">请上传宽度和高度为1920*1080的图片</p>
      <upload-files
        ref="uploadWhiteBoard"
        name="图片"
        :formatArr="[4]"
        :multiple="false"
        @beforeUpload="beforeUploadWhiteBoard"
        :fileWidth="fileWidthWhiteBoard"
        :fileHeight="fileHeightWhiteBoard"
        :editData="editDataWhiteBoard"
        @onRemove="editRembeFileWhiteBoard"
        :max-size="2048"
      ></upload-files>
      <div slot="footer">
        <Button type="text" @click="whiteBoardModal=false">取消</Button>
        <Button type="primary" :loading="loadingWhiteBoard" @click="confirmUploadWhiteBoard">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
  import UploadFiles from '@/components/upload-files/upload-files';
  export default {
    name: "WhiteBoardConfig",
    components: {
      UploadFiles
    },
    data() {
      return {
        imgSrcWhiteBoard:null, // 图片地址
        uploadFileWhiteBoard:null,//文件对向
        loadingWhiteBoard:false,//
        editDataWhiteBoard: {},
        fileWidthWhiteBoard: 300,
        fileHeightWhiteBoard: 10,
        whiteBoardModal:false,// 电子白板模态框
        logoDisplay:false,
        noImg:'this.src=""',
      }
    },
    props: {
      isHead: {
        type: Boolean,
        default: false
      }
    },
    methods: {
      //-------------------电子白板------------------------
      // --------- 客户端logo上传部分 ----------
      checkedImgWidthHeight(file, whenReady) {
        let reader = new FileReader;
        reader.onload = function (evt) {
          let image = new Image();
          image.onload = function () {
            let width = this.width;
            let height = this.height;
            //待加载完成后，再回调；
            if (whenReady) whenReady(width, height);
          };
          image.src = evt.target.result;
        };
        reader.readAsDataURL(file);
      },
      beforeUploadWhiteBoard(file) {
        let that = this;
        this.checkedImgWidthHeight(file, function (width, height) {
          console.log(width,width == 1080)
          console.log(height,height == 1080)
          if (!(width == 1920 && height == 1080)) {
            that.$Message.warning('请上传宽度和高度为1920*1080的图片！');
            that.$refs.uploadWhiteBoard.clearFiles();
          } else {
            that.uploadFileWhiteBoard = file;
            that.fileWidthWhiteBoard = width;
            if(height>200){
              that.fileHeightWhiteBoard = 160;
            }else{
              that.fileHeightWhiteBoard = height;
            }


            console.log(height)
          }
        })
      },
      editRembeFileWhiteBoard() {
        this.editDataWhiteBoard = {};
        this.uploadFileWhiteBoard = null;
      },
      openUploadModalWhiteBoard() {
        this.whiteBoardModal = true;
        this.$refs.uploadWhiteBoard.clearFiles();
        this.loadingWhiteBoard = false;
      },
      confirmUploadWhiteBoard() {
        let that = this;
        if (this.uploadFileWhiteBoard != null) {
          this.loadingWhiteBoard = true;
          let formData = new FormData();
          formData.append("file", this.uploadFileWhiteBoard);
          this.$app.post("/whiteBoard/upload?r=" + Math.random(), formData)
            .then(res => {
              if (res.data.code == 0) {
                this.logoDisplay = true;
                this.imgSrcWhiteBoard = res.data.data.uploadUrl + res.data.data.logo;
                this.$Message.success("上传成功！");
                that.whiteBoardModal = false;
              } else {
                this.logoDisplay = false;
                this.$Message.warning(res.data.msg);
                that.whiteBoardModal = false;
              }

            });
        } else if (this.uploadFileWhiteBoard == null && Object.keys(this.editDataWhiteBoard).length > 0) {
          this.whiteBoardModal = false;
        } else {
          this.$Message.warning("请先选择要上传的文件！");
        }
        this.loadingWhiteBoard = false;
      },
      getWhiteBoardBG(){
        // 客户端logo
        this.$app.post("/whiteBoard/getWhiteBoard").then(res => {
          if(res.data.code == 0){
            let url = res.data.data.logo;
            if(url != ""){
              this.logoDisplay = true;
              this.imgSrcWhiteBoard = res.data.data.uploadUrl + url + "?r=" + Math.random();
            }
          }
        });
      },
    },
    created() {
      this.getWhiteBoardBG();
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
