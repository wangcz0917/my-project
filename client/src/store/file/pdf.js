// 使用worker的版本
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {
    // 存储打开的文件
    pdfFolder: new Map(),
    // 协同的文件iframe对象
    synFileIframe: null,
    // 外部容器
    pSelf: null,
}

/** 业务 接口调用、方法等 */
const logic = {
    // 打开文件
    open: function (item) {
        $(state.pSelf).append(`<iframe id="fileId` + item.fuid + `" src="./static/js/pdf2/index.html" style="position: absolute;top:0;left:0;z-index: 12;width: 100%;height: 100%;border:none;" class="fileIframe"></iframe>`);
        var fileIframe = document.getElementById("fileId" + item.fuid);
        fileIframe.onload = function () {
            state.pdfFolder.set(item.fuid, item);
            var iframeWindow = fileIframe.contentWindow;
            // 被协同时，打开的文件，记录对象
            if (item.beShareData) {
                state.synFileIframe = fileIframe;
            }

            var pdfUrl = item.url.pdfPath;
            console.log("openPdf:", pdfUrl);
            iframeWindow.dmPdf.openPdf(
                pdfUrl,
                // 参数，回调
                {
                    // 系统参数
                    const: {
                        // 页面字号
                        fontsize: dm.usedSize,
                        // 笔触可选属性
                        penConfig: _dmStore.file.penConfig,
                        // socket 终端类型
                        clientType: dm.sysEnum.clientType
                    },
                    // 文件dom容器
                    fileContainner: 'body',
                    // 文件id
                    id: item.id,
                    // 文件名
                    title: item.title,
                    // 文件页所有数据一定要按照页码顺序排序
                    pageData: item.pages || [],
                    // [
                    //     {
                    //         "id": 1,
                    //         "pageNum": 1,
                    //         "drawData": "{\"version\":\"4.6.0\",\"objects\":[{\"type\":\"path\",\"version\":\"4.6.0\",\"originX\":\"left\",\"originY\":\"top\",\"left\":51.66,\"top\":258.06,\"width\":727.82,\"height\":118.55,\"fill\":null,\"stroke\":\"#D422EC\",\"strokeWidth\":4,\"strokeDashArray\":null,\"strokeLineCap\":\"round\",\"strokeDashOffset\":0,\"strokeLineJoin\":\"round\",\"strokeUniform\":false,\"strokeMiterLimit\":10,\"scaleX\":1,\"scaleY\":1,\"angle\":0,\"flipX\":false,\"flipY\":false,\"opacity\":1,\"shadow\":null,\"visible\":true,\"backgroundColor\":\"\",\"fillRule\":\"nonzero\",\"paintFirst\":\"fill\",\"globalCompositeOperation\":\"source-over\",\"skewX\":0,\"skewY\":0,\"path\":[[\"M\",63.214,278.216],[\"Q\",63.21,278.22,63.21,280.135],[\"Q\",63.21,282.05,62.254999999999995,284.44],[\"Q\",61.3,286.83,60.825,289.695],[\"Q\",60.35,292.56,58.915,296.865],[\"Q\",57.48,301.17,57.004999999999995,305.47],[\"Q\",56.53,309.77,56.05,314.075],[\"Q\",55.57,318.38,54.614999999999995,324.115],[\"Q\",53.66,329.85,53.66,334.635],[\"Q\",53.66,339.42,53.66,344.20000000000005],[\"Q\",53.66,348.98,53.66,353.76],[\"Q\",53.66,358.54,53.66,360.93],[\"Q\",53.66,363.32,54.135,365.71000000000004],[\"Q\",54.61,368.1,56.045,370.015],[\"Q\",57.48,371.93,57.48,373.365],[\"Q\",57.48,374.8,57.48,375.755],[\"Q\",57.48,376.71,57.959999999999994,377.19],[\"Q\",58.44,377.67,58.44,378.14],[\"Q\",58.44,378.61,58.92,378.61],[\"Q\",59.4,378.61,59.875,378.61],[\"Q\",60.35,378.61,61.305,378.61],[\"Q\",62.26,378.61,63.69499999999999,378.61],[\"Q\",65.13,378.61,67.03999999999999,378.14],[\"Q\",68.95,377.67,70.38499999999999,376.71000000000004],[\"Q\",71.82,375.75,73.735,375.275],[\"Q\",75.65,374.8,78.04,374.32],[\"Q\",80.43,373.84,81.86500000000001,372.885],[\"Q\",83.3,371.93,85.695,371.45000000000005],[\"Q\",88.09,370.97,91.91499999999999,370.015],[\"Q\",95.74,369.06,99.08500000000001,368.58000000000004],[\"Q\",102.43,368.1,106.255,368.1],[\"Q\",110.08,368.1,113.905,368.1],[\"Q\",117.73,368.1,122.515,367.62],[\"Q\",127.3,367.14,133.04,367.14],[\"Q\",138.78,367.14,144.99,367.14],[\"Q\",151.2,367.14,160.29,366.66499999999996],[\"Q\",169.38,366.19,177.03,366.19],[\"Q\",184.68,366.19,191.85500000000002,366.19],[\"Q\",199.03,366.19,206.68,366.19],[\"Q\",214.33,366.19,221.5,366.19],[\"Q\",228.67,366.19,234.89,366.19],[\"Q\",241.11,366.19,247.325,366.19],[\"Q\",253.54,366.19,260.235,366.19],[\"Q\",266.93,366.19,272.19,366.19],[\"Q\",277.45,366.19,282.71000000000004,366.19],[\"Q\",287.97,366.19,293.235,366.19],[\"Q\",298.5,366.19,302.8,366.19],[\"Q\",307.1,366.19,311.4,366.19],[\"Q\",315.7,366.19,319.04999999999995,366.19],[\"Q\",322.4,366.19,325.75,366.19],[\"Q\",329.1,366.19,332.925,366.19],[\"Q\",336.75,366.19,340.1,366.19],[\"Q\",343.45,366.19,347.75,366.19],[\"Q\",352.05,366.19,355.395,366.19],[\"Q\",358.74,366.19,363.045,366.19],[\"Q\",367.35,366.19,372.615,366.19],[\"Q\",377.88,366.19,382.185,366.19],[\"Q\",386.49,366.19,392.225,366.19],[\"Q\",397.96,366.19,403.695,366.19],[\"Q\",409.43,366.19,416.13,366.19],[\"Q\",422.83,366.19,429.52,366.19],[\"Q\",436.21,366.19,444.34000000000003,365.23],[\"Q\",452.47,364.27,459.645,364.27],[\"Q\",466.82,364.27,474.47,363.79499999999996],[\"Q\",482.12,363.32,489.295,362.84000000000003],[\"Q\",496.47,362.36,503.64,361.88],[\"Q\",510.81,361.4,517.025,359.97],[\"Q\",523.24,358.54,530.415,357.58500000000004],[\"Q\",537.59,356.63,543.33,356.15],[\"Q\",549.07,355.67,554.8050000000001,354.235],[\"Q\",560.54,352.8,566.28,351.845],[\"Q\",572.02,350.89,577.76,349.455],[\"Q\",583.5,348.02,589.235,347.53999999999996],[\"Q\",594.97,347.06,600.23,345.625],[\"Q\",605.49,344.19,611.23,343.24],[\"Q\",616.97,342.29,621.755,341.81],[\"Q\",626.54,341.33,630.3599999999999,340.375],[\"Q\",634.18,339.42,638.4849999999999,338.46500000000003],[\"Q\",642.79,337.51,646.62,337.03],[\"Q\",650.45,336.55,654.755,335.595],[\"Q\",659.06,334.64,663.8399999999999,333.68],[\"Q\",668.62,332.72,672.4449999999999,332.72],[\"Q\",676.27,332.72,680.095,332.245],[\"Q\",683.92,331.77,687.27,331.28999999999996],[\"Q\",690.62,330.81,693.49,329.855],[\"Q\",696.36,328.9,699.225,328.41999999999996],[\"Q\",702.09,327.94,703.5250000000001,327.46000000000004],[\"Q\",704.96,326.98,707.355,326.505],[\"Q\",709.75,326.03,710.7049999999999,326.03],[\"Q\",711.66,326.03,713.0899999999999,325.55499999999995],[\"Q\",714.52,325.08,716.435,325.08],[\"Q\",718.35,325.08,720.26,325.08],[\"Q\",722.17,325.08,724.565,325.08],[\"Q\",726.96,325.08,729.83,325.08],[\"Q\",732.7,325.08,735.57,325.08],[\"Q\",738.44,325.08,742.2650000000001,325.08],[\"Q\",746.09,325.08,749.915,325.08],[\"Q\",753.74,325.08,756.13,325.08],[\"Q\",758.52,325.08,760.4300000000001,325.08],[\"Q\",762.34,325.08,764.255,325.08],[\"Q\",766.17,325.08,767.125,325.08],[\"Q\",768.08,325.08,768.56,325.08],[\"Q\",769.04,325.08,769.52,325.08],[\"Q\",770,325.08,770.9549999999999,325.08],[\"Q\",771.91,325.08,772.865,325.08],[\"Q\",773.82,325.08,774.3,325.08],[\"Q\",774.78,325.08,775.735,325.08],[\"Q\",776.69,325.08,777.1700000000001,324.6],[\"Q\",777.65,324.12,778.13,323.645],[\"Q\",778.61,323.17,779.085,323.17],[\"Q\",779.56,323.17,780.04,322.69],[\"Q\",780.52,322.21,780.52,321.73],[\"Q\",780.52,321.25,780.52,320.775],[\"Q\",780.52,320.3,780.52,319.82],[\"Q\",780.52,319.34,780.52,318.86],[\"Q\",780.52,318.38,780.52,317.905],[\"Q\",780.52,317.43,781,316.47],[\"Q\",781.48,315.51,781.48,315.03499999999997],[\"Q\",781.48,314.56,781.48,313.125],[\"Q\",781.48,311.69,781.48,310.255],[\"Q\",781.48,308.82,781.48,307.39],[\"Q\",781.48,305.96,781,304.04499999999996],[\"Q\",780.52,302.13,779.565,299.74],[\"Q\",778.61,297.35,777.175,294.95500000000004],[\"Q\",775.74,292.56,774.78,291.13],[\"Q\",773.82,289.7,773.345,288.265],[\"Q\",772.87,286.83,771.9100000000001,285.395],[\"Q\",770.95,283.96,769.995,283.005],[\"Q\",769.04,282.05,767.605,280.615],[\"Q\",766.17,279.18,764.255,277.265],[\"Q\",762.34,275.35,758.995,273.44500000000005],[\"Q\",755.65,271.54,752.785,269.625],[\"Q\",749.92,267.71,748.005,266.755],[\"Q\",746.09,265.8,744.175,264.84000000000003],[\"Q\",742.26,263.88,740.35,263.88],[\"Q\",738.44,263.88,737.0050000000001,263.405],[\"Q\",735.57,262.93,734.61,262.45000000000005],[\"Q\",733.65,261.97,732.2149999999999,261.49],[\"Q\",730.78,261.01,728.87,260.53499999999997],[\"Q\",726.96,260.06,725.0450000000001,260.06],[\"Q\",723.13,260.06,719.78,260.06],[\"Q\",716.43,260.06,713.565,260.06],[\"Q\",710.7,260.06,705.9200000000001,260.06],[\"Q\",701.14,260.06,696.835,260.06],[\"Q\",692.53,260.06,687.27,260.06],[\"Q\",682.01,260.06,677.23,260.06],[\"Q\",672.45,260.06,667.19,260.06],[\"Q\",661.93,260.06,656.665,260.06],[\"Q\",651.4,260.06,645.66,260.06],[\"Q\",639.92,260.06,634.185,260.06],[\"Q\",628.45,260.06,622.71,260.06],[\"Q\",616.97,260.06,611.23,260.06],[\"Q\",605.49,260.06,599.275,260.06],[\"Q\",593.06,260.06,586.845,260.06],[\"Q\",580.63,260.06,574.415,260.06],[\"Q\",568.2,260.06,560.065,260.53499999999997],[\"Q\",551.93,261.01,542.8499999999999,261.01],[\"Q\",533.77,261.01,524.2,261.49],[\"Q\",514.63,261.97,502.68,262.925],[\"Q\",490.73,263.88,478.775,265.315],[\"Q\",466.82,266.75,453.905,269.145],[\"Q\",440.99,271.54,429.03999999999996,272.01],[\"Q\",417.09,272.48,403.695,273.915],[\"Q\",390.3,275.35,375,277.265],[\"Q\",359.7,279.18,346.78999999999996,279.18],[\"Q\",333.88,279.18,321.925,279.18],[\"Q\",309.97,279.18,299.45000000000005,279.18],[\"Q\",288.93,279.18,281.275,279.18],[\"Q\",273.62,279.18,266.93,279.18],[\"Q\",260.24,279.18,254.5,279.18],[\"Q\",248.76,279.18,244.935,279.18],[\"Q\",241.11,279.18,236.325,279.18],[\"Q\",231.54,279.18,227.72,279.18],[\"Q\",223.9,279.18,220.55,279.18],[\"Q\",217.2,279.18,213.375,279.18],[\"Q\",209.55,279.18,205.245,279.18],[\"Q\",200.94,279.18,197.115,279.18],[\"Q\",193.29,279.18,189.45999999999998,279.18],[\"Q\",185.63,279.18,182.29,279.18],[\"Q\",178.95,279.18,175.12,279.18],[\"Q\",171.29,279.18,167.46499999999997,280.135],[\"Q\",163.64,281.09,159.815,281.09],[\"Q\",155.99,281.09,152.16000000000003,281.09],[\"Q\",148.33,281.09,145.465,281.09],[\"Q\",142.6,281.09,139.73000000000002,281.09],[\"Q\",136.86,281.09,133.99,281.09],[\"Q\",131.12,281.09,129.21,281.09],[\"Q\",127.3,281.09,125.38499999999999,281.09],[\"Q\",123.47,281.09,121.555,281.09],[\"Q\",119.64,281.09,118.21000000000001,281.09],[\"Q\",116.78,281.09,114.86500000000001,281.09],[\"Q\",112.95,281.09,111.035,281.09],[\"Q\",109.12,281.09,108.16499999999999,281.09],[\"Q\",107.21,281.09,105.29499999999999,281.09],[\"Q\",103.38,281.09,101.94999999999999,281.09],[\"Q\",100.52,281.09,100.04499999999999,281.09],[\"Q\",99.57,281.09,98.13499999999999,281.09],[\"Q\",96.7,281.09,95.74000000000001,281.09],[\"Q\",94.78,281.09,94.305,281.09],[\"Q\",93.83,281.09,92.87,281.09],[\"Q\",91.91,281.09,91.435,281.09],[\"Q\",90.96,281.09,90.47999999999999,281.09],[\"Q\",90,281.09,89.52000000000001,281.09],[\"Q\",89.04,281.09,88.565,281.09],[\"Q\",88.09,281.09,87.13,281.09],[\"Q\",86.17,281.09,85.215,281.09],[\"Q\",84.26,281.09,82.825,281.09],[\"Q\",81.39,281.09,79.955,281.09],[\"Q\",78.52,281.09,77.08500000000001,281.09],[\"Q\",75.65,281.09,74.215,280.615],[\"Q\",72.78,280.14,71.825,280.14],[\"Q\",70.87,280.14,69.91,280.14],[\"Q\",68.95,280.14,68.475,280.14],[\"Q\",68,280.14,67.03999999999999,280.14],[\"Q\",66.08,280.14,65.60499999999999,280.14],[\"Q\",65.13,280.14,65.13,279.65999999999997],[\"Q\",65.13,279.18,64.17,279.18],[\"Q\",63.21,279.18,62.735,279.18],[\"Q\",62.26,279.18,61.78,279.18],[\"Q\",61.3,279.18,60.825,278.70000000000005],[\"L\",60.346000000000004,278.216]],\"id\":\"ae55d34f-05cb-415f-5cfd-fdaf049431b1\",\"userId\":7,\"isNew\":true}]}", "ImageData": ""
                    //     }
                    // ],
                    // 批注属性
                    canvasParas: {
                        color: _dmStore.file.postilColor,
                        stroke: 4,
                        fontSize: 20,
                        fontFamily: "宋体",
                        tool: "Pencil",//toolsEnum.Pen
                    },
                    // 当前信息
                    currentInfo: {
                        roomNo: _dmStore.meeting.nowmeeting.roomNos,
                        meetingID: _dmStore.meeting.nowmeeting.id,
                        datumID: item.id,
                        fuid: item.fuid,
                        // 协同时使用的文件id,有个人新文件时，使用原始文件id进行协同
                        shareDatumID: item.updateSourceId || item.id,
                        user: {
                            id: _dmApi.user.id,
                            name: _dmApi.user.nickname
                        }
                    },
                    // 是否禁止操作，如是是大屏端则不可操作,只能看
                    isDisabled: _dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen,
                    // 是否开启批注
                    isComment: item.beShareData ? item.beShareData.data.command.isComment : false,
                    // 是否开启协同
                    isShare: false,
                    // 是否被协同
                    isBeShare: item.beShareData ? true : false,
                    // 是否可分享状态，防止来回互发问题
                    toShare: item.beShareData ? false : true,
                    // 是否上大屏
                    isUpBigscreen: false,
                    // websocket对象
                    socket: _dmWebsocket._commSocket,
                    //浏览模式是否为单页模式
                    isPageMode: item.supportMode.single,
                    // 手笔分离
                    isSeparByPencil: false,//dm.hasPen,
                    // 支持H5
                    isH5: item.supportMode.h5 && item.supportMode.play,
                    // 支持原文件
                    isOrFile: item.supportMode.source || item.supportMode.online,
                    // 是否使用高度或宽度自适应屏幕
                    isFitByHeightOrWidth: ["ppt", "pptx"].includes(item.ext),
                    // 协同时否为控制模式，主持控制
                    isControlMode: item.beShareData ? (item.beShareData.data.command.sysType || false) : false,

                    // 被协同开关事件
                    beShareingEvent: function (_status, _fuid) {
                        // console.log("isCheck 被协同开关事件")
                        return new Promise(function (resolve, reject) {
                            resolve(true);
                            // 关闭文档
                            // if (!_status) {
                            //     if (folder.get(_fuid)) {
                            //         folder.get(_fuid).close();
                            //         folder.delete(_fuid);
                            //     }
                            // }
                        });
                    },
                    /*todo 加载数据 */
                    loadData: function (datumID, isBeShare) {
                        // console.log("isCheck 打开相应文件")
                        return new Promise(function (resolve, reject) {
                            // console.log("打开相应文件:" + datumID);
                            resolve(true);
                        });
                    },
                    /*todo 批注状态发生改变时 */
                    commentStatusChangeEvent: function (commentStatus, _fuid) {
                        // console.log("isCheck 批注状态发生改变时")
                        return new Promise(function (resolve, reject) {
                            // console.log("todo 批注状态发生改变时 ", commentStatus, _fuid);
                            resolve(true);
                        });
                    },
                    /*todo 批注人员列表 */
                    canvasSender: function (sender) {
                        return new Promise(function (resolve, reject) {
                            resolve(true);
                        });
                    },
                    // 关闭文件时，是否在协同，是否关闭协同
                    toCloseShareCheck: function () {
                        return new Promise(function (resolve, reject) {
                            _dmStore.share.syn.hintQuitSynergy(function () {
                                resolve();
                            })
                        });
                    },
                    /** 关闭文件或取消批注时，如果有批注内容，提示用户确认是否保存批注 */
                    toSaveCommentCheck: function () {
                        return new Promise(function (resolve, reject) {
                            // 被协同时
                            if (_dmStore.share.get.syn.status && !_dmStore.share.get.syn.isSingle) {
                                resolve(false);
                            }
                            else {
                                _dmTool.alertBox.show({
                                    type: "info",
                                    txt: i18next.t("是否保存批注数据？"),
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
                            _dmStore.share.syn.checkBox(item.fuid, _dmStore.file.FileEnum.Pdf).then((args) => {
                                resolve(args);
                            });
                        });
                    },
                    // 修改协同状态
                    setShareStatus: function (_isOpen, callBack) {
                        if (_isOpen) {
                            state.synFileIframe = fileIframe;
                            _dmStore.share.syn.start({
                                fuid: item.fuid,
                                fType: _dmStore.file.FileEnum.Pdf
                            }, function () {
                                if (callBack) {
                                    callBack();
                                }
                            })
                        }
                        else {
                            state.synFileIframe = null;
                            _dmStore.share.syn.end();

                            _dmTool.tip.show("您取消了协同");
                        }


                    },
                    // 左上角标识
                    setShareTipUi: function () {
                        _dmStore.share.shareTipUi();
                    },
                    /*todo 调用接口保存批注 */
                    toUpdataCommentData: function (data, fileId) {

                        // 判断是否是进行中会议，是否可以请求接口
                        // if (dm.getIsProgressMeeting(true)) {
                        //     return false
                        // }
                        // console.log("todo 调用接口需要保存的批注 ", data, fileId);
                        _dmStore.file.searchFile(fileId, function (_item) {
                            _item.saveComment(data).then((_data) => {
                                _dmTool.tip.show("保存批注成功");
                                // console.log("保存批注：", _data)
                            });
                        })
                    },
                    /**
                     * 关闭时,返回当前定位书签
                     * @param {*} data 定位数据
                     * @param {*} _fuid 文件id_用户id
                     * @param {*} isPageMode 是否为单页查看模式
                     */
                    locationFeed: function (data, _fuid, isPageMode) {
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
                        }

                        // 销毁iframeDOM清除缓存
                        // 设置iframe的src为空字符串来清除内容
                        fileIframe.src = '';
                        // 然后移除iframe元素
                        fileIframe.parentNode.removeChild(fileIframe);

                        /** 从打开记录中移除 */
                        _dmStore.file.historyFileList.forEach(function (_item, _index) {
                            if (_fuid == _item.fuid) {
                                _dmStore.file.historyFileList.splice(_index, 1);
                                /** 刷新任务栏文件状态 */
                                _dmStore.file.refreshBarFile();
                            }
                        })
                    },
                    // 点击返回按钮
                    toBackFile: function (_fuid) {
                        /** 关闭水印，用户、日期、显示透明度 */
                        _dmTool.watermark.hide();
                        $(fileIframe).hide();

                        /** 从打开记录中移除 */
                        _dmStore.file.historyFileList.forEach(function (_item, _index) {
                            if (_fuid == _item.fuid) {
                                _item.active = false;
                            }
                        })
                        /** 刷新任务栏文件状态 */
                        _dmStore.file.refreshBarFile();
                    },
                    // 打开资料文件夹
                    openFold: function () {
                        dm.showModule("YTWJB");
                    },
                    /*todo 第一页加载完成 */
                    loadFinish: function (fileId) {
                        // console.log("todo 第一页加载完成 ", fileId);
                    },
                    /*todo 取消保存批注 */
                    cancelSaveComment: function (fileId) {
                        // console.log("todo 取消保存批注 ", fileId);
                    },
                    // 获取 书签状态
                    getBook: function () {
                        return new Promise(function (resolve, reject) {
                            if (state.pdfFolder.get(item.fuid)) {
                                var fileTemp = state.pdfFolder.get(item.fuid).temp;
                                if (fileTemp) {
                                    resolve(true);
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
                    /*todo 书签 */
                    setBook: function (data, isPageMode) {
                        return new Promise(function (resolve, reject) {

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
                                                iframeWindow.dmPdf.backtoMark(item.id, fileTemp.data);
                                                // state.pdfFolder.get(item.fuid).temp = null;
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
                    // 上下页点击显示是否是首页、尾页
                    setPromptPage: function (pageNumber, pagesCount) {
                        if (pageNumber == 1) {
                            _dmTool.tip.show("已是第一页");
                        }
                        if (pageNumber == pagesCount) {
                            _dmTool.tip.show("已是最后一页");
                        }
                    },
                    // 演示
                    setH5File: function (fileId, nowPage) {
                        if (nowPage > 0) {
                            nowPage = nowPage - 1;
                        }
                        else {
                            nowPage = 0;
                        }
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
                        })
                    },
                    /*todo 原文件 */
                    setOrFile: function (fileId) {
                        _dmClient.set.openFile(fileId, false, false, false)
                    },
                    // 提示
                    toShowTip: function (_txt) {
                        _dmTool.tip.show(_txt);
                    },
                    // 协同模式变更
                    shareControlModel: function (e) {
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
                        }
                    },
                    // 是否展示资料和协同按钮以及批注、返回按钮
                    isShowFileBtn: function (newFile, cooperative, marktool, topBarBack) {
                        // if (dm.uiPageUrl.length > 1) {
                        //     if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YHZX") {
                        //         $(newFile).hide();
                        //         $(cooperative).hide();
                        //         $(marktool).hide();
                        //         $(topBarBack).hide();
                        //     }
                        // }
                    }
                }
            ).then(() => {
                // 加载完成
                _dmTool.domResize.on("domResize", function (args) {
                    iframeWindow.dmPdf.resize(dm.usedSize);
                })
                _dmTool.domResize.on("orientation", function (args) {
                    iframeWindow.dmPdf.orientation();
                })

                if (item.beShareData && state.synFileIframe && state.synFileIframe.contentWindow) {
                    state.synFileIframe.contentWindow.dmPdf.getShareData(item.beShareData);
                    _dmStore.share.get.syn.isSingle = false;
                    _dmStore.share.shareTipUi();
                }
                // 查找之前文件关闭时的临时定位，还原到之前关闭前查看的位置
                if (!_dmStore.share.get.syn.status && state.pdfFolder.get(item.fuid)) {
                    var fileTemp = state.pdfFolder.get(item.fuid).temp;
                    if (fileTemp) {
                        iframeWindow.dmPdf.backtoMark(item.id, fileTemp.data);
                    }
                }
            });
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
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;

        state.pSelf = objectArg.dom;

        socket.listen();
    });
});

export default Object.assign(state, logic, socket);