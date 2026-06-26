<template>
  <div>
    <Card :shadow="false" :bordered="false" :dis-hover="true">
      <Card class="cardCon">
        <p slot="title">主题配置</p>
        <div slot="extra" class="extra" >
          <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
        </div>
        <p class="cardTitle">设置主题配置</p>
      </Card>

      <Modal
          v-model="openModal"
          title="主题配置"
          :mask-closable="false"
          @on-cancel="openModal = false"
          width="420">
          <Form ref="dataForm" :label-width="100">
            <FormItem label="主题配置:">
              <Select v-model.trim="boardroomConfiguration.configValue" placeholder="请选择主题" class="base-config-content">
                <Option v-for="theme in themeList" :value="theme.value" :key="theme.value">{{theme.name}}</Option>
              </Select>
            </FormItem>
            <FormItem label="客户端背景配置:" v-if="boardroomConfiguration.configValue == 'e'">
              <div style="height:34px;display: flex;justify-content: space-evenly;">
                <Button
                  type="success"
                  @click="openBgUploadModal"
                  style="float:right;width:100px;"
                >上传背景
                </Button>
                <!-- <Button
                  type="error"
                  @click="resetBg"
                  style="float:right;width:100px;margin-right:10px;"
                >还原背景
                </Button> -->
              </div>
            </FormItem>
            <div style="width:100%;" v-if="boardroomConfiguration.configValue == 'e'">
              <img :src="bgImgSrc" v-if="bgDisplay" style="margin:0 auto;display: block;width:60%">
            </div>
          </Form>
          <div slot="footer">
            <Button type="text" @click="openModal = false">取消</Button>
            <Button type="primary" @click="handleSubmit">确定</Button>        
          </div>
      </Modal>
    </Card>
    <!--上传客户端背景图弹框-->
    <Modal :mask-closable="false"
           v-model.trim="uploadBgModal"
           width="600"
           class-name="vertical-center-modal"
    >
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="information-circled"></Icon>
        <span>上传客户端背景图</span>
      </p>
      <p style="margin-bottom: 10px;font-weight: bold;text-align: center">请上传分辨率为1920*1080的图片</p>
      <upload-files
        ref="bgUpload"
        name="图片"
        :formatArr="[4]"
        :multiple="false"
        @beforeUpload="beforeBgUpload"
        :boxHeight="256"
        :fileWidth="bgWidth"
        :fileHeight="bgHeight"
        :editData="editBgData"
        @onRemove="editBgRembeFile"
        :max-size="1024"
      ></upload-files>
      <div slot="footer">
        <Button type="text" @click="uploadBgModal=false">取消</Button>
        <Button type="primary" :loading="loading" @click="confirmBgUpload">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
  import UploadFiles from '@/components/upload-files/upload-files';
  export default {
    components: {
      UploadFiles
    },
    name: "ThemeConfig",
    data() {
      return {
        openModal:false,
        themeList: [],// 主题数据
        loading: false,
        bgDisplay:false,
        bgImgSrc:"",
        bgWidth: 350,
        bgHeight: 200,
        uploadBgModal: false, // 客户端背景模态框
        editData: {},
        editThemeData: {},
        editBgData: {},
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
          configNo: "",// 配置编号
          configName: "主题配置",// 配置名称
          configValue: "b",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    props: {
      
    },
    methods: {
      changEdit(){
        this.getConfig();
      },
      handleSubmit() {
        this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.openModal = false;
        });
      },
      getConfig () {
        this.getTheme();
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if (res.data.data && res.data.data.configValue) {
              this.boardroomConfiguration = res.data.data;
            } else{
              this.boardroomConfiguration.configValue = "b";
            }
            this.openModal = true;
          }
        });
      },
      getTheme(){
        var param={}
        param.systemConfigList=[ this.$store.state.configNos.systemConfigNos.node_theme_list_config]
        this.$app
          .post("/config ", param)
          .then((res) => {
            if (res.data.code == 0) {
              var systemConfigList=res.data.data.systemConfigList
              systemConfigList.map(item=>{
                if(param.systemConfigList.indexOf(item.configNo)>-1){
                  if (item.configValue != "") {
                    this.themeList = JSON.parse(
                      item.configValue
                    );
                  }
                }
              }) 
              
            }
          });
      },
      openBgUploadModal(){
        this.uploadBgModal = true;
        this.$refs.bgUpload.clearFiles();
        this.loading = false;
      },
      // --------- 客户端背景上传部分 ----------
      beforeBgUpload(file) {
        let that = this;
        this.checkedImgWidthHeight(file, function (width, height) {
          if (width == 1920 && height == 1080) {
            that.uploadBgFile = file;
            that.bgHeight = height/(width/that.fileWidth);
          } else {
            that.$Message.warning('请上传分辨率为1920*1080的图片！');
            that.$refs.bgUpload.clearFiles();
          }

        })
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
      editBgRembeFile() {
        this.editBgData = {};
        this.uploadBgFile = null;
      },
      confirmBgUpload() {
        let that = this;
        if (this.uploadBgFile != null) {
          this.loading = true;
          let formData = new FormData();
          formData.append("file", this.uploadBgFile);
          this.$app.post("/paraConfig/upload?r=" + Math.random(), formData)
            .then(res => {
              if (res.data.code == 0) {
                this.bgDisplay = true;
                this.bgImgSrc = res.data.data.uploadUrl + res.data.data.value + "?r="+Math.random();
                this.$Message.success("上传成功！");
              } else {
                this.bgDisplay = false;
                this.$Message.warning(res.data.msg);
              }
              this.uploadBgModal = false;
            });
        } else if (this.uploadBgFile == null && Object.keys(this.editBgData).length > 0) {
          this.uploadBgModal = false;
        } else {
          this.$Message.warning("请先选择要上传的文件！");
        }
      },
    },
    computed: {
      userImgUrl() {
        return this.$store.state.app.userImgUrl;
      },
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.theme_elevator;

      // this.getRearBg();
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
