// 安卓端门牌客户端方法互调主入口
import equipmentType from "../../../assets/js/dmplug/systype.js"

/**
 * 加载客户端方法-----start-----
 * 安卓|鸿蒙
 */
if (equipmentType.sysType == 'az') {
    require("./az/android_index.js");
}
/** window */
else if (equipmentType.sysType == 'win') { }
/** ios */
else if (equipmentType.sysType == 'ios') { }
/** 国产化 */
else if (equipmentType.sysType == 'gc') { }
/** 加载客户端方法-----end----- */

let _dmApi, _dmTool, _dmStore;

/** 客户端相关 */
const dmClient = {
    /** 来自客户端的调用 */
    get: {
        // 初始化页面后，加载页面
        initWeb(host) {
            console.log(host,"初始化加载")
            if (host) {
                dmRootPath.rootPath = host;
            }
            /** 请求后台进行数据的授权 */
            dm.getDataConnect();
        },
         // 回调JS下载进度
        onDownloadFileProgress(name,num) {
            console.log("文件："+name+"，当前下载进度："+num)
        },
        // 小窗口视频结束
        onCustomVideoPlayerEnd() {
            console.log(_dmStore.dataPlay)
            console.log("小窗口视频结束1")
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
            console.log("关闭客户端视频结束1")
        },
        // 人脸识别成功/失败
        tokenFaceIdentify: function (_obj) {
            let result = "";
            try {
                result = JSON.parse(_obj);
                console.log(result, result.msg, "人脸识别成功/失败信息");
            } catch (e) {
                console.log("人脸识别回调：JSON转换失败，客户端返回=", _obj);
            }

            dm.getModule("RYDL").then((moduleObj) => {
                if (!moduleObj) return;
                if (moduleObj) {
                    moduleObj.tokenFaceIdentify(result);
                }
            })
        },
        // 刷卡卡号
        flushCard: function (str) {
            if (!str) {
                return
            }
            dm.getModule("RYDL").then((moduleObj) => {
                if (!moduleObj) return;
                if (moduleObj) {
                    moduleObj.flushCard(str);
                }
            })
        },

        // 人脸识别返回图片
        faceImgCallback: function (_data) {
            if (!_data) {
                return
            }
            dm.getModule("RYDL").then((moduleObj) => {
                if (!moduleObj) return;
                if (moduleObj) {
                    moduleObj.faceImgCallback(_data);
                }
            })
        },
        // 网络状态变化
        onlineStatus: function (_isOnline) {
            if (_isOnline.toString().toLowerCase() == "true" || _isOnline.toString().toLowerCase() == "1") {
                dm.lanStatus(true);
            }
            else {
                dm.lanStatus(false);
            }
        }
    },
    /** 网页调用客户端方法 */
    set: {

        /**
         * 保存授权码
         */
        setAuthCode: function (token) {
            try {
                dmAppSet.webAuthorToken(token);
            } catch (e) {
                console.log("webAuthorToken 未定义")
            }
        },

        /**
         * 开启人脸识别
         */
        showFace: function (maxFaceTotal, x, y, width, height, identifyType, nodeId, faceSimilarLevel) {
            try {
                dmAppSet.ShowFace(maxFaceTotal, x, y, width, height, identifyType, nodeId, faceSimilarLevel);
            } catch (e) {
                console.log("ShowFace 未定义")
            }
        },

        /**
         * 关闭人脸识别
         */
        closeFace: function () {
            try {
                dmAppSet.CloseFace();
            } catch (e) {
                console.log("CloseFace 未定义")
            }
        },

        /**
         * 会议中的设备led灯
         */
        meetingLedLight: function () {
            try {
                dmAppSet.DeviceLedLight(1);
            } catch (e) {
                console.log("DeviceLedLight 未定义")
            }
        },
        /**
         * 空闲中的设备led灯
         */
        idleLedLight: function () {
            try {
                dmAppSet.DeviceLedLight(2);
            } catch (e) {
                console.log("DeviceLedLight 未定义")
            }
        },

        /**
         * 是否有摄像头
         */
        hasCamera: function (callBack) {
            try {
                dmAppSet.HasCamera(callBack);
            } catch (e) {
                console.log("HasCamera 未定义")
            }
        },
        /** 
         * 是否有刷卡功能
         */
        hasFlashCard: function (callBack) {
            try {
                dmAppSet.HasFlashCard(callBack);
            } catch (e) {
                console.log("HasFlashCard 未定义")
            }
        },

        /**
         * 关闭人脸识别
         */
        // 语音播报
        setTts: function (str) {
            try {
                dmAppSet.TTs(str);
            } catch (e) {
                console.log("TTs 未定义")
            }
        },
        /**
         * 门牌熄屏
         */
        screenManagerClose: function () {
            try {
                dmAppSet.ScreenManagerClose();
            } catch (e) {
                console.log("ScreenManagerClose 未定义")
            }
        },
        /**
         * 门牌唤醒
         */
        screenManagerOpen: function () {
            try {
                dmAppSet.ScreenManagerOpen();
            } catch (e) {
                console.log("ScreenManagerOpen 未定义")
            }
        },

        /** 关闭软键盘 */
        closeOsk: function () {
            try {
                dmAppSet.oskClose();
            } catch (e) {
                console.log("oskClose未定义")
            }
        },
        openOsk: function () {
            
        },
        // 设置时间 时间缀ms
        setTime: function (_time) {
            // if (dmAppSet && dmAppSet.initPage) {
            //     dmAppSet.setTime(_time);
            // }
            // else {
            //     console.log("dmAppSet.initPage is not defined");
            // }
        },
        // 网页加载完成
        sysLoaded: function () {
            // if (dmAppSet && dmAppSet.sysLoaded) {
            //     dmAppSet.sysLoaded();
            // } else {
            //     console.log("dmAppSet.sysLoaded is not defined");
            // }
        },

        // 刷新前屏图片
        refreshFront: function () {
            try {
                if (dmAppSet && dmAppSet.refreshFront) {
                }
            } catch (e) {
                console.log("refreshFront未定义")
            }
        },

         // 删除人脸数据
        deleteImage: function (params) {
            try {
                dmAppSet.deleteImage(params);
            } catch (e) {
                console.log("deleteImage未定义")
            }
        },

        // 重新注册人脸识别
        updateUserFaceData: function (params) {
            try {
                dmAppSet.updateUserFaceData(params);
            } catch (e) {
                console.log("updateUserFaceData未定义")
            }
        },

        // 下载文件
        DownLoadFile: function (url,name) {
            try {
                dmAppSet.DownLoadFile(url,name);
            } catch (e) {
                console.log("DownLoadFile未定义")
            }
        },

        // 播放本地视频
        PlayLocalVideo: function (name) {
            try {
                dmAppSet.PlayLocalVideo(name);
            } catch (e) {
                console.log("PlayLocalVideo未定义")
            }
        },

        // 停止播放本地视频
        StopPlayVideo: function () {
            try {
                dmAppSet.StopPlayVideo();
            } catch (e) {
                console.log("StopPlayVideo未定义")
            }
        },

        // 文件是否已下载
        fileIsDownload: function (name,callBack) {
            try {
                dmAppSet.fileIsDownload(name,callBack);
            } catch (e) {
                console.log("fileIsDownload未定义")
            }
        },

         // 通知客户端播放小视频
        PlayCustomVideo: function (name,divX,divY,divW,divH,time) {
            try {
                dmAppSet.PlayCustomVideo(name,divX,divY,divW,divH,time);
            } catch (e) {
                console.log("PlayCustomVideo未定义")
            }
        },

        // 去除客户端加载图
        setShowMainPage: function () {
            try {
                dmAppSet.showMainPage();
            } catch (e) {
                console.log("showMainPage未定义")
            }
        },
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
    });
})
export default dmClient;