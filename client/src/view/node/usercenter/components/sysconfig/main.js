/** 系统设置 */
let _dmTool, _dmStore, _dmApi, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    // 设备信息
    info: [],
    // 设置参数
    config: []
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#sysConfig",
    /** 外层容器 */
    pSelf: null,
    // 窗体对象
    dialogObj: null,
    /** 数据 */
    state: {
        userLanguageEnum:{
            zh:{
                title: "中文",
                value: 1,
            },
            en:{
                title: "英文",
                value: 2,
            },
        },
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).html(`
                <div id="sysConfig">
                    <div class="sysConfigHeader sysConfigInfoTitle">`+ i18next.t("设备信息") + `</div>
                    <div class="sysConfigMain sysConfigInfo"></div>
                    <div class="sysConfigHeader sysConfigEditTitle">`+ i18next.t("个性化设置") + `</div>
                    <div class="sysConfigMain sysConfigEdit"></div>
                </div>
            `);
        }
    },
    /** 更新数据 */
    dataFun: function () {
        this.init(this.pSelf);
        this.showFun();
    },
    /** 显示框 */
    showFun: function () {
        $(this.self).addClass("active");
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
        if (this.dialogObj) {
            this.dialogObj.hideFun();
            this.dialogObj = null;
        }
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;

        // 设备信息
        var infoStr = '';
        for (var i = 0; i < state.info.length; i++) {
            infoStr += `
                <div class="sysConfigItem">
                    <div>`+ state.info[i].value + `</div>
                    <div>` + i18next.t(state.info[i].title) + `</div>
                </div>
            `;
        }
        $(that.self).find(".sysConfigInfo").html(infoStr);

        // 个性化设置
        var infoStr = '';
        for (var i = 0; i < state.config.length; i++) {

            let valueTxt;
            let valT = state.config[i].value;
            for (var j = 0; j < state.config[i].item.length; j++) {
                if (state.config[i].item[j].value.toString() == valT.toString()) {
                    valueTxt = state.config[i].item[j].title;
                }
            }

            infoStr += `
                <div class="sysConfigBox" data-key="`+ i + `" data-name="` + state.config[i].name + `">
                    <div>
                        <div>`+ state.config[i].title + `</div>
                        <div>` + state.config[i].txt + `</div>
                    </div>
                    <div>
                        <span>`+ valueTxt + `</span>
                    </div>
                </div>
            `;
        }
        $(that.self).find(".sysConfigEdit").html(infoStr);

        that.eventFun();
    },

    /** 加载功能按钮 */
    eventFun: function () {
        var that = this;
        // 点击
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        /** 点击配置项 */
        clickFun(".sysConfigBox", function (_this) {
            var boxName = $(_this).attr("data-name");
            var boxKey = $(_this).attr("data-key");

            if (that.dialogObj) {
                that.dialogObj.hideFun();
                that.dialogObj = null;
            }

            switch (boxName) {
                // 修改字号
                case "fontSize": {
                    let defaultSize = dm.usedSize - dm.sysSize;
                    var list = ""
                    for (var i = 0; i < state.config[boxKey].item.length; i++) {
                        list += `<li class="` + (state.config[boxKey].item[i].value == state.config[boxKey].value ? "active" : "") + `" data-value="${state.config[boxKey].item[i].value}" style="font-size:` + (defaultSize + parseInt(state.config[boxKey].item[i].value)) + `px">${state.config[boxKey].item[i].title}</li>`
                    }

                    that.dialogObj = new _dmTool.formBox(
                        "configFontSize",
                        {
                            title: state.config[boxKey].title,
                            formContent: `<ul class="fontSizeList">` + list + `</ul>`,
                            btn: [],
                            // 初始化完成回调
                            init: function () {
                                if (that.dialogObj && that.dialogObj.self) {
                                    $(that.dialogObj.self + " .fontSizeList li").each(function (index) {
                                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                                            var dataValue = Number($(this).attr("data-value"));
                                            $(this).addClass("active").siblings().removeClass("active");
                                            state.config[boxKey].value = dataValue;
                                            that.domFun();
                                            // 更新弹框样式
                                            $(that.self).find(".sysConfigBox[data-key='" + boxKey + "']").click();
                                            // 更新全局字号
                                            dm.sysSize = dataValue;
                                            dm.fontSizeFun();
                                        }))
                                    })
                                }
                            },
                            // 关闭
                            close: function () { }
                        });
                }
                    break;
                // 修改单页动画
                case "flipAnimte": {
                    var list = ""
                    for (var i = 0; i < state.config[boxKey].item.length; i++) {
                        list += `<li class="` + (state.config[boxKey].item[i].value == state.config[boxKey].value ? "active" : "") + `" data-value="${state.config[boxKey].item[i].value}">${state.config[boxKey].item[i].title}</li>`
                    }

                    that.dialogObj = new _dmTool.formBox(
                        "configFlipAnimte",
                        {
                            title: state.config[boxKey].title,
                            formContent: `<ul class="flipAnimteList">` + list + `</ul>`,
                            btn: [],
                            // 初始化完成回调
                            init: function () {
                                if (that.dialogObj && that.dialogObj.self) {
                                    $(that.dialogObj.self + " .flipAnimteList li").each(function (index) {
                                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                                            var dataValue = JSON.parse($(this).attr("data-value"));
                                            $(this).addClass("active").siblings().removeClass("active");
                                            state.config[boxKey].value = dataValue;
                                            that.domFun();
                                            // 更新全局单页动画开启
                                            dm.filePageAnimation = dataValue;
                                        }))
                                    })
                                }
                            },
                            // 关闭
                            close: function () { }
                        });
                }
                    break;
                // 修改点击动画
                case "clickAnimte": {
                    var list = ""
                    for (var i = 0; i < state.config[boxKey].item.length; i++) {
                        list += `<li class="` + (state.config[boxKey].item[i].value == state.config[boxKey].value ? "active" : "") + `" data-value="${state.config[boxKey].item[i].value}">${state.config[boxKey].item[i].title}</li>`
                    }

                    that.dialogObj = new _dmTool.formBox(
                        "configClickAnimte",
                        {
                            title: state.config[boxKey].title,
                            formContent: `<ul class="clickAnimteList">` + list + `</ul>`,
                            btn: [],
                            // 初始化完成回调
                            init: function () {
                                if (that.dialogObj && that.dialogObj.self) {
                                    $(that.dialogObj.self + " .clickAnimteList li").each(function (index) {
                                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                                            var dataValue = JSON.parse($(this).attr("data-value"));
                                            $(this).addClass("active").siblings().removeClass("active");
                                            state.config[boxKey].value = dataValue;
                                            that.domFun();
                                            // 更新点击动画开启
                                            clickAnimate.status = dataValue;
                                        }))
                                    })
                                }
                            },
                            // 关闭
                            close: function () { }
                        });
                }
                    break;
                // 切换UI主题
                case "themeChange": {
                    var list = ""
                    for (var i = 0; i < state.config[boxKey].item.length; i++) {
                        list += `
                            <li 
                                class="` + (state.config[boxKey].item[i].value == state.config[boxKey].value ? "active" : "") + `" 
                                data-value="${state.config[boxKey].item[i].value}"
                            >
                                <div class='themeBg `+ state.config[boxKey].item[i].value + `'></div>
                                <span>${state.config[boxKey].item[i].title}</span>
                            </li>`
                    }

                    that.dialogObj = new _dmTool.formBox(
                        "configThemeChange",
                        {
                            title: state.config[boxKey].title,
                            formContent: `<ul class="themeChangeList">` + list + `</ul>`,
                            btn: [],
                            // 初始化完成回调
                            init: function () {
                                if (that.dialogObj && that.dialogObj.self) {
                                    $(that.dialogObj.self + " .themeChangeList li").each(function (index) {
                                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                                            var dataValue = $(this).attr("data-value");
                                            $(this).addClass("active").siblings().removeClass("active");
                                            state.config[boxKey].value = dataValue;
                                            that.domFun();
                                            // 更新全局主题
                                            dm.sysTheme = dataValue;
                                            dm.themeFun();
                                        }))
                                    })
                                }
                            },
                            // 关闭
                            close: function () { }
                        });
                }
                    break;

                // 切换语言
                case "langChange": {
                    var list = ""
                    for (var i = 0; i < state.config[boxKey].item.length; i++) {
                        list += `<li class="` + (state.config[boxKey].item[i].value == state.config[boxKey].value ? "active" : "") + `" data-value="${state.config[boxKey].item[i].value}">${state.config[boxKey].item[i].title}</li>`
                    }

                    that.dialogObj = new _dmTool.formBox(
                        "configLangChange",
                        {
                            title: state.config[boxKey].title,
                            formContent: `<ul class="langChangeList">` + list + `</ul>`,
                            btn: [],
                            // 初始化完成回调
                            init: function () {
                                if (that.dialogObj && that.dialogObj.self) {
                                    $(that.dialogObj.self + " .langChangeList li:not(.active)").each(function (index) {
                                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                                            var _that = this;
                                            var dataTxt = $(this).text();
                                            var dataValue = $(this).attr("data-value");

                                            // 提示刷新页面
                                            _dmTool.alertBox.show({
                                                type: "info",
                                                txt: i18next.t("切换语言“") + dataTxt + i18next.t("”，需刷新页面才可生效"),
                                                btn: [{
                                                    t: "刷新",
                                                    style: "warning",
                                                    fun: function () {

                                                        // $(_that).addClass("active").siblings().removeClass("active");
                                                        // state.config[boxKey].value = dataValue;

                                                        // that.domFun();

                                                        // 切换语言
                                                        // i18next.changeLanguage(dataValue);

                                                        // 关闭窗口
                                                        // that.dialogObj.hideFun();
                                                        // that.dialogObj = null;

                                                        let userLanguage = that.state.userLanguageEnum.zh.value;
                                                        let clientType = 0;
                                                        if (dataValue == "en") {
                                                            userLanguage = that.state.userLanguageEnum.en.value;
                                                            clientType = 1;
                                                        }
                                                        _dmApi.user.setEditUser({ "userLanguage": userLanguage }).then((res)=>{
                                                            if(res.code == 0){
                                                                // 设置客户端语言,0中文、1英文
                                                                _dmClient.set.setLanguage(clientType);
                                                                window.localStorage.setItem("lang", dataValue);
                                                                _dmStore.downfile.stopDownloadFile();
                                                                window.location.reload();
                                                            }
                                                        })
                                                    }
                                                }],
                                                isClose: true,
                                                onClose: function () { }
                                            })
                                        }))
                                    })
                                }
                            },
                            // 关闭
                            close: function () { }
                        });
                }
                    break;
            }
        })
    },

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

        // 设备信息
        {
            var nodeTypeFun = function () {
                switch (_dmApi.node.nodeType) {
                    case dm.sysEnum.nodeType.elevator: return i18next.t('升降器'); break;
                    case dm.sysEnum.nodeType.pad: return i18next.t('平板'); break;
                    default: return i18next.t('其他'); break;
                }
            }

            var detectOS = function() {
                const userAgent = window.navigator.userAgent.toLowerCase();
             
                // 检查Windows
                if (/windows nt 10\.0|windows 10/.test(userAgent)) {
                    return 'Windows 10';
                }
                if (/windows nt 6\.1|windows 7/.test(userAgent)) {
                    return 'Windows 7';
                }
                if (/windows nt 6\.0|windows vista/.test(userAgent)) {
                    return 'Windows Vista';
                }
                if (/windows nt 5\.1|windows xp/.test(userAgent)) {
                    return 'Windows XP';
                }
                if (/windows nt 5\.0|windows 2000/.test(userAgent) || /win32/.test(userAgent)) {
                    return 'Windows'; // 这里的"Windows"可能指的是更旧的Windows版本，或者是一个通用的Windows标识
                }
             
                // 检查Mac
                if (/macintosh|macppc|mac68k|macintel/.test(userAgent)) {
                    return 'Mac';
                }
             
                // 检查Linux
                if (/linux/.test(userAgent)) {
                    return 'Linux';
                }
             
                // 检查Android
                if (/android/.test(userAgent)) {
                    return 'Android';
                }
             
                // 检查iPad
                if (/ipad/.test(userAgent) && !/iphone/.test(userAgent)) { // 排除iPhone，只识别iPad
                    return 'iPad';
                }
             
                // 默认返回
                return 'Other';
            }

            state.info = [
                { title: "系统名称", value: dm.title },
                // { title: "操作系统", value: detectOS() },
                { title: "分辨率", value: window.innerWidth + "x" + window.innerHeight },
                { title: "设备像素比", value: window.devicePixelRatio * 100 + "%" },
                { title: "设备类型", value: nodeTypeFun() },
                { title: "MAC地址", value: _dmApi.node.mac },
                { title: "版本号", value: "V" + dm.version },
            ]
        }

        // 个性化设置
        {
            state.config = [
                {
                    name: "fontSize",
                    title: i18next.t("文字大小"),
                    value: dm.sysSize,
                    default: 0,
                    txt: i18next.t("可调整界面文字及按钮大小影响阅读体验，重启后恢复默认"),
                    item: [{ title: i18next.t("小号"), value: -2 }, { title: i18next.t("常规"), value: 0 }, { title: i18next.t("较大"), value: 2 }, { title: i18next.t("超大"), value: 4 }]
                },
                {
                    name: "themeChange",
                    title: i18next.t("UI主题"),
                    value: dm.sysTheme,
                    default: "artblue",
                    txt: i18next.t("选择个人喜欢的主题进行显示，重启后恢复默认"),
                    item: [{ title: i18next.t("蓝版"), value: "artblue" }, { title: i18next.t("红版"), value: "red" }]
                },
                {
                    name: "flipAnimte",
                    title: i18next.t("翻页动画"),
                    value: dm.filePageAnimation,
                    default: false,
                    txt: i18next.t("设置文件单页模式下的翻页动画，性能较差的设备建议关闭"),
                    item: [{ title: i18next.t("开启"), value: true }, { title: i18next.t("关闭"), value: false }]
                },
                {
                    name: "clickAnimte",
                    title: i18next.t("点击效果"),
                    value: clickAnimate.status,
                    default: false,
                    txt: i18next.t("设置屏幕点击效果是否开启，性能较差的设备建议关闭"),
                    item: [{ title: i18next.t("开启"), value: true }, { title: i18next.t("关闭"), value: false }]
                },
                {
                    name: "langChange",
                    title: i18next.t("语言"),
                    value: window.localStorage?.getItem("lang") || "zh",
                    default: "zh",
                    txt: i18next.t("选择个人习惯的系统语言进行显示，仅对当前终端生效"),
                    item: [{ title: "简体中文", value: "zh" }, { title: "English", value: "en" }]
                },
            ]
        }

        view.dataFun();
    },

    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

export default logic;