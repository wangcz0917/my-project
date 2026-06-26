/** 投票 列表 发起 结果 */
let _dmApi, _dmStore;

/** 存储数据 */
const state = {
    /**
     * 会议投票
     */
    voteList: [
        // {
        //     id: "aaf24c2cb70142e6a193de15c386ff65",
        //     /** 投票标题 */
        //     title: "测试自定义投票2-排除李白-单选-首次有效-匿名投票",
        //     /** type 1默认项，2自定义 */
        //     itemType: 2,
        //     /**默认为0单选，自定义0 单选，1多选*/
        //     isMultiple: 0,
        //     /** isAnonymous是否为实名投票 */
        //     isAnonymous: true,
        //     /** timing投票倒计时（秒） */
        //     timing: 0,
        //     /** status 0未开始、1进行中、2已结束 */
        //     status: 1,
        //     /** 除外用户id数组 */
        //     excludeUserIds: ["c67a9b8f0b9c45248aa40f341882e79a"],
        //     /** 是否投过票 */
        //     isHadVoted: false,
        //     /** 有效性 0首次有效,1末次有效*/
        //     doneType: 0,
        //     /** 投票项 */
        //     items: [
        //         {
        //             id: '894ebb96cf9542c5a42ba25e2526f29c',
        //             isDefault: false,
        //             itemName: '杭州',
        //             sort: 1
        //         },
        //         {
        //             id: 'd3ecbae5729d48f4b122a9527fa411fb',
        //             isDefault: false,
        //             itemName: '绍兴',
        //             sort: 2
        //         },
        //         {
        //             id: '6aae0bf7063d4dc88dbfc3ab4ad7cd4f',
        //             isDefault: false,
        //             itemName: '海宁',
        //             sort: 3
        //         }
        //     ],
        //     /** 投票结果 */
        //     result: [
        //         {
        //             "itemId": "894ebb96cf9542c5a42ba25e2526f29c",
        //             "userIds": [
        //                 "ff4a1a4fd7d04df0a91e67b454fea892"
        //             ]
        //         }
        //     ],
        //     fillTime: "2023-12-14 14:41:08",
        //     updateTime: 1704334017000
        // }
    ],

    // 当前投票
    nowvote: {}
}

/** 业务 接口调用、方法等 */
const logic = {

    /** 获取投票数据 */
    voteAllFunCcco(callback) {
        /** 获取投票数据 */
        _dmStore.meeting.nowmeeting.getVotes().then(() => {
            state.voteList = _dmStore.meeting.nowmeeting.votes;
            if (callback) {
                callback()
            }
        });
    },


    /** 根据投票id获取单个投票的信息数据 */
    oneVoteListFunCcco(voteId, callback) {
        var params = {
            voteId: voteId
        }
        /** 获取当前id的投票结果 */
        _dmApi.oneVoteListFun(params, function (res) {
            if (res.code == 0) {
                if (callback) {
                    callback(res.data)
                }
            }
        })
    },

    /** 修改投票状态接口 */
    changeStatusFunCcco(voteId, voteStatus, callback) {

        state.voteList.forEach((item) => {
            if (item.id == voteId) {
                /** 修改投票状态接口 */
                item.setVoteStatus(voteStatus).then((res) => {

                    if (res.code == 0) {
                        // 重新更新数据
                        logic.voteAllFunCcco(function () {
                            if (callback) {
                                callback()
                            }
                        })
                    }
                })

            }
        })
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