<template>
    <div>
      <Row>
          <Card>
              <p slot="title">
                <Icon type="ios-list"></Icon> 编辑管理员
              </p>

            <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">

                <FormItem label="管理账户：" prop="account">
                    <Input v-model.trim="step.userCode" type="text" :maxlength="255" placeholder="请输入管理账户" :disabled="true"></Input>
                </FormItem>

                <FormItem label="人员姓名：" prop="userName">
                    <Input v-model.trim="step.userName" type="text" :maxlength="255" placeholder="请输入人员姓名"></Input>
                </FormItem>

                <FormItem label="人员昵称：" prop="nickname">
                    <Input v-model.trim="step.nickname" type="text" :maxlength="255" placeholder="请输入人员昵称"></Input>
                </FormItem>

                <FormItem label="隶属公司：" prop="company">
                    <Input v-model.trim="step.company" type="text" :maxlength="32" placeholder="请输入隶属公司"></Input>
                </FormItem>

                <FormItem label="所属部门：" prop="department">
                    <Tag v-for="item,index in selectedTreeData" @on-close="closeGroup(index,item.id)" :key="item.id" :name="item.title" closable>{{ item.title }}</Tag>
                    <Button icon="ios-plus-empty" type="dashed" size="small" @click="groupMode = true">选择部门</Button>
                </FormItem>

                <FormItem label="职位信息：" prop="rankInfo">
                  <Tag v-for="item,index in selectedRankData" @on-close="closeRank(index,item.id)" :key="item.id" :name="item.title" closable>{{ item.title }}</Tag>
                  <Button icon="ios-plus-empty" type="dashed" size="small" @click="clickRank">选择职位</Button>
                </FormItem>

                <FormItem label="职务名称：" prop="userRank">
                  <Input v-model.trim="step.userRank" type="text" :maxlength="32" placeholder="请输入职务名称"></Input>
                </FormItem>

                <!--<FormItem label="排列顺序：">
                    <InputNumber v-model.trim="step.sort" :maxlength="255" :min="1"></InputNumber>
                </FormItem>-->

                <FormItem label="手机号码：" prop="phone">
                  <Input v-model.trim="step.phone" type="text" :maxlength="255" placeholder="请输入手机号码"/>
                </FormItem>

                <FormItem label="联系信息：" prop="contact">
                    <Input v-model.trim="step.contactInfo" type="text" :maxlength="255" placeholder="请输入联系信息"></Input>
                </FormItem>

                <FormItem label="人员邮箱：" prop="email">
                  <Input v-model.trim="step.email" type="text" :maxlength="255" placeholder="请输入邮箱"/>
                </FormItem>

                <FormItem label="身份识别卡号：" prop="cardId">
                    <Input v-model.trim="step.userCardNumber" type="text" :maxlength="255" placeholder="请输入身份识别卡号"></Input>
                </FormItem>

              <FormItem label="上传头像：">
                <upload-files
                  ref="upload"
                  name="图片"
                  :formatArr="[4]"
                  :multiple="false"
                  @beforeUpload="beforeUpload"
                  :fileWidth="150"
                  :fileHeight="150"
                  :editData="editData"
                  @onRemove="editRembeFile"
                  :max-size="512"
                ></upload-files>
              </FormItem>

                <FormItem label="" style="text-align: right;">
                    <Button @click="handleBack" style="width:100px;">返回</Button>
                    <Button @click="handleSubmit" style="width:100px;margin-left:20px;" type="primary">保存</Button>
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
    </div>
</template>

<script>
  import UploadFiles from '@/components/upload-files/upload-files';
  import DepartmentMode from "@/components/department-mode/department-mode";
  export default {
    components:{
      UploadFiles,
      DepartmentMode
    },
    data () {
        return {
            okLoading:false,        // 部门弹框确认加载中
            groupMode:false,        // 部门弹框
            selectedTreeData:[],    // 已选择部门
            selectedRankData:[],    // 已选择职位
            rankMode:false,         // 职位弹框
            editData:{},
            step: {
                pkid:'',
                userCode:"",//管理账户
                userName:"",//人员姓名
                nickname:"",//人员昵称
                company:"",//隶属公司：
                userRank:"",//职位名称
                department:"",//部门
                userCardNumber:"",//身份识别卡号
                sort: 1,//排列顺序
                contactInfo:"",//联系信息
                phone:"",
                email:"",
                dpts:[],
                grouprank:[],
                avatar:null,
            },
            stepRules: {
                userCode: [
                    {required: true, trigger: 'blur', message: '请输入管理账户'},
                    {trigger: 'blur', validator: this.$misc.validateInput},
                    {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
                ],
                userName: [
                  {required:true,trigger:"blur",validator:this.userNameCheck},
                    { required: true, message: '请输入人员姓名', trigger: 'blur' },
                    {validator:this.$misc.validateInput}
                ],
                nickname:[
                  {trigger:"blur",validator:this.nickNameCheck},
                    {trigger:'blur',validator:this.$misc.validateInput}
                ],
                company:[
                    {trigger:'blur',validator:this.$misc.validateInput}
                ],
                userRank:[
                    {trigger:'blur',validator:this.$misc.validateInput}
                ],
                department:[
                    {trigger:'blur',validator:this.$misc.validateInput}
                ],
                contactInfo:[
                    {trigger:'blur',validator:this.$misc.validateInput}
                ],
                userCardNumber:[
                    {trigger:'blur',validator:this.$misc.validateInput}
                ]
            },
            //所属部门列表
            groupList:[],
            //职位信息列表
            rankList:[]
        };
    },
    methods: {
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
      },
      confirmGroup(){
        if (this.$refs.departmentMode.isChangeCheck) {
          this.selectedTreeData = JSON.parse(JSON.stringify(this.$refs.departmentMode.treeTitleList));
          this.step.dpts = [];

          this.selectedTreeData.map((item)=>{
            this.step.dpts.push(item.id);
          })
        }

        this.groupMode = false;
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
      },
      // 获取人员部门
      getUserDepartmentList(id){
        // 密级开关
        this.$app.post("/user/getUserDepartmentList", { userId: id }).then(res => {
          if (res.data.code == 0) {
            var dpts = [];
            this.selectedTreeData = [];
            this.$refs.departmentMode.departmentIds = [];
            for (var i = 0; i < res.data.data.length; i++) {
              dpts.push(res.data.data[i].departmentId);
              this.$refs.departmentMode.departmentIds.push(res.data.data[i].departmentId);
              this.selectedTreeData.push({
                id: res.data.data[i].departmentId,
                title: res.data.data[i].departmentName
              })
            }

            this.$refs.departmentMode.treeTitleList = this.selectedTreeData;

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
      beforeUpload(file) {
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
      editRembeFile() {
        this.editData = {};
        this.step.avatar = null;
      },
      userNameCheck(rule, value, callback) {
        if(this.step.nickname==""){
          this.$app.get("/user/check",{"id":this.$route.query.id,"nickName":value}).then(res=>{
            if(res.data.code!="0"){
              callback(new Error("昵称重复，请手动填写昵称"));
            }else{
              callback();
            }
          })
        }else{
          callback();
        }
      },
      nickNameCheck(rule, value, callback) {
        this.$app.get("/user/check",{"id":this.$route.query.id,"nickName":value}).then(res=>{
          if(res.data.code!="0"){
            callback(new Error("昵称重复，请修改昵称"));
          }else{
            callback();
          }
        })
      },
        validateInput(rule, value, callback){
            var regEn = /[`~!@#$%^&*()_+<>?:"{},.\/;'[\]]/im,
                regCn = /[·！#￥（——）：；“”‘、，|《。》？、【】[\]]/im;
            if(regEn.test(value) || regCn.test(value)) {
                return callback(new Error("包含特殊字符"));
            }else{
                return callback();
            }
        },
        handleSubmit () {
            this.$refs['step'].validate((valid) => {
                let formData = new FormData();
                formData.append("pkid",this.step.pkid);
                formData.append("userCode",this.step.userCode);
                formData.append("userName",this.step.userName);
                formData.append("nickname",this.step.nickname);
                formData.append("company",this.step.company);
                formData.append("userRank",this.step.userRank);
                formData.append("department",this.step.department);
                formData.append("userCardNumber",this.step.userCardNumber);
                formData.append("contactInfo",this.step.contactInfo);
                formData.append("dpts",this.step.dpts);
                formData.append("grouprank",this.step.grouprank);
                formData.append("avatar",this.step.avatar);
                formData.append("phone",this.step.phone);
                formData.append("email",this.step.email);

              this.$app.post("/user/save",formData).then(res => {
                    if(res.data.code == 0){

                        this.$Message.success("保存成功");

                        this.$router.push({
                            name: 'system-admin'
                        });
                    }else{
                        this.$Message.error(res.data.msg)
                    }
                });
            });
        },
        handleBack(){
          this.$router.push({
              name: 'system-admin'
          });
        }
    },
    mounted(){
        this.step.pkid= this.$route.query.id;
        if (this.step.pkid !="" && typeof(this.step.pkid) != "undefined") {
            this.showAdd=false;
            this.$app.post("/user/get", {
                "userId": this.step.pkid
            }).then(res => {
                if (res.data.code == 0) {
                    this.editData = {
                      name:'',
                      src: res.data.data.avatarPath? res.data.data.uploadUrl + res.data.data.avatarPath : ""
                    };
                    this.step = res.data.data;
                    this.step.userCode = res.data.data.userCode;
                    this.step.nickname  = res.data.data.nickname;
                    this.step.userName = res.data.data.userName;
                    this.step.company = res.data.data.company;
                    // this.step.userRank = res.data.data.userRank;
                    this.step.userCardNumber = res.data.data.userCardNumber;
                    this.step.sort = res.data.data.sort;
                    this.step.contactInfo = res.data.data.contactInfo;
                    this.step.userPwd = null;
                    this.getUserDepartmentList(this.step.pkid);
                    this.getUserPositionList(this.step.pkid);
                }
            });
        }
    }
};
</script>
