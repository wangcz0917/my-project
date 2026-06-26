/** 选择上大屏 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

const selectScreen = {
    // 窗体对象
    dialogObj: null,
    /**
     * 显示
     * @param {*} _bigscreenList 可选大屏列表
     * @param {*} _callback 选择后回调
     */
    show: function (_bigscreenList, _callback) {
        var that = this;
        // 生成DOM
        var _bigscreenDom = "";
        for (var i = 0; i < _bigscreenList.length; i++) {
            _bigscreenDom += `
                    <div class="bigscreenDiv" data-id="`+ _bigscreenList[i].id + `">
                    <div class="roomNo">`+ _bigscreenList[i].nodeNo + `</div>
                    <div class="roomName">`+ _bigscreenList[i].roomName + `</div>
                    </div>
                `;
        };
        var bigscreenDom = `<div id="bigscreenSelect" class=`+ (_bigscreenList.length <= 2? 'bigscreenCenter' :'') +`>` + _bigscreenDom + `</div>`;

        that.dialogObj = new _dmTool.formBox(
            // 弹框标识
            "bigscreenBox",
            {
                title: i18next.t("选择大屏"),
                formContent: bigscreenDom,
                btn: [{
                    t: "取消",
                    style: "close",
                    fun: function () {
                        that.hide();
                    }
                },
                {
                    t: "确定",
                    style: "submit",
                    fun: function () {
                        var ids = [];
                        $("#bigscreenBox").find(".bigscreenDiv.active").each(function (index, item) {
                            ids.push($(item).attr("data-id"));
                        })
                        if (ids.length == 0) {
                            _dmTool.tip.show("请先选择大屏！");
                        }
                        else {
                            that.hide();

                            if (_callback) {
                                _callback(ids);
                            }
                        }
                    }
                }],
                // 初始化完成回调
                init: function () {
                    /** 点击项 */
                    $("#bigscreenBox").find(".bigscreenDiv").each(function (index) {
                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                            if ($(this).hasClass("active")) {
                                $(this).removeClass("active")
                            } else {
                                $(this).addClass("active")
                            }
                        }))
                    })
                }
            });
    },
    // 关闭
    hide: function () {
        if (this.dialogObj) {
            this.dialogObj.hideFun();
        }
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
    });
})

export default selectScreen;