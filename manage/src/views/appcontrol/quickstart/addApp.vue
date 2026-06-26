<style lang="less" scoped>
.iconList {
    padding: 10px 0;

    img {
        height: 55px;
    }
}

.relationImg {
    height: 55px;
}
</style>

<template>
    <div>
        <Row>
            <Card>
                <p slot="title">
                    <Icon type="ios-list"></Icon> {{ appTitle }} </p>

                <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">
                    <FormItem label="类型：">
                        <Select v-model.trim="step.aType" placeholder="请选择类型" >
                            <Option v-for="item in typeList" :value="item.value" :key="item.value">{{ item.label }}</Option>
                        </Select>
                    </FormItem>
                    <FormItem label="选择应用：" prop="file">
                        <upload-files name="应用" :multiple="false" :formatArr="[]" @beforeUpload="handleUpload"
                            :fileWidth="300" :fileHeight="150" :editData="editData" ref="upload" :action="actionURL"></upload-files>
                    </FormItem>

                    <FormItem label="应用名称：" prop="aName" >
                        <Input v-model.trim="step.aName" type="text" placeholder="请输入应用名称"></Input>
                    </FormItem>

                    <FormItem label="包名：" prop="packageName" >
                        <Input v-model.trim="step.packageName" type="text" placeholder="请输入应用包名"></Input>
                    </FormItem>
                    <FormItem label="快速启动：" prop="fastRun">
                        <i-switch v-model="step.fastRun" :true-value="1" :false-value="0"  size="large">
                            <span slot="open">是</span>
                            <span slot="close">否</span>
                        </i-switch>
                    </FormItem>
                    
                    <!-- <FormItem label="版本名称：" prop="versionName">
                        <Input v-model.trim="step.versionName" type="text" placeholder="请输入版本名称"></Input>
                    </FormItem>
                    <FormItem label="版本号：" prop="versionCode">
                        <Input v-model.trim="step.versionCode" type="text" placeholder="请输入版本号"></Input>
                    </FormItem>
                   
                    <FormItem label="下载路径：" prop="path">
                        <Input v-model.trim="step.path" type="text" placeholder="请输入下载路径"></Input>
                    </FormItem> -->
                    <Form-item label="详情描述：" prop="xq">
                        <Input v-model="step.xq" type="textarea" :autosize="{minRows: 2,maxRows: 5}" placeholder="请输入详情描述"></Input>
                    </Form-item>
                    <FormItem label="" class="last-item-btn">
                        <Button @click="handleBack" style="width:100px;">返回</Button>
                        <Button @click="handleSubmit" style="width:100px;margin-left:20px;" :loading="modal_loading"
                            type="primary">保存
                        </Button>
                    </FormItem>

                </Form>
            </Card>
        </Row>
    </div>
</template>

<script>
import UploadFiles from '@/components/upload-files/upload-files';


export default {
    components: {
        UploadFiles
    },
    data() {
        return {
            appTitle:"添加应用",
            editData: {},
            actionURL: ajaxUrl + '/file/uploadystemFileFormatIco',
            modal_loading: false,
            typeList: [
              {
                    value: 0,
                    label: '预设应用'
                },
                {
                    value: 1,
                    label: '普通应用'
                },
                {
                    value: 2,
                    label: '必装应用'
                },
                {
                    value: 3,
                    label: '选装应用'
                },
                {
                    value: 4,
                    label: '禁用应用'
                },
            ],
            iconImg: '',//图标文件
            imgurl: '',//存储添加的关联图标路径
            isshow: true,
            modal2: false,//隐藏，显示关联图标提示框
            step: {
                pkid: '', //主键编号
                aName: '',
                packageName: '',
                path: "",
                xq: '',
                aType: 1,
                versionName: '',
                versionCode: "",
                file: null,
                fastRun:0,
            },
            stepRules: {
                    // name: [
                    //     {required: true, trigger: 'blur', message: '请输入格式名称'},
                    //     {trigger: 'blur', validator: this.$misc.validateInput},
                    //     {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
                    // ],
                file: [
                    {  trigger: "blur", validator: this.validateDatums }
                ],
                // packageName: [
                //     {required: true, message: '请输入包名', trigger: 'blur'}
                // ],
                //     maxSize:[
                //         { message: '请输入大于0的正整数', trigger:'change', pattern:/^[0-9]*[0-9][0-9]*$/,}
                //     ]
            }
        };
    },
    mounted(){
        this.step.pkid = this.$route.query.id;
        if(this.step.pkid){
            this.appTitle = "修改应用"
             this.$app.post('/mqtt/imqttApp', this.step).then(res => {
                if(res.data.code == 0) {
                    this.step = res.data.data
                    if(this.step.iconPath != null && this.step.iconPath != ""){
                        this.editData = {
                            name:'',
                            src: ajaxUrl + this.step.iconPath
                        };
                        this.step.file = [{
                            name: res.data.data.datumName,
                            keyID: -1
                        }];
                    }
                } else {
                    this.$Message.error(res.data.msg);
                }
               
             })
        }
    },
    methods: {
         // 通知文件刷新
         sendNotice() {
            this.$app.sendNotice({ param: 'mqtt_app_reload' }).then(res => {
                if (res.data.code == 0) {
                    console.log("已通知客户端")
                }
            })
        },
        //验证文件
        validateDatums (rule, value, callback) {
            const {step} = this
            if (!value && step.aType == 2 || step.aType == 3) {
                callback(new Error("请选择应用"));
            } else {
                callback();
            }
        },
        handleSubmit() {
            this.$refs['step'].validate((valid) => {
                if (valid) {
                    var that = this;
                    that.modal_loading = true;
                    let formData = new FormData();
                    if(this.step.pkid){
                        formData.append("pkid", that.step.pkid);
                        formData.append("iconPath", that.step.iconPath);
                        formData.append("fileSize", that.step.fileSize);
                    }
                    if( that.step.file || this.step.pkid && !that.step.file){
                        formData.append("file", that.step.file);
                    }
                    formData.append("aName", that.step.aName);
                    formData.append("packageName", that.step.packageName);
                    formData.append("path", that.step.path);
                    formData.append("aType", that.step.aType);
                    formData.append("versionName", that.step.versionName);
                    formData.append("versionCode", that.step.versionCode);
                    formData.append("xq", that.step.xq);
                    formData.append("fastRun", that.step.fastRun);
                    that.$app.post('/mqtt/saveOrUpdateIMqttApp', formData).then(res => {
                        if (res.data.code == 0) {
                            that.modal_loading = false;
                            that.$Message.success('添加成功');
                            this.sendNotice()
                            that.$router.push({
                                name: 'quick-start'
                            });
                        } else {
                            that.modal_loading = false;
                            that.$Message.error(res.data.msg);
                        }
                    });
                }
            });
        },
        handleBack() {
            this.$router.push({
                name: 'quick-start'
            });
        },
        uploadBack(res) {
            this.step.datumInfos.push(res.data);
        },
        handleUpload(file) {
            this.step.file = file;
            return false;
        },
        editRemobeFile(file) {
        }
    }, created() {
    }
};
</script>
