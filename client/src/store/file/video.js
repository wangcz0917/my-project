/** 视频播放 */
let _dmStore, _dmTool, _dmClient, _dmWebsocket, _dmApi;

/** 存储数据 */
const state = {
    // 枚举
    STEnum: {
        OpenVideo: 1,
        CloseVideo: 2,
        PlayVideo: 3,
        PauseVideo: 4,
        TimeVideo: 5,
        GetTime: 6
    },
    // 安卓是否使用客户端播放
    useAppPlay: false,
    // 正在播放的视频ID
    seeVideoId: "",
    // 设置自身的视频进度播放延时器
    refreshThrottle:null,
}

const logic = {

    // 接收协同数据 
    getShareFun(_data, userIdFrom) {
        if (_dmStore.login.judgeSeat && _dmStore.share.get.same.status && _dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen || (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen && _dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1)) {
            switch (_data.type) {
                /** 视频开始 */
                case state.STEnum.OpenVideo: {
                    _dmStore.file.searchFile(_data.id, function (_fItem) {
                        _dmStore.share.syn.play({
                            userId: userIdFrom,
                            fuid: _data.id + "_" + userIdFrom,
                            synControl: true,
                            fType: _dmStore.file.FileEnum.Video
                        })
                        if (_data.id) {
                            // // 查看同屏信号
                            // _dmStore.share.sameScreen.play();
                            // // 如果当前是大屏，开始播放信号
                            // _dmStore.share.sameBigScreen.play();
                            // 是否下载完成可以进行播放
                            _dmStore.file.getFileIsOpen(_fItem, async function () {

                                // 验证解密及等待解密
                                await _dmStore.decrypt.checkDecryptFile(_fItem);

                                // 关闭查看同屏信号
                                _dmStore.share.sameScreen.stop();
                                // 如果当前是大屏，结束播放信号
                                _dmStore.share.sameBigScreen.stop();

                                // 同屏时 最大化app，防止最小化后点协同文件未展示
                                if (_dmStore.share.get.same.status) {
                                    _dmClient.set.maxApp();
                                }

                                // 是否使用客户端
                                if (_dmTool.equipmentType.sysType == 'az' && state.useAppPlay) {
                                    _dmClient.set.openVideo(_fItem.url.real, _fItem.title);
                                    _dmClient.set.hideVideoControl(true);
                                }
                                else {
                                    dm.showModule("SPBF", {
                                        id: _fItem.id,
                                        title: _fItem.title,
                                        url: _fItem.url.real,
                                        beShare: true,
                                        item: _fItem
                                    });

                                    _dmStore.share.get.syn.isSingle = false;
                                    _dmStore.share.shareTipUi();
                                }
                            })
                        }

                    });
                }
                    break;
                /** 视频关闭 */
                case state.STEnum.CloseVideo: {

                    _dmTool.alertBox.hide({ id: "progressBar" });

                    _dmStore.share.syn.stop();

                    if (_dmTool.equipmentType.sysType == 'az' && state.useAppPlay) {
                        _dmClient.set.closeVideo();
                    }
                    else {
                        dm.getModule("SPBF").then((moduleObj) => {
                            if (!moduleObj) return;
                            moduleObj.hide();
                        })
                    }

                    _dmStore.share.get.syn.isSingle = true;
                    _dmStore.share.shareTipUi();

                    // 继续查看同屏信号
                    _dmStore.share.sameScreen.play();
                    // 如果当前是大屏，开始播放信号
                    _dmStore.share.sameBigScreen.play();
                }
                    break;

                /** 视频播放 */
                case state.STEnum.PlayVideo: {
                    var startTime = Date.now(); // 记录开始时间
                    // 是否下载完成可以进行播放
                    _dmStore.file.searchFile(_dmStore.share.get.syn.fuid.split("_")[0], function (_fItem) {
                        _dmStore.file.getFileIsOpen(_fItem, function () {
                            if (_dmTool.equipmentType.sysType == 'az' && state.useAppPlay) {
                                _dmClient.set.setVideoTime(_data.time);
                                _dmClient.set.playVideo();
                            }
                            else {
                                dm.getModule("SPBF").then((moduleObj) => {
                                    if (!moduleObj) return;
                                    try {
                                        var searchEndTime = Date.now(); // 记录 searchFile 结束时间
                                        var searchDuration = searchEndTime - startTime;
                                        _data.time += searchDuration / 1000;
                                        moduleObj.setTime(_data.time)
                                        moduleObj.setPlay();
                                    } catch (e) { }
                                })
                            }
                        })
                    })
                }
                    break;
                /** 视频暂停 */
                case state.STEnum.PauseVideo: {
                    if (_dmTool.equipmentType.sysType == 'az' && state.useAppPlay) {
                        _dmClient.set.setVideoTime(_data.time);
                        _dmClient.set.pauseVideo();
                    }
                    else {
                        dm.getModule("SPBF").then((moduleObj) => {
                            if (!moduleObj) return;
                            try {
                                moduleObj.setTime(_data.time)
                                moduleObj.setPause();
                            } catch (e) { }
                        })
                    }
                }
                    break;
            }
        }
        else if (_dmStore.share.set.syn.status) {
            // 收到人有询问当前进度
            if (_data.type == state.STEnum.GetTime) {
                var shareSendFun = function (_time, _boo) {
                    if (_boo) {
                        _dmStore.video.setShareFun().pause(_time, userIdFrom);
                    } else {
                        _dmStore.video.setShareFun().play(_time);
                    }
                }
                if (_dmTool.equipmentType.sysType == 'az' && state.useAppPlay) {
                    // 当前进度
                    _dmClient.set.getVideoTime().then((_time) => {
                        // 当前状态
                        _dmClient.set.getVideoPlayStatus().then((_isPlay) => {
                            if (_isPlay) {
                                shareSendFun(_time, false);
                            }
                            else {
                                shareSendFun(_time, true);
                            }
                        })
                    })
                }
                else {
                    dm.getModule("SPBF").then((moduleObj) => {
                        if (!moduleObj) return;
                        var _time = moduleObj.getTime()
                        if (moduleObj.getPaused()) {
                            shareSendFun(_time, true);
                        } else {
                            shareSendFun(_time, false);
                            if (!state.refreshThrottle) {
                                state.refreshThrottle = new _dmTool.Throttle(1000);
                            }
                            // 调用多次时只执行第一次
                            state.refreshThrottle.run(() => {
                                // 别人询问进度时自身也跳转到当前进度，防止别人跳转进度之后加载，导致进度不一致
                                moduleObj.setTime(_time)
                                moduleObj.setPlay();
                            })
                            
                        }
                    })
                }
            }
        }
    },
    // 发送协同数据
    setShareFun() {
        return {
            // 打开
            open: function (_id, _userId) {
                // 单独发送无需记录
                if (!_userId) {
                    _dmStore.share.syn.start({
                        fuid: _id + "_" + _dmApi.user.id,
                        fType: _dmStore.file.FileEnum.Video
                    })
                }

                var _data = {
                    id: _id,
                    type: state.STEnum.OpenVideo
                }
                socket.send.shareData(_data, _userId);
            },
            // 关闭
            close: function () {
                // 未同屏、未上大屏时，关闭同时关闭协同
                if (!_dmStore.share.set.same.status && !_dmStore.share.set.bigscreen.status) {
                    _dmStore.share.syn.end();
                }

                var _data = {
                    type: state.STEnum.CloseVideo
                }
                socket.send.shareData(_data);
            },
            // 播放
            play: function (_time, _userId) {
                var _data = {
                    time: _time,
                    type: state.STEnum.PlayVideo
                }
                socket.send.shareData(_data, _userId);
            },
            // 暂停
            pause: function (_time, _userId) {
                var _data = {
                    time: _time,
                    type: state.STEnum.PauseVideo
                }
                socket.send.shareData(_data, _userId);
            },
            // 询问发起方的当前时间进度
            getTime: function () {
                var _data = {
                    type: state.STEnum.GetTime
                }
                socket.send.shareData(_data, _dmStore.share.get.syn.userId);
            }
        }
    },

    // 打开视频分屏播放器（自研）
    openMovieFun() {
        // 在会议议题下面找视频文件
        var topicDatumFun = function () {
            return new Promise((res, rej) => {
                var itemF = [];
                if (!_dmStore.meeting.nowmeeting.topics) {
                    res(itemF);
                    return
                }
                _dmStore.meeting.nowmeeting.topics.forEach(function (item, index) {
                    if (item.datums && item.datums.length > 0) {
                        item.datums.forEach(function (_item, index) {
                            // 是视频并且已下载完成
                            if (("mp4").indexOf(_item.ext) >= 0 && _item.downloadStatus == "loadend") {
                                let filePath = "/" + _dmStore.meeting.nowmeeting.id + "/" + item.id + "/" + _item.id + "/";
                                itemF.push(filePath);
                            }
                        })
                    }
                })
                res(itemF);
            })
        }

        topicDatumFun().then((_list) => {
            if (_list.length) {
                // 当前视频路径 "/会议id/议题id/文件id/"
                let _nowPath = _list[0];
                // 视频路径集合 ["/会议id/议题id/文件id/","/会议id/议题id/文件id/"]
                _dmClient.set.openMovie(_nowPath, _list);
            }
            else {
                _dmTool.tip.show("无视频文件");
            }
        })
    },
    // 关闭视频分屏播放器（自研）
    closeMovieFun() {
        _dmClient.set.closeMovie();
    }
}

/** 模块通信 */
const socket = {
    listen: function () {
        /** 文件协同 */
        _dmWebsocket.on("shareVideoData", function (_wsData) {
            if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen || (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen && (_dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1) || _dmStore.share.get.syn.status)) {
                logic.getShareFun(_wsData.data, _wsData.userIdFrom);
            }
        });
    },
    send: {
        // 视频打开
        shareData: function (_data, _userId) {
            var nodeTypeArr = [];
            if (_data.type == state.STEnum.CloseVideo) {
                if (_dmStore.share.set.same.status) {
                    nodeTypeArr.push(2);
                    nodeTypeArr.push(3);
                }
                if (_dmStore.share.set.bigscreen.status) {
                    nodeTypeArr.push(4);
                }
            }
            if (!nodeTypeArr.length) {
                nodeTypeArr = [2, 3, 4];
            }
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareVideoData", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, null, [_userId], nodeTypeArr, "Allow")
        }
    }
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        socket.listen();
    });
});

export default Object.assign(state, logic, socket);