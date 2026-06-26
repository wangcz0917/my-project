/** 搜索库 */
let _dmTool, _dmStore, _dmApi;

/** 加载模块 */
const allLib = require('./components/alllib/main.js').default;
const searchType = require('./components/searchtype/main.js').default;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "搜索库",
        /** 模块标识 */
        nickTitle: "LIB",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
    // 是否开启搜索框
    status: false,

    // 枚举
    esDataTypeEnum: {
        //会议
        MEETING: 1,
        //会议资料
        MEETING_DATUM: 2,
        //投票
        VOTE: 3,
        //用户
        USER: 4,
        //任务
        ASSIGNMENT: 5,
        //批注历史
        COMMENT_HISTORY: 6,
    },
    // 
    commentTypeEnum: {
        // 电子白板
        whiteboard: "whiteboard",
        // 文件批注
        meeting_datum: "meeting_datum",
        // 大图批注
        meeting_datum_image: "meeting_datum_image",
    },
    // 当前点击的类型
    clickType: -1,
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#searchLib",
    /** 外层容器 */
    pSelf: null,
    /** 移动对象 */
    moveObj: null,
    /** 数据 */
    state: {},

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            // <li data-index="`+ state.esDataTypeEnum.MEETING + `" data-type="summaryLib"><span>参与会议</span></li>
            _self.append(`
                <div id="searchLib">            
                    <div class="searchLibHeader">
                        <div class="searchLibHeaderTxt">`+ i18next.t("快捷窗口") + `</div>
                        <div class="searchLibHeaderClose"></div>
                    </div>
                    <div class="searchLibMain">
                        <div class="searchLibMainMenu">
                            <ul>
                                <i class="pos0"></i>
                                <li data-index="-1" data-type="allLib" class="active"><span>`+ i18next.t("综合") + `</span></li>
                                <li data-index="`+ state.esDataTypeEnum.MEETING_DATUM + `" data-type="fileLib"><span>` + i18next.t("会议文件") + `</span></li>
                                <li data-index="`+ state.esDataTypeEnum.VOTE + `" data-type="voteLib"><span>` + i18next.t("会议投票") + `</span></li>
                                <li data-index="`+ state.esDataTypeEnum.USER + `" data-type="userLib"><span>` + i18next.t(dm.isHuaweiCheck ? "参会人员" : "通讯录") + `</span></li>
                                <li data-index="`+ state.esDataTypeEnum.ASSIGNMENT + `" data-type="taskLib"><span>` + i18next.t("我的任务") + `</span></li>
                                <li data-index="`+ state.esDataTypeEnum.COMMENT_HISTORY + `" data-type="annotationsLib"><span>` + i18next.t("批注记录") + `</span></li>
                            </ul>
                        </div>
                        <div class="searchLibMainMain"></div>
                    </div>
                </div>
            `);
        }
    },

    /** 显示 */
    showFun: function () {
        state.status = true;
        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        state.status = false;
        dm.stickFun($(this.self), "no");
        if (this.moveObj) {
            this.moveObj.destroy();
            this.moveObj = null;
        }
        $(this.self).remove();
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        // 根据后台配置来显示隐藏功能
        $(that.self).find(".searchLibMainMenu li").each((index, item) => {
            if ($(item).attr("data-permission") && _dmApi.user.participateRole.permiss.indexOf($(item).attr("data-permission")) == -1) {
                $(item).hide()
            }
        })


        that.eventFun();
    },

    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
                    e.stopPropagation()
                    callback(this, index);
                }))
            })
        }

        that.moveFun();

        /** 初始化 选中项 */
        setTimeout(() => {
            that.trigger("menuClick", {
                index: "-1",
                dom: $(that.self).find(".searchLibMainMain")
            });
        }, 300);

        /** 关闭 */
        clickFun(".searchLibHeaderClose", function (_this) {
            that.hideFun();
            that.trigger("close", {});
        })

        /** 菜单点击 */
        clickFun(".searchLibMainMenu li", function (_this, _index) {
            $(that.self).find(".searchLibMainMenu i").removeClass().addClass("pos" + _index);
            const menuObj = $(that.self).find(".searchLibMainMenu li").removeClass("active").eq(_index);
            menuObj.addClass("active");
            that.trigger("menuClick", {
                index: menuObj.attr("data-index"),
                dom: $(that.self).find(".searchLibMainMain")
            });
        })

    },

    moveFun() {
        dm.stickFun($(this.self));
        if (!this.moveObj) {
            this.moveObj = new _dmTool.DragBind($(this.self).find(".searchLibHeader"), $(this.self));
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
        view.init(_dom);

        /** 数据初始化 */
        view.showFun({});

        /** 关闭搜索框 */
        view.on("close", function (args) {
            // 回调
            if (_data.callback) {
                _data.callback();
            }
        });

        /** 切换模块 */
        view.on("menuClick", function (args) {
            _dmTool.keyBoard.hide();
            state.clickType = args.index;
            // 点击结果项
            var clickItemGoFun = function (_item) {
                var itemType = _item.type || '';
                switch (Number(itemType)) {
                    case state.esDataTypeEnum.MEETING: {
                        // 会议记录
                    };
                        break;
                    case state.esDataTypeEnum.MEETING_DATUM: {
                        // 会议资料
                        _dmStore.file.searchFile(_item.id, function (_fItem) {
                            _dmStore.file.checkFileOpenFun(_fItem);
                            if (dm.isInClient) {
                                if (_fItem.downloadStatus != "loadend") {
                                    return
                                }
                            }
                            logic.hide();
                            _dmTool.taskbar.refreshShowSearchFun(true);
                        })
                    };
                        break;
                    case state.esDataTypeEnum.VOTE: {
                        // 会议投票
                        dm.showModule("TPJG", { id: _item.id });
                        logic.hide();
                    };
                        break;
                    case state.esDataTypeEnum.USER: {
                        // 参会人员
                        dm.showModule("YHXX", {
                            nickname: _item.title,
                            id: _item.id,
                            avatarPath: "",
                            userSex: 0,
                        });
                    };
                        break;
                    case state.esDataTypeEnum.ASSIGNMENT: {
                        // 任务
                        _dmApi.user.getTaskInfo(_item.id).then((_res) => {
                            if (_res.data && _res.data.length > 0) {
                                let taskInfo = _res.data[0]
                                _dmApi.user.getAssignmentNodeList({ assignmentId: _item.id }).then((res) => {
                                    if (res.code == 0) {
                                        _dmTool.taskDetail.show(
                                            // 当前任务
                                            taskInfo,
                                            // 执行人列表
                                            res.data,
                                            // 提交修改
                                            function (taskStep) {
                                                logic.modifyAssignmentNodeExecute(taskStep, function () {
                                                    _dmTool.taskDetail.hide();
                                                })
                                            }
                                        );
                                    } else {
                                        _dmTool.tip.show(res.msg);
                                    }
                                })
                            }
                        })
                    };
                        break;
                    case state.esDataTypeEnum.COMMENT_HISTORY: {
                        // 批注记录
                        if (_item.ftype == state.commentTypeEnum.meeting_datum) {
                            // 文件
                            _dmStore.file.searchFile(_item.id, function (_fItem) {
                                _dmStore.file.checkFileOpenFun(_fItem);
                                logic.hide();
                                _dmTool.taskbar.refreshShowSearchFun(true);
                            })
                        }
                        else {
                            // 电子白板
                            if (_item.ftype == state.commentTypeEnum.whiteboard) {
                                _dmApi.user.whiteBoardImgList.map((list) => {
                                    if (list.id == _item.id) {
                                        if (dm.isInClient) {
                                            logic.getWhiteboardImg(list);
                                        } else {
                                            dm.showModule("PZTP", dmRootPath.rootPath + list.filePath);
                                            logic.hide();
                                        }
                                    }
                                })
                            } else {
                                _dmApi.user.bigImgList.map((list) => {
                                    if (list.id == _item.id) {
                                        if (dm.isInClient) {
                                            logic.getWhiteboardImg(list);
                                        } else {
                                            dm.showModule("PZTP", dmRootPath.rootPath + list.filePath);
                                            logic.hide();
                                        }
                                    }
                                })
                            }
                        }
                    };
                        break;
                    default: {
                        _dmTool.tip.show("点击为无效操作！");
                    } break;
                }
            };
            /** 综合 */
            if (args.index == "-1") {
                allLib.show($(args.dom), {
                    typeEnum: state.esDataTypeEnum,
                    // 菜单回调
                    callback: function () {
                        view.hideFun();
                        // 回调
                        if (_data.callback) {
                            _data.callback();
                        }
                    },
                    // 搜索更多 
                    searchback: function (_data) {

                        // 隐藏当前
                        allLib.hide();
                        // 前往
                        let _index = 0;
                        switch (_data.type) {
                            // 会议
                            case "summary":
                                _index = 1;
                                searchType.show($(args.dom), {
                                    searchTxt: _data.searchTxt,
                                    searchType: state.esDataTypeEnum.MEETING,
                                    typeEnum: state.esDataTypeEnum
                                })
                                break;
                            // 会议资料
                            case "file":
                                _index = 2;
                                searchType.show($(args.dom), {
                                    searchTxt: _data.searchTxt,
                                    searchType: state.esDataTypeEnum.MEETING_DATUM,
                                    typeEnum: state.esDataTypeEnum
                                })
                                break;
                            // 会议资料
                            case "vote":
                                _index = 3;
                                searchType.show($(args.dom), {
                                    searchTxt: _data.searchTxt,
                                    searchType: state.esDataTypeEnum.MEETING_DATUM,
                                    typeEnum: state.esDataTypeEnum
                                })
                                break;
                            // 用户
                            case "user":
                                _index = 4;
                                searchType.show($(args.dom), {
                                    searchTxt: _data.searchTxt,
                                    searchType: state.esDataTypeEnum.USER,
                                    typeEnum: state.esDataTypeEnum
                                })
                                break;
                            // 任务
                            case "task":
                                _index = 5;
                                searchType.show($(args.dom), {
                                    searchTxt: _data.searchTxt,
                                    searchType: state.esDataTypeEnum.ASSIGNMENT,
                                    typeEnum: state.esDataTypeEnum
                                })
                                break;
                            // 历史批注
                            case "annotations":
                                _index = 6;
                                searchType.show($(args.dom), {
                                    searchTxt: _data.searchTxt,
                                    searchType: state.esDataTypeEnum.COMMENT_HISTORY,
                                    typeEnum: state.esDataTypeEnum
                                })
                                break;
                        }
                        $(view.self).find(".searchLibMainMenu i").removeClass().addClass("pos" + _index);
                        const menuObj = $(view.self).find(".searchLibMainMenu li").removeClass("active").eq(_index);
                        menuObj.addClass("active");
                    },
                    // 点击结果项
                    clickItem: function (_data) {
                        clickItemGoFun(_data);
                    }
                });
            }
            else {
                searchType.show($(args.dom), {
                    searchTxt: '',
                    searchType: args.index,
                    typeEnum: state.esDataTypeEnum,
                    // 点击结果项
                    clickItem: function (_data) {
                        clickItemGoFun(_data);
                    }
                })
            }
        })

    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    // 修改任务
    modifyAssignmentNodeExecute(params, callback) {
        _dmApi.user.modifyAssignmentNodeExecute(params).then((res) => {
            if (res.code == 0) {
                if (callback) {
                    callback();
                }
                // 进行记录日志
                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.edit,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "议题任务",
                    "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中修改议题任务",
                    "sourceModule": "MENU-YTRW",
                })
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },

    // 模拟点击 获取数据
    clickMuen(index) {
        $(view.self).find(".searchLibMainMenu li").eq(index).click();
    },

    // 已下载打开电子白板和大图图片
    getWhiteboardImg(item) {
        // 未下载
        if (!item.downloadStatus || item.downloadStatus == "noload") {
            // 提前下载
            _dmStore.downfile.priorityDownOfflineFile(item.id);
            return
        }

        // 已下载
        if (item.downloadStatus == "loadend") {
            dm.showModule("PZTP", item.url.real);
            logic.hide();
        }
        // 下载中
        else if (item.downloadStatus == "loading") {
            _dmTool.tipInfo.show("info", i18next.t("该文件正在下载中，请稍等！"));
        }
        // 切图中
        else if (item.downloadStatus == "croping") {
            _dmTool.tipInfo.show("info", i18next.t("该文件正在处理中，请稍等！"));
        }
        // 状态异常
        else {
            _dmTool.tipInfo.show("warning", i18next.t("该文件状态异常！"));
        }
    },

    // 设置文件显示下载状态
    setFileState: function (_res) {

        _res.data.map((result) => {
            // 文件类型
            if (result.type == state.esDataTypeEnum.MEETING_DATUM) {
                _dmStore.meeting.nowmeeting.topics.map((item) => {
                    item.datums.map((list) => {
                        if (list.id == result.id) {
                            _dmStore.downfile.updateFileProgress(list);
                        }
                    })
                })
            }
            // 批注记录类型
            if (result.type == state.esDataTypeEnum.COMMENT_HISTORY) {
                // 当前会议的文件展示更新下载记录
                _dmStore.meeting.nowmeeting.topics.map((item) => {
                    item.datums.map((list) => {
                        if (list.id == result.id) {
                            _dmStore.downfile.updateFileProgress(list);
                        }
                    })
                })
                // 设置电子白板,大图批注的下载状态
                if (result.commentObjectType == state.commentTypeEnum.whiteboard || result.commentObjectType == state.commentTypeEnum.meeting_datum_image) {

                    _dmApi.user.whiteBoardImgList.map((item) => {
                        if (!item.downloadStatus) {
                            item.downloadStatus == "noload"
                        }
                        if (item.id == result.id) {
                            _dmStore.downfile.updateFileProgress(item);
                        }
                    })

                    _dmApi.user.bigImgList.map((item) => {
                        if (!item.downloadStatus) {
                            item.downloadStatus == "noload"
                        }
                        item.id = item.imageCommentId;
                        if (item.id == result.id) {
                            _dmStore.downfile.updateFileProgress(item);
                        }
                    })
                }
            }

        })
    },
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmApi = objectArg.dmApi;
        view.pSelf = objectArg.dom;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;