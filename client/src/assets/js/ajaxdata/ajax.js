/** API数据交互、存储 */
let _dmClient, _dmTool;
// 请求队列
let queue = [];
// 请求超时数量
let timeoutNum = 0;

var dmAjax = {
    // 限制并发数  
    concurrencyLimit: 1,
    // 当前请求数
    activeCount: 0,
    // 超时请求值
    timeout: 10000,

    /** 获取、提交数据 统一使用set方式 */
    set: function (url, paras, _key) {
        var that = this;
        return new Promise((resolve, reject) => {

            queue.push({ url, paras, _key, resolve, reject }); // 将请求添加到队列中  
            // 尝试从队列中取出并执行一个请求  
            that.dequeueAndExecute(that);
        });
    },
    customStorage: function (__key) {
        var that = this;
        return {
            get: function () {
                return new Promise((res, rej) => {
                    /** 取客户端的数据 */
                    _dmClient.set.getData(__key, function (result) {
                        res(result);
                    });
                });
            },
            set: function (__data) {
                return new Promise((res, rej) => {
                    /** 把服务器的数据储存到客户端*/
                    _dmClient.set.setData(__key, __data, function () {
                        res();
                    });
                    // if (_dmTool.equipmentType.sysType == "win") {
                    // } else{
                    //     _dmClient.set.setData(__key, __data, function () {
                    //         res();
                    //     });
                    // }
                });
            }
        }
    },

    // 这是一个辅助函数，用于从队列中取出一个请求并执行它  
    dequeueAndExecute(_that) {
        var that = _that;
        if (queue.length === 0 || that.activeCount >= that.concurrencyLimit) {
            // 如果没有待处理的请求或已达到并发限制，则不执行任何操作  
            return;
        }

        that.activeCount++; // 增加当前活跃请求数  

        // 从队列中取出一个请求并执行  
        const { url, paras, _key, resolve, reject } = queue.shift();

        // 这里使用你的原始AJAX请求逻辑，但用Promise的resolve和reject来处理结果 

        /** 连接服务器接口 */
        var _url = dmRootPath.rootPath + url;

        //自动生成本地存储KEY
        var __key = _key;
        if (!(_key && _key != "")) {
            __key = "";
            if (paras) {
                for (var _ar in paras) {
                    __key += "_" + _ar + "_" + paras[_ar];
                }
            }
            __key = url + (__key ? ("_" + __key) : "");
        }

        var _contentType = "application/json;charset=UTF-8";

        return new Promise((_res, _rej) => {
            /** 判断是否离线 */
            if (dm.isOnline) {
                $.ajax({
                    url: _url + "?rand=" + Math.random(),
                    data: JSON.stringify(paras),
                    type: "post",
                    traditional: true,
                    dataType: "json",
                    contentType: _contentType,
                    timeout: that.timeout,
                    headers: {
                        'Auth_code': sessionStorage.getItem("Auth_code") ? sessionStorage.getItem("Auth_code") : "",
                        "X-Origins": window.location.origin,
                    },
                    success: function (data) {
                        /** 获取到数据后储存到客户端 */
                        if (_dmTool.equipmentType.sysType == 'gc' || _dmTool.equipmentType.sysType == 'winqt') {
                            try {
                                // 国产化处理配置参数，放在存储离线数据获取时报错
                                for (var i = 0; i < data.data.length; i++) {
                                    var _c_item = data.data[i];
                                    try {
                                        _c_item.configValue = JSON.parse(_c_item.configValue);
                                        try {
                                            _c_item.configValue = JSON.parse(_c_item.configValue);
                                        } catch (e) { }
                                    } catch (e) { }
                                }
                            } catch (error) {
                                
                            }
                        }
                        if (dm.isInClient) {
                            that.customStorage(__key).set(data);
                        }
                        // 更新token信息
                        // if (data.authCode) {
                        //     sessionStorage.setItem("Auth_code", data.authCode);
                        // }
                        timeoutNum = 0;
                        _res(data);
                    },
                    error: function (e, status) {

                        if (!dm.isOnline) {
                            return _rej(false);
                        }
                        switch (status) {
                            // 超时
                            case "timeout": {
                                timeoutNum++;

                                // 将请求添加到队列中  
                                queue.unshift({ url, paras, __key, resolve, reject });
                                that.activeCount--; // 请求成功，减少活跃请求数 

                                // 连续超过三次
                                if (timeoutNum > 3) {

                                    if (dm.isInClient) {
                                        _dmClient.set.checkNetWork(function (_isOnline) {
                                            console.log("检测网络状态为:" + _isOnline);
                                            _dmClient.get.onlineStatus(_isOnline);
                                        })
                                    }

                                    /** 接口连续异常3次 */
                                    // _dmTool.alertBox.show({
                                    //     type: "warning",
                                    //     txt: i18next.t("当前网络很糟糕，可重新请求！"),
                                    //     btn: [{
                                    //         t: "重试",
                                    //         style: "",
                                    //         fun: function () {
                                    //             timeoutNum = 0;
                                    //             that.dequeueAndExecute(that);
                                    //         }
                                    //     }],
                                    //     isClose: true,
                                    //     onClose: function () {
                                    //         timeoutNum = 0;
                                    //         that.dequeueAndExecute(that);
                                    //     }
                                    // });
                                }
                                else {
                                    // 超时之后加个随机数调用接口，防止再次超时
                                    // 生成一个0到999之间的随机整数毫秒数  
                                    let timeout = Math.floor(Math.random() * 1000);
                                    setTimeout(() => {
                                        that.dequeueAndExecute(that);
                                    }, timeout);
                                }
                            } break;
                            // 异常
                            case 'error':
                            default: {
                                _rej(false);
                                console.log("接口请求异常", url, paras);
                            } break;
                        }
                    }
                })
            } else {
                that.customStorage(__key).get().then(function (data) {
                    /** 更新authCode */
                    if (data && data.authCode) {
                        // if (data.authCode) {
                        //     sessionStorage.setItem("Auth_code", data.authCode);
                        // }
                        // _dmClient.set.setAuthCode(data.authCode)
                    }
                    // 离线存储数据对象是否为空
                    if (data !== null && typeof data === 'object' && Object.keys(data).length === 0) {
                        // _dmTool.tip.show(i18next.t("网络断开，无法保存和获取最新数据！"));
                        _rej(false);
                    }
                    else {
                        if (!data) {
                            // _dmTool.tip.show(i18next.t("网络断开，无法保存和获取最新数据！"));
                        }
                        _res(data);
                    }
                })
            }

        }).then(data => {
            that.activeCount--; // 请求成功，减少活跃请求数  
            resolve(data); // 调用原始resolve来处理成功情况  

            // 如果队列中还有请求且未达到并发限制，则继续执行下一个请求  
            that.dequeueAndExecute(that)
        }).catch(error => {
            that.activeCount--; // 请求失败，也减少活跃请求数 
            reject(error); // 调用原始reject来处理失败情况   

            // 如果队列中还有请求且未达到并发限制，则继续执行下一个请求  
            that.dequeueAndExecute(that)
        });
    },
    destroy() {
        queue = [];
        timeoutNum = 0;
    },
}


$(function () {
    dm.pageInit().then((objectArg) => {
        _dmClient = objectArg.dmClient;
        _dmTool = objectArg.dmTool;
    });
    dm.destroyAjax = dmAjax.destroy;
})
export default dmAjax;