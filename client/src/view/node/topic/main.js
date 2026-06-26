/** 议题文件页面 */
let _dmApi, _dmTool, _dmStore, _dmWebsocket;

/** 页面样式 */
import './css/public.less';
import _ from 'lodash';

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
        isMax: false,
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
        },
        /** 当前展开的项 */
        showPos: 0,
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
        /** 任务栏为按钮时 */
        if (_dmTool.taskbar.isBar) {
            $(this.self).addClass("logoHide");
        } else {
            $(this.self).addClass("logoShow");
        }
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
        if (_destroy) {
            this.state.showPos = 0;
            if (this.vm) {
                this.vm.unmount();
            }
            if ($(this.self)) {
                $(this.self).removeClass("vueMounted");
            }
        }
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
                        /** 是否为议题模式 */
                        isMeetType: false,
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="refreshTopic">
                            <i></i>
                        </div>
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>
                    <div class="topicDivTitle">
                        <span></span>
                    </div>
                    <div class="topicDivTopic listpageMain">
                        <div v-if="topic.length>0">
                            <!-- 议题列表 -->
                            <div :class="['divTopic', 'itemLi']" v-for="(item,index) in topic" :data-id="item.id" :key="item.id">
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
                                    <div class="divTopicTopR">
                                        <span></span>
                                    </div>
                                </div>
                                <div class="divTopicMainF itemLiMainF">
                                    <!-- 有文件 -->
                                    <ul v-if="item.datums.length>0">
                                        <li v-for="fItem in item.datums" :data-id="fItem.id" :key="fItem.id"
                                        :data-title="fItem.title"
                                        :data-ext="fItem.ext.toLowerCase()"
                                        :data-hasPassword="fItem.hasPassword"
                                        :data-password="fItem.password"
                                        :data-url="fItem.initPath.toLowerCase()">
                                            <div class="fileT">
                                                <div class="fileExt" :class="fItem.ext.toLowerCase()"></div>
                                                <div class="fileTxt"><span>{{fItem.title}}</span></div>
                                            </div>
                                            <div class="fileB">
                                                <span class="fileEncryptLevel"  v-if="setlevelMeetingName(fItem.encryptLevel)!=''">{{setlevelMeetingName(fItem.encryptLevel)}}</span>
                                                <span v-else class="fileSize">{{sizeReset(fItem.size)}}</span>
                                                <span :class="'fileStatus'+fItem.id"></span>
                                            </div>
                                        </li>
                                    </ul>
                                    <!-- 空文件 -->
                                    <ul v-else class="noFile">
                                        <div class="nullStyle1">
                                            <label>{{backTxt("暂无文件")}}</label>
                                        </div>
                                    </ul>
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
                    setTimeout(() => {
                        that.listClickFun(that.state.showPos, true);
                    })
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
                    setlevelMeetingName: (level) => {
                        return dm.setlevelMeetingName(level,true);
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
                    that.eventFun();
                    _dmTool.splitWord.format(this.title, $(".topicDivTitle>span")[0]);

                    // 更新文件状态
                    that.state.topic.forEach(function (_topic) {
                        _topic.datums.forEach(function (_file) {
                            _dmStore.downfile.updateFileProgress(_file);
                        })
                    })
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        /** 判断是否是议题模式 */
        if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
            that.vueObj.isMeetType = true;
        }

        that.vueObj.title = "";

        that.vueObj.title = that.state.title;
        // 深拷贝   用JSON深拷贝在打开文件时会报错   使用lodash库进行深拷贝
        that.vueObj.topic = _.cloneDeep(that.state.topic);
        console.log(that.vueObj.topic, "议题列表数据");
    },

    /** 展开闭合 */
    listClickFun: function (i, t) {
        dm.listClickFun($(this.self), i, t);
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

        /** 返回 */
        clickFun(".topBarBack", function (_this) {
            that.trigger("reback", {});
        })

        var isClickable = true;
        /** 刷新 */
        clickFun(".refreshTopic", function (_this) {
            if (isClickable) {
                isClickable = false;
                that.trigger("refreshTopic", {});
                setTimeout(function () {
                    isClickable = true;
                }, 3000);
            } else {
                _dmTool.tip.show("限制快速点击");
            }
        })

        /** 议题展开 */
        clickFun(".divTopicTop", function (_this, _index) {
            if ($(_this).parent().attr("active")) {
                that.state.showPos = 0;
            }
            else {
                that.state.showPos = _index;
            }
            that.listClickFun(_index);
        })

        /** 打开文件 */
        clickFun(".divTopicMainF li", function (_this, _index) {
            var haspassword = $(_this).attr("data-haspassword");
            var password = $(_this).attr("data-password");
            var topicid = $(_this).parent().parent().parent().attr("data-id");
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
        view.init(_dom);
        /** 数据初始化 */
        view.dataFun({
            title: _dmStore.meeting.nowmeeting.meetingName,
            topic: _dmStore.meeting.nowmeeting.topics
        });

        /** 返回第一页 */
        view.on("reback", function (args) {
            dm.showModule("ZCD");
        })

        /** 打开议题列表中的文件 */
        view.on("topicOpenFile", function (args) {
            _dmStore.file.checkFileOpenFun(args);
        })


        /** 刷新议题页面 */
        view.on("refreshTopic", function (args) {
            _dmStore.login.getoffLineDataCcco(true,function(){
                if (dm.uiPageUrl.length != 0) {
                    if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
                        /** 加载首页议题列表 */
                        dm.showModule("YTWJ");
                        _dmTool.tip.show("数据已刷新");
                    }
                }
            })
        })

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
    },
    // 调用刷新渲染数据,防止在查看文件时 删除添加文件会出现菜单栏
    setDataFunFun() {
        view.dataFun({
            title: _dmStore.meeting.nowmeeting.meetingName,
            topic: _dmStore.meeting.nowmeeting.topics
        });
    },

};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 议题改变排序 */
        _dmWebsocket.on("topicReloadNotDownLoad", function (_wsData) {
            // 重新加载议题
            if (dm.uiPageUrl.length != 0) {
                _dmStore.meeting.nowmeeting.getTopics().then(()=>{
                    if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
                        /** 加载首页议题列表 */
                        logic.show();
                    };

                    if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "HYYC") {
                        /** 加载会议议程页面 */
                        dm.showModule("HYYC");
                    };
                })
            }
        });

        /** 资料切图成功 */
        // _dmWebsocket.on("datumSlicingCallback", function (_wsData) {
        //     // 重新加载议题
        //     if (dm.uiPageUrl.length != 0) {
        //         console.log(_wsData,11111);
        //         if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
        //             if (_wsData.meetingId == _dmStore.meeting.nowmeeting.id) {

        //             }
        //         }
        //     }
        // });
    },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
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