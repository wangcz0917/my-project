/** 工具条 */

/** 页面样式 */
import './css/public.less';

/** 加载DOM页面 */
const DrawTool = function (obj, option, event) {
    /** 数据 */
    this.state = {
        /**
         * 传参 penSize penColor
         */
        option: {
            /** 批注色 */
            penColor: option.penColor || "",
            /** 批注粗细 */
            penSize: option.penSize || "",
            /** 是否默认开启 */
            status: option.status || false
        },
        /**
         * 事件
         */
        event: {
            pencolor: event.pencolor || null,
            pensize: event.pensize || null,

            tool: event.tool || null
        },
        /** 配置参数 */
        config: {
            /** 可选批注色 */
            colorList: [
                { id: '1', color: '#3A3A3A' },
                { id: '2', color: '#DD1D1D' },
                { id: '3', color: '#721DDD' },
                { id: '4', color: '#0000FF' },
                { id: '5', color: '#E0A616' },
                { id: '6', color: '#1EA4EF' }
            ],
            /** 可选批注笔触 */
            pensizes: [3, 5, 8, 12, 16, 20]
        }
    };

    /** 初始化 */
    this.init = function () {
        this.dom();
    };

    this.dom = function () {
        var that = this;
        // 和文件批注保持一致，去除保存按钮
        // <div class="drawBtn drawSave"><i></i><span>保存</span></div>
        $(obj).html(`
            <div class="drawTool">
                <div class="drawBtn drawEnd"><i></i><span>`+ i18next.t("取消") + `</span></div>
                <div class="drawBtn drawPen"><i></i><span>`+ i18next.t("画笔") + `</span></div>
                <div class="drawBtn drawRec"><i></i><span>`+ i18next.t("矩形") + `</span></div>
                <div class="drawBtn drawMove"><i></i><span>`+ i18next.t("移动") + `</span></div>
                <div class="drawBtn drawFont"><i></i><span>`+ i18next.t("文字") + `</span></div>
                <div class="drawBtn drawEraser"><i></i><span>`+ i18next.t("橡皮") + `</span></div>
                <div class="drawBtn drawClear"><i></i><span>`+ i18next.t("清空") + `</span></div>
                <div class="fPenBox">
                    <div class="fPenBoxColor"></div>
                    <div class="fPenBoxSize"></div>
                </div>
            </div>
            `);
        // <div class="drawBtn drawEllipse"><i></i><span>圆形</span></div>
        // <div class="drawBtn drawLine"><i></i><span>直线</span></div>
        // 协同时会有业务冲突，待定
        // <div class="drawBtn drawPrev"><i></i><span>撤销</span></div>
        // <div class="drawBtn drawNext"><i></i><span>重做</span></div>
        // <div class="drawBtn drawLaser"><i></i><span>激光</span></div>

        var penCT = ""
        for (var i = 0; i < that.state.config.colorList.length; i++) {
            var itemC = that.state.config.colorList[i];
            penCT += "<li data-color='" + itemC.color + "'  class='" + (itemC.color == that.state.option.penColor ? "active" : "") + "' style='background-color:" + itemC.color + "'></li>"
        }
        obj.find(".fPenBoxColor").html(penCT);

        var penT = ""
        for (var i = 0; i < that.state.config.pensizes.length; i++) {
            var itemS = that.state.config.pensizes[i];
            penT += "<li data-size='" + itemS + "' class='" + (itemS == that.state.option.penSize ? 'active' : '') + "' >"
            penT += "    <i style='width:" + itemS + "px;height:" + itemS + "px'></i>"
            penT += "</li>"
        }
        obj.find(".fPenBoxSize").html(penT);

        /** 颜色选择 */
        obj.find(".fPenBoxColor li").each(function () {
            $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                that.state.option.penColor = $(this).attr("data-color");
                $(this).parent().find("li").removeClass("active");
                $(this).addClass("active");
                that.state.event.pencolor(that.state.option.penColor);
            }))
        });
        /** 笔触选择 */
        obj.find(".fPenBoxSize li").each(function () {
            $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                that.state.option.penSize = $(this).attr("data-size");
                $(this).parent().find("li").removeClass("active");
                $(this).addClass("active");

                that.state.event.pensize(that.state.option.penSize);
            }))
        });

        /** 默认开启状态 */
        if (that.state.option.status) {
            $(obj).find(".drawEnd").hide();
            $(obj).find(".drawTool").addClass("active");
            $(obj).find(".drawPen").addClass("active");

            that.state.event.tool("pen");
        }
        else {
            $(obj).find(".drawTool").removeClass("active");
            $(obj).find(".drawPen").removeClass("active");
        }

        that.eventFun();
    };

    /** 绑定事件 */
    this.eventFun = function () {
        var that = this;

        document.addEventListener('click', this.penBoxClick);

        /** 取消批注 */
        $(obj).find(".drawEnd").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            $(obj).find(".drawTool").removeClass("active");
            $(obj).find(".drawPen").removeClass("active");
            that.state.event.tool("mouse");
        }))

        /** 开启批注 */
        $(obj).find(".drawPen").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if (!$(this).hasClass("active")) {
                $(obj).find(".drawBtn").removeClass("active");
                $(this).addClass("active")
                $(obj).find(".drawTool").addClass("active");

                that.state.event.tool("pen");
            }
            $(obj).find(".fPenBox").addClass("active");
        }))

        /** 矩形 */
        $(obj).find(".drawRec").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if (!$(this).hasClass("active")) {
                $(obj).find(".drawBtn").removeClass("active");
                $(this).addClass("active");

                that.state.event.tool("rect");
            }
            $(obj).find(".fPenBox").addClass("active");
        }))

        /** 圆形 */
        $(obj).find(".drawEllipse").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if (!$(this).hasClass("active")) {
                $(obj).find(".drawBtn").removeClass("active");
                $(this).addClass("active");

                that.state.event.tool("ellipse");
            }
            $(obj).find(".fPenBox").addClass("active");
        }))

        /** 直线 */
        $(obj).find(".drawLine").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if (!$(this).hasClass("active")) {
                $(obj).find(".drawBtn").removeClass("active");
                $(this).addClass("active");

                that.state.event.tool("line");
            }
            $(obj).find(".fPenBox").addClass("active");
        }))

        /** 上一步 */
        $(obj).find(".drawPrev").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            that.state.event.tool("prev");
        }))

        /** 下一步 */
        $(obj).find(".drawNext").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            that.state.event.tool("next");
        }))

        // 激光笔
        // $(obj).find(".drawLaser").unbind().bind("click",$.debounce(dm.clickDelay,  function () {
        //     if (!$(this).hasClass("active")) {
        //         $(obj).find(".drawBtn").removeClass("active");
        //         $(this).addClass("active");

        //         $(obj).find(".fPenBox").addClass("active");
        //         that.state.event.tool("laser");
        //     }
        // }))

        /** 选择移动 */
        $(obj).find(".drawMove").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if (!$(this).hasClass("active")) {
                $(obj).find(".drawBtn").removeClass("active");
                $(this).addClass("active");
                that.state.event.tool("select");
            }
        }))

        /** 文字 */
        $(obj).find(".drawFont").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if (!$(this).hasClass("active")) {
                $(obj).find(".drawBtn").removeClass("active");
                $(this).addClass("active");
                that.state.event.tool("text");
            }
        }))

        /** 橡皮 */
        $(obj).find(".drawEraser").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if (!$(this).hasClass("active")) {
                $(obj).find(".drawBtn").removeClass("active");
                $(this).addClass("active");
                that.state.event.tool("clear");
            }
        }))

        /** 清屏 */
        $(obj).find(".drawClear").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            that.state.event.tool("clearAll");
        }))

        /** 保存 */
        $(obj).find(".drawSave").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            that.state.event.tool("save");
        }))
    };

    /** 监听笔触点击框 */
    this.penBoxClick = function (event) {
        let isSelf1 = document.getElementsByClassName('fPenBox')[0] ? document.getElementsByClassName('fPenBox')[0].contains(event.target) : false;
        let isSelf2 = document.getElementsByClassName('drawPen')[0] ? document.getElementsByClassName('drawPen')[0].contains(event.target) : false;
        let isSelf3 = document.getElementsByClassName('drawRec')[0] ? document.getElementsByClassName('drawRec')[0].contains(event.target) : false;
        if (!isSelf1 && !isSelf2 && !isSelf3) {
            $(obj).find(".fPenBox").removeClass("active");
        }
        else { }
    };

    /** 被协同时，批注||鼠标 */
    this.btnStatus = function (t) {
        /** 鼠标模式 */
        if (t == "mouse") {
            $(obj).find(".drawTool").removeClass("active");
            $(obj).find(".drawBtn").removeClass("active");

            this.state.event.tool("mouse");
        }
        /** 批注模式 */
        else if (t == "pen") {
            $(obj).find(".drawBtn").removeClass("active");
            $(obj).find(".drawPen").addClass("active")
            $(obj).find(".drawTool").addClass("active");

            this.state.event.tool("pen");
        }
    };

    /** 清除 */
    this.clear = function () {
        document.removeEventListener('click', this.penBoxClick);

        $(obj).find(".drawEnd").unbind();
        $(obj).find(".drawPen").unbind();
        $(obj).find(".drawRec").unbind();
        $(obj).find(".drawEllipse").unbind();
        $(obj).find(".drawLine").unbind();
        $(obj).find(".drawPrev").unbind();
        $(obj).find(".drawNext").unbind();
        // $(obj).find(".drawLaser").unbind();
        $(obj).find(".drawMove").unbind();
        $(obj).find(".drawFont").unbind();
        $(obj).find(".drawEraser").unbind();
        $(obj).find(".drawClear").unbind();
        $(obj).find(".drawSave").unbind();
    }

    this.init();
}

export default DrawTool;