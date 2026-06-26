
<template>
    <div id="addAdmin">
      <Row>
          <Card>
              <p slot="title">
                <Icon type="ios-list"></Icon> 添加管理员
              </p>

            <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">

                <FormItem label="管理账户：" prop="userCode">
                    <Input v-model.trim="step.userCode" type="text" :maxlength="255" placeholder="请输入管理账户"></Input>
                </FormItem>

                <FormItem label="密码：" prop="userPwd">
                    <Input v-model.trim="step.userPwd" type="password" :maxlength=255 placeholder="请输入密码（默认密码：DeskMedia123@）"/>
                </FormItem>

                <FormItem label="确认密码：" prop="userPwd2">
                    <Input v-model.trim="step.userPwd2" type="password" :maxlength=255  placeholder="请输入确认密码（默认密码：DeskMedia123@）"/>
                </FormItem>

                <FormItem label="人员姓名：" prop="userName">
                    <Input v-model.trim="step.userName" type="text" :maxlength=255 placeholder="请输入人员姓名"></Input>
                </FormItem>

                <FormItem label="人员昵称：" prop="nickname">
                    <Input v-model.trim="step.nickname" type="text" :maxlength=255 placeholder="请输入人员昵称"></Input>
                </FormItem>

                <FormItem label="隶属公司：" prop="company">
                    <Input v-model.trim="step.company" type="text" :maxlength=32 placeholder="请输入隶属公司"></Input>
                </FormItem>

                <FormItem label="所属部门：" prop="dpts">
                  <Tag v-for="item,index in selectedTreeData" @on-close="closeGroup(index,item.id)" :key="item.id" :name="item.title" closable>{{ item.title }}</Tag>
                  <Button icon="ios-plus-empty" type="dashed" size="small" @click="groupMode = true">选择部门</Button>
                </FormItem>

                <FormItem label="职位信息：" prop="grouprank">
                   <Tag v-for="item,index in selectedRankData" @on-close="closeRank(index,item.id)" :key="item.id" :name="item.title" closable>{{ item.title }}</Tag>
                  <Button icon="ios-plus-empty" type="dashed" size="small" @click="clickRank">选择职位</Button>
                </FormItem>

                <FormItem label="职务名称：" prop="userRank">
                  <Input v-model.trim="step.userRank" type="text" :maxlength=32 placeholder="请输入职务名称"></Input>
                </FormItem>

                <!--<FormItem label="排列顺序：">
                    <InputNumber v-model.trim="step.sort" :min="1"></InputNumber>
                </FormItem>-->

              <FormItem label="手机号码：" prop="phone">
                <Input v-model.trim="step.phone" type="text" :maxlength="255" placeholder="请输入手机号码"/>
              </FormItem>

                <FormItem label="联系信息：" prop="contactInfo">
                    <Input v-model.trim="step.contactInfo" type="text" placeholder="请输入联系信息"></Input>
                </FormItem>

                <FormItem label="人员邮箱：" prop="email">
                  <Input v-model.trim="step.email" type="text" :maxlength="255" placeholder="请输入邮箱"/>
                </FormItem>

                <FormItem label="身份识别卡号：" prop="userCardNumber">
                    <Input v-model.trim="step.userCardNumber" type="text" placeholder="请输入身份识别卡号"></Input>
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

                <FormItem label="" class="last-item-btn">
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
      DepartmentMode,
    },
    data () {

      const validatePass1Check = (rule, value, callback) => {

        if (value !== this.step.userPwd2 && this.step.userPwd2!="") {
          callback(new Error('两次密码输入不一致，请确认后重试!'));
        } else {
          this.$refs['step'].fields.forEach(e=>{
            if(e.prop=="userPwd2"){
              this.$set(e,"validateState",true)
            }
          })
          callback();
        }

      };

        const validatePassCheck = (rule, value, callback) => {

            if (value !== this.step.userPwd) {
                callback(new Error('两次密码输入不一致，请确认后重试!'));
            } else {
              this.$refs['step'].fields.forEach(e=>{
                if(e.prop=="userPwd"){
                  this.$set(e,"validateState",true)
                }
              })
                callback();
            }

        };

        return {
            okLoading:false,        // 部门弹框确认加载中
            groupMode:false,        // 部门弹框
            selectedTreeData:[],    // 已选择部门
            selectedRankData:[],    // 已选择职位
            rankMode:false,         // 职位弹框
            editData:{},
            step: {
                pkid:"",
                userCode:"",//管理账户
                userPwd:"",
                userPwd2:"",
                userName:"",//人员姓名
                nickname:"",//人员昵称
                company:"",//隶属公司：
                userRank:"",//职位名称
                department:"",//部门
                userCardNumber:"",//身份识别卡号
                sort: 0,//排列顺序
                contactInfo:"",//联系信息
                phone:"",
                email:"",
                dpts:[],
                grouprank:[],
                avatar:null,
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
                userCode: [
                    { required: true, trigger: 'blur',validator: this.validateUserCode},
                    {trigger:'blur',validator:this.validateInput},
                    {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
                ],
                userName: [
                    {required:true,trigger:"blur",validator:this.userNameCheck},
                    { required: true, message: '请输入人员姓名', trigger: 'blur' },
                    {validator:this.$misc.validateInput}
                ],
                userPwd: [
                    { required: true, message: '请输入密码', trigger: 'blur' },
                    { type: 'string', min: 6, message: '最少6位', trigger: 'blur'},
                  { validator: validatePass1Check, trigger: 'blur' },
                  { validator: validatePass1Check, trigger: 'change' },
                ],
                userPwd2: [
                    { required: true, message: '请输入确认密码', trigger: 'blur' },
                    { type: 'string', min: 6, message: '最少6位', trigger: 'blur'},
                    { validator: validatePassCheck, trigger: 'blur' },
                  { validator: validatePassCheck, trigger: 'change' },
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
            groupList:[ ],
            //职位信息列表
            rankList:[ ]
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
        validateUserCode(rule, value, callback){
            if(!value){
                return callback(new Error("请填写人员账户"));
            }
            this.$app.post("/user/validationName",{"userCode":value}).then(res => {
              if(res.data.data==1){
                return callback(new Error("人员账户已存在"));
              }else{
                callback();
              }
            });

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
                if (valid) {
                    let formData = new FormData();
                    formData.append("pkid",this.step.pkid);
                    formData.append("userCode",this.step.userCode);
                    formData.append("userPwd",this.step.userPwd);
                    formData.append("userPwd2",this.step.userPwd2);
                    formData.append("userName",this.step.userName);
                    formData.append("nickname",this.step.nickname);
                    formData.append("company",this.step.company);
                    formData.append("userRank",this.step.userRank);
                    formData.append("department",this.step.department);
                    formData.append("userCardNumber",this.step.userCardNumber);
                    formData.append("sort",this.step.sort);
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
                }
            });
        },
        handleBack(){
          this.$router.push({
              name: 'system-admin'
          });
        },
    },
    mounted(){
        //部门
        this.$app.post('/dept/getDepartmentList', {"pageSize": this.pageSize,
            "pageNo": parseInt(this.currentPage)}).then(res => {
            if(res.data.code == 0){
                this.groupList = res.data.data.data?res.data.data.data:[];
            }
        });
        //职位
        this.$app.post('/position/getUserRankEMU', {"pageSize": this.pageSize,
            "pageNo": parseInt(this.currentPage)}).then(res => {
            if(res.data.code == 0){
                this.rankList = res.data.data;
            }
        });


        //获取排序最大值
        this.$misc.getMaxSort(this,"/user/findUserMaxSort",null,(res) => {
            this.step.sort = res;
        });
    }
};
</script>
<style lang="less">
#addAdmin .ivu-form-item-content{
  line-height: inherit;
}

</style>
