let DeviceController = {};


DeviceController.config = {

}


//升降停
DeviceController.sendSignal = function (nodeIds, action, deviceType, roomNo, callback) {

    this.send(ajaxUrl + "/deviceController/sendSignal",{ "nodeIds": nodeIds, "action": action, "deviceType": deviceType, "roomNo": roomNo}, callback);
}


//开机
DeviceController.starting = function (nodeIds, roomNo, callback) {
    this.send(ajaxUrl + "/deviceController/starting",{ "nodeIds": nodeIds ,"roomNo": roomNo}, callback);
}

//关机
DeviceController.shutdown = function (nodeIds, roomNo, callback) {
    this.send(ajaxUrl + "/deviceController/shutdown", { "nodeIds": nodeIds, "roomNo": roomNo}, callback);
}


//发送请求
DeviceController.send = function(url, params, callback){

    $.ajax({
        type: "POST",
        url: url,
        headers: {"auth_code": localStorage.getItem("auth_code")},
        contentType: "application/json; charset=utf-8",
        data: JSON.stringify(params),
        dataType: "json",
        success: function (res) {

            if (callback){
                callback(res);
            }
        }
    });

}


export default DeviceController;
