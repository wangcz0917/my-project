<template>
    <div>
      <Row>
          <Card>
              <p slot="title">
                <Icon type="ios-list"></Icon> {{servicestitle}}
              </p>
              <Row>

                <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">

                    <FormItem label="服务名称：" prop="title">
                        <Input v-model.trim="step.title" placeholder="请输入服务名称"/>
                    </FormItem>

                    <FormItem label="图片：" prop="uploadPFile">
                        <!-- <Upload accept=".png,.jpg,.jpeg" multiple type="drag" action="" :before-upload="beforeUpload"
                                :format="['jpg','jpeg','png']"
                                :on-format-error="handleFormatError">
                            <div style="padding: 20px 0">
                                <Icon type="ios-cloud-upload" size="52" style="color: #3399ff"></Icon>
                                <p>点击或拖拽图片进行上传</p>
                            </div>
                        </Upload> -->
                          <upload-files
                            ref="upload"
                                  name="图片"
                        :formatArr="[4]"
                                  :max-size="512"
                        :accept="'image/*'"
                        @onFormatError ='handleFormatError'
                        :multiple="false"
                        @beforeUpload="beforeUpload"
                        :boxHeight ="145"
                        :fileWidth ="300"
                        :fileHeight ="78"
                         @onRemove='removeFile'
                        :editData="editData"
                    ></upload-files>
                        <!--<img :src="uploadPFile">-->
                        <!-- <div v-if="uploadPFile !== null">已选择文件：{{uploadPFile.name}} -->
                        <!-- </div> -->

                    </FormItem>

                    <FormItem label="提示音：">
                        <upload-files
                                name="音频"  :formatArr="[3]"
                                multiple type="drag"  action="" :boxHeight ="140"
                                      :fileWidth ="300"
                                      @onRemove='removeFileM'
                                      :fileHeight ="125" @beforeUpload="beforeUploadM" :editData="editMData">
                        </upload-files>
                    </FormItem>

                    <FormItem label="" class="last-item-btn">
                        <Button @click="handleBack" style="width:100px; ">返回</Button>
                        <Button @click="handleSubmit" style="width:100px;margin-left:20px;" type="primary">保存</Button>
                    </FormItem>

                </Form>
              </Row>
          </Card>
        </Row>
    </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";

export default {
    components:{
        UploadFiles
    },
    data () {
        const setUploadPFile = (rule, value, callback) => {
            if (!this.uploadPFile) {
                callback(new Error("请选择图片"));
            } else {
                callback();
            }
        };
        return {
            editData:{},
            editMData:{},
            uploadPFile: null,
            uploadMFile: null,
            servicestitle:"编辑服务",
            step: {
                id:"",
                title:'',
            },
            stepRules: {
                title: [
                    {required: true, trigger: 'blur', message: '请输入名称'},
                    {trigger: 'blur', validator: this.$misc.validateInput},
                    {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
                ],
                uploadPFile: [
                    {required: true, trigger: 'change', validator: setUploadPFile},
                ],
            }
        };
    },
    methods: {

        handleSubmit () {
            var that = this;
            this.$refs['step'].validate((valid) => {
                if (valid) {
                    this.loading = true;
                    let formData = new FormData();
                    if((this.step.id ==null||this.step.id=='')&&(this.uploadPFile==null||this.uploadPFile=='')){
                        this.$Message.warning("图片为必填项，请选择图片！");
                        return false;
                    }else if(this.uploadPFile==null){
                        this.$Message.warning("图片为必填项，请选择图片！");
                        return false;
                    }
                    if(this.uploadPFile!=null&&this.uploadPFile!=undefined&&this.uploadPFile!=""&&(this.step.id ==null||this.step.id=='')){
                        var upFileName = this.uploadPFile.name;
                        var index1=upFileName.lastIndexOf(".");
                        var index2=upFileName.length;
                        var suffix=upFileName.substring(index1+1,index2);
                        if(suffix!="jpg"&&suffix!="jpeg"&&suffix!="png"){
                            this.handleFormatError(this.uploadPFile, "img");
                            return false;
                        }
                    }
                    if(that.uploadMFile!=null&&that.uploadMFile!=undefined&&that.uploadMFile!=""&&(this.step.id ==null||this.step.id=='')){
                        upFileName = that.uploadMFile.name;
                        index1=upFileName.lastIndexOf(".");
                        index2=upFileName.length;
                        suffix=upFileName.substring(index1+1,index2);
                        if(suffix!="mp3"){
                            that.handleFormatError(that.uploadMFile, "audio");
                            return false;
                        }
                    }
                    formData.append("Pfile", this.uploadPFile);
                    formData.append("Mfile", this.uploadMFile);
                    formData.append("name", this.step.title);
                    formData.append("pkid", this.step.id);

                    this.$app.post("/shoutype/uploadShout?a=" + Math.random(), formData).then(res => {
                        if (res.data.code == 0) {
                            this.$Message.success("保存成功！");
                            this.loading = false;
                            this.$refs['step'].validate((valid) => {
                                if (valid) {
                                    this.$router.push({
                                        name: 'services-type'
                                    });
                                }
                            });
                        } else {
                            this.$Message.warning(res.data.msg);
                        }
                    })
                }
            });



        },
      beforeUpload(file) {
        let that = this;
        this.checkedImgWidthHeight(file, function (width, height) {
          if (width > 300 || height > 300) {
            that.$Message.warning('请上传宽度和高度在300px以内的图片！');
            that.$refs.upload.clearFiles();
          } else {
            that.uploadPFile = file;
            that.fileWidth = width;
            that.fileHeight = height;
          }

          that.$refs.step.validateField('uploadPFile');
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
        beforeUploadM (file){
            this.uploadMFile = file;
            return false;
        },
        handleBack(){
          this.$router.push({
              name: 'services-type'
          });
        },
        format (labels, selectedData) {
            const index = labels.length - 1;
            const data = selectedData[index] || false;
            if (data && data.code) {
                return labels[index];
            }
            return labels[index];
        },
        handleFormatError (file, type) {

          if(type == "img"){
            this.$Message.error('文件 ' + file.name + ' 格式不正确，请上传 jpg 或 png 格式的图片。')
          }else if(type == "audio"){
            this.$Message.error('文件 ' + file.name + ' 格式不正确，请上传mp3的音频文件。')
          }else{
            this.$Message.error('文件 ' + file.name + ' 格式不正确')
          }

        },
        //移除图片
        removeFile(i){
            this.uploadPFile = null;
            this.uploadPFile = null;
            //console.log(this.uploadPFile);
        },
        //移除提示音
        removeFileM(i){
            //console.log(this.uploadMFile);
            this.uploadMFile = null;
        }
    },
    created(){
        var pkid=this.$route.query.id;
        if(pkid!=null&&pkid!=''){
            this.$app.post("/shoutype/getinfobyid",{pkid:pkid}).then(res => {
                if(res.data.code == 0){
                 this.step.title=res.data.data.dName;
                 this.step.id=res.data.data.pkid;
                  this.uploadPFile = res.data.data.uploadUrl + res.data.data.imgUrl;
                  this.uploadMFile = res.data.data.uploadUrl + res.data.data.broadcastName;
                 this.editData = {
                     name:res.data.data.dName,
                   src: res.data.data.uploadUrl + res.data.data.imgUrl
                 }
                 this.editMData = {
                     name:res.data.data.dName,
                     src:res.data.data.broadcastName
                 }
                }else{
                    this.$Message.error(res.data.msg)
                }
            });
        }else{
            this.servicestitle="新增服务";
        }




    }
};
</script>
