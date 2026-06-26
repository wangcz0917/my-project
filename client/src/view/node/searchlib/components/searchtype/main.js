/** 搜索指定类内容 */
let _dmApi, _dmTool, _dmStore;

const userTask = require('../../../usercenter/components/task/main.js').default;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 搜索结果 */
    searchResultList: [],
    // 类型枚举
    typeEnum: {}
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#searchMain",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        inputVal: "",
        // 滚动查询的最后一条数据id
        pageIndexId:"",
    },
    // 搜索内容
    searchTxt: '',
    /** 初始化 */
    init: function (_dom) {
        $(_dom).html(`                 
            <div id="searchMain">
                <div class="searchMainSearch">
                    <div class="searchInputBox">
                        <label>
                            <input type="text" id="searchInput" placeholder="`+ i18next.t("请输入关键词") + `">
                        </label>
                        <div class="searchtag"></div>
                    </div>`+
            // <div>
            //     <span>数量:<span>10个</span></span>
            // </div>
            `</div>
                <div class="searchMainContent searchResult">
                    <div class="searchMainContentMain">
                        <div class="searchMainContentMainList"></div>
                    </div>
                </div>
            </div>            
        `);
    },
    /** 更新数据 */
    dataFun: function (obj) {
        this.searchTxt = obj.searchTxt;
        this.init(this.pSelf);
        this.showFun();
    },
    /** 显示框 */
    showFun: function () {
        $(this.self + " .searchResult").show();
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {

        var that = this;

        var domClass = "";
        switch (Number(state.searchType)) {
            case state.typeEnum.MEETING:
                domClass = "searchSummary";
                break;
            case state.typeEnum.MEETING_DATUM:
                domClass = "searchFile";
                break;
            case state.typeEnum.VOTE:
                domClass = "searchVote";
                break;
            case state.typeEnum.USER:
                domClass = "searchUser";
                break;
            case state.typeEnum.ASSIGNMENT:
                domClass = "searchTask";
                break;
            case state.typeEnum.COMMENT_HISTORY:
                domClass = "searchAnnotations";
                break;
        }
        $(this.self + " .searchMainContentMain").addClass(domClass);

        $(this.self + " #searchInput").val(this.searchTxt);
        let searchTxt = this.searchTxt;
        if (!this.searchTxt) {
            searchTxt = null;
        }
        that.searchFun(searchTxt);

        that.eventFun();
    },

    /** 加载功能按钮 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }
        /** 点击按钮 */
        clickFun(".searchListDiv", function (_this) {
            var _type = $(_this).attr("data-type");
            var _id = $(_this).attr("data-id");
            var _title = $(_this).find(".searchListDivTitle").text();
            var _ftype = $(_this).attr("data-fType");

            that.trigger("itemClick", {
                type: _type,
                id: _id,
                title: _title,
                ftype: _ftype
            })
        })

        /** 点击搜索 */
        clickFun(".searchtag", function () {
            var tT = $(that.self).find("#searchInput").val();
            if (!tT) {
                tT = null;
            }
            that.searchFun(tT);
        })

        /** 搜索 */
        $(that.self).find("#searchInput").unbind().bind("focus propertychange", $.debounce(500, function () {
            var tT = $(this).val();
            if (that.state.inputVal == tT) {
                return
            }
            that.state.inputVal = tT;
            if (!tT) {
                tT = null;
            }
            that.searchFun(tT);
        }))

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find("#searchInput"));

        // 接口有问题暂时隐藏
        // {
        //     // 选择你想要监听滚动的div元素  
        //     var scrollDiv = $(that.self).find(".searchMainContent");

        //     // 监听div的滚动事件  
        //     scrollDiv.scroll(function () {
        //         // 获取div元素的高度  
        //         var divHeight = scrollDiv.height();

        //         // 获取div元素的滚动条滚动的距离  
        //         var scrollPosition = scrollDiv.scrollTop();

        //         // 获取div元素内部内容的总高度  
        //         var contentHeight = scrollDiv[0].scrollHeight;

        //         // 如果滚动到接近底部（例如，距离底部还有div高度的1/4），则加载更多内容  
        //         if (scrollPosition + divHeight >= contentHeight - divHeight / 10) {
        //             if ($(that.self + " .searchMainContent .dataEnd").length > 0 || that.state.pageIndexId == state.searchResultList[state.searchResultList.length - 1].id) {
        //                 return;
        //             }
        //             else {
        //                 // 加载数据提示
        //                 if ($(that.self + " .searchMainContent .dataLoading").length == 0) {
        //                     $(that.self + " .searchMainContent").append("<span class='dataLoading'>- " + i18next.t("更多数据加载中") + " -</span>");
        //                 }
        //             }
        //             // 这里是加载内容的代码，可能是通过Ajax请求或其他方式  
        //             // 从服务器获取更多数据并返回
        //             var pageIndex = null;
        //             // 指定最后一条内容
        //             if (state.searchResultList.length > 0) {
        //                 pageIndex = {
        //                     id: state.searchResultList[state.searchResultList.length - 1].id,
        //                     createTime: state.searchResultList[state.searchResultList.length - 1].createTime,
        //                 }
        //                 that.state.pageIndexId = state.searchResultList[state.searchResultList.length - 1].id;
        //             }

        //             // 搜索
        //             var tT = $(that.self).find("#searchInput").val();
        //             if (!tT) {
        //                 tT = null;
        //             }
        //             _dmApi.user.searchChild({
        //                 "type": state.searchType,
        //                 "search": tT,
        //                 "pageIndex": pageIndex,
        //                 "meetingId": _dmStore.meeting.nowmeeting.id,
        //             }).then((_res) => {
        //                 if (_res && _res.data && _res.data.length > 0) {
        //                     state.searchResultList.push(..._res.data);
        //                     // 将新数据添加到div容器中  
        //                     // 假设新数据是HTML字符串或者jQuery对象  
        //                     $(that.self).find(".searchMainContentMainList").append(that.searchResultHtml(_res.data));

        //                     dm.getModule("LIB").then((moduleObj) => {
        //                         if (moduleObj) {
        //                             moduleObj.setFileState(_res);
        //                         }
        //                     })

        //                     // 重新计算div的高度和滚动位置，以便下一次能够正确加载更多内容  
        //                     divHeight = scrollDiv.height();
        //                     scrollPosition = scrollDiv.scrollTop();
        //                     contentHeight = scrollDiv[0].scrollHeight;
        //                     that.eventFun();
        //                 }
        //                 else {
        //                     $(that.self + " .searchMainContent .dataLoading").html("- " + i18next.t("没有更多数据了") + " -").addClass("dataEnd").removeClass("dataLoading");
        //                 }
        //             })
        //         }
        //     });
        // }
    },
    // 搜索内容
    searchFun: function (tT) {
        var that = this;
        var pageIndex = null;
        // 搜索
        _dmApi.user.searchChild({
            "type": state.searchType,
            "search": tT,
            "pageIndex": pageIndex,
            "meetingId": _dmStore.meeting.nowmeeting.id,
        }).then((_res) => {
            // 防止接口未返回，就点击别的内容，然后新内容被覆盖问题
            dm.getModule("LIB").then((moduleObj) => {
                if (moduleObj) {
                    if (state.searchType == moduleObj.clickType) {
                        if (!_res) {
                            _res = {
                                data: []
                            }
                        }
                        _res.data = _res.data ? _res.data : [];
            
                        if( state.searchType == '2' || state.searchType == '4'){
                            _res.data.map((item,idnex)=>{
                                if(state.searchType == '2'){
                                    // item.title = item.title + dm.setlevelMeetingName(item.encryptLevel)
                                }else{
                                    if( item.title.indexOf("（")==-1 && item.title.indexOf("）")==-1 ){
                                        item.title = item.title + dm.setlevelUserName(item.encryptLevel)
                                    }
                                    
                                }
                            })
                        }
            
                        state.searchResultList = _res.data;
                        that.state.pageIndexId = "";
                        $(that.self).find(".searchMainContentMainList").html(that.searchResultHtml(_res.data));
                        dm.getModule("LIB").then((moduleObj) => {
                            if (moduleObj) {
                                moduleObj.setFileState(_res);
                            }
                        })
                        that.eventFun();
                    }
                }
            })
        })
    },

    /** 搜索结果 html组合 */
    searchResultHtml: function (_resultData) {
        var resultHtml = "";
        for (var i = 0; i < _resultData.length; i++) {
            if (_resultData[i].type == state.searchType) {
                switch (_resultData[i].type) {
                    // 会议 
                    case state.typeEnum.MEETING:
                        resultHtml += `
                            <div class="searchListDiv summaryDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.MEETING + `">
                                <div class="searchListDivImg">
                                    <span class="status0"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>
                                    </div>
                                </div>
                            </div>`;
                        break;
                    // 文件 
                    case state.typeEnum.MEETING_DATUM: {
                        resultHtml += `
                            <div class="searchListDiv searchFileDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.MEETING_DATUM + `">
                                <div class="searchListDivImg">
                                    <span class="fileExt `+ _resultData[i].suffix + `"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">`

                                    if(dm.setlevelMeetingName(_resultData[i].encryptLevel,true)){
                                        resultHtml += `<span class="fileEncryptLevel">`+ dm.setlevelMeetingName(_resultData[i].encryptLevel,true) + `</span>`
                                    }
                                       

                        resultHtml += `<span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>
                                        <span class="fileStatus fileStatus`+ _resultData[i].id + `"></span>
                                    </div>
                                </div>
                            </div>`;
                    }
                        break;
                    // 投票
                    case state.typeEnum.VOTE: {
                        resultHtml += `
                            <div class="searchListDiv voteDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.VOTE + `">
                                <div class="searchListDivImg">
                                    <span></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>
                                    </div>
                                </div>
                            </div>`;
                    }
                        break;
                    // 用户
                    case state.typeEnum.USER: {
                        resultHtml += `
                            <div class="searchListDiv userDiv" data-id="` + _resultData[i].id + `" data-type="` + state.typeEnum.USER + `">
                                <div class="searchListDivImg">
                                    <span class="userAvatar"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>
                                    </div>
                                </div>
                            </div>`;
                    }
                        break;
                    // 任务
                    case state.typeEnum.ASSIGNMENT: {
                        resultHtml += `
                            <div class="searchListDiv taskDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.ASSIGNMENT + `">
                                <div class="searchListDivImg">
                                    <span class="status0"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>
                                    </div>
                                </div>
                            </div>`;
                    }
                        break;
                    // 历史批注
                    case state.typeEnum.COMMENT_HISTORY: {
                        var typeEnum = {
                            // 电子白板
                            whiteboard: "commentBlank",
                            // 文件批注
                            meeting_datum: "commentFile",
                            // 大图批注
                            meeting_datum_image: "commentImg",
                        }
                        var iconType = typeEnum[_resultData[i].commentObjectType] || "";
                        resultHtml += `
                            <div class="searchListDiv searchFileDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.COMMENT_HISTORY + `" data-fType="` + _resultData[i].commentObjectType + `">
                                <div class="searchListDivImg">
                                    <span class="fileExt `+ iconType + `"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>
                                        <span class="fileStatus fileStatus`+ _resultData[i].id + `"></span>
                                    </div>
                                </div>
                            </div>`;
                    }
                        break;
                }
            }
        }
        if (resultHtml != "") {
            return resultHtml;
        }
        else {
            return `<div class='searchNull'><div class="nullStyle2"><label>` + i18next.t("未搜索到内容") + `</label></div></div>`
        }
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
        state.searchResultList = [];

        view.pSelf = _dom;
        state.searchType = _data.searchType;
        state.typeEnum = _data.typeEnum;

        /** 数据初始化 */
        view.dataFun({
            searchTxt: _data.searchTxt
        });

        /** 点击结果项 */
        view.on("itemClick", function (args) {
            if (_data.clickItem) {
                _data.clickItem(args);
            }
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
    listen: function () { },
    send: {}
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

export default logic;