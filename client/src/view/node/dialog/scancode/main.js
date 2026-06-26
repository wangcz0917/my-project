/** 移动盘扫码上传下载弹框 */
let _dmTool;

const QRCode = require('qrcode');

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "移动盘扫码上传下载弹框",
        /** 模块标识 */
        nickTitle: "YDP",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    }
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#apkCode",
    /** 外层容器 */
    pSelf: null,
    // 计时
    setTime: null,
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append(`
                <div id='apkCode'>

                    <div id='apkCodeDiv'>
                        <div class="apkCodeDivTop">
                            <div>`+ i18next.t("扫码上传/下载") + `</div>
                            <label class="apkCodeDivTopClose"></label>
                        </div>
                        <div class="apkCodeDivMain">
                            <div class="apkCodeDivMainLeft">
                                <div class="apkCodeDivMainLeftTitle">`+ i18next.t("扫码下载apk") + `</div>
                                <div class="apkCodeDivMainLeftCode"><img ></div>
                                <span class="apkCodeDivMainLeftTxt">`+ i18next.t("（已下载请忽略）") + `</span>
                                <span class="apkCodeDivMainLeftMore">`+ i18next.t("支持安卓、鸿蒙手机系统") + `</span>
                            </div>
                            <div class="apkCodeDivMainRight">
                                <div class="apkCodeDivMainRightTitle">`+ i18next.t("选择上传/下载文件") + `</div>
                                <div class="apkCodeDivMainRightList">
                                    <li class="apkUpBtn"><i></i><span>`+ i18next.t("上传文件") + `</span></li>
                                    <li class="apkDownBtn"><i></i><span>`+ i18next.t("下载文件") + `</span></li>
                                </div>
                                <div class="apkCodeInfo">`+ i18next.t("点击上方按钮进行文件上传/下载") + `</div>
                            </div>
                        </div>
                    </div>

                    <div id='apkUseDiv'>
                        <div class="apkUseDivTop">
                            <div>`+ i18next.t("扫描二维码") + `</div>
                            <label class="apkUseDivTopClose"></label>
                        </div>
                        <div class="apkUseDivMain">
                            <div class="apkUseDivMainTop">
                                <li><i>01</i><span>`+ i18next.t("手机连接内部网络") + `</span></li>
                                <li><i>02</i><span>`+ i18next.t("打开席媒移动盘APP") + `</span></li>
                                <li><i>03</i><span class="apkUsetxt"></span></li>
                            </div>
                            <div class="apkUseDivMainBottom">
                                <li class="apkUseDivMainBottomTag1"></li>
                                <li class="apkUseDivMainBottomTag2"></li>
                                <li class="apkUseDivMainBottomCode"><img ></li>
                            </div>
                        </div>
                    </div>

                </div>
            `);
        }
    },
    /** 数据更新 */
    dataFun: function () {
        this.showFun();
    },
    /** 显示 */
    showFun: function () {

        this.init(this.pSelf);

        $(this.self).addClass("active");
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {

        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;

        // 使用函数生成二维码
        view.generateQR('https://www.baidu.com').then(qrImage => {
            $(that.self + " .apkCodeDivMainLeftCode img").attr("src", qrImage);
        });

        that.eventFun();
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

        dm.stickFun($(this.self));

        // 下载扫码页
        var nextFun = function () {
            $(that.self + " #apkUseDiv").addClass("active");

            // 使用函数生成二维码
            view.generateQR('https://www.baidu.com').then(qrImage => {
                $(that.self + " .apkUseDivMainBottomCode img").attr("src", qrImage);
            });

        }
        /** 关闭 */
        clickFun(".apkCodeDivTopClose", function () {
            that.hideFun();
        });

        // 上传
        clickFun(".apkUpBtn", function () {
            $(that.self + " .apkUsetxt").html(i18next.t("扫描二维码上传文件"));
            nextFun();
        })
        // 下载
        clickFun(".apkDownBtn", function () {
            $(that.self + " .apkUsetxt").html(i18next.t("扫描二维码下载文件"));
            nextFun();
        })
        // 关闭下载扫码页,返回
        clickFun(".apkUseDivTopClose", function () {
            $(that.self + " #apkUseDiv").removeClass("active");
        })
    },
    // 生成二维码
    generateQR: async function (text) {
        try {
            const opts = {
                errorCorrectionLevel: 'H',
                type: 'image/png',
                quality: 0.9,
                margin: 1,
            };
            const qrImage = await QRCode.toDataURL(text, opts);

            return qrImage;
        } catch (err) {
            console.error(err);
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
        view.dataFun();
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
        _dmTool = objectArg.dmTool;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        view.pSelf = objectArg.dom;
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;