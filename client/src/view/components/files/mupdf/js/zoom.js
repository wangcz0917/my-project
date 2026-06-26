// (function (window, document, Math) {

var utils = (function () {
    var me = {};

    var _elementStyle = document.createElement('div').style;
    var _vendor = (function () {
        var vendors = ['t', 'webkitT', 'MozT', 'msT', 'OT'],
            transform,
            i = 0,
            l = vendors.length;

        for (; i < l; i++) {
            transform = vendors[i] + 'ransform';
            if (transform in _elementStyle) return vendors[i].substr(0, vendors[i].length - 1);
        }

        return false;
    })();

    function _prefixStyle(style) {
        if (_vendor === false) return false;
        if (_vendor === '') return style;
        return _vendor + style.charAt(0).toUpperCase() + style.substr(1);
    }

    me.getTime = Date.now || function getTime() {
        return new Date().getTime();
    };

    me.extend = function (target, obj) {
        for (var i in obj) {
            target[i] = obj[i];
        }
    };

    me.addEvent = function (el, type, fn, capture) {
        el.addEventListener(type, fn, !!capture);
    };

    me.removeEvent = function (el, type, fn, capture) {
        el.removeEventListener(type, fn, !!capture);
    };

    me.extend(me.style = {}, {
        transform: _prefixStyle('transform'),
        transformOrigin: _prefixStyle('transformOrigin'),
    });

    me.offset = function (el) {
        var left = -el.offsetLeft,
            top = -el.offsetTop;

        while (el = el.offsetParent) {
            left -= el.offsetLeft;
            top -= el.offsetTop;
        }

        return {
            left: left,
            top: top
        };
    };

    me.extend(me.eventType = {}, {
        touchstart: 1,
        touchmove: 1,
        touchend: 1,

        mousedown: 2,
        mousemove: 2,
        mouseup: 2
    });

    me.extend(me.ease = {}, {
        circular: {
            style: 'cubic-bezier(0.1, 0.57, 0.1, 1)', // Not properly "circular" but this looks better, it should be (0.075, 0.82, 0.165, 1)
            fn: function (k) {
                return Math.sqrt(1 - (--k * k));
            }
        }
    });

    return me;
})();

function FileZoom(el, options) {
    this.wrapper = typeof el == 'string' ? document.querySelector(el) : el;
    this.scroller = this.wrapper.children[0];
    this.scrollerStyle = this.scroller.style;
    this.wrapperW = this.wrapper.clientWidth;
    this.wrapperH = this.wrapper.clientHeight;
    this.scrollerW = this.scroller.clientWidth;
    this.scrollerH = this.scroller.clientHeight;

    this.options = {

        maxWidth: 1000,
        minWidth: 1000,

        preventDefault: true,
        disableMouse: 'ontouchstart' in window,
        bindToWrapper: typeof window.onmousedown === "undefined"

    };

    for (var i in options) {
        this.options[i] = options[i];
    }

    this.x = 0;
    this.y = 0;
    this.startX = 0;
    this.startY = 0;
    this.scale = 1;

    this._events = {};

    // 是否缩放时出现小于屏大小的情况
    this.scaleXMin = false;
    this.scaleYMin = false;

    this._init();

    this.wrapperOffset = utils.offset(this.wrapper);

    this.scrollTo(0, 0);

    this.enabled = true;

    // 单指滑动记录，用于计算是否翻页
    this.moveSx = 0;
    this.moveSy = 0;
    this.moveEX = 0;
    this.moveEY = 0;
    this.moveStatus = false;
}

FileZoom.prototype = {

    _init: function () {
        this._initEvents();
        this._initZoom();
    },

    destroy: function () {
        this._initEvents(true);
        clearTimeout(this.resizeTimeout);
        this.resizeTimeout = null;
    },

    _start: function (e) {

        if (!this.enabled || (this.initiated && utils.eventType[e.type] !== this.initiated)) {
            return;
        }

        this.initiated = utils.eventType[e.type];

        this.startX = this.x;
        this.startY = this.y;

        this.moveSx = e.pageX || e.touches?.[0].pageX;
        this.moveSy = e.pageY || e.touches?.[0].pageY;

        this.moveStatus = true;
    },

    _move: function (e) {
        if (this.enabled && !this.scaled) {
            this.moveEx = e.pageX || e.touches?.[0].pageX;
            this.moveEy = e.pageY || e.touches?.[0].pageY;
        }
        else {
            this.moveStatus = false;
        }
    },

    _end: function (e) {
        if (this.enabled && this.moveStatus) {
            var moveXLen = Math.abs(this.moveSx - this.moveEx);
            var moveYLen = Math.abs(this.moveSy - this.moveEy);
            if (moveYLen < 60 && moveXLen > 300) {
                this._execEvent('turn', {
                    type: (this.moveSx - this.moveEx) > 0 ? "right" : "left"
                });
            }
        }

        this.moveSx = 0;
        this.moveSy = 0;
        this.moveEX = 0;
        this.moveEY = 0;
        this.moveStatus = false;

        this.initiated = false;
    },

    // 容器大小变更
    resetPosition: function () {

        this.wrapperW = this.wrapper.clientWidth;
        this.wrapperH = this.wrapper.clientHeight;
        this.scrollerW = this.scroller.clientWidth;
        this.scrollerH = this.scroller.clientHeight;

        var x = this.x,
            y = this.y;

        x = this.scrollShowPosX(x);
        y = this.scrollShowPosY(y);

        if (x == this.x && y == this.y) {
            return false;
        }

        this.scrollTo(x, y);
    },

    on: function (type, fn) {
        if (!this._events[type]) {
            this._events[type] = [];
        }

        this._events[type].push(fn);
    },

    off: function (type, fn) {
        if (!this._events[type]) {
            return;
        }

        var index = this._events[type].indexOf(fn);

        if (index > -1) {
            this._events[type].splice(index, 1);
        }
    },

    _execEvent: function (type) {
        if (!this._events[type]) {
            return;
        }

        var i = 0,
            l = this._events[type].length;

        if (!l) {
            return;
        }

        for (; i < l; i++) {
            this._events[type][i].apply(this, [].slice.call(arguments, 1));
        }
    },

    scrollTo: function (x, y) {

        this.x = x = parseInt(this.scrollShowPosX(x));
        this.y = y = parseInt(this.scrollShowPosY(y));
        this.scrollerStyle[utils.style.transform] = 'translate(' + x + 'px,' + y + 'px) scale(' + this.scale + ')';
    },

    _initEvents: function (remove) {
        var eventType = remove ? utils.removeEvent : utils.addEvent,
            target = this.options.bindToWrapper ? this.wrapper : window;

        // eventType(window, 'orientationchange', this);
        // eventType(window, 'resize', this);

        if (!this.options.disableMouse) {
            eventType(this.wrapper, 'mousedown', this);
            eventType(target, 'mousemove', this);
            eventType(target, 'mousecancel', this);
            eventType(target, 'mouseup', this);
        }

        eventType(this.wrapper, 'touchstart', this);
        eventType(target, 'touchmove', this);
        eventType(target, 'touchcancel', this);
        eventType(target, 'touchend', this);

        eventType(this.scroller, 'transitionend', this);
        eventType(this.scroller, 'webkitTransitionEnd', this);
        eventType(this.scroller, 'oTransitionEnd', this);
        eventType(this.scroller, 'MSTransitionEnd', this);
    },

    _initZoom: function () {
        this.scrollerStyle[utils.style.transformOrigin] = '0 0';
    },

    _zoomStart: function (e) {
        var c1 = Math.abs(e.touches[0].pageX - e.touches[1].pageX),
            c2 = Math.abs(e.touches[0].pageY - e.touches[1].pageY);

        this.touchesDistanceStart = Math.sqrt(c1 * c1 + c2 * c2);

        this.startScale = this.scale;

        this.originX = this.wrapper.scrollLeft + Math.abs(e.touches[0].pageX + e.touches[1].pageX) / 2 + this.wrapperOffset.left - this.x;
        this.originY = this.wrapper.scrollTop + Math.abs(e.touches[0].pageY + e.touches[1].pageY) / 2 + this.wrapperOffset.top - this.y;

        this.scaleXMin = false;
        this.scaleYMin = false;
        this._execEvent('zoomStart');
    },

    _zoom: function (e) {
        if (!this.enabled || utils.eventType[e.type] !== this.initiated) {
            return;
        }

        if (this.options.preventDefault) {
            e.preventDefault();
        }

        var c1 = Math.abs(e.touches[0].pageX - e.touches[1].pageX),
            c2 = Math.abs(e.touches[0].pageY - e.touches[1].pageY),
            distance = Math.sqrt(c1 * c1 + c2 * c2),
            scale = 1 / this.touchesDistanceStart * distance * this.startScale,
            lastScale,
            x, y;
        this.scaled = true;

        if (this.options.maxWidth <= this.scrollerW * scale) {
            this.scale = this.options.maxWidth / this.scrollerW;
            lastScale = this.scale / this.startScale;
        } else if (this.options.minWidth >= this.scrollerW * scale) {
            this.scale = this.options.minWidth / this.scrollerW;
            lastScale = this.scale / this.startScale;
        } else {
            lastScale = scale / this.startScale;
            this.scale = scale;
        }
        x = this.originX - this.originX * lastScale + this.startX;
        y = this.originY - this.originY * lastScale + this.startY;

        // 无缩放，即最大或最小时，继续想放大或缩小
        if (lastScale == 1) {
            return
        }
        this.scrollTo(x, y);

        this._execEvent('zoom');
    },

    _zoomEnd: function (e) {

        if (!this.enabled || utils.eventType[e.type] !== this.initiated) {
            return;
        }

        // if (this.options.preventDefault) {
        //     e.preventDefault();
        // }

        this.initiated = 0;

        this.scaled = false;

        this._execEvent('zoomEnd', {
            x: this.x,
            y: this.y,
            scale: this.scale
        });
    },

    handleEvent: function (e) {
        switch (e.type) {
            case 'touchstart':
            case 'mousedown':
                this._start(e);

                if (e.touches && e.touches.length > 1) {
                    //缩放时间间隔处理，windows分辨率较大的情况下
                    this.zoomTimeTemp = utils.getTime();
                    this._zoomStart(e);
                }
                break;
            case 'touchmove':
            case 'mousemove':
                this._move(e);
                if (e.touches && e.touches[1]) {
                    //缩放时间间隔处理，windows分辨率较大的情况下
                    var timeTemp = utils.getTime();
                    if (timeTemp - this.zoomTimeTemp > 10) {
                        this.zoomTimeTemp = timeTemp;
                        this._zoom(e);
                    }
                    return;
                }
                break;
            case 'touchend':
            case 'mouseup':
            case 'touchcancel':
            case 'mousecancel':
                if (this.scaled) {
                    this._zoomEnd(e);
                    return;
                }
                this._end(e);
                break;
            // case 'orientationchange':
            // case 'resize':
            //     this.resetPosition();
            //     break;
        }
    },

    // 居中 开始
    scrollShowPosX: function (x) {
        var domW = this.scrollerW * this.scale;
        var xTemp = (this.wrapperW - domW) / 2;

        //在内容区域小于或等于屏宽的情况下，居中显示或从内容非超屏时放大
        if (xTemp >= 0 || this.scaleXMin) {
            x = parseInt(xTemp);
            this.scaleXMin = true;
            this.originX = domW / 2;
            this.wrapper.scrollLeft = 0;
        } else {
            x = x;
            this.scaleXMin = false;
        }
        return x;
    },

    scrollShowPosY: function (y) {
        var domH = this.scrollerH * this.scale;
        var yTemp = (this.wrapperH - domH) / 2;

        //在内容区域小于或等于屏宽的情况下，居中显示或从内容非超屏时放大
        if (yTemp >= 0 || this.scaleYMin) {
            y = parseInt(yTemp);
            this.scaleYMin = true;
            this.originY = domH / 2;
            this.wrapper.scrollTop = 0;
        } else {
            y = y;
            this.scaleYMin = false;
        }
        return y;
    }
};

FileZoom.utils = utils;

if (typeof module != 'undefined' && module.exports) {
    module.exports = FileZoom;
} else if (typeof define == 'function' && define.amd) {
    define(function () {
        return FileZoom;
    });
} else {
    window.FileZoom = FileZoom;
}

// })(window, document, Math);

export default FileZoom;