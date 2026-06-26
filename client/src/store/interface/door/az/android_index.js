// 引入安卓方法库
document.write('<script type="text/javascript" src="static/js/cordova/android_cordova.js"></script>');
document.write('<script type="text/javascript" src="static/js/cordova/android_cordova_plugins.js"></script>');

var _dmTool, _dmClient,_dmStore;

// 调用方式，统一化处理
var goClientFun = function (...param) {
    var funObj = param[0];
    var newParam = param.slice(1);

    if (window.DeskmediaDoorPlugin && window.DeskmediaDoorPlugin[funObj]) {
        window.DeskmediaDoorPlugin[funObj](...newParam);
    }
    else {
        console.log(funObj + " 方法未定义！");
    }
}

// 初始化
var appPad = {
    // 初始化
    initialize: function () {
        this.bindEvents();
    },
    // 绑定事件 监听系统应用准备状态
    bindEvents: function () {
        // console.log("检测是否在系统应用中", new Date().getTime());
        document.addEventListener('deviceready', this.onDeviceReady, false);
    },
    // 应用准备完成后
    onDeviceReady: function () {

        console.log("检测到应用系统准备完毕", new Date().getTime());

        // 重置应用所处环境
        dm.isInClient = true;
        
        // 获取服务器访问地址
        dmAppSet.getServerHost(function (host) {
            console.log("获取客户端配置的服务器地址", host);
            // 加载网页
            _dmClient.get.initWeb(host);
        });

    },
    // Update DOM on a Received Event
    receivedEvent: function (id) {
    }
};

var dmDoor = {


    /** 客户端调用 */
    get: {

        /**
         * 人脸识别成功/失败
         * @param {*} _obj 成功/失败信息
         */
        tokenFaceIdentify: function (_obj) {
            _dmClient.get.tokenFaceIdentify(_obj);
        },

        /**
         * 回调JS下载进度
         * @param {*} name 文件名称
         * @param {*} num  下载进度
         */
        onDownloadFileProgress(name,num) {
            console.log("文件名称："+name+"，当前下载进度："+num)
        },

        // 小窗口视频结束
        onCustomVideoPlayerEnd() {
            console.log("小窗口视频结束")
            _dmStore.dataPlay.videoPlayEnd()
       
        },

         // 回调视频开始播放
        onVideoPlayerStart() {
            console.log("回调视频开始播放")
        },
         // 回调视频结束
        onVideoPlayerEnd() {
            // _dmStore.dataPlay.videoPlayStart()
            console.log("回调视频结束")
        },

         // 关闭客户端视频结束
        onVideoPlayerClose(time) {
            _dmStore.dataPlay.closeAzVideo(time)
            console.log("关闭客户端视频结束")
        },

        /**
         * 刷卡登录
         * @param {*} str 卡号
         */
        flushCard: function (str) {
            _dmClient.get.flushCard(str);
        },

        /**
         * 人脸识别返回图片
         * @param {*} data 图片数据
         */
        faceImgCallback: function (data) {
            _dmClient.get.faceImgCallback(data);
        },

        // 网络状态变化
        onlineStatus: function (_isOnline) {
            _dmClient.get.onlineStatus(_isOnline);
        }
    },

    /** 调用客户端 */
    set: {

        // 获取配置的服务host 地址
        getServerHost: function (callback) {
            goClientFun("GetServerHost", callback);
        },

        /**
         * 保存授权码
         */
        webAuthorToken: function (token) {
            goClientFun("webAuthorToken",token);
        },

        /**
         * @param {*} maxFaceTotal      最大识别人数
         * @param {*} x                 x轴位置     
         * @param {*} y                 y轴位置
         * @param {*} width             摄像头宽度
         * @param {*} height            摄像头高度
         * @param {*} identifyType      登录或者签到类型1：登录，2：签到
         * @param {*} nodeId            登录或者签到类型
         * @param {*} faceSimilarLevel  设置人脸识别相似度
         * 开启人脸识别
         */
        ShowFace: function (maxFaceTotal,x,y,width,height,identifyType,nodeId,faceSimilarLevel) {
            // 设置人脸识别相似度
            goClientFun("setFaceSimilarLevel",faceSimilarLevel);

            // 开启摄像头
            goClientFun("ShowFace",maxFaceTotal,x,y,width,height,identifyType,nodeId);
        },

        /**
         * 关闭人脸识别
         */
        CloseFace: function () {
            goClientFun("CloseFace");
        },

        /**
         * @param {*} type              1:会议中的led灯 0：空闲中的led灯
         * 会议中的设备led灯
         */
        DeviceLedLight: function (type) {
            goClientFun("DeviceLedLight",type);
        },

        /**
         * 是否有摄像头
         */
        HasCamera:function(callBack){
            goClientFun("HasCamera",callBack);
        },
        /** 
         * 是否有刷卡功能
         */
        HasFlashCard:function(callBack){
            goClientFun("HasFlashCard",callBack);
        },

        /**
         * 语音播报
         */
        TTs:function(str){
            goClientFun("TTS",str);
        },
        /**
         * 门牌熄屏
         */
        ScreenManagerClose: function () {
            goClientFun("ScreenManagerClose");
        },
        /**
         * 门牌唤醒
         */
        ScreenManagerOpen: function () {
            goClientFun("ScreenManagerOpen");
        },

        /**
         * 关闭软键盘
         */
        oskClose: function () {
            goClientFun('IsHideKeyboard');
        },

        // 删除人脸数据
        deleteImage: function (params) {
            goClientFun('deleteImage',params);
        },

        // 重新注册人脸识别
        updateUserFaceData: function (params) {
            goClientFun('updateUserFaceData',params);
        },
        // 去除客户端加载图
        showMainPage: function () {
            goClientFun('showMainPage');
        },

        // 下载文件
        DownLoadFile: function (url,name) {
            goClientFun('DownLoadFile',url,name);
        },

        // 播放本地视频
        PlayLocalVideo: function (name) {
            goClientFun('PlayLocalVideo',name);
        },

        // 停止播放本地视频
        StopPlayVideo: function () {
            goClientFun('StopPlayVideo');
        },

        // 文件是否已下载
        fileIsDownload: function (name,callBack) {
            goClientFun('fileIsDownload',name,callBack);
        },

        // 通知客户端播放小视频
        PlayCustomVideo: function (name,divX,divY,divW,divH,time) {
            goClientFun('PlayCustomVideo',name,divX,divY,divW,divH,time);
        },
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        // 初始化
        appPad.initialize();
        _dmStore = objectArg.dmStore;
        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
    });
});

window.dmAppGet = dmDoor.get;
window.dmAppSet = dmDoor.set;