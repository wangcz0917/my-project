/** 表单详情框 */
let _dmTool;
/** 页面样式 */
import './css/public.less';


/** 模块视图 */
class formBox {

    constructor(_dom, _obj) {

        /** 容器标识 */
        this.self = "";
        /** 外层容器 */
        this.pSelf = null;
        /** 移动对象 */
        this.moveObj = null;

        /** 数据 */
        this.state = {
            // 标题名
            title: "",
            // 表单内容
            formContent: "<div></div>",
            /** 按钮列表 */
            btn: [
                {
                    t: "取消",
                    style: "close",
                    fun: function () {
                        // 回调事件
                    }
                },
                {
                    t: "提交",
                    style: "submit",
                    fun: function () {
                        // 回调事件
                    }
                },
                {
                    t: "删除",
                    style: "del",
                    fun: function () {
                        // 回调事件
                    }
                },
                {
                    t: "驳回",
                    style: "no",
                    fun: function () {
                        // 回调事件
                    }
                },
                {
                    t: "通过",
                    style: "yes",
                    fun: function () {
                        // 回调事件
                    }
                }
            ],
            init: function () {

            },
            close: function () { }
        };

        this.showFun(_dom, _obj);

    };

    /** 初始化 */
    init(_pdom, _domId) {

        var that = this;

        if (!$(this.self).length) {
            $(_pdom).append(`
                    <div class="formBoxDiv" id="`+ _domId + `">
                        <div class="formBoxTop">
                            <label></label>
                            <div class="formBoxClose"></div>
                        </div>
                        <div class="formBoxMain">
                            <div class="formBoxMainTxt"></div>
                            <div class="formBoxMainBtn"></div>
                        </div>                    
                    </div>
                `);
        };
    }

    /** 显示 */
    showFun(_dom, _obj) {

        var that = this;
        that.self = "#" + _dom;

        dm.addPlugin().then((pluginObj) => {

            _dmTool = pluginObj.dmTool;
            that.pSelf = pluginObj.dom;

            that.init(that.pSelf, _dom);

            that.state = _obj;

            $(that.self).find(".formBoxTop>label").html(_obj.title);
            $(that.self).find(".formBoxMainTxt").html(_obj.formContent);
            if (_obj.btn.length) {
                var btnT = "";
                for (var i = 0; i < _obj.btn.length; i++) {
                    btnT += '<li class="' + _obj.btn[i].style + '">' + i18next.t(_obj.btn[i].t) + '</li>'
                }
                $(that.self).find(".formBoxMainBtn").html(btnT);
                /** 按钮点击 */
                $(that.self).find(".formBoxMainBtn li").each(function (index) {
                    $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
                        _obj.btn[index].fun();
                    }))
                })
            }
            // 关闭
            $(that.self).find(".formBoxClose").unbind().bind("click", $.debounce(dm.clickDelay, function () {
                that.hideFun();
            }))
            $(that.self).addClass("active");
            that.moveFun();

            // 初始化完成回调
            if (that.state.init) {
                that.state.init();
            }
        });
    }

    /** 隐藏 */
    hideFun(_destroy) {
        if (this.state.close) {
            this.state.close()
        }

        $(this.self).removeClass("active");
        dm.stickFun($(this.self), "no");
        /** 销毁 */
        if (this.moveObj) {
            this.moveObj.destroy();
            this.moveObj = null;
        }
        $(this.self).find(".formBoxMainBtn li").unbind();
        $(this.self).remove();
    }

    moveFun() {
        dm.stickFun($(this.self));
        if (!this.moveObj) {
            this.moveObj = new _dmTool.DragBind($(this.self).find(".formBoxTop"), $(this.self));
        }
    }

}

export default formBox;