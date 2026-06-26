/** 选择外接信号 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

const selectSignal = {
    // 窗体对象
    dialogObj: null,
    /**
     * 显示
     * @param {*} _signalList 可选信号列表
     * @param {*} _callback 选择后回调
     */
    show: function (_signalList, _callback) {
        var that = this;
        // 生成DOM
        var _signalDom = "";
        for (var i = 0; i < _signalList.length; i++) {
            _signalDom += `
                    <div class="signalDiv" data-index="`+ i + `">
                        <div class="roomName">`+ _signalList[i].roomName + `</div>
                    </div>
                `;
        };
        var signalDom = `<div id="signalSelect">` + _signalDom + `</div>`;

        that.dialogObj = new _dmTool.formBox(
            // 弹框标识
            "signalBox",
            {
                title: i18next.t("选择要查看的信号源"),
                formContent: signalDom,
                btn: [
                    {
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
                            var _index = $("#signalBox").find(".signalDiv.active").attr("data-index")
                            if (!_index) {
                                _dmTool.tip.show("请先选择信号源！");
                            }
                            else {
                                that.hide();

                                if (_callback) {
                                    _callback(_index);
                                }
                            }
                        }
                    }
                ],
                // 初始化完成回调
                init: function () {
                    /** 点击项 */
                    $("#signalBox").find(".signalDiv").each(function (index) {
                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                            $("#signalBox").find(".signalDiv").removeClass("active");
                            $(this).addClass("active")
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

export default selectSignal;