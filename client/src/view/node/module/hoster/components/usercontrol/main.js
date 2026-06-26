/** 人员控制窗口 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

const userControl = {
    // 窗体对象
    dialogObj: null,
    /**
     * 显示
     * {
            userId: _userId,
            userName: _userName,
            btn: that.state.threeList,
            callback: function (_index) {
                alert(_index);
            }
        }
     */
    show: function (_data) {
        var that = this;
        var htmlT = "";
        if (_data.btn.length > 0) {
            for (var i = 0; i < _data.btn.length; i++) {
                htmlT += "<li class='" + (_data.btn[i].active ? 'enable' : 'disable') + "'>" + _data.btn[i].txt + "</li>"
            }
        }

        var userImgDom = ""
        if (_data.avatarPath) {
            userImgDom = `<label class="userAvatar" style="background-image:'url(` + dm.userImg(_data.avatarPath) + `)'"></label>`;
        }
        else {
            userImgDom = `<label class="userAvatar` + (_data.userSex == dm.sysEnum.userSex.woman ? " woman" : "") + `"></label>`;
        }

        var userControlDom = `
            <div id="userControlSelect">
                <div class="userControlDiv">                
                    <div class="userControlDivTop">
                        <div class="userControlDivTopImg">`+ userImgDom + `</div>
                        <div class="userControlDivTopTxt">
                            <div class="userControlDivTopTxtTitle">`+ _data.userName + `</div>
                            <div class="userControlDivTopTxtmore">
                                `+ (_data.isSign ? `<span>` + i18next.t("已签到") + `</span>` : `<span class="noSign">` + i18next.t("未签到") + `</span>`) + `
                                `+ (_data.statusTxt != '' ? `<span class="status">` + _data.statusTxt + `</span>` : '') + `
                            </div>
                        </div>
                    </div>
                    <div class="userControlDivMain">
                        <div class="userControlDivMainBody">`+ htmlT + `</div>
                    </div>
                </div>
            </div>`;

        that.dialogObj = new _dmTool.formBox(
            // 弹框标识
            "userControlBox",
            {
                title: i18next.t("人员控制"),
                formContent: userControlDom,
                btn: [],
                // 初始化完成回调
                init: function () {
                    /** 点击项 */
                    $("#userControlBox").find("li").each(function (index) {
                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                            if ($(this).hasClass("disable")) {
                                _dmTool.tip.show("不可操作！");
                            }
                            else {
                                if (_data.callback) {
                                    _data.callback(index)
                                }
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

export default userControl;