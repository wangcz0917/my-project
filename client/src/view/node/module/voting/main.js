/** 投票进行中页面 */
let _dmApi, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "投票进行中页面",
        /** 模块标识 */
        nickTitle: "TPZ",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#votingDiv",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 投票对象 */
        voteObj: {}
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='votingDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        var that = this
        that.state.voteObj = obj.vote;

        that.showFun();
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
                        /** 当前投票 */
                        voteObj: [],
                        /** 投票方式 */
                        voteMultiple: dm.sysEnum.voteMultiple,
                        // 默认、自定义
                        voteItemType: dm.sysEnum.voteType,
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>
                    <div class="votingDivMain subPageBg">
                        <!-- 非同意反对方式 -->
                        <div v-if="voteObj.itemType == voteItemType.CUSTOM">
                            <div class="itemTop">
                                <span>
                                    <label>{{voteObj.title}}</label>
                                </span>
                            </div>
                            <div class="itemMainF infoBoxDiv">
                                <ul>
                                    <li v-for="(item,index) in voteObj.items" :class="getLiStyleFun(item,index)" :data-id="item.id">
                                        <span>{{item.itemName}}</span>
                                    </li>
                                </ul>
                
                                <div class="itemMainFB">
                                    <div class="itemMainFBTxt">
                                        {{backTxt("投票方式：")}}<span>{{voteObj.itemType==1 ? backTxt("赞成/反对"):(voteObj.isMultiple == voteMultiple.multiple ? backTxt("多选"): backTxt("单选"))}}</span>
                                        {{backTxt("记票模式：")}}<span>{{voteObj.isAnonymous ? backTxt("匿名制"):backTxt("实名制")}}</span>
                                        <label v-if="voteObj.timing && voteObj.timing > 0">{{backTxt("倒计时：")}}<span :data-id="voteObj.id">{{getFormatTimeFun(voteObj)}}</span></label>
                                    </div>
                                    <div class="itemMainFBBtn">
                                        <!--<li class="btnStyle2 voteNoBtn">
                                            <span>弃权</span>
                                        </li>-->
                                        <li class="btnStyle1 voteYesBtn">
                                            <i></i>
                                            <span>{{backTxt("确认投票")}}</span>
                                        </li>
                                    </div>
                                </div>
                            </div>
                        </div>
                
                        <!-- 同意反对方式 -->
                        <div v-else-if="voteObj.itemType == voteItemType.DEFAULT">
                
                            <div class="itemMainTitle">
                                <span>{{voteObj.title}}</span>
                            </div>
                
                            <div class="itemMainF infoBoxDiv">
                                <div class="itemMainFC">
                                    <dl v-for="(item,index) in voteObj.items" :class="['voteBtn' + (index + 1)]" :data-id="item.id">
                                        <dd></dd>
                                        <dt>{{item.itemName}}</dt>
                                    </dl>
                                </div>
                                <div class="itemMainFB">
                                    <div class="itemMainFBTxt">
                                        {{backTxt("投票方式：")}}<span>{{backTxt("赞成/反对")}}</span>
                                        {{backTxt("记票模式：")}}<span>{{voteObj.isAnonymous ? backTxt("匿名制"):backTxt("实名制") }}</span>
                                        <label v-if="voteObj.timing && voteObj.timing > 0">{{backTxt("倒计时：")}}<span :data-id="voteObj.id">{{getFormatTimeFun(voteObj)}}</span></label>
                                    </div>
                                </div>
                            </div>
                        </div>
                
                        <!-- 评分评议 -->
                        <div v-else>
                            <div class="itemTop">
                                <span>
                                    <label>{{voteObj.title}}</label>
                                </span>
                            </div>
                            <div class="itemMainF infoBoxDiv">
                                <div class="itemMainFM">
                                    <div v-for="(item,index) in voteObj.items" :class="['voteScoreList',getLiStyleFun(item,index)]" :data-id="item.id">
                                        <span>{{item.itemName}}</span>
                                        <div class="voteScore">
                                            <span :class="'voteScoreNum' + i" v-for="i in 10">{{i}}</span>
                                        </div>
                                    </div>
                                    <div class="voteScoreTxt">
                                        <textarea class="reviewText" :placeholder="backTxt('请填写评议信息')"></textarea>
                                    </div>
                                </div>
                
                                <div class="itemMainFB">
                                    <div class="itemMainFBTxt">
                                        {{backTxt("投票方式：")}}<span>{{backTxt("评分评议")}}</span>
                                        {{backTxt("记票模式：")}}<span>{{voteObj.isAnonymous ? backTxt("匿名制"):backTxt("实名制") }}</span>
                                        <label v-if="voteObj.timing && voteObj.timing > 0">{{backTxt("倒计时：")}}<span :data-id="voteObj.id">{{getFormatTimeFun(voteObj)}}</span></label>
                                    </div>
                                    <div class="itemMainFBBtn">
                                        <li class="btnStyle1 voteYesBtn">
                                            <i></i>
                                            <span>{{backTxt("确认投票")}}</span>
                                        </li>
                                    </div>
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
                    /** 选择项class */
                    getLiStyleFun: (item, index) => {
                        return ('votingItem' + index) + " " + (that.judgeVote(item.id) ? 'active' : '');
                    },
                    /** 获取倒计时格式化 */
                    getFormatTimeFun: (item) => {
                        return _dmTool.timeStatus.formatTime(item.timing);
                    },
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
        that.vueObj.voteObj = that.state.voteObj;

        var tT = $(that.self).find(".votingDivMain");
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });
    },
    /** 判断是否已投票 */
    judgeVote: function (id) {
        var voteResultList = this.state.voteObj.result;
        var voteJudge = false;
        for (var i = 0; i < voteResultList.length; i++) {
            if (voteResultList[i].itemId == id && voteResultList[i].userIds.includes(_dmApi.user.id)) {
                voteJudge = true;
            }
        }
        return voteJudge;
    },
    // 评议投票查询评议和投票数据
    getReviewResult:function(){
        let that = this;
        // 评议投票去查询结果和评议
        if (_dmStore.vote.nowvote.itemType == dm.sysEnum.voteType.SCORING) {
            let voteUserId = _dmApi.user.id;
            _dmStore.vote.nowvote.getResult(voteUserId).then((res)=>{
                if (res.code == 0) {
                    res.data.map((item)=>{
                        // 查询获取的评议投票id
                        let voteScoreListDom = $(that.self).find(".itemMainFM").children("[data-id=" + item.itemId + "]");
                        if (item.itemScores[0]) {
                            // 展示选择的评议文字
                            $(voteScoreListDom).find(".voteScoreNum"+item.itemScores[0]).addClass("active").siblings().removeClass("active");
                        } else{
                            $(voteScoreListDom).find(".voteScoreNum"+10).addClass("active").siblings().removeClass("active");
                        }
                    })
                    let _params = {
                        voteIds: [_dmStore.vote.nowvote.id],
                        userIds: [_dmApi.user.id],
                    }
                    _dmStore.vote.nowvote.getCommentList(_params).then((res)=>{
                        if (res.code == 0) {
                            res.data.map((item)=>{
                                if (item.voteId == _dmStore.vote.nowvote.id) {
                                    $(that.self).find(".voteScoreTxt .reviewText").val(item.content);
                                }
                            })                        
                        }
                    })
                }
            })
        }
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

        this.getReviewResult();

        /** 点击默认选项 */
        clickFun(".itemMainFC dl", function (_this) {
            var voteData = [$(_this).attr("data-id")];

            that.trigger("voteItemBtn", {
                item: voteData
            });
        })

        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
        });
        /** 点击选择项 */
        clickFun(".itemMainF li", function (_this) {
            if ($(_this).hasClass("active")) {
                $(_this).removeClass("active");
            } else {
                /** 非多选，先取消其他选择 */
                if (that.state.voteObj.isMultiple != dm.sysEnum.voteMultiple.multiple) {
                    $(that.self).find(".itemMainF li").removeClass("active");
                }
                $(_this).addClass("active");
            }
        });
        /** 点击评分 */
        clickFun(".itemMainF .voteScore span", function (_this) {
            if (!$(_this).hasClass("active")) {
                $(_this).addClass("active").siblings().removeClass("active");
            }
        });
        /** 点击评分 */
        clickFun(".itemMainF .voteScore span", function (_this) {
            if (!$(_this).hasClass("active")) {
                $(_this).addClass("active").siblings().removeClass("active");
            }
        });
        /** 弃权 */
        // clickFun(".voteNoBtn", function (_this) {
        //     that.trigger("noClick", {
        //         item: []
        //     });
        // });
        /** 投票 */
        clickFun(".voteYesBtn", function (_this) {
            if ($(that.self).find(".itemMainF li.active").length || $(that.self).find(".itemMainF .voteScoreList .voteScore .active").length) {

                var itemList = [];
                // 评分投票分数
                var itemScores = [];
                // 评议文字
                let voteComment = "";
                $(that.self).find(".itemMainF li.active").each(function (index, item) {
                    if (!$(item).attr("data-id")) {
                        itemList.push("0");
                    } else {
                        itemList.push($(item).attr("data-id"));
                    }

                })
                
                if ($(that.self).find(".itemMainF .voteScoreList").is(":visible")) {
                    itemList = [];
                    $(that.self).find(".itemMainF .voteScoreList").each(function (index, item) {
                        itemList.push($(item).attr("data-id"));
                    })
                    $(that.self).find(".itemMainF .voteScoreList .voteScore .active").each(function (index, item) {
                        itemScores.push($(item).html());
                    })
                    voteComment = $(that.self).find(".itemMainF .reviewText").val();
                    
                }
                that.trigger("yesClick", {
                    item: itemList,
                    itemScores: itemScores,
                    voteComment: voteComment,
                });


            } else {
                _dmTool.tip.show("请先选择投票项");
            }
        });

        // 点击评议出现软键盘
        $(that.self).find(".reviewText")
            .unbind()
            .focus(function (event) {
                
            });

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find(".reviewText"));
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
            }
            _dmStore.vote.nowvote = voteObj;

            /** 数据初始化 */
            view.dataFun({
                vote: voteObj
            });
        })

        /** 返回 */
        view.on("reback", function (args) {
            dm.showModule("HYTP");
        })

        /** 弃权 */
        // view.on("noClick", function (args) {
        //     /** 页面跳转 */
        //     logic.confirmVoteFunCcco(args.item)
        // })

        /** 投票 */
        view.on("yesClick", function (args) {
            let _paras = {
                itemIds: args.item,
                itemScores: args.itemScores,
                voteComment: args.voteComment,
            }
            /** 页面跳转 */
            logic.confirmVoteFunCcco(_paras)
        })

        /** 投票项 */
        view.on("voteItemBtn", function (args) {
            let _paras = {
                itemIds: args.item,
            }
            /** 发送投票 */
            logic.confirmVoteFunCcco(_paras);
        })

    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /** 人员投票接口 */
    confirmVoteFunCcco(voteData) {

        var type = "info";
        var txt = i18next.t("确认提交投票选项？")
        /** 弃权传值 0 */
        // if (voteData.length == 0) {
        //     type = "warning";
        //     txt = "确认投弃权票？"
        // }
        _dmTool.alertBox.show({
            type: type,
            txt: txt,
            btn: [{
                t: "取消"
            },
            {
                t: "确认",
                style: "default",
                fun: function () {

                    if(dm.isDemo){
                        _dmTool.tip.show("您已完成投票！");
                        /** 返回投票页面 */
                        dm.showModule("HYTP");
                        return;
                    }
                    /** 人员投票接口 */
                    _dmStore.vote.nowvote.setResult(voteData).then((_res) => {
                        if (_res.code == 0) {
                            _dmTool.tip.show("您已完成投票！");
                            /** 返回投票页面 */
                            dm.showModule("HYTP");
                            
                            let voteTitleList = [];
                            let isVoteScore = false;
                            view.state.voteObj.items.map((item)=>{
                                if (voteData.itemIds.indexOf(item.id) != -1) {
                                    let voteTitle = voteData.itemScores && voteData.itemScores.length > 0? item.itemName + "(" + voteData.itemScores[voteData.itemIds.indexOf(item.id)] + ")" : item.itemName;
                                    if (voteData.itemScores) {
                                        isVoteScore = true;
                                    }
                                    voteTitleList.push(voteTitle);
                                }
                            })
                            let logMemo = _dmApi.user.nickname + "提交投票"+ voteTitleList.join(",") +"选项";
                            if (isVoteScore) {
                                logMemo = _dmApi.user.nickname + "提交评分"+ voteTitleList.join(",") + (voteData.voteComment? "评议：" + voteData.voteComment :"");
                            }
                            _dmApi.user.setUploadLog({
                                "logEvent": _dmApi.config.enums.logEventType?.other,
                                "logLevel": _dmApi.config.enums.logLevelType?.info,
                                "logTitle": "提交投票",
                                "logMemo": logMemo,
                                "sourceModule": "MENU-HYTP",
                            })
                        }
                        else {
                            _dmTool.tip.show(_res.msg);
                        }
                    })
                }
            }],
            isClose: true
        });
    },
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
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