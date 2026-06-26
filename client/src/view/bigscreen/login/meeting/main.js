/** 会议显示 会议进行中 */
let _dmApi, _dmTool, _dmStore;
 
/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "会议进行中显示会议标题",
        /** 模块标识 */
        nickTitle: "HYBT",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.login
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#meetingDiv",
    /** 数据 */
    state: {
        /** 会议名 */
        title: "-",
        /** 开会时间 */
        time: "-",
        /** 地址 */
        roomName: "",
        /** 是否开启自定义模板 */
        sysThemeCustomData: {},
        // 模板布局类型
        LayoutTemplateTypeEnum:{
            front: 1,            // 前屏
            behind: 2,           // 后屏
            big: 3,              // 大屏
            ink: 4,              // 墨水屏
            linux: 5,            // 桌牌
            navigation: 6,       // 导览屏
            wifi: 13,            // wifi墨水瓶
            wiredTablePlate: 14, // 有线墨水屏
            new_front: 16,       // 新款前屏
        },
        // 布局方案元素
        guideEnum: {
            meetingName: { value: 1, default: "会议名称" },
        },
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id="meetingDiv">
                                
                    <div id="meetingDivMain"></div>
                
                    <div id="meetingDivBottom">
                        <span id="meetingDivBottomDate"></span>
                        <span id="meetingDivBottomCompany"></span>
                    </div>

                    <div id="divMainTxtTitle"></div>
                </div>`);
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.title = obj.title;
        this.state.time = obj.time;
        this.state.roomName = obj.roomName;
        this.state.sysThemeCustomData = obj.sysThemeCustomData;
        this.showFun();
        this.eventFun();
    },
    /** 数据显示 */
    showFun: function () {
        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.domFun();
    },
    // 隐藏
    hideFun: function () {
        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        // 加延时器防止文字换行异常问题
        setTimeout(()=>{
            _dmTool.splitWord.format(this.state.title, $("#meetingDivMain")[0]);
        },500)
        setTimeout(() => {
            // 是否开启大屏换行符
            if (_dmApi.config.system.BIGSCREEN_LINEBREAK && _dmApi.config.system.BIGSCREEN_LINEBREAK.isOpen && _dmApi.config.system.BIGSCREEN_LINEBREAK.isOpen == "true") {
                // 正则替换会议名称中根据符号换行，gm是替换所有的值
                $("#meetingDivMain").html($("#meetingDivMain").text().replace(new RegExp(_dmApi.config.system.BIGSCREEN_LINEBREAK.value, "gm"), "</br>"))
            }
        }, 1050);
        if (this.state.title.length > 45) {
            $("#meetingDivMain").css({ "font-size": "3.2rem" });
        }
        $(this.self).find("#meetingDivBottomDate").html(this.state.time);
        if (this.state.roomName) {
            $(this.self).find("#meetingDivBottomCompany").html(this.state.roomName);
        }
        else {
            $(this.self).find("#meetingDivBottomCompany").hide();
        }
        
        /** 判断是否开启自定义 */
        if (this.state.sysThemeCustomData && this.state.sysThemeCustomData.templateImg) {
            let that = this;
            /** 根据后台的配置来显示对应的内容 */
            let templateImg = new Image();
            templateImg.src = dmRootPath.rootPath + that.state.sysThemeCustomData.templateImg;
            templateImg.onload = function () {
                // 计算比例
                let customWidthScale = $("body").width() / templateImg.width;
                let customHeightScale = $("body").height() / templateImg.height;
                that.state.sysThemeCustomData.schemaList[0].schemaDetailList.forEach(function (item, index) {
                    // 根据比例更改大小和位置
                    let elementWidth = Math.round(item.elementWidth * customWidthScale);
                    let elementHeight = Math.round(item.elementHeight * customHeightScale);
                    let elementTextSize = Math.round(item.elementTextSize * customWidthScale);
                    let elementPoints = item.elementPoint.split(",");
                    let elementPoint = Math.round(elementPoints[0] * customWidthScale) + "," + Math.round(elementPoints[1] * customHeightScale);
                    // 居中设置
                    let textAlign = item.elementHorizontalAlign == 1? "left": item.elementHorizontalAlign == 3? "right" : "center";
                    if (item.elementType == that.state.guideEnum.meetingName.value) {
                        // 隐藏原有
                        $(that.self).find("#meetingDivBottom").hide();
                        $(that.self).find("#meetingDivMain").hide();
                        // 设置背景图
                        $(that.self).css({
                            "background-image": "url(" + dmRootPath.rootPath + that.state.sysThemeCustomData.templateImg + ")",
                            "background-size": "100% 100%",
                        });
                        // 设置样式
                        $(that.self).find("#divMainTxtTitle").css({
                            "width": Math.abs(elementWidth - (elementPoint.split(",")[0] * 2)) + "px",
                            "height": elementHeight + "px",
                            "line-height": 1.2,
                            "position": "absolute",
                            "top": elementPoint.split(",")[1] + "px",
                            "left": elementPoint.split(",")[0] + "px",
                            "margin": 0,
                            "font-size": elementTextSize + "px",
                            "color": item.elementTextColor,
                            "display": "block",
                            "text-align": textAlign,
                            "font-family": item.fontFamilyName,
                        })
                        // 加延时器防止文字换行异常问题
                        setTimeout(() => {
                            // 设置会议名称
                            _dmTool.splitWord.format(that.state.title, $("#divMainTxtTitle")[0]);
                        }, 500);
                        setTimeout(() => {
                            // 是否开启大屏换行符
                            if (_dmApi.config.system.BIGSCREEN_LINEBREAK && _dmApi.config.system.BIGSCREEN_LINEBREAK.isOpen && _dmApi.config.system.BIGSCREEN_LINEBREAK.isOpen == "true") {
                                // 正则替换会议名称中根据符号换行，gm是替换所有的值
                                $("#divMainTxtTitle").html($("#divMainTxtTitle").text().replace(new RegExp(_dmApi.config.system.BIGSCREEN_LINEBREAK.value, "gm"), "</br>"))
                            }
                        }, 1050);
                    }
                })
            }
        }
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

        let layoutTemplateType = view.state.LayoutTemplateTypeEnum.big;
        _dmStore.meeting.nowmeeting.getLayoutTemplate(layoutTemplateType).then(()=>{
            // 遍历会议，查找会议室名称
            var meetingItem = _dmStore.meeting.nowmeeting;
            var roomNameStr = "";
            meetingItem.roomNos.forEach(roomItem => {
                _dmApi.config.rooms.forEach(configRoomItem => {
                    if (roomItem == configRoomItem.roomNo) {
                        if (roomNameStr != "") {
                            roomNameStr += ",";
                        }
                        roomNameStr += configRoomItem.name;
                    }
                })
            })

            view.init(_dom);

            let sreenTxt = _dmStore.meeting.nowmeeting.meetingName;
            let dateStr = _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.openTime, 8);
            let weekStr = _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.openTime, 9);
            let openTimeStr = _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.openTime, 3);
            let closeTimeStr = _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.closeTime, 3);
            /** 数据初始化 */
            view.dataFun({
                // 默认显示欢迎词，无欢迎词显示会议名称
                title: sreenTxt,
                time: dateStr + " " + weekStr + " " + openTimeStr + "-" + closeTimeStr,
                roomName: roomNameStr,
                sysThemeCustomData: _dmStore.meeting.nowmeeting.sysThemeCustomData,
            })
        })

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
    listen: function () { },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;