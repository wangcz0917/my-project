/** 投票管理页面 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "投票管理页面",
        /** 模块标识 */
        nickTitle: "HYTP",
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
    self: "#voteDiv",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 投票列表 */
        list: [],
        // 要展开的投票Id
        showVoteId: 0,
        // 议题下的人员
        topicUserObj:{},
        // 投票的实投人数
        actualEvaluation: new Map(),
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='voteDiv' class='listpage'></div>");
        }
        this.themeFun();
    },
    /** 主题样式 */
    themeFun: function () {
        /** 任务栏为按钮时 */
        if (_dmTool.taskbar.isBar) {
            $(this.self).addClass("logoHide");
        } else {
            $(this.self).addClass("logoShow");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.list = obj.list;
        this.state.topicUserObj = obj.topicUserObj;
        this.state.actualEvaluation = obj.actualEvaluation;
        this.state.showVoteId = 0;
        // 当前展开的投票
        for (var i = 0; i < this.state.list.length; i++) {
            var item = this.state.list[i];
            if (this.state.showVoteId == 0 && (item.id == obj.showVoteId || (obj.showVoteId == 0 && item.status == dm.sysEnum.voteStatus.progress))) {
                this.state.showVoteId = item.id;
            }
        }

        if (this.state.showVoteId == 0) {
            this.state.showVoteId = this.state.list.length > 0 ? this.state.list[0].id : 0;
        }

        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        var that = this;

        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.domFun();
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
                        /** 用户身份，是否为主持人 */
                        userIsAdmin: false,
                        /** 议题列表 */
                        list: [],
                        /** 投票状态 */
                        voteStatus: dm.sysEnum.voteStatus,
                        /** 投票方式 */
                        voteMultiple: dm.sysEnum.voteMultiple,
                        // 默认、自定义
                        voteType: dm.sysEnum.voteType,
                        // 展开的投票Id
                        showVoteId: 0,
                        // 议题下的人员
                        topicUserObj: {},
                        // 投票的实投人数
                        actualEvaluation: new Map(),
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>
                    <div class="voteDivMain listpageMain">
                        <div v-if="list.length > 0">
                            <div v-for="(item,findex) in list" :key="item.id"  :class="['itemLi',{'active':item.id==showVoteId}]">
                                <div class="itemLiTop">
                                    <div class="itemLiTopL">
                                        <div class="itemLiTopLTxt">
                                            <span class="topTag"></span>
                                            <span>
                                                <span>{{item.title}}</span>
                                                <label v-if="item.status == voteStatus.notStarted" class="status0">{{backTxt("未开始")}}</label>
                                                <label v-if="item.status == voteStatus.progress" class="status1">{{backTxt("进行中")}}</label>
                                                <label v-if="item.status == voteStatus.ended" class="status2">{{backTxt("已结束")}}</label>
                                                <label v-if="item.status == voteStatus.canceled" class="status2">{{backTxt("已取消")}}</label>
                                                <p v-if="judgeVote(item)" class="isJudge">{{backTxt("已投票")}}</p>
                                            </span>
                                        </div>
                                    </div>
                                    <div class="itemLiTopR">
                                        <span></span>
                                    </div>
                                </div>
                                <!-- 未开始 或 进行中 -->
                                <div v-if="item.status != voteStatus.ended" class="itemLiMainF divVoteMainF infoBoxDiv" :style="{'display':item.id!=showVoteId?'none':''}">
                                    <ul>
                                        <li v-for="(iItem,index) in item.items" :key="iItem.id">
                                            <div class="itemT">
                                                <div class="itemTxt">
                                                    <span>{{getNo(index,item.itemType)}}{{iItem.itemName}}</span>
                                                </div>
                                            </div>
                                        </li>
                                    </ul>
                                    <div class="itemMainFB">
                                        <div class="itemMainFBTxt">
                                            {{ backTxt("投票方式：") }}<span>
                                            {{item.itemType==voteType.DEFAULT?backTxt("赞成/反对"):item.itemType==voteType.SCORING? backTxt("评分") : (item.isMultiple == voteMultiple.multiple ? backTxt("多选"): backTxt("单选"))}}</span>
                                            {{ backTxt("记票模式：") }}<span>{{item.isAnonymous ?  backTxt("匿名制") :backTxt("实名制")}}</span>
                                            <label v-if="item.timing && item.timing > 0">{{ backTxt("倒计时：") }}<span
                                                    :data-id="item.id">{{getFormatTimeFun(item)}}</span></label>
                                        </div>
                                        <div class="itemMainFBBtn" :data-id="item.id" :data-topicId="item.topicId">
                                            <li v-if="item.status == voteStatus.progress && userIsAdmin"
                                                class="btn btnStyle2 voteEndBtn" data-type="end" :data-timing="item.timing" :data-title="item.title">
                                                <i></i>
                                                <span>{{backTxt("结束投票")}}</span>
                                            </li>
                                            <li v-if="item.status != voteStatus.progress && userIsAdmin && item.status != voteStatus.notStarted" class="btn btnStyle1 voteResetBtn" data-type="start" :data-timing="item.timing" :data-title="item.title">
                                                <i></i>
                                                <span>{{backTxt("重置投票")}}</span>
                                            </li>
                                            <li v-if="item.status != voteStatus.progress && userIsAdmin && item.status == voteStatus.notStarted" class="btn btnStyle1 voteStartBtn" data-type="start" :data-timing="item.timing" :data-title="item.title">
                                                <i></i>
                                                <span>{{backTxt("开始投票")}}</span>
                                            </li>
                                            <li v-if="item.status == voteStatus.progress" class="btn btnStyle1 voteIntoBtn"
                                                data-type="enter" :data-timing="item.timing" :data-title="item.title">
                                                <i></i>
                                                <span>{{backTxt("进入投票")}}</span>
                                            </li>
                                        </div>
                                    </div>
                                </div>
                                <!-- 已结束 -->
                                <div v-if="item.status == voteStatus.ended" class="itemLiMainF divVoteMainF infoBoxDiv" :style="{'display':item.id!=showVoteId?'none':''}">
                                    <ul>
                                        <li v-for="(vItem,index) in item.items" :class="['voteItem' + index]">
                                            <div class="itemT">
                                                <div class="itemTxt">
                                                    <span>{{getNo(index,item.itemType)}}{{vItem.itemName}}</span>
                                                </div>
                                                <div class="itemLen">
                                                    <div>
                                                        <i v-if="item.itemType == voteType.SCORING" :style="{width:setReviewFraction(vItem.id,item.result,true) + '%' }"></i>
                                                        <i v-else :style="{width:getVoteResultLen(item,index)}"></i>
                                                    </div>
                                                    <label v-if="item.itemType == voteType.SCORING">{{setReviewFraction(vItem.id,item.result)}}分</label>
                                                    <label v-else>{{(item.result[index] && item.result[index].userIds)?item.result[index].userIds.length:0}}票</label>
                                                </div>
                                            </div>
                                        </li>
                                    </ul>
                                    <div class="itemMainFB">
                                        <div class="itemMainFBTxt" v-if="item.itemType == voteType.SCORING">
                                            {{ backTxt("投票方式：") }}<span>{{ backTxt("评分") }}</span>
                                            {{ backTxt("记票模式：") }}<span>{{item.isAnonymous ?backTxt("匿名制"):backTxt("实名制")}}</span>
                                            {{ backTxt("平均分：") }}<span>{{ setAllReview(item.result) }}</span>
                                            {{ backTxt("应评人数：") }}<span>{{ setUserLength(item.topicId) }}</span>
                                            {{ backTxt("实评人数：") }}<span>{{ actualEvaluation.get(item.id).length }}</span>
                                            {{ backTxt("弃评人数：") }}<span>{{ setUserLength(item.topicId) <= 0 ? 0 : setUserLength(item.topicId) - actualEvaluation.get(item.id).length }}</span>
                                            <label v-if="item.timing && item.timing > 0">
                                                {{ backTxt("倒计时：") }}
                                                <span :data-id="item.id">{{getFormatTimeFun(item)}}</span>
                                            </label>
                                        </div>
                                        <div class="itemMainFBTxt" v-else>
                                        {{ backTxt("投票方式：") }}<span>{{item.itemType==voteType.DEFAULT? backTxt("赞成/反对") :(item.isMultiple == voteMultiple.multiple ? backTxt("多选"): backTxt("单选"))}}</span>
                                        {{ backTxt("记票模式：") }}<span>{{item.isAnonymous ?  backTxt("匿名制") : backTxt("实名制")}}</span>
                                            {{ backTxt("参与投票人数：") }}<span>{{getVoteAllUser(item)}}{{  backTxt("人") }}</span>
                                            <label v-if="item.timing && item.timing > 0">{{ backTxt("倒计时：") }}<span
                                                    :data-id="item.id">{{getFormatTimeFun(item)}}</span></label>
                                        </div>
                                        <div class="itemMainFBBtn" :data-id="item.id">
                                            <li v-if="item.status != voteStatus.progress && userIsAdmin"
                                                class="btn btnStyle2 voteResetBtn" data-type="reset" :data-timing="item.timing" :data-title="item.title">
                                                <i></i>
                                                <span>{{backTxt("重置投票")}}</span>
                                            </li>
                                            <li v-if="item.status != voteStatus.progress" class="btn btnStyle1 voteResultBtn"
                                                data-type="push" :data-timing="item.timing">
                                                <i></i>
                                                <span>{{backTxt("查看结果")}}</span>
                                            </li>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div v-else class="noData">
                            <div class="nullStyle1">
                                <label>{{backTxt("暂无数据")}}</label>
                            </div>
                        </div>
                    </div>
                    <i class="bottomLogo"></i>`,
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
                    setUserLength(topicId){
                        // 计算议题下的终端人员
                        if (!that.vueObj.topicUserObj[topicId]) {
                            return 0
                        }
                        let num = 0;
                        that.vueObj.topicUserObj[topicId].forEach((item)=>{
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
                    /** 获取倒计时格式化 */
                    getFormatTimeFun: (item) => {
                        return _dmTool.timeStatus.formatTime(item.timing);
                    },
                    // 取结果比例
                    getVoteResultLen: (item, index) => {
                        var voteUserNum = that.vueObj.getVoteAllUser(item);
                        // || item.result[index]== undefined
                        if (voteUserNum == 0 ) {
                            return "0%";
                        }
                        else {
                            // console.log(item.result[index], '获取投票结果比例');
                            return parseInt(((item.result[index] && item.result[index].userIds.length>0) ? item.result[index].userIds.length : 0) / that.vueObj.getVoteAllUser(item) * 100) + '%';
                        }
                    },
                    /**获取投票总人数 */
                    getVoteAllUser: (item) => {
                        if (item.result.length > 0) {
                            var allUserIds = [];
                            for (var i = 0; i < item.result.length; i++) {
                                allUserIds = allUserIds.concat(item.result[i].userIds);
                            }
                            function uniqueArray(arr) {
                                return arr.filter((value, index, self) => {
                                    return self.indexOf(value) === index;
                                });
                            }
                            allUserIds = uniqueArray(allUserIds)
                            return allUserIds.length;
                        }
                        else {
                            return 0;
                        }
                    },
                    // 是否已投票
                    judgeVote: (item) => {
                        var voteJudge = false;
                        if (item.status == dm.sysEnum.voteStatus.progress) {
                            var voteResultList = item.result;
                            for (var i = 0; i < voteResultList.length; i++) {
                                if (voteResultList[i].userIds.includes(_dmApi.user.id)) {
                                    voteJudge = true;
                                }
                            }
                        }
                        return voteJudge;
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
        that.vueObj.list = [];
        that.setVoteListSort(that.vueObj,that.state.list);
        that.vueObj.topicUserObj = that.state.topicUserObj;
        that.vueObj.actualEvaluation = that.state.actualEvaluation;
        that.vueObj.showVoteId = that.state.showVoteId;
        that.vueObj.userIsAdmin = _dmStore.user.isHost;
    },
    /** 展开闭合 */
    listClickFun: function (i, t) {
        dm.listClickFun($(this.self), i, t);
    },

    // 设置评分投票中结果的排序
    setVoteListSort: function(vueObj,voteList){
        voteList.forEach((item)=>{
            if (item.itemType == dm.sysEnum.voteType.SCORING) {

                item.items.forEach((list)=>{
                    list.reviewFraction = vueObj.setReviewFraction(list.id, item.result);
                })

                item.items = item.items.sort((a,b)=>{
                    return b.reviewFraction - a.reviewFraction;
                })
            }
        })
        return vueObj.list = voteList;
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

        /** 列表展开 */
        clickFun(".itemLiTop", function (_this, _index) {
            that.listClickFun(_index);
        });

        /** 功能按钮 */
        clickFun(".btn", function (_this) {
            var vid = $(_this).parent().attr("data-id");
            var topicId = $(_this).parent().attr("data-topicId");
            var vtype = $(_this).attr("data-type");
            var vtiming = $(_this).attr("data-timing");
            var title = $(_this).attr("data-title");
            that.trigger("voteClick", {
                id: vid,
                type: vtype,
                timing: vtiming,
                topicId: topicId,
                title:title
            })
        })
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

        _dmStore.vote.voteAllFunCcco(function () {
            let topicIdList = new Map();
            // 实评人员
            let actualEvaluation = new Map();
            for (let i = 0; i < _dmStore.vote.voteList.length; i++) {
                let userList = [];
                _dmStore.vote.voteList[i].result.map((item, index) => {
                    // 已结束的投票 自定义投票中增加弃权结果选项
                    if (item.itemId == 0 && _dmStore.vote.voteList[i].status == dm.sysEnum.voteStatus.ended && _dmStore.vote.voteList[i].items[_dmStore.vote.voteList[i].items.length - 1].id != "0") {
                        _dmStore.vote.voteList[i].items.push(
                            {
                                id: "0",
                                isDefault: false,
                                itemName: i18next.t("弃权"),
                                sort: index
                            }
                        )
                    }
                    userList = [...new Set([...userList, ...item.userIds])];
                })
                if (!topicIdList.has(_dmStore.vote.voteList[i].topicId)) {
                    topicIdList.set(_dmStore.vote.voteList[i].topicId, 1);
                }
                // 投票下的实评人数
                actualEvaluation.set(_dmStore.vote.voteList[i].id,userList);
                // 议题id
                topicIdList.set(_dmStore.vote.voteList[i].topicId, 1);
            }
            
            // 议题id数组
            let keysArray = [...topicIdList.keys()];
            // 请求人员Promises
            let topicIdUserObjPromises = [];
            // 议题下的人员
            let topicUserObj = {};
            if (keysArray.length != 0) {
                if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
                    // 议题模式下查询投票中议题的下的人员
                    keysArray.map((item)=>{
                        _dmStore.meeting.nowmeeting.topics.map((list)=>{
                            if (item == list.id) {
                                topicIdUserObjPromises.push(list.getUsers().then((_data) => {
                                    return { [list.id]: _data };
                                }));
                            }
                        })
                    })
                } else{
                    topicIdUserObjPromises.push(_dmStore.meeting.nowmeeting.topics[0].getUsers().then((_data) => {
                        return { [_dmStore.meeting.nowmeeting.topics[0].id]: _data };
                    }));
                }
    
                Promise.all(topicIdUserObjPromises).then((results) => {
    
                    results.forEach(result => {
                        Object.assign(topicUserObj, result);
                    });
                    
                    // 现在可以安全地执行数据初始化了
                    view.dataFun({
                        list: _dmStore.vote.voteList,
                        showVoteId: _dmStore.vote.nowvote.id || 0,
                        topicUserObj: topicUserObj,
                        actualEvaluation:actualEvaluation,
                    });
                
                    // 重置上一次查看的投票
                    _dmStore.vote.nowvote = {};
                });
            } else{
                // 现在可以安全地执行数据初始化了
                view.dataFun({
                    list: _dmStore.vote.voteList,
                    showVoteId: _dmStore.vote.nowvote.id || 0,
                    topicUserObj: topicUserObj || {},
                    actualEvaluation: actualEvaluation,
                });
                // 重置上一次查看的投票
                _dmStore.vote.nowvote = {};
            }
        })

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })

        /** 功能按钮 */
        view.on("voteClick", function (args) {
            switch (args.type) {

                /** 发起投票 */
                case "start":
                    // 单机版本限制投票功能
                    if (dm.isDemo) {
                        _dmTool.tip.show("处于离线模式，不可用！")
                        return;
                    }
                    // 议题模式下判断投票状态
                    if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
                        for (let index = 0; index < _dmStore.meeting.nowmeeting.topics.length; index++) {
                            let _item = _dmStore.meeting.nowmeeting.topics[index];
                            // 投票议题状态为进行中时才可发起投票
                            if (_item.id == args.topicId && _item.status != dm.sysEnum.topicStatus.progress) {
                                return _dmTool.tip.show("只有进行中的议题下投票才能进行本次操作");
                            }
                        }
                    }
                    
                    _dmTool.alertBox.show({
                        type: "info",
                        txt: i18next.t("确认发起本次投票？"),
                        btn: [{
                            t: "取消"
                        },
                        {
                            t: "确认",
                            style: "default",
                            fun: function () {
                                /** 改变当前投票的选项的状态 改为正在投票中 */
                                _dmStore.vote.changeStatusFunCcco(args.id, dm.sysEnum.voteStatus.progress, function () {

                                    _dmApi.user.setUploadLog({
                                        "logEvent": _dmApi.config.enums.logEventType?.other,
                                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                                        "logTitle": "发起投票",
                                        "logMemo": _dmApi.user.nickname + "主持人发起了"+args.title+'投票',
                                        "sourceModule": "MENU-HYTP",
                                    })

                                    dm.showModule("TPZ", { id: args.id });
                                    
                                    var sendData = {}
                                    sendData.voteId = args.id
                                    sendData.timing = args.timing

                                    sendData.userIds = logic.getExcludeUser(args);

                                    /** 告知他人开始投票 */
                                    socket.send.sendStartVote(encodeURI(JSON.stringify(sendData)), sendData.userIds);
                                })

                                /** 判断是否有倒计时 */
                                if (args.timing != 0) {
                                    logic.countDown(args.id, args.timing, true)
                                }

                            }
                        }],
                        isClose: true
                    });
                    break;

                /** 进入投票 */
                case "enter":
                    dm.showModule("TPZ", { id: args.id });
                    break;

                /** 结束投票 */
                case "end":
                    // 单机版本限制投票功能
                    if (dm.isDemo) {
                        _dmTool.tip.show("处于离线模式，不可用！")
                        return;
                    }
                    _dmTool.alertBox.show({
                        type: "warning",
                        txt: i18next.t("投票进行中，确认结束本次投票？"),
                        btn: [{
                            t: "取消"
                        },
                        {
                            t: "确认",
                            style: "warning",
                            fun: function () {

                                _dmApi.user.setUploadLog({
                                    "logEvent": _dmApi.config.enums.logEventType?.other,
                                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                                    "logTitle": "结束投票",
                                    "logMemo": _dmApi.user.nickname + "主持人结束了"+args.title+'投票',
                                    "sourceModule": "MENU-HYTP",
                                })

                                if (dm.clockMap.has("vote" + args.id)) {
                                    dm.clockMap.get("vote" + args.id).destroy();
                                    dm.clockMap.delete("vote" + args.id);
                                }

                                /** 改变当前投票的选项的状态 改为结束投票 */
                                _dmStore.vote.changeStatusFunCcco(args.id, dm.sysEnum.voteStatus.ended, function () {

                                    dm.showModule("TPJG", { id: args.id });

                                    var sendData = {}
                                    sendData.voteId = args.id

                                    sendData.userIds = logic.getExcludeUser(args);

                                    /** 告知他人结束投票 */
                                    socket.send.sendEndVote(encodeURI(JSON.stringify(sendData)), sendData.userIds);
                                })
                            }
                        }],
                        isClose: true
                    });
                    break;

                /** 重置投票 */
                case "reset":
                    // 单机版本限制投票功能
                    if (dm.isDemo) {
                        _dmTool.tip.show("处于离线模式，不可用！")
                        return;
                    }
                    _dmTool.alertBox.show({
                        type: "warning",
                        txt: i18next.t("确认重置此投票？"),
                        btn: [{
                            t: "取消"
                        },
                        {
                            t: "确认",
                            style: "warning",
                            fun: function () {
                                _dmApi.user.setUploadLog({
                                    "logEvent": _dmApi.config.enums.logEventType?.other,
                                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                                    "logTitle": "重置投票",
                                    "logMemo": _dmApi.user.nickname + "主持人重置了"+args.title+'投票',
                                    "sourceModule": "MENU-HYTP",
                                })

                                /** 改变当前投票的选项的状态 改为正在投票中 */
                                _dmStore.vote.changeStatusFunCcco(args.id, dm.sysEnum.voteStatus.progress, function () {
                                    _dmStore.vote.voteAllFunCcco(function () {
                                        dm.showModule("TPZ", { id: args.id });

                                        var sendData = {}
                                        sendData.voteId = args.id
                                        sendData.timing = args.timing

                                        sendData.userIds = logic.getExcludeUser(args);

                                        /** 告知他人开始投票 */
                                        socket.send.sendStartVote(encodeURI(JSON.stringify(sendData)), sendData.userIds);
                                    })

                                })

                                /** 判断是否有倒计时 */
                                if (args.timing != 0) {
                                    logic.countDown(args.id, args.timing, true)
                                }
                            }
                        }],
                        isClose: true
                    });
                    break;

                /** 查看投票结果 */
                case "push":
                    dm.showModule("TPJG", { id: args.id });
                    break;
            }
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    // 获取投票数据
    getVoteAllFunCcco(callBack){
        _dmStore.vote.voteAllFunCcco(function () {
            for (let i = 0; i < _dmStore.vote.voteList.length; i++) {
                _dmStore.vote.voteList[i].result.map((item, index) => {
                    // 已结束的投票 自定义投票中增加弃权结果选项
                    if (item.itemId == 0 && _dmStore.vote.voteList[i].status == dm.sysEnum.voteStatus.ended && _dmStore.vote.voteList[i].items[_dmStore.vote.voteList[i].items.length - 1].id != "0") {
                        _dmStore.vote.voteList[i].items.push(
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
           
            if (callBack) {
                callBack();
            }
        })
    },

    /**
     * 投票功能中的倒计时
     * @param {*} voteId 倒计时 投票Id
     * @param {*} timing 倒计时时间
     * @param {*} e 倒计时结束，是否执行接口修改投票状态
     */
    countDown(voteId, timing, e) {

        dm.clockMap.forEach(function (value, key) {
            value.destroy();
            value = null;
        });

        var _tempObjTip = new _dmTool.ClockTip({
            // 是否为倒计时
            isBackSet: true,
            // 倒计时开始时间
            timeNum: timing,
            // 是否显示计时框
            isShow: true,
            // 计时结束回调
            setEnd: function (_this) {
                _this.destroy();
                _this = null;
                // 是否执行结束命令
                if (e) {
                    /** 改变当前投票的选项的状态 改为结束投票 */
                    _dmStore.vote.changeStatusFunCcco(voteId, dm.sysEnum.voteStatus.ended, function () {
                        dm.getModule("TPJG").then((_moduleObj) => {
                            if (!_moduleObj) return;

                            dm.showModule("TPJG", { id: voteId });

                            // 通知其他端，显示结果
                            var sendData = {}
                            sendData.voteId = voteId;
                            sendData.userIds = _moduleObj.getExcludeUser({ id: voteId });
                            _moduleObj.send.sendEndVote(encodeURI(JSON.stringify(sendData)), sendData.userIds);
                        })
                    })
                }
            },
            // 计时过程,每秒的变化回调
            setChange: function (_timing) {
                $("#votingDiv .itemMainFBTxt label span[data-id=" + voteId + "]").html(_dmTool.timeStatus.formatTime(_timing));
                $("#voteDiv .itemLi .itemMainFBTxt label span[data-id=" + voteId + "]").html(_dmTool.timeStatus.formatTime(_timing));
            }
        });
        dm.clockMap.set("vote" + voteId, _tempObjTip);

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
        /** 主持人发起投票 */
        _dmWebsocket.on("voteStart", function (_wsData) {
            if (!_dmStore.login.judgeSeat) {
                return
            }
            /** 如果打开，模块切换时关闭提示框 */
            _dmTool.alertBox.hide();

            dm.showModule("TPZ", { id: _wsData.data.voteId });

            /** 判断是否有倒计时 */
            if (_wsData.data.timing != 0) {
                logic.countDown(_wsData.data.voteId, parseInt(_wsData.data.timing),true);

            } else {
                /** 停止倒计时 */
                dm.clockMap.forEach(function (value, key) {
                    value.destroy();
                    value = null;
                });
            }
        });

        /** 主持人取消投票 */
        _dmWebsocket.on("voteCancel", function (_wsData) {
            if (!_dmStore.login.judgeSeat) {
                return
            }
            /** 如果打开，模块切换时关闭提示框 */
            _dmTool.alertBox.hide();

            if (dm.clockMap.has("vote" + _wsData.data.voteId)) {
                dm.clockMap.get("vote" + _wsData.data.voteId).destroy();
                dm.clockMap.delete("vote" + _wsData.data.voteId);
            }

            /**
             * 会议投票  重新获取投票数据并且刷新投票页面
             * 重新获取投票数据并且赋予内容
             */
            if (_dmStore.vote.nowvote.id == _wsData.data.voteId || dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "HYTP") {
                dm.showModule("HYTP");
            }
        });

        /** 投票列表相关内容变动后 */
        _dmWebsocket.on("voteReload", function (_wsData) {
            /** 当前正在看 */
            if (dm.uiPageUrl[dm.uiPageUrl.length - 1] && dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "HYTP" && dm.uiPageUrl[dm.uiPageUrl.length - 1].args.status == undefined) {
                /** 重新获取投票数据并且赋予内容 */
                dm.showModule("HYTP");
            } else{
                logic.getVoteAllFunCcco();
            }
        })
    },
    send: {
        /** 发送开始投票命令 */
        sendStartVote: function (data, userIds) {
            // _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("voteStart", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
            _dmWebsocket._commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
                "voteStart",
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
let moduleExport = Object.assign(state, logic);
export default moduleExport;