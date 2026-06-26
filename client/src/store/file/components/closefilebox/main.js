/** 文件打开上限，提示关闭 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

const closeFileBox = {
    // 窗体对象
    dialogObj: null,
    /**
     * 显示
     * @param {*} _historyFileList 可选文件列表
     * @param {*} _callback 选择后回调
     */
    show: function (_historyFileList, _callback) {
        var that = this;
        // 生成DOM
        var fileDom = "";
        for (var i = 0; i < _historyFileList.length; i++) {
            fileDom += `
                <div class="closeFileDiv `+ (_historyFileList[i].active ? 'isOpen' : '') + `" data-id="` + _historyFileList[i].fuid + `" data-txt="` + i18next.t("当前") + `">
                    <div class="fileExt `+ _historyFileList[i].ext + `"></div>
                    <div class="title">` + _historyFileList[i].txt + `</div>
                </div >
            `;
        };
        var closeFileDom = `<div div id="closeFileSelect"><p>` + i18next.t("已到打开上限，请先关闭一个或多个已打开的文件") + `</p> ` + fileDom + `</div > `;

        that.dialogObj = new _dmTool.formBox(
            // 弹框标识
            "closeFileBox",
            {
                title: i18next.t("文件打开数量受限"),
                formContent: closeFileDom,
                btn: [
                    {
                        t: "取消",
                        style: "close",
                        fun: function () {
                            that.hide();
                        }
                    },
                    {
                        t: "关闭文件",
                        style: "del",
                        fun: function () {
                            var ids = [];
                            $("#closeFileBox").find(".closeFileDiv.active").each(function (index, item) {
                                ids.push($(item).attr("data-id"));
                            })
                            if (ids.length == 0) {
                                _dmTool.tip.show("请先选择要关闭的文件！");
                            }
                            else {
                                that.hide();

                                if (_callback) {
                                    _callback(ids);
                                }
                            }
                        }
                    }
                ],
                // 初始化完成回调
                init: function () {
                    /** 点击项 */
                    $("#closeFileBox").find(".closeFileDiv").each(function (index) {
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

export default closeFileBox;