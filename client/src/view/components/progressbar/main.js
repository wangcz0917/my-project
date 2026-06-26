/** 进度条 */
let _dmApi, _dmStore, _dmTool;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 是否正在下载中 */
    status: false,
    // 是否显示小进度
    minStatus: false,
    // 是否隐藏了进入系统栏
    isHideIntoBar: false,
    // 是否在进入系统页显示小进度条
    systemPageProgress: false,
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: ".progressBar",
    minSelf: ".minProgress",
    /** 外层容器 */
    pSelf: null,
    // 完成提示倒计时对象
    endSet: null,

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            /** 判断当前是否是大屏 */
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                $(_dom).append(`
                <div class="progressBar style1">
                    <div>
                        <label>0%</label>
                        <span></span>
                    </div>
                </div>`);
            }
            else {
                $(_dom).append(`
                    <!--进度条-->
                    <div class="progressBar style2">
                        <div>
                            <label>0%</label>
                            <span></span>
                        </div>
                        <span>`+ i18next.t("数据加载中，请稍候...") + `</span>
                    </div>

                    <!--迷你进度条-->
                    <div class="minProgress">                        
                        <div class="minProgressBox">
                            <div class="minProgressBoxCircle">
                                <div class="minProgressBoxCircleOut"></div>
                                <div class="minProgressBoxCircleIn"></div>
                                <div class="minProgressBoxCircleTxt">`+ i18next.t("资料") + `<br>` + i18next.t("下载中") + `</div>
                                <div class="minProgressBoxCircleHideR">
                                    <div class="rotateL">
                                        <div class="blockerL">
                                            <div class="minProgressBoxCircleHideL">
                                                <div class="rotateR">
                                                    <div class="blockerR"></div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                `);
            }
            if (dm.sysThemeCustom) {
                $(this.self).addClass("solidColor");
            }
        }
    },
    /**  */
    showFun: function (_progress) {
        var that = this;

        this.init(this.pSelf);
        if ((_dmStore.login.judgeSeat || state.systemPageProgress) && _dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen) {
            _progress = _progress >= 100? 100 : _progress;
            clearTimeout(that.endSet);
            if (_progress <= 50) {
                $(this.minSelf + " .minProgressBoxCircle").addClass("less50");
                $(this.minSelf + " .rotateL").css({ "transform": "rotate(0deg)" });
                $(this.minSelf + " .rotateR").css({ "transform": "rotate(-" + (180 - 180 / 50 * _progress) + "deg)" });
            }
            else {
                $(this.minSelf + " .minProgressBoxCircle").removeClass("less50");
                $(this.minSelf + " .rotateL").css({ "transform": "rotate(" + (180 / 50 * (_progress - 50)) + "deg)" })
                $(this.minSelf + " .rotateR").css({ "transform": "rotate(0deg)" });
            }

            if (dm.isZhLang()) {
                // 交叉显示文字提示和进度
                if (parseInt(_progress / 10) % 2) {
                    $(this.minSelf + " .minProgressBoxCircleTxt").html(parseInt(_progress) + "%").addClass("single");
                }
                else {
                    $(this.minSelf + " .minProgressBoxCircleTxt").html("资料<br>下载中").removeClass("single");
                }
            }
            else {
                $(this.minSelf + " .minProgressBoxCircleTxt").html(parseInt(_progress) + "%").addClass("single");
            }

            if (_progress >= 100) {
                state.minStatus = false;
                if (dm.isZhLang()) {
                    $(this.minSelf + " .minProgressBoxCircleTxt").html(i18next.t("完成") + "<br>" + i18next.t("下载")).removeClass("single");
                }
                else {
                    $(this.minSelf + " .minProgressBoxCircleTxt").html("Ready<br>OK").removeClass("single");
                }
                that.endSet = setTimeout(function () {
                    $(that.minSelf).hide();
                }, 3000);
            }
            else {
                if (state.minStatus && !$(this.minSelf).is(":visible")) {
                    state.minStatus = false;
                }
                if (!state.minStatus) {
                    state.minStatus = true;
                    $(this.minSelf).show();
                }
            }
        }
        else if (state.status) {
            $(this.minSelf).remove();
            $(".progressBar>span").html(i18next.t("已下载") + _dmStore.downfile.downendFileIds.length + i18next.t("个") + "，" + i18next.t("共") + _dmStore.downfile.fileSum + i18next.t("个文件"))

            $(this.self).addClass("active");
            $(".progressBar>div>label").html(_progress + "%").css({
                "left": _progress + "%"
            });
            $(".progressBar>div>span").css({
                "width": _progress + "%"
            });
            if (_progress >= 100) {
                this.hideFun();
                dm.getModule("JRXT").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.bindHandFun();
                    state.isHideIntoBar = false;
                })
            } else {
                if (!state.isHideIntoBar) {
                    dm.getModule("JRXT").then((moduleObj) => {
                        if (!moduleObj) return;
                        moduleObj.hideLogin();
                        state.isHideIntoBar = true;
                    })
                }
            }
        }

    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        state.status = false;
        $(this.self).removeClass("active");
        $(this.self).remove();
        $(this.minSelf).remove();
    }
};

/** 模块业务 */
const logic = {
    /**
     * 显示 初始进入显示文件下载进度
     * @param {object} _obj 
     */
    show(_obj) {
        view.showFun(_obj);
    },
    /** 隐藏 */
    hide(_destroy) {
        view.hideFun(_destroy);
    }
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmStore = objectArg.dmStore;
        _dmTool = objectArg.dmTool;

        dm.addPlugin().then((pluginObj) => {
            view.pSelf = pluginObj.dom;
        });
    });
})

export default Object.assign(state, logic);