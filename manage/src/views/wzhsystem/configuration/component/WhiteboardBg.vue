<template>
  <div>
    <Card :shadow="false" :bordered="false" :dis-hover="true">
      <Card class="cardCon">
        <p slot="title">电子白板背景图</p>
        <div slot="extra" class="extra" >
          <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
        </div>
        <p class="cardTitle">电子白板背景图配置</p>
      </Card>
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
        <Button type="primary" @click="confirmUploadWhiteBoard">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
  import UploadFiles from '@/components/upload-files/upload-files';
  export default {
    name: "WhiteboardBg",
    components: {
      UploadFiles,
    },
    computed: {
      userImgUrl() {
        return this.$store.state.app.userImgUrl;
      },
    },
    data() {
      return {
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 组织id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "电子白板背景图",// 配置名称
          configValue: "",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },

        imgSrcWhiteBoard:null, // 图片地址
        uploadFileWhiteBoard:null,//文件对向
        editDataWhiteBoard: {},
        fileWidthWhiteBoard: 300,
        fileHeightWhiteBoard: 10,
        whiteBoardModal:false,// 电子白板模态框
      }
    },
    props: {
    },
    watch: {

    },
    methods: {
      // 点击编辑
      changEdit(){
        this.getWhiteBoardBG();
      },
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
          }
        })
      },
      editRembeFileWhiteBoard() {
        this.editDataWhiteBoard = {};
        this.uploadFileWhiteBoard = null;
      },
      confirmUploadWhiteBoard() {
        let that = this;
        if (this.uploadFileWhiteBoard == null && Object.keys(this.editDataWhiteBoard).length > 0) {
          this.whiteBoardModal = false;
        } else{
          let formData = new FormData();
          formData.append("businessType", this.boardroomConfiguration.businessType);
          formData.append("configNo", this.boardroomConfiguration.configNo);
          formData.append("businessId", this.boardroomConfiguration.businessId);
          formData.append("file", this.uploadFileWhiteBoard);
  
          this.$app.post("/paramBusiness/uploadConfigFile", formData).then(res => {
            // 判断获取数据是否成功
            if (res.data.code == 0) {
              this.$Message.success("上传成功！");
            } else {
              this.$Message.warning(res.data.msg);
            }
            this.whiteBoardModal = false;
          });
        }
      },
      getWhiteBoardBG(){
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if(res.data.code == 0){
            if (res.data.data) {
              if(res.data.data.configValue){
                this.imgSrc = this.userImgUrl + res.data.data.configValue;
                this.editDataWhiteBoard = {
                  name:"",
                  src: this.imgSrc,
                };
              } else{
                this.uploadFileWhiteBoard = null;
                this.$refs.uploadWhiteBoard.clearFiles();
              }
            } else{
              this.uploadFileWhiteBoard = null;
              this.$refs.uploadWhiteBoard.clearFiles();
            }
            this.whiteBoardModal = true;

          }
        });
      },
    },
    created() {
      
    },
    mounted() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.white_board_background;
    }
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
