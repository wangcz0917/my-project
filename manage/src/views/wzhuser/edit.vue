<style lang="less" scoped>
#userEdit {
  .advOpation {
    float: right;
    cursor: pointer;
    span {
      color: #2097f3;
      font-size: 14px;
      vertical-align: middle;
    }
    i {
      vertical-align: middle;
    }
  }
  .formInput {
    width: 100%;
    /deep/.inline {
      // width: 100%;
      max-width: 200px;
      background-color: #fff;
      box-sizing: border-box;
      border-radius: 4px;
      box-shadow: 0 1px 6px #999 !important;
      z-index: 900;
      border-radius: 3px;
      .ivu-cascader-menu {
        width: 200px;
        .ivu-cascader-menu-item {
          width: 100%;
          .w-full {
            overflow: hidden;
            white-space: nowrap;
            text-overflow: ellipsis;
          }
        }
      }
    }
  }
}
</style>

<template>
  <div id="userEdit">
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon>
          {{pagetitle}}
        </p>

        <Form class="step-form"
              ref="step"
              :model="step"
              :rules="stepRules"
              :label-width="100">
          <FormItem label="人员名称："
                    prop="userName">
            <Input v-model.trim="step.userName"
                   type="text"
                   :maxlength="15"
                   @on-blur="synchroData"
                   placeholder="请输入人员名称"
                   :disabled="isSqAdmin" />
          </FormItem>
          <FormItem label="人员账户："
                    prop="userCode">
            <Input v-model.trim="step.userCode"
                   type="text"
                   :maxlength="64"
                   placeholder="请输入人员账户"
                   :disabled="isSqAdmin" />
          </FormItem>
          <FormItem label="人员拼音："
                    prop="userNamePinyin">
            <Input v-model.trim="step.userNamePinyin"
                   type="text"
                   :disabled="true"
                   :maxlength="255"
                   placeholder="人员拼音根据名称自动生成" />
          </FormItem>
          <FormItem label="电话号码："
                    prop="phone">
            <Input v-model.trim="step.phone"
                   type="text"
                   :maxlength="255"
                   placeholder="请输入电话号码"
                   :disabled="isSqAdmin" />
          </FormItem>
          <FormItem label="人员昵称："
                    prop="nickname">
            <Input v-model.trim="step.nickname"
                   type="text"
                   :maxlength="15"
                   placeholder="请输入人员昵称"
                   :disabled="isSqAdmin" />
          </FormItem>
          <FormItem label="人员密级："
                    prop="encryptLevel"
                    v-if="$misc.getSecrecySystem()">
            <RadioGroup v-model.trim="step.encryptLevel">
                <Radio 
                  v-for="item,index in encryptLevelListU" 
                  :key="index" 
                  :label="item.optionValue"
                  :disabled="isSqAdmin">
                  {{ item.optionName }}
                </Radio>
            </RadioGroup>
          </FormItem>
          <div v-if="showPassword">
            <FormItem label="密码："
                      prop="userPwd">
              <Input v-model.trim="step.userPwd"
                      type="password"
                      placeholder="请输入密码（默认密码：DeskMedia123@）"
                      :maxlength="64" />
            </FormItem>

            <FormItem label="确认密码："
                      prop="userPwd2">
              <Input v-model.trim="step.userPwd2"
                      type="password"
                      placeholder="请输入确认密码（默认密码：DeskMedia123@）"
                      :maxlength="64" />
            </FormItem>
          </div>
          <FormItem label="用户性别：">
            <RadioGroup v-model.trim="step.userSex">
              <Radio :label="1" :disabled="isSqAdmin">男</Radio>
              <Radio :label="2" :disabled="isSqAdmin">女</Radio>
              <Radio :label="0" :disabled="isSqAdmin">其他</Radio>
            </RadioGroup>
          </FormItem>
          <FormItem label="用户语言：">
            <Select v-model="step.userLanguage" style="width:200px" :disabled="isSqAdmin">
              <Option v-for="item in userLanguageList" :value="item.value" :key="item.value">{{ item.name }}</Option>
            </Select>
          </FormItem>
          <FormItem label="隶属公司："
                    prop="company">
            <Input v-model.trim="step.company"
                   type="text"
                   :maxlength="32"
                   placeholder="请输入隶属公司"
                   :disabled="isSqAdmin" />
          </FormItem>

          <FormItem label="职务名称："
                    prop="userRank">
            <Input v-model.trim="step.userRank"
                   type="text"
                   :maxlength="32"
                   placeholder="请输入职务名称"
                   :disabled="isSqAdmin" />
          </FormItem>
          <FormItem label="所属部门："
                    prop="dpts"
                    class="formInput">
              <!-- <Treeselect
                  :multiple="true"
                  :options="groupList"
                  :flat="true"
                  :sort-value-by="sortValueBy"
                  :normalizer="deptNormalizer"
                  :default-expand-level="1"
                  :searchable="false"
                  openDirection="bottom"
                  placeholder="请输入所属部门"
                  v-model="step.dpts"
                  noOptionsText="暂无数据"
                  /> -->

                <Tag  
                  v-for="item,index in selectedTreeData"
                  @on-close="closeGroup(index,item.id)" 
                  :key="item.id" 
                  :name="item.title" 
                  :closable="isSqAdmin?false:true">
                  {{ item.title }}
                </Tag>
                <Button :disabled="isSqAdmin" icon="ios-plus-empty" type="dashed" size="small" @click="clickGroup">选择部门</Button>
          </FormItem>

          <FormItem label="职位："
                    class="formInput"
                    prop="grouprank">
            <!-- <cascaderMulti placeholder="请输入职位"
                           @on-change="array => end_code = array"
                           :data="rankList"
                           v-model.trim="step.grouprank"
                           :multiple="true"
                           :filterable="false"
                           change-on-select></cascaderMulti> -->
            <!-- <Treeselect
                  :multiple="true"
                  :options="rankList"
                  :flat="true"
                  :sort-value-by="sortValueBy"
                  :normalizer="normalizer"
                  :default-expand-level="1"
                  :searchable="false"
                  openDirection="bottom"
                  placeholder="请输入职位"
                  v-model="step.grouprank"
                  noOptionsText="暂无数据"
                  /> -->
                <Tag 
                  v-for="item,index in selectedRankData" 
                  @on-close="closeRank(index,item.id)" 
                  :key="item.id" 
                  :name="item.title" 
                  :closable="isSqAdmin?false:true">
                  {{ item.title }}
                </Tag>
                <Button :disabled="isSqAdmin" icon="ios-plus-empty" type="dashed" size="small" @click="clickRank">选择职位</Button>
          </FormItem>
          <FormItem label="离线登录设备："
                    prop="userRank">
            <Input v-model.trim="step.macCheckClick"
                   type="text"
                   placeholder="请输入Mac地址"
                   :disabled="isSqAdmin" />
          </FormItem>
          <FormItem label="设备检测地址："
                    prop="userRank">
            <Input v-model.trim="step.macCheckUsb"
                   type="text"
                   placeholder="请输入Type-C设备检测地址"
                   :disabled="isSqAdmin" />
          </FormItem>
          <transition-group name="fade">
            <div v-if="advOption"
                 :key="1">
              <FormItem label="借阅卡ID：" prop="borrowReturnCardId" >
                <Input v-model.trim="step.borrowReturnCardId"
                       type="text"
                       :maxlength="50"
                       placeholder="请输入借阅卡ID"
                       :disabled="isSqAdmin" />
              </FormItem>
              <FormItem label="身份识别卡号："
                        prop="userCardNumber">
                <Input v-model.trim="step.userCardNumber"
                       type="text"
                       :maxlength="50"
                       placeholder="请输入身份识别卡号"
                       :disabled="isSqAdmin" />
              </FormItem>
              <FormItem label="排序：">
                <InputNumber :disabled="isSqAdmin" style="width:100%" v-model.trim="step.userSort" :min="1" :max="9999" ></InputNumber>
              </FormItem>

              <FormItem label="联系信息："
                        prop="contactInfo">
                <Input v-model.trim="step.contactInfo"
                       type="text"
                       :maxlength="255"
                       placeholder="请输入联系信息"
                       :disabled="isSqAdmin" />
              </FormItem>

              <FormItem label="人员邮箱："
                        prop="email">
                <Input v-model.trim="step.email"
                       type="text"
                       :maxlength="255"
                       placeholder="请输入邮箱"
                       :disabled="isSqAdmin" />
              </FormItem>
              <!-- 暂时隐藏上传人脸图片功能 -->
<!--              <FormItem label="上传人脸图片：" prop="images">
                <upload-files
                  ref="uploadFace"
                  name="图片"
                  :formatArr="[4]"
                  :multiple="false"
                  @beforeUpload="beforeUploadFace"
                  :fileWidth="150"
                  :fileHeight="150"
                  :editData="editFaceImages"
                  @onRemove="editRembeFileFace"
                ></upload-files>
              </FormItem>-->
              <FormItem label="上传头像：">
                <div v-if="isSqAdmin" style="height: 150px;width: 150px;">
                  <span v-if="!this.editData || !this.editData.src">
                    暂无头像
                  </span>
                  <img v-else style="width: 100%;height: 100%;" :src="this.editData.src" alt="">
                </div>
                <upload-files ref="upload"
                              name="图片"
                              :formatArr="[4]"
                              :multiple="false"
                              @beforeUpload="beforeUpload"
                              :fileWidth="150"
                              :fileHeight="150"
                              :editData="editData"
                              @onRemove="editRembeFile"
                              :max-size="512"
                              v-else></upload-files>
              </FormItem>
            </div>
          </transition-group>
          <div class="advOpation"
               @click="toggleAdv">
            <span>高级</span>
            <Icon :type="advOption?'android-arrow-dropup-circle':'android-arrow-dropdown-circle'"
                  size="20"
                  color="#2097f3"></Icon>
          </div>
          <div style="clear:both;"></div>
          <FormItem label class="last-item-btn" style="margin-top:10px;">
            <Button @click="handleBack"
                    style="width:100px; margin-right:20px;">返回</Button>
            <!-- 授权按钮要sqadmin和开启安全等级系统才展示 -->
            <Button @click="clickAuthorize"
                    v-if="isSqAdmin && $misc.getSecrecySystem()"
                    style="width:100px;" type="primary">授权</Button>
            <Button @click="handleSubmit" :loading="isLoading"
                    v-else-if="!isSqAdmin"
                    style="width:100px;" type="primary">保存</Button>
          </FormItem>
        </Form>
      </Card>
    </Row>

    <!--选择组织弹框-->
    <Modal
      :mask-closable="false"
      title="组织架构"
      v-model.trim="groupMode"
      width="550"
    >
        <!-- @getUserInfo="getDataList" -->
       <DepartmentMode
        height="535"
        ref="departmentMode"
        :isShowBtn="false"
        :isBtnType="true"
        :isSignSelect="true"
      ></DepartmentMode>
      <div slot="footer">
        <Button type="text" @click="groupMode = false">关闭</Button>
        <Button type="primary" @click="confirmGroup">确定</Button>
      </div>
    </Modal>

    <!--选择职位弹框-->
    <Modal
      :mask-closable="false"
      title="职位"
      v-model.trim="rankMode"
      width="550"
    >
        <!-- @getUserInfo="getDataList" -->
       <DepartmentMode
        height="535"
        ref="rankMode"
        :isShowBtn="false"
        :isBtnType="true"
        :isSignSelect="true"
        :isRank="true"
      ></DepartmentMode>
      <div slot="footer">
        <Button type="text" @click="rankMode = false">关闭</Button>
        <Button type="primary" @click="confirmRank">确定</Button>
      </div>
    </Modal>
    <!-- 授权 -->
    <AuthorizeModal
      ref="authorizeModal"
      @handleStatusChange="handleStatusChange"
      :statusEnums="userStatusEnums"
      :systemObj="systemObj">
    </AuthorizeModal>
  </div>
</template>

<script>
import UploadFiles from '@/components/upload-files/upload-files';
import DepartmentMode from "@/components/department-mode/department-mode";
import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
export default {
  components: {
    UploadFiles,
    DepartmentMode,
    AuthorizeModal
  },
  data () {
    const validatePassCheck = (rule, value, callback) => {
      if (value !== this.step.userPwd) {
        callback(new Error("两次密码输入不一致，请确认后重试!"));
      } else {
        callback();
      }
    };

    const validateEmail = (rule, value, callback) => {
      let emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (value && !emailRegex.test(value)) {
        callback(new Error("请输入有效的电子邮件地址!"));
      } else {
        callback();
      }
    };

    return {
      userLanguageList:[
        {
          value: 1,
          name: '中文'
        },
        {
          value: 2,
          name: '英文'
        },
      ],
      okLoading:false,        // 部门弹框确认加载中
      groupMode:false,        // 部门弹框
      selectedTreeData:[],    // 已选择部门
      selectedRankData:[],    // 已选择职位
      rankMode:false,         // 职位弹框
      oldName:'',//人员名称做对比用
      pkid: "",
      editData: {},
      editFaceImages:{},// 人脸图片数据
      pagetitle: " 编辑用户",
      showPassword: true,
      advOption: false, //高级选项显示隐藏
      isLoading:false,
      encryptLevelListU:[],
      step: {
        userNamePinyin: "",
        userCode: "",
        userPwd: "",
        userPwd2: "",
        userName: "",
        nickname: "",
        encryptLevel: 5,
        userSex: 0,
        phone: "",
        email: "",
        company: "",
        userRank: "",
        group: [],
        dpts: [],
        grouprank: [],
        userCardNumber: "",
        borrowReturnCardId:null,
        userSort: 9999,
        contactInfo: "",
        avatar: null,
        images: "",// 人员图片数据
        macCheckClick:'',
        macCheckUsb:'',
        userLanguage:1,   // 用户语言
      },
      sortValueBy: 'INDEX',
      //  处理树形结构
      normalizer(node) {
        return {
          id: node.value,
          label: node.label,
          children: node.children && node.children.length > 0 ? node.children: 0,
        }
      },
      //  处理部门树形结构
      deptNormalizer(node) {
        return {
          id: node.id,
          label: node.title,
          children: node.children && node.children.length > 0 ? node.children: 0,
        }
      },
      stepRules: {
        // 人员拼音验证
        userNamePinyin: [
          { required: true, message: "请输入人员拼音", trigger: "blur" },
        ],
        userCode: [
          { required: true, trigger: "blur", validator: this.validateUserCode },
          { trigger: 'change', validator: this.limitTheCharacterUserCode },
          { trigger: 'blur', validator: this.$misc.validateInput }
        ],
        userPwd: [
          { required: this.$misc.getSecrecySystem()? true : false, message: "请输入密码" },
          { trigger: 'blur', validator: this.setPasswordValidator },
          { trigger: 'change', validator: this.setPasswordValidator },
        ],
        userPwd2: [
          { required: this.$misc.getSecrecySystem()? true : false, message: "请输入确认密码" },
          { validator: validatePassCheck, trigger: "blur" },
        ],
        userName: [
          { required: true, message: "请输入名称", trigger: "blur" },
          // {trigger:'blur',validator:this.userNameCheck},
          { trigger: 'blur', validator: this.generateThePinyin },
          { trigger: 'change', validator: this.limitTheCharacter },
          { trigger: 'blur', validator: this.limitTheCharacter },
          { trigger: 'blur', validator: this.$misc.validateInput }
        ],
        nickname: [
          { required: true, message: "请输入昵称", trigger: "blur" },
          { trigger: 'blur', validator: this.nickNameCheck },
          { trigger: 'change', validator: this.limitTheCharacter },
          { trigger: 'blur', validator: this.limitTheCharacter },
          { trigger: 'blur', validator: this.$misc.validateInput }
        ],
        phone: [
          {trigger: 'blur', validator: this.$misc.validateInput }
          , { trigger: 'blur', validator: this.phoneVerify }
        ],
        email: [
          { trigger: 'blur', validator: this.$misc.validateInput },
          { trigger: 'blur', validator: validateEmail }
        ],
        company: [
          { trigger: 'blur', validator: this.$misc.validateInput }
        ],
        userRank: [
          { trigger: 'blur', validator: this.$misc.validateInput }
        ],
        userCardNumber: [
          { trigger: 'blur', validator: this.$misc.validateInput }
        ],
        borrowReturnCardId: [
          { trigger: 'blur', validator: this.$misc.validateInput }
        ],
        contactInfo: [
          { trigger: 'blur', validator: this.$misc.validateInput }
        ],
      },
      groupList: [],
      rankList: [],
      macCheckClick_old:"",
      macCheckUsb_old:"",
      // 是否授权会议室管理员
      isSqAdmin: false,
      // 人员状态枚举
      userStatusEnums:{},
      // 授权内容
      systemObj:{},
    };
  },
  methods: {
    // 点击授权
    clickAuthorize(){
      this.$refs.authorizeModal.authModal = true;
    },
    // 改变人员状态
    handleStatusChange(formValidate){
      let params = {
        userIds: [this.$route.query.id],
        status: formValidate.status,
        authorizedRemark: formValidate.authorizedRemark,
      }
      this.$app.post("/user/updateStatus", params).then(res =>{
        if (res.data.code == 0) {
          this.$Message.success("操作成功");
          this.$router.push({
            name: "user-list"
          });
        } else {
          this.$Message.error(res.data.msg);
        }
      })
    },
    setPasswordValidator(rule, value, callback){
      if (!this.$misc.getSecrecySystem()) {
        callback();
      } else{
        this.$misc.setPasswordValidator(rule, value, callback, this.step.encryptLevel)
      }
    },
    // 点击选择职位
    clickRank(){
      this.$refs.rankMode.departmentIds = JSON.parse(JSON.stringify(this.step.grouprank));
      this.$refs.rankMode.treeTitleList = JSON.parse(JSON.stringify(this.selectedRankData));
      this.rankMode = true;
    },
    // 保存职位
    confirmRank(){
      if (this.$refs.rankMode.isChangeCheck) {
        this.selectedRankData = JSON.parse(JSON.stringify(this.$refs.rankMode.treeTitleList));
        this.step.grouprank = [];

        this.selectedRankData.map((item)=>{
          this.step.grouprank.push(item.id);
        })
      }

      this.rankMode = false;
 
      this.$refs.step.validateField('grouprank');
    },
    // 删除职位
    closeRank(index,id){
      this.selectedRankData.splice(index,1);

      this.$refs.rankMode.departmentIds.map((item,index)=>{
        if (item == id) {
          this.$refs.rankMode.departmentIds.splice(index,1)
        }
      })

      this.$refs.rankMode.treeTitleList.map((item,i)=>{
        if (item.id == id) {
          this.$refs.rankMode.treeTitleList.splice(index,1)
        }
      })
      
      this.step.grouprank.splice(index,1);

      this.$refs.step.validateField('grouprank');
    },
    // 点击选择部门
    clickGroup(){
      this.$refs.departmentMode.departmentIds = JSON.parse(JSON.stringify(this.step.dpts));
      this.$refs.departmentMode.treeTitleList = JSON.parse(JSON.stringify(this.selectedTreeData));
      this.groupMode = true;
    },
    // 保存选择的部门信息
    confirmGroup(){
      if (this.$refs.departmentMode.isChangeCheck) {
        this.selectedTreeData = JSON.parse(JSON.stringify(this.$refs.departmentMode.treeTitleList));
        this.step.dpts = [];

        this.selectedTreeData.map((item)=>{
          this.step.dpts.push(item.id);
        })
      }

      this.groupMode = false;

      this.$refs.step.validateField('dpts');
    },
    // 删除选中部门
    closeGroup(index,id){
      this.selectedTreeData.splice(index,1);

      this.$refs.departmentMode.departmentIds.map((item,index)=>{
        if (item == id) {
          this.$refs.departmentMode.departmentIds.splice(index,1)
        }
      })

      this.$refs.departmentMode.treeTitleList.map((item,i)=>{
        if (item.id == id) {
          this.$refs.departmentMode.treeTitleList.splice(index,1)
        }
      })
      
      this.step.dpts.splice(index,1);

      this.$refs.step.validateField('dpts');
    },
    // 人员姓名输入之后同步数据事件
    synchroData() {
      // 判断数据不为空
      if (this.step.userName) {
        // 不为空同步修改人员昵称
        this.step.nickname = this.step.userName;
      }
    },
    beforeUpload (file) {
      let that = this;
      this.checkedImgWidthHeight(file, function (width, height) {
        if (width > 150 || height > 150) {
          that.$Message.warning('请上传宽度和高度在150px以内的图片！');
          that.$refs.upload.clearFiles();
        } else {
          that.step.avatar = file;
        }
      })
    },
    beforeUploadFace(file) {
      let that = this;
      this.checkedBase64(file, function (base64) {
        // that.$refs.uploadFace.clearFiles();
        that.step.images = base64.split('base64,')[1];
      })
    },
    checkedBase64(file, whenReady) {
      let reader = new FileReader;
      reader.onload = function (evt) {
        let image = new Image();
        image.onload = function () {
          let base64 = evt.target.result
          if (whenReady) whenReady(base64);
        };
        image.src = evt.target.result;
      };
      reader.readAsDataURL(file);
    },
    editRembeFileFace() {
      this.editFaceImages = {};
      this.step.images = null;
    },
    checkedImgWidthHeight (file, whenReady) {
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
    editRembeFile () {
      this.editData = {};
      this.step.avatar = null;
    },
    //限制字符大小
    limitTheCharacter (rule, value, callback) {
      if (value.length > 15) {
        callback(new Error("最多输入15个字符"));
      } else {
        callback();
      }
    },
    // 限制账号名称字符大小
    limitTheCharacterUserCode (rule, value, callback) {
      if (value.length > 25) {
        callback(new Error("最多输入25个字符"));
      } else {
        callback();
      }
    },
    // 人员名称生成拼音
    generateThePinyin (rule, value, callback) {
      var that = this

      // 请求获取人员名称生成拼音
      this.$app.get("/user/generateThePinyin", { "userName": value }).then(res => {
        // 判断获取数据有效
        if (res.data.code === 0) {
          if(that.isLoading && that.oldName == value){ //处理名称相同是点击保存修改人员账号
            return
          }
          that.oldName = value
          // 赋值人员拼音
          this.step.userNamePinyin = res.data.data;
          // 并且人员名称的拼音赋值到人员账户中
          this.step.userCode = res.data.data;
        }
      });
      // 验证成功
      callback();
    },
    userNameCheck (rule, value, callback) {
      if (this.step.nickname == "") {
        this.$app.get("/user/check", { "id": this.$route.query.id, "nickName": value }).then(res => {
          if (res.data.code != "0") {
            callback(new Error("姓名重复，请修改姓名"));
          } else {
            callback();
          }
        })
      } else {
        callback();
      }
    },
    nickNameCheck (rule, value, callback) {
      this.$app.get("/user/check", { "id": this.$route.query.id, "nickName": value }).then(res => {
        if (res.data.code != "0") {
          callback(new Error("昵称重复，请修改昵称"));
        } else {
          callback();
        }
      })
    },
    phoneVerify (rule, value, callback) {
      if (value == "") {
        callback();
      } else {
        if (!/^(13[0-9]|14[01456879]|15[0-35-9]|16[2567]|17[0-8]|18[0-9]|19[0-35-9])\d{8}$/.test(value)) {
          callback(new Error("手机号码格式不正确"));
        } else {
          this.$app.post("/user/check/phone", {id: this.$route.query.id, phone: value}).then(res => {
            if (res.data.code == 1) {
              callback(new Error("该手机号码已被绑定，请更换"));
            } else {
              callback();
            }
          })
        }
      }
    },
    validateUserCode (rule, value, callback) {
      if (!value) {
        callback(new Error("人员账户不能为空"));
      }
      let reg = new RegExp("[\\u4E00-\\u9FFF]+", "g");
      if (reg.test(value)) {
        callback(new Error("账户中不能含有汉字"));
      }
      var pkid = this.$route.query.id;
      this.$app
        .post("/user/validationCode", { pkid: pkid, userCode: value })
        .then(res => {
          if (res.data.data == 1) {
            return callback(new Error("人员账户已存在"));
          } else {
            callback();
          }
        });
    },
    validateInput (rule, value, callback) {
      var regEn = /[`~!@#$%^&*()_+<>?:"{},.\/;'[\]]/im,
        regCn = /[·！#￥（——）：；“”‘、，|《。》？、【】[\]]/im;
      if (regEn.test(value) || regCn.test(value)) {
        return callback(new Error("包含特殊字符"));
      } else {
        return callback();
      }
    },
    handleSubmit () {
      this.isLoading = true
      this.$refs["step"].validate(valid => {
        if (valid) {
          let formData = new FormData();
          var pkid = this.$route.query.id;
          if (pkid != null && pkid != "") {
            formData.append("pkid", this.$route.query.id);
          }
          // 人员拼音
          formData.append("userNamePinyin", this.step.userNamePinyin);
          formData.append("userCode", this.step.userCode);
          formData.append("userPwd", this.step.userPwd);
          formData.append("userPwd2", this.step.userPwd2);
          formData.append("userName", this.step.userName);
          formData.append("nickname", this.step.nickname);
          formData.append("encryptLevel", this.step.encryptLevel);
          formData.append("userSex", this.step.userSex);
          formData.append("phone", this.step.phone);
          formData.append("email", this.step.email);
          formData.append("company", this.step.company);
          formData.append("userRank", this.step.userRank);
          formData.append("group", this.step.group);
          formData.append("dpts", this.step.dpts);
          formData.append("grouprank", this.step.grouprank);
          formData.append("userCardNumber", this.step.userCardNumber);

          formData.append("userSort", this.step.userSort);
          formData.append("contactInfo", this.step.contactInfo);
          formData.append("avatar", this.step.avatar?this.step.avatar:'');
          formData.append("borrowReturnCardId",this.step.borrowReturnCardId?this.step.borrowReturnCardId:'');
          formData.append("userDetail.macCheckClick", this.step.macCheckClick);
          formData.append("userDetail.macCheckUsb", this.step.macCheckUsb);
          formData.append("userDetail.userLanguage", this.step.userLanguage);
          // 人员数据
          formData.append("images",this.step.images);
          this.$app.post("/user/savenormalUser", formData).then(res => {
            if (res.data.code == 0) {
              
              this.$Message.success("保存成功");
              const clientType = this.$store.state.app.enums.clientType;
            //  离线登录设备或设备检测地址 有改动就发送命令
              if(this.macCheckClick_old!=this.step.macCheckClick || this.macCheckUsb_old!=this.step.macCheckUsb){
                this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                  "reloadUserInfo",
                    {userId:this.pkid},
                    null,
                    null,
                    null,
                    null,
                    [clientType.PAD],
                    "Allow"
                )
              }
              this.$router.push({
                name: "user-list"
              });
            } else {
              this.$Message.error(res.data.msg);
            }
            this.isLoading = false
          });
        }else{
          this.isLoading = false
        }
      });
    },
    handleBack () {
      this.$router.push({
        name: "user-list"
      });
    },
    //展开折叠高级选项
    toggleAdv () {
      this.advOption = !this.advOption;
    },
    getDpts () {
      //部门
      this.$app
        .post("/dept/getDepartmentList", {
          pageSize: this.pageSize,
          pageNo: parseInt(this.currentPage)
        })
        .then(res => {
          if (res.data.code == 0) {
            this.groupList = res.data.data.data?res.data.data.data:[];
          }
        });
    },
    getRanks () {
      //职位
      this.$app
        .post("/position/getUserRankEMU", {
          pageSize: this.pageSize,
          pageNo: parseInt(this.currentPage)
        })
        .then(res => {
          if (res.data.code == 0) {
            this.rankList = res.data.data;
          }
        });
    },
    getDataList () {
      if (this.pkid != null && this.pkid != "") {
        this.$app.post("/user/get", { userId: this.pkid }).then(res => {
          if (res.data.code == 0) {
           
            this.editData = {
              name: '',
              src:res.data.data.avatarPath==""?"": res.data.data.uploadUrl + res.data.data.avatarPath
            };
            let tmpData = res.data.data;
            // 判断人员人脸数据不为空
            if (tmpData.userFacePath && tmpData.userFacePath !== "") {
              // 则组装人员人脸请求地址路径
              tmpData.userFacePath = tmpData.uploadUrl + tmpData.userFacePath;
            }
            // 人脸图片地址
            this.editFaceImages = {
              name: '',
              src: tmpData.userFacePath
            };
            // 人员图片地址数据
            this.step.userFacePath = tmpData.userFacePath;
            this.step.avatar = tmpData.avatarPath;
            this.step.company = tmpData.company;
            this.step.contactInfo = tmpData.contactInfo;
            this.step.fillTime = tmpData.fillTime;
            this.step.nickname = tmpData.nickname;
            this.step.encryptLevel = tmpData.encryptLevel != null && tmpData.encryptLevel >= 1 && tmpData.encryptLevel <= 5 ? tmpData.encryptLevel : 5;
            this.step.phone = tmpData.phone;
            this.step.pkid = tmpData.pkid;
            this.step.userCardNumber = tmpData.userCardNumber;
            this.step.smallAvatarPath = tmpData.smallAvatarPath;
            this.step.macCheckClick = tmpData.userDetail.macCheckClick
            this.step.macCheckUsb = tmpData.userDetail.macCheckUsb
            this.step.borrowReturnCardId = tmpData.borrowReturnCardId
            this.step.userLanguage = tmpData.userDetail.userLanguage

            // 对比
            this.macCheckClick_old = tmpData.userDetail.macCheckClick
            this.macCheckUsb_old = tmpData.userDetail.macCheckUsb
            // 人员拼音
            this.step.userNamePinyin = tmpData.userNamePinyin;
            this.step.userCode = tmpData.userCode;
            this.step.userName = tmpData.userName;
            this.oldName = tmpData.userName;
            this.step.userRank = tmpData.userRank;
            this.step.userSex = tmpData.userSex;
            this.step.userStatus = tmpData.userStatus;
            this.step.userType = tmpData.userType;
            this.step.email = tmpData.email;
            this.step.userSort = Number(tmpData.userSort);
            this.step.userPwd = "";
            this.step.userPwd2 = "";
            this.showPassword = false;
            this.getUserDepartmentList(this.pkid);
            this.getUserPositionList(this.pkid);
            this.systemObj.originallyText = tmpData.authorizedContent;
          } else {
            this.$Message.error(res.data.msg);
          }
        });
      } else {
        this.pagetitle = " 新增用户";

        // this.encryptLevelListU=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelListU))

        this.step.encryptLevel=this.encryptLevelListU[0].optionValue

        //获取排序最大值
        // this.$misc.getMaxSort(this, "/user/findUserMaxSort", null, res => {
        //   this.step.sort = res;
        // });
      }

    },
    // 获取人员所属的部门
    getUserDepartmentList(id){
      this.$app.post("/user/getUserDepartmentList", { userId: id }).then(res => {
        if (res.data.code == 0) {
          var dpts = [];
          this.selectedTreeData = [];
          // this.$refs.departmentMode.departmentIds = [];
          for (var i = 0; i < res.data.data.length; i++) {
            dpts.push(res.data.data[i].departmentId);
            // this.$refs.departmentMode.departmentIds.push(res.data.data[i].departmentId);
            this.selectedTreeData.push({
              id: res.data.data[i].departmentId,
              title: res.data.data[i].departmentName
            })
          }

          // this.$refs.departmentMode.treeTitleList = this.selectedTreeData;

          this.step.dpts = dpts;
        }
      });
    },
    // 获取人员所属的职位
    getUserPositionList(id){
      this.$app.post("/user/getUserPositionList", { userId: id }).then(res => {
        if (res.data.code == 0) {
          var grouprank = [];
          this.selectedRankData = [];
          for (var i = 0; i < res.data.data.length; i++) {
            grouprank.push(res.data.data[i].positionId);
            this.selectedRankData.push({
              id: res.data.data[i].positionId,
              title: res.data.data[i].positionName
            })
          }

          this.step.grouprank = grouprank;
        }
      });
    },
    
    getEncryptLevelSwitch () {
      // 密级开关
      let tenantId = localStorage.getItem("tenantId");
      var param={}
      param.businessConfigList=[{ 
        businessId: tenantId, 
        configNos: [
          this.$store.state.configNos.tenantonfigNos.enable_meeting_secret_level,
        ] 
      }]
      this.$app.post("/config", param).then(res => {
        var businessConfigList=res.data.data.businessConfigList
        if (res.data.code == 0 && businessConfigList.length>0) {
          businessConfigList.map((item)=>{
            switch (item.configNo) {
              // 密级是否开启
              case this.$store.state.configNos.tenantonfigNos.enable_meeting_secret_level:
                  this.isEncrypt = item.configValue == 1;
                break;
              default:
                break;
            }
          })
        }
      })
    },

  },
  mounted () {
    this.isSqAdmin = this.$_isSqAdmin();
    let userLanguageEnum =sessionStorage.getItem('userLanguageEnum');
    
    if (!userLanguageEnum) {
      this.$app.post("/user/languageList", {}).then(res => {
        if (res.data.code == 0) {
          sessionStorage.setItem('userLanguageEnum',JSON.stringify(res.data.data));
          this.userLanguageList = res.data.data;
        }
      })
    } else{
      this.userLanguageList =  JSON.parse(userLanguageEnum);
    }

    // //console.log(this.$route.query.id);
    this.getDataList();

  },
  created () {
    this.userStatusEnums = JSON.parse(sessionStorage.getItem('emums')).userStatusEnums;

    this.encryptLevelListU=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelListU))

    var encryptLevelListS=this.$store.state.app.encryptLevelListS

    var userList=encryptLevelListS.allowUserValue.split(",")

    for(let i = this.encryptLevelListU.length - 1; i >= 0; i--) {
      if(userList.indexOf(this.encryptLevelListU[i].optionValue+'') == -1) {
        this.encryptLevelListU.splice(i, 1)
      }
    }
    
    this.pkid = this.$route.query.id;
    // this.getDpts();
    // this.getRanks();
  }
};
</script>
<style lang="less">

#userEdit{
  .ivu-form-item-content{
    line-height: 28px;
  }
}
.vue-treeselect--has-value {
  .vue-treeselect__multi-value{
    margin-bottom: 0;
}
}
.vue-treeselect__multi-value-item-container{
  padding: 3px 5px 2px 0;
  line-height: 20px;
}
.vue-treeselect__x-container{
  padding-right: 5px;
}
</style>
