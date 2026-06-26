/**
 * version 2025.6.23
 **/

import PdfViewer from "./pdfViewer.js";
import { openSoftBoard } from "../../../../../assets/js/dmplug/keyBoard/js/useSoftBoard.js";

// 文件页面展示
class FileDom {
    constructor(
        arg = {
            // 文件id_用户id
            fuid: "",
            // 用户id
            userId: null,
            // 用户别名
            nickName: "",
            // 文件dom容器
            fileContainer: "",
            // 批注属性
            canvasParas: {
                tool: "Pencil",
                color: "#3A3A3A",
                stroke: 4,
                fontSize: "20",
                fontFamily: "黑体"
            },
            // 协同时使用的文件id,有个人新文件时，使用原始文件id进行协同
            shareDatumID: null,
            // 文件ID
            fileId: null,
            // 文件路径
            fileUrl: "",
            // 是否为单页查看
            isPageMode: false,
            // 手笔分离
            isSeparByPencil: false,
            // 是否隐藏按钮,如大屏等
            isDisabled: false,
            // 笔触可选属性
            penConfig: {
                colors: [
                    { text: '黑色', color: '#3A3A3A' },
                    { text: '梅红色', color: '#FF00FF' },
                    { text: '鲜绿色', color: '#00FF00' },
                    { text: '深蓝色', color: '#0000FF' },
                    { text: '黄色', color: '#FFFF00' },
                    { text: '淡蓝色', color: '#0099FF' },
                    { text: '紫色', color: '#9900FF' },
                    { text: '橘黄色', color: '#FF9900' }
                ],
                pensizes: [2, 4, 6, 8, 10, 12, 14],
                // 字体
                textType: ['微软雅黑', '宋体', '楷体', '仿宋'],
                // 字体
                textSize: ['18', '16', '14', '12'],
            },
            // 文件页所有数据一定要按照页码顺序排序
            pageData: [],
            // 支持H5
            isH5: false,
            // 支持原文件
            isOrFile: false,
            // 支持批注
            isCommentFile: true,
            // mupdf加载worker路径
            muWorkerUrl: '',
            // 单页模式下启用翻页动画
            isSingleFlip: false,
        },
        event = {
            // 关闭时，确认是否在协同中，在协同中则弹出确认框，不在则直接关闭
            toCloseShareCheck: function () {
                return new Promise((res, rej) => {
                    if (confirm(i18next.t("正在协同中，确定退出吗？"))) {
                        res();
                    }
                    else {
                        rej();
                    }
                })
            },
            // 保存时，确认是否有编辑过，批注或旋转页，有则弹出确认框，否则直接退出
            toSaveCommentCheck: function () {
                return new Promise((res, rej) => {
                    if (confirm(i18next.t("是否保存对文件的编辑？"))) {
                        res();
                    }
                    else {
                        rej();
                    }
                })
            },
            shareSendData: function () { },
            // 发起协同时，确认框
            toShareCheck: function () {
                return new Promise((res, rej) => {
                    if (confirm(i18next.t("是否开始协同？"))) {
                        res();
                    }
                    else {
                        rej();
                    }
                })
            },
            // 获取书签
            getBook: new Promise((res, rej) => { res(false) }),
            // 设置书签
            setBook: new Promise((res, rej) => { res(true) }),
            triggerChangeView: function () { }
        }
    ) {
        // 参数
        this.arg = arg;
        // 事件方法
        this.event = event;
        // 文件视图对象
        this.pdfView = null;
        // 旋转观察器
        this.domResizeObserver = {
            observer: null,
            width: 0,
            height: 0,
        };

        this.domId = "fileId" + arg.fuid;

        // 初始化
        this._init(this.domId);

        // 是否在单页被协同状态下
        this.isSingleBeShare = false;

        // 绑定按钮事件
        this._bindBtn();
        // 监听事件触发
        this._onEvent();

        $("#" + this.domId).show();

    }

    // 节点
    _elDom(_dom) {
        return $("#" + this.domId).find(_dom);
    }

    // 初始页面dom
    _init(_fileDom) {
        if (!$("#" + _fileDom).length) {
            $(this.arg.fileContainer).append(`
                <div id="`+ _fileDom + `" class="fileDiv">

                    <!--文件内容区域-->
                    <div class="fileDivPage">
                        <div class="fileDivPageDiv"></div>
                    </div>
                
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>`+ i18next.t("返回") + `</span>
                        </div>
                        <!-- 左上角关闭按钮 -->
                        <div class="topBarClose">
                            <i></i>
                        </div>
                    </div>
                
                    <div class="footerTools">
                        <div class="toolBtn btnViewModel single">
                            <div>
                                <i></i>
                            </div>
                            <label>`+ i18next.t("单页") + `</label>
                        </div>
                        <div class="toolBtn btnNewFile">
                            <div>
                                <i></i>
                            </div>
                            <label>`+ i18next.t("资料") + `</label>
                        </div>

                        <!--批注-->
                        <div class="toolsPz">

                            <div class="btnTool `+ (this.arg.isCommentFile ? '' : 'disable') + `">
                                <div>
                                    <i></i>
                                </div>
                                <label>`+ i18next.t("批注") + `</label>
                            </div>

                            <!-- 更多工具 -->
                            <div class="toolsmore">
                                <div class="commentToolBtn btnPen">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("笔") + `</label>
                                </div>
                                <div class="commentToolBtn btnLaserPen">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("激光笔") + `</label>
                                </div>
                                <!--  <div class="commentToolBtn btnSelect">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("选择") + `</label>
                                </div>  -->
                                <div class="commentToolBtn btnItext">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("文字") + `</label>
                                </div>
                                <div class="commentToolBtn btnEraser">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("橡皮") + `</label>
                                </div>
                                <div class="btnToolsDel">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("清除") + `</label>
                                </div>
                                <div class="btnPenSize">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("笔触") + `</label>
                                    <ul class="popover"></ul>
                                </div>
                                <div class="btnColor">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("颜色") + `</label>
                                    <ul class="popover"></ul>
                                </div>
                                <div class="btnToolsSize">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("字号") + `</label>
                                    <ul class="popover"></ul>
                                </div>
                                <div class="btnToolsFont">
                                    <div>
                                        <i></i>
                                    </div>
                                    <label>`+ i18next.t("字体") + `</label>
                                    <ul class="popover"></ul>
                                </div>
                            </div>
                        </div>
                    </div>
                
                    <!-- 右下角按钮 -->
                    <div class="footerRightBtn">
                        <div class="btnPrev">
                            <div>
                                <i></i>
                            </div>
                            <label>`+ i18next.t("上一页") + `</label>
                        </div>
                        <div class="btnNext">
                            <div>
                                <i></i>
                            </div>
                            <label>`+ i18next.t("下一页") + `</label>
                        </div>
                        <!-- 
                            暂时隐藏旋转按钮
                            <div class="btnRotate">
                                <div>
                                    <i></i>
                                </div>
                                <label>`+ i18next.t("旋转") + `</label>
                            </div>  
                        -->
                        <div class="btnBook">
                            <div>
                                <i></i>
                            </div>
                            <label>`+ i18next.t("书签") + `</label>
                            <p class="bookTxt">`+ i18next.t("点击跳转到") + `<br>` + i18next.t("上次查看位置") + `</p>
                        </div>
                
                        <div class="btnShare">
                            <div>
                                <i></i>
                            </div>
                            <label>`+ i18next.t("协同") + `</label>
                        </div>
                        <div class="btnH5 `+ (this.arg.isH5 ? '' : 'disable') + `">
                            <div>
                                <i></i>
                            </div>
                            <label>`+ i18next.t("演示") + `</label>
                        </div>
                        <div class="btnOr `+ (this.arg.isOrFile ? '' : 'disable') + `">
                            <div>
                                <i></i>
                            </div>
                            <label>`+ i18next.t("原文件") + `</label>
                        </div>
                    </div>
                    <!-- 参考线 -->
                    <div class="markLine">
                        <label>移动区域</label>
                    </div>
                
                    <!-- 批注人员 -->
                    <div class="fileDivPeople"></div>
                                
                    <div class="fileDivThumbnail">
                        <!-- 开关按钮 -->
                        <label class="btnThumbnail"></label>
                        <!-- 页码 -->
                        <ul class="fileDivThumbnailList"></ul>
                        <!-- 缩略图 -->
                        <ul class="fileDivThumbnailNav"></ul>
                        <span class="fileDivThumbnailcommentBtn">`+ i18next.t("显示批注页") + `</span>
                    </div>
                
                    <!-- 遮罩 -->
                    <div class="filePageShade"></div>
                    <!-- 隐藏时图标提示 -->
                    <div class="toolShowBtn"></div>

                    <!-- 可旋转的提示 -->
                    <div class="rotatTip">
                        <dl>
                            <dd></dd>
                            <dt>`+ i18next.t("可旋转") + `</dt>
                        </dl>
                    </div>
                </div>
            `);
        }
        this._viewer();
    }

    // pdf视图绑定
    _viewer() {
        var that = this;

        var _el = document.getElementById(that.domId);
        // 创建文件视图对象
        that.pdfView = new PdfViewer(
            {
                // 用户ID
                userId: that.arg.userId,
                // 文件ID
                id: that.arg.fileId,
                // 文件ID_用户ID
                fuid: that.arg.fuid,
                // 文件外部 容器
                outerContainer: _el.querySelector(".fileDivPage"),
                // 文件内容区域容器
                container: _el.querySelector(".fileDivPageDiv"),
                // 批注人员列表
                peopleContainer: _el.querySelector(".fileDivPeople"),
                // 页码控制列表
                thumbnailContainer: _el.querySelector(".fileDivThumbnailList"),
                // 缩略图控制容器
                navContainer: _el.querySelector(".fileDivThumbnailNav"),
                // 单页模式
                singleView: that.arg.isPageMode,
                // 默认文件页显示宽
                defaultWidth: _el.querySelector(".fileDivPage").clientWidth * 0.75,
                // mupdf加载worker路径
                muWorkerUrl: that.arg.muWorkerUrl,
                // 单页模式下启用翻页动画
                isSingleFlip: that.arg.isSingleFlip,
            },
            // 接口数据，页批注数据
            that.arg.pageData,
            {
                /*开启批注 */
                isComment: false,
                // 电磁笔
                hasPen: that.arg.isSeparByPencil,
                isShow: true,
                //批准工具
                tool: that.arg.canvasParas
            }, {
            //开启分享
            isShare: false,
        }
        );

        // 通过url加载文档
        that.pdfView.openDocumentFromUrl(that.arg.fileUrl);

    }

    // 绑定按钮事件
    _bindBtn() {
        var that = this;

        // 按钮声明
        that.btn = {
            backBtn: that._elDom(".topBarBack"),                            // 返回
            closeBtn: that._elDom(".topBarClose"),                          // 关闭 
            thumbnailBtn: that._elDom(".btnThumbnail"),                     // 开关缩略图
            thumbnailPenBtn: that._elDom(".fileDivThumbnailcommentBtn"),    // 已批注页
            newFileBtn: that._elDom(".btnNewFile"),                         // 资料弹框按钮
            pageModelBtn: that._elDom(".btnViewModel"),                     // 单页 || 连页
            commentBtn: that._elDom(".btnTool"),                            // 批注开关

            penBtn: that._elDom(".btnPen"),                                 // 工具-笔
            laserPenBtn: that._elDom(".btnLaserPen"),                       // 工具-激光笔
            selectBtn: that._elDom(".btnSelect"),                           // 工具-选择
            textBtn: that._elDom(".btnItext"),                              // 工具-输入框
            textSizeBtn: that._elDom(".btnToolsSize"),                      // 字号
            textFamilyBtn: that._elDom(".btnToolsFont"),                    // 字体
            penColorBtn: that._elDom(".btnColor"),                          // 颜色
            penSizeBtn: that._elDom(".btnPenSize"),                         // 笔触
            eraserBtn: that._elDom(".btnEraser"),                           // 工具-橡皮
            penClearBtn: that._elDom(".btnToolsDel"),                       // 工具-清屏

            prevBtn: that._elDom(".btnPrev"),                               // 上一页
            nextBtn: that._elDom(".btnNext"),                               // 下一页
            rotateBtn: that._elDom(".btnRotate"),                           // 旋转
            bookBtn: that._elDom(".btnBook"),                               // 书签
            bookTxt: that._elDom(".bookTxt"),                               // 书签
            shareBtn: that._elDom(".btnShare"),                             // 协同 
            h5Btn: that._elDom(".btnH5"),                                   // H5演示
            orBtn: that._elDom(".btnOr"),                                   // 原文件

            toolShowBtn: that._elDom(".toolShowBtn"),                       // 按钮提示图标
        }
        // 容器
        that.dom = {
            fileDiv: $("#" + that.domId),                                   // 外层容器
            fileDivPage: that._elDom(".fileDivPage"),                       // 页面滚动容器
            fileDivPageDiv: that._elDom(".fileDivPageDiv"),                 // 页面内容容器
            footerTools: that._elDom(".footerTools"),                       // 底部按钮容器
            footerRightBtn: that._elDom(".footerRightBtn"),                 // 右下角按钮容器
            thumbnail: that._elDom(".fileDivThumbnail"),                    // 缩略图容器
            fileDivThumbnailList: that._elDom(".fileDivThumbnailList"),     // 页码容器
            fileDivThumbnailNav: that._elDom(".fileDivThumbnailNav"),       // 缩略图容器
            commentBar: that._elDom(".toolsmore"),                          // 批注栏
            fileDivPeople: that._elDom(".fileDivPeople"),                   // 批注用户
            filePageShade: that._elDom(".filePageShade"),                   // 遮罩
            footerPage: that._elDom(".footerPage"),                         // 底部页码
        }

        // 是否隐藏按钮
        if (that.arg.isDisabled) {
            for (var key in that.btn) {
                that.btn[key].remove();
            }
        }

        // 初始化隐藏所有按钮
        that.dom.thumbnail.addClass("hiddenView");
        that.dom.footerTools.addClass("hiddenView");
        that.dom.footerRightBtn.addClass("hiddenView");

        // 关闭按钮 
        that.btn.closeBtn.click(function (e) {
            e.preventDefault();
            if (that.pdfView) {
                // 确认保存批注
                var confirmComment = function () {
                    if (that.pdfView.comment().isDraw() || that.pdfView.comment().isRotate()) {
                        // 是否保存批注
                        that.event.toSaveCommentCheck().then((_isSave) => {
                            if (_isSave) {
                                that.event.isSavedFile(that.arg.fileId, function () {
                                    // 保存
                                    var data = that.pdfView.comment().getCommentSnapshot(false);
                                    that.event.toUpdataCommentData(JSON.stringify(data), that.arg.fileId);
                                    that.close();
                                });
                            }
                            else {
                                // 不保存
                                // if (that.pdfView._action.isShare) {
                                //     that.setShare(STEnum.Comment_CancelSave);
                                // }
                                // that.pdfView.comment().clearAllPage();
                                that.close();

                            }
                        })
                    }
                    else {
                        that.close();
                    }
                }
                // 确认退出协同
                var confirmShare = function () {
                    if (that.pdfView._action.isShare) {
                        // 是否关闭协同
                        that.event.toCloseShareCheck().then(() => {

                            that.btn.backBtn.removeClass('hiddenView');
                            that.btn.newFileBtn.removeClass('hiddenView');
                            that.btn.h5Btn.removeClass('hiddenView');
                            that.btn.orBtn.removeClass('hiddenView');

                            that.pdfView.share().close();
                            that.setShare(STEnum.CloseShare);
                            that.btn.shareBtn.removeClass("active");

                            confirmComment();

                        }).catch(() => {
                            that.close();
                        })
                    }
                    else {
                        confirmComment();
                    }
                }
                confirmShare();
            }
            else {
                console.log("关闭时，发现文件对象不存在！")
            }
        })
        // 返回按钮 
        that.btn.backBtn.click(function (e) {
            $("#" + that.domId).addClass("hide");
            that.trigger("back", that.arg.fuid);
        });

        // 协同按钮 
        that.btn.shareBtn.click(function (e) {
            e.preventDefault();
            // _type：协同模式，主持或讨论
            that.event.toShareCheck().then((_args) => {
                if (_args.status) {
                    that.openShareFun(_args.type);
                }
                else {
                    // 取消不处理
                }
            })
        });

        // 默认失去焦点
        var hideBox = function () {
            that.btn.textSizeBtn.removeClass("active");
            that.btn.textFamilyBtn.removeClass("active");
            that.btn.penSizeBtn.removeClass("active");
            that.btn.penColorBtn.removeClass("active");
            that.dom.thumbnail.removeClass("active");
        }


        /** 是否在非文件区域滑动 */
        var pageMove = false;
        /** 手指接触屏幕 */
        var starty = 0;
        that.dom.fileDiv.unbind("touchstart.hideBtn touchmove.hideBtn touchend.hideBtn")
            .bind("touchstart.hideBtn", function (e) {
                starty = e.touches[0].pageY;
            })
            .bind("touchmove.hideBtn", function (e) {
                if (pageMove) {
                    //滑动其他区域，不处理
                } else {
                    if (!that.pdfView._comment.isComment) {
                        // 向下隐藏
                        if (starty - e.touches[0].pageY > 100) {
                            $(this).addClass("hideBtn");
                            hideBox();
                        }
                        // 向上显示
                        if (starty - e.touches[0].pageY < -100) {
                            $(this).removeClass("hideBtn");
                            hideBox();
                        }
                    }
                }
            })
            .bind("touchend.hideBtn", function (e) {
                starty = 0;
            });

        /** 滑动页码列表 */
        that.dom.fileDiv.find(".fileDivThumbnailList,.fileDivPeople,.fileDivThumbnailNav")
            .bind("touchmove.hideBtn", function (e) {
                pageMove = true;
            })
            .bind("touchend.hideBtn", function (e) {
                pageMove = false;
            });

        /** 点击显示隐藏按钮提示等 */
        var hideClickTime = null;
        var hidePos = { x: 0, y: 0 };
        that.dom.fileDivPage
            .unbind("mousedown.hideBtn,mouseup.hideBtn,touchstart.hideBtn,touchend.hideBtn")
            .bind("mousedown.hideBtn,touchstart.hideBtn", function (event) {
                hideClickTime = new Date().getTime();
                hidePos.x = event.pageX ? event.pageX : event.clientX;
                hidePos.y = event.pageY ? event.pageY : event.clientY;
            })
            .bind("mouseup.hideBtn,touchend.hideBtn", function (event) {

                var _x = event.pageX ? event.pageX : event.clientX;
                var _y = event.pageY ? event.pageY : event.clientY;

                if (new Date().getTime() - hideClickTime < 300 && Math.abs(hidePos.x - _x) <= 5 && Math.abs(hidePos.y - _y) <= 5) {
                    hideBox();
                    var objT = that.dom.fileDiv;
                    if (objT.hasClass("hideBtn")) {
                        objT.removeClass("hideBtn");
                    } else {
                        objT.addClass("hideBtn");
                    }
                }
            });

        // 点击隐藏后按钮提示图标
        that.btn.toolShowBtn.unbind().bind("click", function (event) {
            event.preventDefault();
            hideBox();
            that.dom.fileDiv.removeClass("hideBtn");
        });

        // 批注属性选择 笔触 颜色 字号 字体 popover dom生成
        {
            let penConfig = that.arg.penConfig;
            let canvasParas = that.arg.canvasParas;
            let typeHtml = ''
            for (let i = 0; i < penConfig.textType.length; i++) {
                typeHtml += '<div class="' + (canvasParas.fontFamily == penConfig.textType[i] ? 'active' : '') + '" data-value="' + penConfig.textType[i] + '">' + i18next.t(penConfig.textType[i]) + '</div>'
            }
            let sizeHtml = ''
            for (let c = penConfig.textSize.length - 1; c >= 0; c--) {
                sizeHtml += '<div class="' + (canvasParas.fontSize == penConfig.textSize[c] ? 'active' : '') + '" data-value="' + penConfig.textSize[c] + '">' + penConfig.textSize[c] + '</div>'
            }
            // let penSizeHtml = ''
            // for (let s = 0; s < penConfig.pensizes.length; s++) {
            //     penSizeHtml += '<div class="' + (canvasParas.stroke == penConfig.pensizes[s] ? 'active' : '') + '" data-value="' + penConfig.pensizes[s] + '"><span class="size" style="width:' + penConfig.pensizes[s] / that.pdfView.scale + 'px;height:' + penConfig.pensizes[s] / that.pdfView.scale + 'px"></span></div>'
            // }
            let colorHtml = ''
            for (let r = 0; r < penConfig.colors.length; r++) {
                colorHtml += '<div class="' + (canvasParas.color == penConfig.colors[r].color ? 'active' : '') + '" data-value="' + penConfig.colors[r].color + '"><span class="color" style="background:' + penConfig.colors[r].color + '"></span></div>'
            }
            // 设置字号
            that.btn.textSizeBtn.find('.popover').html(sizeHtml).find("div").click(function () {
                event.preventDefault();
                var _dataValue = $(this).attr("data-value");
                that.pdfView.comment().setFontSize(_dataValue);
                that.btn.textSizeBtn.find('.popover>div').removeClass("active");
                var _this = this;
                requestAnimationFrame(() => {
                    $(_this).addClass("active");
                    hideBox();
                })
            });
            // 设置字体
            that.btn.textFamilyBtn.find('.popover').html(typeHtml).find("div").click(function () {
                event.preventDefault();
                var _dataValue = $(this).attr("data-value");
                that.pdfView.comment().setFontFamily(_dataValue);
                that.btn.textFamilyBtn.find('.popover>div').removeClass("active");
                var _this = this;
                requestAnimationFrame(() => {
                    $(_this).addClass("active");
                    hideBox();
                })
            });
            // 设置笔触
            // that.btn.penSizeBtn.find('.popover').html(penSizeHtml).find("div").click(function () {
            //     event.preventDefault();
            //     var _dataValue = parseInt($(this).attr("data-value"));
            //     that.pdfView.comment().setStrokeWidth(_dataValue);
            //     that.btn.penSizeBtn.find('.popover>div').removeClass("active");
            //     var _this = this;
            //     requestAnimationFrame(() => {
            //         $(_this).addClass("active");
            //         hideBox();
            //     })
            // });
            // 设置颜色
            that.btn.penColorBtn.find('.popover').html(colorHtml).find("div").click(function () {
                event.preventDefault();
                var _dataValue = $(this).attr("data-value");
                that.pdfView.comment().setColor(_dataValue);
                that.btn.penColorBtn.find('.popover>div').removeClass("active");
                var _this = this;
                requestAnimationFrame(() => {
                    $(_this).addClass("active");
                    hideBox();
                })
            });

            // 根据画布大小，生成对应笔触大小
            that.pdfView.on("onPageZoomChange", function () {
                let penConfig = that.arg.penConfig;
                let canvasParas = that.arg.canvasParas;
                let penSizeHtml = ''
                for (let s = 0; s < penConfig.pensizes.length; s++) {
                    let _size = parseInt(penConfig.pensizes[s] * that.pdfView.scale * 10) / 10;
                    penSizeHtml += '<div class="' + (canvasParas.stroke == penConfig.pensizes[s] ? 'active' : '') + '" data-value="' + penConfig.pensizes[s] + '"><span class="size" style="width:' + _size + 'px;height:' + _size + 'px"></span></div>'
                }
                // 设置笔触
                that.btn.penSizeBtn.find('.popover').html(penSizeHtml).find("div").click(function () {
                    event.preventDefault();
                    var _dataValue = parseInt($(this).attr("data-value"));
                    that.pdfView.comment().setStrokeWidth(_dataValue);
                    that.btn.penSizeBtn.find('.popover>div').removeClass("active");
                    var _this = this;
                    requestAnimationFrame(() => {
                        $(_this).addClass("active");
                        hideBox();
                    })
                });
            })
        }

        that.dom.commentBar.hide();
        // 批注按钮 
        that.btn.commentBtn.click(function (e) {
            e.preventDefault();
            if (!that.pdfView._comment.isComment) {
                that.pdfView.comment().open();
                if (that.pdfView._action.isShare) {
                    that.setShare(STEnum.OpenComment);
                }
                that.btn.commentBtn.addClass("active");
                that.dom.commentBar.show();
            }
            else {

                // var exitFun = function () {
                that.pdfView.comment().close();
                if (that.pdfView._action.isShare) {
                    that.setShare(STEnum.CloseComment);
                }
                that.btn.commentBtn.removeClass("active");
                that.dom.commentBar.hide();
                // }

                // if (that.pdfView.comment().isDraw()) {
                //     // 是否保存批注
                //     that.event.toSaveCommentCheck().then((_isSave) => {
                //         if (_isSave) {
                //             // 保存
                //             var data = that.pdfView.comment().getCommentSnapshot(false);
                //             that.event.toUpdataCommentData(JSON.stringify(data), that.arg.fileId);
                //             exitFun();
                //         }
                //         else {
                //             // 不保存
                //             if (that.pdfView._action.isShare) {
                //                 that.setShare(STEnum.Comment_CancelSave);
                //             }
                //             that.pdfView.comment().clearAllPage();
                //             exitFun();
                //         }
                //     })
                // }
                // else {
                //     exitFun();
                // }
            }
            hideBox();
        });

        // 创建一个 MutationObserver 实例
        var observer = new MutationObserver(function (mutations) {
            mutations.forEach(function (mutation) {
                if (mutation.type === 'childList') {
                    mutation.addedNodes.forEach(function (addedNode) {
                        // 如果添加的是一个元素节点（而不是文本节点、注释节点等）
                        if (addedNode.nodeType === 1) {
                            if ($(addedNode).is('[keyBoardType="true"]')) {
                                // 创建一个伪事件对象（如果需要的话，可以根据实际情况调整）
                                var pseudoEvent = {
                                    target: addedNode, // 将目标节点设置为事件的目标
                                };

                                // 调用 openSoftBoard 函数
                                openSoftBoard(pseudoEvent, 'Chinese', 'change', 'exist');
                            }
                        }
                    });
                }
            });
        });


        // 显示批注选择属性
        var showConstBtnFun = function (_type) {
            switch (_type) {
                case toolsEnum.Pen:
                case toolsEnum.LaserPen:
                    that.btn.textSizeBtn.hide();
                    that.btn.textFamilyBtn.hide();
                    that.btn.penColorBtn.show();
                    that.btn.penSizeBtn.show();
                    break;
                case toolsEnum.Text:
                    that.btn.textSizeBtn.show();
                    that.btn.textFamilyBtn.show();
                    that.btn.penColorBtn.show();
                    that.btn.penSizeBtn.hide();
                    break;
                default:
                    that.btn.textSizeBtn.hide();
                    that.btn.textFamilyBtn.hide();
                    that.btn.penColorBtn.hide();
                    that.btn.penSizeBtn.hide();
                    break;
            }
        }
        // 工具 笔
        showConstBtnFun(toolsEnum.Pen);
        that.btn.penBtn.addClass("active").click(function (e) {
            e.preventDefault();
            that.pdfView.comment().setTool(toolsEnum.Pen)
            that.dom.fileDiv.find(".commentToolBtn").removeClass("active");
            $(this).addClass("active");
            hideBox();
            showConstBtnFun(toolsEnum.Pen);
        });
        // 工具 激光笔
        that.btn.laserPenBtn.click(function (e) {
            e.preventDefault();
            that.pdfView.comment().setTool(toolsEnum.LaserPen)
            that.dom.fileDiv.find(".commentToolBtn").removeClass("active");
            $(this).addClass("active");
            hideBox();
            showConstBtnFun(toolsEnum.LaserPen);
        });
        // 工具 选择
        that.btn.selectBtn.click(function (e) {
            e.preventDefault();
            that.pdfView.comment().setTool(toolsEnum.Select)
            that.dom.fileDiv.find(".commentToolBtn").removeClass("active");
            $(this).addClass("active");
            hideBox();
            showConstBtnFun(toolsEnum.Select);
        });
        // 工具 输入框
        that.btn.textBtn.click(function (e) {
            e.preventDefault();
            that.pdfView.comment().setTool(toolsEnum.Text)
            that.dom.fileDiv.find(".commentToolBtn").removeClass("active");
            $(this).addClass("active");
            hideBox();
            showConstBtnFun(toolsEnum.Text);
            // jQuery('body').on('DOMNodeInserted', '[keyBoardType="true"]', function (event) {
            //     openSoftBoard(event, 'Chinese', 'change', 'exist');
            // });
            var config = {
                childList: true, // 监听子节点的添加和移除
                // 可以根据需要添加其他属性，如 subtree, characterData, attributes 等
            };
            observer.observe(document.body, config);
        });
        // 设置字号
        that.btn.textSizeBtn.click(function (e) {
            e.preventDefault();
            hideBox();
            $(this).addClass("active");
        });
        // 设置字体
        that.btn.textFamilyBtn.click(function (e) {
            e.preventDefault();
            hideBox();
            $(this).addClass("active");
        });
        // 设置颜色
        that.btn.penColorBtn.click(function (e) {
            e.preventDefault();
            hideBox();
            $(this).addClass("active");
        });
        // 设置笔触
        that.btn.penSizeBtn.click(function (e) {
            e.preventDefault();
            hideBox();
            $(this).addClass("active");
        });

        // 工具橡皮
        that.btn.eraserBtn.click(function (e) {
            e.preventDefault();
            that.pdfView.comment().setTool(toolsEnum.Eraser);
            that.dom.fileDiv.find(".commentToolBtn").removeClass("active");
            $(this).addClass("active");
            hideBox();
            showConstBtnFun(toolsEnum.Eraser);
        });

        // 工具清屏
        that.btn.penClearBtn.click(function (e) {
            e.preventDefault();

            // 是否批注过，未批注，不清屏
            // var isDraw = that.pdfView.comment().isDraw();
            // if (isDraw)
            that.pdfView?.comment().clearCanvas();

            if (that.pdfView._action.isShare) {
                that.setShare(STEnum.Comment_Clear);
            }
            hideBox();

            that.trigger("newTip", "清除当前页批注");
        });

        // 上一页
        that.btn.prevBtn.click(function (e) {
            e.preventDefault();
            hideBox();
            that.pdfView.prevPage();
        });
        // 下一页
        that.btn.nextBtn.click(function (e) {
            e.preventDefault();
            hideBox();
            that.pdfView.nextPage();
        });

        // 书签
        that.btn.bookBtn.click(function (e) {
            e.preventDefault();
            hideBox();

            // 刚打开几秒内，点击书签时直接前住
            if (that.btn.bookTxt.hasClass("show")) {
                that.event.getBook().then(_hasBook => {
                    if (_hasBook) {
                        that.pdfView.gotoPageAndScrollTo(_hasBook, true);
                        that.btn.bookTxt.removeClass("show");
                    }
                })
            }
            else {
                /**
                 * 定位属性
                 * 是否为单页查看
                 */
                var _p_pst = that.pdfView._getCurrentPst(true);
                var _page_pst = {
                    pageNum: _p_pst.pageNum,
                    pageTop: _p_pst.pageTop,
                    scale: that.pdfView.currentPage.page?.scale || 1,
                    pageRatios: _p_pst.pageRatios,
                }
                that.event.setBook(_page_pst, that.arg.isPageMode).then(function (_hasBook) {
                    if (_hasBook) {
                        that.btn.bookBtn.addClass("active");
                    }
                    else {
                        that.btn.bookBtn.removeClass("active");
                    }
                })
            }
        });

        // 导航开关
        that.btn.thumbnailBtn.click(function (e) {
            e.preventDefault();
            if (that.pdfView) {
                if (that.dom.thumbnail.hasClass("active")) {
                    that.dom.thumbnail.removeClass("active");
                } else {
                    that.dom.thumbnail.addClass("active");
                    that.pdfView.navPage().open();
                }
            }
        });

        // 是否只显示批注页 开关
        that.btn.thumbnailPenBtn.click(function (e) {
            e.preventDefault();
            if ($(this).hasClass("active")) {
                $(this).removeClass("active").html(i18next.t("显示批注页"));
                that.pdfView._thumbnailView(false);
            }
            else {
                $(this).addClass("active").html(i18next.t("显示所有页"));
                that.pdfView._thumbnailView(true);
            }
        })

        // 旋转,防止频繁点击
        that.btn.rotateBtn.unbind().bind("click", $.throttle(1000, function (e) {
            e.preventDefault();
            hideBox();
            that.pdfView.rotateView();

            if (that.pdfView._action.isShare) {
                that.setShare(STEnum.Rotate_Page);
            }
        }))

        // 点击资料按钮
        that.btn.newFileBtn.click(function (e) {
            e.preventDefault();
            hideBox();
            that.trigger("openFold");
        });

        var pageMove = function (e) {
            e.preventDefault();
            hideBox();
            that.trigger("newTip", "文件查看模式切换中...");
            if (that.arg.isPageMode) {
                that.arg.isPageMode = false;
                that.pdfView.changeView(that.arg.isPageMode);
                that.btn.pageModelBtn.addClass("single").find("label").text(i18next.t("单页"));
            } else {
                that.arg.isPageMode = true;
                that.pdfView.changeView(that.arg.isPageMode);
                that.btn.pageModelBtn.removeClass("single").find("label").text(i18next.t("连页"));
            }
            if (that.pdfView._action.isShare) {
                that.setShare(STEnum.ViewMode, that.arg.isPageMode);
            }
        }
        // 切换文件查看模式 单页\连页 防止重复点击（单页切换至连页时，会未销毁完成问题）
        if (that.arg.isSingleFlip) {
            that.btn.pageModelBtn.unbind().bind("click", $.throttle(3000, pageMove));
        }
        else {
            that.btn.pageModelBtn.unbind().bind("click", $.throttle(250, pageMove));
        }

        // 打开演示H5
        that.btn.h5Btn.click(function (e) {
            e.preventDefault();
            hideBox();
            that.trigger("setH5File", { id: that.arg.fileId, pageNum: that.pdfView.currentPage.index });
        });
        // 打开原文件查看
        that.btn.orBtn.click(function (e) {
            e.preventDefault();
            hideBox();
            that.trigger("setOrFile", that.arg.fileId);
        });

        // 遮罩
        that.dom.filePageShade.unbind().bind("click touchstart", function (event) {
            event.preventDefault();
            event.stopPropagation();
            that.trigger("newTip", "主持模式，无法操作！");
        }).bind("mousemove touchmove", function (event) {
            event.preventDefault();
            event.stopPropagation();
        })
    }

    // 监听事件
    _onEvent() {
        var that = this;

        //文件完成呈现触发
        that.pdfView.on("onRendering", () => {
            // 监听窗口大小变化
            that.domResizeObserver.observer = that.resizeWindow(that);

            that.trigger("onload");
            // 加载完成，显示按钮区域
            that.dom.thumbnail.removeClass("hiddenView");
            that.dom.footerTools.removeClass("hiddenView");
            that.dom.footerRightBtn.removeClass("hiddenView");

            //单页模式
            if (that.arg.isPageMode) {
                that.btn.pageModelBtn.removeClass("single").find("label").text(i18next.t("连页"));
            }
            else {
                that.btn.pageModelBtn.addClass("single").find("label").text(i18next.t("单页"));
            }

            // 还原书签状态
            that.event.getBook().then(_hasBook => {
                if (_hasBook) {
                    that.btn.bookBtn.addClass("active");

                    // 显示提示
                    that.btn.bookTxt.addClass("show");
                    setTimeout(function () {
                        that.btn.bookTxt.removeClass("show");
                    }, 5000);
                }
                else {
                    that.btn.bookBtn.removeClass("active");
                }
            })

        });
        // 消息提示
        that.pdfView.on("newTip", (txt) => {
            that.trigger("newTip", txt);
        });

        // 电磁笔操作
        that.pdfView.on("openMarktoolFun", () => {
            that.btn.commentBtn.addClass("active");
            that.dom.commentBar.show();

            // 非发起端可发起批注开启
            if (!that.btn.commentBtn.hasClass("hiddenView") && that.pdfView._action.isShare) {
                that.setShare(STEnum.OpenComment);
            }
        });
        // 显示模式切换
        that.pdfView.on("triggerChangeView", (_isSingle) => {
            that.event.triggerChangeView(_isSingle)
        });

        // 页面滚动
        that.pdfView.on("onPagePstChange", (_page_pst) => {
            // let _page_pst = {
            //     //当前页序号
            //     pageNum: this.currentPage.index,
            //     //位置所在页的TOP值
            //     pageTop: _page_curr_pst,
            //     //位置比例
            //     pageRatios: _page_ratio
            // };
            that.setShare(STEnum.SCROLL_PAGE, _page_pst)
        });

        // 批注
        that.pdfView.on("onDrawData", (_draw_data) => {
            that.setShare(_draw_data.type, { commentData: _draw_data.data, pageNum: _draw_data.page, pageRatios: _draw_data.pageRatios });
        });

        // 跳页
        that.pdfView.on("onPageNumChange", (num) => {
            that.setShare(STEnum.Goto_PageNum, { pageNum: num });
        })

        // 被协同 收到开关批注
        that.pdfView.on("onPageCommentChange", (_status) => {
            if (_status == STEnum.OpenComment) {
                that.btn.commentBtn.addClass("active");
                that.dom.commentBar.show();
            }
            else {
                that.btn.commentBtn.removeClass("active");
                that.dom.commentBar.hide();
            }
        })
    }

    // 监听窗口大小变化
    resizeWindow(_this) {
        var that = _this;

        const element = document.getElementById(that.domId);

        function debounce(func, wait) {
            let timeout;
            return function () {
                const context = this, args = arguments;
                clearTimeout(timeout);
                timeout = setTimeout(() => {
                    func.apply(context, args);
                }, wait);
            };
        }

        const observer = new ResizeObserver(debounce(entries => {
            for (let entry of entries) {
                const { width, height } = entry.contentRect;
                if ((that.domResizeObserver.width != 0 && that.domResizeObserver.height != 0)) {
                    if (that.domResizeObserver.width != width || that.domResizeObserver.height != height) {
                        console.log(`Element size changed: ${width}px x ${height}px`);

                        that.domResizeObserver.width = width;
                        that.domResizeObserver.height = height;

                        var pageWidth = document.getElementById(that.domId).querySelector(".fileDivPage").clientWidth * 0.75;
                        that.pdfView?.resize(pageWidth);
                    }
                }
                else {
                    that.domResizeObserver.width = width;
                    that.domResizeObserver.height = height;
                }
            }
        }), 100);

        // 开始观察元素
        observer.observe(element);

        return observer;
    }

    // 被协同时，是否显示翻页类按钮或事件
    isShowSingleBtn(_isShow) {
        this.isSingleBeShare = _isShow;
        if (_isShow) {
            this.btn.toolShowBtn.removeClass('hiddenView2');
            this.dom.thumbnail.removeClass('hiddenView2');
        }
        else {
            this.btn.toolShowBtn.addClass('hiddenView2');
            this.dom.thumbnail.addClass('hiddenView2');
        }
        this.pdfView?.isShowSingleBtn(_isShow);
    }

    // 关闭文件 
    close() {
        var that = this;
        if (that.pdfView) {
            // 关闭文件前触发
            that.pdfView.closeDocumentBefore();

            // 移除旋转事件
            that.domResizeObserver.observer?.disconnect();
            
            // 移除按钮绑定
            for (var key in that.btn) {
                that.btn[key].unbind();
            }

            // 记录上一次关闭的位置 
            var _p_pst = that.pdfView?._getCurrentPst(true);
            var _page_pst = {
                pageNum: _p_pst?.pageNum,
                pageTop: _p_pst?.pageTop,
                scale: that.pdfView.currentPage.page?.scale || 1,
                pageRatios: _p_pst?.pageRatios
            }

            that.trigger("close", {
                data: _page_pst,
                fuid: that.arg.fuid,
                isPageMode: that.arg.isPageMode
            });

            $("#" + that.domId).remove();

            that.pdfView.closeDocument();
            that.pdfView = null;

            // 销毁监听事件
            for (let key in that.#_events) {
                that.off(key);
            }
        }
    }

    /**
     * 发送要协同的信息
     * @param {*} _type 协同操作类型
     * @param {*} _data 发送数据 {pageTop:定位,commentData:批注数据,pageNum:跳页,pageRatios:滚动比例}
     * @param {*} _limit 限制条件 {userId:用户id,nodeId:终端id}，单独发送时
     * @param {*} _ask 是否为主动询问，单独发送时
     */
    setShare(_type, _data, _limit, _ask) {
        var that = this;
        if (!that.pdfView) return;

        var shareData = {
            sender: {
                // 用户id
                user: that.arg.userId,
                // 用户别名
                name: that.arg.nickName,
                // 用户当前批注色
                color: that.arg.canvasParas.color,
            },
            page: {
                // 文件id_要求打开的用户id
                fuid: that.arg.fuid || "",
                // 文件id
                datum: that.arg.shareDatumID ? that.arg.shareDatumID : that.pdfView.id || "",
                // 页码
                pageNum: (_data?.pageNum !== '' && _data?.pageNum !== undefined) ? (_data?.pageNum) : (that.pdfView.currentPage.page.pageNumber || 0),
                // 当前页的定位
                pageTop: _data?.pageTop || null,
                // 当前滚动定位比例，协同时，跨两屏滚动给非跨两屏滚动的终端定位用
                pageRatios: _data?.pageRatios || null,
                // 比例
                scale: that.pdfView.currentPage.page?.scale || 1,
                // 是否为单页模式
                singleMode: that.arg.isPageMode || false,
                // 显示页面的旋转角度
                rotate: that.pdfView.currentPage.page?.rotate || 0,
            },
            data: {
                // 协同操作类型
                type: _type,
                // 批注相关信息
                command: {
                    // 是否为主持模式
                    synType: _data?.synType || false,
                    // 是否开启了批注
                    isComment: that.pdfView._comment.isComment,
                    // 批注数据
                    commentData: _data?.commentData || {}
                }
            }
        };
        // 发送协同数据
        that.event.shareSendData(shareData, _limit, _ask)
    }

    // 开始发起协同，主动（直接发送）或被动（主持申请）触发
    openShareFun(_type) {
        var that = this;
        // 开启协同时，按钮显示控制
        var openFun = function () {
            that.btn.backBtn.addClass('hiddenView');
            that.btn.newFileBtn.addClass('hiddenView');
            that.btn.h5Btn.addClass('hiddenView');
            that.btn.orBtn.addClass('hiddenView');
        }
        // 关闭协同时，按钮显示控制
        var closeFun = function () {
            that.btn.backBtn.removeClass('hiddenView');
            that.btn.newFileBtn.removeClass('hiddenView');
            that.btn.h5Btn.removeClass('hiddenView');
            that.btn.orBtn.removeClass('hiddenView');
        }
        switch (_type) {
            /** 取消关闭协同 */
            case "exit": {
                closeFun();
                that.pdfView.share().close();
                that.setShare(STEnum.CloseShare);
                that.btn.shareBtn.removeClass("active");
            }
                break;
            // 主持模式
            case "host": {
                that.trigger("host");
                openFun(true);
                // 开启协同
                that.pdfView.share().open();
                // 当前定位
                var nowPageTop = that.pdfView._getCurrentPst();
                that.setShare(STEnum.OpenShare, { synType: true, pageTop: nowPageTop.pageTop, pageRatios: nowPageTop.pageRatios });

                that.btn.shareBtn.addClass("active");
            }
                break;
            // 讨论模式
            case "discuss": {
                openFun(false);
                // 开启协同
                that.pdfView.share().open();
                // 当前定位
                var nowPageTop = that.pdfView._getCurrentPst();
                that.setShare(STEnum.OpenShare, { synType: false, pageTop: nowPageTop.pageTop, pageRatios: nowPageTop.pageRatios });

                that.btn.shareBtn.addClass("active");
            }
                break;
        }
    }

    /**
     * 发送单独的协同命令
     * @param {*} _synType 当前协同械，是否为主持
     * @param {*} _limit 限制发送用户或终端
     * @param {*} _ask 是否为主动询问
     */
    singleSendShare(_synType, _limit, _ask) {
        var that = this;
        // 当前定位
        var nowPageTop = that.pdfView._getCurrentPst();
        that.setShare(STEnum.OpenShare, { synType: _synType, pageTop: nowPageTop.pageTop, pageRatios: nowPageTop.pageRatios }, _limit, _ask);
    }

    // 接收到协同消息
    getShare(_beShareData) {
        var that = this;
        // 切换协同模式，主持、讨论
        var shareModel = function (_isHost) {
            // 隐藏翻页模式切换 协同按钮 批注按钮 以及按需释放其他批注功能按钮
            that.btn.backBtn.addClass('hiddenView');
            that.btn.newFileBtn.addClass('hiddenView');
            that.btn.commentBtn.addClass('hiddenView');
            that.btn.bookBtn.addClass('hiddenView');
            that.btn.shareBtn.addClass('hiddenView');
            that.btn.h5Btn.addClass('hiddenView');
            that.btn.orBtn.addClass('hiddenView');
            that.btn.pageModelBtn.addClass('hiddenView');
            that.btn.prevBtn.addClass('hiddenView');
            that.btn.nextBtn.addClass('hiddenView');
            that.btn.rotateBtn.addClass('hiddenView');

            if (_isHost) {
                that.btn.toolShowBtn.addClass('hiddenView');
                that.dom.commentBar.addClass('hiddenView');
                that.dom.fileDivPeople.addClass('hiddenView');
                that.dom.thumbnail.addClass('hiddenView');
                that.dom.filePageShade.show();
            }
            else {
                that.btn.toolShowBtn.removeClass('hiddenView');
                that.dom.commentBar.removeClass('hiddenView');
                that.dom.fileDivPeople.removeClass('hiddenView');
                that.dom.thumbnail.removeClass('hiddenView');
                that.dom.filePageShade.hide();
            }
        }
        // 切换批注开关
        var commentStatusChangeEvent = function (_isHost, _isOpen) {
            if (_isOpen && !_isHost) {
                that.dom.commentBar.show();
            }
            else {
                that.dom.commentBar.hide();
            }
        }

        this.pdfView?.beShare(_beShareData);

        switch (_beShareData.data.type) {

            // 被开启协同
            case STEnum.OpenShare:
                if (_beShareData.data.command.isComment) {
                    commentStatusChangeEvent(_beShareData.data.command.synType, _beShareData.data.command.isComment);
                }
                shareModel(_beShareData.data.command.synType);
                break;
            // 切换协同模式，是否为主持
            case STEnum.control_MODEL:
                shareModel(_beShareData.data.command.synType);
                break;

            // 开启批注
            case STEnum.OpenComment:
            // 关闭批注
            case STEnum.CloseComment:
                commentStatusChangeEvent(_beShareData.data.command.synType, _beShareData.data.command.isComment);
                break;
        }

    }

    // 电磁笔状态变更
    changeHasPen(_has) {
        var that = this;
        that.pdfView.comment().changePenStatus(_has);
        console.log("电磁笔" + _has);
        // if (!_has) {
        //     // 笔断开时，自动批注
        //     that.pdfView.comment().close();
        //     that.btn.commentBtn.removeClass("active");
        //     that.dom.commentBar.hide();

        //     // 非发起端可发起批注关闭
        //     if (!that.btn.commentBtn.hasClass("hiddenView") && that.pdfView._action.isShare) {
        //         that.setShare(STEnum.CloseComment);
        //     }
        // }
    }

    //注册事件
    #_events = [];
    /**
     * 注册事件
     * @param {事件名称} eventName 
     * @param {触发回调方法} handler 
     */
    on(eventName, handler) {
        var that = this;
        if (!this.#_events[eventName]) {
            this.#_events[eventName] = [];
        }
        this.#_events[eventName].push(handler);


        //执行返回方法可清除注册的事件
        return ((___eventName, ___handler) => {
            return () => {
                that.off(___eventName, ___handler);
            };
        })(eventName, handler);
    }

    /**
     * 触发事件
     * @param {事件名称} eventName 
     * @param  {参数} args 
     */
    trigger(eventName, ...args) {
        if (this.#_events[eventName]) {
            this.#_events[eventName].forEach(handler => {
                handler.call(this, ...args);
            });
        }
    }

    /**
     * 关闭事件
     * @param {事件名称} eventName 
     * @param {事件的回调方法} handler 
     */
    off(eventName, handler) {
        if (this.#_events[eventName]) {
            this.#_events[eventName] = this.#_events[eventName].filter(h => h !== handler);
        }
    }
}

export default FileDom;