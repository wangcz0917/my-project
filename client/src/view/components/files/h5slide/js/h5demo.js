
let _dmTool, _dmStore;

import h5Canvas from "./draw.js";

class H5Demo {
    constructor(args) {
        var that = this;

        // 文件id
        that.id = args.id;
        // 文件id_用户id
        that.fuid = args.fuid;
        // 当前文件H5路径
        that.url = args.url;

        // 协同枚举
        that.STEnum = args.STEnum;

        // 容器标识
        that.dom = "h5Div" + args.fuid;

        // 文稿控制器，由转换后的H5提供
        that.playbackController = {};

        // 文件属性
        that.page = {
            // 当前页
            nowPage: args.page || 0,
            // 当前步骤
            nowStep: -1,
            // 页面总页数
            countPage: 0,
        }

        // 文件缩放
        that.scale = 1;

        // 画布对象
        that.penCanvasObj = null;

        // 加载完成后
        that.loadAfter = args.loadAfter || function () { };
        // 事件传递
        that.close = args.close;

        // 初始化
        that.init(args.pSelf);
    }

    // 初始化
    init(_dom) {
        var that = this;
        if (!$("#" + that.dom).length) {
            _dom.append(`
                <div id="`+ that.dom + `" class="h5Div">

                    <div class="h5BoxClose">
                        <i></i>
                    </div>

                    <div class="h5PageModal"></div>
                    <div class="h5PageBox"> 
                        <div class="h5PageBoxTitle">`+ i18next.t("请选择页码") + `</div>
                        <div class="h5PageBoxContent"> 
                            <div class="pageNumList">1</div> 
                        </div> 
                    </div>

                    <div class="h5BtnDiv">
                        <div class="btnPrev">
                            <i></i>
                        </div>
                        <div class="btnPage">
                            <span class="h5NowPage">1</span>/<span class="h5TotalPage">12</span>
                        </div>
                        <div class="btnNext">
                            <i></i>
                        </div>
                        <div class="fPenBtn">
                            <i></i>
                            <span>`+ i18next.t("激光笔") + `</span>
                        </div>
                        <div class="fShareBtn">
                            <i></i>
                            <span>`+ i18next.t("协同") + `</span>
                        </div>
                    </div>

                    <div class="leftBtnPrev"><i></i></div>
                    <div class="rightBtnNext"><i></i></div>

                    <div class="imgShade"></div>

                    <div class="h5CanvasDiv"></div>
                    
                    <iframe class="h5Frame" src="`+ that.url + `"></iframe>        
                </div>
            `)
        }
        that.domFun();
    }

    // 加载内容
    domFun() {
        var that = this;
        // 提前注册事件，加载H5后，来自H5的调用
        that.register();

        // 显示界面
        $("#" + that.dom).addClass("active");

        // 资源加载完成
        $("#" + that.dom + ' .h5Frame')[0].onload = function () {
            var pDomW = $("#" + that.dom).width();
            var pDomH = $("#" + that.dom).height();
            // 根据加载的页面，改变内外层DOM元素的大小定位等
            $($("#" + that.dom + ' .h5Frame')[0].contentWindow.document.body).css({ "background-color": "#000", "height": pDomH + "px" });
            var _demoDom = $($("#" + that.dom + ' .h5Frame')[0].contentWindow.document.body).find("#content>div").eq(0);
            var domW = _demoDom.width();
            var domH = _demoDom.height();
            that.scale = 1;
            if (domW > pDomW || domH > pDomH) {
                that.scale = Math.min(pDomW / domW, pDomH / domH);
            }
            // 画布大小重定义
            $("#" + that.dom + " .h5CanvasDiv").css({
                "width": parseInt(domW * that.scale) + "px",
                "height": parseInt(domH * that.scale) + "px"
            })
            // 内容居中缩放显示
            var leftT = (pDomW - domW * that.scale) / 2;
            var topT = (pDomH - domH * that.scale) / 2;
            $($("#" + that.dom + ' .h5Frame')[0].contentWindow.document.body).find("#content>div").css({ "top": topT + "px", "left": leftT + "px", "transform": "scale(" + that.scale + ")", "transform-origin": " left top" });

            var hideSetTop = null;
            var titleHideFun = function () {
                clearTimeout(hideSetTop);
                hideSetTop = setTimeout(function () {
                    $("#" + that.dom).find(".h5BtnDiv,.h5BoxClose,.leftBtnPrev,.rightBtnNext").hide();
                }, 2500);
            }
            titleHideFun();

            // 重新处理隐藏事件
            $("#" + that.dom).find(".h5BtnDiv,.leftBtnPrev,.rightBtnNext,.h5CanvasDiv,.imgShade").bind("mousedown.btnHideFun mousemove.btnHideFun touchstart.btnHideFun", $.throttle(300, function () {
                $("#" + that.dom).find(".h5BtnDiv,.h5BoxClose,.leftBtnPrev,.rightBtnNext").show();
                titleHideFun();
            }))
            $($("#" + that.dom + ' .h5Frame')[0].contentWindow.document.body).unbind().bind("mousedown.btnHideFun mousemove.btnHideFun touchstart.btnHideFun", $.throttle(300, function () {
                $("#" + that.dom).find(".h5BtnDiv,.h5BoxClose,.leftBtnPrev,.rightBtnNext").show();
                titleHideFun();
            }))
        }

        //关闭按钮
        $("#" + that.dom + " .h5BoxClose").unbind().click(function () {
            that.destory();
        });
    }

    // 提前注册事件，加载H5后，来自H5的调用
    register() {
        var that = this;
        var ispringPresentationConnector = {};
        //切图程序生成的HTML会调用注册方法将播放器注册到当前页
        ispringPresentationConnector.register = function (player) {
            var firstLoad = true;
            var presentation = player.presentation();
            // 总页数
            that.page.countPage = presentation.slides().count();
            that.ispringPlayer = player;
            // 控制器
            that.playbackController = player.view().playbackController();
            // 监听翻页
            that.playbackController.slideChangeEvent().addHandler(function (_slideIndex) {
                //翻页至下一页自动清除批注
                if (that.page.nowPage != _slideIndex) {
                    // console.log("当前幻灯片已更改：" + _slideIndex);
                    that.clearPPTComment();
                    that.page.nowPage = _slideIndex;
                    that.page.nowStep = -1;
                    _dmStore.h5.setShareFun(that.STEnum.ChangePageStep);
                }

                /*左下角页码显示*/
                $("#" + that.dom + " .h5NowPage").html(_slideIndex + 1);
                $("#" + that.dom + " .h5TotalPage").html(that.page.countPage);
                /*页码栏当前页码*/
                $("#" + that.dom + " .pageNumList").removeClass('active');
                $("#" + that.dom + " .h5Page" + (_slideIndex + 1)).addClass('active');

                // 是否为第一次加载完成
                if (firstLoad) {
                    firstLoad = false;
                    // 加载完成后,回调
                    that.loadAfter();
                }
            });
            // 监听步骤
            that.playbackController.stepChangeEvent().addHandler(function (_stepIndex) {
                // window.console.log("Current step has been changed: " + that.page.nowStep + "-" + _stepIndex);
                // 防止协同时，翻页时重复发送
                if (that.page.nowStep < _stepIndex && (_stepIndex != 0 && that.page.nowStep != 0)) {
                    // console.log("当前步骤变化: " + _stepIndex);
                    that.page.nowStep = _stepIndex;
                    _dmStore.h5.setShareFun(that.STEnum.ChangePageStep);
                }
            });

            // that.playbackController.clock().tickEvent().addHandler(function (clock) {
            //     var timeOffset = clock.timestamp().timeOffset();
            //     var minutes = Math.floor(timeOffset / 60);
            //     var seconds = Math.round(timeOffset % 60);
            // });

            // 绑定按钮事件
            that.bindBtn();
        };
        window.ispringPresentationConnector = ispringPresentationConnector;
    };

    // 绑定按钮操作
    bindBtn = function () {
        var that = this;

        var pageStr = "";
        for (var i = 1; i <= that.page.countPage; i++) {
            pageStr += '<div class="pageNumList h5Page' + i + '">' + i + '</div>'
        }
        $("#" + that.dom + " .h5PageBoxContent").html(pageStr);

        //选择页码
        $("#" + that.dom + " .pageNumList").unbind().click(function () {
            var pageNumber = Number($(this).html()) - 1;
            if (that.page.nowPage != pageNumber) {
                that.clearPPTComment();
            } else {
                return
            }

            if (that.playbackController) {
                that.gotoPage(pageNumber);
                // 翻到指定页码
                _dmStore.h5.setShareFun(that.STEnum.ChangePageStep);
            }
        });

        //批注按钮
        $("#" + that.dom + " .fPenBtn").unbind().click(function () {
            if ($(this).hasClass('active')) {
                $(this).removeClass('active');
                that.closeDemoCanvas();
                _dmTool.tip.show("关闭批注");
                /*发送关闭批注*/
                _dmStore.h5.setShareFun(that.STEnum.CloseComment);
            } else {
                $(this).addClass('active');
                that.openComment();
                _dmTool.tip.show("开启批注");
                /*发送打开批注*/
                _dmStore.h5.setShareFun(that.STEnum.OpenComment);
            }
        });

        //开启、关闭协同
        var cooperTime = 0;
        $("#" + that.dom + " .fShareBtn").unbind().click(function () {
            if (Date.now() - cooperTime < 2500) {
                _dmTool.tip.show("请务频繁点击！");
                return;
            } else {
                cooperTime = Date.now();
            }
            // 检查当前状态
            _dmStore.share.syn.checkBox("", _dmStore.file.FileEnum.H5, true).then((args) => {
                if (args.status) {
                    that.shareBtnFun(args.type);
                }
            });
        });

        //关闭选择页码
        $("#" + that.dom + " .h5PageModal").unbind().click(function () {
            $("#" + that.dom + " .h5PageBox").removeClass("active");
            $("#" + that.dom + " .h5PageModal").hide();
        });
        //打开选择页码
        $("#" + that.dom + " .btnPage").unbind().click(function (e) {
            $("#" + that.dom + " .h5PageBox").addClass("active");
            $("#" + that.dom + " .h5PageModal").show();
        });

        // 上一页
        $('#' + that.dom + ' .btnPrev,#' + that.dom + ' .leftBtnPrev').unbind().bind("click", $.debounce(500, function () {
            that.PreComandAct();
        }))
        // 下一步 500ms
        $('#' + that.dom + ' .btnNext,#' + that.dom + ' .rightBtnNext').unbind().bind("click", $.debounce(500, function () {
            that.nextStepAct();
        }))

        // 增加激光笔按键事件
        document.onkeydown = function (ev) {
            var e = e || ev;
            var currKey = e.keyCode || e.which || e.charCode;
            if ((currKey > 7 && currKey < 14) || (currKey > 31 && currKey < 47)) {
                switch (currKey) {
                    case 38:
                    case 37:
                        if ($("#" + that.dom).is(":visible")) {
                            that.PreComandAct();
                        }
                        break;//"[方向键上]"
                    case 40:
                    case 39:
                        if ($("#" + that.dom).is(":visible")) {
                            that.nextStepAct();
                        }
                        break;//"[方向键下]"
                    default: break;
                }
            }
        };

        $("#" + that.dom + " .imgShade").unbind().click(function (e) {
            _dmTool.tip.show("主持协同中，无法操作！");
        });
    };

    // 被协同时
    beShareStatus = function (_data) {
        var that = this;
        $("#" + that.dom).find(".h5PageBox,.h5PageModal,.fShareBtn,.leftBtnPrev,.rightBtnNext,.btnPrev,.btnNext,.fPenBtn").remove();
        $("#" + that.dom + " .imgShade").show();

        // 是否开启批注
        if (_data.comment.status) {
            that.openComment();
        }
        else {
            that.closeDemoCanvas();
        }
    };

    /** 发起协同弹框按钮执行方法 */
    shareBtnFun = function (e) {
        var that = this;

        /** 开始分享 */
        var statusT = $("#" + that.dom).find(".fShareBtn").hasClass("active");

        switch (e) {
            /** 取消 */
            case "exit":
                /** 判断是打开协同还是关闭协同 */
                if (statusT) {
                    $("#" + that.dom).find(".fShareBtn").removeClass("active shareHost");

                    _dmStore.h5.setShareFun(that.STEnum.CloseShare)

                    _dmTool.tip.show("您取消了协同");

                    // 左上角标识
                    _dmStore.share.shareTipUi();
                }
                break;
            /** 主持模式 */
            case "host":
                _dmStore.share.syn.synModel(true);

                /** 判断是打开协同还是关闭协同 或再次发起 */
                if (!statusT) {
                    _dmStore.h5.setShareFun(that.STEnum.OpenShare)
                }

                $("#" + that.dom).find(".fShareBtn").addClass("active shareHost");

                _dmTool.tip.show("请开始主持会议");

                // 左上角标识
                _dmStore.share.shareTipUi();

                break;
        }
    };

    //下一步动作
    nextStepAct = function () {
        var that = this;
        try {
            if (that.playbackController.clock().state() == "stopped" && (that.page.nowPage + 1) == that.page.countPage) {
                _dmTool.tip.show("当前PPT已播放完毕");
            }
            that.playbackController.play();
            /*发送分享消息*/
            _dmStore.h5.setShareFun(that.STEnum.ChangePageStep);
        } catch (e) {
            console.log(e)
        }
    };

    //上一页动作
    PreComandAct = function () {
        var that = this;
        that.clearPPTComment();
        that.playbackController.gotoPreviousSlide();
        //发送上一页消息
        _dmStore.h5.setShareFun(that.STEnum.ChangePageStep);
    };

    // 暂停播放
    pauseVideo = function () {
        if (this.playbackController && this.playbackController.pause) {
            this.playbackController.pause();
        }
    };

    //播放至某一页
    gotoPage = function (indexPage, indexStep) {
        var that = this;
        that.page.nowPage = indexPage;
        indexStep = indexStep || -1;
        if (that.playbackController) {
            // 索引页，步骤索引，动画开始时间差（秒），是否自动播放
            that.playbackController.gotoTimestamp(indexPage, indexStep, 0, true);
            that.page.nowStep = indexStep;
        }
    };

    // 开启批注
    openComment = function () {
        var that = this;
        /** 判断批注对象不为空 */
        if (that.penCanvasObj != null) {
            that.penCanvasObj.destory();
            that.penCanvasObj = null;
        }

        // 显示画布
        $("#" + that.dom + " .h5CanvasDiv").html(`<canvas class="penCanvas"></canvas>`).show();

        /** 创建图片批注对象 */
        that.penCanvasObj = new h5Canvas($("#" + that.dom + " .penCanvas"));
        /** 设置画板宽高 */
        that.penCanvasObj.reSize($("#" + that.dom + " .h5CanvasDiv"));
    };

    // 清除批注
    clearPPTComment = function () {
        var that = this;
        /** 判断批注对象不为空 */
        if (that.penCanvasObj != null) {
            /** 则清空画板 */
            that.penCanvasObj.clearsCanvasid();
        }
    };

    // 关闭批注
    closeDemoCanvas = function () {
        var that = this;
        /** 判断批注对象不为空 */
        if (that.penCanvasObj != null) {
            that.penCanvasObj.destory();
            that.penCanvasObj = null;
        }
        $("#" + that.dom + " .h5CanvasDiv").hide();
    }

    // 销毁,关闭
    destory = function () {
        var that = this;

        that.close(function () {
            that.page.nowStep = -1;
            that.page.nowPage = 0;

            // 关闭批注
            if ($("#" + that.dom + " .fPenBtn").hasClass('active')) {
                $("#" + that.dom + " .fPenBtn").removeClass('active');
                that.closeDemoCanvas();
            }

            /*发送分享消息*/
            _dmStore.h5.setShareFun(that.STEnum.CloseShare);
            // 暂停播放
            that.pauseVideo();
            // 隐藏界面
            $("#" + that.dom).removeClass("active");
            // 移除dom
            $("#" + that.dom).remove();
        });
    };
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
    })
})


export default H5Demo;