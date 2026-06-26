import 'core-js/stable';
import 'regenerator-runtime/runtime';

/** 公共样式 */
import "./assets/css/public.less";

/** 载入插件库-----start----- */
/** 加载jqueryui */
import "./assets/js/lib/jqueryui/jquery-ui.min.js";
import "./assets/js/lib/jqueryui/jquery.ui.touch-punch.min.js";
/** 加载pako.min.js 压缩，解压 */
import "./assets/js/lib/pako.min.js";
/** 点击光晕动画 */
import "./assets/js/dmplug/clickanimate/view.js";
/** 频繁点击问题，插件 */
import './assets/js/lib/jquery-throttle-debounce.js';

// 帧渲染
import './assets/js/dmplug/render.js';

/** 导入Vue模块 */
import { Vue } from "./assets/js/lib/vue/vue.global.js";

window.Vue = Vue;

// 多语种支持
import i18next from 'i18next';
import zh from './assets/js/i18n/zh.json';
import en from './assets/js/i18n/en.json';
window.i18next = i18next;

let lang = window.localStorage?.getItem("lang") || "zh";
/** 多语种支持 */
i18next.init({
    lng: lang,
    debug: false,
    resources: {
        en, zh
    }
});
// 频繁提示日志
// i18next.logger.logger.output = function () { }

$("body").removeClass("en zh").addClass(lang);
$("body").addClass("hideLogo"); // 默认主题


/** 调试 */
// import VConsole from 'vconsole';
// const vConsole = new VConsole();
// const vConsole = new VConsole({ theme: 'dark' });

/** 载入插件库-----end----- */

// 初始化 公共变量、对象、方法;
window.dm = (require("./store/init.js").default);
dm.lang = lang;

$(function () {
    /** 加载初始化业务 */
    dm.init();
})