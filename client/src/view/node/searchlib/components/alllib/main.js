/** 库 默认菜单 搜索集合  */
let _dmApi, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    // 搜索类型枚举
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
    },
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
                    </div>
                </div>
                <div class="searchMainContent searchMenu">
                    <div class="searchMainContentMain searchMenuHost">
                        <div class="searchMainContentMainTop">
                            <span>`+ i18next.t("主持功能") + `</span>
                        </div>
                        <div class="searchMainContentMainList"></div>
                    </div>
                    <div class="searchMainContentMain searchMenuMore">
                        <div class="searchMainContentMainTop">
                            <span>`+ i18next.t("系统功能") + `</span>
                        </div>
                        <div class="searchMainContentMainList"></div>
                    </div>
                </div>
                <div class="searchMainContent searchResult"></div>
            </div>`);
    },
    /** 显示框 */
    showFun: function (obj) {
        this.init(this.pSelf);
        this.state.iconList = obj.iconList;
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
        // 主持功能
        if (that.state.iconList.host.length > 0) {
            var hostStr = "";
            for (var i = 0; i < that.state.iconList.host.length; i++) {
                let hostItem = dm.searchPage(that.state.iconList.host[i]);
                hostStr += `
                <dl class="menuBtn" data-name="` + hostItem[0].name + `">
                    <dd class="menu`+ hostItem[0].name + `"></dd>
                    <dt>`+ hostItem[0].title + `</dt>
                </dl>
            `;
            }
            $(that.self + " .searchMenuHost .searchMainContentMainList").html(hostStr);
            $(that.self + " .searchMenuHost").show();
        }
        else {
            $(that.self + " .searchMenuHost").hide();
        }

        // 系统功能
        if (that.state.iconList.guest.length > 0) {
            var guestStr = "";
            for (var i = 0; i < that.state.iconList.guest.length; i++) {
                let guestItem = dm.searchPage(that.state.iconList.guest[i]);
                guestStr += `
                <dl class="menuBtn" data-name="` + guestItem[0].name + `">
                    <dd class="menu`+ guestItem[0].name + `"></dd>
                    <dt>`+ guestItem[0].title + `</dt>
                </dl>
            `;
            }
            $(that.self + " .searchMenuMore .searchMainContentMainList").show().html(guestStr);
            $(that.self + " .searchMenuMore").show();
        }
        else {
            $(that.self + " .searchMenuMore").hide();
        }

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

        /** 搜索结果 html组合 */
        var searchResultHtml = function (_resultData) {
            var meeting = { itemHtml: "", num: 0 }
            var datum = { itemHtml: "", num: 0 }
            var vote = { itemHtml: "", num: 0 }
            var user = { itemHtml: "", num: 0 }
            var assignment = { itemHtml: "", num: 0 }
            var annotations = { itemHtml: "", num: 0 }
            if (_resultData.length > 0) {
                for (var i = 0; i < _resultData.length; i++) {
                    switch (_resultData[i].type) {
                        // 会议
                        case state.typeEnum.MEETING: {
                            meeting.num++;
                            meeting.itemHtml += `
                            <div class="searchListDiv summaryDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.MEETING + `">
                                <div class="searchListDivImg">
                                    <span class="status0"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>` +
                                // <i></i>
                                // <span class="user">白居易</span>
                                `</div>
                                </div>
                            </div>`;
                        }
                            break;
                        // 文件 
                        case state.typeEnum.MEETING_DATUM: {
                            datum.num++;
                            datum.itemHtml += `
                            <div class="searchListDiv searchFileDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.MEETING_DATUM + `">
                                <div class="searchListDivImg">
                                    <span class="fileExt `+ _resultData[i].suffix + `"></span>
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
                        // 投票
                        case state.typeEnum.VOTE: {
                            vote.num++;
                            vote.itemHtml += `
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
                            user.num++;
                            user.itemHtml += `                            
                            <div class="searchListDiv userDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.USER + `">
                                <div class="searchListDivImg">
                                    <span class="userAvatar"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>` +
                                // <i></i>
                                // <span class="rank">总经理</span>
                                `</div>
                                </div>
                            </div>`;
                        }
                            break;
                        // 任务
                        case state.typeEnum.ASSIGNMENT: {
                            assignment.num++;
                            assignment.itemHtml += `
                            <div class="searchListDiv taskDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.ASSIGNMENT + `">
                                <div class="searchListDivImg">
                                    <span class="status0"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>` +
                                // <i></i>
                                // <span class="user">进度：<span class="status0">30%</span></span>
                                `</div>
                                </div>
                            </div>`;
                        }
                            break;

                        // 历史批注
                        case state.typeEnum.COMMENT_HISTORY: {
                            annotations.num++;

                            var typeEnum = {
                                // 电子白板
                                whiteboard: "commentBlank",
                                // 文件批注
                                meeting_datum: "commentFile",
                                // 大图批注
                                meeting_datum_image: "commentImg",
                            }
                            var iconType = typeEnum[_resultData[i].commentObjectType] || "";

                            annotations.itemHtml += `
                            <div class="searchListDiv searchFileDiv" data-id="`+ _resultData[i].id + `" data-type="` + state.typeEnum.COMMENT_HISTORY + `" data-fType="` + _resultData[i].commentObjectType + `">
                                <div class="searchListDivImg">
                                    <span class="fileExt `+ iconType + `"></span>
                                </div>
                                <div class="searchListDivMain">
                                    <div class="searchListDivTitle">`+ _resultData[i].title + `</div>
                                    <div class="searchListDivInfo">
                                        <span class="time">`+ _dmTool.timeStatus.formatDate(_resultData[i].createTime, 4) + `</span>` + `
                                        <span class="fileStatus fileStatus`+ _resultData[i].id + `"></span>
                                    </div>
                                </div>
                            </div>`;
                        }
                            break;
                    }
                }
            }

            var moreBtnStr = "<div>" + i18next.t("更多") + "</div>";

            var resultHtml = "";
            if (meeting.num > 0) {
                resultHtml += `
                    <div class="searchMainContentMain searchSummary">
                        <div class="searchMainContentMainTop">
                            <span>`+ i18next.t("参与会议") + `</span>` + (meeting.num > 3 ? moreBtnStr : "") + `
                        </div >
                        <div class="searchMainContentMainList">`+ meeting.itemHtml + `</div>
                    </div > `
                //         <div class="searchListDiv summaryDiv">
                //             <div class="searchListDivImg">
                //                 <span class="status0"></span>
                //                 // <span class="status1"></span>
                //             </div>
                //             <div class="searchListDivMain">
                //                 <div class="searchListDivTitle">纪要名称纪要名称纪要名称纪要名称纪要名称纪要名称纪要名称纪要名称纪要名称纪要名称纪要名称纪要名称</div>
                //                 <div class="searchListDivInfo">
                //                     <span class="time">2023/12/12 12:00-14:00</span>
                //                     <i></i>
                //                     <span class="user">白居易</span>
                //                 </div>
                //             </div>
                //         </div>
                //     </div>
                // </div>`
            }
            if (datum.num > 0) {
                resultHtml += `
                <div class="searchMainContentMain searchFile">
                    <div class="searchMainContentMainTop">
                        <span>`+ i18next.t("会议文件") + `</span>`+ (datum.num > 3 ? moreBtnStr : "") + `
                    </div>
                    <div class="searchMainContentMainList">`+ datum.itemHtml + `</div>
                </div>`
                //       <div class="searchListDiv searchFileDiv">
                //           <div class="searchListDivImg">
                //               <span class="fileExt docx"></span>
                //           </div>
                //           <div class="searchListDivMain">
                //               <div class="searchListDivTitle">文件名称文件名称文件名称文件名称文件名称文件名称文件名称文件名称文件名称文件名称文件名称文件名称</div>
                //               <div class="searchListDivInfo">
                //                   <span class="time">2023/12/12 12:00</span>
                //                   <i></i>
                //                   <span class="size">1024</span>
                //               </div>
                //           </div>
                //       </div>
                //    <div>
                // </div>`
            }
            if (vote.num > 0) {
                resultHtml += `
                <div class="searchMainContentMain searchVote">
                    <div class="searchMainContentMainTop">
                        <span>`+ i18next.t("会议投票") + `</span>`+ (vote.num > 3 ? moreBtnStr : "") + `
                    </div>
                    <div class="searchMainContentMainList">`+ vote.itemHtml + `</div>
                </div>`
            }
            if (user.num > 0) {
                resultHtml += `
                    <div class="searchMainContentMain searchUser" >
                        <div class="searchMainContentMainTop">
                            <span>`+ i18next.t("通讯录") + `</span>`+ (user.num > 3 ? moreBtnStr : "") + `
                        </div>
                        <div class="searchMainContentMainList">`+ user.itemHtml + `</div>
                    </div>`
                //     <div class="searchListDiv userDiv">
                //         <div class="searchListDivImg">
                //             <span class="userAvatar"></span>
                //         </div>
                //         <div class="searchListDivMain">
                //             <div class="searchListDivTitle">孟浩然</div>
                //             <div class="searchListDivInfo">
                //                 <span class="company">杭州席媒科技有限公司</span>
                //                 <i></i>
                //                 <span class="rank">总经理</span>
                //             </div>
                //         </div>
                //     </div>
                // </div>`
            }
            if (assignment.num > 0) {
                resultHtml += `
                    <div class="searchMainContentMain searchTask" >
                        <div class="searchMainContentMainTop">
                            <span>`+ i18next.t("我的任务") + `</span>`+ (assignment.num > 3 ? moreBtnStr : "") + `
                        </div>
                        <div class="searchMainContentMainList">`+ assignment.itemHtml + `</div>
                    </div>`
                //         <div class="searchListDiv taskDiv">
                //             <div class="searchListDivImg">
                //                 <span class="status0"></span>
                //                 // <span class="status1"></span>
                //             </div>
                //             <div class="searchListDivMain">
                //                 <div class="searchListDivTitle">任务名称任务名称任务名称任务名称任务名称任务名称任务名称任务名称任务名称任务名称任务名称任务名称</div>
                //                 <div class="searchListDivInfo">
                //                     <span class="time">2023/12/12 12:00 - 2023/12/16 14:00</span>
                //                     <i></i>
                //                     <span class="user">进度：<span class="status0">30%</span></span>
                //                     // <span class="user">进度：<span class="status1">100%</span></span>
                //                 </div>
                //             </div>
                //         </div>
                //     </div>
                // </div>`
            }

            if (annotations.num > 0) {
                resultHtml += `
                    <div class="searchMainContentMain searchAnnotations" >
                        <div class="searchMainContentMainTop">
                            <span>`+ i18next.t("批注记录") + `</span>`+ (annotations.num > 3 ? moreBtnStr : "") + `
                        </div>
                        <div class="searchMainContentMainList">`+ annotations.itemHtml + `</div>
                    </div>`
            }


            if (resultHtml != "") {
                return resultHtml;
            }
            else {
                return `<div class='searchNull'><div class="nullStyle2"><label>`+ i18next.t("未搜索到内容") + `</label></div></div>`
            }
        }

        // 搜索 降低触发几率
        $(that.self).find("#searchInput").unbind().bind("focus propertychange", $.debounce(500, function () {
            var tT = $(this).val();
            if (that.state.inputVal == tT) {
                return
            }
            that.state.inputVal = tT;
            if (tT) {
                $(that.self + " .searchMenu").hide();
                $(that.self + " .searchResult").show();
            }
            else {
                $(that.self + " .searchMenu").show();
                $(that.self + " .searchResult").hide();
            }
            if (!tT) {
                tT = null;
            }
            let params = {
                search: tT,
                meetingId: _dmStore.meeting.nowmeeting.id
            }
            _dmApi.user.searchAll(params).then((_res) => {
                $(that.self).find(".searchResult").html(searchResultHtml(_res.data));
                dm.getModule("LIB").then((moduleObj) => {
                    if (moduleObj) {
                        moduleObj.setFileState(_res);
                    }
                })
                that.eventFun();
            })
        }))

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find("#searchInput"));

        /** 点击菜单 */
        clickFun("dl.menuBtn", function (_this) {
            var tT = $(_this).attr("data-name");
            that.trigger("menuClick", { menu: tT })
        });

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

        /** 点击更多纪要 */
        clickFun(".searchSummary .searchMainContentMainTop div", function () {
            let searchTxt = $(that.self).find("#searchInput").val();
            that.trigger("moreClick", {
                type: "summary",
                searchTxt: searchTxt
            })
        })

        /** 点击更多文件 */
        clickFun(".searchFile .searchMainContentMainTop div", function () {
            let searchTxt = $(that.self).find("#searchInput").val();
            that.trigger("moreClick", {
                type: "file",
                searchTxt: searchTxt
            })
        })

        /** 点击更多投票 */
        clickFun(".searchVote .searchMainContentMainTop div", function () {
            let searchTxt = $(that.self).find("#searchInput").val();
            that.trigger("moreClick", {
                type: "vote",
                searchTxt: searchTxt
            })
        })

        /** 点击更多用户 */
        clickFun(".searchUser .searchMainContentMainTop div", function () {
            let searchTxt = $(that.self).find("#searchInput").val();
            that.trigger("moreClick", {
                type: "user",
                searchTxt: searchTxt
            })
        })

        /** 点击更多任务 */
        clickFun(".searchTask .searchMainContentMainTop div", function () {
            let searchTxt = $(that.self).find("#searchInput").val();
            that.trigger("moreClick", {
                type: "task",
                searchTxt: searchTxt
            })
        })

        /** 点击更多历史批注 */
        clickFun(".searchAnnotations .searchMainContentMainTop div", function () {
            let searchTxt = $(that.self).find("#searchInput").val();
            that.trigger("moreClick", {
                type: "annotations",
                searchTxt: searchTxt
            })
        })

        /** 点击搜索 */
        clickFun(".searchtag", function () {
            var tT = $(that.self).find("#searchInput").val();
            if (tT) {
                $(that.self + " .searchMenu").hide();
                $(that.self + " .searchResult").show();
            }
            else {
                $(that.self + " .searchMenu").show();
                $(that.self + " .searchResult").hide();
            }
            if (!tT) {
                tT = null;
            }
            let params = {
                search: tT,
                meetingId: dmStore.meeting.nowmeeting.id
            }
            _dmApi.user.searchAll(params).then((_res) => {
                $(that.self).find(".searchResult").html(searchResultHtml(_res.data));
                dm.getModule("LIB").then((moduleObj) => {
                    if (moduleObj) {
                        moduleObj.setFileState(_res);
                    }
                })
                that.eventFun();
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

        view.pSelf = _dom;
        state.typeEnum = _data.typeEnum;

        /** 确认展现功能列表 */
        var iconFun = function () {
            var icon = { host: [], guest: [] };
            // icon.guest = JSON.parse(JSON.stringify(dm.homeMenu));
            icon.guest = icon.guest.concat(JSON.parse(JSON.stringify(dm.subMenu)))
            /** 合并主持人特有功能 */
            if (_dmStore.user.isHost) {
                icon.host = JSON.parse(JSON.stringify(dm.hostMenu));
            }
            return icon;
        }

        /** 数据初始化 */
        var userIconT = iconFun();
        view.showFun({
            iconList: userIconT
        })

        /** 点击菜单 */
        view.on("menuClick", function (args) {
            let menuObj = dm.searchPage(args.menu);
            if (menuObj[0]) {
                menuObj[0].step();
            }

            if (_data.callback) {
                _data.callback();
            }
        })

        /** 点击更多 */
        view.on("moreClick", function (args) {
            if (_data.searchback) {
                _data.searchback(args);
            }
        })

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