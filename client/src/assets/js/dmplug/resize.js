var _dmTool;
/** 监听窗口变化,处理旋转 */
const domResize = {
    // nowOrienta: true,
    // 防抖
    resizeThrottle: null,
    init: function () {
        var that = this;

        if (!that.resizeThrottle) {
            that.resizeThrottle = new _dmTool.Debounce(100);
        }

        window.addEventListener("resize", (event) => {
            // const orientation = (window.innerWidth > window.innerHeight) ? true : false;
            // if (that.nowOrienta != orientation) {
            //     that.nowOrienta = orientation;
            //     that.trigger("orientation", { nowOrientation: orientation });
            // }
            that.resizeThrottle.run(() => {
                that.trigger("domResize", {});
            })
        })
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        domResize.init();
        Object.assign(domResize, _dmTool.triggerBind(true));
    })
})

export default domResize;