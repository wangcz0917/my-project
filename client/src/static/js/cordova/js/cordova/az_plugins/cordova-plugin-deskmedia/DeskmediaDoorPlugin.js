cordova.define("cordova-plugin-deskmedia.DeskmediaDoorPlugin",
    function (require, exports, module) {
        var exec = require("cordova/exec");
        module.exports = {
            /**
             * 获取服务host 地址
             * @param {服务地址host} successCallback 
             */
            GetServerHost: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "GetServerHost", []);
            },
            
             /**
             * @param {*} token
             * 保存授权码
             */
            webAuthorToken: function (token) {
                exec(null, null, "DeskmediaPlugin", "webAuthorToken", [token]);
            },

            /**
             * @param {*} maxFaceTotal      最大识别人数
             * @param {*} x                 x轴位置     
             * @param {*} y                 y轴位置
             * @param {*} width             摄像头宽度
             * @param {*} height            摄像头高度
             * @param {*} identifyType      登录或者签到类型1：登录，2：签到
             * @param {*} nodeId            登录或者签到类型
             * 开启人脸识别
             */
            ShowFace: function (maxFaceTotal,x,y,width,height,identifyType,nodeId) {
                exec(null, null, "DeskmediaPlugin", "ShowFace", [1,maxFaceTotal,x,y,width,height,identifyType,nodeId]);
            },

            /**
             * 关闭人脸识别
             */
            CloseFace: function () {
                console.log("关闭人脸识别");
                exec(null, null, "DeskmediaPlugin", "ShowFace", [0]);
            },
            // 删除人脸数据
            deleteImage: function (params) {
                console.log(params,"删除人员识别");
                
                exec(null, null, "DeskmediaPlugin", "deleteImage", params);
            },

            // 重新注册人脸识别
            updateUserFaceData:function(data){
                console.log(data,"重新注册人员识别");
                exec(null,null,"DeskmediaPlugin","updateUserFaceData",data);
            },

            // 人脸识别相似度
            setFaceSimilarLevel: function (params) {
                exec(null,null,"DeskmediaPlugin","faceSimilarLevel",[params]);
            },

            /**
             * @param {*} type              1:会议中的led灯 2：空闲中的led灯
             * led灯
             */
            DeviceLedLight: function (type) {
                console.log(type,"led灯 1：会议中，2：空闲");
                exec(null, null, "DeskmediaPlugin", "DeviceLedLight", [type]);
            },

            /**
             * @param {*} callBack              网页执行回调
             * 是否有摄像头
             */
            HasCamera:function(callBack){
                console.log("调用是否有摄像头");
                exec(callBack,null,"DeskmediaPlugin","HasCamera",[]);
            },
            /** 
             * @param {*} callBack              网页执行回调
             * 是否有刷卡功能
             */
            HasFlashCard:function(callBack){
            	exec(callBack,null,"DeskmediaPlugin","HasFlashCard",[]);
            },

            /**
             * @param {*} str                   播报文字
             * 关闭人脸识别
             */
            // 语音播报
            TTS:function(str){
            	exec(null,null,"DeskmediaPlugin","TTS",[str]);
            },
            /**
             * 门牌熄屏
             */
            ScreenManagerClose: function () {
                exec(null, null, "DeskmediaPlugin", "ScreenManagerClose", []);
            },
            /**
             * 门牌唤醒
             */
            ScreenManagerOpen: function () {
                exec(null, null, "DeskmediaPlugin", "ScreenManagerOpen", []);
            },
            /**
             * 关闭原生键盘
             */
            IsHideKeyboard:function(){
            	exec(null,null,"DeskmediaPlugin","IsHideKeyboard",[true]);
            },
            
            // 调用客户端方法去除客户端加载图
            showMainPage: function () {
                exec(null, null, "DeskmediaPlugin", "showMainPage", []);
            },

            /**
             * @param {*} url                   文件路径
             * @param {*} name                  文件名称
             */
            // 下载文件
            DownLoadFile: function (url,name) {
                exec(null, null, "DeskmediaPlugin", "DownLoadFile", [url,name]);
            },

             /**
             * @param {*} name                  文件名称
             */
            // 播放本地视频
            PlayLocalVideo: function (name) {
                exec(null, null, "DeskmediaPlugin", "PlayLocalVideo", [name]);
            },

            // 停止播放本地视频
            StopPlayVideo: function () {
                exec(null, null, "DeskmediaPlugin", "StopPlayVideo", []);
            },

            /**
             * @param {*} name                  文件名称
             */
            // 文件是否已下载
            fileIsDownload: function (name,callBack) {
                exec(callBack, null, "DeskmediaPlugin", "fileIsDownload", [name]);
            },

            /**
             * @param {*} name                  文件名称
             * * @param {*} divX                视频位置X
             * * @param {*} divY                视频位置Y
             * * @param {*} divW                视频宽度
             * * @param {*} divH                视频高度
             */
            // 播放小窗口视频
            PlayCustomVideo: function (name,divX,divY,divW,divH,time) {
                exec(null, null, "DeskmediaPlugin", "PlayCustomVideo", [name,divX,divY,divW,divH,time]);
            },
        }
    });