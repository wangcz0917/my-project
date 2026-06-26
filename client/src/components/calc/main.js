/** 计算器 */
let _dmTool;

/** 页面样式 */
import './css/public.less';

import Calculator from './js/calculator.js';

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#calc-wrap",
    /** 外层容器 */
    pSelf: null,
    /** 移动对象 */
    moveObj: null,

    /** 初始化 */
    init: function (_dom) {

        if (!$(this.self).length) {
            $(_dom).append(`<div id="calc-wrap">
                <div class="calc-top">
                    <span>`+ i18next.t("计算器") + `</span>
                    <label></label>
                </div>
                <div class="calc-in-out">
                    <!-- 上一条运算记录 -->
                    <p class="calc-history" title=""></p>
                    <!-- 输入的数据 -->
                    <p class="calc-in"></p>
                    <!-- 输出的运算结果 -->
                    <p class="calc-out active"></p>
                </div>
                <table class="calc-operation">
                    <thead></thead>
                    <tbody>
                        <tr>
                            <td data-ac="cls" class="cls"><i>C</i></td>
                            <td data-ac="del"><i>&larr;</i></td>
                            <td data-ac="sq"><i>x<sup>2</sup></i></td>
                            <td data-ac="mul"><i>&times;</i></td>
                        </tr>
                        <tr>
                            <td data-val="7"><i>7</i></td>
                            <td data-val="8"><i>8</i></td>
                            <td data-val="9"><i>9</i></td>
                            <td data-ac="div"><i>&divide;</i></td>
                        </tr>
                        <tr>
                            <td data-val="4"><i>4</i></td>
                            <td data-val="5"><i>5</i></td>
                            <td data-val="6"><i>6</i></td>
                            <td data-ac="plus"><i>+</i></td>
                        </tr>
                        <tr>
                            <td data-val="1"><i>1</i></td>
                            <td data-val="2"><i>2</i></td>
                            <td data-val="3"><i>3</i></td>
                            <td data-ac="minus"><i>-</i></td>
                        </tr>
                        <td data-ac="per"><i>%</i> </td>
                        <td data-val="0"><i>0</i> </td>
                        <td data-ac="dot"><i>.</i> </td>
                        <td data-ac="eq" class="eq"><i>=</i> </td>
                    </tbody>
                </table>
            </div>`);
        }

        var that = this;
        $(this.self).find(".calc-top label").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            that.hideFun();
        }));

        new Calculator('#calc-wrap');
    },

    moveFun: function () {
        dm.stickFun($(this.self));
        if (!this.moveObj) {
            this.moveObj = new _dmTool.DragBind($(".calc-top,.calc-in-out"), $(this.self));
        }
    },

    /** 显示加载 */
    showFun: function () {

        this.init(this.pSelf);

        $(this.self).addClass("active");
        this.moveFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        $(this.self).find(".calc-top label").unbind();
        $(this.self).removeClass("active");
        dm.stickFun($(this.self), "no");
        /** 销毁 */
        if (this.moveObj) {
            this.moveObj.destroy();
            this.moveObj = null;
        }
        $(this.self).remove();
    }
};

/** 显示 */
function show() {
    view.showFun();
};
function hide(_destroy) {
    view.hideFun(_destroy);
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;

        dm.addPlugin().then((pluginObj) => {
            view.pSelf = pluginObj.dom;
        });
    });
})
export { show, hide };