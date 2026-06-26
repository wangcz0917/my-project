/** 公共初始化方法变量 */
import { dmApi, dmWebsocket, dmTool, dmStore, dmClient } from "./load.js";
// 系统相关的描述
import sysInfo from "./sysinfo.js";
// 获取枚举值
import ConfigEnum from "../assets/js/ajaxdata/enum.js"

let _dmApi = dmApi;
let _dmWebsocket = dmWebsocket;
let _dmTool = dmTool;
let _dmStore = dmStore;
let _dmClient = dmClient;

/** 存储数据 */
const state = {

    /** 系统名称，加载登录等页面 */
    title: sysInfo.title,
    // 终端版本
    version: sysInfo.version,
    /** 是否有水印 */
    waterMark: false,
    /** 系统MAC */
    mac: "",
    /** 判断是否使用离线 */
    offline: false,
    /** 是否为第一次授权使用 用于注销时 重新获取授权等信息，为应用离线使用*/
    firstInit: true,
    // 文件单页械查看时，是否启用动画效果
    filePageAnimation: false,

    /** 加解密方案 来自会议配置 */
    // 是否加密
    isEncrypt: false,
    /** 加解密方案 是否为全局解密 否为随开随解、关闭时，删除 */
    sysEncrypt: false,
    /** ========确定主题=========== */
    isDemonstrate: true, // 是否演示模式
    sysTheme: "artblue",
    /** 进入系统 是否开启自定义模板 */
    sysThemeCustom: false,
    /** 系统主题参数，logo等 */
    configData: {
        logo: "",
        bg: "",
        theme: "b"
    },
    /** 当前选择的字号偏移量 */
    sysSize: 0,
    // 当前使用的字号值
    usedSize: 0,
    // 当前显示界面的语言
    lang: "zh",

    /** ========页面状态=========== */
    /** 弹框激活z-index */
    zIndex: 50000,
    /** 中文序号，从1下标开始 */
    cNo: [],
    /** 打开页面队列 */
    uiPageUrl: [],
    /** 主页面 */
    homePage: "YTWJ",
    // 等待客户加载，页面加载计时
    initSet: null,
    /** 模块注册后的集合，由模块自己注册 */
    module: [],
    // 计时器对象集合
    clockMap: new Map(),

    // 是否为在线方式访问页面，页面的访问方式，发布时以在线方式发布(npm run dev/build-online)
    isWebBrowse: buildEnvOnline,
    // 是否为单机版本
    isDemo:buildEnvIsDemo,
    /** ==========客户端反馈状态=========== */
    /** 当前的网络状态 是否有网络 true:在线,false:离线 */
    isOnline: true,
    /** 是否在客户端中 */
    isInClient: false,
    /** 当前使用的客户端可打开的路径 */
    clientPath: "",
    /** 客户端本地下载文件根路径 */
    clientPathData: {
        /** 客户端本地下载文件根路径 */
        path: "",
        /** 客户端本地下载文件根路径(解密临时文件路径) */
        tempPath: ""
    },
    // 是否连接触控笔，平板专用
    // hasPen: false,

    // =========效果 或 性能==========
    /** 频繁点击时间间隔，两次间隔时间，间隔最长，点击延迟最大 */
    clickDelay: 60,

    // =========后台获取参数==========
    /** 系统参数 */
    sysParam: {},
    /** 所在会议对应会议室参数 */
    meetRoomDeploy: {},
    /** 与后台对应的枚举值 */
    sysEnum: {},
    // 是否开启语音识别，用于pad端直接退出app，重连语音识别使用
    isOpenVoice: false,
    // 本地ip
    localIp: "",
    // ws注册异常延时器
    wsOnerror: null,
    // 是否开启了WIFI白名单
    isOpenWifiWhitelist:false,
}

/** 页面效果 */
const ui = {

    /**
     * 模块注册后的集合，由模块自己注册
     * @param {object} _module 模块信息
     */
    addModule: function (_module) {
        return new Promise(function (resolve, reject) {
            dm.module.push(_module);
            resolve({
                dom: "#app",
                dmApi,
                dmWebsocket,
                dmTool,
                dmStore,
                dmClient
            });
        });
    },
    /** 组件注册，返回容器及相关参数 */
    addPlugin: function () {
        return new Promise(function (resolve, reject) {
            resolve({
                dom: "#app",
                dmApi,
                dmWebsocket,
                dmTool,
                dmStore,
                dmClient
            });
        });
    },
    /** 功能初始化，用于获取公共对象 */
    pageInit: function () {
        return new Promise(function (resolve, reject) {
            resolve({
                dom: "#app",
                dmApi,
                dmWebsocket,
                dmTool,
                dmStore,
                dmClient
            });
        });
    },

    /**
     * 通过模块简称 查找模块 
     * @param {String} _name 
     */
    getModule: function (_name) {
        return new Promise(function (resolve, reject) {
            var arr_arr = null;
            if (dm.module && dm.module.length > 0) {
                for (var i = 0; i < dm.module.length; i++) {
                    var item = dm.module[i];
                    if (item.info.nickTitle == _name) {
                        arr_arr = item;
                    }
                }
            }
            if (!arr_arr) {
                console.log("模块" + _name + "未找到!");
            }
            resolve(arr_arr);
        });
    },

    // 用于查看注册成功的功能模块
    moduleList: function () {
        var arr1 = dm.module;
        var arr_arr = [];
        if (arr1 && arr1.length > 0) {
            for (var i = 0; i < arr1.length; i++) {
                var item = arr1[i];
                arr_arr.push({
                    title: item.info.title,
                    nickTitle: item.info.nickTitle
                })
            }
        }
        return arr_arr;
    },

    // 用于查看是否存在模块名重复问题
    moduleRepeat: function () {
        var arr1 = dm.module;
        var arr_arr = [];
        var arr_arr2 = [];
        if (arr1 && arr1.length > 0) {
            for (var i = 0; i < arr1.length; i++) {
                var item = arr1[i];

                let exists = arr_arr.includes(item.info.nickTitle);
                if (exists) {
                    arr_arr2.push(nickTitle);
                }
                arr_arr.push(item.info.nickTitle);
            }
        }
        return arr_arr2;
    },

    /**
     * 显示指定模块
     * @param {String} _name 简称
     * @param {Object} _data 数据传参
     */
    showModule: function (_name, _data) {
        /** 加载显示模块 */
        _dmTool.loadTip.hide();

        dm.getModule(_name).then((moduleObj) => {
            if (!moduleObj) return;

            /** 获取模块对象数据 */
            let _info = moduleObj.info;

            /** 如果无法获取模块对象数据，则直接返回 */
            if (!_info) {
                return;
            }
            /** 重定义 */
            let moduleInfo = {
                /** 模块标题 */
                title: _info.title || "",
                /** 模块标识 */
                nickTitle: _info.nickTitle || "",
                /** 展示方式 是否为浮动窗口 */
                isFloat: _info.isFloat || false,
                /** 是否全屏最大化 不显示菜单功能 */
                isMax: _info.isMax || false,
                /** 非浮动窗口 判断是否显示外部logo */
                isLogo: _info.isLogo || false,
                /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
                pageType: _info.pageType || jsEnum.page.module,
            };

            // 执行终端页面
            dm.showModuleView(_name, _data, moduleInfo, moduleObj);
        });

    },

    /**
     * 隐藏功能模块
     * @param {String} _name 简称
     * @param {Boolean} _destroy 是否销毁
     */
    hideModule: function (_name, _destroy) {
        dm.getModule(_name).then((moduleObj) => {
            if (!moduleObj) return;
            moduleObj.hide(_destroy);
        });
    },

    /** 主题更新 */
    themeFun: function () {
        $("body").removeClass("black red artblue").addClass(dm.sysTheme);
        dm.fontSizeFun();
        dm.themeFunView();
    },

    /**
     * 页面访问顺序集合，当前所在页面及对应对象
     * @param {简拼} iconName
     * @param {类型} bStatus(是否记录 false初始,true下一步)
     * @param {参数} args 
     */
    nowPageFun: function (iconName, bStatus, args) {
        var args = args || {};
        if (bStatus) {
            if (dm.uiPageUrl.length > 1) {
                if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == iconName) {
                    /** 打开相同页面时，更新参数 */
                    dm.uiPageUrl[dm.uiPageUrl.length - 1].args = args;
                } else {
                    dm.uiPageUrl.push({ name: iconName, args: args });
                }
            } else {
                dm.uiPageUrl.push({ name: iconName, args: args });
            }
        } else {
            /** 重置 */
            dm.uiPageUrl = [{ name: iconName, args: args }];
        }
    },
    // 清空页面访问顺序
    clearPageUrl: function () {
        dm.uiPageUrl = [];
    },

    /** 返回页面时 */
    backPageFun: function () {
        var uArray = dm.uiPageUrl;
        if (uArray.length) {
            for (var i = 0; i < uArray.length; i++) {
                // 议题文件页默认不销毁
                if (uArray[i].name != "YTWJ") {
                    dm.hideModule(uArray[i].name, true);
                }
            }
        }
        dm.showModule(dm.homePage, {});
    },
    /** 置顶 */
    stickFun: function (self, type) {
        if (type != "no") {
            dm.zIndex++;
            self.css({ "z-index": dm.zIndex });
        } else {
            self.css({ "z-index": "-1" });
        }
    },
    /**
     * 展开闭合 议题、投票、切换会议等
     * @param {*} obj 操作dom对象
     * @param {*} i 打开项的下标
     * @param {*} t 是否会初始化，打开第一个
     */
    listClickFun: function (obj, i, t) {
        let _listClickFun = $.throttle(300, function () {
            var self = obj;

            function scrollActiveDomInView(el, isMove) {

                var pDiv = self.find(".listpageMain");
                if (pDiv.length && el.parent() > 0) {
                    var pT = pDiv.scrollTop();
                    var poT = pDiv.eq(0).offset().top;
                    var coT = el.parent().offset().top;
                    var marT = el.parent().css("marginTop").replace('px', '');
                    pDiv.animate({
                        scrollTop: parseInt(pT + coT - poT - marT + 1)
                    }, {
                        duration: isMove ? 500 : 0,
                        complete: function () { }
                    }).unbind("touchmove mousedown mousemove").bind("touchmove mousedown mousemove", function () {
                        /** 是否有手指接触列表 */
                        pDiv.stop().unbind("touchmove mousedown mousemove");
                    });
                }
            }

            /** 初始化加载，默认展开第一个，闭合其他 */
            if (t) {
                self.find(".itemLiTop").eq(i).parent().addClass("active");
                self.find(".itemLiMainF").css({ "display": "none" });
                self.find(".itemLiMainF").eq(i).css({ "display": "block" });
                scrollActiveDomInView(self.find(".itemLiMainF").eq(i));
            }
            else {
                var pObj = self.find(".itemLiTop").eq(i).parent();
                var fObj = self.find(".itemLiMainF");
                /** 记录当前展开状态 */
                var _nowStatus = false;
                if (pObj.hasClass("active")) {
                    _nowStatus = true;
                }
                self.find(".itemLi").each(function (j) {
                    /** 当前并未打开 */
                    if (!_nowStatus && j == i) {
                        pObj.addClass("active");
                        /** 动画体验效果处理 */
                        var _domHeight = fObj.eq(i).css('height', 'auto').height();

                        scrollActiveDomInView(fObj.eq(i));

                        fObj.eq(i).slideDown({
                            duration: Math.min(_domHeight, 500),
                            complete: function () {
                                scrollActiveDomInView(fObj.eq(i), true);
                            }
                        });

                    } else {
                        $(this).removeClass("active");
                        /** 动画体验效果处理 */
                        fObj.parent().not(".active").children(".itemLiMainF").slideUp(0);
                        scrollActiveDomInView(fObj.eq(i));
                    }
                });
            }
        });
        _listClickFun();
    },

    /** 全局字号调整 */
    fontSizeFun: function () {
        /** 计算字号 */
        let _bodyDom = $("body");
        let wT = _bodyDom.width();
        let fontsT = 27;
        for (let i = 0; i <= 13; i++) {
            if (wT <= 800 + 100 * i) {
                fontsT = 10 + i * 1.35;
                break;
            } else { }
        }
        if (wT > _bodyDom.height()) {
            /** 横屏情况下 */
            dm.usedSize = parseInt(fontsT * 10) / 10 + 0.5 + dm.sysSize;
        }
        else {
            /** 竖屏情况下 */
            dm.usedSize = parseInt(fontsT * 10) / 10 + 5 + dm.sysSize;
        }
        console.log("字号大小发生变化：", dm.usedSize)
        $("html,body").css({ "font-size": dm.usedSize + "px" });
    },

    /** 消息提示框 */
    news: function (obj) {
        if (_dmApi.node.nodeType == dm.sysEnum.nodeType.elevator) {
            /** 数据初始化 */
            _dmTool.news.show(obj);
        } else if (_dmApi.node.nodeType == dm.sysEnum.nodeType.pad) {
            _dmTool.tipInfo.show("info", obj.title + " - " + obj.txt, obj.type);
        }
    },

    /** 网络状态 */
    lanStatus: function (e, isWbs) {
        // 开启单机模式下
        if (_dmStore.demo && _dmStore.demo.isFinish) return;
        // 已改变网络状态之后，再次触发时不在次执行
        if (dm.isOnline === e) {
            return;
        }
        // 当前是单机模式
        if(dm.offline){
            dm.isOnline=false
            e=false;
            console.log("当前为单机模式，网络状态：", false);
        }
        

        if (e) {
            /** 当网络连接的时候触发一次事件 */
            if (!dm.isOnline) {
                // 暂时去除网络提示
                // _dmTool.tip.show("网络已重连！");
                // 门牌，网络恢复时，刷新页面
                if (_dmApi.node.nodeType == dm.sysEnum.nodeType.doorPlate || _dmApi.node.nodeType == dm.sysEnum.nodeType.waitScreen) {
                    _dmClient.set.StopPlayVideo()
                    window.location.reload();
                } else {
                    /** 显示提示框   暂时去除网络提示*/
                    // dm.news({
                    //     type: "LWZT",
                    //     title: "网络状态",
                    //     txt: "网络已连接，数据异常时请点击刷新",
                    //     time: _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 7) + " " + _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 3)
                    // })
                }
            }
            dm.isOnline = true;
            console.log("网络状态：", true);

            // 排除初始化时的加载
            if (_dmApi.node.nodeType) {
                console.log("websocket重连...")
                _dmWebsocket._commSocket.networkInit()
            }

            // 网络正常后，检测是否有需要保存的批注数据
            if (_dmStore.tempStorage) {
                _dmStore.tempStorage.tipBox();
            }

            // 如果开启wifi白名单，并且连上网络之后，重新获取人员登录
            if (dm.isOpenWifiWhitelist) {
                _dmStore.login.init(true);
            }
            
            // 在线后通知客户端进行刷新前屏，防止前屏图片不会更新
            try {
                _dmClient.set.refreshFront();
            } catch (error) {

            }
        } else {
            /** 当断开的时候触发一次事件 */
            if (dm.isOnline) {
                // _dmTool.tipInfo.show("warning", "网络已断开！");
                // _dmTool.tip.show("网络已断开("+ (isWbs?'ws':'http') +")，当前处于离线模式");
            }
            dm.isOnline = false;
            console.log("网络状态：", (isWbs ? 'ws' : 'http'), false);
        }

        if (_dmApi.user && _dmApi.user.setUploadLog && dm.sysEnum.nodeType) {
            _dmApi.user.setUploadLog({ isReturnData: true, isOnline: dm.isOnline });
        }
        dm.lanStatusView();
    },
    /** 生成中文序号 */
    posNoFun: function () {

        var nT = ["", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十"];
        for (var i = 1; i < 100; i++) {
            if (dm.isZhLang()) {
                var nP = parseInt(i / 10);
                if (i < 10) {
                    dm.cNo[i] = nT[i];
                } else {
                    if (nP == 1) {
                        dm.cNo[i] = nT[nP - 1] + "十" + nT[i - 10 * nP];
                    } else {
                        dm.cNo[i] = nT[nP] + "十" + nT[i - 10 * nP];
                    }
                }
            } else {
                dm.cNo[i] = i;
            }
        }
    },
    /** 文件大小转换B */
    sizeFormat: function (e) {
        var sizeP = "";
        var p1 = parseInt(e * 100 / 1024) / 100;
        var p2 = parseInt(p1 * 100 / 1024) / 100;
        var p3 = parseInt(p2 * 100 / 1024) / 100;
        if (e < 1024) {
            sizeP = e + "B";
        } else if (p1 < 1024) {
            sizeP = p1 + "KB";
        } else if (p2 < 1024) {
            sizeP = p2 + "MB";
        } else {
            sizeP = p3 + "GB";
        }
        return sizeP;
    },
    // 判断用户头像是否存在，不存在用默认图
    userImg: function (url) {
        var _url = dmRootPath.rootPath + url;
        try {
            let xmlHttp = new XMLHttpRequest();
            xmlHttp.open('GET', _url, false); // 同步请求  
            xmlHttp.send();
            if (xmlHttp.status !== 404) {
                return _url;
            }
            else {
                return '../assets/theme/' + dm.sysTheme + '/man.png';
            }
        } catch (e) {
            return './static/images/theme/' + dm.sysTheme + '/man.png';
        }
    },

    // 是否为中文
    isZhLang: function () {
        return dm.lang == "zh";
    }
};

/** 业务 接口调用、方法跳转页面等 */
const logic = {
    /** 初始化 */
    init: function () {
        // 在配置单机版本中的无logo
        dm.isDemoNoLogo();
        console.log(buildEnvIsDemo)
        // 默认主题、字号
        dm.themeFun();

        // 初始页面模块加载
        dm.initLoad();

        /** 触摸屏显示延迟问题 */
        _dmTool.FastClick.attach(document.body);

        /** 初始化公用方法 */
        dm.posNoFun();

        /** 获取服务器时间 8分钟重新需取一次，重计时 */
        {
            // 默认初始化时间并开始计时
            _dmTool.timeStatus.init(new Date());
            _dmTool.timeStatus.timeFun();

            var _time = new Date().getTime();
            var getTimeAgain = function () {
                setTimeout(function () {
                    const _now = new Date().getTime();
                    if (_now - _time > 480000) { // 8分钟  
                        _time = _now;
                        logic.getServerTime();
                    }
                    getTimeAgain();
                }, 15000);
            }
            getTimeAgain();

            // 监听网页是否最小化，处理时间异常问题
            document.addEventListener("visibilitychange", function () {
                if (document.hidden) {
                    // console.log("页面现在对用户不可见");
                } else {
                    // console.log("页面现在对用户可见");
                    logic.getServerTime();
                }
            });
        }

        // 界面加载完成，通知客户端-国产化
        setTimeout(function () {
            _dmClient.set.sysLoaded();
        }, 300);

        // 欢迎页展示
        _dmTool.initLoadingPage.show();
        _dmTool.initLoadingPage.update(i18next.t("正在检查运行环境"));

        // 获取地址栏参数
        dm.mac = dm.getUrlParam("mac") || "Empty";
        // 已在客户端中时，不进行调用初始化加载业务
        if (!dm.isInClient) {
            /** 加载初始化业务 */
            dm.initSet = setTimeout(function () {
                /** 请求后台进行数据的授权 */
                dm.getDataConnect(true);
            }, 5000);
        }

        // 国产设备中不去url地址后获取mac地址、配置参数 而且自动向客户端调用方法请求，安卓鸿蒙是主动执行，不用在此触发
        if (_dmTool.equipmentType.sysType != 'az' && _dmTool.equipmentType.sysType != 'harmony' && _dmClient.set.getClientConst) {
            // 延迟触发，国产化web ws通信慢的问题
            setTimeout(function () {
                _dmClient.set.getClientConst()
            }, 800);
        }

        // 通过系统重置全局变量
        if (_dmTool.equipmentType.sysType == 'az' || _dmTool.equipmentType.sysType == 'harmony') {
            dm.filePageAnimation = true;
        }
        else {
            dm.filePageAnimation = false;
        }

        // 禁止缩放
        logic.disableZoom();

    },
     // 判断是否是单机版本 并且无logo配置
    isDemoNoLogo: function () {
        if(isHideLogo && dm.isDemo){
            $("body").addClass("hideLogo");
        }else{
            $("body").removeClass("hideLogo");
        }
    },
    // 获取服务器时间
    getServerTime: function () {
        dm.systemTimeFunCcco(function () {
            _dmTool.timeStatus.timeFun();
        });
    },

    /**
     * 请求后台进行数据的授权
     * @param {*} _isCheck 是否检测网络
     * @param {*} callback 
     */
    getDataConnect: function (_isCheck, callback) {
        // 清空接口请求队列
        dm.destroyAjax();

        // 门牌端去除客户端加载页
        if (buildEnvType == "doorplate" || buildEnvType == 'waitscreen') {
            try {
                _dmClient.set.setShowMainPage();
            } catch (e) {
                console.log("setShowMainPage未定义")
            }
        }

        _dmTool.initLoadingPage.update(i18next.t("正在尝试连接服务器"));

        if (dm.firstInit) {
            console.log("准备工作完毕，mac:" + dm.mac,dm.isDemo)
        }

        /** 检测客户端网络 */
        var checkLan = function (__isCheck) {

            try {
                clearTimeout(dm.initSet);
            } catch (e) { }

            console.log("检测客户端网络")
            if (dm.isInClient) {
                console.log("dm.isInClient", dm.isInClient, __isCheck, dm.isOnline)
                if (__isCheck && dm.isOnline) {
                    _dmClient.set.checkNetWork(function (_isOnline) {
                        console.log("检测网络状态为:" + _isOnline);
                        _dmClient.get.onlineStatus(_isOnline);
                        intoGetApiFun();
                    })
                    // 国产化设备没有网络回调，单独调用
                    if (_dmTool.equipmentType.sysType == 'gc' || _dmTool.equipmentType.sysType == 'winqt') {
                        intoGetApiFun();
                    }
                }
                else {
                    intoGetApiFun();
                }
            }
            else {
                intoGetApiFun();
            }
        }
        // 网络验证后，进入正式接口调用
        var intoGetApiFun = function () {

            /** 获取全局的枚举用来控制内容 */
            _dmApi.config.getEnums()
                .then((enums) => {

                    // 返回接口异常，重新检测
                    if (!enums) {
                        setTimeout(() => {
                            checkLan(true);
                        }, 3000);
                        return;
                    }

                    dm.sysEnum = enums;

                    _dmTool.initLoadingPage.update(i18next.t("获取系统配置信息中"));

                    /** 系统参数配置项接口 */
                    _dmApi.config.getSystem()
                        .then((_sys_config) => {
                            dm.sysParam = _sys_config;

                            {
                                // 授权类型
                                var _nodeType = dm.sysEnum.nodeType.elevator;
                                // 是否为门牌
                                if (buildEnvType == "doorplate") {
                                    _nodeType = dm.sysEnum.nodeType.doorPlate;
                                }
                                // 是否为大屏
                                else if (buildEnvType == "bigscreen") {
                                    _nodeType = dm.sysEnum.nodeType.bigScreen;
                                } else if (buildEnvType == "waitscreen") {
                                    _nodeType = dm.sysEnum.nodeType.waitScreen;
                                }
                                else {
                                    // 终端类型
                                    switch (_dmTool.equipmentType.sysType) {
                                        case "ios":
                                        case "az":
                                        case "harmony":
                                            _nodeType = dm.sysEnum.nodeType.pad;
                                            break;
                                        // 国产
                                        case "gc":
                                            _nodeType = dm.sysEnum.nodeType.elevator;
                                            break;
                                        case "win":
                                        case "winqt":
                                        default:
                                            _nodeType = dm.sysEnum.nodeType.elevator;
                                            break;
                                    }
                                }

                                _dmTool.initLoadingPage.update(i18next.t("验证终端授权中"));
                                /** 获取授权auth_code */
                                _dmApi.getNode(dm.mac)
                                    // 申请授权
                                    .auth(_nodeType)
                                    .then(function (res) {
                                        if (res) {

                                            /** 终端已授权 */
                                            if (res.code == 0) {

                                                /** 根据后台终端授权，判断类型及是否能够正常运行 */
                                                {
                                                    let sysType = '';
                                                    switch (_dmApi.node.nodeType) {
                                                        // 大屏
                                                        case dm.sysEnum.nodeType.bigScreen: {
                                                            sysType = "bigscreen";
                                                        }
                                                            break;
                                                        // 升降器
                                                        case dm.sysEnum.nodeType.elevator: {
                                                            sysType = "node";
                                                        }
                                                            break;
                                                        // 平板
                                                        case dm.sysEnum.nodeType.pad: {
                                                            sysType = "node";
                                                            // 切换任务栏样式
                                                            _dmTool.taskbar.isBar = false;
                                                        }
                                                            break;
                                                        // 门牌
                                                        case dm.sysEnum.nodeType.doorPlate: {
                                                            sysType = "doorplate";
                                                        }
                                                            break;
                                                        // 侯会屏
                                                        case dm.sysEnum.nodeType.waitScreen: {
                                                            sysType = "waitscreen";
                                                        }
                                                            break;
                                                        // 候会屏 
                                                        case dm.sysEnum.nodeType.guide:
                                                            sysType = "guidescreen";
                                                            break;
                                                        case dm.sysEnum.nodeType.huikong:
                                                        // case dm.sysEnum.nodeType.inkScreen:
                                                        // case dm.sysEnum.nodeType.liftStraw:
                                                        // case dm.sysEnum.nodeType.liftTablePlate:
                                                        // case dm.sysEnum.nodeType.linuxTablePlate:
                                                        // case dm.sysEnum.nodeType.tablePlate:
                                                        // case dm.sysEnum.nodeType.television:
                                                        // case dm.sysEnum.nodeType.wifiTablePlate:
                                                        // 其他
                                                        default: {
                                                            sysType = "other";
                                                        }
                                                            break;
                                                    }

                                                    console.log("当前终端类型：" + _dmTool.equipmentType.sysType + ",操作系统：" + _dmTool.equipmentType.sysTypeItem + ", 授权终端为：" + sysType + ",当前运行包：" + buildEnvType);
                                                    // 判断后台授权终端类型与构建的运行包类型进行比较
                                                    if (sysType != buildEnvType && buildEnvType != "waitscreen") {

                                                        _dmTool.alertBox.show({
                                                            type: "warning",
                                                            txt: i18next.t("终端授权与资料包不匹配！")
                                                        });
                                                        return
                                                    }
                                                    else {
                                                        // _dmTool.tip.show("当前系统：" + _dmTool.equipmentType.sysType + ", 授权终端为：" + sysType + ",当前运行包：" + buildEnvType);
                                                    }
                                                }

                                                _dmTool.initLoadingPage.update(i18next.t("获取系统配置信息中"));

                                                if (_dmApi.config.system.websocket) {
                                                    console.log("判断授权后，第一次websocket连接");
                                                    _dmWebsocket.webkitLoad(null);
                                                }
                                                else {
                                                    console.error("错误:未获得WEBSOCKET地址！");
                                                }
                                                // 获取租户配置参数
                                                logic.getTenantConfig(null, function () {
                                                    // 获取文件格式 
                                                    dmApi.config.getFileFormat();

                                                    // 获取所有呼叫定义
                                                    dmApi.config.getShoutList();

                                                    // 获取语音识别websocket
                                                    _dmApi.node.getVoiceWs();
                                                    // 正常运行时，获取一次服务器时间
                                                    logic.getServerTime();


                                                    // 刷新前屏图片
                                                    _dmClient.set.refreshFront();
                                                    // 注销 离座等情况下，二次验证时，为了离线时使用，重新获取授权信息
                                                    if (dm.firstInit) {
                                                        _dmTool.initLoadingPage.update(i18next.t("开始获取会议信息"));
                                                        /** 初始进行登录流程 */
                                                        if (buildEnvType == "waitscreen") {
                                                            _dmStore.login.init(res.data.roomNos);
                                                        } else {
                                                            _dmStore.login.init(true);
                                                        }

                                                    }
                                                    else {
                                                        _dmTool.loadTip.hide();
                                                        if (callback) {
                                                            callback();
                                                        }
                                                    }

                                                    dm.lanStatusView();
                                                });
                                            }
                                            // 等待授权
                                            else {
                                                /** 加载状态 */
                                                _dmTool.loadTip.show(i18next.t(res.msg) + "...<br>" + i18next.t("终端码：") + dm.mac, true);

                                                var nodeIp;
                                                var nodeType = _nodeType;
                                                var nodeSystemType = dm.sysEnum.nodeSystemEnum.WINDOWS;
                                                // 终端操作系统类型
                                                switch (_dmTool.equipmentType.sysTypeItem) {
                                                    case "harmony":
                                                    case "harmonyOS":
                                                    case "openHarmony":
                                                        nodeSystemType = dm.sysEnum.nodeSystemEnum.HARMONY_OS;
                                                        break;
                                                    case "android":
                                                        nodeSystemType = dm.sysEnum.nodeSystemEnum.ANDROID;
                                                        break;
                                                    case "gc":
                                                        nodeSystemType = dm.sysEnum.nodeSystemEnum.KYLIN_OS;
                                                        break;
                                                    case "winqt":
                                                    case "win":
                                                        nodeSystemType = dm.sysEnum.nodeSystemEnum.WINDOWS;
                                                        break;
                                                }

                                                /** 一个会议室都没有授权开始请求授权 */
                                                _dmApi.node.apply(nodeIp, nodeType, nodeSystemType).then(function (res) {
                                                    if (res.code == 0) {
                                                        if (_dmApi.config.system.websocket) {
                                                            console.log("判断授权后，第一次websocket连接");
                                                            _dmWebsocket.webkitLoad(null);
                                                        }
                                                        else {
                                                            console.error("错误:未获得WEBSOCKET地址！");
                                                        }
                                                        _dmTool.loadTip.show(i18next.t(res.msg) + "...<br>" + i18next.t("终端码：") + dm.mac, true);
                                                    }
                                                });
                                            }
                                            
                                            logic.getWithNetwork();

                                            if (dm.isInClient) {
                                                try {
                                                    // 向客户端发送解密临时文件清除方法
                                                    _dmClient.set.setDecryptStatus(_dmStore.decrypt.EncryptEnum.Clear);
                                                } catch (error) {
                                                    
                                                }
                                            }
                                        }
                                    });
                            }

                            // 获取本机IP
                            logic.getLocalIP();
                        })

                })
        }
        checkLan(_isCheck);
    },

    /** 获取服务器的服务器的时间 */
    systemTimeFunCcco(callback) {
        /** 服务器的时间 */
        _dmApi.config.getSystemTime().then(function (_time) {
            /** 获取时间，开始计时 */
            _dmTool.timeStatus.init(new Date(_time));

            _dmClient.set.setTime(_time);

            if (callback) {
                callback()
            }

        }).catch(() => {
            // 接口无法获取时，取本地时间
            _dmTool.timeStatus.init(new Date());

            if (callback) {
                callback()
            }

        });
    },

    /** 通过枚举以及获取的内容来获取当前设备的类型 */
    seekFacilityType: function (nodeType) {

        switch (nodeType) {
            /** 设备为大屏 */
            case dm.sysEnum.nodeType.bigScreen: {
                /** 升降机大屏 */
                nodeType = dm.sysEnum.clientType.ELEVATOR_BIG_SCREEN;
                break;
            }
            /** 设备为门牌 */
            case dm.sysEnum.nodeType.doorPlate: {
                /** 门牌 */
                nodeType = dm.sysEnum.clientType.DOORPLATE;
                break;
            }
            /** 设备为升降机 */
            case dm.sysEnum.nodeType.elevator: {
                /** 升降机 */
                nodeType = dm.sysEnum.clientType.ELEVATOR;
                break;
            }
            /** 设备为导览屏 */
            case dm.sysEnum.nodeType.guide: {
                /** 导览屏 */
                nodeType = dm.sysEnum.clientType.GUIDE;
                break;
            }
            /** 设备为PAD */
            case dm.sysEnum.nodeType.pad: {
                /** PAD */
                nodeType = dm.sysEnum.clientType.PAD;
                break;
            }
        }

        return nodeType;

    },

    /** 通过功能昵称查所有功能集合中的对象 */
    searchPage: function (nm) {

        /** 通过功能昵称查指定功能集合中的对象 */
        var searchdmViewIcon = function (arr1, nm) {
            var arr_arr = [];
            if (arr1 && arr1.length > 0) {
                for (var i = 0; i < arr1.length; i++) {
                    var item = arr1[i];
                    if (item.name == nm) {
                        arr_arr.push(item);
                    }
                }
            }
            return arr_arr;
        };

        var strTemp = searchdmViewIcon(dm.icon, nm);
        return strTemp;
    },

    /** 页面刷新 以及关闭部分客户端功能 */
    refresh(isDelFile) {
        console.log("页面刷新");
        // 停止下载文件
        if (_dmStore.downfile && _dmStore.downfile.stopDownloadFile) {
            _dmStore.login.cancelUserAction();
            _dmStore.downfile.stopDownloadFile();

            try {
                _dmClient.set.StopPlayVideo() // 停止视频播放
            } catch (error) {
                
            }
            // 删除下载的文件
            if (_dmStore.meeting.nowmeeting && _dmStore.meeting.nowmeeting.id && (isDelFile || _dmApi.user.loginType == _dmApi.config.enums.loginType.seating)) {
                _dmClient.set.deleteDirectory("/" + _dmStore.meeting.nowmeeting.id + "/");
            }
            // 刷新前屏图片
            _dmClient.set.refreshFront();
        }
        window.location.reload();
    },

    /** 获取地址栏参数 */
    getUrlParam: function (name) {
        console.log("获取地址栏参数", window.location);
        // 单机版本固定mac地址用于后续离线请求产生 isWebBrowse
        if(dm.isDemo && name=="mac"){
            return 'Empty'
        }
        var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)");
        var r = window.location.search.substr(1).match(reg);
        if (r != null) return decodeURIComponent(r[2]); return null;
    },

    // 获取租户配置
    getTenantConfig: function (_wsData, callBack) {
        // 获取租户配置
        _dmApi.config.getConfig(_dmApi.node.tenantId, ConfigEnum.CompanyEnum).then((__data) => {
            __data.forEach(item => {
                if (item) {
                    var _value = item.configValue;
                    try {
                        _value = JSON.parse(item.configValue);
                    } catch (e) { }
                    _dmApi.config.tenantSystem[item.configNo] = _value;
                }
            });

            if (callBack) {
                callBack();
            }

            // 设置壁纸、屏保、定时开关机配置
            if (window.dmPadControl) {
                window.dmPadControl.hmRoomSettingUtil.setPadControl(_wsData, __data);
            }

        })
    },
    // 设置非进行中会议时是否展示某按钮
    getIsProgressMeeting(isShowTip, topicId) {
        if (dmStore.meeting.nowmeeting.status != dmApi.config.enums.meetingStatus.progress) {
            if (isShowTip) {
                _dmTool.tip.show("只有进行中的会议才能进行本次操作");
            }
            return true
        } else if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic" && topicId) {
            let isReturn = false;
            // 是否有这个议题id
            let isTopicId = false;
            _dmStore.meeting.nowmeeting.topics.map((item) => {
                if (item.id == topicId && item.status != _dmApi.config.enums.topicStatus.progress) {
                    if (isShowTip) {
                        _dmTool.tip.show("只有进行中的议题才能进行本次操作");
                        isReturn = true;
                    }
                }
                if (item.id == topicId) {
                    isTopicId = true;
                }
            })
            return isTopicId ? isReturn ? true : false : true;
        }
    },

    // 删除非大屏的会议名称中的大屏换行符
    deleteBigScreenLineBreak(_meetingList) {
        if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen && _meetingList && _meetingList.length > 0) {
            _meetingList.map((item) => {
                // 是否开启大屏换行符
                if (_dmApi.config.system.BIGSCREEN_LINEBREAK && _dmApi.config.system.BIGSCREEN_LINEBREAK.isOpen && _dmApi.config.system.BIGSCREEN_LINEBREAK.isOpen == "true") {
                    // 正则替换会议名称中根据符号换行，gm是替换所有的值
                    if (item.meetingName) {
                        item.meetingName = item.meetingName.replace(new RegExp(_dmApi.config.system.BIGSCREEN_LINEBREAK.value, "gm"), "")
                    } else if (item.relationName) {
                        item.relationName = item.relationName.replace(new RegExp(_dmApi.config.system.BIGSCREEN_LINEBREAK.value, "gm"), "")
                    }
                }
            })
        }
    },

    // 根据传入的人员密级
    setlevelUserName: function (optionValue, type) {
        var optionName = "";
        if (_dmApi.config.system['SYSTEM_LEVEL_SWITCH'] && _dmApi.config.system['USER_LEVEL_CONFIG'].levelConfigOptinosList.length > 0) {
            _dmApi.config.system['USER_LEVEL_CONFIG'].levelConfigOptinosList.map((item) => {
                if (item.optionValue == optionValue) {
                    if (type) {
                        optionName = item.optionName;
                    } else {
                        optionName = "（" + item.optionName + "）";
                    }
                }
            })
        }
        return optionName;
    },

    // 根据传入的会议密级
    setlevelMeetingName: function (optionValue, type,meetingName) {
        var optionName = "";
        if (_dmApi.config.system['SYSTEM_LEVEL_SWITCH'] && _dmApi.config.system['MEETING_LEVEL_CONFIG'].levelConfigOptinosList.length > 0) {
            _dmApi.config.system['MEETING_LEVEL_CONFIG'].levelConfigOptinosList.map((item) => {
                if (item.optionValue == optionValue) {
                    if (type) {
                        optionName = item.optionName;
                    } else {
                        if(meetingName && meetingName.indexOf("（") != -1 && meetingName.indexOf("）") != -1){
                            optionName = '';
                        }else{
                            optionName = "（" + item.optionName + "）";
                        }
                    }
                }
            })
        }
        return optionName;
    },

    // 有安全等级的会议不显示会议名称
    secrecyNotMeetingName(_meetingList) {
        if (_dmApi.node.nodeType == dm.sysEnum.nodeType.doorPlate || _dmApi.node.nodeType == dm.sysEnum.nodeType.waitScreen) {
            _meetingList.map((list) => {
                _dmApi.config.system.MEETING_LEVEL_CONFIG.levelConfigOptinosList.map((item) => {
                    if (item.optionValue == list.encryptLevel && item.secret) {
                        list.meetingName = '******';
                    }
                })
            })
        }
    },

    // 获取本地ip
    getLocalIP() {
        if (_dmTool.equipmentType.sysType == 'az' && dm.isInClient) {
            try {
                const pc = new RTCPeerConnection({ iceServers: [] });
                pc.createDataChannel(''); // 创建虚拟通道
                pc.createOffer().then(offer => pc.setLocalDescription(offer));
                pc.onicecandidate = (ice) => {
                    if (ice.candidate) {
                        state.localIp = ice.candidate.address || ice.candidate.ip;
                        pc.close();
                    }
                };
            } catch (error) {
                state.localIp = "";
            }
        }

        if (_dmTool.equipmentType.sysType == 'win' && dm.isInClient) {
            try {
                // 去掉开头的 "?"，解析查询参数
                const params = new URLSearchParams(window.location.search.substring(1));
                state.localIp = params.get("ip"); // 直接获取 ip 参数值
            } catch (error) {
                state.localIp = "";
            }
        }

        if (!state.localIp) {
            state.localIp = window.location.hostname;
        }
    },
    // 门牌和侯会屏定时去请求是否网络通畅
    getWithNetwork(){
        // if (dm.isInClient && (_dmApi.node.nodeType == dm.sysEnum.nodeType.doorPlate || _dmApi.node.nodeType == dm.sysEnum.nodeType.waitScreen)) {
        //     setInterval(() => {
        //         _dmClient.set.checkNetWork(function (_isOnline) {
        //             console.log("检测网络状态为:" + _isOnline);
        //             _dmClient.get.onlineStatus(_isOnline);
        //         })
        //     }, 60000);
        // }
    },

    // 主禁止缩放逻辑
    disableZoom() {
      
      // 监听滚轮事件
      window.addEventListener('wheel', function(e) {
        if (e.ctrlKey) {
          e.preventDefault();
        }
      }, { passive: false });

      // 兼容Firefox老版本
      window.addEventListener('DOMMouseScroll', function(e) {
        if (e.ctrlKey) {
          e.preventDefault();
        }
      }, { passive: false });

      // 监听键盘快捷键 (Ctrl++/-)
      document.addEventListener('keydown', function(e) {
        if ((e.ctrlKey || e.metaKey) && 
            (e.key === '+' || e.key === '-' || e.key === '=' || 
             e.keyCode === 187 || e.keyCode === 189 || 
             e.keyCode === 107 || e.keyCode === 109)) {
          e.preventDefault();
        }
      });
    }
    
}

/** 通信 websocket */
const socket = {
    listen: function () {
        // 终端授权
        _dmWebsocket.on("nodeAuth", function (_wsData) {
            var nodeIds = _wsData.data.nodeIds;
            if (nodeIds.indexOf(_dmApi.node.id) > -1) {
                if (_dmApi.node.roomNos && _dmApi.node.roomNos.length > 0) {
                    // 判断是否在会议中,不在会议中刷新
                    if (!_dmStore.meeting.nowmeeting.id) {
                        /** 客户端刷新前关闭一些功能 */
                        dm.refresh();
                        window.location.reload();
                    }
                } else {
                    /** 客户端刷新前关闭一些功能 */
                    dm.refresh();
                    window.location.reload();
                }
            }
        });
        // 终端授权取消
        _dmWebsocket.on("nodeCancelAuth", function (_wsData) {
            if (_wsData.data.isRefresh) {
                dm.refresh();
                window.location.reload();
                return
            }
            if (_wsData.data.roomNo) {
                if (_dmStore.meeting.nowmeeting.id) {
                    _dmStore.meeting.nowmeeting.roomNos.map((item) => {
                        if (item == _wsData.data.roomNo) {
                            dm.refresh();
                            window.location.reload();
                        }
                    })
                } else if (_dmApi.node.roomNos.indexOf(_wsData.data.roomNo) != -1) { // 判断是否在会议室中
                    dm.refresh();
                    window.location.reload();
                }
            }
        });

        // 接收后台发送的壁纸、屏保、定时开关机
        _dmWebsocket.on("boardroomBackgroundSetting", function (_wsData) {
            logic.getTenantConfig(_wsData);
        });

        // 升降器进行关机
        _dmWebsocket.on("nodeShutdown", function (_wsData) {
            _dmClient.set.shutDown();
        });


        // 后台配置水印开关
        _dmWebsocket.on("watermarkSwitch", function () {
            if (_dmStore.meeting.nowmeeting.id) {
                _dmApi.config.getConfig(_dmStore.meeting.nowmeeting.id, ["ENABLE_FILE_WATERMARK"]).then((__data) => {

                    for (var i = 0; i < __data.length; i++) {
                        var _c_item = __data[i];
                        var _value = _c_item.configValue;
                        try {
                            _value = JSON.parse(_c_item.configValue);
                        } catch (e) { }
                        _dmStore.meeting.nowmeeting.config[_c_item.configNo] = _value;
                    }
                    // 设置水印配置
                    dm.waterMark = _dmStore.meeting.nowmeeting.config.ENABLE_FILE_WATERMARK == 1;

                    console.log(dm.waterMark, "waterMarkwaterMark");
                })
            }
        });
    },
    send: {}
}

$(function () {
    dm.fontSizeFun();
    dm.listen();

    /** 实时更新 */
    _dmTool.domResize.on("domResize", function (args) {
        dm.fontSizeFun();
    })
});

export default Object.assign(state, ui, logic, socket);