<template>
  <div>
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon>
          {{pageTitle}}
        </p>
        <Row  >
          <Form class="step-form" ref="step" :rules="stepRules" :model="step" :label-width="100">
            <FormItem label="信息标题：" prop="title">
                <Input v-model.trim="step.title" placeholder="请输入信息标题" />
            </FormItem>

            <FormItem label="类型：">
              <Select v-model="step.type" @on-change="changeType">
                <Option v-for="item in typeList" :value="item.value" :key="item.value">{{ item.label }}</Option>
              </Select>
            </FormItem>

            <FormItem label="状态：">
              <Select v-model="step.state" >
                <Option v-for="item in stateList" :value="item.value" :key="item.value">{{ item.label }}</Option>
              </Select>
            </FormItem>
            <FormItem label="序号：">
              <Input v-model.trim="step.sort" placeholder="请输入序号" />
            </FormItem>

              <FormItem label="选择视频：" v-show="step.type==3">
                <Upload-files
                  name="视频"
                  :formatArr="[2]"
                  :multiple="true"
                  ref="upload1"
                  @onRemove="editRemobeVideo"
                  @beforeUpload="handleUploadVideo"
                  :defaultList="videoDefaultList"
                  :maxSize="102400" 
                  :editData={}
                ></Upload-files>
              </FormItem>
              <FormItem label="选择图片：" v-show="step.type==2">
                <Upload-files
                  ref="upload"
                  name="图片"
                  :formatArr="[4]"
                  :multiple="true"
                  @beforeUpload="beforeUploadImg"
                  @onRemove="removeImg"
                  :defaultList="imgDefaultList"
                  :editData={}
                  :formatData="formatData"
                  :isNotRequest="false"></Upload-files>
              </FormItem>
              <FormItem label="信息文案：" prop="content" v-show="step.type==1">
                <div>
                  <div id="editorDom" ref="editor" onselectstart="event.cancelBubble=true"></div>
                </div>
              </FormItem>

            <FormItem label class="last-item-btn">
              <Button @click="handleBack" style="width:100px;">返回</Button>
              <Button
                @click="handleSubmit"
                style="width:100px;margin-left:20px;"
                type="primary"
                :loading="loading"
              >保存
              </Button>
            </FormItem>
          </Form>
        </Row>
      </Card>
    </Row>
  </div>
</template>

<script>
  import UploadFiles from '@/components/upload-files/upload-files';
  import Editor from "wangeditor";

  //信息发布状态
  const informationState = {
    //停止
    stop:1,
    //发布
    publish:2
  };
  //信息发布类型
  const informationType = {
    //停止
    text:1,
    //发布
    image:2,
    //视频
    video:3,
  };
  export default {
    computed: {

    },
    components: {
      UploadFiles,
    },

    data () {
      return {
        formatData:{
          accept: ".png,.jpg,.bmp,.OTHER,.tif",
          format: "png,jpg,bmp,OTHER,tif"
        },
        pageTitle:"添加",
        imgDefaultList:[],         // 图片回显数据
        videoDefaultList:[],     // 视频回显数据
        typeList:[
          {
            label: '文案',
            value: informationType.text
          },
          {
            label: '图片',
            value: informationType.image
          },
          {
            label: '视频',
            value: informationType.video
          }
        ],
        stateList:[

          {
            label: '停止',
            value: informationState.stop
          },
          {
            label: '发布',
            value: informationState.publish
          },
        ],           // 信息状态列表
        step:{
          waitUploadVideo:[],   // 视频文件
          editImgData:[],       // 图片文件
          content:"",       // 信息文案
          delInfoDatumIds:[],   // 删除的文件id
          filesData:[],         // 上传的文件集合
          title:'',               // 信息标题
          type:1,                // 信息类型
          // 信息类型列表
          state:informationState.stop,               // 信息状态
          sort:0,//排序号
        },

        stepRules: {
          title: [
            {
              required: true,
              message: "请输入信息标题",
              trigger: "blur",
            },
            { trigger: "blur", validator: this.$misc.validateInput },
            { trigger: "blur", validator: this.$misc.validateEmoji },
            { type: 'string', max: 150, message: '最多150字', trigger: 'blur' }

          ],
          content: [
            { required: true, validator: this.setContent, trigger: 'blur'},
            { trigger: "blur", validator: this.$misc.validateEmoji },
          ],
        },
        editor: null,
        loading:false,    // 点击保存loading效果
      };
    },
    methods: {
      // 验证信息文案
      setContent(rule, value, callback) {
        let val = this.editor.txt.html();
        if ((val == null || val == "" || val == "<p><br></p>") && this.step.type == 1) {
          callback(new Error("请输入信息文案"));
        } else {
          let cleanText = val.replace(/<\/?[^>]+(>|$)/g, "").replace(/[\s\n]+/g, "");
          let length = cleanText.length;
          if (length>150) {
            callback(new Error("最多150字"));
          } else{
            callback();
          }
        }
      },
      // 选择视频
      handleUploadVideo(file){
        if ((file.size / 1024 /1024) > 100) {
          this.$Message.error("视频大小不能超过100M");
          this.$refs.upload1.delImg1(0);
          return
        }
        this.step.waitUploadVideo.push(file);
      },
      // 删除视频
      editRemobeVideo(index,item){
        if (item.pkid) {
          this.step.delInfoDatumIds.push(item.pkid);
        }
        this.step.waitUploadVideo.splice(index,1);
      },
      // 选择图片
      beforeUploadImg(file){
        this.step.editImgData.push(file);
      },
      // 删除图片
      removeImg (index,item) {
        if (item.pkid) {
          this.step.delInfoDatumIds.push(item.pkid);
        }
        this.step.editImgData.splice(index,1)
      },

      // 选择类型
      changeType(){
        this.delInfoDatumIds = [];
      },

      // 返回
      handleBack () {
        this.$router.push({
          name: 'release-list',
        });
      },

      // 保存信息发布
      handleSubmit(){
        this.$misc.firstTrigger(()=>{
          this.$refs["step"].validate((valid) => {
            if (valid) {
              this.loading = true;
              let formData = new FormData();
              formData.append("title", this.step.title);
              formData.append("type", this.step.type);
              formData.append("state", this.step.state);
              formData.append("sort", this.step.sort);
  
              if (this.step.pkid) {
                formData.append("pkid", this.step.pkid);
              }
  
              if (this.step.delInfoDatumIds.length>0) {
                this.step.delInfoDatumIds.map((item)=>{
                  formData.append("delInfoDatumIds", item);
                })
              }
  
  
  
              switch (this.step.type) {
                case informationType.text:
                  this.step.content = this.editor.txt.html()
                  formData.append("content", this.step.content);
                  break;
                case informationType.image:
                  this.step.editImgData.forEach(function(item,index){
                    formData.append("newInfoFiles", item);
                  })
                  break;
                case informationType.video:
                  this.step.waitUploadVideo.forEach(function(item,index){
                    formData.append("newInfoFiles", item);
                  })
                  break;
  
                default:
  
                  break;
              }
  
              this.$app.post(
                "/information/save",
                formData
              ).then(res=>{
                if (res.data.code == 0) {
                  this.$Message.success("保存成功");
                  this.$router.push({
                    name: 'release-list',
                  });

                  this.loading = false;
  
                  const clientType = this.$store.state.app.enums.clientType;
                  //通知门牌
                  this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("informationReload", null, null, null, null, null, [clientType.DOORPLATE], "Allow");
  
                } else{
                  this.$Message.error(res.data.msg);
                }
              })
            }
          })
        })
      },

      initDefaultSort(callback){
        let that = this;
        that.$app.post( "/information/maxSort").then(res=>{
          if (res.data.code == 0) {
            if(callback){
              callback(res.data.data)
            }
          }else{
            callback(99)
          }
        });

      }
    },
    created () {
      
    },
    mounted () {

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

      this.editor.create();

      var that = this;
      //修改
      if (this.$route.query.pkid) {
        this.pageTitle = "修改";
        this.$app.post(
        "/information/detail",
        {infoId: this.$route.query.pkid}
      ).then(res=>{
        if (res.data.code == 0) {
          // 合并对象
          Object.assign(this.step,res.data.data);
          res.data.data.infoDatumList.map((item)=>{
            switch (this.step.type) {
              case informationType.image:
                this.imgDefaultList.push({
                  name: "",
                  src: item.url,
                  pkid: item.pkid,
                })
                break;

              case informationType.video:
                this.videoDefaultList.push({
                  name: "",
                  src: item.url,
                  pkid: item.pkid,
                })
                break;

              default:
                break;
            }

          })

          this.step.delInfoDatumIds = [];
          
          this.editor.txt.html(this.step.content);

        } else{
          this.$Message.error(res.data.msg);
        }
      })
      }
      //添加
      else{
        //初始化排序号
        that.initDefaultSort(function (sort) {
          that.$set(that.step, "sort", sort);
        })
      }
    },
  };
</script>
<style lang="less" scoped>
/deep/.w-e-hover-bar{
  display: none;
}

#editorDom{
  /deep/.w-e-toolbar{
    position: initial !important;
    display: flex !important;
  }

  /deep/.editorContainer{
    border-top: 1px solid #c9d8db;
  }

  /deep/.w-e-text-container{
    border: 1px solid #c9d8db !important;
    border-top: none !important;
  }

  /deep/.w-e-text{
    padding: 0 10px;
  }

}
</style>