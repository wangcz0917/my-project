/** 移动对象 */
class DragBind {
    constructor(self, pself) {
        var that = this;
        this.self = self;
        this.pself = pself;
        this.downStatus = false;
        this.retuenX = 0;
        this.retuenY = 0;
        this.ow = $("body").outerWidth();
        this.oh = $("body").outerHeight();
        this.pw = this.pself.outerWidth();
        this.ph = this.pself.outerHeight();
        /** 置顶 */
        this.pself.unbind().bind("touchstart mousedown", function (e) {
            dm.stickFun(that.pself);
        });
        /** 移动 */
        this.self.unbind()
            .bind("touchstart mousedown", function (e) {
                that.downStatus = true;
                var x = 0;
                var y = 0;
                if (e.touches && e.touches[0]) {
                    x = e.touches[0].pageX;
                    y = e.touches[0].pageY;
                } else {
                    x = e.pageX;
                    y = e.pageY;
                }
                that.retuenX = x - that.pself.position().left;
                that.retuenY = y - that.pself.position().top;
            })
            .bind("touchmove mousemove", function (e) {
                if (that.downStatus) {
                    var x = 0;
                    var y = 0;
                    if (e.touches && e.touches[0]) {
                        x = e.touches[0].pageX;
                        y = e.touches[0].pageY;
                    } else {
                        x = e.pageX;
                        y = e.pageY;
                    }
                    var endX = x - that.retuenX;
                    var endY = y - that.retuenY;
                    /** 限制可移动范围 */
                    endX = endX < -that.pw / 2 ? -that.pw / 2 : endX;
                    endX = endX > that.ow - that.pw / 2 ? that.ow - that.pw / 2 - 2 : endX;
                    endY = endY < 0 ? 0 : endY;
                    endY = endY > that.oh - that.ph / 2 ? that.oh - that.ph / 2 : endY;
                    that.pself.css({ "top": endY + "px", "left": endX + "px" });
                }
            })
            .bind("touchend touchleave mouseup", function (e) {
                that.downStatus = false;
            });
    }
    /** 销毁 */
    destroy() {
        if (this.self) {
            this.self.unbind();
        }
        if (this.pself) {
            this.pself.unbind();
        }
    }
}

export default DragBind;