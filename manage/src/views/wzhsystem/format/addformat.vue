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
                    <Icon type="ios-list"></Icon>
                    添加文件格式
                </p>

                <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">
                    <FormItem label="选择图标：" prop="file">
                        <!--
                                               <Upload  v-model.trim="step.waitUploadFiles"
                                                :show-upload-list="false"
                                                  ref="upload"
                                                   type="drag"
                                                    :action="actionURL"
                                                     :on-remove="editRemobeFile"
                                                     :on-success="uploadBack"
                                                     :before-upload="handleUpload" >
                                                   <div style="padding: 20px 0">
                                                       <Icon type="ios-cloud-upload" size="52" style="color: #3399ff"></Icon>
                                                       <p>点击或拖拽文件进行上传</p>
                                                   </div>
                                               </Upload> -->
                        <upload-files
                                name="图片"
                                :formatArr="[4]"
                                :multiple="false"
                                @beforeUpload="handleUpload"
                                :fileWidth="300"
                                :fileHeight="150"
                                :editData="editData"
                                ref="upload"
                                :action="actionURL"
                                :max-size="512"
                        ></upload-files>
                        <!-- <ul class="ivu-upload-list">
                            <li class="ivu-upload-list-file" v-for="(item, index) in step.waitUploadFiles">
                                {{ item.name }}
                                <a href="javascript:;"  @click="editRemobeFile(item)" style="float: right;">X</a>
                            </li>
                        </ul> -->
                    </FormItem>

                    <FormItem label="格式名称：" prop="fname">
                        <Input v-model.trim="step.fname" type="text" placeholder="请输入图标名称"></Input>
                    </FormItem>

                    <FormItem label="扩展名：" prop="extension">
                        <Input v-model.trim="step.extension" type="text" placeholder="请输入扩展名"></Input>
                    </FormItem>

                    <FormItem label="格式类型：" >
                        <Select v-model.trim="step.fmodel" placeholder="请选择类型" @on-change="handleSelect">
                            <Option v-for="item in formatTypeList" :value="item.value" :key="item.value">{{ item.label}}</Option>
                        </Select>
                    </FormItem>

                    <FormItem label="限制大小(M)：" prop="maxSize">
                        <Input v-model.trim="step.maxSize" type="text" placeholder="请输入限制大小(M)"></Input>
                    </FormItem>

                    <FormItem label="限制操作：">
                        <checkbox-group v-model.trim="step.limitOpt" type="text" placeholder="">
                            <checkbox label="1">上传</checkbox>
                            <checkbox label="2">下载</checkbox>
                            <checkbox label="4" v-if="isImgage || isshow">预览</checkbox>
                            <checkbox label="8" v-if="isshow">切图</checkbox>
                            <checkbox label="16" v-if="isshow">批注</checkbox>
                        </checkbox-group>
                    </FormItem>

                    <FormItem label="状态：">
                        <Select v-model.trim="step.fstatus" placeholder="请选择状态">
                            <Option v-for="item in statusList" :value="item.value" :key="item.value">{{ item.label }}</Option>
                        </Select>
                    </FormItem>

                    <!--<FormItem label="排序：">
                        <InputNumber v-model.trim="step.sort" :min="1"></InputNumber>
                    </FormItem>-->

                    <FormItem label=""  class="last-item-btn">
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

    //验证文件
    const validateDatums = (rule, value, callback) => {
      if (!value || value.length == 0 && rule.required) {
        callback(new Error("请选择图标"));
      } else {
        callback();
      }
    };
    export default {
        components: {
            UploadFiles
        },
        data () {
            return {
                editData: {},
                actionURL: ajaxUrl + '/file/uploadystemFileFormatIco',
                modal_loading: false,
                formatTypeList: [
                    {
                        value: 1,
                        label: '办公'
                    },
                    {
                        value: 2,
                        label: '视频'
                    },
                    {
                        value: 3,
                        label: '音频'
                    },
                    {
                        value: 4,
                        label: '图片'
                    },
                    {
                        value: 5,
                        label: '其他'
                    }
                ],
                statusList: [
                    /*{
                        value: 0,
                        label: '未使用'
                    },*/
                    {
                        value: 1,
                        label: '正常'
                    },
                    {
                        value: 2,
                        label: '禁用'
                    }
                ],
                iconImg: '',//图标文件
                imgurl: '',//存储添加的关联图标路径
                isshow: true,
                isImgage:true, // 图片格式
                //图标列表
                nodeicon: [
                    {
                        name: '1478739265img',
                        url: 'src/images/node/1455681177img.png'
                    },
                    {
                        name: '1478739265img',
                        url: 'src/images/node/1478739265img.png'
                    },
                    {
                        name: '1478739265img',
                        url: 'src/images/node/1478739275img.png'
                    },
                    {
                        name: '1478739265img',
                        url: 'src/images/node/1478739297img.png'
                    },
                    {
                        name: '1478739265img',
                        url: 'src/images/node/1478739355img.png'
                    }
                ],
                modal2: false,//隐藏，显示关联图标提示框
                step: {
                    pkid: '', //主键编号
                    fname: '',  //格式名称
                    extension: '', //扩展名
                    bIcon: '',    //大图标
                    sIcon: '',    //小图标
                    fmodel: 1,   //格式类型
                    limitOpt: ['1', '2'], //限制操作
                    sort: 99,  //排序
                    maxSize: 0,  //限制大小
                    fstatus: 1,  //状态
                    datumInfos: new Array(),
                    waitUploadFiles: new Array(),
                    isEditRemoveFile: false,
                    file: null,
                },
                stepRules: {
                    fname: [
                        {required: true, trigger: 'blur', message: '请输入格式名称'},
                        {trigger: 'blur', validator: this.$misc.validateInput},
                        {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
                    ],
                  file: [
                    { required: true, trigger: "blur", validator: validateDatums }
                  ],
                    extension: [
                        {required: true, message: '请输入扩展名', trigger: 'blur'}
                    ],
                    maxSize:[
                        { message: '请输入大于0的正整数', trigger:'change', pattern:/^[0-9]*[0-9][0-9]*$/,}
                    ]
                }
            };
        },
        methods: {
            handleSubmit () {
                this.$refs['step'].validate((valid) => {
                    if (valid) {
                        var that = this;
                        that.modal_loading = true;
                        let formData = new FormData();
                        formData.append("checkedOptions",that.step.limitOpt.join(","));
                        if (that.step.pkid) {
                            formData.append("pkid",that.step.pkid);
                        }
                        formData.append("fName",that.step.fname);
                        formData.append("extension",that.step.extension);
                        formData.append("bIcon",that.step.bIcon);
                        formData.append("sIcon",that.step.sIcon);
                        formData.append("fStatus",that.step.fstatus);
                        formData.append("fModel",that.step.fmodel);
                        formData.append("maxSize",that.step.maxSize);
                        formData.append("sort",that.step.sort);
                        formData.append("file",that.step.file);
                        that.$app.post('/format/save', formData).then(res => {
                            if (res.data.code == 0) {
                                that.modal_loading = false;
                                that.$Message.success('添加成功');
                                that.$router.push({
                                    name: 'system-format'
                                });
                            } else {
                                that.modal_loading = false;
                                that.$Message.error(res.data.msg);
                            }
                        });
                    }
                });
            },
            handleBack () {
                this.$router.push({
                    name: 'system-format'
                });
            },
            handleSelect (data) {
                if (data == 4) {
                    this.isImgage = true;
                } else{
                    this.isImgage = false;   
                }
                if (data == 1) {
                    this.isshow = true;
                }else {
                    this.step.limitOpt = ['1', '2' ,'4'];
                    this.isshow = false;
                }
            },
            uploadBack (res) {
                this.step.datumInfos.push(res.data);
            },
            handleUpload (file) {
              this.step.file = file;
                return false;
            },
            editRemobeFile (file) {
            }
        },created(){
        }
    };
</script>
