import "./communication.js";
let _dmApi, _dmTool, _dmStore;

var dmWebsocket = {
    /** websocket内容 */
    _commSocket: null,

    webkitLoad: function (visitor, openCallBack) {
        var that = this
        // 解决重连之后又关闭之前的链接问题
        // if (dmWebsocket._commSocket) {
        //     dmWebsocket._commSocket.close(true);
        //     dmWebsocket._commSocket = null;
        // }

        dmWebsocket._commSocket = window.wsc.getWSC({
            // 系统类型
            sysType: _dmTool.equipmentType.sysType,
            // 终端类型
            nodeType: _dmApi.node.nodeType,
            /** websocket地址 */
            servicePath: _dmApi.config.system.websocket,
            /** 终端mac */
            mac: _dmApi.node.mac + that.randomCode(),
            onOpen: function (that) {

                if (openCallBack)
                    openCallBack(that);
                dmWebsocket._commSocket.receive();

            }
            , onMess: function (evt) {

                if (evt.data) {

                    try {
                        var jsonCommand = $.parseJSON(evt.data);
                        if (jsonCommand != null) {
                            /** type头部 */
                            var type = jsonCommand.CommandData.Data.DataMarking;
                            /** data具体数据 */
                            var data = jsonCommand.CommandData.Data.DataContent;
                            var nodeid = jsonCommand.CommandHeader.Visitor.Node;
                            var userId = jsonCommand.CommandHeader.Visitor.User;
                            var commandData = jsonCommand.CommandData.Data;
                            // 排除心跳，只处理有命令头的通信
                            if (type) {
                                that.wsOnMessage(type, data, nodeid, userId, commandData);
                            }
                        }
                    }
                    catch (e) {
                    }
                }
            }
            , onClose: function () {
                // Websocket关闭
            }
            , onStatusChanage: function (status) {

                if (window._status_comm.CONNECT != status) {
                    // console.log("网络状态发生变化，当前状态为：" + status);
                }

                /*  var isConnect = window._status_comm.CONNECT == status;*/
            },
        });

        /** 如果连接信息不存在则自动获取 */
        if (!visitor) {
            visitor = {
                "Rooms": _dmApi.node.roomNos,
                "Meeting": _dmStore.meeting.nowmeeting.id || null,
                "Node": _dmApi.node.id || null,
                "User": _dmApi.user.id || null,
                "LeastUnit": (_dmStore.meeting.nowmeeting.config && _dmStore.meeting.nowmeeting.config.MEETING_UNIT == "meeting") ? true : false,
                /** 设备类型 */
                "ClientType": dm.seekFacilityType(_dmApi.node.nodeType) || null,
                "Mac": dm.mac || null,
            };
        }
        dmWebsocket._commSocket.connect(visitor);
        dmWebsocket._commSocket.receive();
    },

    /** type头部,data具体数据,nodeid发送端 .发送端userIdFrom */
    wsOnMessage: function (type, data, nodeid, userIdFrom, commandData) {

        var wsData = "";
        if (data != "") {
            try {
                wsData = $.parseJSON(decodeURI(data))
            } catch (e) {
                wsData = data;
            }
        }

        /** 获取发送的websocket请求 */
        console.log("接收websocket命令头：" + type);

        // 允许自己处理自己的websocket命令头
        var allowWebsocketList = ["userLeave","nodeShutdown","topicStart"];
        
        if (allowWebsocketList.indexOf(type) != -1) {
            /** 触发命令 */
            this.trigger(type, {
                data: wsData,
                nodeid: nodeid,
                userIdFrom: userIdFrom,
                commandData: commandData
            });
        } else{
            // 处理非自己发送的命令
            if (userIdFrom !== _dmApi.user.id || _dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                /** 触发命令 */
                this.trigger(type, {
                    data: wsData,
                    nodeid: nodeid,
                    userIdFrom: userIdFrom,
                    commandData: commandData
                });
            }
        }
        
    },

    /** 生成一个随机数 */
    randomCode: function () {
        /** 生成一个随机数并存入浏览器session中，不关闭浏览器则持久性定值 */
        var random;
        if (sessionStorage.getItem('socketCode') != null) {
            random = sessionStorage.getItem('socketCode');
        } else {
            /** 时间戳加随机数 */
            random = new Date().getTime() + Math.random();
            sessionStorage.setItem('socketCode', random);
        }
        return random;
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;

        Object.assign(dmWebsocket, _dmTool.triggerBind(true));
    });
})
export default dmWebsocket;
