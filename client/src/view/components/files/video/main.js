/** 视频播放 */
let _dmStore, _dmTool,_dmApi;

/** 页面样式 */
import './css/public.less';

import vjs from 'video.js';
import 'video.js/dist/video-js.css';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "视频播放",
        /** 模块标识 */
        nickTitle: "SPBF",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显v示状态 及显示位置 */
        pageType: jsEnum.page.video
    }
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#videoPage",
    /** 外层容器 */
    pSelf: null,
    videoObj: null,
    // 按钮隐藏时间控制器
    hideSetTop: null,
    /** 数据 */
    state: {
        /** 当前视频对象 */
        vObj: {},
    },

    /** 初始化 */
    init: function (_dom) {

        if (!$(this.self).length) {
            $(_dom).append(`
                <div id="videoPage">
                    <div class="videoDiv">
                        <div class="videoDivItem">
                            <div class="videoDivItemT">
                                <span></span>
                            </div>
                            <div class="videoDivItemP"></div>
                        </div>
                    </div>
                    <div class="videoBtn cBtn"><i></i></div>
                </div>`);
        }

    },
    /** 数据更新 */
    dataFun: function (vObj) {
        this.state.vObj = vObj.obj;
        clearTimeout(this.hideSetTop);

        this.showFun();
    },

    /** 显示 */
    showFun: function () {

        this.init(this.pSelf);

        $(this.self).addClass("active");

        this.domFun();
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        var titleHideFun = function () {
            clearTimeout(that.hideSetTop);
            that.hideSetTop = setTimeout(function () {
                $(that.self + " .videoDivItemT").hide();
                $(that.self + " .videoBtn").hide();
            }, 2500);
        }

        if (that.videoObj) {
            that.videoObj.dispose();
            that.videoObj = null;
        }

        $(that.self).find(".videoDivItemT>span").html(this.state.vObj.title);
        $(that.self).find(".videoDivItemP").html(`<video id="videoShow" class="video-js vjs-big-play-centered"></video>`);
        that.videoObj = vjs("videoShow", {
            autoplay: true,//自动播放
            controls: !that.state.vObj.beShare,// 控制条,被协同打开时，不显示
            loop: false,//循环
            muted: false,//是否静音
            // poster: "",// 第一帧显示图
            // src: that.state.vObj.url,
            sources: [{ src: that.state.vObj.url, type: "video/mp4" }],
            // aspectRatio: "16:9",
            // fluid: true,//自适应缩放
            preload: "auto",
        }, function () {
            this.on('loadedmetadata', function() {
                that.videoObj.play();
                logic.sendSynFun();
                
                // 监听播放事件，确保真正开始播放后再获取时间
                that.videoObj.one('play', () => {
                    if (_dmStore.share.get.syn.status && that.state.vObj.beShare) {
                        _dmStore.video.setShareFun().getTime();
                    }
                });
            });

            titleHideFun();
            // 错误处理  
            this.on('error', function () {
                // 防止错误先捕捉到，未清除延时器隐藏关闭按钮
                setTimeout(() => {
                    clearTimeout(that.hideSetTop);
                    $(that.self + " .videoBtn").show();
                }, 200);
            });
        });
        $(that.self).find("button[title=Picture-in-Picture],button[title=Fullscreen]").hide();

        that.eventFun();

        // 重新处理隐藏事件
        $(that.self + " video").unbind().bind("mousedown mousemove touchstart", $.debounce(dm.clickDelay, function () {
            $(that.self + " .videoDivItemT").show();
            $(that.self + " .videoBtn").show();
            titleHideFun();
        }))

        // 打开xlsx文件进行记录日志
        _dmApi.user.setUploadLog({
            "logEvent": _dmApi.config.enums.logEventType?.file,
            "logLevel": _dmApi.config.enums.logLevelType?.info,
            "logTitle": "查看文件",
            "logMemo": _dmApi.user.nickname + "打开"+this.state.vObj.title+"视频",
            "sourceModule": "MENU-FOLD",
        })



    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        /** 销毁视频 */
        if (this.videoObj) {
            this.videoObj.dispose();
            this.videoObj = null;
        }
        $(this.self).removeClass("active");

        if (this.state.vObj.item) {
            console.log("删除视频解密文件")
            // 删除解密文件
            _dmStore.decrypt.delDecryptFile(this.state.vObj.item);
        }

        this.state.vObj = {};

        $(this.self).remove();
    },
    /** 事件绑定 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }
        // 关闭
        clickFun(".cBtn", function () {

            // 在线访问模式下，关闭视频时，自动关闭推流
            if (dm.isWebBrowse && _dmStore.share.set.same.status) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("您正在同屏中，确认取消同屏并关闭？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "default",
                        fun: function () {
                            $(that.self).find("video").remove();
                            that.trigger("reback", {});
                        }
                    }],
                    isClose: true
                });
            }
            else {
                $(that.self).find("video").remove();
                that.trigger("reback", {});
            }
        })

        // 开始播放
        that.videoObj.on("play", function () {
            var _time = that.videoObj.currentTime();
            that.trigger("play", {
                time: _time
            });
        })
        // 暂停播放
        that.videoObj.on("pause", function () {
            var _time = that.videoObj.currentTime();
            that.trigger("pause", {
                time: _time
            });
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

        _dmStore.video.seeVideoId = _data.id;

        view.pSelf = _dom;
        var _data = {
            id: _data.id,
            title: _data.title,
            url: _data.url,
            item: _data.item,
            // 是否被协同
            beShare: _data.beShare || false
        }

        /** 数据初始化 */
        view.dataFun({
            obj: _data
        });

        /** 返回 */
        view.on("reback", function (args) {

              // 打开xlsx文件进行记录日志
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.file,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "关闭文件",
                "logMemo": _dmApi.user.nickname + "关闭"+this.state.vObj.title+"视频",
                "sourceModule": "MENU-FOLD",
            })

            logic.hide();

            if (_dmStore.share.set.same.status || _dmStore.share.set.bigscreen.status) {
                _dmStore.video.setShareFun().close();
                _dmStore.share.syn.end();
            }

            if (_dmStore.share.get.same.status && _dmStore.share.get.syn.status) {
                if (!_dmStore.share.get.syn.isSingle) {
                    _dmStore.share.get.syn.isSingle = true;
                    _dmStore.share.shareTipUi();
                }
            }
        })
        // 打开
        view.on("open", function (args) {
            if (_dmStore.share.set.same.status || _dmStore.share.set.bigscreen.status) {
                _dmStore.video.setShareFun().open(args.id);
            }
        })
        // 播放
        view.on("play", function (args) {
            if (_dmStore.share.set.same.status || _dmStore.share.set.bigscreen.status) {
                _dmStore.video.setShareFun().play(args.time);
            }
        })
        // 暂停
        view.on("pause", function (args) {
            if (_dmStore.share.set.same.status || _dmStore.share.set.bigscreen.status) {
                _dmStore.video.setShareFun().pause(args.time);
            }
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {

        _dmStore.video.seeVideoId = "";

        // 在线访问模式下，关闭视频时，自动关闭推流
        if (dm.isWebBrowse && _dmStore.login.judgeSeat) {
            if (_dmStore.share.set.same.status) {
                _dmStore.share.sameScreen.end();
                _dmStore.share.shareTipUi();
            }
            // 顶部菜单 线条显示 后触发（在线访问时，按钮的控制的问题）
            _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.lineShow.value);
        }

        view.hideFun(_destroy);
    },
    // 发送协同数据
    sendSynFun() {
        if (_dmStore.share.set.same.status || _dmStore.share.set.bigscreen.status) {
            _dmStore.video.setShareFun().open(view.state.vObj.id);
        }
    },
    // 取视频暂停状态
    getPaused() {
        if (view.videoObj) {
            return view.videoObj.paused();
        }
        else {
            return false;
        }
    },
    // 取视频进度时间
    getTime() {
        if (view.videoObj) {
            return view.videoObj.currentTime();
        }
        else {
            return 0;
        }
    },
    // 设视频进度时间
    setTime(_time) {
        if (view.videoObj) {
            view.videoObj.currentTime(_time);
        }
    },
    // 开始播放
    setPlay() {
        if (view.videoObj) {
            view.videoObj.play();
        }
    },
    // 暂停播放
    setPause() {
        if (view.videoObj) {
            view.videoObj.pause();
        }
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
        _dmStore = objectArg.dmStore;
        _dmTool = objectArg.dmTool;
        _dmApi = objectArg.dmApi;

        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());

        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;