/** 用户密码验证框 */
let _dmTool, _dmApi, _dmClient;

// 引入md5加密
import hex_md5 from "../../../../assets/js/lib/md5.js";

/** 页面样式 */
import './css/public.less';

/** 模块视图 */
const userCheckBox = {
    // 窗体对象
    dialogObj: null,
    /** 显示框 */
    show: function (_callback) {
        var that = this;
        var personalCenterStr = "";

        var userAvatar = ""
        if (_dmApi.user.avatarPath) {
            userAvatar = `<label class="userAvatar" style=background-image:url(` + dm.userImg(_dmApi.user.avatarPath) + `)></label>`;
        }
        else {
            if (_dmApi.user.userSex == dm.sysEnum.userSex.woman) {
                userAvatar = `<label class="userAvatar woman"></label>`
            }
            else {
                userAvatar = `<label class="userAvatar"></label>`
            }
        }

        personalCenterStr = `
            <div class="personalInfo">
                <div>`+ userAvatar + `</div>
                <span>`+ _dmApi.user.nickname + `</span>
            </div>
            <div class="personalAccount">
                <input type="text" placeholder="`+ i18next.t("请输入账号") + `" disabled />
            </div>
            <div class="personalPassword">
                <input type="password" placeholder="`+ i18next.t("请输入密码") + `"/>
            </div>
        `

        that.dialogObj = new _dmTool.formBox(
            "personalCenterBox",
            {
                title: i18next.t("身份确认"),
                formContent: personalCenterStr,
                btn: [
                    {
                        t: "确认登录",
                        style: "yes",
                        fun: function () {
                            var userCode = $(that.dialogObj.self).find(".personalAccount input").val();
                            var password = $(that.dialogObj.self).find(".personalPassword input").val();
                            if (userCode == "") {
                                _dmTool.tip.show("账号不能为空！");
                            } else if (password == "") {
                                _dmTool.tip.show("密码不能为空！");
                            } else {
                                /** 关闭软键盘 */
                                _dmClient.set.closeOsk();
                                // 密码加密
                                let passMd5 = hex_md5(password);

                                // 提交验证人员账号密码
                                _dmApi.user.login(userCode, passMd5, true).then((res) => {
                                    if (res.code == 0) {
                                        if (res.data.id == _dmApi.user.id) {
                                            /** 账号密码登录 */
                                            _dmApi.user.loginType = _dmApi.config.enums.loginType.account;

                                            // 绑定
                                            _dmApi.node.bindUser(_dmApi.user);

                                            // 账号密码进行记录日志
                                            _dmApi.user.setUploadLog({
                                                "logEvent": _dmApi.config.enums.logEventType?.login,
                                                "logLevel": _dmApi.config.enums.logLevelType?.info,
                                                "logTitle": "登录",
                                                "logMemo": _dmApi.user.nickname + "人员账号密码登录",
                                                "sourceModule": "MENU-CHRY",
                                            })
                                            
                                            that.hide();
                                            _dmTool.tip.show("验证成功！");

                                            if (_callback) {
                                                _callback();
                                            }

                                            // 获取是否有待审批数据
                                            _dmApi.user.getIsApprovalFlag(function () {
                                                _dmTool.topMenu.setApproveDotFun();
                                            })

                                        } else {
                                            _dmTool.tip.show("登录人员与当前人员不一致");
                                        }
                                    }
                                    else if (res.code == 1) {
                                        /** 验证失败 */
                                        $(that.dialogObj.self).find(".personalPassword").addClass("error").attr("data-tip", i18next.t("*密码错误"));
                                        $(that.dialogObj.self).find(".personalPassword input").on("input", function () {
                                            $(that.dialogObj.self).find(".personalPassword").removeClass("error").attr("data-tip", "");
                                        });
                                        _dmTool.tip.show("密码不正确！");
                                    }
                                })
                            }
                        }
                    }
                ],
                // 初始化完成回调
                init: function () {
                    // 账号为自身登录的人员
                    $(that.dialogObj.self).find(".personalAccount input").val(_dmApi.user.userCode);

                    // 限制键盘，禁原生
                    _dmTool.keyBoard.show($(that.dialogObj.self).find(".personalAccount>input"));
                    _dmTool.keyBoard.show($(that.dialogObj.self).find(".personalPassword>input"));
                }
            });
    },
    /** 隐藏 */
    hide: function () {
        var that = this;
        that.dialogObj.hideFun();
    }
};

$(function () {
    /** 输出对象集合 */
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
    });
});

export default userCheckBox;