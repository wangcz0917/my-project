/** xlsx文件查看 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 存储数据 */
const state = {
    /** 当前打开的文件视图层集合 */
    xlsxView: null,
    /** 状态枚举 */
    XlsxEnum: {
        /**打开 */
        Open: 1,
        /**关闭 */
        Close: 2,
        /**滚动 */
        Scroll: 3,
        /**切换sheet */
        ChangeSheet: 4,
        /**模式切换 主持||讨论 */
        Model: 5,
    },
}

/** 业务 接口调用、方法等 */
const logic = {

    /** 初始化视图 */
    init: function () {
    },

    /** 获取路径打开xlsx文件 */
    openxlsxFile: function (fileSrc, fileChildSrc, fId, userId,title) {
        /** 文件所属用户 */
        var userId = userId || _dmApi.user.id;

        _dmTool.loadTip.show(i18next.t("文件加载中"));

        /** 关闭激活的文件 */
        _dmStore.file.hideAllFile();

        /** 打开文件 */
        console.log("xlsx", fileSrc, fileChildSrc)
        // if (_dmTool.equipmentType.sysType == 'winqt') {
        //     fileSrc = fileSrc.replace("C:/deskmedia/paperless/", "deskmedia://");
        //     fileChildSrc = fileChildSrc.replace("C:/deskmedia/paperless/", "deskmedia://");
        // }
        state.xlsxView = new xlsxUi("#app", {
            src: fileSrc,
            childSrc: fileChildSrc,
            fId: fId,
            fuid: fId + "_" + userId,
            title:title
        });

        /** 关闭方法 */
        var closeXlseFun = function (type) {
            _dmTool.loadTip.hide();
        };


        /** 关闭 */
        state.xlsxView.on("close", async function () {
            closeXlseFun();

            await _dmStore.file.searchFile(fId, function (_fItem) {
                if (_fItem) {
                    // 删除解密文件
                    _dmStore.decrypt.delDecryptFile(_fItem);
                }
            })
        });

        /** 文件打开协同时关闭 */
        state.xlsxView.on("shareClose", async function () {
            closeXlseFun(true);

            await _dmStore.file.searchFile(fId, function (_fItem) {
                if (_fItem) {
                    // 删除解密文件
                    _dmStore.decrypt.delDecryptFile(_fItem);
                }
            })
        });

        /** 被协同时，自己返回 */
        state.xlsxView.on("back", function () {
            closeXlseFun();
        });

        /** 点击协同按钮 */
        state.xlsxView.on("shareBtn", function () {
            var obj = state.xlsxView;
            _dmStore.share.syn.checkBox(obj.state.fuid, _dmStore.file.FileEnum.Xlsx).then((args) => {
                if (args.status) {
                    obj.shareBtnFun(args.type);
                }
            });
        });

        /** 协同开关 */
        state.xlsxView.on("share", function (args) {
            if (args.status) {
                logic.setShareFun(state.XlsxEnum.Open);
            } else {
                logic.setShareFun(state.XlsxEnum.Close);
            }
        });

        /** 协同切换模式 */
        state.xlsxView.on("shareType", function () {
            logic.setShareFun(state.XlsxEnum.Model);
        });

        /** 协同切换sheet */
        state.xlsxView.on("changeSheet", function () {
            logic.setShareFun(state.XlsxEnum.ChangeSheet);
        });

        /** 协同移动 */
        state.xlsxView.on("scroll", function () {
            logic.setShareFun(state.XlsxEnum.Scroll);
        });

    },

    /** 收到协同命令后 */
    getShareFun: function (_data, userIdFrom, callback) {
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
                    if ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) || _dmStore.share.set.syn.status || _data.type == state.XlsxEnum.Open) {
                        return true;
                    }
                    else {
                        return false;
                    }
                }
            }

            switch (_data.type) {
                /** 打开xlsx文件 */
                case state.XlsxEnum.Open: {
                    _dmStore.share.syn.play({
                        userId: userIdFrom,
                        fuid: _data.fId + "_" + userIdFrom,
                        synControl: _data.model,
                        fType: _dmStore.file.FileEnum.Xlsx
                    })
                    if (checkFun()) {
                        /** 通过文件id，返回文件对象 */
                        _dmStore.file.searchFile(_data.fId, function (item) {
                            if (item) {
                                /** 进入协同 */
                                var inShareFun = async function () {

                                    _dmStore.file.getFileIsOpen(item, async function () {
                                        // 如果当前是大屏，结束播放信号
                                        _dmStore.share.sameBigScreen.stop();

                                        // 验证解密及等待解密
                                        await _dmStore.decrypt.checkDecryptFile(item);

                                        dm.showModule("XLSX");
                                        // 处理路径
                                        var param = logic.getUrl(item.url.htmlPath.split('.'));
                                        // 拿获取到的文件进行加载，防止个人新文件找不到路径
                                        /** 加载xlsx文件 */
                                        logic.openxlsxFile(dm.clientPath + param.url, dm.clientPath + param.childUrl, _data.fId, userIdFrom);
                                        _dmStore.share.get.syn.isSingle = false;
                                        _dmStore.share.shareTipUi();
                                        state.xlsxView.beShareFun(_data);
                                    })

                                };
                                /** 是否为主动问后的协同,不用确认 */
                                if (_data.ask || !_dmStore.share.get.syn.isSingle || _dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                                    inShareFun();
                                }
                                else {
                                    /** 已存在，不用再次提示 */
                                    if (!_dmStore.share.get.syn.isCheck && _dmStore.login.judgeSeat) {
                                        var lookShareView = function () {
                                            _dmStore.share.get.syn.isSingle = false;
                                            _dmStore.share.get.syn.isCheck = true;
                                            _dmStore.share.shareTipUi();
                                            if (callback) {
                                                callback(function () {
                                                    /** 再次主动询问协同发起者，并直接进入，防止出现时间过长引起的问题 */
                                                    _dmStore.share.send.enquireShareStatus(true);
                                                })
                                            } else {
                                                /** 再次主动询问协同发起者，并直接进入，防止出现时间过长引起的问题 */
                                                _dmStore.share.send.enquireShareStatus(true);
                                            }
                                        }
                                        // 被协同时，是否需要确认框
                                        if (_dmStore.share.beSynCheckBox) {
                                            var shareUserName = _dmStore.user.getUserInfo(_dmStore.share.get.syn.userId).nickname;
                                            /** 提示是否查看协同文件 */
                                            _dmTool.alertBox.show({
                                                type: "info",
                                                txt: shareUserName + i18next.t("发起文件协同,是否查看？"),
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
                                                        lookShareView();
                                                    }
                                                }],
                                                isClose: true,
                                                onClose: function () {
                                                    _dmStore.share.get.syn.isCheck = true;
                                                    _dmStore.share.shareTipUi();
                                                }
                                            });
                                        } else {
                                            lookShareView();
                                        }
                                    }
                                }
                            } else {
                                // 无权查看该文件，单独业务处理，访问接口，在线看
                            }

                        })
                    }
                    break;
                }
                /** 关闭xlsx文件 */
                case state.XlsxEnum.Close: {


                    /** 清空状态 */
                    var clearFun = function () {
                        _dmStore.share.syn.stop();
                        _dmTool.tip.show("发起人取消了协同")
                    }

                    if (checkFun()) {
                        // 如果当前是大屏，开始播放信号
                        _dmStore.share.sameBigScreen.play();

                        clearFun();
                        state.xlsxView.beShareFun(_data);
                    }
                    else {
                        clearFun();
                    }
                    // 顶部菜单 固定显示
                    _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.barShow.value, true);
                    break;
                }
                /** 滚动xlsx文件 */
                case state.XlsxEnum.Scroll: {
                    if (checkFun()) {
                        state.xlsxView.status.xlsxFileOperate = true

                        /** 计算基准线给与的数据 */
                        //
                        // var _page_top = 0;

                        /** 分享頁面與當前頁面按照比例處理 无缩放 */
                        //
                        // var _share_page_top = _data.scrollTop * 1 ;
                        /** 獲取當前也相對與父級容器所在高度 */
                        //
                        // var _page_rel_parent_top = $(state.xlsxView.status.frameWidow).scrollTop();

                        // var _v0 = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.offsetHeight - _page_rel_parent_top - _share_page_top;
                        // var _v1;
                        // var _v2;
                        /** 根據當前頁面的基準綫情況來計算頁TOP值 */
                        //
                        // if ((_page_rel_parent_top + _share_page_top) <= _temp.line.page.markPos * 2) {
                        //     _page_top = (_page_rel_parent_top + _share_page_top) / 2;
                        // } else if (_v0 < _temp.line.page.markPos * 2) {
                        //     _v1 = _temp.line.page.markPos * 2 - _v0;
                        //     _v2 = _page_rel_parent_top + _share_page_top - _v1;
                        //     _page_top = _v2 + _v1 / 2;

                        //     _page_top -= _temp.line.page.markPos;
                        // } else {
                        //     _page_top = _page_rel_parent_top + _share_page_top - _temp.line.page.markPos;
                        // }

                        /** 判断当前是ios还是安卓  true为ios */
                        // if (_dmTool.equipmentType.sysType == "ios") {
                        //     $("#iframeDiv .iframeDivMC").scrollTop(_data.scrollTop).scrollLeft(_data.scrollLeft);
                        // } else {
                        //     $(state.xlsxView.status.frameWidow).scrollTop(_data.scrollTop).scrollLeft(_data.scrollLeft);
                        // }
                        state.xlsxView.beShareFun(_data);
                    }
                    break;
                }
                /** 切换底部xlsx文件 */
                case state.XlsxEnum.ChangeSheet: {
                    if (checkFun()) {
                        state.xlsxView.status.xlsxFileOperate = true;
                        _dmStore.file.searchFile(_data.fId, function (_fItem) {
                            /* 
                                获取文件childSrc路径，拿传递过来的路径，获取文件名称，再根据获取到的文件名称拼接到现在查看的文件路径上
                                防止xlsx个人新文件协同时，被协同方切换不了页
                            */
                            var param = logic.getUrl(_fItem.url.htmlPath.split('.'));

                            let lastSegmentOfData = _data.childSrc.split('/').pop();
                            // 找到 param.childUrl 中最后一个斜杠的位置
                            let lastIndex = param.childUrl.lastIndexOf('/');

                            // 提取 param.childUrl 中最后一个斜杠之前的部分
                            let baseOfParamUrl = param.childUrl.substring(0, lastIndex);
                            
                            // 构造新的 childUrl，将新内容附加到基 URL 之后
                            let childSrc = baseOfParamUrl + '/' + lastSegmentOfData;

                            _data.childSrc = childSrc;
                            state.xlsxView.simuChange(childSrc);
                            /** 判断当前是ios还是安卓  true为ios */
                            if (_dmTool.equipmentType.sysType == "ios") {
                                $("#iframeDiv .iframeDivMC").scrollTop(0).scrollLeft(0);
                            }
                            state.xlsxView.beShareFun(_data);
                        })
                    }
                    break;
                }
                /** 打开关闭讨论功能 */
                case state.XlsxEnum.Model: {
                    if (checkFun()) {
                        /** 当开启同步的话 隐藏遮罩 */
                        if (_data.model) {
                            state.xlsxView.xlsxShapeShow("show");
                        } else {
                            if (state.xlsxView.state.fuid == _data.fuid && state.xlsxView.status.isShow) {
                                state.xlsxView.xlsxShapeShow("hide");
                            }
                        }
                        _dmStore.share.syn.beSynModel(_data.model);
                        state.xlsxView.beShareFun(_data);
                    }
                    else {
                        _dmStore.share.syn.beSynModel(_data.model);
                    }
                    break;
                }
            }
        }
    },
    /**
     * 发送协同命令
     * @param {*} e 命令头类型
     * @param {*} limit 限制用户或终端
     * @param {*} ask 是否主动询问
     */
    setShareFun: function (e, limit, ask) {
        var params = {}

        // 截取地址 主地址
        var _src = state.xlsxView.state.src;
        var _srcItemArr = _src.split(_dmStore.meeting.nowmeeting.id);
        if (_srcItemArr.length > 1) {
            _src = "/" + _dmStore.meeting.nowmeeting.id + _srcItemArr[1];
        }
        // 子页面地址
        var _childSrc = state.xlsxView.state.childSrc;
        var _childItemArr = _childSrc.split(_dmStore.meeting.nowmeeting.id);
        if (_childItemArr.length > 1) {
            _childSrc = "/" + _dmStore.meeting.nowmeeting.id + _childItemArr[1];
            console.log("xlsx child", _childSrc);
        }

        if (window.frames[0].window.frames['frSheet']) {
            var xlsxPageHeight = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.offsetHeight

            var xlsxPageWidth = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByName('frSheet')[0].contentWindow.document.body.childNodes[1].offsetWidth
        } else {
            var xlsxPageHeight = document.getElementById("xlsxPageDiv").contentWindow.document.body.offsetHeight

            var xlsxPageWidth = document.getElementById("xlsxPageDiv").contentWindow.document.getElementsByTagName('table')[0].offsetWidth
        }

        var scrollTop = state.xlsxView.line.page.line + $(state.xlsxView.status.frameWidow).scrollTop();

        var scrollLeft = state.xlsxView.verticalLine.page.line + $(state.xlsxView.status.frameWidow).scrollLeft();



        switch (e) {
            /** 打开协同 */
            case state.XlsxEnum.Open: {
                // 单独发送无需记录
                if (!(limit && (limit.userId || limit.nodeId))) {
                    _dmStore.share.syn.start({
                        fuid: state.xlsxView.state.fuid,
                        /** 处理是通过白板发起的协同时 */
                        fType: _dmStore.file.FileEnum.Xlsx
                    })
                }

                var params = {}
                params.fId = state.xlsxView.state.fId;

                params.src = _src;
                params.childSrc = _childSrc;

                params.scrollTop = scrollTop;
                params.scrollLeft = scrollLeft;
                params.heightScalc = state.xlsxView.status.heightScalc;
                params.widthScalc = state.xlsxView.status.widthScalc;
                params.xlsxPageHeight = xlsxPageHeight;
                params.xlsxPageWidth = xlsxPageWidth;
                // 不计算基准线 单纯根据scrollTop计算
                // params.scrollTop = state.xlsxView.status.scrollTop;
                // 计算基准线
                // params.scrollTop = state.xlsxView.line.page.line + $(_dmStore.xlsx.xlsxView.status.frameWidow).scrollTop()

                params.markPos = state.xlsxView.line.page.markPos;
                params.line = state.xlsxView.line.page.line;

                // params.scrollLeft = state.xlsxView.status.scrollLeft;
                params.model = _dmStore.share.set.syn.synControl;
                params.userId = _dmApi.user.id;
                params.type = state.XlsxEnum.Open;
                params.ask = ask || false;


                _dmStore.file.searchFile(params.fId, function (_fItem) {
                    params.fId = _fItem.updateSourceId || _fItem.id;
                    socket.send.sharedFun(params, limit);
                })
                break;
            }
            /** 关闭协同 */
            case state.XlsxEnum.Close: {
                _dmStore.share.syn.end();
                _dmTool.tip.show("您取消了协同");

                var params = {}
                params.fId = state.xlsxView.state.fId;
                params.userId = _dmApi.user.id;
                params.type = state.XlsxEnum.Close

                _dmStore.file.searchFile(params.fId, function (_fItem) {
                    params.fId = _fItem.updateSourceId || _fItem.id;
                    socket.send.sharedFun(params)
                })
                break;
            }
            /** 切换模式 */
            case state.XlsxEnum.Model: {
                params.fId = state.xlsxView.state.fId;
                params.model = _dmStore.share.set.syn.synControl;
                params.userId = _dmApi.user.id;
                params.type = state.XlsxEnum.Model

                _dmStore.file.searchFile(params.fId, function (_fItem) {
                    params.fId = _fItem.updateSourceId || _fItem.id;
                    socket.send.sharedFun(params)
                })
                break;
            }
            /** 切换sheet */
            case state.XlsxEnum.ChangeSheet: {
                params.childSrc = _childSrc;
                params.userId = _dmApi.user.id;
                params.type = state.XlsxEnum.ChangeSheet;
                _dmStore.file.searchFile(state.xlsxView.state.fId, function (_fItem) {
                    params.fId = _fItem.updateSourceId || _fItem.id;
                    socket.send.sharedFun(params);
                })
                break;
            }
            /** 移动 */
            case state.XlsxEnum.Scroll: {

                // 不计算基准线 单纯根据scrollTop计算
                // params.scrollTop = state.xlsxView.status.scrollTop;
                // 计算基准线
                params.scrollTop = scrollTop;
                params.scrollLeft = scrollLeft;
                params.heightScalc = state.xlsxView.status.heightScalc;
                params.widthScalc = state.xlsxView.status.widthScalc;
                params.xlsxPageHeight = xlsxPageHeight;
                params.xlsxPageWidth = xlsxPageWidth;
                // params.scrollTop = state.xlsxView.line.page.line + $(_dmStore.xlsx.xlsxView.status.frameWidow).scrollTop();
                // params.scrollLeft = state.xlsxView.status.scrollLeft;
                params.userId = _dmApi.user.id;
                params.type = state.XlsxEnum.Scroll;

                socket.send.sharedFun(params);
                break;
            }
        }
    },
    
    /** 处理后台给予的地址 */
    getUrl: function (urls) {
        var url = urls;
        url.splice(url.length - 1, 1, "html");
        url = url.join(".")

        var childUrl = urls;
        childUrl[childUrl.length - 2] = childUrl[childUrl.length - 2] + "_files/sheet001.htm"
        childUrl.splice(childUrl.length - 1, 1)
        childUrl = childUrl.join(".")

        // 截取地址 主地址
        var _srcItemArr = url.split(_dmStore.meeting.nowmeeting.id);
        if (_srcItemArr.length > 1) {
            url = "/" + _dmStore.meeting.nowmeeting.id + _srcItemArr[1];
        }
        // 子页面地址
        var _childItemArr = childUrl.split(_dmStore.meeting.nowmeeting.id);
        if (_childItemArr.length > 1) {
            childUrl = "/" + _dmStore.meeting.nowmeeting.id + _childItemArr[1];
        }

        var param = {};
        param.url = url;
        param.childUrl = childUrl;
        return param
    },
};

/** 通信 websocket */
const socket = {
    listen: function () {
        /** 表格协同 */
        _dmWebsocket.on("shareXlsx", function (_wsData) {
            /** 判断不是自己 */
            if (_wsData.userIdFrom != _dmApi.user.id) {
                /** 判断当前文件是否打开*/
                logic.getShareFun(_wsData.data, _wsData.userIdFrom, function (callback) {
                    _dmStore.share.syn.openShareSaveFile(callback)
                });
            }
        });
    },
    send: {
        /** 发送协同信息 */
        sharedFun: function (data, limit) {
            var userId = limit ? limit.userId : null;
            var nodeId = limit ? limit.nodeId : null;
            if (userId) {
                // 向指定用户发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareXlsx", data, null, _dmStore.meeting.nowmeeting.id, null, [userId], [2, 3, 4], "Allow");
            }
            else if (nodeId) {
                // 向指定终端发送
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareXlsx", data, null, _dmStore.meeting.nowmeeting.id, [nodeId], null, [2, 3, 4], "Allow");
            }
            else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareXlsx", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
            }
        },
    }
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