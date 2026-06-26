let _dmApi, _dmWebsocket, _dmStore;

!(function ($, window) {
    'use strict';

    function BlankViewer(args) {
        args = args || {};

        var self = this;
        var _events = args.events || {};

        /**配置 */
        this.config = {
            /**容器 */
            container: {
                page: args.container
            },
            /**文件数据 */
            file: {
                data: args.file.data,
                type: args.file.type,
                /*  文件页数据：
                    [
                        {
                            id: "1",
                            pageNum: 1,
                            drawData: ""
                        }
                    ]
                */
                pages: args.pages || [],
                viewport: {},
                /** PDF文件总页 */
                numPages: 0,
                /** 当前页 */
                pageNumber: 1
            },
            /**页面参数 */
            page: {
                /** 页面宽度 */
                pageWidth: 0,
                /** 页面显示区域的高度 */
                showHeight: 0,
                /** 页面内容的高度 */
                fileHeight: 0,
                /** 是否自己滚动 */
                isSelfScroll: false,
                /*开启批注 */
                isComment: false,
                /** 开启分享 */
                isShare: false,
                /** 被分享 */
                isBeShare: false,
                /** 分享者信息 */
                sharer: {
                    user: 0,
                    name: "",
                    target: 0,
                    status: false
                }
            },
            /** 触发事件 */
            events: {
                navPageSelectEvent: _events.navPageSelectEvent || (function (_that) {
                    return function () {
                        var _navPage = this;

                        _that.config.page.isSelfScroll = true;
                        _locate_ToPage(_navPage.pageNum, true);
                    }
                })(self),
                onLoad: _events.onLoad || null,
                showScale: _events.showScale || null,
                commentAction: _events.commentAction || null,
                beShareAction: _events.beShareAction || null
            },
            /**CANVAS参数 */
            canvasArgs: $.extend({
                tool: "Pencil",
                color: "#131416",
                stroke: 3,
                fontFamily: "黑体",
                fontSize: 20
            }, args.canvasParas),
            /**当前业务数据 */
            currentInfo: $.extend({
                roomNo: "DEFAULT",
                meetingID: 0,
                datumID: 0,
                user: {
                    id: 0,
                    name: ""
                }
            }, args.currentInfo),
            /*协同批注 黑白名单*/
            blackUserList: []
        };
        /*文件ID*/
        this.id = args.id || Math.random();
        /*缩放比率*/
        this.scale = args.scale || 0;

        /**临时数据 */
        var _temp = {
            canvasReserves: {
                num: 1,
                cvs: []
            },
            /** 基础线（即离窗体顶部的高度） */
            line: {
                page: {
                    line: 0,
                    markPos: 0
                }
            },
            /** 当前显示的页面 */
            currentVisiblePages: [],
            listeners: Object.create(null),
            /** 可视区域高度变化 */
            observer: null
        };

        /** 页列表 */
        var _pageList = [];

        /** 清理数据 */
        this._unsubs = [];
        /*当前页*/
        this.currentPage = {
            index: -1,
            page: null
        };

        /** WEBSOCKET 通讯对象 */
        var _websocket = args.communication;

        var _scroll_rc = new RenderingControler();
        var _scroll_sc = new ScrollControler();

        /*文件初始化方法*/
        function _init() {
            var that = self;

            if (that.config.file.data != null) {
                _loadDocument();
            }
            else {
                console.log("图片数据不存在！")
            }

            /** 文件加载后是否批注过 */
            Object.defineProperty(self, 'isDraw', {
                get: function () {
                    var ___isDraw = false;
                    for (var i = 0; i < _pageList.length; i++) {
                        if (_pageList[i].isDraw) {
                            ___isDraw = true;
                            break;
                        }
                    }

                    return ___isDraw;
                }
            });

            /** 只读属性 - 批注开启状态 */
            Object.defineProperty(self, 'isComment', {
                get: function () {
                    return that.config.page.isComment;
                }
            });
        }

        /*文件页比率缩放*/
        function _renowPages() {
            if (_pageList) {
                for (var i = 0; i < _pageList.length; i++) {
                    i == 0 ? _pageList[i].changeScale(self.scale) : _pageList[i].changeScale(self.scale, _pageList[0].viewport);
                }
            }
        }

        function _stopCanvasCreator() {
            _temp.canvasReserves.cvs.forEach((_cvsItem) => {
                _cvsItem.stop();
            });
        }

        /*加载图片*/
        function _loadDocument() {
            var that = self;
            return new Promise(function (resolve, reject) {

                var imgT = new Image();
                imgT.src = that.config.file.data;
                imgT.onerror = function () {
                    reject();
                };
                imgT.onload = function () {

                    that.config.file.viewport.width = imgT.width;
                    that.config.file.viewport.height = imgT.height;
                    that.config.file.viewport.scale = 1;

                    that.config.container.page.appendChild(imgT);

                    that.config.file.numPages = 1;
                    that.config.file.pageNumber = 1;

                    that._unsubs.push(function (_img) {
                        return function () {
                            _img.remove();
                        };
                    }(imgT));

                    /** 获取每一页的真正高度、宽度 */
                    var _loop = function _loop(_pageNum) {

                        var viewport = that.config.file.viewport;

                        if (!(that.config.page.pageWidth && that.config.page.pageWidth > 600)) {
                            that.config.page.pageWidth = $(that.config.container.page).width();
                        }

                        var scale = that.config.page.pageWidth / viewport.width;

                        var _pv = new PDFPageView({
                            container: that.config.container.page,
                            id: _pageNum,
                            pageNum: _pageNum,
                            defaultViewPort: viewport,
                            scale: scale,
                            toolName: that.config.canvasArgs.tool,
                            color: that.config.canvasArgs.color,
                            size: that.config.canvasArgs.stroke,
                            fontSize: that.config.canvasArgs.fontSize,
                            fontFamily: that.config.canvasArgs.fontFamily,
                            fileId: that.id,
                            userId: that.config.currentInfo.user.id,
                            userName: that.config.currentInfo.user.name,
                            meetingID: that.config.currentInfo.meetingID,
                            shareStatus: that.config.page,
                            websocket: _websocket
                        });
                        _pageList.push(_pv);

                        if (_pageNum == that.config.file.numPages) {
                            resolve(true);

                            _writePage();

                            /*获取当前缩放比率*/
                            if (self.scale <= 0) {
                                self.scale = Number((that.config.page.pageWidth / that.config.file.viewport.width).toFixed(2));
                            }
                            /** 回显文件实际比率 */
                            that.config.events.showScale(self.scale);
                        }
                    };

                    for (var i = 1; i <= that.config.file.numPages; i++) {
                        /*TODO 获取每页的原始批注信息*/
                        _loop(i);
                    };

                };
            });
        }

        /** 输出文件页面 */
        function _writePage() {
            var that = self;

            _loadPage().then(function () {

                _treatBaseline();
                _autoTreatPage();

                that.onLoad();

            });

        }

        /**
         * 加载文件页
         */
        function _loadPage() {
            var that = self;
            return new Promise(function (resolve, reject) {
                /** 设置页批注初始数据 */
                for (var i = 0; i < that.config.file.pages.length; i++) {
                    (0, _pageList[that.config.file.pages[i].pageNum - 1]).initSnapshot = that.config.file.pages[i].drawData;
                }

                /** 文件内容页总高度 */
                that.config.page.fileHeight = that.config.container.page.scrollHeight;
                /** 文件页可视区域的高度 */
                that.config.page.showHeight = $(that.config.container.page).height();
                _temp.line.page.markPos = that.config.page.showHeight / 2;

                $(that.config.container.page).unbind("touchstart")
                    .bind("touchstart", function () {
                        that.config.page.isSelfScroll = true;
                    });

                $(that.config.container.page).unbind("mousewheel DOMMouseScroll").bind("mousewheel DOMMouseScroll", function () {
                    that.config.page.isSelfScroll = true;
                });

                $(that.config.container.page).parent().unbind("scroll")
                    .bind("scroll", function (e) {

                        if ($(this).is(':animated')) {
                            that.config.page.isSelfScroll = false;
                        }
                        /** 基准线位置处理 */
                        _treatBaseline();

                        if (rAF_file) {
                            return;
                        }

                        rAF_file = window.requestAnimationFrame(function () {
                            rAF_file = null;

                            if (that.config.page.isSelfScroll) {
                                /** 停止排队等待渲染的任务 */
                                _stopCanvasCreator();
                                if (that.config.page.isBeShare || that.config.page.isShare) {
                                    var _c_page = _getCurrentPage();
                                    that._share().scroll(_c_page);
                                }
                            }
                            _scroll_rc.addFun(function (resolve) {
                                _autoTreatPage().then(function () {
                                    resolve();
                                });
                            })
                        });
                    });

                that._unsubs.push((function (_that) {
                    return function () {
                        $(_that.config.container.page).unbind("touchstart");
                        $(_that.config.container.page).unbind("mousewheel DOMMouseScroll");
                        $(_that.config.container.page).parent().unbind("scroll");
                    }
                })(that));

                resolve(true);
            });

        }

        var rAF_file = null;
        /*文件页渲染*/
        function _autoTreatPage() {
            var that = self;
            var _cPage = _getCurrentPage();
            var _vPages = _getVisiblePages();

            var __pageParas = $.extend({
                "isComment": that.config.page.isComment
            }, that.config.canvasArgs);
            _cPage.page.writer(__pageParas);

            for (var i = 0; i < _vPages.length; i++) {
                var __vPage = _vPages[i].page;
                if (__vPage.id != _cPage.page.id) {
                    __vPage.writer(__pageParas);
                }
            }

            /** 清除不显示的界面 */
            var _invisiblePages = _getInvisiblePages(_temp.currentVisiblePages, _vPages);
            for (var i = 0; i < _invisiblePages.length; i++) {
                var __invisiblePage = _invisiblePages[i];
                __invisiblePage.closeCanvas();
            }

            _clearPages(_vPages);
            _temp.currentVisiblePages = _vPages;

            return Promise.resolve();
        }
        /*获取当前不可视范围页*/
        function _getInvisiblePages(_org_pages, _now_pages) {
            var _invisiblePages = [];
            _org_pages.forEach((_org_page) => {
                var ___have = false;
                for (var i = 0; i < _now_pages.length; i++) {
                    var _now_page = _now_pages[i].page;
                    if (_org_page.page.id == _now_page.id) {
                        ___have = true;
                        break;
                    }
                }
                if (!___have) {
                    _invisiblePages.push(_org_page.page);
                }
            });

            return _invisiblePages;
        }

        var _toBeClearedPages = [];
        /*清除不可见的页*/
        function _clearPages(_vis_pages) {
            var that = self;
            for (var i = _toBeClearedPages.length - 1; i >= 0; i--) {
                if (Math.abs(_toBeClearedPages[i].index - that.currentPage.index) > 2) {
                    _toBeClearedPages[i].page._clear_image();
                    _toBeClearedPages.splice(i, 1);
                }
            }

            if (_vis_pages && _vis_pages.length > 0) {
                _vis_pages.forEach((_v_p) => {
                    var _isHave = false;
                    for (var i = _toBeClearedPages.length - 1; i >= 0; i--) {
                        if (_toBeClearedPages[i].index == _v_p.index) {
                            _isHave = true;
                            break;
                        }
                    }
                    if (!_isHave) {
                        _toBeClearedPages.push(_v_p);
                    }
                });
            }
        }
        /*处理基准线*/
        function _treatBaseline() {
            var that = self;

            /** 监听滚动 */
            var fSc = $(that.config.container.page).position().top;
            var fH = $(that.config.container.page).height();
            var pH = that.config.page.showHeight;

            /** 页面过小时，处理滚动位置问题 */
            if (pH * 2 >= fH) {
                var posT = parseInt((fSc / (fH - pH)) * -100);
                posT = posT < 0 ? 0 : (posT > 100 ? 100 : posT);
                _temp.line.page.line = posT * pH / 100;
            }
            else {
                /** 头部连带滚动 */
                if (_temp.line.page.markPos + fSc >= 0) {
                    _temp.line.page.line = -fSc;
                }
                /** 尾部连带滚动 */
                else if (pH - _temp.line.page.markPos >= fH - (pH - fSc)) {
                    _temp.line.page.line = pH - (fH - (pH - fSc));
                } else {
                    _temp.line.page.line = _temp.line.page.markPos;
                }
            }
            $(that.config.container.page).parent().parent().find(".markLine").css({
                "top": _temp.line.page.line + "px"
            });
        }

        /** 获取当前页 */
        function _getCurrentPage() {
            var that = self;
            var _or_cPage_index = that.currentPage.index;

            var findPage = function (__pageViews, startIndex) {
                if (__pageViews.length > 0) {
                    var mIndex = parseInt(__pageViews.length / 2);
                    var pageView = __pageViews[mIndex];

                    var _p_pst = pageView.getPst();
                    var _pv_top = _p_pst.top,
                        _pv_bottom = _p_pst.bottom;

                    /** 基础线（离窗体顶部的高度） */
                    var _baseline = _temp.line.page.line;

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

            var _cPageIndex = findPage(_pageList, 0);
            var _cPage = {
                "index": _cPageIndex,
                "page": _cPageIndex >= 0 ? _pageList[_cPageIndex] : 0
            };

            that.currentPage = {
                index: _cPage.index,
                page: _cPage.page
            };

            return _cPage;
        }

        /*扩大提前渲染的范围 配置*/
        var expandHight = 2000;

        function _getVisiblePages() {
            var that = self;
            var _pages = [];

            var _cPage = that.currentPage;
            var _showArea_height = that.config.page.showHeight;

            /** pro 当前页之前 */
            var _pro_top = _cPage.page.pst.top + expandHight;
            for (var i = _cPage.index - 1; i >= 0; i--) {
                var __page = _pageList[i];
                if (_pro_top > 0) {
                    _pages.unshift({ index: i, page: __page });
                    _pro_top -= __page.viewport.height + __page.margin.top + __page.margin.bottom;
                } else {
                    break;
                }
            }

            _pages.push(_cPage);

            /** next 当前页之后 */
            var _next_bottom = _cPage.page.pst.bottom - expandHight;
            for (var i = _cPage.index + 1; i < _pageList.length; i++) {
                var __page = _pageList[i];
                if (_next_bottom < _showArea_height) {
                    _pages.push({ index: i, page: __page });
                    _next_bottom += __page.viewport.height + __page.margin.top + __page.margin.bottom;
                } else {
                    break;
                }
            }

            return _pages;
        }
        /*跳转到指定页*/
        function _locate_ToPage(_pageNum, __isPromptly) {
            var _page = _getPage(_pageNum);
            if (_page) {
                var __top = _page.pageDiv.parentElement.offsetTop;
                /** 跳页保持在居中位置 */
                var mT = ($("body").height() - _page.pageDiv.parentElement.offsetHeight) / 2;
                __top = mT > 0 ? __top - mT : __top;
                _locate_Page_Pst_Top(__top, __isPromptly);
            }
        }
        /*根据页面高度跳转*/
        function _locate_Page_Pst_Top(__top, __isPromptly) {
            var that = self;
            __isPromptly = __isPromptly || false;
            _scroll_sc.setTop(new ScrollObjcet(that.config.container.page.parentNode, __top, false, __isPromptly));
        }

        function _getPage(_num) {
            return _pageList.find(function (_page) {
                return _page.pageNum == _num;
            });
        }

        function _defineProperties(target, props) {
            for (var i = 0; i < props.length; i++) {
                var descriptor = props[i];
                descriptor.enumerable = descriptor.enumerable || false;
                descriptor.configurable = true;
                if ("value" in descriptor)
                    descriptor.writable = true;

                Object.defineProperty(target, descriptor.key, descriptor);
            }
        }

        function _createClass(Constructor, protoProps, staticProps) {
            if (protoProps)
                _defineProperties(Constructor.prototype, protoProps);
            if (staticProps)
                _defineProperties(Constructor, staticProps);
            return Constructor;
        }
        /*初始化方法  需要执行的动作 以方法形式传入*/
        this.onLoad = function () {
            var that = this;
            if (this.config.events.onLoad) {
                this.config.events.onLoad();
            }

            this.config.page.showHeight = $(this.config.container.page).height();
            /* 监听可视区域大小变化 */
            let recordOldValue = null;
            let MutationObserver = window.MutationObserver || window.WebKitMutationObserver || window.MozMutationObserver
            let element = $(that.config.container.page).parent().parent()[0];
            _temp.observer = new MutationObserver((objList) => {
                let height = element.offsetHeight
                if (recordOldValue && height === recordOldValue.height) {
                    return
                }
                recordOldValue = {
                    height
                }
                that.config.page.showHeight = $(that.config.container.page).height();
            })
            _temp.observer.observe(element, { attributes: true, childList: true, subtree: true });

        };
        /** 跳转页面，prev上一页、next下一页 */
        this.goPage = function (t, callback) {
            this.config.page.isSelfScroll = true;
            switch (t) {
                case "prev":
                    if (this.currentPage.index > 0) {
                        _locate_ToPage(this.currentPage.index, true);
                    }
                    else {
                        if (callback) {
                            callback();
                        }
                    }
                    break;
                case "next":
                    if (this.currentPage.index < _pageList.length - 1) {
                        _locate_ToPage(this.currentPage.index + 2, true);
                    }
                    else {
                        if (callback) {
                            callback();
                        }
                    }
                    break;
            }
        };

        /*批注开关方法 需要执行的动作 以方法形式传入*/
        this.commentAction = function (isComment) {
            if (this.config.events.commentAction) {
                this.config.events.commentAction(isComment);
            }
        };

        /*被分享的方法 需要执行的动作 以方法形式传入*/
        this.beShareAction = function (isBeShare) {
            if (this.config.events.beShareAction) {
                this.config.events.beShareAction(isBeShare);
            }
        };
        /*改变缩放比率  根据传入值计算  有上下限*/
        this.changeScale = function (_now_scale) {
            var that = this;
            /** 缩放范围 0.6<=scale<=4.0 */
            /** && _now_scale >= 0.6 && _now_scale <= 4.0) { */
            if (_now_scale) {
                /** 缩放变化>=0.2 */
                if (Math.abs(_now_scale - that.scale) >= 0.02) {
                    that.scale = _now_scale;
                    /** 回显文件实际比率 */
                    that.config.events.showScale(that.scale);

                    _renowPages();
                    that.config.page.fileHeight = that.config.container.page.scrollHeight;
                    that.config.page.showHeight = $(that.config.container.page).height();
                    _treatBaseline();

                }
            }
        };

        /**
         * 获取文件页批注数据
         * @param {true:所有批注数据-含历史数据；false：批注过的数据-不含历史数据} _isAll 
         */
        this.getCommentSnapshot = function (_isAll) {
            var _commentSnapshots = [];
            if (_isAll) {
                for (var i = 0; i < _pageList.length; i++) {
                    var ___page = _pageList[i];
                    _commentSnapshots.push({
                        id: ___page.id,
                        pageNum: ___page.pageNum,
                        drawData: ___page.getSnapshot()
                    });
                }
            } else {
                for (var i = 0; i < _pageList.length; i++) {
                    var ___page = _pageList[i];
                    if (___page.isDraw) {
                        _commentSnapshots.push({
                            id: ___page.id,
                            pageNum: ___page.pageNum,
                            drawData: ___page.getSnapshot()
                        });
                    }
                }
            }

            return _commentSnapshots;
        };

        /** 拆除页面显示 */
        this._teardown = function () {
            $(this.config.container.page).html("");
        };

        /*清除对象数据、注销事件与绑定 */
        this.clear = function () {
            this.currentPage = {
                index: -1,
                page: null
            };

            /** 执行待清理的集合 */
            for (var i = 0; i < this._unsubs.length; i++) {
                if (this._unsubs[i])
                    this._unsubs[i]();
            }
            this._unsubs.length = 0;

            for (var i = 0; i < _pageList.length; i++) {
                _pageList[i].close();
            }
            _pageList.length = 0;

            _toBeClearedPages = [];
        };

        /** 关闭并清理数据 */
        this.close = function () {
            /** 停止观测 */
            if (_temp.observer) {
                _temp.observer.disconnect()
                _temp.observer = null
            }
            this.clear();
            this._teardown();
        };

        var ___storage_beShare;
        /*处理被分享的消息*/
        this._beShare = function (_data) {
            var that = self;
            ___storage_beShare = ___storage_beShare || {
                /** 接收者開啓分享 */
                openShare: function (__sharer) {
                    that.control().beShare(__sharer);
                },
                pageScroll: function (_page_pst, _isPromptly) {
                    var __page = _getPage(_page_pst.pageNum);
                    if (__page) {
                        var _page_top = 0;

                        /** 分享頁面與當前頁面按照比例處理 */
                        var _share_page_top = _page_pst.pageTop * (__page.scale / _page_pst.scale);
                        /** 獲取當前也相對與父級容器所在高度 */
                        var _page_rel_parent_top = __page.getPst_Parent();

                        var _v0 = that.config.page.fileHeight - _page_rel_parent_top - _share_page_top;
                        var _v1;
                        var _v2;
                        /** 根據當前頁面的基準綫情況來計算頁TOP值 */
                        if ((_page_rel_parent_top + _share_page_top) <= _temp.line.page.markPos * 2) {
                            _page_top = (_page_rel_parent_top + _share_page_top) / 2;
                        } else if (_v0 < _temp.line.page.markPos * 2) {
                            _v1 = _temp.line.page.markPos * 2 - _v0;
                            _v2 = _page_rel_parent_top + _share_page_top - _v1;
                            _page_top = _v2 + _v1 / 2;

                            _page_top -= _temp.line.page.markPos;
                        } else {
                            _page_top = _page_rel_parent_top + _share_page_top - _temp.line.page.markPos;
                        }


                        // $("#txt2").html("scroll" +
                        //     "<br/>_share_page_top:" + _share_page_top +
                        //     "<br/> _page_rel_parent_top:" + _page_rel_parent_top +
                        //     "<br/>_page_top:" + _page_top +
                        //     "<br/>--markPos:" + _temp.line.page.markPos +
                        //     "<br/>--line:" + _temp.line.page.line +
                        //     "<br/>--fileHeight:" + that.config.page.fileHeight +
                        //     "<br/>--___v0:" + _v0 +
                        //     "<br/>--___v1:" + _v1 +
                        //     "<br/>--___v2:" + _v2 +
                        //     "<br/>"
                        // );

                        _locate_Page_Pst_Top(_page_top, _isPromptly);
                    }
                },
                openComment: function () {
                    _comment().open();
                    that.commentAction(true);
                },
                /**关闭接收分享 */
                closeReceive: function () {
                    if (that.config.page.isBeShare) {
                        that.config.page.isBeShare = false;
                    }
                }
            };

            if (_data) {
                switch (_data.data.type) {
                    case STEnum.OpenShare:
                        {
                            if (that.config.page.isShare) {

                            } else {
                                var _sharer = {
                                    user: _data.sender.user,
                                    name: _data.sender.name
                                };

                                ___storage_beShare.openShare(_sharer);
                                ___storage_beShare.pageScroll(_data.page);
                                if (_data.data.command.isComment) {
                                    ___storage_beShare.openComment();
                                } else {
                                    _comment().close();
                                    that.commentAction(false);
                                }
                                that.beShareAction(true);
                            }
                        }
                        break;
                    case STEnum.CloseShare:
                        {
                            that.beShareAction(false);
                            ___storage_beShare.closeReceive();
                        }
                        break;
                    case STEnum.OpenComment:
                        {
                            ___storage_beShare.openComment();
                        }
                        break;
                    case STEnum.CloseComment:
                        {
                            _comment().close();
                            that.commentAction(false);
                        }
                        break;
                    case STEnum.Comment_Clear:
                        {
                            _getPage(_data.page.pageNum).getCanvasObj().clearCanvas();
                        }
                        break;
                    case STEnum.COMMENT:
                        {
                            var _pageView = _getPage(_data.page.pageNum);
                            if (_pageView) {
                                try {
                                    if (_data.data.command.commentData.type == toolsEnum.Rectangle) {
                                        _pageView.getCanvasObj().addPath(_data.data.command.commentData, _data.sender.user);
                                    }
                                    if (_data.data.command.commentData.type == toolsEnum.Pen) {
                                        _pageView.getCanvasObj().addPencilPath(_data.data.command.commentData, _data.sender.user);
                                    }
                                    if (_data.data.command.commentData.type == toolsEnum.LaserPen) {
                                        _pageView.getCanvasObj().addLaserPath(_data.data.command.commentData, _data.sender.user);
                                    }
                                    if (_data.data.command.commentData.type == toolsEnum.Text) {
                                        _pageView.getCanvasObj().changeTextObjet(_data.data.command.commentData, _data.sender.user);
                                    }
                                    if (_data.data.command.commentData.type == toolsEnum.Eraser) {
                                        _pageView.getCanvasObj().deleteSelectionObj(_data.data.command.commentData);
                                    }
                                } catch (e) {
                                    console.error(e)
                                }
                            }
                        }
                        break;
                    case STEnum.SCROLL_PAGE:
                        {
                            if ((that.config.page.isShare || that.config.page.isBeShare) && _data.data.command != "book") {
                                ___storage_beShare.pageScroll(_data.page);
                            }
                            /** 书签或上次关闭时的位置 */
                            else if (_data.data.command == "book") {
                                that.config.page.isSelfScroll = true;
                                ___storage_beShare.pageScroll(_data.page, true);
                            }
                        }
                        break;
                    case STEnum.SaveComment:
                        {
                            _comment().save()
                        }
                        break;
                    case STEnum.Comment_CancelSave:
                        {
                            _comment().cancelSave();
                        }
                    case STEnum.Comment_Move: {
                        var _pageView = _getPage(_data.page.pageNum);
                        if (_pageView) {
                            _pageView.getCanvasObj().modifyingKlassByData(_data.data.command.commentData);
                        }
                    }
                        break;
                }
            } else {
                throw "无数据！"
            }
        };
        /*发送分享消息*/
        this._share = function () {
            var that = this;

            var _currentInfo = that.config.currentInfo;
            var _shareData = {
                sender: {
                    user: _currentInfo.user.id,
                    name: _currentInfo.user.name,
                    color: _currentInfo.color
                },
                page: {
                    "page": that.currentPage.page.id,
                    "pageNum": that.currentPage.page.pageNum,
                    "scale": that.currentPage.page.scale,
                    "pageTop": 0,
                    "datum": _currentInfo.datumID
                },
                data: {
                    type: STEnum.NULL,
                    command: ""
                }
            };

            return {
                /**开启分享 */
                openShare: function () {
                    var thats = this
                    if (that.config.page.isShare) {
                        _shareData.data.type = STEnum.OpenShare;
                        /** 文件类型，是否为纯白板 */
                        _shareData.data.fType = that.config.file.type;
                        // _shareData.page.src = that.config.file.data;
                        _shareData.page.width = that.config.file.viewport.width;
                        _shareData.page.height = that.config.file.viewport.height;
                        _shareData.page.pageTop = _temp.line.page.line - that.currentPage.page.getPst().top;
                        _shareData.data.command = {
                            /** 批注 */
                            isComment: that.config.page.isComment,
                            /** 协同模式 */
                            synType: _dmStore.share.set.syn.synControl,
                        };

                        thats.__send(_shareData);

                        // var params = {}
                        // params.base64 = that.config.file.data
                        // _dmApi.savePictureCommentFun(params, function (res) {
                        //     if (res.code == 0) {
                        //         _shareData.page.src = res.data
                        //         thats.__send(_shareData);
                        //     }
                        // })
                    }
                },
                /**
                 * 退出客户端再次进入分享者重发信息
                 * @param {*} limit 指定用户或终端
                 * @param {*} ask 是否为主动问
                 */
                OpenShareLate: function (limit, ask) {
                    var thats = this
                    if (that.config.page.isShare) {
                        _shareData.data.type = STEnum.OpenShare;
                        /** 文件类型，是否为纯白板 */
                        _shareData.data.fType = that.config.file.type;
                        _shareData.data.ask = ask;
                        // _shareData.page.src = that.config.file.data;
                        _shareData.page.width = that.config.file.viewport.width;
                        _shareData.page.height = that.config.file.viewport.height;
                        _shareData.page.pageTop = _temp.line.page.line - that.currentPage.page.getPst().top;
                        _shareData.data.command = {
                            /** 批注 */
                            isComment: that.config.page.isComment,
                            /** 协同模式 */
                            synType: _dmStore.share.set.syn.synControl,
                        };
                        _shareData.page.scale = that.scale;
                        _shareData.page.page = that.currentPage.page.id;
                        _shareData.page.datum = that.config.currentInfo.datumID;

                        thats.__singleSend(_shareData, limit);

                        // var params = {}
                        // params.base64 = that.config.file.data
                        // _dmApi.savePictureCommentFun(params, function (res) {
                        //     if (res.code == 0) {
                        //         _shareData.page.src = res.data
                        //         thats.__singleSend(_shareData, limit);
                        //     }
                        // })
                    }
                },
                /**关闭分享 */
                closeShare: function () {
                    if (that.config.page.isShare) {
                        _shareData.data.type = STEnum.CloseShare;
                        /** 文件类型，是否为纯白板 */
                        _shareData.data.fType = that.config.file.type;
                        _shareData.data.command = "CloseShare";
                        _shareData.page.scale = that.scale;
                        _shareData.page.page = that.currentPage.page.id;
                        _shareData.page.datum = that.config.currentInfo.datumID;
                        this.__send(_shareData);
                    }
                },
                /**批注 */
                comment: function () {
                    var _self = this;
                    return {
                        /**开启 */
                        open: function () {
                            if (that.config.page.isShare) {
                                _shareData.data.type = STEnum.OpenComment;
                                _shareData.data.command = "OpenComment";
                                _self.__send(_shareData);
                            }
                        },
                        /**关闭 */
                        close: function () {
                            if (that.config.page.isShare) {
                                _shareData.data.type = STEnum.CloseComment;
                                _shareData.data.command = "CloseComment";
                                _self.__send(_shareData);
                            }
                        },
                        /**清除 */
                        clear: function () {
                            if (that.config.page.isShare || that.config.page.isBeShare) {
                                _shareData.data.type = STEnum.Comment_Clear;
                                _shareData.page.scale = that.scale;
                                _shareData.data.command = "Comment_Clear";
                                _shareData.page.page = that.currentPage.page.id;
                                _shareData.sender.color = that.config.canvasArgs.color;
                                _shareData.page.datum = that.config.currentInfo.datumID;
                                _self.__send(_shareData);
                            }
                        },
                        /**批注不保存 */
                        cancelSave: function () {
                            if (that.config.page.isShare || that.config.page.isBeShare) {
                                _shareData.data.type = STEnum.Comment_CancelSave;
                                _shareData.page.scale = that.scale;
                                _shareData.data.command = "Comment_CancelSave";
                                _shareData.page.page = that.currentPage.page.id;
                                _shareData.sender.color = that.config.canvasArgs.color;
                                _shareData.page.datum = that.config.currentInfo.datumID;
                                _self.__send(_shareData);
                            }
                        },
                        /**保存本地canvas数据 BY CJH */
                        save: function () {
                            if (that.config.page.isShare) {
                                _shareData.data.type = STEnum.SaveComment;
                                _shareData.page.scale = that.scale;
                                _shareData.data.command = "SaveComment";
                                _shareData.page.page = that.currentPage.page.id;
                                _shareData.sender.color = that.config.canvasArgs.color;
                                _shareData.page.datum = that.config.currentInfo.datumID;
                                _self.__send(_shareData);
                            }
                        }
                    }
                },
                /**发送滚动 */
                scroll: function (_page_target) {
                    _page_target = _page_target || that.currentPage;

                    if (that.config.page.isShare || that.config.page.isBeShare) {
                        _shareData.data.type = STEnum.SCROLL_PAGE;
                        _shareData.page.pageTop = _temp.line.page.line - _page_target.page.getPst().top;

                        // $("#txt2").html("scroll " +
                        //     "<br/>poffsetTop:" + _page_target.page.pageDiv.parentElement.offsetTop +
                        //     "<br/>pageTop:" + _shareData.page.pageTop +
                        //     "<br/>baseline.line:" + _temp.line.page.line +
                        //     "<br/>pageScale:" + _shareData.page.scale +
                        //     "<br/>pageNum:" + _shareData.page.pageNum +
                        //     "<br/>_page_target.page.getPst().top:" + _page_target.page.getPst().top);

                        this.__send(_shareData);
                    }
                },
                /**发送分享数据 */
                __send: function (data) {
                    _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                        "shareBlank",
                        JSON.stringify(data),
                        null,
                        that.config.currentInfo.meetingID,
                        null,
                        null,
                        [2, 3, 4],
                        "Allow")

                },
                /**发送分享数据 */
                __singleSend: function (data, limit) {
					var userId = limit ? limit.userId : null;
					var nodeId = limit ? limit.nodeId : null;
                    if (userId) {
                        // 向指定用户发送
                        _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareBlank", JSON.stringify(data), null, that.config.currentInfo.meetingID, null, [userId], [2, 3, 4], "Allow");
                    }
                    else if (nodeId) {
                        // 向指定终端发送
                        _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareBlank", JSON.stringify(data), null, that.config.currentInfo.meetingID, [nodeId], null, [2, 3, 4], "Allow");
                    }
                    else {
                        _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareBlank", JSON.stringify(data), null, that.config.currentInfo.meetingID, null, null, [2, 3, 4], "Allow");
                    }
                }
            }
        };

        var ___storage_control;
        /*各类控制方法*/
        this.control = function () {
            var that = self;
            ___storage_control = ___storage_control || {
                /*被分享状态改变*/
                _shareStatusChange: function (_status) {
                    if (_pageList.length > 0) {
                        _pageList.forEach((___page, ___index) => {
                            _status ? ___page.openShare() : ___page.closeShare();
                        });
                    }
                },
                /*被分享*/
                beShare: function (_sharer) {
                    that.config.page.isBeShare = true;
                    this._shareStatusChange(true);
                    that.config.page.sharer = $.extend(that.config.page.sharer, _sharer);
                },
                /*开启分享*/
                openShare: function () {
                    if (!that.config.page.isShare) {
                        that.config.page.isShare = true;
                        this._shareStatusChange(true);
                        that._share().openShare();
                        /*开启分享时取消 所有选中*/
                        that.currentPage.page.getCanvasObj().cancalSelectionObj();
                    }
                },
                /*关闭分享*/
                closeShare: function () {
                    if (that.config.page.isShare) {
                        this._shareStatusChange(false);
                        that._share().closeShare();
                        that.config.page.isShare = false;
                    }
                },
                /*打开批注*/
                openComment: function () {
                    _comment().open();
                    _comment().setTool(toolsEnum.Pen);
                    that.commentAction(true);
                    if (that.config.page.isShare) {
                        that._share().comment().open();
                    }
                },
                /*关闭批注*/
                closeComment: function () {
                    _comment().close();
                    that.commentAction(false);
                    if (that.config.page.isShare) {
                        that._share().comment().close();
                    }
                },
                /**
                 * 设置批注工具
                 */
                setCommentTool: function (_toolName) {
                    if (that.config.page.isComment) {
                        _comment().setTool(_toolName);
                    }
                },
                /**
                 * 设置字体类型
                 */
                setCommentFont: function (fontFamily) {
                    if (that.config.page.isComment) {
                        _comment().setCommentFont(fontFamily);
                    }
                },
                /**
                 * 设置字体类型
                 */
                setFontSize: function (value) {
                    if (that.config.page.isComment) {
                        _comment().setFontSize(value);
                    }
                },
                /**
                 * 设置批注颜色
                 */
                setCommentColor: function (_color) {
                    if (that.config.page.isComment) {
                        _comment().setColor(_color);
                    }
                },
                /**
                 * 设置批注笔触
                 */
                setCommentStrokeWidth: function (_stroke) {
                    if (that.config.page.isComment) {
                        _comment().setStrokeWidth(_stroke);
                    }
                },
                /**
                 * 清屏操作
                 */
                clearScreen: function () {
                    _comment().clearScreen();
                },
                /**
                 * 关闭导航页
                 */
                closeNavPage: function () {
                    _closeNavPage();
                },
                /**
                 * 开启导航页
                 */
                openNavPage: function () {
                    _openNavPage();
                },
                /*保存方法*/
                save: function () {
                    if (that.config.page.isShare) {
                        that._share().comment().save();
                    }
                    return _comment().save();
                },
                /*取消保存*/
                cancelSave: function () {
                    return _comment().cancelSave();
                },
                /*设置黑名单 并重绘  注意必须传入array ;如果取消黑名单传入空数组*/
                redrawByBlacklist: function (blackUserList) {
                    that.config.blackUserList = blackUserList;
                    _comment().redrawByBlacklist(blackUserList);
                }

            };

            return ___storage_control;
        };

        var ___storage_comment;
        /*批注控制方法*/
        var _comment = function () {
            var that = self;
            ___storage_comment = ___storage_comment || {
                /*开启批注*/
                open: function () {
                    if (!that.config.page.isComment) {
                        that.config.page.isComment = true;
                        if (_temp.currentVisiblePages.length > 0) {
                            _temp.currentVisiblePages.forEach((___page, ___index) => {
                                /** TODO 优化开关频繁调用问题 */
                                if (!___page.page.getCanvasObj().isComment()) {
                                    ___page.page.openComment();
                                }

                            });
                        }
                    }
                },
                /*关闭批注*/
                close: function () {
                    if (that.config.page.isComment) {
                        that.config.page.isComment = false;
                        if (_temp.currentVisiblePages.length > 0) {
                            _pageList.forEach((___page, ___index) => {
                                ___page.closeComment();
                            });
                        }
                    }
                },
                /**设置工具 */
                setTool: function (_toolName) {
                    that.config.canvasArgs.tool = _toolName;
                    if (that.config.page.isComment) {
                        if (_temp.currentVisiblePages.length > 0) {
                            _temp.currentVisiblePages.forEach((___page, ___index) => {
                                ___page.page.setTool(that.config.canvasArgs.tool);
                            });
                        }
                    }
                },
                /**设置字体类型 */
                setCommentFont: function (fontFamily) {
                    that.config.canvasArgs.fontFamily = fontFamily;
                    if (that.config.page.isComment) {
                        _pageList.forEach(function (___page) {
                            ___page.setCommentFont(that.config.canvasArgs.fontFamily);
                        });
                    }
                },

                /**设置字体大小 */
                setFontSize: function (value) {
                    that.config.canvasArgs.fontSize = value;
                    if (that.config.page.isComment) {
                        _pageList.forEach(function (___page) {
                            ___page.setFontSize(that.config.canvasArgs.fontSize);
                        });
                    }
                },
                /**设置顔色 */
                setColor: function (_color) {
                    if (that.config.page.isComment) {
                        that.config.canvasArgs.color = _color;
                        if (_temp.currentVisiblePages.length > 0) {
                            _temp.currentVisiblePages.forEach((___page, ___index) => {
                                ___page.page.setColor(that.config.canvasArgs.color);
                            });
                        }
                    }
                },
                /**設置笔触 */
                setStrokeWidth: function (_stroke) {
                    that.config.canvasArgs.stroke = _stroke;
                    if (that.config.page.isComment) {
                        if (_temp.currentVisiblePages.length > 0) {
                            _temp.currentVisiblePages.forEach((___page, ___index) => {
                                ___page.page.setStrokeWidth(that.config.canvasArgs.stroke);
                            });
                        }
                    }
                },
                /**清屏 */
                clearScreen: function () {
                    if (that.currentPage.page && that.config.page.isComment) {
                        that.currentPage.page.clearScreen();
                        that._share().comment().clear();
                    }
                },
                /*保存批注*/
                save: function () {
                    if (that.config.page.isComment) {
                        _pageList.forEach(function (__pageObj) {
                            if (__pageObj.isDraw) {
                                var Snapshot = __pageObj.saveCommentData();
                                if (Snapshot) {
                                    __pageObj.setShapes(Snapshot);
                                }
                            }

                        });
                    }
                },
                /*保存批注*/
                cancelSave: function () {
                    if (that.config.page.isComment) {
                        _pageList.forEach(function (__pageObj) {
                            if (__pageObj.isDraw) {
                                var Snapshot = __pageObj.cancelSaveCommentData();
                                if (Snapshot) {
                                    __pageObj.setShapes(Snapshot);
                                }
                            }

                        });
                    }
                },
                /*黑名单*/
                redrawByBlacklist: function (blackUserList) {
                    /** if (that.config.page.isComment) { */
                    _pageList.forEach(function (__pageObj) {
                        __pageObj.blackUserList = blackUserList;
                        if (__pageObj.getCanvasObj()) {
                            __pageObj.getCanvasObj().redrawByBlacklist(blackUserList);
                        }
                    });
                    // }
                },
            };

            return ___storage_comment;
        };

        this.on = function (eventName, listener) {
            var eventListeners = _temp.listeners[eventName];

            if (!eventListeners) {
                eventListeners = [];
                _temp.listeners[eventName] = eventListeners;
            }

            eventListeners.push(listener);
        };

        this.off = function (eventName, listener) {
            var eventListeners = _temp.listeners[eventName];
            var i;

            if (!eventListeners || (i = eventListeners.indexOf(listener)) < 0) {
                return;
            }

            eventListeners.splice(i, 1);
        };

        this.dispatch = function (eventName) {
            var eventListeners = _temp.listeners[eventName];

            var args = Array.prototype.slice.call(arguments, 1);
            eventListeners.slice(0).forEach(function (listener) {
                listener.apply(null, args);
            });
        };

        /** 取文件相关数据 */
        this.getFileData = function () {
            var that = this;
            return {
                /** 当前滚动的位置 */
                nowTop: function () {
                    return _temp.line.page.line - that.currentPage.page.getPst().top
                }
            }
        };

        _init();
    }

    /** 文件页对象 */
    function PDFPageView(_options) {
        var self = this;
        var container = _options.container;

        var _isShare = _options.isShare || false;
        var _comment = {
            isComment: _options.isComment || false,
            /** CANVAS对象 */
            canvas: null,
            /** Shapes原始数据 */
            canvasShapes: [],
            /** canvas初始快照数据 */
            snapshot: _options.snapshot,
            /** 临时绘制数据 */
            tempShapes: [],
            /** 是否已重新绘制 */
            isDraw: false,
            toolName: _options.toolName || "Pencil",
            color: _options.color || "black",
            size: _options.size || 6,
            fontFamily: _options.fontFamily || "黑体",
            fontSize: _options.fontSize || 20,
            onShapeChanage: null,
            onDrawing: null
        };

        /*当前文件分享状态*/
        var shareStatus = _options.shareStatus || {};

        this.viewport = _options.defaultViewPort || {};
        /*原始宽度*/
        this.originalWidth = _options.defaultViewPort;
        /** 页元素加载情况 */
        this.loadStatus = {
            comment: false,
            canvas: false
        };

        this.margin = _options.margin || {
            top: 5,
            bottom: 0
        };

        /** 相对位置 */
        this.pst = {
            top: 0,
            bottom: 0,
            relative_parent_top: 0
        };

        this.id = _options.id || this.pageNum;
        this.pageNum = _options.pageNum || 0;
        this.scale = _options.scale || _ui_utils.DEFAULT_SCALE;
        this.userName = _options.userName;
        this.userId = _options.userId;
        this.meetingId = _options.meetingID;
        this.fileId = _options.fileId;

        this._page_element = null;
        this.pageDiv = null;

        function init() {
            self.viewport.width = self.viewport.width * self.scale;
            self.viewport.height = self.viewport.height * self.scale;
            /** self.margin.top * self.scale; */
            self.margin.top = 0;
            /** self.margin.bottom * self.scale; */
            self.margin.bottom = 0;

            var _div = _ui_utils.creatPageDiv({
                id: self.id,
                width: self.viewport.width,
                height: self.viewport.height,
                margin: self.margin
            });

            self.pageDiv = _div.container;
            self._page_element = _div.element;
            container.appendChild(_div.element);

            if (_comment.isComment) {
                self.openCanvas();
            }

            /** 只读属性 - 是否批注过 */
            Object.defineProperty(self, 'isDraw', {
                get: function () {
                    return _comment.isDraw;
                }
            });
            /** 设置初始批注快照数据 */
            Object.defineProperty(self, 'initSnapshot', {
                set: function (val) {
                    if (val) {
                        if (typeof (val) == 'string' && val != "") {
                            _comment.snapshot = JSON.parse(val);
                        } else {
                            _comment.snapshot = val;
                        }
                    }
                }
            });

        }

        /** 渲染页面元素 */
        this.renderPage = function () {
            var that = this;

            if (!that.loadStatus.canvas) {
                if (_comment.canvas) {
                    that.closeCanvas();
                }
                that.createCanvas();
                that.loadStatus.canvas = true;
            }

            if (_comment.isComment) {
                that.openComment();
            }
        };

        /** 输出页面 */
        this.writer = function (__page) {
            var that = this;
            var __isComment = __page.isComment;

            if (__isComment != null) {
                _comment.isComment = __isComment;
            }
            _comment.toolName = __page.tool || _comment.toolName;
            _comment.color = __page.color || _comment.color;
            _comment.size = __page.stroke || _comment.size;

            that.renderPage();
        };

        /**
         * 获取页码所在的位置
         */
        this.getPst = function () {
            var _p_top = $(this.pageDiv).offset().top - this.margin.top;
            var _p_bottom = _p_top + this.viewport.height + this.margin.bottom;

            this.pst.top = _p_top;
            this.pst.bottom = _p_bottom;

            return this.pst;
        };

        this.getPst_Parent = function () {
            this.pst.relative_parent_top = this.pageDiv.parentElement.offsetTop - this.margin.top;
            return this.pst.relative_parent_top;
        };

        /** 开启批注 - 开 */
        this.openComment = function () {
            _comment.isComment = true;
            if (_comment.canvas) {
                _comment.canvas.setComment(_comment.isComment);
            }
            // this.bindShapeChange();
        };

        /** 关闭批注 - 关 */
        this.closeComment = function () {
            _comment.isComment = false;
            if (_comment.canvas)
                _comment.canvas.setComment(_comment.isComment);
            /*取消保存*/
            if (_comment.isDraw) {
                if (!_comment.snapshot) {
                    _comment.snapshot = "{}";
                }
                if (_comment.canvas) {
                    _comment.canvas.cancelSaveCommentData();
                    _comment.canvas.initData(_comment.snapshot);
                }
            }
            _comment.canvasShapes = _comment.snapshot;
            _comment.isDraw = false;
        };

        /** 创建CANVAS - 页面进入可视范围 */
        this.createCanvas = function () {
            var that = this;
            if (!_comment.canvas) {
                var _strokeWidth = _comment.toolName == "Eraser" ? _comment.size * 8 : _comment.size;
                /** 增加canvas */
                var canvasDiv = document.createElement('canvas');
                canvasDiv.id = 'pageCanvas' + self.fileId + "_" + self.pageNum;
                that.pageDiv.appendChild(canvasDiv);

                /** todo id待调整 */
                _comment.canvas = new canvasBlankFabric(canvasDiv.id, {
                    width: $(that.pageDiv).width(),
                    height: $(that.pageDiv).height(),
                    pageNum: self.pageNum,
                    id: self.id,
                    websocketObj: _options.websocket,
                    userId: self.userId,
                    nickName: self.userName,
                    isComment: _comment.isComment,
                    drawWidth: _strokeWidth,
                    color: _comment.color,
                    fontSize: _comment.fontSize,
                    fontFamily: _comment.fontFamily,
                    toolName: _comment.toolName,
                    fileId: self.fileId,
                    scale: self.scale,
                    meetingId: self.meetingId,
                    commentObj: _comment,
                    shareStatus: shareStatus,
                    blackUserList: self.blackUserList || []
                });

                if (_comment.canvasShapes.length > 0) {
                    /** 加载Shapes免去数据转换 */
                    _comment.canvas.initData(_comment.canvasShapes);
                } else if (_comment.snapshot) {
                    /** 常用于初始加载页面时 */
                    _comment.canvas.initData(_comment.snapshot);
                }
                /** 加载临时数据 */
                that.loadTempShapeData();

                that.loadStatus.canvas = true;
                that.loadStatus.comment = true;
            } else if (!that.loadStatus.comment) {
                that.loadStatus.comment = true;
                _comment.canvas.redraw();
            }
        };

        /** 关闭CANVAS - 页面离开可视范围 */
        this.closeCanvas = function (_isTotally) {
            var that = this;
            _comment.onShapeChanage && _comment.onShapeChanage();
            _comment.onShapeChanage = null;

            _comment.onDrawing && _comment.onDrawing();
            _comment.onDrawing = null;

            if (_comment.canvas) {
                if (!_isTotally) {
                    /** 获取批注Shapes集合，用于快速加载批注信息 */
                    _comment.canvasShapes = _comment.canvas.getSnapshot();
                }
                _comment.canvas.disposeAll();
                _comment.canvas = null;

                that.loadStatus.comment = false;
                that.loadStatus.canvas = false;
            }
        };

        /** 开启分享 */
        this.openShare = function () {
            _isShare = true;
            // this.bindShapeChange();
        };

        /** 关闭分享 */
        this.closeShare = function () {
            _isShare = false;
            // this.unbindShapeChange();
        };

        this.setColor = function (_color) {
            if (_color != _comment.color) {
                _comment.color = _color || "#000";
                if (_comment.canvas) {
                    _comment.canvas.setColor(_comment.color);
                }
            }
        };

        /** 设置批注粗细 */
        this.setStrokeWidth = function (_size) {
            if (_size != _comment.size) {
                _comment.size = _size || 6;
                if (_comment.isComment && _comment.canvas) {
                    _comment.canvas.setDrawWidth(_comment.size);
                }
            }
        };

        /**
         * 设置批注工具  
         * _toolName：Point、Pencil、Eraser、Ellipse、Rectangle、Line
         * */
        this.setTool = function (_toolName) {
            if (_toolName != _comment.toolName) {
                _comment.toolName = _toolName || "Pencil";
                if (_comment.canvas) {
                    _comment.canvas.changeTools(_comment.toolName);
                }
            }
        };


        /**
         * 设置批注字体
         * */
        this.setCommentFont = function (fontFamily) {
            if (fontFamily != _comment.fontFamily) {
                _comment.fontFamily = fontFamily;
                if (_comment.canvas) {
                    _comment.canvas.setfontFamily(_comment.fontFamily);
                }
            }
        };
        /**
         * 设置批注字体大小
         * */
        this.setFontSize = function (value) {
            if (value != _comment.fontSize) {
                _comment.fontSize = value;
                if (_comment.canvas) {
                    _comment.canvas.setfontSize(_comment.fontSize);
                }
            }
        };

        /**CANVAS清屏 */
        this.clearScreen = function () {
            if (_comment.canvas) {
                _comment.canvas.clearCanvas();
            }
        };

        /** 改变页面比例 原始 */
        this.changeScale = function (_now_scale, standView) {
            var that = this;
            /*根据第一页来换算当前的页面比率*/
            /** 需要用原始比率为1的宽度来计算当前真正的比率 */
            var originalView = that.originalWidth;
            if (standView) {
                _now_scale = standView.width / that.viewport.width;
                that.viewport.width = that.viewport.width * _now_scale;
                that.viewport.height = that.viewport.height * _now_scale;

                that.margin.top = that.margin.top * _now_scale;
                that.margin.bottom = that.margin.bottom * _now_scale;

                that.scale = that.viewport.width / originalView;
            } else {
                that.viewport.width = that.viewport.width * (_now_scale / that.scale);
                that.viewport.height = that.viewport.height * (_now_scale / that.scale);

                that.margin.top = that.margin.top * (_now_scale / that.scale);
                that.margin.bottom = that.margin.bottom * (_now_scale / that.scale);

                that.scale = that.viewport.width / originalView;
            }

            that._page_element.style.marginTop = that.margin.top + "px";
            that._page_element.style.marginBottom = that.margin.bottom + "px";

            $(self.pageDiv).width(that.viewport.width);
            $(self.pageDiv).height(that.viewport.height);
            /* 变更父级的div宽度*/
            $(self.pageDiv).parent().width(that.viewport.width);
            $(self.pageDiv).parent().height(that.viewport.height);

            if (_comment.canvas) {
                if (_comment.canvas.changeDrawArea(that.scale, that.viewport.width, that.viewport.height)) {
                    that.loadStatus.comment = true;
                }
            }
        };

        /** CANVAS加载临时数据 */
        this.loadTempShapeData = function () {
            if (_comment.canvas && _comment.tempShapes.length > 0) {
                for (var i = 0; i < _comment.tempShapes.length; i++) {
                    _comment.canvas.trigger("beSharedDraw", _comment.tempShapes[i]);
                }
                _comment.tempShapes.length = 0;
            }
        };

        /** 获取页数据快照 */
        this.getSnapshot = function () {
            var _snapshot = [];
            if (_comment.isDraw) {
                /** 有批注过 */
                if (_comment.canvas) {
                    /** 当前CANVAS开启的情况下 */
                    _snapshot = _comment.canvas.getSnapshot();
                } else {
                    /** CANVAS关闭的情况下 */
                    if (_comment.canvasShapes && _comment.canvasShapes.length > 0) {
                        _snapshot = JSON.parse(_comment.canvasShapes);
                        _snapshot.objects.forEach(function (obj) {
                            obj.isNew = false;
                        });
                        _snapshot = JSON.stringify(_snapshot);
                    } else {
                        /** CANVAS从未被开启过 */
                        _snapshot = _comment.snapshot;
                        if (_comment.tempShapes && _comment.tempShapes.length > 0) {
                            /** 特指被分享但是CANVAS未开启的情况下 */
                            _snapshot.concat(_comment.tempShapes);
                        }
                    }
                }
            } else {
                /** 未开启 */
                _snapshot = _comment.snapshot;
            }

            return _snapshot;
        };


        /** 保存数据 */
        this.saveCommentData = function () {
            var _snapshot = [];
            if (_comment.isDraw) {
                /** 有批注过 */
                if (_comment.canvas) {
                    /** 当前CANVAS开启的情况下 */
                    _snapshot = _comment.canvas.saveCommentData();
                } else {
                    /** CANVAS关闭的情况下 */
                    if (_comment.canvasShapes && _comment.canvasShapes.length > 0) {
                        _snapshot = JSON.parse(_comment.canvasShapes);
                        _snapshot.objects.forEach(function (obj) {
                            obj.isNew = false;
                        });
                        _snapshot = JSON.stringify(_snapshot);
                    }
                }
            }

            return _snapshot;
        };

        /** 不保存 */
        this.cancelSaveCommentData = function () {
            var _snapshot = "";
            if (_comment.isDraw) {
                /** 有批注过 */
                if (_comment.canvas) {
                    /** 当前CANVAS开启的情况下 */
                    _snapshot = _comment.canvas.cancelSaveCommentData();
                } else {
                    /** CANVAS关闭的情况下 */
                    if (_comment.canvasShapes && _comment.canvasShapes.length > 0) {
                        _snapshot = JSON.parse(_comment.canvasShapes);
                        var objs = [];
                        _snapshot.objects.forEach(function (obj) {
                            if (!obj.isNew) {
                                objs.push(obj)
                            }
                        });
                        _snapshot.objects = objs;
                        _snapshot = JSON.stringify(_snapshot);
                    }
                }
            }

            return _snapshot;
        };

        this.setShapes = function (shapes) {
            _comment.snapshot = shapes;
        };

        /**
         * 清理图片 - 临时
         */
        this._clear_image = function () {
            var that = this;

            var _img = $(this.pageDiv).children("img");
            if (_img) {
                _img.remove();
            }
        };

        /** 清楚数据 */
        this._clear = function () {
            this._clear_image();
            _comment.snapshot = null;
            _comment.tempShapes = null;
            _comment.canvasShapes = null;
        };

        this._teardown = function () {
            self.pageDiv.innerHTML = "";
            container.removeChild(self._page_element);
        };

        /** 关闭文件页 */
        this.close = function () {
            this.closeShare();
            this._clear();
            this.closeComment();
            this.closeCanvas(true);
            this._teardown();
        };
        /*返回canvas对象*/
        this.getCanvasObj = function () {
            return _comment.canvas;
        };

        init();
    }

    /** 渲染控制 */
    function RenderingControler(_args) {
        var self = this;
        var _funs = [];
        var _f_num = 0;
        var _first_delay_control;
        var defaultConfig = {
            process: null,
            end: null,
            startTime: 180
        };
        this.config = $.extend(defaultConfig, _args);

        var getPromise = function () {
            var _f;
            if (_funs.length > 0) {
                _f = _funs[_funs.length - 1];
                _funs.length = 0;
                _f_num = 0;
            }
            return _f ? new Promise(function (resolve, reject) {
                _f(resolve);
            }) : Promise.resolve();
        };

        this.addFun = function (_f) {
            var that = this;
            _f_num++;
            if (_funs.length == 0 || _first_delay_control) {
                _funs.push(_f);
                if (_first_delay_control) {
                    clearTimeout(_first_delay_control);
                }

                _first_delay_control = setTimeout(() => {
                    _first_delay_control = null;
                    that.treat();
                }, that.config.startTime);

            } else {
                _funs.push(_f);
            }
        };

        var _i_f = Promise.resolve();
        this.treat = function () {
            var that = this;
            _i_f = _i_f.then(function () {
                return getPromise().then(function (_val) {
                    if (that.config.process) {
                        that.config.process(_val);
                    }
                    if (_f_num == 0 && that.config.end) {
                        that.config.end(_val);
                    }
                })
            })
        }
    }
    /*滚动实现方法*/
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
        };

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
    /*滚动控制队列*/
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
        };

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
        };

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
        };

        this.setTop = function (_so) {
            var that = this;
            _add(_so);
        }
    }

    /** 公共参数 */
    var _ui_utils = {
        /** 全部默认缩放比例 */
        DEFAULT_SCALE: 1,
        /** 默认页图片 */
        /** "default.jpg", */
        DEFAULT_PAGE_IMAGE: "",
        /** 默认缩略图 */
        /** "default_t.png", */
        DEFAULT_Thumbnail_IMAGE: "",
        CSS_UNITS: 96.0 / 72.0,
        /** 缩略图的默认宽度 */
        /** 99.2, */
        THUMBNAIL_WIDTH: 200,
        /** 未加载页面时的页码显示大小及偏移量 */
        PAGESIZE: 40,
        creatPageDiv: function (_paras) {
            var div1 = window.document.createElement("div");
            div1.className = "slide slide" + _paras.id + "";
            div1.style.zIndex = _paras.id - 1;
            div1.style.marginTop = _paras.margin.top + "px";
            div1.style.marginBottom = _paras.margin.bottom + "px";
            div1.style.width = _paras.width + "px";
            div1.style.height = _paras.height + "px";

            var div2 = window.document.createElement("div");
            div2.style.width = _paras.width + "px";
            div2.style.height = _paras.height + "px";
            div1.appendChild(div2);

            return {
                element: div1,
                container: div2
            };
        },
        createImg: function (_img_src) {
            var __img = window.document.createElement("img");
            __img.src = _img_src || _ui_utils.DEFAULT_PAGE_IMAGE;
            $(__img).css("width", '100%');

            return __img;
        },
        /** 获取页默认图片 */
        getPageDefaultImg: function () {
            var defaultImg = window.document.createElement("img");
            defaultImg.src = _ui_utils.DEFAULT_PAGE_IMAGE;

            return defaultImg;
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
    };
    window.BlankViewer = BlankViewer;
})(jQuery, window);


$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmStore = objectArg.dmStore;
    });
})