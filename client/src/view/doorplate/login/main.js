/**
 * 大屏授权、进入、会议确认业务
 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {
}

/** 业务 接口调用、方法跳转页面等 */
const logic = {

    /** 初次进行登录流程 */
    init: function (e) {
        /** 获取当前终端所有的正在进行中的会议 */
        logic.getMeetingListInfoFunCcco(e);
    },

    /** 
     * 获取当前终端终端所有的正在进行中的会议 
     * 
    */
    getMeetingListInfoFunCcco: function (e) {
        // 未在会议室中授权
        if (_dmApi.node.roomNos.length == 0) {
            dm.showModule("WQY");
            return
        }
        var meetingStatus = dm.sysEnum.meetingStatus;
        var params = {
            meetingStatuses: [
                meetingStatus.notStarted,
                meetingStatus.prepare,
                meetingStatus.progress,
            ]
        }
        //获取终端关联会议室下的会议
        _dmApi.node.getProgressMeetings(params).then(() => {

            logic.getMeetDataCon(_dmApi.meetings, e)
        });
    },


    /** 获取会议数据后处理,e是否前往会议选择页 */
    getMeetDataCon: function (data, e) {

        console.log("有" + data.length + "个会议可操作！");

        /** 会议列表赋值 */
        _dmStore.meeting.meetingList = data;
        let isnowmeeting = true;
        for (let index = 0; index < data.length; index++) {
            // 获取进行中的会议
            if (data[index].status == 1) {
                if (isnowmeeting) {
                    logic.detailFunCcco(data[index])
                }
                isnowmeeting = false;
            }
        }
        if (_dmStore.meeting.meetingList.length == 0 || isnowmeeting) {
            logic.detailFunCcco(null);
        }


    },

    
    /** 确认会议 */
    detailFunCcco(_meeting_obj) {

        // 没有进行中的会议，只获取会议室信息
        if (!_meeting_obj) {
            /** 获取终端对应会议室相关参数 */
            _dmApi.node.getNodeRoomInfo().then((_room_obj) => {
                if (_room_obj) {
                    // 主题更改
                    $("body").removeAttr('class');
                    $("body").addClass("artblue");
                    $("body,html").removeAttr('style');

                    dm.meetRoomDeploy = _room_obj[0];
                    dm.showModule("MPSY");
                }
            });

            return
        }

        /** 确认操作的会议 */
        _meeting_obj.getDetail().then((res) => {
            /** 当前正在进行中的会议 */ 
            _dmStore.meeting.nowmeeting = _meeting_obj;

            /** 获取终端对应会议室相关参数 */
            _dmApi.node.getNodeRoomInfo().then((_room_obj) => {
                if (_room_obj) {
                    // 主题更改
                    $("body").removeAttr('class');
                    $("body").addClass("artblue");
                    $("body,html").removeAttr('style');

                    dm.meetRoomDeploy = _room_obj[0];
                    dm.showModule("MPSY");
                }
            });
        });

        _dmStore.login.clientInit();
        
    },

    /** 与客户端进行开始的交互 初始化客户端 以及获取文件时客户端下载 客户端的webscoket连接 */
    clientInit() {
        console.log("初始化客户端")

        

        // /** 客户端初始化 */
        // _dmClient.set.initSystem();
        // /** websocket连接 */
        // console.log("选择人员后第三次websocket连接")
        // _dmWebsocket.webkitLoad(null);

        // /** 发送更新命令 */
        // socket.send.userSeatOrLeave();

        // /** 传递websocket注册信息 */
        // var jsonStr = {
        //     meetingId: _dmStore.meeting.nowmeeting.id,
        //     roomNo: _dmStore.meeting.nowmeeting.roomNos,
        //     nodeId: _dmApi.node.id,
        //     websocketUrl: _dmApi.config.system.websocket,
        //     clientType: _dmApi.node.nodeType,
        // };
        // _dmClient.set.setWebsocket(jsonStr);

    },

};

/** 通信 websocket */
const socket = {
    listen: function () {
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
    });
});

export default Object.assign(state, logic, socket);