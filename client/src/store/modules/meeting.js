/** 当前会议、会议列表、我的会议、会议信息、切换会议 */
let _dmApi;

/** 存储数据 */
const state = {
    /** 当前查看的会议 */
    nowmeeting: {
        opentime: "",
        title: "",
        /** 预开始欢迎词 */
        ready: "",
        company: "",
        hoster: "",
        room: "",
        pkid: "",
        authentication: "",
        topicUser: {
            nodeId: "",
            pkid: "",
        }
    },
    /** 查看当前未开始的会议 用于侯会屏 */
    notStartedMeeting: {
        opentime: "",
        title: "",
        /** 预开始欢迎词 */
        ready: "",
        company: "",
        hoster: "",
        room: "",
        pkid: "",
        authentication: "",
        topicUser: {
            nodeId: "",
            pkid: "",
        }
    },
    /** 会议列表 */
    meetingList: [{
        id: "",
        title: "",
        room: "",
        /** 会议开始时间 */
        otime: "",
        /** 会议结束时间 */
        ctime: "",
        status: "",
        user: []
    }],
    /** 当前用户可参加的会议列表 */
    nowUserMeetingList: [{
        id: "",
        title: "",
        room: "",
        otime: "",
        ctime: "",
        status: "",
        user: []
    }]
}

/** 业务 接口调用、方法等 */
const logic = {

    /**  获取当前用户的所有会议 */
    meetingAllFunCcco(callback,params) {
        let param = {
            pageNo:1,
        };
        if (params && (params.pageNo || params.pageSize)) {
            param.pageNo = params.pageNo;
            param.pageSize = params.pageSize;
        }
        /** 用户所有会议 */
        _dmApi.user.getMeetings(null,null,param).then(function (_data) {

            /** 当前用户可参加的会议列表 */
            state.nowUserMeetingList = _dmApi.meetings;
            
            if (callback) {
                callback(_data)
            }
        });
    },

    /** 清除当前会议数据 */
    clearNowMeeting: function () {
        state.nowmeeting = {
            opentime: "",
            title: "",
            /** 预开始欢迎词 */
            ready: "",
            company: "",
            hoster: "",
            room: "",
            pkid: "",
            authentication: "",
            topicUser: {
                nodeId: "",
                pkid: "",
            }
        };
    },
    /** 清除当前会议数据 */
    clearMeetingList: function () {
        /** 会议列表 */
        state.meetingList = [];
        /** 当前用户可参加的会议列表 */
        state.nowUserMeetingList = [];
    },
};

/** 通信 websocket */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        socket.listen();
    });
});

export default Object.assign(state, logic, socket);