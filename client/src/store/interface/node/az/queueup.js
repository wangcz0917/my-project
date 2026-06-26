// 队列，等待客户端返回

// 创建Promise等待进程
function PromiseCapability() {
    var settled = false;
    var self = this;
    (function () {
        self.promise = new Promise(function (resolve, reject) {

            self.resolve = function (data) {
                settled = true;
                resolve(data);
            };

            self.reject = function (reason) {
                console.log("队列异常！客户端回调》》》");
                settled = true;
                reject(reason);
            };
        });
    })();
}

// 数据存取队列业务
var dmDataQueue = {
    // 存储队列
    keyPromise: [],
    // 网页请求
    get: function (_key) {
        var _promiseObj = new PromiseCapability();

        var _pos = -1;
        var findItem = this.keyPromise.find((_item, _index) => {
            _item.key = _item.key.replace(/\\/g, '');
            if (_item.key == _key) {
                _pos = _index;
                return _item;
            }
        });
        // 移除队列重复项，重复键只留一个
        this.keyPromise.splice(_pos, 1);

        this.keyPromise.push({ key: _key, callback: _promiseObj });

        return _promiseObj.promise;
    },
    // 客户端反馈
    set: function (_key, _value) {

        var _result;
        try {
            _result = JSON.parse(_value);
        } catch (e) {
            _result = _value;
        }

        var _pos = -1;
        var findItem = dmDataQueue.keyPromise.find((_item, _index) => {
            _item.key = _item.key.replace(/\\/g, '');
            if (_item.key == _key) {
                _pos = _index;
                return _item;
            }
        });
        // console.log("keyPromise", dmDataQueue.keyPromise[0].key + ":" + _key)

        // 移除队列项
        dmDataQueue.keyPromise.splice(_pos, 1);

        if (findItem) {
            findItem.callback.resolve(_result);
        }
    }
}

// 仅测试使用

// dmDataQueue.get("ssss").then((result) => {
//     console.log("1")
// }).catch((err) => {

// });

// dmDataQueue.get("ssss1").then((result) => {
//     console.log("2")

// }).catch((err) => {

// });

// setTimeout(() => {
//     dmAppGet.getDataBack("{\"key\":\"ssss1\",\"value\":\"adsf1\"}")
//     dmAppGet.getDataBack("{\"key\":\"ssss\",\"value\":\"adsf\"}")
//     dmAppGet.getDataBack("{\"key\":\"ssss2\",\"value\":\"adsf2\"}")
// }, 1000);

export default dmDataQueue;