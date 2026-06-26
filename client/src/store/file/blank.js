import { openSoftBoard } from "../../assets/js/dmplug/keyBoard/js/useSoftBoard.js";

/** 截屏批注、白板 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 存储数据 */
const state = {
    /** 对象 */
    blankView: null
}

/** 业务 接口调用、方法等 */
const logic = {
    /** 初始化，什么都没传的情况下，认为是电子白板 */
    init: function (args, _callback) {
        var blankBg = {
            src: "",
            width: 0,
            height: 0
        }
        // 判断是否有背景图
        if (dmRootPath.rootPath && _dmApi.config.tenantSystem.WHITE_BOARD_BACKGROUND && dm.isOnline) {
            blankBg.src = dmRootPath.rootPath + _dmApi.config.tenantSystem.WHITE_BOARD_BACKGROUND;
        }
        else {
            blankBg.src = "./static/images/blankbg.jpg";
            if (args && args.width && args.height) {
                blankBg.width = args.width;
                blankBg.height = args.height;
            }
            else {
                blankBg.width = $("body").width();
                blankBg.height = $("body").height();
            }
        }

        var imgT = new Image();
        imgT.crossOrigin = "Anonymous";
        imgT.src = blankBg.src;
        imgT.onload = function () {
            /** 图片转base */
            var getBase64Image = function (img) {
                var canvas = document.createElement("canvas");
                var ctx = canvas.getContext("2d");

                if (blankBg.width > 0 && blankBg.height > 0) {
                    canvas.width = blankBg.width;
                    canvas.height = blankBg.height;
                    // 平铺图片
                    var pattern = ctx.createPattern(img, "repeat");
                    ctx.fillStyle = pattern;
                    ctx.fillRect(0, 0, canvas.width, canvas.height);
                }
                else {
                    canvas.width = img.width;
                    canvas.height = img.height;
                    // 填充图片
                    ctx.drawImage(img, 0, 0, img.width, img.height);
                }

                var ext = img.src.substring(img.src.lastIndexOf(".") + 1).toLowerCase();

                var dataURL = canvas.toDataURL("image/" + ext);

                // 清空销毁
                ctx.clearRect(0, 0, canvas.width, canvas.height);
                canvas.width = 0;
                canvas = null;
                ctx = null;
                return dataURL;
            }
            var blankBgBase64 = getBase64Image(imgT);

            /** 是否为被动打开，协同等 */
            if (args) {
                args.obj = blankBgBase64;
                logic.open(args, _callback);
            } else {

                /** 发起人或自己 */
                var userIdT = args ? args.userId : _dmApi.user.id;
                var _args = {
                    obj: blankBgBase64,
                    userId: userIdT,
                    fuid: "blank_" + userIdT
                };

                logic.open(_args, _callback);
            }

        }

    },
    /** 检测协同白板对象 */
    isShareCheckFun: function (callback) {
        if (state.blankView && state.blankView.state.fv.config.page.isShare) {
            if (callback) {
                callback()
            }
        }
    },
    /** 加载页面 */
    open: function (args, callback) {

        dm.getModule("BBCK").then((moduleObj) => {
            if (!moduleObj) return;

            dm.showModule("BBCK");

            state.blankView = new moduleObj.blankFile({
                /** 图片对象 */
                obj: args.obj,
                /** 用户id */
                userId: args.userId,
                /** blank文件id_用户id */
                fuid: args.fuid,
                id: args.id,
                drawData: args.drawData,
            }, function () {
                var that = this;

                var obj = state.blankView;
                /** 关闭 */
                obj.on("close", function () {
                    logic.close();
                });
                /** 协同按钮 */
                obj.on("shareBtn", function () {
                    var obj = state.blankView;
                    _dmStore.share.syn.checkBox(obj.state.fuid, _dmStore.file.FileEnum.Blank).then((args) => {
                        if (args.status) {
                            obj.shareBtnFun(args.type);
                        }
                    });
                });
                /** 执行协同 开启或关闭 */
                obj.on("share", function (_args) {
                    if (_args.status) {
                        logic.share().open();
                    }
                    else {
                        logic.share().close();
                    }
                });
                /** 协同模式 */
                obj.on("shareType", function (_args) {
                    var obj = state.blankView;
                    if (_args.type == "host") {
                        /** 发送切换模式 */
                        var sendData = { "shareType": true, "fileid": obj.state.fuid };
                        _dmStore.share.send.fileShareMode(sendData);

                    }
                    else if (_args.type == "discuss") {
                        /** 发送切换模式 */
                        var sendData = { "shareType": false, "fileid": obj.state.fuid };
                        _dmStore.share.send.fileShareMode(sendData);
                    }
                });
                /** 批注用户 */
                obj.on("penUser", function () {
                    var obj = state.blankView;
                    var noShowDrawArr = [];
                    obj.state.fileConst.pzUser.forEach(function (item, index) {
                        if (!item.active) {
                            noShowDrawArr.push(item.id);
                        }
                    })
                    obj.state.fv.control().redrawByBlacklist(noShowDrawArr);
                });

                /** 工具条 */
                obj.drawTool = new _dmTool.DrawTool(
                    $(obj.content).find(".fTool"),
                    {
                        penColor: _dmStore.file.postilColor,
                        penSize: 6,
                        /** 默认直接开启批注状态 */
                        status: true
                    },
                    {
                        /** 修改颜色 */
                        pencolor: function (color) {
                            obj.state.fv.control().setCommentColor(color);
                        },
                        /** 修改粗细 */
                        pensize: function (size) {
                            obj.state.fv.control().setCommentStrokeWidth(parseInt(size))
                        },
                        /** 切换工具 */
                        tool: function (type) {
                            // console.log("工具类型：" + type);
                            /** 有新批注，临时保存 */
                            if (obj.state.fv.isDraw) {
                                obj.state.isNewDraw = true;
                                obj.state.fv.control().save();
                            }
                            switch (type) {
                                case "mouse":
                                    /** 批注下的滑动区域 */
                                    obj.state.fv.control().closeComment();
                                    break;
                                case "pen":
                                    obj.state.fv.control().openComment();
                                    obj.state.fv.control().setCommentTool(toolsEnum.Pen);
                                    break;
                                case "rect":
                                    obj.state.fv.control().openComment();
                                    obj.state.fv.control().setCommentTool(toolsEnum.Rectangle);
                                    break;
                                case "select":
                                    obj.state.fv.control().openComment();
                                    obj.state.fv.control().setCommentTool(toolsEnum.Select);
                                    break;
                                case "text":
                                    obj.state.fv.control().openComment();
                                    obj.state.fv.control().setFontSize(20);
                                    obj.state.fv.control().setCommentTool(toolsEnum.Text);
                                    // jQuery('body').on('DOMNodeInserted', '[keyBoardType="true"]', function (event) {
                                    //     openSoftBoard(event, 'Chinese', 'change', 'exist');
                                    // });
                                    var config = {
                                        childList: true, // 监听子节点的添加和移除
                                        // 可以根据需要添加其他属性，如 subtree, characterData, attributes 等
                                    };
                                    logic.setObserver().observe(document.body,config);
                                    break;
                                /** 橡皮 */
                                case "clear":
                                    obj.state.fv.control().openComment();
                                    obj.state.fv.control().setCommentTool(toolsEnum.Eraser);
                                    break;
                                /** 清屏 */
                                case "clearAll":
                                    obj.state.fv.control().clearScreen();
                                    obj.state.fv.currentPage.page.clearScreen()

                                    obj.state.isNewDraw = true;
                                    obj.state.fv.control().save();
                                    break;
                                /** 保存 */
                                case "save":
                                    /*判断是否绘画*/
                                    if (obj.state.isNewDraw || obj.state.fv.isDraw) {
                                        logic.checkIsDraw(obj, function (e) {
                                            if (e) {
                                                // 保存完成
                                            }
                                        })
                                    } else {
                                        _dmTool.tipInfo.show("info", i18next.t("没有新的批注数据！"));
                                    }
                                    break;
                            }
                        }
                    }
                );

                obj.obj.find('.filePageBtnBL,.filePageBtnBR').show();

                if (callback) {
                    callback()
                }

            });
        })
    },
     // 创建一个 MutationObserver 实例
    setObserver:function() {
        return new MutationObserver(function(mutations) {
            mutations.forEach(function(mutation) {
                if (mutation.type === 'childList') {
                    mutation.addedNodes.forEach(function(addedNode) {
                        // 如果添加的是一个元素节点（而不是文本节点、注释节点等）
                        if (addedNode.nodeType === 1) {
                            if ($(addedNode).is('[keyBoardType="true"]')) {
                                // 创建一个伪事件对象（如果需要的话，可以根据实际情况调整）
                                var pseudoEvent = {
                                    target: addedNode, // 将目标节点设置为事件的目标
                                };
                        
                                // 调用 openSoftBoard 函数
                                openSoftBoard(pseudoEvent, 'Chinese', 'change', 'exist');
                            }
                        }
                    });
                }
            });
        });
    },
    
    /** 执行协同 */
    share: function () {
        return {
            open: function () {
                // 修改协同状态
                _dmStore.share.syn.start({
                    fType: _dmStore.file.FileEnum.Blank,
                    fuid: state.blankView.state.fuid
                });
                state.blankView.state.fv.control().openShare();
            },
            close: function () {
                /** 判断协同白板 */
                logic.isShareCheckFun(function () {
                    /** 关闭协同 */
                    state.blankView.state.fv.control().closeShare();
                    state.blankView.state.fv.config.page.isShare = false;

                    _dmStore.share.syn.end();
                    _dmTool.tip.show("您取消了协同");

                    _dmApi.user.setUploadLog({
                        "logEvent": _dmApi.config.enums.logEventType?.file,
                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                        "logTitle": "电子白板",
                        "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中取消电子白板协同",
                        "sourceModule": "MENU-DZBB",
                    })
                })
            },
        }
    },

    /** 关闭 */
    close: function () {
        var obj = state.blankView;

        /*判断是否绘画*/
        if (obj.state.isNewDraw || obj.state.fv.isDraw) {
            logic.checkIsDraw(obj, function () {
                logic.back();
            })
        } else {
            logic.back();
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.file,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "电子白板",
                "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中关闭电子白板",
                "sourceModule": "MENU-DZBB",
            })
        }
    },
    /** 被协同人返回个人 */
    back: function () {
        var obj = state.blankView;

        _dmTool.taskbar.showFun(true);

        obj.state.isNewDraw = false;
        $("#blankPage").remove();

        /** 取消批注前，白板为协同状态 */
        if (_dmStore.share.set.syn.status) {
            /** 关闭当前白板协同 */
            state.blankView.shareBtnFun("exit", true);
        }

        obj.clear();
        obj = null;

        _dmStore.share.get.syn.isSingle = true;
        _dmStore.share.shareTipUi();

    },

    /** 是否保存批注数据 */
    checkIsDraw: function (obj, callback) {
        // 被协同中
        if (_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) {
            if (callback) {
                callback(false);
            }
            return
        }

        var that = this
        // 有批注内容时，是否保存批注
        /** obj.state.fv.getCommentSnapshot()// 不包含历史数据 */
        // var data = obj.state.fv.getCommentSnapshot(true);

        _dmTool.alertBox.show({
            type: "info",
            txt: i18next.t("是否保存批注数据？"),
            btn: [{
                t: "不保存",
                style: "warning",
                fun: function () {
                    if (callback) {
                        callback(false);

                        _dmApi.user.setUploadLog({
                            "logEvent": _dmApi.config.enums.logEventType?.file,
                            "logLevel": _dmApi.config.enums.logLevelType?.info,
                            "logTitle": "电子白板",
                            "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中关闭电子白板",
                            "sourceModule": "MENU-DZBB",
                        })
                    }
                }
            }, {
                t: "保存",
                style: "default",
                fun: function () {

                    // 判断是否是进行中会议
                    if (dm.getIsProgressMeeting(true)) {
                        return false
                    }

                    if (!dm.isOnline) {
                        _dmTool.tip.show('处于离线模式，不可用！');
                        return
                    }

                    /** 提交接口 */
                    _dmTool.loadTip.show(i18next.t("保存中..."), false);

                    // 电子白板背景图
                    var imgBg = new Image();
                    // 电子白板绘画图片
                    var drawImg = new Image();
                    imgBg.crossOrigin = "Anonymous";
                    drawImg.crossOrigin = "Anonymous";

                    imgBg.src = obj.state.obj;
                    var canvas = $('.lower-canvas')[0];
                    // 获取绘画的数据
                    var dataURL = canvas.toDataURL('image/png');

                    // 合并之后的图片
                    var imageBase64 = "";

                    imgBg.onload = function () {
                        drawImg.onload = function () {
                            var canvas = document.createElement('canvas');
                            var ctx = canvas.getContext('2d');
                            // 防止保存电子白板时生成图片的背景图比canvas小
                            let canvasWidth = imgBg.width > drawImg.width? imgBg.width : drawImg.width;
                            let canvasHeight = imgBg.height > drawImg.height? imgBg.height: drawImg.height;
                            canvas.width = canvasWidth;
                            canvas.height = canvasHeight;
                            
                            // 先绘制背景图
                            ctx.drawImage(imgBg, 0, 0, canvasWidth, canvasHeight);
                            // 再绘制绘画数据
                            ctx.drawImage(drawImg, 0, 0, canvasWidth, canvasHeight);

                            imageBase64 = canvas.toDataURL('image/png');
                            that.saveCommentImgFunCcco(obj, imageBase64).then((_isSave) => {
                                _dmTool.loadTip.hide();
                                if (_isSave) {
                                    obj.state.isNewDraw = false;
                                    _dmTool.tip.show("保存成功！");

                                    _dmApi.user.setUploadLog({
                                        "logEvent": _dmApi.config.enums.logEventType?.file,
                                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                                        "logTitle": "电子白板",
                                        "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中保存电子白板",
                                        "sourceModule": "MENU-DZBB",
                                    })

                                    if (callback) {
                                        callback(true);
                                    }
                                }
                                else {
                                    // _dmTool.tip.show("保存出错！");
                                }
                            })
                        }

                        drawImg.src = dataURL;
                    };
                }
            }],
            isClose: true
        });
    },

    /** 收到协同命令后 */
    getShareFun: function (_data, userIdFrom) {
        if (userIdFrom != _dmApi.user.id && _dmStore.login.judgeSeat && _dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen || (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen && _dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1)) {
            switch (_data.data.type) {

                /** 开始协同 */
                case STEnum.OpenShare: {
                    var fileUserId = _data.page.datum;

                    /** 进入协同 */
                    var inShareFun = function () {
                        var arrayT = fileUserId.split("_");
                        if (arrayT[1]) {

                            // 如果当前是大屏，结束播放信号
                            _dmStore.share.sameBigScreen.stop();

                            // 隐藏其他文件
                            _dmStore.file.hideAllFile();
                            /** 加载白板 */
                            logic.init({
                                // obj: _data.page.src,
                                width: _data.page.width,
                                height: _data.page.height,
                                userId: arrayT[1],
                                fuid: _data.page.datum
                            }, function () {
                                _dmStore.share.get.syn.isSingle = false;
                                _dmStore.share.shareTipUi();
                                state.blankView.state.fv.config.page.isBeShare = true;
                                setTimeout(function () {
                                    state.blankView.state.fv._beShare(_data)
                                    /** 初始化按钮标识 */
                                    state.blankView.bShareFun(true, _dmStore.share.get.syn.synControl);
                                    /** 批注初始激活状态 */
                                    state.blankView.btnStatusChange(_data.data.command.isComment);
                                }, 600)
                            });
                        }
                        else { }
                    };

                    /** 是否为主动问后的协同,不用确认 */
                    if (_data.data.ask || !_dmStore.share.get.syn.isSingle || !_dmStore.share.beSynCheckBox || _dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                        inShareFun();
                    }
                    else {
                        /** 已存在，不用再次提示 */
                        if (!_dmStore.share.get.syn.isCheck) {
                            var lookShareView = function () {
                                _dmStore.share.get.syn.isCheck = true;
                                _dmStore.share.get.syn.isSingle = false;
                                _dmStore.share.shareTipUi();
                                /** 再次主动询问协同发起者，并直接进入，防止出现时间过长引起的问题 */
                                _dmStore.share.send.enquireShareStatus(true);
                            }
                            // 被协同时，是否需要确认框
                            if (_dmStore.share.beSynCheckBox) {
                                /** 提示是否查看协同文件 */
                                _dmTool.alertBox.show({
                                    type: "info",
                                    txt: _data.sender.name + i18next.t("发起文件协同,是否查看?"),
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
                                            lookShareView()
                                        }
                                    }],
                                    isClose: true,
                                    onClose: function () {
                                        _dmStore.share.get.syn.isCheck = true;
                                        _dmStore.share.shareTipUi();
                                    }
                                });
                            } else {
                                lookShareView()
                            }
                        }
                    }
                }
                    break;

                /** 关闭协同 */
                case STEnum.CloseShare:
                    if (userIdFrom == _dmStore.share.get.syn.userId) {

                        // 如果当前是大屏，开始播放信号
                        _dmStore.share.sameBigScreen.play();

                        /** 协同白板显示并且是被协同 */
                        if ($("#blankPage").hasClass("active") && state.blankView && state.blankView.state.fv.config.page.isBeShare) {
                            state.blankView.state.isNewDraw = false;
                            state.blankView.state.fv.control().save();

                            /** 初始化按钮标识 */
                            state.blankView.bShareFun(false, false);

                            state.blankView.state.fv._beShare(_data);

                            state.blankView.clear();

                            logic.back();
                        }
                    }
                    break;

                default:
                    if ($("#blankPage").hasClass("active") && state.blankView && (!_dmStore.share.get.syn.isSingle || _dmStore.share.set.syn.status)) {
                        /** 其他协同操作 */
                        state.blankView.state.fv._beShare(_data);

                        switch (_data.data.type) {
                            /** 打开批注 */
                            case STEnum.OpenComment:
                                /** 批注初始激活状态 */
                                state.blankView.btnStatusChange(true);
                                break;
                            /** 关闭批注 */
                            case STEnum.CloseComment:
                                /** 批注初始激活状态 */
                                state.blankView.btnStatusChange(false);
                                break;
                        }
                    }
                    break;

            }
        }
        /** 记录开启协同 */
        if (_data.data.type == STEnum.OpenShare) {
            if (userIdFrom != _dmApi.user.id) {
                _dmStore.share.syn.play({
                    userId: userIdFrom,
                    fuid: _data.page.datum + "_" + _data.sender.user,
                    synControl: _data.data.command.synType,
                    fType: _dmStore.file.FileEnum.Blank
                });
            }
        }
        /** 记录关闭协同 */
        else if (_data.data.type == STEnum.CloseShare) {
            if (userIdFrom != _dmApi.user.id) {

                _dmStore.share.syn.stop();

                _dmTool.tip.show("发起人取消了协同")
            }
        }
        /** 批注且为讨论模式下记录批注人及颜色 */
        else if (_data.data.type == STEnum.COMMENT && ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.synControl) || _dmStore.share.set.syn.status)) {
            if ($("#blankPage").hasClass("active") && state.blankView && (!_dmStore.share.get.syn.isSingle || _dmStore.share.set.syn.status)) {
                state.blankView.pzUserChangeFun(_data);
            }
        }
    },

    /** 保存图片截图 */
    saveCommentImgFunCcco: function (obj, imageBase64) {
        // var param = {}
        // param.id = obj.state.id
        // param.base64 = obj.state.obj
        // param.drawData = JSON.stringify(data)
        // console.log(obj.state.obj)
        return new Promise((res, rej) => {
            var data = {
                "meetingId": _dmStore.meeting.nowmeeting.id,
                "imageBase64": imageBase64,
                "topicId": _dmStore.topic.nowTopic.id
            }
            // console.log("这是要保存的图片数据", obj.state.obj)
            return _dmApi.user.saveBlankComment(data).then((_res) => {
                if (_res.code == 0) {
                    // 下载单个电子白板图片
                    _dmStore.file.setUserImgDownload(true, false, _res.data.id, function () {
                        res(true);
                    });
                }
                else {
                    res(false);
                }
            })
        })
    },

};

/** 通信 websocket */
const socket = {
    listen: function () {
        /** 截屏、白板 协同 */
        _dmWebsocket.on("shareBlank", function (_wsData) {
            if (_dmStore.login.judgeSeat) {
                logic.getShareFun(_wsData.data, _wsData.userIdFrom);
            }
        });
    },
    send: {}
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        socket.listen();
    });
});

export default Object.assign(state, logic, socket);