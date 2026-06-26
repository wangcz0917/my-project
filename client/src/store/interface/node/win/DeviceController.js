let DeviceController = {};


DeviceController.config = {
    path: rootPath,
    roomNo: "DEFAULT"
}

/** 升降停 */
DeviceController.sendSignal = function (nodeIds, action, deviceType, callback) {
    this.send(this.config.path + "/deviceController/sendSignal", { "nodeIds": nodeIds, "action": action, "deviceType": deviceType, "roomNo": DeviceController.config.roomNo }, callback);
}

/** 开机 */
DeviceController.starting = function (nodeIds, callback) {
    this.send(this.config.path + "/deviceController/starting", { "nodeIds": nodeIds, "roomNo": DeviceController.config.roomNo }, callback);
}

/** 关机 */
DeviceController.shutdown = function (nodeIds, callback) {
    this.send(this.config.path + "/deviceController/shutdown", { "nodeIds": nodeIds, "roomNo": DeviceController.config.roomNo }, callback);
}

/** 发送请求 */
DeviceController.send = function (url, params, callback) {

    $.ajax({
        type: "POST",
        url: url,
        contentType: "application/json; charset=utf-8",
        data: JSON.stringify(params),
        dataType: "json",
        success: function (res) {

            if (callback) {
                callback(res);
            }
        }
    });

}

window.DeviceController=DeviceController