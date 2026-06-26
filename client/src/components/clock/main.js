/** 计时器 */
let _dmTool;

/** 页面样式 */
import './css/public.less';

/** 外层容器 */
var pSelf = null;

class ClockTip {
    /**
     * 显示
     * @param {object} _data =
     * {
     *     isBackSet 是否为倒计时
     *     timeNum 倒计时开始时间 s
     *     isShow 是否显示计时框
     *     setEnd 计时结束回调
     *     setChange 计时过程,每秒的变化回调
     * } 
     */
    constructor(_data) {
        var that = this;
        /** 容器标识 */
        this.self = "clockTip" + parseInt(Math.random() * 100000);
        /** 计时 */
        this.setTime = null;

        $(pSelf).append(`<div class="clockTip ` + this.self + `" style="` + (!_data.isShow ? "display:none" : "") + `"><span class="title"></span><p class="time"></p></div>`);

        this.self = "." + this.self;

        // 计时提示
        if (_data.isBackSet) {
            $(this.self).find("span.title").html(i18next.t("倒计时"));
        }
        else {
            $(this.self).find("span.title").html(i18next.t("计时器"));
        }

        // 重置拖动
        try { $(this.self).draggable('destroy') } catch (e) { }
        $(this.self).draggable({
            containment: [0, 0, $(window).width() - $(this.self).width(), $(window).height() - $(this.self).height()],
            scroll: false
        })

        if (this.setTime) {
            clearTimeout(this.setTime);
        }
        function updateTime() {

            if (_data.isBackSet && _data.timeNum == 0) {
                if (this.setTime) {
                    clearTimeout(this.setTime);
                }
                // 回调
                if (_data.setEnd) {
                    _data.setEnd(that);
                }
                // 倒计时结束后，允许关闭
                $(that.self).unbind("click").bind("click", $.debounce(dm.clickDelay, function () {
                    that.destroy();
                    _dmTool.tip.show("计时器已关闭！");
                }))
            }
            else {
                if (_data.isBackSet && _data.timeNum < 60) {
                    $(that.self).addClass("warning");
                }
                else {
                    if ($(that.self).hasClass("warning")) {
                        $(that.self).removeClass("warning");
                    }
                }
                if (_data.setChange) {
                    _data.setChange(_data.timeNum);
                }

                // 计时
                that.setTime = setTimeout(updateTime, 1000);
            }
            var timeStr = "<span>" + zeroPadding(parseInt(_data.timeNum / 3600), 2) + '</span><span>:</span><span>' + zeroPadding(parseInt(parseInt(_data.timeNum % 3600) / 60), 2) + '</span><span>:</span><span>' + zeroPadding(_data.timeNum % 60, 2) + '</span>';
            $(that.self).find(".time").html(timeStr);
            _data.isBackSet ? _data.timeNum-- : _data.timeNum++;
        };
        updateTime();

        function zeroPadding(num, digit) {
            var zero = '';
            for (var i = 0; i < digit; i++) {
                zero += '0';
            }
            return (zero + num).slice(-digit);
        }
    }

    /** 销毁 */
    destroy(_destroy) {
        if (this.setTime) {
            clearTimeout(this.setTime);
        }
        /** 销毁 */
        try { $(this.self).draggable('destroy') } catch (e) { }
        $(this.self).unbind("click");
        $(this.self).removeClass("warning").hide().remove();
    }
}


$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;

        dm.addPlugin().then((pluginObj) => {
            pSelf = pluginObj.dom;
        });
    });
})

export default ClockTip;