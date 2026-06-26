<template>

    <div ref="selectableDiv" class="wrapperBox">

      <div class="wrapperBoxT">
        <div class="wrapperBoxTM">席媒无纸化演示会议</div>
        <div class="wrapperBoxTU">
          <Icon type="person"></Icon>
          创建人：<span>{{ createName }}</span>
        </div>
      </div>
      
      <!-- 用于渲染数据并且获取的隐藏div -->
      <div class="wrapperBoxStandby"></div>

      <!-- <div id="toolbar-container" class="toolbar"></div> -->

      <div :class="showTemp?'wordContent':'wordContent right0'" >
        <div class="wordContentBox">
          <!-- <div id="formContainer" style="font-size: 18px;line-height: 1.8;"></div>
          <div id="editorContainer" style="font-size: 18px;line-height: 1.8;"></div> -->
        </div>
      </div>

 

      <div class="tempContainer" v-if="showTemp">
        <span class="selectModule">选择模板</span>
        <div>
          <div v-for="item in data1" @click="changeTheme($event,item)"  :class="(tid==item.pkid?'active themeItem':'themeItem')">
            <span>{{ item.templateName }}</span>
            <img :src="item.templateImg" alt />
          </div>
        </div>
      </div>

      <div class="wrapperBoxBtn">
        <Button @click="handleBack" size="large" style="width:100px;margin-right:20px;">返回</Button>
        <Button @click="handleSubmit" size="large" style="width:100px;margin-right:20px;" type="primary">保存</Button>
      </div>
      

    </div>

</template>
<script>

// import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import Editor from "wangeditor";
// {/* <style src="@wangeditor/editor/dist/css/style.css"></style> */}
export default {
  // components: { Editor, Toolbar },
  data() {
    
    return {
      templateForm:null,
      tid:1,
      showTemp:false,
      currentPage:1,
      pageSize:12,
      dataTotal:0,
      data1:[],
      pkid:'',
      createName:'',
      dom:'.wordContentBox',
      // 编辑器
      editor:null,
      // 模板
      template:[],
       // 数据
      formData:[
          { name: 'meetingName', value: "" },
          { name: 'meetingTime', value: "" },
          { name: 'address', value: "" },
          { name: 'attend', value: "" },
          { name: 'absent', value: "" },
          { name: 'presence', value: "" },
          { name: 'recorder', value: "" }
      ],

      // 纪要测试内容
      editorData : "",



    };
  },
  mounted() {
    var that=this
    // that.templateForm = new editerTemplate($('.wordContentBox'));



    // 获取所有的模板
    that.getMinutesList(function(){
      that.getMinutes(function(templateContent,pkid,templateId){
        if(templateContent){
          if(!that.$route.query.pkid){
              that.showTemp=true
          }
          that.pkid=pkid

          that.tid=templateId
          // 第一次通过模板渲染
          that.templateView(that.tid);

          that.view(templateContent)

          
          // var editorData=$("")



        }else{

          that.tid=that.data1[0].pkid
          that.getMeetData();
        }
      })


    })



  },
  
  methods: {
    // 初始化
    init(){

    },

    /**
     * 模板视图
     * @param {*} _templateId 模板ID
     */
    templateView(_templateId) {
        var that = this;
        console.log(this.template)

        for (var i = 0; i < this.template.length; i++) {
            if (this.template[i].id == _templateId) {
                that.getDataCon(this.template[i].template)
            }
        }
    },

    // 带内容的视图
    getDataCon(_html) {
        var that = this;
        console.log($(this.dom))

        var fontSize=$(this.dom).find("#formContainer").css("font-size")

        $(this.dom).html(_html);

        $(this.dom).find("#formContainer").css("font-size",fontSize)

        // 根据name属性绑定数据
        this.formData.forEach((item) => {
          $(this.dom).find("[data-name='" + item.name + "']").text(item.value).on("input", function (e) {
                that.formData.forEach((_item) => {
                    if (_item.name == item.name) {
                        _item.value = this.textContent;
                    }
                })
            });
        });

        if (this.editor){
          this.editor.destroy();
          this.editor = null
        } 

      const editor = new Editor("#editorContainer");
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

      // 获取编辑器的 DOM 元素
      const editorContainer = document.querySelector('.w-e-text-container');

      // 添加事件监听器，当用户选择文本时显示操作框
      editorContainer.addEventListener('mouseup', (event) => {
          event.stopPropagation()
          const selection = window.getSelection();
          console.log(selection.isCollapsed)
          if (!selection.isCollapsed) {
              const range = selection.getRangeAt(0);

            


              const rect = range.getBoundingClientRect();
              const toolbox = $(".w-e-toolbar")[0];

              var HW=$(".wordContentBox").offset()
       
              // toolbox.className = 'custom-toolbox';
              toolbox.style.left = `${rect.left-HW.left}px`;
              toolbox.style.top = `${rect.bottom + window.scrollY-HW.top+10}px`; // 调整位置以显示在选中内容的下方
              $(".w-e-toolbar").addClass("showToolbar")

              // toolbox.innerHTML = '<button onclick="alert(\'Bold\')">Bold</button> <button onclick="alert(\'Italic\')">Italic</button>';
              // document.body.appendChild(toolbox);
          } else {
              // 移除现有的操作框
              const existingToolbox = document.querySelector('.custom-toolbox');
              if (existingToolbox) {
                  existingToolbox.remove();
              }

              $(".w-e-toolbar").removeClass("showToolbar")
          }
      });

      function clickFun(event){
        event.stopPropagation()
        if (!editorContainer.contains(event.target)) {
            console.log("测试1")
              const existingToolbox = document.querySelector('.custom-toolbox');
              if (existingToolbox) {
                  existingToolbox.remove();
              }
              $(".w-e-toolbar").removeClass("showToolbar")
              $(".w-e-toolbar").attr("type",'0')
          }
      }


      // var wrapperBox=$(".wrapperBox")[0]
      // wrapperBox.removeEventListener("click",clickFun)
      // // 点击其他地方时隐藏操作框
      // wrapperBox.addEventListener('click', clickFun);

      $(".wrapperBox").off().on("click",function(e){
          clickFun(e)
      })

    
      
      // 点击其他地方时隐藏操作框
      // document.addEventListener('click', (event) => {
      //     if (!editorContainer.contains(event.target)) {
      //         const existingToolbox = document.querySelector('.custom-toolbox');
      //         if (existingToolbox) {
      //             existingToolbox.remove();
      //         }
      //         $(".w-e-toolbar").removeClass("showToolbar")
      //     }
      // });

      console.log(this.editorData,'editorData')
      this.editor.txt.html(this.editorData)
  
        // 初始化纪要内容区域编辑器
        // this.editor = createEditor({
        //     selector: "#editorContainer",
        //     html: this.editorData,
        //     config: {
        //         placeholder: "请输入纪要内容...",
        //         onChange(_editor) {
        //             const html = _editor.getHtml();
        //             that.editorData = html;
        //         },
        //     },
        //     mode: "default"
        // });
        
    },


    // 带内容的视图
    view(_html) {
      // var that = this;
      console.log(_html)

      $(".wrapperBoxStandby").html(_html);

      var formData=$(".wrapperBoxStandby #formContainer").prop("outerHTML")
      // var editorData=$(".wrapperBoxStandby .w-e-text").html()
      formData=formData+'<div id="editorContainer" style="font-size: 18px;line-height: 1.8;"></div>'

      var editorData=$(".wrapperBoxStandby #editorContainer").html()
      this.editorData=editorData
      console.log(editorData)

      

      $(this.dom).html(formData);

      // var editerContent = $(this.dom).find("#editorContainer").html();
      $(this.dom).find("#editorContainer").html("");

      // 把纪要中的数据单独摘出去存储起来
      this.formData = [
          { name: 'meetingName', value: $(this.dom).find("[data-name='meetingName']").html()},
          { name: 'meetingTime', value: $(this.dom).find("span[data-name='meetingTime']").html() },
          { name: 'address', value: $(this.dom).find("span[data-name='address']").html() },
          { name: 'attend', value: $(this.dom).find("span[data-name='attend']").html() },
          { name: 'absent', value: $(this.dom).find("span[data-name='absent']").html() },
          { name: 'presence', value: $(this.dom).find("span[data-name='presence']").html() },
          { name: 'recorder', value: $(this.dom).find("span[data-name='recorder']").html() }
      ]

      if (this.editor){
        this.editor.destroy();
        this.editor = null
      } 
      
      const editor =new Editor("#editorContainer");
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


      // 获取编辑器的 DOM 元素
      const editorContainer = document.querySelector('.w-e-text-container');

      // 添加事件监听器，当用户选择文本时显示操作框
      editorContainer.addEventListener('mouseup', (event) => {
        event.stopPropagation()
          const selection = window.getSelection();
          console.log(selection.isCollapsed)
          if (!selection.isCollapsed) {
              const range = selection.getRangeAt(0);

            


              const rect = range.getBoundingClientRect();
              const toolbox = $(".w-e-toolbar")[0];

              var HW=$(".wordContentBox").offset()
      
              // toolbox.className = 'custom-toolbox';
              toolbox.style.left = `${rect.left-HW.left}px`;
              toolbox.style.top = `${rect.bottom + window.scrollY-HW.top+10}px`; // 调整位置以显示在选中内容的下方
              $(".w-e-toolbar").addClass("showToolbar")

              $(".w-e-toolbar").attr("type",'1')

              // toolbox.innerHTML = '<button onclick="alert(\'Bold\')">Bold</button> <button onclick="alert(\'Italic\')">Italic</button>';
              // document.body.appendChild(toolbox);
          } else {
              // 移除现有的操作框
              const existingToolbox = document.querySelector('.custom-toolbox');
              if (existingToolbox) {
                  existingToolbox.remove();
              }
              console.log("测试")
              $(".w-e-toolbar").removeClass("showToolbar")
              $(".w-e-toolbar").attr("type",'0')
          }
      });

      function clickFun(event){
        event.stopPropagation()
        if (!editorContainer.contains(event.target)) {
            console.log("测试1")
              const existingToolbox = document.querySelector('.custom-toolbox');
              if (existingToolbox) {
                  existingToolbox.remove();
              }
              $(".w-e-toolbar").removeClass("showToolbar")
              $(".w-e-toolbar").attr("type",'0')
          }
      }

      // $(document).off('click')
      // document.removeEventListener('click', clickFun);

      // var wrapperBox=$(".wrapperBox")[0]
      // wrapperBox.removeEventListener("click",clickFun)
      // // 点击其他地方时隐藏操作框
      // wrapperBox.addEventListener('click', clickFun);

      $(".wrapperBox").off().on("click",function(e){
        clickFun(e)
      })




      console.log(editorData)
      this.editor.txt.html(editorData)

      // 初始化纪要内容区域编辑器
      // this.editor = createEditor({
      //     selector: "#editorContainer",
      //     html: editerContent,
      //     config: {
      //         placeholder: "请输入纪要内容...",
      //         onChange(_editor) {
      //             const html = _editor.getHtml();
      //             that.editorData = html;
      //         },
      //     },
      //     mode: "default"
      // });
    },

    // 导出html
    exportHtml() {
      var fontSize=$(this.dom).find("#formContainer").css("font-size")
        // console.log(this.editor)
        return `<div id="formContainer" style="font-size: ` +fontSize+ `;line-height: 1.8;">` + $(this.dom).find("#formContainer").html() + `</div><div id="editorContainer" style="font-size: 18px;line-height: 1.8;">` + this.editor.txt.html() + `</div>`;

        // this.editor.getHtml()
    },

    changesData(formData,editorData){
      console.log(formData,editorData)
        this.formData=formData
        this.editorData=editorData
    },

    changesTheme(data){
        var themeData=[]
        data.map((item,index)=>{
            themeData.push({
                id: item.pkid,
                title: item.templateName,
                template: item.templateContent
            })
        })
        this.template=themeData
    },

    // 切换模板
    changeTheme(_dom, data) {
      var that=this
      that.tid=data.pkid
      console.log(data.pkid)

      that.templateView(data.pkid);
    },
    // 获取所有的模板
    getMinutesList(callback){
        var that=this
        var params={}
        params.name=''
        params.pageNo=that.currentPage
        params.pageSize=that.pageSize
        this.$app.post("/meeting/minutesTemplate/get", params).then((res) => {
            var resData=res.data
            if(resData.code==0){
                that.dataTotal=resData.data.total
                that.data1=resData.data.records

                // that.tid=resData.data.list[0].pkid
                that.changesTheme(resData.data.records)
                if(callback){
                  callback()
                }
            }
        })
    },

    // 获取会议信息
    getMeetData(){
        var that=this
        var params={}
        var formData=[]
        var editorData=''
        params.meetingId=that.$route.query.meetingId
        that.$app.post("/meeting-appoint/audit/detail", params).then((res) => {
            if(res.data.code==0){
              formData.push(
                { name: 'meetingName', value: res.data.data.meetingName },
                { name: 'meetingTime', value: res.data.data.openTime },
                { name: 'address', value: res.data.data.roomName},
              )

              that.createName=res.data.data.createName
              that.$app.post("/meetingTopic/topicList", params).then((res) => {
                if(res.data.code==0){
                  var topicIds=[]
                  res.data.data.map(item=>{
                    topicIds.push(item.id)
                    editorData+="<div>议题一："+item.title+"</div>" +
                    "<p style='text-indent:20px'></p>" 
                  })
                  var param={}
                  param.topicIds=topicIds
                  that.$app.post("/meetingTopicUser/list", param).then((res) => {
                    if(res.data.code==0){
                      var user=[]
                      
                      var uniqueArr = [];
                      res.data.data.forEach(item => {
                        if (!uniqueArr.some(i => i.userId === item.userId)) {
                          uniqueArr.push(item);
                        }
                      });
                      uniqueArr.map(item=>{
                        user.push(item.nickName)
                      })
                      formData.push(
                        { name: 'attend', value: user.join() },
                        { name: 'absent', value:"" },
                        { name: 'presence', value: user.join()},
                        { name: 'recorder', value:""},
                      )

                      
                      that.changesData(formData,editorData)

                      if(!that.$route.query.pkid){
                          that.showTemp=true
                      }
                      // 第一次通过模板渲染
                      that.templateView(that.tid);


                      // console.log(formData,editorData)



                    }
                  })
                }
              })



            }
        })
    },

    // 返回
    handleBack(){
      var value=''
      if(this.$route.query.router=="home_index"){
        value="name2"
      }


      this.$router.push({
        name: this.$route.query.router,
        query: {
          value: value,
        },
      });

      // this.$router.go(-1)
    },

    // 获取会议纪要
    getMinutes(callback){
      var that=this
      var params={}
      params.meetingId=that.$route.query.meetingId
      that.$app.post("/meeting/minutes/get", params).then((res) => {
        console.log(res)
        if(res.data.code==0){
          if(callback){
            if(res.data.data.length>0){
              callback(res.data.data[0].minutesContent,res.data.data[0].pkid,res.data.data[0].templateId)
            }else{
              callback()
            } 
            
          }
        }
      })
    },

    // 保存
    handleSubmit(){
      var that=this
      var params={}
      params.meetingId=that.$route.query.meetingId;
      params.minutesContent= that.exportHtml();
      params.pkid=that.pkid;
      params.templateId=that.tid;

      that.$app.post("/meeting/minutes/save", params).then((res) => {
        if(res.data.code==0){
          that.handleBack()
        }
      })




    },

  }
};
</script>
<style src="./style.css"></style>
<style lang="less" scoped>


   


    * {
        padding: 0;
        margin: 0;
    }

    *:focus {
      outline: none;
    }

    
    

    ul,
    li {
      list-style-type: none;
      list-style-position: outside;
    }

    html,
    body {
      height: 100%;
    }

    .wrapperBox {
      height: 100%;
      display: flex;
      justify-content: space-between;
      position: relative;

      -webkit-user-select: text; /* Chrome, Safari, Opera */
      -moz-user-select: text;    /* Firefox */
      -ms-user-select: text;    /* Internet Explorer/Edge */
      user-select: text;        /* Standard syntax */
    }

    .wrapperBoxStandby{
      display: none;
    }

    .wrapperBoxT{
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 4rem;
      background: #fff;
      z-index: 10;
      display: flex;
      flex-direction: column;
      justify-content: center;
      border-bottom: 1px solid #ddd;
      &>div{
        margin-left: 1rem;
      }

      .wrapperBoxTM{
        font-size: 1rem;
        font-weight: bold;
        margin-bottom: 0.2rem;
      }
      .wrapperBoxTU{
        color: #999;
      }
    }

    .wrapperBoxBtn{
      position: absolute;
      bottom: 0%;
      left: 0;
      background: #fff;
      width: 100%;
      height: 4rem;
      display: flex;
      align-items: center;
      justify-content: end;
      border-top: 1px solid #ddd;
      &>button{
        height: 32px;
      }
    }
    
    .wordContent {
      background: #f8f8f9;
      overflow: auto;
      position: absolute;
      right: 200px;
      left: 0;
      top: 0;
      bottom: 0;
      margin: 4rem 0;
    }

    .right0{
      right: 0 !important;
    }

    .wordContentBox {
      width: 820px;
      margin: 15px auto;
      background: #fff;
      padding: 6%;
      box-sizing: border-box;
      position: relative;
      box-shadow: 0px 0px 10px 0px rgba(0, 0, 0, 0.2);
      overflow: auto;
    }

    .wordContent::-webkit-scrollbar {
      width: 10px;
      height: 10px;
      border-radius: 5px;
    }

    .wordContent::-webkit-scrollbar-thumb {
      background: #ccc;
      border-radius: 5px;
    }

    .tempContainer {
      width: 200px;
      height: calc( 100% - 8rem);
      border-left: 1px solid #ddd;
      background: #fff;
      position: absolute;
      right: 0;
      overflow: auto;
      margin: 4rem 0;
    }

    .tempContainer .selectModule {
      color: #333;
      display: inline-block;
      font-weight: bold;
      padding-top: 20px;
      margin-left: 20px;
    }

    .tempContainer .selectModule::before {
      content: "";
      width: 2px;
      height: 12px;
      background: #2097f3;
      display: inline-block;
      vertical-align: middle;
      margin-right: 10px;
    }

    .tempContainer .active {
      color: #2097f3;
    }

    .tempContainer .active img {
      box-shadow: 0 0 0 1px #2097f3;
    }

    .tempContainer>div {
      margin: 20px;
      display: flex;
      flex-direction: column;
      cursor: pointer;
    }

    .tempContainer span {
      font-size: 0.8rem;
      margin-bottom: 0.5rem;
    }

    .tempContainer img {
      width: 100%;
      box-shadow: 0 0 0 1px #ddd;
    }

    .themeItem{
      display: flex;
      flex-wrap: wrap;
      margin-bottom: 50px;
      flex-direction: column;
      margin-bottom: 50px;
    }
</style>
