/** 会议纪要  */
let _dmApi, _dmWebsocket, _dmTool, _dmStore;
/** 页面样式 */
import './css/public.less';

import './js/lib/editor.js';

import './js/template.js';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "会议纪要 ",
        /** 模块标识 */
        nickTitle: "HYJY",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#summaryConAll",
    /** 数据 */
    state: {

    },

    // 文件模板数据内容
    templateForm: null,

    formData: [],
    editorData: '',
    pkid: '',

    templateData: [],
    pageNo: 1,
    pageSize: 12,
    minutesContent: '',
    templateId: '',

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            //<div class='summaryConBoxVicoe'></div>
            _self.html(`
           
                <div id='summaryConAll'>

                    <div id='summaryConViceo'></div>

                    <div id='summaryConBox'>
                        <div class='summaryConTop'>
                            <div class='summaryConTopT'>
                                <div class='summaryConTopTT'>中国船舶集团有限公司党组召开2023年第一轮</div>
                                <div class='summaryConTopTB'>（创建人：白居易）</div>
                            </div>
                            <div class='summaryConClose'></div>
                        </div>
                
                        <div class='wordContent summaryCon'>
                            <div class='wordContentBox'></div>
                        </div>

                        <div class='summaryConBL'>
                            <div class='summaryConBLRecords'><div></div>`+ i18next.t("会议记录") +`</div>
                            <div class='summaryConBLtemplate'><div></div>`+ i18next.t("模板") +`</div>
                        </div>
                        <div class='summaryConBR'>
                            <div class='summaryConBRUp'><div></div>`+ i18next.t("放大") +`</div>
                            <div class='summaryConBRDown'><div></div>`+ i18next.t("缩小") +`</div>
                            <div class='summaryConBRSave'><div></div>`+ i18next.t("保存") +`</div>
                        </div>
                        <div class='summaryConBBox'>
                            <div class='summaryConBBoxData'></div>
                        </div>
                    </div>

                   
                </div>
            `);
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        var that = this

        that.minutesContent = obj.minutesContent
        that.pkid = obj.pkid
        that.templateId = obj.templateId

        $(that.self).find(".summaryConBBoxItem[data-pkid=" + that.templateId + "]").addClass("active")
        // 单机版本不加载语音识别
        if(!dm.isDemo){
            $(that.self).find(".summaryConBLRecords,.summaryConBLtemplate").show();
        }else{
            $(that.self).find(".summaryConBLRecords,.summaryConBLtemplate").hide();
        }
        $(that.self).find(".summaryConBLtemplate, .summaryConBBox").removeClass("leftStyle");
        // 是否开启会议记录
        if (!(_dmApi.config.tenantSystem && _dmApi.config.tenantSystem.ENABLE_SPEECH_RECOGNITION == 1)) {
            $(that.self).find(".summaryConBLRecords,.summaryConBLtemplate").hide();
            $(that.self).find(".summaryConBLtemplate, .summaryConBBox").addClass("leftStyle");
        }

        
        that.showFun();
    },
    /** 显示 */
    showFun: function () {

        var that = this;
        $(that.self).parent().addClass("active");

        this.domFun();

        var tT = $(that.self).find(".summaryBoxMain");
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.eventFun()
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },

    /** 数据可视化 */
    domFun: function () {
        var that = this
        $(that.self + " .summaryConTopTT").html(_dmStore.meeting.nowmeeting.meetingName);
        $(that.self + " .summaryConTopTB").html(dmApi.user.nickname);

        that.showTemplateForm()
    },

    // 显示并且渲染对应的语音识别内容
    showSummaryConViceo: function () {
        var that = this
        if ($(that.self).find("#summaryConViceo").hasClass("active")) {
            $(that.self).find("#summaryConViceo").removeClass("active")
            $(that.self).find("#summaryConViceo").html("")
            $(that.self).find(".summaryConBLRecords").removeClass("changes")

            // setTimeout(function(){
            $(that.self).find(".summaryConBRUp").click()
            // },300)
        } else {
            dm.showModule("HYJL", { dom: '.summaryConViceo', callback: function(){
                $(that.self).find(".summaryConBRDown").click()
            }});
            $(that.self).find(".summaryConBLRecords").addClass("changes")

            // setTimeout(function () {

            // }, 1000)

        }
        // $(that.self).find(".summaryConViceo").html(str)
    },

    // 渲染对应的数据模板
    showTemplateForm: function () {
        var that = this
        that.templateForm = new editerTemplate($('.wordContentBox'));

        that.templateForm.changesTheme(that.templateData)
        that.templateForm.changesData(that.formData, that.editorData)

        // 第一次通过模板渲染
        that.templateForm.templateView(that.templateId);

        if (that.minutesContent) {
            // 通过保存过的纪要进行渲染
            that.templateForm.view(that.minutesContent)
        }
    },

    // 获取会议模板
    getMinutesTemplateFun: function (callback) {
        var that = this
        var params = {}
        params.pageNo = that.pageNo
        params.pageSize = that.pageSize
        params.name = ""

        _dmStore.meeting.nowmeeting.getMinutesTemplate(params).then(res => {
            // res.data.records=[]
            that.templateData = res && res.data? res.data.records: [];
            var str = ''
            that.templateData.map((item, index) => {
                str += "<div class='summaryConBBoxItem' data-pkid=" + item.pkid + ">"
                str += "  <img src=" + item.templateImg + " />" + item.templateName + ""
                str += "</div>"
            })

            $(that.self).find(".summaryConBBox .summaryConBBoxData").html(str)

            if (callback) {
                callback()
            }
        })
    },

    // 获取会议纪要
    getMinutesFun: function (callback) {
        var that = this
        var params = {}
        params.meetingId = _dmStore.meeting.nowmeeting.id
        _dmStore.meeting.nowmeeting.getMinutes(params).then(res => {
            if (callback) {
                callback(res? res.data: []);
            }
        })
    },

    // 保存会议纪要
    saveMinutesFun: function () {
        var that = this
        var fontSize = $(that.self).find("#formContainer").css("font-size")
        var params = {}
        params.meetingId = _dmStore.meeting.nowmeeting.id
        params.minutesContent = that.templateForm.exportHtml(fontSize)
        params.pkid = that.pkid
        params.templateId = that.templateId

        _dmStore.meeting.nowmeeting.saveMinutes(params).then(res => {
            if (res.code == 0) {
                _dmTool.tip.show("保存成功！");
            } else {
                _dmTool.tip.show(res.msg);
            }
            let logMemo = _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议保存会议纪要" + (res.code == 0?"" : "失败");
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.save,
                "logLevel": res.code == 0? _dmApi.config.enums.logLevelType?.info : _dmApi.config.enums.logLevelType?.error,
                "logTitle": "会议纪要",
                "logMemo": logMemo,
                "sourceModule": "MENU-HYJY",
            })
        })
    },

    // 大小写转换
    numberToChnChar: function (n) {
        var chnNum = "";
        var chnNumChar = ["零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十"];

        if (!dm.isZhLang()) {
            return n;
        }

        if (n < 11) {
            chnNum = chnNumChar[n];
        } else if (n < 100) {
            var numArray = n.toString().split('');

            if (numArray[0] != 1) {
                chnNum += chnNumChar[parseInt(numArray[0])]
            }
            chnNum += "十";
            if (numArray[1] != 0) {
                chnNum += chnNumChar[parseInt(numArray[1])];
            }
        }
        return chnNum;
    },

    getScaleValue: function (element) {
        var computedStyle = window.getComputedStyle(element);
        var transform = computedStyle.transform || computedStyle.webkitTransform || computedStyle.mozTransform;
        var matrix = new DOMMatrixReadOnly(transform);
        return Math.sqrt(matrix.a * matrix.a + matrix.b * matrix.b); // 对于X轴缩放
    },

    /** 事件 **/
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", function (e) {
                    e.stopPropagation();
                    callback(this, index);
                })
            })
        }

        // 放大
        clickFun(".summaryConBRUp", function (_this) {
            var scaleValue = that.getScaleValue($('.wordContentBox')[0]);
            // var fontSize=$(that.self).find("#formContainer").css("font-size")
            // 限制最大缩放值为2.0
            if (scaleValue >= 2.0) {
                _dmTool.tip.show("已达到最大放大倍数");
                return;
            }
            scaleValue = parseFloat(scaleValue) + 0.1
            // fontSize=parseInt(fontSize)+1
            $(that.self).find(".wordContentBox").css("transform", 'scale(' + scaleValue + ')')

            var paddingLeft = parseInt($('.wordContentBox').css('padding-left'));
            var paddingRight = parseInt($('.wordContentBox').css('padding-right'));

            var allWidth = $(that.self).find("#summaryConBox").width()

            var width = ($(that.self).find(".wordContentBox").width() + paddingLeft + paddingRight) * scaleValue
            if (width > allWidth) {
                $(that.self).find(".wordContentBox").css("margin", '15px 0')
            } else {
                var left = (allWidth - width) / 2
                $(that.self).find(".wordContentBox").css("margin", '15px ' + left + 'px')
            }
        })

        // 缩小
        clickFun(".summaryConBRDown", function (_this) {
            var scaleValue = that.getScaleValue($('.wordContentBox')[0]);
            // 限制最小缩放值为0.5
            if (scaleValue <= 0.5) {
                _dmTool.tip.show("已达到最小缩小倍数");
                return;
            }
            scaleValue = parseFloat(scaleValue) - 0.1
            
            $(that.self).find(".wordContentBox").css("transform", 'scale(' + scaleValue + ')')

            var paddingLeft = parseInt($('.wordContentBox').css('padding-left'));
            var paddingRight = parseInt($('.wordContentBox').css('padding-right'));
            var width = ($(that.self).find(".wordContentBox").width() + paddingLeft + paddingRight) * scaleValue

            var allWidth = $(that.self).find("#summaryConBox").width()
            if (width > allWidth) {
                $(that.self).find(".wordContentBox").css("margin", '15px 0')
            } else {
                var left = (allWidth - width) / 2
                $(that.self).find(".wordContentBox").css("margin", '15px ' + left + 'px')
            }
        })

        // 点击显示会议模板
        clickFun(".summaryConBLtemplate", function (_this) {

            if (that.templateData.length == 0) {
                _dmTool.tip.show("会议模板为空，请联系后台进行配置");
                return
            }

            if ($(_this).hasClass("clickActie")) {
                $(_this).removeClass("clickActie")
                $(that.self).find(".summaryConBBox").hide()
            } else {
                $(_this).addClass("clickActie")
                $(that.self).find(".summaryConBBox").show()
            }
        })

        // 退出
        clickFun(".summaryConClose", function (_this) {
            that.trigger("reback", {});
        })

        // 跳转会议记录页面
        clickFun(".summaryConBLRecords", function (_this) {
            // dm.showModule("HYJL");
            if (!dm.isOnline) {
                _dmTool.tip.show("处于离线模式，不可用！");
                return
            }
            that.showSummaryConViceo();
        })

        // 保存
        clickFun(".summaryConBRSave", function (_this) {
            if (!dm.isOnline) {
                _dmTool.tip.show("处于离线模式，不可用！");
                return
            }
            that.saveMinutesFun()
        })

        // 点击模板
        clickFun(".summaryConBBoxItem", function (_this) {
            $(that.self).find(".summaryConBBoxItem").removeClass("active")
            $(_this).addClass("active")
            that.templateId = $(_this).attr("data-pkid")
            that.templateForm.templateView(that.templateId);

            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.other,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "会议纪要",
                "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中更改会议纪要模板",
                "sourceModule": "MENU-HYJY",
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

        // 禁止进行拖拽
        document.addEventListener('dragstart', function (event) {
            event.preventDefault();
        });

        var userList = []
        _dmStore.user.userList.map((item, index) => {
            userList.push(item.nickname+dm.setlevelUserName(item.encryptLevel))
        })

        var str = ''
        _dmStore.meeting.nowmeeting.topics.map((item, index) => {
            str += '"<h4>'+ i18next.t("议题") +'' + view.numberToChnChar(index + 1) + '：' + item.title + '</h4>"'
        })



        view.formData = [
            { name: 'meetingName', value: _dmStore.meeting.nowmeeting.meetingName },
            { name: 'meetingTime', value: _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.openTime, 4) },
            { name: 'address', value: _dmStore.meeting.nowmeeting.roomNames.join() },
            { name: 'attend', value: userList.join('、') },
            { name: 'absent', value: "" },
            { name: 'presence', value: userList.join('、') },
            { name: 'recorder', value: "" }
        ]

        view.editorData = str

        view.getMinutesTemplateFun(function () {
            view.getMinutesFun(function (data) {
                var templateId = 0
                if (view.templateData.length > 0) {
                    view.templateData.map((item, index) => {
                        if (item.isDefault) {
                            templateId = item.pkid
                            return
                        }
                    })
                }
                view.dataFun({
                    "minutesContent": data.length > 0 ? data[0].minutesContent : '',
                    "pkid": data.length > 0 ? data[0].pkid : '',
                    "templateId": data.length > 0 ? data[0].templateId : templateId
                })
                // view.templateData[0].pkid
            })
        })



        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })

    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
};

/** 模块通信 */
const socket = {
    listen: function () {

        _dmWebsocket.on("ttt", function (_wsData) {

        });

    },
    send: {
        /** 控制他人操作 */
        ttt1: function (params, limit) {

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