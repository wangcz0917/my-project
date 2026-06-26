let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 与前台对应的枚举值 */
window.jsEnum = {
  /** 页面跳转对应枚举 */
  page: {
    loading: { name: "初始化页面", value: 0 },
    initHome: { name: "首页框架", value: 1 },
    modulePage: { name: "模块页面", value: 2 },
  }
};


/** 存储数据 */
const state = {

}

/** 页面效果 */
const ui = {

    /**
     * 显示指定模块
     * @param {String} _name 简称
     * @param {Object} _data 数据传参
     * @param {Object} moduleInfo 模块信息 
     * @param {Object} moduleObj 模块对象
     */
    showModuleView: function (_name, _data, moduleInfo, moduleObj) {

        return (function () {

            // 隐藏加载页
            _dmTool.initLoadingPage.hide();
            
            // 确定功能模块形式
            switch (moduleInfo.pageType.value) {

                /** 初始化加载页面 */
                case jsEnum.page.loading.value: {

                    var tObj = $("#app");

                    moduleObj.show(tObj, _data);
                }
                    break;

                /** 首页框架 */
                case jsEnum.page.initHome.value: {

                    var tObj = $("#app");

                    moduleObj.show(tObj, _data);
                }
                    break;

                /** 模块页面进入 */
                case jsEnum.page.modulePage.value: {
                    var tObj = $("#app").find("#appointDoorplateNewBox>.content");

                    moduleObj.show(tObj, _data);
                }
                    break;
            }
        })()
    },

    /** 网络状态 */
    lanStatusView: function () {
        if (dm.isOnline) {
            $(".networkDisconnection").remove();
        } else{
            $("body").append("<div class='networkDisconnection'></div>")
            $(".networkDisconnection").unbind().click((event)=>{
                event.stopPropagation();
                _dmTool.tip.show("网络连接失败！");
            })
        }
    },

    /** 主题更新 */
    themeFunView: function () {
        // var logoImg = new Image();
        // logoImg.src = dm.configData.logo;
        // logoImg.onload = function () {
        //     $("body .topBarLogo").css({ "backgroundImage": "url(" + dm.configData.logo + ")" });
        // }
    },
};


/** 业务 接口调用 */
const logic = {
    // 加载页面模块
    initLoad: function () {        
        // 业务
        _dmStore.login = (require("./login/main.js").default);                    // 终端授权、登录、会议选择及用户选择确认业务
        _dmStore.meeting = (require("../../store/modules/meeting.js").default);   // 当前会议、会议列表、我的会议、会议信息
        
        // 视图
        require("./initHome/main.js").default;                  // 首页框架
        require("./login/nomeeting/main.js").default;           // 终端未启用页面

        _dmStore.dataPlay=(require("./module/meeting/main.js").default);            // 会议信息
        require("./module/reservationMeeting/main.js").default; // 会议预约
        require("./module/userLogin/main.js").default;          // 人员登录
        require("./module/roomBrief/main.js").default;          // 会议室简介
        require("./module/signIn/main.js").default;             // 签到
        
        require("./module/personalCenter/main.js").default;     // 个人中心页面
        require("./module/switchTheme/main.js").default;        // 切换主题页面
    }
};

$(function () {
    /** 输出对象集合 */
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        // 合并对象，并存
        Object.assign(dm, state, ui, logic);
    });
})