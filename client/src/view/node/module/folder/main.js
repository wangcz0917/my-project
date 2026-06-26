/** 文件资料目录方式 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';
import _ from 'lodash';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "文件资料目录",
        /** 模块标识 */
        nickTitle: "FOLD",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    }
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#foldFile",
    // 展开的项
    showPos: 0,
    /** 数据 */
    state: {
        topic: [],
        // 当前展开id
        selectId: "",
    },

    /** 初始化 */
    init: function (_self) {

        if (!$(this.self).length) {
            _self.html(`
                <div id="foldFile">
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>`+ i18next.t("返回") + `</span>
                        </div>
                    </div>
                    <div class="foldFileDiv subPageBg">                
                        <div class="foldFileDivMain">
                            <div class="foldFileDivMainLeft">
                                <div class="foldFileDivMainLeftTop">
                                    <div>`+ i18next.t("议题") + `</div>
                                </div>
                                <div class="foldFileDivMainLeftList"></div>
                            </div>
                            <div class="foldFileDivMainBtn"></div>
                            <div class="foldFileDivMainBox">
                                <div class="foldFileDivMainBoxTop">
                                    <div>`+ i18next.t("文件数") + `<span class="foldFileDivMainBoxTopFileNum">` + i18next.t("（") + `0` + i18next.t("）") + `</span></div>
                                </div>
                                <div class="foldFileDivMainBoxList"></div>
                            </div>
                        </div>
                    </div>
                    <i class="bottomLogo"></i>
                </div>
            `);
        }
        this.themeFun();
    },
    /** 主题样式 */
    themeFun: function () {
        /** 任务栏为按钮时 */
        if (_dmTool.taskbar.isBar) {
            $(this.self).addClass("logoHide");
        } else {
            $(this.self).addClass("logoShow");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.topic = obj.topic;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {

        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        /** 动画延迟 */
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },

    /** 数据可视化 */
    domFun: function () {

        var that = this;

        // 是否启用多级目录
        var topicTree = false;
        that.state.topic.forEach((child) => {
            if (child.children && child.children.length > 0) {
                topicTree = true;
            }
        })
        /**
         * 遍历目录
         * @param {string} _dir 议题目录
         * @param {Object} _dom 存放的目录dom
         * @param {number} _indent 目录层级
         */
        function traverseDirectory(_dir, _dom, _indent) {
            if (_dir.length > 0) {
                _dir.forEach((child, i) => {
                    _dom.append(`
                        <li 
                            data-id="` + child.id + `" 
                            dataItem-topicId="` + (child.topicId ? child.topicId : child.id) + `" 
                            class="topicItem" 
                            style="padding-left:` + _indent + `rem;display:` + (_indent > 0 ? "none" : "black") + `;"
                        >
                            <p>
                                `+ (topicTree ? `<i class="` + ((child.children && child.children.length > 0) ? 'topicItemBtn' : '') + `"></i>` : '') + `
                                <span>` + (_indent == 0 ? (dm.isZhLang() ? dm.cNo[i + 1] + `、` : i + 1 + ".") : "") + child.title + `</span>
                            </p>
                            <div data-pid="`+ child.id + `"></div>
                        </li>`);
                    if (child.children && child.children.length > 0) {
                        traverseDirectory(child.children, $(that.self + " .foldFileDivMainLeftList .topicItem div[data-pid='" + child.id + "']"), _indent + 1);
                    }
                });
            }
        }
        $(that.self + " .foldFileDivMainLeftList").html('');
        traverseDirectory(that.state.topic, $(that.self + " .foldFileDivMainLeftList"), 0);

        view.foldFileClick(that.state.topic[0].id);
    },
    // 展开项
    foldFileClick: function (_id, topicId) {

        var that = this;
        $(that.self + " .foldFileDivMainLeftList .topicItem").removeClass("active");
        // 隐藏其他目录
        $(that.self + " .foldFileDivMainLeftList>.topicItem").each((index, child) => {
            if ($(child).find(".topicItem[data-id='" + _id + "']").length == 0 && $(child).attr("data-id") != _id) {
                $(child).find("li,div").hide();
                $(child).removeClass("isOpen iconRotate");
                $(child).find("li").removeClass("isOpen");
            }
        })
        if (_id == that.state.selectId) {
            that.state.selectId = "";
            $(that.self + " .foldFileDivMainLeftList .topicItem[data-id='" + _id + "']").show().addClass("active iconRotate");
            $(that.self + " .foldFileDivMainLeftList .topicItem div[data-pid='" + _id + "']").hide();
            $(that.self + " .foldFileDivMainLeftList .topicItem div[data-pid='" + _id + "']>li").hide();
            $(that.self + " .foldFileDivMainLeftList .topicItem[data-id='" + _id + "']").removeClass("isOpen");
            $(that.self + " .foldFileDivMainLeftList .topicItem div[data-pid='" + _id + "']>li").removeClass("isOpen");

        } else {
            that.state.selectId = _id;
            // 展开当前选中目录
            $(that.self + " .foldFileDivMainLeftList .topicItem[data-id='" + _id + "']").show().addClass("active isOpen");
            $(that.self + " .foldFileDivMainLeftList .topicItem[data-id='" + _id + "']").removeClass("iconRotate");
            $(that.self + " .foldFileDivMainLeftList .topicItem div[data-pid='" + _id + "']").show();
            $(that.self + " .foldFileDivMainLeftList .topicItem div[data-pid='" + _id + "']>li").show();
        }

        // 查找选中的目录下的文件
        var item = [];
        function traverseFile(_dir, _pid) {
            if (_dir.length > 0) {
                _dir.forEach((child) => {
                    if (child.id == _pid) {
                        item = child.datums || [];
                    }
                    else if (child.children && child.children.length > 0) {
                        traverseFile(child.children, _pid);
                    }
                });
            }
        }
        traverseFile(that.state.topic, _id);

        // 文件目录加载
        let fileHtml = "";
        for (var j = 0; j < item.length; j++) {
            var fItem = item[j];
            if (topicId) {
                _id = topicId;
            }

            fileHtml += `
                <li 
                    class="itemDiv" 
                    data-topicId="`+ _id + `" data-id="` + fItem.id + `" data-title="` + fItem.title + `" data-ext="` + fItem.ext.toLowerCase() + `"
                    data-hasPassword="`+ fItem.hasPassword + `" data-password="` + fItem.password + `"
                    data-url="`+ fItem.initPath.toLowerCase() + `">
                    <div class="itemDivImg">
                        <span class="fileExt `+ fItem.ext.toLowerCase() + `"></span>
                    </div>
                    <div class="itemDivInfo">
                        <span class="fileTxt">
                            <span>`+ fItem.title + `</span>
                        </span>
                        <span class="fileMore">`
                        if( dm.setlevelMeetingName(fItem.encryptLevel,true)){
                            fileHtml+= `<span class="fileEncryptLevel">`+ dm.setlevelMeetingName(fItem.encryptLevel,true) + `</span>`
                            
                        }else{
                            fileHtml+= `<span class="fileSize">`+ dm.sizeFormat(fItem.size) + `</span>`
                        }
            fileHtml += `<i></i>
                            <span class="fileStatus fileStatus`+ fItem.id + `"></span>
                        </span>
                    </div>
                </li>
            `;
        }
        $(that.self + " .foldFileDivMainBoxList").html(fileHtml ? fileHtml : `<div class='noFile'><div class="nullStyle1"><label>` + i18next.t("暂无文件") + `</label></div></div>`);

        // 文件数量
        $(that.self + " .foldFileDivMainBoxTopFileNum").html(i18next.t("（") + item.length + i18next.t("）"));

        // 更新文件状态
        for (var j = 0; j < item.length; j++) {
            _dmStore.downfile.updateFileProgress(item[j]); 
        }
        that.eventFun();
    },

    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (event) {
                    callback(this, index);
                }))
            })
        }

        var _pW = $(that.self + " .foldFileDiv").width();
        var _pL = $(that.self + " .foldFileDiv").offset().left;
        /** 绑定拖动 */
        try { $(that.self + " .foldFileDivMainBtn").draggable("destroy"); } catch (e) { }
        $(that.self + " .foldFileDivMainBtn").draggable({
            zIndex: 10000,
            refreshPositions: true,
            axis: "x",
            containment: [_pW * 0.3 + _pL, 100, _pW * 0.7 + _pL, $(window).height() - 100],
            start: function (event, ui) {
                $(that.self + " .foldFileDivMainLeft").addClass("dragging");
                $(that.self + " .foldFileDivMainBtn").addClass("dragging");
            },
            drag: function (event, ui) {
                var x = ui.offset.left - _pL;
                var _cW = parseInt(x / _pW * 1000) / 10;
                $(that.self + " .foldFileDivMainLeft").css({ "width": _cW + "%" });
            },
            stop: function (event, ui) {
                $(that.self + " .foldFileDivMainLeft").removeClass("dragging");
                $(that.self + " .foldFileDivMainBtn").removeClass("dragging");
            }
        });

        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
        })

        /** 议题展开 */
        $(that.self).find(".topicItem").each(function (index) {
            $(this).off().on("click", function (event) {
                event.stopPropagation();
                view.foldFileClick($(this).attr("data-id"), $(this).attr("dataItem-topicId"));
            })
        })

        /** 打开文件 */
        clickFun(".itemDiv", function (_this, _index) {
            var haspassword = $(_this).attr("data-haspassword");
            var password = $(_this).attr("data-password");
            var topicid = $(_this).attr("data-topicId");
            var fid = $(_this).attr("data-id");
            var ftxt = $(_this).attr("data-title");
            var fext = $(_this).attr("data-ext");
            var furl = $(_this).attr("data-url");

            if (haspassword == "true") {
                dm.passauthen(i18next.t("文件密码："), function (pass) {
                    if (password == pass) {
                        that.trigger("topicOpenFile", {
                            topicid: topicid,
                            id: fid,
                            title: ftxt,
                            ext: fext,
                            url: furl
                        });
                    } else {
                        _dmTool.tip.show("密码不正确！");
                    }
                })
            } else {
                that.trigger("topicOpenFile", {
                    topicid: topicid,
                    id: fid,
                    title: ftxt,
                    ext: fext,
                    url: furl
                });
            }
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
        /** DOM初始化 */
        view.init(_dom);
        // 获取文件资料文件夹目录
        logic.getFolderList(function (res) {
            let topicList = [];
            if (res.data && res.data.length == 0) {
                topicList = _dmStore.meeting.nowmeeting.topics;
            } else {
                // 深拷贝   用JSON深拷贝在打开文件时会报错   使用lodash库进行深拷贝
                topicList = _.cloneDeep(_dmStore.meeting.nowmeeting.topics);

                let folder = logic.convertDirectoryToNested(res.data, topicList);
                topicList.map((item) => {
                    item.children = [];
                    folder.forEach((list) => {
                        if (item.id == list.topicId) {
                            item.children.push(list);
                        }
                    })
                })
            }
            /** 数据初始化 */
            view.dataFun({
                topic: topicList
            });
        })

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })

        /** 打开议题列表中的文件 */
        view.on("topicOpenFile", function (args) {
            _dmStore.file.checkFileOpenFun(args);
        })

    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    // 获取文件资料文件夹目录
    getFolderList(callBack) {
        let topicIds = [];
        _dmStore.meeting.nowmeeting.topics.map((item) => {
            topicIds.push(item.id);
        })
        _dmStore.meeting.nowmeeting.topics[0].getDatumCatalogueList(topicIds).then((res) => {
            if (callBack) {
                callBack(res);
            }
        })
    },


    // 转换目录结构
    convertDirectoryToNested(dirs, topicList) {
        if (!dirs) {
            return topicList
        }

        // 创建一个哈希表来存储所有dirs节点，方便快速查找  
        const nodeMap = {};

        // 遍历dirs目录项，将每个节点添加到哈希表中，并初始化children数组  
        dirs.forEach(dir => {
            nodeMap[dir.id] = { ...dir, children: [], datums: [] }; // 复制dir对象并添加children和datums数组  
        });

        // 处理topicList，将datums分配到对应的dirs节点中  
        topicList.forEach(topic => {
            // 假设topic.datums是一个数组，即使它可能只包含一个元素  
            topic.datums = topic.datums.filter(datum => {
                // 尝试找到对应的dirs节点  
                if (nodeMap[datum.catalogueId]) {
                    // 如果找到了，将datum添加到dirs节点的datums数组中  
                    nodeMap[datum.catalogueId].datums.push(datum);
                    // 返回false以从topic.datums中移除这个元素  
                    return false;
                }
                // 如果没有找到对应的dirs节点，保留这个datum在topic.datums中  
                return true;
            });
        });

        // 再次遍历dirs目录项，构建嵌套结构  
        dirs.forEach(dir => {
            // 如果parentId不是'00000000000000000000000000000000'（或null，取决于你的数据结构），则将当前节点添加到其父节点的children数组中  
            if (dir.parentId !== '00000000000000000000000000000000' && nodeMap[dir.parentId]) {
                nodeMap[dir.parentId].children.push(nodeMap[dir.id]);
            }
        });

        // 查找顶级节点（parentId为'00000000000000000000000000000000'的节点）  
        let topLevelNodes = [];
        for (const id in nodeMap) {
            if (nodeMap[id].parentId === '00000000000000000000000000000000') {
                topLevelNodes.push(nodeMap[id]);
            }
        }

        // 返回顶级节点的数组，它们现在包含了嵌套的子节点和对应的datums  
        return topLevelNodes;
    }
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
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;