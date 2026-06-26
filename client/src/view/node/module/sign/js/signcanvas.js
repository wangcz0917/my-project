/** 画板 */
var dmCanvas = function (obj) {
    /** DOM对象 */
    this.canvas = null;
    /** jquery对象 */
    this.canvasObjDiv = null;
    /** canvas内容 */
    this.sCommentContext = null;
    /** 离头部距离 */
    this.topLen = 0;
    this.leftLen = 0;
    /** 是否下笔 */
    this.isDraw = false;
    /** 笔触颜色 */
    this.color = "#e0e0e1";

    /** 定义宽高 */
    this.reSize = function (pDiv) {
        var sSignCanvas = document.getElementsByClassName(obj)[0];
        sSignCanvas.width = $("." + pDiv).eq(0).width();
        sSignCanvas.height = $("." + pDiv).eq(0).height();

        this.canvasObjDiv = $("." + obj).eq(0);

        this.topLen = parseInt($(this.canvasObjDiv).position().top);
        this.leftLen = parseInt($(this.canvasObjDiv).position().left);

        this.canvasObjDiv.unbind();
        this.bindTouchMouseFun();
        this.isDraw = false;

    };

    /** 事件绑定 */
    this.bindTouchMouseFun = function () {
        const canvas = this.canvas;
        const context = this.sCommentContext;
        let lineWidth = 0
        let isMousedown = false
        let points = []
        var that = this;

        for (const ev of ["touchstart", "mousedown"]) {
            canvas.addEventListener(ev, function (e) {
                let pressure = 0.1;
                let x, y;
                if (e.touches && e.touches[0] && typeof e.touches[0]["force"] !== "undefined") {
                    if (e.touches[0]["force"] > 0) {
                        pressure = e.touches[0]["force"]
                    }
                    x = e.touches[0].pageX
                    y = e.touches[0].pageY
                } else {
                    /** pressure = 1.0 */
                    x = e.pageX
                    y = e.pageY
                }

                isMousedown = true

                lineWidth = 8;//Math.log(pressure + 1) * 40
                /** pressure * 50; */
                context.lineWidth = lineWidth > 10 ? 10 : lineWidth;

                context.strokeStyle = that.color
                context.lineCap = 'round'
                context.lineJoin = 'round'

                x = x - that.leftLen + context.lineWidth / 2;// + context.lineWidth;
                y = y - that.topLen + context.lineWidth / 2;// + context.lineWidth;

                context.beginPath()
                context.moveTo(x, y)

                points.push({
                    x,
                    y,
                    lineWidth
                })
            })
        }

        for (const ev of ['touchmove', 'mousemove']) {
            canvas.addEventListener(ev, function (e) {
                if (!isMousedown) return
                e.preventDefault()
                let pressure = 0.1
                let x, y
                if (e.touches && e.touches[0] && typeof e.touches[0]["force"] !== "undefined") {
                    if (e.touches[0]["force"] > 0) {
                        pressure = e.touches[0]["force"]
                    }
                    x = e.touches[0].pageX
                    y = e.touches[0].pageY
                } else {
                    /** pressure = 1.0 */
                    x = e.pageX
                    y = e.pageY


                }

                /** smoothen line width */
                lineWidth = 8;//(Math.log(pressure + 1) * 40 * 0.2 + lineWidth * 0.8)

                x = x - that.leftLen + context.lineWidth / 2;// + context.lineWidth;
                y = y - that.topLen + context.lineWidth / 2;// + context.lineWidth;

                points.push({
                    x,
                    y,
                    lineWidth
                })

                context.strokeStyle = that.color
                context.lineCap = 'round'
                context.lineJoin = 'round'

                if (points.length >= 3) {
                    const l = points.length - 1
                    const xc = (points[l].x + points[l - 1].x) / 2
                    const yc = (points[l].y + points[l - 1].y) / 2
                    context.lineWidth = points[l - 1].lineWidth
                    context.quadraticCurveTo(points[l - 1].x, points[l - 1].y, xc, yc)
                    context.stroke()
                    context.beginPath()
                    context.moveTo(xc, yc)
                    that.isDraw = true;
                }
            })
        }

        for (const ev of ['touchend', 'touchleave', 'mouseup']) {
            canvas.addEventListener(ev, function (e) {
                let pressure = 0.1;
                let x, y;
                e.stopPropagation();
                if (e.touches && e.touches[0] && typeof e.touches[0]["force"] !== "undefined") {
                    if (e.touches[0]["force"] > 0) {
                        pressure = e.touches[0]["force"]
                    }
                    x = e.touches[0].pageX
                    y = e.touches[0].pageY
                } else {
                    /** pressure = 1.0 */
                    x = e.pageX
                    y = e.pageY
                }

                x = x - that.leftLen + context.lineWidth / 2;
                y = y - that.topLen + context.lineWidth / 2;

                isMousedown = false

                context.strokeStyle = that.color
                context.lineCap = 'round'
                context.lineJoin = 'round'

                if (points.length >= 3) {
                    const l = points.length - 1
                    context.quadraticCurveTo(points[l].x, points[l].y, x, y)
                    context.stroke()
                }

                points = []
                lineWidth = 0
            })

            /** 解决鼠标外移后画笔内容的关闭 */
            window.addEventListener(ev, function (e) {
                isMousedown = false
                points = []
                lineWidth = 0
            })
        };
    };

    /** 清空画板 */
    this.clearsCanvasid = function () {
        this.sCommentContext.clearRect(0, 0, this.canvasObjDiv.width(), this.canvasObjDiv.height());
        this.isDraw = false;
    };
    /** 生成数据内容 */
    this.getCanvasImg = function () {
        var sCanvasUrl = this.canvas.toDataURL("image/png");
        return sCanvasUrl.replace("data:image/jpeg;base64,", "").replace("data:image/png;base64,", "");
    };

    /** 初始化 */
    this.init = function () {
        this.canvasObjDiv = $("." + obj).eq(0);
        this.canvas = document.getElementsByClassName(obj)[0];
        this.sCommentContext = this.canvas.getContext("2d");
        this.topLen = parseInt(this.canvasObjDiv.offset().top);
        this.leftLen = parseInt(this.canvasObjDiv.offset().left);

        this.canvasObjDiv.unbind();
        this.bindTouchMouseFun();
        this.isDraw = false;
    };


    /** 初始化 */
    this.init();
}
export {
    dmCanvas
}