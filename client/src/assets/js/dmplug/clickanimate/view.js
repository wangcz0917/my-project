import './public.less';

const clickAnimate = {
    // 开启状态
    status: false,
    /** 数据 */
    state: {},

    /** 初始化 */
    init: function () {
        var target = document.querySelector('body');
        var xT = 0;
        var yT = 0;
        /** 光晕显示 */
        var addRippleShow = function () {
            // 未开启
            if (!clickAnimate.status) return;

            var ripple = target.querySelector('.ripple');
            if (!ripple) {
                ripple = document.createElement('span');
                ripple.className = 'ripple';
                ripple.style.height = ripple.style.width = "30px";
                target.appendChild(ripple);
            }
            ripple.classList.remove('show');

            var top = yT - ripple.offsetHeight / 2 - document.body.scrollTop;
            var left = xT - ripple.offsetWidth / 2 - document.body.scrollLeft;
            ripple.style.top = top + 'px';
            ripple.style.left = left + 'px';
            ripple.classList.add('show');
            return false;
        };
        /** 手指开始及滑动记录x,y */
        var addRipple = function (e) {
            xT = e.pageX;
            if (!xT) {
                xT = e.touches[0].pageX;
                if (e.touches.length > 1) {
                    xT = 0;
                    yT = 0;
                    return false;
                }
            }
            yT = e.pageY;
            if (!yT) {
                yT = e.touches[0].pageY;
            }
            return false;
        };
        /** 鼠标点击 */
        var addRippleClick = function (e) {
            xT = e.pageX;
            yT = e.pageY;
            addRippleShow();
            return false;
        };
        // target.addEventListener('touchstart', addRipple, { passive: false });
        target.addEventListener('touchmove', addRipple, { passive: false });
        target.addEventListener('touchend', addRippleShow, { passive: false });
        target.addEventListener('click', addRippleClick, { passive: false });
    }

}

$(function () {
    clickAnimate.init();
})

window.clickAnimate = clickAnimate;