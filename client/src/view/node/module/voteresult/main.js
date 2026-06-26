/** 投票结果页面 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "投票结果页面",
        /** 模块标识 */
        nickTitle: "TPJG",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    }
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#resultDiv",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 投票对象 */
        voteObj: {},
        // 议题下的人员
        users:{},
        // 投票下的实评人员
        actualEvaluation: [],
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='resultDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.users = obj.users;
        this.state.voteObj = obj.vote;
        this.state.actualEvaluation = obj.actualEvaluation;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        var that = this;
        $(that.self).parent().addClass("active");

        that.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if (this.vm) {
            this.vm.unmount();
        }
        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");
        }
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        /** 是否已初始化过，load页面时是否需要重复初始化 */
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        /** 是否为主持人 */
                        userIsAdmin: _dmStore.user.isHost,
                        /** 投票对象 */
                        voteObj: {},
                        /** 投票方式 */
                        voteMultiple: dm.sysEnum.voteMultiple,
                        // 默认、自定义
                        voteType: dm.sysEnum.voteType,
                        // 议题下的人员
                        users:[],
                        // 投票下的实评人员
                        actualEvaluation: [],
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>
                    <div class="resultDivMain subPageBg">
                        <div class="itemTop">
                            <span>
                                <label>{{voteObj.title}}</label>
                            </span>
                        </div>
                        <div class="itemMainF infoBoxDiv">
                            <ul>
                                <li v-for="(item,index) in voteObj.items" :class="['resultItem' + item.id]">
                                    <div class="itemT">
                                        <div class="itemTxt">
                                            <span>{{getNo(index,voteObj.itemType)}}{{item.itemName}}</span>
                                        </div>
                                        <div class="itemLen">
                                            <div>
                                                <i v-if="voteObj.itemType == voteType.SCORING" :style="{width:setReviewFraction(item.id,voteObj.result,true) + '%' }"></i>
                                                <i v-else :style="{width:getVoteResultLen(voteObj,index)}"></i>
                                            </div>
                                            <label v-if="voteObj.itemType == voteType.SCORING">{{setReviewFraction(item.id,voteObj.result)}}{{ backTxt("分") }}</label>
                                            <label v-else>{{voteObj.result.length>0?voteObj.result[index].userIds?voteObj.result[index].userIds.length:0:0}}{{ backTxt("票") }}</label>
                                        </div>
                                    </div>
                                </li>
                            </ul>
                            <div class="itemMainFB">
                                <div class="itemMainFBTxt" v-if="voteObj.itemType == voteType.SCORING">
                                    {{ backTxt("投票方式：") }}<span>{{ backTxt("评分") }}</span>
                                    {{ backTxt("记票模式：") }}<span>{{voteObj.isAnonymous ? backTxt("匿名制"):backTxt("实名制")}}</span>
                                    {{ backTxt("平均分：") }}<span>{{ setAllReview(voteObj.result) }}</span>
                                    {{ backTxt("应评人数：") }}<span>{{ setUserLength(users) }}</span>
                                    {{ backTxt("实评人数：") }}<span>{{ actualEvaluation.length  }}</span>
                                    {{ backTxt("弃评人数：") }}<span>{{ setUserLength(users) <= 0? 0 : setUserLength(users) - actualEvaluation.length }}</span>
                                </div>
                                <div class="itemMainFBTxt" v-else>
                                    {{ backTxt("投票方式：") }}<span>{{voteObj.itemType==voteType.DEFAULT?backTxt("赞成/反对"):(voteObj.isMultiple == voteMultiple.multiple ? backTxt("多选"): backTxt("单选"))}}</span>
                                    {{ backTxt("记票模式：") }}<span>{{voteObj.isAnonymous ? backTxt("匿名制"):backTxt("实名制")}}</span>
                                    {{ backTxt("参与投票人数：") }}<span>{{getVoteAllUser(voteObj)}}{{ backTxt("人") }}</span>
                                </div>
                                <div class="itemMainFBBtn">
                                    <!--<li v-if='userIsAdmin' class="btnStyle1 votePushBtn" :data-id="voteObj.id">
                                        <i></i>
                                        <span>发布结果</span>
                                    </li>-->
                                </div>
                            </div>
                        </div>
                    </div>`,
                created() { },
                mounted() {
                    /** vue初始化完成 */
                    $(that.self).addClass("vueMounted");
                },
                methods: {
                    // 返回文本
                    backTxt: function (txt) {
                        return i18next.t(txt);
                    },
                    // 应投人数
                    setUserLength(users){
                        // 计算议题下的终端人员
                        let num = 0;
                        users.forEach((item)=>{
                            if (item.nodeId && item.nodeId != 0) {
                                num++
                            }
                        })
                        return num
                    },
                    // 投票总平均数
                    setAllReview(voteObj){
                        let allNum = 0;
                        for (let index = 0; index < voteObj.length; index++) {
                            allNum += that.vueObj.setReviewFraction(voteObj[index].itemId,voteObj);
                        }
                        return Math.round(allNum / voteObj.length * 100) / 100 ;  
                    },
                    // 设置选项平均分
                    setReviewFraction(id,voteObj,isResultLen){
                        for (let index = 0; index < voteObj.length; index++) {
                            if (id == voteObj[index].itemId) {
                                let itemScores = 0;
                                voteObj[index].itemScores.map((list)=>{
                                    itemScores += list;
                                })

                                if (itemScores === 0 && voteObj[index].userIds.length === 0) {
                                    return 0
                                }
                                if (isResultLen) {
                                    let resultLen = Math.round(itemScores / voteObj[index].userIds.length * 100) / 100;
                                    resultLen = resultLen.toString().split('.').join('');
                                    return resultLen <= 10 ? resultLen + '0' : resultLen > 100? (resultLen / 10).toFixed(1) : resultLen;
                                }   
                                return Math.round(itemScores / voteObj[index].userIds.length * 100) / 100;
                            }
                        }
                    },
                    // 取中文序号
                    getNo: (_index,type) => {
                        return that.vueObj.voteType.SCORING == type? "" : that.vueObj.backTxt("选项") + dm.cNo[_index + 1] + "：";
                    },
                    // 取结果比例
                    getVoteResultLen: (item, index) => {
                        var voteUserNum = that.vueObj.getVoteAllUser(item);
                        if (voteUserNum == 0) {
                            return "0%";
                        }
                        else {
                            return parseInt((item.result[index].userIds ? item.result[index].userIds.length : 0) / that.vueObj.getVoteAllUser(item) * 100) + '%';
                        }
                    },
                    /**获取投票总人数 */
                    getVoteAllUser: (item) => {
                        var allUserIds = [];
                        if (item.result) {
                            for (var i = 0; i < item.result.length; i++) {
                                allUserIds = allUserIds.concat(item.result[i].userIds);
                            }
                            function uniqueArray(arr) {
                                return arr.filter((value, index, self) => {
                                    return self.indexOf(value) === index;
                                });
                            }
                            allUserIds = uniqueArray(allUserIds)
                        }
                        return allUserIds.length;
                    }
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.voteObj = {};
        that.setVoteListSort(that.vueObj,that.state.voteObj);
        that.vueObj.actualEvaluation = that.state.actualEvaluation;
        that.vueObj.users = that.state.users;

        var tT = $(that.self).find(".resultDivMain");
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });
    },
    // 设置评分投票中结果的排序
    setVoteListSort: function(vueObj,voteObj){
        if (voteObj.itemType == dm.sysEnum.voteType.SCORING) {

            voteObj.items.forEach((list)=>{
                list.reviewFraction = vueObj.setReviewFraction(list.id, voteObj.result);
            })

            voteObj.items = voteObj.items.sort((a,b)=>{
                return b.reviewFraction - a.reviewFraction;
            })
        }
        return vueObj.voteObj = voteObj;
    },
    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
        });

        /** 发布结果 */
        clickFun(".votePushBtn", function (_this) {
            var voteId = $(_this).attr("data-id")
            that.trigger("votePushBtn", {
                id: voteId
            });
        });


    }
};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     */
    show(_dom, _data) {
        view.init(_dom);

        var voteObj = {};
        for (var i = 0; i < _dmStore.vote.voteList.length; i++) {
            if (_dmStore.vote.voteList[i].id == _data.id) {
                voteObj = _dmStore.vote.voteList[i];

                voteObj.getResult().then(() => {
                    // 当items中包含0时，是有弃权选项，不重新进行添加弃权选项
                    let foundItem = voteObj.items.find(item => item.id == 0);
                    if (!foundItem) {
                        voteObj.result.map((item, index) => {
                            // 自定义投票结果中弃权结果选项
                            if (item.itemId == 0) {
                                voteObj.items.push(
                                    {
                                        id: "0",
                                        isDefault: false,
                                        itemName: i18next.t("弃权"),
                                        sort: index
                                    }
                                )
                            }
                        })
                    }
                    let userList = [];
                    // 实评人员
                    voteObj.result.map((item, index) => {
                        userList = [...new Set([...userList, ...item.userIds])];
                    })
        
                    _dmStore.vote.nowvote = voteObj;

                    _dmStore.meeting.nowmeeting.topics.map((item)=>{
                        if (item.id == _dmStore.vote.nowvote.result[0].topicId) {
                            item.getUsers(item.id).then(()=>{
                                /** 数据初始化 */
                                view.dataFun({
                                    vote: voteObj,
                                    users: item.users,
                                    actualEvaluation: userList,
                                });
                            })
                        }
                    })
                    
                    // 再次更新投票结果 
                    // voteObj.getResult().then(() => {
                    // })
        
                    /** 返回 */
                    view.on("reback", function (args) {
                        dm.showModule("HYTP");
                    })
        
                    /** 发布结果 */
                    view.on("votePushBtn", function (args) {
                        _dmTool.alertBox.show({
                            type: "info",
                            txt: i18next.t("确认发布本次投票结果？"),
                            btn: [{
                                t: "取消"
                            },
                            {
                                t: "确认",
                                style: "default",
                                fun: function () {
                                    var sendData = {}
                                    sendData.voteId = args.id
        
                                    sendData.userIds = logic.getExcludeUser(args);
        
                                    socket.send.sendEndVote(encodeURI(JSON.stringify(sendData)), sendData.userIds);
                                }
                            }],
                            isClose: true
                        });
                    })
                })
            }
        }
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
    // 获取投票排除人员之外的人员
    getExcludeUser(args) {
        // 排除人员
        let excludeUserIds = []
        _dmStore.vote.voteList.map((item) => {
            if (item.id == args.id) {
                excludeUserIds = item.excludeUserIds;
            }
        })
        let userIds = [];
        _dmStore.user.userList.map((item) => {
            if (excludeUserIds.indexOf(item.id) == -1) {
                userIds.push(item.id);
            }
        })

        userIds = userIds.length > 0 ? userIds : null;

        return userIds
    },
};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 主持人完成投票 */
        _dmWebsocket.on("voteEnd", function (_wsData) {
            if (!_dmStore.login.judgeSeat) {
                return
            }
            /** 如果打开，模块切换时关闭提示框 */
            _dmTool.alertBox.hide();

            /** 停止倒计时 */
            dm.clockMap.forEach(function (value, key) {
                value.destroy();
                value = null;
            });

            /** 会议投票结果 重新获取投票数据并且刷新投票结果页面 */
            dm.showModule("TPJG", { id: _wsData.data.voteId });
        });
    },
    send: {
        /** 发送结束投票命令 */
        sendEndVote: function (data, userIds) {
            // _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("voteEnd", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");

            _dmWebsocket._commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
                "voteEnd",
                data,
                [
                    {
                        rooms: null,
                        meetings: [_dmStore.meeting.nowmeeting.id],
                        nodes: null,
                        users: userIds,
                        clients: [2, 3],
                        type: "Allow"
                    },
                    {
                        rooms: null,
                        meetings: [_dmStore.meeting.nowmeeting.id],
                        nodes: null,
                        users: null,
                        clients: [4],
                        type: "Allow"
                    },
                ],
            );
        },
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic, socket);
export default moduleExport;