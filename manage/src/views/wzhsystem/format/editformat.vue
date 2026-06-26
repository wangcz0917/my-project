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
                    {{ fileFormatTitle }}
                </p>

                <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">
                    <FormItem label="选择图标：">

                        <upload-files
                                name="图片"
                                :formatArr="[4]"
                                :max-size="512"
                                :multiple="false"
                                @beforeUpload="handleUpload"
                                @onSuccess="uploadBack"
                                @onRemove="editRemobeFile"
                                :fileWidth="300"
                                :fileHeight="36"
                                :editData="editData"
                                ref="upload"
                                :action="actionURL"
                        ></upload-files>
                        <!-- <Upload  v-model.trim="step.waitUploadFiles"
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
                        </Upload>
                        <ul class="ivu-upload-list">
                            <li class="ivu-upload-list-file" v-for="(item, index) in step.waitUploadFiles">
                                {{ item.name }}
                                <a href="javascript:;"  @click="editRemobeFile(item)" style="float: right;">X</a>
                            </li>
                        </ul> -->
                    </FormItem>

                    <FormItem label="格式名称：" prop="name">
                        <Input v-model.trim="step.name" type="text" placeholder="请输入图标名称"></Input>
                    </FormItem>

                    <FormItem label="扩展名：" prop="extension">
                        <Input v-model.trim="step.extension" type="text" placeholder="请输入扩展名"></Input>
                    </FormItem>

                    <FormItem label="格式类型：">
                        <Select v-model.trim="step.model" placeholder="请选择格式" @on-change="handleSelect">
                            <Option v-for="item in formatTypeList" :value="item.value" :key="item.value">{{ item.name}}</Option>
                        </Select>
                    </FormItem>

                    <FormItem label="限制大小(M)：">
                        <Input v-model.trim="step.maxSize" type="text" placeholder="请输入限制大小(M)"></Input>
                    </FormItem>

                    <FormItem label="限制操作：">
                        <template v-for="item in formatTypeList" >
                            <checkbox-group v-if="step.model == item.value" v-model.trim="step.limitOpt" type="text" placeholder="" :key="item.value">
                                <template v-for="list in limitList">
                                    <checkbox 
                                        :key="list.type"
                                        :label="list.type"
                                        v-if="item.operations.indexOf(list.type) != -1">
                                        {{ list.name }}
                                    </checkbox>
                                </template>
                            </checkbox-group>
                        </template>
                    </FormItem>

                    <FormItem label="处理方式：">
                        <checkbox-group v-model.trim="processMethod" type="text" placeholder="">
                            <checkbox v-for="item,index in processMethodList" :key="index" :label="item.type">{{ item.name }}</checkbox>
                        </checkbox-group>
                    </FormItem>

                    <FormItem label="原生查看：">
                      <Select v-model.trim="step.sourceViewMethod" placeholder="请选择原生查看方式" >
                        <Option v-for="item in sourceViewMethodList" :value="item.value" :key="item.value">{{ item.label}}</Option>
                      </Select>
                    </FormItem>

                    <FormItem label="文件切图方式：">
                      <Select v-model.trim="step.pdfConvertType" placeholder="请选择文件切图方式" >
                        <Option v-for="item in pdfConvertTypeList" :value="item.value" :key="item.value">{{ item.label}}</Option>
                      </Select>
                    </FormItem>

                    <FormItem label="翻页方式：">
                      <Select v-model.trim="step.pageTurnMethod" placeholder="请选择翻页方式" >
                        <Option v-for="item in pageTurnMethodList" :value="item.value" :key="item.value">{{ item.label}}</Option>
                      </Select>
                    </FormItem>

                    <FormItem label="演示模式：">
                      <Select v-model.trim="step.demonstrateMode" placeholder="请选择演示模式" >
                        <Option v-for="item in demonstrateModeList" :value="item.value" :key="item.value">{{ item.label}}</Option>
                      </Select>
                    </FormItem>

                    <FormItem label="状态：">
                        <Select v-model.trim="step.status" placeholder="请选择状态">
                            <Option v-for="item in statusList" :value="item.value" :key="item.value">{{ item.label }}</Option>
                        </Select>
                    </FormItem>

                    <!--<FormItem label="排序：">-->
                        <!--<InputNumber v-model.trim="step.sort" :min="1"></InputNumber>-->
                    <!--</FormItem>-->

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

    export default {
        components: {
            UploadFiles
        },
        data () {
            return {
                fileFormatTitle: "修改文件格式",
                editData: {},
                actionURL: ajaxUrl + '/file/uploadystemFileFormatIco',
                modal_loading: false,

                pageTurnMethodList:[
                  {
                    value:1,
                    label:"连续翻页"
                  },
                  {
                    value:2,
                    label:"单独翻页"
                  }

                ],
                sourceViewMethodList:[
                  {
                    value:0,
                    label:"关闭"
                  },

                  {
                    value:1,
                    label:"本地查看"
                  },
                  {
                    value:2,
                    label:"在线查看"
                  }
                ],
                pdfConvertTypeList:[
                  {
                    value:1,
                    label:"席媒V1"
                  },

                  {
                    value:2,
                    label:"席媒V2"
                  },
                ],
                demonstrateModeList:[
                  {
                    value:1,
                    label:"开启"
                  },

                  {
                    value:2,
                    label:"关闭"
                  }
                ],
                formatTypeList: [],
                statusList: [
                    /*{
                        value: 0,
                        label: '未使用'
                    },*/
                    {
                        value: 1,
                        label: '启用'
                    },
                    {
                        value: 2,
                        label: '禁用'
                    }
                ],
                iconImg: '',//图标文件
                imgurl: '',//存储添加的关联图标路径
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
                    name: '',  //格式名称
                    extension: '', //扩展名
                    bigIcon: '',    //大图标
                    smallIcon: '',    //小图标
                    model: 1,   //格式类型
                    limitOpt: [], //限制操作
                    sort: 99,  //排序
                    maxSize: 0,  //限制大小
                    status: 1,  //状态
                    fileStatus:0, //文件是否删除状态
                    sourceViewMethod:0,//源文件查看方式
                    pageTurnMethod:1,//翻页方式
                    demonstrateMode:2,//演示模式
                    pdfConvertType:1,//文件切图方式
                },
                limitList:[
                    // {
                    //     type:1,
                    //     name:"上传"
                    // },
                    // {
                    //     type:2,
                    //     name:"下载"
                    // },
                    // {
                    //     type:4,
                    //     name:"预览"
                    // },
                    // {
                    //     type:8,
                    //     name:"切图"
                    // },
                    // {
                    //     type:16,
                    //     name:"批注"
                    // },
                ],
                processMethodList:[
                    // {
                    //     type:1,
                    //     name:"转pdf"
                    // },
                    // {
                    //     type:2,
                    //     name:"转图片"
                    // },
                    // {
                    //     type:4,
                    //     name:"转html"
                    // },
                    // {
                    //     type:8,
                    //     name:"转小图"
                    // },
                ],
                processMethod:[],
                stepRules: {
                    name: [
                        {required: true, trigger: 'blur', message: '请输入格式名称'},
                        {trigger: 'blur', validator: this.$misc.validateInput},
                        {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
                    ],
                    extension: [
                        {required: true, message: '请输入扩展名', trigger: 'blur'}
                    ]
                }
            };
        },
        methods: {
            // 获取格式类型和限制操作
            getFileFormatModelList(){
                this.$app.post('/format/fileFormatModelList').then(res => {
                    if (res.data.code == 0) {
                        this.formatTypeList = res.data.data;
                    } else{
                        this.$Message.error(res.data.msg);
                    }
                })
            },
            handleSubmit () {
                this.$refs['step'].validate((valid) => {
                    if (valid) {
                        var that = this;
                        that.modal_loading = true;
                        let formData = new FormData();
                        let processMethod = 0;
                        that.processMethod.map((item)=>{
                            processMethod += Number(item)
                        })

                        let limitOpt = 0;
                        that.step.limitOpt.map((item)=>{
                            limitOpt += Number(item)
                        })
                        
                        formData.append("processMethod",processMethod);
                        formData.append("checkedOptions",limitOpt);
                        formData.append("pkid",that.step.pkid);
                        formData.append("name",that.step.name);
                        formData.append("extension",that.step.extension);
                        formData.append("bigIcon",that.step.bigIcon);
                        formData.append("smallIcon",that.step.smallIcon);
                        formData.append("status",that.step.status);
                        formData.append("model",that.step.model);
                        formData.append("maxSize",that.step.maxSize);
                        formData.append("sort",that.step.sort);
                        if (that.file) {
                            formData.append("file",that.file);
                        }
                        formData.append("fileStatus",that.step.fileStatus);
                        formData.append("sourceViewMethod",that.step.sourceViewMethod);
                        formData.append("pdfConvertType",that.step.pdfConvertType);
                        formData.append("pageTurnMethod",that.step.pageTurnMethod?that.step.pageTurnMethod:"");
                        formData.append("demonstrateMode",that.step.demonstrateMode?that.step.demonstrateMode:"");
                      //console.log(that.step);
                        that.$app.post('/format/save', formData).then(res => {
                            if (res.data.code == 0) {
                                that.modal_loading = false;
                                that.$Message.success('修改成功');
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
            handleSelect () {
                this.step.limitOpt = [];
            },
            uploadBack (res) {
                //console.log('uploadBack', res);
                this.step.datumInfos.push(res.data);
            },
            handleUpload (file) {
                this.file = file;
                return false;
            },
            editRemobeFile (file) {
                //如果删除图片将图片路径置为空
                this.step.fileStatus = 1;
                //this.step.bigIcon = '';
                //this.step.smallIcon = '';
            }
        },
        mounted () {
            this.getFileFormatModelList();
            this.step.pkid = this.$route.query.id;
            if (this.step.pkid != '' && this.step.pkid != null) {
                let formData = new FormData();
                formData.append("formatID",this.step.pkid);
                this.$app.post('/format/get', formData).then(res => {
                    if (res.data.code == 0) {
                        let fileFormatData = res.data.data;
                        this.step.name = fileFormatData.fileFormat.name;
                        this.step.extension = fileFormatData.fileFormat.extension;
                        this.step.model = fileFormatData.fileFormat.model?fileFormatData.fileFormat.model:1;
                        this.step.maxSize = fileFormatData.fileFormat.maxSize;
                        this.step.sort = fileFormatData.fileFormat.sort;
                        this.step.status = fileFormatData.fileFormat.status;
                        this.step.bigIcon = fileFormatData.fileFormat.bigIcon;
                        this.step.smallIcon = fileFormatData.fileFormat.smallIcon;

                        this.step.sourceViewMethod = fileFormatData.fileFormat.sourceViewMethod;
                        this.step.pdfConvertType = fileFormatData.fileFormat.pdfConvertType;
                        this.step.demonstrateMode = fileFormatData.fileFormat.demonstrateMode;
                        this.step.pageTurnMethod = fileFormatData.fileFormat.pageTurnMethod;


                        this.processMethodList.map((item)=>{
                            this.processMethod.push(item.type & fileFormatData.fileFormat.processMethod)
                        })

                        this.limitList.map((item)=>{
                            this.step.limitOpt.push(item.type & fileFormatData.fileFormat.limitOperate)
                        })


                        if(fileFormatData.fileFormat.bigIcon != null && fileFormatData.fileFormat.bigIcon != ""){
                            this.editData = {
                                name:'',
                              src: fileFormatData.fileFormat.uploadUrl + fileFormatData.fileFormat.bigIcon
                            };
                        }
                    }
                });
            } else{
                this.fileFormatTitle = "添加文件格式";
            }
        },
        created(){
            let emums = JSON.parse(sessionStorage.getItem('emums'));

            this.limitList = [
                {
                    type:emums.fileFormatLimitOpt.UPLOAD,
                    name:"上传"
                },
                {
                    type:emums.fileFormatLimitOpt.DOWNLOAD,
                    name:"下载"
                },
                {
                    type:emums.fileFormatLimitOpt.PREVIEW,
                    name:"预览"
                },
                {
                    type:emums.fileFormatLimitOpt.CUT_PHOTO,
                    name:"切图"
                },
                {
                    type:emums.fileFormatLimitOpt.POSTIL,
                    name:"批注"
                },
            ]

            this.processMethodList = [
                {
                    type:emums.fileProcessMethodEnum.CONVERT_PDF,
                    name:"转pdf"
                },
                {
                    type:emums.fileProcessMethodEnum.CONVERT_SLICING,
                    name:"转图片"
                },
                {
                    type:emums.fileProcessMethodEnum.CONVERT_HTML,
                    name:"转html"
                },
                {
                    type:emums.fileProcessMethodEnum.CONVERT_SMALL_PICTURE,
                    name:"转小图"
                },
            ]
        },
    };
</script>
