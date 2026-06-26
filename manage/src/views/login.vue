<style lang="less">
@import './login.less';
</style>

<template>
  <div class="login">
    <div class="login-con"
         :class="{
          'login-con':true,
          'bg2':!isimg,
          'isvaerFiy':isvaerFiy
          }">
      <Tabs v-model="value"
            @on-click="isbg">
        <TabPane name="tabPane"
                 label="登录"
                 class="tabPane"
                 style="margin-top:20px">
          <div class="tabPane-left">
            <div class="tabPane-left-title">
              <span class="tit">登录</span>
              <span class="name">{{ systemName }}
                <span class="versions">{{systemVersion}}</span>
              </span>
              <!-- <span class="versions"></span> -->
            </div>
            <p class="tabPane-left-english">Backstage management system</p>

            <Form ref="loginForm"
                  :model="form"
                  :rules="rules"
                  v-if="isActivated">
              <template>
                <FormItem prop="userName"
                        style="margin-bottom: 0px;">
                    <p class="tabPane-left-tishi"
                      :style="{visibility:loginTip ==''?'hidden':'visible'}">{{loginTip}}</p>
                    <Input size="large"
                          v-model.trim="form.userName"
                          placeholder="请输入账号"
                          style="width: 248px;margin-top:10px;"
                          @on-change="loginTip=''"
                          autofocus></Input>
                  </FormItem>
                  <FormItem prop="password"
                            style="margin-bottom: 0px;">
                    <Input size="large"
                          v-model.trim="form.password"
                          placeholder="请输入密码"
                          @keyup.enter.native="handleSubmit"
                          @on-change="loginTip=''"
                          style="width: 248px;margin-top:24px;"
                          :type="seen?'text':'password'" :icon="seen ?'eye':'eye-disabled'" @on-click="changeIcon"></Input>
                  </FormItem>
                  <FormItem v-if="isvaerFiy"  prop="changeCode" style="margin-top:24px;">
                    <div style="display: flex;">
                        <Input size="large"
                          v-model="form.changeCode"
                          @keyup.enter.native="handleSubmit"
                          placeholder="请输入图片中文字"
                          style="width: 128px"/>

                          <img :src="captchaImageSrc" alt="captcha" @click="refreshCaptcha" style="cursor: pointer;">
                        <!-- <verify-code ref="verifyCode" @isOk="isOk" v-model:changeCode="form.changeCode" :isverifyTop="isverifyTop"/> -->
                    </div>
                 

                  </FormItem>

                  <FormItem class="isCheckboxTop">
                    <Checkbox v-model="check">记住密码</Checkbox>
                  </FormItem>

                  <FormItem>
                    <Button @click="handleSubmit"
                            type="primary"
                            long
                            style="margin-top:10px;width:248px;height:44px"
                            :loading="loadingLogin"
                            :disabled="loginDisable">{{loginButton}}</Button>
                  </FormItem>



              </template>

            </Form>

            <Form ref="codeForm"
                  :model="form"
                  v-else>
              <p style="margin: 10px 0;font-size: 14px;font-family: NotoSansHans-Medium;font-weight: 500;color: #5a5e63;"></p>
              <FormItem>
                <Upload style="margin-left:75px;margin-top:30px"
                        multiple
                        action=""
                        :before-upload="handleUpload"
                        accept=".lic"
                        :format=cli
                        :max-size="2048"><Button icon="ios-cloud-upload-outline">上传密钥</Button>
                </Upload>
              </FormItem>
              <FormItem>
                <Button :disabled="file==null"
                        @click="uploadFile"
                        type="primary"
                        long
                        style="margin-top:10px;width:248px;height:44px">提交</Button>
              </FormItem>
            </Form>
          </div>
          <div class="tabPane-right">
            <div class="tabPane-right-code">
              <img src="../images/login/code.png"
                   alt>
            </div>

            <p>@席媒无纸化</p>
            <span>当前系统版本：{{systemVersion}}</span>
          </div>
        </TabPane>
        <TabPane name="about"
                 label="关于席媒"
                 class="about">
          <p class="about-title">杭州席媒科技有限公司</p>
          <p class="about-englishtitle">Hangzhou DeskMedia Technology Co., Ltd.</p>
          <p class="about-content">杭州席媒科技有限公司是国内专业研发生产数字会议终端的高科技公司。拥有多项国家专利产品和软件产品著作权，旗下的Deskmedia@（席媒@）数字会议桌牌系统、（席媒@）数字无线打印系统、（席媒@）酒店客户服务系统等解决方案，已广泛应用于政府、军队、人防、高档酒店、集团公司、会展中心等多个领域，并获得一致好评。</p>
          <div class="about-product">
            <img src="../images/login/about_img.png"
                 alt>
          </div>
        </TabPane>
        <TabPane name="system"
                 label="会议系统"
                 class="system">
          <p class="system-title">
            会议系统
            <span>Conference system</span>
          </p>
          <p class="system-content">席媒无纸化会议系统涵盖多个功能：会议资料，会议人员，会议通知，会议服务，会议中控，会议投票等，我们旨在为您提供全面，便捷，科技，优质的会议服务。目前席媒无纸化会议系统已应用在政府，军队，人防等多个领域，并获得一致好评。</p>

          <p class="system-title"
             style="margin-top:33px">
            会议功能
            <span>Conference function</span>
          </p>
          <div class="system-img">
            <img src="../images/login/system.png"
                 alt>
          </div>
        </TabPane>
        <TabPane name="activationInfo"
                 label="授权信息"
                 class="activationInfo">
          <div>
            <p class="activationInfo-title">
              授权信息
              <span>Activation information</span>
            </p>
            <!-- <div class="activationInfoClass">
              <span>序列号</span>：
              <span>{{activationInfo.cpuIds}}</span>
              <Button @click="copyCpuId">复制</Button>
            </div> -->
            <div class="activationInfoClass">
              <span>是否授权</span>：
              <span>{{activationInfo.isActive ? "已授权" : "未授权"}}</span>
            </div>
            <div v-if="activationInfo.isActive"
                 class="activationInfoClass">
              <span>到期日期</span>：
              <span>{{activationInfo.expiryTime ? activationInfo.expiryTime : "无期限"}}</span>
            </div>
            <div class="activationInfoClass">
              <span>接口版本</span>：
              <span>{{systemVersion}}</span>
            </div>
            <div class="activationInfoClass">
              <span>前端版本</span>：
              <span>{{versions}}</span>
            </div>
          </div>
        </TabPane>
      </Tabs>
      <div class="secrecy" v-if="systemLevelSwitch">
        <div class="loginHexagon">
          <span class="hexagonSpan">{{ systemLevelTitle }}</span>
        </div>
        <div>{{ systemLevelTitle }}会议系统</div>
      </div>
    </div>
    <div class="footer">
      <img :src="loginLogoSrc"
           alt>
      <p>{{copyRight}}</p>
    </div>
  </div>
</template>

<script>
import Cookies from "js-cookie";
import verifyCode from "../components/verify-code/index.vue";

export default {
  components: {
    verifyCode
  },
  data () {
    let that = this
    const verifyCheked = (rule, value, callback) =>{
      if(that.verify){
         callback()
      }else{
        callback(new Error('验证码输入错误'));
      }
    }
    const pwdTopSecret = (rule, value, callback) =>{
      if(this.ispwdTop){
        var testPassword =/^(?=.*?[a-z])(?=.*?[A-Z])(?=.*?\d)(?=.*?[!#@*&.])[a-zA-Z\d!#@*&.]*$/;
        if(value && testPassword.exec(value) && 6 <=value.length&&value.length<=18 ){
          callback()
        }else{
          callback(new Error('密码需要6-18位包含大小写字母+数字+特殊符号'));
        }
      }else{
        callback()
      }
    }
    return {
      systemVersion:"",   // 接口版本号
      systemName:"无纸化后台管理系统",      // 系统名称
      ispwdTop:false,//是否开启强密码校验
      isvaerFiy:false,  //  是否显示验证码
      isverifyTop:false,//是否开启强验证码校验
      verify:!this.isvaerFiy,//验证码是否通过

      captchaImageSrc:"", // 验证码图片
      captchaKey:"", //验证码key

      versions: "V20.1.4.2.5",// 显示的当前版本号
      loadingLogin: false,// 登录按钮的状态
      cli: [".cli"],// 授权码文件格式
      timeCount: 0, // 定义倒计时
      loginButton: "登 录", // 按钮默认名称
      loginDisable: false, // 按钮禁用
      check: "",
      value: "tabPane",
      isActivated: true,
      uploadModal: false,// 上传激活文件modal
      file: null,//文件
      isimg: true,
      actCode: "",
      form: {
        userName: "",
        password: "",
        actCode: "",
        changeCode:'' //验证码
      },
      rules: {
        password: [
          { required: true, message: "密码不能为空", trigger: "blur" },
          { trigger: "blur",validator: pwdTopSecret }
        ],
        // changeCode: [ { validator: verifyCheked, trigger: 'blur' }],
        changeCode: [ { required: true, message: "验证码不能为空", trigger: 'blur' }],
        userName: [
          { required: true, trigger: 'blur', validator: this.userNameValidate }
        ]
      },
      loginTip: "",
      loginLogoSrc: require("../images/login/logo.png"), // 登录logo地址
      copyRight: "版权所有©杭州席媒科技有限公司",
      activationInfo: {
        cpuIds: "",
        isActive: false,
        expiryTime: null,
        encryptLevelSwitch: false,
      },
      systemLevelSwitch:false,    // 是否启动系统等级开关
      systemLevelTitle:"",        // 当前系统等级名称
      seen: false,                //密码的眼睛
    };
  },
  methods: {
    // 控制密码是否可见
     changeIcon() {
      this.seen = !this.seen;
    },
    // 获取图形验证码和强验证权限
    getSecurity(){
      this.$app.post("/verify/getVerify").then(res => {
        if (res.data.code == 0) {
          var newBol=res.data.data.value?JSON.parse(res.data.data.value):{isOpenDrawing:"false",isOpenStrongCheck:"false"};

          if(newBol.isOpenDrawing == 'true'){
            this.isvaerFiy=newBol.isOpenDrawing
            this.verify=false

            this.$app.post("/captcha").then(res => {
              if (res.data.code == 0) {
                this.captchaImageSrc = res.data.data.captchaImg;
                this.captchaKey = res.data.data.captchaKey;
              }
            })

          }else{
            this.isvaerFiy=false
            this.verify=true
          }
          this.isverifyTop=newBol.isOpenStrongCheck=='true'?true:false
        }
      });
    },
    refreshCaptcha(){
      this.$app.post("/captcha").then(res => {
        if (res.data.code == 0) {
          this.captchaImageSrc = res.data.data.captchaImg;
          this.captchaKey = res.data.data.captchaKey;
        }
      })
    },
    // 验证码
    isOk(bol){
      this.verify=bol
    },
    //
    userNameValidate (rule, value, callback) {
      if (!value) {
        callback(new Error("账户不能为空"));
      }
      let reg = new RegExp("[\\u4E00-\\u9FFF]+", "g");
      if (reg.test(value)) {
        callback(new Error("账户中不能含有汉字"));
      } else {
        callback()
      }
    },
    copyCpuId () {
      let container = this.$refs.container;
      this.$copyText(this.activationInfo.cpuIds, container);
      this.$Message.success("复制成功");
    },
    getactivationInfo () {
      this.$app.get("/system/activationInfo").then(res => {
        if (res.data.code == 0) {
          this.activationInfo = res.data.data;
          this.$store.state.app.encryptLevelSwitch = res.data.data.encryptLevelSwitch;
        }
      });
    },
    uploadFile () {
      if (this.file != null) {
        let formData = new FormData();
        formData.append("file", this.file);
        this.$app.post("/uploadLicense?r=" + Math.random(), formData)
          .then(res => {
            this.form.changeCode="";
            this.verify = false
            if (res.data.code == 0) {
              this.$Message.success("上传成功");
              this.isActivated = true;
            }

          });
      } else {
        this.$Message.error("请先选择要上传的文件");
      }
    },
    // 上传前
    handleUpload (file) {
      this.file = file;
      return false;
    },
    // 打开上传
    openUploadModal () {
      this.uploadModal = true;
      this.file = null;
    },
    formatDate (time) {
      let date = new Date(time);
      let year = date.getFullYear();
      let month = date.getMonth() + 1;
      let day = date.getDate();
      let hour = date.getHours();
      let minute = date.getMinutes();
      let second = date.getSeconds();
      return year + '-' + month + '-' + day + '  ' + hour + ':' + minute + ':' + second;
    },
    handleSubmit () {
      var that = this;
      let newForm = {};
      newForm.userName = this.form.userName;
      newForm.password = btoa(this.form.password);
      newForm.captchaKey = this.captchaKey;
      newForm.captchaText = this.form.changeCode;
      that.loginOk(newForm)
    },
    loginOk(newForm){
      var that = this;
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loadingLogin = true;
          this.$app.post("/login", newForm).then(res => {
            this.loadingLogin = false;
            if (res.data.code == 0) {
              // Cookies.set("setUserId", res.data.data.userId);
              sessionStorage.setItem("setUserId", res.data.data.userId);
              sessionStorage.setItem("userEncryptLevel", res.data.data.encryptLevel);
              sessionStorage.setItem("userName", res.data.data.userName);
              sessionStorage.setItem("userType", res.data.data.userType);
              sessionStorage.setItem("pwdExpired", res.data.data.pwdExpired);
              sessionStorage.setItem("logBackupSizeOver", res.data.data.logBackupSizeOver);
              sessionStorage.setItem("userCode", newForm.userName);


              localStorage.setItem("tenantId", res.data.data.tenantId);
              localStorage.setItem("setUserIds",  res.data.data.userId);
              localStorage.setItem("userNames",  res.data.data.userName);
              localStorage.setItem("userTypes", res.data.data.userType);

              localStorage.setItem("tenantId",  res.data.data.tenantId?res.data.data.tenantId:"1");
              // 设置头像
              let avatar = res.data.data.avatar;
              avatar = avatar == "" ? "/static/avatar.jpg" : res.data.data.uploadUrl + avatar;
              this.$store.commit(
                "setAvator",
                avatar
              );
              this.$app.setHeader(res.data.data.authCode);
              //util.setHeader(res.data.data.authCode);
              Cookies.set("userCount", this.form.userName);
              Cookies.set("user", res.data.data.userName);
              Cookies.set("access", 0);

              // this.$store.dispatch("getEnums", this);
              if (that.check == true) {
                localStorage.setItem("userName", that.form.userName);
                localStorage.setItem("password", that.form.password);
              } else {
                localStorage.removeItem("userName");
                localStorage.removeItem("password");
              }

              // 当快到提醒时间时 显示提醒信息
              if (res.data.data.deadLine <= this.$misc.countday) {
                // 授权码显示提醒
                this.loginTip =
                  "您的授权码有效期还有" + res.data.data.deadLine + "天";
                // 禁用按钮  给按钮改名字
                this.loginDisable = true;
                this.timeCount = this.$misc.countdown / 1000;
                this.loginButton = "还有" + this.timeCount + "秒进入系统";
                this.timeCount--;
                // 定时器
                let interval = setInterval(() => {
                  if (this.timeCount == 0) {
                    clearInterval(interval);
                    this.$store.dispatch("getEnums", {
                      vm:this,
                      callBack:this.login
                    });
                  }
                  this.loginButton = "还有" + this.timeCount + "秒进入系统";
                  this.timeCount--;
                }, 1000);
              } else {

                // 给按钮恢复值
                this.loginButton = "登录";
                this.loginDisable = false;
                this.$store.dispatch("getEnums", {
                  vm:this,
                  callBack:this.login
                });
              }
              //开启websocket
              if (this.$_commSocket) {
                this.$_commSocket.open();
              }
              // 登录成功重置中控布局种拖动菜单栏的初始位置
              sessionStorage.removeItem("controlUserBoxPos");
            } else if (res.data.code == 4) {
              this.isActivated = false;
              //this.$refs["codeForm"].resetFields();
              this.actCode = "";
              this.$Message.error(res.data.msg);
            } else {
              this.loginTip = res.data.msg;
              // this.$Message.error(res.data.msg);
            }
          });

        }else{
          if(!that.verify){
            that.$refs['verifyCode'].changeCode()
          }
        }
      });

    },
    getMessage () {
      var that = this;
      setTimeout(() => {
        let emums = JSON.parse(sessionStorage.getItem('emums'))
        that.$app.post("/notice/unread/classify/count", { noticeTypes: [emums.noticeType.waitAudit] }).then(res => {
          if (res.data.code == 0) {
            // 如果有未读消息则提示
            if (res.data.data.count) {
              that.$Notice.warning({
                duration: 5,
                name: 'auditTip',
                title: '提醒',
                render: h => {
                  return h('span', {
                    style: {
                      cursor: 'pointer'
                    },
                    on: {
                      click: () => {
                        // 先设置对应的会议室
                        // 当前的会议室id
                        var meetingRoomId = that.$store.state.app.meetingRoomId;
                        // 会议室集合
                        var meetingRoomList = that.$store.state.app.meetingRoomList;
                        // 审核记录中的会议室id集合
                        var roomIds = res.data.data.roomIds;
                        // 判断当前会议室没有在审核记录中的会议室id集合中
                        if (roomIds.indexOf(meetingRoomId) === -1) {
                          let roomNo = "";
                          for (let i = 0; i < meetingRoomList.length; i++) {
                            if (meetingRoomList[i].id == roomIds[0]) {
                              roomNo = meetingRoomList[i].roomNo;
                              break
                            }
                          }
                          // 则页面重新选择会议室
                          that.$misc.editCurrBoardRoom(that, roomIds[0],roomNo, (res) => {
                            if (res.code == 0) {
                              meetingRoomList.forEach(el => {
                                if (el.id == roomIds[0] && el.rType == 1) {
                                  that.$route.query['rType'] = 1
                                }
                              });
                              that.$store.commit("setMeetingRoomId", res.data.pkid);
                              that.$store.commit("setMeetingRoomNo", res.data.roomNo);
                              //重新获取websocket地址
                              that.$misc.getSocketInfo(that, res => {
                                if (res.code == 0) {
                                  that.$store.commit("setServicePath", { address: res.data.wAddress, vm: that });
                                } else {
                                  // this.$store.commit("setServicePath", "") ;
                                  that.$store.commit("setServicePath", { address: "", vm: that });
                                }
                                that.$store.commit("toggleReload", {
                                  vm: that, fn: () => {
                                    //如果是在终端切换会议室 也要刷新数据，强制将id改为0
                                    if (that.$route.query.id) {
                                      that.$route.query.id = 0;
                                    }
                                  }
                                });
                              });
                            }
                            // 跳转到我的审核页面
                            that.$router.push({
                              name: 'meeting-list',
                              // 跳转参数设置是审核页面参数
                              query: {
                                // 跳转列表标识，用于返回的时候跳转到那个列表中
                                jump: "meAudit",
                              },
                            })
                            // 关闭弹框
                            that.$Notice.close('auditTip')
                          });
                        } else {
                          // 跳转到我的审核页面
                          that.$router.push({
                            name: 'meeting-list',
                            // 跳转参数设置是审核页面参数
                            query: {
                              // 跳转列表标识，用于返回的时候跳转到那个列表中
                              jump: "meAudit",
                            },
                          })
                          // 关闭弹框
                          that.$Notice.close('auditTip')
                        }
                      }
                    }
                  }, `您有${res.data.data.count}条待审核会议，请及时处理。`)
                },
                onClose: () => {
                  that.$app.post("/notice/classify/read", { noticeTypes: [emums.noticeType.waitAudit] })
                }
              });
            }
          } else {
            that.$Message.error(res.data.msg);
          }
        });
      }, 800)
    },
    login () {
      if (this.$_isSjAdmin()) {
        this.$router.push({
          name: "log-list"
        });
      } else if(this.$_isSqAdmin() || this.$_isXtAdmin()){
        this.$router.push({
          name: "user-list"
        });
      } else{
        this.$router.push({
          name: "home_index"
        });
      }
      this.loginTip = null;
      this.$store.commit("clearAllTags");
      this.$store.commit("initOpenedList");
      // this.$store.dispatch("getUserModules", { vm: this });
      this.getMessage()
    },
    isbg () {
      switch (this.value) {
        case "tabPane":
          this.isimg = true;
          break;
        case "about":
          this.isimg = false;
          break;
        case "system":
          this.isimg = false;
          break;
        case "activationInfo":
          this.isimg = false;
          break;
        default:
          break;
      }
    },
    getSystemConfig(){
      this.$app
        .post("/paramSystem/getConfigList", 
          {
            configNos: [ 
              // 系统名称配置
              this.$store.state.configNos.systemConfigNos.system_name,
              // 系统版本配置
              this.$store.state.configNos.systemConfigNos.system_version,
              // 启用系统等级开关
              this.$store.state.configNos.systemConfigNos.system_level_switch,
              // 系统等级配置
              this.$store.state.configNos.systemConfigNos.system_level_config,
              // 系统密级
              this.$store.state.configNos.systemConfigNos.system_level,
            ]
          }
        )
        .then(res => {
          if (res.data.code == 0) {
            let levelConfigOptinosList = [];
            let systemLevel = "";
            res.data.data.map((item)=>{
              switch (item.configNo) {
                // 系统名称配置
                case this.$store.state.configNos.systemConfigNos.system_name:
                  this.systemName = item.configValue;
                  break;
                // 系统版本配置
                case this.$store.state.configNos.systemConfigNos.system_version:
                  if (item.configValue.trim() != "") {
                    this.systemVersion = item.configValue;
                  } else{
                    // 获取后端版本号
                    this.getSystemVersion();
                  }
                  break;
                
                // 启用系统等级开关
                case this.$store.state.configNos.systemConfigNos.system_level_switch:
                  this.systemLevelSwitch = JSON.parse(item.configValue);
                  break;

                // 系统等级配置
                case this.$store.state.configNos.systemConfigNos.system_level_config:
                  levelConfigOptinosList = JSON.parse(item.configValue).levelConfigOptinosList;

                  levelConfigOptinosList.map((list)=>{
                    if (list.optionValue == systemLevel) {
                      this.systemLevelTitle = list.optionName;
                    }
                  })
                  break;

                // 系统密级
                case this.$store.state.configNos.systemConfigNos.system_level:
                  systemLevel = item.configValue;
                  levelConfigOptinosList.map((list)=>{
                    if (list.optionValue == item.configValue) {
                      this.systemLevelTitle = list.optionName;
                    }
                  })
                  break;
              
                default:
                  break;
              }
            })
          }
        })
    },
    getSystemVersion(){
      this.$app.post("/system/version", {})
        .then(res => {
          if (res.data.code == 0) {
            this.systemVersion = res.data.data;
          }
        });
    },
  },
  computed: {
    isConnect () {
      return this.$store.state.app.isConnect;
    }
  },
  watch: {
    isConnect (val) {
      if (!this.isConnect) {
        this.$Message.destroy();
        this.$Message.error({
          content: "抱歉，连接失败，请检查网络或查看服务器是否开启，并刷新重试",
          duration: 0, closable: true
        });
        this.$store.commit("changeConect", true);
      }
    }
  },
  mounted () {
    // 判断是否是标准版的
    if (this.$misc.isStandard) {
      // 是则替换版本号
      this.versions = "V11.2.5"
    }
    this.getactivationInfo();
    if (!this.isConnect) {
      this.$Message.destroy();
      this.$Message.error({ content: "抱歉，连接失败，请检查网络或查看服务器是否开启，并刷新重试", duration: 0, closable: true });
      this.$store.commit("changeConect", true);
    }
    var username = localStorage.getItem("userName");
    var password = localStorage.getItem("password");
    if (username != "" && username != undefined && username != null) {
      this.form.userName = username;
      this.form.password = password;
      this.check = true;
    }
    this.getSecurity()
    // 获取版本号和系统名称配置
    this.getSystemConfig();
  }
};
</script>

<style>
.activationInfoClass {
  font-size: 18px;
  margin: 20px 14px;
}

.activationInfoClass > button {
  margin-left: 10px;
}

.activationInfoClass > span:first-child {
  width: 78px;
  display: inline-block;
  text-align: right;
}
.secrecy{
  position: absolute;
  top: 0;
  display: flex;
  color: #2d8cf0;
  align-items: center;
  top: 3%;
  right: 4%;
}

.loginHexagon {
  background-image: url("../images/secrecy1.png");
  background-size: 100% 100%;
  width: 28px;
  height: 32px;
  margin-right: 5px;
  position: relative;

}
.hexagonSpan{
  position: absolute;
  color: #fff;
  top: 7px;
  font-size: 10px;
  left: 4px;
  letter-spacing: 1px;
}

</style>
