/** 会议详情 */
let _dmTool, _dmStore, _dmApi, _dmClient, _dmWebsocket;
/** 页面样式 */
import './css/public.less';
// 生成二维码文件
import "../../../../assets/js/lib/qrcode.js";
// 轮播图
import "../../../../assets/js/lib/swiper.min.js";

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "会议信息",
        /** 模块标识 */
        nickTitle: "HYXX",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.modulePage
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#contentHome",
    /** 数据 */
    state: {
        // 下载的文件列表
        downLoadFileList: [],
        // 当前会议室下今日的会议
        roomMeetings: [],
        // 当前的会议信息
        nowmeeting: {},
        // 渲染的时间轴  开始时间和结束时间
        startEndTime: {
            start: 8,
            end: 20
        },
        informationData: [],         // 信息发布的总数据
        copywritingData: [],         // 信息文案数据
        // 信息发布图片和视频变量
        imgVideoObj: {
            currentArrayIndex: 0,    // 播放的图片或视频数据父元素集合下标
            currentArray: {},        // 播放的图片或视频数据对象
            currentIndex: 0,         // 正在播放的视频或图片列表下标
            playCount: 0,          // 播放的次数
            maxPlayCount: 2,       // 最多播放几次
            isNextItem: false,      // 是否继续循环播放
            mySwiper: null,         // 图片swiper
            informationDataLength: 0,  // 图片和视频列表中只有一个图片或视频的长度 用于只有一条不会再次调用函数
            imgTime1: null,      // 只有一张图片的延时器
            imgTime2: null,      // 图片延时器
            isstartAutoplay: false,  // 是否手动切换图片
            activeIndex: 0,           // 图片切换到第几张了
            mySwiperScreen: null,     // 全屏展示的swiper
            movementTimeout: null,        // 手动切换图片时重新自动播放的延时器
            movementTime: 10000,         // 手动切换后停顿再次播放的时间
        },
        // 快速点击节流延时器
        refreshThrottle: null,
    },
    /** 初始化 */
    init: function (_self) {
        /** DOM结构 */
        if (!$(this.self).length) {
            _self.html(`
                <div id="contentHome">
                    <div class="meetingBox">
                        
                    </div>
                    <div class="blueBg"></div>
                    <div class="idleMeeting">
                        <div class="idleCode">
                            <div class="reservationCode">
                                <div id="reservationCode"></div>
                            </div>
                            <span>请使用钉钉/企业微信</span>
                            <span>扫码预约</span>
                        </div>
                        <div class="videoContainer"></div>
                        <div class="imageContainer"></div>
                    </div>
                    <div class="nextBox">
                        <div class="nextMeetingBox">
                            <div class="nextBoxStr">
                                
                            </div>
                            <div class="scanCodeBox">
                                <div class="scanCode">
                                    <div id="scanCode"></div>
                                </div>
                                <div class="scanCodeImg"></div>
                                <div class="scanCodeText">扫码签到</div>
                            </div>
                        </div>
                        <div class="meetingTimeAxis">
                            <div id="timelineBox"></div>
                            <div class="meetingBtn">
                                <div class="reservationBtn"  data-type="reservation">
                                    <div class="reservationBtnImg"></div>
                                    <span>预约</span>
                                </div>
                                <div class="fastReservationBtn" data-type="fastReservation">
                                    <div>
                                        <div class="fastReservationBtnImg"></div>
                                        <span>30min</span>
                                    </div>
                                    <div class="fastText">快速预约</div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="swiperScreen"></div>
                </div>`
            );
        }
    },
    /** 数据更新 */
    dataFun: function (data) {
        // 当前进行中的会议
        this.state.nowmeeting = data.nowmeeting;
        // 当前会议室下今日的会议
        this.state.roomMeetings = data.roomMeetings;
        // 数据
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        $(this.self).find(".meetingBox").html("");
        var nowmeeting = this.state.nowmeeting;
        var meetingBoxStr = "";
        if (nowmeeting.id) {

            $(this.self).find(".meetingBox,.scanCodeBox").show();

            let openTime = _dmTool.timeStatus.formatDate(nowmeeting.openTime, 13);
            let closeTime = _dmTool.timeStatus.formatDate(nowmeeting.closeTime, 13);

            meetingBoxStr = `
                <div class="meetingNameTitle">`+ nowmeeting.meetingName + `</div>
                <div class="meetingTime">
                    <div class="meetingTimeImg"></div>
                    <div class="timeText">`+ _dmTool.timeStatus.formatDate(openTime, 3) + ` - ` + _dmTool.timeStatus.formatDate(closeTime, 3) + ` </div>
                </div>
                <div class="createUserName">
                    <div class="meetingUser"></div>
                    <div class="nameText">`+ (nowmeeting.originatorName ? nowmeeting.originatorName : "暂无") + `</div>
                </div>
                <div class="videoContainer"></div>
                <div class="imageContainer"></div>
            `

            $(this.self).find(".meetingBtn,.idleMeeting").hide();

            if ($("body").hasClass("artblue")) {
                $(this.self).find(".blueBg").show();
            }

            // 签到二维码
            this.setHomeCode(nowmeeting.id);

            $(this.self).find(".scanCodeText").text("扫码签到");


            this.setFontSizeFun($(this.self).find('.meetingNameTitle'), this.state.nowmeeting.meetingName, 2, 3.5, 35, 0.6);

            // 开启会议中的灯带
            if (_dmTool.equipmentType.sysType == 'az') {
                _dmClient.set.meetingLedLight();
            }


            dm.getModule("RYDL").then((moduleObj) => {
                if (!moduleObj) return;
                if (moduleObj) {
                    // console.log(moduleObj);
                }
            })

        } else {
            $(this.self).find(".meetingBox,.scanCodeBox,.signInBtn").hide();
            $(this.self).find(".idleMeeting").show();
            $(this.self).find(".meetingBtn").css({ "display": "flex" });

            // 预约二维码
            this.setReservationCode();

            // 开启会议空闲中的灯带
            if (_dmTool.equipmentType.sysType == 'az') {
                _dmClient.set.idleLedLight();
            }
        }

        // 会议简介
        $(this.self).find(".meetingBox").append(meetingBoxStr);

        this.setTimeAxis()
        this.eventFun();

        logic.getInformation((res) => {
            that.playNextItem(res);
        })
    },

    // 设置下一场会议
    setNextMeetingName: function (nextMeetingList) {
        var nowmeeting = this.state.nowmeeting;
        var nextBoxStr = "";
        $(this.self).find(".nextBoxStr").html("");
        var meetingList = [];
        // 给会议列表按照时间来排序
        try {
            meetingList = nextMeetingList.sort(function (a, b) {
                return a.openTime - b.openTime;
            });
        } catch (error) {
            
        }
        
        for (let index = 0; index < meetingList.length; index++) {

            let item = meetingList[index];
            // 下一个未开始会议
            if (item.status == dm.sysEnum.meetingStatus.notStarted) {
                let yearTime = _dmTool.timeStatus.formatDate(item.openTime, 8);
                let openTime = _dmTool.timeStatus.formatDate(item.openTime, 3);
                let closeTime = _dmTool.timeStatus.formatDate(item.closeTime, 3);
                nextBoxStr = `
                    <div class="nextImgBox">
                        <div class="nextImg"></div>
                        <div class="nextIcon"></div>
                    </div>
                    <div class="nextMeeting">
                        <div class="nextTime">`+ yearTime + openTime + ` - ` + closeTime + `</div>
                        <div class="nextMeetingName">`+ item.meetingName + `</div>
                    </div>
                `
                break
            }

        }

        if (!nextBoxStr) {
            nextBoxStr = `
                <div class="nextImgBox">
                    <div class="nextImg notNextImg"></div>
                    <div class="nextIcon notNextIcon"></div>
                </div>
                <div class="nextMeeting">
                    <div class="nextMeetingName">会议室暂无预约</div>
                </div>
            `
        }

        // 下一场会议
        $(this.self).find(".nextBoxStr").append(nextBoxStr);
    },

    // 设置会议进行中的签到二维码
    setHomeCode: function (id) {
        var qrcode = null;
        $(this.self).find("#scanCode").html("");
        var height = parseInt($(this.self).find("#scanCode").outerHeight());

        var width = parseInt($(this.self).find("#scanCode").outerWidth());

        var qrcode = new QRCode("scanCode", {
            correctLevel: 3,
            width: width,
            height: height,
        });
        // 处理路径中把会议id放到路径中
  
        let url = dm.sysParam.mobileMeetingSignUrl.replace(/\{0\}/,_dmStore.meeting.nowmeeting.id?_dmStore.meeting.nowmeeting.id:'');
        url = url.replace(/\{1\}/,_dmApi.node.tenantId?_dmApi.node.tenantId:'');
        url = url.replace(/\{2\}/,_dmApi.config.tenantSystem.DINGDING_APPLICATION_CONFIG.corpId?_dmApi.config.tenantSystem.DINGDING_APPLICATION_CONFIG.corpId:'');
        // 生成二维码
        //console.log(dm.sysParam , url,_dmApi.config.tenantSystem,_dmStore,_dmApi.node)
        qrcode.makeCode(dm.sysParam.MOBILE_APPLICATION_INDEX + url);
    },

    // 首页会议空闲时的预约二维码
    setReservationCode: function () {
        var qrcode = null;
        $(this.self).find("#reservationCode").html("");
        var height = parseInt($(this.self).find("#reservationCode").outerHeight());

        var width = parseInt($(this.self).find("#reservationCode").outerWidth());

        var qrcode = new QRCode("reservationCode", {
            correctLevel: 3,
            width: width,
            height: height,
        });
        // 处理路径中把会议室编号放到路径中
        let url = dm.sysParam.mobileMeetingReservationUrl.replace(/\{0\}/, dm.meetRoomDeploy.roomNo?dm.meetRoomDeploy.roomNo:'');
        url = url.replace(/\{1\}/,_dmApi.node.tenantId?_dmApi.node.tenantId:'');
        url = url.replace(/\{2\}/,_dmApi.config.tenantSystem.DINGDING_APPLICATION_CONFIG.corpId?_dmApi.config.tenantSystem.DINGDING_APPLICATION_CONFIG.corpId:'');
        // 生成二维码
        qrcode.makeCode(dm.sysParam.MOBILE_APPLICATION_INDEX + url);
    },



    // 信息发布滚动展示
    playNextItem: function (res) {
        var that = this;
        if (res && res.data) {
            that.state.copywritingData = [];
            $(that.self).find(".meetingNameTitle").css({ "width": "100%" });
            that.state.informationData = res.data;

            that.state.imgVideoObj.currentArrayIndex = 0;
            that.state.imgVideoObj.currentIndex = 0;
            that.state.imgVideoObj.playCount = 0;
            that.state.imgVideoObj.informationDataLength = 0;
            // 是否不展示图片dom
            let isRemoveImgDom = true;
            // 是否不展示视频dom
            let isRemoveVideoDom = true;
            that.state.informationData.forEach(function (item) {
                // type: 信息发布类型  1:文案类型, 2:图片类型  3:视频类型
                if (item.type == 1 && item.title) {
                    that.state.copywritingData.push(item.content);
                }
                if (item.type != 1 && item.datumUrls.length >= 0) {

                    $(that.self).find(".meetingNameTitle").css({ "width": "45rem" });
                    that.state.imgVideoObj.informationDataLength++
                }

                if (item.type == 2) {
                    isRemoveImgDom = false;
                }

                if (item.type == 3) {
                    isRemoveVideoDom = false;
                }
            })

            if (isRemoveImgDom) {
                $(that.self).find(".imageContainer").hide();
            }

            if (isRemoveVideoDom) {
                $(that.self).find(".videoContainer").find("video").remove();
                $(that.self).find(".videoContainer").hide();
            }

            dm.getModule("MPSY").then((moduleObj) => {
                if (!moduleObj) return;
                moduleObj.setCopywritingFun(that.state.copywritingData);
            });
        }

        if (that.state.imgVideoObj.mySwiper && that.state.imgVideoObj.mySwiper.destroy) {
            that.state.imgVideoObj.mySwiper.destroy(false);
        }
        if (that.state.imgVideoObj.mySwiperScreen && that.state.imgVideoObj.mySwiperScreen.destroy) {
            that.state.imgVideoObj.mySwiperScreen.destroy(false);
        }
        $(that.self).find(".videoContainer").find("video").remove();
        // 关闭客户端视频
        if(dm.isInClient && _dmTool.equipmentType.sysType == 'az'){
            _dmClient.set.StopPlayVideo() 
        }

        if (that.state.imgVideoObj.imgTime1) {
            clearTimeout(that.state.imgVideoObj.imgTime1);
        }
        if (that.state.imgVideoObj.imgTime2) {
            clearTimeout(that.state.imgVideoObj.imgTime2);
        }


        // 所有数组播放完毕，重新开始循环
        if (that.state.imgVideoObj.currentArrayIndex >= that.state.informationData.length) {
            that.state.imgVideoObj.currentArrayIndex = 0;
            that.state.imgVideoObj.currentIndex = 0;
            that.state.imgVideoObj.playCount = 0;
            if (that.state.imgVideoObj.isNextItem) {
                that.state.imgVideoObj.isNextItem = false;
                that.playNextItem();
            }
            return
        }

        that.state.imgVideoObj.currentArray = that.state.informationData[that.state.imgVideoObj.currentArrayIndex];
        // 播放的视频或者图片列表
        var currentItem = that.state.imgVideoObj.currentArray.datumUrls[that.state.imgVideoObj.currentIndex];
        // 为信息方案则继续循环
        if (that.state.imgVideoObj.currentArray.type == 1) {
            that.state.imgVideoObj.currentArrayIndex++;
            that.state.imgVideoObj.currentIndex = 0;
            that.playNextItem()
            return
        }
        // 没有视频或者图片继续循环
        if (!currentItem) {
            that.state.imgVideoObj.currentArrayIndex++;
            that.state.imgVideoObj.currentIndex = 0;
            that.playNextItem()
            return
        }



        // 图片数组
        if (that.state.imgVideoObj.currentArray.type == 2) {
            $(that.self).find('.imageContainer').html("");
            that.state.imgVideoObj.isNextItem = true;
            that.state.imgVideoObj.activeIndex = 0;
            // 切换图片
            var imgStr = "";
            imgStr += '<div class="swiperBox">'
            imgStr += '<div class="swiper">'
            imgStr += '<div class="swiper-wrapper">'
            that.state.imgVideoObj.currentArray.datumUrls.forEach(function (item) {
                imgStr += '<img class="swiper-slide" src="' + item + '" />'
            })
            imgStr += '</div>'
            // imgStr += '<div class="swiper-pagination"></div>'
            imgStr += '</div>'
            imgStr += '</div>'

            $(that.self).find('.videoContainer,.imageContainer').hide();

            if (!that.state.nowmeeting.id) {
                $(that.self).find('.idleMeeting').find(".imageContainer").show();
                $(that.self).find('.idleMeeting').find(".imageContainer").append(imgStr);

            } else {
                $(that.self).find('.meetingBox').find(".imageContainer").show();
                $(that.self).find('.meetingBox').find(".imageContainer").append(imgStr);
            }
            // 点击图片展示全屏swiper
            $(that.self).find(".imageContainer").unbind().click(function () {
                if (that.state.imgVideoObj.movementTimeout) {
                    clearTimeout(that.state.imgVideoObj.movementTimeout);
                }
                if (that.state.imgVideoObj.imgTime1) {
                    clearTimeout(that.state.imgVideoObj.imgTime1);
                }
                // 切换图片
                var imgStr = "";
                imgStr += '<div class="swiperScreenBox">'
                imgStr += '<div class="swiperExit"></div>'
                imgStr += '<div class="screenSwiper">'
                imgStr += '<div class="swiper-wrapper">'
                that.state.imgVideoObj.currentArray.datumUrls.forEach(function (item) {
                    imgStr += '<img class="swiper-slide" src="' + item + '" />'
                })
                imgStr += '</div>'
                imgStr += '<div class="swiper-pagination"></div>'
                imgStr += '</div>'
                imgStr += '</div>'
                $(that.self).find(".swiperScreen").append(imgStr);

                $(that.self).find(".swiperScreen").css({ "display": "flex" });
                that.state.imgVideoObj.mySwiperScreen = null;
                that.state.imgVideoObj.mySwiperScreen = new Swiper('.screenSwiper', {
                    pagination: ".swiper-pagination",
                    initialSlide: that.state.imgVideoObj.activeIndex,
                    // autoplay: 3000,
                    // autoplayDisableOnInteraction: false,
                });

                // 点击关闭
                $(that.self).find(".swiperExit").unbind().click(function () {
                    if (that.state.mySwiperScreen) {
                        that.state.imgVideoObj.mySwiperScreen.destroy(false);
                        that.state.imgVideoObj.mySwiperScreen = null;
                    }
                    if (that.state.imgVideoObj.mySwiper) {
                        that.state.imgVideoObj.mySwiper.startAutoplay();
                        that.state.imgVideoObj.isstartAutoplay = false;
                    }
                    // 关闭大屏图片时只有一张图片时重新进行循环
                    if (that.state.imgVideoObj.currentArray.datumUrls.length == 1) {
                        that.state.imgVideoObj.imgTime1 = setTimeout(function () {
                            that.state.imgVideoObj.currentArray = that.state.informationData[that.state.imgVideoObj.currentArrayIndex];
                            that.state.imgVideoObj.currentArrayIndex++;
                            that.state.imgVideoObj.currentIndex = 0;
                            that.state.imgVideoObj.playCount = 0; // 重置播放次数
                            if (that.state.imgVideoObj.informationDataLength > 1) {
                                that.playNextItem();
                            }
                        }, 6000)
                    }

                    $(that.self).find(".swiperScreen").hide();
                    $(that.self).find(".swiperScreen").html("");
                })
                // 全屏图片跳转到第几页
                that.state.imgVideoObj.mySwiperScreen.slideTo(that.state.imgVideoObj.activeIndex);
                if (that.state.imgVideoObj.mySwiper) {
                    // 小图swiper停止滚动
                    that.state.imgVideoObj.mySwiper.stopAutoplay();
                }
            })
            // 图片数量为1时不进行轮播展示
            if (that.state.imgVideoObj.currentArray.datumUrls.length == 1) {
                that.state.imgVideoObj.imgTime1 = setTimeout(function () {
                    that.state.imgVideoObj.currentArray = that.state.informationData[that.state.imgVideoObj.currentArrayIndex];
                    that.state.imgVideoObj.currentArrayIndex++;
                    that.state.imgVideoObj.currentIndex = 0;
                    that.state.imgVideoObj.playCount = 0; // 重置播放次数
                    if (that.state.imgVideoObj.informationDataLength > 1) {
                        that.playNextItem();
                    }
                }, 6000)
                return
            }
            that.state.imgVideoObj.mySwiper = null;
            that.state.imgVideoObj.mySwiper = new Swiper('.swiper', {
                // pagination: ".swiper-pagination",
                autoplay: 3000,
                autoplayDisableOnInteraction: false,
                onSlideChangeEnd: function (swiper) {
                    that.state.imgVideoObj.activeIndex = swiper.activeIndex;
                    if (that.state.imgVideoObj.mySwiper && that.state.imgVideoObj.mySwiper.isEnd && !that.state.imgVideoObj.isstartAutoplay) {
                        that.state.imgVideoObj.imgTime2 = setTimeout(function () {
                            that.state.imgVideoObj.playCount++;
                            if (that.state.imgVideoObj.playCount >= that.state.imgVideoObj.maxPlayCount) {
                                // 达到播放次数后，切换到下一数组
                                that.state.imgVideoObj.currentArrayIndex++;
                                that.state.imgVideoObj.currentArray = that.state.informationData[that.state.imgVideoObj.currentArrayIndex];
                                that.state.imgVideoObj.currentIndex = 0;
                                that.state.imgVideoObj.playCount = 0; // 重置播放次数
                                that.playNextItem();
                            }
                        }, 3000)
                    }
                },
                onTouchMove: function (swiper, event) {
                    // 手动切换时重置循环次数
                    that.state.imgVideoObj.playCount = 0;
                    that.state.imgVideoObj.mySwiper.stopAutoplay();
                    that.state.imgVideoObj.isstartAutoplay = true;
                    if (that.state.imgVideoObj.imgTime2) {
                        clearTimeout(that.state.imgVideoObj.imgTime2);
                    }
                    if (that.state.imgVideoObj.movementTimeout) {
                        clearTimeout(that.state.imgVideoObj.movementTimeout);
                    }
                    that.state.imgVideoObj.movementTimeout = setTimeout(function () {
                        // 重新开始循环播放
                        that.state.imgVideoObj.mySwiper.startAutoplay();
                        that.state.imgVideoObj.isstartAutoplay = false;
                    }, that.state.imgVideoObj.movementTime)
                }
            });


        } else if (that.state.imgVideoObj.currentArray.type == 3) {  // 视频数组
            that.state.imgVideoObj.isNextItem = true;
            $(that.self).find('.videoContainer,.imageContainer').hide();
            var videoCalss = "meeting-video";
            if (!that.state.nowmeeting.id) {

                $(that.self).find('.idleMeeting').find(".videoContainer").show();
                if(dm.isInClient || true){

                  


                    var dom=$(that.self).find('.idleMeeting').find(".videoContainer")

                    
                    var name=currentItem.split("/")[currentItem.split("/").length-1]
                    var X=parseInt((dom.offset().left + 10) * window.devicePixelRatio);
                    var Y=parseInt((dom.offset().top + 10 )* window.devicePixelRatio);
                    
                    var W=parseInt((dom.outerWidth() - 20 ) * window.devicePixelRatio);
                    var H=parseInt((dom.outerHeight() - 20 ) * window.devicePixelRatio);

                     _dmClient.set.fileIsDownload(name,function(res){

                        if(res!=1 && (res==0 || res=='0')){  
                            if(that.state.downLoadFileList.indexOf(name)<0){
                                that.state.downLoadFileList.push(name)
                                _dmClient.set.DownLoadFile(currentItem, name) 
                            }
                            
                            that.state.imgVideoObj.playCount==that.state.imgVideoObj.maxPlayCount
                            
                            _dmStore.dataPlay.videoPlayEnd()
                        }else{
                            _dmClient.set.PlayCustomVideo(name,X,Y,W,H,0)
                        }
                    })


                    
                }else{
                    videoCalss = "idle-video"
           
                    $(that.self).find('.idleMeeting').find(".videoContainer").html('<video class="' + videoCalss + '" src="' + currentItem + '"></video>');
                }

                
                

      
            } else {

                $(that.self).find('.meetingBox').find(".videoContainer").show();


                if(dm.isInClient){

                    var dom=$(that.self).find('.meetingBox').find(".videoContainer")
                    var name=currentItem.split("/")[currentItem.split("/").length-1]
                    var X=parseInt((dom.offset().left + 10) * window.devicePixelRatio);
                    var Y=parseInt((dom.offset().top + 10 )* window.devicePixelRatio);
                    
                    var W=parseInt((dom.outerWidth() - 20 ) * window.devicePixelRatio);
                    var H=parseInt((dom.outerHeight() - 20 ) * window.devicePixelRatio);


                     _dmClient.set.fileIsDownload(name,function(res){
                        if(res!=1 && (res==0 || res=='0')){  
                            if(that.state.downLoadFileList.indexOf(name)<0){
                                that.state.downLoadFileList.push(name)
                                _dmClient.set.DownLoadFile(currentItem, name)  
                            }

                            that.state.imgVideoObj.playCount==that.state.imgVideoObj.maxPlayCount
                            _dmStore.dataPlay.videoPlayEnd()
                           
                            // _dmStore.dataPlay.closeAzVideo()
                            // _dmClient.set.PlayLocalVideo(name)
                        }else{
                            _dmClient.set.PlayCustomVideo(name,X,Y,W,H,0)
                        }
                    })


                    
                }else{
                    $(that.self).find('.meetingBox').find(".videoContainer").html('<video class="' + videoCalss + '" src="' + currentItem + '"></video>');
                }
            }
            // 播放视频
            $(that.self).find('video').on('loadedmetadata', function () {
                this.play();
            });
            // 监听视频播放结束事件
            $(that.self).find('video').on('ended', function () {
                that.state.imgVideoObj.playCount++
                // 小于播放次数一直播放
                if (that.state.imgVideoObj.playCount < that.state.imgVideoObj.maxPlayCount) {
                    this.play();
                    return
                }
                // 只有一个视频时则一直播放
                if (that.state.imgVideoObj.informationDataLength <= 1 && that.state.imgVideoObj.currentArray.datumUrls.length == 1) {
                    this.play();
                    return
                }

                that.state.imgVideoObj.currentIndex++;
                if (that.state.imgVideoObj.currentIndex >= that.state.imgVideoObj.currentArray.datumUrls.length) {
                    // 当前数组播放完毕，切换到下一个数组（图片数组）
                    that.state.imgVideoObj.currentArrayIndex++;
                    that.state.imgVideoObj.currentArray = that.state.informationData[that.state.imgVideoObj.currentArrayIndex];
                    that.state.imgVideoObj.currentIndex = 0;
                }
                that.state.imgVideoObj.playCount = 0; // 重置播放次数
                that.playNextItem();
            });

            // 监听视频的点击事件
            $(that.self).find('video').on('click', function () {
                let that = this;

                // 网页使用本地标签 客户端使用客户端方法
                if(!dm.isInClient){
                    // 点击视频时暂停视频
                    if (!this.paused) {
                        this.pause();
                    }

                    // 创建全屏的视频dom
                    $("#appointDoorplateNewBox").find(".fullScreenBox").remove();

                    let fullScreenHtml = "";
                    fullScreenHtml = `
                        <div class="fullScreenBox">
                            <div class="fullScreenClose"></div>
                            <video class="fullScreen" src="` + currentItem + `"></video>
                        </div>
                    `

                    $("#appointDoorplateNewBox").append(fullScreenHtml);

                    // 关闭全屏视频播放原来的视频
                    $(".fullScreenClose").unbind().click(function () {
                        $("#appointDoorplateNewBox").find(".fullScreenBox").remove();
                        that.play();
                    })

                    // 全屏视频自动进行播放
                    $("#appointDoorplateNewBox").find('.fullScreen').on('loadedmetadata', function () {
                        this.play();
                    });

                    // 监听视频播放结束事件
                    $("#appointDoorplateNewBox").find('.fullScreen').on('ended', function () {
                        this.play();
                    })
                }else{
                    var name=currentItem.split("/")[currentItem.split("/").length-1]
                    _dmClient.set.fileIsDownload(name,function(res){
                        if(res!=1 && (res==0 || res=='0')){    
                            // _dmClient.set.PlayLocalVideo(name)
                        }else{
                            _dmClient.set.PlayLocalVideo(name)
                        }
                    })
                    
                }
            });
        }
    },

    /**
     * @desc 根据字数来缩小字体的大小
     * @param {要缩小的元素} dom
     * @param {文字} text
     * @param {几行出现的省略号} row
     * @param {原本字体大小} size
     * @param {字体大小最小值} minSize
     * @param {根据字数长度来减小的px} sizeMinus
     */

    setFontSizeFun: function (dom, text, row, size, minSize, sizeMinus) {
        $(dom).css({
            "font-size": size + "rem",
        })
        var domWidth = $('<span>').text(text);
        domWidth.css({
            "font-size": size + "rem",
            "white-space": "nowrap",
        })
        $('body').append(domWidth);
        var width = domWidth.width();
        domWidth.remove();
        if (width > dom.clientWidth * row) {
            var fontSize = parseFloat($("body").css("font-size"));
            fontSize = fontSize * size;
            var fontSize = fontSize - ($(dom).text().length * sizeMinus);
            if (fontSize < minSize) {
                fontSize = minSize
            }
            $(dom).css('font-size', fontSize + 'px');
        }
    },
    // 设置首页时间轴
    setTimeAxis: function () {
        var that = this;
        // 时间条方法
        var setTimeline = {
            // 当前时间
            nowtime: 0,
            // 时间条分钟数
            timeBarNumLen: 0,

            // 时间刻度条
            timeLine() {
                setTimeline.timeBarNumLen = (that.state.startEndTime.end - that.state.startEndTime.start) * 60;
                var timeTip = ''
                for (var i = that.state.startEndTime.start; i < that.state.startEndTime.end + 1; i++) {
                    timeTip += "<span data-hour='" + (i < 10 ? '0' + i : i) + ":00'></span>"
                }
                $("#timeLine").append("<div class='hourTip'>" + timeTip + "</div>");
            },
            // 会议时间
            meetingTime() {
                // 重组会议时间，换算成分钟排序
                var timeStartArr = []
                var timeEndArr = []
                var meetingCreatorArr = [];
                for (var i = 0; i < view.state.meetingTimeAxis.length; i++) {
                    var meetingDateT = view.state.meetingTimeAxis[i].openTime.split(" ")
                    var meetingTimeT = meetingDateT[1].split(":")
                    if (Number(meetingTimeT[0]) >= that.state.startEndTime.end) {
                        break
                    }
                    var startT = parseInt(meetingTimeT[0]) * 60 + parseInt(meetingTimeT[1]) - that.state.startEndTime.start * 60

                    var meetingDateT2 = view.state.meetingTimeAxis[i].closeTime.split(" ")
                    var meetingTimeT2 = meetingDateT2[1].split(":")
                    if (meetingTimeT2[0] >= that.state.startEndTime.end) {
                        meetingTimeT2[0] = that.state.startEndTime.end;
                        meetingTimeT2[1] = "00";
                    }
                    var endT = parseInt(meetingTimeT2[0]) * 60 + parseInt(meetingTimeT2[1]) - that.state.startEndTime.start * 60

                    timeStartArr.push(startT)
                    timeEndArr.push(endT)
                    meetingCreatorArr.push(view.state.meetingTimeAxis[i].creator);
                }

                // 生成时间区间
                var nowposTime = 0;
                var timeArr = []
                if (setTimeline.nowtime > 0) {
                    timeArr.push({ stime: 0, eTime: setTimeline.nowtime, status: "old" })
                }
                for (var i = 0; i < timeStartArr.length; i++) {
                    // 开始时间已过期
                    if (timeStartArr[i] < setTimeline.nowtime) {
                        // 结束时间已过期
                        if (timeEndArr[i] < setTimeline.nowtime) {
                            nowposTime = timeEndArr[i];
                        }
                        else {
                            nowposTime = timeEndArr[i]
                            timeArr.push({ stime: setTimeline.nowtime, eTime: timeEndArr[i], status: "yes" })
                        }
                    }
                    else {
                        if (timeStartArr[i] == nowposTime) {
                            timeArr.push({ stime: timeStartArr[i], eTime: timeEndArr[i], status: "yes" })
                        }
                        else if (timeStartArr[i] > nowposTime) {
                            // 空闲时间段修正
                            if (nowposTime < setTimeline.nowtime) {
                                nowposTime = setTimeline.nowtime;
                            }
                            timeArr.push({ stime: timeStartArr[i], eTime: timeEndArr[i], status: "yes" })
                            timeArr.push({ stime: nowposTime, eTime: timeStartArr[i], status: "no" })

                        }
                        nowposTime = timeEndArr[i];
                    }
                }
                // 对上一会议已过期，且空闲时间调整为当前时间
                if (nowposTime < setTimeline.nowtime) {
                    nowposTime = setTimeline.nowtime;
                }
                // 补结尾
                if (nowposTime < setTimeline.timeBarNumLen) {
                    timeArr.push({ stime: nowposTime, eTime: setTimeline.timeBarNumLen, status: "no" })
                }

                var colorTip = "";
                var tipStr = "";
                for (var i = 0; i < timeArr.length; i++) {
                    var timel = parseInt(timeArr[i].stime / setTimeline.timeBarNumLen * 1000) / 10;
                    var timew = parseInt(timeArr[i].eTime / setTimeline.timeBarNumLen * 1000) / 10 - timel;

                    tipStr = "";
                    if (timew > 5) {
                        if (timeArr[i].status === 'old') {
                            tipStr = "已过时"
                        }
                        else if (timeArr[i].status === 'no') {
                            tipStr = "空闲中"
                        }
                        else if (timeArr[i].status === 'yes') {
                            tipStr = "已占用"
                        }
                    }
                    if (timew >= 100) {
                        timew = 100;
                    }
                    colorTip += "<span class='" + timeArr[i].status + "' style='left:" + timel + "%;width:" + timew + "%' data-title='" + tipStr + "'></span>"
                }
                if ($(".colorTip").length) {
                    $(".colorTip").html(colorTip);
                }
                else {
                    $("#timeLine").append("<div class='colorTip'>" + colorTip + "</div>");
                }
            },

            // 是否显示快速预约按钮
            setFastReseBtn() {
                // 进行中和需要审核的会议室，不展示快速预约
                if (dm.meetRoomDeploy.canAudit || that.state.nowmeeting.id) {
                    $(that.self).find(".fastReservationBtn").hide();
                    $(that.self).find(".reservationBtn").addClass("maxReservationBtn");
                    return
                }

                $(that.self).find(".fastReservationBtn").css({ "display": "flex" });
                // 快速预订
                that.state.roomMeetings.forEach(function (item) {
                    let newVar = _dmTool.timeStatus.sysTime;
                    // 当前时间和半小时以后有会议占用则隐藏快速预约按钮
                    if ((newVar > item.openTime && newVar < item.closeTime) || (newVar + 1800000 > item.openTime && newVar + 1800000 < item.closeTime)) {
                        $(that.self).find(".fastReservationBtn").hide();
                        $(that.self).find(".reservationBtn").addClass("maxReservationBtn");
                    }
                })
            },

            // 取当前时间
            getTime() {
                /** 获取服务器时间 */
                dm.systemTimeFunCcco(function () {
                    var nowdate = new Date(_dmTool.timeStatus.sysTime);
                    setTimeline.nowtime = nowdate.getHours() * 60 + nowdate.getMinutes() - that.state.startEndTime.start * 60;
                    var timeLeft = parseInt(setTimeline.nowtime / setTimeline.timeBarNumLen * 1000) / 10;
                    if (!$("#nowtime").length) {
                        $("#timeLine").append("<div id='nowtime'></div>");
                    }
                    if (timeLeft > 100) {
                        timeLeft = 100
                    }
                    $("#nowtime").css({ "left": timeLeft + "%" })
                    //更新显示
                    setTimeline.meetingTime()

                    setTimeout(function () {
                        setTimeline.getTime()
                        setTimeline.setFastReseBtn();
                    }, 60000)
                });
            },

        }

        var meetingList = that.state.roomMeetings.sort(function (a, b) {
            return a.openTime - b.openTime;
        });

        // 时间轴中已占用日期
        view.state.meetingTimeAxis = [];
        // 会议时间集合，计算当前时间 半小时内是否有会议
        view.state.meetingTimeData = [];
        meetingList.forEach(function (item) {
            if (item.mStatus != 2) {
                let openTime = _dmTool.timeStatus.formatDate(item.openTime, 2);
                let closeTime = _dmTool.timeStatus.formatDate(item.closeTime, 2);
                let updateTime = _dmTool.timeStatus.formatDate(item.updateTime, 2);

                view.state.meetingTimeAxis.push({ openTime: openTime, closeTime: closeTime, creator: updateTime });

                view.state.meetingTimeData.push({ "openTime": openTime, "closeTime": closeTime, "meetingName": item.meetingName, "mStatus": item.status });
            }
        })
        $("#timelineBox").html("");
        // 时间条
        $("#timelineBox").append("<div id='timeLine'></div>");
        setTimeline.timeLine();
        setTimeline.getTime();
        setTimeline.setFastReseBtn();
    },


    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    // 关闭客户端视频
                    if(dm.isInClient && _dmTool.equipmentType.sysType == 'az'){
                        _dmClient.set.StopPlayVideo() 
                    }
                    callback(this, index);
                }))
            })
        }
        // 点击预约
        clickFun(".meetingBtn>div", function (_this) {
            var type = $(_this).attr("data-type");
            if (!that.state.refreshThrottle) {
                that.state.refreshThrottle = new _dmTool.Throttle(5000);
            }
            // 调用多次时延迟执行
            that.state.refreshThrottle.run(() => {
                that.trigger("changeReservation", { type: type })
            })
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

        logic.getProgressMeetings(_dmTool.timeStatus.sysTime, function () {
            view.dataFun({
                nowmeeting: _dmStore.meeting.nowmeeting,
                roomMeetings: _dmApi.meetings,
            })
        })



        dm.getModule("MPSY").then((moduleObj) => {
            if (!moduleObj) return;
            moduleObj.setLeftTopText(dm.meetRoomDeploy.name, true);
        });

        // 点击预约会议
        view.on("changeReservation", function (args) {
            if (!_dmApi.user.id) {
                dm.showModule("RYDL");
                return
            }
            switch (args.type) {
                // 预约
                case "reservation":
                    dm.showModule("HYYY");
                    break;
                // 快速预约
                case "fastReservation":
                    let params = {
                        "meetingName": "席媒智能会议 " + _dmTool.timeStatus.formatDate(_dmTool.timeStatus.sysTime, 2),
                        "startDate": _dmTool.timeStatus.formatDate(_dmTool.timeStatus.sysTime, 13),
                        "endData": _dmTool.timeStatus.formatDate((_dmTool.timeStatus.sysTime + (30 * 60 * 1000)), 13),
                    }

                    logic.saveMeeting(params, true)
                    break;
            }
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        // 关闭客户端视频
        if(dm.isInClient && _dmTool.equipmentType.sysType == 'az'){
            _dmClient.set.StopPlayVideo() 
        }
        view.hideFun(_destroy);
    },

    // 请求信息发布数据
    getInformation(callBack) {
        _dmApi.node.getInformation().then((res) => {
            // 通知客户端下载视频
            res.data.map(item=>{
                if(item.type==3){
                    item.datumUrls.map(items=>{
                        var name=items.split("/")[items.split("/").length-1]    


                        if(view.state.downLoadFileList.indexOf(name)>=0){
                            return
                        }else{
                            view.state.downLoadFileList.push(name)
                        }

                        _dmClient.set.fileIsDownload(name,function(res){
                            if(res!=1 && (res==0 || res=='0')){                        
                                _dmClient.set.DownLoadFile(items, name)
                            }else{
                            
                            }
                        })
                    })
                }
            })

            if (res.code == 0) {
                // console.log(res,"信息发布数据");
            } else {
                _dmTool.tip.show(res.msg);
            }

            if (callBack) {
                callBack(res);
            }
        });
    },

    // 获取今日的会议室下所有会议
    getProgressMeetings(sysTime, callBack) {
        var meetingStatus = dm.sysEnum.meetingStatus;
        var params = {
            openDate: _dmTool.timeStatus.formatDate(sysTime, 7),
            closeDate: _dmTool.timeStatus.formatDate(sysTime, 7),
            meetingStatuses: [
                meetingStatus.notStarted,
                meetingStatus.prepare,
                meetingStatus.progress,
                meetingStatus.SHZ,
            ]
        }
        _dmApi.node.getProgressMeetings(params).then((res) => {
            if (callBack) {
                callBack()
            }

            logic.getNextMeeting();
        });
    },
    // 获取下个预约会议
    getNextMeeting(){
        var meetingStatus = dm.sysEnum.meetingStatus;
        var params = {
            openDate: _dmTool.timeStatus.formatDate(_dmTool.timeStatus.sysTime, 7),
            closeDate: _dmTool.timeStatus.formatDate(_dmTool.timeStatus.sysTime, 7),
            meetingStatuses: [
                meetingStatus.notStarted,
                meetingStatus.prepare,
            ]
        }
        _dmApi.node.getProgressMeetings(params, null, true).then((_res) => {
            view.setNextMeetingName(_res);
        });
    },
    // 关闭客户端的视频
    closeAzVideo(time){
        var currentItem = view.state.imgVideoObj.currentArray.datumUrls[view.state.imgVideoObj.currentIndex];

        if (!view.state.nowmeeting.id) {
            var dom=$(view.self).find('.idleMeeting').find(".videoContainer")
        }else{
            var dom=$(view.self).find('.meetingBox').find(".videoContainer")
        }
       
        var name=currentItem.split("/")[currentItem.split("/").length-1]
        var X=parseInt((dom.offset().left + 10) * window.devicePixelRatio);
        var Y=parseInt((dom.offset().top + 10 )* window.devicePixelRatio);
        
        var W=parseInt((dom.outerWidth() - 20 ) * window.devicePixelRatio);
        var H=parseInt((dom.outerHeight() - 20 ) * window.devicePixelRatio);
        _dmClient.set.PlayCustomVideo(name,X,Y,W,H,time)

    },
    // 大视频重新开始播放
    videoPlayStart(){
        var currentItem = view.state.imgVideoObj.currentArray.datumUrls[view.state.imgVideoObj.currentIndex];
        var name=currentItem.split("/")[currentItem.split("/").length-1]
        _dmClient.set.PlayLocalVideo(name)
    },
    // 视频播放完成
    videoPlayEnd(){
        view.state.imgVideoObj.playCount++
        
        // 播放的视频或者图片列表
        var currentItem = view.state.imgVideoObj.currentArray.datumUrls[view.state.imgVideoObj.currentIndex];
        if (!view.state.nowmeeting.id) {
            var dom=$(view.self).find('.idleMeeting').find(".videoContainer")
        }else{
            var dom=$(view.self).find('.meetingBox').find(".videoContainer")
        }
        
        var name=currentItem.split("/")[currentItem.split("/").length-1]
        var X=parseInt((dom.offset().left + 10) * window.devicePixelRatio);
        var Y=parseInt((dom.offset().top + 10 )* window.devicePixelRatio);
        
        var W=parseInt((dom.outerWidth() - 20 ) * window.devicePixelRatio);
        var H=parseInt((dom.outerHeight() - 20 ) * window.devicePixelRatio);


        if (view.state.imgVideoObj.playCount < view.state.imgVideoObj.maxPlayCount) {
            // _dmClient.set.PlayCustomVideo(name,X,Y,W,H,0)
            // this.play();
            return
        }

        // 只有一个视频时则一直播放
        if (view.state.imgVideoObj.informationDataLength <= 1 && view.state.imgVideoObj.currentArray.datumUrls.length == 1) {
            // _dmClient.set.PlayCustomVideo(name,X,Y,W,H,0)
            // this.play();
            return
        }

        view.state.imgVideoObj.currentIndex++;

         if (view.state.imgVideoObj.currentIndex >= view.state.imgVideoObj.currentArray.datumUrls.length) {
            // 当前数组播放完毕，切换到下一个数组（图片数组）
            view.state.imgVideoObj.currentArrayIndex++;
            view.state.imgVideoObj.currentArray = view.state.informationData[view.state.imgVideoObj.currentArrayIndex];
            view.state.imgVideoObj.currentIndex = 0;
        }
        view.state.imgVideoObj.playCount = 0; // 重置播放次数

        view.playNextItem();

    },
    // 预约会议
    saveMeeting(params, isAssign) {

        _dmApi.node.saveMeeting(params, isAssign).then((res) => {
            if (res.code == 0) {
                _dmApi.meetings.map((item) => {
                    if (item.id == res.data.id) {
                        item.getDetail().then((res) => {
                            _dmStore.meeting.nowmeeting = item;

                            logic.setMeetingStatus(_dmStore.meeting.nowmeeting.id);
                        });
                    }
                })


            } else {
                _dmTool.tip.show(res.msg);
            }
        });
    },
    // 快速预约时把创建的会议状态改为进行中
    setMeetingStatus(meetingId) {
        _dmStore.meeting.nowmeeting.setMeetingStatus(meetingId).then((res) => {
            if (res.code == 0) {
                // dm.showModule("MPSY");

                let data = {
                    meetingId: meetingId,
                    rooms: dm.meetRoomDeploy.roomNo,
                }

                socket.send.sendMeetingStartFun(data,dm.meetRoomDeploy.roomNo);

            } else {
                _dmStore.meeting.nowmeeting = "";
                _dmTool.tip.show(res.msg);
            }
            dm.showModule("MPSY");
        })
    }
};

/** 模块通信 */
const socket = {
    listen: function () {
        /* 信息发布 */
        _dmWebsocket.on("informationReload", function (_wsData) {
            logic.getInformation((res) => {
                view.playNextItem(res);
            })
        });

        /* 时间轴会议状态变化 */
        _dmWebsocket.on("changeMeetingInfo", function (_wsData) {
            logic.getProgressMeetings(_dmTool.timeStatus.sysTime, function () {
                view.state.roomMeetings = _dmApi.meetings;
                view.setTimeAxis()
                logic.getNextMeeting();
            })
        });

    },
    send: {
        /** 发送开始会议的websocket */
        sendMeetingStartFun: function (data, rooms ) {
            _dmWebsocket._commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
                "meetingStart", 
                data,
                [
                    {
                        rooms: [rooms],
                        meetings: null,
                        nodes: null,
                        users: null,
                        clients: null,
                        type: "Allow"
                    },
                ],
            );
        },
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmClient = objectArg.dmClient;
        _dmWebsocket = objectArg.dmWebsocket;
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