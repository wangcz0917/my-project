
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
var state = {

};

/** 业务 接口调用、方法等 */
var logic = {

    /** 当前协同状态 显示当前协同用户 */
    shareStatus: function (e) {
        // 是否显示当前协同用户
        if (e) {
            if (!$(".shareUser").length) {
                $("#app").append("<div class='shareUser'><span>" + i18next.t("当前用户：") + _dmApi.user.nickName + "</span></div>");
            }
            else {
                $("#app .shareUser").html("<span>" + i18next.t("当前用户：") + _dmApi.user.nickName + "</span>");
            }
        }
        else {
            if ($(".shareUser").length) {
                $(".shareUser").remove();
            }
        }
    }
};

/** 通信 websocket */
const socket = {
    listen: function () {

    },
    send: {

    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        socket.listen();
    });
});

export default Object.assign(state, logic, socket);