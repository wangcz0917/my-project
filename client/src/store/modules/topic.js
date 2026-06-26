/** 议题文件 */
let _dmApi, _dmWebsocket, _dmStore, _dmClient, _dmTool;

/** 存储数据 */
const state = {
    // 当前进行中的议题,如果为会议最小单位，取第一个议题
    nowTopic: {}
}

/** 业务 接口调用、方法等 */
const logic = {

    /** 获取会议会议议题 */
    topicAllFunCccco(callback) {

        /**
         * 更新一把议题及资料
         */
        _dmStore.meeting.nowmeeting.renewTopicsAndDatums().then(function () {
            _dmStore.meeting.nowmeeting.topics.forEach(function (__topic_obj, index) {
                __topic_obj.datums.forEach(function (____datum_obj, indexs) {
                    // 标记文件的用户标识
                    ____datum_obj.fuid = ____datum_obj.id + "_" + _dmApi.user.id

                    // jpg或png且大小大于20，路径换成dzi
                    // if (((____datum_obj.ext == "jpg" || ____datum_obj.ext == "png") && ____datum_obj.size > 20)) {
                    //     var fileUrl = ____datum_obj.realPath.split(____datum_obj.ext.toLowerCase())
                    //     ____datum_obj.realPath = fileUrl.join("dzi")
                    // }
                })

                /** 判断当前是会议模式还是议题模式 议题模式获取对应的状态 */
                if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
                    let topicStatus = logic.getTopicStatusTag(__topic_obj.status);
                    __topic_obj.topicType = topicStatus.statusT;
                }
            });

            if (callback) {
                callback()
            }
        });

    },
    /**
     * 通过议题状态值，取对应的集合
     * @param {number} _status 议题状态值
     */
    getTopicStatusTag: function (_status) {
        let statusNum = 0;
        let statusText = 0;
        switch (_status) {
            /** 未开始 */
            case dm.sysEnum.topicStatus.normal: {
                statusNum = 0;
                statusText = i18next.t("未开始")
                break;
            }
            /** 已结束 */
            case dm.sysEnum.topicStatus.over: {
                statusNum = 2;
                statusText = i18next.t("已结束")
                break;
            }
            /** 进行中 */
            case dm.sysEnum.topicStatus.progress: {
                statusNum = 1;
                statusText = i18next.t("进行中")
                break;
            }
            /** 正常 */
            case dm.sysEnum.topicStatus.regular: {
                statusNum = 0;
                statusText = i18next.t("正常")
                break;
            }
        }
        return { statusN: statusNum, statusT: statusText }
    }
};

/** 通信 websocket */
const socket = {
    listen: function () {
        /** 重新加载议题（议题变动后） */
        _dmWebsocket.on("topicReload", function (_wsData) {
            // 删除议题时
            if (_wsData.data.delTopicDatumIds && _wsData.data.delTopicDatumIds.length > 0) {
                let delDatumIds = [];
                let delOriginalIds = [];
                var delTopic = [];
                _dmStore.meeting.nowmeeting.topics.map((item) => {

                    if (_wsData.data.delTopicDatumIds.indexOf(item.id) != -1) {
                        item.datums.map((list) => {
                            delDatumIds.push(list.id + "_" + _dmApi.user.id);
                            delOriginalIds.push(list.id);
                        })
                        delTopic.push("/" + _dmStore.meeting.nowmeeting.id + "/" + item.id + "/");
                    }

                    // 图片删除时更新图片数据
                    dm.getModule("TPCK").then((moudleObj) => {
                        moudleObj.updateImgData(item.id, null, true)
                    })
                })
                // 关闭文件
                _dmStore.file.closeFile(delDatumIds)
                // windows端给删除文件id，当前原文件打开时关闭原文件
                if (_dmTool.equipmentType.sysType == "win") {
                    // 关闭原文件
                    _dmClient.set.wiCloseAllFiles(delOriginalIds);
                }

                // 视频查看时删除客户端原文件会导致报错
                if (delOriginalIds.indexOf(_dmStore.video.seeVideoId) != -1) {
                    dm.getModule("SPBF").then((moduleObj) => {
                        if (!moduleObj) return;
                        // 关闭视频查看
                        moduleObj.hide();
                        // 防止视频还未关闭先去删除文件
                        setTimeout(() => {
                            // 删除文件
                            _dmClient.set.deleteDirectory(JSON.stringify(delTopic));
                        }, 1000);
                    })
                } else {
                    _dmClient.set.deleteDirectory(JSON.stringify(delTopic));
                }

                _dmStore.downfile.downloadFileIds = _dmStore.downfile.downloadFileIds.filter(id => !delOriginalIds.includes(id));

                _dmStore.downfile.downendFileIds = _dmStore.downfile.downendFileIds.filter(id => !delOriginalIds.includes(id));

                _dmStore.downfile.updateFileNum();
            }

            setTimeout(function () {
                logic.topicAllFunCccco(function () {

                    if (dm.uiPageUrl.length != 0) {
                        if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
                            /** 加载首页议题列表 */
                            dm.showModule("YTWJ");
                        }

                        if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "HYYC") {
                            /** 加载会议议程列表 */
                            dm.showModule("HYYC");
                        }

                    }
                });
            }, 100);
        });
    },
    send: {
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        _dmTool = objectArg.dmTool;
        socket.listen();
    });
});

export default Object.assign(state, logic, socket);