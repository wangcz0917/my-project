/** 个人中心用户批注文件 */
let _dmTool, _dmStore, _dmApi, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    fileList: [
        // { id: "1", title: "文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1", size: "1024", ext: "pdf", time: "2024/5/11 12:21:33" },
        // { id: "1", title: "文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1", size: "1024", ext: "doc", time: "2024/5/1 12:21:33" },
        // { id: "1", title: "文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1", size: "1024", ext: "ppt", time: "2024/3/25 12:21:33" },
        // { id: "1", title: "文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1文件1", size: "1024", ext: "png", time: "2024/2/5 12:21:33" },
    ],
    // 资料所属议题id
    datumTopicId: "",
    // 资料所属会议id
    datumMeetingId: "",
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#userFiles",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        pageNo: 1,
        pageSize: 18,
        // 搜索内容
        searchTxt: ''
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).html(`<div id="userFiles">
                <div class="userFilesHeader">
                    <div class="userFilesHeaderSearch">
                        <input type="text" placeholder="`+ i18next.t("搜索文件名称") + `" class="userFilesHeaderSearchInput" />
                    </div>
                </div>
                <div class="userFilesTop">
                    <div>`+ i18next.t("文件名称") + `</div>
                    <div>`+ i18next.t("文件类型") + `</div>
                    <div>`+ i18next.t("文件大小") + `</div>
                    <div>`+ i18next.t("操作时间") + `</div>
                </div>
                <div class="userFilesMain"></div>
            </div>`);
        }
    },
    /** 更新数据 */
    dataFun: function (obj) {
        state.fileList = obj.fileList;
        this.init(this.pSelf);
        this.showFun();
    },
    /** 显示框 */
    showFun: function () {
        $(this.self).addClass("active");
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        if (!state.fileList) {
            state.fileList = [];
        }
        var that = this;
        var fileStr = '';
        for (var i = 0; i < state.fileList.length; i++) {
            let ext = "";
            _dmApi.config.fileExt.map((item) => {
                if (item.id == state.fileList[i].fileFormatId) {
                    ext = item.name.toLowerCase();
                }
            })
            fileStr += `
                <div class="userFilesItem" data-id="`+ state.fileList[i].meetingDatumId + `" data-ext="` + ext + `" data-topicId="` + state.fileList[i].topicId + `" data-meetingId="` + state.fileList[i].meetingId + `">
                    <div class="userFilesItemImg"><span class="fileExt `+ ext + `"></span></div>
                    <div class="userFilesItemMain">`+ state.fileList[i].fileTitle + `</div>
                    <div>` + ext + `</div>
                    <div>` + dm.sizeFormat(state.fileList[i].fileSize) + `</div>
                    <div>`+ (state.fileList[i].updateTime ? _dmTool.timeStatus.timeAgo(new Date(state.fileList[i].updateTime)) : "") + `</div>
                </div>
            `;
        }

        if (!fileStr) {
            fileStr = `
                <div class="notData">
                    <div class="notDataImg"></div>
                    <div class="notDataText">`+ i18next.t("暂无数据") + `</div>
                </div>
            `
        }

        $(that.self).find(".userFilesMain").html(fileStr);

        that.eventFun();
    },

    /** 加载功能按钮 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }
        // 软键盘搜索
        var searchInputFun = $.debounce(1000, function () {
            var tT = $(that.self).find(".userFilesHeaderSearchInput").val();
            if (that.state.searchTxt != tT) {
                that.state.searchTxt = tT;
                that.trigger("searchFileTxt", { txt: tT })
            }
        })

        // 点击批注文件查看
        clickFun(".userFilesItem", function (_this, _index) {
            var id = $(_this).attr("data-id");
            var ext = $(_this).attr("data-ext");
            state.datumTopicId = $(_this).attr("data-topicId");
            state.datumMeetingId = $(_this).attr("data-meetingId");
            state.isGetDatum = true;
            that.trigger("openFlieInfo", { id, ext })
        })

        // 点击搜索出现软键盘
        $(that.self).find(".userFilesHeaderSearchInput")
            .unbind()
            .focus(function (event) {
                searchInputFun()
            });

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find(".userFilesHeaderSearchInput"));

        {
            // 选择你想要监听滚动的div元素  
            var scrollDiv = $(that.self).find(".userFilesMain");

            // 监听div的滚动事件  
            scrollDiv.scroll(function () {
                // 获取div元素的高度  
                var divHeight = scrollDiv.height();

                // 获取div元素的滚动条滚动的距离  
                var scrollPosition = scrollDiv.scrollTop();

                // 获取div元素内部内容的总高度  
                var contentHeight = scrollDiv[0].scrollHeight;

                // 如果滚动到接近底部（例如，距离底部还有div高度的1/4），则加载更多内容  
                if (scrollPosition + divHeight >= contentHeight - divHeight / 10) {
                    if ($(that.self + " .userFilesMain .dataEnd").length > 0) {
                        return;
                    }
                    else {
                        // 加载数据提示
                        if ($(that.self + " .userFilesMain .dataLoading").length == 0) {
                            $(that.self + " .userFilesMain").append("<span class='dataLoading'>- " + i18next.t("更多数据加载中") + " -</span>");
                            that.state.pageNo++
                            logic.getFileDatumCommentByUser(null, function () {
                                if (res.data.list.length > 0) {
                                    state.fileList = _dmApi.user.infoFileList;
                                    that.setListHtml(res.data);
                                    // 重新计算div的高度和滚动位置，以便下一次能够正确加载更多内容  
                                    divHeight = scrollDiv.height();
                                    scrollPosition = scrollDiv.scrollTop();
                                    contentHeight = scrollDiv[0].scrollHeight;
                                    that.eventFun();
                                    $(that.self + " .userTaskMain").find(".dataLoading").remove();
                                } else {
                                    $(that.self + " .userTaskMain .dataLoading").html("- " + i18next.t("没有更多数据了") + " -").addClass("dataEnd").removeClass("dataLoading");
                                }
                            })
                        }
                    }

                }
            });
        }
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

        view.pSelf = _dom;
        // 请求数据
        view.state.pageNo = 1;
        logic.getFileDatumCommentByUser(null, function () {
            view.dataFun({
                fileList: _dmApi.user.infoFileList
            });
        })

        /** 搜索文件 */
        view.on("searchFileTxt", function (args) {
            view.state.pageNo = 1;
            logic.getFileDatumCommentByUser(args.txt, function () {
                view.dataFun({
                    fileList: _dmApi.user.infoFileList
                });

            })
        })

        // 查看文件详情
        view.on("openFlieInfo", function (args) {
            _dmStore.file.searchFile(args.id, function (_fItem) {
                // 已下载
                if (_fItem.downloadStatus == "loadend") {
                    _dmStore.file.checkFileOpenFun(args);
                }
                // 下载中
                else if (_fItem.downloadStatus == "loading") {
                    _dmTool.tipInfo.show("info", i18next.t("该文件正在下载中，请稍等！"));
                }
                // 切图中
                else if (_fItem.downloadStatus == "croping") {
                    _dmTool.tipInfo.show("info", i18next.t("该文件正在处理中，请稍等！"));
                }
                // 未下载
                else if (_fItem.downloadStatus == "noload") {
                    _dmStore.file.userDownloadFile(_fItem);
                    _dmTool.tip.show("文件下载中，请稍后...");
                    // _dmTool.alertBox.show({
                    //     type: "info",
                    //     txt: " 文件未下载，确认打开文件？将先下载该文件！",
                    //     btn: [{
                    //         t: "确认",
                    //         style: "default",
                    //         fun: function () {
                    //             _dmStore.file.userDownloadFile(_fItem);
                    //         }
                    //     }],
                    //     isClose: true
                    // });
                }
                // 状态异常
                else {
                    _dmTool.tipInfo.show("warning", i18next.t("该文件状态异常！"));
                }
            })
        })
    },
    // 查看当前页面变量
    getFilesState() {
        return state;
    },
    // 请求批注的文件
    getFileDatumCommentByUser(keyword, callback) {
        var params = {
            search: keyword,
            pageNo: view.state.pageNo,
            pageSize: view.state.pageSize,
        }
        _dmApi.user.getFileDatumCommentByUser(params).then((res) => {
            if (res.code == 0) {
                if (callback) {
                    callback(res);
                }
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    }
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    dm.pageInit().then((objectArg) => {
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

export default logic;