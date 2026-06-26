/** 审批 投票详情 */
let _dmTool, _dmStore, _dmApi;

/** 页面样式 */
import './css/public.less';

const approveDetailVote = {
    // 窗体对象
    dialogObj: null,
    /**
     * 显示
     * @param {*} voteInfoList 当前投票对象
     */
    show: function (voteInfoList) {

        var that = this;
        // 投票详情
        var voteInfoStr = "";
        // 投票列表
        var voteList = "";
        // voteInfoList = [
        //     {
        //         title: '标题一',
        //         isMultiple: false,
        //         isAnonymous: false,
        //         items: [
        //             { itemName: "项一" },
        //             { itemName: "项二" }
        //         ]
        //     },
        //     {
        //         title: '标题二',
        //         isMultiple: true,
        //         isAnonymous: true,
        //         items: [
        //             { itemName: "项一" },
        //             { itemName: "项二" }
        //         ]
        //     }
        // ]
        for (let index = 0; index < voteInfoList.length; index++) {

            var voteInfoItem = voteInfoList[index];

            // 投票选项
            var voteOptionStr = "";
            voteOptionStr += `
                <div class="voteOptionTitle">
                    <span>`+  i18next.t(voteInfoItem.itemType == dm.sysEnum.voteType.SCORING?"评分":"投票项") + `<span>` + i18next.t("（") + voteInfoItem.items.length + i18next.t("项") + i18next.t("）") + `</span></span>
                </div>
            `
            for (let index = 0; index < voteInfoItem.items.length; index++) {
                voteOptionStr += `
                    <div class="voteList">
                        <span><span>`+ ((index + 1) < 10 ? ("0" + (index + 1)) : (index + 1)) + i18next.t("、") + "</span>" + voteInfoItem.items[index].itemName + `</span>
                    </div>
                `
            }

            voteList += `
                <div class="itemLi">
                    <div class="voteListHead itemLiTop">
                        <div class="voteListTop">
                            <div class="voteListTitle">
                                <div>`+ voteInfoItem.title + `</div>
                            </div>
                            <div class="voteBrief">
                                <div class="voteBriefIcon"></div>
                                <div>
                                    <span>`+ i18next.t("投票方式：") + `</span><span>` + (voteInfoItem.itemType == dm.sysEnum.voteType.SCORING?i18next.t("评分"): voteInfoItem.isMultiple ? i18next.t("多选") : i18next.t("单选")) + `</span>
                                </div>
                                <div>
                                    <span>`+ i18next.t("计票模式：") + `</span><span>` + (voteInfoItem.isAnonymous ? i18next.t("匿名制") : i18next.t("实名制")) + `</span>
                                </div>
                            </div>
                        </div>
                        <div class="userBriefRight">
                            <div class="dropDownImg"></div>
                        </div>
                    </div>
                    <div class="voteContent itemLiMainF">`+ voteOptionStr + `</div>
                </div>
            `
        }

        if (!voteList) {
            voteList = `
                <div class="notData">
                    <div class="notDataImg"></div>
                    <div class="notDataText">`+ i18next.t("暂无数据") + `</div>
                </div>
            `
            voteInfoStr = `
                <div id="voteInfo">
                    <div class="voteListBox">
                        `+ voteList + `
                    </div>
                </div>
            `
        } else {
            voteInfoStr = `
                <div id="voteInfo">
                    <div class="listpageMain">
                        <div class="voteListBox">
                            `+ voteList + `
                        </div>
                    </div>
                </div>
            `
        }

        that.dialogObj = new _dmTool.formBox(
            "voteInfo",
            {
                title: i18next.t("投票详情"),
                formContent: voteInfoStr,
                btn: [
                    {},
                ],
                // 初始化完成回调
                init: function () {
                    setTimeout(() => {
                        // 初始化折叠面板
                        dm.listClickFun($(that.dialogObj.self), 0, true);
                    }, 200);


                    /** 点击投票展开 */
                    $(that.dialogObj.self).find(".voteListHead").each(function (index) {
                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                            dm.listClickFun($(that.dialogObj.self), index);
                        }))
                    })
                },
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
        _dmApi = objectArg.dmApi;
    });
})

export default approveDetailVote;