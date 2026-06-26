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
    /** 开始滚动 */
    startScorllSet: null,
    /** 滚动计时 */
    scrollInterval: null,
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
        this.state.voteObj = obj.vote;
        this.state.users = obj.users;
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
        try {
            clearTimeout(this.startScorllSet)
        } catch (e) { }
        try {
            cancelAnimationFrame(this.scrollInterval)
        } catch (e) { }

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
                    <div class="resultDivMain subPageBg">
                        <div class="itemTop">
                            <div class="itemTopTitle">{{voteObj.title}}</div>
                            <div class="itemTopMain" v-if="voteObj.itemType == voteType.SCORING">
                                <li>{{ backTxt("投票方式：") }}<span>{{ backTxt("评分") }}</span></li>
                                <li>{{ backTxt("记票模式：") }}<span>{{voteObj.isAnonymous ? backTxt("匿名制") : backTxt("实名制") }}</span></li>
                                <li>{{ backTxt("平均分：") }}<span>{{ setAllReview(voteObj.result) }}</span></li>
                                <li>{{ backTxt("应评人数：") }}<span>{{ setUserLength(users) }}</span></li>
                                <li>{{ backTxt("实评人数：") }}<span>{{ actualEvaluation.length  }}</span></li>
                                <li>{{ backTxt("弃评人数：") }}<span>{{ setUserLength(users) <= 0 ? 0 : setUserLength(users) - actualEvaluation.length }}</span></li>
                            </div>
                            <div class="itemTopMain" v-else>
                                <li>{{ backTxt("投票方式：") }}<span>{{voteObj.itemType==voteType.DEFAULT?backTxt("赞成/反对"):(voteObj.isMultiple == voteMultiple.multiple ? backTxt("多选"): backTxt("单选") )}}</span></li>
                                <li>{{ backTxt("记票模式：") }}<span>{{voteObj.isAnonymous ? backTxt("匿名制") : backTxt("实名制") }}</span></li>
                                <li>{{ backTxt("投票人数：") }}<span>{{getVoteAllUser(voteObj)}}{{ backTxt("人") }}</span></li>
                            </div>
                        </div>
                        <div class="itemMainF">                            
                            <ul id="scrollingDiv">
                                <li v-for="(item,index) in voteObj.items" :class="['resultItem' + item.id]">
                                    <div class="itemT">
                                        <div class="itemTxt">
                                            <span>{{getNo(index,voteObj.itemType)}}{{item.itemName}}</span>
                                        </div>
                                        <div class="itemLen">
                                            <span>
                                                <i v-if="voteObj.itemType == voteType.SCORING" :style="{width:setReviewFraction(item.id,voteObj.result,true) + '%' }"></i>
                                                <i v-else :style="{width:getResultWidth(voteObj,index)}"></i>
                                            </span>
                                            <label v-if="voteObj.itemType == voteType.SCORING">{{setReviewFraction(item.id,voteObj.result)}}{{ backTxt("分") }}</label>
                                            <label v-else>{{voteObj.result[index].userIds?voteObj.result[index].userIds.length:0}}{{ backTxt("票") }}</label>
                                        </div>
                                    </div>
                                </li>
                            </ul>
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
                    /** 投票项比例 */
                    getResultWidth: (voteObj, _index) => {
                        var userNum = that.vueObj.getVoteAllUser(voteObj);
                        if (userNum > 0) {
                            return parseInt((voteObj.result[_index].userIds ? voteObj.result[_index].userIds.length : 0) / userNum * 100) + '%';
                        }
                        else {
                            return "0%";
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

                    that.scrollResultFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.voteObj = {};
        // that.vueObj.voteObj = that.state.voteObj;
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
    },
    /** 触发滚动事件 */
    scrollResultFun: function () {
        var that = this;
        // 获取需要滚动的div元素  
        var scrollingDiv = document.getElementById('scrollingDiv');
        scrollingDiv.scrollTop = 0;

        // 设置滚动速度（单位：像素/毫秒）  
        var scrollSpeed = 2;

        // 设置滚动方向（true为向上，false为向下）  
        var scrollUp = true;

        // 设置初始延迟（单位：毫秒）  
        var initialDelay = 2000;
        var scrollFun = function () {
            // 初始延迟后开始滚动  
            try {
                clearTimeout(that.startScorllSet)
            } catch (e) { }
            that.startScorllSet = setTimeout(function startScrolling() {
                try {
                    cancelAnimationFrame(that.scrollInterval)
                } catch (e) { }
                var timer = function () {
                    that.scrollInterval = requestAnimFrame(function () {
                        // 获取当前滚动条的位置  
                        var scrollTop = scrollingDiv.scrollTop;

                        // 计算新的滚动条位置  
                        var newScrollTop = scrollTop + (scrollUp ? -scrollSpeed : scrollSpeed);

                        // 更新滚动条位置  
                        scrollingDiv.scrollTop = newScrollTop;

                        // 检查是否滚动到顶部或底部  
                        if ((scrollUp && newScrollTop <= 0) || (!scrollUp && newScrollTop >= scrollingDiv.scrollHeight - scrollingDiv.clientHeight)) {
                            // 改变滚动方向  
                            scrollUp = !scrollUp;
                            cancelAnimationFrame(that.scrollInterval);
                            scrollFun();
                        } else {
                            timer();
                        }
                    }); // 根据滚动速度调整此间隔，以保持平滑的滚动效果
                }
                timer();
            }, initialDelay);
        }
        scrollFun();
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
            var voteObj = {};
            for (var i = 0; i < _dmStore.vote.voteList.length; i++) {
                if (_dmStore.vote.voteList[i].id == _data.id) {
                    voteObj = _dmStore.vote.voteList[i];
                }
                _dmStore.vote.voteList[i].result.map((item, index) => {
                    // 自定义投票结果中弃权结果选项
                    if (item.itemId == 0) {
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

            _dmStore.vote.nowvote = voteObj;

            let userList = [];
            // 实评人员
            voteObj.result.map((item, index) => {
                userList = [...new Set([...userList, ...item.userIds])];
            })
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
        })

    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    }
};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 主持人完成投票 */
        _dmWebsocket.on("voteEnd", function (_wsData) {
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