import "./assets/css/public.less";

let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 与前台对应的枚举值 */
window.jsEnum = {
    /** 页面跳转对应枚举 */
    page: {
        loading: { name: "初始化页面", value: 0 },
        login: { name: "登录页", value: 1 },
        topic: { name: "议题文件页", value: 4 },
        module: { name: "功能页面", value: 5 },
        file: { name: "文件查看页", value: 6 },
        xls: { name: "表格查看", value: 7 },
        img: { name: "图片查看", value: 8 },
        video: { name: "视频查看", value: 9 },
        blank: { name: "白板查看", value: 10 },
    }
};

/** 存储数据 */
const state = {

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

            // 是否为浮动窗口
            if (!moduleInfo.isFloat) {

                // 更新同屏协同状态
                _dmStore.share.shareTipUi();
            } else {
                // 浮窗不做处理
            }

            /** 打开页面，不是浮窗\初始页，不隐藏其他页面 */
            var maskPage = [
                jsEnum.page.file.value,
                jsEnum.page.xls.value,
                jsEnum.page.video.value,
                jsEnum.page.img.value,
                jsEnum.page.blank.value
            ];
            if (!moduleInfo.isFloat && !(maskPage.indexOf(moduleInfo.pageType.value) >= 0)) {
                $("#app .uiPage").removeClass("active");

                // 是否显示外部logo
                if (moduleInfo.isLogo) {
                    $("body .topBarLogo").show();
                }
                else {
                    $("body .topBarLogo").hide();
                }
            }

            // 隐藏加载页
            _dmTool.initLoadingPage.hide();

            // 确定功能模块形式
            switch (moduleInfo.pageType.value) {

                /** 初始化加载页面 */
                case jsEnum.page.loading.value: {

                    var tObj = $("#loginPage");
                    tObj.html("");

                    dm.homePage = _name;
                    moduleObj.show(tObj, _data);
                }
                    break;

                /** 登录页 */
                case jsEnum.page.login.value: {

                    var tObj = $("#loginPage");
                    tObj.html("");

                    dm.homePage = _name;
                    moduleObj.show(tObj, _data);
                }
                    break;

                /** 议题文件页 */
                case jsEnum.page.topic.value: {

                    /** 显示水印，用户、日期、显示透明度 */
                    if (dm.waterMark) {
                        _dmTool.watermark.show(_dmApi.user.nickname, _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 7), 0.06);
                    }

                    /** 进入系统首页 */
                    _dmClient.set.initPage();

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

                        dm.nowPageFun(dm.homePage);
                        dm.nowPageFun(_name, true, _data);

                        moduleObj.show($("#otherPage"), _data);
                    }
                    else {
                        /** 浮窗，第一个参数暂时无用，通过addPlugin确定 */
                        moduleObj.show($("#app"), _data);
                    }
                }
                    break;

                /** 文件查看 */
                case jsEnum.page.file.value: {
                    $("#filePage").addClass("active");
                }
                    break;

                /** 表格 */
                case jsEnum.page.xls.value: {
                    $("#xlsxPage").addClass("active");
                    _dmStore.xlsx.init();
                }
                    break;

                /** 图片 */
                case jsEnum.page.img.value: {
                    // moduleObj.show($("#app"), {
                    //     nowImgPos: _data.nowImgPos,
                    //     imgList: _data.imgList,
                    //     isImagesType: _data.isImagesType,
                    // })
                    moduleObj.show($("#app"), _data)
                }
                    break;

                /** 视频 */
                case jsEnum.page.video.value: {
                    moduleObj.show($("#app"), _data);
                }
                    break;

                /** 白板 */
                case jsEnum.page.blank.value: {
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

    /** 网络状态 */
    lanStatusView: function () {
    }
};

/** 业务 接口调用 */
const logic = {
    // 加载页面模块
    initLoad: function () {
        // 业务
        _dmStore.login = (require("./login/main.js").default);                         // 终端授权、登录、会议选择及用户选择确认业务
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

        _dmStore.share = (require("../../store/share/share.js").default);              // 顶部菜单、同屏、上大屏、协同

        // 视图
        require("./login/nomeeting/main.js").default;           // 当前无会议
        require("./login/ready/main.js").default;               // 预开始
        require("./login/meeting/main.js").default;             // 会议进行中

        require("./module/topic/main.js").default;              // 议题资料
        require("./module/sitback/main.js").default;            // 休会页面
        // require("./module/statistics/main.js").default;         // 签到统计
        require("./module/voteresult/main.js").default;         // 投票结果
        require("./module/voting/main.js").default;             // 投票中页

        require("../components/files/img/main.js").default;     // 图片查看
        require("../components/files/video/main.js").default;   // 视频查看
        require("../components/files/blank/main.js").default;   // 电子白板
        require("../components/files/xlsx/main.js").default;    // 表格
        require("../components/files/mupdf/main.js").default;   // muPdf文件

        // 自定义组件
        _dmTool.H5Demo = require("../components/files/h5slide/main.js").default;     // H5演示文稿

        _dmTool.srs = require("../components/srs/main.js").default;     // srs
        _dmTool.easyPlayer = require("../components/easyplayer/main.js").default;   // easyplayer

    }
};

/** 通信 websocket */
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
                // 大屏授权可控制的模块命令 HYQD
                var bigscreenModule = ["HYY", "JRXT", "ZCD", "YTWJ", "XHYM"];
                var nowModule = _wsData.data.moduleName;
                if (nowModule && bigscreenModule.indexOf(nowModule) >= 0) {
                    if ((nowModule != "XHYM" && nowModule != "HYY") || ((nowModule == "XHYM" || nowModule == "HYY") && _wsData.data.status)) {
                        switch (nowModule) {
                            // 欢迎页
                            case "HYY": {
                                _dmStore.share.isWelcome = true;
                                dm.showModule("HYY");
                            } break;
                            // 引导入座
                            case "JRXT":
                            // 主菜单
                            case "ZCD":
                            // 会议议题
                            case "YTWJ": {
                                // 会议标题
                                dm.showModule("HYBT");
                            } break;
                            // 休会
                            case "XHYM": {
                                _dmStore.share.isAdjourn = true;
                                dm.showModule("XHYM");
                            } break;
                        }
                    }
                    else if (nowModule == "XHYM" && !_wsData.data.status) {
                        _dmStore.login.init();
                        _dmStore.share.isAdjourn = false;
                        _dmTool.tip.show("休会已结束，会议继续...");
                    } 
                    else if (nowModule == "HYY" && !_wsData.data.status) {
                        _dmStore.login.init();
                        _dmStore.share.isWelcome = false;
                        _dmTool.tip.show("欢迎页已取消，会议继续...");
                    }
                }
            }
        });

        // 信号控制
        _dmWebsocket.on("controlScreen", function (_wsData) {
            switch (_wsData.data.type) {
                // 打开外部信号
                case "openSignal": {
                    _dmStore.share.signal.open(_wsData.data.remote);
                    _dmTool.tip.show("控制打开外部信号");
                }
                    break;
                // 关闭外部信号
                case "closeSignal": {
                    _dmStore.share.signal.close();
                    _dmTool.tip.show("控制关闭外部信号");
                }
                    break;
            }
        });

    },
    send: {
    }
}

$(function () {
    /** 输出对象集合 */
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        Object.assign(dm, state, ui, logic);
        socket.listen();
    });
    // 关闭网页 非平板下可用
    window.onbeforeunload = function () {
        // 退出、刷新、关闭网页APP
        _dmClient.get.closeApp();
    }
})