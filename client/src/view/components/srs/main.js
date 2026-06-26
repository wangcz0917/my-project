/** srs推流及播放 */
/** 页面样式 */
import './css/public.less';

import "./js/lib/adapter-7.4.0.js";
import { SrsError, SrsRtcPublisherAsync, SrsRtcPlayerAsync } from "./js/lib/srs.sdk.js";
import "./js/lib/winlin.utility.js";
import "./js/lib/srs.page.js";

var _dmClient, _dmApi, _dmTool;

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#srsShare",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {

    },
    /** 初始化 */
    init: function (_dom) {

        if (!$(this.self).length) {
            $(_dom).append(`
                <div id="srsShare">
                    <div class="srsShareInfo">
                        <div class="srsShareInfoI"></div>
                        <div>`+ i18next.t("信号获取中...") + `</div>
                    </div>
                    <div class="srsShareClose"><i></i></div>
            
                    <video controls autoplay src=""></video>
                </div>
            `);
        }
    },
    /** 显示 */
    showFun: function () {
        this.init(this.pSelf);
        $(this.self).addClass("active");
        this.eventFun();

        // 大屏不显示关闭按钮
        if (dm.sysEnum.nodeType.bigScreen == _dmApi.node.nodeType) {
            $(this.self + " .srsShareClose").hide();
        }

    },
    /** 隐藏 */
    hideFun: function (_destroy) {

        $(this.self).hide();
        $(this.self + " .srsShareInfo").hide();
        $(this.self + " video").hide();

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
        clickFun(".srsShareClose", function () {
            that.hideFun();
        });

    }
};


// 获取当前设备的音频源（自动获取 当前设备要有）
var audioDeviceId = '';
// 获取当前设备的视频源（自动获取 当前设备要有）
var videoDeviceId = '';

const logic = {

    // 新推流路径 从后台获取当前srs服务地址
    srsUrlPath: "webrtc://192.168.88.33/live/livestream",

    // Global handler to do cleanup when republishing.
    sdk: null,

    init: function () {
        // 平板不进行检测，避免出现摄像头授权提示
        if (!(_dmTool.equipmentType.sysType == 'az' || _dmTool.equipmentType.sysType == 'ios')) {
            // 检测环境
            try {
                navigator.mediaDevices.enumerateDevices().then((device) => {
                    console.log(device)
                    device.forEach((item) => {
                        if (item.label === 'UScreenCapture' || item.label === 'screen-capture-recorder') {
                            videoDeviceId = item.deviceId;
                        }
                        if (item.label.split("立体声混音").length > 1 || item.label === 'Speaker (e2eSoft VAudio)' || item.label === 'Line 1 (Virtual Audio Cable)' || item.label === 'CABLE Input (VB-Audio Virtual Cable)') {
                            audioDeviceId = item.deviceId;
                        }
                    })
                    console.info(device);
                })
            } catch (e) {
    
            }
        }
    },

    /**
     * RTC推流当前画面
     * url 推流地址
     * successCallback  回调方法 在推流成功会回调
     * failureCallback  回调方法 在推流失败会回调
     */
    startPublish: function (url, successCallback, failureCallback) {
        var that = this;
        console.log("srs 推流 地址：", url)

        if (this.sdk) {
            this.sdk.close();
        }

        if (audioDeviceId == '') {
            var audioData = false
        } else {
            var audioData = {
                deviceId: audioDeviceId
            }
        }

        var constraints = {
            audio: audioData,
            video: {
                deviceId: videoDeviceId,
                width: { ideal: window.screen.width, max: window.screen.width },
                height: { ideal: window.screen.height, max: window.screen.height },
            }
        };

        this.sdk = new SrsRtcPublisherAsync(constraints);

        this.srsUrlPath = url;

        this.sdk.publish(this.srsUrlPath).then(function (session) {
            if (successCallback) {
                // 回调倒计时 防止发送太快，模糊问题
                setTimeout(function () {
                    successCallback()
                }, 1000)
            }

        }).catch(function (reason) {
            // Throw by that.sdk.
            if (reason instanceof SrsError) {
                if (reason.name === 'HttpsRequiredError') {
                    alert(i18next.t(`WebRTC推流必须是HTTPS或者localhost：`) + `${reason.name} ${reason.message}`);
                } else {
                    alert(`${reason.name} ${reason.message}`);
                }
            }
            // See https://developer.mozilla.org/en-US/docs/Web/API/MediaDevices/getUserMedia#exceptions
            if (reason instanceof DOMException) {
                if (reason.name === 'NotFoundError') {
                    alert(i18next.t(`找不到麦克风和摄像头设备：`) + `getUserMedia ${reason.name} ${reason.message}`);
                } else if (reason.name === 'NotAllowedError') {
                    alert(i18next.t(`你禁止了网页访问摄像头和麦克风：`) + `getUserMedia ${reason.name} ${reason.message}`);
                } else if (['AbortError', 'NotAllowedError', 'NotFoundError', 'NotReadableError', 'OverconstrainedError', 'SecurityError', 'TypeError'].includes(reason.name)) {
                    alert(`getUserMedia ${reason.name} ${reason.message}`);
                }
            }
            // 推流数据清除对应的内容
            that.sdk.close();
            // 推流失败
            if (failureCallback) {
                failureCallback(reason)
            }
        });
    },
    // 停止推流
    stopPublish: function () {
        if (this.sdk) {
            this.sdk.close();
        }
    },

    /**
     * RTC视频播放 播流 _url 完整的webrtc路径 webrtc://192.168.88.33/live/live200
     * @param {*} url 播放地址
     * @param {*} successCallback 回调方法 在推流成功会回调
     * @param {*} failureCallback 回调方法 在推流失败会回调
     */
    startPlay: function (url, successCallback, failureCallback) {
        console.log("srs 播流 开始", url)

        view.showFun();

        var that = this;

        this.srsUrlPath = url;

        $('#srsShare video').prop('muted', false);

        // Close PC when user replay.
        if (this.sdk) {
            this.sdk.close();
        }

        this.sdk = new SrsRtcPlayerAsync();

        // https://webrtc.org/getting-started/remote-streams
        $('#srsShare video').prop('srcObject', this.sdk.stream);
        // Optional callback, SDK will add track to stream.
        // sdk.ontrack = function (event) { console.log('Got track', event); sdk.stream.addTrack(event.track); };

        // For example: webrtc://r.ossrs.net/live/livestream
        this.sdk.play(this.srsUrlPath).then(function (session) {
            $('#srsShare,.srsShareInfo').css("display", "flex");
            $('#srsShare video').prop('srcObject', that.sdk.stream);
            $('#srsShare video').show();
            setTimeout(function () {
                $(".srsShareInfo").hide();
            }, 4000)
            if (successCallback) {
                successCallback();
            }
        }).catch(function (reason) {
            that.sdk.close();
            console.error(reason);
            _dmClient.set.openOutsideBrowser(that.srsUrlPath)
            if (failureCallback) {
                failureCallback();
            }
        });
    },

    /** 隐藏 */
    stopPlay: function () {
        console.log("srs 播流 关闭")
        if (this.sdk) {
            this.sdk.close();
        }
        view.hideFun();
    },
};

$(function () {
    dm.addPlugin().then((pluginObj) => {
        _dmClient = pluginObj.dmClient;
        _dmApi = pluginObj.dmApi;
        _dmTool = pluginObj.dmTool;
        view.pSelf = pluginObj.dom;

        // 检测运行环境
        logic.init();
    });
})

export default logic;