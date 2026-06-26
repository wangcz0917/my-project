'use strict';

import "./lib/fabric.js";
// 缩放组件
import FileZoom from "./zoom.js";
import "./turn.js";
// 批注组件
import canvasFabric from "./canvasFabric.js";

class PdfViewer {
    // 文件加载模式
    #loadingMethod = LoadingMethodEnum.NUL;
    // 是否初始化完成
    #loadEnd = false;
    constructor(
        args = {
            // 文件iD
            id: "",
            // 用户ID
            userId: "",
            // 文件ID_用户ID
            fuid: "",
            // 外容器
            outerContainer: null,
            // 内容容器
            container: null,
            // 页码容器
            thumbnailContainer: null,
            // 缩略图容器
            navContainer: null,
            // 批注人员容器
            peopleContainer: null,
            // 是否为单页模式
            singleView: false,
            // 默认文件页显示宽
            defaultWidth: 0,
            // mupdf加载worker路径
            muWorkerUrl: '',
            // 单页模式下是否带动画
            isSingleFlip: false
        },
        pages = [],
        comment = {
            /*开启批注 */
            isComment: false,
            // 是否有电磁笔
            hasPen: false,
            //批准工具
            tool: {
                tool: toolsEnum.Pen,
                color: "#131416",
                stroke: 3,
                fontSize: "20",
                fontFamily: "黑体"
            }
        },
        action = {
            //开启分享
            isShare: false,
        }) {

        var that = this;

        this._config = {
            /**容器 */
            container: {
                // 文件容器
                outer: args.outerContainer,
                // 文件内容页
                page: args.container,
                // 协同人员批注
                people: args.peopleContainer,
                // 页码容器
                thumbnail: args.thumbnailContainer,
                // 缩略图容器
                nav: args.navContainer,
                // 基准线
                line: $(args.outerContainer).parent().find(".markLine")[0]
            },
            // 是否为单页模式
            singleView: args.singleView,
            //导航页缩略图参数
            thumbnail: null,
            // 是否为缩略图模式,true为缩略图控制，false为页码控制
            isThumbnailImgView: true,
            // 单页模式下启用翻页动画
            isSingleFlip: args.isSingleFlip,
        }

        // 文件相关属性
        this.id = args.id || 'fid' + parseInt(Math.random() * 10000000);
        this.userId = args.userId || 'uid' + parseInt(Math.random() * 10000000);
        this.fuid = args.fuid || this.id + "_" + this.userId;
        // 显示与文件原始缩放比，默认为1
        this.scale = args.scale || 1;

        // mupdf加载worker路径
        this.muWorkerUrl = args.muWorkerUrl;

        // 初始化 数据参数
        this.initConst(args.defaultWidth);

        // 缩略图列表是否开启
        this.openThumbnail = false;

        // 页面容器的高度
        this.fH = 0;
        // 文件页可视区域的高度
        this.pH = 0;

        // 当前文档在worker对象中的索引
        this.doc = 0;

        //页列表
        this._pageList = [];
        //呈现的文件页
        this._visiblePages = [];
        //导航页列表
        this._navPageList = [];
        //清理数据
        this._unsubs = [];

        // 协同中批注过的用户
        this.peoplesList = [];
        // 取消查看某人批注
        this.blackAndWhiteList = {
            cancelUserId: []
        };

        // 当前页对象
        this.currentPage = {
            index: -1,
            page: null
        };

        //当前导航页
        this.currentNavPage = {
            index: -1,
            page: null
        };

        //批注参数
        this._comment = Object.assign({
            /*开启批注 */
            isComment: false,
            //批准工具
            tool: {
                tool: toolsEnum.Pen,
                color: "#131416",
                stroke: 3,
                fontSize: "20",
                fontFamily: "黑体"
            }
        }, comment);

        //操作功能
        this._action = Object.assign({
            //开启分享
            isShare: false
        }, action);

        /**
         * 页数据格式
         * 
        {
            // 页码
            num: 0,
            // 批注数据
            drawData: null,
            // 页展示数据
            page: {
                // 原页面数据
                size: {
                    width: 0,
                    height: 0
                },
                src: null,
                scale: 1
            },
            // 缩略图展示数据
            nav: {
                size: {
                    width: 0,
                    height: 0
                },
                src: null,
                scale: 1
            },
            // 旋转角度
            rotate:0
        }
         * 
         */
        // 页数据格式 文件原有批注数据
        this.pages = pages;

        //滚动控制
        this._scroll_sc = new ScrollControler();
        this._nav_scroll_sc = new ScrollControler();

        // 落笔展开批注工具栏功能
        this.openMarktoolFun = function () {
            // 启用双指缩放
            that.#_zoomControler.enabled = true;
            // 非批注
            if (!that._comment.isComment) {
                that.comment().open();
                that.trigger("openMarktoolFun");
            }
            // 单页带动画翻页模式，不支持双指缩放
            if (that._config.singleView && that._config.isSingleFlip) {
                // 禁用双指缩放
                that.#_zoomControler.enabled = false;
            }
        }
        // 初始化方法
        this._initialize()
    }

    //临时变量
    #_temp = {
        //基础线（即离窗体顶部的高度）
        line: {
            line: 0,
            markPos: 0
        },
        //导航页基线
        nav: {
            line: 0,
            markPos: 0
        }
    }
    //是否是第一次触发IntersectionObserver
    #_isFirstActionPageObserver = true;
    _initialize() {
        var that = this;
        if (!this.worker) {
            this._fun_promise = new PromiseCapability();

            this.worker = new Worker(this.muWorkerUrl, { type: "module" });
        }

        var _worker = this.worker;

        _worker._promise_id = 1;
        _worker._promise_map = new Map();

        _worker.wrap = function (name) {
            return function (...args) {
                return new Promise(function (resolve, reject) {
                    let id = _worker._promise_id++;
                    _worker._promise_map.set(id, { resolve, reject });
                    if (args[0] instanceof ArrayBuffer)
                        _worker.postMessage([name, id, args], [args[0]]);
                    else
                        _worker.postMessage([name, id, args]);
                })
            }
        }

        _worker.onmessage = function (event) {
            let [type, id, result] = event.data;
            let error;

            switch (type) {
                case "INIT":
                    for (let method of result) {
                        _worker[method] = _worker.wrap(method);
                    }
                    that._fun_promise.resolve();
                    break

                case "RESULT":
                    _worker._promise_map.get(id).resolve(result);
                    _worker._promise_map.delete(id);
                    break

                case "ERROR":
                    error = new Error(result.message);
                    error.name = result.name;
                    error.stack = result.stack;
                    _worker._promise_map.get(id).reject(error);
                    _worker._promise_map.delete(id);
                    break

                default:
                    error = new Error(`Invalid message: ${type}`);
                    _worker._promise_map.get(id).reject(error);
                    break
            }
        }

        // 是否主动触发滚动，状态记录，用于是否协同回发等
        that.noScroll = false;
        // 是否在单页模式下被协同，触发翻页
        that.beShareSinglePage = false;
        // 是否允许翻页，用于被协同时，单页模式下，控制翻页事件（移除）
        this._allowTurnPage = true;
        var rAF_file = null;
        var isSelfScroll = false;
        that._config.container.outer.addEventListener("touchstart", function (e) {
            isSelfScroll = true;
        });
        that._config.container.outer.addEventListener("mousewheel", function (e) {
            isSelfScroll = true;
        });
        $(that._config.container.page)
            .parent()
            .unbind("scroll")
            .bind("scroll", function (e) {
                // 被动触发滚动
                if ($(this).is(':animated')) {
                    isSelfScroll = false;
                }

                // 被协同，跳页时，不触发滚动
                if (that.noScroll) {
                    that.noScroll = false;
                    return;
                }

                //单页带动画模式，不触发滚动
                if (that._config.singleView && that._config.isSingleFlip) {
                    return;
                }

                //基准线位置处理
                that._treatBaseline();
                //获取当前页
                that._getCurrentPage();

                if (rAF_file || (!isSelfScroll)) {
                    return;
                }
                rAF_file = _ui_utils.requestAnimationFrame(() => {
                    rAF_file = null;

                    if (that._action.isShare) {
                        //只有在分享的时候获取当前位置
                        that._getCurrentPst();
                    }
                });
            });

        that.__doubleFinger = false;
        // 批注状态下的双指事件
        function setGesture(el) {
            var istouch = false;
            var start = [];
            var startScrollTop = 0;
            var startScrollLeft = 0;
            // 第一个指针
            var pointerFisrtId = 0;
            // 第二个指针
            var pointerSecondId = 0;
            let _down = function (e) {
                // 激活双指缩放时，禁止监听双指操作
                if (that.#_zoomControler.enabled) return;

                if (e.isPrimary) {
                    pointerFisrtId = e.pointerId;
                }
                else {
                    pointerSecondId = e.pointerId;
                    start = e;

                    if (pointerFisrtId) {
                        that.__doubleFinger = true;
                        that.clearDoubleDraw(true);
                    }
                }
                //判断是否有两个点在屏幕上
                if (pointerFisrtId && pointerSecondId && that.__doubleFinger) {
                    istouch = true;
                    startScrollTop = el.scrollTop;
                    startScrollLeft = el.scrollLeft;
                };
            };
            let _move = function (e) {
                // e.preventDefault();
                if (pointerFisrtId && pointerSecondId && istouch && e.pointerId == pointerSecondId) {
                    var now = e;
                    var scrollTop = start.pageY - now.pageY;
                    var scrollLeft = start.pageX - now.pageX;
                    // 批注时，同时非单页带动画模式，可双指滑动
                    if (that._comment.isComment && !(that._config.singleView && that._config.isSingleFlip)) {
                        // 双指滑动
                        if (el.scrollTo) {
                            el.scrollTo({
                                top: startScrollTop + scrollTop,
                                left: startScrollLeft + scrollLeft,
                                behavior: 'instant'
                            });
                        } else {
                            el.scrollTop = startScrollTop + scrollTop;
                            el.scrollLeft = startScrollLeft + scrollLeft;
                        }

                    }
                };
            };
            let _up = function (e) {
                if (istouch) {
                    if (pointerFisrtId == e.pointerId) {
                        that.__doubleFinger = false;
                        that.clearDoubleDraw(false);
                        pointerFisrtId = 0;
                        istouch = false;
                    }
                    if (pointerSecondId == e.pointerId) {
                        pointerSecondId = 0;
                    }
                };
            };

            el.removeEventListener("pointerdown", _down);
            el.removeEventListener("pointermove", _move);
            el.removeEventListener("pointerup", _up);

            el.addEventListener("pointerdown", _down, false);
            el.addEventListener("pointermove", _move, false);
            el.addEventListener("pointerup", _up, false);
        };

        setGesture(that._config.container.outer);


        var _pageShowRepeatedCallFilter = new RepeatedCallFilter(30);
        //页面呈现控制器
        this.pageObserver = new IntersectionObserver(
            function (entries) {
                for (let entry of entries) {
                    let page = entry.target.page;
                    if (entry.isIntersecting) {
                        that._visiblePageAdd(page);
                    }
                    else {
                        that._visiblePageDelete(page);
                    }
                }
                _pageShowRepeatedCallFilter.run(() => {
                    //首次触发的时候要获取一下当前页，只有等this._visiblePages中有值后获取当前页才是有效的。
                    if (that.#_isFirstActionPageObserver) {
                        that._getCurrentPage();
                        that.#_isFirstActionPageObserver = false;
                        $(that._config.container.page).addClass("loadEnd");
                        that.#loadEnd = true;
                        // 双指缩放绑定
                        that._zoomFun();
                        //文件完成呈现
                        that.trigger("onRendering");

                        that._thumbnailView();
                    }

                    //复制一份上次显示的页集合
                    that.#_pre_vis_page_nums = that.#_vis_page_nums.slice();
                    that._showVisiblePage();
                    that._hideInvisiblePage();
                });
            },
            {
                // This means we have 3 viewports of vertical "head start" where
                // the page is rendered before it becomes visible.
                root: that._config.container.outer,
                //设置预先加载的范围
                //top、right、bottom 和 left 的值
                rootMargin: "250% 0px 250% 0px",
            }
        );
        // 监听文件页的可见性变化
        this._navObserver = new IntersectionObserver(
            function (entries) {
                for (let entry of entries) {
                    let page = entry.target.page;
                    if (entry.isIntersecting) {
                        page._show();
                    }
                    else {
                        page._hide();
                    }
                }
            },
            {
                root: $(that._config.container.nav).parent()[0],
                rootMargin: "100% 0px 100% 0px",
            }
        );

        // 当前页发生变化
        that.on("onCurrentPageChange", (_c_page) => {
            that.#_changeCurrentIndex = _c_page.index;

            that._thumbnailViewActive(_c_page.index);
        });
        // 滚动触发位置变化事件
        that.on("onPagePstChange", (_p_pst) => {
            console.log("pageNum:" + _p_pst.pageNum + "---pagePst:" + _p_pst.pageTop);
        });

    }

    // 初始化相关值
    initConst(_defaultSize) {
        var that = this;
        // 默认显示页宽
        that.defaultWidth = _defaultSize || that._config.container.outer.clientWidth * 0.75;
        that.defaultMinWidth = 500;
        // 页面最大显示宽
        that.maxWidth = Math.max(that._config.container.outer.clientWidth * 1.2, _defaultSize);
        // 页面最小显示宽
        that.minWidth = Math.min(that.defaultMinWidth, _defaultSize);
    }

    // 监听窗口大小变化 平板旋转或窗口化等情况下触发
    async resize(_wSize) {
        var that = this;

        var _p_pst = that._getCurrentPst();
        _p_pst.scale = that.currentPage.page?.scale || 1;

        // 重置容器大小值
        that.initConst(_wSize);

        // 更新内容高
        that._updateFileArgs();

        // 更新内容
        if (that._config.singleView) {

            if (that._config.isSingleFlip) {

                // 销毁翻页
                $(this._config.container.page).turn("destroy").html("").css({ width: "auto", height: "auto", overflow: "visible" }).removeClass("shadow");
                await this.initDom(this._pageList.length);

                // 重新绑定动画
                that.singleModelView(this.currentPage.index + 1);
                $(that._config.container.page).find("div.turn-page").show();

                that._zoomFun();
                that.#_zoomControler.enabled = false;
            }
            else {
                var zoomBindTemp = that.#_zoomControler.enabled || false;
                that.noScroll = true;
                // 定位到对应页
                that.gotoPageNum(this.currentPage.index);

                that.#_zoomControler.enabled = zoomBindTemp;
            }
        }
        else {

            await this.initDom(this._pageList.length);

            // 重置比例
            that.resetScale();

            // 定位到对应页
            that.noScroll = true;
            that.scrollTo(_p_pst);

            // 绑定缩放
            that._zoomFun();

            //  手笔分离,旋转时的状态还原
            if (that._comment.isComment) {
                if (that._comment.hasPen) {
                    that.#_zoomControler.enabled = true;
                } else {
                    that.#_zoomControler.enabled = false;
                }
            }
            else {
                that.#_zoomControler.enabled = true;
            }
        }
    }

    // 双指缩放
    #_zoomControler = null;
    // 缩放缓存
    #_zoomTempCache = {
        t: 0,
        l: 0
    };
    // 缩放绑定
    _zoomFun = function () {
        var that = this;
        //注销当前
        try {
            if (this.#_zoomControler) {
                this.#_zoomControler.destroy();
                this.#_zoomControler = null;
            }
        } catch (e) { }

        this.#_zoomControler = new FileZoom(that._config.container.outer, {
            maxWidth: that.maxWidth,
            minWidth: that.minWidth
        });

        //缩放开始
        this.#_zoomControler.on("zoomStart", function () {
            that.#_zoomTempCache.t = parseInt(this.wrapper.scrollTop);
            that.#_zoomTempCache.l = parseInt(this.wrapper.scrollLeft);

            // scrollFun(this, "zoomStart");
        })
        //缩放结束
        this.#_zoomControler.on("zoomEnd", function (e) {

            var _changed = false;
            if (Math.abs(that.scale - that.scale * e.scale) >= 0.015) {

                if (that.#_zoomControler.scaleXMin) {
                    that.#_zoomTempCache.l = 0;
                }
                if (that.#_zoomControler.scaleYMin) {
                    that.#_zoomTempCache.t = 0;
                }

                that.#_zoomControler.scroller.removeAttribute("style");

                try {
                    that.#_zoomControler.destroy();
                    that.#_zoomControler = null;
                } catch (e) { }
                that.changeScale(that.scale * e.scale);

                _changed = true;

            }
            else {
                console.log("不处理缩放（缩放过小）", this.wrapper.clientWidth * Math.abs(that.scale - that.scale * e.scale))

                // 更新高度变化 
                that._lineViewHeight();
                //基准线位置处理
                that._treatBaseline();
                that._getCurrentPage();
            }

            // 触发重新绑定时，还原定位
            if (_changed) {
                that.#_zoomControler.wrapper.scrollTop = that.#_zoomTempCache.t - e.y;
                that.#_zoomControler.wrapper.scrollLeft = that.#_zoomTempCache.l - e.x;

                // 单页查看时，是否使用了双指缩放
                if (that._config.singleView) {
                    that.singleViewTouchZoom = true;
                }
            }

            // scrollFun(this, "zoomEnd");
        })

        // 禁用右键
        that._config.container.outer.oncontextmenu = function () {
            return false;
        }

        // 手势翻页
        this.#_zoomControler.on("turn", function (e) {
            if (that._config.singleView && that.#_zoomControler.enabled && that._allowTurnPage) {
                if (e.type == "left") {
                    that.prevPage();
                }
                else {
                    that.nextPage();
                }
            }
        })

        //页大小发生变化
        that.trigger("onPageZoomChange");
    };

    // 被协同时，是否允许翻页相关的操作
    isShowSingleBtn(_isShow) {
        this._allowTurnPage = _isShow;
    }

    //文件的总高度
    #_fileHeight = 0;
    /**
     * 更新文件参数信息
     */
    _updateFileArgs() {
        var that = this;
        this.#_fileHeight = that._config.container.page.scrollHeight;
    }


    /**
     * 页码/缩略图
     * @param {boolean} _isOnlyCommentPage 是否只显示批注页
     */
    _thumbnailView(_isOnlyCommentPage) {
        var that = this;
        this.openThumbnail = _isOnlyCommentPage;
        if (that._config.isThumbnailImgView) {
            // 缩略图方式
            // 取第一页的缩略图宽
            let _width = that.getSize("nav", 0).width;
            $(that._config.container.nav).show().css({ width: _width + 'px' });
            $(that._config.container.thumbnail).hide();

            if (this._pageList.length) {
                let showPageNum = 0;
                for (var i = 0; i < this._pageList.length; i++) {
                    let commendShapesObj = this._pageList[i]._comment.commetShapes?.objects;
                    try {
                        commendShapesObj = JSON.parse(this._pageList[i]._comment.commetShapes).objects;
                    } catch (e) { }
                    if (!_isOnlyCommentPage || (_isOnlyCommentPage && (this._pageList[i]._comment.isDraw || commendShapesObj))) {
                        showPageNum++;
                        $(this._config.container.nav).children("div.navPage" + (i + 1)).show();
                    }
                    else {
                        $(this._config.container.nav).children("div.navPage" + (i + 1)).hide();
                    }
                }
                if (showPageNum == 0) {
                    $(this._config.container.nav).addClass('null').append("<p class='nullStyle2'><label>" + i18next.t("暂无数据") + "</label></p>");
                }
                else {
                    $(this._config.container.nav).removeClass('null');
                    $(this._config.container.nav).find(".nullStyle2").remove();
                }
            }
        }
        else {
            // 页码方式
            $(that._config.container.nav).hide();
            $(that._config.container.thumbnail).show();

            if (this._pageList.length) {
                var thumbnailHtml = '';
                var _index = this.currentPage.index || 0;
                for (var i = 0; i < this._pageList.length; i++) {
                    let commendShapesObj = this._pageList[i]._comment.commetShapes?.objects;
                    try {
                        commendShapesObj = JSON.parse(this._pageList[i]._comment.commetShapes).objects;
                    } catch (e) { }
                    if (!_isOnlyCommentPage || (_isOnlyCommentPage && (this._pageList[i]._comment.isDraw || commendShapesObj))) {
                        thumbnailHtml += `<li data-num="` + this._pageList[i].pageNumber + `" ` + (_index == i ? "class='active'" : '') + `>` + (this._pageList[i].pageNumber + 1) + `</li>`;
                    }
                }
                if (thumbnailHtml == "") {
                    $(this._config.container.thumbnail).html("<p class='nullStyle2'><label>" + i18next.t("暂无数据") + "</label></p>").addClass('null');
                }
                else {
                    $(this._config.container.thumbnail).html(thumbnailHtml).removeClass('null');
                    $(this._config.container.thumbnail).find(".nullStyle2").remove();
                }
                // 跳页
                $(this._config.container.thumbnail).children("li").unbind().on("click", function () {
                    var pageNum = parseInt($(this).attr("data-num")) || 0;
                    that.gotoPageNum(pageNum);
                })
            }
        }
        this._thumbnailViewActive(this.currentPage.index);
    }

    // 页码/缩略图校准
    _thumbnailViewActive(_pageIndex) {
        var that = this;
        if (that._config.isThumbnailImgView) {
            //导航页开启后自动跟随换页
            if (that.#_navIsShow) {
                var _index = _pageIndex || 0;
                that._nav_toPage(_index);
            }
        }
        else {
            $(this._config.container.thumbnail).children("li").removeClass("active");
            var _index = this.currentPage.index || 0;
            $(this._config.container.thumbnail).children("li[data-num='" + _index + "']").addClass("active");

            // 页码居中显示
            if ($(this._config.container.thumbnail).children("li.active").length) {
                var _top = 0;
                if (this._config.container.thumbnail.clientHeight < this._config.container.thumbnail.scrollHeight) {
                    _top = (this._config.container.thumbnail.clientHeight - $(this._config.container.thumbnail).children("li.active").height()) / 2;
                }
                var element = $(this._config.container.thumbnail).children("li.active")[0];
                var offsetY = element.offsetTop + $(this._config.container.thumbnail)[0].clientTop;
                $(this._config.container.thumbnail)[0].scrollTop = offsetY - _top;
            }
        }
    }

    #_vis_page_nums = [];
    /**
     * 显示页面内容 --- 呈现，从WORKER中取每页的数据
     */
    _showVisiblePage() {
        var that = this;
        this.#_vis_page_nums = [];

        // 重新排序，优先生成当前页，依次是上一页和下一页，以此类推
        var visiblePagesTemp = that._renderOrder(this._visiblePages, this.currentPage.index);

        for (let _page of visiblePagesTemp) {
            let __comment = JSON.parse(JSON.stringify(that._comment));
            this.#_vis_page_nums.push(_page.pageNumber);

            _page._show(__comment);
        }
    }

    // 重新排序，优先生成当前页，依次是上一页和下一页，以此类推
    _renderOrder(arr, pageNum) {
        // 分离出指定pageNum的元素（如果存在）  
        const targetElement = arr.find(item => item.pageNumber === pageNum);
        const result = targetElement ? [targetElement] : []; // 如果找到了指定pageNum的元素，则先将其放入结果数组  

        // 分离出大于和小于指定pageNum的元素  
        const greater = [];
        const less = [];
        arr.forEach(item => {
            if (item.pageNumber > pageNum) {
                greater.push(item);
            } else if (item.pageNumber < pageNum) {
                less.push(item);
            }
            // 注意：我们跳过了pageNum等于指定pageNum的情况，因为它已经在result中了  
        });

        // 交替地将大于和小于指定pageNum的元素添加到结果数组中  
        // 使用两个指针来跟踪less和greater数组的索引  
        let lessIndex = 0;
        let greaterIndex = 0;
        while (lessIndex < less.length || greaterIndex < greater.length) {
            if (lessIndex < less.length) {
                lessIndex++;
                result.push(less[less.length - lessIndex]);
            }
            if (greaterIndex < greater.length) {
                result.push(greater[greaterIndex++]);
            }
        }

        return result;
    }

    #_pre_vis_page_nums = [];
    /**
     * 隐藏不显示的页
     */
    _hideInvisiblePage() {
        var that = this;
        let _vis_page_nums_set = new Set(this.#_vis_page_nums);
        let _hide_page_nums = this.#_pre_vis_page_nums.filter(x => !_vis_page_nums_set.has(x));

        for (let _p_num of _hide_page_nums) {
            that._pageList[_p_num]?._hide();
        }
    }

    /**
     * 增加显示页
     * @param {*} item 
     * @returns 
     */
    _visiblePageAdd(item) {
        var set = this._visiblePages;
        let a = 0;
        let b = set.length - 1;
        while (a <= b) {
            let m = (a + b) >> 1;
            let x = set[m];
            if (item.pageNumber < x.pageNumber)
                b = m - 1;
            else if (item.pageNumber > x.pageNumber)
                a = m + 1;
            else
                return;
        }

        (function (array, index, item) {
            for (let i = array.length; i > index; --i)
                array[i] = array[i - 1]
            array[index] = item
        })(set, a, item);
    }

    /**
     * 移除显示项
     * @param {*} item 
     * @returns 
     */
    _visiblePageDelete(item) {
        var set = this._visiblePages;
        let a = 0;
        let b = set.length - 1;
        while (a <= b) {
            let m = (a + b) >> 1;
            let x = set[m];
            if (item.pageNumber < x.pageNumber) {
                b = m - 1;
            }
            else if (item.pageNumber > x.pageNumber) {
                a = m + 1;
            }
            else {
                (function (array, index) {
                    let n = array.length
                    for (let i = index + 1; i < n; ++i)
                        array[i - 1] = array[i]
                    array.length = n - 1
                })(set, m);
                return;
            }
        }
    }

    /**
     * 检测对应的项是否处于显示状态
     * @param {*} item 
     * @returns 
     */
    _visiblePageHas(item) {
        var set = this._visiblePages;
        let a = 0;
        let b = set.length - 1;
        while (a <= b) {
            let m = (a + b) >> 1;
            let x = set[m];
            if (item < x) {
                b = m - 1;
            }
            else if (item > x) {
                a = m + 1;
            }
            else {
                return true;
            }
        }
        return false;
    }

    // 视图变化，更新相关容器高度
    _lineViewHeight() {
        // 页面容器的高度
        this.fH = $(this._config.container.page).height();
        // 文件页可视区域的高度
        this.pH = $(this._config.container.page).parent().height();
    }
    /**
     * 基准线处理
     */
    _treatBaseline() {
        var that = this;
        // 页面容器离窗口的上高度
        var fSc = $(that._config.container.page).position().top;

        that.#_temp.line.markPos = that.pH / 2;

        if (that.fH > that.pH * 2) {
            // 头部连带滚动
            if (that.#_temp.line.markPos + fSc >= 0) {
                that.#_temp.line.line = -fSc;
            }
            // 尾部连带滚动
            else if (that.pH - that.#_temp.line.markPos >= that.fH - (that.pH - fSc)) {
                that.#_temp.line.line = that.pH - (that.fH - (that.pH - fSc));
            } else {
                that.#_temp.line.line = that.#_temp.line.markPos;
            }
        }
        else if (that.fH > that.pH) {
            var _top = parseInt(parseInt(-fSc) / (that.fH - that.pH) * 100);
            var _p = _top < 100 ? _top : 100;
            that.#_temp.line.line = _p / 100 * that.pH;
        }
        else {
            that.#_temp.line.line = 0;
        }

        $(that._config.container.line).css({
            "top": that.#_temp.line.line + "px"
        });
    }

    #_changeCurrentIndex = -1;

    /**
     * 获取当前页
     * @returns 
     */
    _getCurrentPage() {
        var that = this;

        let findPage = function (__pageViews, startIndex) {
            // 单页面并无动画时, 当前页为默认第一项
            if ((that._config.singleView && !that._config.isSingleFlip)) {
                return startIndex;
            }
            else {
                if (__pageViews.length > 0) {
                    var mIndex = parseInt(__pageViews.length / 2);
                    var pageView = __pageViews[mIndex];

                    var _p_pst = pageView._getRelativePst();
                    var _pv_top = _p_pst.top,
                        _pv_bottom = _p_pst.bottom;

                    //基础线（离窗体顶部的高度）
                    var _baseline = that.#_temp.line.line;

                    if (_pv_top <= _baseline && _pv_bottom >= _baseline) {
                        /*范围在该页*/
                        return startIndex + mIndex;
                    } else {
                        if (_pv_top > _baseline) {
                            if (mIndex != 0) {
                                return findPage(__pageViews.slice(0, mIndex), startIndex);
                            } else {
                                return startIndex;
                            }
                        } else {
                            return findPage(__pageViews.slice(mIndex + 1, __pageViews.length), startIndex + mIndex + 1);
                        }
                    }
                } else {
                    return startIndex - 1;
                }
            }
        }

        var _cPageIndex = findPage(that._visiblePages, 0);
        let __c_pageView = _cPageIndex >= 0 ? that._visiblePages[_cPageIndex] : null;
        var _cPage = {
            "index": __c_pageView ? __c_pageView.pageNumber : -1,
            "page": __c_pageView
        };

        that.currentPage = {
            index: _cPage.index,
            page: _cPage.page
        };

        if (that.#_changeCurrentIndex !== that.currentPage.index) {
            that.trigger("onCurrentPageChange", that.currentPage);
        }
        return _cPage;
    }

    _getCurrentPst(isTrigger) {
        var that = this;
        var _page_curr_pst = this.#_temp.line.line - ((this.currentPage.page?._getRelativePst().top) || 0);
        var _page_offset_top;
        try {
            _page_offset_top = $(this.currentPage.page.pageEle).parent().parent().parent().offset().top;
        }
        catch (e) {
            _page_offset_top = 0;
        }
        console.log("_page_offset_top", _page_offset_top);
        var _page_ratio = Math.min(100, Math.max(0, parseInt(Math.abs(_page_offset_top - this.#_temp.line.line) / this.fH * 10000) / 100));

        let _page_pst = {
            //当前页序号
            pageNum: this.currentPage.index,
            //位置所在页的TOP值
            pageTop: _page_curr_pst,
            //位置比例
            pageRatios: _page_ratio
        };

        /**
         * 滚动触发位置变化事件
         */
        if (that._action.isShare && !isTrigger) {
            that.trigger("onPagePstChange", _page_pst);
        }
        return _page_pst;
    }

    /**
     * 通过页序号获取页对象
     * @param {页序号} _num 
     * @returns 
     */
    _getPage(_num) {
        return this._pageList.find(function (_page) {
            return _page.pageNumber == _num;
        });
    }

    //页面顺序处理器
    #task_executor = new TaskExecutor();
    _pageRenderingFactory = (pageNum) => {
        var that = this;
        var rst;

        var _page = that._getPageForData(pageNum);
        if (_page) {
            switch (that.#loadingMethod) {
                case LoadingMethodEnum.PDF: {

                    var __f = (function (__page) {
                        return function () {
                            var _that_taskItem = this;
                            var __rst;

                            /**加载页的高宽 */
                            var __page_data = __page.page;
                            if (__page_data.loadState && ((__page_data.loadState & 1) == 1)) {
                                //当前页已经加载过
                                __rst = Promise.resolve(__page);
                            }
                            else {
                                //当前页第一次加载的情况下
                                __rst = that.worker
                                    .getPageSize(that.doc, __page.num)
                                    .then(function (___size) {
                                        // 页的原始高宽
                                        __page_data.size = {
                                            width: formatNumber((___size.width * 96.0 / 72.0)),
                                            height: formatNumber((___size.height * 96.0 / 72.0))
                                        };
                                        __page_data.loadState = __page_data.loadState ? (__page_data.loadState + 1) : 1;

                                        return __page;
                                    }).catch(function () {
                                        return null;
                                    });
                            }

                            /**加载页的图片数据 */
                            return __rst.then(function (____page) {

                                let _pageData = that.getSize("page", ____page.num);
                                let _ratio = _pageData.ratio;
                                let _scale = _pageData.scale;
                                let _rotate = _pageData.rotate;

                                ____page.page.rotate = _rotate;

                                if (_that_taskItem.status) {
                                    //任务状态进行中
                                    let ___zoom = _scale * _ratio * 96.0;
                                    console.log("drawPage", ____page.num, ___zoom);
                                    return that.worker.drawPageAsPixmap(that.doc, ____page.num, ___zoom * (1 + (window.devicePixelRatio - 1) * 0.5), _rotate)
                                        .then(function (__pageImage) {
                                            //复制页数据免得数据被污染
                                            let __copy_page = JSON.parse(JSON.stringify(____page.page));
                                            __copy_page.src = URL.createObjectURL(__pageImage);
                                            return _that_taskItem.status ? __copy_page : null;
                                        }).catch(function () {
                                            return null;
                                        })
                                }
                                else {
                                    //表示任务在中途已经结束
                                    return JSON.parse(JSON.stringify(____page));
                                }
                            }).catch(function () {
                                return null;
                            })
                        }
                    })(_page);

                    rst = that.#task_executor.add(__f, 1);

                } break;
                case LoadingMethodEnum.IMG: {

                } break;
            }
        }

        return rst;
    }

    //导航图顺序处理器
    _navRenderingFactory = (pageNum) => {
        var that = this;
        var rst;

        var _page = that._getPageForData(pageNum);
        if (_page) {
            switch (that.#loadingMethod) {
                case LoadingMethodEnum.PDF: {

                    var __f = (function (__page) {
                        return function () {
                            var _that_taskItem = this;
                            var __rst;

                            // 旋转角度不同时,需要重新生成
                            if (__page.nav && __page.nav.src) {
                                //导航图存在的情况下
                                //复制页数据免得数据被污染
                                let _conpy_navPage = JSON.parse(JSON.stringify(__page.nav));
                                _conpy_navPage.src = __page.nav.src;

                                return Promise.resolve(_conpy_navPage);
                            } else {
                                /**加载页的高宽 */
                                var __page_data = __page.page;
                                if (__page_data.loadState && ((__page_data.loadState & 1) == 1)) {
                                    //当前页已经加载过
                                    __rst = Promise.resolve(__page);
                                }
                                else {
                                    //当前页第一次加载的情况下
                                    __rst = that.worker
                                        .getPageSize(that.doc, __page.num)
                                        .then(function (___size) {
                                            // 页的原始高宽
                                            __page_data.size = {
                                                width: formatNumber((___size.width * 96.0 / 72.0)),
                                                height: formatNumber((___size.height * 96.0 / 72.0))
                                            };
                                            __page_data.loadState = __page_data.loadState ? (__page_data.loadState + 1) : 1;

                                            return __page;
                                        }).catch(function () {
                                            return null;
                                        });
                                }

                                /**导航页的图片数据 */
                                return __rst.then(function (____page) {
                                    let _pageData = that.getSize("nav", ____page.num);
                                    let _ratio = _pageData.ratio;
                                    let _scale = _pageData.scale;

                                    let ____nav_data = ____page.nav;

                                    if (_that_taskItem.status) {
                                        //任务状态进行中
                                        let ___zoom = _scale * _ratio * 96.0;
                                        return that.worker.drawPageAsPixmap(that.doc, ____page.num, ___zoom, 0)
                                            .then(function (__navImage) {
                                                //复制页数据免得数据被污染
                                                let _conpy_navPage = JSON.parse(JSON.stringify(____page.nav));
                                                //导航页加载过一次后就存储，下次不再重新加载
                                                _conpy_navPage.src = URL.createObjectURL(__navImage);
                                                ____nav_data.src = _conpy_navPage.src;
                                                return _that_taskItem.status ? _conpy_navPage : null;
                                            }).catch(function () {
                                                return null;
                                            })
                                    }
                                    else {
                                        //表示任务在中途已经结束
                                        return JSON.parse(JSON.stringify(____nav_data));
                                    }
                                }).catch(function () {
                                    return null;
                                })

                            }
                        }
                    })(_page);

                    //导航页渲染等级最低 0 
                    rst = that.#task_executor.add(__f, 0);

                } break;
                case LoadingMethodEnum.IMG: {

                } break;
            }
        }

        return rst;
    }

    /**
     * 获取数据页
     * @param {*} _num 
     * @returns 
     */
    _getPageForData(_num) {
        return this.pages.find(function (_page) {
            return _page.num == _num;
        });
    }

    // 根据传入的类型，获取宽度和高度
    getSize(_type, _num) {
        var that = this;
        var _page = that._getPageForData(_num);
        if (_page) {
            // 定义宽度变量
            let _width = 0;
            // 定义高度变量
            let _height = 0;
            // 获取当前页的旋转角度
            let _rotate = that.pages[_num].rotate || 0;
            let _scale = 1;
            // 旋转方向时，与参考页的比率置换
            let _ratio = that._pdfSize.width / that.pages[_num].page.size.width;

            // 根据传入的类型，执行不同的操作
            if (_type == "page") {
                if (_rotate % 180 == 90) {
                    _ratio = that._pdfSize.width / that.pages[_num].page.size.height;
                }

                _width = that.pages[_num].page.size.width * that.scale * _ratio;
                _height = that.pages[_num].page.size.height * that.scale * _ratio;
                that.pages[_num].page.scale = _scale = that.scale;
            }
            else {
                _width = that.pages[_num].nav.size.width;
                _height = that.pages[_num].nav.size.height * _ratio;
                that.pages[_num].nav.scale = _scale = that.pages[_num].nav.size.width / that.pages[_num].page.size.width;
            }
            // 返回宽度和高度
            return {
                width: _width,
                height: _height,
                ratio: _ratio,
                scale: _scale,
                rotate: _rotate
            };
        }
        else {
            console.log("获取页面尺寸失败");
        }
    }

    _locate_Page_Pst_Top(__top, __isPromptly) {
        var that = this;
        __isPromptly = __isPromptly || false;
        that._scroll_sc.setTop(new ScrollObjcet(that._config.container.page.parentNode, __top, false, __isPromptly));
    }

    _locate_Nav_Pst_Top(__top) {
        var that = this;
        that._nav_scroll_sc.setTop(new ScrollObjcet(that._config.container.nav, __top, false, true));
    }

    /**
     * 更改页面大小
     * @param {新比例} _new_scale 
     */
    changeScale(_now_scale) {
        var that = this;

        //缩放范围 0.6<=scale<=4.0
        // if (_now_scale && _now_scale >= 0.3 && _now_scale <= 4.0) {
        //     // 缩放变化>=0.2
        //     if (Math.abs(_now_scale - that.scale) >= 0.06) {
        that.scale = _now_scale;

        // 重新排序，优先生成当前页，依次是上一页和下一页，以此类推
        var pageListTemp = that._renderOrder(this._pageList, this.currentPage.index);

        for (let page of pageListTemp) {
            page.changeScale(that.scale);
        }
        //     }
        // }


        that._updateFileArgs();

        that._zoomFun();
        // 更新高度变化 
        that._lineViewHeight();

        // 单页带动画时，不支持缩放
        if (that._config.singleView && that._config.isSingleFlip) {
            that.#_zoomControler.enabled = false;
        }

    }

    // 旋转当前页
    rotateView() {
        var that = this;
        // 重置单页下是否使用双指状态
        if (that.singleViewTouchZoom) {
            that.singleViewTouchZoom = false;
        }
        // 旋转页
        that.currentPage.page.rotateView();
    }

    #_navIsShow = false;
    //导航页对象列表
    #_navList = [];
    //导航页内容总高度
    #_navHeight = 0;
    //导航页可视区域的高度
    #_navShowHeight = 0;
    _openNav() {
        var that = this;
        if (!that.#_navIsShow) {
            let page_count = that.pages.length;
            for (let i = 0; i < page_count; ++i) {
                let __navData = that.pages[i].nav;
                that.#_navList[i] = new NavPageView(that._navRenderingFactory, i, __navData.size);
                that.#_navList[i].on("selected", function (___pageNum) {
                    that.gotoPageNum(___pageNum);
                })

                that._config.container.nav.appendChild(that.#_navList[i].rootNode);
                that._navObserver.observe(that.#_navList[i].rootNode);
            }

            that.#_navHeight = that._config.container.nav.scrollHeight;
            that.#_navShowHeight = $(that._config.container.nav).height();
            that.#_temp.nav.markPos = that.#_navShowHeight / 2;

            //移动到当前页
            that._nav_toPage(that.currentPage.index);
            that.#_navIsShow = true;
        }
    }

    _closeNav() {
        var that = this;

        if (that.#_navIsShow) {
            let page_count = that.pages.length;
            for (let i = page_count - 1; i >= 0; i--) {
                that._navObserver.unobserve(that.#_navList[i].rootNode);
                that.#_navList[i]._close();
            }

            that.#_navIsShow = false;
        }
    }

    /**
     * 获取导航页
     * @param {页码} _pageNum 
     */
    _getNavPage(_num) {
        return this.#_navList.find(function (_page) {
            return _page.pageNumber == _num;
        });
    }

    /**
     * 导航页定位
     * @param {页码} _pageNum 
     */
    _nav_toPage(_pageNum) {
        var that = this;
        let __navPage = that._getNavPage(_pageNum);
        if (__navPage) {
            let _page_top = ($(__navPage.rootNode).position().top + $(__navPage.rootNode).parent().scrollTop());
            let __top = _page_top;
            let _ideal_top = _page_top - that.#_temp.nav.markPos + ($(__navPage.rootNode).height() / 2);
            if (_ideal_top > 0) {
                __top = _ideal_top;
            } else {
                __top = 0;
            }

            $(that._config.container.nav).children("div").removeClass("active");
            $(__navPage.rootNode).addClass("active");

            that._locate_Nav_Pst_Top(__top);
        }
    }

    /**
     * 更改页面视图模式
     * @param {是否为单页模式} isSingle 
     */
    changeView(isSingle) {
        if (this._config.singleView != isSingle) {
            this._config.singleView = isSingle;
            if (isSingle) {
                this.singleModel();
            }
            else {
                this.multiModel();
            }

            // 更新高度变化 
            this._lineViewHeight();
            //基准线位置处理
            this._treatBaseline();
        }
    }

    // 上一页
    prevPage() {
        var that = this;
        if (this.currentPage.index > 0) {
            that.gotoPageNum(this.currentPage.index - 1);
        }
        else {
            that.trigger("newTip", "已是第一页");
        }
    }
    // 下一页
    nextPage() {
        var that = this;
        if (this.currentPage.index < this._pageList.length - 1) {
            that.gotoPageNum(this.currentPage.index + 1);
        }
        else {
            that.trigger("newTip", "已是最后一页");
        }
    }

    // 单页模式
    singleModel() {
        var that = this;

        // 触发模式切换，变更显示按钮
        that.trigger("triggerChangeView", true);

        if (that._config.isSingleFlip) {

            $(this._config.container.outer).addClass("single animate");
            that._updateFileArgs();

            that.singleModelView(this.currentPage.index + 1);
            $(that._config.container.page).find("div.turn-page").show();

            that._zoomFun();
            that.#_zoomControler.enabled = false;
        }
        else {
            var zoomBindTemp = that.#_zoomControler.enabled || false;

            $(this._config.container.outer).addClass("single").removeClass("animate");
            $(this._config.container.page).children("div").each(function (index) {
                if (index !== that.currentPage.index && index !== that.currentPage.index + 1 && index !== that.currentPage.index - 1) {
                    $(this).hide();
                    $(this).removeClass("nextPage");
                }
                else {
                    if (index === that.currentPage.index + 1 || index === that.currentPage.index - 1) {
                        $(this).addClass("nextPage");
                    }
                    else {
                        $(this).removeClass("nextPage");
                    }
                    $(this).show()
                }
            });
            that._updateFileArgs();
            that.noScroll = true;
            // 定位到对应页
            that.gotoPageNum(this.currentPage.index);

            that.#_zoomControler.enabled = zoomBindTemp;
        }
    }

    singleModelView(initPageNum) {

        var that = this;
        that.singePageViewReload();
        let pDiv = $(that._config.container.page);
        pDiv.css({ "width": this.currentPage.page.size.width + "px", "height": this.currentPage.page.size.height + "px" });
        pDiv.turn({
            // 打开默认到某一页 1,2,3...
            page: initPageNum || 1,
            // 文件总页数
            pages: that._pageList.length,
            display: 'single',
            acceleration: true,
            // 启用阴影
            gradients: true,
            elevation: 20,
            // 过渡时长
            duration: 1000,
            // 事件监听
            when: {
                // 按下
                pressed: function () { },
                // 按下 开始动
                start: function () { },
                // 按下后放开
                released: function () { },
                // 结束
                end: function () { },
                // 翻到第一页
                first: function () {
                    that.trigger("newTip", "已是第一页");
                },
                // 手放开自动翻页中
                flip: function () { },
                // 翻到最后一页
                last: function () {
                    that.trigger("newTip", "已是最后一页");
                },
                // zooming: function () {},

                turning: function (event, page, view) {
                    console.log("开始翻页", page - 1);
                    // 发送定位到对应页码
                    if (that._action.isShare && !that.beShareSinglePage) {
                        that.trigger("onPageNumChange", page - 1);
                    }
                },

                turned: function (event, page, view) {
                    console.log("翻到第" + (page - 1) + "页");

                    // 当前页替换
                    let _pageNum = page - 1;
                    if (that.currentPage.index != _pageNum) {
                        that.currentPage.index = _pageNum;
                        that.currentPage.page = that._pageList[_pageNum];
                    }

                    // 重置单页时的尺寸
                    var pWidth = $(that._config.container.outer).width();
                    var pHeight = $(that._config.container.outer).height();
                    var width = that.pages[_pageNum].page.size.width;
                    var height = that.pages[_pageNum].page.size.height;

                    let _ratio = that._pdfSize.width / width;
                    var _scale = (pWidth / width) > (pHeight / height) ? (pHeight / height) : (pWidth / width);
                    if (that.pages[_pageNum].rotate % 180 == 90) {
                        _ratio = that._pdfSize.width / height;
                        _scale = (pWidth / width) > (pHeight / height) ? (pHeight / width) : (pWidth / height);
                        let _temp = width;
                        width = height;
                        height = _temp;
                    }

                    pDiv.turn("size", width * _scale, height * _scale);
                    that.changeScale(_scale / _ratio);
                },

                missing: function (event, pages) {
                    console.log("缺少页码", pages)
                    // for (var i = 0; i < pages.length; i++) {
                    //     let page = pages[i];
                    //     let book = $(this);

                    //     var element = $('<div />', {});
                    //     if (book.turn('addPage', element, page)) {
                    //     }
                    // }
                }
            }
        })

        // 停止动画
        pDiv.turn("stop", true)
        if (that._comment.isComment) {
            // 禁用动画翻页
            pDiv.turn("disabled", true);
        }
        else {
            if (!this._allowTurnPage) {
                // 禁用
                pDiv.turn("disabled", true)
            }
            else {
                // 启用动画翻页
                pDiv.turn("disabled", false);
            }
        }
    }

    // 连页模式
    async multiModel() {
        var that = this;

        var _p_pst = that._getCurrentPst();

        // 原来有单页动画
        if (that._config.isSingleFlip) {

            $(this._config.container.outer).removeClass("single").removeClass("animate");
            // 销毁翻页
            $(this._config.container.page).turn("destroy").html("").css({ width: "auto", height: "auto", overflow: "visible" }).removeClass("shadow");

            await this.initDom(this._pageList.length);
        }
        else {
            var _p_pst = that._getCurrentPst();
            $(this._config.container.outer).removeClass("single");
            $(this._config.container.page).children("div").show();
        }

        that._updateFileArgs();
        // 重置比例
        that.resetScale();
        that.noScroll = true;
        // 定位到对应页
        that.gotoPageNum(_p_pst.pageNum)

        // 重置双指缩放最小宽
        that.minWidth = Math.min(that.defaultMinWidth, that.defaultWidth);
        // 绑定缩放
        that._zoomFun();

        if (that._comment.isComment) {
            if (that._comment.hasPen) {
                that.#_zoomControler.enabled = true;
            } else {
                that.#_zoomControler.enabled = false;
            }
        }
        else {
            that.#_zoomControler.enabled = true;
        }

        // 触发模式切换，变更显示按钮
        that.trigger("triggerChangeView", false);
    }

    /**
     * 定位到对应页码，跳页、上下页
     * @param {页码} _num 0~n
     * @param {是否有过渡动画} _isAnimate 被协同，跳页等无动画
     */
    gotoPageNum(_num, _isAnimate) {
        var that = this;
        if (this.currentPage.index != _num) {
            this.currentPage.index = _num;
            this.currentPage.page = this._pageList[_num];
        }
        // 定位至对应位置
        var _p_pst = {
            pageTop: 0,
            pageNum: this.currentPage.index,
            scale: this.scale,
            pageRatios: 0
        };
        // 如果是连页查看
        if (!this._config.singleView) {
            let outerHeight = $(that._config.container.outer).height();
            let pageHeight = $(that.currentPage.page.rootNode).height();
            // 第一页
            if (this.currentPage.index == 0) {
                _p_pst.pageTop = 0;
            }
            // 非最后一页
            else if (this.currentPage.index < this._pageList.length - 1) {
                if (pageHeight < outerHeight) {
                    _p_pst.pageTop -= (outerHeight - pageHeight) / 2 - formatNumber(this.currentPage.page._margin.top * this.scale);
                }
                _p_pst.pageTop += that.#_temp.line.markPos;
            }
            // 最后一页
            else {
                if (pageHeight < outerHeight) {
                    _p_pst.pageTop += outerHeight - pageHeight;
                    _p_pst.pageTop += that.#_temp.line.markPos * 2;
                }
                else {
                    _p_pst.pageTop += that.#_temp.line.markPos;
                }
            }
        }
        else {
            // 重置是否使用了双指缩放的状态，用于判定是否需要在不同页宽时，重置尺寸
            this.singleViewTouchZoom = false;

            console.log("翻页：", this.#_changeCurrentIndex, this.currentPage.index)
            if (this.#_changeCurrentIndex != this.currentPage.index) {

                let pDom = $(this._config.container.page);
                if (that._config.isSingleFlip) {
                    if (_isAnimate) {
                        that.beShareSinglePage = true;
                    }
                    if (that._comment.isComment) {
                        // 不禁用
                        pDom.turn("disabled", false)
                        pDom.turn('page', this.currentPage.index + 1);
                        // 禁用
                        pDom.turn("disabled", true)
                    }
                    else {
                        // 不禁用
                        pDom.turn("disabled", false)
                        pDom.turn('page', this.currentPage.index + 1);
                    }

                    if (_isAnimate) {
                        if (!this._allowTurnPage) {
                            // 禁用
                            pDom.turn("disabled", true)
                        }
                        that.beShareSinglePage = false;
                    }
                }
                else {
                    // 隐藏除自己外的所有页
                    // pDom.children("div").eq(this.currentPage.index).show().siblings().hide();
                    pDom.children("div").each(function (index) {
                        if (index !== that.currentPage.index && index !== that.currentPage.index + 1 && index !== that.currentPage.index - 1) {
                            $(this).hide();
                            $(this).removeClass("nextPage");
                        }
                        else {
                            if (index === that.currentPage.index + 1 || index === that.currentPage.index - 1) {
                                $(this).addClass("nextPage");
                            }
                            else {
                                $(this).removeClass("nextPage");
                            }
                            $(this).show()
                        }
                    });
                    // 销毁除当前页以外的所有页
                    for (var i = 0; i < this._pageList.length; i++) {
                        if (i != this.currentPage.index && i != this.currentPage.index + 1 && i != this.currentPage.index - 1) {
                            this._pageList[i]._hide();
                        }
                    }
                }

                this.trigger("onCurrentPageChange", this.currentPage);
                console.log("当前页：", this.currentPage.index)
            }

            // 重置缩放 比例
            if (!_isAnimate && !that._config.isSingleFlip) {
                this.singePageViewReload();
            }
        }

        that.scrollTo(_p_pst, _isAnimate);

        // 发送定位到对应页码
        if (that._action.isShare && !_isAnimate) {
            that.trigger("onPageNumChange", _num);
        }
    }

    // 重置缩放 全页显示
    singePageViewReload() {
        var that = this;

        var pWidth = $(this._config.container.outer).width();
        var pHeight = $(this._config.container.outer).height();
        var width = this.currentPage.page.size.width;
        var height = this.currentPage.page.size.height;

        let _ratio = that._pdfSize.width / width;
        var _scale = (pWidth / width) > (pHeight / height) ? (pHeight / height) : (pWidth / width);
        if (this.currentPage.page.rotate % 180 == 90) {
            _ratio = that._pdfSize.width / height;
            _scale = (pWidth / width) > (pHeight / height) ? (pHeight / width) : (pWidth / height);
        }
        console.log("_scale", _scale, "_ratio", _ratio)
        this.changeScale(_scale / _ratio);

        let _width = width;
        if (this.currentPage.page.rotate % 180 == 90) {
            _width = height;
        }
        // 更新双指缩放最小限制
        this.minWidth = parseInt(Math.min(_width * _scale, this.#_zoomControler.options.minWidth));
        this.#_zoomControler.options.minWidth = this.minWidth;

        // 如果开启了批注， 则禁用缩放 翻页
        if (this._comment.isComment) {
            this.#_zoomControler.enabled = false;
        }

        if (this._action.isShare) {
            //只有在分享的时候获取当前位置
            this._getCurrentPst();
        }
    }

    // 获取文件
    openDocumentFromUrl(path) {

        var that = this;
        var xhr = new XMLHttpRequest();
        xhr.responseType = 'arraybuffer';
        // 第一个参数是HTTP方法，第二个参数是URL，第三个参数是异步（true）或同步（false）  
        xhr.open('GET', path, true);
        // 设置响应处理函数  
        xhr.onload = async function () {
            // if (xhr.status >= 200 && xhr.status < 300) {
            // 请求成功，处理响应
            let response = xhr.response;
            await that.openDocumentFromBuffer(response, path, path);
            // } else {
            //     // 请求失败  
            //     console.error('Request failed. Returned status of ' + xhr.status);
            // }
        };

        // 发送请求  
        xhr.send();

        // try {
        // let response = await fetch(path);
        // if (!response.ok) {
        //     throw new Error("Could not fetch document.");
        // }
        // var fileBuffer = await response.arrayBuffer();
        // await this.openDocumentFromBuffer(fileBuffer, path, path);
        // } catch (error) {
        //     console.error(error)
        // }
    }

    // 解析文件，通过worker转换到每页的展示
    async openDocumentFromBuffer(buffer, magic, title) {
        var that = this;
        that.#loadingMethod = LoadingMethodEnum.PDF;

        //等待 WORKER 完成建立
        await this._fun_promise.promise;

        this.doc = await this.worker.openDocumentFromBuffer(buffer, magic)

        var page_count = await this.worker.countPages(this.doc)

        // 初始化页面
        this.initDom(page_count);
    }

    // 初始化页面
    initDom(page_count) {
        return new Promise(async (resolve, reject) => {
            var that = this;

            // 使用第二页作为默认页面大小（考虑封面通常大小不同）
            let page_size = await this.worker.getPageSize(this.doc, page_count > 1 ? 1 : 0);
            page_size = {
                width: formatNumber((page_size.width * 96.0 / 72.0)),
                height: formatNumber((page_size.height * 96.0 / 72.0))
            }
            this._pdfSize = {
                width: page_size.width,
                height: page_size.height
            };
            // 计算设置默认显示大小比
            this.scaleTemp = this.scale = this.defaultWidth / page_size.width;

            page_size.width = formatNumber(page_size.width);
            page_size.height = formatNumber(page_size.height);

            // 判断有历史数据时，为更新
            if (this._pageList.length > 0) {

                // 页面节点添加到DOM中
                for (let page of this._pageList) {
                    this._config.container.page.appendChild(page.rootNode);
                }
                $(this._config.container.page).children("div").removeClass("page").css({ "float": "none", "position": "relative" });

                this._updateFileArgs();

                // 更新高度变化 
                this._lineViewHeight();
                // 基准线控制
                this._treatBaseline();

                // 状态协同状态，重置时，重启一下
                if (that._action.isShare) {
                    that.share().close();
                    that.share().open();
                }

            }
            else {

                // 防止接口 返回数据页与解析页数不一致
                this.pages.length = page_count;

                this._pageList = [];
                for (let i = 0; i < page_count; ++i) {

                    //页初始数据
                    this.pages[i] = this.pages[i] || {
                        num: i,
                        drawData: null,
                        rotate: 0
                    }
                    this.pages[i].num = i;

                    this.pages[i].page = {
                        isLoad: false,
                        size: {
                            width: page_size.width,
                            height: page_size.height
                        },
                        scale: that.scale
                    }

                    //导航页初始数据
                    let navW = parseInt(that._config.container.page.clientWidth * 0.08) || 120.0
                    this.pages[i].nav = {
                        size: {
                            //导航页的默认宽度
                            width: navW,
                            //设置同比的高
                            height: (navW / page_size.width * page_size.height)
                        },
                        src: null,
                        scale: 0
                    }

                    this._pageList[i] = new PageView(
                        this,
                        this._pageRenderingFactory,
                        i,
                        {
                            width: page_size.width,
                            height: page_size.height
                        },
                        this.scale,
                        that.pages[i]?.rotate ?? 0,
                        this._comment,
                        this._action);
                    // 更新接口数据
                    this._pageList[i].id = that.pages[i]?.id || "pageId" + i;
                    this._pageList[i]._comment.commetShapes = that.pages[i]?.drawData || '{}';
                }

                for (let page of this._pageList) {
                    // 页面节点添加到DOM中
                    this._config.container.page.appendChild(page.rootNode);
                    // DOM观察器，监听当前出现在视图内的页面
                    this.pageObserver.observe(page.rootNode);
                    // 页面大小变化
                    page.on("onPageSizeChange", function () {
                        that._updateFileArgs();
                        // 更新高度变化 
                        that._lineViewHeight();
                    });
                    // 单页模式下，重置大小
                    page.on("onPageViewReload", function () {
                        that.singePageViewReload();
                    });
                    // 滚动到对应页
                    page.on("onResetPageNum", function (_data) {
                        that._updateFileArgs();
                        that._lineViewHeight();

                        that.gotoPageNum(_data.pageNum);
                    });
                    // 重置缩放绑定
                    page.on("onViewZoom", function () {
                        that._zoomFun();
                    });
                    // 缩略图更新
                    page.on("onThumbnail", function () {
                        if (that.openThumbnail) {
                            that._thumbnailView(that.openThumbnail);
                        }
                    });
                    // 重计算页面大小 
                    page.on("onPageSizeCalc", function (_data) {
                        that.getSize("page", _data.pageNum);
                    });
                    // 检测到有笔 
                    page.on("checkedPen", function () {
                        // 开启手笔分离
                        that.comment().changePenStatus(true);
                        that.trigger("newTip", "检测到电磁笔，自动开启手笔分离");
                    });
                }

                this._updateFileArgs();

                // 更新高度变化 
                this._lineViewHeight();
                // 基准线控制
                this._treatBaseline();
            }

            resolve();
        })
    }

    // 清除双指操作
    clearDoubleDraw(e) {
        this.comment().clearDoubleDraw(e);
    }

    // 关闭文档前
    closeDocumentBefore() {
        // 处理单页翻页动画未完成前，触发关闭导致的问题处理
        if (this._config.singleView && this._config.isSingleFlip) {
            $(this._config.container.page).turn("stop", true)
        }
    }

    // 关闭文档
    closeDocument() {
        // 缩略图
        this.navPage().close();

        if (this.worker) {
            this.worker.terminate();
        }
        this.comment().destroy();
    }

    // 重置缩放比例
    resetScale() {
        // 使用第二页作为默认页面大小（考虑封面通常大小不同）
        this.changeScale(this.scaleTemp);
    }

    /**
     * 导航页控制
     * @returns 
     */
    navPage() {
        var that = this;
        return {
            open() {
                that._openNav();
            },
            close() {
                that._closeNav();
            }
        }
    }

    #___storage_comment;
    /**
     * 文件批注
     */
    comment() {
        var that = this;
        that.#___storage_comment = that.#___storage_comment || {
            // 开启批注
            open: function () {
                if (!that._comment.isComment) {
                    that._comment.isComment = true;
                    if (that._visiblePages.length > 0) {
                        that._visiblePages.forEach((___page, ___index) => {
                            ___page.comment().open();
                        });
                    }
                    if (that._config.singleView && that._config.isSingleFlip) {
                        // 禁用双指缩放
                        that.#_zoomControler.enabled = false;
                    }
                    else {
                        if (that._comment.hasPen) {
                            that.#_zoomControler.enabled = true;
                        }
                        else {
                            that.#_zoomControler.enabled = false;
                        }
                    }
                    // 禁用动画翻页
                    if (that._config.singleView && that._config.isSingleFlip) {
                        $(that._config.container.page).turn("disabled", true);
                    }
                }
            },
            // 关闭批注
            close: function () {
                if (that._comment.isComment) {
                    that._comment.isComment = false;
                    if (that._visiblePages.length > 0) {
                        that._visiblePages.forEach((___page, ___index) => {
                            ___page.comment().close();
                        });
                    }
                    if (that._config.singleView && that._config.isSingleFlip) {
                        // 禁用双指缩放
                        that.#_zoomControler.enabled = false;
                    }
                    else {
                        // 启用双指缩放
                        that.#_zoomControler.enabled = true;
                    }
                    // 启用动画翻页
                    if (that._config.singleView && that._config.isSingleFlip) {
                        $(that._config.container.page).turn("disabled", false);
                    }
                }
            },
            // 电磁笔连接状态
            changePenStatus: function (_isHas) {
                that._comment.hasPen = _isHas;
                if (that._config.singleView && that._config.isSingleFlip) {
                    // 禁用双指缩放
                    that.#_zoomControler.enabled = false;
                }
                else {
                    // 启用双指缩放
                    that.#_zoomControler.enabled = true;
                }

                if (that._visiblePages.length > 0) {
                    that._visiblePages.forEach((___page, ___index) => {
                        ___page.comment().changePenStatus(_isHas)
                    });
                }
            },
            /**设置工具 */
            setTool: function (_toolName) {
                that._comment.tool.tool = _toolName;
                if (that._comment.isComment) {
                    if (that._visiblePages.length > 0) {
                        that._visiblePages.forEach((___page, ___index) => {
                            ___page.comment().setTool(_toolName);
                        });
                    }
                }
            },
            /**设置顔色 */
            setColor: function (_color) {
                that._comment.tool.color = _color;
                if (that._comment.isComment) {
                    if (that._visiblePages.length > 0) {
                        that._visiblePages.forEach((___page, ___index) => {
                            ___page.comment().setColor(_color);
                        });
                    }
                }
            },
            /**設置笔触 */
            setStrokeWidth: function (_stroke) {
                that._comment.tool.stroke = _stroke;
                if (that._comment.isComment) {
                    if (that._visiblePages.length > 0) {
                        that._visiblePages.forEach((___page, ___index) => {
                            ___page.comment().setStrokeWidth(_stroke);
                        });
                    }
                }
            },
            /**設置字体 */
            setFontFamily: function (_fontFamily) {
                that._comment.tool.fontFamily = _fontFamily;
                if (that._comment.isComment) {
                    if (that._visiblePages.length > 0) {
                        that._visiblePages.forEach((___page, ___index) => {
                            ___page.comment().setFontFamily(_fontFamily);
                        });
                    }
                }
            },
            /**設置字号 */
            setFontSize: function (_fontSize) {
                that._comment.tool.fontSize = _fontSize;
                if (that._comment.isComment) {
                    if (that._visiblePages.length > 0) {
                        that._visiblePages.forEach((___page, ___index) => {
                            ___page.comment().setFontSize(_fontSize);
                        });
                    }
                }
            },
            // 清除
            clearCanvas: function () {
                if (that._comment.isComment) {
                    if (that.currentPage && that.currentPage.page) {
                        that.currentPage.page.comment().clearCanvas()
                        // that.share().comment().clear();
                    }
                }
            },
            // 清除双指画笔
            clearDoubleDraw: function (e) {
                if (that._pageList.length > 0) {
                    that._pageList.forEach((___page, ___index) => {
                        ___page.comment().clearDoubleDraw(e);
                    });
                }
            },
            // 销毁
            destroy: function () {
                if (that._pageList.length > 0) {
                    that._pageList.forEach((___page, ___index) => {
                        // 清除批注数据
                        ___page._comment.commetShapes = "";
                        // 销毁Canvas
                        ___page.comment().destroy()
                    });
                }
            },
            // 是否有操作过批注或清除等操作
            isDraw: function () {
                // if (that._comment.isComment) {
                var isDraw = false;
                for (var i = 0; i < that._pageList.length; i++) {
                    var __pageObj = that._pageList[i];
                    if (__pageObj._comment.isDraw) {
                        isDraw = true;
                        break;
                    }
                }
                return isDraw;
                // }
            },


            // 是否有操作过旋转操作,用于判断是否需要保存
            isRotate: function () {
                var isRotate = false;
                for (var i = 0; i < that._pageList.length; i++) {
                    var __pageObj = that._pageList[i];
                    if (__pageObj.isNewRotate) {
                        isRotate = true;
                        break;
                    }
                }
                return isRotate;
            },

            /**
             * 获取文件页批注数据
             * @param {true:所有批注数据-含历史数据；false：批注过的数据-不含历史数据} _isAll 
             */
            getCommentSnapshot: function (_isAll) {
                var _commentSnapshots = [];
                for (var i = 0; i < that._pageList.length; i++) {
                    var ___page = that._pageList[i];

                    // 全部 或 旋转过 或 有新的批注数据
                    if (_isAll || ___page.isNewRotate || ((___page._comment.obj || ___page._comment.commetShapes) && ___page._comment.isDraw)) {
                        if (___page._comment.obj && ___page._comment.isDraw) {
                            ___page._comment.commetShapes = ___page._comment.obj.saveCommentData(true);
                            _commentSnapshots.push({
                                id: ___page._comment.obj.id,
                                pageNum: ___page.pageNumber + 1,
                                drawData: JSON.parse(___page._comment.commetShapes),
                                rotate: ___page.rotate,
                                width: ___page.size.width,
                                height: ___page.size.height
                            });
                        }
                        else {
                            // 未开启批注，但旋转了，保存旋转数据
                            if (___page.isNewRotate && ___page._comment.obj) {
                                ___page._comment.commetShapes = ___page._comment.obj.saveCommentData(true);
                            }
                            _commentSnapshots.push({
                                id: ___page.id,
                                pageNum: ___page.pageNumber + 1,
                                drawData: JSON.parse(___page._comment?.commetShapes) || "{}",
                                rotate: ___page.rotate,
                                width: ___page.size.width,
                                height: ___page.size.height
                            });
                        }
                    }
                    // 重置记录
                    ___page._comment.isDraw = false;
                    ___page.isNewRotate = false;
                }
                return _commentSnapshots;
            },
            /*设置被隐藏批注名单*/
            setCancelUserId: function (_blackAndWhiteList) {
                that.blackAndWhiteList = _blackAndWhiteList;
                $.each(that._pageList, function (index, item) {
                    if (item._comment.obj) {
                        item._comment.obj.redrawByBlacklist(_blackAndWhiteList.cancelUserId);
                    }
                });
            },
            /*不保存还原原先canvas*/
            clearAllPage: function () {
                for (var i = 0; i < that._pageList.length; i++) {
                    if (that._pageList[i]._comment && that._pageList[i]._comment.commetShapes) {
                        if (that._pageList[i]._comment.isDraw) {
                            var afterDelShape = [];
                            var currrentShape = JSON.parse(that._pageList[i]._comment.commetShapes).objects;
                            if (currrentShape) {
                                for (var j = 0; j < currrentShape.length; j++) {
                                    if (!currrentShape[j].isNew) {
                                        afterDelShape.push(currrentShape[j]);
                                    }
                                }
                                const objectsBydel = JSON.parse(that._pageList[i]._comment.commetShapes)
                                objectsBydel.objects = afterDelShape;
                                that._pageList[i]._comment.commetShapes = JSON.stringify(objectsBydel);
                                that._pageList[i]._comment.isDraw = false;

                            }

                        }
                    }

                    if (that._pageList[i]._comment.obj) {
                        that._pageList[i]._comment.obj.cancelSaveCommentData();
                    }
                }
            }

        };

        return that.#___storage_comment;
    }

    /**
     * 跳转到指定页，并滚动到指定位置
     * @param {*} _page_pst 
     * @param {*} _isAnimate 是否为主动触发，主动触发发送滚动命令
     */
    gotoPageAndScrollTo(_page_pst, _isAnimate) {
        var that = this;
        var _page_pst = {
            pageNum: _page_pst.pageNum,
            pageTop: _page_pst.pageTop,
            scale: _page_pst.scale,
            pageRatios: _page_pst.pageRatios,
        }

        if (that.currentPage.index != _page_pst.pageNum) {
            // 协同跳页时，不触发滚动
            if (_isAnimate) {
                that.gotoPageNum(_page_pst.pageNum);
            }
            else {
                that.noScroll = true;
                that.gotoPageNum(_page_pst.pageNum, true);
            }
        }
        that.scrollTo(_page_pst, _isAnimate);

    }


    #___storage_share;
    #___off_event_onPageDrawData_s = [];
    /**
     * 
     */
    share() {
        var that = this;
        that.#___storage_share = that.#___storage_share || {
            /**
             * 开启分享
             */
            open() {
                if (!that._action.isShare) {
                    that._action.isShare = true;

                    if (that._pageList.length > 0) {
                        that._pageList.forEach((___page, ___index) => {
                            ___page.share().open();

                            var ____off_event = ___page.on("onPageDrawData", function (_draw_data) {
                                that.trigger("onDrawData", _draw_data)
                            });

                            that.#___off_event_onPageDrawData_s.push(____off_event);
                        });
                    }
                }
            },
            /**
             * 关闭分享
             */
            close() {
                that._action.isShare = false;

                //清除注册的事件
                if (that.#___off_event_onPageDrawData_s.length > 0) {
                    that.#___off_event_onPageDrawData_s.forEach((__off_event) => {
                        __off_event();
                    });
                    that.#___off_event_onPageDrawData_s.length = 0;
                }

                if (that._pageList.length > 0) {
                    that._pageList.forEach((___page, ___index) => {
                        ___page.share().close();
                    });
                }
            }
        };

        return that.#___storage_share;
    }

    #___storage_beShare;
    beShare(_data) {
        var that = this;

        that.#___storage_beShare = that.#___storage_beShare || {
            scroll: function (_page_pst) {
                if (_page_pst) {
                    that.#___storage_beShare.rotate(_page_pst);

                    var _page_pst = {
                        pageNum: _page_pst.page.pageNum,
                        pageTop: _page_pst.page.pageTop,
                        scale: _page_pst.page.scale,
                        pageRatios: _page_pst.page.pageRatios,
                    }

                    that.gotoPageAndScrollTo(_page_pst);
                }
            },
            // 跳页
            gotoPage: function (_pageNum) {
                // 协同跳页时，不触发滚动
                that.noScroll = true;

                that.gotoPageNum(_pageNum, true);

                that._thumbnailViewActive(_pageNum);
            },
            /**
             * 开启批注
             */
            openComment: function () {
                that.comment().open();
            },
            // 批注
            comment: function (_data) {
                if (_data) {

                    // 批注人员过滤显示
                    const sender = _data.sender;
                    var existpeopleindex = [];
                    $.each(that.peoplesList, function (index, people) {
                        if (people.id == sender.user) {
                            existpeopleindex.push(index)
                        }
                    });
                    $.each(existpeopleindex, function (index, pindex) {
                        if (isNaN(pindex) || pindex > that.peoplesList.length) {
                            return false;
                        }
                        that.peoplesList.splice(pindex, 1);
                    });
                    that.peoplesList.unshift({
                        id: sender.user,
                        name: sender.name,
                        color: sender.color
                    });

                    // 更新批注人员列表
                    that.loadAsyncColorPeople(that.peoplesList);

                    var _pageObj = that._pageList[_data.page.pageNum];
                    if (_pageObj && _pageObj._comment.obj) {
                        var page = _pageObj._comment.obj;
                        switch (_data.data.command.commentData.type) {
                            // // 直线
                            // case toolsEnum.Line:
                            //     page.addLinePath(_data.data.command.commentData, _data.sender.user);
                            //     break;
                            // // 矩形
                            // case toolsEnum.Rectangle:
                            //     page.addPath(_data.data.command.commentData, _data.sender.user);
                            //     break;
                            // // 圆
                            // case toolsEnum.Ellipse:
                            //     page.addEllipsePath(_data.data.command.commentData, _data.sender.user);
                            //     break;
                            // 笔
                            case toolsEnum.Pen:
                                page.addPencilPath(_data.data.command.commentData, _data.sender.user);
                                break;
                            // 激光笔 激光笔是否需要被黑名单过滤？ 业务待考虑 目前直接过滤
                            case toolsEnum.LaserPen:
                                page.addLaserPath(_data.data.command.commentData, _data.sender.user);
                                break;
                            // 文字
                            case toolsEnum.Text:
                                page.changeTextObjet(_data.data.command.commentData, _data.sender.user);
                                break;
                            // 橡皮
                            case toolsEnum.Eraser:
                                page.deleteSelectionObj(_data.data.command.commentData);
                                break;
                            // 双指时，删除
                            case toolsEnum.Delete:
                                page.deletePath(_data.data.command.commentData);
                                break;
                        }

                    }
                }
            },
            // 关闭批注
            closeComment: function () {
                that.comment().close();
            },
            // 清除当前页数据
            clear: function () {
                that.currentPage?.page?.comment().clearCanvas();
            },
            // 取消保存
            cancelSave: function () {
                /**取消保存批注数据*/
                that.comment().clearAllPage();
            },
            // 批注移动变形
            commentMove: function (_data) {
                if (_data) {
                    var _pageObj = that._pageList[_data.page.pageNum];
                    _pageObj?._comment.obj?.modifyingKlassByData(_data.data.command.commentData);
                }
            },
            // 单页/连页切换
            viewMode: function (_data) {
                that.changeView(_data?.page?.singleMode || false);
            },
            // 旋转
            rotate: function (_data) {
                if (_data && that.pages[_data.page.pageNum].rotate != _data.page.rotate) {
                    console.log("被旋转数据", _data.page.pageNum, that._pageList[_data.page.pageNum].rotate, _data.page.rotate)
                    that._pageList[_data.page.pageNum].commentRotate = that._pageList[_data.page.pageNum].rotate;
                    that._pageList[_data.page.pageNum].isNewRotate = true;

                    that._pageList[_data.page.pageNum].rotate = _data.page.rotate;
                    that.pages[_data.page.pageNum].rotate = _data.page.rotate;

                    if (that._config.singleView && that._config.isSingleFlip) {
                        // 触发翻页完成事件
                        $(that._config.container.page).turn('triggerTurned');
                    } else {
                        // 文件页重新生成
                        that._pageList[_data.page.pageNum]._show();
                    }
                }
            }
        }

        if (_data && _data.data.type) {
            var shareType = _data.data.type;
            switch (shareType) {
                // 开启协同
                case STEnum.OpenShare:

                    // 切换单页模式
                    that.#___storage_beShare.viewMode(_data);
                    that.share().open();
                    that.#___storage_beShare.scroll(_data);
                    // 开启批注状态
                    if (_data.data.command.isComment) {
                        that.#___storage_beShare.openComment();
                    }
                    break;
                // 关闭协同
                case STEnum.CloseShare:
                    that.share().close();
                    break;
            }

            // 加载完成后才可触发事件
            if (!that.#loadEnd) return;

            switch (shareType) {
                // 开启批注
                case STEnum.OpenComment:
                    that.#___storage_beShare.openComment();
                    break;
                // 关闭批注
                case STEnum.CloseComment:
                    that.#___storage_beShare.closeComment();
                    break;
                // 清除当前页数据
                case STEnum.Comment_Clear:
                    that.#___storage_beShare.clear();
                    break;
                // 批注
                case STEnum.COMMENT:
                    that.#___storage_beShare.comment(_data);
                    break;
                // 滚动
                case STEnum.SCROLL_PAGE:
                    that.#___storage_beShare.scroll(_data);
                    break;
                case STEnum.SaveComment:
                    break;
                // 取消保存
                case STEnum.Comment_CancelSave:
                    that.#___storage_beShare.cancelSave();
                    break;
                // 跳至对应页
                case STEnum.Goto_PageNum:
                    // 涉及旋转参数修改
                    that.#___storage_beShare.rotate(_data);
                    that.#___storage_beShare.gotoPage(_data.page.pageNum);
                    break;
                // 批注移动
                case STEnum.Comment_Move:
                    that.#___storage_beShare.commentMove(_data);
                    break;
                // 单页/连页切换
                case STEnum.ViewMode:
                    that.#___storage_beShare.viewMode(_data);
                    break;
                // 旋转角度
                case STEnum.Rotate_Page:
                    // that.#___storage_beShare.rotate(_data);
                    that.#___storage_beShare.scroll(_data);
                    break;

            }
        } else {
            throw "无数据！"
        }

        return that.#___storage_beShare;
    }


    // 加载协同批注人员
    loadAsyncColorPeople(peopleList) {
        var that = this;
        var html = function (peoplename, backgroundColor, index, id) {
            backgroundColor = backgroundColor || '';
            peoplename = peoplename || '';
            var ht = "";
            //取消激活已被取消查看的人员
            if (that.blackAndWhiteList.cancelUserId.indexOf(id) != -1) {
                ht = "<div class='peoples' title='" + peoplename + "' userid='" + id + "'>"
            } else {
                ht = "<div class='peoples active' title='" + peoplename + "' userid='" + id + "'>"
            }
            ht += "	<i style='background-image:linear-gradient(to right,#fff, " + backgroundColor + ")'></i>"
            ht += "	<div class='toolIcon'>"
            ht += "		<p class='shape' style='background-color:" + backgroundColor + "'></p>"
            ht += "		<span class='name'>" + peoplename + "</span>"
            ht += "	</div>"
            ht += "</div>"
            return ht;
        }

        peopleList = peopleList || [];
        var htmlStr = '';
        $.each(peopleList, function (index, people) {
            htmlStr += html(people.name, people.color, index, people.id)
        })
        $(this._config.container.people).html(htmlStr).show();

        // 同步人员列表点击事件 事件委托
        $(this._config.container.people).find(".peoples").unbind().on("click", function (event) {
            $(this).toggleClass('active');

            // 取消该人员批注信息
            that.blackAndWhiteList.cancelUserId = [];
            $(that._config.container.people).children().each(function (i, item) {
                if (!$(item).hasClass('active')) {
                    that.blackAndWhiteList.cancelUserId.push($(item).attr('userid'));
                }
            });
            // 更新限制查看批注人员
            that.comment().setCancelUserId(that.blackAndWhiteList);

        })

    }

    /**
     * 滚动到指定页的指定位置
     * @param {*} _page_pst 
     */
    scrollTo(_page_pst = {
        pageNum: -1,
        pageTop: 0,
        scale: 1,
        pageRatios: 0
    }, _isAnimate) {
        var that = this;

        var __page = that._getPage(_page_pst.pageNum);
        if (__page) {
            var _page_top = 0;

            //按照缩放比例计算当前的TOP值 协同时，比例不同时，需要重新计算
            var _share_page_top = _page_pst.pageTop * (that.scale / _page_pst.scale);//_page_pst.pageTop * (__page.scale / _page_pst.scale);
            //获取当前页相对于父容器的高度
            var _page_rel_parent_top = __page._getPstByParent();

            var _v0 = that.#_fileHeight - _page_rel_parent_top - _share_page_top;
            var _v1;
            var _v2;

            let __markPos = that.#_temp.line.markPos;

            //根據當前頁面的基準綫情況來計算頁TOP值
            if (that.fH > that.pH * 2) {
                if ((_page_rel_parent_top + _share_page_top) <= __markPos * 2) {
                    // 头部
                    _page_top = (_page_rel_parent_top + _share_page_top) / 2;
                } else if (_v0 < __markPos * 2) {
                    // 底部
                    _v1 = __markPos * 2 - _v0;
                    _v2 = _page_rel_parent_top + _share_page_top - _v1;
                    _page_top = _v2 + _v1 / 2;

                    _page_top -= __markPos;
                } else {
                    // 中间
                    _page_top = _page_rel_parent_top + _share_page_top - __markPos;
                }
            }
            else if (that.fH > that.pH) {
                _page_top = _page_pst.pageRatios * (that.fH - that.pH) / 100;
            }
            else {
                // 不存在有滚动的情況
                return;
            }

            that._locate_Page_Pst_Top(_page_top, _isAnimate);
        }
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

// PAGE VIEW 页面对象
class PageView {
    constructor(
        _viewer
        , _pageRendering
        , _pageNumber
        , _defaultSize
        , _scale
        , _rotate
        , _comment = {
            //批注对象
            obj: null,
            //是否显示批注对象
            isShow: true,
            //是否开启批注
            isComment: false,
            //是否已重新绘制
            isDraw: false,
            //是否有笔
            hasPen: false,
            //canvas初始快照数据
            snapshot: null,
            //Shapes原始数据
            commetShapes: "",
            //临时绘制数据
            tempShapes: [],
            //批注参数
            tool: {
                tool: toolsEnum.Pen,
                color: "#131416",
                stroke: 3
            }
        }, _action = {
            //开启分享数据回调
            isShare: false,
        }) {

        this.pageRendering = _pageRendering || function () {
            return Promise.resolve(_ui_utils.getPageDefaultImg());
        }

        this.id = "";
        this.viewer = _viewer;
        this.pageNumber = _pageNumber; // 0-based
        this.size = _defaultSize;
        this.rotate = _rotate ?? 0;
        // 记录页旋转角度，用于判断是否需要保存
        this.isNewRotate = false;
        // 批注的旋转角度
        this.commentRotate = null;

        //批注
        this._comment = Object.assign({
            //批注对象
            obj: null,
            //是否显示批注对象
            isShow: true,
            //是否开启批注
            isComment: false,
            //是否已重新绘制
            isDraw: false,
            //canvas初始快照数据
            snapshot: null,
            //Shapes原始数据
            commetShapes: [],
            //临时绘制数据
            tempShapes: [],
            //批注参数
            tool: {
                tool: "Pencil",
                color: "#131416",
                stroke: 3
            }
        }, _comment);

        //操作
        this._action = _action;

        this.scale = _scale;
        this._margin = {
            top: 5,
            bottom: 5
        };

        // 存储当前使用的数据，为避免重复绘制
        this._tempData = {
            scale: 0,
            rotate: -1
        }


        this.rootNode = document.createElement("div");
        // this.rootNode.id = "page" + (_pageNumber + 1);
        this.rootNode.className = "page" + _pageNumber;
        // this.rootNode.style.marginTop = formatNumber(this._margin.top * this.scale) + "px";
        // this.rootNode.style.marginBottom = formatNumber(this._margin.bottom * this.scale) + "px";
        this.rootNode.page = this;

        // this.pageNode = document.createElement("div");
        // this.rootNode.appendChild(this.pageNode);

        // this.pageEle = new Image();
        // this.pageNode.appendChild(this.pageEle);

        this._updateSize();
    }

    _updateSize() {
        var that = this;

        //调整批注画布大小
        if (that._comment.obj) {
            that._reset_comment_size_rotate();
        }

        let _width = this.size.width * this.scale;
        let _height = this.size.height * this.scale;
        let _ratio = this.viewer._pdfSize.width / this.size.width;

        if (that.rotate % 180 == 90) {
            let temp = _width;
            _width = _height;
            _height = temp;
            _ratio = this.viewer._pdfSize.width / this.size.height;
        }

        this.rootNode.style.width = _width * _ratio + "px";
        this.rootNode.style.height = _height * _ratio + "px";

        // this.pageNode.style.width = this.size.width + "px";
        // this.pageNode.style.height = this.size.height + "px";

        if (this.pageEle) {
            this.pageEle.width = _width * _ratio + 0.5;
            this.pageEle.height = _height * _ratio + 0.5;
        }
        this.rootNode.style.marginTop = formatNumber(this._margin.top * this.scale) + "px";
        this.rootNode.style.marginBottom = formatNumber(this._margin.bottom * this.scale) + "px";
    }

    #_isShowPage = false;
    _show(_comment) {
        var that = this;
        //批注参数
        if (_comment) {
            that._comment = Object.assign(that._comment, _comment);
        }

        if (this._tempData.scale !== this.scale || this._tempData.rotate !== this.rotate) {

            this._tempData.scale = this.scale;
            this._tempData.rotate = this.rotate;

            //页面未呈现的情况下将渲染页面
            if (that.#_drawTaskItem) {
                //重复显示的时候将中止上一次渲染
                that.#_drawTaskItem.remove();
                that.#_drawTaskItem = null;
            }

            that.#_drawTaskItem = that.rendering();
            that.#_drawTaskItem
                .execCtr
                .promise
                .then(function (__page_data) {
                    if (__page_data) {
                        //如果任务对象不存在本次生成将无效
                        // if (that.#_drawTaskItem) {
                        if (__page_data.scale == that.scale && __page_data.rotate == that.rotate) {
                            that.#_isShowPage = true;
                            that._writer(__page_data);
                            that.#_drawTaskItem = null;

                            that._writer_comment();
                        }
                        else {
                            //页面生成后发现与当前的比例不一致，将重新进行生成；
                            //解决快速多次缩放的场景；
                            that._show();
                        }
                        // }
                    }
                }).catch(function () {
                    //报错了，也得清除
                    that.#_drawTaskItem = null;
                })
        }
    }

    /**
     * 页内容呈现
     * @param {页数据} __page_data 
     */
    _writer(__page_data) {
        var that = this;

        if (__page_data) {
            // 插入容器DOM
            if (!this.pageEle) {
                this.pageNode = document.createElement("div");
                this.rootNode.appendChild(this.pageNode);

                this.pageEle = new Image();
                this.pageNode.appendChild(this.pageEle);
            }

            that.size = __page_data.size;
            that.pageEle.scale = __page_data.scale;
            that.pageEle.src = __page_data.src;
            that._updateSize();

            // 单页跳页时，不同页宽时，未取过当前页的宽度，以现大小与窗口不一样时，重置大小(没有使用双指缩放时有效)
            if (that.viewer._config.singleView && !that.viewer._config.isSingleFlip && !that.viewer.singleViewTouchZoom) {
                if (that.pageEle.rotate != __page_data.rotate) {
                    console.log("重置大小");
                    that.trigger("onPageViewReload", { pageNum: that.pageNumber });
                }
            }
            // 页面旋转时，重新生成后，重新缩放大小
            else if (that.pageEle.rotate >= 0 && that.pageEle.rotate != __page_data.rotate) {

                // 连页模式下，需要重新定位
                if (!that.viewer._config.singleView && that.#_isRotate) {
                    // 缩放后重置滚动到当前页
                    that.trigger("onResetPageNum", { pageNum: that.pageNumber });
                    console.log("旋转了重定位");
                }
                // 非动画单页情况下
                if (!that.viewer._config.isSingleFlip) {
                    // 居中定位
                    that.trigger("onViewZoom", { pageNum: that.pageNumber });
                }
                // 旋转完成
                that.#_isRotate = false;
            }
            that.pageEle.rotate = __page_data.rotate;
            that.viewer.pages[that.pageNumber].rotate = __page_data.rotate;

            this.trigger("onPageSizeChange", { pageNum: that.pageNumber });
        }
    }

    /**
     * 呈现批注数据
     */
    _writer_comment() {
        var that = this;

        if (that._comment.isShow || that._comment.isComment) {
            if (that._comment.obj) {
                console.log("批注数据旋转")
                that._reset_comment_size_rotate();
            }
            else {
                that._createComment();
            }
        }
    }

    // 重置画布大小角度
    _reset_comment_size_rotate() {
        var that = this;

        // 确保要旋转的角度在0~359之间
        let rotateTemp = (that.rotate - that.commentRotate) % 360;
        if (rotateTemp < 0) {
            rotateTemp = 360 + rotateTemp;
        }

        let _ratio = 1;
        let _newR = true;
        let _oldR = true;
        if (that.rotate % 180 == 90) {
            _newR = false;
        }
        if (that.commentRotate % 180 == 90) {
            _oldR = false;
        }
        // 原角度和旋转角度都是同一方向时
        if (_newR) {
            _ratio = that.viewer._pdfSize.width / that.size.width;
        }
        else {
            _ratio = that.viewer._pdfSize.width / that.size.height;
        }

        // 旋转的中心点
        let rotatedPos = {
            x: this.size.height / 2,
            y: this.size.width / 2
        }
        if (_oldR) {
            rotatedPos = {
                x: this.size.width / 2,
                y: this.size.height / 2
            }
        }

        let _width = that.size.width * that.scale;
        let _height = that.size.height * that.scale;
        if (!_newR) {
            let temp = _width;
            _width = _height;
            _height = temp;
        }

        // // 在未开启批注状态下，旋转时，更新批注数据
        // if (!that._comment.isComment && rotateTemp != 0 && that._comment.obj) {
        //     console.log("保存批注旋转内容")
        //     // 临时保存旋转后转换的批注数据，用于二次显示时的重绘
        //     that._comment.commetShapes = that._comment.obj.saveCommentData();
        // }
        that._comment.obj.changeDrawArea(that.scale * _ratio, _width * _ratio, _height * _ratio, rotateTemp, rotatedPos);
        // 记录批注的旋转角度
        that.commentRotate = that.rotate;
    }

    #_drawTaskItem;
    /**
     * 读取文件页-图片
     * @param {*} pageNumber 
     * @returns 
     */
    rendering() {
        var that = this;

        if (this.#_drawTaskItem) {
            //如果原先存在渲染事务，那么就先移除。
            this.#_drawTaskItem.remove();
            this.#_drawTaskItem = null;
        }

        return that.pageRendering(that.pageNumber);
    }

    // 隐藏，销毁
    _hide() {

        if (this.#_drawTaskItem) {
            //有渲染的任务，将被移除。
            this.#_drawTaskItem.remove();
            this.#_drawTaskItem = null;
        }

        if (this.pageEle && this.pageEle.parentElement) {
            this.pageEle.parentElement.remove();
            this.pageEle.scale = "";
            this.pageEle.rotate = "";
            this.pageEle.src = "";
            this.pageEle = null;
        }

        this._tempData = {
            scale: 0,
            rotate: -1
        }

        this.#_isShowPage = false;
        this.#_isRotate = false;

        //关闭拆除批注对象
        this._closeComment();
    }

    /**
     * 获取页面的相对位置
     * @returns 
     */
    _getRelativePst() {
        var _p = $(this.rootNode);
        var _p_top = _p.offset().top - this._margin.top;
        var _p_bottom = _p_top + _p.height() + this._margin.bottom;

        return {
            top: _p_top,
            bottom: _p_bottom
        };
    }

    _getPstByParent() {
        return this.rootNode.offsetTop - this._margin.top;
    }

    #__onDrawing = null;
    #__onDrawClear = null;
    _createComment() {
        var that = this;

        if (!(that._comment.obj && that._comment.obj.id)) {
            // var _strokeWidth = that._comment.tool.tool == "Eraser" ? that._comment.tool.stroke * 8 : that._comment.tool.stroke;
            // that._comment.obj = new CanvasSketchpad(that.rootNode, {
            //     snapshot: null,
            //     organizer: "",
            //     scale: this.scale,
            //     defaultStrokeWidth: _strokeWidth,
            //     primaryColor: that._comment.tool.color,
            //     toolName: that._comment.tool.tool,
            //     isComment: that._comment.isComment
            // });
            var canvasDiv = document.createElement('canvas');
            canvasDiv.id = that.viewer.fuid + "_" + that.id;
            canvasDiv.width = formatNumber($(that.rootNode).width());
            canvasDiv.height = formatNumber($(that.rootNode).height());
            that.rootNode.appendChild(canvasDiv);

            that._comment.obj = new canvasFabric(canvasDiv.id, {
                width: formatNumber($(that.rootNode).width()),
                height: formatNumber($(that.rootNode).height()),
                id: that.id,
                userId: that.viewer.userId,
                isComment: that._comment.isComment,
                drawWidth: that._comment.tool.stroke || 10,
                color: that._comment.tool.color || '#BADA55',
                fontSize: that._comment.tool.fontSize || '20',
                fontFamily: that._comment.tool.fontFamily || '黑体',
                toolName: that._comment.tool.tool,
                scale: that.scale,
                rotate: that.rotate,
                shareStatus: that._action,
                blackUserList: that.viewer.blackAndWhiteList.cancelUserId || [],
                isDraw: that._comment.isDraw,
                isSeparByPencil: that._comment.hasPen,
                // 使用过程中，检测到用笔进行了操作
                checkedPen: function () {
                    that.trigger("checkedPen");
                },
                // 落笔展开批注工具栏功能
                openMarktoolFun: that.viewer.openMarktoolFun,
                // 命令发送
                shareComm: function (_shareType, _shareData) {
                    that.trigger("shapeChange", { type: _shareType, data: _shareData, page: that.pageNumber });
                }

            })
            that._comment.obj.changeTools(that._comment.tool.tool);

            // 发现有上次销毁时保存的数据，进行重绘
            if (that._comment.commetShapes) {
                //加载Shapes免去数据转换
                // that._comment.obj.loadShapes(that._comment.commetShapes);
                that._comment.obj.initData(that._comment.commetShapes);
                console.log("加载批注数据", that.pageNumber)
                // 矫正批注数据 没有需要被协同时的矫正
                if (typeof that.commentRotate != 'number') {
                    that.commentRotate = that.rotate ?? 0;
                }
                that._reset_comment_size_rotate();

                // 检测离线时临时保存的批注数据
                if (that._comment.commetShapes) {
                    try {
                        that._comment.commetShapes = JSON.parse(that._comment.commetShapes);
                    }
                    catch (e) {
                        console.log("不用解析")
                    }
                    if (that._comment.commetShapes.objects && that._comment.commetShapes.objects.length > 0) {
                        let _isNew = false;
                        for (let i = 0; i < that._comment.commetShapes.objects.length; i++) {
                            if (that._comment.commetShapes.objects[i].isNew) {
                                _isNew = true;
                                break;
                            }
                        }
                        if (_isNew) {
                            that._comment.isDraw = true;
                        }
                    }
                }

                // } else if (that._comment.snapshot) {
                //     //常用于初始加载页面时
                //     that._comment.obj.loadSnapshot(that._comment.snapshot);
            }
            //加载临时数据，被协同时的，临时数据
            that._loadTempShapeData();

            this.#__onDrawing = that._comment.obj.on("drawing", function (_tool) {
                that._comment.isDraw = true;
                that.trigger("onThumbnail", { pageNum: that.pageNumber });
            });
            this.#__onDrawClear = that._comment.obj.on("drawClear", function (_tool) {
                that._comment.isDraw = false;
                that.trigger("onThumbnail", { pageNum: that.pageNumber });
            });
            /************************************************************************************************* */
        }
        // else {
        //     that._comment.obj.redraw();
        // }

        if (that._action.isShare) {
            that._bindDrawDataChange();
        }
    }

    _drawCanvasData(_command) {
        var that = this;
        that._comment.isDraw = true;

        if (_command && _command.length > 0) {
            if (that._comment.isComment && that._comment.obj) {
                _command.forEach((__shape) => {
                    that._comment.obj.trigger("beSharedDraw", __shape);
                });
            } else {
                _command.forEach((__shape) => {
                    //未开启CANVAS情况下保存为临时数据
                    that._saveTempShapeData(__shape);
                });
            }
        }

    }

    // 保存临时数据
    _saveTempShapeData(_shapeData) {
        var that = this;
        if (_shapeData) {
            var _shape;
            for (var i = that._comment.tempShapes.length - 1; i >= 0; i--) {
                if (that._comment.tempShapes[i].id == _shapeData.id) {
                    _shape = that._comment.tempShapes[i];
                }
            }

            if (_shapeData.status == shapeStatusEnum.Normal) {
                switch (_shapeData.className) {
                    case "Pencil":
                    case "Eraser":
                        {
                            if (_shape) {
                                _shape.points.concat(_shapeData)
                            } else {
                                _comment.tempShapes.push(_shapeData);
                            }
                        }
                        break;
                    default:
                        {
                            if (_shape) {
                                $.extend(_shape, _shapeData);
                            } else {
                                _comment.tempShapes.push(_shapeData);
                            }
                        }
                }
            } else {
                if (_shape) {
                    _comment.tempShapes.splice(_shape, 1);
                }
            }
        }
    }

    #___storage_comment;
    /**
     * 文件页批注
     */
    comment() {
        var that = this;
        that.#___storage_comment = that.___storage_comment || {
            open: function () {
                that._comment.isComment = true;
                if (that._comment.obj)
                    // that._comment.obj.openComment();
                    that._comment.obj.setComment(true);
                if (that._action.isShare)
                    that._bindDrawDataChange();
            },
            close: function () {
                that._comment.isComment = false;
                if (that._comment.obj)
                    // that._comment.obj.closeComment();
                    that._comment.obj.setComment(false);
                that._unbindDrawDataChange();
            },
            // 电磁笔的连接状态变更
            changePenStatus: function (_hasPen) {
                that._comment.hasPen = _hasPen || false;
                if (that._comment.obj) {
                    // that._comment.obj.changeTools(that._comment.tool.tool);
                    that._comment.obj.isSeparByPencil = _hasPen;
                }
            },
            setTool: function (_toolName) {
                if (_toolName != that._comment.tool.tool) {
                    that._comment.tool.tool = _toolName || toolsEnum.Pen;
                    if (that._comment.obj) {
                        // that._comment.obj.setTool(that._comment.tool.tool);
                        that._comment.obj.changeTools(that._comment.tool.tool);
                        // if (that._comment.tool.tool == "Eraser") {
                        //     that._comment.obj.trigger('setStrokeWidth', that._comment.tool.stroke * 6);
                        // }
                    }
                }
            },
            setStrokeWidth: function (_size) {
                if (_size != that._comment.tool.stroke) {
                    that._comment.tool.stroke = _size || 6;
                    if (that._comment.obj) {
                        // if (that._comment.tool.tool == "Eraser") {
                        //     that._comment.obj.trigger('setStrokeWidth', that._comment.tool.stroke * 8);
                        // } else {
                        //     that._comment.obj.trigger('setStrokeWidth', that._comment.tool.stroke);
                        // }
                        that._comment.obj.setDrawWidth(_size);
                    }
                }
            },
            setColor: function (_color) {
                if (_color != that._comment.tool.color) {
                    that._comment.tool.color = _color || "#000";
                    if (that._comment.obj) {
                        // that._comment.obj.setColor("primary", that._comment.tool.color);
                        that._comment.obj.setColor(_color);
                    }
                }
            },
            setFontFamily: function (_fontFamily) {
                if (_fontFamily != that._comment.tool.fontFamily) {
                    that._comment.tool.fontFamily = _fontFamily || "黑体";
                    if (that._comment.obj) {
                        that._comment.obj.setfontFamily(_fontFamily);
                    }
                }
            },
            setFontSize: function (_fontSize) {
                if (_fontSize != that._comment.tool.fontSize) {
                    that._comment.tool.fontSize = _fontSize || "20";
                    if (that._comment.obj) {
                        that._comment.obj.setfontSize(_fontSize);
                    }
                }
            },
            destroy: function () {
                if (that._comment.obj) {
                    that._comment.obj.disposeAll();
                }
            },
            clearCanvas: function () {
                if (that._comment.obj) {
                    that._comment.obj.clearCanvas();
                }
            },
            clearDoubleDraw: function (e) {
                if (that._comment.obj) {
                    that._comment.obj.clearDoubleDraw(e);
                }
            }

        };

        return that.#___storage_comment;
    }


    #___storage_share;
    /**
     * 分享操作
     */
    share() {
        var that = this;
        that.#___storage_share = that.#___storage_share || {
            open() {
                that._action.isShare = true;
                that._bindDrawDataChange();
            },
            close() {
                that._action.isShare = false;
                that._unbindDrawDataChange();
            }
        };

        return that.#___storage_share;
    }

    /**
     * 改变页比例
     * @param {*} _now_scale 
     */
    changeScale(_now_scale) {
        var that = this;
        if (_now_scale && that.scale != _now_scale) {
            this.scale = _now_scale;
            that._updateSize();

            if (that.#_isShowPage) {
                console.log("改变页比例", that.pageNumber)
                that._show();
            }
        }
    }

    // 记录是否进行了旋转，用于判旋转后，是否需要重新定位
    #_isRotate = false;
    /**
     * 改变角度
     */
    rotateView() {
        var that = this;
        that.rotate = that.rotate ?? 0;
        that.rotate += 90;
        if (that.rotate >= 360) {
            that.rotate = 0;
        }
        that.#_isRotate = true;
        that.viewer.pages[that.pageNumber].rotate = that.rotate;
        // 标记页旋转，用于保存时判断依据
        that.isNewRotate = true;

        // 计算大小
        that.trigger("onPageSizeCalc", { pageNum: that.pageNumber });

        if (that.viewer._config.singleView && that.viewer._config.isSingleFlip) {
            // 触发翻页完成事件
            $(that.viewer._config.container.page).turn('triggerTurned');
        } else {
            // 文件页重新生成
            that._show();
        }
    }

    #__onShapeChanage = null;
    _bindDrawDataChange() {
        var that = this;
        if (that._comment.isComment && that._action.isShare) {
            if (!this.#__onShapeChanage)
                this.#__onShapeChanage = that.on("shapeChange", function (_shape) {
                    that._dataShareCenter(_shape);
                });
        }
    }

    _unbindDrawDataChange() {
        if (this.#__onShapeChanage) {
            this.#__onShapeChanage();
            this.#__onShapeChanage = null;
        }
    }


    // 发送的频率,计时器
    #__sendDataRAF;
    // 要发送的中间数据
    #__sendDatas = [];
    // 要发送的结尾数据
    #__sendEndData = null;
    /**
     * 批注数据处理，触发 onPageDrawData 事件
     * @param {*} _shape 
     */
    _dataShareCenter(_shape) {
        var that = this;

        if (_shape) {

            var _sd_shape = that.#__sendDatas;
            switch (_shape.data.type) {
                // 笔
                case toolsEnum.Pen:
                // 激光笔
                case toolsEnum.LaserPen: {
                    if (_shape.data.path) {
                        var pathObj = _shape.data.path;
                        _sd_shape = _sd_shape.splice(0, _sd_shape.length - 1).concat(pathObj);
                        that.#__sendDatas = _sd_shape;
                    }
                    else {
                        that.#__sendEndData = _shape;
                    }

                    if (!that.#__sendDataRAF) {
                        that.#__sendDataRAF = setTimeout(() => {
                            _shape.data.path = that.#__sendDatas;
                            that.trigger("onPageDrawData", _shape);
                            that.#__sendDatas = [];
                            that.#__sendDataRAF = null;
                            // 如果是结尾，补发一条，涉及ID变更
                            if (that.#__sendEndData) {
                                that.trigger("onPageDrawData", that.#__sendEndData);
                                that.#__sendEndData = null;
                            }
                        }, 45);
                    }

                }
                    break;
                default:
                    that.trigger("onPageDrawData", _shape);
                    break;
            }

        }
    }

    //关闭CANVAS - 页面离开可视范围
    _closeComment(_isTotally) {
        var that = this;
        that.#__onShapeChanage && that.#__onShapeChanage();
        that.#__onShapeChanage = null;

        that.#__onDrawing && that.#__onDrawing();
        that.#__onDrawing = null;

        that.#__onDrawClear && that.#__onDrawClear();
        that.#__onDrawClear = null;

        // 有批注对象隐藏时应该临时保存批注数据，用于二次显示时的重绘
        if (that._comment.obj) {
            // if (!_isTotally) {
            //     //获取批注Shapes集合，用于快速加载批注信息
            //     that._comment.commetShapes = that._comment.obj.getShapes();
            // }
            // that._comment.obj.teardown();
            // 有旋转或有批注时，保存批注数据
            if (that.isNewRotate || that._comment.isDraw) {
                // 临时保存隐藏页面的批注数据，用于二次显示时的重绘
                that._comment.commetShapes = that._comment.obj.saveCommentData();
            }

            that._comment.obj.disposeAll();
            that._comment.obj = null;
        }
    }

    //CANVAS加载临时数据
    _loadTempShapeData() {
        let that = this;
        if (that._comment.obj && that._comment.tempShapes.length > 0) {
            for (var i = 0; i < that._comment.tempShapes.length; i++) {
                that._comment.obj.trigger("beSharedDraw", that._comment.tempShapes[i]);
            }
            that._comment.tempShapes.length = 0;
        }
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

/**
 * 导航页
 */
class NavPageView {
    constructor(_pageRendering, _pageNumber, _defaultSize) {
        this.pageNumber = _pageNumber; // 0-based
        this.size = _defaultSize;

        this.pageRendering = _pageRendering || function () {
            return Promise.resolve(_ui_utils.getPageDefaultImg());
        }

        this.rootNode = window.document.createElement("div");
        this.rootNode.className = "navPage" + (this.pageNumber + 1);
        this.rootNode.setAttribute("data-num", this.pageNumber + 1);
        this.rootNode.page = this;

        this.pageEle = new Image();
        this.rootNode.appendChild(this.pageEle);

        this._updateSize();
    }

    _updateSize() {

        this.rootNode.style.width = this.size.width + "px";
        this.rootNode.style.height = this.size.height + "px";

        this.pageEle.width = this.size.width;
        this.pageEle.height = this.size.height;
    }

    #_isShowPage = false;
    _show() {
        var that = this;

        if (!this.#_isShowPage) {

            $(that.rootNode).bind("click", function () {
                that.trigger("selected", that.pageNumber);
            });

            if (that.#_drawTaskItem) {
                //重复显示的时候将中止上一次渲染
                that.#_drawTaskItem.remove();
                that.#_drawTaskItem = null;
            }


            that.#_drawTaskItem = that.rendering();
            that.#_drawTaskItem
                .execCtr
                .promise
                .then(function (__page_data) {
                    if (__page_data) {
                        //如果任务对象不存在本次生成将无效
                        if (that.#_drawTaskItem) {
                            that.#_isShowPage = true;

                            that._writer(__page_data);
                            that.#_drawTaskItem = null;

                            // $(that.rootNode).bind("click", function () {
                            //     that.trigger("selected", that.pageNumber);
                            // });
                        }
                    }
                }).catch(function () {
                    //报错了，也得清除
                    that.#_drawTaskItem = null;
                });
        }
    }

    /**
     * 页内容呈现
     * @param {页数据} __page_data 
     */
    _writer(__page_data) {
        var that = this;

        if (__page_data) {
            that.size = __page_data.size;

            // that.pageEle.scale = __page_data.scale;
            that._updateSize();
            if (that.pageEle?.src == '') {
                that.pageEle.src = __page_data.src;
            }
        }
    }


    #_drawTaskItem;
    /**
     * 读取文件页-图片
     * @param {*} pageNumber 
     * @returns 
     */
    rendering() {
        var that = this;

        if (this.#_drawTaskItem) {
            //如果原先存在渲染事务，那么就先移除。
            this.#_drawTaskItem.remove();
            this.#_drawTaskItem = null;
        }
        return that.pageRendering(that.pageNumber);
    }

    _hide() {
        var that = this;
        if (this.#_drawTaskItem) {
            //有渲染的任务，将被移除。
            this.#_drawTaskItem.remove();
            this.#_drawTaskItem = null;
        }

        if (this.#_isShowPage) {
            $(that.rootNode).unbind("click");
            // this.pageEle.src = "";

            this.#_isShowPage = false;
        }
    }

    _close() {
        this._hide();
        this.rootNode.parentNode.removeChild(this.rootNode);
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

/**
 * 重复操作过滤器，在指定时间内触发RUN，将不做响应
 */
class RepeatedCallFilter {
    #_timeLimited = 0;

    /**
     * 
     * @param {时限} timeLimited 
     */
    constructor(timeLimited) {
        this.#_timeLimited = timeLimited;
    }

    #_update_timer = 0;
    /**
     * 执行方法
     * @param {执行的方法} _fun 
     */
    run(_fun) {
        if (this.#_update_timer) {
            clearTimeout(this.#_update_timer);
        }

        this.#_update_timer = setTimeout(((_that) => {
            return () => {
                if (_that.#_update_timer) {
                    clearTimeout(_that.#_update_timer);
                }
                _that.#_update_timer = 0;

                _fun();
            };
        })(this), this.#_timeLimited);
    }
}

/**
 * Capability---能力
 */
class PromiseCapability {
    #settled = false;

    constructor() {
        /**
         * @type {Promise<any>} The Promise object.
         */
        this.promise = new Promise((resolve, reject) => {
            /**
             * @type {function} Fulfills the Promise.
             */
            this.resolve = data => {
                this.#settled = true;
                resolve(data);
            };

            /**
             * @type {function} Rejects the Promise.
             */
            this.reject = reason => {
                this.#settled = true;
                reject(reason);
            };
        });
    }

    /**
     * @type {boolean} If the Promise has been fulfilled/rejected.  如果承诺已履行/被拒绝。
     */
    get settled() {
        return this.#settled;
    }
}


function ScrollObjcet(_container, _top, _isNow, _isPromptly) {
    this.status = true;
    this.container = _container;
    this.top = _top || -1;
    this.isNow = _isNow || false;
    this.isPromptly = _isPromptly || false;

    this._start = function () {
        var that = this;
        return new Promise(function (resolve, reject) {
            if (!that.isPromptly) {
                $(that.container).animate({
                    "scrollTop": that.top + "px"
                }, 180, function () {
                    resolve(true);
                });
            } else {
                $(that.container).scrollTop(that.top);
                resolve(true);
            }
        });
    }

    this._stop = function () {
        var that = this;
        that.status = false;

        return new Promise(function (resolve, reject) {
            if (!that.isPromptly) {
                $(that.container).stop();
                resolve(true);
            } else {
                resolve(true);
            }
        });
    }
}

function ScrollControler(_args) {
    var _self = this;

    var scrollVals = [];
    var _now_scroll = null;
    this.isRun = false;

    var _getSO = function () {
        var that = _self;

        if (scrollVals.length > 0) {
            var _f = _now_scroll = scrollVals[scrollVals.length - 1];
            scrollVals.length = 0;

            that.isRun = true;
            return _f._start().then(function () {
                return true;
            });
        } else {
            that.isRun = false;
            return Promise.resolve(false)
        }
    }

    var _run = function () {
        var that = _self;

        function __treat() {
            _getSO().then(function (_val) {
                if (_val) {
                    __treat();
                }
            });
        }

        if (!that.isRun) {
            __treat();
        }
    }

    var _add = function (_so) {
        var that = _self;
        if (_so) {
            if (_so.isNow) {
                if (that.isRun && _now_scroll) {
                    _now_scroll._stop();
                    that.isRun = false;
                }
                scrollVals.unshift(_so);
                _run();
            } else {
                if (that.isRun) {
                    scrollVals.push(_so);
                } else {
                    scrollVals.push(_so);
                    _run();
                }
            }
        }
    }

    this.setTop = function (_so) {
        var that = this;
        _add(_so);
    }
}


/**
 * 事件顺序处理器
 * 通过add方法添加可执行的方法，返回值必须是Promise对象；
 * 添加并返回任务对象 TaskItem，调用remove方法移除该任务对象，通过TaskItem.execCtr.promise 返回可执行方法的结果值；
 */
class TaskExecutor {
    constructor() { }

    //任务列表
    #_taskList = [];

    /**
     * 添加可执行的方法，并返回任务对象 TaskItem；
     * 调用remove方法移除该任务对象，通过TaskItem.execCtr.promise 返回可执行方法的结果值；
     * _ct 导入的执行方法；
     * priority 优先级 0~3 级别，3级最高；
     */
    add(_ct, priority) {
        var that = this;
        let _item = new TaskItem(_ct);
        //优先级1作为任务的默认初始等级
        _item.priority = (priority != null ? priority : 1);

        if (that.#_taskList.length == 0) {
            that.#_taskList.push(_item);
            that._treat();
        } else {
            var insertIndex = that.#_taskList.length;
            for (var i = 0; i < that.#_taskList.length; i++) {
                let ___taskItem = that.#_taskList[i];
                if (___taskItem.priority < _item.priority) {
                    insertIndex = i;
                }
            }

            //将任务插入到同级别的末尾，形成有序队列，高级别的前面
            that.#_taskList.splice(insertIndex, 0, _item);
        }

        //将任务对象从集合中移除
        _item.remove = function () {
            if (!this.status) {
                //未进入执行状态的对象才能被移除
                that._remove(this);
                return true;
            }
            else {
                this.stop();
                return false;
            }
        };

        return _item;
    };

    _treat() {
        var that = this;
        let _task_item = that._get();

        if (_task_item) {
            _task_item
                .exec()
                .then(function (_val) {
                    that._remove(_task_item);

                    that.trigger("onProcess", _val);
                    if (that.#_taskList.length == 0) {
                        that.trigger("onEnd", _val);
                    }

                    that._treat();
                })
                .catch(function () {
                    that._remove(_task_item);
                    that._treat();
                })
        }
    }

    _remove(_task_item) {
        var that = this;
        var _index = that.#_taskList.indexOf(_task_item);
        if (_index >= 0) {
            _task_item.stop()
            that.#_taskList.splice(_index, 1);
        }
    }

    /**
     * 获取待执行的任务
     */
    _get() {
        let that = this;
        let _task;

        if (that.#_taskList.length > 0) {
            _task = that.#_taskList[0];
        }

        return _task;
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

/**
 * 任务项
 */
class TaskItem {
    #task;
    /**
     * 初始化构造函数，传入执行的方法
     * @param {当前任务执行的方法，方法返回Promise对象} _fun 
     */
    constructor(_fun) {
        this.#task = _fun;
        //方法执行结果返回对象  execCtr.promise
        this.execCtr = new PromiseCapability();
        this.status = false;
    }

    /**
     * 执行方法
     * @returns 返回方法执行的结果
     */
    exec() {
        var that = this;
        if (this.#task) {
            that.status = true;
            return this.#task().then(function (_val) {
                that.execCtr.resolve(_val);

                return _val;
            }).catch(function (_err) {
                that.execCtr.reject(_err);

                return _err;
            });
        }
        else {
            this.execCtr.reject("执行任务不存在！");
            return Promise.reject("执行任务不存在！");
        }
    }

    stop() {
        if (this.status) {
            this.status = false;
        }
    }
}


// 舍小数位
var formatNumber = function (_number) {
    var lenTemp = 100;
    return parseInt(_number * lenTemp) / lenTemp;
}
//公共参数
var _ui_utils = {
    //全部默认缩放比例
    DEFAULT_SCALE: 1,
    //默认页图片
    DEFAULT_PAGE_IMAGE: "", //"default.jpg",
    //默认缩略图
    DEFAULT_Thumbnail_IMAGE: "", //"default_t.png",
    CSS_UNITS: 96.0 / 72.0,
    //缩略图的默认宽度
    THUMBNAIL_WIDTH: 99.2,
    // 未加载页面时的页码显示大小及偏移量
    PAGESIZE: 40,
    creatPageDiv: function (_paras) {
        var div1 = window.document.createElement("div");
        div1.className = "slide slide" + _paras.id + "";
        div1.style.zIndex = _paras.id - 1;
        div1.style.marginTop = (_paras.margin.top - _paras.margin.btop) + "px";
        div1.style.marginBottom = _paras.margin.bottom + "px";

        var divTag = window.document.createElement("div");
        divTag.className = "slideTag";
        divTag.setAttribute("data-num", _paras.id);
        divTag.style.opacity = 1;
        divTag.style.zIndex = _paras.id;

        var divTagI = window.document.createElement("i");
        divTagI.innerHTML = _paras.id;
        divTag.appendChild(divTagI);

        var div2 = window.document.createElement("div");
        div2.style.width = _paras.width + "px";
        div2.style.height = _paras.height + "px";
        div1.appendChild(div2);

        return {
            tagdiv: divTag,
            element: div1,
            container: div2
        };
    },
    creatThumbnailDiv: function (_pageID, _pageNUm, _viewport) {
        var div = window.document.createElement("div");
        div.setAttribute("data-num", _pageNUm);

        var defaultImg = window.document.createElement("img");
        defaultImg.width = _viewport.width;
        defaultImg.height = _viewport.height;
        defaultImg.src = _ui_utils.DEFAULT_Thumbnail_IMAGE;

        div.appendChild(defaultImg);

        return div;
    },
    createImg: function (_img_src) {
        var __img = window.document.createElement("img");
        __img.src = _img_src || _ui_utils.DEFAULT_PAGE_IMAGE;
        $(__img).css("width", '100%');

        return __img;
    },
    _pageDefaultImg: null,
    //获取页默认图片
    getPageDefaultImg: function () {
        if (!this._pageDefaultImg) {
            this._pageDefaultImg = window.document.createElement("img");
            this._pageDefaultImg.src = _ui_utils.DEFAULT_PAGE_IMAGE;
        }

        return this._pageDefaultImg;
    },
    _navPageDefaultImg: null,
    getNavPageDefaultImg: function () {
        if (!this._navPageDefaultImg) {
            this._navPageDefaultImg = window.document.createElement("img");
            this._navPageDefaultImg.src = _ui_utils.DEFAULT_Thumbnail_IMAGE;
        }

        return this._navPageDefaultImg;
    },
    requestAnimationFrame: function (f) {
        if (window.webkitRequestAnimationFrame) {
            return window.webkitRequestAnimationFrame(f);
        }
        if (window.requestAnimationFrame) {
            return window.requestAnimationFrame(f);
        }
        if (window.mozRequestAnimationFrame) {
            return window.mozRequestAnimationFrame(f);
        }
        return setTimeout(f, 30);
    },
    /**
     * 压缩 pako 
     * */
    zip: function (str) {
        return btoa(pako.gzip(encodeURIComponent(str), { to: 'string' }));
    },
    /**
     * 解压 pako
     */
    unzip: function (b64Data) {
        const strData = atob(b64Data);
        const charData = strData.split('').map(function (x) {
            return x.charCodeAt(0);
        });
        const binData = new Uint8Array(charData);
        const data = pako.inflate(binData);
        const array = new Uint16Array(data);
        let result = '';
        let i = 0;
        const maxRange = 8 * 1024;
        for (i = 0; i < array.length / maxRange; i++) {
            result += String.fromCharCode.apply(null, array.slice(i * maxRange, (i + 1) * maxRange));
        }
        result += String.fromCharCode.apply(null, array.slice(i * maxRange));
        return decodeURIComponent(result);
    }
}

//页内部元素枚举
var PAGE_ELEMENT_ENUM = {

    IMAGE: 1,
    COMMENT: 2,
    ALL: 3,
}

var shapeStatusEnum = {
    Normal: 1,
    DEL: 8
};

/**绘制状态 */
var drawStateEnum = {
    NUL: 0,
    START: 1,
    PROCESSING: 2,
    END: 3
}

/**
 * 文件查看加载模式
 */
var LoadingMethodEnum = {
    NUL: 0,
    PDF: 1,
    IMG: 2
}

export default PdfViewer;