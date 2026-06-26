let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;
import _ from 'lodash';

// 选择关闭文件
const closeFileBox = require("./components/closefilebox/main.js").default;

/** 存储数据 */
const state = {

    // 是否使用mupdf，否为pdfjs
    isMuPdf: true,

    /** 每个人进入系统时都会获取一个随机颜色做为默认的数据 */
    postilColor: null,

    /** 打开过的文件集合（包含fileView的集合文件）*/
    historyFileList: [
        // {
        //     id: id,
        //     txt: "",
        //     ext: ext,
        //     fuid: fuid // 文件id_用户id
        //     active:false //是否为当前显示
        // }
    ],

    /** 文件格式 */
    fileExt: {
        /** 图片格式 */
        imgExt: "jpg,jpeg,png,gif,bmp,dwg",
        /** 视频格式 */
        mp4Ext: "mp4",
        /** 办公文件 */
        docExt: "doc,docx,ppt,pptx,pdf,wps,ofd,dps",
        /** 表格 */
        excelExt: "xls,xlsx,et"
    },
    /** 文件类型 */
    FileEnum: {
        /**文件 mupdf */
        MuPdf: 1,
        /**xlsx */
        Xlsx: 2,
        /**图片 */
        Img: 4,
        /**白板 */
        Blank: 8,
        /** pdfJS iframe */
        Pdf: 16,
        /** 视频 */
        Video: 32,
        /** h5 */
        H5: 64,
    },

    // 是否手动关闭当前文件下载进度框  false为手动关闭
    isManualClose: true,
    // 删除文件的id
    delIdArray: [],
    // 批注可选配置属性
    penConfig: {
        // 笔触颜色
        colors: [
            { text: '黑色', color: '#3A3A3A' },
            { text: '梅红色', color: '#FF00FF' },
            { text: '鲜绿色', color: '#00FF00' },
            { text: '深蓝色', color: '#0000FF' },
            { text: '黄色', color: '#FFFF00' },
            { text: '淡蓝色', color: '#0099FF' },
            { text: '紫色', color: '#9900FF' },
            { text: '橘黄色', color: '#FF9900' }
        ],
        // 笔触粗细
        pensizes: [2, 4, 6, 8, 10, 12, 14],
        // 字体
        textType: ['微软雅黑', '宋体', '楷体', '仿宋'],
        // 字号
        textSize: ['20', '18', '16', '14', '12'],
    },
    /*批注工具枚举*/
    toolsEnum: {
        /**笔 */
        Pen: "Pencil",
        /**清除 */
        Eraser: "Eraser",
        /**选择 */
        Select: "Select",
        /**文本 */
        Text: "Textbox",
        /*激光笔*/
        LaserPen: "Laserpen",
        /*矩形*/
        Rectangle: "Rectangle",
        /*圆形*/
        Ellipse: "Ellipse",
        /**直线 */
        Line: "Line",
        /*双指删除*/
        Delete: "Delete"
    },
    /**分享类型 */
    STEnum: {
        NULL: 0,
        /**开始分享 */
        OpenShare: 1,
        /**关闭分享 */
        CloseShare: 2,
        /**开启批注 */
        OpenComment: 3,
        /**开启批注 */
        CloseComment: 4,
        /**清除批注 */
        Comment_Clear: 5,
        /**批注 */
        COMMENT: 6,
        /**滚动 */
        SCROLL_PAGE: 7,
        /**保存页面批注**/
        SaveComment: 8,
        /**取消保存页面批注*/
        Comment_CancelSave: 9,
        /*已绘制对象移动*/
        Comment_Move: 10,
        /**上下步 显示隐藏对应批注*/
        Comment_Step: 11,
        /*删除双指操作对象*/
        Comment_Delete: 13,
        /*滚动模式切换*/
        SCROLL_MODEL: 14,
        /*控制模式切换*/
        control_MODEL: 15,
        /** 跳页 */
        Goto_PageNum: 16,
        /** 单页/连页切换 */
        ViewMode: 17,
        /** 旋转 */
        Rotate_Page: 18
    },

    /** 下载文件类型枚举 */
    downloadFileEnum: {
        // 未知
        unknown: 0,
        // 源文件
        sourceFile: 1,
        // 转pdf文件
        pdfFile: 2,
        // 切图文件
        diagramFile: 3,
        // html文件（pptx/xlsx）
        htmlFile: 4,
        // dzi文件
        dziFile: 5,
    },
    // 监听文件状态观察器
    observerStatus: null,
}

window.STEnum = state.STEnum;
window.toolsEnum = state.toolsEnum;

/** 业务 接口调用、方法等 */
const logic = {
    /** 收到协同命令后 */
    getShareFun: function (_data, userIdFrom, callback) {
        if (userIdFrom != _dmApi.user.id && _dmStore.login.judgeSeat && _dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen || (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen && _dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1)) {
            switch (_data.data.type) {

                /** 开始协同 */
                case STEnum.OpenShare:
                    var fuid = _data.page.datum + "_" + _data.sender.user;

                    /** 通过文件id，返回文件对象 */
                    logic.searchFile(_data.page.datum, function (item) {
                        if (item) {

                            /** 进入协同 */
                            var inShareFun = function () {
                                // 判断是否可以打开文件
                                logic.getFileIsOpen(item, function () {
                                    // 如果当前是大屏，结束播放信号
                                    _dmStore.share.sameBigScreen.stop();

                                    // 隐藏其他文件
                                    logic.hideAllFile();

                                    /** 打开文件 */
                                    logic.openWebFile({
                                        id: item.id,
                                        title: item.title,
                                        ext: item.ext,
                                        fuid: fuid,
                                        beShareData: _data
                                    })
                                })

                            };
                            /** 是否为主动问后的协同,不用确认 并且是大屏 */
                            if (_data.data.ask || !_dmStore.share.get.syn.isSingle || !_dmStore.share.beSynCheckBox || _dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                                inShareFun();
                            }
                            else {
                                /** 已存在，不用再次提示 */
                                if (!_dmStore.share.get.syn.isCheck) {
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
                                        /** 提示是否查看协同文件 */
                                        _dmTool.alertBox.show({
                                            type: "info",
                                            txt: _data.sender.name + i18next.t("发起文件协同,是否查看？"),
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
                                    }
                                    else {
                                        lookShareView();
                                    }
                                }
                            }
                        }
                        else {
                            // 无权查看该文件，单独业务处理，访问接口，在线看
                        }
                    },true)
                    break;

                /** 关闭协同 */
                case STEnum.CloseShare:
                    if (userIdFrom == _dmStore.share.get.syn.userId) {

                        _dmTool.alertBox.hide({ id: "progressBar" });

                        // 如果当前是大屏，开始播放信号
                        _dmStore.share.sameBigScreen.play();

                        if (state.isMuPdf) {
                            _dmStore.mupdf.synFile?.getShare(_data);

                            // 清除文件存储对象
                            dm.getModule("WJCK").then((moudleObj) => {
                                // 销毁文件对象 
                                moudleObj.pdfFolder.get(_data.page.fuid).mupdfObj?.close();
                                // 清空对象存储 
                                moudleObj.pdfFolder.delete(_data.page.fuid);
                            })
                        }
                        else {
                            /** 协同文件显示并且是被协同 */
                            if (_dmStore.share.get.syn.status) {
                                if (_dmStore.pdf.synFileIframe && _dmStore.pdf.synFileIframe.contentWindow) {
                                    _dmStore.pdf.synFileIframe.contentWindow.dmPdf.getShareData(_data);
                                }
                                setTimeout(function () {
                                    // 销毁iframeDOM清除缓存
                                    // 设置iframe的src为空字符串来清除内容
                                    _dmStore.pdf.synFileIframe.src = '';
                                    // 然后移除iframe元素
                                    _dmStore.pdf.synFileIframe.parentNode.removeChild(_dmStore.pdf.synFileIframe);
                                }, 300)
                            }
                        }
                        /** 隐藏所有文件 */
                        logic.hideAllFile();

                        _dmTool.tip.show("发起人取消了协同")
                        // 顶部菜单 固定显示
                        _dmTool.topMenu.topMenuShowStyle(_dmTool.topMenu.enum.barShow.value, true);
                    }
                    break;

                default:
                    if (state.isMuPdf) {
                        _dmStore.mupdf.synFile?.getShare(_data);
                    }
                    else {
                        if (_dmStore.pdf.synFileIframe && _dmStore.pdf.synFileIframe.contentWindow) {
                            _dmStore.pdf.synFileIframe.contentWindow.dmPdf.getShareData(_data);
                        }
                    }
                    break;

            }
        }
        /** 记录开启协同 */
        if (_data.data.type == STEnum.OpenShare && _dmStore.login.judgeSeat) {
            if (userIdFrom != _dmApi.user.id) {
                _dmStore.share.syn.play({
                    userId: userIdFrom,
                    fuid: _data.page.datum + "_" + _data.sender.user,
                    synControl: _data.data.command.synType,
                    fType: state.isMuPdf ? state.FileEnum.MuPdf : state.FileEnum.Pdf
                })
            }
        }
        /** 记录关闭协同 */
        else if (_data.data.type == STEnum.CloseShare) {
            if (userIdFrom != _dmApi.user.id) {
                _dmStore.share.syn.stop();
            }
        }
        // 切换控制模式，主持、讨论
        else if (_data.data.type == STEnum.control_MODEL) {
            if (userIdFrom != _dmApi.user.id) {
                _dmStore.share.syn.beSynModel(_data.data.command.synType);
            }
        }
        /** 批注且为讨论模式下记录批注人及颜色 */
        else if (_data.data.type == STEnum.COMMENT && ((_dmStore.share.get.syn.status && !_dmStore.share.get.syn.synControl) || _dmStore.share.set.syn.status)) {
            // console.log("讨论下人员批注，记录批注人员")
        }
    },

    /** 在不知道文件 判断文件的打开方式 */
    checkFileOpenFun: function (args) {
        var topicid = args.topicid;
        var fid = args.id;
        var fext = args.ext;

        // 检查文件下载状态
        var checkFileDownLoadStatus = function (_fid) {
            return new Promise((res, rej) => {
                /** 判断文件是否在下载中 */
                logic.searchFile(_fid, function (_fItem) {
                    // 已下载
                    if (_fItem.downloadStatus == "loadend") {
                        res(_fItem);
                    }
                    // 下载中
                    else if (_fItem.downloadStatus == "loading") {
                        _dmTool.tipInfo.show("info", i18next.t("该文件正在下载中，请稍等！"));
                    }
                    // 切图中
                    else if (_fItem.downloadStatus == "croping") {
                        _dmTool.tipInfo.show("info", i18next.t("该文件正在处理中，请稍等！"));
                    }
                    // 未下载
                    else if (_fItem.downloadStatus == "noload") {
                        // 提前下载单个文件
                        _dmStore.downfile.priorityDownOfflineFile(fid);
                        _dmTool.tip.show("文件下载中，请稍后...");
                        // _dmTool.alertBox.show({
                        //     type: "info",
                        //     txt: "该文件未下载，确认打开文件？将先下载该文件！",
                        //     btn: [{
                        //         t: "确认",
                        //         style: "default",
                        //         fun: function () {
                        //             // 提前下载单个文件
                        //             _dmStore.downfile.priorityDownOfflineFile(fid);
                        //         }
                        //     }],
                        //     isClose: true
                        // });
                    }
                    // 状态异常
                    else {
                        _dmTool.tipInfo.show("warning", i18next.t("该文件状态异常！"));
                    }
                })
            })
        };

        /** 验证格式，通过不同打开方式打开文件 */
        if (state.fileExt.docExt.indexOf(fext) >= 0 || state.fileExt.excelExt.indexOf(fext) >= 0) {

            /** 判断是否在客户端中 客户端是来获取储存在客户端地址的文件 网页是直接获取在线地址 因为跨域问题 现在网页用的是本地 */
            if (dm.isInClient) {
                // 判断文件是否已下载完成 
                checkFileDownLoadStatus(fid).then(async (_fItem) => {
                    /** 判断是否为xlsx文件 */
                    if (fext == "xlsx" || fext == "xls" || fext == "et") {

                        logic.hideAllFile();
                        // 验证解密及等待解密
                        await _dmStore.decrypt.checkDecryptFile(_fItem);

                        if (_fItem.supportMode.h5) {
                            /** 处理后台给予的地址 */
                            var getUrl = function (urls) {
                                var url = urls;
                                url.splice(url.length - 1, 1, "html");
                                url = url.join(".")
    
                                var childUrl = urls;
                                childUrl[childUrl.length - 2] = childUrl[childUrl.length - 2] + "_files/sheet001.htm"
                                childUrl.splice(childUrl.length - 1, 1)
                                childUrl = childUrl.join(".")
    
                                var param = []
                                param.url = url
                                param.childUrl = childUrl
    
                                return param
                            };
    
                            // 加载完成
                            var param = getUrl(_fItem.url.htmlPath.split('.'));
                            /** 打开xlsx文件页面 */
                            dm.showModule("XLSX");
                            _dmStore.xlsx.openxlsxFile(param.url, param.childUrl, fid,null,_fItem.title);
                        } else if(_fItem.supportMode.source){
                            logic.setOriginalFileOpen(_fItem);
                        } else{
                            _dmTool.tip.show("文件不支持打开！");
                        }

                    } else {
                        logic.openWebFile(args);
                    }
                })
            } else {

                /** 判断是否为xlsx文件 */
                if (fext == "xlsx" || fext == "xls" || fext == "et") {

                    logic.searchFile(fid, function (_fItem) {
                        logic.hideAllFile();
                        
                        if (_fItem.supportMode.h5) {
                            /** 处理后台给予的地址 */
                            var getUrl = function (urls) {
                                var url = urls;
                                url.splice(url.length - 1, 1, "html");
                                url = url.join(".")
    
                                var childUrl = urls;
                                childUrl[childUrl.length - 2] = childUrl[childUrl.length - 2] + "_files/sheet001.htm"
                                childUrl.splice(childUrl.length - 1, 1)
                                childUrl = childUrl.join(".")
    
                                var param = []
                                param.url = url
                                param.childUrl = childUrl
    
                                return param
                            };
                            // 加载完成
                            var param = getUrl(_fItem.url.htmlPath.split('.'));
                            /** 打开xlsx文件页面 */
                            dm.showModule("XLSX");
                            _dmStore.xlsx.openxlsxFile(param.url, param.childUrl, fid,null,_fItem.title);
    
                        
                        } else if(_fItem.supportMode.source){
                            logic.setOriginalFileOpen(_fItem);
                        } else{
                            _dmTool.tip.show("文件不支持打开！");
                        }
                    })


                    // /** 打开xlsx文件页面 */
                    // dm.showModule("XLSX");
                    // /** 加载xlsx文件 */
                    // _dmStore.xlsx.openxlsxFile(
                    //     "../../static/temp/file/file/xlsx/c2aa073562274e92a29678f36a61189c.html",
                    //     "c2aa073562274e92a29678f36a61189c_files/sheet001.htm",
                    //     fid
                    // );
                } else {

                    logic.openWebFile(args);
                }
            }

        }
        else if (state.fileExt.imgExt.indexOf(fext) >= 0) {

            logic.hideAllFile();

            if (dm.isInClient) {
                // 判断文件是否已下载完成 
                checkFileDownLoadStatus(fid).then((_fItem) => {
                    _dmStore.img.init(topicid, fid);
                })
            } else {
                _dmStore.img.init(topicid, fid);
            }

        }
        else {

            logic.hideAllFile();

            /** 判断是否在客户端中 */
            if (dm.isInClient) {
                // 并且不为安卓
                // if (_dmTool.equipmentType.sysType == 'az') {
                logic.searchFile(fid, function (_fItem) {
                    // 判断文件是否已下载完成 
                    checkFileDownLoadStatus(fid).then(async () => {

                        // 验证解密及等待解密
                        await _dmStore.decrypt.checkDecryptFile(_fItem);

                        // 是否使用客户端播放
                        if (_dmStore.video.useAppPlay) {
                            _dmClient.set.openVideo(_fItem.url.real, _fItem.title);
                            // 在同屏时，发起视频协同
                            if (_dmStore.share.set.same.status) {
                                setTimeout(function () { 
                                    _dmStore.video.setShareFun().open(_fItem.id);
                                }, 3000);
                            }
                        }
                        else {
                            dm.showModule("SPBF", {
                                id: _fItem.id,
                                title: _fItem.title,
                                url: _fItem.url.real,
                                item: _fItem
                            });
                        }
                    })
                });
                // }
                // else {
                //     // 判断文件是否已下载完成 
                //     checkFileDownLoadStatus(fid).then(() => {
                //         /** 视频原文件打开 */
                //         if (_dmTool.equipmentType.sysType != 'gc' || _dmTool.equipmentType.sysType != 'winqt') {
                //             _dmClient.set.openFile(fid, false, false, false)
                //         }
                //         else {
                //             _dmClient.set.wiOpenMovie(fid, false, false, false)
                //         }
                //     })
                // }
            } else {
                logic.searchFile(fid, function (_fItem) {
                    dm.showModule("SPBF", {
                        id: _fItem.id,
                        title: _fItem.title,
                        url: _fItem.url.real,
                        item: _fItem
                    });
                })
            }
        }
    },

    /** 通过文件id，查找对应的文件对象 */
    searchFile: function (fid, callback, isHaveFile) {
        // 在会议议题下面找文件
        var topicDatumFun = function () {
            return new Promise((res, rej) => {
                var itemF = false;
                if (!_dmStore.meeting.nowmeeting.topics) {
                    res(itemF);
                    return
                }
                _dmStore.meeting.nowmeeting.topics.forEach(function (item, index) {
                    if (item.datums && item.datums.length > 0) {
                        item.datums.forEach(function (_item, index) {
                            let flag = false;
                            switch (_dmApi.node.nodeType) {
                                case dm.sysEnum.nodeType.bigScreen:
                                    if (_item.id == fid) {
                                        flag = true;
                                    }
                                    break;

                                default:
                                    if (_item.id == fid || _item.updateSourceId == fid) {
                                        flag = true;
                                    }
                                    break;
                            }
                            if (flag) {
                                itemF = _item;
                                let filePath = "/" + _dmStore.meeting.nowmeeting.id + "/" + item.id + "/" + itemF.id + "/";
                                if (!itemF.supportMode) {
                                    let _supportMode = logic.fileMethod(itemF);
                                    itemF.supportMode = _supportMode;
                                }

                                itemF = logic.setAssembleUrl(itemF, filePath);
                            }
                        })
                    }
                })
                res(itemF);
            })
        }

        // 没有查到对应文件 去查找历史批注中的电子白板图片
        var whiteBoardFun = function () {
            return new Promise((res, rej) => {
                var itemF = false;
                let filePath = "";
                // 电子白板图片
                _dmApi.user.whiteBoardImgList.map((item) => {
                    if (item.id == fid) {
                        itemF = item;
                        filePath = "/" + _dmStore.meeting.nowmeeting.id + "/" + _dmStore.topic.nowTopic.id + "/" + item.id + "/";

                        let _supportMode = logic.fileMethod(itemF);
                        itemF.supportMode = _supportMode;
                        itemF = logic.setAssembleUrl(itemF, filePath);
                    }
                })
                // 大图批注图片
                _dmApi.user.bigImgList.map((item) => {
                    if (item.id == fid) {
                        itemF = item;
                        filePath = "/" + _dmStore.meeting.nowmeeting.id + "/" + _dmStore.topic.nowTopic.id + "/" + item.id + "/";

                        let _supportMode = logic.fileMethod(itemF);
                        itemF.supportMode = _supportMode;
                        itemF = logic.setAssembleUrl(itemF, filePath);
                    }
                })

                res(itemF);
            })
        }

        // 议题文件中没有去个人中心批注文件查找
        var userDatumFun = function () {
            return new Promise((res, rej) => {
                if (_dmStore.userFileList) {
                    return _dmApi.user.getDatumList({ meetingId: _dmStore.userFileList.getFilesState().datumMeetingId, topicId: _dmStore.userFileList.getFilesState().datumTopicId }).then((_result) => {
                        var itemF = false;
                        if (_result) {
                            _result.forEach(function (_item, index) {
                                if (_item.id == fid) {
                                    itemF = _item;
                                }
                            });

                            if (itemF) {
                                let _supportMode = logic.fileMethod(itemF);
                                itemF.supportMode = _supportMode;

                                let filePath = "/" + _dmStore.userFileList.getFilesState().datumMeetingId + "/" + _dmStore.userFileList.getFilesState().datumTopicId + "/" + itemF.id + "/";
                                itemF = logic.setAssembleUrl(itemF, filePath);

                                _dmApi.user.infoFileList.map((item) => {
                                    if (item.meetingDatumId == fid) {
                                        itemF.getPages = item.getPages;
                                        itemF.downloadStatus = item.downloadStatus ? item.downloadStatus : 'noload';
                                    }
                                });
                            }
                        }

                        res(itemF);
                    })
                } else {
                    res(false);
                }
            })
        }

        if (callback) {
            // 查找文件
            topicDatumFun().then((topicDatum) => {
                if (!topicDatum) {
                    whiteBoardFun().then((whiteBoard) => {
                        if (!whiteBoard) {
                            userDatumFun().then((userDatum) => {
                                if (userDatum) {
                                    callback(userDatum);
                                }
                                else {
                                    if (_dmStore.meeting.nowmeeting.id) {
                                        // 无文件额外处理
                                        if (isHaveFile) {
                                            callback(false);
                                        } else {
                                            // _dmTool.tip.show("该文件不存在！");
                                        }
                                    }
                                }
                            });
                        }
                        else {
                            callback(whiteBoard);
                        }
                    })
                }
                else {
                    callback(topicDatum);
                }
            })
        }
        else {
            console.log("文件查找没有回调,使用不正确!")
        }
    },

    // 组装文件下载路径
    setAssembleUrl(itemF, filePath) {
        if (dm.isInClient) {

            let fileRealArr = itemF.realPath.split("/");
            let filePdfArr = itemF.pdfPath.split("/");
            let fileCropArr = itemF.pagesZipPath.split("/");
            let fileHtmlArr = itemF.htmlPath.split("/");
            let fileDziArr = itemF.dziPath.split("/");

            // {
            //     if (itemF.supportMode.crop) {
            //         var checkImgObj = new Image();
            //         var imgUrlSplit = _fItem.pages[0].initImgPath.split("/");
            //         checkImgObj.src = dm.clientPath + filePath + "OriginalFigure/" + imgUrlSplit[imgUrlSplit.length - 1];
            //         checkImgObj.onload = function () { }
            //         checkImgObj.onerror = function () {
            //             itemF.supportMode.crop = false;
            //         }
            //     }
            // }

            let fileTitle = logic.setReplaceFileTitle(itemF.title);
            // 客户端 路径重构
            itemF.url = {
                // 原文件路径 图片
                real: (itemF.fileIsEncry? dm.clientPath : dm.clientPathData.path) + filePath + fileTitle,//realPath
                // pdf文件路径
                pdfPath: itemF.supportMode.pdf ? (dm.clientPath + filePath + filePdfArr[filePdfArr.length - 2] + ".pdf") : "",//pdfPath
                // 切图文件路径
                cropPath: itemF.supportMode.crop ? (dm.clientPath + filePath + "OriginalFigure/") : "",//pagesZipPath
                // 文件包路径 h5(pptx、xlsx)
                htmlPath: itemF.supportMode.h5 ? (dm.clientPath + filePath + fileHtmlArr[fileHtmlArr.length - 2] + ".html") : "",//htmlPath
                // 文件包路径 大图dzi
                dziPath: itemF.supportMode.dzi ? (dm.clientPath + filePath + fileDziArr[fileDziArr.length - 2] + ".dzi") : "",

                // 文件包路径 大图dzi,h5(pptx、xlsx)，用于检查文件是否下载用
                file: _dmTool.equipmentType.sysType == 'az' ? (filePath + fileTitle) : (dm.clientPath + filePath + fileTitle),
            }
        }
        else {

            let fileHtml = itemF.htmlPath.replace("_html.zip", ".html");
            let fileDzi = itemF.dziPath.replace("_dzi.zip", ".dzi");
            // 客户端 路径重构
            itemF.url = {
                // 原文件路径 图片
                real: dmRootPath.rootPath + itemF.initPath,
                // pdf文件路径
                pdfPath: itemF.supportMode.pdf ? (dmRootPath.rootPath + itemF.pdfPath) : "",
                // 切图文件路径
                cropPath: "",
                // 文件包路径 h5(pptx、xlsx)
                htmlPath: itemF.supportMode.h5 ? (dmRootPath.rootPath + fileHtml) : "",//htmlPath
                // 文件包路径 大图dzi
                dziPath: itemF.supportMode.dzi ? (dmRootPath.rootPath + fileDzi) : "",
            }
        }


        return itemF;
    },
    // 文件标题符号更改，防止客户端文件名称不支持
    setReplaceFileTitle(title) {
        // 由后方替代前方
        let replacements = {
            '(': '（',
            ')': '）',
            '+': '_'
        };

        for (let [target, replacement] of Object.entries(replacements)) {
            title = title.split(target).join(replacement);
        }
        return title
    },
    // 验证文件可支持打开的方式
    fileMethod: function (_fileItem) {
        var supportMode = {
            crop: false,            // 支持切图查看
            pdf: false,             // 支持pdf查看
            h5: false,              // html查看
            dzi: false,             // 支持大图查看

            source: false,          // 支持原文件查看
            online: false,          // 支持在线online查看
            play: false,            // 支持演示模式
            single: false,          // 是否单页查看
        }

        // 判断文件支持的方式
        {
            // 转图片
            if ((_fileItem.processResult & dm.sysEnum.fileProcessMethod.CONVERT_SLICING) == dm.sysEnum.fileProcessMethod.CONVERT_SLICING) {
                supportMode.crop = true;
            }
            // 转PDF
            if ((_fileItem.processResult & dm.sysEnum.fileProcessMethod.CONVERT_PDF) == dm.sysEnum.fileProcessMethod.CONVERT_PDF) {
                supportMode.pdf = true;
            }
            // 转HTML
            if ((_fileItem.processResult & dm.sysEnum.fileProcessMethod.CONVERT_HTML) == dm.sysEnum.fileProcessMethod.CONVERT_HTML) {
                supportMode.h5 = true;
            }
            // 转小图
            if ((_fileItem.processResult & dm.sysEnum.fileProcessMethod.CONVERT_SMALL_PICTURE) == dm.sysEnum.fileProcessMethod.CONVERT_SMALL_PICTURE) {
                supportMode.dzi = true;
            }

            // 原文件查看方式
            if (_fileItem.sourceViewMethod == dm.sysEnum.sourceViewMethodEnum.CLOSE) {
                // 无源文件 
            }
            else if (_fileItem.sourceViewMethod == dm.sysEnum.sourceViewMethodEnum.LOCAL_OPEN) {
                // 本地查看
                supportMode.source = true;
            }
            else if (_fileItem.sourceViewMethod == dm.sysEnum.sourceViewMethodEnum.ONLINE_OPEN) {
                // 在线查看
                supportMode.online = true;
            }

            // 是否开启演示模式
            if (_fileItem.demonstrateMode == dm.sysEnum.demonstrateMethodEnum.open_model) {
                supportMode.play = true;
            }

            // 文件翻页方式，是否为连续翻页
            if (_fileItem.pageTurnMethod == dm.sysEnum.pageTurnMethodEnum.SIGNLE_PAGE) {
                supportMode.single = true;
            }

            // 开启高等级系统，pad端去除原文件按钮
            if (_dmTool.equipmentType.sysType == 'pad' && _dmApi.config.system.SYSTEM_LEVEL_SWITCH) {
                item.supportMode.source = false;
                item.supportMode.online = false;
            }
        }
        return supportMode;
    },
    // 个人中心下载文件
    userDownloadFile(itemF) {
        if (itemF.id) {
            /** 离线文件信息 */
            var offlineFileDataArray = [];

            var fileId = itemF.id;
            let saveDir = "/" + _dmStore.userFileList.getFilesState().datumMeetingId + "/" + _dmStore.userFileList.getFilesState().datumTopicId + "/" + itemF.id + "/";
            var fileIsEncry = dm.isEncrypt;
            var timestamp = itemF.updateTime;
            var fileName = logic.setReplaceFileTitle(itemF.title);
            var fileUrl = dmRootPath.rootPath + itemF.realPath;
            var downloadFileEnum = state.downloadFileEnum;
            // 组装文件包
            var fileAddrs = [{
                // 下载地址
                url: fileUrl,
                // 下载后文件保存名称
                name: fileName,
                // 文件时间戳，在本地有该文件存在时来确定是否要重新下载
                timestamp: timestamp,
                // 文件是否需要解压，针对切图文件的ZIP包
                isDecompression: false,
                // 是否为源文件 
                fileType: downloadFileEnum.sourceFile
            }];

            // 是否有压缩包
            if (itemF.pagesZipPath != "") {
                fileAddrs.push({
                    url: dmRootPath.rootPath + itemF.pagesZipPath,
                    name: "",
                    timestamp: timestamp,
                    isDecompression: true,
                    fileType: downloadFileEnum.diagramFile
                })
            }
            if (itemF.htmlPath != "") {
                fileAddrs.push({
                    url: dmRootPath.rootPath + itemF.htmlPath,
                    name: "",
                    timestamp: timestamp,
                    isDecompression: true,
                    fileType: downloadFileEnum.htmlFile
                })
            }
            if (itemF.dziPath != "") {
                fileAddrs.push({
                    url: dmRootPath.rootPath + itemF.dziPath,
                    name: "",
                    timestamp: timestamp,
                    isDecompression: true,
                    fileType: downloadFileEnum.dziFile
                })
            }
            if (itemF.pdfPath != "") {
                fileAddrs.push({
                    url: dmRootPath.rootPath + itemF.pdfPath,
                    name: "",
                    timestamp: timestamp,
                    isDecompression: false,
                    fileType: downloadFileEnum.pdfFile
                })
            }

            offlineFileDataArray.push({
                //文件Id
                fileId: fileId,
                /** 保存的路径 - 可通过路径匹配清除客户端中的文件 */
                saveDir: saveDir,
                //文件是否加过密
                isEncryption: fileIsEncry,
                /** 下载文件信息 */
                fileAddrs: fileAddrs
            })
        }

        _dmStore.downfile.clientDownloadFile(offlineFileDataArray);
    },

    /** 以网页方式打开文件 */
    openWebFile: function (args) {
        var fid = args.id;
        var ftxt = args.title;
        var fext = args.ext;
        var fuid = args.fuid ? args.fuid : args.id + "_" + _dmApi.user.id;

        /** 判断是否已打开过，加入了任务栏列表 */
        var openFileStatus = false;
        var hisFile = state.historyFileList;
        if (hisFile.length) {
            for (var i = 0; i < hisFile.length; i++) {
                if (hisFile[i].fuid == fuid) {
                    openFileStatus = true;
                }
            }
        }

        /** 打开文件 */
        var addFileFun = function () {

            logic.hideAllFile();
            var uid = fuid.split("_")
            if (uid[1] && uid[1] == _dmApi.user.id) {
                /** 加入到任务栏列表 */
                state.historyFileList.push({
                    id: fid,
                    txt: ftxt,
                    ext: fext,
                    fuid: fuid,
                    active: true
                });
                logic.refreshBarFile();
            }
            // 判断如果是xlsx xls文件就在添加好任务栏后直接打开
            if (fext == "xlsx" || fext == "xls") {
            } else {
                /** 执行打开文件，显示DOM */
                logic.loadPageFun({
                    fuid: fuid,
                    beShareData: args.beShareData
                });
            }

        }

        /** 如果文件没有被打开，加入任务栏 */
        if (!openFileStatus) {
            var uid = fuid.split("_");
            if (hisFile.length >= _dmTool.taskbar.fileMax && (uid[1] && uid[1] == _dmApi.user.id)) {
                // 超出打开文件限制，提示先关闭文件
                // closeFileBox.show(state.historyFileList, function (ids) {
                //     logic.closeFile(ids);
                //     addFileFun();
                // })
                // 改为默认关闭第一个文件
                if(state.historyFileList.length>0){
                    let ids = [state.historyFileList[0].fuid]
                    logic.closeFile(ids);
                    addFileFun();
                }
            } else {
                addFileFun();
            }
        } else {

            logic.hideAllFile();

            /** 如果已经打开过，在任务栏列表中，不用重复加入任务栏，直接执行 */
            logic.loadPageFun({
                fuid: fuid,
                beShareData: args.beShareData
            });
        }
    },

    /** 加载父级容器，并进入打开前的准备 */
    loadPageFun: function (args) {

        /** 修改历史打开的文件记录状态 */
        state.historyFileList.forEach(function (item, index) {
            if (args.fuid == item.fuid) {
                item.active = true;
            }
        })
        logic.refreshBarFile();


        /** 通过文件ID查找文件集合 fuid文件id_用户id */
        let fileArrT = args.fuid.split("_");

        // 是否已打开了文件 
        var openFileView = document.getElementById("fileId" + args.fuid);
        if (openFileView) {
            if (state.isMuPdf) {
                $(openFileView).removeClass("hide");
            }
            else {
                $(openFileView).show();
            }

            return
        }

        logic.searchFile(fileArrT[0], function (item) {

            // 增加文件被协同数据
            item.beShareData = args.beShareData;
            item.fuid = args.fuid;

            /** 执行打开文件 除表格\视频\图片外 根据获取的客户端地址来打开pdf.js */

            // 暂时无视切图
            item.supportMode.crop = false;

            // 以切图方式打开
            if (item.supportMode.crop) {
                // 暂时未处理
            }
            // 以pdf方式打开
            else if (item.supportMode.pdf) {
                _dmTool.loadTip.show(i18next.t("加载中..."));

                let userId = _dmApi.user.id;
                if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                    userId = _dmStore.share.get.bigscreen.userId;
                }

                // 获取文件页数据
                item.getPages(userId).then(() => {
                    _dmTool.loadTip.hide();
                    // 加载页面容器
                    dm.showModule("WJCK");
                    if (state.isMuPdf) {
                        // 打开mupdf-文件
                        _dmStore.mupdf.open(item);
                    }
                    else {
                        // 打开pdfjs-文件
                        _dmStore.pdf.open(item);
                    }
                    // 打开文件进行记录日志
                    _dmApi.user.setUploadLog({
                        "logEvent": _dmApi.config.enums.logEventType?.file,
                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                        "logTitle": "查看文件",
                        "logMemo": _dmApi.user.nickname + "以pdf方式打开" + item.title + "文件",
                        "sourceModule": "MENU-FOLD",
                    })
                })
            }
            // 以h5方式打开
            else if (item.supportMode.h5 && item.supportMode.play) {
                _dmStore.h5.open({
                    id: item.id,
                    fuid: item.fuid,
                    // url: "/static/temp/file/e036db9fa4e945a7b6195ed3a7ca870f_html/e036db9fa4e945a7b6195ed3a7ca870f.html"
                    // url: "/static/temp/file/ff241414b13442339d51814eb6ca6418_html/ff241414b13442339d51814eb6ca6418.html"
                    // url: "/static/temp/file/b44576bb4b9a4672931ed66721859508_html/b44576bb4b9a4672931ed66721859508.html"
                    url: item.url.htmlPath
                }, function () {
                    // _dmStore.h5.h5DemoObj.gotoPage(12);
                });

                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.file,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "查看文件",
                    "logMemo": _dmApi.user.nickname + "以h5方式打开" + item.title + "文件",
                    "sourceModule": "MENU-FOLD",
                })
            }
            // 以源文件方式
            else if (item.supportMode.source) {
                logic.setOriginalFileOpen(item);
            }
            else {
                _dmTool.tip.show("文件不支持打开！");
            }
        })

        /** 显示水印，用户、日期、显示透明度 */
        if (dm.waterMark) {
            _dmTool.watermark.show(_dmApi.user.nickname, _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 7), 0.06);
        }
    },

    // 原文件打开方法
    setOriginalFileOpen(item){
        _dmTool.tip.show("打开原文件中...");
        _dmClient.set.openFile(item.id, false, false, false);
        // 原文件打开去除任务栏文件
        state.historyFileList.forEach(function (_item, _index) {
            if (_item.id == item.id) {
                state.historyFileList.splice(_index, 1);
                /** 刷新任务栏文件状态 */
                logic.refreshBarFile();
            }
        })


        // 打开文件进行记录日志
        _dmApi.user.setUploadLog({
            "logEvent": _dmApi.config.enums.logEventType?.file,
            "logLevel": _dmApi.config.enums.logLevelType?.info,
            "logTitle": "查看文件",
            "logMemo": _dmApi.user.nickname + "以原文件方式打开" + item.title + "文件",
            "sourceModule": "MENU-FOLD",
        })
    },

    /** 处理来自任务栏的文件点击,文件ID_用户ID */
    taskBarFileClickFun: function (fuid) {
        /** 隐藏所有文件 */
        logic.hideAllFile();

        /** 打开文件 */
        logic.loadPageFun({ fuid: fuid });
    },

    /** 隐藏所有文件，不清除 */
    hideAllFile: function () {

        if (state.isMuPdf) {
            $(".fileDiv").addClass("hide");
        }
        else {
            $(".fileIframe").hide();
        }

        state.historyFileList.forEach(function (item) {
            item.active = false;
        })

        /** 表格 无需处理*/

        /** 白板 */
        if (_dmStore.blank.blankView) {
            _dmStore.blank.blankView.clear();
            _dmStore.blank.blankView = null;
        }
        $("#blankPage").remove();

        // 图片
        dm.getModule("TPCK").then((moduleObj) => {
            if (!moduleObj) return;
            moduleObj.hide();
        })
        // 视频
        dm.getModule("SPBF").then((moduleObj) => {
            if (!moduleObj) return;
            moduleObj.hide();
        })

        // 演示文稿
        _dmStore.h5.close();

        logic.refreshBarFile();
    },
    /**
     * 关闭文件
     * @param {关闭指定的文件集合} fuids 未指定，关闭所有
     */
    closeFile: function (fuids) {
        if (fuids.length == 0) {

            if (state.isMuPdf) {
                // 清除文件存储对象
                dm.getModule("WJCK").then((moudleObj) => {
                    // 销毁文件对象 
                    for (let [key, value] of moudleObj.pdfFolder) {
                        value.mupdfObj?.close();
                    }
                    // 清空对象存储 
                    moudleObj.pdfFolder.clear();
                })
            }
            else {
                // 清除文件存储对象
                _dmStore.pdf.pdfFolder.clear()
                $(".fileIframe").remove();
            }
            state.historyFileList = [];

            /** 刷新任务栏文件状态 */
            logic.refreshBarFile();
        }
        else {
            /** 关闭指定的文件 */
            fuids.forEach(function (item) {
                /** 从打开记录中移除 */
                state.historyFileList.forEach(function (_item, _index) {
                    if (item == _item.fuid) {
                        state.historyFileList.splice(_index, 1);

                        if (state.isMuPdf) {
                            // 关闭协同
                            _dmStore.mupdf.closeShareFile(_item.fuid);
                            // 清除文件存储对象
                            dm.getModule("WJCK").then((moudleObj) => {
                                // 销毁文件对象 
                                moudleObj.pdfFolder.get(_item.fuid).mupdfObj?.close();
                                // 清空对象存储 
                                moudleObj.pdfFolder.delete(_item.fuid);

                            })
                        }
                        else {
                            $("#fileId" + _item.fuid).remove();
                            // 清除文件存储对象
                            _dmStore.pdf.pdfFolder.delete(_item.fuid);
                        }

                        /** 刷新任务栏文件状态 */
                        logic.refreshBarFile();
                    }
                })

                console.log(item, "itemitem");

                let fileArrT = item.split("_");
                logic.searchFile(fileArrT[0], function (_item) {
                    // 打开xlsx文件进行记录日志
                    _dmApi.user.setUploadLog({
                        "logEvent": _dmApi.config.enums.logEventType?.file,
                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                        "logTitle": "查看文件",
                        "logMemo": _dmApi.user.nickname + "以pdf方式打开" + _item.title + "文件",
                        "sourceModule": "MENU-FOLD",
                    })
                })
            })
        }
        /** 关闭水印，用户、日期、显示透明度 */
        _dmTool.watermark.hide();
    },


    /** 刷新任务栏的文件列表及状态 */
    refreshBarFile: function () {
        _dmTool.taskbar.refreshFile(state.historyFileList);
    },

    /** 随机颜色 */
    defaultColorFun: function () {

        /** 获取一个随机的颜色 */
        var changesColor = function () {
            var _color = '#';
            var cArray = ['0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'];
            for (var i = 0; i < 6; i++) {
                var cIndex = Math.round(Math.random() * 15);
                _color += cArray[cIndex];
            }

            return _color;
        };
        var color = changesColor();
        var r = parseInt(color.substring(1, 3), 16);
        var g = parseInt(color.substring(3, 5), 16);
        var b = parseInt(color.substring(5, 7), 16);
        /** 浅色重新计算 */
        while (r * 0.299 + g * 0.578 + b * 0.114 >= 192) {
            color = changesColor();
            r = parseInt(color.substring(1, 3), 16);
            g = parseInt(color.substring(3, 5), 16);
            b = parseInt(color.substring(5, 7), 16);
        }
        return color;
    },

    /**
     * 获取资料页
     */
    getPages: async function (__datum_obj) {
        return await __datum_obj.getPages();
    },

    // 文件权限判断
    fileIsEncry(dor, formatModel, fileExt, isFileEncry) {
        if (!isFileEncry) isFileEncry = _dmStore.meeting.nowmeeting.isFileEncry
        /** 下载时暂时根据文件类型进行限制 */
        if (dor == "download" && isFileEncry) {
            return true;
        }
        /** 读取时只需要判断会议文件是否加密即可 */
        if (dor == "read" && isFileEncry) {
            return true;
        }
        return false;
    },

    /** 会议或指定议题下的全部会议资料  */
    topicDatumOfflineCcco(callback) {
        // 解析要下载的文件集合
        this.parseOfflineDataFileInfo().then(() => {
            if (callback) {
                callback()
            }
        });
    },
    /**
     * 解析离线数据中的会议文件
     * @returns 
     */
    parseOfflineDataFileInfo: function () {
        //当前会议
        var currentMeeting = _dmStore.meeting.nowmeeting;
        /** 离线文件信息 */
        var offlineFileDataArray = [];

        return currentMeeting.getDetail().then(() => {
            /** 文件是否需要加密 */
            // var isFileEncry = currentMeeting.detail.isFileEncry;
            return Promise.all(currentMeeting.topics.map(__topic_obj => {
                return __topic_obj.getDatums();
            })).then(() => {
                return Promise.all(currentMeeting.topics.map(__topic_obj => {
                    __topic_obj.datums.forEach(__datum_obj => {
                        let offlineFile = logic.downloadSingFile(__topic_obj.id, __datum_obj);
                        if (offlineFile.fileId) {
                            offlineFileDataArray.push(offlineFile);
                        }
                    });
                })).then(() => {
                    // 下载文件
                    _dmStore.downfile.clientDownloadFile(offlineFileDataArray);
                    return offlineFileDataArray;
                });
            })
        })
    },

    /**
     * 下载单个文件
     * @param {议题当前议题id} __topicId 
     * @param {当前文件数据} __datum_obj 
     * @param {当前文件是否不进行加解密} notFileIsEncry
     * @returns 
     */
    downloadSingFile: function (__topicId, __datum_obj, notFileIsEncry) {
        if (!__datum_obj.downloadStatus) {
            __datum_obj.downloadStatus = 'noload';
        }

        // 文件支持的方式
        let _supportMode = logic.fileMethod(__datum_obj);

        __datum_obj.supportMode = _supportMode;
        __datum_obj.topicId = __topicId;

        var fileId = __datum_obj.id;
        var saveDir = "/" + _dmStore.meeting.nowmeeting.id + "/" + __topicId + "/" + fileId + "/";
        var fileIsEncry = dm.isEncrypt;
        if (notFileIsEncry) {
            fileIsEncry = false;
        }
        var timestamp = __datum_obj.updateTime;
        var fileName = logic.setReplaceFileTitle(__datum_obj.title);
        var fileUrl = dmRootPath.rootPath + __datum_obj.realPath;
        var downloadFileEnum = state.downloadFileEnum;
        // 文件是否加解密
        __datum_obj.fileIsEncry = fileIsEncry;

        // 组装文件包
        var fileAddrs = [{
            // 下载地址
            url: fileUrl,
            // 下载后文件保存名称
            name: fileName,
            // 文件时间戳，在本地有该文件存在时来确定是否要重新下载
            timestamp: timestamp,
            // 文件是否需要解压，针对切图文件的ZIP包
            isDecompression: false,
            // 是否为源文件 
            fileType: downloadFileEnum.sourceFile
        }];

        // 是否有压缩包
        if (__datum_obj.pagesZipPath != "") {
            fileAddrs.push({
                url: dmRootPath.rootPath + __datum_obj.pagesZipPath,
                name: "",
                timestamp: timestamp,
                isDecompression: true,
                fileType: downloadFileEnum.diagramFile
            })
        }
        if (__datum_obj.htmlPath != "") {
            fileAddrs.push({
                url: dmRootPath.rootPath + __datum_obj.htmlPath,
                name: "",
                timestamp: timestamp,
                isDecompression: true,
                fileType: downloadFileEnum.htmlFile
            })
        }
        if (__datum_obj.dziPath != "") {
            fileAddrs.push({
                url: dmRootPath.rootPath + __datum_obj.dziPath,
                name: "",
                timestamp: timestamp,
                isDecompression: true,
                fileType: downloadFileEnum.dziFile
            })
        }
        if (__datum_obj.pdfPath != "") {
            fileAddrs.push({
                url: dmRootPath.rootPath + __datum_obj.pdfPath,
                name: "",
                timestamp: timestamp,
                isDecompression: false,
                fileType: downloadFileEnum.pdfFile
            })
        }

        // 不切图和已切图之外的文件不下载文件
        // if (!(__datum_obj.processStatus == _dmApi.config.enums.cropStatus.decline || __datum_obj.processStatus == _dmApi.config.enums.cropStatus.already)) {
        //     return
        // }

        // 文件切图失败
        if (__datum_obj.processStatus == _dmApi.config.enums.cropStatus.failure) {
            // 不支持原文件打开而且处理失败时 状态为无法下载
            if (__datum_obj.supportMode.source == false) {
                __datum_obj.downloadStatus = 'failure';
                _dmStore.downfile.updateFileProgress(__datum_obj);
                return
            }
        }

        // 文件切图中
        if (__datum_obj.processStatus == _dmApi.config.enums.cropStatus.croping) {
            __datum_obj.downloadStatus = 'croping';
            _dmStore.downfile.updateFileProgress(__datum_obj);
            return
        }


        let offlineFile = {
            //文件Id
            fileId: fileId,
            /** 保存的路径 - 可通过路径匹配清除客户端中的文件 */
            saveDir: saveDir,
            //文件是否加过密
            isEncryption: fileIsEncry,
            /** 下载文件信息 */
            fileAddrs: fileAddrs
        }


        return offlineFile;
    },

    // 加载单个议题文件,并更新文件  isDatumCallback:切图成功回调 isPromptAdd:是否提示添加文件语
    getSingleTopicFile: function (_data, type, isDatumCallback, isPromptAdd) {
        // 参会端中，没有选择人员不进行下载文件
        if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen && !_dmApi.user.id) {
            return;
        }
        switch (type) {
            case "add":
                _dmStore.meeting.nowmeeting.topics.map((item) => {
                    if (_data.topicId == item.id) {
                        let offlineFileArr = [];

                        // // 个人新文件切图回调重新刷新文件
                        // if (isDatumCallback) {

                        //     let meetingDatumId = item.datums.find((_item) => _item.id == _data.meetingDatumId);

                        //     if (!meetingDatumId) {
                        //         isDatumCallback = false;
                        //     }
                        // }

                        let beforeDatums = _.cloneDeep(item.datums);

                        let isDownloadFile = true;

                        item.getDatums().then(() => {
                            // && !isDatumCallback回调不
                            // 切图成功刷新议题页面
                            if (dm.uiPageUrl.length != 0) {
                                if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
                                    /** 加载首页议题列表 */
                                    dm.showModule("YTWJ");
                                    if (!isPromptAdd) {
                                        _dmTool.tip.show("已添加文件");
                                    }
                                }
                            }

                            item.datums.map((list) => {
                                // 有文件上传先更新文件状态
                                logic.downloadSingFile(item.id, list);
                                // 切图成功/失败去下载文件
                                if (_data.datumCrop == _dmApi.config.enums.cropStatus.already || _data.datumCrop == _dmApi.config.enums.cropStatus.failure) {
                                    if (list.id == _data.meetingDatumId) {
                                        list.downloadStatus = 'noload';
                                        _dmStore.downfile.updateFileProgress(list);
                                        let offlineFile = logic.downloadSingFile(item.id, list);
                                        offlineFileArr.push(offlineFile);
                                        // 文件切图成功去下载文件
                                        // 下载文件
                                        _dmStore.downfile.clientDownloadFile(offlineFileArr);

                                        if (isDatumCallback) {
                                            // 处理文件提示
                                            if (dm.uiPageUrl.length != 0) {
                                                if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ" || dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "XLSX") {
                                                    if (_data.datumCrop == _dmApi.config.enums.cropStatus.already) {
                                                        _dmTool.tip.show("文件已处理完成");
                                                    }
                                                }
                                            }
                                        }
                                        offlineFileArr = [];
                                    }
                                }

                                // 查看无需下载的文件id是否包含在之前的文件列表中，包含则不去下载文件
                                isDownloadFile = beforeDatums.some(obj => obj.id === list.id);

                                // 无需切图和带密码的文件直接去下载文件
                                if ((list.processStatus == _dmApi.config.enums.cropStatus.password || list.processStatus == _dmApi.config.enums.cropStatus.decline) && !isDownloadFile) {
                                    let offlineFile = logic.downloadSingFile(item.id, list);
                                    offlineFileArr.push(offlineFile);
                                }
                            })
                            if (offlineFileArr.length > 0) {
                                // 下载文件
                                _dmStore.downfile.clientDownloadFile(offlineFileArr);
                            }

                            _dmStore.downfile.updateFileNum();

                        });
                    }
                })
                break;

            case "del":
                _dmStore.meeting.nowmeeting.topics.map((item) => {
                    // 重新获取议题文件
                    if (_data.topicId == item.id) {
                        let offlineFileArr = [];
                        let beforeDatums = _.cloneDeep(item.datums);
                        item.getDatums().then(() => {
                            if (dm.uiPageUrl.length != 0) {
                                if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ" || dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "XLSX") {
                                    /** 加载首页议题列表 */
                                    dm.showModule("YTWJ");
                                    _dmTool.tip.show("文件已删除");
                                }
                            }
                            item.datums.map((list) => {
                                // 删除文件时查看之前是否有文件未下载，删除个人新文件时，原文件会展示在列表中需重新下载
                                let isDownloadFile = beforeDatums.some(obj => obj.id === list.id);
                                if (!isDownloadFile) {
                                    // 删除已下载文件id
                                    _dmStore.downfile.downloadRecord.delete(list.id);

                                    let offlineFile = logic.downloadSingFile(item.id, list);
                                    offlineFileArr.push(offlineFile);
                                }
                            })
                            if (offlineFileArr.length > 0) {
                                // 下载文件
                                _dmStore.downfile.clientDownloadFile(offlineFileArr);
                            }

                            _dmStore.downfile.updateFileNum();


                            // 图片删除时更新图片数据
                            dm.getModule("TPCK").then((moudleObj) => {
                                moudleObj.updateImgData(_data.topicId, _data.delIds)
                            })

                        });
                    }
                })
                break;

            case "notFile":  // 文件没有发生变更，但是查看资料的人员发生了变化
                _dmStore.meeting.nowmeeting.topics.map((item) => {
                    if (_data.topicId == item.id) {
                        let offlineFileArr = [];

                        let beforeDatums = _.cloneDeep(item.datums);

                        let isDownloadFile = true;

                        item.getDatums().then(() => {
                            // && !isDatumCallback回调不
                            // 切图成功刷新议题页面
                            if (dm.uiPageUrl.length != 0) {
                                if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
                                    /** 加载首页议题列表 */
                                    dm.showModule("YTWJ");
                                    if (!isPromptAdd) {
                                        _dmTool.tip.show("已添加文件");
                                    }
                                }
                            }

                            item.datums.map((list) => {
                                // 有文件上传先更新文件状态
                                logic.downloadSingFile(item.id, list);

                                // 文件id是否包含在之前的文件列表中，包含则不去下载文件
                                isDownloadFile = beforeDatums.some(obj => obj.id === list.id);

                                // 切图成功/失败去下载文件以及无需切图和带密码的文件直接去下载文件
                                if ((list.processStatus == _dmApi.config.enums.cropStatus.already || list.processStatus == _dmApi.config.enums.cropStatus.failure || list.processStatus == _dmApi.config.enums.cropStatus.password || list.processStatus == _dmApi.config.enums.cropStatus.decline) && !isDownloadFile) {
                                    _dmStore.downfile.downloadRecord.delete(list.id);
                                    let offlineFile = logic.downloadSingFile(item.id, list);
                                    offlineFileArr.push(offlineFile);
                                }
                            })
                            if (offlineFileArr.length > 0) {
                                // 下载文件
                                _dmStore.downfile.clientDownloadFile(offlineFileArr);
                            }

                            _dmStore.downfile.updateFileNum();

                        });
                    }
                })
                break;
                

            default:
                break;
        }

    },

    // 判断协同过来的文件，视频，图片是否可以打开
    getFileIsOpen(item, callBack) {

        if (!dm.isInClient || !item) {
            if (callBack) {
                callBack()
            }
            return
        }

        if (item.downloadStatus == "loadend") {
            if (callBack) {
                callBack()
            }
            return
        }

        if (item.downloadStatus == "noload" || item.downloadStatus == "loading") {

            state.isManualClose = true;

            // 当在协同视频时，文件下载中去查看推流数据
            if (_dmStore.share.get.syn.status && _dmStore.share.get.syn.fuid.split("_")[0] == item.id && _dmStore.share.get.syn.fType == _dmStore.file.FileEnum.Video) {
                // // 继续查看同屏信号
                // _dmStore.share.sameScreen.play();
                // // 如果当前是大屏，开始播放信号
                // _dmStore.share.sameBigScreen.play();
            } else {
                _dmStore.share.get.syn.isSingle = true;
                _dmStore.share.shareTipUi();

                let btnList = [{
                    t: "关闭",
                    style: "default",
                    fun: function () {
                        state.isManualClose = false;
                    }
                }];
                let hasClose = true;

                if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                    btnList = [];
                    hasClose = false;
                }

                _dmTool.alertBox.show({
                    id: "progressBar",
                    type: "progress",
                    txt: `
                        <div>`+ i18next.t("文件未下载,下载完成后自动进入协同") + `</div>
                        <div class="progressText">`+ i18next.t("下载进度：") + `<span class="progressFileStatus` + item.id + `">0%</span></div>
                    `,
                    btn: btnList,
                    isClose: hasClose,
                    onClose: function () {
                        state.isManualClose = false
                    }
                });
            }

            if (item.downloadStatus == "noload") {
                // 优先下载单个文件
                _dmStore.downfile.priorityDownOfflineFile(item.id);
            }
        }
    },

    // 原文件保存关闭当前打开文件，更新文件状态
    savingUpdateFile(id) {
        // if (!id) {

        // }
        // logic.closeFile([id]);

        // let fileItem = {
        //     downloadStatus: "croping",
        //     id: id,
        // }
        // _dmStore.downfile.updateFileProgress(fileItem);
    },

    /* 
        // 下载电子白板和大图批注文件  
        isGetWhite: 是否请求电子白板
        isGetBigImg： 是否请求大图批注
        id: 单个文件请求
    */
    async setUserImgDownload(isGetWhite, isGetBigImg, id, callBack) {
        let params = {
            meetingId: _dmStore.meeting.nowmeeting.id,
        }
        if (isGetWhite) {
            if (id) {
                params.id = id
            }
            // 获取电子白板文件列表
            await _dmApi.user.getWhiteBoardList(params);
        }
        if (isGetBigImg) {
            if (id) {
                params.ids = [id]
            }
            // 获取大图批注文件列表
            await _dmApi.user.getImageCommentList(params);
        }
        let whiteBoardImg = [];

        _dmApi.user.whiteBoardImgList.map((item) => {
            if ((!item.downloadStatus || item.downloadStatus == "noload") && !item.updateTime) {
                let lastIndex = item.filePath.lastIndexOf('/');
                let title = item.filePath.slice(lastIndex + 1);
                item.updateTime = new Date().getTime();
                item.title = title;
                item.realPath = "";
                item.pdfPath = "";
                item.pagesZipPath = "";
                item.htmlPath = "";
                item.dziPath = "";
                item.supportMode = "";
                item.realPath = item.filePath;
                let offlineImg = logic.downloadSingFile(_dmStore.topic.nowTopic.id, item, true);
                whiteBoardImg.push(offlineImg);
            }
        })

        let bigImgList = [];

        _dmApi.user.bigImgList.map((item) => {
            if ((!item.downloadStatus || item.downloadStatus == "noload") && !item.updateTime) {
                let lastIndex = item.filePath.lastIndexOf('/');
                let title = item.filePath.slice(lastIndex + 1);
                item.updateTime = new Date().getTime();
                item.title = title;
                item.id = item.imageCommentId;
                item.realPath = "";
                item.pdfPath = "";
                item.pagesZipPath = "";
                item.htmlPath = "";
                item.dziPath = "";
                item.supportMode = "";
                item.realPath = item.filePath;
                let offlineImg = logic.downloadSingFile(_dmStore.topic.nowTopic.id, item, true);
                bigImgList.push(offlineImg);
            }
        })
        if (whiteBoardImg.length > 0) {
            // 下载电子白板批注文件
            _dmStore.downfile.clientDownloadFile(whiteBoardImg);
        }

        if (bigImgList.length > 0) {
            // 下载大图批注文件
            _dmStore.downfile.clientDownloadFile(bigImgList);
        }

        _dmStore.downfile.updateFileNum();

        if (callBack) {
            callBack();
        }
    },

    // 监听文件状态 用于控制平板旋转
    observerFileStatus(selector, callback) {
        let currentElements = new Set();
        const classObservers = new Map();

        // 主观察器：监听整个DOM变化
        const mainObserver = new MutationObserver(_.debounce(checkElements, 100));
        mainObserver.observe(document.body, {
            childList: true,
            subtree: true
        });

        // 初始化检查已有元素
        checkElements();

        // 核心检查逻辑
        function checkElements() {
            const newElements = new Set(document.querySelectorAll(selector));
            const added = [...newElements].filter(el => !currentElements.has(el));
            const removed = [...currentElements].filter(el => !newElements.has(el));

            // 处理新增元素
            added.forEach(el => {
                // 监听class变化
                const classObserver = new MutationObserver(mutations => {
                    callback({
                        type: 'classChange',
                        target: el,
                        classList: el.classList
                    });
                });
                classObserver.observe(el, {
                    attributes: true,
                    attributeFilter: ['class']
                });
                classObservers.set(el, classObserver);
            });

            // 处理移除元素
            removed.forEach(el => {
                classObservers.get(el)?.disconnect();
                classObservers.delete(el);
            });

            // 触发数量变化回调
            if (added.length > 0 || removed.length > 0) {
                callback({
                    type: 'quantityChange',
                    added: added,
                    removed: removed,
                    currentCount: newElements.size
                });
            }

            currentElements = newElements;
        }

        // 返回断开方法
        return {
            disconnect: () => {
                mainObserver.disconnect();
                classObservers.forEach(obs => obs.disconnect());
            }
        };
    }
}

/** 通信 websocket */
const socket = {
    listen: function () {
        /** 重新加载议题文件列表（添加文件变动后 ） */
        _dmWebsocket.on("datumReload", function (_wsData) {
            if (_wsData.data != null && _wsData.data != "") {
                // 没有修改文件，但是人员查看权限修改了
                if (_wsData.data.isNotEditFile) {
                    /** 请求议题文件后通知客户端进行下载 */
                    logic.getSingleTopicFile(_wsData.data, "notFile");
                } else { 
                    /** 请求议题文件后通知客户端进行下载 */
                    logic.getSingleTopicFile(_wsData.data, "add");
                }
                // /** 会议模式 */
                // if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "meeting") {
                // } else {
                //     /** 议题模式下 */
                //     if (_wsData.data.topicId == _dmStore.topic.nowTopic.id) {
                //         /** 请求议题文件后通知客户端进行下载 */
                //         logic.getSingleTopicFile(_wsData.data, "add");
                //     }
                // }
            }
        });

        /* 修改原文件id不变 文件开始进行切图 */
        _dmWebsocket.on("datumModify", function (_wsData) {
            if (_wsData.data != null && _wsData.data != "") {
                // 文件开始处理更改文件状态
                if (_wsData.data.processStatus == _dmApi.config.enums.cropStatus.croping) {
                    _dmStore.meeting.nowmeeting.topics.map((item) => {
                        if (_wsData.data.topicId == item.id) {
                            item.datums.map((list) => {
                                if (list.id == _wsData.data.meetingDatumId) {
                                    list.downloadStatus = "croping";
                                    list.isDecryptStatus = -1;
                                    // 更新文件状态
                                    _dmStore.downfile.updateFileProgress(list);
                                    // 原文件已下载完成
                                    if (list.originalFileIsDownload == "originalFileEnd") {
                                        list.originalFileIsDownload = "openOriginalFile";
                                    }

                                    // 删除已下载文件id
                                    _dmStore.downfile.downloadRecord.delete(list.id);
                                    // 重置下载失败文件id
                                    _dmStore.downfile.failIds = _dmStore.downfile.failIds.filter(id => list.id !== id);
                                }
                            })
                        }
                    })
                }
            }
        });
        // 原文件更改id发生变化
        _dmWebsocket.on("datumAdd", function (_wsData) {
            if (_wsData.data != null && _wsData.data != "" && _wsData.data.meetingDatumUpdateSourceId && _wsData.data.creatorUserId == _dmApi.user.id) {

                _dmStore.file.searchFile(_wsData.data.meetingDatumUpdateSourceId, function (_fItem) {
                    // 原文件已下载完成
                    if (_fItem.originalFileIsDownload == "originalFileEnd") {
                        _fItem.originalFileIsDownload = "openOriginalFile";
                    }
                })
                logic.getSingleTopicFile(_wsData.data, "add", false, "datumSlicing");
            }
        });


        _dmWebsocket.on("datumSlicingCallback", function (_wsData) {
            _dmStore.downfile.downloadRecord.delete(_wsData.data.meetingDatumId);
            // 重置下载失败文件id
            _dmStore.downfile.failIds = _dmStore.downfile.failIds.filter(id => _wsData.data.meetingDatumId !== id);
            // 请求议题文件后通知客户端进行下载
            logic.getSingleTopicFile(_wsData.data, "add", true, "datumSlicing");
        });

        /** 重新加载议题文件列表（删除文件变动后 ） */
        _dmWebsocket.on("datumDel", function (_wsData) {
            if (_wsData.data != null && _wsData.data != "") {
                var delIds = _wsData.data.delIds;

                state.delIdArray = delIds.split(",");

                if (state.delIdArray.length > 0) {
                    let delFuid = [];
                    state.delIdArray.map((item) => {
                        delFuid.push(item + "_" + _dmApi.user.id);
                        _dmStore.downfile.downloadRecord.delete(item);
                        // 重置下载失败文件id
                        _dmStore.downfile.failIds = _dmStore.downfile.failIds.filter(id => item !== id);
                    })
                    // 关闭文件
                    logic.closeFile(delFuid);

                    // windows端给删除文件id，当前原文件打开时关闭原文件
                    if (_dmTool.equipmentType.sysType == "win") {
                        // 关闭原文件
                        _dmClient.set.wiCloseAllFiles(state.delIdArray);
                    }

                    state.delIdArray.forEach((fileId) => {
                        var file = {};
                        file.topicId = _wsData.data.topicId;
                        file.id = fileId;
                        if (state.delIdArray.indexOf(_dmStore.video.seeVideoId) != -1) {
                            // 删除文件
                            _dmClient.set.deleteDirectory("/" + _dmStore.meeting.nowmeeting.id + "/" + file.topicId + "/" + file.id + "/");
                        } else {
                            dm.getModule("SPBF").then((moduleObj) => {
                                if (!moduleObj) return;
                                // 关闭视频查看
                                moduleObj.hide();
                                // 防止视频还未关闭先去删除文件
                                setTimeout(() => {
                                    // 删除文件
                                    _dmClient.set.deleteDirectory("/" + _dmStore.meeting.nowmeeting.id + "/" + file.topicId + "/" + file.id + "/");
                                }, 1000);
                            })
                        }
                    });
                }

                _dmStore.downfile.downloadFileIds = _dmStore.downfile.downloadFileIds.filter(id => !state.delIdArray.includes(id));

                _dmStore.downfile.downendFileIds = _dmStore.downfile.downendFileIds.filter(id => !state.delIdArray.includes(id));

                _dmStore.downfile.updateFileNum();

                logic.getSingleTopicFile(_wsData.data, "del", _wsData.data.delIds);
            }
        });
        /** 文件协同 */
        _dmWebsocket.on("shareComment", function (_wsData) {
            // 大屏自身并且没人上大屏时不进行协同
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen && !_dmStore.share.get.bigscreen.status) {
                return;
            }

            /** 判断不是自己 Number(_wsData.userIdFrom) */
            if (_wsData.userIdFrom != _dmApi.user.id) {
                /** 判断当前文件是否打开*/
                logic.getShareFun(_wsData.data, _wsData.userIdFrom, function (callback) {
                    _dmStore.share.syn.openShareSaveFile(callback)
                });
            }

        });

        /** 文件改变排序 */
        _dmWebsocket.on("datumReloadNotDownLoad", function (_wsData) {
            if (_wsData.data != null && _wsData.data != "") {
                // 重新加载议题
                if (dm.uiPageUrl.length != 0) {
                    if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
                        _dmStore.meeting.nowmeeting.topics.map((item) => {
                            if (item.id == _wsData.data.topicId) {
                                item.getDatums().then(() => {
                                    dm.showModule("YTWJ");
                                })
                            }
                        })
                    }
                }
            }

        });

        /** 文件、白板，协同后，操作模式变更（主持模式、讨论模式） */
        _dmWebsocket.on("shareModel", function (_wsData) {
            /** 判断不是自己 Number(_wsData.userIdFrom)*/
            if (_wsData.userIdFrom != _dmApi.user.id) {
                _dmStore.share.syn.beSynModel(_wsData.data.shareType);
                /** 文档 */
                if (_dmStore.share.get.syn.fType == _dmStore.file.FileEnum.MuPdf) {
                    /** 判断协同文件 */
                    // if (_dmStore.pdfold.fileViewList[1] && _wsData.data.fileid == _dmStore.pdfold.fileViewList[1].state.fileObj.fuid) {
                    //     _dmStore.pdfold.fileViewList[1].bShareFun(true, _dmStore.share.get.syn.synControl);
                    // } else {
                    //     // 未打开协同文件
                    // }
                }
                /** 白板 */
                else if (_dmStore.share.get.syn.fType == _dmStore.file.FileEnum.Blank) {
                    /** 判断是否当前在看同一个协同白板 */
                    if (_dmStore.blank.blankView && _wsData.data.fileid == _dmStore.blank.blankView.state.fuid) {
                        _dmStore.blank.blankView.bShareFun(true, _dmStore.share.get.syn.synControl)
                    }
                    else {
                        // 未打开协同白板
                    }
                }
            }
        });
    },
    send: {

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

        /** 获取当前人员的随机颜色 */
        state.postilColor = logic.defaultColorFun();

        // 监听文件状态，处理平板旋转开关
        {
            // 重置角度时的旋转倒计时，防止关闭又打开时的重置调用 
            let rotationTipTime = 0;
            // 监听文件状态 用于控制平板旋转
            state.observerStatus = logic.observerFileStatus('.fileDiv', (change) => {
                let _domChange = false;
                if (change.type === 'quantityChange') {
                    // console.log('file 数量变化:', `新增: ${change.added.length}, 移除: ${change.removed.length}, 当前总数: ${change.currentCount}`);
                    _domChange = true;
                } else if (change.type === 'classChange') {
                    // console.log('file Class变化:', `元素: ${change.target}, 当前类: ${[...change.classList].join(' ')}`);
                    _domChange = true;
                }
                if (_domChange) {
                    clearTimeout(rotationTipTime);
                    let _fileNum = document.querySelectorAll('.fileDiv.allowRotation:not(.hide)').length;
                    if (_fileNum) {
                        // 允许旋转 
                        _dmClient.set.enableRotation();
                    }
                    else {
                        // 延迟触发，防止关闭瞬间又打开的业务 如被协同
                        rotationTipTime = setTimeout(() => {
                            // 恢复默认旋转角度
                            _dmClient.set.doDefaultRotation();
                        }, 1000);
                    }
                }
            });
            // 停止监听
            // state.observerStatus.disconnect();
        }
    });
});

export default Object.assign(state, logic, socket);