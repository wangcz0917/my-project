/** 审批 议题详情 */
let _dmTool, _dmStore, _dmApi;

/** 页面样式 */
import './css/public.less';

const approveDetailTopic = {
    // 窗体对象
    dialogObj: null,
    /**
     * 显示
     * @param {*} meetingInfo 会议对象
     */
    show: function (meetingInfo) {

        var that = this;
        // 议题详情
        var topicsInfo = "";
        // 议题列表
        var topicsList = "";
        // 资料内容
        var topicsContentList = "";
        // meetingInfo = {
        //     topicJsons: [
        //         {
        //             topicTitle: "议题一",
        //             attendUsers: [{ topicUserName: "张三" }, { topicUserName: "李四" }],
        //             datumJsons: [
        //                 { datumIcon: "docx", datumTitle: "文件名" }
        //             ]
        //         },
        //         {
        //             topicTitle: "议题二",
        //             attendUsers: [{ topicUserName: "张三" }, { topicUserName: "李四" }],
        //             datumJsons: [
        //                 { datumIcon: "png", datumTitle: "文件名" }
        //             ]
        //         }
        //     ]
        // }
        if (meetingInfo.userMeetingTopic && meetingInfo.userMeetingTopic.length > 0) {
            for (let index = 0; index < meetingInfo.userMeetingTopic.length; index++) {

                var topicJsons = meetingInfo.userMeetingTopic[index];

                var topicsContentList = "";
                // 参会人员
                var attendUserNames = [];
                for (let index = 0; index < topicJsons.users.length; index++) {
                    attendUserNames.push(topicJsons.users[index].nickname)
                }

                if (attendUserNames.length == 0) {
                    attendUserNames.push(i18next.t("暂无参会人员"));
                }

                // 资料文件
                var dataListStr = "";
                for (let index = 0; index < topicJsons.datums.length; index++) {
                    dataListStr += `
                    <div class="fileList">
                        <div class="fileExt `+ topicJsons.datums[index].ext + `"></div>
                        <span>`+ topicJsons.datums[index].title + `</span>
                    </div>
                `
                }

                if (!dataListStr) {
                    dataListStr = `
                    <div class="fileList notFileList">
                        <div class="notDataImg"></div>
                        <div class="notDataText">`+ i18next.t("暂无议题资料") + `</div>
                    </div>
                `
                }


                // 参会人员
                topicsContentList += `
                <div class="topicsContentList">
                    <div class="contentTop">
                        <div class="contentTopHead">
                            <div>`+ i18next.t("参会人员") + `<span>` + i18next.t("（") + topicJsons.users.length + i18next.t("人") + i18next.t("）") + `</span></div>
                        </div>
                        <div class="topicsUserName">
                            `+ attendUserNames.join("、") + `
                        </div>
                    </div>
                    <div class="contentBottom">
                        <div class="contentBottomHead">
                            <div>`+ i18next.t("资料议题") + `<span>` + i18next.t("（") + topicJsons.datums.length + i18next.t("个") + i18next.t("）") + `</span></div>
                        </div>
                        <div class="fileListBox">
                            `+ dataListStr + `
                        </div>
                    </div>
                </div>
            `

                topicsList += `
                <div class="itemLi">
                    <div class="topicsListHead itemLiTop">
                        <div class="topicsListTitle">
                            <div>`+ (dm.isZhLang() ? (dm.cNo[index + 1] + "、") : (index + 1 + ".")) + topicJsons.title + `</div>
                        </div>
                        <div class="userBriefRight">
                            <div class="dropDownImg"></div>
                        </div>
                    </div>
                    <div class="topicsContent itemLiMainF">`+ topicsContentList + `</div>
                </div>
            `
            }
        }

        if (!topicsList) {
            topicsList = `
                <div class="notData">
                    <div class="notDataImg"></div>
                    <div class="notDataText">`+ i18next.t("暂无数据") + `</div>
                </div>
            `
        }

        topicsInfo = `
            <div id="topicsInfo">
                <div class="listpageMain">
                    <div class="topicsListBox">
                        `+ topicsList + `
                    </div>
                </div>
            </div>
        `

        that.dialogObj = new _dmTool.formBox(
            "topicsInfo",
            {
                title: i18next.t("议题详情"),
                formContent: topicsInfo,
                btn: [
                    {},
                ],
                // 初始化完成回调
                init: function () {
                    setTimeout(() => {
                        // 初始化折叠面板
                        dm.listClickFun($(that.dialogObj.self), 0, true);
                    }, 200);

                    /** 点击议题展开 */
                    $(that.dialogObj.self).find(".topicsListHead").each(function (index) {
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

export default approveDetailTopic;