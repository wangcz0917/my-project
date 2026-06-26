/** 进度详情 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

const taskHistory = {
    // 窗体对象
    dialogObj: null,
    /**
     * 显示
     * @param {*} executeRecordList 
     */
    show: function (executeRecordList) {
        var that = this;

        var taskHistoryInfoStr = "";
        var historyList = "";
        for (let index = 0; index < executeRecordList.length; index++) {
            // 具体人的执行历史
            let list = executeRecordList[index].list;

            var historyContentList = "";
            for (let index = 0; index < list.assignmentNodeExecuteRecordListResponses.length; index++) {
                var item = list.assignmentNodeExecuteRecordListResponses[index];
                var status = "";
                if (item.recordRate < 50) {
                    status = "2"
                }
                if (item.recordRate >= 50) {
                    status = "1"
                }
                if (item.recordRate == 100) {
                    status = "0"
                }

                historyContentList += `
                    <div class="historyContentList">
                        <div class="contentHead">
                            <span class="time">` + _dmTool.timeStatus.formatDate(item.updateTime, 4) + `</span>
                            <span class="size">`+ i18next.t("执行进度：") + ` <span class="state status` + status + `">` + (item.recordRate ? item.recordRate : 0) + `%</span></span>
                        </div>
                        <div class="contentText">`+ (item.remark ? item.remark : i18next.t("暂无备注")) + `</div>
                    </div>
                `
            }

            if (!historyContentList) {

                historyContentList = `
                    <div class="historyContentList notHistoryContent">
                        <div class="notDataImg"></div>
                        <div class="notDataText">`+ i18next.t("暂无数据") + `</div>
                    </div>
                `
            }
            // 根据不同进度展示不同的颜色
            var status = "";
            if (list.complateRate < 50) {
                status = "2"
            }
            if (list.complateRate >= 50) {
                status = "1"
            }
            if (list.complateRate == 100) {
                status = "0"
            }

            historyList += `
                <div class="itemLi">
                    <div class="historyHead itemLiTop">
                        <div class="itemLiTopMain">
                            <div class="itemLiTopMainImg"></div>
                            <div class="itemLiTopMainTxt">
                                <div class="itemLiTopMainTxtTitle">`+ executeRecordList[index].executeUserName + `</div>
                                <div class="itemLiTopMainTxtmore">
                                    <span class="company">`+ (executeRecordList[index].company ? executeRecordList[index].company : "-") + `</span>
                                    <span class="rank">`+ (executeRecordList[index].userRank ? executeRecordList[index].userRank : "-") + `</span>                                 
                                    <span class="size">`+ i18next.t("进度：") + `<span class="state status` + status + `">` + (list.complateRate ? list.complateRate : 0) + `%</span></span>
                                </div>
                            </div>
                        </div>
                        <div class="itemLiTopBtn">
                            <div class="itemLiTopBtnIcon"></div>
                        </div>
                    </div>
                    <div class="historyContent itemLiMainF">`+ historyContentList + `</div>
                </div>
            `
        }
        taskHistoryInfoStr = `
            <div id="taskHistoryInfo">
                <div class="listpageMain">
                    <div class="historyList">
                        `+ historyList + `
                    </div>
                </div>
            </div>
        `
        that.dialogObj = new _dmTool.formBox(
            "taskHistoryInfo",
            {
                title: i18next.t("完成记录"),
                formContent: taskHistoryInfoStr,
                btn: [
                    {}
                ],
                // 初始化完成回调
                init: function () {
                    setTimeout(() => {
                        // 初始化折叠面板
                        dm.listClickFun($(that.dialogObj.self), 0, true);
                    }, 200);

                    // 执行历史点击 任务展开 
                    $(that.dialogObj.self).find(".historyHead").each(function (_index) {
                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                            dm.listClickFun($(that.dialogObj.self), _index)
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

export default taskHistory;