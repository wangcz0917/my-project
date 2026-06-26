/**
 * 事件监听
 * @param {Boolean} _type 判断绑定是否为全局对象，如果绑定为全局时，一次触发多地响应
 * @returns 
 */
var triggerBind = function (_type) {
    if (_type) {
        return {
            /** 事件触发 */
            trigger: function (name, data) {
                // (function () {
                //     function CustomEvent(event, params) {
                //         params = params || { bubbles: false, cancelable: false, detail: undefined };
                //         var evt = document.createEvent('CustomEvent');
                //         return evt;
                //     };

                //     CustomEvent.prototype = window.CustomEvent.prototype;
                //     window.CustomEvent = CustomEvent;
                // })();
                document.dispatchEvent(new CustomEvent(name, {
                    detail: data,
                    bubbles: true,
                    cancelable: true,
                    composed: false
                }));
                return null;
            },
            /** 事件监听 */
            on: function (name, fn) {
                var wrapper;
                wrapper = function (e) {
                    return fn(e.detail);
                };
                document.addEventListener(name, wrapper);
                return (function (_this) {
                    return function () {
                        return document.removeEventListener(name, wrapper);
                    };
                })(this);
            }
        }
    }
    else {
        return {
            /** 事件监听列表 */
            listenerList: {},
            /** 事件监听 */
            on: function (eventKey, callback) {
                if (typeof eventKey === "string" && typeof callback === "function") {
                    this.listenerList[eventKey] = callback;
                }
                return this;
            },
            /** 事件监听触发 */
            trigger: function (eventKey) {
                var args = Array.prototype.slice.call(arguments, 1);
                this.listenerList[eventKey].apply(this, args);
                return this;
            }
        }
    }
};

export default triggerBind;