/** 打开xlsx文件 */

/** 页面样式 */
import './css/public.less';
import './js/xlsxUi.js';

/**
 * 模块数据
 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "xlsx查看",
        /** 模块标识 */
        nickTitle: "XLSX",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.xls
    },
};

$(function () {

    /** 输出对象集合 */
    dm.addModule(state).then((objectArg) => { });
});

export default state;