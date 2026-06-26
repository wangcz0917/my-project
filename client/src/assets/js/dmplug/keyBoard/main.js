let _dmTool, _dmClient;

import "./css/simple-input-method.css";
import { openSoftBoard, hideAndroidBoard, closeSoftBoard } from "./js/useSoftBoard.js";

// 绑定对象显示软键盘 限制键盘，禁原生
function show(_doms) {
    _doms.each(function () {
        /** 清除原先的获取焦点事件 */
        $(this)
            .blur(function () {
                _dmClient.set.closeOsk();
            })
            .focus(function (event) {
                hideAndroidBoard(event);
                _dmClient.set.openOsk();
            })
            .click(function (event) {
                hideAndroidBoard(event);
                // 打开键盘
                openSoftBoard(event, 'Chinese', 'change', 'exist');
            });

        // 监听元素的移除事件
        $(this).on('remove', function () {
            hide();
        });
    });
}

// 隐藏键盘
function hide() {
    // 关闭软键盘
    closeSoftBoard();
    // 关闭客户端键盘
    _dmClient.set.closeOsk();
    // 关闭安卓系统键盘
    hideAndroidBoard(event);
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
    })
})

export { show, hide };