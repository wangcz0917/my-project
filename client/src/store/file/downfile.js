// 文件下载离线

let _dmApi, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {

    // 客户端自动进入计时，超过固定时间，不等待
    progressConfig: {
        // 是否等待下载完成，
        isWait: false,
        // 计时器
        setTime: null,
        // 等待时间，时间一到直接进入
        time: 30 * 1000
    },

    // 防止频繁触发
    loadStatusThrottle: null,

    // 要下载的文件Id集合
    downloadFileIds: [],
    // 已下载完成的文件Ids
    downendFileIds: [],

    // 要下载的文件数
    fileSum: 0,
    // 下载失败文件ids
    failIds: [],
    // 下载记录文件集合
    downloadRecord: new Map(),
    // 询问协同延时器
    refreshThrottle:null,
}

/** 业务 接口调用、方法等 */
const logic = {

    /** 通知客户端下载会议文件 */
    clientDownloadFile: function (meetingFileData) {
        var _downIds = meetingFileData.map(obj => obj.fileId);

        // state.downloadFileIds.push(..._downIds);

        // 使用 Set 去重
        var uniqueIds = [...new Set([...state.downloadFileIds, ..._downIds])];
        // 新下载文件时去除之前下载失败的文件id
        state.failIds = state.failIds.filter(item => !uniqueIds.includes(item));

        state.downloadFileIds = uniqueIds;
        // 过滤重复文件下载
        uniqueIds.map((item) => {
            if (!state.downloadRecord.has(item)) {
                state.downloadRecord.set(item, 1);
            } else {
                meetingFileData = meetingFileData.filter(list => list.fileId !== item);
                // alert("重复下载的文件id:"+item);
            }
        })

        console.log("通知客户端下载", state.downloadFileIds.length, meetingFileData)

        if (dm.isInClient) {

            if (state.downloadFileIds.length > 0 && !_dmStore.login.judgeSeat) {
                // 开始下载
                if (!_dmTool.progressBar.status) {
                    _dmTool.progressBar.status = true;
                    _dmTool.progressBar.show(0);
                }
                // 定时，超时自动进入
                if (!state.progressConfig.isWait && !state.progressConfig.setTime) {
                    _dmTool.progressBar.systemPageProgress = false;
                    state.progressConfig.setTime = setTimeout(function () {
                        if (!_dmStore.login.judgeSeat) {
                            _dmTool.progressBar.systemPageProgress = true;
                            _dmTool.progressBar.status = false;
                            _dmTool.progressBar.hide();

                            clearTimeout(state.progressConfig.setTime);
                            state.progressConfig.setTime = null;

                            dm.getModule("JRXT").then((moduleObj) => {
                                if (!moduleObj) return;
                                moduleObj.bindHandFun();
                                _dmTool.progressBar.isHideIntoBar = false;
                            })
                        }
                    }, state.progressConfig.time);
                }
            }
            else {
                dm.getModule("JRXT").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.bindHandFun();
                })
            }
            /** 通知客户端下载文件 */
            _dmClient.set.downOfflineFile(meetingFileData);
        }
        else {
            if (!dm.isWebBrowse) {
                _dmTool.tip.show(i18next.t("不在客户端内，不下载文件！"))
            }
            dm.getModule("JRXT").then((moduleObj) => {
                if (!moduleObj) return;
                moduleObj.bindHandFun();
            })
        }
    },
    // 通知客户端提前下载单个文件
    priorityDownOfflineFile: function (fileId) {
        if (fileId) {
            /** 通知客户端下载文件 */
            _dmClient.set.priorityDownloadOfflineFile(fileId);
        }
    },

    /**
     * 文件下载进度
     * @param {object} _obj 
     * 下载中：1，已完成：2，暂停中：3,下载失败：6
     */
    progress: function (_obj) {
        var _progress = {
            // 文件ID
            id: _obj.id,
            // 单文件进度
            downloaded: parseInt(_obj.downloaded),
            // 单文件状态
            status: parseInt(_obj.status)
        };
        // console.log(_progress.id, _progress.downloaded, _obj.status);
        // 删除文件
        if (_dmStore.file.delIdArray.indexOf(_obj.id) != -1) {
            // 删除某文件后，文件下载完毕则隐藏下载进度条
            if (state.fileSum == state.downendFileIds.length) {
                _dmTool.progressBar.hide();

                if (!_dmStore.login.judgeSeat) {
                    dm.getModule("JRXT").then((moduleObj) => {
                        if (!moduleObj) return;
                        moduleObj.bindHandFun();
                    })
                }
            }
            return
        }

        // 下载失败文件
        if (state.failIds.indexOf(_obj.id) != -1) {
            return
        }

        switch (_progress.status) {
            // 下载中
            case 1: break;
            // 下载完成
            case 2: break;
            // 暂停
            case 3: break;
            // 下载失败
            case 6:
                _progress.downloaded = 100;
                break;
            // 下载异常
            default:
                // _dmTool.tipInfo.show("warning", "下载异常");
                break;
        }
        if (state.downloadFileIds.length > 0) {
            var fileDownLoadProgress = (100 / state.fileSum * _progress.downloaded / 100);
            var _progressBar = (state.downendFileIds.length / state.fileSum * 100 + fileDownLoadProgress);

            _dmTool.progressBar.show(_progressBar.toFixed(2));
        }

        // 是否在初始加载中 未进入系统，并开始了进度条状态
        if (!_dmStore.login.judgeSeat && _dmTool.progressBar.status) {
            if (_progress.downloaded == 0) {
                _dmStore.file.searchFile(_progress.id, function (item) {
                    item.downloadStatus = "loading";
                })
            }
            // 单文件进度 找查对应文件
            if ((_progress.status == 2) && _progress.id) {
                if (state.downendFileIds.indexOf(_progress.id) < 0) {
                    state.downendFileIds.push(_progress.id);
                }
                _dmStore.file.searchFile(_progress.id, function (item) {
                    // 文件下载失败
                    if (_progress.status == 6) {
                        state.failIds.push(_progress.id);
                        item.downloadStatus = "failure";
                        logic.updateFileProgress(item);
                        return
                    }
                    // 下载完成
                    item.downloadStatus = "loadend";
                    // 原文件已下载完成过
                    item.originalFileIsDownload = "originalFileEnd";
                })
            }
        }
        else {
            // 处理议题资料列表显示进度 或 单独下载时的下载文件进度
            // 更新议题资料列表显示进度
            if (!state.loadStatusDebounce) {
                // 下载节流
                state.loadStatusDebounce = new _dmTool.Throttle(200);
            }

            // 找查对应文件
            if (_progress.id) {
                _dmStore.file.searchFile(_progress.id, function (item) {
                    // 文件下载失败
                    if (_progress.status == 6) {
                        state.failIds.push(_progress.id);
                        item.downloadStatus = "failure";
                        logic.updateFileProgress(item);
                        return
                    }
                    if (_progress.status == 1) {
                        item.downloadStatus = "loading";
                        item.progress = _progress.downloaded;
                        if (_progress.downloaded == 0) {
                            logic.updateFileProgress(item);
                        }
                        else {
                            state.loadStatusDebounce.run(() => {
                                logic.updateFileProgress(item);
                            })
                        }
                    }
                    else if (_progress.status == 2) {
                        if (state.downendFileIds.indexOf(_progress.id) < 0) {
                            state.downendFileIds.push(_progress.id);
                        }
                        item.downloadStatus = "loadend";
                        // 原文件已下载完成过
                        item.originalFileIsDownload = "originalFileEnd";
                        item.progress = 100;
                        logic.updateFileProgress(item);

                        // 不是加密文件或者是使用时解密文件    当在协同时，文件下载完毕去询问进入协同,关闭当前下载进度框时需手动返回协同
                        if ((!dm.isEncrypt || !dm.sysEncrypt) && _dmStore.share.get.syn.status && _dmStore.share.get.syn.fuid.split("_")[0] == _progress.id && _dmStore.file.isManualClose) {
                            if (!state.refreshThrottle) {
                                state.refreshThrottle = new _dmTool.Debounce(2000);
                            }
                            // 调用多次时延迟执行
                            state.refreshThrottle.run(() => {
                                _dmStore.share.send.enquireShareStatus(true);
                            })
                        }

                    }
                    else if (_progress.status == 3) {
                        item.downloadStatus = "stop";
                        logic.updateFileProgress(item);
                    }
                })
            }
        }

        // 下载完成与要下载的数量相等时，完成
        if (state.fileSum == 0 || (state.fileSum > 0 && state.downendFileIds.length == state.fileSum)) {
            // state.downendFileIds = [];
            // state.downloadFileIds = [];
            clearTimeout(state.progressConfig.setTime);
            state.progressConfig.setTime = null;
            state.failIds = [];
        }
    },

    // 更新文件进度
    updateFileProgress: function (_fItem) {

        // 在线访问模式下,除部分状态显示,其他不显示
        if (dm.isWebBrowse && ['loading', 'ziping', 'stop', 'failure'].includes(_fItem.downloadStatus)) return;

        var fItemProgressStr = "";
        switch (_fItem.downloadStatus) {
            case "noload":
                if (dm.isWebBrowse) {
                    fItemProgressStr = "<span class='loadend'>" + i18next.t("正常") + "</span>";
                }
                else {
                    fItemProgressStr = "<span class='noload'>" + i18next.t("未下载") + "</span>";
                }
                break;
            case "loading":
                fItemProgressStr = "<span class='loading'><i style='width:" + _fItem.progress + "%'></i></span><label>" + i18next.t("下载中") + "</label>";
                break;
            case "ziping":
                fItemProgressStr = "<span class='ziping'><i style='width:" + _fItem.progress + "%'></i></span><label>" + i18next.t("解压中") + "</label>";
                break;
            case "loadend":
                fItemProgressStr = "<span class='loadend'>" + i18next.t("正常") + "</span>";
                break;
            case "stop":
                fItemProgressStr = "<span class='stop'>" + i18next.t("暂停中") + "</span>";
                break;
            case "croping":
                fItemProgressStr = "<span class='croping'>" + i18next.t("处理中") + "</span>";
                break;
            case "failure":
                fItemProgressStr = "<span class='error'>" + i18next.t("无法下载") + "</span>";
                break;
            default:
                fItemProgressStr = "<span class='error'>" + i18next.t("异常") + "</span>";
                break;
        }
        // 切图中
        // if (_fItem.processStatus == _dmApi.config.enums.cropStatus.croping) {
        //     fItemProgressStr = "<span class='croping'>" + i18next.t("切图中") + "</span>";
        // }

        // 如果解密中或已解密,显示解密状态 0:开始解密 1:解密完成
        if (dm.isEncrypt) {
            if (_fItem.isDecryptStatus == 0) {
                fItemProgressStr = "<span class='croping'>解密中</span>";
            }
            else if (_fItem.isDecryptStatus == 1) {
                fItemProgressStr = "<span class='loadend'>正常</span>";
            }
        }

        $(".fileStatus" + _fItem.id).html(fItemProgressStr);
        if (_fItem.updateSourceId && $(".fileStatus" + _fItem.updateSourceId)) {
            $(".fileStatus" + _fItem.updateSourceId).html(fItemProgressStr);
        }

        // 当在协同时，更新文件下载进度展示
        if (_dmStore.share.get.syn.status && _dmStore.share.get.syn.fuid.split("_")[0] == _fItem.id) {
            $(".progressFileStatus" + _fItem.id).html(_fItem.progress + "%");
            if (_fItem.downloadStatus == "loadend") {
                _dmTool.alertBox.hide({ id: "progressBar" });
            }
        }

    },

    // 停止下载文件
    stopDownloadFile: function () {
        if (_dmTool.progressBar.status) {
            _dmTool.progressBar.hide();
            _dmTool.progressBar.isHideIntoBar = false;
        }

        // 停止下载文件
        _dmClient.set.stopDownloadFile();
        logic.clear();

    },
    // 更新文件总下载数
    updateFileNum: function () {
        // 重新计总数
        state.fileSum = state.downloadFileIds.length;
    },
    // 清除队列
    clear: function () {
        // 要下载的文件Id集合
        state.downloadFileIds = [];
        // 已下载完成的文件Ids
        state.downendFileIds = [];
        // 下载数量
        state.fileSum = 0;

        if (!state.progressConfig.isWait) {
            clearTimeout(state.progressConfig.setTime);
            state.progressConfig.setTime = null;
        }
    }
}

/** 通信 websocket */
const socket = {
    listen: function () { },
    send: {}
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        socket.listen();

        Object.assign(_dmStore.downfile, _dmTool.triggerBind(true));
    });
});

export default Object.assign(state, logic, socket);