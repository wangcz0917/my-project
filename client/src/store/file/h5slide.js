

/** H5演示文稿 */
let _dmStore, _dmTool, _dmClient, _dmWebsocket, _dmApi;

/** 存储数据 */
const state = {
    // 协同枚举
    STEnum: {
        NULL: 0,
        /**开始分享 */
        OpenShare: 1,
        /**关闭分享 */
        CloseShare: 2,
        /**开启批注 */
        OpenComment: 3,
        /**关闭批注 */
        CloseComment: 4,
        /**批注 */
        CommentData: 6,
        /*切换页码步骤*/
        ChangePageStep: 7,
        // 清除批注
        ClearComment: 12,
    },
    // 当前查看的对象
    h5DemoObj: null,
    // 外部容器
    pSelf: null,
}

const logic = {
    // 打开
    open: function (args, callback) {
        // 如果存在未关闭的H5,优先关闭,再打开另一个
        if (state.h5DemoObj) {
            logic.close();
        }
        // 生成新的H5演示文稿对象
        state.h5DemoObj = new _dmTool.H5Demo({
            // 父级容器
            pSelf: $(state.pSelf),
            // 文件id
            id: args.id || '',
            // 文件id_用户id
            fuid: args.fuid || '',
            // 文件标题
            title: args.title || '',
            // h5路径
            url: args.url || '',
            // 协同枚举
            STEnum: state.STEnum,
            // 加载完成后
            loadAfter: function () {
                if (callback) {
                    callback();
                }
            },
            // 关闭文件
            close: function (callback) {
                // 主动关闭
                _dmStore.share.syn.hintQuitSynergy(function () {
                    if (callback) {
                        callback();
                    }
                    if (state.h5DemoObj) {
                        state.h5DemoObj = null;
                    }
                    if (_dmStore.share.get.syn.status && _dmStore.share.get.syn.fType == _dmStore.file.FileEnum.H5 && _dmStore.share.get.syn.fuid == args.fuid) {
                        _dmStore.share.get.syn.isSingle = true;
                        _dmStore.share.shareTipUi();
                    }
                })
            }
        })
    },
    // 被动关闭
    close: function () {
        if (state.h5DemoObj) {
            state.h5DemoObj.destory();
        }
    },

    // 接收协同数据 
    getShareFun(_data, userIdFrom) {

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
                    if ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) || _data.type == state.STEnum.OpenShare || _data.type == state.STEnum.CloseShare) {
                        return true;
                    }
                    else {
                        return false;
                    }
                }
            }
            if (checkFun()) {
                switch (_data.type) {
                    // 开启协同
                    case state.STEnum.OpenShare: {
                        _dmStore.share.syn.play({
                            userId: userIdFrom,
                            fuid: _data.view.id + "_" + userIdFrom,
                            synControl: _data.model,
                            fType: _dmStore.file.FileEnum.H5
                        })

                        var shareUserName = _dmStore.user.getUserInfo(userIdFrom).nickname;
                        _dmTool.tip.show(shareUserName + i18next.t("开始主持会议"));

                        // 搜索文件
                        _dmStore.file.searchFile(_data.view.id, function (_item) {
                            // 判断是否可以打开文件
                            _dmStore.file.getFileIsOpen(_item,function(){
                                if (_item.supportMode.h5 && _item.supportMode.play) {
    
                                    // 如果当前是大屏，结束播放信号
                                    _dmStore.share.sameBigScreen.stop();
    
                                    // 打开文件
                                    _dmStore.h5.open({
                                        id: _data.view.id,
                                        fuid: _data.view.id + "_" + userIdFrom,
                                        // url: "/static/temp/file/e036db9fa4e945a7b6195ed3a7ca870f_html/e036db9fa4e945a7b6195ed3a7ca870f.html"
                                        // url: "/static/temp/file/ff241414b13442339d51814eb6ca6418_html/ff241414b13442339d51814eb6ca6418.html"
                                        // url: "/static/temp/file/b44576bb4b9a4672931ed66721859508_html/b44576bb4b9a4672931ed66721859508.html"
                                        url: _item.url.htmlPath
                                    }, function () {
    
                                        state.h5DemoObj.beShareStatus(_data);
                                        _dmStore.h5.h5DemoObj.gotoPage(_data.view.page, _data.view.step);
                                    });
                                }
                                else {
                                    _dmTool.tip.show("文件类型不支持！");
                                }
    
                            })
                        })
                    } break;

                    // 关闭协同
                    case state.STEnum.CloseShare: {

                        // 如果当前是大屏，开始播放信号
                        _dmStore.share.sameBigScreen.play();

                        _dmStore.share.syn.stop()
                        _dmStore.h5.close();
                        _dmTool.tip.show("发起人取消了协同");
                    } break;

                    /**开始批注 */
                    case state.STEnum.OpenComment: {
                        if (state.h5DemoObj) {
                            state.h5DemoObj.beShareStatus(_data);
                        }
                    } break;

                    /**关闭批注 */
                    case state.STEnum.CloseComment: {
                        if (state.h5DemoObj) {
                            state.h5DemoObj.beShareStatus(_data);
                        }
                    } break;

                    /**接收批注 */
                    case state.STEnum.CommentData: {
                        if (state.h5DemoObj && state.h5DemoObj.penCanvasObj) {
                            var _scale = state.h5DemoObj.scale / _data.comment.scale
                            state.h5DemoObj.penCanvasObj.storeFilteredData(_data.comment.data, _scale);
                        }
                    } break;

                    /**清除批注 */
                    case state.STEnum.ClearComment: {
                        if (state.h5DemoObj && state.h5DemoObj.penCanvasObj) {
                            state.h5DemoObj.penCanvasObj.clearsCanvasid();
                        }
                    } break;

                    /**切换页码步骤*/
                    case state.STEnum.ChangePageStep: {
                        if (state.h5DemoObj) {
                            state.h5DemoObj.gotoPage(_data.view.page, _data.view.step);
                        }
                    }
                        break;

                    default: {
                        console.log("---接收到无效命令---");
                    } break;
                }
            }
        }
        else if (_dmStore.share.set.syn.status) {
            // 收到有人询问
            logic.setShareFun(state.STEnum.OpenShare, { userId: userIdFrom });
        }
    },

    /**
     * 发送协同数据
     * @param {*} _type 枚举类型
     * @param {*} limit 指定用户或终端
     * @param {*} _data 参数，如批注数据
     * @returns 
     */
    setShareFun(_type, limit, _data) {

        if (!state.h5DemoObj) return;

        // 发送的格式 
        var shareData = {
            // 类型
            type: _type || state.STEnum.NULL,
            // 文件属性
            view: {
                // 文件id
                id: state.h5DemoObj.id || "",
                // 当前页
                page: state.h5DemoObj.page.nowPage || 0,
                // 当前步骤
                step: state.h5DemoObj.page.nowStep || -1,
            },
            // 批注开关、笔迹
            comment: {
                // 是否开启
                status: state.h5DemoObj.penCanvasObj ? true : false,
                // 笔迹
                data: {},
                // 文件缩放比
                scale: state.h5DemoObj.scale
            },
            // 主持协同
            model: true
        }

        // 协同发起了H5或开启协同
        if (_dmStore.share.set.syn.status && _dmStore.share.set.syn.fType == _dmStore.file.FileEnum.H5 || _type == state.STEnum.OpenShare) {

            switch (_type) {
                // 打开
                case state.STEnum.OpenShare: {
                    // 单独发送无需记录
                    if (!(limit && (limit.userId || limit.nodeId))) {
                        _dmStore.share.syn.start({
                            fuid: state.h5DemoObj.id + "_" + _dmApi.user.id,
                            fType: _dmStore.file.FileEnum.H5
                        })
                    }
                } break;
                // 关闭
                case state.STEnum.CloseShare: {
                    _dmStore.share.syn.end();
                    _dmTool.tip.show("您取消了协同");
                } break;
                /**开始批注 */
                case state.STEnum.OpenComment:
                    shareData.comment.status = true;
                    break;
                /**关闭批注 */
                case state.STEnum.CloseComment:
                    shareData.comment.status = false;
                    break;
                /**发送批注 */
                case state.STEnum.CommentData:
                    shareData.comment.data = _data;
                    break;
                /**清除批注 */
                case state.STEnum.ClearComment: { }
                    break;
                /**切换页码步骤*/
                case state.STEnum.ChangePageStep:
                    break;
                default: console.log("---发送无效命令---");
                    break;
            }

            shareData.type = _type;
            socket.send.shareData(shareData, limit);
        }
    }
}

/** 模块通信 */
const socket = {
    listen: function () {

        /** H5协同 */
        _dmWebsocket.on("shareH5", function (_wsData) {
            /** 判断不是自己 */
            if (_wsData.userIdFrom != _dmApi.user.id) {
                /** 判断当前文件是否打开*/
                logic.getShareFun(_wsData.data, _wsData.userIdFrom);
            }
        });
    },
    send: {
        // 发送协同数据
        shareData: function (_data, limit) {
            var userId = limit ? limit.userId : null;
            var nodeId = limit ? limit.nodeId : null;
            if (userId) {
                // 向指定用户发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareH5", _data, null, _dmStore.meeting.nowmeeting.id, null, [userId], [2, 3, 4], "Allow");
            }
            else if (nodeId) {
                // 向指定终端发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareH5", _data, null, _dmStore.meeting.nowmeeting.id, [nodeId], null, [2, 3, 4], "Allow");
            }
            else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareH5", _data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
            }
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

        state.pSelf = objectArg.dom;

        socket.listen();
    });
});

export default Object.assign(state, logic, socket);