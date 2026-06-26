/** 初始化加载中 */
let _dmStore, _dmTool;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块标题 */
    title: "初始化加载页",
    /** 容器标识 */
    self: "#initLoadingPage",
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#initLoadingPage",
    /** 外层容器 */
    pSelf: "",
    state: {},
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append(`
                <div id="initLoadingPage">
                    <div class="welcome"></div>
                    <div class="bottomTip">
                        <div class="bottomTipLoading"></div>
                        <div class="bottomTipTxt"></div>
                        <div class="bottomTipBtn">`+ i18next.t("点击刷新") + `</div>
                    </div>
                </div>`);
        }
    },
    // 显示
    showFun: function () {
        this.init(this.pSelf);
        this.eventFun();
    },

    /** 隐藏 */
    hideFun: function (_destroy) {
        $(this.self).removeClass("active");
        $(this.self).remove();
    },
    // 更新
    update: function (_txt) {
        $(this.self + " .bottomTipTxt").html(_txt);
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

        /** 刷新 */
        clickFun(".bottomTipBtn", function () {

            _dmTool.alertBox.show({
                type: "warning",
                txt: i18next.t("确认进行刷新？"),
                btn: [{
                    t: "取消"
                }, {
                    t: "确认",
                    style: "warning",
                    fun: function () {
                        window.location.reload();
                    }
                }],
                isClose: true
            });
        });
    }
};

/** 模块业务 */
const logic = {
    show() {
        view.showFun();
    },
    /** 隐藏 */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
    // 更新显示提示
    update(_txt) {
        var _txt = _txt || '';
        view.update(_txt)
    }
};

$(function () {
    dm.addPlugin().then((pluginObj) => {
        _dmStore = pluginObj.dmStore;
        _dmTool = pluginObj.dmTool;
        view.pSelf = pluginObj.dom;
    });
})

export default Object.assign(state, logic);