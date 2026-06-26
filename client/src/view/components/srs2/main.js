// srs播放时，国产化浏览器版本过低，升级并打开第三方浏览器方案 
import '../srs/css/public.less';

import "../srs/js/lib/adapter-7.4.0.js";
import { SrsError, SrsRtcPublisherAsync, SrsRtcPlayerAsync } from "../srs/js/lib/srs.sdk.js";
import "../srs/js/lib/winlin.utility.js";
import "../srs/js/lib/srs.page.js";

import dmClient from '../../../store/interface/node/main.js';

const logic = {

    sdk: null,
    init: function () {

        /** 获取地址栏参数 */
        var getUrlParam = function (name) {
            var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)");
            var r = window.location.search.substr(1).match(reg);
            if (r != null) return decodeURIComponent(r[2]); return null;
        }

        $(".srsShareClose").off().on("click", function () {
            dmClient.set.closeOutsideBrowser();
        })

        logic.startPlay(
            getUrlParam("url"),
            function () { },
            function () { }
        );
    },

    /**
     * RTC视频播放 播流 _url 完整的webrtc路径 webrtc://192.168.88.33/live/live200
     * @param {*} url 播放地址
     * @param {*} successCallback 回调方法 在推流成功会回调
     * @param {*} failureCallback 回调方法 在推流失败会回调
     */
    startPlay: function (url, successCallback, failureCallback) {
        console.log("srs 播流 开始", url)

        var that = this;

        this.srsUrlPath = url;

        $('#srsShare video').prop('muted', false);

        if (this.sdk) {
            this.sdk.close();
        }

        this.sdk = new SrsRtcPlayerAsync();

        $('#srsShare video').prop('srcObject', this.sdk.stream);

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
            if (failureCallback) {
                failureCallback();
            }
        });
    }
};

$(function () {
    logic.init();
})