
import "./css/public.less";
import FileDom from "./js/sfiles_mupdf.js";

let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/**
 * 模块数据
 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "文件查看",
        /** 模块标识 */
        nickTitle: "WJCK",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.file
    },
    // 存储打开的文件
    pdfFolder: new Map(),
};

const logic = {
    // 打开
    open: function (item, config = {
        // 文件dom容器
        fileContainer: '',
    }, event = {
        shareSendData: function () { }
    }) {
        // 记录打开的文件对象
        state.pdfFolder.set(item.fuid, item);

        // 国产化paf文件打开，去除原文件按钮
        if ((_dmTool.equipmentType.sysType == 'gc' || _dmTool.equipmentType.sysType == 'winqt') && item.ext == "pdf") {
            item.supportMode.source = false;
            item.supportMode.online = false;
        }

        /** 生成文件容器视图 */
        var fileObj = new FileDom({
            /** 文件id_用户id */
            fuid: item.fuid,
            /** 用户ID */
            userId: _dmApi.user.id,
            /** 用户别名 */
            nickName: _dmApi.user.nickname,
            // 文件dom容器
            fileContainer: config.fileContainer,
            // 批注属性
            canvasParas: {
                tool: "Pencil",
                color: _dmStore.file.postilColor,
                stroke: 4,
                fontSize: 18,
                fontFamily: "宋体"
            },
            // 协同时使用的文件id,有个人新文件时，使用原始文件id进行协同
            shareDatumID: item.updateSourceId || item.id,
            /** 文件ID */
            fileId: item.id,
            /** 文件路径 */
            fileUrl: item.url.pdfPath,
            /** 是否为单页查看模式 */
            isPageMode: item.supportMode.single,
            // 手笔分离
            isSeparByPencil: false,//dm.hasPen,
            /** 是否隐藏按钮,如大屏等 */
            isDisabled: _dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen,
            // 笔触可选属性
            penConfig: _dmStore.file.penConfig,
            // 文件页所有数据一定要按照页码顺序排序
            pageData: JSON.parse(JSON.stringify(item.pages)) || [],
            // 支持H5
            isH5: item.supportMode.h5 && item.supportMode.play,
            // 支持原文件 文件格式中未配置、当前无修改权限、在线模式、openharmony 都不支持原文件查看  & dm.isWebBrowse（用于判断是否是单机模式）
            isOrFile: (item.supportMode.source || item.supportMode.online) && item.accessLimit & _dmApi.config.enums.datumAllowOpt.modify && _dmTool.equipmentType.sysTypeItem != "openHarmony",
            // 支持批注
            isCommentFile: item.accessLimit & _dmApi.config.enums.datumAllowOpt.modify,
            // mupdf加载worker路径
            // muWorkerUrl: _dmTool.equipmentType.sysType == 'gc' ? "deskmedia://static/js/mupdfgc/worker.js" : (_dmTool.equipmentType.sysType == 'winqt' ? "deskmedia:///static/js/mupdfgc/worker.js" : "./static/js/mupdf/worker.js"),
            muWorkerUrl: _dmTool.equipmentType.sysType == 'gc' ? "deskmedia://static/js/mupdfgc/worker.js" : "./static/js/mupdf/worker.js",
            // muWorkerUrl: "./static/js/mupdf/worker.js",
            // 单页模式下启用翻页动画
            isSingleFlip: dm.filePageAnimation,//_dmTool.equipmentType.sysType == 'az',
        }, {
            // 关闭文件时，是否在协同，是否关闭协同
            toCloseShareCheck: function () {
                return new Promise(function (resolve, reject) {
                    // 不是自己协同的文件，不需要确认
                    if (_dmStore.share.get.syn.status && _dmStore.share.get.syn.fuid == item.fuid) {
                        reject();
                    }
                    else {
                        _dmStore.share.syn.hintQuitSynergy(function () {
                            resolve();
                        })
                    }
                });
            },
            /** 关闭文件或取消批注时，如果有批注内容，提示用户确认是否保存批注 */
            toSaveCommentCheck: function () {
                return new Promise(function (resolve, reject) {
                    // 被协同时，非单独查看
                    if (_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) {
                        resolve(false);
                    }
                    else {
                        _dmTool.alertBox.show({
                            type: "info",
                            txt: i18next.t("是否保存对文件的编辑？"),
                            btn: [{
                                t: "不保存",
                                style: "warning",
                                fun: function () {
                                    resolve(false);
                                }
                            }, {
                                t: "保存",
                                style: "default",
                                fun: function () {
                                    if (!dm.isOnline) {
                                        _dmTool.tip.show('处于离线模式，暂保存于终端，联网后会自动上传！');
                                        // return
                                    }
                                    resolve(true);
                                }
                            }],
                            isClose: true
                        });
                    }
                });
            },
            // 询问是否协同
            toShareCheck: function () {
                return new Promise(function (resolve, reject) {
                    _dmStore.share.syn.checkBox(item.fuid, _dmStore.file.FileEnum.MuPdf).then((args) => {
                        resolve(args);
                    });
                });
            },
            // 发送协同数据
            shareSendData: event.shareSendData,
            // 获取 书签状态
            getBook: function () {
                return new Promise(function (resolve, reject) {
                    if (state.pdfFolder.get(item.fuid)) {
                        // 查找打开的文件记录
                        var fileTemp = state.pdfFolder.get(item.fuid).temp;
                        if (fileTemp) {
                            resolve(fileTemp.data);
                        }
                        else {
                            resolve();
                        }
                    }
                    else {
                        resolve();
                    }
                })
            },
            /*设置 书签 */
            setBook: function (data, isPageMode) {
                return new Promise(function (resolve, reject) {
                    // 在存储的打开对列中查找文件记录
                    if (state.pdfFolder.get(item.fuid)) {
                        var fileTemp = state.pdfFolder.get(item.fuid).temp;
                        if (fileTemp) {
                            _dmTool.alertBox.show({
                                type: "info",
                                txt: i18next.t("您已标记书签，跳转至书签位置？"),
                                btn: [{
                                    t: "重新标记",
                                    style: "warning",
                                    fun: function () {
                                        state.pdfFolder.get(item.fuid).temp = {
                                            data: data,
                                            isPageMode: isPageMode
                                        };
                                        _dmTool.tip.show("书签已标记！");
                                        resolve(true);
                                    }
                                },
                                {
                                    t: "跳转",
                                    style: "default",
                                    fun: function () {
                                        // 跳转到指定页，并滚动到指定位置
                                        fileObj.pdfView.gotoPageAndScrollTo(fileTemp.data, true);
                                        resolve(true);
                                    }
                                }],
                                isClose: true,
                                onClose: function () {
                                    resolve(true);
                                }
                            });
                        }
                        else {
                            state.pdfFolder.get(item.fuid).temp = {
                                data: data,
                                isPageMode: isPageMode
                            };
                            _dmTool.tip.show("书签已标记！");
                            resolve(true);
                        }
                    }
                    else {
                        resolve(false);
                    }
                });
            },
            /*todo 调用接口保存批注 */
            toUpdataCommentData: function (data, fileId) {
                // 判断是否是进行中会议，是否可以请求接口
                // if (dm.getIsProgressMeeting(true)) {
                //     return false
                // }
                console.log("todo 调用接口需要保存的批注 ", data, fileId);
                _dmStore.file.searchFile(fileId, function (_item) {

                    // 是否在线，决定数据保存在本地还是提交
                    if (dm.isOnline) {
                        _item.saveComment(data).then((_data) => {
                            if (_data && _data.code == 0) {
                                _dmTool.tip.show("保存编辑成功");

                                // 保存文件进行记录日志
                                _dmApi.user.setUploadLog({
                                    "logEvent": _dmApi.config.enums.logEventType?.file,
                                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                                    "logTitle": "保存文件",
                                    "logMemo": _dmApi.user.nickname + "保存" + _item.title + "文件",
                                    "sourceModule": "MENU-FOLD",
                                })
                            } else {
                                // 保存文件进行记录日志
                                _dmApi.user.setUploadLog({
                                    "logEvent": _dmApi.config.enums.logEventType?.file,
                                    "logLevel": _dmApi.config.enums.logLevelType?.error,
                                    "logTitle": "保存文件失败",
                                    "logMemo": _dmApi.user.nickname + "保存" + _item.title + "文件失败",
                                    "sourceModule": "MENU-FOLD",
                                })
                            }
                            // console.log("保存批注：", _data)
                        });
                    }
                    else {
                        console.log("需要离线存储的文件批注数据", data, fileId);
                        // 存储离线状态下的文件批注数据，待联网后提交
                        _dmStore.tempStorage.addOfflineFileCommentData(fileId, data);
                    }
                })
            },
            // 是否可以保存文件
            isSavedFile: function (fileId, callBack) {
                _dmStore.file.searchFile(fileId, function (_item) {
                    if (!_item) {
                        _dmTool.tip.show("不是最新文件，请关闭重新保存！");
                        return
                    }

                    if (_item.downloadStatus == "croping") {
                        _dmTool.tip.show("文件处理中，暂不支持保存！");
                        return
                    }

                    if (_item.originalFileIsDownload == "openOriginalFile") {
                        _dmTool.tip.show("等待下载，暂不支持保存！");
                        return
                    }

                    if (callBack) {
                        callBack();
                    }
                }, true)
            },
            /*切换显示模式 */
            triggerChangeView: function (_isSingle) {
                // 切换模式时，如果被协同中，单页情况下，不显示部分按钮
                if (_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) {
                    // 是否为单页模式
                    if (_isSingle) {
                        // 隐藏可能触发翻页的按钮
                        fileObj.isShowSingleBtn(false);
                    }
                    else {
                        // 显示可能触发翻页的按钮
                        fileObj.isShowSingleBtn(true);
                    }
                }
            },
        })

        /** 加载完成 */
        fileObj.on("onload", function () {

            // 文档类格式支持跟随平板旋转，通过监听dom变化实现旋转的开关控制 在普通平板中可用，openharmony平板中暂不支持
            if (["doc", "docx", "pdf", "wps", "ofd"].indexOf(item.ext) >= 0 && _dmApi.node.nodeType == dm.sysEnum.nodeType.pad && (_dmTool.equipmentType.sysType == "az" || (_dmTool.equipmentType.sysType == "harmony" && _dmTool.equipmentType.sysTypeItem != "openHarmony"))) {
                $("#fileId" + item.fuid).addClass("allowRotation").find(".rotatTip").addClass("active");
                setTimeout(() => {
                    $("#fileId" + item.fuid + ".allowRotation .rotatTip").removeClass("active");
                }, 2500);
            }

            /** 加载被协同的数据 */
            if (item.beShareData) {
                fileObj.getShare(item.beShareData);
                _dmStore.share.get.syn.isSingle = false;
                _dmStore.share.shareTipUi();
            }
            else {
                //主动打开且为单页模式
                if (fileObj.isPageMode) {
                    fileObj.pdfView.changeView(fileObj.isPageMode);
                }
            }
            // 查找之前文件关闭时的临时定位，还原到之前关闭前查看的位置
            // if ((!_dmStore.share.get.syn.status || (_dmStore.share.get.syn.status && _dmStore.share.get.syn.isSingle)) && state.pdfFolder.get(item.fuid)) {
            //     var fileTemp = state.pdfFolder.get(item.fuid).temp;
            //     if (fileTemp) {
            //         fileObj.pdfView.gotoPageAndScrollTo(fileTemp.data);
            //     }
            // }
            state.pdfFolder.get(item.fuid).mupdfObj = fileObj;
        })

        /**
         * 关闭时,返回当前定位书签
         * @param {*} data 定位数据
         * @param {*} _fuid 文件id_用户id
         * @param {*} isPageMode 是否为单页查看模式
         */
        fileObj.on("close", function (arg) {
            var data = arg.data;
            var _fuid = arg.fuid;
            var isPageMode = arg.isPageMode;

            /** 关闭水印，用户、日期、显示透明度 */
            _dmTool.watermark.hide();
            // 返回本地
            if (_dmStore.share.get.syn.status) {
                _dmStore.share.get.syn.isSingle = true;
                _dmStore.share.shareTipUi();
            }

            // 存储文件当前查看状态，用于二次打开时定位用
            if (state.pdfFolder.get(_fuid)) {
                state.pdfFolder.get(_fuid).temp = {
                    data: data,
                    isPageMode: isPageMode
                };
                // if (dm.isOnline) {
                //     _dmTool.tip.show("书签已更新！");
                // }
            }

            /** 从打开记录中移除 */
            _dmStore.file.historyFileList.forEach(function (_item, _index) {
                if (_fuid == _item.fuid) {
                    _dmStore.file.historyFileList.splice(_index, 1);
                    /** 刷新任务栏文件状态 */
                    _dmStore.file.refreshBarFile();
                }
            })


            // 删除解密文件
            _dmStore.decrypt.delDecryptFile(item);

            let fileArrT = _fuid.split("_");
            _dmStore.file.searchFile(fileArrT[0], function (_item) {
                // 关闭文件进行记录日志
                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.file,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "关闭文件",
                    "logMemo": _dmApi.user.nickname + "关闭" + _item.title + "文件",
                    "sourceModule": "MENU-FOLD",
                })
            })
            // 顶部菜单 固定显示
            _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.barShow.value, true);
        })

        /** 监听关闭 */
        fileObj.on("back", function (_fuid) {

            /** 关闭水印，用户、日期、显示透明度 */
            _dmTool.watermark.hide();

            /** 从打开记录中移除 */
            _dmStore.file.historyFileList.forEach(function (_item, _index) {
                if (_fuid == _item.fuid) {
                    _item.active = false;
                }
            })
            /** 刷新任务栏文件状态 */
            _dmStore.file.refreshBarFile();

            // 顶部菜单 固定显示
            _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.barShow.value, true);
        })

        /** 消息提示 */
        fileObj.on("newTip", function (_txt) {
            _dmTool.tip.show(_txt);
        })

        // 打开资料文件夹
        fileObj.on("openFold", function () {
            dm.showModule("YTWJB");
        })

        // H5演示
        fileObj.on("setH5File", function (args) {
            var fileId = args.id;
            var nowPage = args.pageNum;
            _dmStore.file.searchFile(fileId, function (item) {
                _dmStore.h5.open({
                    id: item.id,
                    fuid: item.fuid,
                    // url: "/static/temp/file/e036db9fa4e945a7b6195ed3a7ca870f_html/e036db9fa4e945a7b6195ed3a7ca870f.html"
                    // url: "/static/temp/file/ff241414b13442339d51814eb6ca6418_html/ff241414b13442339d51814eb6ca6418.html"
                    // url: "/static/temp/file/b44576bb4b9a4672931ed66721859508_html/b44576bb4b9a4672931ed66721859508.html"
                    url: item.url.htmlPath
                }, function () {
                    _dmStore.h5.h5DemoObj.gotoPage(nowPage);
                });


                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.file,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "查看文件",
                    "logMemo": _dmApi.user.nickname + "以h5方式打开" + item.title + "文件",
                    "sourceModule": "MENU-FOLD",
                })
            })
        })

        // 打开原文件
        fileObj.on("setOrFile", function (fileId) {
            if ((_dmTool.equipmentType.sysType == 'gc' || _dmTool.equipmentType.sysType == 'winqt' || _dmTool.equipmentType.sysType == 'win') && dm.isInClient) {
                _dmTool.loadTip.show(i18next.t("加载中！"));
            }
            _dmStore.file.searchFile(fileId, function (_fItem) {
                if (!_fItem || fileId != _fItem.id) {
                    _dmTool.tip.show("不是最新文件，请关闭重新查看！");
                    _dmTool.loadTip.hide();
                    return
                }
                if (_fItem.originalFileIsDownload == "openOriginalFile") {
                    _dmTool.tip.show("等待下载，暂不支持查看！");
                    _dmTool.loadTip.hide();
                    return
                }

                // 打开文件进行记录日志
                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.file,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "查看文件",
                    "logMemo": _dmApi.user.nickname + "以原文件方式打开" + _fItem.title + "文件",
                    "sourceModule": "MENU-FOLD",
                })

                _dmClient.set.openFile(fileId)
            }, true)
        })

        return fileObj;

    }
}


$(function () {

    /** 输出对象集合 */
    dm.addModule(state).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmStore = objectArg.dmStore;
        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
    })

})

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;