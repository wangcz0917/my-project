/** 会议记录  */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;
/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "会议记录",
        /** 模块标识 */
        nickTitle: "HYJL",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#summaryBox",
    /** 数据 */
    state: {
        meeting: {},
        summaryHistory:[],
        pageSize:12,
        pageNo:1,
        scrollControl:true,
        navigateLastPage:0,
        hasNextPage:true,
        endTime:0,
        voicePlay:false,
        // 在手写的段落中 当前分段的内容
        contentSegments:[],
        // 被协同数据
        beShareParagraph:{},
        // 当前语音录入中的段落id
        addParagraphIds:[],
        // 协同操作类型
        beShareParagraphType:{
            controlParagraph:1,  // 控制
            addParagraph:2,      // 添加
            deleteParagraph:3,   // 删除
            mergeParagraph:4,    // 合并
            editingParagraph:5,  // 编辑
            cancelParagraph:6,   // 关闭控制
            subsectionParagraph:7,   // 语音分段
            byHandParagraph:8,   // 手写分段
            openParagraph:9,   // 打开关闭语音
            changesUser:10,    // 选择人员
        },
        // 是否有拾音终端
        isHadVoicePickup: false,
        // 语言转写时分段mark
        markList: new Set(),
    },
    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            let vioceBntHtml = ""
            let seeBtnHtml = ""
            // 开始识别按钮只有在pad中可以展示，升降器直接按麦秆进行识别
            if (this.state.isHadVoicePickup && _dmApi.node.nodeType == dm.sysEnum.nodeType.pad && _dmApi.config.tenantSystem && _dmApi.config.tenantSystem.ENABLE_SPEECH_RECOGNITION == 1) {
                vioceBntHtml = `
                    <div class='startVioce'><div></div>`+ i18next.t("开始识别") +`</div>
                    <div class='endVioce'><div></div>`+ i18next.t("结束识别") +`</div>
                `
            }
             if (_dmStore.user.isHost) {
                    seeBtnHtml =  `<div class="summaryBoxSeeBtn">
                            <div class='allSee'><div></div>`+ i18next.t("全员可见") +`</div>
                        </div>`
             }
            _self.html(`
                <div id="summaryBox">
                    <div class="summaryBoxTop">
                        <div class="summaryBoxTopStatus"></div>
                        <div class="summaryBoxTopTitle">
                            <span class="summaryBoxTopTitleText show-decoration">
                                <span></span>
                            </span>
                        </div>
                    </div>
                    <div class="topBtn">
                        <div class="topBarClose"></div>
                    </div>
                    <div class="summaryBoxMain">
                        <div class="summaryBoxMainAll"></div>
                    </div>
                    <div class="summaryBoxMainHide">
                        <div class="summaryBoxMainAllHide"></div>
                    </div>
                    <div class="summaryBoxMainBtn">
                        `+ vioceBntHtml +`
                        <div class='showVioce'><div></div>`+ i18next.t("最新语音") +`</div>
                    </div>
                    `+seeBtnHtml+`
                    <div class="summaryBoxPlay">
                        <div class="summaryBoxPlayTool">
                            <div class="audio-player">  
                                <audio id="audio" src="../../../static/temp/test.mp3" ></audio>  
                                <div id="playPauseBtn"></div>  
                                <input type="range" min="0" max="100" step="1" id="timeSlider">  
                                <span id="audioTime"></span>
                            </div>  
                        </div>
                        <div class="summaryBoxPlayBtn"></div>
                        <div class="summaryBoxPlayMin">
                            <div id="summaryBoxPlayMinBtn"></div>
                        </div>
                    </div>
                    <div class="summaryBoxTopic bg"></div>
                    <div class="summaryBoxRightBox">

                        <div class="summaryBoxRightBoxItem addTopFun">
                            <div class='addTop btnStyle'></div>
                            <div>`+ i18next.t("向上加段") +`</div>
                        </div>

                        <div class="summaryBoxRightBoxItem addBottonFun">
                            <div class='addBotton btnStyle'></div>
                            <div>`+ i18next.t("向下加段") +`</div>
                        </div>

                        <div class="summaryBoxRightBoxItem mergeTopFun">
                            <div class='mergeTop btnStyle'></div>
                            <div>`+ i18next.t("向上合并") +`</div>
                        </div>
 
                        <div class="summaryBoxRightBoxItem mergeBottonFun">
                            <div class='mergeBotton btnStyle'></div>
                            <div>`+ i18next.t("向下合并") +`</div>
                        </div>

                        <div class="summaryBoxRightBoxItem subsectionFun">
                            <div class='subsection btnStyle'></div>
                            <div>`+ i18next.t("分段") +`</div>
                        </div>

                        <div class="summaryBoxRightBoxItem deleteSFun">
                            <div class='deleteS btnStyle'></div>
                            <div>`+ i18next.t("删除句子") +`</div>
                        </div>

                        <div class="summaryBoxRightBoxItem deletePFun">
                            <div class='deleteP btnStyle'></div>
                            <div>`+ i18next.t("删除段落") +`</div>
                        </div>

                    </div>
                </div>
            `);
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        var that = this
        that.state.meeting = obj.meeting;
        that.voicePlay=obj.voicePlay
        that.state.summaryHistory=obj.summaryHistory;
        that.showFun();
    },
    /** 显示 */
    showFun: function () {

        var that = this;
        $(that.self).parent().addClass("active");

        this.domFun();

        var tT = $(that.self).find(".summaryBoxMain");
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },

    /** 数据可视化 */
    domFun: function () {

        var that = this

        if(_dmStore.meeting.nowmeeting.status==1){
            // 当前选中的议题，或会议名称
            $(that.self + " .summaryBoxTopStatus").removeClass("status0 status1 status2").html(i18next.t("进行中")).addClass("status1");
        }else{
            // 当前选中的议题，或会议名称
            $(that.self + " .summaryBoxTopStatus").removeClass("status0 status1 status2").html(i18next.t("未开始")).addClass("status1");
        }
        $(that.self + " .summaryBoxTopTitleText>span").html(_dmStore.meeting.nowmeeting.meetingName);

     
        // 当前内容
        // var summaryHistory = [
        //     { id: "1", userId: "a62202dfbb7243f88fd6e6b529d6d5b4", username: "张三", content: "<span>这个会议记录的段落内容，</span><span>这个会议记录的段落内容，</span><span>这个会议记录的段落内容。</span>" },
        // ];

        that.dataRendering(that.state.summaryHistory)
        if(that.state.meeting.topics){
            var summaryTopicHtml = "";
            for (var i = 0; i < that.state.meeting.topics.length; i++) {
                let topicItem = that.state.meeting.topics[i];
                // 自定义属性
                var topicItemExtendHtml = "";
                for (var j = 0; j < topicItem.extendProperties.length; j++) {
                    topicItemExtendHtml += `
                        <div>
                            <label>` + topicItem.extendProperties[j].propertyName + `：</label>
                            <span>` + (topicItem.extendProperties[j].propertyValue || '-') + `</span>
                        </div>`
                }
                if (topicItemExtendHtml != "") {
                    topicItemExtendHtml = `<div class="itemLiMore">` + topicItemExtendHtml + `</div>`;
                }

                var usersList=that.state.meeting.topics[0]
                var userHtml=`<div class="userCon">`
                userHtml+=` <div class="userConL">`+ i18next.t("列席人员：") +`</div>`
                userHtml+=` <div class="userConR">`
                for (var j = 0; j < usersList.users.length; j++) {
                    if(j==usersList.users.length-1){
                        userHtml += `<div>` + usersList.users[j].nickname + `</div>`
                    }else{
                        userHtml += `<div>` + usersList.users[j].nickname + `、</div>`
                    }

                }
                userHtml+=` </div>`;
                userHtml+=`</div>`;


                // 议题状态
                let topicStatus = _dmStore.topic.getTopicStatusTag(topicItem.status);

                // 议题项
                summaryTopicHtml += `
                    <li class="itemLi" data-id="`+ topicItem.id + `" data-mark="`+topicItem.mark+`">
                        <div class="itemLiTitle">
                            <label>`+ dm.cNo[i + 1] + `、</label>
                            <span>`+ topicItem.title + `</span>
                            <i class="status`+ topicStatus.statusN + `">` + topicStatus.statusT + `</i>
                        </div>
                        `+ topicItemExtendHtml  + userHtml + `
                    </li>`
                // userHtml
            }
            $(this.self + " .summaryBoxTopic").html(summaryTopicHtml);
        }
        

        // 隐藏编辑用户
        $(that.self + " .summaryBoxMainItemEditUser").each(function (index, item) {
            if ($(item).html() == "") {
                $(item).hide();
            }
            else {
                $(item).show();
            }
        })

        var pDiv = $(that.self).find(".summaryBoxMain");
        that.state.scrollControl=false
        pDiv.animate({
            scrollTop: parseInt(10000)
        }, 200,"linear",function(){
            that.state.scrollControl=true
        });

        that.audioFun()
        /** 按钮点击事件赋予 */
        that.eventFun();
        // 初始化新增段落
        if(that.state.summaryHistory.length == 0){
            // that.addItem("empty")
        }

    },

    // 根据id选中对应的语音段落 禁止操作
    selectParagraphFun:function(data) {
        var that=this

        // 清除相同的选择段落
        $(that.self + " .summaryBoxMainItem.pointerNone").find(".summaryBoxMainItemBeShare div").each(function(index,item){
            if($(item).attr("data-id")==data.userId){
                $(item).parents(".summaryBoxMainItem").removeClass("pointerNone")
            }
        })
        var index=0
        if(data.index){
            index=data.index
        }
        var dom= $($(that.self + " .summaryBoxMainItem[data-pkid="+data.paragraphId+"]")[index])
        // 只有主持人可以编辑
        if(!_dmStore.user.isHost){
            dom.find(".summaryBoxMainItemBeShare div").html(data.userName+i18next.t("正在编辑中")).attr("data-id",data.userId)
            dom.addClass("pointerNone").removeClass('summaryBoxMainItemActive');
        }

        // $(that.self + " .summaryBoxMainItem").each(function (index, item) {
        //     if($(item).attr("data-pkid")==data.paragraphId){
        //         $(item).find(".summaryBoxMainItemBeShare div").html(data.userName+"正在编辑中").attr("data-id",data.userId)
        //         $(item).addClass("pointerNone").removeClass('summaryBoxMainItemActive');
        //     }
        // })
    },

    // 取消控制
    cancelParagraphFun(data){
        var that=this
        var paragraphId=data.paragraphId
        var dom=$(that.self + " .summaryBoxMainItem[data-pkid="+paragraphId+"]")
        dom.removeClass("pointerNone")
        this.state.beShareParagraph={}
    },

    // 语音分段功能
    subsectionParagraphFun(data){
        var that = this
        var paragraphId=data.paragraphId
    
        var dom=$($(that.self + " .summaryBoxMainItem[data-pkid="+paragraphId+"]"))
        var newParagraphId=data.newParagraphId
        var newParagraphId1=data.newParagraphId1
        that.SegmentedControl(dom,data.mark,_dmApi.user.id,data.isDownDivide,function(params,prevAllStr,nextAllStr,pkid,mark){
            dom.removeClass('summaryBoxMainItemActive')
            dom.find(".summaryBoxMainItemTxtContent").html(prevAllStr)
            if (data.isDownDivide) {
                dom.after(dom.prop('outerHTML'))
                dom.next().find(".summaryBoxMainItemTxtContent").html(nextAllStr)
                dom.next().attr("data-pkid",newParagraphId)
                dom.next().attr("data-mark",newParagraphId)
            } else{
                dom.before(dom.prop('outerHTML'))
                dom.prev().find(".summaryBoxMainItemTxtContent").html(nextAllStr)
                dom.prev().attr("data-pkid",newParagraphId)
                dom.prev().attr("data-mark",newParagraphId)
            }
            dom.attr("data-pkid",newParagraphId1)
            dom.attr("data-mark",newParagraphId1)
            console.log(dom,"domdomdom");
            
            if(data.userId && data.name){
                if (data.isDownDivide) {
                    dom.next().find(".summaryBoxMainItemUser").attr("data-name",data.name).attr("data-userid",data.userId).html(data.name)
                } else{
                    dom.prev().find(".summaryBoxMainItemUser").attr("data-name",data.name).attr("data-userid",data.userId).html(data.name)
                }
            }
            /** 按钮点击事件赋予 */
            that.eventFun();
        })
    },

    // 他人打开或者关闭语音
    openParagraphFun(data){
        if(data.isOpen){

            $(".hosterDivMainBoxLi .closeVoice").show()
            $(".hosterDivMainBoxLi .openVoice").hide()


            $(view.self).find(".startVioce").hide();
            $(view.self).find(".endVioce").css({
                "display":"flex"
            });
        }else{

            $(".hosterDivMainBoxLi .closeVoice").hide()
            $(".hosterDivMainBoxLi .openVoice").show()

            $(view.self).find(".startVioce").show();
            $(view.self).find(".endVioce").hide();
        }
    },

    // 选择人员
    changesUserFun(data){
        var dom=$(this.self + " .summaryBoxMainItem[data-pkid="+data.paragraphId+"]")
        dom.find(".summaryBoxMainItemUser").attr("data-userId", data.userId);
        dom.find(".summaryBoxMainItemUser").attr("data-name", data.userName);
        dom.find(".summaryBoxMainItemUser").html("<span>"+data.userName+"</span>");
    },

    // 手写分段功能
    byHandParagraphFun(data){
        var that=this
        var paragraphId=data.paragraphId
        var dom=$(that.self + " .summaryBoxMainItem[data-pkid="+paragraphId+"]")

        var str=''
        str+='<span data-begintimestamp=0 data-endtimestamp=0 data-id='+data.id+' data-mark='+data.mark+' data-text='+data.text+' data-path='+data.path+'>'+data.text+'</span>'
        str+='<span data-begintimestamp=0 data-endtimestamp=0 data-id='+data.id1+' data-mark='+data.mark1+' data-text='+data.text1+' data-path='+data.path+'>'+data.text1+'</span>'

        dom.find("span[data-mark="+data.oldMark+"]").replaceWith(str);
    },

    // 添加的段落模板
    addStrTemplate(data){
        var that=this
        var contenType=$(that.self).parent().attr("id")!='summaryConViceo' && _dmStore.user.isHost
        let userName = _dmApi.user.nickname;
        var addItemStr = `            
            <div class="summaryBoxMainItem" data-pkid="`+data.paragraphId+`">
                <div class="summaryBoxMainItemTop">
                    <div class="summaryBoxMainItemUser" data-userId="" data-name="未知"><span>`+ i18next.t("未知") +`</span></div>
  
                    <div class="summaryBoxMainItemCenter"></div>
                    <div class='summaryBoxMainItemBeShare'>
                        <span>!</span>
                        <div>王安石正在编辑</div>
                    </div>
                </div>
                <div class='summaryBoxMainItemBotton'>
                    <div class='summaryBoxMainItemBAdd'></div>
                    <div class='summaryBoxMainItemBMerge'></div>
                </div>
                <div class="summaryBoxMainItemTxt">
                    <div class="summaryBoxMainItemTxtContent" contenteditable="`+contenType+`" id='ttt'>
                        <span data-begintimestamp="0" data-endtimestamp="0" data-id="`+data.voiceSentences.pkid+`" data-mark="`+data.voiceSentences.mark+`" data-text="`+data.voiceSentences.text+`" data-path="`+data.voiceSentences.path+`" >`+data.voiceSentences.text+`<span>
                    </div>
                </div>
            </div>
        `; 

        return addItemStr
    },

    // 添加对应的语音内容
    addParagraphFun:function(data){
        var that=this
        var preParagraphId=data.preParagraphId
        var prevDom=$(that.self + " .summaryBoxMainItem[data-pkid="+preParagraphId+"]")
        if(prevDom.length!=0){
            prevDom.after(that.addStrTemplate(data))
            /** 按钮点击事件赋予 */
            that.eventFun();
        }
    },

    // 删除段落或者句子 段落根据paragraphId判断 句子根据id判断
    deleteParagraphFun:function(data){
        var that=this
        var mark=data.mark
        var paragraphId=data.paragraphId
        // id是删除句子
        if(!data.isParagraph){
            var length=$(that.self + " .summaryBoxMainItem[data-pkid="+paragraphId+"]").find(".summaryBoxMainItemTxtContent span").length
            if(length.length==1){
                $(that.self + " .summaryBoxMainItem[data-pkid="+paragraphId+"]").remove()
            }else{
                $(that.self + " .summaryBoxMainItem[data-pkid="+paragraphId+"]").find("span[data-mark="+mark+"]").remove()
            }
          
        // paragraphId是删除段落
        }else{
            $(that.self + " .summaryBoxMainItem[data-pkid="+paragraphId+"]").remove()
        }
    },

    // 合并段落
    mergeParagraphFun:function(data){
        var that=this
        var lastCon=$(that.self).find(".summaryBoxMainItem[data-pkid="+data.lastParagraphId+"]").find(".summaryBoxMainItemTxtContent").html()
        $(that.self).find(".summaryBoxMainItem[data-pkid="+data.preParagraphId+"] .summaryBoxMainItemTxtContent").append(lastCon)
        $(that.self).find(".summaryBoxMainItem[data-pkid="+data.lastParagraphId+"]").remove()
    },

    // 编辑语音内容
    editingParagraphFun:function(data){
        var that=this
        var paragraphId=data.paragraphId
        var prevDom=$(that.self + " .summaryBoxMainItem[data-pkid="+paragraphId+"]")
        prevDom.find(".summaryBoxMainItemTxtContent span").each((index,item)=>{
            data.updateSentences.map(items=>{
                if($(item).attr("data-id")==items.id){
                    $(item).attr("data-text",items.text)
                    $(item).html(items.text)
                }
            })
        })
    },

    // 原本在头部上的内容 暂时先保留
    //  <div class="summaryBoxMainItemEdit">
    //     <span class="summaryBoxMainItemEditUser"></span>
    //     <span class="summaryBoxMainItemEditAdd">段落</span>
    //     <span class="summaryBoxMainItemEditDel">删除</span>
    // </div>

    // 数据渲染
    dataRendering:function(summaryHistory,addType,callback){
        summaryHistory=summaryHistory.reverse()
        var that = this
        // 显示内容
        var summaryBoxMainHtml = "";
        // if(summaryHistory.length == 0){
        //     that.addItem("empty")
        // }
        // summaryHistory=summaryHistory.reverse()
        for (var i = 0; i < summaryHistory.length; i++) {
            var voiceSpan1=''
            var userData=[]
            summaryHistory[i].voiceSentences=summaryHistory[i].voiceSentences.reverse()
            if(summaryHistory[i].voiceSentences.length>0){
                for(var j=0;j<summaryHistory[i].voiceSentences.length;j++){
                    var data=summaryHistory[i].voiceSentences[j]

                    var beginTimestamp=data.beginTimestamp?data.beginTimestamp:'0'
                    var endTimestamp=data.endTimestamp?data.endTimestamp:'0'
                    var markName = data.nickname? data.nickname: summaryHistory[i].user.nickname;
                    var voiceSpan = "<span data-beginTimestamp='" + beginTimestamp + "' data-endTimestamp='" + endTimestamp + "' data-id='" + data.id + "' data-mark='" + data.mark + "' data-text='" + data.text + "'>" + data.text + "</span>";
                    voiceSpan1+=voiceSpan
                    if(userData.length>0){
                        var num=0
                        userData.map((item,index)=>{
                            if(item.id==summaryHistory[i].id){
                                item.voiceSpan=item.voiceSpan+voiceSpan
                            } else{
                                num++
                            }
                            if(num==userData.length){
                                userData.push({
                                    "nickname":data.nickname? data.nickname: summaryHistory[i].user.nickname,
                                    "voiceSpan":voiceSpan,
                                    "userId":data.userId? data.userId: summaryHistory[i].user.id,
                                    "id": summaryHistory[i].id,
                                })
                            }
                        })
                    }else{
                        userData.push({
                            "nickname":data.nickname? data.nickname: summaryHistory[i].user.nickname,
                            "voiceSpan":voiceSpan,
                            "userId":data.userId,
                            "id":summaryHistory[i].id
                        })
                    }
                   

             
                 
                }
            }else{
                continue;
                var voiceSpan="<span data-beginTimestamp=0 data-endTimestamp=0 data-id= "+summaryHistory[i].id+"  data-mark=未知 data-text='' data-path=未知></span>"
                userData.push({
                    "nickname": summaryHistory[i].user.nickname,
                    "voiceSpan": voiceSpan,
                    "userId": summaryHistory[i].user.id,
                    "id":summaryHistory[i].id,
                })
            }

            // 当前段落的人员id
            var userId=''
            var userName=''

            var opinionStatus=summaryHistory[i].opinionStatus
            var contenType=$(this.self).parent().attr("id")!='summaryConViceo' && _dmStore.user.isHost

            userData.map((items,index)=>{

                if(items.nickname){
                    userName=items.nickname
                    userId=items.userId
                }else{
                    userName=summaryHistory[i].voiceSentences[0].nickname?summaryHistory[i].voiceSentences[0].nickname: i18next.t("未知");
                    userId=summaryHistory[i].user.id
                }

                var mark=''

                if(summaryHistory[i]){
                    mark=summaryHistory[i].id
                } else{
                    mark = "未知";
                }
           
                
                summaryBoxMainHtml += `
                <div class="summaryBoxMainItem" data-pkid="`+summaryHistory[i].id+`" data-mark="`+mark+`">
                    <div class="summaryBoxMainItemTop">
                        <div class="summaryBoxMainItemUser" data-userId="`+ userId + `"  data-name="` + userName + `"><span>` + userName + `</span></div>
                             <div class="summaryBoxMainItemCenter"></div>
                        <div class='summaryBoxMainItemBeShare'>
                            <span>!</span>
                            <div>王安石正在编辑</div>
                        </div>
                        
                    </div>
                    <div class='summaryBoxMainItemBotton'>
                        <div class='summaryBoxMainItemBAdd'></div>
                        <div class='summaryBoxMainItemBMerge'></div>
                    </div>
                    <div class="summaryBoxMainItemTxt" data-audioUrl=`+summaryHistory[i].voiceUrl+`>
                        <div class="summaryBoxMainItemTxtContent" contenteditable=`+contenType+` id='ttt'>`+ items.voiceSpan + `</div>
                    </div>
                </div>`
            })

            
        }

        if(addType){
            $(this.self + " .summaryBoxMain>div").prepend(summaryBoxMainHtml);
        }else{
            $(this.self + " .summaryBoxMain>div").append(summaryBoxMainHtml);
        }

        // 在段落中添加人员信息
        $(this.self + " .summaryBoxMain .summaryBoxMainItem").each((index,item)=>{

            var userName=$(item).find(".summaryBoxMainItemUser").attr("data-name")
            var userId=$(item).find(".summaryBoxMainItemUser").attr("data-userid")

            $(item).find(".summaryBoxMainItemTxtContent span").attr("data-name",userName)
            $(item).find(".summaryBoxMainItemTxtContent span").attr("data-userid",userId)
        })



        if(callback){
            var height=this.getTemplateHeight(summaryBoxMainHtml)
            callback(height)
        }
    },


    
    getTemplateHeight:function (templateString) {
        $(this.self).find('.summaryBoxMainHide>div').append(templateString)
        // 获取高度
        var height=-30
        $(this.self).find('.summaryBoxMainHide .summaryBoxMainItem').each((index,item)=>{
            height=$(item).outerHeight(true)+height
        })
        $(this.self).find('.summaryBoxMainHide>div').html("")
        return height;
    },

    // 音频加载
    audioFun:function(){
         // 音频处理
            var that=this
            const audio = document.getElementById('audio');
            const playPauseBtn = document.getElementById('playPauseBtn');
            const timeSlider = document.getElementById('timeSlider');
            const audioTime = document.getElementById('audioTime');
            const playMinBtn = document.getElementById('summaryBoxPlayMinBtn');
            // audio.play();

            $(audio).unbind()
            $(playPauseBtn).unbind()
            $(timeSlider).unbind()
            $(audioTime).unbind()
            $(playMinBtn).unbind()
          
          

            audio.addEventListener("canplay", function () {
                timeSlider.value = parseInt((audio.currentTime / audio.duration) * 100);
                audioTime.innerHTML = _dmTool.timeStatus.formatTime(parseInt(audio.currentTime)) + "/" + _dmTool.timeStatus.formatTime(parseInt(audio.duration));
            })

            audio.addEventListener("timeupdate", function () {
         
                timeSlider.value = parseInt((audio.currentTime / audio.duration) * 100);
                audioTime.innerHTML = _dmTool.timeStatus.formatTime(parseInt(audio.currentTime)) + "/" + _dmTool.timeStatus.formatTime(parseInt(audio.duration));
                $(timeSlider).css('background-size', timeSlider.value + '% 100%');

                if(that.state.endTime && audio.currentTime>=that.state.endTime/1000){
                    audio.pause()
                }
            })

            audio.addEventListener("play", function () {
                $(playPauseBtn).addClass("play");
                $(that.self + " #summaryBoxPlayMinBtn").addClass("play");
            })

            audio.addEventListener("pause", function () {
                $(playPauseBtn).removeClass("play");
                $(that.self + " #summaryBoxPlayMinBtn").removeClass("play");
            })

            playPauseBtn.addEventListener('click', function (e) {
                e.stopPropagation()
                if (audio.paused) {
                    audio.play();
                } else {
                    audio.pause();
                }
            });

            playMinBtn.addEventListener('click', function (e) {
                e.stopPropagation()
                if (audio.paused) {
                    audio.play();
                } else {
                    audio.pause();
                }
            });

            timeSlider.addEventListener('input', function () {
                var currentT = parseInt(this.value * audio.duration / 100);
                audio['currentTime'] = currentT; // 根据滑块的位置设置音频的当前播放时间，这里假设滑块的最大值为音频的50%时长。你可以根据实际需求调整这个逻辑。  
            });
        
    },
   


    
    /** 事件 */
    eventFun: function () {
        var that = this;

        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", function (e) {
                    e.stopPropagation();
                    callback(this, index);
                })
            })
        }
        // 全员可见
        clickFun(".allSee", function () {
            var data = {
                "approvalUser": dmApi.user.id,
            }
            _dmStore.share.send.summaryAllSee(data);
            _dmTool.tip.show("全员可见已发送");
        })
        /* 
            没有拾音终端，pad端会有开始识别按钮，点击识别按钮调用客户端方法发送ws地址，
            pad客户端打开语音识别之后，调用web端 openVoiceCallback 方法
        */
        clickFun(".startVioce", function () {
            // logic.openVoiceCallback(1);
            dm.isOpenVoice = true;
            // 通知pad客户端进行开始语音识别
            _dmClient.set.startSpeechRecognition(_dmApi.node.voiceWs);
            _dmTool.loadTip.show(i18next.t("加载中！"))
        })

        // 滚动到底部
        clickFun(".showVioce", function () {
            var pDiv = $(that.self).find(".summaryBoxMain");
            var scrollTop=$(that.self).find(".summaryBoxMain>div").height()
            that.state.scrollControl=false
            pDiv.animate({
                scrollTop: parseInt(scrollTop)
            }, 200,"linear",function(){
                that.state.scrollControl=true
            });
        })

        // 结束录制声音
        clickFun(".endVioce", function () {
            var topicId=null
            _dmStore.meeting.nowmeeting.topics.map((item,index)=>{
                if(item.status==dm.sysEnum.topicStatus.progress){
                    topicId=item.id
                }
            })
            topicId=topicId?topicId: _dmStore.meeting.nowmeeting.topics[0].id

            var parasm={
                mac: _dmApi.node.mac,
                isOpen:false,
                meetingId:_dmStore.meeting.nowmeeting.id,
                topicId:topicId,
                userName: _dmApi.user.nickname,
                isVoicePickup:true,
                userId: _dmApi.user.id,
                roomNo: _dmStore.meeting.nowmeeting.roomNos[0],
            }
            _dmStore.meeting.nowmeeting.mikeContrl(parasm).then(res=>{
                if(res.code==0){
                    dm.isOpenVoice = false;
                    _dmTool.tip.show("结束录制语音！");
                    $(that.self + " .startVioce").show()
                    $(that.self + " .endVioce").hide()
    
                    var params={
                        "type":9,        
                        "isOpen":false,
                        "user": _dmApi.user.id,
                        "name": _dmApi.user.name,
                    }
                    
                    // socket.send.shareParagraphFun(params)

                    return
    
                    // 分段保持当前录入的语言
                    var newVoiceCon= $(that.self).find(".summaryBoxMainItem[data-pkid="+paragraphId+"]")
    
                    var params=[]
                    newVoiceCon.each((index,item)=>{
                        var voiceSentences=[]
    
                        $(item).find(".summaryBoxMainItemTxtContent span").each((indexs,items)=>{
                            if($(items).hasClass("verify")){
                                return
                            }
                            voiceSentences.push({
                                mark:$(items).attr("data-mark"),
                            })
                        })
    
                        params.push({
                            "userId":$(item).find(".summaryBoxMainItemUser").attr("data-userid"),
                            "voiceSentences":voiceSentences,
                            "pkid":paragraphId
                        })
                    })
                    params=params
                    _dmStore.meeting.nowmeeting.updateSentenceForParagraph(params).then(data=>{
                        // if(data.id)
                        if(data.code==0){
                            var data=data.data
                            params.map((item,index)=>{
                                $($(that.self).find(".summaryBoxMainItem[data-pkid="+item.pkid+"]")[0]).attr("data-pkid",data[index].pkid)
                              
                            })
                        }else{
                            // _dmTool.tip.show(data.msg);
                        }
                    })
                }else{
                    _dmTool.tip.show(res.msg);
                }
        
            })
        })

        // 向上加段
        clickFun(".addTopFun", function () {
            that.addItem('top')
        })

        clickFun(".summaryBoxMainItemBAdd", function (_this) {
            var dom=$(_this).parents(".summaryBoxMainItem")

            that.addItem('bottom',dom)  
        })


        // 向下加段
        clickFun(".addBottonFun", function () {
            that.addItem('bottom')          
        })

        // 向上合并
        clickFun(".mergeTopFun", function () {

            var preParagraphId=$(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").prev().attr("data-pkid")

            var lastParagraphId=$(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").attr("data-pkid")

            var lastCon=$(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive .summaryBoxMainItemTxtContent").html()

            var params={
                preParagraphId:preParagraphId,
                lastParagraphId:lastParagraphId
            }

            that.mergeItem(params,function(){
                $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").prev().find(".summaryBoxMainItemTxtContent").append(lastCon)
                $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").remove()
                /** 按钮点击事件赋予 */
                that.eventFun();

                var param={
                    type:4,
                    "preParagraphId":preParagraphId,
                    "lastParagraphId":lastParagraphId,
                    "user":_dmApi.user.id
                }
                
                socket.send.shareParagraphFun(param)
            })
        })



        // 向下合并
        clickFun(".mergeBottonFun,.summaryBoxMainItemBMerge", function (_this) {
  

            var activeDom=null
            if($(_this).hasClass("summaryBoxMainItemBMerge")){
                activeDom=$(_this).parents(".summaryBoxMainItem")
            }else{
                activeDom=$(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive")
            }


            // 段落id
            var preParagraphId=activeDom.attr("data-pkid")
            // 段落id
            var lastParagraphId=activeDom.next().attr("data-pkid")
            // 被合并段落的数据
            var lastCon=activeDom.next().find(".summaryBoxMainItemTxtContent").html()

            var params={
                preParagraphId:preParagraphId,
                lastParagraphId:lastParagraphId
            }
            that.mergeItem(params,function(){
                activeDom.find(".summaryBoxMainItemTxtContent").append(lastCon)
                activeDom.next().remove()
                /** 按钮点击事件赋予 */
                that.eventFun();

                var param={
                    type:4,
                    "preParagraphId":preParagraphId,
                    "lastParagraphId":lastParagraphId,
                    "user":_dmApi.user.id
                }
                
                socket.send.shareParagraphFun(param)


            })
            
        })

        // 分段
        clickFun(".subsectionFun", function () {
            // 获取当前选中的段落
            var dom=$(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive")

            // 判断是手写分段还是语音分段
            var isEndtimestamp=dom.find(".activeBg").attr("data-endtimestamp")!='0'?true:false
        
            if(!isEndtimestamp){
                that.splitParagraphsFun(that.state.contentSegments,dom,true)
                return
            }

            if(dom.find(".activeBg").prev().length==0){
                _dmTool.tip.show("前方无句子，无法进行分段!");
                return
            }
            that.SegmentedControl(dom,dom.find(".activeBg").attr("data-mark"),_dmApi.user.id,true,function(params,prevAllStr,nextAllStr,pkid,mark){
                that.editTidyingUp(params,prevAllStr,nextAllStr,pkid,mark,null,null,true)
            })

        })

        // 删除句子
        clickFun(".deleteSFun", function () {
            var mark=$(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive .activeBg").attr("data-mark")
            var paragraphId = $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").attr("data-pkid")
            _dmTool.alertBox.show({
                type: "warning",
                txt: i18next.t("确认删除当前选中的句子内容吗？"),
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "warning",
                    fun: function () {

                        var params={
                            "userId":_dmApi.user.id,
                            "paragraphId":paragraphId,
                            "updateSentences":[
                                {
                                    mark:mark,
                                    text:''
                                }
                            ],
                        }

                    
                        that.editSentence(params,function(){
                            $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive .activeBg").remove()
                            _dmTool.tip.show("已删除句子内容！");
                            var param={
                                type:3,
                                "mark":mark,
                                "paragraphId":paragraphId,
                                "isParagraph":false,
                                "user":_dmApi.user.id
                            }
                            
                            socket.send.shareParagraphFun(param)
                        })

                    }
                }],
                isClose: true
            });
        })

        // 删除段落
        clickFun(".deletePFun", function () {

            _dmTool.alertBox.show({
                type: "warning",
                txt: i18next.t("确认删除当前选中的整段内容吗？"),
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "warning",
                    fun: function () {
                        that.deleteItem()
                    }
                }],
                isClose: true
            });

          
        })
 

        // 切换议题
        clickFun(".summaryBoxTopTitle", function () {
            if(_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "meeting"){
                return
            } else {
               $(that.self + " .summaryBoxTopic").addClass("active");
            }
            
        })

        // 切换议题
        clickFun(".summaryBoxTopic .itemLi", function (_this) {
            $(that.self + " .summaryBoxTopic").removeClass("active");
        })

        $(".summaryBoxMain").unbind().scroll(function() {
            
            var dom=$(this)
            var scrollTop=dom.scrollTop()
            var height=dom.outerHeight(true)
            var allHight=dom.find(".summaryBoxMainAll").outerHeight(true)

            var innerHeight = dom.innerHeight();
            var scrollHeight = dom.prop('scrollHeight');

            if (scrollTop + innerHeight >= scrollHeight - 1) {
                $(view.self).find(".showVioce").removeClass("showVioceActive");
            } else{
                
                if (!$(view.self).find(".showVioce").hasClass("showVioceActive")) {
                    $(view.self).find(".showVioce").addClass("showVioceActive");
                }
            }
 
            if(scrollTop < 10 && that.state.scrollControl){

                if(that.state.pageNo == that.state.navigateLastPage){
                    _dmTool.tip.show("已经滚动到底了！");
                    return
                } 


                that.state.scrollControl=false
                that.state.pageNo++
                
                var paras = {
                    meetingId:_dmStore.meeting.nowmeeting.id,
                    userId:null,
                    pageNo:that.state.pageNo,
                    pageSize:12,
                };
                that.paragraphListByPagingFun(paras,function(res){
                    if(res.code==0){
                        that.dataRendering(res.data.records,true,function(height){
                            
                            /** 按钮点击事件赋予 */
                            that.eventFun();
                            dom.scrollTop(height+scrollTop)

                            setTimeout(function(){
                                that.state.scrollControl=true
                            
                            },200)
                        })

                        
                    }
                })
            }
        });

        // 选择整段
        clickFun(".summaryBoxMainItem", function (_this,index) {
            // e.stopPropagation();
            if(!_dmStore.user.isHost){
                return
            }
            var index = $('.summaryBoxMainItem[data-pkid='+$(_this).attr("data-pkid")+']').index($(_this));
            var pDiv = $(that.self).find(".summaryBoxMain");
            var pT = pDiv.scrollTop();
            var poT = pDiv.eq(0).offset().top;
            var coT = $(_this).find(".summaryBoxMainItemTxtContent").offset().top;
            $(that.self).find(".summaryBoxMainItem").removeClass("summaryBoxMainItemActive")
            $(that.self).find(".summaryBoxRightBox .deleteSFun").hide()
            $(that.self).find(".summaryBoxRightBox").show()
            $(_this).addClass("summaryBoxMainItemActive")

            var params={
                "type":1,        
                "paragraphId":$(_this).attr("data-pkid"),
                "userId":_dmApi.user.id,
                "userName":_dmApi.user.nickname,
                "index":index,
                "user":_dmApi.user.id
            }
            
            // sharedFun(params, limit)
            socket.send.shareParagraphFun(params)

        })
        // 绑定编辑焦点事件
        $(that.self + " .summaryBoxMainItemTxtContent").unbind().bind("focus", function () {
            var pDiv = $(that.self).find(".summaryBoxMain");
            var pT = pDiv.scrollTop();
            var poT = pDiv.eq(0).offset().top;
            var coT = $(this).offset().top;
            // pDiv.animate({
            //     scrollTop: parseInt(pT + coT - poT - 100)
            // }, 450);

        })
    
        // 绑定编辑事件
        $(that.self + " .summaryBoxMainItemTxtContent").on('keyup',function (event) {
            var updateSentences=[]
            $(this).find("span").each((index,item)=>{
                if($(item).html()!=$(item).attr("data-text")){
                    updateSentences.push({
                        "text":$(item).html(),
                        "id":$(item).attr("data-id")
                    })
                }
            })
            
            var params={
                "type":5,
                "paragraphId": $(this).parents(".summaryBoxMainItem").attr("data-pkid"),
                "updateSentences":updateSentences,
                "user":_dmApi.user.id
            }
            socket.send.shareParagraphFun(params)
        })
   
        
        $(that.self + " .summaryBoxMainItemTxtContent").bind("blur", function () {
            // 当前在会议纪要页面中禁止保存
            if($(that.self).parent().attr("id")=='summaryConViceo'){
                return
            }


            if($(this).hasClass('newAddition')){
                return
            }
            // var userId=$(this).parents(".summaryBoxMainItem").find(".summaryBoxMainItemUser").attr("data-userid")

            var updateSentences=[]
            $(this).find("span").each((index,item)=>{

                if($(item).hasClass("verify")){
                    return
                }
               
                // if($(item).html()!=$(item).attr("data-text")){
                    updateSentences.push({
                        "text":$(item).html(),
                        "mark":$(item).attr("data-mark"),  
                    })
                    $(item).attr("data-text",$(item).html())
                // } 
            })
            var paragraphId=$(this).parents(".summaryBoxMainItem").attr("data-pkid")
           

            var params={
                "type":6,
                "paragraphId": paragraphId,
                "user":_dmApi.user.id
            }
            
            socket.send.shareParagraphFun(params)

            if(updateSentences.length==0){
                return
            }

            var params={
                "userId":_dmApi.user.id,
                "paragraphId":paragraphId,
                "updateSentences":updateSentences,
            }
            
            that.editSentence(params,function(){
                _dmTool.tip.show("已编辑句子内容！");
            })

        })

            
        $("#summaryBox").unbind().bind("click",function(e){
            $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").removeClass("summaryBoxMainItemActive")
            $(that.self).find(".summaryBoxRightBox").hide();
        })


        // $(".summaryBoxMainItemTxtContent>span").unbind().bind("touchstart mousedown",function(){
        clickFun(".summaryBoxMainItemTxtContent>span", function (_this,index) {
             if(!_dmStore.user.isHost){
                return
            }
            var parents=$(_this).parents(".summaryBoxMainItem")
            $(that.self).find(".summaryBoxRightBox").show()

            $(that.self).find(".summaryBoxMainItem").removeClass("summaryBoxMainItemActive")
            parents.addClass("summaryBoxMainItemActive")


            var params={
                "type":1,        
                "paragraphId":parents.attr("data-pkid"),
                "userId":_dmApi.user.id,
                "userName":_dmApi.user.nickname,
                "user":_dmApi.user.id
            }
            // sharedFun(params, limit)
            socket.send.shareParagraphFun(params)


            // var _this=this
            if($(_this).attr("data-endtimestamp")!='0'){
                console.log(that.state.addParagraphIds,"view.state.addParagraphIdview.state.addParagraphId");
                
                if(that.state.addParagraphIds.indexOf(parents.attr("data-pkid")) != -1){
                    $(that.self).find(".summaryBoxRightBox .addBottonFun").hide()
                    $(that.self).find(".summaryBoxRightBox .addTopFun").hide()
                    _dmTool.tip.show("正在记录的语音无法播放音频！");
                }else{
                    $(that.self).find(".summaryBoxRightBox .addBottonFun").show()
                    $(that.self).find(".summaryBoxRightBox .addTopFun").show()


                    var audioUrl=$(_this).attr("data-path")
                    var stratTime=$(_this).attr("data-begintimestamp")
                    that.state.endTime=$(_this).attr("data-endtimestamp")

                
                    
                    $(that.self).find(".summaryBoxRightBox .deleteSFun").show()
                    $(that.self).find(".summaryBoxPlay").show()

                    const playPauseBtn = document.getElementById('playPauseBtn');

                    if($("#audio")[0].src!=audioUrl){
                        $("#audio")[0].src=audioUrl
                    }
                
                    $("#audio")[0].currentTime = stratTime/1000;
                    $(playPauseBtn).removeClass("play");
                    $(that.self + " #summaryBoxPlayMinBtn").removeClass("play");

                }

                

          

            }else{
                $(that.self).find(".summaryBoxRightBox .deleteSFun").hide()
                $(that.self).find(".summaryBoxPlay").hide()
            }

            // e.stopPropagation()
            $(that.self).find(".summaryBoxMainItemTxtContent>span").removeClass("activeBg activeBgColor")

            // 手写段落分段
            if($(_this).attr("data-endtimestamp")=='0'){
            
                $(_this).addClass("activeBg")


                if (window.getSelection) {
                    //获取Selection对象
                    var se = window.getSelection();
                    //获取起始位置，这个是字符的序号位置，而不是坐标
                    var start = se.anchorOffset;
                    //获取结束位置
                    var end = se.focusOffset;
                    //获取起始的dom元素
                    var startEl = se.anchorNode.parentElement;
                    //获取结束的dom元素
                    var endEl = se.focusNode.parentElement;
                    //获取起始dom元素的文本内容
                    var startText = startEl.innerText;
                    //获取起始dom元素的文本内容
                    var endText = endEl.innerText;
                    var txt = '';
                    txt = startText.substring(0, start);

                    var txt1 = '';
                    txt1 = startText.substring(start, startText.length);

                    var param=[]
                    param.push({
                        "voiceSentences":{
                            "mark":$(_this).attr("data-mark"),
                            "text":txt
                        },
                        "pkid":$(_this).parents('.summaryBoxMainItem').attr("data-pkid")
                    })

                    param.push({
                        "voiceSentences":{
                            "mark":$(_this).attr("data-mark"),
                            "text":txt1
                        },
                        "pkid":$(_this).parents('.summaryBoxMainItem').attr("data-pkid")
                    })
                    that.state.contentSegments=param
                }
                return
            }
            // 音频段落分段
            $(_this).addClass("activeBg activeBgColor")
        })

        // 选择整段
        // clickFun(".summaryBoxMainItemTxtContent>span", function (_this,index) {
        //     console.log($("#audio")[0].src)

        //     if($(_this).attr("data-endtimestamp")!='0'){
        //         var stratTime=$(_this).attr("data-begintimestamp")
        //         that.state.endTime=$(_this).attr("data-endtimestamp")
        //         $("#audio")[0].currentTime = stratTime/1000;
        //         audio.play()
        //     }

        //     // e.stopPropagation()
        //     $(that.self).find(".summaryBoxMainItemTxtContent>span").removeClass("activeBg activeBgColor")
        //     if($(_this).attr("data-endtimestamp")=='0'){
            
        //         $(_this).addClass("activeBg")


        //         if (window.getSelection) {
        //             //获取Selection对象
        //             var se = window.getSelection();
        //             //获取起始位置，这个是字符的序号位置，而不是坐标
        //             var start = se.anchorOffset;
        //             //获取结束位置
        //             var end = se.focusOffset;
        //             //获取起始的dom元素
        //             var startEl = se.anchorNode.parentElement;
        //             //获取结束的dom元素
        //             var endEl = se.focusNode.parentElement;
        //             //获取起始dom元素的文本内容
        //             var startText = startEl.innerText;
        //             //获取起始dom元素的文本内容
        //             var endText = endEl.innerText;
        //             var txt = '';
        //             txt = startText.substring(0, start);


        //             var txt1 = '';
        //             txt1 = startText.substring(start, startText.length);

        //             console.log(start,txt,txt1)
        //         }




        //         return
        //     }
            
        //     $(_this).addClass("activeBg activeBgColor")
        //     // console.log($(_this))
        // })

        // $(that.self + " .summaryBoxMainItemTxtContent>span").unbind().bind("click", function (e) {

        //     console.log(e)
        //     e.stopPropagation()
        //     $(that.self).find(".summaryBoxMainItemTxtContent>span").removeClass("activeBg activeBgColor")
        //     if($(this).attr("data-endtimestamp")=='0'){
            
        //         $(this).addClass("activeBg")
        //         return
        //     }
           
        //     $(this).addClass("activeBg activeBgColor")
        //     console.log($(this))
        // })

        // clickFun(".summaryBoxMainItemTxtContent>span", function (_this) {
        //     $(that.self).find(".summaryBoxMainItemTxtContent>span").removeClass("activeBg")
        //     $(_this).addClass("activeBg")
        //     console.log($(_this))
        // })

        
        $(that.self).find(".summaryBoxMainItem>div").hover(function(event) {
            event.stopPropagation();
            var dom=$(this).parents(".summaryBoxMainItem")
            
            if(dom.attr("data-pkid")==undefined || that.state.addParagraphIds.indexOf(dom.attr("data-pkid")) != -1){
                return
            }

            $(".summaryBoxMainItemBotton").hide()
            dom.find(".summaryBoxMainItemBotton").css({
                "display":"flex"
            })
        },function(event){
            event.stopPropagation();
            var dom=$(this).parents(".summaryBoxMainItem")
            dom.find(".summaryBoxMainItemBotton").hide()
        })

        // $(that.self).find(".summaryBoxMainItemBotton").mouseenter(function(event) {
        //     event.stopPropagation();
        //     // 鼠标悬停在内部div时的处理逻辑

        //     $(this).css({
        //         "display":"flex"
        //     })

        // }).mouseleave(function(event) {
        //     event.stopPropagation();
        //     // 鼠标离开内部div时的处理逻辑
        //     $(this).hide()
        // });

       

        // 显示隐藏音频条
        clickFun(".summaryBoxPlayBtn", function (_this) {
            if ($(_this).hasClass("hide")) {
                $(_this).removeClass("hide");
                $(that.self + " .summaryBoxPlayMin").hide();
                $(that.self + " .summaryBoxPlay").removeClass("hide");
            }
            else {
                $(_this).addClass("hide");
                $(that.self + " .summaryBoxPlayMin").show();
                $(that.self + " .summaryBoxPlay").addClass("hide");
            }
        })



        /** 返回 */
        clickFun(".topBarClose", function () {
            that.trigger("reback", {});
        })


        // 防止左键按住选中
        // $(".summaryBoxMainItemTxtContent").on('mousedown', function(event) {
        //     if (event.button === 0) { // 左键
        //         event.preventDefault();
        //     }
        // });

        // 防止右键复制粘贴弹框
        $(".summaryBoxMainItemTxtContent").on('contextmenu', function(event) {
            event.preventDefault();
        });

        // 防止手指触摸选择
        // $(".summaryBoxMainItemTxtContent").on('touchstart', function(event) {
        //     event.preventDefault();
        // });

        // // 防止长按选中（适用于移动设备）
        // $(".summaryBoxMainItemTxtContent").on('touchmove', function(event) {
        //     event.preventDefault();
        // });

        /**切换用户 */
        clickFun(".summaryBoxMainItemUser,.summaryBoxMainItemReg", function (_this) {
            // 去除注册声纹
            return
            if(!_dmStore.user.isHost){
                return
            }
            var paragraphId=$(_this).parents(".summaryBoxMainItem").attr("data-pkid")

            if(that.state.addParagraphIds.indexOf(paragraphId) != -1){
                _dmTool.tip.show("正在发言的段落无法进行操作！");
                return
            }

            $(that.self).find(".summaryBoxMainItem").removeClass("summaryBoxMainItemActive")
            $(_this).parents(".summaryBoxMainItem").addClass("summaryBoxMainItemActive")
            
            var bottomTips=''
            if($(_this).hasClass("summaryBoxMainItemReg")){
                   bottomTips=i18next.t("是否注册声纹")
            }
            let userId = $(_this).attr("data-userId");
            // 选择人员
            dm.showModule("XZYH", {
                // 是否为多选
                mulType: false,
                // 用户集合
                data: _dmStore.user.userList,
                // 底部提示
                bottomTips:bottomTips,
                // 已选中用户id
                userIds: [userId],
                // 回调事件
                callback: function (_id,selectStatus) {

                    if(!selectStatus){
                        selectStatus=false
                    }

                    var userObj = "";
                    for (var j = 0; j < _dmStore.user.userList.length; j++) {
                        if (_dmStore.user.userList[j].id == _id) {
                            userObj = _dmStore.user.userList[j];
                        }
                    }

                    that.editSpokesman(selectStatus,userObj,function(paragraphId){

                        $(_this).parents(".summaryBoxMainItem[data-pkid="+paragraphId+"]").find(".summaryBoxMainItemUser").next(".summaryBoxMainItemReg").attr("data-opinionstatus",'2')

                        $(_this).parents(".summaryBoxMainItem[data-pkid="+paragraphId+"]").find(".summaryBoxMainItemUser").attr("data-userId", userObj.id);

                        $(_this).parents(".summaryBoxMainItem[data-pkid="+paragraphId+"]").find(".summaryBoxMainItemUser").attr("data-name", userObj.nickname);

                        $(_this).parents(".summaryBoxMainItem[data-pkid="+paragraphId+"]").find(".summaryBoxMainItemUser").html(userObj.nickname);


                        var paras={
                            "type":10,
                            "paragraphId":paragraphId,
                            "userId":userObj.id,
                            "userName":userObj.nickname,
                            "user":_dmApi.user.id
                        }
                        socket.send.shareParagraphFun(paras)


                    })

                    
                }
            });
        })

        /** 新增一段 */
        clickFun(".summaryBoxMainItemEditAdd", function (_this, _index) {
            var userDom = $(_this).parent().parent().find(".summaryBoxMainItemUser");
            var contenType=$(that.self).parent().attr("id")!='summaryConViceo' && _dmStore.user.isHost
            var addItemStr = `            
                <div class="summaryBoxMainItem">
                    <div class="summaryBoxMainItemTop">
                        <div class="summaryBoxMainItemUser" data-userId="`+ userDom.attr("data-userId") + `" data-name="` + userDom.attr("data-name") + `"><span>` + userDom.find("span").html() + `</span></div>

                        <div class="summaryBoxMainItemCenter"></div>
                        <div class='summaryBoxMainItemBeShare'>
                            <span>!</span>
                            <div>王安石正在编辑</div>
                        </div>
                        
                    </div>
                    <div class='summaryBoxMainItemBotton'>
                        <div class='summaryBoxMainItemBAdd'></div>
                        <div class='summaryBoxMainItemBMerge'></div>
                    </div>
                    <div class="summaryBoxMainItemTxt">
                        <div class="summaryBoxMainItemTxtContent" contenteditable="`+contenType+`">
                            <span></span>
                        </div>
                    </div>
                   
                </div>
            `;
            $(addItemStr).insertAfter($(_this).parent().parent().parent())

            /** 按钮点击事件赋予 */
            that.eventFun();

            // 聚焦下一行
            setTimeout(() => {
                $(that.self).find(".summaryBoxMainItemTxtContent")[_index + 1].focus();
            }, 300)

            // 隐藏编辑用户
            $(that.self + " .summaryBoxMainItemEditUser").each(function (index, item) {
                if ($(item).html() == "") {
                    $(item).hide();
                }
                else {
                    $(item).show();
                }
            })
        })

        /** 删除一段 */
        clickFun(".summaryBoxMainItemEditDel", function (_this) {
            if ($(that.self + " .summaryBoxMainItem").length == 1) {
                _dmTool.tip.show("最后一段不可删除！");
            }
            else {
                _dmTool.alertBox.show({
                    type: "warning",
                    txt: i18next.t("确认删除整段内容吗？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "warning",
                        fun: function () {
                            $(_this).parent().parent().parent().remove();
                            _dmTool.tip.show("已删除段落内容！");
                        }
                    }],
                    isClose: true
                });
            }
        })


    },

    // 合并
    mergeItem:function(params,callback){
        var params=params
        _dmStore.meeting.nowmeeting.mergeParagraph(params).then(data=>{
            if(data.code==0){
               if(callback){
                callback()
               }
            }else{
                _dmTool.tip.show(data.msg);
            }
        })
    },

    // 加段 top是向上加段 bottom是向下加段
    addItem:function(type,dom){
        var that=this
        $(".summaryBoxMainItem.NewFaultFall").remove()
        var activeDom=null
        if(dom){
            activeDom=dom
        }else{
            if(type== 'empty'){
                 activeDom= $(that.self).find(".summaryBoxMainAll")
            } else {
               activeDom= $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive")
            }
        }

        var contenType=$(that.self).parent().attr("id")!='summaryConViceo' && _dmStore.user.isHost
        var addItemStr = `            
            <div class="summaryBoxMainItem NewFaultFall">
                <div class="summaryBoxMainItemTop">
                    <div class="summaryBoxMainItemUser" data-userId="" data-name="未知"><span>`+ i18next.t("未知") +`</span></div>
                    
                    <div class="summaryBoxMainItemCenter"></div>
                    <div class='summaryBoxMainItemBeShare'>
                        <span>!</span>
                        <div>王安石正在编辑</div>
                    </div>
                </div>
                <div class='summaryBoxMainItemBotton'>
                    <div class='summaryBoxMainItemBAdd'></div>
                    <div class='summaryBoxMainItemBMerge'></div>
                </div>
                <div class="summaryBoxMainItemTxt">
                    <div class="summaryBoxMainItemTxtContent newAddition" contenteditable="`+contenType+`" id='ttt'>
        
                    </div>
                </div>
            </div>
        `;


        if($(that.self).find(".summaryBoxMainItem").length==0){
                
            $(that.self).find(".summaryBoxMainAll").html(addItemStr)

            // return
        }else{
             if(type=="top"){
                activeDom.before(addItemStr)
                var preParagraphId=activeDom.prev().attr("data-pkid")
            }else{
                activeDom.after(addItemStr)
                var preParagraphId=activeDom.attr("data-pkid")
            }
        }

       
        $(that.self + " .newAddition").unbind().bind("blur", function () {
            var text=$(this).html();
            // 使用正则表达式移除所有的 <div> 标签
            var result = text.replace(/<\/?div>/g, '');
            if(type=="top"){
                preParagraphId=$(this).parents(".summaryBoxMainItem").prev().attr("data-pkid")
            }
            var params={
                meetingId:_dmStore.meeting.nowmeeting.id,
                userId:'',
                preParagraphId:preParagraphId,
                text:result
            }
            _dmStore.meeting.nowmeeting.addParagraph(params).then(data=>{
                if(data.code==0){
                    var NewFaultFall=$(that.self + " .NewFaultFall")
                    var begintimestamp = 0;
                    var endtimestamp = 0;
                    var res = data.data.voiceSentences[0]
                    NewFaultFall.attr("data-pkid",data.data.pkid)
                    NewFaultFall.find(".summaryBoxMainItemTxtContent").html('<span data-begintimestamp="'+begintimestamp+'" data-endtimestamp="'+endtimestamp+'" data-id="'+res.pkid+'" data-mark="'+res.mark+'" data-text="'+ res.text+'" data-path="'+res.path+'">'+res.text+'</span>')

                    $(that.self + " .newAddition").unbind()
                    NewFaultFall.find(".newAddition").removeClass("newAddition")
                    NewFaultFall.removeClass("NewFaultFall")
                    /** 按钮点击事件赋予 */
                    that.eventFun();
                    // websocket通知他人添加段落
                    var paras={
                        "type":2,    
                        "userId":'',
                        "userName":i18next.t("未知"),
                        "paragraphId":data.data.pkid,
                        "preParagraphId":preParagraphId,
                        "voiceSentences":{
                            "mark":data.data.voiceSentences[0].mark,
                            "pkid":data.data.voiceSentences[0].pkid,
                            "text":data.data.voiceSentences[0].text
                        },
                        "user":_dmApi.user.id
                    }
                    
                    socket.send.shareParagraphFun(paras)

                }else{
                    _dmTool.tip.show(data.msg);
                }
            })

        })
        // 回车添加br换行符
         $(that.self + " .newAddition").on('keydown',function (event) {
            if (event.key === 'Enter' && !event.shiftKey) { // 判断是否是 Enter 键（不包含 Shift）
                // 获取编辑器内容区域，然后插入 <br>
                var sel, range;
                if (window.getSelection) { // 非IE浏览器
                    sel = window.getSelection();
                    if (sel.getRangeAt && sel.rangeCount) {
                        range = sel.getRangeAt(0);
                        range.deleteContents();
                        var br = document.createElement("br");
                        range.insertNode(br);
                        range.setStartAfter(br);
                        range.setEndAfter(br);
                        range.collapse(false);
                        sel.removeAllRanges();
                        sel.addRange(range);
                    }
                } else if (document.selection) { // IE浏览器
                    sel = document.selection.createRange();
                    sel.text = '<br>';
                }
            }
        })

       
    },

    // 删除段落
    deleteItem:function(){
        var that=this
        var paragraphId = $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").attr("data-pkid")
        var params={
            paragraphId:paragraphId
        }
        
        _dmStore.meeting.nowmeeting.deleteParagraph(params).then(data=>{
            if(data.code==0){
                $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").remove();
                _dmTool.tip.show("已删除段落内容！");
                var param={
                    type:3,
                    "paragraphId":paragraphId,
                    "isParagraph":true,
                    "user":_dmApi.user.id
                }
                
                socket.send.shareParagraphFun(param)
            }else{
                _dmTool.tip.show(data.msg);
            }
        })
    },

    // 修改句子内容
    editSentence:function(params,callback){
        var that=this
        // 修改当前的句子
        var params=params
        params.userId=(params.userId=="undefined"?'':params.userId)
        _dmStore.meeting.nowmeeting.updateSentence(params).then(data=>{
            if(data.code==0){

                if(callback){
                    callback()
                }
               
            }else{
                _dmTool.tip.show(data.msg);
            }
        })
    },

    // 修改句子发言人并注册声纹
    editSpokesman:function(isRegister,userObj,callback){
        var that=this
        // 当前选中段落的id
        var paragraphId=$(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive").attr("data-pkid")
        // 当前选中段落的句子id集合
        var sentencesMarks = []
        var sentences=$(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive .summaryBoxMainItemTxtContent").find("span")

        sentences.each(function(index,item){
            if($(item).hasClass("verify")){
                return
            }
            sentencesMarks.push($(item).attr("data-mark"))
        })
        
        // return
        // 修改句子发言人
        var parames={}
        parames.userName=userObj.nickname;
        parames.userId=userObj.id;
        parames.sentencesMarks=sentencesMarks;
        parames.paragraphId=paragraphId;
        parames.isRegister=isRegister;
        _dmStore.meeting.nowmeeting.updateSpeakerForSentence(parames).then(data=>{
            if(data.code==0){
                if(callback){
                    callback(paragraphId)
                }
            }else{
                _dmTool.tip.show(data.msg);
            }
            
        })
    },

    // 控制分段
    SegmentedControl:function(dom,mark,userId,isDownDivide,callback) {
        var that=this
        // 获取段落的id
        var pkid=dom.attr("data-pkid")
        var prevAll=dom.find("span[data-mark="+mark+"]").prevAll()
        var nextAll=dom.find("span[data-mark="+mark+"]").nextAll()
        
        var prevAllVoiceSentences=[]
        var nextAllVoiceSentences=[]

        nextAllVoiceSentences.push({
            mark:mark
        })
        var params=[]
        var prevAllStr=''
        var nextAllStr=''
        nextAllStr=dom.find("span[data-mark="+mark+"]").prop('outerHTML')
        prevAll.each((index,item) => {
            if($(item).hasClass("verify")){
                return
            }
            prevAllVoiceSentences.unshift({
                mark:$(item).attr("data-mark")
            })
            prevAllStr=$(item).prop('outerHTML')+prevAllStr
        });

        nextAll.each((index,item) => {
            if($(item).hasClass("verify")){
                return
            }
            nextAllVoiceSentences.push({
                mark:$(item).attr("data-mark")
            })
            nextAllStr=nextAllStr+$(item).prop('outerHTML')
        });

        if (isDownDivide) {
            params.push(
                {
                    userId:_dmApi.user.id,
                    voiceSentences:prevAllVoiceSentences,
                    pkid:pkid
                },
                {
                    userId:userId,
                    voiceSentences:nextAllVoiceSentences,
                    pkid:pkid
                }
            )
        } else{
            params.push(
                {
                    userId:userId,
                    voiceSentences:nextAllVoiceSentences,
                    pkid:pkid
                },
                {
                    userId:_dmApi.user.id,
                    voiceSentences:prevAllVoiceSentences,
                    pkid:pkid
                }
            )
        }


        if(callback){
            callback(params,prevAllStr,nextAllStr,pkid,mark)
        }
    },

    // 分段
    splitParagraphsFun:function(params,dom,isDownDivide){
        var that=this
        _dmStore.meeting.nowmeeting.splitParagraphs(params).then(res=>{
            if(res.code==0){
                var data=res.data
                var str=''
                data.map((item,index)=>{
                    var voiceSentences=item.voiceSentences[0]
                    str+='<span class='+(index==1?'activeBg':'')+' data-begintimestamp=0 data-endtimestamp=0 data-id='+voiceSentences.pkid+' data-mark='+voiceSentences.mark+' data-text='+voiceSentences.text+'  data-path='+voiceSentences.path+'>'+voiceSentences.text+'</span>'
                })
                dom.find(".activeBg").replaceWith(str);

                var index = $('.summaryBoxMainItem[data-pkid='+dom.attr("data-pkid")+']').index(index);

                var param={
                    "type":8,
                    "paragraphId":dom.attr("data-pkid"),
                    "oldMark":params[0].voiceSentences.mark,
                    "id":data[0].voiceSentences[0].pkid,
                    "mark":data[0].voiceSentences[0].mark,
                    "text":data[0].voiceSentences[0].text,
                    "id1":data[1].voiceSentences[0].pkid,
                    "text1":data[1].voiceSentences[0].text,
                    "mark1":data[1].voiceSentences[0].mark,
                    "user":_dmApi.user.id
                }
                
                socket.send.shareParagraphFun(param)

                // dom.find(".activeBg")
                that.SegmentedControl(dom,dom.find(".activeBg").attr("data-mark"),_dmApi.user.id,isDownDivide,function(params,prevAllStr,nextAllStr,pkid,mark){
                    that.editTidyingUp(params,prevAllStr,nextAllStr,pkid,mark,null,null,isDownDivide)
                })
                
            }else{
                _dmTool.tip.show(res.msg);
            }
        })
    },

    // 整理段落
    editTidyingUp:function(params,prevAllStr,nextAllStr,paragraphId,mark,userId,name,isDownDivide){
        var that=this
         // 整理段落
        var params=params  

        for (let index = 0; index < params.length; index++) {
            let item = params[index];
            let mapData = new Map();
            item.voiceSentences.forEach(list => {
                if (!mapData.has(list.mark)) {
                    mapData.set(list.mark, list);
                }
            });
            item.voiceSentences = Array.from(mapData.values());
            if (!item.voiceSentences || item.voiceSentences.length <= 0) {
                return
            }
            
        }
        
        var dom= $(that.self).find(".summaryBoxMainItem.summaryBoxMainItemActive")
        _dmStore.meeting.nowmeeting.updateSentenceForParagraph(params).then(data=>{
            if(data.code==0){
                var newParagraphId=data.data[0].pkid
                var newParagraphId1=data.data[1].pkid


                dom.removeClass('summaryBoxMainItemActive')
                dom.find(".summaryBoxMainItemTxtContent").html(prevAllStr)
                if (isDownDivide) {
                    dom.after(dom.prop('outerHTML'))
                    dom.next().find(".summaryBoxMainItemTxtContent").html(nextAllStr)
                    dom.next().attr("data-mark",newParagraphId)
                    dom.next().attr("data-pkid",newParagraphId)
                } else{
                    dom.before(dom.prop('outerHTML'))
                    dom.prev().find(".summaryBoxMainItemTxtContent").html(nextAllStr)
                    dom.prev().attr("data-mark",newParagraphId)
                    dom.prev().attr("data-pkid",newParagraphId)
                }
                dom.attr("data-pkid",newParagraphId1);
                dom.attr("data-mark",newParagraphId1);
                /** 按钮点击事件赋予 */
                that.eventFun();
                if(userId && name){
                    if (isDownDivide) {
                        dom.next().find(".summaryBoxMainItemUser").attr("data-name",name).attr("data-userid",userId).html(name)
                    } else{
                        dom.prev().find(".summaryBoxMainItemUser").attr("data-name",name).attr("data-userid",userId).html(name)
                    }
                }
                var index = $('.summaryBoxMainItem[data-pkid='+newParagraphId1+']').index();
                var paras={
                    "type":7,
                    "paragraphId":paragraphId,
                    "mark":mark,
                    "newParagraphId1":newParagraphId1,
                    "newParagraphId":newParagraphId,
                    "index":index,
                    "user":_dmApi.user.id,
                    "userId": userId,
                    "name": name,
                    "isDownDivide": isDownDivide,
                    
                }
                socket.send.shareParagraphFun(paras)

            }else{
                // _dmTool.tip.show(data.msg);
            }
        })
    },

    // 获取所有的段落数据
    paragraphListByPagingFun:function(paras,callback){
        _dmStore.meeting.nowmeeting.paragraphListByPaging(paras).then(res=>{
            if(res.code==0){
                this.state.navigateLastPage= Math.ceil(res.data.total / 12); 
                this.state.hasNextPage = res.data.hasNextPage 
                if(callback){
                    callback(res)
                }
            }else{
                // _dmTool.tip.show(res.msg);
            }
            
        })
    },

    // 判断当前语音是那个人员的是分段还是继续下去
    judgmentVoice:function(data){
        if (data.finished) {
            console.log(data,"datadatadata");
        }

        if (!data.asrKey || !data.asrKey.voiceParagraph) {
            return
        }
        
        var that=this
        var name=''
        var userId=''
        var mark=data.asrKey.voiceParagraph.pkid;

        if(data.userName){
            name = data.userName.split("_")[0];
            userId = data.userName.split("_")[1];
        } else{
            name = data.asrKey.userName;
            userId = data.asrKey.userId;
        }

        var dom=$(this.self).find(".summaryBoxMainItem[data-mark="+mark +"] span[data-mark="+data.mark+"]").last()
        var parentDom=$(this.self).find(".summaryBoxMainItem[data-mark="+mark +"]").last()
        if(dom.prev().length>0){
            // .prevAll('span[data-name]').first()
            var prevDom=null
            var prevAll=dom.prevAll().get().reverse();  // 转为数组并反转
           
            // prevAll.each((index,item)=>{
            //     if($(item).attr("data-userid")){
            //         prevDom=$(item)
            //         return false
            //     }
            // })

            
            prevAll.some(item => { // 遍历
                if($(item).attr("data-userid")){
                    prevDom=$(item)
                    return true
                }
            });

            if(prevDom){
                var prevUserid=prevDom.attr('data-userid')
                var prevName=prevDom.attr("data-name")
            }else{
                var prevUserid=''
                var prevName=''
            }
  
            if(prevUserid && prevName){
                
                if(prevUserid==userId && name==prevName){
                    dom.attr("data-userid",userId)
                    dom.attr("data-name",name)
                }else if(userId && name && !prevUserid && !prevName){
                    dom.attr("data-userid",userId)
                    dom.attr("data-name",name)
                }else if(!userId && !name && prevUserid && prevName){
                    dom.attr("data-userid",prevUserid)
                    dom.attr("data-name",prevName)
                } else if(userId && name && prevUserid && prevName && userId!=prevUserid && name!=prevName){
                    
                    if (data.asrKey.userId == _dmApi.user.id) {
                        var domCom=$(this.self).find(".summaryBoxMainItem[data-mark="+ mark +"]").last()
    
                        $(that.self).find(".summaryBoxMainItem").removeClass("summaryBoxMainItemActive")
                        domCom.addClass('summaryBoxMainItemActive')
    
                        that.SegmentedControl(domCom,data.mark,userId,false,function(params,prevAllStr,nextAllStr,pkid,mark){
                            that.editTidyingUp(params,prevAllStr,nextAllStr,pkid,mark,userId,name)
                        })
                    }
                    // 不同换行
                    // var str=''
                    //     str+=`  <div class="summaryBoxMainItem" data-pkid="`+this.state.addParagraphId+`" data-mark="`+mark+`">
                    //     <div class="summaryBoxMainItemTop">
                    //         <div class="summaryBoxMainItemUser" data-userid=`+userId+` data-name=`+name+`><span>`+name+`</span></div>
                    //         <div class='summaryBoxMainItemReg' data-opinionStatus="0">注册</div>
                    //         <div class="summaryBoxMainItemCenter"></div>
                    //         <div class='summaryBoxMainItemBeShare'>
                    //             <span>!</span>
                    //             <div>王安石正在编辑</div>
                    //         </div>
                        
                    //     </div>
                    //     <div class='summaryBoxMainItemBotton'>
                    //         <div class='summaryBoxMainItemBAdd'></div>
                    //         <div class='summaryBoxMainItemBMerge'></div>
                    //     </div>
                    //     <div class="summaryBoxMainItemTxt">
                    //         <div class="summaryBoxMainItemTxtContent" contenteditable="true" id='ttt'>
                    //             `+dom.prop("outerHTML")+`
                    //         </div>
                    //     </div>
                    
                    // </div>`
                    // parentDom.find(".verify").remove()
                    // dom.remove()
                    
                    // $(this.self + " .summaryBoxMain>div").append(str);



                }
            }else{

                dom.attr("data-userid",userId)
                dom.attr("data-name",name)
                dom.prevAll().attr("data-userid",userId)
                dom.prevAll().attr("data-name",name)

                parentDom.find(".summaryBoxMainItemUser").attr("data-userid",userId)
                parentDom.find(".summaryBoxMainItemUser").attr("data-name",(name?name:i18next.t("未知")))
                parentDom.find(".summaryBoxMainItemUser").html((name?name:i18next.t("未知")))
            }
        }else{
            dom.attr("data-userid",userId)
            dom.attr("data-name",name)

            parentDom.find(".summaryBoxMainItemUser").attr("data-userid",userId)
            parentDom.find(".summaryBoxMainItemUser").attr("data-name",(name?name:i18next.t("未知")))
            parentDom.find(".summaryBoxMainItemUser").html((name?name:i18next.t("未知")))
        }
        
    },

    // 删除模块
    delectVoice:function(data){
        var that=this
        if(data.isDelete){
            $(that.self + " .summaryBoxMainItem[data-pkid="+data.paragraphId+"]").remove()
        }
    },

    // 添加新的模块
    addVoice:function(data){
        var that=this
        var str=''
        if (!data.asrKey) {
            return
        }
        let userName = "";
        let userId = "";
        var mark = "";
        if (data.userName) {
            userName = data.userName.split("_")[0];
            userId = data.userName.split("_")[1];
        } else{
            userName = data.asrKey.userName? data.asrKey.userName : i18next.t("未知");
            userId = data.asrKey.userId? data.asrKey.userId : i18next.t("未知");
        }
        mark = data.asrKey.voiceParagraph.pkid;

        
        // 在可移动字幕中显示内容
        if (data.finished == true) {
            $("#subtitles").html("");
            $("#subtitles1").append(data.text);
        } else {
            $("#subtitles").html(data.text);
        }

        let voicePath =  _dmApi.node.voiceRrequestUrl + data.asrKey.voiceParagraph.voicePath;
        
        if(that.state.markList.has(mark)){
            if(data.finished){
                $(this.self + " .summaryBoxMainItem[data-mark="+ mark +"]").find(".verify").before('<span  data-begintimestamp="'+data.beginTime
                    +'" data-endtimestamp="'+data.endTime+'" data-mark="'+data.mark+'" data-path="'+ voicePath +'" data-text="'+data.text+' "data-userid"='+ userId +' "data-name"='+ userName +' ">'+data.text+'</span>')
                    $(this.self + " .summaryBoxMainItem[data-mark="+ mark +"]").find(".verify").html('')

                this.eventFun()

            }else{

                if($(this.self + " .summaryBoxMainItem[data-mark="+ mark +"]").find(".verify").length==0){
                    $(this.self + " .summaryBoxMainItem[data-mark="+ mark +"]").find(".summaryBoxMainItemTxtContent").append("<span class='verify' data-mark='"+data.mark+"'></span>")
                }
                $(this.self + " .summaryBoxMainItem[data-mark="+ mark +"]").find(".verify").html(data.text)
            }
        }else{

            that.state.markList.add(mark);

            var contenType=$(that.self).parent().attr("id")!='summaryConViceo' && _dmStore.user.isHost
            str+=`  <div class="summaryBoxMainItem" data-pkid="`+mark+`" data-mark="`+mark +`">
                    <div class="summaryBoxMainItemTop">
                        <div class="summaryBoxMainItemUser" data-name="`+ userName +`"><span>`+ userName +`</span></div>
                   
                        <div class="summaryBoxMainItemCenter"></div>
                        <div class='summaryBoxMainItemBeShare'>
                            <span>!</span>
                            <div>王安石正在编辑</div>
                        </div>
                    
                    </div>
                    <div class='summaryBoxMainItemBotton'>
                        <div class='summaryBoxMainItemBAdd'></div>
                        <div class='summaryBoxMainItemBMerge'></div>
                    </div>
                    <div class="summaryBoxMainItemTxt">
                        <div class="summaryBoxMainItemTxtContent" contenteditable="`+contenType+`" id='ttt'>
                            <span class='verify'>"`+data.text+`"</span>
                        </div>
                    </div>
                  
                </div>`

                // prepend
                $(this.self + " .summaryBoxMain>div").append(str);


        }
    },
};
/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     * @param {String} _self 最外层会议纪要和会议记录两个页面都要显示
     */
    show(_dom, _data, _self) {

        _dmTool.x1.x1IsHideFun();

        // view.self=_self

        var paras = {
            meetingId:_dmStore.meeting.nowmeeting.id,
            userId:null,
            pageNo:1,
            pageSize:12,
        };

        // 数据还原
        var state={
            meeting: {},
            summaryHistory:[],
            pageSize:12,
            pageNo:1,
            scrollControl:true,
            navigateLastPage:0,
            hasNextPage:true,
            contentSegments:[],
        }

        // 部分数据清空 协同数据保留
        view.state= {...view.state, ...state};

        // 获取
        view.paragraphListByPagingFun(paras,function(res){
           
            _dmStore.meeting.nowmeeting.isHadVoicePickup({ meetingId: _dmStore.meeting.nowmeeting.id }).then(_node=>{
                // 没有拾音设备，pad端人员都可以进行开启语音识别
                view.state.isHadVoicePickup = true;
                // 有拾音设备,不展示开始，结束语言识别开关
                if(_node.code==0 && _node.data){
                    view.state.isHadVoicePickup = false;
                }
                view.init(_dom);
                if(_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "meeting"){
                    $('.summaryBoxTopTitleText').removeClass('show-decoration');

                } else {
                    $('.summaryBoxTopTitleText').addClass('show-decoration');
                }
                if(res.code==0){
                    // 询问当前会议是否打开语音
                    var param={}
                    param.mac = _dmApi.node.mac;
                    param.meetingId = _dmStore.meeting.nowmeeting.id;
                    dm.isOpenVoice = false;
                    _dmStore.meeting.nowmeeting.mikeStatus(param).then(data=>{
                        if(data.code==0){
                            if(data.data.mac){
                                $(view.self).find(".startVioce").hide();
                                $(view.self).find(".endVioce").css({
                                    "display":"flex"
                                });
                            }else{
                                dm.isOpenVoice = false;
                                $(view.self).find(".startVioce").show();
                                $(view.self).find(".endVioce").hide();
                            }
    
                        }else{
                            $(view.self).find(".summaryBoxMainBtn").hide();
                
                            // _dmTool.tip.show(data.msg);
                        }

                        let summaryHistory = res && res.data? res.data.records: [];
    
                        view.dataFun({
                            meeting: _dmStore.meeting.nowmeeting,
                            summaryHistory: summaryHistory,
                            voicePlay:data.data?data.data:false
                        });

                        if (_data && _data.callback) {
                            _data.callback()
                        }
                    })
                }else{
                    $(view.self).find(".summaryBoxMainBtn").hide();
                    view.dataFun({
                        meeting: {},
                        summaryHistory:[],
                        voicePlay:false
                    });
                }
    
    
                if (_dmApi.config.tenantSystem && _dmApi.config.tenantSystem.ENABLE_SPEECH_RECOGNITION != 1) {
                    $(view.self).find(".summaryBoxMainBtn").hide();
                }
            })

          

            
            /** 返回 */
            view.on("reback", function (args) {
                dm.backPageFun();
            })
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    // 点击语音识别按钮 通知给pad客户端ws地址之后，客户端调web方法，通知后端开启语音识别   连接成功 1   失败0
    openVoiceCallback(_status){
        if(_status == 1){
            var topicId=null
            _dmStore.meeting.nowmeeting.topics.map((item,index)=>{
                if(item.status==dm.sysEnum.topicStatus.progress){
                    topicId=item.id
                }
            })
            topicId=topicId?topicId: _dmStore.meeting.nowmeeting.topics[0].id
    
            var parasm={
                mac: _dmApi.node.mac,
                isOpen:true,
                meetingId:_dmStore.meeting.nowmeeting.id,
                topicId:topicId,
                userName: _dmApi.user.nickname,
                isVoicePickup:true,
                userId: _dmApi.user.id,
                roomNo: _dmStore.meeting.nowmeeting.roomNos[0],
            }
            
            _dmStore.meeting.nowmeeting.mikeContrl(parasm).then(res=>{
                if(res.code==0){
                    _dmTool.loadTip.hide();
                    _dmTool.tip.show("开始录制语音！");
                    dm.isOpenVoice = true;
                    $(view.self + " .startVioce").hide()
                    $(view.self + " .endVioce").css({
                        "display":"flex"
                    });
    
                    view.state.openUser=true
                    var params={
                        "type":9,        
                        "isOpen":true,
                        "user":_dmApi.user.id,
                        "name": _dmApi.user.name,
                    }
                    // socket.send.shareParagraphFun(params)
                }else{
                    _dmTool.loadTip.hide();
                    _dmTool.tip.show(res.msg);
                }
        
            })
        } else{
            _dmTool.tip.show("录制失败请重试！");
        }
    },

    // pad端重连语音识别
    setReconnectVoice(){
        var param={}
        param.mac = _dmApi.node.mac;
        param.meetingId = _dmStore.meeting.nowmeeting.id;
        _dmStore.meeting.nowmeeting.mikeStatus(param).then(data=>{
            if(data.code==0){
                if(data.data.mac){
                    // 数据库还在开启状态，但是客户端语音识别关闭
                    if(!dm.isOpenVoice){
                        // 通知pad客户端进行开始语音识别
                        dm.isOpenVoice = true;
                        _dmClient.set.startSpeechRecognition(_dmApi.node.voiceWs);
                        _dmTool.loadTip.show(i18next.t("加载中！"))
                    }
                }

            }
        })
    },
};

/** 模块通信 */
const socket = {
    listen: function () {
        _dmWebsocket.on("asrVoiceprint", function (_wsData) {
            view.judgmentVoice(_wsData.data);
        });
        _dmWebsocket.on("asrClientConnect", function (_wsData) {
        });
        _dmWebsocket.on("asrClientSend", function (_wsData) {

        });
        _dmWebsocket.on("asrResponse", function (_wsData) {
            console.log(_wsData.data,"_wsData.data_wsData.data_wsData.data");
            
            // 语音开启成功
            if( _wsData.data.code == 210){
                view.state.addParagraphIds.push(_wsData.data.paragraphId);
            }else{
                let paragraphIdIndex = view.state.addParagraphIds.indexOf(_wsData.data.paragraphId);
                if (paragraphIdIndex != -1) {
                    view.state.addParagraphIds.splice(paragraphIdIndex, 1)
                }
            }
            
            _dmTool.tip.show((_wsData.data.userName ? _wsData.data.userName: "") + i18next.t(_wsData.data.content));
     
        });
        _dmWebsocket.on("asrResult", function (_wsData) {
            view.addVoice(_wsData.data);
        });
        _dmWebsocket.on("asrHotWordEnable", function (_wsData) {
        });
        _dmWebsocket.on("asrComplete", function (_wsData) {
        });

        /** 被他人控制操作 */
        _dmWebsocket.on("shareParagraph", function (_wsData) {

            if (_dmApi.user.id == _wsData.data.user) {
                return
            }
            view.state.beShareParagraph=_wsData.data


            switch (_wsData.data.type){
                // 控制他人
                case view.state.beShareParagraphType.controlParagraph:
                    view.selectParagraphFun(_wsData.data)
                break;
                // 添加段落
                case view.state.beShareParagraphType.addParagraph:
                    view.addParagraphFun(_wsData.data)
                break;
                // 删除段落
                case view.state.beShareParagraphType.deleteParagraph:
                    view.deleteParagraphFun(_wsData.data)
                break;
                // 合并段落
                case view.state.beShareParagraphType.mergeParagraph:
                    view.mergeParagraphFun(_wsData.data)
                break;
                // 编辑段落
                case view.state.beShareParagraphType.editingParagraph:
                    view.editingParagraphFun(_wsData.data)
                break;
                // 关闭控制
                case view.state.beShareParagraphType.cancelParagraph:
                    view.cancelParagraphFun(_wsData.data)
                break;
                // 语音分段
                case view.state.beShareParagraphType.subsectionParagraph:
                    view.subsectionParagraphFun(_wsData.data)
                break;
                // 手写分段
                case view.state.beShareParagraphType.byHandParagraph:
                    view.byHandParagraphFun(_wsData.data)
                break;
                // 打开关闭语音
                case view.state.beShareParagraphType.openParagraph:
                    view.openParagraphFun(_wsData.data)
                break;
                // 选择人员
                case view.state.beShareParagraphType.changesUser:
                    view.changesUserFun(_wsData.data)
                break;
                
            }
        })
     },
    send: {
        /** 控制他人操作 */
        shareParagraphFun: function (params, limit) {
            // 当前在会议纪要页面中禁止控制
            if($(view.self).parent().attr("id")=='summaryConViceo' && params.type!=view.state.beShareParagraphType.subsectionParagraph){
                return
            }

            var userId = limit ? limit.userId : null;
            var nodeId = limit ? limit.nodeId : null;
            if (userId) {
                // 向指定用户发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareParagraph", params, null, _dmStore.meeting.nowmeeting.id, null, [userId], [2, 3, 4], "Allow");
            }
            else if (nodeId) {
                // 向指定终端发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareParagraph", params, null, _dmStore.meeting.nowmeeting.id, [nodeId], null, [2, 3, 4], "Allow");
            }
            else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareParagraph", params, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
            }
        },
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;