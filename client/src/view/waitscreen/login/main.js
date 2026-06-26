/**
 * 侯会屏授权、进入、会议确认业务
 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {
}

/** 模块视图 */
const view = {
    status2Element:null
}

/** 业务 接口调用、方法跳转页面等 */
const logic = {

    /** 初次进行登录流程 */
    init: function (e,isOpentts,topicId) {
        console.log(e,"授权的内容", _dmApi.node)

        if(topicId && view.status2Element && view.status2Element.id==topicId){
            isOpentts=true
        }

        // 主题更改
        // $("body").removeAttr('class');
        // $("body").addClass("black");
        // $("body,html").removeAttr('style');
        _dmStore.meeting.roomNos = e;
        // dm.showModule("HHPSY");

        if(_dmApi.node.roomNos.length==0){
            dm.showModule("HHPSY");
            return
        }
        
        /** 获取当前终端所有的正在进行中的会议 */
        logic.getMeetingListInfoFunCcco(e,isOpentts);
    },

    /** 
     * 获取当前终端终端所有的正在进行中的会议 
     * 
    */
    getMeetingListInfoFunCcco: function (e,isOpentts) {
        var params={}
        params.meetingStatuses=[dmApi.config.enums.meetingStatus.notStarted,dmApi.config.enums.meetingStatus.progress]
        params.pageNo=1
        params.pageSize=12
        //获取终端关联会议室下的会议
        _dmApi.node.getProgressMeetings(params).then(() => {
            logic.getMeetDataCon(_dmApi.meetings, e,isOpentts)
        });
    },


    /** 获取会议数据后处理,e是否前往会议选择页 只获取两个会议 一个进行中 一个未开始 */
    getMeetDataCon: function (data, e,isOpentts) {

        console.log("有" + data.length + "个会议可操作！",data);

        /** 会议列表赋值 */
        _dmStore.meeting.meetingList = data;
        let isnowmeeting = true;
        var num=0

        for (let index = 0; index < data.length; index++) {
            // 获取进行中的会议
            if (data[index].status == 1) {
                if (isnowmeeting) {
                    logic.detailFunCcco(data[index],isOpentts)
                }
                isnowmeeting = false;
                // 下一场会议只查询当天会议
            }else if(data[index].status == 0){
                num++
                /** 当前正在进行中的会议 */ 
                _dmStore.meeting.notStartedMeeting = data[index];
            }
        }

        if(num==0){
            _dmStore.meeting.notStartedMeeting={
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
            }
        }

        if(num==data.length){
            logic.detailFunCcco(null,isOpentts)
        }
        // if (_dmStore.meeting.meetingList.length == 0 || isnowmeeting) {
        //     logic.detailFunCcco(null);
        // }

        logic.getNextMeeting();
    },

    
    /** 确认会议 */
    detailFunCcco(_meeting_obj,isOpentts) {
        // 没有进行中的会议，只获取会议室信息
        if (!_meeting_obj) {
            _dmStore.meeting.nowmeeting={}
            // 主题更改
            $("body").removeAttr('class');
            $("body").addClass("black");
            $("body,html").removeAttr('style');

            dm.showModule("HHPSY");
            return
        }
        /** 确认操作的会议 */
        _meeting_obj.getDetail().then((res) => {
            /** 当前正在进行中的会议 */ 
            _dmStore.meeting.nowmeeting = _meeting_obj;
            let hasStatus2 = false;
            view.status2Element = null;
            _dmStore.login.clientInit();
            // 获取当前会议下所有的会议议题
            _meeting_obj.getTopics().then(() => {
                $("body").removeAttr('class');
                $("body").addClass("black");
                $("body,html").removeAttr('style');
        
                // 首先检查是否有进行中的议题
                _meeting_obj.topics.forEach((element,index) => {
                    // console.log(,_meeting_obj,_dmApi)
                    // element.getUsers().then(res=>{
                        // console.log(res)
                        dm.showModule("HHPSY");

                        if(element.status == 2) {
                            hasStatus2 = true;
                            view.status2Element = element;

                            console.log(view.status2Element)
                            _meeting_obj.getTopics()

                            if(isOpentts==undefined && isOpentts!=false){
                                dm.showModule("YTTS", view.status2Element);
                            }
                     
                        }

                        if(index==_meeting_obj.topics.length-1){

                            // if(status2Element==null && _meeting_obj.topics.length>0 && _meeting_obj.topics[0].status==2){
                            //     dm.showModule("YTTS", _meeting_obj.topics[0]);
                            // }

                            // 根据检查结果决定执行哪个分支
                            if (hasStatus2) {
                            //  进行中的议题语音播报
                            console.log(isOpentts,'isOpentts',(isOpentts==undefined  && isOpentts!=false),_dmTool.equipmentType.sysType,dm.isStart)
                                if (_dmTool.equipmentType.sysType == 'az' && (dm.isStart || dm.isStart==undefined) && (isOpentts==undefined  && isOpentts!=false)) {
                                    console.log("tts")
                                    _dmClient.set.setTts(view.status2Element.title)
                                }
                            } else {
                                // _dmClient.set.setTts(_meeting_obj.topics[0].title)
                                // dm.showModule("YTTS", _meeting_obj.topics[0]);
                            }
                        }

                      
                    })
                });       
            })

            /** 获取终端对应会议室相关参数 */
            // _dmApi.node.getNodeRoomInfo().then((_room_obj) => {
                // if (_room_obj) {
                    // 主题更改
                  

                    // dm.meetRoomDeploy = _room_obj[0];
                 
                // }
            // });
        // });



 
        
    },

    /** 与客户端进行开始的交互 初始化客户端 以及获取文件时客户端下载 客户端的webscoket连接 */
    clientInit() {
        console.log("初始化客户端")

        console.log("选择人员后第三次websocket连接")

        console.log( _dmTool.equipmentType.sysType,_dmApi.node.nodeType)
        _dmWebsocket.webkitLoad(null);

    },

    // 获取下一场会议
    getNextMeeting() {
        var params={};
        params.meetingStatuses=[_dmApi.config.enums.meetingStatus.notStarted, _dmApi.config.enums.meetingStatus.progress];
        params.openDate=_dmTool.timeStatus.formatDate(_dmTool.timeStatus.sysTime, 7);
        //获取终端关联会议室下的会议
        _dmApi.node.getProgressMeetings(params).then((data) => {
        
            // 给会议列表按照时间来排序
            try {
                data = data.sort(function (a, b) {
                    return a.openTime - b.openTime;
                });
            } catch (error) {
                
            }
            
            for (let index = 0; index < data.length; index++) {

                if(data[index].status == 0){
                    /** 获取下一场会议 */ 
                    _dmStore.meeting.notStartedMeeting = data[index];
                    break
                }
            }

        },false,true);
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