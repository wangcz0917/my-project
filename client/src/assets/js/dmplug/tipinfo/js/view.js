const tipInfoView = {

    /** 容器标识 */
    self: ".tipInfo",

    /** 初始化 */
    init: function () {

        if (!$(this.self).length) {
            $("body").append(`
                <div class="tipInfo">
                    <div class="tipInfoDiv"></div>
                </div>`);
        }
    },

    /** 显示短消息 */
    showFun: function (_type, _txt, _module) {
        var that = this;

        // 生成并插入
        var _status = (_type === "success" ? 'Green' : (_type === "info" ? 'Blue' : 'Yellow'));
        var _statusT = (_type === "success" ? '成功提示' : (_type === "info" ? '信息提示' : '警告信息'));

        var strHtml = `
            <div class="toast toast`+ _status + `">
                <div class="toastIcon"></div>
                <div class="toastTxt">
                    <p class="toastType">`+ i18next.t(_statusT) + `</p>
                    <p class="toastMess">`+ _txt + `</p>
                </div>
            </div>`;

        $(that.self).find(".tipInfoDiv").append(strHtml);

        // 定时清除
        setTimeout(function () {

            $(that.self).find(".toast").addClass("active");
            
            // 点击打开对应模块
            $(that.self).find(".toast").unbind().bind("click", $.debounce(dm.clickDelay, function () {
                if (_module == "JLTS") {
                    dm.getModule("LTK").then((moduleObj) => {
                        /** 打开最后收到的人进行聊天 */
                        moduleObj.getNoReadChat().then((noReadChat) => {
                            if (noReadChat.length > 0) {
                                dm.showModule("LTK", { userId: noReadChat[noReadChat.length - 1].userId });
                            }
                        })
                    })
                }
                else {
                    var iconObj = dm.searchPage(_module);
                    if (iconObj) {
                        iconObj[0]?.step();
                    }
                }
                that.hideFun();
            }));

            setTimeout(function () {
                that.hideFun();
            }, 4500);

        }, 100);
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        var that = this;
        if ($(that.self).find(".toast").length) {
            $(that.self).find(".toast").eq(0).removeClass("active");
            /** 销毁 */
            setTimeout(function () {
                $(that.self).find(".toast").eq(0).remove();
            }, 300);
        }
    }

}

tipInfoView.init();
export default tipInfoView;