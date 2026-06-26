/** 选择用户框 */
let _dmTool;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "选择用户框",
        /** 模块标识 */
        nickTitle: "XZYH",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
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
    self: "#userSelect",
    /** 窗口容器 */
    boxObj: null,
    /** 数据 */
    state: {
        /** 用户列表 */
        userList: [],
        /** 选中的用户id */
        userIds: [],
        // 是否为多选
        mulType: false,
        // 是否有提示选择
        bottomTips:'',
        // 判断是选中还没选中
        select:false,
    },

    /** 显示 */
    showFun: function (_data) {
        var that = this;
        // 是否为多选
        this.state.mulType = _data.mulType || false;
        // 重置选中
        this.state.userIds = _data.userIds || [];
        // 赋予数据
        this.state.userList = _data.data;
        // 底部是否有提示选择
        this.state.bottomTips = _data.bottomTips

        // 生成DOM
        var userData = this.state.userList;
        var userListDom = "";
        for (var i = 0; i < userData.length; i++) {
            // 用户头像
            var userImg = "";
            if (userData[i].avatarPath) {
                userImg = `<div class="userAvatar userImg" style="background-image:url(` + dm.userImg(userData[i].avatarPath) + `);"></div>`;
            }
            else {
                if (userData[i].userSex == dm.sysEnum.userSex.woman) {
                    userImg = `<div class="userAvatar userImg woman"></div>`;
                }
                else {
                    userImg = `<div class="userAvatar userImg"></div>`;
                }
            }
            // dom结构
            userListDom += `
                <div class="userDiv" data-id="`+ userData[i].id + `">
                    `+ userImg + `
                    <div class="lName">`+ userData[i].nickname + `</div>
                    <div class="lGroup">`+ (userData[i].company || "-") + `</div>
                </div>
            `;
        };
        if( this.state.bottomTips){
            userListDom +=`
                    <div class='bottonTip active'>
                        <div class='bottonTipI'></div>
                        <div class='bottonTipT'>`+this.state.bottomTips+`</div>
                    </div>`

                    this.state.select=true
        }
        var userDom = `<div id="userSelect">` + userListDom + `</div>`;

        // 显示窗口
        that.boxObj = new _dmTool.formBox(
            // 弹框标识
            "userSelectBox",
            {
                title: i18next.t("选择人员"),
                formContent: userDom,
                btn: [
                    {
                        t: "取消",
                        style: "close",
                        fun: function () {
                            // 回调事件
                            that.boxObj.hideFun();
                        }
                    },
                    {
                        t: "确定",
                        style: "submit",
                        fun: function () {
                            if (that.state.userIds.length == 0) {
                                _dmTool.tip.show("请先选择用户！");
                            }
                            else {
                                that.boxObj.hideFun();
                                if(that.state.bottomTips){
                                    // 回调事件
                                    that.trigger("setData", { ids: that.state.userIds,opinionStatus:that.state.select });
                                }else{
                                    // 回调事件
                                    that.trigger("setData", { ids: that.state.userIds });
                                }
                            }
                        }
                    }
                ],
                // 初始化完成回调
                init: function () {
                    // 初始默认选中用户
                    if (that.state.userIds.length) {
                        for (var i = 0; i < that.state.userIds.length; i++) {
                            $("#userSelectBox .userDiv").each((index, item) => {
                                if ($(item).attr("data-id") == that.state.userIds[i]) {
                                    $(item).addClass("active");
                                }
                            })
                        }
                    }
                    that.eventFun();
                }
            });

    },
    hideFun: function () {
        if (this.boxObj) {
            this.boxObj.hideFun();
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

        /** 点击右下角提示 */
        clickFun(".bottonTip", function (_this) {
  
            if($(_this).hasClass("active")){
                $(_this).removeClass("active")
                that.state.userIds=false
            }else{
                $(_this).addClass("active")
                that.state.userIds=true
            }
        })

        /** 点击人员 */
        clickFun(".userDiv", function (_this) {

            var ids = [];
            // 是否为多选项
            if (that.state.mulType) {
                if ($(_this).hasClass("active")) {
                    $(_this).removeClass("active")
                } else {
                    $(_this).addClass("active")
                }

                $(that.self).find(".userDiv.active").each(function (index, item) {
                    ids.push($(item).attr("data-id"));
                })
            }
            else {
                $(that.self).find(".userDiv").removeClass("active");
                $(_this).addClass("active");
                ids.push($(_this).attr("data-id"));
            }

            that.state.userIds = ids;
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

        view.showFun(_data);

        /** 获取数据 */
        view.on("setData", function (args) {
            if (_data.callback) {
                _data.callback(args.ids,args.opinionStatus);
            };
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
    sendet: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmTool = objectArg.dmTool;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;