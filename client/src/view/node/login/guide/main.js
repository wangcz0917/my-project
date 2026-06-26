/** 进入系统  人名显示引导页面 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "进入系统",
        /** 模块标识 */
        nickTitle: "JRXT",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.login
    },
    /** 是否开启自定义模板 */
    sysThemeCustomData: {},
    // 模板布局类型
    LayoutTemplateTypeEnum:{
        front: 1,            // 前屏
        behind: 2,           // 后屏
        big: 3,              // 大屏
        ink: 4,              // 墨水屏
        linux: 5,            // 桌牌
        navigation: 6,       // 导览屏
        wifi: 13,            // wifi墨水瓶
        wiredTablePlate: 14, // 有线墨水屏
        new_front: 16,       // 新款前屏
    }
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#guideDiv",
    /** 阻止动画 */
    animteStop: true,
    /** 数据 */
    state: {
        /** 会议名 */
        title: "",
        /** 用户名 */
        username: "",
        company: "",
        rank: "",
        customWidthScale: 1,
        customHeightScale: 1,
    },

    // 布局方案元素
    guideEnum: {
        meetingName: { value: 1, default: "会议名称" },
        userName: { value: 2, default: "参会人员" },
        position: { value: 3, default: "人员职务" },
        department: { value: 4, default: "人员单位" },
        loginButton: { value: 5, default: "进入系统" },
        logoutButton: { value: 7, default: "退出登录" }
    },

    /** 初始化 */
    init: function (_self) {

        if (!$(this.self).length) {
            _self.html(`
                <div id="guideDiv">
                    <div class="topBtn">
                        <div class="topBarBack topMeet">
                            <i></i>
                            <span>`+ i18next.t("选择会议") + `</span>
                        </div>
                        <div class="topBarBack topLogin">
                            <i></i>
                            <span>`+ i18next.t("退出") + `</span>
                        </div>
                    </div>
                    <!-- 默认 -->
                    <div id="guideDivMain">
                        <div class="guideDivMainTxt">
                            <div class="guideDivMainTxtTitle">
                                <div></div>
                            </div>
                            <div class="guideDivMainTxtUsername">
                                <span></span>
                                <ul>
                                    <label class="txtCompany">-</label>
                                    <label class="txtRank">-</label>
                                </ul>
                            </div>
                        </div>

                    </div>
                    <!-- 默认 -->
                    <div id="guideDivInto">
                        <div class="guideDivIntoSlide">
                            <i class="cancel" data-txt="`+ i18next.t("退出登录") + `"></i>
                            <i class="dianji"></i>
                            <i class="entering" data-txt="`+ i18next.t("进入系统") + `"></i>
                        </div>
                    </div>

                    <!-- 自定义的 -->
                    <div id="guideDivCustom">
                        <div class="guideDivMainTxt">
                            <div class="guideDivMainTxtTitle"></div>
                            <p class="guideDivMainTxtUsername">
                                <span></span>
                            </p>
                            <div class="guideDivCompany">`+ i18next.t("所属公司") + `</div>
                            <div class="guideDivRank">`+ i18next.t("所属职位") + `</div>
                            <p class="guideDivMainTxtBtn">进入系统</p>
                            <p class="guideDivExitTxtBtn">退出登录</p>
                        </div>
                    </div>
                </div>
                `)
        }
        this.themeFun();
    },
    /** 主题样式 */
    themeFun: function () {

        // 党政红主题进入系统无动画
        //     if (dm.sysTheme == "red") {
        this.animteStop = true;
        //     }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.title = obj.title;
        this.state.username = obj.username;
        this.state.company = obj.company;
        this.state.rank = obj.rank;

        state.sysThemeCustomData = obj.sysThemeCustomData;
        dm.sysThemeCustom = false;
        /** 判断是否开启自定义 */
        if (state.sysThemeCustomData && state.sysThemeCustomData.templateImg && _dmTool.equipmentType.sysType != 'az') {
            dm.sysThemeCustom = true;
            $(this.self).find("#guideDivMain,#guideDivInto").hide();
            $(this.self).find("#guideDivCustom").show();
            $(this.self).find("#guideDivCustom").css("background-image", "url(" + dmRootPath.rootPath + state.sysThemeCustomData.templateImg + ")");
        } else {
            $(this.self).find("#guideDivMain,#guideDivInto").show();
            $(this.self).find("#guideDivCustom").hide();
        }


        /** 根据配置的参数来显示隐藏 退出到账号登录按钮 */
        if (dm.sysParam.secondaryValidation == "0") {
            $(this.self).find(".topBarBack.topLogin").hide();
        } else {
            $(this.self).find(".topBarBack.topLogin").show();
        }

        this.showFun();
        this.eventFun();
    },
    /** 数据显示 */
    showFun: function () {
        this.domFun();
    },
    // 隐藏
    hideFun: function () {

    },
    /** 数据可视化 */
    domFun: function () {

        var that = this;
        if (dm.sysThemeCustom) {
            
            $(that.self).find(".guideDivMainTxtUsername>span").html(that.state.username)
            /** 根据后台的配置来显示对应的内容 */
            let templateImg = new Image();
            templateImg.src = dmRootPath.rootPath + state.sysThemeCustomData.templateImg;
            
            templateImg.onload = function () {
                // 先隐藏自定义元素
                $(that.self + " #guideDivCustom").find(".guideDivMainTxtTitle").hide();
                $(that.self).find(".guideDivMainTxtUsername").hide();
                $(that.self).find(".guideDivCompany").hide();
                $(that.self).find(".guideDivRank").hide();
                // 计算比例
                that.state.customWidthScale = $("body").width() / templateImg.width;
                that.state.customHeightScale = $("body").height() / templateImg.height;
                state.sysThemeCustomData.schemaList[0].schemaDetailList.forEach(function (item, index) {
                    // 根据比例设置宽高大小和位置
                    let elementWidth = Math.round(item.elementWidth * that.state.customWidthScale);
                    let elementHeight = Math.round(item.elementHeight * that.state.customHeightScale);
                    let elementTextSize = Math.round(item.elementTextSize * that.state.customWidthScale);
                    let elementPoints = item.elementPoint.split(",");
                    let elementPoint = Math.round(elementPoints[0] * that.state.customWidthScale) + "," + Math.round(elementPoints[1] * that.state.customHeightScale);
                    let textAlign = item.elementHorizontalAlign == 1? "left": item.elementHorizontalAlign == 3? "right" : "center";
                    switch (item.elementType) {
                        /** 会议名称 */
                        case that.guideEnum.meetingName.value:
                            var _titleDom = $(that.self + " #guideDivCustom").find(".guideDivMainTxtTitle");
    
                            _titleDom.css({
                                "width": Math.abs(elementWidth - (elementPoint.split(",")[0] * 2)) + "px",
                                "height": elementHeight + "px",
                                "position": "absolute",
                                "top": elementPoint.split(",")[1] + "px",
                                "left": elementPoint.split(",")[0] + "px",
                                "margin": 0,
                                "font-size": elementTextSize + "px",
                                "color": item.elementTextColor,
                                "display": "block",
                                "text-align": textAlign,
                                "font-family": item.fontFamilyName,
                            })
                            _titleDom.html(that.state.title);
    
                            break;
                        /** 参会人员 */
                        case that.guideEnum.userName.value:
                            $(that.self).find(".guideDivMainTxtUsername").addClass("guide");
                            $(that.self).find(".guideDivMainTxtUsername").css({
                                "width": Math.abs(elementWidth - (elementPoint.split(",")[0] * 2)) + "px",
                                "height": elementHeight + "px",
                                "position": "absolute",
                                "top": elementPoint.split(",")[1] + "px",
                                "left": elementPoint.split(",")[0] + "px",
                                "margin": 0,
                                "font-size": elementTextSize + "px",
                                "color": item.elementTextColor,
                                "padding": 0,
                                "display": "block",
                                "text-align": textAlign,
                                "font-family": item.fontFamilyName,
                            })
    
                            $(that.self).find(".guideDivMainTxtUsername>span").css({
                                "font-size": elementTextSize + "px"
                            })
                            break;
                        /** 人员职务 */
                        case that.guideEnum.position.value:
                            $(that.self).find(".guideDivRank").css({
                                "width": Math.abs(elementWidth - (elementPoint.split(",")[0] * 2)) + "px",
                                "height": elementHeight + "px",
                                "position": "absolute",
                                "top": elementPoint.split(",")[1] + "px",
                                "left": elementPoint.split(",")[0] + "px",
                                "margin": 0,
                                "font-size": elementTextSize + "px",
                                "color": item.elementTextColor,
                                "padding": 0,
                                "display": "block",
                                "text-align": textAlign,
                                "font-family": item.fontFamilyName,
                            })
                            if (that.state.rank == '') {
                                $(that.self).find(".guideDivRank").remove();
                            }
                            else {
                                $(that.self).find(".guideDivRank").html(that.state.rank);
                            }
                            break;
                        /** 人员单位 */
                        case that.guideEnum.department.value:
                            $(that.self).find(".guideDivCompany").css({
                                "width": Math.abs(elementWidth - (elementPoint.split(",")[0] * 2)) + "px",
                                "height": elementHeight + "px",
                                "position": "absolute",
                                "top": elementPoint.split(",")[1] + "px",
                                "left": elementPoint.split(",")[0] + "px",
                                "margin": 0,
                                "font-size": elementTextSize + "px",
                                "color": item.elementTextColor,
                                "padding": 0,
                                "display": "block",
                                "text-align": textAlign,
                                "font-family": item.fontFamilyName,
                            })
                            
                            if (that.state.company == '') {
                                $(that.self).find(".guideDivCompany").remove();
                            }
                            else {
                                $(that.self).find(".guideDivCompany").html(that.state.company);
                            }
                            break;
                        /** 进入系统按钮 */
                        case that.guideEnum.loginButton.value:
                            $(that.self).find(".guideDivMainTxtBtn").css({
                                "width": elementWidth+"px",
                                "height": elementHeight + "px",
                                "line-height": elementHeight + "px",
                                "position": "absolute",
                                "top": elementPoint.split(",")[1] + "px",
                                "left": elementPoint.split(",")[0] + "px",
                                "margin": 0,
                                "font-size": elementTextSize + "px",
                                "color": item.elementTextColor,
                                "overflow": "visible",
                                "padding": 0,
                                "text-align": textAlign,
                            })
                            break;

                        /** 退出登录按钮 */
                        case that.guideEnum.logoutButton.value:
                            $(that.self).find(".guideDivExitTxtBtn").css({
                                "width": elementWidth+"px",
                                "height": elementHeight + "px",
                                "line-height": elementHeight + "px",
                                "position": "absolute",
                                "top": elementPoint.split(",")[1] + "px",
                                "left": elementPoint.split(",")[0] + "px",
                                "margin": 0,
                                "font-size": elementTextSize + "px",
                                "color": item.elementTextColor,
                                "overflow": "visible",
                                "padding": 0,
                                "text-align": textAlign,
                            })
                            break;
                    }
                })

                // 加载完成之后显示dom
                $(that.self).parent().addClass("active");

                var tT = $(that.self).find(".guideDivMainTxt");
                /** 显示效果处理 */
                if (tT.hasClass("active")) {
                    tT.removeClass("active")
                }
                requestAnimFrame(function () {
                    tT.addClass("active");
                });
                $(that.self).find("#guideDivMain,#guideDivInto").hide();
                $(that.self).find("#guideDivCustom").show();
                $(that.self).find("#guideDivCustom").css("background-image", "url(" + dmRootPath.rootPath + state.sysThemeCustomData.templateImg + ")");

                _dmTool.loadTip.hide();
            };


        } else {
            $(this.self).parent().addClass("active");

            // 加载完成之后显示dom
            var tT = $(this.self).find(".guideDivMainTxt");
            /** 显示效果处理 */
            if (tT.hasClass("active")) {
                tT.removeClass("active")
            }
            requestAnimFrame(function () {
                tT.addClass("active");
            });
            $(this.self).find("#guideDivMain,#guideDivInto").show();
            $(this.self).find("#guideDivCustom").hide();

            _dmTool.loadTip.hide();

            var _titleDom = $(that.self + " #guideDivMain .guideDivMainTxtTitle div")[0];
            _dmTool.splitWord.format(that.state.title, _titleDom);

            $(that.self).find(".guideDivMainTxtUsername>span").html(that.state.username);

            if (that.state.company == '') {
                $(that.self).find(".txtCompany").remove();
            }
            else {
                $(that.self).find(".txtCompany").html(that.state.company);
            }
            if (that.state.rank == '') {
                $(that.self).find(".txtRank").remove();
            }
            else {
                $(that.self).find(".txtRank").html(that.state.rank);
            }

            /**
             * 计算字号显示
             * @param {*} element dom元素
             * @param {*} pDomW 限制宽
             * @param {*} pDomH 限制高
             * @param {*} minFontSize 最小字号
             * @param {*} maxFontSize 最大字号
             */
            function adjustFontSize(element, pDomW, pDomH, minFontSize, maxFontSize) {
                if (element) {
                    const targetWidth = pDomW || element.offsetWidth; // 目标宽度
                    const targetHeight = pDomH || element.offsetWidth; // 目标宽度
                    const text = element.innerText; // 文本内容
                    let fontSize = maxFontSize || targetWidth / 5; // 字号的最大值
                    let lastFontSize = fontSize;

                    do {
                        element.style.fontSize = fontSize-- + 'px'; // 逐渐减小字号
                        const computedWidth = element.offsetWidth; // 计算新字号后的宽度
                        const computedHeight = element.offsetHeight; // 计算新字号后的高度
                        // 宽高都在指定dom范围内有效
                        if ((computedWidth <= targetWidth && computedHeight + 50 < targetHeight) || fontSize <= minFontSize) {
                            break; // 当宽度小于等于目标宽度或字号小于最小字号时停止循环
                        }
                        lastFontSize = fontSize;
                    } while (fontSize > minFontSize);

                    if (lastFontSize === undefined) {
                        element.style.fontSize = (minFontSize || 1) + 'px'; // 如果无法满足条件，设置最小字号
                    }
                }
            }

            // 调用函数，传入div元素和目标宽度
            var nameResizeFun = function () {
                var pDomW = $(that.self).find(".guideDivMainTxtUsername").width();
                var pDomH = $(that.self).find(".guideDivMainTxtUsername").height();
                // 无公司和职务，字号放大处理
                if (that.state.company != '' || that.state.rank != '') {
                    pDomH = $(that.self).find(".guideDivMainTxtUsername").height() - $(that.self).find(".guideDivMainTxtUsername>ul").height() * 2;
                }
                // 设置姓名css样式，防止部分国产化获取dom高度时不一致
                $(that.self).find(".guideDivMainTxtUsername>span").css("display", "block");
                adjustFontSize($(that.self).find(".guideDivMainTxtUsername>span")[0], pDomW, pDomH, dm.usedSize * 6);
            }
            nameResizeFun();
            /** 实时更新 */
            _dmTool.domResize.on("domResize", function (args) {
                nameResizeFun();
            })
        }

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

        /** 会议选择 */
        clickFun(".topMeet", function (e) {
            that.trigger("remeet", {});
        });

        /** 点击进入系统 */
        clickFun(".guideDivMainTxtBtn", function (e) {
            view.enterFun();
        });

        /** 点击退出登录 */
        clickFun(".guideDivExitTxtBtn", function (e) {
            that.trigger("reback", {});
        });

        /** 退出 */
        clickFun(".topLogin", function (e) {
            that.trigger("reback", {});
        });

        // 单机版本直接显示进入条
        // if (_dmStore.login.dragShow || !dm.isInClient) {
        //     if (this.state.sysThemeCustom) {
        //         /** 显示自定义主题的进入系统按钮 */
        //         this.showCustomBtn();
        //     } else {
        //         /** 显示进入条 */
        //         this.bindHandFun();
        //     }
        // }

    },
    /** 显示自定义主题的进入系统按钮 */
    showCustomBtn: function () {
        // $(this.self).find(".guideDivMainTxtBtn").show();
    },

    /** 手势交互 */
    bindHandFun: function () {
        var that = this;
        /** 判断是否开启自定义 */
        if (dm.sysThemeCustom) {
            $(this.self).find("#guideDivMain,#guideDivInto").hide();
            $(this.self).find("#guideDivCustom").show();
            $(this.self).find("#guideDivCustom").css("background-image", "url(" + dmRootPath.rootPath + state.sysThemeCustomData.templateImg + ")");

        } else {
            $(this.self).find("#guideDivMain,#guideDivInto").show();
            $(this.self).find("#guideDivCustom").hide();
        }

        var animating = "250ms";

        var divT = $(that.self).find("#guideDivInto");
        var intoBg = $(that.self).find(".guideDivIntoSlide");
        var djT = $(that.self).find(".dianji");
        var cancelT = $(that.self).find(".cancel");
        var enterT = $(that.self).find(".entering");
        var tmstatus = false;

        var barSet = null;

        var cancelFun = function () {
            that.trigger("cancelClick", {});
        }
        // /** 注销 */
        // cancelT.unbind().bind("click", $.debounce(dm.clickDelay, function () {
        //     cancelFun();
        // }))
        // /** 进入 */
        // enterT.unbind().bind("click", $.debounce(dm.clickDelay, function () {
        //     view.enterFun();
        // }))

        var bindHandMoveFun = function () {
            djT.css({
                "transform": "translate(0px,0%)",
                "transition": "all " + animating + ""
            });

            var startx = 0;

            var divTW = divT.width() / 2;
            /** 左边距 */
            var pWidth = parseInt(divT.eq(0).width() - intoBg.eq(0).width()) / 2;
            /** 子内中心 */
            var cWidth = parseInt(intoBg.eq(0).width() / 2);
            /** 按钮宽的一半 */
            var tWidth = parseInt(djT.eq(0).width() / 2);

            /** 当前手指图标位置 */
            var posNowL = 0;

            /** 处理左右标识状态 */
            var tagStatus = function (_startx) {
                /** 处理左右标识状态 */
                if (_startx - tWidth - pWidth <= tWidth * 3) {
                    var opT = (_startx - tWidth - pWidth) / (tWidth * 3);
                    opT = opT > 1 ? 1 : opT;
                    opT = opT <= 0 ? 0 : opT;
                    cancelT.css({
                        "opacity": parseInt(opT * 100) / 100
                    });
                } else if (_startx + tWidth * 3 > pWidth + cWidth * 2) {
                    var opT = 1 + ((pWidth + cWidth * 2 - (_startx + tWidth * 3)) / tWidth) * 3;
                    opT = opT > 1 ? 1 : opT;
                    opT = opT <= 0 ? 0 : opT;
                    enterT.css({
                        "opacity": parseInt(opT * 100) / 100
                    });
                } else {
                    cancelT.css({
                        "opacity": "1"
                    });
                    enterT.css({
                        "opacity": "1"
                    });
                }
            };
            /** 手指接触屏幕 */
            intoBg.eq(0).unbind()
                .bind("touchstart mousedown", function (e) {
                    e.preventDefault();
                    clearTimeout(barSet);
                    tmstatus = true;
                    if (e.changedTouches && e.changedTouches[0]) {
                        startx = e.changedTouches[0].pageX;
                    } else {
                        startx = e.pageX;
                    }
                    djT.css({
                        "transition": "all 0ms",
                        transform: "translate(" + (startx - divTW) + "px,0%)"
                    });
                    tagStatus(startx);
                })
                .bind("touchmove mousemove", function (e) {
                    if (tmstatus) {
                        e.preventDefault();
                        if (e.changedTouches && e.changedTouches[0]) {
                            startx = e.changedTouches[0].pageX;
                        } else {
                            startx = e.pageX;
                        }

                        var posX = 0;
                        if (startx - tWidth <= pWidth) {
                            posX = -cWidth + tWidth;
                        } else if (startx > pWidth + cWidth * 2 - tWidth) {
                            posX = cWidth - tWidth;
                        } else {
                            posX = startx - divTW;
                        }
                        posNowL = posX;
                        djT.css({
                            transform: "translate(" + posX + "px,0%)"
                        });

                        tagStatus(startx);
                    }
                })
                .bind("touchend mouseup mouseout", function (e) {
                    if (tmstatus) {
                        e.preventDefault();
                        hideBar();
                        if (e.changedTouches && e.changedTouches[0]) {
                            startx = e.changedTouches[0].pageX;
                        } else {
                            startx = e.pageX;
                        }

                        var posX = 0;
                        if (startx - tWidth <= pWidth) {
                            posX = -cWidth + tWidth;
                        } else if (startx > pWidth + cWidth * 2 - tWidth) {
                            posX = cWidth - tWidth;
                        } else {
                            posX = startx - divTW;
                        }
                        posNowL = posX;

                        if (posNowL - 120 <= -cWidth) {
                            cancelFun();
                        } else if (posNowL + 120 >= cWidth) {
                            view.enterFun();
                        }
                        posNowL = 0;
                        tmstatus = false;
                        tagStatus(startx);

                        cancelT.css({
                            "opacity": "1"
                        });
                        enterT.css({
                            "opacity": "1"
                        });
                        djT.css({
                            "transform": "translate(0px,0%)",
                            "transition": "all 0"
                        });
                    }
                });
        };

        /** 显示栏 */
        var showBar = function () {
            divT.addClass("active show");
            bindHandMoveFun();

            /** 实时更新 */
            _dmTool.domResize.on("domResize", function (args) {
                bindHandMoveFun();
            })

            hideBar();
        };
        /** 隐藏栏 */
        var hideBar = function () {
            clearTimeout(barSet);
            /** 是否阻止动画 */
            if (!that.animteStop) {
                barSet = setTimeout(function () {
                    intoBg.eq(0).unbind();
                    djT.unbind().bind("click", $.debounce(dm.clickDelay, function () {
                        showBar();
                    }))
                    divT.removeClass("active");
                    djT.css({
                        "transform": "translate(0px,-100%)",
                        "transition": "all " + animating + ""
                    });
                }, 5000)
            }
        };
        djT.unbind().bind("click", $.debounce(dm.clickDelay, function () {
            showBar();
        }));

        showBar();

    },
    // 进入系统，验证是否需要密码
    enterFun: function () {
        var that = this;
        // 验证会议密码
        var checkMeetingPass = function () {
            // 是否存在会议密码
            if (_dmStore.meeting.nowmeeting.meetingPassword) {
                dm.passauthen(i18next.t("会议口令："), function (pass) {
                    that.trigger("checkPass", {
                        'pass': pass
                    });
                },"口令")
            }
            else {
                that.trigger("enterClick", {});
            }
        }

        // 是否需要用户认证
        if (_dmStore.meeting.nowmeeting.config.ENABLE_SECOND_LEVEL_PASS) {
            if (_dmApi.user.loginType == _dmApi.config.enums.loginType.seating) {
                _dmTool.userCheckBox.show(function () {
                    checkMeetingPass();
                });
            }
            else {
                checkMeetingPass();
            }
        }
        else {
            checkMeetingPass();
        }
    },

    // 隐藏进入系统元素
    hideLoginFun: function () {
        $(this.self).find("#guideDivInto").hide();
    },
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

        _dmTool.loadTip.show(i18next.t("加载中！"))

        let layoutTemplateType = state.LayoutTemplateTypeEnum.behind;
        _dmStore.meeting.nowmeeting.getLayoutTemplate(layoutTemplateType).then(()=>{

            /** 数据初始化 */
            view.dataFun({
                title: _dmStore.meeting.nowmeeting.meetingName,
                username: _dmApi.user.nickname,
                company: _dmApi.user.company,
                rank: _dmApi.user.userRank,
                sysThemeCustomData: _dmStore.meeting.nowmeeting.sysThemeCustomData,
            });
        })

        if (dm.isOnline) {
            // 在线状态下不是进行中会议查找自身的进行中会议弹出是否跳转进行中会议
            logic.getGoProgressMeeting();
        }

        /** 会议选择 */
        view.on("remeet", function (args) {
            if (_dmTool.progressBar.status) {
                _dmTool.alertBox.show({
                    type: "warning",
                    txt: i18next.t("正在下载文件中，确认操作，停止下载文件？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "warning",
                        fun: function () {
                            // 停止下载文件
                            _dmStore.downfile.stopDownloadFile();
                            // 删除当前查看会议的id存储数据
                            _dmStore.login.clearMeetingData();
                            // 清空接口请求队列
                            dm.destroyAjax();
                            /** 初始化登录 */
                            _dmStore.login.init(true)
                            console.warn("网页中，账号登录，无法获取账号信息，请通过应用端测试！")
                        }
                    }],
                    isClose: true
                });
            } else {
                // 停止下载文件
                _dmStore.downfile.stopDownloadFile();
                // 删除当前查看会议的id存储数据
                _dmStore.login.clearMeetingData();
                // 清空接口请求队列
                dm.destroyAjax();
                /** 初始化登录 */
                _dmStore.login.init(true)
                console.warn("网页中，账号登录，无法获取账号信息，请通过应用端测试！")
            }
        });

        /** 用户登录 */
        view.on("reback", function (args) {
            if (_dmTool.progressBar.status) {
                _dmTool.alertBox.show({
                    type: "warning",
                    txt: i18next.t("正在下载文件中，确认操作，停止下载文件？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "warning",
                        fun: function () {
                            // 停止下载文件
                            _dmStore.downfile.stopDownloadFile();
                            _dmStore.login.userExitYesFun(true);
                        }
                    }],
                    isClose: true
                });
            } else {
                _dmStore.login.userExitFun(true);
            }
        });

        /** 退出 */
        view.on("cancelClick", function (args) {
            _dmStore.login.userExitFun();
        });

        /** 进入 */
        view.on("enterClick", function (args) {
            /** 进入系统 */
            logic.enterPage()
        });

        /** 验证密码 */
        view.on("checkPass", function (args) {
            if (args.pass == _dmStore.meeting.nowmeeting.meetingPassword) {
                _dmTool.alertBox.hide();
                /** 进入系统 */
                logic.enterPage()
                _dmTool.tip.show("口令验证正确！");
            }
            else {
                _dmTool.tip.show("口令错误！");
            }

            // var param = {}
            // param.password = window.btoa(args.pass);
            // var that = this
            // /** 向后台请求菜单数据 */
            // _dmApi.userPasswordLoginFun(param, function (res) {
            //     if (res.code == 0) {
            //         _dmTool.alertBox.hide();
            //         /** 进入系统 */
            //         logic.enterPage()
            //         _dmTool.tip.show(res.data);
            //     } else {
            //         $(".boxMainTxtBox input").val("");
            //         _dmTool.tip.show(res.msg);
            //     }
            // })

        });
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /** 手势绑定 */
    bindHandFun() {
        view.bindHandFun();
    },

    /** 显示自定义主题的进入系统按钮 */
    showCustomBtn() {
        view.showCustomBtn();
    },

    /** 判断当前会议是否有进入限制 */
    enterPage() {
        if (_dmStore.meeting.nowmeeting.authentication == undefined) {
            _dmStore.meeting.nowmeeting.authentication = ""
        }
        var authentication = _dmStore.meeting.nowmeeting.authentication == "" ? [] : JSON.parse(_dmStore.meeting.nowmeeting.authentication);

        if (authentication.length == 0) {
            _dmStore.login.userIntoHome();

        } else {
            /** 判断当前会议是否有限制 */
            dm.showModule("SFRZ");
        }

    },

    // 隐藏进入系统元素
    hideLogin() {
        view.hideLoginFun();
    },

    // 判断当前会议是否是进行中会议，不是进行中会议查找自身的进行中会议弹出是否跳转进行中会议
    getGoProgressMeeting() {
        if (_dmStore.meeting.nowmeeting.status != _dmApi.config.enums.meetingStatus.progress) {
            let meeting = _dmStore.meeting.nowUserMeetingList.find((item) => item.status == _dmApi.config.enums.meetingStatus.progress);
            if (meeting) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("有会议在进行中，是否前往？"),
                    btn: [{
                        t: "取消",
                        style: "",
                        fun: function () {

                        }
                    },
                    {
                        t: "确定",
                        style: "default",
                        fun: function () {
                            _dmStore.login.getMeetDataCon([meeting]);
                        }
                    }
                    ]
                });
            }
        }
    },

};

/** 模块通信 */
const socket = {
    /** 监听 */
    listen: function () {
    },
    /** 发送命令 */
    send: {
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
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