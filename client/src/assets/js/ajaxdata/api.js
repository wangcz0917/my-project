// 数据请求
import dmAjax from './ajax.js';
// 获取枚举值
import ConfigEnum from "./enum.js"

/** API数据交互、存储 */
let _dmClient;

// 接口地址
let dataSource = {
    serverTime: "/system/dateTime",                                         // 获取服务器时间，校准
    auth: "/node/auth",                                                     // 终端授权许可号接口
    apply: "/node/apply",                                                   // 终端申请接入接口
    enums: "/system/enums",                                                 // 全部枚举信息接口
    getValueList: "/system/configuration",                                  // 系统参数配置项接口
    getConfig: "/system/businessParamConfigs",                              // 获取业务参数配置，租户、会议室、会议
    sameParam: "/node/sameScreenParam",                                     // 获取终端同屏参数
    nodeDetail: "/node/detail",                                             // 获取终端详情信息
    voiceWs: "/system/voiceWs",                                             // 取语音识别ws地址
    getRequestUrl: "/voice/getRequestUrl",                                  // 获取语音识别语言路径根目录

    shoutList: "/shout/defindList",                                         // 获取所有呼叫定义
    fileExt: "/system/fileFormat",                                          // 获取文件格式列表

    detail: "/meeting/detail",                                              // 选择会议后 主动调用数据
    selectUserSitDown: "/user/seat",                                        // 选择人员入座接口
    unseat: "/user/leave",                                                  // 人员离座接口
    userLogin: "/user/login",                                               // 用户名密码登录获取会议接口
    userPermiss: "/system/rolePermiss",                                     // 获取参会角色权限
    userInfo: "/user/info",                                                 // 获取用户信息
    editUser: "/user/edit",                                                 // 修改用户信息

    userSign: "/user/sign",                                                 // 人员签到手写签到提交接口

    sendTextShoutSever: "/shout/send",                                      // 提交服务需求
    getUserShout: "/shout/record",                                          // 获取用户会议历史呼叫请求
    notice: "/notice/list",                                                 // 获取用户各类通知接口
    readNotice: "/notice/read",                                             // 读取通知

    changeStatus: "/vote/update",                                           // 修改投票状态接口
    confirmVote: "/vote/determine",                                         // 人员投票接口
    voteResult: "/vote/result",                                             // 投票结果接口 
    voteList: "/vote/list",                                                 // 会议下投票信息与对应的项接口
    commentList: "/vote/comment/list",                                      // 获取投票评议列表

    room_list: "/room/list",                                                // 会议室列表 
    room_node: "/room/nodeList",                                            // 取会议室下终端信息 
    room_node_layout: "/room/node/layoutList",                              // 取会议室下终端布局信息 
    meeting_progresses: "/meeting/list",                                    // 获取会议室中进行的会议列表        
    topic_list: "/topic/list",                                              // 获取会议下议题列表
    topic_attendUsers: "/topic/attendUsers",                                // 获取会议下的议题参会人员
    meeting_participates: "/meeting/list",                                  // 获用用户历史会议
    meetingStatus: "/meeting/updateStatus",                                 // 修改会议状态 
    topicStatus: "/topic/updateStatus",                                     // 修改议题状态 
    mdmGroup: "/meeting/mdmcontrol/list",                                    // MDM组列表
    setMdm: "/meeting/mdmcontrol/active",                                   // 设置MDM组开关
    nodeControl: "/node/control",                                           // 终端控制

    getLayoutTemplate:"/meeting/layoutTemplate",                            // 获取会议后屏
    datum_list_count: "/datum/list/count",                                  // 获取会议资料总数量
    datum_list: "/datum/list",                                              // 获取用户文件
    datum_pages: "/datum/pages",                                            // 获取用户文件页
    datum_catalogue_list: "/datum/catalogue/list",                          // 会议资料目录列表
    save_comment: "/datum/saveComment",                                     // 保存文件批注
    save_img: "/datum/saveImageComment",                                    // 保存图片批注
    save_blank: "/whiteBoard/comment/save",                                 // 保存批注白板
    getWhiteBoardList: "/whiteBoard/comment/list",                          // 获取电子白板批注列表
    getImageCommentList: "/datum/imageComment/list",                        // 获取大图图片批注列表

    getAssignmentByTopicId: "/assignment/getAssignmentByTopicId",           // 获取会议议题任务的数据.
    addAssignment: "/assignment/addAssignment",                             // 议题任务模块中增加议题任务
    getTaskInfo: "/assignment/getAssignment",                               // 根据任务id获取任务详情
    getIsApprovalUser: "/approval/getIsApprovalUser",                       // 增加议题任务时是否需要审批人

    getAllMeetingCount: "/meeting/getAllMeetingCount",                      // 获取个人统计中个人信息的会议统计
    getMeetingStatistics: "/user/meetingStatistics/month",                  // 获取个人统计中获取用户一年中每月的统计数据
    userMeetingCalendar: "/user/meetingStatistics/day",                     // 获取个人统计中获取用户某日到某日的会议日历
    getFileDatumCommentByUser: "/user/history/comment",                     // 获取个人中心文件批注数据
    getAssignmentList: "/assignment/getAssignmentList",                     // 获取个人中心任务数据
    getAssignmentNodeList: "/assignment/getAssignmentNodeList",             // 获取个人中心任务详情数据
    getAssignmentNodeExecute: "/assignment/getAssignmentNodeExecute",       // 获取个人中心执行人的执行历史
    modifyAssignmentNodeExecute: "/assignment/modifyAssignmentNodeExecute", // 修改个人中心任务
    getWorkApprovalList: "/approval/getWorkApprovalList",                   // 获取个人中心审批数据
    getAssignmentByApprovalId: "/assignment/getAssignmentByApprovalId",     // 获取个人中心任务执行详情
    modifyWorkApproval: "/approval/modifyWorkApproval",                     // 审批个人中心 任务、议题、会议
    getAllNodeList: "/approval/getAllNodeList",                             // 个人中心审批记录

    searchAll: "/search/comprehensive",                                     // 综合搜索
    searchChild: "/search/type/page",                                       // 搜索指定类别的项

    saveMeeting: "/meeting/saveMeeting",                                    // 门牌预约会议
    scanLogin: "/user/scanLogin",                                           // 门牌扫码登录
    information: "/information/list",                                       // 门牌获取信息发布列表

    paragraphListByPaging: "/voice/paragraphListByPaging",                   // 查询会议发言记录
    mikeContrl: "/voice/mikeContrl",                                         // 控制语音识别开关
    updateSpeakerForSentence:"/voice/updateSpeakerForSentence",             // 修改句子发言人并注册声纹
    updateSentence:"/voice/updateSentence",                                 // 修改句子
    mikeStatus:"/voice/mikeStatus",                                         // 获取当前会议语音识别状态
    updateSentenceForParagraph:'/voice/updateSentenceForParagraph',         // 整理段落
    addParagraph:"/voice/addParagraph",                                     // 新增段落
    mergeParagraph:"/voice/mergeParagraph",                                 // 合并段落
    deleteParagraph:"/voice/deleteParagraph",                               // 删除段落
    splitParagraphs:"/voice/splitParagraphs",                               // 拆分段落（自编辑句子分段）
    isHadVoicePickup:"/node/isHadVoicePickup",                              // 开启会议时判断当前会议室是否有语音识别
    getMinutesTemplate:"/meeting/minutesTemplate/get",                      // 获取会议纪要模板
    getMinutes:"/meeting/minutes/get",                                      // 获取会议纪要
    saveMinutes:"/meeting/minutes/save",                                    // 保存、修改会议纪要

    uploadLog:"/log/uploadLog",                                              // 文件等日志相关接口
    getMeetConfig:"/system/getConfigList",                                   // 获取会议密级和人员密级的内容
    

}

function dataProxy(_url, _para) {
    //给 _para 加密的地方
    return dmAjax.set(_url, _para).then(function (_data) {
        //给 _data 解密的地方
        return _data;
    });
}

// 确认当前人员信息时调用方法，保存当前人员token
function setAuthCode(authCode) {
    //  保存token信息，当前人员信息保存在token中
    if (authCode) {
        sessionStorage.setItem("Auth_code", authCode);
        _dmClient.set.setAuthCode(authCode)
    }
}

/**
 * 本地数组与更新数组项合并操作，操作会更新本地数据数组，包含对本地数组进行清除splice、更新-assign、添加-PUSH
 * @param {本地数组} __local_array 
 * @param {更新数组} __renow_array 
 * @param {判断条件-方法} __matchFun 
 * @param {更新数据类型转换方法} __typeFun 
 * @param {是否可以清空本地数组} __isEmptyData
 *  * @param {是否只合并数据} __isAddData
 * @returns 
 */
function __array_object_assign(__local_array, __renow_array, __matchFun, __typeFun, __isEmptyData, __isAddData) {
    if (!(__matchFun && __typeFun)) {
        return __renow_array;
    }
    if (__renow_array && __renow_array.length > 0 || __isEmptyData) {
        if (!__isAddData) {
            //移除本地多余数据
            if (__local_array && __local_array.length > 0) {
                for (var i = __local_array.length - 1; i >= 0; i--) {
                    var ___local_item = __local_array[i];
                    var ___find_renow_item = __renow_array.find(___renow_item => { return __matchFun(___local_item, ___renow_item) });
                    if (!___find_renow_item) {
                        //移除数组中不存在的项
                        __local_array.splice(i, 1);
                    }
                }
            }
            else {
                __local_array = __local_array || [];
            }
        }
        //增加或者更新本地数据
        __renow_array.forEach(___renow_item => {
            var ___find_local_item = __local_array.find(___local_item => { return __matchFun(___local_item, ___renow_item) });
            if (___find_local_item) {
                Object.assign(___find_local_item, ___renow_item);
            }
            else {
                __local_array.push(__typeFun(___renow_item));
            }
        });
    }
    else {
        return __renow_array;
    }
}

/***********************Node（终端设备）********************************** */

/**
 * 终端对象
 * @param {终端唯一标识} _mac 
 */
function node_dc(_mac) {
    var _data_def = {
        "mac": _mac || ""
    }

    Object.assign(this, _data_def);

    //绑定用户本地存储KEY
    this._bindUserKey = "node_" + this.mac + "_bindUser";
}

/**
 * 终端授权验证
 * @returns 
 */
node_dc.prototype.auth = function (_type) {
    var that = this;

    var paras = {
        // "nodeType": _type,
        "nodeMac": that.mac
    };

    // 通过mac申请，访问授权接口
    return dataProxy(dataSource.auth, paras)
        .then(function (_data) {
            if (_data.code == 0) {
                // 授权后保存token信息
                if (_data.authCode) {
                    dmApi.Auth_code = _data.authCode;
                    setAuthCode(_data.authCode)
                }

                // 已授权
                Object.assign(that, _data.data);
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 验证终端未授权时，申请终端接入，等待授权
 * @param {终端IP地址，可为空} nodeIp 
 * @param {终端类型} nodeType 
 * @param {终端操作系统类型} nodeSystemType 
 * @returns 
 */
node_dc.prototype.apply = function (nodeIp, nodeType, nodeSystemType) {
    var that = this;
    var paras = {
        "nodeMac": that.mac,
        "nodeIp": nodeIp || '',
        "nodeType": nodeType || '',
        "nodeSystemType": nodeSystemType || dm.sysEnum.nodeSystemEnum.WINDOWS
    };

    // 提交申请授权接口
    return dataProxy(dataSource.apply, paras)
        .then(function (_data) {
            Object.assign(that, _data.data);
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 终端详情
 */
node_dc.prototype.detail = function () {
    var that = this;

    var paras = {
        "nodeId": that.id
    };

    // 获取终端详情信息接口
    return dataProxy(dataSource.nodeDetail, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                Object.assign(dmApi.node, _data.data);
            }

            return _data;
        }).catch(function (_error) {
            return _error;
        });
}


/**
 * 获取语音识别ws地址
 */
node_dc.prototype.getVoiceWs = function () {
    var that = this;
    var paras = {
        "businessId": that.tenantId
    };
    // 获取终端详情信息接口
    return dataProxy(dataSource.voiceWs, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                that.voiceWs = _data.data;
            }
            that.getRequestUrl();
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取语音识别 语言音频根目录
 */
node_dc.prototype.getRequestUrl = function () {
    var that = this;
    var paras = {};
    // 获取终端详情信息接口
    return dataProxy(dataSource.getRequestUrl, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.msg) {
                that.voiceRrequestUrl = _data.msg;
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}


/**
 * 用户入座
 * @param {来宾入座} isGuest 
 * @param {用户id，来宾入座 可为空} userId 
 * @param {会议id} meetingId 
 * @returns 
*/
node_dc.prototype.seatUser = function (isGuest, userId, meetingId) {
    var that = this;
    // 来宾入座，重置userId
    if (isGuest)
        userId = 0;

    var paras = {
        "nodeId": that.id,
        "isGuest": isGuest,
        "userId": userId,
        "meetingId": meetingId
    };

    // 提交用户入座接口
    return dataProxy(dataSource.selectUserSitDown, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                // 人员名称加上密级
      
                setAuthCode(_data.authCode);
                if (_data.data.id == dmApi.user.id) {
                    _data.data.optionName= dm.setlevelUserName(_data.data.encryptLevel,true)
                    Object.assign(dmApi.user, _data.data);
                }
                else {
                    dmApi.user = new user_dc(_data.data);
                }
                // 获取用户中英文语言类型
                dmApi.user.getUserLanguage();
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/** 
 * 用户离座
 * @param {用户id，来宾入座} userId 
 * @param {会议id} meetingId 
 * @returns 
 */
node_dc.prototype.unSeatUser = function (userId, meetingId, nodeId) {
    var that = this;
    var paras = {
        "userId": userId,
        "nodeId": nodeId || that.id,
        "meetingId": meetingId
    };
    return dataProxy(dataSource.unseat, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) {
                Object.assign(dmApi.user, _data.data);
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/** 
 * 获取会议密级和人员密级的内容
 * @param {"USER_LEVEL_CONFIG":会议与文件的密级,'USER_LEVEL_CONFIG':用户的密级} configNo 
 * @returns 
 */
node_dc.prototype.getMeetConfig = function (configNo) {
    var that = this;
    var paras = {
        "configNo": configNo,
    };
    return dataProxy(dataSource.getMeetConfig, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) {
                Object.assign(dmApi.user, _data.data);
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 检测终端是否有绑定用户，即终端是否有用户登录
 * @returns 返回终端绑定的用户对象，如果对象为NULL，则表示未绑定
 */
node_dc.prototype.checkUser = function () {
    var that = this;
    if (dm.isInClient) {
        var _user;
        return dmAjax.customStorage(that._bindUserKey).get()
            .catch((_str_user) => {
                if (_str_user && _str_user != "") {
                    _user = new user_dc().fromString(_str_user);
                }
                return _user;
            });
    }
    else {
        return new Promise(function (resolve, reject) {
            var _user = new user_dc();
            resolve(_user)
        })
    }
}
/**
 * 绑定之前登录过的用户
 * @param {*} _user 
 */
node_dc.prototype.bindLoginUser = function (_user) {
    if (_user) {
        dmApi.user = new user_dc(_user);
        // 获取用户中英文语言类型
        dmApi.user.getUserLanguage();
    }
}
/**
 * 终端绑定用户,用户登录后与终端绑定一下
 * @param {*} _user 
 */
node_dc.prototype.bindUser = function (_user) {
    var that = this;
    if (_user) {
        dmApi.user = _user;
        if (dm.isInClient) {
            dmAjax.customStorage(that._bindUserKey).set(_user);
        }
            
        // 获取用户中英文语言类型
        dmApi.user.getUserLanguage();
    }
}

/** 终端解除用户绑定 */
node_dc.prototype.unBindUser = function () {
    var that = this;
    if (dm.isInClient) {
        dmAjax.customStorage(that._bindUserKey).set("");
    }
    //清除与该用户有关的本地数据

    // 清空用户数据
    dmApi.user = new user_dc();
}

/**
 * 获取终端关联会议室的会议
 * @returns 
 */
node_dc.prototype.getProgressMeetings = function (params, rooms, isReturnList) {
    var that = this;
    // 状态默认为预开始、进行中的会议
    var meetingStatuses = [dmApi.config.enums.meetingStatus.prepare, dmApi.config.enums.meetingStatus.progress];
    // 会议开始日期
    var openDate = null;
    // 会议结束日期
    var closeDate = null;
    // 门牌端需要获取指定时间下这个会议室中进行中、待审批、未开始的会议
    if (params) {
        meetingStatuses = params.meetingStatuses;
        openDate = params.openDate;
        closeDate = params.openDate;
    }

    var paras = {
        "roomNos": that.roomNos,
        "meetingStatuses": meetingStatuses,
        "openDate": openDate,
        "closeDate": closeDate,
    };
    if (params && params.pageNo && params.pageSize) {
        paras.pageNo = params.pageNo
        paras.pageSize = params.pageSize
    } else{
        paras.pageNo = 1;
        paras.pageSize = -1;
    }
    // 获取指定会议室下进行中的会议
    if (rooms) {
        paras.roomNos = rooms;
    }

    return dataProxy(dataSource.meeting_progresses, paras)
        .then(function (_data) {

            // 是否不合并数据，直接返回
            if (isReturnList && _data
                && _data.code == 0
                && _data.data
                && _data.data.length > 0) {
                // 有安全等级的会议不显示会议名称
                dm.secrecyNotMeetingName(_data.data);
                return _data.data;
            }

            dmApi.meetings.length = 0;


            if(_data
                && _data.code == 0
                && _data.data   
                && _data.data.length==0){

                dmApi.config.getRooms(that.roomNos, false).then((res) => {
                    dmApi.node.roomNames=res[0].name   
                });
            }
   
            if (_data
                && _data.code == 0
                && _data.data   
                && _data.data.length > 0) {

                // 会议名称去除非大屏时的大屏换行符
                dm.deleteBigScreenLineBreak(_data.data);

                __array_object_assign(dmApi.meetings
                    , _data.data
                    , (_local_item, _renow_item) => _local_item.id == _renow_item.id
                    , _renow_item => new meeting_dc(_renow_item));

                // 有安全等级的会议不显示会议名称
                dm.secrecyNotMeetingName(dmApi.meetings);

                let roomNos = [];
                dmApi.meetings.map((item) => {
                    item.roomNames = [];
                    roomNos.push(...item.roomNos)
                })

                // 获取会议的会议室
                return dmApi.config.getRooms(roomNos, false).then((res) => {
                    res.map((item) => {
                        dmApi.meetings.map((list) => {
                            if (list.roomNos.indexOf(item.roomNo) != -1) {
                                list.roomNames.push(item.name)
                            }
                        })
                    })
                    return dmApi.meetings;
                });
            }
            else {
                return _data;
            }
        }).catch(function (_error) {
            return _error;
        });
}

// 获取终端关联会议室的信息
node_dc.prototype.getNodeRoomInfo = function () {
    var that = this;
    return dmApi.config.getRooms(that.roomNos, false);
}
// 获取终端同屏参数
node_dc.prototype.getSameParam = function (_meetingId, _nodeId) {
    var that = this;
    var paras = {
        // 会议id
        "meetingId": _meetingId,
        // 要同屏的终端id
        "sendNodeId": _nodeId,
        // 指定向对应的终端进行同屏
        "receiveNodeIds": [],
    };

    return dataProxy(dataSource.sameParam, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/* 
    门牌端预约会议
    roomNo: 会议室编号
    meetingName: 预约会议名称
    startDate： 开始时间
    endData： 结束时间
*/
node_dc.prototype.saveMeeting = function (params, isAssign) {

    var that = this;
    var paras = {
        "roomNo": that.roomNos[0],
        "meetingName": params.meetingName,
        "startDate": params.startDate,
        "endData": params.endData,
    };

    return dataProxy(dataSource.saveMeeting, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                if (isAssign) {
                    __array_object_assign(dmApi.meetings
                        , [_data.data]
                        , (_local_item, _renow_item) => _local_item.id == _renow_item.id
                        , _renow_item => new meeting_dc(_renow_item));
                }
            }
            return _data;

        }).catch(function (_error) {
            return _error;
        });
}

/* 门牌获取信息发布 */
node_dc.prototype.getInformation = function (params, isAssign) {
    var that = this;
    var paras = {};
    return dataProxy(dataSource.information, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;

        }).catch(function (_error) {
            return _error;
        });
}





/*****************************User（人员）********************************************* */

function user_dc(_paras) {
    var that = this;
    // 人员名称加上密级
    if(_paras){
        _paras.optionName= dm.setlevelUserName(_paras.encryptLevel,true);
    }

    var _data_def = {
        //登录方式 account（账户）/seating（入座）/face（人脸）/fingerprint（指纹）非seating 表示为登录用户
        loginType: "seating",
        // 审批会议数据
        infoApprovalList: [],
        // 个人中心批注列表
        infoFileList: [],
        // 电子白板批注列表
        whiteBoardImgList: [],
        // 大图批注列表
        bigImgList:[],
        // 日志记录列表
        LogCenterList: [],
        // 日志记录定时器
        logTime: null,
    }

    Object.assign(this, _data_def);

    if (_paras) {
        Object.assign(this, _paras);
    }
}

user_dc.prototype.toString = function () {
    return JSON.stringify(this);
}

// 获取人员中英文类型
user_dc.prototype.getUserLanguage = function () {
    let that = this;
    if (that.id) {
        dmApi.user.getUserInfo(false, that.id).then((res)=>{
            if (res.code == 0) {
                // 获取人员语言类型后，本地已储存过的类型和获取道的语言类型不同，则刷新页面
                that.userLanguage = res.data.userLanguage;
                let langType = "zh";
                let clientType = 0;
                if (that.userLanguage == 2) {
                    langType = "en";
                    clientType = 1;
                }
                setTimeout(()=>{
                    let lang = window.localStorage.getItem("lang");
                    if ((!lang && langType == "en") || (lang && langType != lang)) {
                        window.localStorage.setItem("lang", langType);
                        dmStore.downfile.stopDownloadFile();
                        window.location.reload();
                    }
                }, 200);
                // 设置客户端语言,0中文、1英文
                _dmClient.set.setLanguage(clientType);
            }
        })
    }
}

user_dc.prototype.fromString = function (_str_json_data) {
    var that = this;
    if (_str_json_data && _str_json_data != "") {
        try {
            var _obj = JSON.parse(_str_json_data);
            if (_obj) {
                for (let key in _obj) {
                    if (typeof _obj[k] != "function") {
                        that[k] = obj[k];
                    }
                }
            }

            return that;
        } catch (e) {
            return null;
        }
    }
    else {
        return null;
    }
}

/**
 * 用户登录
 * @param {用户账户} userCode 
 * @param {用户密码} password 
 * @param {是否更新数据} isRenew 
 */
user_dc.prototype.login = function (userCode, password, isRenew, cardNumber, userId) {
    var that = this;
    var paras = {
        "userCode": userCode || "",
        "password": password || "",
        "cardNumber": cardNumber || "",
        "userId": userId || "", 
    };

    return dataProxy(dataSource.userLogin, paras)
        .then(function (_data) {
            if (!isRenew) {
                if (_data && _data.code == 0) {
                    Object.assign(that, _data.data);
                    setAuthCode(_data.authCode);
                }
                // 账号登录之后再去调用是否有审批数据
                if (that.loginType != dmApi.config.enums.loginType.seating) {
                    // 获取是否还有审批数据
                    dmApi.user.getIsApprovalFlag();
                }
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/* 
    门牌端扫码登录
    nodeId：终端id
    userId：用户id
*/
user_dc.prototype.scanLogin = function (params) {

    var that = this;
    var paras = {
        "nodeId": dmApi.node.id,
        "userId": params.userId,
    };

    return dataProxy(dataSource.scanLogin, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) {

                Object.assign(that, _data.data);
                setAuthCode(_data.authCode);
            }
            return _data;

        }).catch(function (_error) {
            return _error;
        });
}


// 获取用户的所有会议
user_dc.prototype.getMeetings = function (startDate, endDate, params) {
    var that = this;
    let meetingStatuses = [
        dmApi.config.enums.meetingStatus.progress,
        dmApi.config.enums.meetingStatus.notStarted,
        dmApi.config.enums.meetingStatus.prepare,
        dmApi.config.enums.meetingStatus.ended,
        dmApi.config.enums.meetingStatus.SHZ
    ]
    var paras = {
        "openDate": startDate || '',
        "closeDate": endDate || '',
        "meetingStatuses": meetingStatuses,
        "attendUserId": that.id,
        "pageNo": params ? params.pageNo : 1,
        "pageSize": params ? params.pageSize : -1,
    };

    return dataProxy(dataSource.meeting_participates, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data) {
                
                // 会议名称去除非大屏时的大屏换行符
                dm.deleteBigScreenLineBreak(_data.data);

                let __isAddData = true;
                if (params.pageNo == 1) {
                    __isAddData = false
                    dmApi.meetings.length = 0;
                }
                
                __array_object_assign(dmApi.meetings
                    , _data.data
                    , (_local_item, _renow_item) => _local_item.id == _renow_item.id
                    , _renow_item => new meeting_dc(_renow_item)
                    , _data.data.length == 0 ? true : false
                    , __isAddData);

                // 有安全等级的会议不显示会议名称
                dm.secrecyNotMeetingName(dmApi.meetings);

                // 通过排序号进行排序
                // dmApi.meetings.sort((a, b) => a.sort - b.sort);

                // 门牌端不去请求会议的会议室
                if (dmApi.node.nodeType == dm.sysEnum.nodeType.doorPlate) {
                    return _data;
                }

                let roomNos = [];
                dmApi.meetings.map((item) => {
                    item.roomNames = [];
                    roomNos.push(...item.roomNos)
                })

                _data.data.map((item) => {
                    item.roomNames = [];
                })

                // 获取会议的会议室
                return dmApi.config.getRooms(roomNos, false).then((res) => {
                    res.map((item) => {
                        dmApi.meetings.map((list) => {
                            if (list.roomNos.indexOf(item.roomNo) != -1) {
                                list.roomNames.push(item.name)
                            }
                        })
                        _data.data.map((list) => {
                            if (list.roomNos.indexOf(item.roomNo) != -1) {
                                list.roomNames.push(item.name)
                            }
                        })
                    })
                    return _data.data;
                });
            }
            else {
                return _data;
            }
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取用户人员信息
 * @param {人员id} id 
 */
user_dc.prototype.getUserInfo = function (_data, id) {
    var that = this;
    var paras = {
        "userId": id || dmApi.user.id
    };

    return dataProxy(dataSource.userInfo, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) {
                _data.data.optionName= dm.setlevelUserName(_data.data.encryptLevel,true)
                // Object.assign(that, _data.data);
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 修改用户人员信息
 * @param {人员id} id 
 * @param {用户语言} userLanguage 
 */
user_dc.prototype.setEditUser = function (params) {
    var that = this;
    var paras = {
        "userId": params.id || dmApi.user.id,
        "userLanguage": params.userLanguage
    };

    return dataProxy(dataSource.editUser, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) {
                // Object.assign(that, _data.data);
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/** 
 * 用户手写签到 
 * @param {会议id} meetingId 
 * @param {签到图片} signImg 
 */
user_dc.prototype.setUserSign = function (meetingId, signImg) {
    var that = this;
    var paras = {
        userId: dmApi.user.id,
        meetingId: meetingId,
        signature: signImg || ""
    };

    return dataProxy(dataSource.userSign, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取用户与会务的交流内容 呼叫服务记录与会议通知混合
 * @param {Object} _params 
 */
user_dc.prototype.getWaitChat = function (_params) {
    var that = this;
    var waitList = [];
    // 取呼叫历史
    var getCallHistory = async function () {
        var paras = {
            meetingId: _params.meetingId,
            status: null,
        };
        return await that.getUserShout(paras).then((_data) => {
            if (_data && _data.code == 0 && _data.data && _data.data.length > 0) {
                for (var i = 0; i < _data.data.length; i++) {
                    waitList.push({
                        time: _data.data[i].createTime,
                        userId: dmApi.user.id,
                        t: _data.data[i].memo
                    })
                }
            }

        })
    }

    // 取会议通知历史
    var noReadNum = 0;
    var userNotice = [];
    var getMeetingNotice = async function () {
        var paras1 = {
            meetingId: _params.meetingId,
            noticeTypes: [dmApi.config.enums.noticeType.meeting]
        }
        return await that.getUserNotice(paras1).then((_data) => {
            if (_data && _data.code == 0 && _data.data && _data.data.length > 0) {
                for (var i = 0; i < _data.data.length; i++) {
                    waitList.push({
                        time: _data.data[i].time,
                        userId: 0,
                        t: "" + _data.data[i].title + " " + "<br>" + _data.data[i].content
                    })
                    // 未读消息数量
                    if (!_data.data[i].isRead) {
                        noReadNum++
                        userNotice.push(_data.data[i])
                    }
                }
            }

        })
    }
    var callList = getCallHistory();
    var noticeList = getMeetingNotice();
    return Promise.all([callList, noticeList]).then((_data) => {

        // 按时间戳排序
        waitList.sort((a, b) => a.time - b.time);

        return {
            data: waitList,
            userNoReadNoticeList: userNotice,
            noReadNum: 0
        };
    })
}

/**
 * 获取用户会议历史呼叫记录
 * @param {Object} _status
 */
user_dc.prototype.getUserShout = function (_params) {
    var that = this;
    var paras = {
        userId: dmApi.user.id,
        meetingId: _params.meetingId,
        // dmAjax.config.enums.shoutStatus.UNPROCESSED // 未处理  0 UNPROCESSED ; 已处理 1 PROCESSED
        status: _params.status,
    };

    return dataProxy(dataSource.getUserShout, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });

}
/**
 * 获取用户所有通知（分页可选）
 * @param {*} _params 
 * meetingId 必需
 * userId 必需
 * noticeTypes 枚举值【通知类型】 可选
 *    会议通知 0 meeting
 *    预约待审核 1 waitAudit
 *    预约通过 2 passAudit
 *    预约拒绝 3 noPassAudit
 *    会议取消 4 meetingCancel
 *    会议开始通知 5 meetingStart
 *    流程待审核 6 approvalWait
 *    流程审核通过 7 approvalPass
 *    流程审核拒绝  8 approvalRefuse
 *    任务待执行 9 assignmentWait
 * pageNo 分页-当前页 可选
 * pageSize 分页-每页条数 可选
 * isWeChat 可选 是否是微信请求，是则需要不设置查询通知类型的限制数据
 */
user_dc.prototype.getUserNotice = function (_params) {
    var that = this;
    var paras = {
        userId: dmApi.user.id,
        meetingId: _params.meetingId,
        noticeTypes: _params.noticeTypes,
    };

    return dataProxy(dataSource.notice, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 读取通知
 * @param {Array} noticeIds 
 * @returns 
 */
user_dc.prototype.readChat = function (noticeIds) {
    var that = this;
    var paras = {
        userId: dmApi.user.id,
        noticeIds: noticeIds
    };

    return dataProxy(dataSource.readNotice, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
/**
 * 发送用户呼叫服务
 * @param {Object} _params
 */
user_dc.prototype.setShout = function (_params) {
    var that = this;
    var paras = {
        userId: dmApi.user.id,
        meetingId: _params.meetingId,
        nodeId: dmApi.node.id,
        // 枚举值【呼叫类型】 必需
        type: _params.type || dmApi.config.enums.shoutType.WZ,
        // 需要发送的呼叫定义id
        defineId: _params.id,
        // 自定义文字呼叫内容
        content: _params.content,
        // 手写图片base64
        handwrite: _params.img || "",
    };

    return dataProxy(dataSource.sendTextShoutSever, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/** 获取用户的会议统计信息数量 */
user_dc.prototype.getCount = function () {
    var that = this;
    var paras = {
        userId: dmApi.user.id
    };
    return dataProxy(dataSource.getAllMeetingCount, paras)
        .then(function (_data) {
            that.infoCount = _data.data
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取用户的月的数据统计
 * @year 年份
 */
user_dc.prototype.getMonthStatistics = function (_params) {
    var that = this;
    var paras = {
        userId: dmApi.user.id,
        year: _params.year
    };
    return dataProxy(dataSource.getMeetingStatistics, paras)
        .then(function (_data) {
            that.infoMonthStatistics = _data.data;
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取用户某天的会议数据
 * @_params userId 人员id
 * @_params openDate 开始时间
 * @_params closeDate 结束时间
 */
user_dc.prototype.getUserMonthMeetingList = function (_params) {
    var that = this;
    let meetingStatuses = [
        dmApi.config.enums.meetingStatus.progress,
        dmApi.config.enums.meetingStatus.notStarted,
        dmApi.config.enums.meetingStatus.prepare,
        dmApi.config.enums.meetingStatus.ended,
    ]
    var paras = {
        "openDate": _params.openDate || '',
        "closeDate": _params.closeDate || '',
        "meetingStatuses": meetingStatuses,
        "attendUserId": that.id,
        "pageNo": 1,
        "pageSize": -1,
    };

    return dataProxy(dataSource.meeting_participates, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {

                // 会议名称去除非大屏时的大屏换行符
                dm.deleteBigScreenLineBreak(_data.data);

                that.infoMeetingList = [];

                __array_object_assign(that.infoMeetingList
                    , _data.data
                    , (_local_item, _renow_item) => _local_item.id == _renow_item.id
                    , _renow_item => new meeting_dc(_renow_item));

                // 有安全等级的会议不显示会议名称
                dm.secrecyNotMeetingName(that.infoMeetingList);


                let roomNos = [];
                that.infoMeetingList.map((item) => {
                    item.roomNames = [];
                    roomNos.push(...item.roomNos)
                })

                // 获取会议的会议室
                return dmApi.config.getRooms(roomNos, false).then((res) => {
                    res.map((item) => {
                        that.infoMeetingList.map((list) => {
                            if (list.roomNos.indexOf(item.roomNo) != -1) {
                                list.roomNames.push(item.name)
                            }
                        })
                    })
                    return that.infoMeetingList;
                });

                // 获取会议的会议室
                // return Promise.all(that.infoMeetingList.map((___meeting_data) => {
                //     return ___meeting_data.getRooms(false);
                // })).then(() => {
                //     return _data;
                // });
            }
            else {
                return _data;
            }
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取用户的月会议日历数据
 * @_params userId 人员id
 * @_params startDate   开始时间
 * @_params endDate     结束时间
 */

user_dc.prototype.userMeetingCalendar = function (_params) {
    var that = this;
    var paras = {
        "userId": dmApi.user.id,
        "startDate": _params.startDate || '',
        "endDate": _params.endDate || '',
    };

    return dataProxy(dataSource.userMeetingCalendar, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                that.infoMeetingCalendar = _data.data;
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取个人中心的批注文件列表
 * @_params userId 人员id
 * @_params keyword  搜索内容
 */

user_dc.prototype.getFileDatumCommentByUser = function (_params) {
    var that = this;
    var paras = {
        "userId": dmApi.user.id,
        "search": _params.search,
        "pageNo": _params.pageNo,
        "pageSize": _params.pageSize,
    };

    return dataProxy(dataSource.getFileDatumCommentByUser, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                let __isAddData = true;
                if (_params.pageNo == 1) {
                    __isAddData = false
                }
                __array_object_assign(that.infoFileList
                    , _data.data
                    , (_local_item, _renow_item) => _local_item.meetingDatumId == _renow_item.meetingDatumId
                    , _renow_item => new datum_dc(_renow_item)
                    , _data.data.length == 0 ? true : false
                    , __isAddData);
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取个人中心的任务列表
 * @_params userId 人员id
 * @_params keyword  搜索内容
 */

user_dc.prototype.getAssignmentList = function (_params) {
    var that = this;
    var paras = {
        "keyword": _params.keyword,                 // 搜索
        "initiateUserId": _params.initiateUserId,           // 发起任务的用户ID
        "dutyUserId": _params.dutyUserId,                   // 负责人用户ID
        "executeUserId": _params.executeUserId,             // 执行人用户id
        "type": _params.type,                        // 议题任务
        "pageNo": _params.pageNo,
        "pageSize": _params.pageSize,
    };

    return dataProxy(dataSource.getAssignmentList, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                if (_params.pageNo == 1) {
                    that.infoAssignmentList = _data.data.records;
                } else {
                    that.infoAssignmentList = that.infoAssignmentList.concat(_data.data.records);
                }
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 获取个人中心任务执行人详情数据
user_dc.prototype.getAssignmentNodeList = function (_params) {
    var that = this;
    var paras = {
        "assignmentId": _params.assignmentId,                 // 任务id
    };

    return dataProxy(dataSource.getAssignmentNodeList, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
// 获取个人中心执行人详情
user_dc.prototype.getAssignmentNodeExecute = function (_params) {
    var that = this;
    var paras = {
        "assignmentNodeExecuteId": _params.assignmentNodeExecuteId, // 执行人列表id
    };

    return dataProxy(dataSource.getAssignmentNodeExecute, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
// 修改个人中心任务
user_dc.prototype.modifyAssignmentNodeExecute = function (_params) {
    var that = this;
    var paras = _params;

    return dataProxy(dataSource.modifyAssignmentNodeExecute, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) {
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 获取个人中心审批列表
user_dc.prototype.getWorkApprovalList = function (_params, isAssignment) {
    var that = this;
    var paras = {
        "keyword": _params.keyword,                 // 搜索
        "pageNo": _params.pageNo,
        "pageSize": _params.pageSize,
        "relationType": _params.relationType,       // 类型
        "approvalUser": dmApi.user.id,
        "workflowApprovalStatusList": _params.workflowApprovalStatusList,   // 状态
    };

    return dataProxy(dataSource.getWorkApprovalList, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {

                // 会议名称去除非大屏时的大屏换行符
                if (_params.relationType[0] == 0) {
                    dm.deleteBigScreenLineBreak(_data.data.records);
                }

                if (isAssignment) {
                    let __isAddData = true;
                    if (_params.pageNo == 1) {
                        __isAddData = false
                    }
                    __array_object_assign(that.infoApprovalList
                        , _data.data.records
                        , (_local_item, _renow_item) => _local_item.id == _renow_item.id
                        , _renow_item => new meeting_dc(_renow_item)
                        , _data.data.records.length == 0 ? true : false
                        , __isAddData);
                }
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 获取是否有待审批数据
user_dc.prototype.getIsApprovalFlag = function (callback) {
    var that = this;
    var paras = {
        "pageNo": 1,
        "pageSize": 1,
        "workflowApprovalStatusList": [2],   // 待审批状态
        "approvalUser": dmApi.user.id,
    };
    that.isApprovalFlag = false
    return dataProxy(dataSource.getWorkApprovalList, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data.records && _data.data.records.length > 0) {
                that.isApprovalFlag = true;
            }
            if (callback) {
                callback();
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
// 获取任务执行人详情
user_dc.prototype.getAssignmentByApprovalId = function (_params) {
    var that = this;
    var paras = {
        "approvalId": _params.approvalId,    // 根据审批id获取到任务详情
    };

    return dataProxy(dataSource.getAssignmentByApprovalId, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}


// 获取任务详情
user_dc.prototype.getTaskInfo = function (id) {
    // 任务id
    var paras = {
        "assignmentId": id,
    };
    return dataProxy(dataSource.getTaskInfo, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {

            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });

}

// 进行审批会议、议题、任务
user_dc.prototype.modifyWorkApproval = function (_params) {
    var that = this;
    var paras = {
        "workflowApprovalStatus": _params.workflowApprovalStatus,     // 审批状态
        "workflowApprovalOpinion": _params.workflowApprovalOpinion,   // 审批备注
        "workflowId": _params.workflowId,                             // 工作流id
        "approvalUser": _params.approvalUser,                          // 审批用户
        "workflowNodeId": _params.workflowNodeId,                      // 工作流节点id
        "approvalId": _params.approvalId,                              // 审批id
        "relationId": _params.relationId,                             // 所属会议/议题/任务id
    };

    return dataProxy(dataSource.modifyWorkApproval, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
/**
 * 个人中心审批记录
 * @param {*} _params 
 * meetingId：获取会议审批流程  
 * approvalId：获取任务、议题审批流程 
 * @returns 
 */
user_dc.prototype.getAllNodeList = function (_params) {
    var that = this;
    var paras = {};
    if (_params.meetingId) {
        paras.meetingId = _params.meetingId;
    }

    if (_params.approvalId) {
        paras.approvalId = _params.approvalId;
    }

    return dataProxy(dataSource.getAllNodeList, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 综合搜索
user_dc.prototype.searchAll = function (params) {
    var that = this;
    var paras = {
        "search": params.search,
        "meetingId": params.meetingId
    };

    return dataProxy(dataSource.searchAll, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
/**
 * 搜索内容
 * @param {*} _params 
 *  "type": "",
 *  "search": "",
 *  "pageIndex": { 
 *      id: ,
 *      createTime: 
 *  }
 * @returns 
 */
user_dc.prototype.searchChild = function (_params) {
    var that = this;
    var paras = {
        "type": _params.type,
        "search": _params.search,
        "pageSize": 100,
        "pageIndex": _params.pageIndex,
        "meetingId": _params.meetingId,
    };

    return dataProxy(dataSource.searchChild, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 保存图片批注
user_dc.prototype.saveImgComment = function (_params) {
    var that = this;
    var paras = {
        "userId": that.id,
        "meetingDatumId": _params.meetingDatumId,
        "imageBase64": _params.imageBase64
    };

    return dataProxy(dataSource.save_img, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 保存白板批注图片
user_dc.prototype.saveBlankComment = function (_params) {
    var that = this;
    var paras = {
        "userId": that.id,
        "meetingId": _params.meetingId,
        "imageBase64": _params.imageBase64,
        "topicId": _params.topicId,
    };

    return dataProxy(dataSource.save_blank, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
// 获取电子白板批注列表
user_dc.prototype.getWhiteBoardList = function (_params) {
    var that = this;
    var paras = {
        "userId": that.id,
        "meetingId": _params.meetingId,
        "whiteBoardRecordId": _params.id,
    };
    return dataProxy(dataSource.getWhiteBoardList, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { 
                if (_params.id) {
                    that.whiteBoardImgList = that.whiteBoardImgList.concat(_data.data);
                } else{
                    that.whiteBoardImgList = _data.data;
                }
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 获取大图图片批注列表
user_dc.prototype.getImageCommentList = function (_params) {
    var that = this;
    var paras = {
        "userId": that.id,
        "meetingId": _params.meetingId,
        "imageCommentIds": _params.ids,
    };
    return dataProxy(dataSource.getImageCommentList, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { 
                if (_params.ids) {
                    that.bigImgList = that.bigImgList.concat(_data.data);
                } else{
                    that.bigImgList = _data.data;
                }
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**获取议题列表 */
user_dc.prototype.getDatumList = function (params) {
    var paras = {
        "meetingId": params.meetingId,
        "topicIds": [params.topicId],
        "userId": dmApi.user.id,
    };

    return dataProxy(dataSource.datum_list, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data) {

            }

            return _data.data;
        }).catch(function (_error) {
            return _error;
        });
}


/**
 * 操作部分数据日志接口
 * @param {日志事件} logEvent 
 * @param {日志等级：1信息 2 警告 3报错 4致使错误 5调试} logLevel 
 * @param {日志简介} logTitle 
 * @param {日志描述} logMemo 
 * @param {日志数据（可选} logData 
 * @param {操作用户} optUser 
 * @param {操作终端IP} localIp 
 * @param {来源系统} systemId 
 * @param {来源模块} sourceModule 
 * @param {是否增加数据} isReturnData 
 * @param {租户id} tenantId 
 * @param {创建人员id} creator 
 * @param {更新人员id} updater 
 */
user_dc.prototype.setUploadLog = function (params) {

    if(dmApi.node.nodeType == dm.sysEnum.nodeType.elevator || dmApi.node.nodeType == dm.sysEnum.nodeType.pad){
        var that = this;
        // 断网，联网调用，断网进行清除定时器，联网进行上传离线日志数据
        if (!params.isReturnData) {
            var paras = {
                "logEvent": params.logEvent,
                "logLevel": params.logLevel,
                "logTitle": params.logTitle,
                "logMemo": params.logMemo,
                "logData": "",
                "optUser": that.id,
                "hostIp": dm.localIp,
                "systemId": "",
                "sourceModule": params.sourceModule,
                "tenantId": dmApi.node.tenantId,
                "creator": that.id,
                "updater": that.id,
            };
        
            that.LogCenterList.push(paras)
        
            localStorage.setItem("logData", JSON.stringify(that.LogCenterList));
        }
    
        // 离线不进行上传
        if (!dm.isOnline) {
            clearInterval(that.logTime);
            that.logTime = null;
            return
        }
    
        // // 有上传日志定时器时不进行上传   暂时去除30秒延迟
        // if (that.logTime) {
        //     return;
        // }
    
        // 数据为空时不进行上传
        if (that.LogCenterList.length == 0) {
            clearInterval(that.logTime);
            that.logTime = null;
            return
        }
    
        // that.logTime = setInterval(() => {
            let LogCenterList = localStorage.getItem("logData");
            if (!LogCenterList) {
                clearInterval(that.logTime);
                that.logTime = null;
                return;
            }
    
            // 获取到数据后进行进行清空数据
            that.LogCenterList = [];
            localStorage.setItem("logData", "");
            clearInterval(that.logTime);
            that.logTime = null;
            
            return dataProxy(dataSource.uploadLog, { LogCenterList })
                .then(function (_data) {
                    if (_data
                        && _data.code == 0
                        && _data.data) {
    
                    }
    
                    return _data.data;
                }).catch(function (_error) {
                    return _error;
                });
    
        // }, 30000);
    }
}


/*****************************Meeting************************************** */

/**
 * 会议对象
 * @param {会议参数} _paras 
 */
function meeting_dc(_paras) {

    if(_paras) {
        _paras.meetingName= _paras.meetingName + dm.setlevelMeetingName(_paras.encryptLevel,null,_paras.meetingName)
    }


    var _data_def = {
        // 会议室集合
        roomNos: [],
        isFileEncry: false,
        // 自定义属性
        extendProperties: [],
        config: {},
        // 自定义布局数据
        customData: {},
        // 议题
        topics: [],
        // 投票
        votes: [],
        // 消息
        notice: []
    }

    Object.assign(this, _data_def);

    if (_paras) {
        Object.assign(this, _paras);
    }
}

// 通过用户确认当前查看的会议，查找会议详细，且如果最小单位为议题，获取当前进行中的议题对象
meeting_dc.prototype.getDetail = function (params) {
    var that = this;
    let id = that.id;
    if (params && params.id) {
        id = params.id;
    }

    var paras = { "meetingId": id };

    return dataProxy(dataSource.detail, paras).then(function (_data) {
        if (_data && _data.code == 0) {
            _data.data.meetingName= _data.data.meetingName + dm.setlevelMeetingName(_data.data.encryptLevel,null,_data.data.meetingName)
            // 去会议室NULL值
            _data.data.roomNos = _data.data.roomNos.filter(item => item !== null);
            // 会议名称去除非大屏时的大屏换行符
            dm.deleteBigScreenLineBreak([_data.data]);
            // 有安全等级的会议不显示会议名称
            dm.secrecyNotMeetingName([_data.data]);
            
            Object.assign(that, _data.data);

            if (params && params.id) {
                return _data
            }
            // 取会议配置
            return dmApi.config.getConfig(that.id, ConfigEnum.MeetingEnum).then((__data) => {
                that.config = {};

                for (var i = 0; i < __data.length; i++) {
                    var _c_item = __data[i];
                    var _value = _c_item.configValue;
                    try {
                        _value = JSON.parse(_c_item.configValue);
                    } catch (e) { }
                    that.config[_c_item.configNo] = _value;
                }
                // 设置水印配置
                dm.waterMark = that.config.ENABLE_FILE_WATERMARK == 1;

                // 更新会议室相关参数,主要是同屏相关数据的更新
                return that.getRooms().then(() => {
                    return _data;
                });
            })

        }
        else {
            return _data;
        }
    }).catch(function (_error) {
        return _error;
    });
}
// 获取当前会议议题
meeting_dc.prototype.getTopics = function () {
    var that = this;
    var paras = {
        "meetingId": that.id,
        "userId": dmApi.user.id
    };

    return dataProxy(dataSource.topic_list, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data
                && _data.data.length > 0) {
                __array_object_assign(that.topics
                    , _data.data
                    , (_local_item, _renow_item) => _local_item.id == _renow_item.id
                    , _renow_item => new topic_dc(_renow_item));

                // 通过排序号进行排序
                that.topics.sort((a, b) => a.sort - b.sort);

                // 没必要取，其他地方已经取过了，而且，只取当前议题的人员即可
                // // 获取人员
                // if (that.config.MEETING_UNIT == "Meeting") {
                //     // 会议模式，只取第一议题
                //     that.topics[0].getUsers().then((_topicUsers) => {
                //         that.topics.map((_topic) => {
                //             _topic.users = _topicUsers;
                //         })
                //         return _topicUsers;
                //     });
                // }
                // else {
                //     // 议题模式，取所有
                //     return Promise.all(that.topics.map((_topic) => {
                //         return _topic.getUsers();
                //     }));
                // }
            }
            else {
                return [];
            }
        }).catch(function (_error) {
            return _error;
        });
}

meeting_dc.prototype.getVotes = function () {
    var that = this;
    var paras = {
        "meetingId": that.id,
        "userId": dmApi.user.id
    };

    return dataProxy(dataSource.voteList, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data) {
                that.votes = [];
                __array_object_assign(that.votes
                    , _data.data
                    , (_local_item, _renow_item) => _local_item.id == _renow_item.id
                    , _renow_item => new vote_dc(_renow_item)
                    , _data.data.length == 0 ? true : false);

                // 通过排序号进行排序
                // that.votes.sort((a, b) => a.sort - b.sort);

                return Promise.all(that.votes.map((_vote) => {
                    // 已结束投票状态去请求投票结果
                    if (_vote.status == dm.sysEnum.voteStatus.ended) {
                        return _vote.getResult();
                    }
                })).then(() => {
                    return _data;
                });
            }
            else {
                return _data;
            }
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取当前会议的参会用户
 * @returns 返回参会用户
 */
meeting_dc.prototype.getAttendingUsers = function (isRequestUser = true) {
    var that = this;

    return that.getProgressTopic().then(function (_p_topic) {
        if (_p_topic) {
            return _p_topic.users.length > 0 && isRequestUser ? _p_topic.users : _p_topic.getUsers();
        }
        else {
            return Promise.reject();
        }
    }).catch(function (_error) {
        return _error;
    });
}

/**
 * 更新当前会议的参会用户
 * @returns 返回参会用户
 */
meeting_dc.prototype.updateAttendingUsers = function () {
    var that = this;

    return that.getProgressTopic().then(function (_p_topic) {

        if (_p_topic) {
            return _p_topic.getUsers();
        }
        else {
            return Promise.reject();
        }
    }).catch(function (_error) {
        return _error;
    });
}

/**
 * 获取会议中该终端入座的用户
 * @returns 返回人员信息
 */
meeting_dc.prototype.getUserForNode = function (isRequestUser) {
    var that = this;
    return that.getAttendingUsers(isRequestUser).then((_a_users) => {
        var _node_user;
        if (_a_users && _a_users.length > 0) {
            for (var i = 0; i < _a_users.length; i++) {
                var _a_user = _a_users[i];
                if (_a_user.nodeId == dmApi.node.id) {
                    _node_user = _a_user;
                    break;
                }
            }
        }

        // 入座重置用户信息
        if (_node_user && _node_user.id == dmApi.user.id) {
            Object.assign(dmApi.user, _node_user);
        }
        else {
            dmApi.user = new user_dc(_node_user);
        }

        // 调用入座接口
        return dmApi.node.seatUser(false, dmApi.user.id, that.id).then((res) => {
            return _node_user
        });

    }).catch(function (_error) {
        return _error;
    });
}

/**
 * 获取会议中正在进行的议题，没有正在进行中的议题时返回第一个议题
 * @returns 会议中正在进行的议题
 */
meeting_dc.prototype.getProgressTopic = function () {
    var that = this;

    return new Promise((res, rej) => {
        if (that.topics && that.topics.length > 0) {
            res();
        }
        else {
            that.getTopics().then(function () {
                res()
            }).catch(function () {
                rej();
            });
        }
    }).then(function () {
        var ___topic;
        if (that.topics.length > 0) {
            ___topic = that.topics[0];
            for (var i = 0; i < that.topics.length; i++) {
                var __item = that.topics[i];
                if (__item.status == dmApi.config.enums.topicStatus.progress) {
                    ___topic = __item;
                    break;
                }
            }
        }

        return ___topic;
    }).catch(function (_error) {
        return _error;
    });
}

/**
 * 返回会议所在会议室
 * @returns 返回会议室详情
 */
meeting_dc.prototype.getRooms = function (isGetConfig) {
    var that = this;
    return dmApi.config.getRooms(that.roomNos, isGetConfig).then(() => {
        // 查找会议下的会议室名称
        that.roomNames = [];
        that.roomNos.map(roomItem => {
            dmApi.config.rooms.map(configRoomItem => {
                if (roomItem == configRoomItem.roomNo) {
                    that.roomNames.push(configRoomItem.name);
                }
            })
        })
    })
}

/**
 * 获取会议中当前终端所在会议室对象
 * @returns 返回会议室对象
 */
meeting_dc.prototype.getRoomForNode = function () {
    var that = this;

    return that.getRooms().then((_rooms) => {
        var _room_obj;
        if (_rooms && _rooms.length > 0) {
            for (var i = 0; i < dmApi.node.roomNos.length; i++) {
                var __roomNo = dmApi.node.roomNos[i];
                var _find_room_ = _rooms.find(_r => _r.roomNo == __roomNo);
                if (_find_room_) {
                    _room_obj = _find_room_;
                    break;
                }
            }
        }
        return _room_obj;
    }).catch(function (_error) {
        return _error;
    });
}

/**
 * 更新议题文件数据
 * @returns 
 */
meeting_dc.prototype.renewTopicsAndDatums = function () {
    var that = this;

    return that.getTopics().then(() => {
        return Promise.all(that.topics.map((__topic) => {
            return __topic.getDatums();
        }));
    }).catch(function (_error) {
        return _error;
    });
}

/** 修改会议状态,默认切换至进行中 */
meeting_dc.prototype.setMeetingStatus = function (_meetingId, _meetingStatus) {
    var that = this;
    var paras = {
        "meetingId": _meetingId,
        "status": _meetingStatus || dmApi.config.enums.meetingStatus.progress
    };

    return dataProxy(dataSource.meetingStatus, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });

}
/** 修改议题状态为进行中 */
meeting_dc.prototype.setTopicStatus = function (_topicId) {
    var that = this;
    var paras = {
        "topicId": _topicId,
        "status": dmApi.config.enums.topicStatus.progress
    };

    return dataProxy(dataSource.topicStatus, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });

}

// 取管控组
meeting_dc.prototype.getMdmGroup = function () {
    var that = this;
    var paras = {
        "meetingId": that.id
    };

    return dataProxy(dataSource.mdmGroup, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 设置使用的管控组
meeting_dc.prototype.setUsedMdmGroup = function (params) {
    var that = this;
    var paras = {
        "meetingId": that.id,
        // 使用的管控组
        "collectId": params.collectId,
        // 是否激活
        "active": params.active
    };

    return dataProxy(dataSource.setMdm, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 终端控制，升、降、开、关...
 * @param {*} params
 * {
 *  roomNos:[],
 *  nodeIds:[],
 *  action:''
 * }
 */
meeting_dc.prototype.nodeControl = function (params) {
    var that = this;
    var paras = {
        // 控制的会议室
        "roomNos": params.roomNos || [],
        // 被控终端
        "nodeIds": params.nodeIds || [],
        // 控制类型
        "action": params.action || ''
    };

    return dataProxy(dataSource.nodeControl, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

// 会议资料列表统计
meeting_dc.prototype.datumListCount = function (topids) {
    var that = this;
    var paras = {
        "meetingId": that.id,
        'topicIds': topids || [],
        'userId': dmApi.user.id
    };

    return dataProxy(dataSource.datum_list_count, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {

                return _data.data;
            }
            else {
                return 0;
            }

        }).catch(function (_error) {
            return 0;
        });

}

// 获取会议自定义后屏
meeting_dc.prototype.getLayoutTemplate = function (layoutTemplateType) {
    var that = this;
    var paras = {
        "meetingId": that.id,
        "layoutTemplateType": layoutTemplateType
    };

    return dataProxy(dataSource.getLayoutTemplate, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                that.sysThemeCustomData = _data.data;
                return _data.data;
            }
            else {
                return null;
            }

        }).catch(function (_error) {
            return null;
        });
}


/*****************************voice（语音）********************************************* */
/**
 * 查询会议发言记录
 * @param {用户当前会议的id} meetingId 
 * @param {用户人员id} userId 
 * @param {页码} pageNo 
 * @param {页数} pageSize 
 */
meeting_dc.prototype.paragraphListByPaging = function (params) {
    var that = this;
    var paras = {
        meetingId:params.meetingId,
        userId:params.userId,
        pageNo:params.pageNo,
        pageSize:params.pageSize,
    };
    return dataProxy(dataSource.paragraphListByPaging, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
/**
 * 控制语音识别开关
 * @param {mac地址} mac 
 * @param {开语音（true）还是关语音（false）} isOpen 
 * @param {当前会议的id} meetingId 
 * @param {当前在在议题下的id} topicUserId 
 * @param {议题id} topicId 
 * @param {当前人员名称} userName 
 * @param {写死true} isVoicePickup 
 * @param {用户人员id} userId 
 */
meeting_dc.prototype.mikeContrl = function (params) {
    var that = this;
    var paras = {
        mac:params.mac,
        isOpen:params.isOpen,
        meetingId:params.meetingId,
        topicUserId:params.topicUserId,
        topicId:params.topicId,
        userName:params.userName,
        isVoicePickup:true,
        userId:params.userId,
        roomNo: params.roomNo,
    };
    return dataProxy(dataSource.mikeContrl, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 修改句子发言人并注册声纹
 * @param {当前人员名称} userName 
 * @param {用户人员id} userId 
 * @param {句子id} sentencesMarks
 * @param {段落id} paragraphId
 * @param {用户人员id} isRegister
 */
meeting_dc.prototype.updateSpeakerForSentence = function (params) {
    var that = this;
    var paras = {
        userName:params.userName,
        userId:params.userId,
        sentencesMarks:params.sentencesMarks,
        paragraphId:params.paragraphId,
        isRegister:params.isRegister,
    };
    return dataProxy(dataSource.updateSpeakerForSentence, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 修改句子

 * @param {用户人员id} userId 
 * @param {段落id} paragraphId 
 * @param {修改的句子数组} updateSentences
 * @param {	句子id} updateSentences.id
 * @param {修改后的文字} updateSentences.text
 */
meeting_dc.prototype.updateSentence = function (params) {
    var that = this;
    var paras = {
        paragraphId:params.paragraphId,
        userId:params.userId,
        updateSentences:params.updateSentences,
    };
    return dataProxy(dataSource.updateSentence, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取当前会议语音识别状态
 * @param {会议id} meetingId 
 */
meeting_dc.prototype.mikeStatus = function (params) {
    var that = this;
    var paras = {
        mac: params.mac,
        meetingId:params.meetingId,
    };
    return dataProxy(dataSource.mikeStatus, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}



/**
 * 整理段落
 * @param {人员id} userId 
 * @param {句子内容} voiceSentences 
 * @param {句子id} voiceSentences.mark 
 * @param {句子内容} voiceSentences.text 
 * @param {原始段落id} pkid 
 */
meeting_dc.prototype.updateSentenceForParagraph = function (params) {
    var that = this;
    var paras = params;
    return dataProxy(dataSource.updateSentenceForParagraph, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 新增段落
 * @param {会议ID} meetingId 
 * @param {上一个段落的id} preParagraphId 
 * @param {发言人id} userId
 * @param {句子内容} text 
 */
meeting_dc.prototype.addParagraph = function (params) {
    var that = this;
    var paras = params;
    return dataProxy(dataSource.addParagraph, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 合并段落
 * @param {第一段落id 第一段id为合并的id} preParagraphId 
 * @param {第二段落id} lastParagraphId 

 */
meeting_dc.prototype.mergeParagraph = function (params) {
    var that = this;
    var paras = params;
    return dataProxy(dataSource.mergeParagraph, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 删除段落
 * @param {段落id} paragraphId 
 */
meeting_dc.prototype.deleteParagraph = function (params) {
    var that = this;
    var paras = params;
    return dataProxy(dataSource.deleteParagraph, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 拆分段落（自编辑句子分段）
 * @param [] params 
 * @param {段落} voiceSentences 
 * @param {原始段落mark} voiceSentences.mark 
 * @param {原始段落内容} voiceSentences.text 
 * @param {原始段落id} pkid
 */
meeting_dc.prototype.splitParagraphs = function (params) {
    var that = this;
    var paras = params;
    return dataProxy(dataSource.splitParagraphs, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 开启会议时判断当前会议室是否有语音识别
 * @param [] params 
 * @param {会议id} meetingId 
 */
meeting_dc.prototype.isHadVoicePickup = function (params) {
    var that = this;
    var paras = params;
    return dataProxy(dataSource.isHadVoicePickup, paras)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}

/*****************************Summary（纪要）********************************************* */

/**
 * 保存、修改会议纪要
 * @param {用户当前会议的id} meetingId 
 * @param {会议纪要模块 } minutesContent 
 * @param {带id为修改} pkid 
 */
// 保存、修改会议纪要
meeting_dc.prototype.saveMinutes = function (params) {
    var that = this;
    var paras = {
        meetingId:params.meetingId,
        minutesContent:params.minutesContent,
        pkid:params.pkid,
        templateId:params.templateId
    
    };
    // 保存、修改会议纪要
    return dataProxy(dataSource.saveMinutes, paras)
    .then(function (_data) {
        return _data;
    }).catch(function (_error) {
        return _error;
    });
}

/**
 * 获取会议纪要
 * @param {用户当前会议的id} meetingId 
 */
// 获取会议纪要
meeting_dc.prototype.getMinutes = function (params) {
    var that = this;
    var paras = {
        meetingId:params.meetingId,
    };
    // 获取会议纪要
    return dataProxy(dataSource.getMinutes, paras)
    .then(function (_data) {
        return _data;
    }).catch(function (_error) {
        return _error;
    });
}

/**
 * 获取会议纪要模板
 * @param {页码} pageNo 
 * @param {页数} pageSize 
 * @param {搜索关键字} name 
 */
// 获取会议纪要模板
meeting_dc.prototype.getMinutesTemplate = function (params) {
    var that = this;
    var paras = {
        pageNo:params.pageNo,
        pageSize:params.pageSize,
        name:params.name,
    };
    // 获取会议纪要模板
    return dataProxy(dataSource.getMinutesTemplate, paras)
    .then(function (_data) {
        return _data;
    }).catch(function (_error) {
        return _error;
    });
}





/**************************topic（议题）************************************** */

/**
 * 议题对象
 * @param {*} _paras 
 */
function topic_dc(_paras) {
    var _data_def = {
        // 用户
        "users": [],
        // 资料
        "datums": [],
        // 任务
        "tasks": [],
        // 中控布局
        "layout": {}
    }

    Object.assign(this, _data_def);

    if (_paras) {
        Object.assign(this, _paras);
    }
}
// 获取议题用户
topic_dc.prototype.getUsers = function () {
    var that = this;
    var paras = {
        "topicId": that.id
    };

    return dataProxy(dataSource.topic_attendUsers, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                that.users = _data.data.map(_user => new user_dc(_user));
                // 通过排序号进行排序
                // that.users.sort((a, b) => a.sort - b.sort);

                return that.users;
            }
            else {
                return {}
            }

        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取议题文件
 * @returns 
 */
topic_dc.prototype.getDatums = function () {
    var that = this;
    var paras = {
        "meetingId": that.meetingId,
        "topicIds": [that.id],
        "userId": dmApi.user.id
    };

    return dataProxy(dataSource.datum_list, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data) {
                __array_object_assign(that.datums
                    , _data.data
                    , (_local_item, _renow_item) => _local_item.id == _renow_item.id
                    , _renow_item => new datum_dc(_renow_item)
                    , _data.data.length == 0 ? true : false);

                // 通过排序号进行排序
                that.datums.sort((a, b) => a.sort - b.sort);

                return _data;
            }
            else {
                return _data;
            }
        }).catch(function (_error) {
            return _error;
        });

}

// 根据议题id获取议题任务
topic_dc.prototype.geTasks = function (id) {
    var that = this;
    var paras = {
        "meetingTopicId": id,
    };

    return dataProxy(dataSource.getAssignmentByTopicId, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data
                && _data.data.length > 0) {
                that.tasks = _data.data;
            }

            return _data;
        }).catch(function (_error) {
            return _error;
        });

}

// 查找当前议题下的主持人集合
topic_dc.prototype.getHosterIds = function () {
    return new Promise((_res, _rej) => {
        var that = this;
        // 查找用户身份权限
        var roles = [];
        for (var i = 0; i < that.users.length; i++) {
            if (roles.indexOf(that.users[i].participateRole.id) < 0) {
                roles.push(that.users[i].participateRole.id);
            }
        }

        // 当前议题下的主持人ids
        var hostRoleIds = [];
        return Promise.all(roles.map(async roleId => {
            return await dmApi.config.getUserPermiss(roleId).then((__permiss_data) => {
                var menus = __permiss_data;
                if(menus.permissions.indexOf("P_AdminMenu_Use")>-1){
                    hostRoleIds.push(roleId);
                }
            })
        })).then(() => {
            // 查找当前议题下的主持人id集合
            var hostUserIds = [];
            for (var i = 0; i < that.users.length; i++) {
                if (that.users[i].id != dmApi.user.id) {
                    if (hostRoleIds.indexOf(that.users[i].participateRole.id) > -1) {
                        hostUserIds.push(that.users[i].id);
                    }
                }
            }
            _res(hostUserIds);
        }).catch(function (_error) {
            return _error;
        });
    })
}

// 新增议题任务
topic_dc.prototype.addAssignment = function (params) {
    var that = this;
    var paras = params;

    return dataProxy(dataSource.addAssignment, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });

}
// 查看新增议题任务时是否需要审批人
topic_dc.prototype.getIsApprovalUser = function (params) {
    var that = this;
    var paras = params;

    return dataProxy(dataSource.getIsApprovalUser, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });

}

// 获取会议资料目录列表
topic_dc.prototype.getDatumCatalogueList = function (topicIds) {
    var that = this;
    var paras = {
        "topicIds": topicIds,
        "meetingId": dmStore.meeting.nowmeeting.id,
        "catalogueParentId": null,
    };

    return dataProxy(dataSource.datum_catalogue_list, paras)
        .then(function (_data) {
            if (_data && _data.code == 0) { }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}


/*********************Datum（资料）************************************ */

function datum_dc(_paras) {
    var that = this;
    var _data_def = {
        // 文件页、批注数据等
        pages: [],
        // 页面状态
        // 下载状态 "noload" || 'loading' || "loadend"
        downloadStatus: "noload",
        // 解密状态 -1:默认 0:开始解密 1:解密完成
        isDecryptStatus: -1,
        // 下载进度
        progress: 0,
    }

    Object.assign(this, _data_def);

    if (_paras) {
        Object.assign(this, _paras);
    }
}
/**取文件页 */
datum_dc.prototype.getPages = function (userId) {
    var that = this;
    var paras = {
        "meetingDatumId": that.id,
        "userId": userId
    };

    return dataProxy(dataSource.datum_pages, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data) {
                that.pages = _data.data;
            }

            return that.pages;
        }).catch(function (_error) {
            return _error;
        });
}
// 批注保存
datum_dc.prototype.saveComment = function (_data) {
    var that = this;
    var paras = {
        "userId": dmApi.user.id,
        "meetingDatumId": that.id,
        canvasData: _data || [],
        unchangedFile: true,
        versionType: dm.sysEnum.versionType.STANDARD
    };

    return dataProxy(dataSource.save_comment, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) { }

            return _data;
        }).catch(function (_error) {
            return _error;
        });
}


/*******************************Room（会议室）******************************* */
/**
 * 会议室
 * @param {*} _paras 
 */
function room_dc(_paras) {
    var _data_def = {
        config: {},
        nodes: []
    }

    Object.assign(this, _data_def);

    if (_paras) {
        Object.assign(this, _paras);
    }
}

/********************Vote（投票）****************************************** */
// 会议投票
function vote_dc(_paras) {
    var that = this;
    var _data_def = {
        // 投票项
        items: [],
        // 投票结果
        result: []
    }

    Object.assign(this, _data_def);

    if (_paras) {
        Object.assign(this, _paras);
    }
}
// 获取投票结果 
vote_dc.prototype.getResult = function (voteUserId) {
    var that = this;
    var paras = {
        "voteId": that.id,
        "voteUserId": voteUserId || "",
    };

    return dataProxy(dataSource.voteResult, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                that.result = _data.data;
            }

            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
// 提交投票结果
vote_dc.prototype.setResult = function (_paras) {
    var that = this;
    var paras = {
        userId: dmApi.user.id,
        itemIds: _paras.itemIds,
        nodeId: dmApi.node.id,
        voteId: that.id,
        itemScores: _paras.itemScores || [],
        voteComment: _paras.voteComment || "",
    }

    return dataProxy(dataSource.confirmVote, paras)
        .then(function (_data) {
            if (_data && _data.code == 0 && _data.data) {
                that.result = _data.data;
            }
            return _data;
        }).catch(function (_error) {
            return _error;
        });
}
// 修改投票状态
vote_dc.prototype.setVoteStatus = function (_paras) {
    var that = this;
    var params = {
        voteId: that.id,
        status: _paras,
    }

    return dataProxy(dataSource.changeStatus, params)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });

}

// 获取投票评议列表
vote_dc.prototype.getCommentList = function (_paras) {
    var that = this;
    var params = {
        voteIds: _paras.voteIds,
        userIds: _paras.userIds || [],
    }
    return dataProxy(dataSource.commentList, params)
        .then(function (_data) {
            return _data;
        }).catch(function (_error) {
            return _error;
        });

}


/**********************Config（配置项）******************************************** */
function config_dc() {
    var that = this;
    var _data_def = {
        "enums": {
            loginType: {
                //账户
                account: "account",
                //入座
                seating: "seating",
                //人脸
                face: "face",
                //指纹
                fingerprint: "fingerprint"
            }
        },
        // 系统配置
        "system": {},
        // 租户配置
        "tenantSystem": {},
        // 文件格式
        "fileExt": [],
        // 会议室集合
        "rooms": [],
        // 呼叫服务类型
        "shoutList": []

    }

    Object.assign(this, _data_def);
}
// 获取系统枚举
config_dc.prototype.getEnums = function () {
    var that = this;

    return dataProxy(dataSource.enums, {})
        .then(function (_data) {
            if (_data.code == 0
                && _data.data
                && _data.data.length > 0) {
                _data.data.forEach(item => {
                    if (item && item.name && item.enums) {
                        var _enum_item = {};
                        for (let key in item.enums) {
                            _enum_item[key] = item.enums[key];
                        }
                        that.enums[item.name] = _enum_item;
                    }
                });
                return that.enums;
            }
            else {
                return that.enums;
            }
        }).catch(function (_error) {
            return _error;
        });
}
// 获取系统配置
config_dc.prototype.getSystem = function () {
    var that = this;

    var paras = {
        "configNos": ConfigEnum.SystemEnum
    };

    return dataProxy(dataSource.getValueList, paras).then(function (_data) {
        that.system = {};
        if (_data.code == 0
            && _data.data
            && _data.data.length > 0) {
            _data.data.forEach(item => {
                if (item) {
                    var _value = item.configValue;
                    try {
                        _value = JSON.parse(item.configValue);
                    } catch (e) { }
                    that.system[item.configNo] = _value;
                }
            });
        }

        return that.system;
    }).catch(function (_error) {
        return _error;
    });
}
// 获取服务器时间
config_dc.prototype.getSystemTime = function () {
    var paras = {};
    return dataProxy(dataSource.serverTime, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data) {
                return _data.data;
            }
            else {
                return Date.now();
            }
        }).catch(function (_error) {
            return _error;
        });
}

// 获取文件格式列表
config_dc.prototype.getFileFormat = async function () {
    var that = this;

    const _data = await dataProxy(dataSource.fileExt, {});
    that.fileExt = {};
    if (_data.code == 0
        && _data.data
        && _data.data.length > 0) {
        that.fileExt = _data.data;
    }
    return that.fileExt;
}

// 获取所有呼叫定义
config_dc.prototype.getShoutList = async function () {
    var that = this;

    const _data = await dataProxy(dataSource.shoutList, {});
    that.shoutList = {};
    if (_data.code == 0
        && _data.data
        && _data.data.length > 0) {
        that.shoutList = _data.data;
    }
    return that.shoutList;
}

// 获取用户参会角色的权限
config_dc.prototype.getUserPermiss = function (roleId) {
    var paras = {
        "roleId": roleId
    };

    return dataProxy(dataSource.userPermiss, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data
                && _data.data.permissions
                .length > 0) {
                return _data.data;
            }
            else {
                return {};
            }
        }).catch(function (_error) {
            return _error;
        });
}

// 获取会议室下的终端信息
config_dc.prototype.getRoomNodes = function (roomNo) {
    var paras = {
        "roomNo": roomNo
    };

    return dataProxy(dataSource.room_node, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data
                && _data.data.length > 0) {

                return _data.data;
            }
            else {
                return {}
            }
        }).catch(function (_error) {
            return _error;
        });
}

// 获取会议室下的终端布局信息
config_dc.prototype.getRoomNodeLayout = function (roomNo) {
    var that = this;

    function _getRoomNodesLayout(_nodeIds) {
        var _paras = {
            "roomNodeIds": _nodeIds
        };
        return dataProxy(dataSource.room_node_layout, _paras)
            .then(function (_data) {
                if (_data
                    && _data.code == 0
                    && _data.data
                    && _data.data.length > 0) {
                    return _data.data;
                }
                else {
                    return {}
                }
            }).catch(function (_error) {
                return _error;
            });
    }

    return that.getRoomNodes(roomNo).then(function (_nodes) {
        if (_nodes && _nodes.length > 0) {
            // 桌牌类型不进行请求，和中控中不渲染桌牌类型
            let roomNodeIds = _nodes
                .filter(__node => __node.nodeType !== dm.sysEnum.nodeType.tablePlate)
                .map(__node => __node.roomNodeId);
            return _getRoomNodesLayout(roomNodeIds);
        }
        else {
            return Promise.resolve([]);
        }
    }).catch(function (_error) {
        return _error;
    });

}

// 取指定会议室的相关内容  isGetConfig 是否获取会议室配置
config_dc.prototype.getRooms = function (_rooms, isGetConfig = true) {
    var that = this;
    var paras = {
        "roomNos": _rooms
    };

    return dataProxy(dataSource.room_list, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data
                && _data.data.length > 0) {

                if (isGetConfig) {
                    return Promise.all(_data.data.map(_item => {

                        // 取会议室配置
                        return dmApi.config.getConfig(_item.id, ConfigEnum.RoomEnum).then((_data) => {

                            _item.config = {};
                            for (var i = 0; i < _data.length; i++) {
                                var _c_item = _data[i];
                                var _value = _c_item.configValue;
                                try {
                                    _value = JSON.parse(_c_item.configValue);
                                } catch (e) { }
                                _item.config[_c_item.configNo] = _value;
                            }

                            var _f_room = dmApi.config.rooms.find(__r => __r.id == _item.id);
                            if (_f_room) {
                                //更新会议室信息
                                Object.assign(_f_room, _item);
                            }
                            else {
                                //增加会议室
                                dmApi.config.rooms.push(new room_dc(_item));
                            }
                        })
                    })).then(() => {
                        return dmApi.config.rooms;
                    })
                } else {
                    _data.data.map((_item) => {
                        var _f_room = dmApi.config.rooms.find(__r => __r.id == _item.id);
                        if (_f_room) {
                            //更新会议室信息
                            Object.assign(_f_room, _item);
                        }
                        else {
                            //增加会议室
                            dmApi.config.rooms.push(new room_dc(_item));
                        }
                    })

                    return dmApi.config.rooms;
                }
            }
            else {
                return dmApi.config.rooms;
            }

        }).catch(function (_error) {
            return _error;
        });
}

/**
 * 获取租户、会议室、会议的配置信息
 * @param {*} _id 对应内容的id
 * @param {*} _configNos 要查找的配置集合
 */
config_dc.prototype.getConfig = function (_id, _configNos) {
    var paras = {
        "businessId": _id,
        "configNos": _configNos
    };

    return dataProxy(dataSource.getConfig, paras)
        .then(function (_data) {
            if (_data
                && _data.code == 0
                && _data.data
                && _data.data.length > 0) {
                return _data.data;
            }
            else {
                return [];
            }
        }).catch(function (_error) {
            return _error;
        });
}

var dmApi = {
    // 系统级配置、参数
    config: {},
    // 当前终端
    node: {},
    // 会议列表
    meetings: [],
    // 系统授权
    Auth_code: "",
    /** 当前终端用户 */
    user: {}
}

/**
 * 获取终端数据参数模板
 * @param {*} _mac 
 * @returns 
 */
dmApi.getNode = function (_mac) {
    var that = this;

    if (!(that.node && that.node.mac == _mac)) {
        that.node = new node_dc(_mac);
    }

    return that.node;
}

/** 获取全局参数、枚举值 */
dmApi.config = new config_dc();

/** 初始化用户对象 */
dmApi.user = new user_dc();

// 初始化
$(function () {
    dm.pageInit().then((objectArg) => {
        _dmClient = objectArg.dmClient;
    });
})

export default dmApi;
window.dmApi = dmApi;