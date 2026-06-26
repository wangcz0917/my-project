/** 人员登录 */
let _dmTool, _dmStore, _dmApi, _dmClient, _dmWebsocket;

/** 页面样式 */
import './css/public.less';

// 引入md5加密
import hex_md5 from "../../../../assets/js/lib/md5.js";

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "人员登录",
        /** 模块标识 */
        nickTitle: "RYDL",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.modulePage
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#personBox",
    /** 数据 */
    state: {
        /** 系统名称 */
        title: "无纸化会议系统",
        // 登录方式配置
        loginData: [
            {
                name: "人脸登录",
                id: 1,
                icon: "identify1",
            },
            {
                name: "扫码登录",
                id: 2,
                icon: "Scan1",
            },
            {
                name: "账号登录",
                id: 4,
                icon: "lock1",
            },
            {
                name: "刷卡登录",
                id: 8,
                icon: "swipe1",
            },
        ],
        // 是否有摄像头
        hasCamera: true,
        // 是否有刷卡
        hasFlashCard: true,
    },
    /** 初始化 */
    init: function (_self) {
        /** DOM结构 */
        if (!$(this.self).length) {
            _self.html(`
                <div id="personBox">
                    <div class="userLogonBox">
                        <div class="userLogon1">
                            <div class="faceIdentifyBox">
                                <div class="faceIdentify">
                                    <div class="swipeBoxBg">
                                        <div class="swipeBg"></div>
                                        <div class="arcBg"></div>
                                    </div>
                                 </div>
                            </div>
                            <div class="faceIdentifyText">人脸识别中...</div>
                        </div>
                        <div class="userLogon2">
                            <div class="userLogonCode"><div id="userLogonCode"></div></div>
                            <div class="codeText">
                                <span>请使用钉钉/企业微信</span>
                                <span>扫码登录</span>
                            </div>
                        </div>
                        <div class="userLogon3">
                            <div class="accountList">
                                <div>
                                    <div class="accountIcon"></div>
                                    <span>账号</span>
                                </div>
                                <input class='userAccount' type='text' placeholder='请输入您的账号' />
                            </div>
                            <div class="accountList">
                                <div>
                                    <div class="passwordIcon"></div>
                                    <span>密码</span>
                                </div>
                                <input class='userPassword' type='password' placeholder='请输入您的密码' />
                            </div>
                            <div class="accountBtn">登录</div>
                        </div>
                        <div class="userLogon4">
                            <div class="swipeBoxBg">
                                <div class="swipeBg"></div>
                                <div class="arcBg"></div>
                            </div>
                            <div class="swipeText">使用ID卡刷卡登录</div>
                        </div>
                        <div class="userLogonBottom">
                            <div class="userLogonBtnBox">
                                <div data_id="1" class="userLogonList userLogonList1 userLogonListActive">
                                    <div class="userLogonImg identify"></div>
                                    <span>人脸登录</span>
                                </div>
                                <div class="btnLine"></div>
                                <div data_id="2" class="userLogonList userLogonList2">
                                    <div class="userLogonImg Scan1"></div>
                                    <span>扫码登录</span>
                                </div>
                                <div class="btnLine"></div>
                                <div data_id="4" class="userLogonList userLogonList3">
                                    <div class="userLogonImg lock1"></div>
                                    <span>账号登录</span>
                                </div>
                                <div class="btnLine"></div>
                                <div data_id="8" class="userLogonList userLogonList4">
                                    <div class="userLogonImg swipe1"></div>
                                    <span>刷卡登录</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            `);
        }
    },
    /** 数据更新 */
    dataFun: function () {
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },

    /** 数据可视化 */
    domFun: function () {
        var that = this;
        // 是否有刷卡
        var isFlashCard = that.state.hasFlashCard;
        // 是否有摄像头
        var isCamera = that.state.hasCamera;

        $(that.self).find(".userLogonBottom").html("");
        var userLogonBox = "";
        userLogonBox += '<div class="userLogonBtnBox">'

        // 根据配置获取登录方式
        let loginData = [];
        that.state.loginData.forEach((item)=>{
            if (item.id & _dmApi.config.tenantSystem.DOOR_PLATE_LOGIN_METHOD) {
                loginData.push(item)
            }
        })

        if (loginData.length == 0) {
            loginData = that.state.loginData;
        }

        for (var index = 0; index < loginData.length; index++) {

            var item = loginData[index]
            var btnLine = "btnLine";

            if ((!isCamera && item.id == 1) || (!isFlashCard && item.id == 8)) {
                continue;
            }
            // if (item.id == 1 && that.state.qrCodeData.doorplateSignMethod == "doorplateSignButton") {
            //     continue;
            // }


            if (index == loginData.length - 1) {
                btnLine = "";
            }

            if (loginData[index + 1] && loginData[index + 1].id == 8 && !isFlashCard) {
                btnLine = "";
            }
            userLogonBox += '<div data_id="' + item.id + '" class="userLogonList userLogonList' + item.id + '">'
            userLogonBox += '<div class="userLogonImg ' + item.icon + '"></div>'
            userLogonBox += '<span>' + item.name + '</span>'
            userLogonBox += '</div>'
            userLogonBox += '<div class="' + btnLine + '"></div>'

        }

        userLogonBox += '</div>'
        $(that.self).find(".userLogonBottom").append(userLogonBox);

        $(that.self).find(".userLogonList").each(function (e) {
            if (e == 0) {
                $(this).addClass("userLogonListActive");
                // $(this).find(".userLogonImg").addClass("userLogonListActive"+$(this).attr("data_id")+"");
                view.setLogonBtnStyle($(this), $(this).attr("data_id"));
            }
        })

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find(".userAccount"));
        _dmTool.keyBoard.show($(that.self).find(".userPassword"));

        that.eventFun();

    },
    // 设置人脸图片展示
    setFaceImg(_data) {
        _data = JSON.parse(_data)
        // $(this.self).find(".faceIdentifyBox1").html("");
        // $(this.self).find(".faceIdentifyBox1").css({ "backgroundImage":"url(data:image/png;base64,"+ _data.faceImage +")" });
    },

    // 设置登录按钮
    setLogonBtnStyle: function (dom, id) {
        var that = this;

        id = Number(id);
        dom.find(".userLogonImg").addClass("userLogonListActive" + id + "");
        switch (id) {
            case 1:
                dom.addClass("userLogonListActive");
                $(".userLogon2,.userLogon3,.userLogon4").hide();
                $(".userLogon1").css({ "display": "flex" });
                console.log(window.devicePixelRatio, "像素密度");
                var width = 0;
                var height = 0;
                var top = 0;
                var left = 0;
                width = parseInt($(that.self).find(".faceIdentify").outerWidth()) * window.devicePixelRatio

                height = parseInt($(that.self).find(".faceIdentify").outerHeight()) * window.devicePixelRatio;

                top = parseInt($(that.self).find(".faceIdentify").offset().top) * window.devicePixelRatio;
                left = parseInt($(that.self).find(".faceIdentify").offset().left) * window.devicePixelRatio;
                height = parseInt(height);

                if (left == 0) {
                    return
                }
                console.log(5, left, top, width, height, 1, _dmApi.node.id, _dmApi.config.tenantSystem.USER_FACE_SIMILARITY);
                if (_dmTool.equipmentType.sysType == 'az') {
                    _dmClient.set.showFace(5, left, top, width, height, 1, _dmApi.node.id, _dmApi.config.tenantSystem.USER_FACE_SIMILARITY);
                }
                break;
            case 2:
                // 关闭人脸识别
                if (_dmTool.equipmentType.sysType == 'az') {
                    _dmClient.set.closeFace();
                }
                $(".userLogon1,.userLogon3,.userLogon4").hide();
                dom.addClass("userLogonListActive");
                $(".userLogon2").css({ "display": "flex" });
                view.logOnCode();
                break;
            case 4:
                // 关闭人脸识别
                if (_dmTool.equipmentType.sysType == 'az') {
                    _dmClient.set.closeFace();
                }
                $(".userLogon1,.userLogon2,.userLogon4").hide();
                $(".userLogon3").css({ "display": "flex" });
                dom.addClass("userLogonListActive");
                break;
            case 8:
                // 关闭人脸识别
                if (_dmTool.equipmentType.sysType == 'az') {
                    _dmClient.set.closeFace();
                }
                $(".userLogon1,.userLogon2,.userLogon3").hide();
                $(".userLogon4").show();
                dom.addClass("userLogonListActive");
                break;
        }

    },
    logOnCode: function(){
        var qrcode = null;
        $(this.self).find("#userLogonCode").html("");
        var height = parseInt($(this.self).find("#userLogonCode").outerHeight());

        var width = parseInt($(this.self).find("#userLogonCode").outerWidth());

        var qrcode = new QRCode("userLogonCode", {
            correctLevel: 3,
            width: width,
            height: height,
        });
        // 处理路径中把会议id放到路径中
        let url = dm.sysParam.mobileUserScanLoginUrl.replace(/\{0\}/, _dmApi.node.id?_dmApi.node.id:0);
        url = url.replace(/\{1\}/,_dmApi.node.tenantId?_dmApi.node.tenantId:'');
        url = url.replace(/\{2\}/,_dmApi.config.tenantSystem.DINGDING_APPLICATION_CONFIG.corpId?_dmApi.config.tenantSystem.DINGDING_APPLICATION_CONFIG.corpId:'');
        // 生成二维码
        qrcode.makeCode(dm.sysParam.MOBILE_APPLICATION_INDEX + url);
    },


    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        var clickDelayedFun = function (_obj, callback) {
            var isClickable = true;
            $(that.self).find(_obj).each(function (index) {

                $(this).unbind().bind("click", function () {
                    if (isClickable) {
                        isClickable = false;
                        callback(this, index);

                        setTimeout(function () {
                            isClickable = true;
                        }, 1000);
                    } else {
                        _dmTool.tip.show("限制快速点击");
                    }
                });
            })
        }

        // 人员登录
        clickFun(".accountBtn", function (_this) {
            var userAccount = $(that.self).find(".userAccount").val();
            var userPassword = $(that.self).find(".userPassword").val();
            that.trigger("loginCheck", { userCode: userAccount, password: userPassword })
        })

        // 切换登录方式
        clickDelayedFun(".userLogonList", function (_this) {

            $(that.self).find(".userLogonList").removeClass("userLogonListActive");

            view.setLogonBtnStyle($(_this), $(_this).attr("data_id"));
        })
    }
};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     */
    show(_dom, _data) {
        view.init(_dom);

        if (_dmTool.equipmentType.sysType == 'az') {
            // 设备是否有摄像头
            _dmClient.set.hasCamera(function (res) {
                view.state.hasCamera = JSON.parse(res);

                // 设备是否有刷卡功能
                _dmClient.set.hasFlashCard(function (res) {
                    view.state.hasFlashCard = JSON.parse(res);

                    view.dataFun();
                })
            });
        } else {
            view.dataFun();
        }


        /** 验证用户密码 */
        view.on("loginCheck", function (args) {
            // 密码加密
            let passMd5 = hex_md5(args.password);
            // 提交验证人员账号密码
            _dmApi.user.login(args.userCode, passMd5).then((res) => {
                if (res.code == 0) {
                    /** 账号密码登录 */
                    _dmApi.user.loginType = _dmApi.config.enums.loginType.account;

                    /** 获取当前用户的所有会议 */
                    _dmStore.meeting.meetingAllFunCcco(function () {

                    });

                    dm.getModule("MPSY").then((moduleObj) => {
                        if (!moduleObj) return;
                        // 设置登录人员名称
                        moduleObj.longinFun(true);
                        moduleObj.setLeftTopText("会议预约");
                    });
                    dm.showModule("HYYY");
                }
                else if (res.code == 1) {
                    /** 验证失败 */
                    _dmTool.tip.show(res.msg);
                }
            })
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
    // 刷卡登录
    flushCard(cardNumber) {
        if ($(view.self).find(".userLogon4").is(":visible")) {
            _dmApi.user.login(false, false, false, cardNumber).then((res) => {
                if (res.code == 0) {
                    /** 获取当前用户的所有会议 */
                    _dmStore.meeting.meetingAllFunCcco(function () {

                    });

                    dm.getModule("MPSY").then((moduleObj) => {
                        if (!moduleObj) return;
                        // 设置登录人员名称
                        moduleObj.longinFun(true);
                        moduleObj.setLeftTopText("会议预约");
                    });
                    dm.showModule("HYYY");
                } else {
                    _dmTool.tip.show(res.msg);
                }
            });
        }

    },
    // 扫码登录
    scanLogin(userId) {
        if ($(view.self).find(".userLogon2").is(":visible")) {
            let params = {
                "userId": userId,
            }
            _dmApi.user.scanLogin(params).then((res) => {
                if (res.code == 0) {
                    /** 获取当前用户的所有会议 */
                    _dmStore.meeting.meetingAllFunCcco(function () {

                    });

                    dm.getModule("MPSY").then((moduleObj) => {
                        if (!moduleObj) return;
                        // 设置登录人员名称
                        moduleObj.longinFun(true);
                        moduleObj.setLeftTopText("会议预约");
                    });
                    dm.showModule("HYYY");
                } else {
                    _dmTool.tip.show(res.msg);
                }
            });
        }
    },
    // 客户端通知人脸识别成功/失败
    tokenFaceIdentify(result) {
        _dmApi.user.login(false, false, false, false, result.userId).then((res) => {
            if (res.code == 0) {
                /** 获取当前用户的所有会议 */
                _dmStore.meeting.meetingAllFunCcco(function () {

                });

                // 关闭人脸识别
                if (_dmTool.equipmentType.sysType == 'az') {
                    _dmClient.set.closeFace();
                }

                dm.getModule("MPSY").then((moduleObj) => {
                    if (!moduleObj) return;
                    // 设置登录人员名称
                    moduleObj.longinFun(true);
                    moduleObj.setLeftTopText("会议预约");
                });
                dm.showModule("HYYY");
            } else {
                _dmTool.tip.show(res.msg);
            }
        });
    },
    // 客户端调用  人脸识别返回图片前端展示
    faceImgCallback(data) {
        view.setFaceImg(data)
    },
};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 扫码登录 */
        _dmWebsocket.on("userScanLogin", function (_data) {
            logic.scanLogin(_data);
        });

        /** 删除人脸识别图片 */
        _dmWebsocket.on("deleteImage", function (_data) {
            // 告诉客户端注册会议人脸信息
            _dmClient.set.deleteImage(_data.data);
        });

        /** 注册人脸识别图片 */
        _dmWebsocket.on("updateUserFaceData", function (_data) {
            // 告诉客户端注册会议人脸信息
            _dmClient.set.updateUserFaceData(_data.data);
        });

    },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmWebsocket = objectArg.dmWebsocket;
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;