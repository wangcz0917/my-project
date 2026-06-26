/** 底部消息 */
let _dmApi, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: ".news",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        /** 记时 */
        setTime: null,
        /** 消息对象 */
        newsObj: {
            /** HJFW,JLTS */
            type: "",
            userId: "",
            title: "",
            txt: "",
            time: ""
        }
    },

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append(`        
                <div class="news">
                    <i></i>
                    <div class="newsClose"></div>
                    <div class="newsMain">
                        <div class="newsMainName"></div>
                        <div class="newsMainTxt"></div>
                        <div class="newsMainT">
                            <span></span>
                            <label>
                                <span>`+ i18next.t("点击立即查看") + `</span>
                                <i></i>
                            </label>
                        </div>
                    </div>
                </div>`);
        }
    },

    /** 数据更新 */
    dataFun: function (obj) {

        this.init(this.pSelf);

        this.state.newsObj = obj;

        this.showFun();
        this.eventFun();
    },

    /** 显示 */
    showFun: function () {
        var that = this;

        if ($(that.self) && $(".icon" + that.state.newsObj.type).length) {
            $(that.self + " .newsMainName").html(that.state.newsObj.title);
            $(that.self + " .newsMainTxt").html(that.state.newsObj.txt);
            $(that.self + " .newsMainT>span").html(that.state.newsObj.time);

            dm.stickFun($(that.self));

            $(function () {
                $(that.self).addClass("active");
            })

            // 是否在视图内
            function isElementVisible(el) {
                const rect = el.getBoundingClientRect();
                const viewHeight = window.innerHeight || document.documentElement.clientHeight;
                const viewWidth = window.innerWidth || document.documentElement.clientWidth;
                const isVisible = rect.top >= 0 && rect.left >= 0 && rect.bottom < viewHeight && rect.right < viewWidth;
                return isVisible;
            }

            const _element = document.getElementsByClassName("icon" + that.state.newsObj.type + "")[0];
            var rLen = $(".icon" + that.state.newsObj.type).offset().left - $(that.self).offset().left + $(".icon" + that.state.newsObj.type).width() / 2 - $(that.self + ">i").outerWidth() / 2;
            if (isElementVisible(_element) && rLen > 10) {
                $(that.self + ">i").css({
                    "left": rLen + "px",
                }).show();
            }
            else {
                $(that.self + ">i").hide();
            }

            if (that.state.setTime) {
                clearTimeout(that.state.setTime);
            }
            that.state.setTime = setTimeout(function () {
                clearTimeout(that.state.setTime);
                that.hideFun();
            }, 10000);

            /** 点击关闭 */
            $(that.self).find(".newsClose").unbind().bind("click", $.debounce(dm.clickDelay, function () {
                that.hideFun();
            }))
        }
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        $(this.self).removeClass("active");
        dm.stickFun($(this.self), "no");
        $(this.self).remove();
    },

    /** 事件绑定 */
    eventFun: function () {
        var that = this;
        $(that.self).find(".newsMain").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if (that.state.newsObj.type == "JLTS") {
                dm.getModule("LTK").then((moduleObj) => {
                    /** 打开最后收到的人进行聊天 */
                    moduleObj.getNoReadChat().then((noReadChat) => {
                        if (noReadChat.length > 0) {
                            dm.showModule("LTK", { userId: noReadChat[noReadChat.length - 1].userId });
                        }
                    })
                })
            }
            if (that.state.newsObj.type == "WLZT") {
                _dmTool.alertBox.show({
                    type: "warning",
                    id: "websocketErr",
                    txt: i18next.t("服务连接异常，是否刷新重新获取数据？"),
                    btn: [{
                        t: "取消",
                    },
                    {
                        t: "确认",
                        style: "default",
                        fun: function () {
                            _dmStore.downfile.stopDownloadFile();
                            window.location.reload();
                        }
                    }],
                });
            }
            else {
                var iconObj = dm.searchPage(that.state.newsObj.type);
                if (iconObj) {
                    iconObj[0].step();
                }
            }
            $(that.self).removeClass("active");
        }));
    }

}

/** 显示 */
function show(obj) {
    view.dataFun(obj);
};

/** 隐藏 */
function hide(_destroy) {
    view.hideFun(_destroy);
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmStore = objectArg.dmStore;

        dm.addPlugin().then((pluginObj) => {
            view.pSelf = pluginObj.dom;
        });
    });
});

export { show, hide };