<!--  -->
<template>
    <div class="detalBox">
        <Menu :theme="theme3"
          active-name="2"
          class="detailMenu"
          @on-select="henderSelect"
          >
            <!-- <MenuGroup title=""> -->
                <!-- <MenuItem name="1" :disabled="true">
                    <Icon type="calendar"></Icon>
                    会议相关
                </MenuItem> -->
                <MenuItem name="2">
                    <Icon type="document-text"></Icon>
                    会议信息
                </MenuItem>
                 <MenuItem name="3" v-if="isTopic">
                    <Icon type="ios-paper"></Icon>
                    议题详情
                </MenuItem>
                <MenuItem name="4">
                    <Icon type="podium"></Icon>
                    投票概述
                </MenuItem>
                <MenuItem name="5" v-if="$route.query.recordMeetingId || $route.query.approvalId">
                    <Icon type="ios-list-outline"></Icon>
                    审核记录
                </MenuItem>
            <!-- </MenuGroup> -->
            <!-- <MenuGroup title="统计分析">
                <MenuItem name="3">
                    <Icon type="heart"></Icon>
                    用户留存
                </MenuItem>
                <MenuItem name="4">
                    <Icon type="heart-broken"></Icon>
                    流失用户
                </MenuItem>
            </MenuGroup> -->
        </Menu>
        <div class="detailCotent">
            <!-- <div class="contenTitle">
                <Icon :type="titleIcon"></Icon>
                {{detiilTitle}}
            </div> -->
            <div class="textBox">
                <!-- 基本信息 -->
                <div v-if="detailIndex==2">
                    <div class="detailTitle">
                      <span>会议简述</span>
                    </div>
                    <dl><dt>会议名称：</dt><dd>{{meetingData.meetingName?meetingData.meetingName +  setEncryptLevelText(meetingData) :'--'}}</dd></dl>
                    <dl><dt>发起人：</dt><dd>{{meetingData.originatorName?meetingData.originatorName:'--'}}</dd></dl>
                    <dl><dt>创建人：</dt><dd>{{meetingData.createName?meetingData.createName:'--'}}</dd></dl>
                    <dl v-if="meetingData.bigScreenWelcome"><dt>欢迎词：</dt><dd>{{meetingData.bigScreenWelcome?meetingData.bigScreenWelcome:'--'}}</dd></dl>
                    
                    <!-- <dl><dt>预约状态：</dt>
                        <dd>
                            <span
                                class="formSpan"
                                :style="{ color: appointStautus(meetingData.appointStatus).color }">
                                {{appointStautus(meetingData.appointStatus).status}}
                            </span>
                        </dd>
                    </dl> -->
                    <template v-if="meetingData.audit">
                        <!-- <dl>
                          <dt>审核状态：</dt> 
                          <dd v-if="meetingTemplateId">--</dd>
                          <dd v-else>
                                <span
                                    class="formSpan"
                                    :style="{ color: auditStautus(meetingData.audit.auditStatus).color }">
                                    {{auditStautus(meetingData.audit.auditStatus).status}}
                                </span>
                            </dd>
                        </dl> -->
                        <template v-if="isAudit">
                        <!-- 审核人未审核前为多个人，审核后只剩下实际审核人 -->
	                        <dl><dt>审核人：</dt><dd>{{meetingData.auditName.length>0?meetingData.auditName.toString():'--'}}</dd></dl>

	                        <dl><dt>审核备注：</dt><dd>{{meetingData.audit.auditRemark?meetingData.audit.auditRemark:'--'}}</dd></dl>
                        </template>
                    </template>
                    <dl>
                      <dt>会议预定时间：</dt>
                      <dd>{{meetingData.openTime?meetingData.openTime:'--'}} 至 {{meetingData.closeTime?meetingData.closeTime:'--'}}</dd>
                    </dl>
                    <dl>
                      <dt>会议实际时间：</dt>
                      <dd v-if="meetingData.realOpenTime">{{meetingData.realOpenTime?meetingData.realOpenTime:'--'}} 至 {{meetingData.realCloseTime?meetingData.realCloseTime:'--'}}</dd>
                      <dd v-else>--</dd>
                    </dl>
                </div>
                <!-- 议题详情 -->
                <div v-if="detailIndex==3" >
                    <div class="detailTitle">
                      <span>会议简述</span>
                    </div>
                    <div class="detailMHeader">
                      <div>{{meetingData.meetingName?meetingData.meetingName:'--'}}</div>
                      <span>发起人：<span>{{meetingData.originatorName?meetingData.originatorName:'--'}}</span></span>
                      <span>创建人：<span>{{meetingData.createName?meetingData.createName:'--'}}</span></span>
                    </div>

                    <div class="detailTitle">
                      <span>会议议题<span>（议题数：{{ topicList.length }}）</span></span>
                    </div>
                    <div class="themeList" v-for="(item, index) of topicList" :key="index">
                        <div class="h7">{{item.title}}</div>
                        <dl>
                            <dt>参会人员：</dt>
                             <dd>

                                <template v-if="item.userNames && item.userNames.length > 0">
                                  {{ setUserLevelText(item) }}
                                </template>
                                <template v-else>
                                  <span style="color:#D1D1D1;">无参会人员</span>
                                </template>
                            </dd>
                        </dl>
                        <dl>
                          <dt>议题资料：</dt>
                          <dd>
                            <template v-if="item.datumArray && item.datumArray.length > 0">
                              <div
                                :class="'fileList ' + (downloadFile?' previewList':'')"
                                v-for="(datum, index) in item.datumArray"
                                :key="index" >
                                    <span style="width:30px">
                                        <img :src="datum.fileFormatIcon" />
                                    </span>
                                    <div class="fileTitle">
                                        {{  datum.datumTitle }}
                                    </div>
                                    <Button 
                                      v-if="downloadFile" 
                                      @click="previewFile(datum)" 
                                      type="primary" 
                                      icon="eye" 
                                      size="small" 
                                      :disabled="isLimitOptPreview(datum)" 
                                      class="previewFile">
                                        预览
                                    </Button>
                                    
                                    <Button 
                                      v-if="downloadFile" 
                                      @click="downloadReport(datum)" 
                                      type="info" 
                                      icon="android-download" 
                                      size="small" 
                                      :disabled="isLimitOptDownload(datum)" 
                                      class="downloadFile">
                                      下载
                                    </Button>
    
                              </div>
                            </template>
                            <template v-else><span style="color:#D1D1D1;">无会议资料</span></template>
                          </dd>
                        </dl>
                    </div>
                </div>
                <!-- 投票概述 -->
                <div v-if="detailIndex==4">
                    <div class="detailTitle">
                      <span>会议简述</span>
                    </div>
                    <div class="detailMHeader">
                      <div>{{meetingData.meetingName?meetingData.meetingName:'--'}}</div>
                      <span>发起人：<span>{{meetingData.originatorName?meetingData.originatorName:'--'}}</span></span>
                      <span>创建人：<span>{{meetingData.createName?meetingData.createName:'--'}}</span></span>
                    </div>

                    <div class="detailTitle">
                      <span>会议投票<span>（投票数：{{ voteData.length }}）</span></span>
                    </div>

                    <div v-if="voteData.length<1" style="text-align:center;margin-top:13%;">
                        <img src="../../images/index/noData.png" alt>
                        <p style="color:#bbb9b9;">未添加投票</p>
                    </div>
                    <div class="wizardMainBoxVote">
                      <Card dis-hover v-for="(item, index) in voteData" :key="index">
                        <p slot="title" :title="item.title">{{item.title}}</p>
                        <p><label>投票项</label><span>{{item.type}}</span></p>
                        <p><label>有效方式</label><span>{{item.doneType}}</span></p>
                      </Card>
                    </div>
                </div>
                <!-- 审核记录 -->
                <div v-if="detailIndex==5">
                  <approvalRecords></approvalRecords>
                </div>
            </div>
        </div>

        <!-- 预览 -->
        <Modal
          :mask-closable="false"
          v-model="viewModal"
          title="预览"
          width="80%"
          class-name="previewModal vertical-center-modal"
          @on-cancel="onCancel"
        >
          <iframe :src="pdfUrl" width="100%" height="800px" v-if="pdfUrl"></iframe>
          <div v-else>
            <Spin fix v-if="isShowSpin" style="top: 50px;">
              <Icon type="load-c" size=22 class="demo-spin-icon-load"></Icon>
              <div style="font-size: 16px;">加载中...</div>
            </Spin>
            <div :style="{ height: modalHeight + 'px' }" style="overflow: auto;">
              <div
                v-for="(item, index) in imgsList"
                :key="index"
                class="contentBox"
              >
                <img v-lazy="item.imgPath" />
              </div>
            </div>
          </div>

          <div slot="footer"></div>
        </Modal>
    </div>
</template>

<script>
//这里可以导入其他文件（比如：组件，工具js，第三方插件js，json文件，图片文件等等）
//例如：import 《组件名称》 from '《组件路径》';
import approvalRecords from "../approval-records/approvalRecords.vue"
export default {
    name:"detalModalVue",
    components:{
      approvalRecords
    },
    props:{
        // 会议信息数据
        meetingData:{
            type:Object,
            default:()=>{
                return{}
            }
        },
        // 获取模板步骤信息（判断是否是默认步骤）
        stepList:{
            type:Array,
            default:()=>{
                return []
            }
        },
        // 投票信息数据
        voteData:{
            type:Array,
            default:()=>{
                return []
            }
        },
        // 会议id
        meetingId:{
            type:String,
            default:''
        },
        meetingTemplateId:{
          type: String,
          default: "",
        },
    },
    data() {
        //这里存放数据
        return {
            pdfUrl:"",
            isShowSpin:false,     // 是否显示图片加载
            topicList: [],     // 议题数据
            theme3: 'light',
            //
            detiilTitle:'会议信息',
            // 切换索引
            detailIndex:2,
            //头部icon
            titleIcon:'document-text',
             //投票概述数据
            // voteData:[],
            // 会议图片前缀ip
            actionUrl: this.userImgUrl,
            // 是否显示议题详情
            isTopic:true,
            // 是否显示需要审核
            isAudit:false,
            // currentPage:this.currentPage
            // 文件格式是否可以下载
            isDownload:false,
            // 是否展示下载文件和预览文件
            downloadFile:false,

            imgsList: [], //预览文件

            viewModal:false,  // 预览弹框

            modalHeight:"700",  // 弹框高度 

            isFileEncrypt: false, // 是否文件加密
        };
    },
    //监听属性 类似于data概念
    computed: {
      setEncryptLevelText(){
        return meetingData =>{
          // 没有时间是会议类型详情展示，会议类型不展示当前会议等级
          if (!meetingData.openTime) {
            return "";
          }
          var encryptLevel = meetingData.encryptLevel;
          var encryptLevelName=''
          this.$store.commit("judgeMeetLevel", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
            encryptLevelName=name
          }} );
          return encryptLevelName? " (" + encryptLevelName + ")" : "";
        }
      },
      setUserLevelText(){
        return val =>{
          var userNames = [];
          val.userNames.map((item)=>{
            var encryptLevel = item.encryptLevel;
            var encryptLevelName=''
            this.$store.commit("judgeMeetLevelUser", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
              encryptLevelName=name
            }} );

            userNames.push(item.nickName + (encryptLevelName? " (" + encryptLevelName + ")" : ""))
          })
          return userNames.join(",");
        }
      },
      userImgUrl() {
        return this.$store.state.app.userImgUrl;
      },

      isLimitOptDownload(){
        let emums = JSON.parse(sessionStorage.getItem('emums'));
        return ((datum)=>{
          if (this.isFileEncrypt) {
            return true;
          }
          //访问限制
          let limitOpt = parseInt(datum.fileFormatLimitOperate);
          //判断是否不能下载
          return !((emums.fileFormatLimitOpt.DOWNLOAD & limitOpt) == emums.fileFormatLimitOpt.DOWNLOAD);
        })
      },
      isLimitOptPreview(){
        let emums = JSON.parse(sessionStorage.getItem('emums'));
        return ((datum)=>{
          if (this.isFileEncrypt) {
            return true;
          }
          //访问限制
          let limitOpt = parseInt(datum.fileFormatLimitOperate);
          // 判断是否不能预览  processStatus切图状态   limitOpt文件格式操作限制，在文件格式管理中修改操作
          if ((emums.fileFormatLimitOpt.PREVIEW & limitOpt) == emums.fileFormatLimitOpt.PREVIEW) {
            // 无需切图可以预览
            if (datum.processStatus == emums.cropStatus.decline) {
              return false
            } else if (datum.processStatus == emums.cropStatus.already 
              && datum.processResult & (emums.fileProcessMethodEnum.CONVERT_PDF + emums.fileProcessMethodEnum.CONVERT_SLICING + emums.fileProcessMethodEnum.CONVERT_SMALL_PICTURE)
            ) {
              // 切图成功则需判断切图结果 是否是paf或者是图片方式
              return false
            } else{
              return true
            }
          } else{
            return true
          }
        })
      },
      // currentPage(){
      //   return this.$store.state.app.currentPage;
      // }
    },
    //监控data中的数据变化
    watch: {
      meetingId:{
        immediate: true, // 很重要！！
        deep:true,
        handler(val, oldVal) {
          if (val) {
            // 获取议题列表
            this.getTopicList();
            // 获取会议参数配置
            this.getConfigurationData();
          }
        }
      }
    },
    //方法集合
    methods: {
      // 获取配置数据
      getConfigurationData() {
        var param={}
        param.businessConfigList=[{
          businessId: this.meetingId,
          configNos: [
            this.$store.state.configNos.meetingConfigNos.datum_encrypt_config,
          ]
        }]
        this.$app.post("/config", param).then(res => {
            var businessConfigList=res.data.data.businessConfigList 
            if (res.data.code == 0 && businessConfigList.length>0) {
              businessConfigList.map((item)=>{
                switch (item.configNo) {
                  // 是否开启文件加密
                  case this.$store.state.configNos.meetingConfigNos.datum_encrypt_config:
                    try {
                      this.isFileEncrypt = JSON.parse(item.configValue).enable;
                    } catch (error) {
                      this.isFileEncrypt = false;
                    }
                    break;

                  default:
                    break;
                }
              })
            }
          })
      },
        onCancel(){
          this.imgsList = [];
        },
        // 点击预览文件
        previewFile(datum){
          this.pdfUrl = "";
          let emums = JSON.parse(sessionStorage.getItem('emums'));
          // pdf方式使用iframe打开文件
          if (datum.processResult == emums.fileProcessMethodEnum.CONVERT_PDF) {
            let realPath = datum.filePath.replace(/(\.[^\.]+)$/, '.pdf');
            this.pdfUrl = realPath;
            this.viewModal = true;
          } else{
            this.imgsList = [];
            let type = datum.fileExt.toLowerCase();
            this.modalHeight = window.innerHeight - 100;
            this.viewModal = true;
            if (type == "jpg" || type == "png" || type == "gif" || type == "bmp" || type == "dwg") {
              var dwgUrl=""
              if(type == "dwg"){
                dwgUrl = datum.filePath.replace(/\.dwg$/, '.jpg');  
              }
  
              let img = new Image();
              img.src = dwgUrl?dwgUrl:datum.filePath;
              this.isShowSpin = true;
              img.onload = () => { 
                this.isShowSpin = false;
              }
  
              this.imgsList.push({
                imgPath: dwgUrl?dwgUrl:datum.filePath
              });
            } else {
              this.postPreviewFile(datum.meetingDatumId);
            }
          }
        },
        // 预览文件
        postPreviewFile(id) {
          this.$app
            .post("/meetingDatum/viewFilePreview", { meetingDatumId: id })
            .then(res => {
              if (res.data.code == 0) {
                let datas = res.data.data;
                this.imgsList = datas.map(item => {
                  return { imgPath: item.imgPath+"?s="+Math.random() };
                });
              } else {
                this.$Message.error(res.data.msg);
              }
            });
        },
        // 下载文件
        downloadReport(datum) {

          let url = ajaxUrl + "/file/download";
          this.$store.commit("changeShowLoading", {
            status: true,
            text: "正在下载文件，请等待"
          });
          let fileName = datum.datumTitle;
          // if (fileName.indexOf("ofd") > -1) {
          //   fileName = fileName.replace("ofd", "pdf");
          // }
          this.$app
            .getFiles(
              url,
              { datumId: datum.datumId, meetingId: this.meetingId },
              fileName
            )
            .then(() => {
              this.$store.commit("changeShowLoading", { status: false, text: "" });
            });
        },
      
        // 菜单选择事件
        henderSelect(val){
            this.detailIndex=val
            if(this.detailIndex==2){
                this.detiilTitle='会议信息'
                this.titleIcon='document-text'
            }else if(this.detailIndex==3){
                this.detiilTitle='议题详情'
                this.titleIcon='ios-paper'
            }else if(this.detailIndex==4){
                this.detiilTitle='投票概述'
                this.titleIcon='podium'
            }else if(this.detailIndex==5){
                this.detiilTitle='审核记录'
                this.titleIcon='ios-list-outline'
            }
            // console.log(val)
        },
        // 预约状态颜色
        appointStautus(status){
         
            let statusObj={ //s为自行添加的字母 后面数字为状态
                s1:{color:"#f90",status:"审批中"},
                s2:{color:"#82af6f",status:"已通过"},
                s3:{color:"#ed3f14",status:"未通过"},
                s4:{color:"#abbac3",status:"已取消"},
                s:{color:"#abbac3",status:"无需审核"}
            }
            let showobj ;//返回的数字对象集合
            if(statusObj['s'+status]){
              showobj=statusObj['s'+status]
            }else{
              showobj=statusObj['s']
            }
            return showobj
        },
        // 审核状态颜色
        auditStautus(status) {
            let statusObj={ //s为自行添加的字母 后面数字为状态
                s0:{color:"#f90",status:"审批中"},
                s1:{color:"#82af6f",status:"已通过"},
                s2:{color:"#ed3f14",status:"未通过"},
                s3:{color:"#abbac3",status:"已取消"},
                s:{color:"#abbac3",status:"无需审核"}
            }
            let showobj ;//返回的数字对象集合
            if(statusObj['s'+status]){
              showobj=statusObj['s'+status]
              this.isAudit = true
            }else{
              showobj=statusObj['s']
              this.isAudit = false
            }
            return showobj
        },
        // 获取议题列表
        getTopicList(){
          this.$app
            .post("/meetingTopic/topicList", { meetingId: this.meetingId })
            .then(res => {
              if (res.data.code == 0) {
                if (res.data.data) {
                  this.topicList = [];
                  res.data.data.map((item)=>{
                    this.topicList.push({
                      title: item.title,
                      datumArray:[],
                      userNames:[]
                    })
                  })
                  let topicIds = [];
                  res.data.data.map((item)=>{
                    topicIds.push(item.id)
                  })
                  if (topicIds.length > 0) {
                    this.getTopicDatumList(topicIds);
                    this.getMeetingTopicUser(topicIds);
                  }
                }
              } else {
                this.$Message.error(res.data.msg);
              }
            });
        },
        // 获取资料信息
        getTopicDatumList(topicIds){
          this.$app
            .post("/meetingDatum/topicDatumList", { topicIds: topicIds })
            .then(res => {
              if (res.data.code == 0) {
                if (res.data.data) {
                  let fileIds = [];
                  res.data.data.map((item)=>{
                    fileIds.push(item.meetingDatumId);
                    if (topicIds.indexOf(item.topicId) != -1) {
                      this.topicList[topicIds.indexOf(item.topicId)].datumArray.push(item);
                    }
                  })
                  
                  this.$misc.getMeetingDatumLevel(this,fileIds,(data)=>{
                    this.topicList.map((item)=>{
                      item.datumArray.map((item)=>{
                        data.data.map((list)=>{
                          if (item.meetingDatumId == list.id) {
                            item.datumTitle += "(" + list.encryptLevelText + ")"
                          }
                        })
                      })
                    })
                  })
                }
              } else {
                this.$Message.error(res.data.msg);
              }
            });
        },
        // 获取议题参会人员
        getMeetingTopicUser(topicIds){
          this.$app
          .post("/meetingTopicUser/list", { topicIds: topicIds })
          .then(res => {
            if (res.data.code == 0) {
              if (res.data.data) {
                this.$emit("getTopicUser",res.data.data);
                res.data.data.map((item)=>{
                  if (topicIds.indexOf(item.topicId) != -1) {
                    this.topicList[topicIds.indexOf(item.topicId)].userNames.push(item);
                  }
                })
              }
            } else {
              this.$Message.error(res.data.msg);
            }
          });
        }

    },
    //生命周期 - 创建完成（可以访问当前this实例）
    created() { 
      
    },
    //生命周期 - 挂载完成（可以访问DOM元素）
    mounted() {
      
      // 是否展示下载文件和预览文件
      this.downloadFile = this.$route.query.downloadFile;

      if (this.$misc.getSecrecySystem()) {
        this.downloadFile = false;
      }

      // 判断议题详情是否显示
      var that = this
      var isEach = false
      if(that.stepList.length<1){
        that.isTopic=true
        return
      }
      that.stepList.forEach(el => {
        if(isEach){
          return
        }
        if(el.itemID==3){
          that.isTopic=true
          isEach=true
        }
      });
      if(!isEach){
        that.isTopic=false
      }
      // 判断结束
    },
    beforeCreate() {}, //生命周期 - 创建之前
    beforeMount() {}, //生命周期 - 挂载之前
    beforeUpdate() {}, //生命周期 - 更新之前
    updated() {}, //生命周期 - 更新之后
    beforeDestroy() {}, //生命周期 - 销毁之前
    destroyed() {}, //生命周期 - 销毁完成
    activated() {}, //如果页面有keep-alive缓存功能，这个函数会触发
}
</script>
<style lang='less' scoped>
//@import url(); 引入公共css类
.detalBox{
    box-sizing: border-box;
    border: 1px solid #E5E5E5;
    border-radius: 4px;
    padding: 40px 20px;
    width: 100%;
    background: #fff;
    overflow: hidden;
    vertical-align: top;
    position: relative;
    // padding-left: 240px;
    display: flex;
    .detailMenu{
        // position: absolute;
        flex-grow:0;
        vertical-align: top;
        height: 100%;
        color: #999999;
        // display: inline-block;
        :global(.ivu-icon){
            width: 15px;
        }
        :global(.ivu-menu-item){
            font-size: 16px;
        }
    }
    .ivu-menu-light.ivu-menu-vertical .ivu-menu-item-active:not(.ivu-menu-submenu) {
        border-right: 2px solid #2097F3;
    }
    .ivu-menu-light.ivu-menu-vertical .ivu-menu-item-active:not(.ivu-menu-submenu){
        color: #2d8cf0;
    }
    .detailCotent{
        flex-grow:1;
        height:  calc(100% - 10px);
        width: 100%;
        padding-left: 40px;
        overflow: auto;
        .contenTitle{
            :global(.ivu-icon){
                font-size: 20px;
                margin-right: 4px;
            }
            font-size: 18px;
            color: #2097F3;
            padding-bottom:14px
        }
        .textBox{
            .detailTitle{
              &::before{
                content:"";
                width:2px;
                height: 12px;
                background:#2097F3;
                display: inline-block;
                vertical-align: middle;
                margin-right: 10px;
              }
              &>span{
                font-size: 14px;
                color: #2097F3;
                vertical-align: middle;
                font-weight: bold;
                &>span{
                  color:#999;
                  text-shadow: none;
                  font-weight: 100;
                }
              }
            }
            .detailMHeader{
              padding: 16px 12px 20px;
              border-bottom: 1px #eee solid;
              margin-bottom: 20px;
              &>div{
                font-size: 16px;
                color:#333;
                margin-bottom: 12px;
                font-weight: bold;
              }
              &>span{
                  color: #999;
                  font-size: 14px;
                  margin-right: 60px;
                  &>span{
                    color: #333;
                }
              }
            }
            &>div,.themeList{
                &>dl{
                    padding: 28px 12px 0;
                    &>dt{
                        color: #999;
                        font-size: 14px;
                        min-width: 105px;
                    }
                    &>dd{
                        padding-top:12px;
                        color: #333;
                        font-size: 14px;
                        letter-spacing: 1px;
                        word-break:break-all;
                        &>.fileList{
                            padding: 5px 0;
                            display: flex;
                            span{
                              display: block;
                              vertical-align: middle;
                              img{
                                width: 20px;
                                margin-right:10px;
                              }
                            }
                            .fileTitle{
                              max-width:80%; flex-grow: 1;flex-shrink: 1;
                            }
                        }

                        .previewList{
                          border-bottom: 1px solid #eee;
                          margin-bottom: 5px;

                            .downloadFile{
                              margin-right: 10px;
                              height: 28px;
                            }

                            .previewFile{
                              margin-left: auto;
                              margin-right: 10px;
                              height: 28px;
                            }
                        }
                    }
                }
            }

        }
        .textBox{
            &>div{
                width: 100%;
                &>.wizardMainBoxVote {
                  &>div{
                    width: 30%;
                    float: left;
                    margin:12px;
                    p{
                      line-height: 28px;
                      label{
                        color:#999;
                      }
                      span{
                        colol:#333;
                        float: right;
                      }
                    }
                  }
                }
                .themeList{
                    border-bottom: 1px #eee solid;
                    &>.h7{
                        font-weight: 600;
                        font-size: 16px;
                        margin:16px 12px;
                    }
                    &>dl{
                        padding: 0 12px 28px 12px;
                        &:last-child{
                          padding-bottom: 16px;
                        }
                    }
                }
            }
        }

    }
}
/deep/.previewModal {
  overflow: hidden !important;
  display: -webkit-box;
  display: -ms-flexbox;
  display: flex;
  -webkit-box-align: center;
  -ms-flex-align: center;
  align-items: center;
  -webkit-box-pack: center;
  -ms-flex-pack: center;
  justify-content: center;

  .ivu-modal-footer {
    padding: 0;
    border: 0 none;
  }
  .contentBox {
    display: flex;
    align-items: center;
    justify-content: center;
    img {
      max-width: 100%;
      box-shadow: 0px 2px 20px 0px #ccc;
      -webkit-box-shadow: 0px 2px 20px 0px #ccc;
      -ms-box-shadow: 0px 2px 20px 0px #ccc;
      margin-bottom: 10px;
    }
  }
  .ivu-modal-body {
    padding: 10px;
    height: auto;
    overflow: auto;
  }
  .ivu-modal {
    top: 0 !important;
  }
}
</style>
