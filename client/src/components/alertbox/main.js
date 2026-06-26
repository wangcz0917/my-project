/** 确认框 */
var _dmClient, _dmTool;

/** 页面样式 */
import './css/public.less';

const state = {
    // 需求记得被打开的特定弹框，用于特定情况下定向关闭
    boxList: []
}

/** 模块视图 */
const view = {

    /** 容器标识 */
    self: ".boxDiv",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        /** 弹窗对象 */
        boxObj: {
            /** 弹框类型 loading,info,warning,error,password,  password是属于密码验证 */
            type: "info",
            // 提示内容
            txt: "",
            // 是否有右上角关闭
            isClose: false,
            /** 按钮列表 */
            btn: [{
                t: "取消",
                style: "",
                fun: function () {
                    // 回调事件
                }
            },
            {
                t: "切换",
                // default warning danger ok
                style: "default",
                fun: function () {

                }
            }],
            // 关闭弹框，回调
            onClose: function () { }
        }
    },

    /** 初始化 */
    init: function (_dom, _id, passwordText) {
        if ((_id && !$(this.self + "." + _id).length) || !$(this.self + ".noId").length) {
            $(_dom).append(`        
                <div class="boxDiv `+ (_id ? _id : 'noId') + `">
                    <div class="boxMain">
                        <div class="boxMainTop">
                            <div class="boxMainTopI"></div>
                            <div class="boxMainTopT">`+ i18next.t((passwordText?passwordText:"密码") + "验证") + `</div> 
                        </div>
                        <div class="boxMainClose"></div>
                        <div class="boxMaintag"></div>
                        <div class="boxMainTxt"></div>
                        <div class="boxMainBtn"></div>
                    </div>
                    <div class="boxDivBg"></div>
                </div>
            `);
        }
    },

    /** 显示 */
    showFun: function (obj) {

        var that = this;
        var nowObj = null;
        // 记得特定弹框集合
        if (obj.id) {
            // 如查存在，先移除
            var nowBox = state.boxList.find(item => item.id == obj.id);
            if (nowBox) {
                nowBox.destroy && nowBox.destroy();
                /** 销毁 */
                $(this.self + ".box" + nowBox.id).find(".boxMainBtn li").unbind();
                $(this.self + ".box" + nowBox.id).removeClass("active").remove();
                state.boxList = state.boxList.filter(item => item.id !== nowBox.id);
            }
            
            state.boxList.push({
                id: obj.id,
                destroy: obj?.onClose
            });
            
            this.init(this.pSelf, "box" + obj.id);
            nowObj = $(this.self + "." + "box" + obj.id);
        }
        else {
            if ($(this.self + ".noId").length) {
                $(this.self + ".noId").remove();
            }
            this.init(this.pSelf, null, obj.passwordText);
            nowObj = $(this.self + ".noId");
        }
        this.state.boxObj = obj;
        nowObj.removeClass("active info warning error password").addClass(obj.type || "info");

        nowObj.find(".boxMainTxt").html(obj.txt);
        if (obj.btn && obj.btn.length) {
            var btnT = "";
            for (var i = 0; i < obj.btn.length; i++) {
                if(obj.btn[i].btnType=='update' && !dm.isDemo){
                    return; // 如果是更新按钮，且不是web浏览器，则不显示
                }
                btnT += '<li class="' + obj.btn[i].style + '">' + i18next.t(obj.btn[i].t) + '</li>'
            }
            nowObj.find(".boxMainBtn").html(btnT);
            /** 按钮点击 */
            nowObj.find(".boxMainBtn li").each(function (index) {

                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
                    if (obj.type == "password" && index == 1) {
                        // 密码输入正确还是错误都不会主动隐藏弹框
                    } else {
                        /** 关闭软键盘 */
                        _dmClient.set.closeOsk();

                        if (obj.id) {
                            that.hideFun({ id: obj.id });
                        }
                        else {
                            that.hideFun({ isMe: true });
                        }
                    }
                    if (obj.btn[index].fun) {
                        obj.btn[index].fun();
                    }
                }))
            })
        }
        else {
            nowObj.find(".boxMainBtn").remove();
        }
        nowObj.addClass("active");
        if (obj.isClose) {
            nowObj.find(".boxMainClose").show().unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
                if (obj.id) {
                    that.hideFun({ id: obj.id });
                }
                else {
                    that.hideFun({ isMe: true });
                }
                // 关闭回调
                if (obj.onClose) {
                    obj.onClose();
                }
            }));
        }
        else {
            nowObj.find(".boxMainClose").hide();
        }

        _dmTool.keyBoard.show(nowObj.find("input"));
    },

    /** 隐藏 */
    hideFun: function (_destroy) {
        // 关闭特定标识的弹框
        if (_destroy && _destroy.id) {
            var nowBox = state.boxList.find(item => item.id == _destroy.id);
            if (nowBox) {
                /** 销毁 */
                $(this.self + ".box" + nowBox.id).find(".boxMainBtn li").unbind();
                $(this.self + ".box" + nowBox.id).removeClass("active").remove();
                state.boxList = state.boxList.filter(item => item.id !== nowBox.id);
            }
        }
        // 只关闭公共的弹框
        else if (_destroy && _destroy.isMe) {
            $(this.self + ".noId").removeClass("active");
            /** 销毁 */
            $(this.self + ".noId").find(".boxMainClose").unbind();
            $(this.self + ".noId").find(".boxMainBtn li").unbind();
            $(this.self + ".noId").remove();
        }
        // 默认关闭所有弹框
        else {
            state.boxList.forEach(item => {
                item.destroy && item.destroy();
            })

            $(this.self).removeClass("active");
            /** 销毁 */
            $(this.self).find(".boxMainClose").unbind();
            $(this.self).find(".boxMainBtn li").unbind();
            $(this.self).remove();
            state.boxList = [];
        }
    }
};

/** 显示 */
function show(obj) {
    view.showFun(obj);
};
/**
 * 隐藏
 * @param {*} _destroy {id:xx}
 */
function hide(_destroy) {
    view.hideFun(_destroy);
};

$(function () {
    dm.addPlugin().then((pluginObj) => {
        _dmClient = pluginObj.dmClient;
        _dmTool = pluginObj.dmTool;
        view.pSelf = pluginObj.dom;
    });
})

export { show, hide };


// 实例
// 带标识的弹框
// dmTool.alertBox.show({
//     id: 'test1',
//     type: "info",
//     txt: "是否保存批注数据？",
//     btn: [],
//     isClose:true,
//     onClose:function(){}
// })
// 通用弹框
// dmTool.alertBox.show({
//     type: "info",
//     txt: "是否保存批注数据？",
//     btn: []
// })
// 支持的弹窗类型和按钮
// dmTool.alertBox.show({
//     id: 'test2',
//     type: "warning",// loading,info,warning,error
//     txt: "是否保存批注数据？",
//     btn: [{
//         t: "关闭",
//         style: "",
//         fun: function () {
//         }
//     },{
//         t: "常规",
//         style: "default",
//         fun: function () {
//         }
//     }{
//         t: "异常",
//         style: "danger",
//         fun: function () {
//         }
//     },{
//         t: "同意",
//         style: "ok",
//         fun: function () {
//         }
//     },{
//         t: "驳回",
//         style: "warning",
//         fun: function () {
//         }
//     }],
//     isClose: true,
//     onClose: function () { }
// })
// 关闭指定弹框
// dmTool.alertBox.hide({id:"test1"})
// 关闭所有
// dmTool.alertBox.hide()