// mupdf版本
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {
    // 协同的文件对象
    synFile: null,
    // 外部容器
    pSelf: null,
}

/** 业务 接口调用、方法等 */
const logic = {
    // 打开文件
    open: async function (item) {

        console.log("openMuPdf:", item.url.pdfPath);

        // 取临时存储的批注数据，并合并数据，避免重复，以临时存储的优先级高
        let offlineData = null;
        if (dm.isInClient) {
            try {
                offlineData = await _dmStore.tempStorage.getOfflineFileCommentData(item.id);
            } catch (error) {
                
            }
        }
        if (offlineData && offlineData.length) {
            for (let i = 0; i < offlineData.length; i++) {
                let pageNum = offlineData[i].pageNum - 1;
                // 标识修改为新数据，关闭时，做提示
                if (offlineData[i].drawData && offlineData[i].drawData.objects) {
                    for (let j = 0; j < offlineData[i].drawData.objects.length; j++) {
                        offlineData[i].drawData.objects[j].isNew = true;
                    }
                }
                if (!item.pages[pageNum]) {
                    item.pages.push({
                        drawData: offlineData[i].drawData,
                        rotate:  offlineData[i].rotate,
                    })
                } else{
                    // 合并页数据
                    item.pages[pageNum].drawData = offlineData[i].drawData;
                    item.pages[pageNum].rotate = offlineData[i].rotate;
                }
            }
        }

        // 验证解密及等待解密
        await _dmStore.decrypt.checkDecryptFile(item);

        dm.getModule("WJCK").then((moudleObj) => {
            var fileObj = moudleObj.open(item, {
                // 文件dom容器
                fileContainer: state.pSelf
            }, {
                // 发送协同命令
                shareSendData: function (_shareData, _limit, _ask) {

                    // 协同模式变更
                    var shareControlModel = function (e) {
                        if (_dmStore.share.set.syn.status) {
                            _dmStore.share.syn.synModel(e);

                            // 主持
                            if (e) {
                                _dmTool.tip.show("您正在主持中");
                            }
                            // 讨论
                            else {
                                _dmTool.tip.show("您发起了讨论");
                            }

                            _dmApi.user.setUploadLog({
                                "logEvent": _dmApi.config.enums.logEventType?.file,
                                "logLevel": _dmApi.config.enums.logLevelType?.info,
                                "logTitle": "协同文件",
                                "logMemo": _dmApi.user.nickname + "以" + (e ? '主持模式' : '讨论模式') + "协同" + item.title + "文件",
                                "sourceModule": "MENU-FOLD",
                            })
                        }
                        if (_dmStore.share.get.syn.status) {
                            _dmStore.share.syn.beSynModel(e);

                            var shareUserName = _dmStore.user.getUserInfo(_dmStore.share.get.syn.userId).nickname;
                            // 主持
                            if (_dmStore.share.get.syn.synControl) {
                                _dmTool.tip.show(shareUserName + i18next.t("正在主持"));
                            }
                            // 讨论
                            else {
                                _dmTool.tip.show(shareUserName + i18next.t("发起了讨论"));
                            }

                            _dmApi.user.setUploadLog({
                                "logEvent": _dmApi.config.enums.logEventType?.file,
                                "logLevel": _dmApi.config.enums.logLevelType?.info,
                                "logTitle": "协同文件",
                                "logMemo": _dmApi.user.nickname + "接收了" + shareUserName + "发起的" + (_dmStore.share.get.syn.synControl ? '主持模式' : '讨论模式') + "协同" + item.title + "文件",
                                "sourceModule": "MENU-FOLD",
                            })
                        }
                    }

                    switch (_shareData.data.type) {
                        // 开启协同
                        case STEnum.OpenShare: {
                            if (!_limit) {
                                if (!_dmStore.share.set.syn.status) {

                                    state.synFile = fileObj;
                                    // 修改协同状态
                                    _dmStore.share.syn.start({
                                        fuid: item.fuid,
                                        fType: _dmStore.file.FileEnum.MuPdf
                                    }, function () {
                                        shareControlModel(_shareData.data.command.synType)
                                    })
                                }
                                else {
                                    _shareData.data.type = STEnum.control_MODEL;
                                    shareControlModel(_shareData.data.command.synType)
                                }

                                _dmStore.share.shareTipUi();
                            }
                        }
                            break;
                        // 关闭协同
                        case STEnum.CloseShare: {
                            state.synFile = null;
                            _dmStore.share.syn.end();
                            _dmTool.tip.show("您取消了协同");

                            _dmStore.share.shareTipUi();

                            _dmApi.user.setUploadLog({
                                "logEvent": _dmApi.config.enums.logEventType?.file,
                                "logLevel": _dmApi.config.enums.logLevelType?.info,
                                "logTitle": "协同文件",
                                "logMemo": _dmApi.user.nickname + "关闭" + item.title + "文件",
                                "sourceModule": "MENU-FOLD",
                            })

                        }
                            break;
                    }
                    _shareData.data.ask = _ask || false;
                    socket.send.sendSyn(_shareData, _limit);
                }
            });

            // 被协同时，打开的文件，记录对象
            if (item.beShareData) {
                state.synFile = fileObj;
            }
        })

    },
    /** 电磁笔状态变更 */
    changeHasPen: function (_has) {
        // 只在断开时触发，检测笔通过笔的批注进行触发
        if (!_has) {
            // 清除文件存储对象
            dm.getModule("WJCK").then((moudleObj) => {
                if (!moudleObj) return;
                // 销毁文件对象 
                for (let [key, value] of moudleObj.pdfFolder) {
                    value.mupdfObj?.changeHasPen(_has);
                }
            })
        }
    },
    // 关闭文件时取消协同
    closeShareFile(fuid) {
        if (_dmStore.share.set.syn.status && _dmStore.share.set.syn.fuid == fuid) {
            state.synFile = null;
            _dmStore.share.syn.end();
            _dmTool.tip.show("您取消了协同");
            let _shareData = {
                data: {
                    type: STEnum.CloseShare,
                },
                page: {
                    fuid: fuid,
                }
            }
            socket.send.sendSyn(_shareData);
        }
    }
}

/** 通信 websocket */
const socket = {
    listen: function () { },
    send: {
        /** 文件协同批注信息 */
        sendSyn: function (data, limit) {
            var userId = limit ? limit.userId : null;
            var nodeId = limit ? limit.nodeId : null;
            if (userId) {
                // 向指定用户发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareComment", JSON.stringify(data), null, _dmStore.meeting.nowmeeting.id, null, [userId], [2, 3, 4], "Allow");
            }
            else if (nodeId) {
                // 向指定终端发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareComment", JSON.stringify(data), null, _dmStore.meeting.nowmeeting.id, [nodeId], null, [2, 3, 4], "Allow");
            }
            else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareComment", JSON.stringify(data), null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
            }
        }
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;

        state.pSelf = objectArg.dom;

        socket.listen();
    });
});

export default Object.assign(state, logic, socket);