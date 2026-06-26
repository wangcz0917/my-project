/** 图片打开 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {
    /** 大图的对象 */
    imgViewer: null,
    /** 大图中的画布 */
    penCanvasObj: null,
    /** 图片的位置数据 */
    currentImgOneData: {
        x: 0,
        y: 0,
        s: 0,
        url: "",
        title: "",
        rotate: 0
    },

    /** 小图状态和位置 */
    smallData: {
        x: 0,
        y: 0,
        scale: 1,
        /** 当前是缩放还是拓展 0是拖拽 1是缩放 */
        type: 0,
    },

    // 未验证
    /** 是否协同或被协同 */
    isSharePictures: false,
    /** 协同中人员的批注信息 */
    shareBrushList: [],
    /** 每个人员执行到画笔数据的下标值集合 */
    userMapIndex: new Map(),
    /** 每个人员对应画到的坐标值集合 */
    userMapXy: new Map(),
    /** 状态枚举 */
    ImgEnum: {
        /**打开 */
        Open: 1,
        /**关闭 */
        Close: 2,
        /**切换 */
        Changes: 3,
        /**模式切换 主持||讨论 */
        Model: 4,
    },
    /** 当前执行是否为代码执行 */
    isCodeImg: false,
    // 图片查看模块 缓存 
    imgModule: null,
}

/** 业务 接口调用、方法等 */
const logic = {
    /** 显示当前议题下同类型的图片列表 */
    init: async function (tid, fid) {

        /** 查找当前议题 */
        var fList = [];
        var topicListT = _dmStore.meeting.nowmeeting.topics;
        if (topicListT.length) {
            if (!tid) {
                // 无议题id时，查询资料id来获取数据
                let isExternalBreak = false;
                for (var i = 0; i < topicListT.length && !isExternalBreak; i++) {
                    for (let index = 0; index < topicListT[i].datums.length; index++) {
                        if (topicListT[i].datums[index].id == fid) {
                            fList = topicListT[i].datums;
                            isExternalBreak = true;
                            tid = topicListT[i].id;
                            break
                        }
                    }
                }
            } else{
                for (var i = 0; i < topicListT.length; i++) {
                    if (topicListT[i].id == tid) {
                        fList = topicListT[i].datums;
                    }
                }
            }
        }

        /** 当前图片下标 */
        var nowImgPos = 0;
        /** 图片集合 */
        var imgList = [];
        /** 当前查看图片是否为大图 */
        var isImagesType = false;
        for (var i = 0; i < fList.length; i++) {
            if (_dmStore.file.fileExt.imgExt.indexOf(fList[i].ext.toLowerCase()) >= 0) {
                var fObj = fList[i];
                // 是否为大图
                var fileObjSplit = fObj.realPath.split('.');
                // 判断当前文件的后缀是否是 dwg 或者 普通图片大于20M
                if (fileObjSplit[fileObjSplit.length - 1].toLowerCase() == 'dwg' || (fileObjSplit[fileObjSplit.length - 1].toLowerCase()  != 'dwg' && fObj.size > 20 * 1024 * 1024)) {
                    fObj.isImagesType = true
                    imgList.push(fObj);

                    if (fObj.id == fid) {
                        isImagesType = true
                    }

                } else {
                    fObj.isImagesType = false
                    imgList.push(fObj);

                    if (fObj.id == fid) {
                        isImagesType = false
                    }
                }
            }
        }

        // 只保存与当前打开图片同一类型的图片查看方式，即大图或小图
        var nowImgList = imgList.filter((item) => {
            if (dm.isInClient) {
                if (item.isImagesType == isImagesType && item.downloadStatus == "loadend") {
                    return item;
                }
            } else{
                if (item.isImagesType == isImagesType) {
                    return item;
                }
            }
        })

        
        for (var i = 0; i < nowImgList.length; i++) {
            if (nowImgList[i].id == fid) {
                nowImgPos = i
            }

            await _dmStore.file.searchFile(nowImgList[i].id, function (_imgItem) {
                nowImgList[i] = _imgItem;
            })
        }

        
        // 验证解密及等待解密
        if (dm.isEncrypt && nowImgList[nowImgPos].isDecryptStatus < 1) {
            await _dmStore.decrypt.checkDecryptFile(nowImgList[nowImgPos]);
        }

        const showImageModule = () => {
            dm.showModule("TPCK", {
                topicId: tid,
                nowImgPos: nowImgPos,
                // imgList: JSON.parse(JSON.stringify(nowImgList)),
                imgList: nowImgList,
                isImagesType: isImagesType,
            });
        };
        // 如果是大图加解密文件,并且是gc系统时进行延时，否则渲染会卡顿
        if (dm.isEncrypt && isImagesType && _dmTool.equipmentType.sysType == 'gc') {
            _dmTool.loadTip.show(i18next.t("加载中！"));
            setTimeout(() => {
                _dmTool.loadTip.hide();
                showImageModule();
            }, 1000);
        } else {
            showImageModule();
        }
    },

    /** 小图操作 */
    smallImgEvent: function () {

        /** 判断是否是协同中 */
        var check = function () {
            // 非代码操作 被协同时，未单独查看，或是发起协同者
            if (!state.isCodeImg && ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) || _dmStore.share.set.syn.status)) {
                return true;
            }
            else {
                state.isCodeImg = false
                return false;
            }
        }

        if (check()) {
            socket.send.smallShareFun(state.smallData);
        }

    },

    /** 大图操作 */
    photoSharingEvent: function (type) {

        /** 判断是否是协同中 */
        var check = function () {

            // 非代码操作 被协同时，未单独查看，或是发起协同者
            if (!state.isCodeImg && ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) || _dmStore.share.set.syn.status)) {
                return true;
            }
            else {
                state.isCodeImg = false
                return false;
            }
        }

        if (check()) {
            state.currentImgOneData.rotate = state.imgViewer.viewport.getRotation()

            var params = {}
            params.currentImgOneData = JSON.stringify(state.currentImgOneData)
            params.event = type
            params.width = window.outerWidth;
            params.height = window.outerHeight;
            socket.send.bigShareFun(params);
        }

    },

    changesSmallImg: function (_data, userIdFrom) {

        if (userIdFrom != _dmApi.user.id) {

            var check = function () {
                // 被协同时，未单独查看，或是发起协同者
                if ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) || _dmStore.share.set.syn.status) {
                    return true;
                }
                else {
                    return false;
                }
            }

            if (check()) {
                /** _data.currentImgOneData = JSON.parse(_data.currentImgOneData) */
                state.isCodeImg = true
                switch (_data.type) {

                    /** 拖动小图 */
                    case 0: {
                        state.isCodeImg = false

                        setTimeout(function () {
                            state.imgModule.slideScroll[0].scrollTo(_data.x, _data.y, 0, '', true)
                        }, 200)

                        break;
                    }

                    /** 缩放 */
                    case 1: {
                        state.isCodeImg = false

                        state.imgModule.slideScroll[0].zoom(_data.scale)

                        setTimeout(function () {
                            state.imgModule.slideScroll[0].refresh()
                        }, 0)

                        break;
                    }
                }
            }
        }
    },

    /** 改变大图 功能 */
    changesBigImg: function (_data, userIdFrom) {
        if (userIdFrom != _dmApi.user.id && state.imgViewer != null) {

            var check = function () {
                // 被协同时，未单独查看，或是发起协同者
                if ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) || _dmStore.share.set.syn.status) {
                    return true;
                }
                else {
                    return false;
                }
            }

            if (check()) {
                if (_data.currentImgOneData) {
                    _data.currentImgOneData = JSON.parse(_data.currentImgOneData)
                }

                state.isCodeImg = true
                switch (_data.event) {

                    /** 滑动动画结束事件 */
                    case "canvas-drag-end": {

                        var point = new OpenSeadragon.Point(_data.currentImgOneData.x, _data.currentImgOneData.y);

                        state.imgViewer.viewport.zoomTo(_data.currentImgOneData.s, point, true)
                        state.imgViewer.viewport.panTo(point, true)
                        break;
                    }

                    /** 批注图片《放大》 */
                    case "zoom-in": {
                        state.isCodeImg = false
                        state.imgViewer.zoomInButton.onClick()

                        break;
                    }

                    /** 批注图片《缩小》 */
                    case "zoom-out": {
                        state.isCodeImg = false
                        state.imgViewer.zoomOutButton.onClick();
                        break;
                    }

                    /** 批注图片《最佳比例》 */
                    case "home": {
                        state.isCodeImg = false
                        state.imgViewer.homeButton.onRelease();
                        break;
                    }

                    /** 批注图片《向左旋转》 */
                    case "rotate-right": {
                        state.isCodeImg = false
                        state.imgViewer.rotateRightButton.onRelease();
                        break;
                    }

                    /** 批注图片《向右旋转》 */
                    case "rotate-left": {
                        state.isCodeImg = false
                        state.imgViewer.rotateLeftButton.onRelease();
                        break;
                    }

                    /** 进行批注 */
                    case "draw-canavs": {
                        dm.getModule("TPCK").then((moduleObj) => {
                            if (!moduleObj) return;
                            if (!_dmStore.img.penCanvasObj) {
                                moduleObj.imgCanvas();
                            }
                            moduleObj.storeFilteredData(_data);
                        })
                        break;
                    }

                    /** 打开批注 */
                    case "open-canavs": {
                        dm.getModule("TPCK").then((moduleObj) => {
                            if (!moduleObj) return;
                            moduleObj.imgCanvas();
                        })
                        break;
                    }

                    /** 关闭批注 */
                    case "close-canavs": {
                        dm.getModule("TPCK").then((moduleObj) => {
                            if (!moduleObj) return;
                            moduleObj.cancelCanvas();
                        })
                        break;
                    }

                }
            }
        }
    },

    /** 关闭图片 */
    closeImg: function (callback) {
        /** 关闭协同 */
        state.imgModule.shareBtnFun("exit");
        _dmStore.share.get.syn.isSingle = true;
        _dmStore.share.shareTipUi();
        /** 隐藏图片 */
        state.imgModule.hide();

        if (callback) {
            callback()
        }
        // 顶部菜单 固定显示
        _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.barShow.value,true);
    }

};

/** 通信 websocket */
const socket = {
    listen: function () {
        /** 图片协同 */
        _dmWebsocket.on("shareImg", function (_wsData) {
            /** 判断不是自己 */
            if (_wsData.userIdFrom != _dmApi.user.id ) {
                // 只有在接受开始大图图片协同时会触发大图的 canvas-drag-end滑动事件，所以被协同时设置isCodeImg为true
                if (_wsData.data.type == _dmStore.img.ImgEnum.Open) {
                    state.isCodeImg = true;
                }
                /** 判断当前文件是否打开*/
                state.imgModule.getShareFun(_wsData.data, _wsData.userIdFrom, function (callback) {
                    _dmStore.share.syn.openShareSaveFile(callback)
                });
            }
        });

        /** 大图控制 */
        _dmWebsocket.on("shareBigImgData", function (_wsData) {
            /** 判断不是自己 */
            if (_wsData.userIdFrom != _dmApi.user.id) {
                _dmStore.img.changesBigImg(_wsData.data, _wsData.userIdFrom);
            }
        });

        // /** 小图控制 */
        // _dmWebsocket.on("smallImgEventCommand", function (_wsData) {
        //     /** 判断不是自己 */
        //     if (Number(_wsData.userIdFrom) != _dmApi.user.id) {
        //         _dmStore.img.changesSmallImg(_wsData.data, _wsData.userIdFrom);
        //     }
        // });

    },
    send: {
        /** 图片协同 关闭协同 打开关闭同步 */
        setShareFun: function (params, limit) {
            var userId = limit ? limit.userId : null;
            var nodeId = limit ? limit.nodeId : null;
            if (userId) {
                // 向指定用户发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareImg", params, null, _dmStore.meeting.nowmeeting.id, null, [userId], [2, 3, 4], "Allow");
            }
            else if (nodeId) {
                // 向指定终端发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareImg", params, null, _dmStore.meeting.nowmeeting.id, [nodeId], null, [2, 3, 4], "Allow");
            }
            else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareImg", params, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
            }
        },

        // 大图批注
        // bigSharePostilFun:function(params){
        //     _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("annotateTheBrushCommand", params, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
        // },

        /** 大图操作 */
        bigShareFun: function (params, userIdFrom) {

            /** 向指定用户发送 */
            if (userIdFrom) {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareBigImgData", params, null, _dmStore.meeting.nowmeeting.id, null, [userIdFrom], [2, 3, 4], "Allow");
            } else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareBigImgData", params, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
            }
        },

        /** 小图操作 */
        // smallShareFun: function (params, userIdFrom) {
        //     /** 向指定用户发送 */
        //     if (userIdFrom) {
        //         _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("smallImgEventCommand", params, null, _dmStore.meeting.nowmeeting.id, null, [userIdFrom], [2, 3, 4], "Allow");
        //     } else {
        //         _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("smallImgEventCommand", params, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
        //     }
        // },
    }

}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        socket.listen();

        setTimeout(function () {
            // 提前缓存图片查看模块
            dm.getModule("TPCK").then((moduleObj) => {
                state.imgModule = moduleObj;
            })
        }, 1000)
    });
});

export default Object.assign(state, logic, socket);