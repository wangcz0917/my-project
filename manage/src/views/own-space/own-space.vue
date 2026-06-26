<style lang="less">
    @import './own-space.less';
</style>

<template>
    <div>
        <Modal :closable="!isMustEditPassword" :mask-closable="false" v-model.trim="editPasswordModal" :width="500">
            <h3 slot="header" style="color:#2D8CF0">修改密码</h3>
            <Form ref="editPasswordForm" :model="editPasswordForm" :label-width="100" label-position="right" :rules="passwordValidate">
                <FormItem label="原密码" prop="oldPass" :error="oldPassError">
                    <Input type='password' v-model.trim="editPasswordForm.oldPass" placeholder="请输入原密码" ></Input>
                </FormItem>
                <FormItem label="新密码" prop="newPass">
                    <Input type='password' v-model.trim="editPasswordForm.newPass" placeholder="请输入新密码，至少6位字符" ></Input>
                </FormItem>
                <FormItem label="确认新密码" prop="rePass">
                    <Input type='password' v-model.trim="editPasswordForm.rePass" placeholder="请再次输入新密码" ></Input>
                </FormItem>
            </Form>
            <div v-if="isMustEditPassword" style="color: red;text-align: center;">
                距离上此修改密码已超过{{ pwdOutTime }}天，请修改密码
            </div>
            <div slot="footer">
                <Button type="text" v-if="!isMustEditPassword" @click="cancelEditPass">取消</Button>
                <Button type="primary" :loading="savePassLoading" @click="saveEditPass">保存</Button>
            </div>
        </Modal>
    </div>
</template>

<script>
export default {
    name: 'ownspace_index',
    props: {
        // 是否必须强制修改密码
        isMustEditPassword: {
            type: Boolean,
            default: false,
        },
        // 密码过期时间
        pwdOutTime: {
            type: Number,
            default: 0,
        },
    },
    data () {
        const validePhone = (rule, value, callback) => {
            var re = /^1[0-9]{10}$/;
            if (!re.test(value)) {
                callback(new Error('请输入正确格式的手机号'));
            } else {
                callback();
            }
        };
      // 验证原密码与新密码是否一样
      const verifyAsPassword = (rule, value, callback) => {
        if (value === this.editPasswordForm.oldPass) {
          callback(new Error('新密码与原密码不能一致'));
        } else {
          callback();
        }
      };
        const valideRePassword = (rule, value, callback) => {
            if (value !== this.editPasswordForm.newPass) {
                callback(new Error('两次输入密码不一致'));
            } else {
                callback();
            }
        };
        return {
            userForm: {
                name: '',
                cellphone: '',
                company: '',
                department: ''
            },
            uid: '', // 登录用户的userId
            securityCode: '', // 验证码
            phoneHasChanged: false, // 是否编辑了手机
            save_loading: false,
            identifyError: '', // 验证码错误
            editPasswordModal: false, // 修改密码模态框显示
            savePassLoading: false,
            oldPassError: '',
            identifyCodeRight: false, // 验证码是否正确
            hasGetIdentifyCode: false, // 是否点了获取验证码
            canGetIdentifyCode: false, // 是否可点获取验证码
            checkIdentifyCodeLoading: false,
            inforValidate: {
                name: [
                    { required: true, message: '请输入姓名', trigger: 'blur' }
                ],
                cellphone: [
                    { required: true, message: '请输入手机号码' },
                    { validator: validePhone }
                ]
            },
            editPasswordForm: {
                oldPass: '',
                newPass: '',
                rePass: ''
            },
            passwordValidate: {
                oldPass: [
                    { required: true, message: '请输入原密码', trigger: 'blur' }
                ],
                newPass: [
                    { required: true, message: '请输入新密码', trigger: 'blur' },
                    { validator: verifyAsPassword, trigger: 'blur' },
                    { trigger: 'blur', validator: this.setPasswordValidator },
                    { trigger: 'change', validator: this.setPasswordValidator },
                ],
                rePass: [
                    { required: true, message: '请再次输入新密码', trigger: 'blur' },
                    { validator: valideRePassword, trigger: 'blur' }
                ]
            },
            inputCodeVisible: false, // 显示填写验证码box
            initPhone: '',
            gettingIdentifyCodeBtnContent: '获取验证码', // “获取验证码”按钮的文字
            userEncryptLevel:"",           // 人员密级
        };
    },
    methods: {
        setPasswordValidator(rule, value, callback){
            if (!this.$misc.getSecrecySystem()) {
                callback();
            } else{
                this.$misc.setPasswordValidator(rule, value, callback, this.userEncryptLevel);
            }
        },
        getIdentifyCode () {
            this.hasGetIdentifyCode = true;
            this.$refs['userForm'].validate((valid) => {
                if (valid) {
                    this.canGetIdentifyCode = true;
                    let timeLast = 60;
                    let timer = setInterval(() => {
                        if (timeLast >= 0) {
                            this.gettingIdentifyCodeBtnContent = timeLast + '秒后重试';
                            timeLast -= 1;
                        } else {
                            clearInterval(timer);
                            this.gettingIdentifyCodeBtnContent = '获取验证码';
                            this.canGetIdentifyCode = false;
                        }
                    }, 1000);
                    this.inputCodeVisible = true;
                    // you can write ajax request here
                }
            });
        },
        showEditPassword () {
            this.editPasswordModal = true;
        },
        cancelEditUserInfor () {
            this.$store.commit('removeTag', 'ownspace_index');
            localStorage.pageOpenedList = JSON.stringify(this.$store.state.app.pageOpenedList);
            let lastPageName = '';
            if (this.$store.state.app.pageOpenedList.length > 1) {
                lastPageName = this.$store.state.app.pageOpenedList[1].name;
            } else {
                lastPageName = this.$store.state.app.pageOpenedList[0].name;
            }
            this.$router.push({
                name: lastPageName
            });
        },
        saveEdit () {
            this.$refs['userForm'].validate((valid) => {
                if (valid) {
                    if (this.phoneHasChanged && this.userForm.cellphone !== this.initPhone) { // 手机号码修改过了而且修改之后的手机号和原来的不一样
                        if (this.hasGetIdentifyCode) { // 判断是否点了获取验证码
                            if (this.identifyCodeRight) { // 判断验证码是否正确
                                this.saveInfoAjax();
                            } else {
                                this.$Message.error('验证码错误，请重新输入');
                            }
                        } else {
                            this.$Message.warning('请先点击获取验证码');
                        }
                    } else {
                        this.saveInfoAjax();
                    }
                }
            });
        },
        cancelEditPass () {
            this.editPasswordModal = false;
            this.$refs["editPasswordForm"].resetFields();
        },
        saveEditPass () {
            this.$refs['editPasswordForm'].validate((valid) => {
                if (valid) {
                    this.savePassLoading = true;
                    // you can write ajax request here
                    this.$app.post('/user/changPwdbyself', {
                        "oldPwd":this.editPasswordForm.oldPass,
                        "newPwd":this.editPasswordForm.newPass,
                        "userId":this.uid
                    }).then((response)=>{
                        this.savePassLoading = false;
                        if (response.data.code == 0) {
                            this.editPasswordModal = false;
                            this.$emit("saveEditPass");
                            this.$Message.success("保存成功");
                        }else{
                            this.$Message.error(response.data.msg);
                        }
                    }).catch((response)=>{
                        //console.log(response);
                    });
                }
            });
        },
        init () {
            this.userEncryptLevel = sessionStorage.getItem("userEncryptLevel");
            this.uid = sessionStorage.getItem("setUserId");
            // 人员消息无用 没有用到
            // this.$app.post('/permissionInfo', {
            // }).then((response)=>{
            //     if (response.data.code == 0) {

            //         this.userForm.name = response.data.data.user.nickname;
            //         this.userForm.cellphone = response.data.data.user.phone;
            //         this.initPhone = response.data.data.user.phone;
            //         this.userForm.company = response.data.data.user.company;
            //         this.userForm.department = response.data.data.user.deptNames;
            //         this.uid=response.data.data.user.pkid;
            //     }
            // }).catch((response)=>{
            //     //console.log(response);
            // });

        },
        cancelInputCodeBox () {
            this.inputCodeVisible = false;
            this.userForm.cellphone = this.initPhone;
        },
        submitCode () {
            let vm = this;
            vm.checkIdentifyCodeLoading = true;
            if (this.securityCode.length === 0) {
                this.$Message.error('请填写短信验证码');
            } else {
                setTimeout(() => {
                    this.$Message.success('验证码正确');
                    this.inputCodeVisible = false;
                    this.checkIdentifyCodeLoading = false;
                }, 1000);
            }
        },
        hasChangePhone () {
            this.phoneHasChanged = true;
            this.hasGetIdentifyCode = false;
            this.identifyCodeRight = false;
        },
        saveInfoAjax () {
            this.save_loading = true;
            setTimeout(() => {
                this.$Message.success('保存成功');
                this.save_loading = false;
            }, 1000);
        }
    },
    mounted () {
        this.init();
    }
};
</script>
