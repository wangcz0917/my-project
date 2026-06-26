/** 议题文件页面 */
let _dmApi, _dmTool, _dmStore, _dmWebsocket, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "议题文件",
        /** 模块标识 */
        nickTitle: "YTWJ",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.topic
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#topicDiv",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 当前显示会议名称对象 */
        title: "",
        /** 议题列表 */
        topic: {
            /** 名称 */
            title: "",
            fList: [{
                id: "",
                title: "",
                ext: ""
            }]
        }
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='topicDiv'></div>");
        }
        this.themeFun();
    },
    /** 主题样式 */
    themeFun: function () {
        $(this.self).addClass("logoShow");
    },

    /** 数据更新 */
    dataFun: function (obj) {
        this.state.title = obj.title;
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
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        // if (this.vm) {
        //     this.vm.unmount();
        // }
        // if ($(this.self)) {
        //     $(this.self).removeClass("vueMounted");
        // }
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        /** 是否已初始化过，load页面时是否需要重复初始化 */
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        /** 会议名称 */
                        title: "",
                        /** 议题列表 */
                        topic: [],
                        /** 当前展开的项 */
                        showPos: -1,
                        /** 是否为议题模式 */
                        isMeetType: false,
                    }
                },
                template: `
                    <div class="topicDivTitle">
                        <span></span>
                    </div>
                    <div class="topicDivTopic listpageMain">
                        <div v-if="topic.length>0">
                            <!-- 议题列表 -->
                            <div class="divTopic itemLi" v-for="(item,index) in topic" :data-id="item.id" :key="item.id">
                                <div class="divTopicTop itemLiTop">
                                    <div class="divTopicTopL">
                                        <div class="divTopicTopLTxt">

                                            <label class="number">{{getNoFun(index)}}</label>
                                            <span>
                                                <span>{{item.title}}</span>
                                                <label v-if="isMeetType" :class="['topicType'+item.status]">{{item.topicType}}</label>
                                            </span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div v-else>
                            <div class="noTopic">
                                <div class="nullStyle1">
                                    <label>{{backTxt("暂无数据")}}</label>
                                </div>
                            </div>
                        </div>
                    </div>
                    <i class="bottomLogo"></i>
                    `,
                created() { },
                mounted() {
                    /** vue初始化完成 */
                    $(that.self).addClass("vueMounted");
                },
                methods: {
                    // 返回文本
                    backTxt: function (txt) {
                        return i18next.t(txt);
                    },
                    /** 格式化序号 */
                    getNoFun: (index) => {
                        if (dm.isZhLang()) {
                            return dm.cNo[index + 1] + "、";
                        }
                        else {
                            return index + 1 + ".";
                        }
                    },
                    // 重置大小显示
                    sizeReset: (size) => {
                        return dm.sizeFormat(size);
                    },
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    _dmTool.splitWord.format(this.title, $(".topicDivTitle>span")[0]);
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        /** 判断是否是议题模式 */
        if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
            that.vueObj.isMeetType = true;
        }

        that.vueObj.title = "";
        that.vueObj.topic = [];

        that.vueObj.title = that.state.title;
        that.vueObj.topic = that.state.topic;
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
        view.dataFun({
            title: _dmStore.meeting.nowmeeting.meetingName,
            topic: _dmStore.meeting.nowmeeting.topics
        });

    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /** 初始公共显示 */
    themeFun() {
        view.themeFun();
    }
};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 重新加载议题（议题变动后） */
        _dmWebsocket.on("topicReload", function (_wsData) {
            // 删除议题时
            if (_wsData.data.delTopicDatumIds && _wsData.data.delTopicDatumIds.length > 0) {
                let delDatumIds = [];
                let delOriginalIds = [];
                var delTopic = [];
                _dmStore.meeting.nowmeeting.topics.map((item) => {

                    if (_wsData.data.delTopicDatumIds.indexOf(item.id) != -1) {
                        item.datums.map((list) => {
                            delDatumIds.push(list.id + "_" + _dmApi.user.id);
                            delOriginalIds.push(list.id);
                        })
                        delTopic.push("/" + _dmStore.meeting.nowmeeting.id + "/" + item.id + "/");
                    }

                    // 图片删除时更新图片数据
                    dm.getModule("TPCK").then((moudleObj) => {
                        moudleObj.updateImgData(item.id, null, true)
                    })
                })
                // 关闭文件
                _dmStore.file.closeFile(delDatumIds)
                // windows端给删除文件id，当前原文件打开时关闭原文件
                if (_dmTool.equipmentType.sysType == "win") {
                    // 关闭原文件
                    _dmClient.set.wiCloseAllFiles(delOriginalIds);
                }

                // 视频查看时删除客户端原文件会导致报错
                if (delOriginalIds.indexOf(_dmStore.video.seeVideoId) != -1) {
                    dm.getModule("SPBF").then((moduleObj) => {
                        if (!moduleObj) return;
                        // 关闭视频查看
                        moduleObj.hide();
                        // 防止视频还未关闭先去删除文件
                        setTimeout(() => {
                            // 删除文件
                            _dmClient.set.deleteDirectory(JSON.stringify(delTopic));
                        }, 1000);
                    })
                } else {
                    _dmClient.set.deleteDirectory(JSON.stringify(delTopic));
                }

                _dmStore.downfile.downloadFileIds = _dmStore.downfile.downloadFileIds.filter(id => !delOriginalIds.includes(id));

                _dmStore.downfile.downendFileIds = _dmStore.downfile.downendFileIds.filter(id => !delOriginalIds.includes(id));

                _dmStore.downfile.updateFileNum();
            }
            _dmStore.meeting.nowmeeting.getTopics().then(() => { })
        });
    },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        _dmWebsocket = objectArg.dmWebsocket;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;