/*
    Vsion：  3.0.0.4
    Actor：  CSG
*/

//是否自动配置地址
var __isAutoConn = false;
//WEBSOCKET服务端地址
var __servicePath = 'ws://192.168.**.**:8070/socket/init';

+(function ($) {
    'use strict';
    $.fn.wsc = function (__config) {
        var _command = {
            "CommandHeader": {
                "Visitor": {
                    "Room": "DEFAULT",
                    "Meeting": 0,
                    "Node": 0,
                    "User": 0,
                    "VisitTime": Date.now()
                },
                "CommandType": {
                    "Dispatch": 1
                }
            },
            "CommandData": {
                "Data": {
                    "DataMarking": "",
                    "DataContent": ""
                },
                "Target": {
                    "Limit": []
                }
            }
        };
        var _self = this;

        var _config = $.extend({
            onOpen: null,
            onMess: null,
            onClose: null
        }, __config);

        /*包装WEBSOCKET*/
        var _socket = _socket_xm;
        var _releaseEvents = {
            open: null,
            mess: null,
            close: null,
        };

        var _init = function () {
            var that = _self;
            if (_socket) {
                _releaseEvents.open = _socket.events.addOpenEvent(that.onOpen);
                _releaseEvents.mess = _socket.events.addMessEvent(that.onMess);
                _releaseEvents.close = _socket.events.addCloseEvnet(that.onClose);
            }
        };

        /*发送链接请求*/
        this.connect = function (_visitor) {
            var that = this;
            if (_visitor)
                _command.CommandHeader.Visitor = $.extend(_command.CommandHeader.Visitor, _visitor);
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            /*链接命令*/
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Connect;

            that._sendCommand(__command);
            return this;
        }

        /*简易数据发送*/
        this.simpleSend = function (dataMarking, dataContent) {
            var that = this;
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Send;
            __command.CommandData.Data.DataMarking = dataMarking;
            __command.CommandData.Data.DataContent = dataContent;

            that._sendCommand(__command);
        }

        /*向指定会议发送数据*/
        this.sendTo_Meeting = function (dataMarking, dataContent, _meetingID) {
            var that = this;
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Send;
            __command.CommandData.Data.DataMarking = dataMarking;
            __command.CommandData.Data.DataContent = dataContent;
            __commandCommandData.Target.Limit.push(
                {
                    "Type": "Allow",
                    "Meetings": [_meetingID],
                });

            that._sendCommand(__command);
        }

        this.sendTo_Meeting_Nodes_Users = function (dataMarking, dataContent, _meetingID, _users, _nodes) {
            var that = this;
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Send;
            __command.CommandData.Data.DataMarking = dataMarking;
            __command.CommandData.Data.DataContent = dataContent;

            var limit = { "Type": "Allow" };
            if (_meetingID && _meetingID > 0) {
                limit.Meetings = [_meetingID];
            }
            if (_users && _users.length > 0) {
                limit.Users = _users;
            }
            if (_nodes && _nodes.length > 0) {
                limit.Nodes = _nodes;
            }
            __command.CommandData.Target.Limit.push(limit);

            that._sendCommand(__command);
        }

        this.sendTo_Room_Meeting_Nodes_Users = function (dataMarking, dataContent, _roomNo, _meetingID, _users, _nodes) {
            var that = this;
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Send;
            __command.CommandData.Data.DataMarking = dataMarking;
            __command.CommandData.Data.DataContent = dataContent;

            var limit = { "Type": "Allow" };
            if (_roomNo && _roomNo.length > 0) {
                limit.Rooms = [_roomNo];
            }
            if (_meetingID && _meetingID > 0) {
                limit.Meetings = [_meetingID];
            }
            if (_users && _users.length > 0) {
                limit.Users = _users;
            }
            if (_nodes && _nodes.length > 0) {
                limit.Nodes = _nodes;
            }
            __command.CommandData.Target.Limit.push(limit);

            that._sendCommand(__command);
        }

        /*发送并存储数据【发送且存储命令】*/
        this.sendStorage = function (dataMarking, dataContent) {
            var that = this;
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Send_Storage;
            __command.CommandData.Data.DataMarking = dataMarking;
            __command.CommandData.Data.DataContent = dataContent;

            that._sendCommand(__command);
        }

        /*接收数据【释放链接及接收命令以外的所有命令】*/
        this.receive = function () {
            var that = this;
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Receive;

            that._sendCommand(__command);
            return this;
        }

        /*接收数据和存储数据*/
        this.receiveStorage = function () {
            var that = this;
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Receive_Storage;

            that._sendCommand(__command);
            return this;
        }

        /*释放数据*/
        this.replace = function () {
            var that = this;
            /*拷贝命令*/
            var __command = JSON.parse(JSON.stringify(_command));
            __command.CommandHeader.CommandType.Dispatch = _dispatch_comm.Replace;

            that._sendCommand(__command);

        }

        /*关闭*/
        this.close = function (isReal) {
            var that = this;
            if (_releaseEvents.open)
                _releaseEvents.open();
            if (_releaseEvents.mess)
                _releaseEvents.mess();
            if (_releaseEvents.close)
                _releaseEvents.close();

            if (isReal) {
                if (_socket) {
                    that.replace();
                    _socket.close();
                }
            }
        }

        this.onOpen = function () {
            var that = this;

            if (_config.onOpen) {
                _config.onOpen(that);
            }
        }
        this.onMess = function (evt) {
            var that = this;

            if (_config.onMess) {
                _config.onMess(evt);
            }
        }
        this.onClose = function () {
            var that = this;
            if (_config.onClose) {
                _config.onClose(that);
            }
        }

        /*发送命令*/
        this._sendCommand = function (__command) {
            var that = this;
            if (_socket) {
                _socket.send(__command);
            }
        }

        _init();

        return this;
    };
})(jQuery);

function communication_xm(__config) {
    var self = this;
    this._config = $.extend({ "servicePath": "wss://192.168.88.3:8033/WebSocketService.ashx" }, __config);
    this._commands = [];
    this._status = _status_comm.CLOSE;
    this._lastCommand = {
        //连接命令
        connect: null,
        //接收命令
        receive: null
    };
    this._socket = null;
    this._reconnect = {
        isReconn: false,
        errorMaxNum: 100,
        errorNum: 0
    };

    this.events = {
        _open: [],
        _mess: [],
        _close: [],
        addOpenEvent: function (_f) {
            var that = this;
            if (_f) {
                that._open.push(_f);
                return function () {
                    var _i = that._open.indexOf(_f);
                    if (_i > -1) {
                        that._open.splice(_i, 1);
                    }
                };
            }
        },
        addMessEvent: function (_f) {
            var that = this;
            if (_f) {
                that._mess.push(_f);
                return function () {
                    var _i = that._mess.indexOf(_f);
                    if (_i > -1) {
                        that._mess.splice(_i, 1);
                    }
                };
            }
        },
        addCloseEvnet: function (_f) {
            var that = this;
            if (_f) {
                that._close.push(_f);
                return function () {
                    var _i = that._close.indexOf(_f);
                    if (_i > -1) {
                        that._close.splice(_i, 1);
                    }
                };
            }
        }
    };

    self.init();
}
communication_xm.prototype = {
    init: function () {
        var that = this;
        if (that._config.isAutoConn) {
            that._config.servicePath = "ws://" + window.location.hostname + that._config.servicePath.substr(that._config.servicePath.lastIndexOf(":"));
        }
        if (that._socket) {
            if (that._socket.readyState == WebSocket.OPEN) {
                if (that.onOpen)
                    that.onOpen();
            }
        }
        else {
            that.connect();
        }
    }
    , connect: function (__isReconn) {
        var that = this;

        that.close();
        that._reconnect.isReconn = (__isReconn ? true : false);
        that._status = _status_comm.CONNECTTING;

        that._socket = new WebSocket(that._config.servicePath);
        that._socket.onopen = function () {
            that._status = _status_comm.CONNECT;
            that._reconnect.errorNum = 0;

            //在已经连接后才注册关闭事件
            that._socket.onclose = function (evt) {
                if (that._status == _status_comm.CONNECT || that._status == _status_comm.CONNECTTING || that._status == _status_comm.RECONNECT) {
                    if (that.onClose) {
                        that.onClose();
                    }
                    that._status = _status_comm.RECONNECT;
                    that.errerTreat(evt);
                }
                else {
                    that._status = _status_comm.CLOSE;
                    if (that.onClose) {
                        that.onClose();
                    }
                }
            }

            //在连接后才注册错误异常事件
            that._socket.onerror = function (evt) {
                try {
                    that._status = _status_comm.RECONNECT;
                    that.errerTreat(evt);
                } catch (e) { }
            }
            
            if (that._reconnect.isReconn) {
                if(that._lastCommand.connect)
                    that._commands.splice(0, 0, that._lastCommand.connect);
                if(that._lastCommand.receive)
                    that._commands.splice(0, 0, that._lastCommand.receive);
                that._reconnect.isReconn = false;
            }

            if (that._commands && that._commands.length > 0) {
                that.send();
            }

            that.onOpen();
        }
        that._socket.onmessage = function (evt) {
            that.onMessage(evt);
        }
    }
    , send: function (_command) {
        var that = this;

        var _treatCommand = function (___command) {
            if (___command) {
                try {
                    switch (___command.CommandHeader.CommandType.Dispatch) {
                        case _dispatch_comm.Connect: {
                            that._lastCommand.connect = ___command;
                        } break;
                        case _dispatch_comm.Receive: {
                            that._lastCommand.receive = ___command;
                        } break;
                    }
                } catch (e) { }
            }
        }

        if (that._socket && that._socket.readyState == WebSocket.OPEN) {
            //发送待发命令
            if (that._commands && that._commands.length > 0) {
                var cmdLen = that._commands.length;
                for (var i = 0; i < cmdLen; i++) {
                    var __command = that._commands[i];
                    if (__command) {
                        _treatCommand(__command);
                        that._socket.send(JSON.stringify(__command));
                    }
                }

                for (var i = cmdLen - 1; i >= 0; i--) {
                    that._commands.splice(i, 1);
                }
            }
            //发送当前命令
            if (_command) {
                _treatCommand(_command);
                that._socket.send(JSON.stringify(_command));
            }
        }
        else if (that._status == _status_comm.CONNECTTING) {
            //正在连接中
            if (_command) {
                that._commands.push(_command);
            }
        }
        else {
            if (_command) {
                that._commands.push(_command);
            }

            //重新连接
            that.connect(true);
        }
    }
    , close: function () {
        var that = this;

        that._status = _status_comm.CLOSE;
        if (that._socket) {
            that._socket.close();
        }
    }
    //错误处理
    , errerTreat: function (evt) {
        var that = this;
        that._reconnect.errorNum++;

        var _reconnectFun = function () {
            if (that._status == _status_comm.CONNECTTING || that._status == _status_comm.RECONNECT) {
                that.connect(true);
                that._reconnect.errorNum++;

                if (that._reconnect.errorNum <= that._reconnect.errorMaxNum) {
                    setTimeout(_reconnectFun, that._reconnect.errorNum * 1000);
                }
            }

        }
        setTimeout(_reconnectFun, that.errorNum * 1000);
    }

    , onOpen: function () {
        var that = this;
        if (this.events._open) {
            $(this.events._open).each(function (i,_f) {
                _f(that);
            });
        }
    }
    , onMessage: function (evt) {
        var that = this;
        if (this.events._mess) {
            $(this.events._mess).each(function (i, _f) {
                _f(evt, that);
            });
        }
    }
    , onClose: function () {
        var that = this;
        if (this.events._close) {
            $(this.events._close).each(function (i, _f) {
                _f(that);
            });
        }
    }

    /*提示信息*/
    , prompt: function (o) {
        var that = this;
        var _title = o.title || "";
        var _msg = o.msg || "";

        return {
            info: function (title, msg) {
                title = title || _title || "";
                msg = msg || _msg || "";

                alert("提示：" + msg);
            },
            warning: function (title, msg) {
                title = title || _title || "";
                msg = msg || _msg || "";

                alert("警告：" + msg);
            },
            error: function (title, msg) {
                title = title || _title || "";
                msg = msg || _msg || "";

                alert("错误：" + msg);
            },
        };
    }
}

/*连接状态*/
var _status_comm = {
    CLOSE: 0,
    CONNECT:1,
    CONNECTTING: 2,
    RECONNECT:3
}

/*发送命令类型*/
var _dispatch_comm = {
    Connect: 1,
    CallBack: 2,
    Send: 3,
    Replace: 4,
    Prompt: 5,
    Receive: 6,
    Storage: 7,
    Send_Storage: 103007,
    Receive_Storage: 106007
}

var _socket_xm = new communication_xm({ "servicePath": __servicePath, "isAutoConn": __isAutoConn });

