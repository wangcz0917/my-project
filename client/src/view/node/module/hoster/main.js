/** 主持控制页面，控制会议流程 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

// 人员控制
const userControl = require("./components/usercontrol/main.js").default;
/** 页面样式 */
import './css/public.less';
/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "主持控制页面",
        /** 模块标识 */
        nickTitle: "ZCKZ",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },

    /** 系统控制 */
    stepList: [
        {
            txt: i18next.t("欢迎页"),
            moduleName: 'HYY',
            step: function (notTaken) {
                if (!notTaken) {
                    var iconObj = dm.searchPage("HYY");
                    if (_dmStore.share.isWelcome) {
                        /** 当前是欢迎页，执行取消欢迎页 */
                        iconObj[0].step(true);
                    }
                    else {
                        /** 当前是非状态，执行欢迎页 */
                        logic.setHideProgressBar();
                        _dmStore.login.judgeSeat = true;
                        iconObj[0].step(false);
                    }
                }
                let logMemo = _dmApi.user.nickname + (_dmStore.share.isWelcome? "切换到欢迎页" : "取消欢迎页");
                logic.setUploadLogFun(logMemo);
                // _dmStore.login.getoffLineDataCcco();
            }
        }, {
            txt: i18next.t("引导入座"),
            moduleName: 'JRXT',
            step: function (notTaken) {
                if (!notTaken) {
                    _dmStore.login.judgeSeat = false;
                    dm.clearPageUrl();
                    dm.showModule("JRXT");
                    dm.getModule("JRXT").then((moduleObj) => {
                        if (!moduleObj) return;
                        moduleObj.bindHandFun();
                        _dmTool.progressBar.isHideIntoBar = false;
                    })
                }

                let logMemo = _dmApi.user.nickname + "切换到引导入座";
                logic.setUploadLogFun(logMemo);
                // _dmStore.login.getoffLineDataCcco();

            }
        }, {
            txt: i18next.t("进入首页"),
            moduleName: 'ZCD',
            step: function (notTaken) {
                if (!notTaken) {
                    _dmStore.login.userIntoHome();
                    logic.setHideProgressBar();
                }

                let logMemo = _dmApi.user.nickname + "切换到首页";
                logic.setUploadLogFun(logMemo);
            }
        }, {
            txt: i18next.t("会议签到"),
            moduleName: 'HYQD',
            step: function (notTaken) {
                if (!dm.isOnline) {
                    _dmTool.tip.show('处于离线模式，不可用！');
                    return
                }
                if (!notTaken) {
                    logic.setHideProgressBar();
                    _dmStore.login.judgeSeat = true;
                    dm.showModule("HYQD");
                }

                let logMemo = _dmApi.user.nickname + "切换到会议签到";
                logic.setUploadLogFun(logMemo);
            }
        }, {
            txt: i18next.t("议题页面"),
            moduleName: 'YTWJ',
            step: function (notTaken) {
                if (!notTaken) {
                    logic.setHideProgressBar();
                    _dmStore.login.judgeSeat = true;
                    dm.showModule("YTWJ");
                }

                let logMemo = _dmApi.user.nickname + "切换到议题页面";
                logic.setUploadLogFun(logMemo);
            }
        }, {
            txt: i18next.t("休会"),
            moduleName: 'XHYM',
            step: function (notTaken) {
                if (!notTaken) {
                    var iconObj = dm.searchPage("XHYM");
                    if (_dmStore.share.isAdjourn) {
                        /** 当前是休会状态，执行取消休会 */
                        iconObj[0].step(true);
                    }
                    else {
                        logic.setHideProgressBar();
                        _dmStore.login.judgeSeat = true;
                        /** 当前是非休会状态，执行休会 */
                        iconObj[0].step(false);
                    }
                }

                let logMemo = _dmApi.user.nickname + (_dmStore.share.isAdjourn? "切换到休会页面" : "取消休会");
                logic.setUploadLogFun(logMemo);
            }
        }
    ],
    /** 设备控制 */
    controlList: [
        {
            txt: i18next.t("开机"),
            action: "open",
            step: function () {
                logic.nodeControlFunCcco("power_on", function () {
                    _dmTool.tip.show("发送终端开机命令");
                    logic.setNodeOperate("开机");
                })
            }
        }, {
            txt: i18next.t("关机"),
            action: "close",
            step: function () {
                logic.nodeControlFunCcco("power_off", function () {
                    _dmTool.tip.show("发送终端关机命令");
                    logic.setNodeOperate("关机");
                })
            }
        }, {
            txt: i18next.t("上升"),
            action: "rise",
            step: function () {
                logic.nodeControlFunCcco("rise", function () {
                    _dmTool.tip.show("发送终端上升命令");
                    logic.setNodeOperate("上升");
                })
            }
        }, {
            txt: i18next.t("下降"),
            action: "decline",
            step: function () {
                logic.nodeControlFunCcco("decline", function () {
                    _dmTool.tip.show("发送终端下降命令");
                    logic.setNodeOperate("下降");
                })
            }
        }, {
            txt: i18next.t("暂停"),
            action: "stop",
            step: function () {
                logic.nodeControlFunCcco("stop", function () {
                    _dmTool.tip.show("发送终端暂停命令");
                    logic.setNodeOperate("暂停");
                })
            }
        }
    ],
    /** 其他功能 */
    otherList: [],
};
/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#hosterDiv",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        oneList: [],
        twoList: [],
        otherList: [],
        /** 是否全选 */
        allChooseType: false,
        // 终端、椅子类型枚举
        layoutObjTypeEnum: {
            chairIcon: "chair",
            nodeIcon: "device"
        },
        // 是否有拾音终端
        isHadVoicePickup: false,
        // 频繁调用语音识别开关，延时器
        mikeContrlTime: null,
        curRoomPos: 0,//当前会议室下标
    },
    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id="hosterDiv">
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>`+ i18next.t("返回") + `</span>
                        </div>
                    </div>
                    <div class="hosterDivMain subPageBg">
                        <div class="hosterDivMainDiv">
                            <!-- 会议中控页面 -->
                            <div class="controlCon">
                                <div class="controlTag"><i></i><span>`+ i18next.t("点击人员或终端进行控制") + `</span></div>
                                <div class="controlRoomList"></div>
                                <div class="control">
                                    <div class="controlT">
                                        <div class="controlTBg"></div>
                                        <div class="controlTlocad"></div>
                                    </div>
                                </div>
                            </div>
                            
                            <div class="hosterDivMainBox"></div>
                        </div>
                    </div>
                </div>
            `);
        }
    },

    /** 数据更新 */
    dataFun: function (obj) {

        this.state.oneList = obj.oneList;
        this.state.twoList = obj.twoList;
        this.state.otherList = obj.otherList;

        this.init(this.pSelf);

        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        $(this.self).parent().addClass("active");
        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {

    },
    /** 数据可视化 */
    domFun: function () {

        this.getDataCon();

        var oneHtml = "";
        for (var i = 0; i < this.state.oneList.length; i++) {
            var item = this.state.oneList[i];
            oneHtml += `<li class="hosterOne" data-module="` + item.moduleName + `">` + item.txt + `</li>`;
        }
        var twoHtml = "";
        for (var i = 0; i < this.state.twoList.length; i++) {
            var item = this.state.twoList[i];
            twoHtml += `<li class="hosterTwo ` + item.action + `" data-action="` + item.action + `" >` + item.txt + `</li>`;
        }
        var fourHtml = "";
        for (var i = 0; i < this.state.otherList.length; i++) {
            var item = this.state.otherList[i];
            fourHtml += `<li class="hosterOther ` + item.action + `" data-action="` + item.action + `" data-value="` + item.value + `" data-index="`+item.signalIndex+`">` + item.txt + `</li>`;
        }

        $(this.self).find(".hosterDivMainBox").html(
            `<div class="hosterDivMainBoxTag hosterOneTag">
                <i></i>
                <span>`+ i18next.t("流程控制") + `</span>    
            </div>
            <div class="hosterDivMainBoxLi ">`+ oneHtml + `</div>

            <div class="hosterDivMainBoxTag hosterTwoTag">
                <i></i>
                <span>`+ i18next.t("设备控制") + `</span>
                <div class="hosterAllChoose">
                    <span class="hosterAllChooseI"></span>
                    <span class="hosterAllChooseT">`+ i18next.t("全选") + `</span>
                </div>
            </div>
            <div class="hosterDivMainBoxLi LayoutNodeControl">`+ twoHtml + `</div>`
        );

        // 有外部信号源
        if (this.state.otherList.length > 0) {
            $(this.self).find(".hosterDivMainBox").append(
                `<!-- 其他功能 -->
                <div class="hosterDivMainBoxTag hosterFourTag">
                    <i></i>
                    <span>`+ i18next.t("其他功能") + `</span>
                </div>
                <div class="hosterDivMainBoxLi">`+ fourHtml + `</div>`
            );
        }

        this.eventFun();

        this.setBtnText();
        var tT = $(this.self).find(".hosterDivMain");
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });
    },

    /** 初始化 */
    getDataCon: function () {
        var that = this

        var roomHtml = '';
        var nowShowRoom = null;
        for (var i = 0; i < _dmStore.meeting.nowmeeting.roomNos.length; i++) {
            var item = _dmStore.meeting.nowmeeting.roomNos[i];
            for (var j = 0; j < _dmApi.config.rooms.length; j++) {
                var roomItem = _dmApi.config.rooms[j];
                if (item == roomItem.roomNo) {
                    roomHtml += `<li data-id="` + roomItem.id + `" data-roomNo="` + roomItem.roomNo + `">` + roomItem.name + `</li>`;
                    if (i == 0) {
                        nowShowRoom = roomItem;
                    }
                }
            }
        }
        $(that.self).find(".controlRoomList").html("<div class='roomItem'><div>" + roomHtml + "</div></div><div class='signStatusTag'><span>" + i18next.t("控制中") + "</span><span>" + i18next.t("已签到") + "</span><span>" + i18next.t("未签到") + "</span></div>");
        $(that.self + " .controlRoomList li").each(function (index) {
            $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                that.changeRoomControl(index);
            }))
        })

        var loadDeskBgFun = function () {
            return new Promise((res, rej) => {
                if (nowShowRoom) {
                    // 获取数据 会议桌子布局            
                    var layoutBg = nowShowRoom.backgroundImageUrl;
                    var layoutBgObj = new Image();
                    if(dm.isDemo){
                        layoutBgObj.src = './static/images/layoutDefaultBg.png';
                    }else{
                        layoutBgObj.src = dmRootPath.rootPath + layoutBg;
                    }
                    layoutBgObj.onload = function () {
                        $(that.self).find(".controlTBg").css({
                            'background': 'url("' + layoutBgObj.src + '") no-repeat 0px 0px',
                            'width': this.width + 'px',
                            'height': this.height + 'px',
                            "opacity": 0,
                        });
                        res();
                    }
                    layoutBgObj.onerror = function () {
                        var defaultBgObj = new Image();
                        // 文件不存在时，使用默认地址
                        defaultBgObj.src = "./static/images/layoutDefaultBg.png";
                        defaultBgObj.onload = function () {
                            $(that.self).find(".controlTBg").css({
                                'background': 'url("' + defaultBgObj.src + '") no-repeat 0px 0px',
                                'width': this.width + 'px',
                                'height': this.height + 'px',
                                "opacity": 0,
                            });
                            res();
                        }
                    }
                }
                else {
                    _dmTool.tip.show("会议室数据异常！")
                }
            })
        }
        loadDeskBgFun().then(() => {
            that.changeRoomControl(0);
        })
    },

    // 控制按钮显示互斥,修正
    setBtnText: function () {
        // 控制按钮显示互斥,修正
        {
            var _isAdjourn = i18next.t("休会");
            if (_dmStore.share.isAdjourn) {
                _isAdjourn = i18next.t("取消休会");
            }
            $(this.self + " .hosterDivMainBoxLi li[data-module='XHYM']").html(_isAdjourn);
        }

        {
            var _isWelcome = i18next.t("欢迎页");
            if (_dmStore.share.isWelcome) {
                _isWelcome = i18next.t("取消欢迎页");
            }
            $(this.self + " .hosterDivMainBoxLi li[data-module='HYY']").html(_isWelcome);
        }
    },
    
    // 关闭拾音设备
    closeVoiceFun(user){
        var that=this
        if (that.state.mikeContrlTime) {
            _dmTool.tip.show("频繁调用，请稍后重试！");
            return
        }

        var topicId=null
        _dmStore.meeting.nowmeeting.topics.map((item,index)=>{
            if(item.status==dm.sysEnum.topicStatus.progress){
                topicId=item.id
            }
        })
        topicId=topicId?topicId: _dmStore.meeting.nowmeeting.topics[0].id

        var parasm={
            mac: user.mac,
            isOpen:false,
            meetingId:_dmStore.meeting.nowmeeting.id,
            topicId:topicId,
            isVoicePickup:true,
            userName: user.nickname,
            userId: user.id,
            roomNo: _dmStore.meeting.nowmeeting.roomNos[view.state.curRoomPos],
        }
        _dmStore.meeting.nowmeeting.mikeContrl(parasm).then(res=>{
            if(res.code==0){

                if (!that.state.mikeContrlTime) {
                    that.state.mikeContrlTime = setTimeout(()=>{
                        that.state.mikeContrlTime = null;
                    },3000)
                }

                var params={
                    "type":9,        
                    "isOpen":false,
                    "user": user.id,
                }
                var limit = {
                    userId: user.id,
                }
                socket.send.shareParagraphFun(params, limit)
            } else{
                _dmTool.tip.show(res.msg);
            }
        })
    },

    // 打开拾音设备
    openVoiceFun(user){
        var that=this
        if (that.state.mikeContrlTime) {
            _dmTool.tip.show("频繁调用，请稍后重试！");
            return
        }
        var topicId=null
        _dmStore.meeting.nowmeeting.topics.map((item,index)=>{
            if(item.status==dm.sysEnum.topicStatus.progress){
                topicId=item.id
            }
        })
        topicId=topicId?topicId: _dmStore.meeting.nowmeeting.topics[0].id
        var parasm={
            mac: user.mac,
            isOpen:true,
            meetingId:_dmStore.meeting.nowmeeting.id,
            topicId: topicId,
            isVoicePickup:true,
            userName: user.nickname,
            userId: user.id,
            roomNo: _dmStore.meeting.nowmeeting.roomNos[0],
        }
        _dmStore.meeting.nowmeeting.mikeContrl(parasm).then(res=>{
            if(res.code==0){

                if (!that.state.mikeContrlTime) {
                    that.state.mikeContrlTime = setTimeout(()=>{
                        that.state.mikeContrlTime = null;
                    },3000)
                }

                var params={
                    "type":9,        
                    "isOpen":true,
                    "user": user.id,
                }
                var limit = {
                    userId: user.id,
                }

                socket.send.shareParagraphFun(params,limit)
            } else{
                _dmTool.tip.show(res.msg);
            }
        })
    },
    // 切换会议室
    changeRoomControl: function (_pos) {
        var that = this;
        view.state.curRoomPos = _pos;
        // 会议室选项卡
        $(that.self + " .controlRoomList li").removeClass("active");
        $(that.self + " .controlRoomList li").eq(_pos).addClass("active");

        // 会议室布局更新
        var _roomNo = _dmStore.meeting.nowmeeting.roomNos[_pos]
        logic.getLayoutFunCcco(_roomNo, function (result, nodeList) {
            if (result) {
                // 是否有升降器终端
                let isHaveLayoutNode = false;
                var strData = "";
                for (var i = 0; i < result.length; i++) {
                    // 拾音终端不展示中控
                    if (result[i].style == "layoutVoicePickup") {
                        continue;
                    }

                    var nodeX = 0;
                    var nodeY = 0;
                    if (result[i].point) {
                        var _position = result[i].point.split(",");
                        nodeX = parseInt(_position[0]);
                        nodeY = parseInt(_position[1]);
                    }

                    // 椅子
                    if (result[i].layoutType == that.state.layoutObjTypeEnum.chairIcon) {
                        strData += `<div 
                            class="` + result[i].style + ` seat" 
                            style="top:` + nodeY + `px; left:` + nodeX + `px;"  
                            data-roomNodeId="` + result[i].roomNodeId + `">
                                <div class="staffImg"></div>
                                <div class="staffName"></div>
                            </div>`
                    }
                    // 设备
                    else if (result[i].layoutType == that.state.layoutObjTypeEnum.nodeIcon) {
                        if (result[i].style == "layoutScreen") {
                            strData += `<div 
                                class="` + result[i].style + ` facility big" 
                                style="top:` + nodeY + `px; left:` + nodeX + `px;"  
                                data-roomNodeId="` + result[i].roomNodeId + `"></div>`
                        }
                        else {
                            // 是否有升降器终端
                            if (result[i].style == "layoutNode") {
                                isHaveLayoutNode = true;
                            }
                            if (result[i].style !== "0") {
                                strData += `<div 
                                    class="` + result[i].style + ` facility normal" 
                                    style="top:` + nodeY + `px; left:` + nodeX + `px;"  
                                    data-roomNodeId="` + result[i].roomNodeId + `"></div>`
                            }
                        }
                    }
                }
                $(that.self).find(".controlTlocad").html(strData);

                // 是否有升降设备来展示设备控制
                $(that.self).find(".hosterTwoTag, .LayoutNodeControl").toggle(isHaveLayoutNode);

                // 附会议室终端相关属性
                for (var i = 0; i < _dmApi.config.rooms.length; i++) {
                    var roomItem = _dmApi.config.rooms[i];
                    if (roomItem.roomNo == _roomNo) {
                        for (var j = 0; j < nodeList.length; j++) {
                            var nodeItem = nodeList[j];
                            $(that.self)
                                .find(".controlTlocad")
                                .find("[data-roomNodeId='" + nodeItem.roomNodeId + "']")
                                .attr("data-nodeId", nodeItem.id)
                                .attr("data-mac", nodeItem.mac)
                                .attr("data-nodeType", nodeItem.nodeType);
                        }
                    }
                }

                // 给终端附用户
                for (var i = 0; i < _dmStore.topic.nowTopic.users.length; i++) {
                    var userObj = _dmStore.topic.nowTopic.users[i];
                    var userDom = $(that.self).find(".controlTlocad").find("[data-nodeId='" + userObj.nodeId + "']");
                    userDom.find(".staffName").html(userObj.nickname);
                    for (var j = 0; j < userDom.length; j++) {
                        var _userItem = userDom.eq(j);
                        if (_userItem.hasClass("seat")) {
                            _userItem.removeClass("seat").addClass("staff").attr("data-userId", userObj.id);
                            if (userObj.userIsSign) {
                                _userItem.addClass("checkedIn");
                            }
                            else {
                                _userItem.addClass("notSignIn");
                            }
                        }
                    }
                    // if (_userItem.hasClass("facility")) {
                    //         _userItem.removeClass("normal").addClass("checkedIn");
                    //     }
                    //     else {
                    //         _userItem.removeClass("normal").addClass("notSignIn");
                    //     }
                    // }
                }
                // 移除空位置 
                // $(that.self).find(".layoutChair .staffName").each(function (index, item) {
                //     if ($(this).html() == "") {
                //         $(this).parent().remove();
                //     }
                // })

                // 布局容器重定位、尺寸
                var maxWData = [];
                var maxHData = [];

                $(that.self + " .controlTlocad>div").each(function (index, item) {
                    maxHData.push(Math.abs($(item).position().top))
                    maxWData.push(Math.abs($(item).position().left))
                })

                var maxW = Math.max.apply(null, maxWData);
                var maxH = Math.max.apply(null, maxHData);

                var controlParentDom = $(that.self + " .control");
                var pDomW = controlParentDom.width() + 300;
                var pDomH = controlParentDom.height() + 300;

                var controlBgDom = $(that.self + " .controlTBg");
                var bgW = controlBgDom.width() + 300;
                var bgH = controlBgDom.height() + 300;

                maxW = Math.max(maxW, pDomW, bgW);
                maxH = Math.max(maxH, pDomH, bgH);

                var controlDom = $(that.self + " .controlT");
                controlDom.css({
                    "width": maxW,
                    "height": maxH
                })

                var _scale = 1;
                if (controlDom.width() > controlParentDom.width()) {
                    _scale = controlParentDom.width() / controlDom.width();
                }
                else if (controlDom.height() > controlParentDom.height()) {
                    _scale = controlParentDom.height() / controlDom.height();
                }
                _scale = Math.min(Math.max(_scale, 0.5), 1);
                controlDom.css({ "transform": "scale(" + _scale + ")" });

                // 重置后台未拖动的设备及椅子坐标
                {
                    // 初始化默认坐标
                    var defaultPoint = {
                        X: -($(that.self + " .controlT").width() / 2) + 60,
                        Y: ($(that.self + " .controlT").height() / 2) - 140
                    };

                    // 图标大小
                    var uiWidth = 60;
                    var uiHeight = 65;
                    // 区域大小
                    var AreaWidth = parseInt($(that.self + " .controlT").css("width"));
                    for (var i = 0; i < result.length; i++) {
                        // 设备
                        if (result[i].layoutType == that.state.layoutObjTypeEnum.nodeIcon) {
                            var nodeX = 0;
                            var nodeY = 0;
                            if (result[i].point) {
                                var _position = result[i].point.split(",");
                                nodeX = parseInt(_position[0]);
                                nodeY = parseInt(_position[1]);
                            }
                            if (nodeX == 0 && nodeY == 0) {
                                if (defaultPoint.X > (AreaWidth / 2 - 60)) {
                                    defaultPoint.X = -AreaWidth / 2 + 60;
                                    defaultPoint.Y += uiHeight * 2;
                                }
                                nodeX = defaultPoint.X;
                                nodeY = defaultPoint.Y;
                                // 每项间隔位置
                                defaultPoint.X += uiWidth + 10;
                                $(that.self + " .facility[data-roomNodeId='" + result[i].roomNodeId + "']").css({ "top": nodeY + "px", "left": nodeX + "px" });
                            }
                        }
                    }

                    // 给中控中未拖动的椅子进行重定位
                    for (var i = 0; i < result.length; i++) {
                        // 椅子
                        if (result[i].layoutType == that.state.layoutObjTypeEnum.chairIcon) {
                            var nodeX = 0;
                            var nodeY = 0;
                            if (result[i].point) {
                                var _position = result[i].point.split(",");
                                nodeX = parseInt(_position[0]);
                                nodeY = parseInt(_position[1]);
                            }
                            var nodeDom = $(that.self + " .facility[data-roomNodeId='" + result[i].roomNodeId + "']");
                            if (nodeDom.hasClass("big")) {
                                $(that.self + " .seat[data-roomNodeId='" + result[i].roomNodeId + "']").remove();
                                $(that.self + " .staff[data-roomNodeId='" + result[i].roomNodeId + "']").remove();
                            }
                            else if (parseInt(nodeX) == 0 && parseInt(nodeY) == 0) {
                                $(that.self + " .seat[data-roomNodeId='" + result[i].roomNodeId + "']").css({ "top": nodeDom[0].offsetTop + 60 + "px", "left": nodeDom[0].offsetLeft + "px" });

                                $(that.self + " .staff[data-roomNodeId='" + result[i].roomNodeId + "']").css({ "top": nodeDom[0].offsetTop + 60 + "px", "left": nodeDom[0].offsetLeft + "px" })
                            }

                        }
                    }
                }

                controlParentDom.scrollLeft(controlDom.width() / 2 - controlParentDom.width() / 2)
                controlParentDom.scrollTop(controlDom.height() / 2 - controlParentDom.height() / 2)

                that.eventFun();
                // 更新状态
                that.updateStatus();

            }
            else {
                let controlDom = $(that.self + " .controlT");
                let controlTBgDom = $(that.self + " .controlTBg");
                controlDom.css({
                    "width": controlTBgDom.width() + 300,
                    "height": controlTBgDom.height() + 300,
                    "transform": "scale(0.7)"
                })
                // _dmTool.tip.show("布局数据异常！");
            }
            $(that.self + " .controlTBg").css({
                "opacity": 1,
            })

        })
    },
    // 更新状态 同屏、上大屏等
    updateStatus: function () {

        // 是否在同屏、协同、上大屏中
        $(this.self + " .controlTlocad .staff").removeClass("controling");
        var userStatusTemp = [];
        if (_dmStore.share.get.same.status) {
            userStatusTemp.push(_dmStore.share.get.same.userId)
        }
        if (_dmStore.share.get.bigscreen.status) {
            userStatusTemp.push(_dmStore.share.get.bigscreen.userId)
        }
        if (_dmStore.share.get.syn.status) {
            userStatusTemp.push(_dmStore.share.get.syn.userId)
        }
        if (_dmStore.share.set.same.status || _dmStore.share.set.bigscreen.status || _dmStore.share.set.syn.status) {
            userStatusTemp.push(_dmApi.user.id)
        }
        function uniqueArray(arr) {
            return arr.filter((value, index, self) => {
                return self.indexOf(value) === index;
            });
        }
        const controlUserIdArray = uniqueArray(userStatusTemp);

        $(this.self + " .controlTlocad .staff").each((index, item) => {
            var itemUserId = $(item).attr("data-userid");
            if (itemUserId) {
                var hasItem = controlUserIdArray.find((_itemUserId) => { return _itemUserId == itemUserId });
                if (hasItem) {
                    $(item).addClass("controling");
                }
            }
        })
    },

    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
        });

        /** 流程控制 */
        clickFun(".hosterOne", function (_this, _index) {
            if (!dm.isOnline) {
                _dmTool.tip.show('处于离线模式，不可用！');
                return
            }

            if (_dmStore.meeting.nowmeeting.meetingPassword) {
                _dmTool.tip.show('当前会议已设置口令，不可进行控制跳转！');
                return
            }

            var moduleName = $(_this).attr("data-module");
            that.trigger("oneClick", {
                index: _index,
                moduleName: moduleName
            });
        });

        /** 全选 */
        clickFun(".hosterAllChoose", function (_this, _index) {
            if (that.state.allChooseType) {
                $(that.self + " .layoutNode.normal:not(.big)").removeClass("active")
                $(that.self + " .hosterAllChoose .hosterAllChooseI").removeClass("active")
            } else {

                $(that.self + " .layoutNode.normal:not(.big)").addClass("active")
                $(that.self + " .hosterAllChoose .hosterAllChooseI").addClass("active")
            }
            that.state.allChooseType = !that.state.allChooseType;
        });

        /** 设备控制 */
        clickFun(".hosterTwo", function (_this, _index) {
            if (!dm.isOnline) {
                _dmTool.tip.show('处于离线模式，不可用！');
                return
            }
            that.trigger("twoClick", {
                index: _index
            });
        });

        // 其他控制
        clickFun(".hosterOther", function (_this, _index) {
            if (!dm.isOnline) {
                _dmTool.tip.show('处于离线模式，不可用！');
                return
            }
            if (_dmStore.share.set.bigscreen.status || _dmStore.share.get.bigscreen.status) {
                _dmTool.tip.show("上大屏中不可操作");
                return
            }
            var action = $(_this).attr("data-action");
            var param = $(_this).attr("data-value")
            var signalIndex = Number($(_this).attr("data-index"))
            var name = $(_this).text()

            // 控制是否一键打开终端信息控制
            if (action == "nodeExternalSignal" || action == "closeNodeSignal") {
                if (_dmStore.share.set.same.status || _dmStore.share.get.same.status) {
                    _dmTool.tip.show("同屏中不可操作");
                    return
                }

                if (_dmStore.share.set.same.status || _dmStore.share.get.same.status) {
                    _dmTool.tip.show("同屏中不可操作");
                    return
                }

                if (_dmStore.share.isAdjourn) {
                    _dmTool.tip.show("休会中不可操作");
                    return
                }
            }

            that.trigger("otherClick", {
                index: _index,
                signalIndex: signalIndex,
                name: name,
                action: action,
                param: param
            });
        });

        // 点击人员
        $(that.self + " .staff").unbind().bind("click touch", async function (e) {
            if (!dm.isOnline) {
                _dmTool.tip.show('处于离线模式，不可用！');
                return
            }
            e.stopPropagation();
            var _userId = $(this).attr("data-userid");
            var _userName = $(this).find(".staffName").text();
            var _isSign = !$(this).hasClass("notSignIn");
            var _mac = $(this).attr("data-mac");

            // 人员控制
            var unifyList = [
                {
                    txt: i18next.t("同屏"),
                    action: "sameScreen",
                    active: false,
                    step: function () {
                        /**  被控制人员是否为自己 */
                        if (_dmApi.user.id == _userId) {
                            // 开启同屏
                            _dmStore.share.sameScreen.start();

                            let logMemo = _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议开启同屏";
                            logic.setUploadLogFun(logMemo);
                        } else {
                            /** 通知他人打开同屏 */
                            var sendData = {
                                type: "sameScreen"
                            }
                            socket.send.controlScreenFun(encodeURI(JSON.stringify(sendData)), _userId)

                            _dmStore.user.userList.map((item)=>{
                                if (item.id == _userId) {
                                    let logMemo = _dmApi.user.nickname + "控制" + item.nickname + "开启同屏";
                                    logic.setUploadLogFun(logMemo);
                                }
                            })
                        }
                        _dmTool.tip.show("命令已发送");
                    }
                }, {
                    txt: i18next.t("关闭同屏"),
                    action: "nodeCloseSameScreen",
                    active: false,
                    step: function () {
                        /**  被控制人员是否为自己 */
                        if (_dmApi.user.id == _userId) {
                            // 取消同屏
                            _dmStore.share.sameScreen.end()

                            let logMemo = _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中关闭同屏";
                            logic.setUploadLogFun(logMemo);
                        } else {
                            /** 通知他人取消同屏 */
                            var sendData = {
                                type: "nodeCloseSameScreen"
                            }
                            socket.send.controlScreenFun(encodeURI(JSON.stringify(sendData)), _userId)

                            _dmStore.user.userList.map((item)=>{
                                if (item.id == _userId) {
                                    let logMemo = _dmApi.user.nickname + "控制" + item.nickname + "关闭同屏";
                                    logic.setUploadLogFun(logMemo);
                                }
                            })
                        }
                        _dmTool.tip.show("命令已发送");
                    }
                }
            ];

            // 会议所在会议室中有大屏
            if (_dmTool.topMenu.hasBigscreen) {
                unifyList.push({
                    txt: i18next.t("投大屏"),
                    action: "bigScreen",
                    active: false,
                    step: function () {
                        /**  被控制人员是否为自己 */
                        if (_dmApi.user.id == _userId) {
                            // 开启上大屏
                            _dmStore.share.sameBigScreen.start()
                            let logMemo = _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中上大屏";
                            logic.setUploadLogFun(logMemo);
                        } else {
                            // 自己在上大屏中把自己大屏取消
                            if (_dmStore.share.set.bigscreen.status) {
                                _dmStore.share.set.bigscreen.status = false;
                                _dmTool.topMenu.topMenuStatus();
                            }
                            /** 通知他人上大屏 */
                            var sendData = {
                                type: "bigScreen"
                            }
                            socket.send.controlScreenFun(encodeURI(JSON.stringify(sendData)), _userId)

                            _dmStore.user.userList.map((item)=>{
                                if (item.id == _userId) {
                                    let logMemo = _dmApi.user.nickname + "控制" + item.nickname + "上大屏";
                                    logic.setUploadLogFun(logMemo);
                                }
                            })
                        }
                        _dmTool.tip.show("命令已发送");
                    }
                }, {
                    txt: i18next.t("下大屏"),
                    action: "downScreen",
                    active: false,
                    step: function () {
                        /**  被控制人员是否为自己 */
                        if (_dmApi.user.id == _userId) {
                            // 下大屏
                            _dmStore.share.sameBigScreen.end()
                            let logMemo = _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "下大屏";
                            logic.setUploadLogFun(logMemo);
                        } else {
                            /** 通知他人下大屏 */
                            var sendData = {
                                type: "downScreen"
                            }
                            socket.send.controlScreenFun(encodeURI(JSON.stringify(sendData)), _userId)

                            _dmStore.user.userList.map((item)=>{
                                if (item.id == _userId) {
                                    let logMemo = _dmApi.user.nickname + "控制" + item.nickname + "下大屏";
                                    logic.setUploadLogFun(logMemo);
                                }
                            })
                        }
                        _dmTool.tip.show("命令已发送");
                    }
                })
            }

            // 可控的按钮 
            // 同屏中
            if (_dmStore.share.get.same.userId == _userId || (_dmStore.share.set.same.status && _dmApi.user.id == _userId)) {
                // 取消同屏
                var findItem = Object.values(unifyList).find((item) => { return item.action == 'nodeCloseSameScreen' })
                findItem.active = true;
            }
            else if (!_dmStore.share.get.same.status && !_dmStore.share.set.same.status && !_dmStore.share.get.syn.status && !_dmStore.share.set.syn.status) {
                // 同屏
                var findItem = Object.values(unifyList).find((item) => { return item.action == 'sameScreen' })
                findItem.active = true;
            }
            // 会议所在会议室中有大屏
            if (_dmTool.topMenu.hasBigscreen) {
                // 上大屏中
                if (_dmStore.share.get.bigscreen.userId == _userId || (_dmStore.share.set.bigscreen.status && _dmApi.user.id == _userId)) {
                    // 下大屏
                    var findItem = Object.values(unifyList).find((item) => { return item.action == 'downScreen' })
                    findItem.active = true;
                }
                else if (!((_dmStore.share.get.same.status && _dmStore.share.get.same.userId != _userId) || (_dmStore.share.set.same.status && _dmApi.user.id != _userId) || (_dmStore.share.get.syn.status && _dmStore.share.get.syn.userId != _userId) || (_dmStore.share.set.syn.status && _dmApi.user.id != _userId))) {
                    // 上大屏 允许互顶
                    var findItem = Object.values(unifyList).find((item) => { return item.action == 'bigScreen' })
                    findItem.active = true;
                }
            }

            // 提示内容
            var statusTxt = '';
            if ((_dmStore.share.get.same.status && _dmStore.share.get.same.userId == _userId) || (_dmStore.share.set.same.status && _dmApi.user.id == _userId)) {
                statusTxt += i18next.t("同屏中");
            }
            if ((_dmStore.share.get.same.status && _dmStore.share.get.same.userId != _userId) || (_dmStore.share.set.same.status && _dmApi.user.id != _userId)) {
                statusTxt += statusTxt != '' ? "," + i18next.t("有人在同屏中") : i18next.t("有人在同屏中");
            }
            if ((_dmStore.share.get.bigscreen.status && _dmStore.share.get.bigscreen.userId == _userId) || (_dmStore.share.set.bigscreen.status && _dmApi.user.id == _userId)) {
                statusTxt += statusTxt != '' ? "," + i18next.t("上大屏中") : i18next.t("上大屏中");
            }
            if ((_dmStore.share.get.bigscreen.status && _dmStore.share.get.bigscreen.userId != _userId) || (_dmStore.share.set.bigscreen.status && _dmApi.user.id != _userId)) {
                statusTxt += statusTxt != '' ? "," + i18next.t("有人上大屏中") : i18next.t("有人上大屏中");
            }
            if ((_dmStore.share.get.syn.status && _dmStore.share.get.syn.userId == _userId) || (_dmStore.share.set.syn.status && _dmApi.user.id == _userId)) {
                statusTxt += statusTxt != '' ? "," + i18next.t("协同中") : i18next.t("协同中");
            }
            if ((_dmStore.share.get.syn.status && _dmStore.share.get.syn.userId != _userId) || (_dmStore.share.set.syn.status && _dmApi.user.id != _userId)) {
                statusTxt += statusTxt != '' ? "," + i18next.t("有人在协同中") : i18next.t("有人在协同中");
            }

            // 被控制用户
            var _userObj = _dmStore.user.getUserInfo(_userId);


            if (that.state.isHadVoicePickup && _dmApi.config.tenantSystem && _dmApi.config.tenantSystem.ENABLE_SPEECH_RECOGNITION == 1) {
                var param={}
                param.mac = _mac;
                param.meetingId = _dmStore.meeting.nowmeeting.id;
                const data = await _dmStore.meeting.nowmeeting.mikeStatus(param);

                if(data.code==0){
                    var type = false;
                    if (data.data.mac && data.data.meeting) {
                        type = true;
                    }
                    var userObj = {
                        nickname : _userName,
                        id: _userId,
                        mac: _mac,
                    }
                    if (type) {
                        unifyList.push({
                            txt: i18next.t("关闭语音识别"),
                            action: "closeVoice",
                            active: true,
                            step: function () {
                                view.closeVoiceFun(userObj);

                                let logMemo =_dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中关闭语音识别";
                                logic.setUploadLogFun(logMemo);
                            }
                        })
                    } else{
                        unifyList.push({
                            txt: i18next.t("打开语音识别"),
                            action: "openVoice",
                            active: true,
                            step: function () {
                                view.openVoiceFun(userObj);
                                let logMemo = _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中开启语音识别";
                                logic.setUploadLogFun(logMemo);
                            }
                        })
                    }
                }

            }

            userControl.show({
                userSex: _userObj.userSex,
                avatarPath: _userObj.avatarPath,
                userName: _userName,
                isSign: _isSign,
                statusTxt: statusTxt,
                btn: unifyList,
                callback: function (_index) {

                    _dmTool.alertBox.show({
                        type: "info",
                        txt: i18next.t("确认控制人员进行操作：") + unifyList[_index].txt,
                        btn: [{
                            t: "取消"
                        },
                        {
                            t: "确认",
                            style: "default",
                            fun: function () {
                                unifyList[_index].step();
                                userControl.hide();
                                // 更新状态
                                setTimeout(function () {
                                    that.updateStatus();
                                }, 1000);
                            }
                        }],
                        isClose: true
                    });
                }
            });
        })

        /** 点击设备，非请假非大屏 */
        $(that.self + " .layoutNode").unbind().bind("click touch", function (e) {
            e.stopPropagation();

            if ($(this).hasClass("active")) {
                $(this).removeClass("active")
            } else {
                $(this).addClass("active")
            }

            if ($(that.self + " .layoutNode.active").length == $(that.self + " .layoutNode").length) {
                that.state.allChooseType = true
                $(that.self + " .hosterAllChoose .hosterAllChooseI").addClass("active")
            } else {
                that.state.allChooseType = false
                $(that.self + " .hosterAllChoose .hosterAllChooseI").removeClass("active")
            }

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

        view.pSelf = _dom;

        state.otherList = [];
        if (_dmStore.share.signalList.length > 0) {
            if (_dmStore.share.signalList.length > 1) {
                for (var i = 0; i < _dmStore.share.signalList.length; i++) {
                    state.otherList.push({
                        txt: i18next.t("打开大屏外部信号：") + _dmStore.share.signalList[i].roomName,
                        action: "openSignal",
                        signalIndex: i,
                        step: function (_index) {
                            var sendData = {
                                type: "openSignal",
                                remote: _dmStore.share.signalList[_index].remote
                            }
                            socket.send.controlBigScreenFun(encodeURI(JSON.stringify(sendData)));
                            _dmTool.tip.show("命令已发送");

                            let logMemo = _dmApi.user.nickname + "在" + _dmStore.share.signalList[i].roomName + "下打开大屏外部信号";
                            logic.setUploadLogFun(logMemo);
                        }
                    })
                }
            }
            else {
                if(_dmTool.topMenu.hasBigscreen){
                    state.otherList.push({
                        txt: i18next.t("打开大屏外部信号"),
                        action: "openSignal",
                        signalIndex: 0,
                        step: function () {
                            var sendData = {
                                type: "openSignal",
                                remote: _dmStore.share.signalList[0].remote
                            }
                            socket.send.controlBigScreenFun(encodeURI(JSON.stringify(sendData)));
                            _dmTool.tip.show("命令已发送");
    
                            let logMemo = _dmApi.user.nickname + "在" + _dmStore.share.signalList[0].roomName + "下打开大屏外部信号";
                            logic.setUploadLogFun(logMemo);
                        }
                    })
                }
            }
            if (_dmTool.topMenu.hasBigscreen) {
                state.otherList.push({
                    txt: i18next.t("关闭大屏外部信号"),
                    action: "closeSignal",
                    signalIndex: 0,
                    step: function () {
                        var sendData = {
                            type: "closeSignal"
                        }
                        socket.send.controlBigScreenFun(encodeURI(JSON.stringify(sendData)));
                        _dmTool.tip.show("命令已发送");
    
                        let logMemo = _dmApi.user.nickname + "关闭大屏外部信号";
                        logic.setUploadLogFun(logMemo);
                    }
                })
            }
            if (_dmStore.share.signalList.length > 1) {
                for (var i = 0; i < _dmStore.share.signalList.length; i++) {
                    state.otherList.push(
                        {
                            txt: i18next.t("打开【") + _dmStore.share.signalList[i].roomName + i18next.t("】终端外部信号"),
                            action: "nodeExternalSignal",
                            signalIndex: i,
                            step: function (_index) {
                                var sendData = {
                                    type: "nodeExternalSignal",
                                    remote: _dmStore.share.signalList[_index].remote
                                }
                                socket.send.setExternalSignal(encodeURI(JSON.stringify(sendData)));
                                _dmTool.tip.show("命令已发送");

                                let logMemo = _dmApi.user.nickname + "在" + _dmStore.share.signalList[i].roomName + "下打开终端外部信号";
                                logic.setUploadLogFun(logMemo);
                            }
                        },
                    )
                }
            }
            else {
                state.otherList.push({
                    txt: i18next.t("打开终端外部信号"),
                    action: "nodeExternalSignal",
                    signalIndex: 0,
                    step: function () {
                        var sendData = {
                            type: "nodeExternalSignal",
                            remote: _dmStore.share.signalList[0].remote
                        }
                        socket.send.setExternalSignal(encodeURI(JSON.stringify(sendData)));
                        _dmTool.tip.show("命令已发送");

                        let logMemo = _dmApi.user.nickname + "在" + _dmStore.share.signalList[0].roomName + "下打开终端外部信号";
                        logic.setUploadLogFun(logMemo);
                    }
                })
            }

            state.otherList.push({
                txt: i18next.t("关闭终端外部信号"),
                action: "closeNodeSignal",
                signalIndex: 0,
                step: function () {
                    var sendData = {
                        type: "closeNodeSignal"
                    }
                    socket.send.setExternalSignal(encodeURI(JSON.stringify(sendData)));
                    _dmTool.tip.show("命令已发送");

                    let logMemo = _dmApi.user.nickname + "关闭终端外部信号";
                    logic.setUploadLogFun(logMemo);
                }
            })
        }
        // 更新参会人员
        _dmStore.user.getMeetUserSCcco(function () {
            /** 数据初始化 */
            view.dataFun({
                oneList: state.stepList,
                twoList: state.controlList,
                otherList: state.otherList
            });
        })

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })

        /** 功能点击 */
        view.on("oneClick", function (args) {
            let infoText = i18next.t("确认切换到指定流程页面？");
            // 是否在同屏协同上大屏中
            if (_dmStore.share.get.bigscreen.status || _dmStore.share.get.same.status || _dmStore.share.get.syn.status) {
                infoText = i18next.t("确认切换到指定流程页面？将会关闭同屏、协同、上大屏");
            }
            _dmTool.alertBox.show({
                type: "info",
                txt: infoText,
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "default",
                    fun: async function () {
                        _dmTool.tip.show("命令已发送");
                        var sendData = {}
                        sendData.moduleName = args.moduleName;
                        sendData.user = _dmApi.user.id;
                        var isGoPage = true;

                        if (args.moduleName == 'XHYM') {
                            // 休会 || 取消休会
                            if (!_dmStore.share.isAdjourn) {
                                _dmStore.share.isAdjourn = true;
                                sendData.status = true;
                            }
                            else {
                                _dmStore.share.isAdjourn = false;
                                sendData.status = false;
                            }
                            view.setBtnText();
                        }
                        else if (args.moduleName == 'HYY') {
                            if (!_dmStore.share.isWelcome) {
                                _dmStore.share.isWelcome = true;
                                sendData.status = true;
                            }
                            else {
                                _dmStore.share.isWelcome = false;
                                sendData.status = false;
                            }
                            view.setBtnText();
                            isGoPage = true;
                            // // 预开始，修改会议状态
                            // await _dmStore.meeting.nowmeeting.setMeetingStatus(_dmStore.meeting.nowmeeting.id, dm.sysEnum.meetingStatus.prepare).then((res) => {
                            //     if (res.code == 0) {

                            //     } else {
                            //         _dmTool.tip.show(res.msg);
                            //         isGoPage = false;
                            //     }
                            // })
                        }
                        if (isGoPage) {
                            socket.send.sendFun(encodeURI(JSON.stringify(sendData)));

                            // 隐藏文件
                            _dmStore.file.hideAllFile();
                            // 重置同屏、协同等状态
                            _dmStore.share.clearShareType();
                            // 关闭用户弹框类模块
                            _dmStore.login.closeUserModuleBox();
                            /** 关闭客户端相关功能 */
                            _dmClient.set.closeAll();
                            _dmClient.set.closeOsk();
                            state.stepList[args.index].step(true);
                        }
                    }
                }],
                isClose: true
            });

        })

        /** 控制点击 */
        view.on("twoClick", function (args) {
            var tipTxt = "";
            var activeFacilityLength = $(view.self + " .layoutNode.active").length;
            if (activeFacilityLength) {
                tipTxt = i18next.t("确认控制【指定会议室设备】进行指定操作？")
            }
            else {
                tipTxt = i18next.t("确认控制【所有会议室设备】进行指定操作？")
            }
            _dmTool.alertBox.show({
                type: "info",
                txt: tipTxt,
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "default",
                    fun: function () {
                        state.controlList[args.index].step(args);
                    }
                }],
                isClose: true
            });
        })
        /** 其他功能 */
        view.on("otherClick", function (args) {
            _dmTool.alertBox.show({
                type: "info",
                txt: i18next.t("确认通知") + args.name.replace(/\n/g, "") + i18next.t("？"),
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "default",
                    fun: function () {
                        state.otherList[args.index].step(args.signalIndex);
                    }
                }],
                isClose: true
            });

        }),

        logic.getIsHadVoicePickup();
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /** 获取当前会议室的布局内容以及数据 */
    getLayoutFunCcco(roomNo, callback) {
        _dmApi.config.getRoomNodeLayout(roomNo).then((_data) => {
            _dmApi.config.getRoomNodes(roomNo).then(nodeList => {
                if (callback) {
                    callback(_data, nodeList)
                }
            })
        })
    },

    /** 控制终端设备升降停 */
    nodeControlFunCcco(type, callback) {
        var roomNos = [];
        var nodeIds = [];

        if ($(view.self + " .layoutNode.active").length) {
            $(view.self + " .layoutNode.active").each(function (index, item) {
                nodeIds.push($(item).attr("data-nodeid"));
            })
            roomNos.push($(view.self + " .roomItem li.active").attr("data-roomNo"));
        } else {
            roomNos = _dmStore.meeting.nowmeeting.roomNos;
        }

        var params = {
            /** 获取当前要求设备改变的状态 */
            action: type,
            /** 获取当前会议的roomNo */
            roomNos: roomNos,
            /** 获取所有的终端设备id */
            nodeIds: nodeIds
        }
        // 发送关机websocket命令  下降也发送关机命令和后台保持一致
        if (type == "power_off" || type == "decline") {
            /** 通知他人关机 */
            var data = {
                type: "power_off",
                roomNos: roomNos,
                nodeIds: nodeIds,
            }
            socket.send.nodeShutDownFun(data)
        }

        _dmStore.meeting.nowmeeting.nodeControl(params).then(() => {
            if (callback) {
                callback()
            }
        })

    },

    // 进入系统后隐藏下载进度条
    setHideProgressBar() {
        _dmTool.progressBar.hide();
        // 无进入系统之前
        if (!_dmStore.login.judgeSeat) {
            // 无电子白板批注数据时请求接口并下载
            if (_dmApi.user.whiteBoardImgList && _dmApi.user.whiteBoardImgList.length == 0) {
                _dmStore.file.setUserImgDownload(true, false, false);
            }
            // 无大图批注数据时请求接口并下载
            if (_dmApi.user.bigImgList && _dmApi.user.bigImgList.length == 0) {
                _dmStore.file.setUserImgDownload(false, true, false);
            }
        }
    },

    getIsHadVoicePickup() {
        _dmStore.meeting.nowmeeting.isHadVoicePickup({ meetingId: _dmStore.meeting.nowmeeting.id }).then(_node=>{
            view.state.isHadVoicePickup = false;
            // 没有拾音设备，主持控制中不显示语音识别开启
            if(_node.code==0 && _node.data){
                view.state.isHadVoicePickup = true;
            }
        })
    },
    // 设备控制进行操作
    setNodeOperate(operateText){
        var roomNos = [];
        var nodeIds = [];

        if ($(view.self + " .layoutNode.active").length) {
            $(view.self + " .layoutNode.active").each(function (index, item) {
                nodeIds.push($(item).attr("data-nodeid"));
            })
            roomNos.push($(view.self + " .roomItem li.active").attr("data-roomNo"));
        } else {
            roomNos = _dmStore.meeting.nowmeeting.roomNos;
        }
        let roomNames = [];
        _dmStore.meeting.nowmeeting.roomNos.map((item)=>{
            if (roomNos.indexOf(item) != -1) {
                roomNames.push(_dmStore.meeting.nowmeeting.roomNames[roomNos.indexOf(item)]);
            }
        })

        let logMemo = _dmApi.user.nickname + "控制" + (nodeIds.length >0 ? roomNames + "会议室下" + nodeIds + "设备进行" + operateText : roomNames + "会议室下所有设备进行" + operateText);
        logic.setUploadLogFun(logMemo);
    },

    // 添加上传日志
    setUploadLogFun(logMemo){
        _dmApi.user.setUploadLog({
            "logEvent": _dmApi.config.enums.logEventType?.other,
            "logLevel": _dmApi.config.enums.logLevelType?.info,
            "logTitle": "主持中控",
            "logMemo": logMemo,
            "sourceModule": "HOST-ZCKZ",
        })
    },
};

/** 模块通信 */
const socket = {

    listen: function () {
        /** 主持人进行页面跳转 跳转到指定的页面 */
        _dmWebsocket.on("pageChanges", function (_wsData) {
            // 已在当前页面不进行继续跳转
            if (_wsData.data.moduleName == 'HYY' && _dmStore.share.isWelcome == _wsData.data.status) {
                return;
            }
            if (_wsData.data.moduleName == 'XHYM' && _dmStore.share.isAdjourn == _wsData.data.status) {
                return;
            }
            /** 判断是否为当前人员 */
            if (_dmApi.user.id != _wsData.data.user) {
                // 关闭原文件
                _dmClient.set.wiCloseAllFiles();
                // 隐藏文件
                _dmStore.file.hideAllFile();
                // 重置同屏、协同等状态
                _dmStore.share.clearShareType();
                // 关闭用户弹框类模块
                _dmStore.login.closeUserModuleBox();
                /** 关闭客户端相关功能 */
                _dmClient.set.closeAll();
                _dmClient.set.closeOsk();

                // 用户入座了
                if (_dmApi.user.id) {

                    if (_wsData.data.moduleName == 'JRXT') {
                        dm.getModule("JRXT").then((moduleObj) => {
                            if (!moduleObj) return;
                            moduleObj.bindHandFun();
                            _dmTool.progressBar.isHideIntoBar = false;
                        })
                    }

                    // 下载中
                    if (_dmTool.progressBar.status && _wsData.data.moduleName != 'HYY' && _wsData.data.moduleName != 'JRXT') {
                        // 跳过
                        // _dmStore.downfile.progress({
                        //     progress: 100
                        // })
                    }
                    /** 主持控制方法触发 */
                    var _pageChangeObj = state.stepList.find((item) => { return item.moduleName == _wsData.data.moduleName });
                    // var _status = _wsData.data.moduleName == "XHYM" ? _wsData.data.status : _wsData.data.moduleName == "HYY" ? _wsData.data.status : '';
                    _pageChangeObj.step();
                }
            }
        });
        /** 主持人进行页面跳转 跳转到指定的页面 */
        _dmWebsocket.on("controlScreen", function (_wsData) {
            switch (_wsData.data.type) {
                // 开启同屏
                case "sameScreen": {
                    // 在线访问模式下，不支持
                    if (dm.isWebBrowse) {
                        return;
                    }
                    if (_dmTool.equipmentType.sysTypeItem == "openHarmony") {
                        _dmTool.tip.show("同屏功能不支持此设备");
                        return;
                    }
                    _dmStore.share.sameScreen.start();
                    _dmTool.tip.show("主持人让您的设备进行了同屏");
                } break;
                // 开启上大屏
                case "bigScreen": {
                    _dmStore.share.sameBigScreen.start();
                    _dmTool.tip.show("主持人让您的设备投了大屏");
                } break;
                // 取消同屏
                case "nodeCloseSameScreen": {
                    _dmStore.share.sameScreen.end();
                    _dmTool.tip.show("主持人让您的设备取消了同屏");
                } break;
                // 下大屏
                case "downScreen": {
                    _dmStore.share.sameBigScreen.end();
                    _dmTool.tip.show("主持人让您的设备撤下了大屏");
                } break;
            }
        });

        // 接收打开终端外部信号
        _dmWebsocket.on("externalSignal", function (_wsData) {
            // 在线访问模式下，不支持
            if (dm.isWebBrowse) {
                return;
            }
            // 同屏，上大屏，协同，休会，未进入系统时不可接收
            if (_dmStore.share.set.same.status || _dmStore.share.get.same.status || _dmStore.share.set.same.status || _dmStore.share.get.same.status || _dmStore.share.isAdjourn || !_dmStore.login.judgeSeat) {
                return
            }

            switch (_wsData.data.type) {
                // 开启终端外部信号
                case "nodeExternalSignal": {
                    // 关闭原文件
                    _dmClient.set.wiCloseAllFiles();
                    _dmStore.share.signal.open(_wsData.data.remote);

                } break;
                // 关闭终端外部信号
                case "closeNodeSignal": {
                    _dmStore.share.signal.close();
                } break;
            }
        });
    },

    send: {
        /** 发送命令 */
        sendFun: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("pageChanges", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
        },

        /** 发送同屏 大屏命令 控制他人 */
        controlScreenFun: function (data, userId) {
            if (userId) {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("controlScreen", data, null, _dmStore.meeting.nowmeeting.id, null, [userId], [2, 3, 4], "Allow");
            } else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("controlScreen", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
            }
        },
        // 向大屏发送控制命令
        controlBigScreenFun: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("controlScreen", data, null, _dmStore.meeting.nowmeeting.id, null, null, [4], "Allow");
        },

        /** 控制他人操作 */
        shareParagraphFun: function (params, limit) {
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

        /** 完成签到通知大屏的签到统计页面渲染内容 */
        // notifyBigScreen: function (data) {
        //     /** 大屏 */
        //     _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("signChanges", data, null, _dmStore.meeting.nowmeeting.id, null, null, [4], 'Allow');
        // },

        /** 发送统一控制命令 */
        controlFun: function (command, data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(command, data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], 'Allow');
        },

        // 关机命令
        nodeShutDownFun: function (data) {
            if (data.nodeIds.length == 0) {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeShutdown", null, data.roomNos, null, null, null, [2, 3, 4], 'Allow');
            } else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeShutdown", null, data.roomNos, null, data.nodeIds, null, [2, 3, 4], 'Allow');
            }
        },

        // 发送外部查看信号
        setExternalSignal: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("externalSignal", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3], 'Allow');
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
let moduleExport = Object.assign(state, logic, socket);
export default moduleExport;