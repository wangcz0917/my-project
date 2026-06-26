let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 与前台对应的枚举值 */
window.jsEnum = {
    /** 页面跳转对应枚举 */
    page: {
        loading: { name: "初始化页面", value: 0 },
        login: { name: "登录页", value: 1 },
        menu: { name: "主菜单页", value: 2 },
        submenu: { name: "更多菜单页", value: 3 },
        topic: { name: "议题文件页", value: 4 },
        module: { name: "功能页面", value: 5 },
        file: { name: "文件查看页", value: 6 },
        xls: { name: "表格查看", value: 7 },
        img: { name: "图片查看", value: 8 },
        video: { name: "视频查看", value: 9 },
        blank: { name: "白板查看", value: 10 },
        mask: { name: "遮罩页面", value: 11 },
    }
};

/** 存储数据 */
const state = {
    /** 系统功能模块 */
    icon: [
        {
            name: "HYQD",
            title: i18next.t("会议签到"),
            step: function () {
                if (!dm.isOnline) {
                    _dmTool.tip.show('处于离线模式，不可用！');
                    return
                }
                dm.showModule("HYQD");
            }
        }, {
            name: "YTRW",
            title: i18next.t("议题任务"),
            step: function () {
                dm.showModule("YTRW");
            }
        },
        {
            name: "HYYC",
            title: i18next.t("会议议程"),
            step: function () {
                dm.showModule("HYYC");
            }
        },
        {
            name: "YTWJ",
            title: i18next.t("议题文件"),
            step: function () {
                dm.showModule("YTWJ");
            }
        },
        {
            name: "HYTP",
            title: i18next.t("会议投票"),
            step: function () {
                dm.showModule("HYTP");
            }
        },
        {
            name: "CHRY",
            title: i18next.t("参会人员"),
            step: function () {
                dm.showModule("CHRY");
            }
        },
        {
            name: "HJFW",
            title: i18next.t("呼叫服务"),
            step: function () {
                dm.showModule("LTK");
            }
        },
        {
            name: "JLTS",
            title: i18next.t("交流提示"),
            step: function () {
                dm.showModule("JLTS");
            }
        },
        {
            name: "DZBB",
            title: i18next.t("电子白板"),
            step: function () {
                _dmStore.blank.init();
            }
        },
        {
            name: "USB",
            title: i18next.t("U盘上传"),
            step: function () {
                dm.showModule("USB");
            }
        },
        {
            name: "ZCKZ",
            title: i18next.t("主持控制"),
            step: function () {
                dm.showModule("ZCKZ");
            }
        },
        {
            name: "XHKZ",
            title: i18next.t("设备管控"),
            step: function () {
                dm.showModule("XHKZ");
            }
        },
        {
            name: "QHHY",
            title: i18next.t("切换会议"),
            step: function () {
                dm.showModule("QHHY");
            }
        },
        {
            name: "QHYT",
            title: i18next.t("切换议题"),
            step: function () {
                dm.showModule("QHYT");
            }
        },
        {
            name: "WJSC",
            title: i18next.t("文件上传"),
            step: function () {
                dm.showModule("WJSC");
            }
        },
        {
            name: "HYJL",
            title: i18next.t("会议记录"),
            step: function () {
                dm.showModule("HYJL");
            }
        },
        {
            name: "HYJY",
            title: i18next.t("会议纪要"),
            step: function () {
                dm.showModule("HYJY");
            }
        },
        {
            name: "JSQ",
            title: i18next.t("计算器"),
            step: function () {
                _dmTool.calc.show();
            }
        },
        {
            name: "LMT",
            title: i18next.t("流媒体"),
            step: function () {
                _dmStore.share.signal.checkBox();
            }
        },
        {
            name: "XHYM",
            title: i18next.t("休会"),
            step: function (e) {

                /** 判断休会或非休会 */
                if (e) {
                    if (_dmStore.login.judgeSeat) {
                        dm.backPageFun();
                    }
                    else {
                        _dmStore.login.detailFunCcco(_dmStore.meeting.nowmeeting);
                    }
                    _dmTool.tip.show("休会已结束，会议继续...");
                    _dmStore.share.isAdjourn = false

                } else {

                    _dmStore.share.isAdjourn = true
                    /** 清空所有的同屏 大屏 以及协同功能 */
                    _dmStore.share.clearShareType()
                    dm.showModule("XHYM");
                }
            }
        },
        {
            name: "HYY",
            title: i18next.t("欢迎页"),
            step: function (e) {

                /** 判断欢迎页是否开启 */
                if (e) {
                    if (_dmStore.login.judgeSeat) {
                        dm.backPageFun();
                    }
                    else {
                        _dmStore.login.detailFunCcco(_dmStore.meeting.nowmeeting);
                    }
                    _dmTool.tip.show("欢迎页已取消，会议继续...");
                    _dmStore.share.isWelcome = false

                } else {

                    _dmStore.share.isWelcome = true
                    /** 清空所有的同屏 大屏 以及协同功能 */
                    _dmStore.share.clearShareType()
                    dm.showModule("HYY");
                }
            }
        },
        {
            name: "CQXT",
            title: i18next.t("重启系统"),
            step: function () {

                _dmTool.alertBox.show({
                    type: "warning",
                    txt: i18next.t("确认重启系统终端设备？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "warning",
                        fun: function () {
                            _dmTool.tipInfo.show("warning", i18next.t("尚未实现"));
                        }
                    }],
                    isClose: true
                });
            }
        },
        {
            name: "TYGJ",
            title: i18next.t("统一关机"),
            step: function () {

                _dmTool.alertBox.show({
                    type: "warning",
                    txt: i18next.t("确认统一关闭所有终端设备？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "warning",
                        fun: function () {
                            _dmTool.tipInfo.show("warning", i18next.t("尚未实现"));
                        }
                    }],
                    isClose: true
                });
            }
        },
        {
            name: "SFRZ",
            title: i18next.t("身份认证"),
            step: function () {
                dm.showModule("SFRZ");
            }
        },
        {
            name: "LWZT",
            title: i18next.t("联网状态"),
            step: function () {
                if (dm.isOnline) {
                    _dmTool.alertBox.show({
                        type: "warning",
                        id: "websocketErr",
                        txt: i18next.t("如果数据异常，可以刷新重新获取数据"),
                        btn: [{
                            t: "取消",
                        },
                        {
                            t: "刷新",
                            style: "default",
                            fun: function () {
                                _dmStore.downfile.stopDownloadFile();
                                window.location.reload();
                            }
                        },{
                            t: "数据采集",
                            btnType:'update',
                            style: "default",
                            fun: function () {
                                _dmStore.demo.startGetData();
                            }
                        }],
                    });
                    // _dmTool.tip.show("网络状态良好");
                } else {
                    _dmTool.alertBox.show({
                        type: "warning",
                        id: "websocketErr",
                        txt: i18next.t("尝试连接网络！"),
                        btn: [{
                            t: "取消",
                        },
                        {
                            t: "连接",
                            style: "default",
                            fun: function () {
                                if (dm.isInClient) {
                                    _dmClient.set.checkNetWork(function (_isOnline) {
                                        console.log("检测网络状态为:" + _isOnline);
                                        _dmClient.get.onlineStatus(_isOnline);
                                    })
                                }
                                _dmWebsocket.webkitLoad(null);
                                // console.log(123456879);
                            }
                        }],
                    });
                    // _dmTool.tip.show("网络环境恶劣");
                };
            }
        },
        {
            name: "SQ",
            title: i18next.t("交互申请"),
            step: function () {
                dm.showModule("SQ");
            }
        },
        {
            name: "DZWL",
            title: i18next.t("电子围栏"),
            step: function () {
                dm.showModule("DZWL");
            }
        },
        {
            name: "YDP",
            title: i18next.t("移动盘"),
            step: function () {
                dm.showModule("YDP");
            }
        },
        {
            name: "FOLD",
            title: i18next.t("议题文件"),
            step: function () {
                dm.showModule("FOLD");
            }
        },
        {
            name: "WZLL",
            title: i18next.t("网站浏览"),
            step: function () {
                dm.showModule("WZLL");
            }
        },
        {
            name: "GBCX",
            title: i18next.t("关闭"),
            step: function () {
                _dmTool.alertBox.show({
                    type: "info",
                    id: "closeApplication",
                    txt: i18next.t("关闭应用"),
                    btn: [{
                        t: "取消",
                    },
                    {
                        t: "关闭",
                        style: "default",
                        fun: function () {
                            if (dm.isInClient) {
                                try {
                                    // 向客户端发送解密临时文件清除方法
                                    _dmClient.set.setDecryptStatus(_dmStore.decrypt.EncryptEnum.Clear);
                                } catch (error) {
                                    
                                }
                            }
                            _dmClient.set.appClose();
                            _dmApi.user.setUploadLog({
                                "logEvent": _dmApi.config.enums.logEventType?.other,
                                "logLevel": _dmApi.config.enums.logLevelType?.info,
                                "logTitle": "关闭程序",
                                "logMemo": _dmApi.user.nickname + "关闭当前应用系统",
                                "sourceModule": "MENU-GBCX",
                            })
                        }
                    }],
                });
            }
        }
    ],
    // 主菜单
    homeMenu: ["CHRY", "HYYC", "YTWJ", "HYTP"],
    /**"LMT"流媒体 "SFRZ"身份认证, "CQXT"重启系统, "XHYM"休会（在主持控制里已有）, "HYJL"会议记录 */
    subMenu: ["CHRY", "HYYC", "FOLD", "HYTP", "HYQD", "YTRW", "HJFW", "JLTS", "DZBB", "USB", "JSQ", "HYJL", "HYJY", "WZLL", "GBCX"],
    // 华为应用商店检测使用
    huaweiSubMenu: ["CHRY", "HYYC", "FOLD", "HYTP", "HYQD", "YTRW", "DZBB", "USB", "JSQ", "GBCX"],
    // 主持人额外显示菜单 "TYGJ"统一关机 
    hostMenu: ["SQ", "ZCKZ", "XHKZ", "QHHY", "QHYT"],
    // 任务栏 "HYTP"会议投票
    taskbarMenu: ["SQ", "USB", "HJFW", "JLTS"],
    // 任务栏固定菜单
    taskbarOtherMenu: ["LWZT"],
    // 是否为华为应用商店检测使用
    isHuaweiCheck: false,
}

/** 页面效果 */
const ui = {
    /**
     * 显示指定模块
     * @param {String} _name 简称
     * @param {Object} _data 数据传参
     * @param {Object} moduleInfo 模块信息 
     * @param {Object} moduleObj 模块对象
     * @returns 
     */
    showModuleView: function (_name, _data, moduleInfo, moduleObj) {
        return (function () {

            /** 预加载任务栏 */
            _dmTool.taskbar.show();

            // 是否为浮动窗口
            if (!moduleInfo.isFloat) {
                /** 弹框 */
                if ([jsEnum.page.file.value, jsEnum.page.xls.value, jsEnum.page.img.value, jsEnum.page.video.value, jsEnum.page.blank.value].indexOf(moduleInfo.pageType.value) >= 0) {
                    // 公共类弹框 防止解密文件的弹框被关闭等
                    _dmTool.alertBox.hide({ isMe: true });
                }
                else {
                    // 所有
                    _dmTool.alertBox.hide();
                }
                /** 不是打开全部菜单页 隐藏菜单 */
                if (_dmTool.taskbar && moduleInfo.pageType.value != jsEnum.page.submenu.value) {
                    _dmTool.taskbar.hideMenuFun();
                }
                // 更新同屏协同状态
                _dmStore.share.shareTipUi();
            } else {
                // 浮窗不做处理
            }

            /** 打开页面，不是浮窗\菜单页\初始页，不隐藏其他页面 */
            var maskPage = [
                jsEnum.page.submenu.value,
                jsEnum.page.file.value,
                jsEnum.page.xls.value,
                jsEnum.page.video.value,
                jsEnum.page.img.value,
                jsEnum.page.blank.value
            ];
            if (!moduleInfo.isFloat && !(maskPage.indexOf(moduleInfo.pageType.value) >= 0)) {
                // 判断是否在会议纪要中打开会议记录
                if (_name == 'HYJL') {
                    if (_data) {
                    } else {
                        $("#app .uiPage").removeClass("active");
                    }

                } else {
                    $("#app .uiPage").removeClass("active");
                }

                // 是否显示外部logo
                if (moduleInfo.isLogo && dm.isOnline) {
                    $("body .topBarLogo").show();
                    if(_dmApi.config.system['SYSTEM_LEVEL_SWITCH'] && _dmStore.meeting.nowmeeting.encryptLevel){
                        $(".topMeetingLogo").show();
                    }
                }
                else {
                    $("body .topBarLogo,.topMeetingLogo").hide();
                }
            }

            // 顶部菜单状态
            let topMenuStatus = function (_status) {
                /** 授权类型 大屏*/
                if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                    // 不显示
                    _dmTool.topMenu.show(_dmTool.topMenu.enum.none.value);
                }
                else {
                    _dmTool.topMenu.show(_status);
                }
            };

            // 任务栏状态
            let taskbarStatus = function (_status) {
                let _taskbar = {};
                /** 是否显示任务栏 */
                _taskbar.status = _status.status;
                /** 总菜单是否显示 */
                _taskbar.menu = _status.menu;
                /** 文件选中状态 */
                _taskbar.file = _status.file;
                /** 是否显示任务栏图标 */
                _taskbar.icon = _status.icon;
                /** 是否为大屏清除任务栏显示 */
                _taskbar.allClear = false;

                /** 顶部菜单，同屏等 不是大屏端 */
                if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen) {
                    /** 文件页到菜单页，保留选中状态 */
                    // if (dm.uiPageUrl.length > 0 && dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "WJY") {
                    //     _taskbar.fileList = _dmStore.pdfold.fileViewList;
                    // } else {
                    _taskbar.fileList = [];
                    // }
                } else { }

                /** 关闭客户端打开的信号 */
                if (_dmStore.share.signal.status) {
                    _dmStore.share.signal.close();
                }

                _dmClient.set.closeOsk();

                /** 授权类型 大屏*/
                if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                    _taskbar.allClear = true;
                }

                /** 任务栏 */
                if (_dmTool.taskbar) {
                    _dmTool.taskbar.refresh(_taskbar);
                }
            }

            // 隐藏加载页
            _dmTool.initLoadingPage.hide();
            // 关闭软键盘
            _dmTool.keyBoard.hide();
            _dmClient.set.closeOsk();

            // 确定功能模块形式
            switch (moduleInfo.pageType.value) {

                /** 初始化加载页面 */
                case jsEnum.page.loading.value: {
                    // 不显示顶部菜单
                    _dmTool.topMenu.show(_dmTool.topMenu.enum.none.value);
                    // 任务栏不显示
                    _dmTool.taskbar.refresh({
                        status: false,
                        menu: false,
                        file: false,
                        icon: false
                    });

                    var tObj = $("#loginPage");
                    tObj.html("");

                    moduleObj.show(tObj, _data);
                }
                    break;

                /** 登录页 */
                case jsEnum.page.login.value: {
                    // 隐藏x1语音识别条
                    _dmTool.x1.x1SwitchFun(false);
                    // 初始部分数据
                    _dmStore.login.exitMainPageSetup();

                    // 不显示顶部菜单
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.none.value);
                    // 任务栏显示、无功能
                    taskbarStatus({
                        status: !moduleInfo.isMax,
                        menu: false,
                        file: false,
                        icon: false
                    });

                    var tObj = $("#loginPage");
                    tObj.html("");

                    moduleObj.show(tObj, _data);

                    /** 记录当前登录类型 */
                    _dmStore.login.loginView = _name;
                }
                    break;

                /** 主菜单页 */
                case jsEnum.page.menu.value: {
                    // 顶部菜单 固定显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.barShow.value);
                    // 任务栏显示
                    taskbarStatus({
                        status: !moduleInfo.isMax,
                        menu: true,
                        file: false,
                        icon: true
                    });

                    // 单机版本不加载语音识别
                    if(!dm.isDemo){
                        /** 加载语音识别条 */
                        _dmTool.x1.x1(
                            "#recordDivMain",
                            _dmTool.x1.x1Status,
                            _dmTool.x1.x1RecordStatus,
                            { "width": "60%", "left": "20%" },
                            _dmTool.x1.x1Ip,
                            _dmTool.x1.sqlUrl,
                            _dmTool.x1.sqlUrlGet,
                            _dmTool.x1.nickName
                        );
                    }
                   

                    /** 进入系统首页 */
                    _dmClient.set.initPage();
                    /** 显示主菜单 */
                    moduleObj.show($("#menuPage"), _data);
                    /** 设置主页面 */
                    dm.homePage = "ZCD";
                    dm.nowPageFun(dm.homePage);

                    // 更新任务栏图标，更新权限图标
                    _dmTool.taskbar.updateIcon();

                    setTimeout(function () {

                        // 是否存在U盘
                        dm.getModule("USB").then((_moduleObj) => {
                            if (_moduleObj.hasUsb) {
                                _dmTool.taskbar.iconStatusFun("USB", true);
                            }
                        })

                        /** 取会务未读的消息 */
                        dm.getModule("LTK").then((_moduleObj) => {
                            if (!moduleObj) return;
                            _moduleObj.userWaiterHistoryCcco(function (res) {
                                /** 登录时，如果有未读的消息 */
                                if (_moduleObj.noReadWaiterNum > 0) {
                                    /** 修改任务栏图标效果 */
                                    _dmTool.taskbar.iconStatusFun("HJFW", true)
                                    /** 显示提示框 */
                                    dm.news({
                                        /** HJFW,JLTS */
                                        type: "HJFW",
                                        title: i18next.t("会务"),
                                        txt: i18next.t("您有新消息，请确认"),
                                        time: _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 7) + " " + _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 3)
                                    })
                                }
                            })

                            /** 是否有人发起了聊天 */
                            _moduleObj.chatStatus();
                        })

                    }, 1000);
                }
                    break;

                /** 更多菜单页 */
                case jsEnum.page.submenu.value: {
                    // 顶部菜单 条线
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.line.value);
                    // 任务栏显示 任务栏不选中
                    taskbarStatus({
                        status: !moduleInfo.isMax,
                        menu: true,
                        file: true,
                        icon: true
                    });

                    moduleObj.show($("#menuMorePage"), _data);
                }
                    break;

                /** 议题文件页 */
                case jsEnum.page.topic.value: {
                    // 顶部菜单 固定显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.barShow.value);
                    // 任务栏显示
                    taskbarStatus({
                        status: !moduleInfo.isMax,
                        menu: true,
                        file: false,
                        icon: true
                    });
                    /** 设置主页面 */
                    dm.homePage = _name;
                    dm.nowPageFun(dm.homePage);

                    /** 重新获取会议会议议题并且赋予内容 */
                    // _dmStore.topic.topicAllFunCccco(function () {
                    moduleObj.show($("#topicPage"), _data);
                    // })
                }
                    break;

                /** 子功能模块页面 */
                case jsEnum.page.module.value: {
                    /** 非浮动窗口展示 */
                    if (!moduleInfo.isFloat) {
                        // 顶部菜单 线条显示
                        _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.line.value);
                        // 任务栏显示
                        taskbarStatus({
                            status: !moduleInfo.isMax,
                            menu: true,
                            file: false,
                            icon: true
                        });

                        if (_name == 'HYJL' && _data) {
                            moduleObj.show($("#summaryConViceo"), _data);
                        } else {
                            /** 设置主页面 */
                            dm.homePage = "YTWJ";
                            dm.nowPageFun(dm.homePage);
                            dm.nowPageFun(_name, true, _data);

                            moduleObj.show($("#otherPage"), _data);
                        }
                    }
                    else {
                        /** 浮窗，第一个参数暂时无用，通过addPlugin确定 */
                        moduleObj.show($("#app"), _data);
                    }
                }
                    break;
                // 遮罩类页面，如休会
                case jsEnum.page.mask.value: {
                    // 顶部菜单 线条显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.none.value);
                    // 任务栏显示
                    taskbarStatus({
                        status: !moduleInfo.isMax,
                        menu: true,
                        file: false,
                        icon: true
                    });

                    dm.nowPageFun(_name, true, _data);

                    $("#app .uiPage").removeClass("active");

                    moduleObj.show($("#otherPage"), _data);
                } break;

                /** 文件查看 */
                case jsEnum.page.file.value: {
                    // 顶部菜单 线条显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.lineShow.value);

                    $("#filePage").addClass("active");
                }
                    break;

                /** 表格 */
                case jsEnum.page.xls.value: {
                    // 顶部菜单 线条显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.lineShow.value);
                    dm.nowPageFun(_name, true, _data);
                    $("#xlsxPage").addClass("active");
                    _dmStore.xlsx.init();
                }
                    break;

                /** 图片 */
                case jsEnum.page.img.value: {
                    // 顶部菜单 线条显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.lineShow.value);

                    moduleObj.show($("#app"), _data)
                }
                    break;

                /** 视频 */
                case jsEnum.page.video.value: {

                    moduleObj.show($("#app"), _data);

                    // 顶部菜单 线条显示 后触发（在线访问时，按钮的控制的问题）
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.lineShow.value);
                }
                    break;

                /** 白板 */
                case jsEnum.page.blank.value: {
                    // 顶部菜单 线条显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.lineShow.value);

                    $("#blankPage").addClass("active");
                }
                    break;
            }
        })()
    },

    /** 主题更新 */
    themeFunView: function () {
        var logoImg = new Image();
        logoImg.src = dm.configData.logo;
        logoImg.onload = function () {
            $("body .topBarLogo").css({ "backgroundImage": "url(" + dm.configData.logo + ")" });
        }

    },

    // 显示密级内容
    showSecretView: function (encryptLevel) {
        // 判断当前会议是否开启密级和当前会议是否有密级
        if (_dmApi.config.system['SYSTEM_LEVEL_SWITCH'] && encryptLevel) {
            var setlevelMeetingName = dm.setlevelMeetingName(encryptLevel, true)
            $("body .topMeetingLogo").html(setlevelMeetingName).css("display", "flex");
        } else {
            $("body .topMeetingLogo").remove();
        }
    },

    /** 网络状态 */
    lanStatusView: function () {
        if (_dmTool.taskbar) {
            if (dm.isOnline) {
                _dmTool.taskbar.iconStatusFun("LWZT", false);
            } else {
                _dmTool.taskbar.iconStatusFun("LWZT", true);
            }
        }
    },

    // 触控笔连接状态变更
    changePenStatus: function (_status) {

        // dm.hasPen = _status;
        if (_dmStore.file.isMuPdf) {
            _dmStore.mupdf.changeHasPen(_status);
        }
        else {
            // 通知文件查看器
            if ($(".fileIframe").length) {
                $(".fileIframe").each(function (index, item) {
                    var fuid = $(item).attr("id").split("fileId");
                    var fid = fuid[1].split("_")
                    item.contentWindow.dmPdf.changePenStatus(fid[0], _status);
                })
            }
        }
    }
};

/** 业务 接口调用 */
const logic = {
    // 加载页面模块
    initLoad: function () {
        // 业务
        _dmStore.login = (require("./login/main.js").default);                    // 终端授权、登录、会议选择及用户选择确认业务

        _dmStore.meeting = (require("../../store/modules/meeting.js").default);        // 当前会议、会议列表、我的会议、会议信息、切换会议
        _dmStore.topic = (require("../../store/modules/topic.js").default);            // 议题文件、切换议题
        _dmStore.user = (require("../../store/modules/user.js").default);              // 参会人员 当前用户、用户信息框
        _dmStore.vote = (require("../../store/modules/vote.js").default);              // 投票 列表 发起 结果

        _dmStore.downfile = (require("../../store/file/downfile.js").default);         // 文件下载
        _dmStore.decrypt = (require("../../store/file/decrypt.js").default);           // 文件解密
        _dmStore.file = (require("../../store/file/file.js").default);                 // 常用文件查看
        _dmStore.pdf = (require("../../store/file/pdf.js").default);                   // pdfjs 使用worker版本
        _dmStore.mupdf = (require("../../store/file/mupdf.js").default);               // mupdf版本
        _dmStore.blank = (require("../../store/file/blank.js").default);               // 截屏批注、白板
        _dmStore.xlsx = (require("../../store/file/xlsx.js").default);                 // xlsx文件查看
        _dmStore.img = (require("../../store/file/img.js").default);                   // 图片查看
        _dmStore.video = (require("../../store/file/video.js").default);               // 视频查看
        _dmStore.h5 = (require("../../store/file/h5slide.js").default);                // H5演示文稿
        _dmStore.tempStorage = (require("../../store/file/tempStorage.js").default);   // 离线时，临时存储的文件数据

        _dmStore.share = (require("../../store/share/share.js").default);              // 顶部菜单、同屏、上大屏、协同

        _dmStore.userFileList = require('../node/usercenter/components/files/main.js').default;     // 个人中心批注列表页面

        _dmStore.demo = require('../../store/demo/main.js').default;                    // 单机模式

        // 视图
        require("./login/entermeeting/main.js").default;        // 选择会议
        require("./login/enteruser/main.js").default;           // 选择用户
        require("./login/guide/main.js").default;               // 登录页面
        require("./login/login/main.js").default;               // 账号登录
        require("./login/nomeeting/main.js").default;           // 当前无会议
        require("./login/ready/main.js").default;               // 预开始

        require("./menu/main.js").default;                      // 主菜单页

        require("./topic/main.js").default;                     // 议题资料

        require("./submenu/main.js").default;                   // 子菜单页

        require("./module/agenda/main.js").default;             // 会议议程
        require("./module/hoster/main.js").default;             // 主持控制
        require("./module/sign/main.js").default;               // 手写签到
        require("./module/mdm/main.js").default;                // 设备管控
        require("./module/sitback/main.js").default;            // 休会页面
        require("./module/summary/main.js").default;            // 会议记录
        require("./module/summaryCon/main.js").default;         // 会议纪要
        require("./module/switchmeeting/main.js").default;      // 切换会议
        require("./module/switchtopic/main.js").default;        // 切换议题
        require("./module/task/main.js").default;               // 议题任务
        require("./module/user/main.js").default;               // 参会人员
        require("./module/vote/main.js").default;               // 投票列表
        require("./module/voteresult/main.js").default;         // 投票结果
        require("./module/voting/main.js").default;             // 投票中页
        require("./module/folder/main.js").default;             // 文件资料目录方式
        require("./module/annotateImage/main.js").default;      // 历史批注查看图片页

        require("./dialog/applyBox/main.js").default;           // 用户申请框
        require("./dialog/chat/main.js").default;               // 交流弹框
        require("./dialog/chatbox/main.js").default;            // 交流列表
        require("./dialog/filebox/main.js").default;            // 议题资料框
        require('./dialog/logintype/main.js').default;          // 身份验证框
        require("./dialog/usb/main.js").default;                // 文件上传
        require('./dialog/userinfo/main.js').default;           // 用户信息框
        require("./dialog/userlistBox/main.js").default;        // 人员选择
        require("./dialog/usbPlan/main.js").default;            // 文件进度
        require("./dialog/userMeet/main.js").default;           // 议题选择
        require("./dialog/verifybox/main.js").default;          // 验证提示页
        require("./dialog/zoneBox/main.js").default;            // 电子围栏提示框
        require("./dialog/scancode/main.js").default;           // 手机扫码上传下载
        require("./dialog/websiteBrowsing/main.js").default;    // 网站浏览弹框

        require("./usercenter/main.js").default;                // 用户中心

        require("./searchlib/main.js").default;                 // 搜索库

        require("../components/files/img/main.js").default;     // 图片查看
        require("../components/files/video/main.js").default;   // 视频查看
        require("../components/files/blank/main.js").default;   // 电子白板
        require("../components/files/xlsx/main.js").default;    // 表格
        require("../components/files/mupdf/main.js").default;   // muPdf文件

        // 自定义组件
        _dmTool.H5Demo = require("../components/files/h5slide/main.js").default;     // H5演示文稿

        _dmTool.srs = require("../components/srs/main.js").default;     // srs
        _dmTool.easyPlayer = require("../components/easyplayer/main.js").default;   // easyplayer
        _dmTool.taskDetail = require("./dialog/taskdetail/main.js").default;        // 任务详情
        _dmTool.taskHistory = require("./dialog/taskhistory/main.js").default;      // 任务完成进度
        _dmTool.taskEdit = require("./dialog/taskedit/main.js").default;            // 编辑任务
        _dmTool.approveDetail = require("./dialog/approvedetail/main.js").default;                  // 审批详情
        _dmTool.approveDetailProcess = require("./dialog/approvedetailprocess/main.js").default;    // 审批流程
        _dmTool.approveDetailTopic = require("./dialog/approvedetailtopic/main.js").default;        // 审批议题详情
        _dmTool.approveDetailVote = require("./dialog/approvedetailvote/main.js").default;          // 审批投票详情

        _dmTool.userCheckBox = require("./dialog/usercheckbox/main.js").default;    // 用户密码验证框
    },

    /**
     * 密码验证弹框
     * @param {*} txt 提示文件
     * @param {*} callback 确认回调
     */
    passauthen(txt, callback, passwordText) {

        var str = '<div class="boxMainTxtBox"><div>' + txt + '</div><input type="password"  data-type="userword" placeholder="' + i18next.t("请输入" + (passwordText ? passwordText : "密码")) + '" autocomplete="off" /></div>';

        _dmTool.alertBox.show({
            type: "password",
            passwordText: passwordText,
            txt: str,
            btn: [{
                t: "取消"
            },
            {
                t: "确定",
                style: "default",
                fun: function () {
                    var pass = $(".boxMainTxtBox input").val()
                    if (callback) {
                        callback(pass)
                    }
                }
            }],
            isClose: true
        });
    },
}

$(function () {

    // 华为应用商店检测
    state.isHuaweiCheck ? state.subMenu = state.huaweiSubMenu : "";

    /** 输出对象集合 */
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        Object.assign(dm, state, ui, logic);
    });

    // 关闭网页 非平板下可用
    window.onbeforeunload = function () {
        // 退出、刷新、关闭网页APP
        _dmClient.get.closeApp();
    }
})