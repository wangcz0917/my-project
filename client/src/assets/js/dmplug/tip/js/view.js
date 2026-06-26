const tipBoxView = {

    /** 容器标识 */
    self: "#tipbox",
    /** 数据 */
    state: {
        setTime: null
    },

    /** 初始化 */
    init: function () {
        if (!$(this.self).length) {
            $("body").append(`<div id="tipbox"><div></div></div>`);
        }
    },

    /** 显示短消息 */
    showFun: function (txt) {

        this.init();

        var that = this;
        $(this.self).find("div").html(txt);

        requestAnimFrame(function () {
            $(that.self).addClass("active");
        });

        if (this.state.setTime) {
            clearTimeout(this.state.setTime);
        }
        this.state.setTime = setTimeout(function () {
            clearTimeout(that.state.setTime);
            that.hideFun();
        }, 2500);
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        $(this.self).removeClass("active");
        /** 销毁 */
        if (this.state.setTime) {
            clearTimeout(this.state.setTime);
        }
        $(this.self).remove();
    }
}

export default tipBoxView;