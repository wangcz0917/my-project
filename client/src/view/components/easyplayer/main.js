/** 使用easyplayer播放信号 */
/** 页面样式 */
import './css/public.less';

var _dmClient, _dmApi, _dmTool;

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#easyPlayerShare",
    /** 外层容器 */
    pSelf: null,
    // 播放器
    player: null,
    /** 数据 */
    state: {},
    /** 初始化 */
    init: function (_dom) {

        if (!$(this.self).length) {
            $(_dom).append(`
                <div id="easyPlayerShare">
                    <div class="easyPlayerShareClose"><i></i></div>
                    <div id="playerBox"></div>
                </div>
            `);
        }
    },
    /** 显示 */
    showFun: async function (_url) {
        var that = this;
        that.init(that.pSelf);
        $(that.self).addClass("active");
        that.eventFun();

        // 大屏不显示关闭按钮
        if (dm.sysEnum.nodeType.bigScreen == _dmApi.node.nodeType) {
            $(this.self + " .easyPlayerShareClose").hide();
        }

        // 关闭重复打开窗口
        if (that.player) {
            await that.player.destroy();
            that.player = null;
        }

        // 创建信号播放器
        that.player = new EasyPlayerPro(
            document.getElementById('playerBox'),
            {
                stretch: true,
                hasAudio: true,
                loadingText: i18next.t('加载中...'),
                videoBuffer: 1
            },
        );
        // _url = "http://192.168.1.104:8081/live?port=1935&app=live&stream=livestream";
        // 播放信号 
        that.player.play(_url)
            .then((e) => { console.log("then", e); })
            .catch((e) => { console.log("catch", e); });
    },
    /** 隐藏 */
    hideFun: function () {

        if (this.player) {
            this.player.destroy()
            this.player = null
        }

        $(this.self).hide();

        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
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

        /** 返回 */
        clickFun(".easyPlayerShareClose", function () {
            that.hideFun();
        });

    }
};

const logic = {
    /**
     * RTC视频播放 播流 _url 完整的webrtc路径 webrtc://192.168.88.33/live/live200
     * @param {*} url 播放地址
     * @param {*} successCallback 回调方法 在推流成功会回调
     * @param {*} failureCallback 回调方法 在推流失败会回调
     */
    startPlay: function (url, successCallback, failureCallback) {
        console.log("easyPlayer 播流 开始", url);
        if (url) {
            view.showFun(url);
        }
        else {
            _dmTool.tip.show("地址为空，无法播放");
        }
    },

    /** 隐藏 */
    stopPlay: function () {
        console.log("easyPlayer 播流 关闭")
        view.hideFun();
    },
};

$(function () {
    dm.addPlugin().then((pluginObj) => {
        _dmClient = pluginObj.dmClient;
        _dmApi = pluginObj.dmApi;
        _dmTool = pluginObj.dmTool;
        view.pSelf = pluginObj.dom;
    });
})

export default logic;