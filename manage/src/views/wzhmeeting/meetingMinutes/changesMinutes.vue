<template>
  <div>
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon> {{pageTitle}}
        </p>

        <Row>
          <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="110">

            <FormItem label="模板名称：" prop="minutesName" >
              <Input v-model.trim="step.minutesName" type="text" placeholder="请输入模板名称" />
            </FormItem>
            
            <FormItem label="图片：" prop="uploadPFile">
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
            </FormItem>

            <FormItem label="是否为默认模板：" >
              <RadioGroup v-model="step.radio">
                  <Radio label="1">是</Radio>
                  <Radio label="0">否</Radio>
              </RadioGroup>
            </FormItem>

            <FormItem label="模板：" >
              <div class="editorCon">
                <div id="editorDom"></div>
                <Input class="editorInput" v-model="editorData" type="textarea" placeholder="调整对应的模板参数" :autosize="{minRows: 16,maxRows: 16}" @on-blur="changesCon"></Input>
              </div>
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
import Editor from "wangeditor";

export default {
  components:{
      UploadFiles
  },
  data() {
    const setUploadPFile = (rule, value, callback) => {
        if (!this.uploadPFile) {
            callback(new Error("请选择图片"));
        } else {
            callback();
        }
    };
    return {
      pageTitle:'添加会议纪要模板',
      step:{
        minutesName:'',
        file:null,
        minutesContent:'',
        radio:"0",
      },
      editData:{},
      uploadPFile: null,
      editor:null,
      isUpload:false,

      stepRules:{
        minutesName: [
            {required: true, trigger: 'blur', message: '请输入名称'},
            {trigger: 'blur', validator: this.$misc.validateInput},
            {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
        ],
        uploadPFile: [
            {required: true, trigger: 'change', validator: setUploadPFile},
        ],
      },

      editorData:` <div id="formContainer" style="font-size: 18px;line-height: 1.8;">
          <div style="color: #666; flex: 1; text-align:center;font-size: 1.15em;font-weight: bold; margin-bottom: 1.15em;"><span style="outline: none;" data-name="meetingName" contenteditable="true">中共XX市人民检察院党组</span><span>会议纪要</span></div>
          <div id="editableForm">
              <div style="display: flex;margin: 0 0 0.8em 0;">
                  <label style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;">时间:</label>
                  <span style="color: #666; flex: 1;outline: none;" data-name="meetingTime" contenteditable="true"></span>
              </div>
              <div style="display: flex;margin: 0 0 0.8em 0;">
                  <label style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;">地点:</label>
                  <span style="color: #666; flex: 1;outline: none;" data-name="address" contenteditable="true"></span>
              </div>
              <div style="display: flex;margin: 0 0 0.8em 0;">
                  <label style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;">出席:</label>
                  <span style="color: #666; flex: 1;outline: none;" data-name="attend" contenteditable="true"></span>
              </div>
              <div style="display: flex;margin: 0 0 0.8em 0;">
                  <label style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;">缺席:</label>
                  <span style="color: #666; flex: 1;outline: none;" data-name="absent" contenteditable="true"></span>
              </div>
              <div style="display: flex;margin: 0 0 0.8em 0;">
                  <label style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;">列席:</label>
                  <span style="color: #666; flex: 1;outline: none;" data-name="presence" contenteditable="true"></span>
              </div>
              <div style="display: flex;margin: 0 0 0.8em 0;">
                  <label style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;">记录:</label>
                  <span style="color: #666; flex: 1;outline: none;" data-name="recorder" contenteditable="true"></span>
              </div>
          </div>
      </div>
        <div id="editorContainer" style="font-size: 18px;line-height: 1.8;" class="text"></div>`,

      pkid:''

    };
  },
  mounted() {
    var that=this

    if(that.$route.query.pkid){
      that.editorData=that.$route.query.templateContent
      that.step.minutesName=that.$route.query.templateName
      that.pkid=that.$route.query.pkid
      that.editData={
        name:"模板图片",
        src: that.$route.query.templateImg
      }
      that.uploadPFile=that.$route.query.templateImg
      that.step.radio=that.$route.query.isDefault?'1':"0"
    }
    const editor = new Editor("#editorDom");
    this.editor = editor;
      // 配置全屏功能按钮是否展示
    this.editor.config.showFullScreen = false
    this.editor.config.menus = [
      "bold",
      "foreColor",
      "fontName",
      "fontSize",
      "undo", // 撤销
      "redo", // 重做
    ];
    this.editor.config.fontNames = [
      '黑体',
      '仿宋',
      '楷体',
      '标楷体',
      '华文仿宋',
      '华文楷体',
      '宋体',
      '微软雅黑',
    ]


    // 配置 onchange 回调函数
    this.editor.config.onchange = function (newHtml) {
      // console.log("change 之后最新的 html", newHtml);
      that.editorData=newHtml
    };
    // 配置触发 onchange 的时间频率，默认为 200ms
    this.editor.config.onchangeTimeout = 500; // 修改为 500ms


    // 配置菜单栏，删减菜单，调整顺序
    this.editor.config.menus = [
      'head',
      'bold',
      'fontSize',
      'fontName',
      'italic',
      'underline',
      'strikeThrough',
      'indent',
      'lineHeight',
      'foreColor',
      'backColor',
      'link',
      'list',
      'todo',
      'justify',
      'quote',
      'emoticon',
      'image',
      'video',
      'table',
      'code',
      'splitLine',
      'undo',
      'redo',
    ]



    // this.highlight = hljs

    this.editor.create();


    // const codeContent = 'console.log("Hello, World!")';
 
    // // 使用编辑器的 insertCode 方法插入代码块
    // this.editor.cmd.do('insertCode', {
    //   language: 'javascript', // 代码语言
    //   code: codeContent // 代码内容
    // });

    this.editor.txt.html(this.editorData) // 重新设置编辑器内容
  },
  
  methods: {
    handleFormatError (file, type) {
      if(type == "img"){
        this.$Message.error('文件 ' + file.name + ' 格式不正确，请上传 jpg 或 png 格式的图片。')
      }else if(type == "audio"){
        this.$Message.error('文件 ' + file.name + ' 格式不正确，请上传mp3的音频文件。')
      }else{
        this.$Message.error('文件 ' + file.name + ' 格式不正确')
      }
    },
    beforeUpload(file) {
        this.isUpload=true
        this.uploadPFile = file;
    },
       //移除图片
    removeFile(i){
      this.uploadPFile = null;
      //console.log(this.uploadPFile);
    },

    handleBack(){
      this.$router.push({
          name: 'system-minutes'
      });
    },

    // 保存数据
    handleSubmit(){

      var that = this;
      this.$refs['step'].validate((valid) => {
        if (valid) {
          
          let formData = new FormData();
          if(that.isUpload){
            formData.append("file", that.uploadPFile);
          }
          formData.append("isDefault", (that.step.radio=='1'?true:false));
          formData.append("pkid", that.pkid);
          formData.append("minutesName", that.step.minutesName);
          formData.append("minutesContent", that.editor.txt.html());
          this.$app.post("/meeting/minutesTemplate/save?a=" + Math.random(), formData).then(res => {
            if(res.data.code==0){
                that.$Message.success('保存成功！');
                that.handleBack()
            }
          })

        }
      })


 
    },

    changesCon(){
      // console.log(value)
      this.editor.txt.html(this.editorData) // 重新设置编辑器内容
    },
      
  }
};
</script>

<style lang="less" scoped>
    .editorCon{
      display: flex;
      align-items: center;
      justify-content: center;
      #editorDom{
        width: 70%;
      }

      .editorInput {
        flex: 1;
        
        textarea{
          color: #abb2bf;
          background: #282c34;
        }
      }

    

    }
</style>
