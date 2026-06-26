/** 图片查看 */
let _dmApi, _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

import './js/zoom.js';
import './js/imageCanvas.js';
import "./js/openseadragon/openseadragon.js";

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "图片查看",
        /** 模块标识 */
        nickTitle: "TPCK",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.img
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#imgPage",
    /** 外层容器 */
    pSelf: null,
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 缩放对象 */
    slideScroll: [],
    /** 缩放初始对象 */
    slideScrollFun: [],
    /** 数据 */
    state: {
        // 查看图片的议题id
        topicId: "",
        /** 当前图片序号,从0开始 */
        pos: 0,
        /** 当前议题下所有同类型的图片集 */
        list: [],
        /** 大图还是正常图片 */
        bigImages: false,
        /** 当前文件是分享打开还是自己打开 防止相同文件 */
        isShare: false,

        smallImgData: null,
        shareImgWidth: null,
        shareImgheight: null,
    },

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append("<div id='imgPage'></div>");
        }
    },

    /** 数据更新 */
    dataFun: function (obj) {

        this.state.bigImages = obj.isImagesType;
        this.state.pos = obj.pos;
        this.state.isShare = obj.isShare
        this.state.topicId = obj.topicId;

        this.state.list = obj.list;

        if (!this.state.bigImages) {
            this.slideScroll = new Array(this.state.list.length);
            this.slideScrollFun = new Array(this.state.list.length);
        }

        this.init(this.pSelf);

        this.showFun(obj);
    },

    /** 显示视图 */
    showFun: function (obj) {
        var that = this;
        /** 延迟加载，任务栏高度隐藏，导致实际高度与预计不一致 */
        setTimeout(function () {
            $(that.self).addClass("active");
            that.domFun(obj.shareData);

            // 被协同时打开
            if (obj.isShare && obj.shareData) {
                view.beShareFun(obj.shareData);
            }
        }, 300);
    },

    /** 隐藏 */
    hideFun: function (_destroy) {

        if(this.state.list.length>0){
            // console.log("关闭图片查看",this.state.list);
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.file,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "查看文件",
                "logMemo": _dmApi.user.nickname + "关闭查看" + this.state.list[this.state.pos].title + "图片",
                "sourceModule": "MENU-FOLD",
            })
        }
        
        if (this.vm) {
            this.vm.unmount();
        }

        if (this.state.list.length) {
            // 删除解密文件
            _dmStore.decrypt.delDecryptFile(this.state.list[this.state.pos]);
        }
        try {
            /** 先销毁图片的对象 */
            _dmStore.img.imgViewer.destroy();
            /** 图片的对象等于null */
            _dmStore.img.imgViewer = null;
        } catch (e) { }

        if ($(this.self)) {
            this.state.list = [];
            $(this.self).removeClass("vueMounted");
            $(this.self).removeClass("active");
            $(this.self).remove();
            /** 退出页面时清空数据 不在初始化进入的时候清空数据 因为数据在img.js中 */
            _dmStore.img.currentImgOneData = { x: 0, y: 0, s: 0, url: "", title: "", rotate: 0 };
            /** 初始化按钮 以及 样式 */
            this.bShareFun(false)
        }
    },

    /** 数据可视化 */
    domFun: async function (_beShareData) {
        var that = this;

        /** 是否已初始化过，load页面时是否需要重复初始化 */
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        list: [],
                        bigImages: false,
                        pos: 0,
                        beShareData: null,
                        isEncrypt: dm.isEncrypt,
                    }
                },
                template: `                
                    <!-- 图片浏览 -->
                    <div class="oldImgDiv" v-if="!bigImages">
                        <div class="imgDiv">
                            <div v-for="(item,index) in list" class="imgDivItem" :key='index'>
                                <div class="imgDivItemT">
                                    <span>{{item.title}}</span>
                                </div>
                                <div :class="['imgDivItemP','slide'+index]">
                                    <div>
                                        <div 
                                            class="imgDivItemPImg" 
                                            :style="{backgroundImage:'url(' + codeSpace(item.url.real) + ')'}" 
                                            v-if="isEncrypt? 'slide' + index == 'slide' + pos : true"
                                        ></div>
                                    </div>
                                </div>
                            </div>
                            <div v-if="list.length>1" class="imgDivPos">
                                <li v-for="(item,index) in list" :class="{active:pos == index}" :key='index'></li>
                            </div>
                        </div>
                        <!-- 大图片操作遮罩 -->
                        <div class="imgShade"></div>
                    </div>

                    <!--大图浏览-->
                    <div id="highPixelImgShowDiv" v-else>
                        <div class="imgD">
                            <div class="imgDiv">
                                <div class="imgDivItem active">
                                    <div class="imgDivItemT">
                                        <span>{{list[pos].title}}</span>
                                    </div>
                                    <div class="imgDivItemP">
                                        <div>
                                            <div id="slidePage"></div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div v-if="list.length>1" class="imgDivPos">
                                <li v-for="(item,index) in list" :class="{active:pos == index}" :key='index'></li>
                            </div>
                            <!--<div class="filePageBtnBRS">
                                <div class="pFileBtn fMouseBtn" data-type="mouse">
                                    <i></i>
                                    <span>鼠标</span>
                                </div>
                                <div class="pFileBtn fPenBtn" data-type="pen">
                                    <i></i>
                                    <span>画笔</span>
                                </div>
                                <div class="fBox fPenBox">
                                    <div class="fPenBoxTop">
                                        <span>画笔工具</span>
                                        <i></i>
                                    </div>
                                    <div class="fPenBoxColor"></div>
                                    <div class="fPenBoxSize"></div>
                                </div>

                                 <div class="pFileBtn fClearBtn" data-type="clear">
                                    <i></i>
                                    <span>橡皮</span>
                                </div>
                                <div class="fBox fClearBox">
                                    <div class="fClearBoxTop">
                                        <span>橡皮工具</span>
                                        <i></i>
                                    </div>
                                    <div class="fClearBoxSize"></div>
                                    <div class="fClearBoxAll">
                                        <i></i>
                                        <span>清屏</span>
                                    </div>
                                </div> 

                                <div class="pFileBtn fShareBtn">
                                    <i></i>
                                    <span>协同</span>
                                </div> 

                                <div class="pFileBtn toolBtn" id="zoom-in">
                                    <i></i>
                                    <span>放大</span>
                                </div>
                                <div class="pFileBtn toolBtn" id="zoom-out">
                                    <i></i>
                                    <span>缩小</span>
                                </div>
                                <div class="pFileBtn toolBtn" id="home">
                                    <i></i>
                                    <span>全屏</span>
                                </div>
                                <div class="pFileBtn toolBtn" id="rotate-left">
                                    <i></i>
                                    <span>左旋</span>
                                </div>
                                <div class="pFileBtn toolBtn" id="rotate-right">
                                    <i></i>
                                    <span>右旋</span>
                                </div>

                            </div>-->

                            <!-- 大图片操作遮罩 -->
                            <div class="imgShade"></div>

                        </div>

                        <!-- 绘画的窗口 -->
                        <div class="pen">
                            <canvas class="penCanvas"></canvas>
                        </div>

                    </div>

                    <!-- 功能区 -->
                    <div class="imgCloseBtn">
                        <i></i>
                    </div>
                    <div class="filePageBtnBRS">
                        <div v-if="list.length>1" class="pFileBtn fPrevBtn lBtn">
                            <i></i>
                            <span>{{backTxt("上一张")}}</span>
                        </div>
                        <div v-if="list.length>1" class="pFileBtn fNextBtn rBtn">
                            <i></i>
                            <span>{{backTxt("下一张")}}</span>
                        </div>
                        <div class="pFileBtn fPenBtn" v-if="bigImages">
                            <i></i>
                            <span>{{backTxt("批注")}}</span>
                        </div>
                        <div class="pFileBtn fShareBtn">
                            <i></i>
                            <span>{{backTxt("协同")}}</span>
                        </div>
                    </div>`,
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
                    /** 图片样式 */
                    getImgClass: (index) => {
                        return "imgDivItemP slide" + index;
                    },
                    // 路径编码空格
                    codeSpace: (img) => {
                        return img.replace(/ /g, '%20');
                    }
                },
                computed: {
                },
                /** 数据变化 */
                updated() {

                    /** 判断当前是否是大屏 */
                    if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                        /** 显示左右切换 以及关闭按钮 */
                        $(that.self).find(".imgCloseBtn,.lBtn,.rBtn,.filePageBtnBRS").css({ "opacity": "0" })
                    }
                    var imageType=''
                    if (this.bigImages) {
                        // 来自接收的协同
                        if (that.vueObj.beShareData && that.vueObj.beShareData.bigImages) {
                            _dmStore.img.currentImgOneData = JSON.parse(that.vueObj.beShareData.currentImgOneData);
                            _dmStore.img.currentImgOneData.isPostil = that.vueObj.beShareData.isPostil;
                        }
                        that.bigShow()
                        imageType='大图'
                    } else {
                        that.showPageFun();
                        that.zoomFun();
                        if (that.slideScrollFun.length > 0) {
                            that.slideScrollFun[this.pos]();
                        }
                        imageType='小图'
                    }

                    _dmApi.user.setUploadLog({
                        "logEvent": _dmApi.config.enums.logEventType?.file,
                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                        "logTitle": "查看文件",
                        "logMemo": _dmApi.user.nickname + "打开" + that.state.list[that.state.pos].title + "文件进行"+imageType+"查看",
                        "sourceModule": "MENU-FOLD",
                    })


                    /** 协同人员切换图片时触发数据变化 通知他人也进行图片的切换 */
                    if (_dmStore.share.set.syn.status && _dmStore.share.set.syn.fType == _dmStore.file.FileEnum.Img) {
                        view.shareImgFun(_dmStore.img.ImgEnum.Changes)
                    }

                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self)
        }
        that.vueObj.list = [];
        that.vueObj.list = JSON.parse(JSON.stringify(that.state.list));
        that.vueObj.bigImages = that.state.bigImages;
        that.vueObj.pos = that.state.pos;
        that.vueObj.beShareData = _beShareData;
        
    },

    /** 大图显示 */
    bigShow: function () {
        var that = this

        // 图片显示的分辨率大小
        $("#slidePage").css("position", "absolute");
        var ourWidth = window.innerWidth;
        var ourHeight = window.innerHeight;
        //被分享了大图,分辨率大小重新计算
        if (that.state.shareImgWidth && that.state.shareImgheight) {
            var w1 = ourWidth / that.state.shareImgWidth;
            var h1 = ourHeight / that.state.shareImgheight;
            if (w1 < h1) {
                //width小，宽度顶满，高度shareImgheight计算
                var h2 = (that.state.shareImgheight * w1).toFixed(2);
                var top = (ourHeight - h2) / 2;
                $("#slidePage").css("width", ourWidth + "px");
                $("#slidePage").css("height", h2 + "px");
                $("#slidePage").css("left", "0");
                $("#slidePage").css("top", top + "px");
                $(".pen").css("width", ourWidth);
                $(".pen").css("height", h2);
                $(".pen").css("left", "0");
                $(".pen").css("top", top + "px");
            } else {
                var w2 = (that.state.shareImgWidth * h1).toFixed(2);
                var left = (ourWidth - w2) / 2;
                $("#slidePage").css("width", w2 + "px");
                $("#slidePage").css("height", ourHeight + "px");
                $("#slidePage").css("left", left + "px");
                $("#slidePage").css("top", "0");
                $(".pen").css("width", w2);
                $(".pen").css("height", ourHeight);
                $(".pen").css("left", left + "px");
                $(".pen").css("top", "0");
            }
        } else {
            $("#slidePage").css("width", ourWidth + "px");
            $("#slidePage").css("height", ourHeight + "px");
            $("#slidePage").css("left", "0");
            $("#slidePage").css("top", "0");
            $(".pen").css("width", ourWidth);
            $(".pen").css("height", ourHeight);
            $(".pen").css("left", "0");
            $(".pen").css("top", "0");
        }



        // $("#slidePage").css({
        //     "width": window.innerWidth + "px",
        //     "height": window.innerHeight + "px"
        // });

        $(".imgDivItem").removeClass("active").addClass("active");
        $(".imgDivPos li").removeClass("active").eq(that.state.pos).addClass("active");

        OpenSeadragon.setString("Tooltips.Flip", "水平翻转");
        OpenSeadragon.setString("Tooltips.Home", "最佳比例");
        OpenSeadragon.setString("Tooltips.ZoomIn", "放大");
        OpenSeadragon.setString("Tooltips.ZoomOut", "缩小");
        OpenSeadragon.setString("Tooltips.FullPage", "全屏显示");
        OpenSeadragon.setString("Tooltips.RotateLeft", "向左旋转");
        OpenSeadragon.setString("Tooltips.RotateRight", "向右旋转");

        try {
            /** 先销毁图片的对象 */
            _dmStore.img.imgViewer.destroy();
            /** 图片的对象等于null */
            _dmStore.img.imgViewer = null;
        } catch (e) {
        }
        // console.log(that.state.list[that.state.pos].url)
        // that.state.list[that.state.pos].url.dziPath="../../static/temp/file/file/1.dzi"
        /** 设置声明图片对象 */
        _dmStore.img.imgViewer = OpenSeadragon({
            id: "slidePage",
            /** 源图像路径 */
            tileSources: that.state.list[that.state.pos].url.dziPath,
            /** 导航器小地图 */
            showNavigator: false,
            /** 导航器小地图显示位置 */
            navigatorPosition: "BOTTOM_RIGHT",
            /** 导航器小地图显示比 */
            navigatorSizeRatio: 0.12,
            /** 导航器无操作显示隐藏 */
            navigatorAutoFade: false,
            /** 放大 */
            zoomInButton: "zoom-in",
            /** 缩小 */
            zoomOutButton: "zoom-out",
            /** 恢复默认 */
            homeButton: "home",
            /** 左反转 */
            rotateLeftButton: "rotate-left",
            /** 右反转 */
            rotateRightButton: "rotate-right",
            /** 图片翻转 */
            flipButton: "flip",
            /** 是否显示全页控件 */
            showFullPageControl: false,
            /** 窗口最小缩放值 */
            minZoomImageRatio: 0.8,
            /** 原图最大缩放值 */
            maxZoomPixelRatio: 1.1,
            /** 源图像必须保留在视口中的百分比 */
            visibilityRatio: 0.95,
            /** 每次点击放大的比例 */
            zoomPerClick: 1.5,
            /** 是否旋转 */
            showRotationControl: true,
            /** 是否翻转 */
            showFlipControl: true,
            // 是否允许跨域访问
            crossOriginPolicy: "Anonymous",

        });

        if (_dmStore.img.currentImgOneData.y != 0 && _dmStore.img.currentImgOneData.x != 0) {
            /** 有数据的话显示对应的位置 */
            setTimeout(function () {
                var point = new OpenSeadragon.Point(_dmStore.img.currentImgOneData.x, _dmStore.img.currentImgOneData.y);
                _dmStore.img.imgViewer.viewport.zoomTo(_dmStore.img.currentImgOneData.s, point, true);
                _dmStore.img.imgViewer.viewport.setRotation(_dmStore.img.currentImgOneData.rotate);
                _dmStore.img.imgViewer.viewport.panTo(point, true);

                //console.log(_dmStore.img.currentImgOneData,"协同打开的文件的批注模式")
                // 判断当前协同发过来的大图是否开启了批注
                if (_dmStore.img.currentImgOneData.isPostil) {
                    that.imgCanvas()
                }

                that.bigPlaceFun()

            }, 300);
        } else {
            that.bigPlaceFun()
        }
    },
    /** 大图事件 */
    bigPlaceFun: function () {
        var that = this
        /** 初始之后获取图片的位置数据放入全局对象中 */
        _dmStore.img.currentImgOneData = {
            x: _dmStore.img.imgViewer.viewport.centerSpringX.current.value,
            y: _dmStore.img.imgViewer.viewport.centerSpringY.current.value,
            s: _dmStore.img.imgViewer.viewport._oldZoom,
            rotate: _dmStore.img.imgViewer.viewport.getRotation()
        }

        /** 滑动动画结束事件 */
        _dmStore.img.imgViewer.addHandler('animation-finish', function () {
            /** 动画结束之后获取图片的位置数据放入全局对象中 */
            _dmStore.img.currentImgOneData = {
                x: _dmStore.img.imgViewer.viewport.centerSpringX.current.value,
                y: _dmStore.img.imgViewer.viewport.centerSpringY.current.value,
                s: _dmStore.img.imgViewer.viewport._oldZoom,
                rotate: _dmStore.img.imgViewer.viewport.getRotation()
            }

            /** 是则校正图片的位置 */
            _dmStore.img.photoSharingEvent("canvas-drag-end")

        });

        /** 滑动结束事件 */
        _dmStore.img.imgViewer.addHandler('canvas-drag-end', function () {
            /** 滑动结束之后获取图片的位置数据放入全局对象中 */
            _dmStore.img.currentImgOneData = {
                x: _dmStore.img.imgViewer.viewport.centerSpringX.current.value,
                y: _dmStore.img.imgViewer.viewport.centerSpringY.current.value,
                s: _dmStore.img.imgViewer.viewport._oldZoom,
                rotate: _dmStore.img.imgViewer.viewport.getRotation()
            }
            /**
             * 判断是否是协同中
             * if (_dmStore.img.isSharePictures) {
             *     // 是则校正图片的位置
             *     dmFileUi.photoSharingEvent("canvas-drag-end");
             * }
             */
            _dmStore.img.photoSharingEvent("canvas-drag-end")
        });

        /** 打开之后的事件 */
        _dmStore.img.imgViewer.addHandler('open', function () {
            /** 打开之后获取图片的位置数据放入全局对象中 */
            _dmStore.img.currentImgOneData = {
                x: _dmStore.img.imgViewer.viewport.centerSpringX.current.value,
                y: _dmStore.img.imgViewer.viewport.centerSpringY.current.value,
                s: _dmStore.img.imgViewer.viewport._oldZoom,
                rotate: _dmStore.img.imgViewer.viewport.getRotation()
            }
            // 判断是否是协同中
            // if (_dmStore.img.isSharePictures) {
            /** 协同图片命令发送 */
            //     dmFileUi.whetherToInitiatePhotoSharing(_dmStore.img.isSharePictures)
            // }
        });

        /** 按钮事件再次赋予 */
        that.eventFun();
        // that.cancelCanvas();

        /** 防止第一次加载大图 无法赋予样式 */
        if (_dmStore.share.get.syn.status && _dmStore.share.get.syn.synControl && that.state.list[that.state.pos].id == _dmStore.share.get.syn.fuid.split("_")[0] && that.state.isShare) {
            /** 初始化按钮 以及 样式 */
            that.bShareFun(true, true)
        }

        if (!that.state.isShare && !_dmStore.share.set.syn.status) {
            that.bShareFun(false)
        }
    },

    /** img图片打开中的canvas 事件 */
    imgCanvas: function () {
        var that = this
        // 未开启批注时，打开批注
        if (!$(that.self).find(".fPenBtn").hasClass("active")) {
            $(that.self).find(".fPenBtn").addClass("active");

            /** 显示批注的窗口 */
            $(that.self).find(".pen").show();
            /** 隐藏工具栏窗口 */
            $(that.self).find(".toolBtn").removeClass("show");

            /** 判断批注对象不为空 */
            if (_dmStore.img.penCanvasObj != null) {
                /** 则清空画板 */
                _dmStore.img.penCanvasObj.clearsCanvasid();
                /** 设置对象为空 */
                _dmStore.img.penCanvasObj = null;
            }

            /** 创建图片批注对象 */
            _dmStore.img.penCanvasObj = new imageCanvas("penCanvas");
            /** 设置画板宽高 */
            _dmStore.img.penCanvasObj.reSize("pen");

            if (_dmStore.share.set.syn.status) {
                var params = {}
                params.event = 'open-canavs'
                _dmStore.img.send.bigShareFun(params)
            }
        } else {
            if (_dmStore.img.penCanvasObj) {
                // 关闭批注,并进行提示是否保存
                if (_dmStore.img.penCanvasObj.isDraw) {
                    that.isSaveCommentCheck();
                } else{
                    // 没有批注直接进行关闭
                    that.cancelCanvas()
                }
            }
        }

    },

    // 关闭批注或关闭文件时，提示是否保存
    isSaveCommentCheck: function () {
        var that = this;
        return new Promise(function (resolve, reject) {
            if (_dmStore.img.penCanvasObj && _dmStore.img.penCanvasObj.isDraw) {
                // 被协同时
                if (_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) {
                    resolve(false);
                }
                else {
                    _dmTool.alertBox.show({
                        type: "info",
                        txt: i18next.t("是否保存批注数据？"),
                        btn: [{
                            t: "不保存",
                            style: "warning",
                            fun: function () {
                                that.cancelCanvas()
                                resolve(false);
                            }
                        }, {
                            t: "保存",
                            style: "default",
                            fun: function () {

                                // 判断是否是进行中会议，是否可以请求接口
                                if (dm.getIsProgressMeeting(true)) {
                                    return false
                                }
                                /** 提交接口 */
                                _dmTool.loadTip.show(i18next.t("保存中..."), false);
                                that.saveBigImgData().then((_isSave) => {
                                    _dmTool.loadTip.hide();
                                    if (_isSave) {
                                        that.cancelCanvas()
                                        _dmTool.tip.show("文件保存成功！");
                                        resolve(true);
                                    }
                                    else {
                                        // _dmTool.tip.show("文件保存出错！");
                                        that.cancelCanvas()
                                        resolve(false);
                                    }
                                })
                            }
                        }],
                        isClose: true
                    });
                }
            }
            else {
                resolve(false);
            }
        })
    },


    // 渲染批注数据
    storeFilteredData: function (data) {
        if (_dmStore.img.penCanvasObj && _dmStore.img.penCanvasObj.storeFilteredData) {
            // 别人进行批注大图，自身也算批注，保存时进行提示是否保存
            _dmStore.img.penCanvasObj.isDraw = true;
            _dmStore.img.penCanvasObj.storeFilteredData(data)
        }
    },

    // 保存大图
    saveBigImgData: function () {
        return new Promise((res, rej) => {

            var imgId = this.state.list[this.state.pos].id;

            var penCanvasObj = _dmStore.img.penCanvasObj;

            // 底图
            var canvasObj = _dmStore.img.imgViewer.drawer.canvas;

            var oCanvas = canvasObj.toDataURL("image/png");
            //批注缓存
            var imgSign = new Image();
            imgSign.width = canvasObj.width;
            imgSign.height = canvasObj.height;
            imgSign.src = penCanvasObj.getCanvasImg();

            // 底图导出
            var imgs = new Image();
            imgs.width = canvasObj.width;
            imgs.height = canvasObj.height;
            imgs.src = oCanvas;

            if (imgs) {
                //重新赋值为分辨率大小  //备用：哪个好用用哪个$(window).height(),$(window).width(),
                var windowHeight = window.innerHeight;
                var windowWidth = window.innerWidth
                imgs.width = windowWidth;
                imgs.height = windowHeight;
                imgSign.width = windowWidth;
                imgSign.height = windowHeight;
                imgs.onload = function () {
                    penCanvasObj.setCanvasImg(imgs, imgs.width, imgs.height);
                    if (imgSign) {
                        penCanvasObj.setCanvasImg(imgSign, imgSign.width, imgSign.height);
                        var base64 = penCanvasObj.getCanvasBase64();
                        var data = {
                            meetingDatumId: imgId,
                            imageBase64: base64
                        }
                        //发送保存
                        // console.log("这是要保存的图片数据", data)
                        // 提交接口
                        return _dmApi.user.saveImgComment(data).then((_res) => {
                            if (_res.code == 0) {
                                // 下载单个大图批准图片
                                _dmStore.file.setUserImgDownload(false, true, _res.data.imageCommentId, function () {
                                    res(true);
                                });
                            }
                            else {
                                res(false);
                            }
                        })
                    } else {
                        res(false);
                    }
                }
                imgs.onerror = function () {
                    res(false);
                }
            } else {
                res(false);
            }
        })
    },

    /** 鼠标按钮事件触发 */
    cancelCanvas: function () {
        $(this.self).find(".fPenBtn").removeClass("active");
        $(this.self).find(".fMouseBtn").addClass("active");
        /** 隐藏批注的窗口 */
        $(this.self).find(".pen").hide();
        /** 显示工具栏窗口 */
        $(this.self).find(".toolBtn").addClass("show");
        /** 显示左右切换 以及关闭按钮 */
        $(this.self).find(".lBtn,.rBtn").show()
        if (_dmStore.img.penCanvasObj) {
            _dmStore.img.penCanvasObj.clearsCanvasid();
            _dmStore.img.penCanvasObj = null;
        }

        if (_dmStore.share.set.syn.status) {
            var params = {}
            params.event = 'close-canavs'
            _dmStore.img.send.bigShareFun(params)
        }
    },

    /** 分享图片 */
    shareImg: function () {
        var obj = this;
        // 大图模式有讨论协同，普通图片直接发起协同
        let switchDefaultModel = !this.state.bigImages;
        _dmStore.share.syn.checkBox("", _dmStore.file.FileEnum.Img, switchDefaultModel).then((args) => {
            if (args.status) {
                obj.shareBtnFun(args.type);
            }
        });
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

        var touchFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click touchstart", function (event) {
                    event.preventDefault();
                    callback(this, index);
                })
            })
        }

        clickFun(".imgCloseBtn", function () {
            that.isSaveCommentCheck().then(() => {
                that.trigger("reback", {});
            })
        })

        clickFun(".lBtn", function () {
            that.turnLeftFun();
        })

        clickFun(".rBtn", function () {
            that.turnRightFun();
        })

        touchFun(".imgShade", function () {
            _dmTool.tip.show("主持模式，无法操作！");
        })

        clickFun(".fPenBtn", function () {
            that.imgCanvas();
        })

        clickFun(".fMouseBtn", function () {
            that.cancelCanvas();
        })

        clickFun(".fShareBtn", function () {
            that.shareImg();
        })

        /** 批注图片《放大》事件绑定 */
        clickFun("#zoom-in", function () {

            /** 发送图片操作事件命令 */
            that.trigger("photoSharingEvent", {
                type: "zoom-in"
            });

        })

        /** 批注图片《缩小》 */
        clickFun("#zoom-out", function () {
            /** 发送图片操作事件命令 */
            that.trigger("photoSharingEvent", {
                type: "zoom-out"
            });
        })

        /** 批注图片《最佳比例》 */
        clickFun("#home", function () {
            /** 发送图片操作事件命令 */
            that.trigger("photoSharingEvent", {
                type: "home"
            });
        })

        /** 批注图片《向右旋转》 */
        clickFun("#rotate-right", function () {
            /** 发送图片操作事件命令 */
            that.trigger("photoSharingEvent", {
                type: "rotate-right"
            });
        })

        /**  批注图片《向右旋转》 */
        clickFun("#rotate-left", function () {
            /** 发送图片操作事件命令 */
            that.trigger("photoSharingEvent", {
                type: "rotate-left"
            });
        })

    },
    /** 显示 */
    showPageFun: function () {
        var that = this;
        $(this.self).find(".imgDivItem").removeClass("active").eq(this.state.pos).addClass("active");
        $(this.self).find(".imgDivPos li").removeClass("active").eq(this.state.pos).addClass("active");

        // $(this.self).find(".imgDivItemPImg").each(function () {
        //     that.touchTurnPage(this);
        // })

        if (!that.state.isShare && !_dmStore.share.set.syn.status) {
            that.bShareFun(false)
        }

    },
    /** 手势翻页 */
    touchTurnPage: function (self) {
        var that = this;
        /** 手势翻页动画 */
        var sX = 0;
        var sY = 0;
        var sStatus = false;
        var tStatus = false;
        var slideW = $(self).width();

        var lenT = 0;
        $(self)
            .unbind()
            .bind("touchstart", function (e) {
                sStatus = true;
                tStatus = true;
                sX = e.originalEvent.changedTouches[0].pageX;
                sY = e.originalEvent.changedTouches[0].pageY;
                if (e.originalEvent.changedTouches.length > 1) {
                    sStatus = false;
                    tStatus = false;
                }
            })
            .bind("touchmove", function (e) {
                if (e.originalEvent.changedTouches.length > 1) {
                    sStatus = false;
                    tStatus = false;
                }
                if (tStatus) {
                    var lenY = parseInt(e.originalEvent.changedTouches[0].pageY - sY);
                    lenT = e.originalEvent.changedTouches[0].pageX - sX;
                    var wT = that.slideScroll[that.state.pos];
                    if ((wT.x <= wT.maxScrollX || wT.maxScrollX == 0) && lenT < 0) {
                        /** 下一页 */
                        sStatus = true;
                    } else if (wT.x >= 0 && lenT > 0) {
                        /** 上一页 */
                        sStatus = true;
                    } else {
                        sStatus = false;
                        lenT = 0;
                        sX = e.originalEvent.changedTouches[0].pageX;
                    }
                    if (sStatus) {
                        if (Math.abs(lenY) > $(self).height() / 5 || e.originalEvent.changedTouches.length > 1) {
                            sStatus = false;
                            lenT = 0;
                        }
                    }
                }
            })
            .bind("touchend", function () {
                if (tStatus) {
                    sStatus = false;
                    if (lenT >= slideW * 0.15) {
                        that.turnLeftFun();
                    } else if (lenT <= slideW * -0.15) {
                        that.turnRightFun();
                    } else {

                    }
                }
            });
    },

    /** 上一张 */
    turnLeftFun: function () {
        var that = this;

        that.isSaveCommentCheck().then(async () => {
            let _pos = that.state.pos;

            if (_pos == 0) {
                _pos = that.state.list.length - 1;
            } else {
                _pos--;
            }
            // 验证解密及等待解密
            if (dm.isEncrypt && that.state.list[_pos].isDecryptStatus < 1) {
                await _dmStore.decrypt.checkDecryptFile(that.state.list[_pos]);
            }
            
            let showImageModule = () => {
                // 删除解密文件
                _dmStore.decrypt.delDecryptFile(that.state.list[that.state.pos]);

                that.state.pos = _pos;

                _dmStore.img.currentImgOneData.x = 0
                _dmStore.img.currentImgOneData.y = 0
                _dmStore.img.currentImgOneData.rotate = 0

                that.state.bigImages = that.state.list[that.state.pos].isImagesType

                _dmStore.img.currentImgOneData.x = 0
                _dmStore.img.currentImgOneData.y = 0
                _dmStore.img.currentImgOneData.rotate = 0

                /** 判断批注对象不为空 */
                if (_dmStore.img.penCanvasObj) {
                    /** 则清空画板 */
                    _dmStore.img.penCanvasObj.clearsCanvasid();
                }
                that.domFun();
            };
            // 如果是大图加解密文件,并且是gc系统时进行延时，否则渲染会卡顿
            if (dm.isEncrypt && that.state.bigImages && _dmTool.equipmentType.sysType == 'gc') {
                _dmTool.loadTip.show(i18next.t("加载中！"));
                setTimeout(() => {
                    _dmTool.loadTip.hide();
                    showImageModule();
                }, 1500);
            } else {
                showImageModule();
            }
            // if(that.state.bigImages){
            //     that.bigShow()
            // }else{
            //     that.zoomFun();
            //     that.slideScrollFun[that.state.pos]();
            //     that.showPageFun();
            // }
            // that.slideScrollFun[that.state.pos]();
            // that.showPageFun();
        })
    },
    /** 下一张 */
    turnRightFun: function () {
        var that = this;
        that.isSaveCommentCheck().then(async () => {
            let _pos = that.state.pos;
            if (_pos == that.state.list.length - 1) {
                _pos = 0;
            } else {
                _pos++;
            }
            // 验证解密及等待解密
            if (dm.isEncrypt && that.state.list[_pos].isDecryptStatus < 1) {
                await _dmStore.decrypt.checkDecryptFile(that.state.list[_pos]);
            }

            let showImageModule = () => {
                // 删除解密文件
                _dmStore.decrypt.delDecryptFile(that.state.list[that.state.pos]);
                
                that.state.pos = _pos;

                that.state.bigImages = that.state.list[that.state.pos].isImagesType

                _dmStore.img.currentImgOneData.x = 0
                _dmStore.img.currentImgOneData.y = 0
                _dmStore.img.currentImgOneData.rotate = 0

                /** 判断批注对象不为空 */
                if (_dmStore.img.penCanvasObj) {
                    /** 则清空画板 */
                    _dmStore.img.penCanvasObj.clearsCanvasid();
                }
                that.domFun();
            };
            // 如果是大图加解密文件,并且是gc系统时进行延时，否则渲染会卡顿
            if (dm.isEncrypt && that.state.bigImages && _dmTool.equipmentType.sysType == 'gc') {
                _dmTool.loadTip.show(i18next.t("加载中！"));
                setTimeout(() => {
                    _dmTool.loadTip.hide();
                    showImageModule();
                }, 1500);
            } else {
                showImageModule();
            }

            // if(that.state.bigImages){
            //     that.bigShow()
            // }else{
            //     that.zoomFun();
            //     that.slideScrollFun[that.state.pos]();
            //     that.showPageFun();
            // }
            // that.slideScrollFun[that.state.pos]();
            // that.showPageFun();
        })
    },

    /**
     * 图片协同 发送命令
     * @param {*} e 命令头类型
     * @param {*} limit 限制用户或终端
     * @param {*} ask 是否主动询问
     */
    shareImgFun: function (e, limit, ask) {
        let imgState = view.state;

        var params = {}
        switch (e) {

            /** 打开img */
            case _dmStore.img.ImgEnum.Open: {
                // 单独发送无需记录
                if (!(limit && (limit.userId || limit.nodeId))) {
                    _dmStore.share.syn.start({
                        fuid: imgState.list[imgState.pos].fuid,
                        /** 处理是通过白板发起的协同时 */
                        fType: _dmStore.file.FileEnum.Img
                    })
                }

                params.userId = _dmApi.user.id;
                params.fuid = imgState.list[imgState.pos].fuid
                params.model = _dmStore.share.set.syn.synControl;
                params.fId = imgState.list[imgState.pos].id;
                params.ask = ask || false;
                params.bigImages = imgState.bigImages

                if (imgState.bigImages) {
                    _dmStore.img.currentImgOneData.rotate = _dmStore.img.imgViewer.viewport.getRotation()
                    params.currentImgOneData = JSON.stringify(_dmStore.img.currentImgOneData)
                } else {
                    params.zoom = view.slideScroll[imgState.pos].scale
                    params.x = view.slideScroll[imgState.pos].x
                    params.y = view.slideScroll[imgState.pos].y
                }

                params.type = _dmStore.img.ImgEnum.Open
                break;
            }
            /** 关闭img */
            case _dmStore.img.ImgEnum.Close: {
                _dmStore.share.syn.end();
                _dmTool.tip.show("您取消了协同");

                params.type = _dmStore.img.ImgEnum.Close
                break;
            }
            /** 切换img */
            case _dmStore.img.ImgEnum.Changes: {

                params.userId = _dmApi.user.id;
                params.fuid = imgState.list[imgState.pos].fuid
                params.model = _dmStore.share.set.syn.synControl;
                params.fId = imgState.list[imgState.pos].id;
                params.ask = true;
                params.type = _dmStore.img.ImgEnum.Changes
                params.bigImages = imgState.bigImages

                if (imgState.bigImages) {
                    /** 切换时清空大图历史数据 */
                    params.currentImgOneData = JSON.stringify({ x: 0, y: 0, s: 0, url: "", title: "", rotate: 0 })
                }

                break;
            }
            /** 切换模式 */
            case _dmStore.img.ImgEnum.Model: {
                params.fId = imgState.list[imgState.pos].id;
                params.model = _dmStore.share.set.syn.synControl;
                params.userId = _dmApi.user.id;
                params.type = _dmStore.img.ImgEnum.Model

                if (imgState.bigImages) {
                    // state.currentImgOneData.rotate = state.imgViewer.viewport.getRotation()
                    // params.currentImgOneData = JSON.stringify(state.currentImgOneData)
                } else {
                    params.zoom = view.slideScroll[imgState.pos].scale
                    params.x = view.slideScroll[imgState.pos].x
                    params.y = view.slideScroll[imgState.pos].y
                }

                break;
            }
        }
        params.isPostil = false
        if (_dmStore.img.penCanvasObj) {
            params.isPostil = true
        }
        params.width = window.outerWidth
        params.height = window.outerHeight
        _dmStore.img.send.setShareFun(params, limit);
    },
    /** 收到协同命令后 */
    getShareFun: function (_data, userIdFrom, callback) {
        var that = this
        if (userIdFrom != _dmApi.user.id && _dmStore.login.judgeSeat) {
            /** 是否接收执行 */
            var checkFun = function () {

                /** 判断是否为大屏 */
                if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                    if (_dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1) {
                        return true;
                    }
                    else {
                        return false;
                    }
                }
                else {
                    // 被协同时，未单独查看，或是发起协同者
                    if ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) || _dmStore.share.set.syn.status || _data.type == _dmStore.img.ImgEnum.Open) {
                        return true;
                    }
                    else {
                        return false;
                    }
                }
            }

            switch (_data.type) {
                /** 切换img */
                case _dmStore.img.ImgEnum.Changes:
                /** 打开img */
                case _dmStore.img.ImgEnum.Open: {

                    /** 防止切换图片时 被协同人员正退出查看 */
                    if (_data.type == _dmStore.img.ImgEnum.Changes && !$(that.self).hasClass("active")) {
                        return
                    }

                    _dmStore.share.syn.play({
                        userId: userIdFrom,
                        fuid: _data.fId + "_" + userIdFrom,
                        synControl: _data.model,
                        fType: _dmStore.file.FileEnum.Img
                    });

                    if (checkFun()) {
                        that.state.shareImgWidth = _data.width
                        that.state.shareImgheight = _data.height
                        /** 通过文件id，返回文件对象 */
                        _dmStore.file.searchFile(_data.fId, function (item) {
                            if (item) {
                                /** 进入协同 */
                                var inShareFun = async function () {

                                    // 如果当前是大屏，结束播放信号
                                    _dmStore.share.sameBigScreen.stop();

                                    var imgList = []
                                    imgList.push(item)

                                    _dmStore.file.getFileIsOpen(item, function () {

                                        // 打开时，触发关闭再打开，切换时不关闭，直接更新
                                        if (_data.type == _dmStore.img.ImgEnum.Open) {
                                            // 隐藏其他文件
                                            _dmStore.file.hideAllFile();
                                        }

                                        dm.showModule("TPCK", {
                                            nowImgPos: 0,
                                            imgList: imgList,
                                            isImagesType: _data.bigImages,
                                            isShare: true,
                                            shareData: _data
                                        })

                                        _dmStore.share.get.syn.isSingle = false;
                                        _dmStore.share.shareTipUi();
                                    })

                                };
                                /** 是否为主动问后的协同,不用确认 并且是大屏进入 */
                                if (_data.ask || !_dmStore.share.get.syn.isSingle || _dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                                    inShareFun();
                                }
                                else {
                                    /** 已存在，不用再次提示 */
                                    if (!_dmStore.share.get.syn.isCheck && _dmStore.login.judgeSeat) {
                                        var lookShareView = function () {
                                            _dmStore.share.get.syn.isSingle = false;
                                            _dmStore.share.get.syn.isCheck = true;
                                            _dmStore.share.shareTipUi();
                                            if (callback) {
                                                callback(function () {
                                                    _dmStore.share.send.enquireShareStatus(true);
                                                })
                                            } else {
                                                _dmStore.share.send.enquireShareStatus(true);
                                            }
                                        }
                                        // 被协同时，是否需要确认框
                                        if (_dmStore.share.beSynCheckBox) {
                                            var shareUserName = _dmStore.user.getUserInfo(_dmStore.share.get.syn.userId).nickname;
                                            /** 提示是否查看协同文件 */
                                            _dmTool.alertBox.show({
                                                type: "info",
                                                txt: shareUserName + i18next.t("发起文件协同,是否查看？"),
                                                btn: [{
                                                    t: "不查看",
                                                    style: "",
                                                    fun: function () {
                                                        _dmStore.share.get.syn.isCheck = true;
                                                        _dmStore.share.shareTipUi();
                                                    }
                                                }, {
                                                    t: "查看",
                                                    style: "default",
                                                    fun: function () {
                                                        lookShareView();
                                                    }
                                                }],
                                                isClose: true,
                                                onClose: function () {
                                                    _dmStore.share.get.syn.isCheck = true;
                                                    _dmStore.share.shareTipUi();
                                                }
                                            });
                                        }
                                        else {
                                            lookShareView();
                                        }
                                    }
                                }
                            } else {
                                // 无权查看该文件，单独业务处理，访问接口，在线看
                            }
                        })
                    }
                    break;
                }
                /** 关闭img */
                case _dmStore.img.ImgEnum.Close: {

                    /** 清空状态 */
                    var clearFun = function () {

                        // 如果当前是大屏，开始播放信号
                        _dmStore.share.sameBigScreen.play();

                        _dmStore.share.syn.stop();

                        _dmTool.tip.show("发起人取消了协同")
                    }

                    if (checkFun()) {
                        clearFun();
                        that.hideFun();
                    }
                    else {
                        clearFun();
                    }
                    // 顶部菜单 固定显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.barShow.value, true);
                    break;
                }
                /** 切换主持和讨论 */
                case _dmStore.img.ImgEnum.Model: {
                    if (checkFun()) {
                        if (_data.model) {
                            $(that.self).find(".imgShade").hide();

                        } else {
                            /** 当前img页面是否打开 */
                            if ($(that.self).hasClass("active") && that.state.list[that.state.pos].id == _data.fId) {
                                $(that.self).find(".imgShade").show();
                            }
                        }
                        _dmStore.share.syn.beSynModel(_data.model);
                        that.beShareFun(_data);
                    } else {
                        _dmStore.share.syn.beSynModel(_data.model);
                    }

                    break;
                }
            }
        }
    },
    // 收到小图协同命令
    // getShareFunSmall: function (args) {
    //     if (!view.slideScroll[0]) return;
    //     switch (args.type) {
    //         // 移动
    //         case "scroll": {
    //             view.slideScroll[0].scrollTo(args.x, args.y, 0, '', true)
    //         } break;
    //         // 缩放
    //         case "zoom": {
    //             view.slideScroll[0].zoom(args.scale);

    //             setTimeout(function () {
    //                 view.slideScroll[0].refresh()
    //             }, 0)
    //         } break;
    //     }
    // },

    /** 发起协同弹框按钮执行方法，e切换模式,t不管当前状态，直接再发起一次协同（白板取消批注时） */
    shareBtnFun: function (e, t) {
        var that = this;
        /** 开始分享 */
        var statusT = $(this.self).find(".pFileBtn.fShareBtn").hasClass("active");

        var logTitle=''
        var logMemo=''

        switch (e) {
            /** 取消 */
            case "exit":
                /** 判断是打开协同还是关闭协同 */
                if (statusT) {
                    $(that.self).find(".fShareBtn").removeClass("active shareHost shareDiscuss");

                    view.shareImgFun(_dmStore.img.ImgEnum.Close)

                    that.bShareFun(false);
                    
                    logTitle= "关闭文件"
                    logMemo= _dmApi.user.nickname + '关闭'+this.state.list[this.state.pos].title+" 协同文件"
    
                }
                break;
            /** 主持模式 */
            case "host":
                _dmStore.share.syn.synModel(true);
                /** 判断是打开协同还是关闭协同 或再次发起 */
                if (!statusT || t) {
                    /** view.shareImgFun(_dmStore.img.ImgEnum.Close) */
                    view.shareImgFun(_dmStore.img.ImgEnum.Open)
                }

                if ($(that.self).find(".fShareBtn").hasClass("shareDiscuss")) {
                    $(that.self).find(".fShareBtn").removeClass("shareDiscuss");
                }
                $(that.self).find(".fShareBtn").addClass("active shareHost");


                logTitle= "协同文件"
                logMemo= _dmApi.user.nickname + '以主持模式协同'+this.state.list[this.state.pos].title+" 图片文件"

                that.bShareFun(true, true);

                // that.trigger("shareType", {
                //     type: "host"
                // })

                view.shareImgFun(_dmStore.img.ImgEnum.Model)

                break;
            /** 讨论模式 */
            case "discuss":
                _dmStore.share.syn.synModel(false);
                /** 判断是打开协同还是关闭协同 或再次发起 */
                if (!statusT || t) {
                    /** view.shareImgFun(_dmStore.img.ImgEnum.Close) */
                    view.shareImgFun(_dmStore.img.ImgEnum.Open)
                }

                logTitle= "协同文件";
                logMemo= _dmApi.user.nickname + '以主持模式协同'+this.state.list[this.state.pos].title+" 图片文件"

                if ($(that.self).find(".fShareBtn").hasClass("shareHost")) {
                    $(that.self).find(".fShareBtn").removeClass("shareHost");
                }
                $(that.self).find(".fShareBtn").addClass("active shareDiscuss");

                that.bShareFun(true, false);

                view.shareImgFun(_dmStore.img.ImgEnum.Model);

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
    },

    /** 被协同 */
    beShareFun: function (_data) {
        var that = this;
        if (!_data.bigImages) {
            that.state.smallImgData = _data
        }
        switch (_data.type) {
            /** 打开img */
            case _dmStore.img.ImgEnum.Open: {
                that.bShareFun(true, _data.model);
                break;
            }
            /** 关闭img */
            case _dmStore.img.ImgEnum.Close: {
                that.bShareFun(false);
                break;
            }
            /** 切换img */
            case _dmStore.img.ImgEnum.Changes: {
                that.bShareFun(true, _data.model, true);
                break;
            }
            /** 控制主持还是讨论 */
            case _dmStore.img.ImgEnum.Model: {
                that.bShareFun(true, _data.model);
                break;
            }
        }
    },

    /**
     * 协同或被协同时的状态等控制
     * @param {*} e 是否协同中
     * @param {*} t 协同模式，true 主持，false 讨论
     * @param {*} isChange 是否为切换图片
     */
    bShareFun: function (e, t, isChange) {
        if (e) {
            /** 是否为发起方 */
            if (_dmStore.share.set.syn.status) {

                $(this.self).find(".pFileBtn.fShareBtn").addClass("active");

                if (!isChange) {
                    if (t) {
                        _dmTool.tip.show("请开始主持会议");
                    }
                    else {
                        _dmTool.tip.show("您已发起讨论");
                    }
                }
            }
            else if (_dmStore.share.get.syn.status) {

                var shareUserName = _dmStore.user.getUserInfo(_dmStore.share.get.syn.userId).nickname;

                $(this.self).find(".filePageBtnBRS").hide();
                $(this.self).find(".rBtn,.lBtn").hide();
                $(this.self).find(".pFileBtn.fShareBtn").hide();
                if (t) {
                    if (!isChange) {
                        _dmTool.tip.show(shareUserName + i18next.t("开始主持会议"));
                    }
                    $(this.self).find(".imgShade").show();
                } else {
                    if (!isChange) {
                        _dmTool.tip.show(shareUserName + i18next.t("发起了讨论"));
                    }
                    $(this.self).find(".imgShade").hide();
                }

                // 切换模式后重置
                if (view.slideScrollFun[0]) {
                    view.slideScrollFun[0]();
                }
            }

        } else {
            $(this.self).find(".filePageBtnBRS").show();
            $(this.self).find(".rBtn,.lBtn").show();
            $(this.self).find(".pFileBtn.fShareBtn").removeClass("active").show();
            $(this.self).find(".imgShade").hide();
        }
        // 左上角标识
        _dmStore.share.shareTipUi();
    },

    /** 小图缩放 */
    zoomFun: function () {
        var that = this;
        var list = this.state.list;

        var wW = window.innerWidth;
        var wH = window.innerHeight;
        for (var i = 0; i < list.length; i++) {
            that.slideScrollFun[i] = (function (nP) {
                return function () {
                    let img_url = list[nP].url.real;
                    /** 创建对象 */
                    let img = new Image();
                    /** 创建对象 */
                    img.src = img_url;
                    img.onload = function () {
                        var startZoomNum = 1;
                        /** 比例，高比较高 */
                        if (img.height / (img.width / wW) > wH) {
                            startZoomNum = window.innerHeight / img.height;
                        } else {
                            startZoomNum = window.innerWidth / img.width;
                        }
                        $(".imgDivItem .slide" + nP + ">div").css({
                            width: img.width + "px",
                            height: img.height + "px"
                        });

                        /** 初始化 */
                        try {
                            that.slideScroll[nP].disable();
                            that.slideScroll[nP].destroy();
                            that.slideScroll[nP] = null;
                        } catch (e) { }
                        /** IScrollZoom */
                        that.slideScroll[nP] = new IScrollZoom(
                            ".imgDivItem .slide" + nP + "", {
                            zoom: true,
                            zoomMin: Math.min(startZoomNum / 1.5, 1),
                            zoomMax: startZoomNum * 1.5,
                            startZoom: Math.min(startZoomNum, 1),
                            mouseWheel: true,
                            scrollX: true,
                            scrollY: true,
                            centerY: true,
                            /** momentum: false, */
                            wheelAction: "zoom",
                            // startX:0,
                            // startY:270,
                            // disableMouse: false,
                            // disablePointer: false,
                            freeScroll: true,

                        });

                        // that.slideScroll[nP].on("zoomEnd", function () {
                        //     var scale = that.slideScroll[nP].scale
                        //     var Y = that.slideScroll[nP].startY.toFixed(2)
                        //     var X = that.slideScroll[nP].startX.toFixed(2)
                        //     /** if(_dmStore.share.set.syn.status && _dmStore.share.set.syn.synControl && that.state.list[that.state.pos].id == _dmStore.share.set.syn.fuid.split("_")[0] && that.state.isShare){ */
                        //     _dmStore.img.smallData.x = X
                        //     _dmStore.img.smallData.y = Y
                        //     _dmStore.img.smallData.scale = scale
                        //     _dmStore.img.smallData.type = 1
                        //     _dmStore.img.smallImgEvent()
                        //     // }

                        // })

                        // that.slideScroll[nP].on("scrollEnd", function () {
                        //     var Y = that.slideScroll[nP].y.toFixed(2)
                        //     var X = that.slideScroll[nP].x.toFixed(2)
                        //     var scale = that.slideScroll[nP].scale
                        //     /** if(_dmStore.share.set.syn.status && _dmStore.share.set.syn.synControl && that.state.list[that.state.pos].id == _dmStore.share.set.syn.fuid.split("_")[0] && that.state.isShare){ */
                        //     _dmStore.img.smallData.x = X
                        //     _dmStore.img.smallData.y = Y
                        //     _dmStore.img.smallData.scale = scale
                        //     _dmStore.img.smallData.type = 0
                        //     _dmStore.img.smallImgEvent()
                        //     // }
                        // })

                        // if (!that.state.bigImages && that.state.smallImgData != null) {
                        //     that.slideScroll[nP].zoom(that.state.smallImgData.zoom)
                        //     that.slideScroll[nP].scrollTo(that.state.smallImgData.x, that.state.smallImgData.y, 0, '', true)
                        // }
                    };
                };
            })(i);
        }
    },
    // 图片删除后更新数据
    updateImgData(topicid, delFileIds, isDelTopic) {
        if ($(this.self).length && this.state.topicId == topicid) {
            if (isDelTopic) {
                _dmStore.img.closeImg();
                logic.hide();
                return
            }
            let fid = null;
            // 大图被删除后数据更改需知道下个展示的大图id
            if (this.state.bigImages && delFileIds) {
                let foundItem = this.state.list.find((item) => {
                    return delFileIds.indexOf(item.id) === -1;
                });
                fid = foundItem ? foundItem.id : null;
            }
            _dmStore.img.init(topicid, fid);
        }
    },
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

        if (_data.imgList.length == 0) {
            _dmStore.img.closeImg();
            return
        }

        /** 数据初始化 */
        view.dataFun({
            topicId: _data.topicId,
            pos: _data.nowImgPos,
            list: _data.imgList,
            isImagesType: _data.isImagesType,
            isShare: _data.isShare || false,
            shareData: _data.shareData,
        });

        /** 返回 */
        view.on("reback", function (args) {
            _dmStore.share.syn.hintQuitSynergy(function () {
                _dmStore.img.closeImg();
            })
        })

        /** 大屏协同事件 */
        view.on("photoSharingEvent", function (args) {
            _dmStore.img.photoSharingEvent(args.type)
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

    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;

        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        view.init();

        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic, view);
export default moduleExport;