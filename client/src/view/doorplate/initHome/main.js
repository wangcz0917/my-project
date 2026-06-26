/** 加载中页面 */
let _dmTool, _dmStore,_dmApi,_dmClient,_dmWebsocket;
/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "门牌首页",
        /** 模块标识 */
        nickTitle: "MPSY",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.initHome
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#appointDoorplateNewBox",
    /** 数据 */
    state: {
        // 人员信息
        user:{},
        // 当前进行中的会议
        nowmeeting:{},
        informationObj:{
            meetingScrollTime: null,  // 信息方案左右滚动定时器
            showTextTime:null,        // 定时更新文案内容延时器
            duration: 180000,         // 每个文案显示的时间，单位为毫秒
            exitNumTimer:null,        // 信息方案全屏退出延时器
            infoScrollTime:null,      // 信息方案全屏滚动定时器
            screenExitNum:30,         // 全屏信息文案倒计时，单位为秒
        },
        // 信息文案数据
        copywritingData:[],
    },
    /** 初始化 */
    init: function (_self) {
        /** DOM结构 */
        if (!$(this.self).length) {
            _self.html(`
                <div id="appointDoorplateNewBox">
                    <div class="header">
                        <div id="roomName">
                            <div class="roomNameBtn">
                                <span>A301智能会议室</span>
                                <div class="roomIcon"></div>
                            </div>
                        </div>
                        <div class="meetingStatusNew">
                            <div class="maxLeft">
                                <div class="meetingStatusIcon"></div>
                            </div>
                            <span>会议进行中</span>
                            <div class="maxRigth">
                                <div class="meetingStatusIcon"></div>
                            </div>
                        </div>
                        <div class="portraitPrompts">
                            <div class="portraitPromptsImg"></div>
                            <div class="portraitPromptsText">提示：你的位置在描述描述描述描述描述描述描述描述描述</div>
                        </div>
                        <div class="headerRigth">
                            <div class="ueserBox">
                                <div class="userIcon"></div>
                                <div class="userNameNew">未登录</div>
                            </div>
                            <div class="exitBox">
                                <div class="exitIcon"></div>
                                <div class="exitText">退出登录</div>
                            </div>
                            <div class="headerTime">16:20:11</div>
                            <div class="dateWeekBox">
                                <div class="weekText">星期三</div>
                                <div class="date">2023.07.12</div>
                            </div>
                        </div>
                    </div>
                    <div class="content"></div>
                    <div id="newPromptDiv"></div>
                    <div class="informationBg">
                        <div class="rightExit">
                            <div class="exitNumBox"><span class="exitNum">30S</span><span>后自动退出</span></div>
                            <div class="rightExitBtn"></div>
                        </div>
                            <div class="informationTextBox">
                                <div class="informationText">
                                    <div class="informationStr">
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="empowerPage"></div>
                <div class="swiperScreen"></div>
                
                `
            );
        }

    },
    /** 数据更新 */
    dataFun: function (data) {
        this.state.user = data.user;
        // 当前进行中的会议
        this.state.nowmeeting = data.nowmeeting;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        let nowmeeting = this.state.nowmeeting;
        if (nowmeeting.id) {
            $(this.self).find(".meetingStatusNew span").text("会议进行中");
            $(this.self).find(".header").removeClass("idleHeader");
        } else{
            $(this.self).find(".meetingStatusNew span").text("空闲中");
            $(this.self).find(".header").addClass("idleHeader");
        }
        // 用户登录名称
        view.longinUi();

        dm.showModule("HYXX");
        this.eventFun();
    },

    // 信息文案
    setCopywriting:function (data){
        var that = this;
        that.state.copywritingData = data;
        var container = $(that.self).find('.meetingStatusNew'); // 文案容器
        var width = container.width(); // 容器宽度
        // 信息播放的下标
        var currentIndex = 0;
        // 清除信息方案左右滚动定时器
        if (that.state.informationObj.meetingScrollTime) {
            clearInterval(that.state.informationObj.meetingScrollTime);
        }
        // 清除定时更新文案内容延时器
        if (that.state.informationObj.showTextTime) {
            clearTimeout(that.state.informationObj.showTextTime);
        }

        $(that.self).find(".meetingStatusNew").html("");
        if (data.length == 0) {
            $(that.self).find(".meetingStatusNew").css({"justify-content":"center"});
            $(that.self).find("#roomName,.headerRigth").css({"min-width": "20rem"});
            var str = "";
            str += '<div class="maxLeft">'
            str += '<div class="meetingStatusIcon"></div>'
            str += '</div>'
            str += '<span>会议进行中</span>'
            str += '<div class="maxRigth">'
            str += '<div class="meetingStatusIcon"></div>'
            str += '</div>'
            $(that.self).find(".meetingStatusNew").append(str);
            if (that.state.nowmeeting.id) {
                $(".meetingStatusNew span").text("会议进行中");
            } else{
                $(".meetingStatusNew span").text("空闲中");
            }
            return
        }

        $(that.self).find("#roomName,.headerRigth").css({"min-width": "auto"});
    
        function showText() {
            var text = data[currentIndex];
            var text = text.replace(/<[^>]*>/g, '');
            container.empty().append('<span class="text">' + text + '</span>');
        
            var currentText = container.find('.text');
            $(that.self).find(".meetingStatusNew").css({"justify-content":"center"});
            // 检查文案是否需要滚动播放
            if (currentText.width() > width) {
                container.find('.text').addClass("textActive");
                $(that.self).find(".meetingStatusNew").css({"justify-content":"left"});
                $(that.self).find("#roomName, .headerRigth").css({"max-width":"25.5rem","width":"auto"});
        
        
                var allWidth=$(that.self).find(".meetingStatusNew").width()
                var scrollWidth=$(that.self).find(".textActive").width()
        
                if(that.state.informationObj.meetingScrollTime!=null){
                    clearInterval(that.state.informationObj.meetingScrollTime);
                }
        
                if(allWidth<scrollWidth){
                    var scrollLeft=0;
                    that.state.informationObj.meetingScrollTime=setInterval(function(){
                        scrollLeft--;
                        if(Math.abs(scrollLeft) >= scrollWidth){
                            scrollLeft = $(that.self).find(".meetingStatusNew").width();
                            $(that.self).find(".meetingStatusNew").append($(".textActive"))
                        }
                        $(that.self).find(".textActive").css('transform', 'translateX(' + scrollLeft + 'px)');
                    },20)
        
                }
            }
        
            currentIndex = (currentIndex + 1) % data.length; // 更新索引，循环展示文案
        
            that.state.informationObj.showTextTime = setTimeout(showText, that.state.informationObj.duration); // 定时更新文案内容
        }
        showText();
    },
    // 全屏展示的信息文案
    setScreenCopywriting(_this){
        
        var that = this;
        // 没有文案点击无效
        if (that.state.copywritingData.length == 0) {
            return
        }

        // 隐藏HYXX模块,会有视频声音问题
        dm.getModule("HYXX").then((moduleObj) => {
            if (!moduleObj) return;
            moduleObj.hide();
        });

        if (that.state.informationObj.exitNumTimer) {
            clearInterval(that.state.informationObj.exitNumTimer);
        }

        // 文案
        $(that.self).find(".informationStr").text($(_this).text());

        $(that.self).find(".informationBg").css({ "display":"flex" });

        
        var allHeight=$(that.self).find(".informationTextBox>div").height()
        var scrollHeight=$(that.self).find(".informationStr").height()


        if(that.state.informationObj.infoScrollTime!=null){
            clearInterval(that.state.informationObj.infoScrollTime)
        }
        // 是否需要滚动
        if(allHeight<scrollHeight){
            
            var scrollTop=0
            var htmlStr = $(that.self).find(".informationStr").html();
            $(that.self).find(".informationText").append("<div class='informationStr'>"+ htmlStr +"</div>");
            $(that.self).find(".informationStr").css('margin-bottom', '6rem');

            var fontSize = parseFloat($("body").css("font-size"));
            // 根据分辨率的不同来增加不同边距的高度
            var marTop =  6 * fontSize;

            that.state.informationObj.infoScrollTime=setInterval(function(){
                scrollTop++
                if(scrollTop>=scrollHeight + marTop){
                    scrollTop=0
                    $(that.self).find(".informationText").append($($(".informationStr")[0]))
                }
                $(that.self).find(".informationStr").css('transform', 'translateY(-' + scrollTop + 'px)');
            },20)

        }
    
        // 30秒后自动退出
        that.state.informationObj.screenExitNum = 30;
        that.state.informationObj.exitNumTimer = setInterval(function(){
        that.state.informationObj.screenExitNum--
        $(that.self).find(".exitNum").text(that.state.informationObj.screenExitNum + "S")
        if (that.state.informationObj.screenExitNum == 0) {
            $(that.self).find(".informationBg").hide();
            that.state.informationObj.screenExitNum = 30;
            $(that.self).find(".exitNum").text("30S");
            // 刷新页面
            logic.show(that.self);
        }
        },1000)


    },

    // 关闭信息文案
    closeScreenCopywriting(){
        var that = this;
        if (that.state.informationObj.exitNumTimer) {
            clearInterval(that.state.informationObj.exitNumTimer);
        }
        $(that.self).find(".informationBg").hide();
        that.state.informationObj.screenExitNum = 30;
        $(that.self).find(".exitNum").text("30S");
        // 刷新页面
        logic.show(that.self);
    },

    // 用户登录
    longinUi:function(isLogin){
        $(this.self).find(".ueserBox").find(".userNameNew").html((this.state.user.nickname?this.state.user.nickname:"未登录"));
        if (this.state.user.nickname && isLogin) {
            _dmTool.tip.show(this.state.user.nickname+"您已成功登录");
        }
    },
    // 时间点
    timeFun: function(time){
        $(this.self).find(".headerTime").html(time[4] + ":" + time[5] + ":" + time[6]);
        $(this.self).find(".dateWeekBox .weekText").html(time[3]);
        $(this.self).find(".dateWeekBox .date").html(time[0] + "." + time[1] + "." + time[2]);
    },
    // 点击左上角跳转页面
    setGoPage(args){
        let text = $(args._this).find("span").html();
        if (text == "人员签到" || text == "会议预约" || text == "会议室详情" || text == "人员登录" || text == "切换背景" || text == "个人中心" || text == "切换主题") {
            // 关闭人脸识别
            if (_dmTool.equipmentType.sysType == 'az') {
                _dmClient.set.closeFace();
            }
            
            $(this.self).find("#roomName").removeClass("reservationText");

            dm.showModule("HYXX");
        } else{
            // 跳转会议室详情
            logic.setLeftTopText("会议室详情");
            dm.showModule("HYSXQ");

        }
    },

    // 设置左上角显示文字
    setLeftTopText:function(text,isDelCalss){
        if (isDelCalss) {
            $(this.self).find("#roomName").removeClass("reservationText");
        } else{
            $(this.self).find("#roomName").addClass("reservationText");
        }
        $(this.self).find("#roomName span").text(text);
    },
    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    // 关闭客户端视频
                    if(dm.isInClient && _dmTool.equipmentType.sysType == 'az'){
                        _dmClient.set.StopPlayVideo() 
                    }
                    callback(this, index);
                }))
            })
        }
        /** 点击查看会议室详情 */
        clickFun("#roomName", function (_this) {
            that.trigger("clickEoomName", { _this })
        })

        /** 点击登录 */
        clickFun(".ueserBox", function (_this) {
            that.trigger("clickUeserBox", { _this })
        })

        /** 点击切换主题 */
        clickFun(".dateWeekBox", function (_this) {
            // 关闭人脸识别
            if (_dmTool.equipmentType.sysType == 'az') {
                _dmClient.set.closeFace();
            }
            that.trigger("clickDateWeekBox", { _this })
        })

        /** 点击信息文案文字 */
        clickFun(".meetingStatusNew", function (_this) {
            // 关闭人脸识别
            if (_dmTool.equipmentType.sysType == 'az') {
                _dmClient.set.closeFace();
            }
            that.setScreenCopywriting(_this);
        })

        /** 关闭信息文案 */
        clickFun(".rightExitBtn", function (_this) {
            that.closeScreenCopywriting();
        })
        
    }
};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     */
    show(_dom, _data) {
        view.init(_dom);

        view.dataFun({
            user: _dmApi.user,
            nowmeeting: _dmStore.meeting.nowmeeting,
        })

        // 关闭人脸识别
        if (_dmTool.equipmentType.sysType == 'az') {
            _dmClient.set.closeFace();
        }

        /** 点击会议室详情 */
        view.on("clickEoomName", function (args) {
            view.setGoPage(args);
        })

        /** 点击登录 */
        view.on("clickUeserBox", function (args) {
            // 已登录过人员跳转到个人中心
            if (_dmApi.user.id) {
                logic.setLeftTopText("个人中心");
                dm.showModule("GRZX");
            } else{
                // 跳转登录页面
                logic.setLeftTopText("人员登录");
                dm.showModule("RYDL");
            }

        })

        // 点击切换主题
        view.on("clickDateWeekBox", function (args) {
            // 跳转登录页面
            logic.setLeftTopText("切换主题");
            dm.showModule("ZTQH");
        })
        
    },
    // 设置登录人员名称
    longinFun(isLogin){
        view.longinUi(isLogin);
    },
    // 设置左上角展示文字
    setLeftTopText(text,isDelCalss){
        view.setLeftTopText(text,isDelCalss);
    },
    // 设置信息文案
    setCopywritingFun(data){
        view.setCopywriting(data);
    },
    refreshPage(){
        var meetingStatus = dm.sysEnum.meetingStatus;
        var params = {
            meetingStatuses: [
                meetingStatus.notStarted,
                meetingStatus.prepare,
                meetingStatus.progress,
            ]
        }

        if(dm.isInClient && _dmTool.equipmentType.sysType == 'az'){
            _dmClient.set.StopPlayVideo() 
        }

        _dmApi.node.getProgressMeetings(params).then(() => {
            let isnowmeeting = true;
            _dmApi.meetings.map((item)=>{
                // 获取进行中的会议
                if (item.status == 1) {
                    _dmStore.meeting.nowmeeting = item;
                    isnowmeeting = false;
                    view.dataFun({
                        user: _dmApi.user,
                        nowmeeting: _dmStore.meeting.nowmeeting,
                    })
                }
            })
            if (isnowmeeting) {
                _dmStore.meeting.nowmeeting = [];
                view.dataFun({
                    user: _dmApi.user,
                    nowmeeting: [],
                })
            }

            // 关闭人脸识别
            if (_dmTool.equipmentType.sysType == 'az') {
                _dmClient.set.closeFace();
            }

            dm.getModule("HYXX").then((moduleObj) => {
                if (!moduleObj) return;
                moduleObj.getNextMeeting();
            })
        });
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    }
};

/** 模块通信 */
const socket = {
    listen: function () { 
        /** 开始会议 */
        _dmWebsocket.on("meetingStart", function (_wsData) {
            logic.refreshPage();
        });
        /** 结束会议 */
        _dmWebsocket.on("meetingStop", function (_wsData) {
            logic.refreshPage();
        });

        /* 会议刷新 */
        _dmWebsocket.on("meetingReload", function (_wsData) {
            logic.refreshPage();
        });
                
        // 门牌熄屏
        _dmWebsocket.on("devicesDormancy", function () {
            if (_dmTool.equipmentType.sysType == 'az') {
                _dmClient.set.screenManagerClose();
            }
        });

        // 门牌唤醒
        _dmWebsocket.on("devicesWakeUp", function () {
            if (_dmTool.equipmentType.sysType == 'az') {
                _dmClient.set.screenManagerOpen();
            }
        });

    },
    send: {}
};

$(function () {
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        _dmWebsocket = objectArg.dmWebsocket;

        /** 实时时间更新 */
        _dmTool.timeStatus.on("timeChange", function (_time) {
            var time = _time.time;
            view.timeFun(time);
        })
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;