/** 参会人员 */
let _dmApi, _dmStore;

/** 存储数据 */
const state = {
    // 自己是否有主持审批权限
    isHost: false,
    // 主持人id集合
    hosterIds: [],
    /** 当前会议的参会人员 */
    userList: [
        // {
        //     id: "1",
        //     username: "",
        //     rank: "",
        //     company: "",
        //     signTime: "",
        //     img: "",
        //     hoster: "",
        //     sex: ""
        // }
    ],
    /** 当前会议中入座人员的信息以及设备参数列表 */
    meetingUser: [],
}

/** 业务 接口调用、方法等 */
const logic = {

    /** 通过用户id，查找用户信息 */
    getUserInfo: function (userId) {
        var userObj = {
            nickname: '-'
        };
        if (state.userList.length > 0) {
            state.userList.forEach(function (item, index) {
                if (item.id == userId) {
                    userObj = item;
                }
            });
        }
        return userObj;
    },
    /** 根据给予的会议id获取会议中的人员 */
    getMeetUserSCcco(callback) {
        if (!_dmStore.meeting.nowmeeting.updateAttendingUsers) {
            return
        }
        //获取当前会议的参会用户
        _dmStore.meeting.nowmeeting.updateAttendingUsers().then((_topic_users) => {
            state.userList.length = 0;
            if (_topic_users && _topic_users.length > 0) {
                state.userList = _topic_users.map((_t_u_item) => {
                    _t_u_item.number = 0;
                    _t_u_item.time = "";
                    _t_u_item.t = "";
                    return _t_u_item;
                });
            }

            if (callback) {
                callback();
            }
        });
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
        _dmStore = objectArg.dmStore;
        socket.listen();
    });
});

export default Object.assign(state, logic, socket);