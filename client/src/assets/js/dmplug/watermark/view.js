/** 水印 */
import './public.less';

const watermark = {

    /** 容器标识 */
    self: ".watermark",

    /**
     * 显示
     * @param {*} uname 显示名 
     * @param {*} ntime 显示日期时间
     * @param {*} op 透明度
     */
    show: function (uname, ntime, op) {
        var op = op || 0.06;
        var waterSumNum = 100;
        var oldleftNum = 0;
        var maxI = 0;
        var kT = 0;
        if (!$(this.self).length) {
            $("body").append("<div class='watermark'></div>");
        }
        for (var i = 1; i <= waterSumNum; i++) {
            var itemT = "<p id='waterSum_" + i + "'>" + (uname ? uname : "") + "<i>" + ntime + "</i></p>";
            $(this.self).append(itemT);
            var leftT = Number(document.getElementById("waterSum_" + i).offsetLeft);
            if (leftT > oldleftNum) {
                oldleftNum = leftT;
                maxI = i;
            }
            if (leftT < oldleftNum && kT == 0) {
                var top = $("#waterSum_1").css("margin-top").substring(0, $("#waterSum_1").css("margin-top").indexOf('p'));
                var bottom = $("#waterSum_1").css("margin-bottom").substring(0, $("#waterSum_1").css("margin-bottom").indexOf('p'));
                var pHeight = $("#waterSum_1").height();
                var totalHeight = Number(top) + Number(pHeight) + Number(bottom);
                var Hnum = Math.round($("body").height() / (totalHeight / 1.3));
                waterSumNum = Hnum * maxI;
                kT++;
            }
        }
        $(this.self).css({ "opacity": op });
    },
    /** 隐藏 */
    hide: function () {
        $(this.self).remove();
    }

}
export default watermark;