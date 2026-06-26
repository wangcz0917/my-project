/** 短时消息 */

/** 页面样式 */
import './css/public.less';

/** 加载DOM页面 */
import tipBoxView from './js/view.js';
const view = tipBoxView;

/** 显示 */
function show(txt) {
    view.showFun(i18next.t(txt));
}
/** 隐藏 */
function hide(_destroy) {
    view.hideFun(_destroy);
}

export { show, hide };