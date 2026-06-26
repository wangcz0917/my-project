<template>
   <div class="congfigBox">
    <Menu :active-name="currentIndex" class="configMenu" @on-select="changeMenu">
      <div class="layout-assistant">
        <Menu-item name="meet">
          <Icon type="ios-paperplane" size="18"></Icon>租户配置
        </Menu-item>
        <Menu-item name="equipment">
          <Icon type="android-lock" size="16"></Icon>设备配置
        </Menu-item>
        <Menu-item name="webUrl">
          <Icon type="ios-world" size="16"></Icon>网站浏览配置
        </Menu-item>
      </div>
    </Menu>
    <div class="rightContent">

      <div v-show="currentIndex == 'equipment'" class="mdmStyle">
        <div class="roomSetting">
          <Form ref="step" :model="step" label-position="top">
            <div class="roomSettingList">
              <Form-item label="鸿蒙定时开机:">
                <div
                  class="titleCon">开启后，可设置平板自动开机时间
                  <Poptip trigger="hover" placement="bottom-start">
                    <Icon type="information-circled"></Icon>
                    <div slot="content">
                      <p>若关机的时间离设定的开机时间大于60s时，会提早60s开机</p>
                      <p>30s~60s，会提早30秒开机</p>
                      <p>小于30s，会准时开机</p>
                      <p>平板重新启动后，定时开机任务将会清空</p>
                    </div>
                  </Poptip>
                  <Button type="warning" class="btnStyle" @click="applyPad(1,'hm')">应用</Button>
                </div>
                <Row type="flex" align="middle" class="startup">
                  <i-switch v-model="step.hmIsOpen" size="large" style="margin-right: 15px;">
                    <span slot="open">开启</span>
                    <span slot="close">禁用</span>
                  </i-switch>
                  <template v-if="step.hmIsOpen">
                    <Form-item prop="openDate">
                      <Date-picker type="date" :value="step.hmOpenDate" @on-change="changeDate($event,'hm')" format="yyyy-MM-dd" placeholder="选择定时开机日期"
                      style="width: 180px;"></Date-picker>
                    </Form-item>
                    <Form-item prop="openTime" style="margin-left:10px">
                      <Time-picker type="time" placeholder="选择时间" format="HH:mm" v-model="step.hmOpenTime"
                      style="width: 112px;"></Time-picker>
                    </Form-item>
                  </template>
                </Row>
              </Form-item>

              <Form-item label="荣耀定时开机:">
                <div
                  class="titleCon">开启后，可设置平板自动开机时间
                  <Poptip trigger="hover" placement="bottom-start">
                    <Icon type="information-circled"></Icon>
                    <div slot="content">
                      <p>若关机的时间离设定的开机时间大于60s时，会提早60s开机</p>
                      <p>30s~60s，会提早30秒开机</p>
                      <p>小于30s，会准时开机</p>
                      <p>平板重新启动后，定时开机任务将会清空</p>
                  </div>
                  </Poptip>
                  <Button type="warning" class="btnStyle" @click="applyPad(1,'ry')">应用</Button>
                  </div>
                  <Row type="flex" align="middle" class="startup">
                  <i-switch v-model="step.ryIsOpen" size="large" style="margin-right: 15px;">
                    <span slot="open">开启</span>
                    <span slot="close">禁用</span>
                  </i-switch>
                  <template v-if="step.ryIsOpen">
                    <Form-item prop="openDate">
                      <Date-picker type="date" :value="step.ryOpenDate" @on-change="changeDate($event,'ry')"  format="yyyy-MM-dd" placeholder="选择定时开机日期"
                      style="width: 180px;"></Date-picker>
                    </Form-item>
                    <Form-item prop="openTime" style="margin-left:10px">
                      <Time-picker type="time" placeholder="选择时间" format="HH:mm" v-model="step.ryOpenTime"
                      style="width: 112px;"></Time-picker>
                    </Form-item>
                  </template>
                  </Row>
              </Form-item>
            </div>
            <div class="roomSettingList"  style="margin-top: 30px;">
              <Form-item label="联想定时开机:">
                <div
                  class="titleCon">开启后，可设置自动开机时间,平板显示为12小时制
                  <Poptip trigger="hover" placement="bottom-start">
                    <Icon type="information-circled"></Icon>
                    <div slot="content">
                      <p>默认重复一次，可以在平板自行修改重复规则</p>
                      <p></p>
                  </div>
                  </Poptip>
                  <Button type="warning" class="btnStyle" @click="applyPad(1,'lx')">应用</Button>
                </div>
                <Row type="flex" align="middle" class="startup">
                  <i-switch v-model="step.lxIsOpen" size="large" style="margin-right: 15px;">
                    <span slot="open">开启</span>
                    <span slot="close">禁用</span>
                  </i-switch>
                  <template v-if="step.lxIsOpen">
                    <Form-item style="margin-left:10px">
                      <Time-picker type="time" placeholder="选择开机时间" format="HH:mm" v-model="step.lxOpenTime"
                      style="width: 112px;"></Time-picker>
                    </Form-item>
                  </template>
                </Row>

              </Form-item>

              <Form-item label="联想定时关机:">
                <div
                  class="titleCon">开启后，可设置自动开机时间,平板显示为12小时制
                  <Poptip trigger="hover" placement="bottom-start">
                    <Icon type="information-circled"></Icon>
                    <div slot="content">
                      <p>默认重复一次，可以在平板自行修改重复规则</p>
                      <p></p>
                  </div>
                  </Poptip>
                  <Button type="warning" class="btnStyle" @click="applyPad(0)">应用</Button>
                </div>
                <Row type="flex" align="middle" class="startup">
                  <i-switch v-model="step.lxIsClose" size="large" style="margin-right: 15px;">
                    <span slot="open">开启</span>
                    <span slot="close">禁用</span>
                  </i-switch>
                  <template v-if="step.lxIsClose">
                    <Form-item style="margin-left:10px">
                      <Time-picker type="time" placeholder="选择开机时间" format="HH:mm" v-model="step.lxCloseTime"
                      style="width: 112px;"></Time-picker>
                    </Form-item>
                  </template>
                </Row>

              </Form-item>
            </div>
            <div class="roomSettingList"  style="margin-top: 30px;">
              <Form-item label="平板壁纸:" class="publicStyle">
                <div class="padBg" style="margin-right: 120px;">
                  <span class="titleCon">配置当前会议室中参会平板的壁纸图</span>
                  <span class="wallpaperBtn btnStyle">
                    <Button type="success" @click="openPadbgUploadModal(1)">上传 </Button>
                    <Button type="warning" style="margin-left:15px" @click="applyPad(2)">应用</Button>
                  </span>
                </div>
                <!-- <div class="demo-upload"  v-if="setSysWallpaperImg" style="position:relative;">
                  <template>
                    <img :src="setSysWallpaperImg">
                    <div class="demo-upload-cover">
                      <Icon type="ios-trash-outline"
                        @click.native="romoveFile(1)"></Icon>
                    </div>
                  </template>
                </div>
                <div class="noData" v-else>
                  <img :src="noImg">
                  <p class="text">暂无图片</p>
                </div> -->
              </Form-item>

              <Form-item label="平板屏保:" class="publicStyle">
                <div class="padBg" style="margin-right: 120px;">
                  <span class="titleCon">配置当前会议室中参会平板的屏保图</span>
                  <span class="wallpaperBtn btnStyle">
                    <Button type="success" @click="openPadbgUploadModal(2)">上传</Button>
                    <Button type="warning" style="margin-left:15px" @click="applyPad(3)">应用</Button>
                  </span>

                </div>
                <!-- <div class="demo-upload" v-if="setLockWallpaperImg" style="position:relative;">
                  <template>
                    <img :src="setLockWallpaperImg" >
                    <div class="demo-upload-cover">
                      <Icon type="ios-trash-outline"
                        @click.native="romoveFile(2)"></Icon>
                    </div>
                  </template>
                </div>
                <div class="noData" v-else>
                  <img :src="noImg">
                  <p class="text">暂无图片</p>
                </div> -->
              </Form-item>
            </div>

            <div class="roomSettingList"  style="margin-top: 30px;">
              <Form-item label="设备启动背景图:" class="publicStyle">
                <div class="padBg">
                  <span class="titleCon">配置当前租户中设备启动的背景图</span>
                  <span class="wallpaperBtn btnStyle">
                    <Button type="success" @click="openPadbgUploadModal(3)">上传</Button>
                    </span>
                </div>
                <!-- <div class="demo-upload" v-if="deviceBackImg" style="position:relative;">
                  <template>
                    <img :src="deviceBackImg" >
                    <div class="demo-upload-cover">
                      <Icon type="ios-trash-outline"
                        @click.native="romoveFile(3)"></Icon>
                    </div>
                  </template>
                </div>
                <div class="noData" v-else>
                  <img :src="noImg">
                  <p class="text">暂无图片</p>
                </div> -->
              </Form-item>
            </div>
          </Form>

          <Modal :mask-closable="false" v-model.trim="uploadbgModal" width="450" class-name="vertical-center-modal">
            <upload-files ref="upload" name="图片" :formatArr="formatArr" :multiple="false" @beforeUpload="beforelogoUpload"
              :fileWidth="fileWidth" :fileHeight="fileHeight" :editData="editData"
              @onRemove="editRembeFile"
              :formatData="formatData"></upload-files>
            <div slot="footer">
              <Button type="text" @click="cancelModal">取消</Button>
              <Button type="primary" :loading="loading" @click="confirmbgUpload">确定</Button>
            </div>
          </Modal>
        </div>

        <!--底部功能栏-->
        <div style="position:absolute;bottom:10px;right: 20px;">
          <!-- <Button type="warning" style="width: 100px;margin-left: 20px;" @click="applyModal = true">全部应用</Button> -->
          <Button type="primary" style="width: 100px; margin-left:20px" @click="ok">保存</Button>
        </div>
      </div>

      <!-- 设备配置 -->
       <div v-show="currentIndex == 'meet'">
        <configuration></configuration>
      </div>
      <div v-if="currentIndex == 'webUrl'">
        <web-url-config></web-url-config>
      </div>
    </div>
    <Modal v-model="applyPadModal" class-name="vertical-center-modal" title="应用" @on-ok="applyBackground"
      @on-cancel="applyPadModal = false">
      <div class="textStyle">
        <p style="margin-bottom:10px">
          <Icon type="information-circled" color="#ff9900" size="40"></Icon>
        </p>
        <p style="font-size:16px"> 您确定要保存当前设置立即生效吗?</p>
      </div>
    </Modal>
  </div>
</template>
<script>
import configuration from "../wzhsystem/configuration/configuration.vue" 
import UploadFiles from '@/components/upload-files/upload-files';
import WebUrlConfig from "./webUrlConfig";
export default {
  components: {
    configuration,
    UploadFiles,
    WebUrlConfig,
  },
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  data() {
    return {
      formatArr:[4],
      formatData:{},
      currentIndex:'meet',      // 菜单绑定
      step:{
        hmIsOpen:false,                 // 鸿蒙是否定时开机
        hmOpenDate:"",                  // 鸿蒙定时开机日期
        hmOpenTime:"",                  // 鸿蒙定时开机时间

        ryIsOpen:false,                 // 荣耀是否定时开机
        ryOpenDate:"",                  // 荣耀定时开机日期
        ryOpenTime:"",                  // 荣耀定时开机时间

        lxIsOpen:false,                 // 联想是否定时开机
        lxOpenTime:"",                  // 联想定时开机时间

        lxIsClose:false,                // 联想是否定时关机
        lxCloseTime:"",                 // 联想定时关机时间

        setSysWallpaperFile:null,               // 壁纸
        setLockWallpaperFile:null,              // 屏保
        deviceBackgFile:null,           // 设备启动背景图
      },
      noImg: require("../../images/errorImg1.png"),
      uploadbgModal:false,              // 上传图片弹框
      fileWidth: 500,
      fileHeight: 150,
      uploadFile:null,
      loading:false,
      imgType:0,
      setSysWallpaperImg:"",      // 壁纸图路径
      setLockWallpaperImg:"",     // 屏保图路径
      deviceBackImg:"",           // 设备启动背景图路径
      editData:{},
      configList:[
        {
          configName:"鸿蒙平板定时开机",
          configNo:"",
          type:"string",
        },
        {
          configName:"荣耀平板定时开机",
          configNo:"",
          type:"string",
        },
        {
          configName:"联想平板定时开机",
          configNo:"",
          type:"string",
        },
        {
          configName:"联想平板定时关机",
          configNo:"",
          type:"string",
        },
        {
          configName:"平板壁纸",
          configNo:"",
          type:"file",
        },
        {
          configName:"平板屏保",
          configNo:"",
          type:"file",
        },
        {
          configName:"设备启动背景图",
          configNo:"",
          type:"file",
        },
      ],

      boardroomConfiguration: {// 租户配置对象数据
        configId: "",// 租户配置对象id
        businessId: "",// 租户id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant,  //业务类型
        configNo: "",// 配置编号
        configName: "WiFi白名单",// 配置名称
        configValue: "",// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },

      applyPadModal:false,    // 二次确认弹框
      wallpaperType:"",
      systemType:"",
    };
  },
  mounted() {
    this.currentIndex = "meet";
    this.configList = [
      {
        configName:"鸿蒙平板定时开机",
        configNo: this.$store.state.configNos.tenantonfigNos.device_harmony_pad_timing_poweron,
        type:"string",
      },
      {
        configName:"荣耀平板定时开机",
        configNo: this.$store.state.configNos.tenantonfigNos.device_honor_pad_timing_poweron,
        type:"string",
      },
      {
        configName:"联想平板定时关机",
        configNo: this.$store.state.configNos.tenantonfigNos.device_lenovo_pad_timing_poweroff,
        type:"string",
      },
      {
        configName:"联想平板定时开机",
        configNo: this.$store.state.configNos.tenantonfigNos.device_lenovo_pad_timing_poweron,
        type:"string",
      },
      {
        configName:"平板壁纸",
        configNo: this.$store.state.configNos.tenantonfigNos.device_pad_wallpaper_image,
        type:"file",
      },
      {
        configName:"平板屏保",
        configNo: this.$store.state.configNos.tenantonfigNos.device_pad_screensavers_image,
        type:"file",
      },
      {
        configName:"设备启动背景图",
        configNo: this.$store.state.configNos.tenantonfigNos.app_launch_background_img,
        type:"file",
      },
    ]
  },
  
  methods: {
    changeDate(e,type){
      switch (type) {
        case "hm":
          this.step.hmOpenDate = e;
          break;

        case "ry":
          this.step.ryOpenDate = e;
          break;
      
        default:
          break;
      }
    },
    async applyBackground() {
      await this.ok();
      const clientType = this.$store.state.app.enums.clientType;
      this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
        "boardroomBackgroundSetting",
        { type: this.wallpaperType, system: this.padSystem },
        null,
        null,
        null,
        null,
        [
          clientType.PAD,
        ],
        "Allow"
      );
    },
    applyPad(type,str) {
      this.padSystem = str;
      this.wallpaperType = type
      this.applyPadModal = true
    },
    // 上传背景图
    beforelogoUpload(file) {
      this.uploadFile = file;
    },
    // file文件转base路径
    checkedImgWidthHeight(file) {
      let that = this;
      let reader = new FileReader;
      reader.onload = function (evt) {
        let image = new Image();
        image.src = evt.target.result;
        if (that.imgType == 1) {
          that.step.setSysWallpaperFile = file;
          that.setSysWallpaperImg = evt.target.result;
        }

        if (that.imgType == 2) {
          that.step.setLockWallpaperFile = file;
          that.setLockWallpaperImg = evt.target.result;
        }
        if (that.imgType == 3) {
          that.step.deviceBackgFile = file;
          that.deviceBackImg = evt.target.result;
        }
        
      };
      reader.readAsDataURL(file);
    },
    editRembeFile(){
      this.editData = {};
      // if (this.imgType == 1) {
      //   this.step.setSysWallpaperFile = null;
      //   this.setSysWallpaperImg = null;
      // }
      // if (this.imgType == 2) {
      //   this.step.setLockWallpaperFile = null;
      //   this.setLockWallpaperImg = null;
      // }
      this.uploadFile = null;
    },
    // 删除背景图
    romoveFile(type) {
      if(type==1){
        this.step.setSysWallpaperFile = null;
        this.setSysWallpaperImg = null;
      } else if(type==2) {
        this.step.setLockWallpaperFile = null;
        this.setLockWallpaperImg = null;
      } else if(type==3){
        this.step.deviceBackgFile = null;
        this.deviceBackImg = null;
      }
    },
    cancelModal(){
      this.uploadbgModal = false;
    },
    confirmbgUpload() {
      let that = this;
      if (this.uploadFile) {
        this.uploadbgModal = false;
        this.checkedImgWidthHeight(this.uploadFile);
      } else {
        // if (!this.editData.src) {
        //   return this.$Message.error("请上传图片");
        // }
        this.uploadbgModal = false;
        if (that.imgType == 1 && that.setSysWallpaperImg) {
          if (!this.editData.src) {
            this.step.setSysWallpaperFile = null;
            this.setSysWallpaperImg = null;
          }
          return
        }

        if (that.imgType == 2 && that.setLockWallpaperImg) {
          if (!this.editData.src) {
            this.step.setLockWallpaperFile = null;
            this.setLockWallpaperImg = null;
          }
          return
        }

        if (that.imgType == 3 && that.deviceBackImg) {
          if (!this.editData.src) {
            this.step.deviceBackgFile = null;
            this.deviceBackImg = null;
          }
          return
        }
      }
    },
    openPadbgUploadModal(val) {
      this.$refs.upload.clearFiles();

      this.imgType = val;
       
      switch (this.imgType) {
        case 1:
          this.formatData = {};
          this.formatArr = []
          setTimeout(() => {
            this.$refs.upload.format = [];
            this.$refs.upload.accept = "";
            this.formatArr = [4];
          });
          this.editData = {
            name:"",
            src: this.setSysWallpaperImg
          }
          break;

        case 2:
          this.formatData = {};
          this.formatArr = []
          setTimeout(() => {
            this.$refs.upload.format = [];
            this.$refs.upload.accept = "";
            this.formatArr = [4];
          });
          this.editData = {
            name:"",
            src: this.setLockWallpaperImg
          }
          break;

        case 3:
          this.formatData = {
            accept: ".png",
            format: "png"
          }
          this.editData = {
            name:"",
            src: this.deviceBackImg
          }
          break;
      
        default:
          break;
      }
      this.uploadbgModal = true;
    },
    async ok(){
      this.boardroomConfiguration.businessId = this.$route.query.id;
      let promises = {};
      let isSuccess = true;
      this.configList.map((item,index)=>{
        if (item.type == "file") {
          let file = null;

          let isFalg = false;
          switch (item.configNo) {
            case this.$store.state.configNos.tenantonfigNos.device_pad_wallpaper_image:
                file = this.step.setSysWallpaperFile;
                // 没有上传文件和有图片时不请求接口
                if (!file && this.setSysWallpaperImg) {
                  isFalg = true;
                }
              break;

            case this.$store.state.configNos.tenantonfigNos.device_pad_screensavers_image:
                file = this.step.setLockWallpaperFile;

                // 没有上传文件和有图片时不请求接口
                if (!file && this.setLockWallpaperImg) {
                  isFalg = true;
                }
              break;

            case this.$store.state.configNos.tenantonfigNos.app_launch_background_img:
                file = this.step.deviceBackgFile;

                // 没有上传文件和有图片时不请求接口
                if (!file && this.deviceBackImg) {
                  isFalg = true;
                }
              break;
          
            default:
              break;
          }

          if (isFalg) {
            return
          }
          let formData = new FormData();
          formData.append("businessType", JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant);
          formData.append("configNo", item.configNo);
          formData.append("businessId", this.boardroomConfiguration.businessId);
          formData.append("file", file);


          promises[item.configNo] = this.$app.post("/paramBusiness/uploadConfigFile", formData).then(res => {
            // 判断获取数据是否失败
            if (res.data.code != 0) {
              isSuccess = false;
              this.$Message.error(res.data.msg);
            }
          });
        } else{
          let boardroomConfigurationCopy = { ...this.boardroomConfiguration }; // 复制对象
          switch (item.configNo) {
            // 鸿蒙平板定时开机
            case this.$store.state.configNos.tenantonfigNos.device_harmony_pad_timing_poweron:
                let configValue = {
                  SetScheduledPowerOff: this.step.hmIsOpen,                    // 是否定时开机
                  openDate: this.step.hmOpenDate,                // 定时开机日期
                  openTime: this.step.hmOpenTime,                // 定时关机时间
                }
                boardroomConfigurationCopy.configValue = JSON.stringify(configValue);
                boardroomConfigurationCopy.configNo = item.configNo;
                boardroomConfigurationCopy.configName = item.configName;
              break;

            // 荣耀平板定时开机
            case this.$store.state.configNos.tenantonfigNos.device_honor_pad_timing_poweron:
                let configValue1 = {
                  SetScheduledPowerOff: this.step.ryIsOpen,                    // 是否定时开机
                  openDate: this.step.ryOpenDate,                // 定时开机日期
                  openTime: this.step.ryOpenTime,                // 定时关机时间
                }
                boardroomConfigurationCopy.configValue = JSON.stringify(configValue1);
                boardroomConfigurationCopy.configNo = item.configNo;
                boardroomConfigurationCopy.configName = item.configName;
              break;

            // 联想平板定时关机
            case this.$store.state.configNos.tenantonfigNos.device_lenovo_pad_timing_poweroff:
                let configValue3 = {
                  SetScheduledPowerOff: this.step.lxIsClose,                    // 是否定时关机
                  closeTime: this.step.lxCloseTime,                // 定时关机时间
                }
                boardroomConfigurationCopy.configValue = JSON.stringify(configValue3);
                boardroomConfigurationCopy.configNo = item.configNo;
                boardroomConfigurationCopy.configName = item.configName;
              break;

            // 联想平板定时开机
            case this.$store.state.configNos.tenantonfigNos.device_lenovo_pad_timing_poweron:
                let configValue2 = {
                  SetScheduledPowerOff: this.step.lxIsOpen,                    // 是否定时开机
                  openTime: this.step.lxOpenTime,                // 定时开机时间
                }
                boardroomConfigurationCopy.configValue = JSON.stringify(configValue2);
                boardroomConfigurationCopy.configNo = item.configNo;
                boardroomConfigurationCopy.configName = item.configName;
              break;
          
            default:
              break;
          }
          promises[item.configNo] = this.$app.post("/paramBusiness/updateConfig", boardroomConfigurationCopy).then(res => {
            // 判断获取数据是否失败
            if (res.data.code != 0) {
              isSuccess = false;
              this.$Message.error(res.data.msg);
            }
          });
        }

      })

      await Promise.all(Object.values(promises));
      if (isSuccess) {
        this.$Message.success("保存成功");
      }
      this.getConfig();
    },
    // 获取设备配置
    getConfig(){
      this.boardroomConfiguration.businessId = this.$route.query.id;
      var param={}
      param.businessConfigList=[{
        businessId: this.boardroomConfiguration.businessId, 
        configNos: [
          this.$store.state.configNos.tenantonfigNos.device_harmony_pad_timing_poweron,
          this.$store.state.configNos.tenantonfigNos.device_honor_pad_timing_poweron,
          this.$store.state.configNos.tenantonfigNos.device_lenovo_pad_timing_poweroff,
          this.$store.state.configNos.tenantonfigNos.device_lenovo_pad_timing_poweron,

          this.$store.state.configNos.tenantonfigNos.device_pad_wallpaper_image,
          this.$store.state.configNos.tenantonfigNos.device_pad_screensavers_image,
          this.$store.state.configNos.tenantonfigNos.app_launch_background_img,
        ] 
      }]
      this.$app.post("/config", param).then( res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          var businessConfigList=res.data.data.businessConfigList 
          // 判断数据值是否有值
          if (businessConfigList) {
              businessConfigList.map((item)=>{
                switch (item.configNo) {
                  // 鸿蒙定时开机
                  case this.$store.state.configNos.tenantonfigNos.device_harmony_pad_timing_poweron:
                    this.step.hmIsOpen = JSON.parse(item.configValue).SetScheduledPowerOff;  // 是否定时开机
                    this.step.hmOpenDate = JSON.parse(item.configValue).openDate; // 定时开机日期
                    this.step.hmOpenTime = JSON.parse(item.configValue).openTime; // 定时开机时间
                    break;
                  // 荣耀定时开机
                  case this.$store.state.configNos.tenantonfigNos.device_honor_pad_timing_poweron:
                    this.step.ryIsOpen = JSON.parse(item.configValue).SetScheduledPowerOff;  // 是否定时开机
                    this.step.ryOpenDate = JSON.parse(item.configValue).openDate; // 定时开机日期
                    this.step.ryOpenTime = JSON.parse(item.configValue).openTime; // 定时开机时间
                    break;
                  // 联想定时开机
                  case this.$store.state.configNos.tenantonfigNos.device_lenovo_pad_timing_poweron:
                    this.step.lxIsOpen = JSON.parse(item.configValue).SetScheduledPowerOff;  // 是否定时开机
                    this.step.lxOpenTime = JSON.parse(item.configValue).openTime; // 定时开机时间

                    break;

                  // 联想定时关机
                  case this.$store.state.configNos.tenantonfigNos.device_lenovo_pad_timing_poweroff:
                    this.step.lxIsClose = JSON.parse(item.configValue).SetScheduledPowerOff;  // 是否定时关机
                    this.step.lxCloseTime = JSON.parse(item.configValue).closeTime; // 定时关机时间
                    break;

                  // 壁纸
                  case this.$store.state.configNos.tenantonfigNos.device_pad_wallpaper_image:
                    this.setSysWallpaperImg = null;
                    if (item.configValue) {
                      this.setSysWallpaperImg = this.userImgUrl + item.configValue;
                    }
                    break;

                  // 屏保
                  case this.$store.state.configNos.tenantonfigNos.device_pad_screensavers_image:
                    this.setLockWallpaperImg = null;
                    if (item.configValue) {
                      this.setLockWallpaperImg = this.userImgUrl + item.configValue;
                    }
                    break;

                    // 设备启动背景图
                  case this.$store.state.configNos.tenantonfigNos.app_launch_background_img:
                    this.deviceBackImg = null;
                    if (item.configValue) {
                      this.deviceBackImg = this.userImgUrl + item.configValue;
                    }
                    break;
                
                  default:
                    break;
                }
              })
          }
        }
      });
    },
    // 切换菜单
    changeMenu(val) {
      this.currentIndex = val;

      if(val == "equipment"){
        this.getConfig();
      }
    },
  }
};
</script>
<style lang="less" scoped>
.congfigBox {
  box-sizing: border-box;
  border: 1px solid #e5e5e5;
  border-radius: 4px;
  padding: 30px 0;
  width: 100%;
  height: 100%;
  background: #fff;
  overflow: hidden;
  vertical-align: top;
  position: relative;
  display: flex;

  .configMenu {
    width: 200px !important;
    flex-grow: 0;
    vertical-align: top;
    color: #999999;

    // display: inline-block;
    :global(.ivu-icon) {
      width: 15px;
      font-size: 15px;
    }

    :global(.ivu-menu-item) {
      font-size: 16px;
    }
  }

  .rightContent {
    flex-grow: 1;
    height: 100%;
    width: 100%;
    overflow: auto;

    .roomConfig {
      // min-width: 1492px!important;
      height: 100%;
      overflow-x: hidden;
      overflow-y: hidden;

      .ivu-tabs .ivu-tabs-tabpane {
        // max-height: 655px;
        // min-height: 600px;
      }
      .ivu-card-body {
        height: 100%;
      }
      // .hmContent {
      //   height: 100%;
      // }
    }
    // .imgBox{
    //   display: flex;
    //   flex-wrap: wrap;
    //   margin-top: 32px;
    //   .publicStyle{
    //     width: 720px;
    //   }
    //   .padBg{
    //     display: flex;
    //     justify-content: space-between;
    //     .wallpaperBtn{
    //       width: 135px;
    //       display: block;
    //     }
    //   }
    //   .noData{
    //     border: 1px dashed #d7dde4;
    //     border-radius: 4px;
    //     margin-top: 15px;
    //     display: flex;
    //     flex-direction: column;
    //     justify-content: center;
    //     align-items: center;
    //     padding:30px 0;
    //     width: 595px;
    //     height: 337px;
    //     box-sizing: border-box;
    //     img{
    //       margin:0 auto;
    //       width: 50px;
    //       border-radius: 4px
    //     }
    //     .text{
    //       color: #9ea7b4;
    //     }
    //   }
    // }
    .startup {
      margin-top: 10px;
    }

    .table-cell {
      display: table-cell;
    }

    .titleCon {
      color: #9ea7b4;
      font-size: 14px;
      margin-right: 10px;
      font-weight: normal;
      line-height: 24px;
      padding-top: 3px;
    }

    .divider {
      width: 97%;
      border-top: 1px solid #F3F3F3;
      padding-top: 15px;
      margin: 0 auto;
    }

    .config-card {
      display: flex;

      .ivu-form .ivu-form-item-label {
        font-size: 14px;
      }

      // .ivu-form-item{
      //   margin-bottom: 20px;
      // }
      .card-box {
        float: left;
        width: 214px;
        margin-left: 20px;
        margin-bottom: 20px;
        cursor: pointer;

        .card-check-icon {
          padding-top: 2px;
          position: absolute;
          left: 50%;
          top: 70%;
          transform: translate(-50%);
          color: #2097f3;
          opacity: 0.7;
        }

        .ivu-card-head {
          background: #f8f8f8;
          padding: 10px 16px;
          padding-bottom: 8px;
          border-bottom: none;

          .card-title {
            text-align: center;
            font-size: 16px;
            font-weight: normal;
          }
        }

        .ivu-card-body {
          padding-top: 0;
          .card-list {
            height: 35px;
            line-height: 35px;
            border-bottom: 1px dashed #dfdfdf;

            span {
              display: inline-block;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;

              &:first-child {
                width: 30%;
                text-align: left;
              }

              &:last-child {
                width: 67%;
                text-align: right;
              }
            }

            .ivu-tooltip {
              display: inline;

              .ivu-tooltip-rel {
                display: inline;
              }
            }
          }
        }

      }

      #baseStationBox {
        width: 28%;

        .card-list {
          span {
            &:first-child {
              width: 44%;
            }

            &:last-child {
              width: 53%;
            }
          }
        }
      }

      .card-box-active {
        color: #2097f3;
        box-shadow: 0px 0px 10px #438eb9;

        .ivu-card-head {
          background: #dee8ed;

          .card-title {
            color: #2097f3;
          }
        }
      }

      .card-box-active:hover {
        // box-shadow: 0px 0px 10px RED;
        box-shadow: 0px 0px 20px #438eb9;
      }


    }
    .roomSetting {
      padding-left: 50px;
      
      /deep/.ivu-form-item-label {
        font-size: 14px;
        font-weight: bold;
        line-height: 1.2;
      }
      
      .roomSettingList{
        display: flex;

        &>.ivu-form-item{
          width: 50%;
        }
      }
    }
    .config-footer {
      //width: calc(~"100% - 32px");
      margin-bottom: -5px;
      overflow: hidden;
    }

    .demo-upload {
      text-align: center;
      border: 1px solid transparent;
      border-radius: 4px;
      background: #fff;
      position: relative;
      line-height: normal;
      margin-top: 15px;
      height: 337px;
      width: 595px;

      img {
        max-width: 100%;
        max-height: 100%;
        border-radius: 4px;
      }
    }

    .demo-upload-cover {
      display: none;
      position: absolute;
      top: 0;
      bottom: 0;
      left: 0;
      right: 0;
      background: rgba(0, 0, 0, .6);
    }

    .demo-upload:hover .demo-upload-cover {
      display: block;
    }

    .demo-upload-cover i {
      position: absolute;
      top: 50%;
      color: #fff;
      font-size: 25px;
      cursor: pointer;
      margin: 0 2px;
    }

    .vertical-center-modal {
      display: flex;
      align-items: center;
      justify-content: center;

      .ivu-modal {
        top: 0;
      }
    }

    .textStyle {
      text-align: center;
      margin: 20px auto;
    }

    .padWallpaper {
      margin-bottom: 24px;
    }

    .noSetting {
      color: #999;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      text-align: center;
      height: 100%;
      width: 100%;

      p {
        margin-top: 20px
      }
    }
  }
  
}

.btnStyle{
  position: absolute;
  left: 380px;
}
</style>
