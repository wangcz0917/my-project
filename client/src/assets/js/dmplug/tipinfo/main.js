/** 状态提醒消息 */

/** 页面样式 */
import './css/public.less';

/** 模块视图 */
import tipInfoView from './js/view.js';
const view = tipInfoView;

/**
 * 显示
 * @param {类型} _type ：success | info | warning
 * @param {显示的提示内容} _txt 
 * @param {用于跳转的模式} _module 
 */
function show(_type, _txt, _module) {
    view.showFun(_type, _txt, _module);

}
/** 隐藏 */
function hide(_destroy) {
    view.hideFun(_destroy);
}
export { show, hide };