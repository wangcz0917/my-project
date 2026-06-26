/** 加载中提示 */

/** 页面样式 */
import './css/public.less';

/** 模块视图 */
const view = {

    /** 容器标识 */
    self: "#loadTip",
    /** 外层容器 */
    pSelf: null,

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append(`
            <div id="loadTip">
                <div class="loadTipDiv">
                    <div class="loadTipClose"></div>
                    <div class="loadTipDivTag"></div>
                    <div class="loadTipDivT">`+ i18next.t("加载中") + `</div>
                </div>
                <div class="loadTipBg"></div>
            </div>`);
        }
    },

    /** 显示加载 */
    showFun: function (txt, type) {
        var that = this;

        this.init(this.pSelf);

        $(this.self).find(".loadTipDivT").html(txt);
        dm.stickFun($(this.self));

        $(function () {
            $(that.self).addClass("active");

            if (type) {
                $(that.self).addClass("noBg");
            } else {
                $(that.self).removeClass("noBg");
            }

            $(that.self).find(".loadTipClose").show().unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
                that.hideFun();
            }));
        })
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        $(this.self).removeClass("active noBg");
        dm.stickFun($(this.self), "no");
        $(this.self).remove();
    }

}

/** 显示 */
function show(txt, type) {
    view.showFun(txt, type);
};
/** 隐藏 */
function hide(_destroy) {
    view.hideFun(_destroy);
}

$(function () {
    dm.addPlugin().then((pluginObj) => {
        view.pSelf = pluginObj.dom;
    });
})

export { show, hide };