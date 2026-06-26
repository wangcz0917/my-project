let _dmApi, _dmTool, _dmClient, _dmStore;

var xlsxUi = function (pSelf, args) {
    var obj = null;
    /** 当前文件 */
    this.state = {
        /** 文件id */
        fId: 0,
        /** 文件id_用户id */
        fuid: "",
        /** 路径 */
        src: "",
        /** 多sheet页下的子路径 */
        childSrc: "",
        // 当前文件的名称
        title: "",
    };

    /** 文件状态 */
    this.status = {
        /** 是否加载完成 */
        isShow: false,
        /** 打开文件的Iframe */
        nowIframe: null,
        /** 当前表的内容 */
        frameWidow: null,
        /** 记录top */
        scrollTop: 0,
        /** 记录left */
        scrollLeft: 0,
        /** 发送命令的滚动延时 */
        xlsxTime: null,
        /** 记录top */
        scrollTop1: 0,
        /** 记录left */
        scrollLeft1: 0,

        /** 判断xlsx是代码滚动和换表 不是人为滚动 不触发websocket */
        xlsxFileOperate: false,
        /** 一开始打开xlsx文件，是否打开过 */
        firstOpen: false,

        // 默认比例
        heightScalc: 0.683,
        oldHeightScalc: 0,
        shareLeft: 0,
        // 默认比例
        widthScalc: 0.3843253196862569,
        oldWidthScalc: 0,
        shareTop: 0,
        // 计算后滚动的top值 防止小分辨率控制大分辨率 情况下无视小数点 后面几位
        pageTop: 0,
        pageLeft: 0,
        dataObj0: null,

    };

    /** 基础线（即离窗体顶部的高度） */
    this.line = {
        page: {
            line: 0,
            markPos: 0
        }
    };

    // 竖向基准线数据
    this.verticalLine = {
        page: {
            line: 0,
            markPos: 0
        }
    };

    /** 初始化 */
    this.init = function (e) {
        var that = this;
        /** 参数赋值 */
        that.state = args;

        // dom初始化
        that.domInit(pSelf);

        obj = $("#xlsxPage");


        // 打开xlsx文件进行记录日志
        _dmApi.user.setUploadLog({
            "logEvent": _dmApi.config.enums.logEventType?.file,
            "logLevel": _dmApi.config.enums.logLevelType?.info,
            "logTitle": "查看文件",
            "logMemo": _dmApi.user.nickname + "打开" + that.state.title + "文件",
            "sourceModule": "MENU-FOLD",
        })

        /** 判断当前设备是否为ios还是其他 */
        if (_dmTool.equipmentType.sysType == "ios") {
            /** 监听ios模拟滚动 */
            that.scrollLeftTop();
        } else {
            obj.find(".iframeDiv .iframeDivMC").css("overflow", "hidden");
        }

        /** 关闭 */
        obj.find(".topBarClose").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            /** 判断是否在协同 */
            _dmStore.share.syn.hintQuitSynergy(function () {
                that.clear();
            });
            /** 关闭水印，用户、日期、显示透明度 */
            _dmTool.watermark.hide();
        }));

        /** 返回 */
        obj.find(".topBarBack").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            /** 判断是否在协同 */
            _dmStore.share.syn.hintQuitSynergy(function () {
                that.clear();
            });
            /** 关闭水印，用户、日期、显示透明度 */
            _dmTool.watermark.hide();
        }));

        /** 协同按钮 */
        obj.find(".fShareBtn").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            that.trigger("shareBtn", {});
        }))

        /** 查看原文件 */
        obj.find(".fFileBtn").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            if ((_dmTool.equipmentType.sysType == 'gc' || _dmTool.equipmentType.sysType == 'winqt' || _dmTool.equipmentType.sysType == 'win') && dm.isInClient) {
                _dmTool.loadTip.show(i18next.t("加载中！"));
            }
            _dmStore.file.searchFile(_dmStore.xlsx.xlsxView.state.fId, function (_fItem) {
                if (!_fItem || _dmStore.xlsx.xlsxView.state.fId != _fItem.id) {
                    _dmTool.tip.show("不是最新文件，请关闭重新查看！");
                    _dmTool.loadTip.hide();
                    return
                }
                if (_fItem.originalFileIsDownload == "openOriginalFile") {
                    _dmTool.tip.show("等待下载，暂不支持查看！");
                    _dmTool.loadTip.hide();
                    return
                }
                _dmClient.set.openFile(_dmStore.xlsx.xlsxView.state.fId)
            }, true)
        }))

        /** 点击遮罩时的提示 */
        obj.find(".filePageShade").unbind().bind("click touchstart", $.debounce(dm.clickDelay, function (event) {
            event.preventDefault();
            _dmTool.tip.show("主持模式，无法操作！");
        }))

        that.initBtn();
        that.loadFun();
    };

    // dom初始化
    this.domInit = function (_dom) {

        if (!$("#xlsxPage").length) {
            $(_dom).append(`
                <div id="xlsxPage" class="uiPage bg">
                    <div>
                        <div class="xlsxPage">
                            <div class="topBtn">
                                <div class="topBarBack">
                                    <i></i>
                                    <span>`+ i18next.t("返回") + `</span>
                                </div>
                                <div class="topBarClose">
                                    <i></i>
                                </div>
                            </div>

                            <!-- 遮罩 -->
                            <div class="filePageShade"></div>

                            <!-- 功能区 -->
                            <div class="filePageBtn">
                                <!-- 右下角按钮  -->
                                <div class="filePageBtnBR">
                                    <div class="pFileBtn fShareBtn">
                                        <i></i>
                                        <span>`+ i18next.t("协同") + `</span>
                                    </div>
                                    <div class="pFileBtn fFileBtn">
                                        <i></i>
                                        <span>`+ i18next.t("原文件") + `</span>
                                    </div>
                                </div>
                            </div>

                            <!-- 横基准线 -->
                            <div class="crosswiseMarkLine">
                                <!-- <label>移动区域</label> -->
                                <label></label>
                            </div>

                            <!-- 竖基准线 -->
                            <div class="verticalMarkLine">
                                <!-- <label>移动区域</label> -->
                                <label></label>
                            </div>

                            <iframe scrolling="yes" class="xlsxPageDiv" id="xlsxPageDiv"></iframe>
                        </div>
                    </div>
                </div>`);
        }
    };

    /** 加载页面内容 */
    this.loadFun = function () {
        var that = this;
        /** 处理路径 */
        that.pathlocal(that.state.src, that.state.childSrc, function (fSrc, fChildSrc) {
            /** 禁止当前事件发送websocket 一次性的 */
            that.status.xlsxFileOperate = true

            that.status.nowIframe = document.getElementById('xlsxPageDiv');
            that.status.nowIframe.src = fSrc;

            var y = (that.status.nowIframe.contentWindow || that.status.nowIframe.contentDocument);
            if (y.document) y = y.document;
            y.body.style.backgroundColor = "#ffffff";

            /** tag1-o(不关闭的tag必须成双出现，下一个关闭弹窗的指令在：tag1-c) */
            obj.find(".iframeDiv").show();

            /** 加载sheet页内容 */
            that.loadIframeFun(that.status.nowIframe, function () {
                /** 监听表单切换以及滚动事件 */
                setTimeout(function () {
                    /** 禁止当前事件发送websocket 一次性的 */
                    that.status.xlsxFileOperate = true;
                    that.status.isShow = true;

                    that.simuChange(fChildSrc);

                    /** 判断如果是单表 */
                    if (window.frames[0].window.frames['frSheet']) {
                    } else {
                        /** 如果是第一次打开 判断是否有有滚动到指定位置 */
                        $(that.status.frameWidow).scrollTop(that.status.scrollTop1).scrollLeft(that.status.scrollLeft1)
                        that.status.scrollTop1 = 0;
                        that.status.scrollLeft1 = 0;
                    }
                    _dmTool.loadTip.hide();
                }, 1500)
            });
        });
    };

    /** 关闭文件 */
    this.clear = function (callback) {
        var that = this;

        // 打开xlsx文件进行记录日志
        _dmApi.user.setUploadLog({
            "logEvent": _dmApi.config.enums.logEventType?.file,
            "logLevel": _dmApi.config.enums.logLevelType?.info,
            "logTitle": "关闭文件",
            "logMemo": _dmApi.user.nickname + "关闭" + that.state.title + "文件",
            "sourceModule": "MENU-FOLD",
        })


        /** 关闭协同 */
        that.shareBtnFun("exit");

        if (callback) {
            that.trigger("shareClose", {});
            callback()
        } else {
            that.trigger("close", {});
        }

        /** 清空当前打开文件的id */
        that.state.fId = 0;
        that.state.fuid = "";
        that.state.src = "";
        that.state.childSrc = "";

        /** 清除表的状态 */
        that.status.isShow = false;
        that.status.scrollTop = 0;
        that.status.scrollLeft = 0;

        that.line.page.line = 0;
        that.line.page.markPos = 0;

        // 被协同时，关闭，返回本地
        if (_dmStore.share.get.syn.status) {
            _dmStore.share.get.syn.isSingle = true;
        }
        _dmStore.share.shareTipUi();

        obj.removeClass("active");

        var iframe = $(".xlsxPageDiv");
        iframe.attr('src', 'about:blank');
        iframe.remove();
        obj.find(".xlsxPage").append('<iframe scrolling="yes" class="xlsxPageDiv" id="xlsxPageDiv"></iframe>');

        obj.remove();

        if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen) {
            dm.showModule("YTWJ");
        }
    };

    /** 路径处理 */
    this.pathlocal = function (fileSrc, fileChildSrc, fn) {
        var that = this;
        /** 不处理路径，使用在线查看 */
        fn(fileSrc, fileChildSrc);
    };

    /** 处理ios情况中的遮罩问题 type show显示  hide 隐藏 */
    this.xlsxShapeShow = function (type) {
        var that = this;
        if (type == "show") {
            /** 显示协同遮罩 */
            obj.find(".filePageShade").show()
            // if(_dmTool.equipmentType.sysType == "ios"){
            //     obj.find(".iframeDivMC").css("overflow","hidden")
            // }
        } else {
            /** 显示协同遮罩 */
            obj.find(".filePageShade").hide()
            // if(_dmTool.equipmentType.sysType == "ios"){
            //     obj.find(".iframeDivMC").css("overflow","scroll")
            // }
        }
    };

    /** 判断是否有sheet页 */
    this.moreFun = function () {
        var that = this;
        /** 判断文件是否跨域 */
        try {
            if (window.frames[0].window.frames['frSheet']) {
                if (window.frames[0].window.frames['frSheet'].location.href) {
                    var frsheets = true;
                }
            }
        } catch (e) {
            // systemUi.closeUnity();
            // if(e.message.indexOf("cross-origin")>-1){
            //     _dmTool.tipInfo.show("warning", "Excel文件跨域访问，无法使用！");
            // }else {
            //     _dmTool.tip.show(e.message)
            // }
            // return false;
        }
        if (window.frames[0].window.frames['frSheet']) {
            that.status.frameWidow = window.frames[0].window.frames['frSheet'];

            that.state.childSrc = that.status.frameWidow.location.href;
            /** 如果是第一次打开 判断是否有有滚动到指定位置 */
            if (that.status.firstOpen) {
                $(that.status.frameWidow).scrollTop(that.status.scrollTop1).scrollLeft(that.status.scrollLeft1)
                that.status.scrollTop1 = 0
                that.status.scrollTop2 = 0
                that.status.firstOpen = false
            } else {
                /** 每一次切换后表格后重置滚动的距离 */
                that.status.scrollTop = 0
                that.status.scrollLeft = 0
            }
            /** 代码触发切换表格不在发websocket */
            if (!that.status.xlsxFileOperate) {
                /** 切换表格如果是协同人触发 或者 是开启同步时的人员 */
                if ((_dmStore.share.set.syn.status) || (_dmStore.share.get.syn.status && !_dmStore.share.get.syn.synControl)) {
                    that.trigger("changeSheet", {});
                }
                else {

                }
            } else {
                that.status.xlsxFileOperate = false
            }
            /** 初始化滚动到指定位置 */
            that.scrollFun(that.status.frameWidow);
            that.addEventFun();
        }
        else {
            var iframe = document.getElementById('xlsxPageDiv');
            that.status.frameWidow = iframe.contentWindow
            that.scrollFun(iframe.contentWindow)
        }
    };

    /** ios监听模拟滚动 */
    this.scrollLeftTop = function () {
        var that = this;
        var top;
        var left;
        console.log("监听赋予ios")
        obj.find("#iframeDiv .iframeDivMC").scroll(function () {
            console.log("ios滚动监听")
            var thats = this
            clearTimeout(that.status.xlsxTime);
            that.status.xlsxTime = null;
            that.status.xlsxTime = setTimeout(function () {
                top = $(thats).scrollTop()
                left = $(thats).scrollLeft()

                that.status.scrollTop = top | 0
                that.status.scrollLeft = left | 0

                /** 代码触发滚动不在发websocket */
                if (!that.status.xlsxFileOperate) {
                    /** 滚动表格如果是协同人触发 或者 是开启同步时的人员 */
                    if (_dmStore.share.set.syn.status || (_dmStore.share.get.syn.status && !_dmStore.share.get.syn.synControl)) {
                        that.trigger("scroll", {});
                    }
                } else {
                    that.status.xlsxFileOperate = false
                }
            }, 100)

        })
    };


    /** 监听滚动 */
    this.scrollFun = function (frameWidow) {
        var that = this;
        $(frameWidow).scroll(function () {
            if (that.status.xlsxTime != null) {
                clearTimeout(that.status.xlsxTime);
            }
            that.status.xlsxTime = null;

            that._treatBaseline()
            that._treatBaseline1()
            that.status.xlsxTime = setTimeout(function () {
                that.status.scrollTop = $(frameWidow).scrollTop() || 0
                that.status.scrollLeft = $(frameWidow).scrollLeft() || 0

                /** 代码触发滚动不在发websocket */
                if (!that.status.xlsxFileOperate) {
                    /** 滚动表格如果是协同人触发 或者 是开启同步时的人员 */
                    if (_dmStore.share.set.syn.status || (_dmStore.share.get.syn.status && !_dmStore.share.get.syn.synControl)) {
                        that.trigger("scroll", {});
                    } else {

                    }
                } else {
                    that.status.xlsxFileOperate = false
                }
            }, 100);

        })
    };

    /** 遍历监听sheet页对象 */
    this.addEventFun = function () {
        var that = this;
        var elemIframList = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet');
        for (var i = 0; i < elemIframList.length; i++) {
            that.initIframeChange(elemIframList[i]);
        }
        /** sheet切换卡样式设置 */
        var iframe = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frTabs')[0];
        var body = iframe.contentWindow.document.body;
        $(body).css({ "height": "39px", "overflow": "hidden" }).find("a").css({ "width": "auto", "min-width": "100px", "height": "100px", "line-height": "39px", "text-align": "center", "display": "block", "padding": "0 10px" });
        $(body).css({ "height": "39px", "overflow": "hidden" }).find("small").css({ "display": "flex" })
    };

    /** 监听sheet页切换 */
    this.initIframeChange = function (elemIfram) {
        var that = this;
        if (window.MutationObserver || window.webkitMutationObserver) {
            /** chrome */
            var callback = function (mutations) {
                mutations.forEach(function (mutation, index) {
                    that.iframeSrcChanged(mutation.oldValue, mutation.target.src, mutation.target);
                });
            };
            if (window.MutationObserver) {
                var observer = new MutationObserver(callback);
            } else {
                var observer = new webkitMutationObserver(callback);
            }
            observer.observe(elemIfram, {
                attributes: true,
                attributeOldValue: true
            });
        } else if (elemIfram.addEventListener) {
            /** Firefox, Opera and Safari */
            elemIfram.addEventListener("DOMAttrModified", function (event) { that.iframeSrcChanged(event.prevValue, event.newValue, event.target); }, false);
        } else if (elemIfram.attachEvent) {
            /** Internet Explorer */
            elemIfram.attachEvent("onpropertychange", function (event) { that.iframeSrcChanged(event.prevValue, event.newValue, event.target); });
        }
        if (_dmTool.equipmentType.sysType == "ios") {
            obj.find("#iframeDiv .iframeDivMC").scrollTop(0).scrollLeft(0)
        }
    };

    /** sheet页切换结果 */
    this.iframeSrcChanged = function (oldValue, newValue, iframeObj) {
        var that = this;
        console.log('旧地址：' + oldValue);
        console.log('新地址：' + newValue);
        if (newValue.indexOf('aaaa') > -1) {
            console.log('有危险，请马上离开……')
            /** 钓鱼地址，恢复原url */
            iframeObj.src = oldValue;
        } else {
            console.log('安全地址，允许跳转……');
            /** 初始化监听 */
            var frameWidow = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0];
            that.status.firstOpen = true
            that.loadIframeFun(frameWidow)
        }
    };
    /** iframe加载状态 */
    this.loadIframeFun = function (iframe, callback) {
        var that = this;
        if (iframe.attachEvent) {
            /** IE */
            iframe.attachEvent("onload", function () {
                that.moreFun();
                that._treatBaseline()
                that._treatBaseline1()
                if (callback) {
                    callback()
                }
            });
        } else {
            /** 非IE */
            iframe.onload = function () {
                that.moreFun();
                that._treatBaseline()
                that._treatBaseline1()
                if (callback) {
                    callback()
                }
            };
        }
    };

    /** 模拟方法 */
    this.simuChange = function (url) {
        var that = this;
        var div = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0];
        $(div).attr("src", url);
    };

    /** 被协同 */
    this.beShareFun = function (_data) {

        var that = this;

        /** 计算基准线给与的数据 */
        var _page_top = 0;

        /** 分享頁面與當前頁面按照比例處理 无缩放 */
        var _share_page_top = _data.scrollTop * 1;
        /**
         * 獲取當前也相對與父級容器所在高度
         * var _page_rel_parent_top = - $(that.status.frameWidow).scrollTop();
         */
        var _page_rel_parent_top = 0
        if (window.frames[0].window.frames['frSheet']) {
            var _v0 = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.offsetHeight - _page_rel_parent_top - _share_page_top;
            var bottom = 47
        } else {
            var _v0 = document.getElementById("xlsxPageDiv").contentWindow.document.body.offsetHeight - _page_rel_parent_top - _share_page_top;
            var bottom = 0
        }

        var _v1;
        var _v2;


        that.line.page.markPos = obj.height() / 2;



        /** 根據當前頁面的基準綫情況來計算頁TOP值 */
        if ((_page_rel_parent_top + _share_page_top) <= that.line.page.markPos * 2) {

            _page_top = (_page_rel_parent_top + _share_page_top) / 2;

            if (_data.markPos != undefined) {
                _share_page_top = _share_page_top - _data.line
            }
        } else if (_v0 < that.line.page.markPos * 2) {
            _v1 = that.line.page.markPos * 2 - _v0;
            _v2 = _page_rel_parent_top + _share_page_top - _v1;
            _page_top = _v2 + _v1 / 2;

            /** 47 为底部切换栏的高度 */
            _page_top -= that.line.page.markPos - bottom;

            if (_data.markPos != undefined) {
                if (_data.markPos == _data.line) {
                    _share_page_top = (_share_page_top - _data.markPos) + _data.markPos - that.line.page.markPos + bottom
                } else {
                    _share_page_top = _share_page_top - _data.markPos
                }

            }

        } else {

            _page_top = _page_rel_parent_top + _share_page_top - that.line.page.markPos;
        }

        switch (_data.type) {
            /** 打开xlsx文件 */
            case _dmStore.xlsx.XlsxEnum.Open: {
                /** that.status.scrollTop1 = _data.scrollTop */

                // if(_data.markPos==_data.line){

                // }
                var scrollTop = that.calculateBase(_data)
                var scrollLeft = that.calculateBase1(_data)
                that.status.scrollTop1 = scrollTop
                that.status.scrollLeft1 = scrollLeft
                that.bShareFun(true, _data.model);
                break;
            }
            /** 关闭xlsx文件 */
            case _dmStore.xlsx.XlsxEnum.Close: {
                that.clear();
                break;
            }
            /** 滚动xlsx文件 */
            case _dmStore.xlsx.XlsxEnum.Scroll: {
                that.status.xlsxFileOperate = true

                var scrollTop = that.calculateBase(_data)
                var scrollLeft = that.calculateBase1(_data)


                /** 判断当前是ios还是安卓  true为ios */
                if (_dmTool.equipmentType.sysType == "ios") {
                    /** $("#iframeDiv .iframeDivMC").scrollTop(_data.scrollTop).scrollLeft(_data.scrollLeft) */
                    $("#iframeDiv .iframeDivMC").scrollTop(Math.abs(scrollTop)).scrollLeft(Math.abs(scrollLeft))
                } else {
                    /** $(that.status.frameWidow).scrollTop(_data.scrollTop).scrollLeft(_data.scrollLeft) */
                    $(that.status.frameWidow).scrollTop(Math.abs(scrollTop)).scrollLeft(Math.abs(scrollLeft))
                }
                break;
            }
            /** 切换底部xlsx文件 */
            case _dmStore.xlsx.XlsxEnum.ChangeSheet: {
                that.status.xlsxFileOperate = true
                that.simuChange(dm.clientPath + _data.childSrc);
                /** 判断当前是ios还是安卓  true为ios */
                if (_dmTool.equipmentType.sysType == "ios") {
                    $("#iframeDiv .iframeDivMC").scrollTop(0).scrollLeft(0)
                }
                break;
            }
            /** 打开关闭讨论功能 */
            case _dmStore.xlsx.XlsxEnum.Model: {
                that.bShareFun(true, _dmStore.share.get.syn.synControl);
                break;
            }
        }
    };

    // 处理横向基准线的数据 并且进行计算
    this.calculateBase = function (_data) {
        var that = this

        // 计算基准线给与的数据
        var _page_top = 0;

        if (_data == null) {
            return _page_top
        }

        //分享頁面與當前頁面按照比例處理 无缩放
        var _share_page_top = _data.scrollTop * 1;
        that.status.shareTop = _share_page_top
        //獲取當前也相對與父級容器所在高度
        // var _page_rel_parent_top = - $(that.status.frameWidow).scrollTop();
        var _page_rel_parent_top = 0

        var xlsxPageHeight = 0;

        // if(that.status.isShowXlsx){

        //     if (window.frames[0].window.frames['frSheet']) {
        //         xlsxPageHeight=document.getElementById("iframeDivM").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.offsetHeight
        //     }else{
        //         xlsxPageHeight=document.getElementById("iframeDivM").contentWindow.document.body.offsetHeight
        //     }
        // }else{
        xlsxPageHeight = _data.xlsxPageHeight
        // }


        if (window.frames[0].window.frames['frSheet']) {
            var bottom = 47
        } else {
            var bottom = 0
        }

        var _v0 = xlsxPageHeight - _page_rel_parent_top - _share_page_top;

        var _v1;
        var _v2;


        that.verticalLine.page.markPos = obj.height() / 2;

        that.status.oldWidthScalc = _data.widthScalc;
        //根據當前頁面的基準綫情況來計算頁TOP值
        if ((_page_rel_parent_top + _share_page_top) <= that.verticalLine.page.markPos * 2) {
            if (xlsxPageHeight < (obj.height() - bottom) * 2) {
                if (that.status.widthScalc == 0) {
                    gap = xlsxPageHeight - (obj.height() - bottom)
                    that.status.widthScalc = gap / (obj.height() - bottom)

                }

                if (that.status.widthScalc.toFixed(2) != _data.widthScalc.toFixed(2)) {
                    _page_top = (_page_rel_parent_top + _share_page_top) / (1 + that.status.widthScalc) * that.status.widthScalc;
                } else {
                    _page_top = (_page_rel_parent_top + _share_page_top) / (1 + _data.widthScalc) * _data.widthScalc;
                }

            } else {
                _page_top = (_page_rel_parent_top + _share_page_top) / 2;
            }


            if (_data.markPos != undefined) {
                _share_page_top = _share_page_top - _data.line
            }
        } else if (_v0 < that.verticalLine.page.markPos * 2) {
            if (xlsxPageHeight < (obj.height() - bottom) * 2) {

                if (that.status.widthScalc.toFixed(2) != _data.widthScalc.toFixed(2)) {
                    _page_top = _share_page_top / (1 + that.status.widthScalc) * that.status.widthScalc
                } else {
                    _page_top = _share_page_top / (1 + _data.widthScalc) * _data.widthScalc
                }

                // _page_top=_page_top-bottom

                var posT = parseFloat(((-_page_top / (xlsxPageHeight - that.verticalLine.page.markPos * 2)) * -100).toFixed(2));

                if (posT >= 100) {
                    var topNum = $(that.status.frameWidow).scrollTop() + $(".crosswiseMarkLine").position().top
                    var top = _share_page_top - topNum
                    // var left=obj.width()*that.status.heightScalc
                    obj.find(".crosswiseMarkLine").css({
                        "top": top + $(".crosswiseMarkLine").position().top + "px"
                    });
                }



            } else {
                _v1 = that.verticalLine.page.markPos * 2 - _v0;
                _v2 = _page_rel_parent_top + _share_page_top - _v1;
                _page_top = _v2 + _v1 / 2;
                if (_data.xlsxPageHeight != undefined) {
                    bottom = 47
                }
                // 47 为底部切换栏的高度
                _page_top -= that.verticalLine.page.markPos - bottom;

                var fileGap = xlsxPageHeight - _data.xlsxPageHeight

                _page_top = _page_top - fileGap * 0.5
            }

            if (_data.markPos != undefined) {
                if (_data.markPos == _data.line) {
                    _share_page_top = (_share_page_top - _data.markPos) + _data.markPos - that.verticalLine.page.markPos + bottom
                } else {
                    _share_page_top = _share_page_top - _data.markPos
                }
            }
        } else {
            _page_top = _page_rel_parent_top + _share_page_top - that.verticalLine.page.markPos;
        }


        var fileGap = xlsxPageHeight - _data.xlsxPageHeight
        var fileGapScalc = _page_top / xlsxPageHeight
        // console.log(fileGap,fileGapScalc,(fileGap*fileGapScalc));
        _page_top = _page_top + (fileGap * fileGapScalc)



        that.status.pageTop = _page_top
        return _page_top
    },

        // 处理竖向基准线的数据 并且进行计算
        this.calculateBase1 = function (_data) {
            var that = this
            // 计算基准线给与的数据
            var _page_left = 0;

            if (_data == null) {
                return _page_left
            }

            //分享頁面與當前頁面按照比例處理 无缩放
            var _share_page_left = _data.scrollLeft * 1;
            that.status.shareLeft = _share_page_left
            //獲取當前也相對與父級容器所在高度
            // var _page_rel_parent_left = - $(that.status.frameWidow).scrollTop();
            var _page_rel_parent_left = 0
            // console.log(document.getElementById("iframeDivM").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.offsetHeight)
            var xlsxPageWidth = 0;

            // if(that.status.isShowXlsx){
            //     if (window.frames[0].window.frames['frSheet']) {
            //         xlsxPageWidth=document.getElementById("iframeDivM").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.childNodes[1].offsetWidth
            //     }else{
            //         // xlsxPageWidth=document.getElementById("iframeDivM").contentWindow.document.body.offsetHeight

            //         xlsxPageWidth=document.getElementById("iframeDivM").contentWindow.document.getElementsByTagName('table')[0].offsetWidth
            //     }
            // }else{
            xlsxPageWidth = _data.xlsxPageWidth
            // }

            var bottom = 0

            var _v0 = xlsxPageWidth - _page_rel_parent_left - _share_page_left;

            var _v1;
            var _v2;

            that.line.page.markPos = obj.width() / 2;

            that.status.oldHeightScalc = _data.heightScalc;

            //根據當前頁面的基準綫情況來計算頁TOP值
            if ((_page_rel_parent_left + _share_page_left) <= that.line.page.markPos * 2) {

                if (that.status.heightScalc != 1) {
                    _page_left = (_page_rel_parent_left + _share_page_left) / (1 + _data.heightScalc) * _data.heightScalc;
                } else {
                    _page_left = (_page_rel_parent_left + _share_page_left) / 2;
                }

                if (_data.markPos != undefined) {
                    _share_page_left = _share_page_left - _data.line
                }
            } else if (_v0 < that.line.page.markPos * 2) {
                if (that.status.heightScalc != 1) {
                    _page_left = _share_page_left / (1 + _data.heightScalc) * _data.heightScalc

                    var posT = parseInt((-_page_left / (xlsxPageWidth - that.line.page.markPos * 2)) * -100);

                    if (posT >= 100) {
                        var leftNum = $(that.status.frameWidow).scrollLeft() + $(".verticalMarkLine").position().left
                        var left = _share_page_left - leftNum
                        // var left=obj.width()*that.status.heightScalc
                        obj.find(".verticalMarkLine").css({
                            "left": left + $(".verticalMarkLine").position().left + "px"
                        });
                    }

                } else {
                    _v1 = that.line.page.markPos * 2 - _v0;
                    _v2 = _page_rel_parent_left + _share_page_left - _v1;
                    _page_left = _v2 + _v1 / 2;

                    // 47 为底部切换栏的高度
                    _page_left -= that.line.page.markPos - bottom;

                    var fileGap = xlsxPageWidth - _data.xlsxPageWidth

                    _page_left = _page_left - fileGap / 2

                }
                if (_data.markPos != undefined) {
                    if (_data.markPos == _data.line) {
                        _share_page_left = (_share_page_left - _data.markPos) + _data.markPos - that.line.page.markPos + bottom
                    } else {
                        _share_page_left = _share_page_left - _data.markPos
                    }
                }
            } else {
                _page_left = _page_rel_parent_left + _share_page_left - that.line.page.markPos;
            }

            var fileGap = xlsxPageWidth - _data.xlsxPageWidth
            var fileGapScalc = _page_left / xlsxPageWidth
            // console.log(fileGap,fileGapScalc,(fileGap*fileGapScalc));
            _page_left = _page_left + (fileGap * fileGapScalc)

            that.status.pageLeft = _page_left

            return _page_left
        },

        /** 默认显示按钮，初始化 */
        this.initBtn = function () {
            var that = this;
            obj.find(".topBarClose").show();
            obj.find(".topBarBack").hide();
            obj.find(".fShareBtn").show();
            obj.find(".fFileBtn").show();
            /** 隐藏遮罩 */
            that.xlsxShapeShow("hide");

            _dmStore.file.searchFile(that.state.fId, function (item) {
                // 后台配置不支持 文件限制 在线访问 openharmony 不显示原文件按钮
                if (!(item.supportMode.source || item.supportMode.online) || !(item.accessLimit & _dmApi.config.enums.datumAllowOpt.modify) || dm.isWebBrowse || _dmTool.equipmentType.sysTypeItem == "openHarmony") {
                    obj.find(".fFileBtn").addClass("hideFileBtn");
                }
            })
        };

    /** 发起协同弹框按钮执行方法，e切换模式,t不管当前状态，直接再发起一次协同（白板取消批注时） */
    this.shareBtnFun = function (e, t) {
        var that = this;
        /** 开始分享 */
        var shareStartFun = function () {
            that.trigger("share", {
                status: true
            })
        };

        var logTitle = ''
        var logMemo = ''

        var statusT = obj.find(".fShareBtn").hasClass("active");
        switch (e) {
            /** 取消 */
            case "exit":
                /** 判断是打开协同还是关闭协同 */
                if (statusT) {

                    logTitle = "关闭文件"
                    logMemo = _dmApi.user.nickname + '关闭' + that.state.title + "  协同文件"

                    obj.find(".fShareBtn").removeClass("active shareHost shareDiscuss");

                    that.trigger("share", {
                        status: false,
                        /** 通过原文件截屏，取消批注时，是否只关闭白板协同 */
                        type: t
                    })
                    /** 非被协同状态 */
                    that.bShareFun(false);

                }
                break;
            /** 主持模式 */
            case "host":

                logTitle = "发起协同"
                logMemo = _dmApi.user.nickname + '以主持模式协同' + that.state.title + "文件"

                _dmStore.share.syn.synModel(true);
                /** 判断是打开协同还是关闭协同 或再次发起 */
                if (!statusT || t) {
                    shareStartFun();
                }

                if (obj.find(".fShareBtn").hasClass("shareDiscuss")) {
                    obj.find(".fShareBtn").removeClass("shareDiscuss");
                }
                obj.find(".fShareBtn").addClass("active shareHost");
                setTimeout(function () {
                    that.bShareFun(true, true);
                }, 300)

                that.trigger("shareType", {})

                break;
            /** 讨论模式 */
            case "discuss":

                logTitle = "发起协同"
                logMemo = _dmApi.user.nickname + '以讨论模式协同' + that.state.title + "文件"

                _dmStore.share.syn.synModel(false);
                /** 判断是打开协同还是关闭协同 或再次发起 */
                if (!statusT || t) {
                    shareStartFun();
                }
                if (obj.find(".fShareBtn").hasClass("shareHost")) {
                    obj.find(".fShareBtn").removeClass("shareHost");
                }
                obj.find(".fShareBtn").addClass("active shareDiscuss");
                setTimeout(function () {
                    that.bShareFun(true, false);
                }, 300)

                that.trigger("shareType", {})
                break;
        }
        if (logTitle) {
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.file,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": logTitle,
                "logMemo": logMemo,
                "sourceModule": "MENU-FOLD",
            })
        }
    };

    /*处理横向基准线*/
    this._treatBaseline = function () {
        var that = this;
        // 监听滚动
        if (that.status.pageTop != 0) {
            var fSc = - that.status.pageTop;
        } else {
            var fSc = - $(that.status.frameWidow).scrollTop();
        }

        // 单表和多表的内容区分
        if (window.frames[0].window.frames['frSheet']) {
            // 多表获取内容高度
            var fH = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.offsetHeight;
            var bottom = 47
        } else {
            var fH = document.getElementById("xlsxPageDiv").contentWindow.document.body.offsetHeight;
            var bottom = 0
        }

        // 47为底部切换栏的高度  obj.height()  obj.height()
        var pH = obj.height() - bottom;

        that.line.page.markPos = obj.height() / 2;

        var t = false
        // 页面过小时，处理滚动位置问题
        if (pH * 2 >= fH) {
            // var posT = parseInt((fSc / (fH - pH)) * -100);
            var posT = parseFloat(((fSc / (fH - pH)) * -100).toFixed(2));

            if (posT > 100 && that.status.oldWidthScalc == 1) {
                var topNum = $(that.status.frameWidow).scrollTop() + $(".crosswiseMarkLine").position().top
                var top = that.status.shareTop - topNum
                // var left=obj.width()*that.status.heightScalc
                obj.find(".crosswiseMarkLine").css({
                    "top": top + $(".crosswiseMarkLine").position().top + "px"
                });

                return false;
            }


            posT = posT < 0 ? 0 : (posT > 100 ? 100 : posT);
            that.line.page.line = posT * pH / 100;
            t = true

            if (that.status.oldWidthScalc == 1 && that.status.widthScalc != 1) {
                posT = posT * that.status.widthScalc
            }



        }
        else {
            // 头部连带滚动
            if (that.line.page.markPos + fSc >= 0) {
                that.line.page.line = -fSc;
            }
            // 尾部连带滚动
            else if (pH - that.line.page.markPos >= fH - (pH - fSc)) {
                that.line.page.line = pH - (fH - (pH - fSc));
            } else {
                that.line.page.line = that.line.page.markPos;
            }
        }


        if (that.line.page.line != 0) {
            that.state.widthScalc = -fSc / that.line.page.line
        }

        // if(t){
        //     obj.find(".verticalMarkLine").css({
        //         "top": posT + "%"
        //     });
        // }else{

        // 初始化还原 pageTop 的值
        that.status.pageTop = 0

        obj.find(".crosswiseMarkLine").css({
            "top": that.line.page.line + "px"
        });
        // }

    };

    /*处理竖向基准线*/
    this._treatBaseline1 = function () {
        var that = this
        // 监听滚动
        if (that.status.pageLeft != 0) {
            var fSc = - that.status.pageLeft;
        } else {
            // 监听滚动
            var fSc = - $(that.status.frameWidow).scrollLeft();
        }

        // 单表和多表的内容区分
        if (window.frames[0].window.frames['frSheet']) {
            // 多表获取内容宽度
            var fH = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.childNodes[1]?.offsetWidth;
            //     var bottom=47
        } else {
            // var fH = document.getElementById("iframeDivM").contentWindow.document.body.offsetHeight;
            var fH = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByTagName('table')[0]?.offsetWidth
            //     var bottom=0
        }

        // 47为底部切换栏的高度
        var pH = obj.width();

        that.verticalLine.page.markPos = obj.width() / 2;



        var t = false

        // 页面过小时，处理滚动位置问题
        if (pH * 2 >= fH) {

            var posT = parseFloat(((fSc / (fH - pH)) * -100).toFixed(2));


            if (posT > 100 && that.status.oldHeightScalc == 1) {

                var leftNum = $(that.status.frameWidow).scrollLeft() + $(".verticalMarkLine").position().left
                var left = that.status.shareLeft - leftNum
                // var left=obj.width()*that.status.heightScalc
                obj.find(".verticalMarkLine").css({
                    "left": left + $(".verticalMarkLine").position().left + "px"
                });

                return false;
            }

            posT = posT < 0 ? 0 : (posT > 100 ? 100 : posT);
            that.verticalLine.page.line = posT * pH / 100;
            t = true

            if (that.status.oldHeightScalc == 1 && that.status.heightScalc != 1) {
                posT = posT * that.status.heightScalc
            }

            if (that.verticalLine.page.line != 0) {
                that.status.heightScalc = -fSc / that.verticalLine.page.line
            }

        }
        else {
            // 头部连带滚动
            if (that.verticalLine.page.markPos + fSc >= 0) {
                that.verticalLine.page.line = -fSc;
                that.status.heightScalc = 1
            }
            // 尾部连带滚动
            else if (pH - that.verticalLine.page.markPos >= fH - (pH - fSc)) {
                that.verticalLine.page.line = pH - (fH - (pH - fSc));
                that.status.heightScalc = 1
            } else {
                that.verticalLine.page.line = that.verticalLine.page.markPos;
                that.status.heightScalc = 1
            }
        }
        that.status.pageLeft = 0
        if (t) {
            obj.find(".verticalMarkLine").css({
                "left": posT + "%"
            });
        } else {
            obj.find(".verticalMarkLine").css({
                "left": that.verticalLine.page.line + "px"
            });
        }
    },


        /*处理基准线*/
        // this._treatBaseline = function () {
        //     var that = this;

        //     /** 监听滚动 */
        //     var fSc = - $(that.status.frameWidow).scrollTop();
        //     /** 单表和多表的内容区分 */
        //     if (window.frames[0].window.frames['frSheet']) {
        //         /** 多表获取内容高度 */
        //         var fH = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.offsetHeight;
        //         var bottom = 47
        //     } else {
        //         var fH = document.getElementById("xlsxPageDiv").contentWindow.document.body.offsetHeight;
        //         var bottom = 0
        //     }

        //     /** 47为底部切换栏的高度 */
        //     var pH = obj.height() - bottom;

        //     that.line.page.markPos = obj.height() / 2;

        //     /** 页面过小时，处理滚动位置问题 */
        //     if (pH * 2 >= fH) {
        //         var posT = parseInt((fSc / (fH - pH)) * -100);
        //         posT = posT < 0 ? 0 : (posT > 100 ? 100 : posT);
        //         that.line.page.line = posT * pH / 100;
        //     }
        //     else {
        //         /** 头部连带滚动 */
        //         if (that.line.page.markPos + fSc >= 0) {
        //             that.line.page.line = -fSc;
        //         }
        //         /** 尾部连带滚动 */
        //         else if (pH - that.line.page.markPos >= fH - (pH - fSc)) {
        //             that.line.page.line = pH - (fH - (pH - fSc));
        //         } else {

        //             that.line.page.line = that.line.page.markPos;
        //         }
        //     }
        //     obj.find(".crosswiseMarkLine").css({
        //         "top": that.line.page.line + "px"
        //     });
        // }

        /** 协同或被协同时的状态等控制,e是否协同中，t协同模式，true 主持，false 讨论 */
        this.bShareFun = function (e, t) {
            if (e) {
                /** 是否为发起方 */
                if (_dmStore.share.set.syn.status) {
                    obj.find(".topBarClose").show();
                    obj.find(".topBarBack").hide();
                    obj.find(".fFileBtn").hide();
                    if (t) {
                        _dmTool.tip.show("请开始主持会议");
                    }
                    else {
                        _dmTool.tip.show("您已发起讨论");
                    }
                }
                else {
                    obj.find(".topBarBack").hide();
                    obj.find(".fFileBtn").hide();
                    /** 判断当前是否是大屏 */
                    if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                        obj.find(".topBarClose").hide();
                    } else {
                        obj.find(".topBarClose").show();
                    }

                    obj.find(".fShareBtn").hide();
                    _dmStore.share.syn.beSynModel(t);
                    var shareUserName = _dmStore.user.getUserInfo(_dmStore.share.get.syn.userId).nickname;
                    if (t) {
                        _dmTool.tip.show(shareUserName + i18next.t("开始主持会议"));
                        obj.find(".filePageShade").show();
                    }
                    else {
                        _dmTool.tip.show(shareUserName + i18next.t("发起了讨论"));
                        obj.find(".filePageShade").hide()
                    }
                }
            } else {
                obj.find(".fFileBtn").show()
                obj.find(".topBarClose").show()
                obj.find(".fShareBtn").show()
                obj.find(".filePageShade").hide();
            }
            // 左上角标识
            _dmStore.share.shareTipUi();
        };

    /** 处理文件的路径 */
    this.deskUrlToDataSource = function (url) {
        var that = this;
        if (url && url.trim().length > 0) {
            var index = url.indexOf("/UploadFile");
            if (index > -1) {
                return window.location.host + url.substring(index)
            } else {
                return url;
            }
        } else {
            return url;
        }
    };

    this.init();

}

$(function () {
    /** 输出对象集合 */
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
        _dmStore = objectArg.dmStore;
        /** 事件监听 */
        xlsxUi.prototype = _dmTool.triggerBind();
    })
})
window.xlsxUi = xlsxUi;
