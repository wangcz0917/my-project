// 离线时的临时文件数据存储
let _dmApi, _dmTool, _dmClient, _dmStore;

let ui = {
    // 验证是否有未保存的临时数据，提示框
    tipBox() {
        _dmClient.set.getData("tempSaveWebFileIds" + _dmStore.meeting.nowmeeting.id, function (_ids) {
            _ids = _ids || [];
            // 是否已存在
            if (_ids.length > 0) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("发现有未保存的文件批注数据！"),
                    btn: [{
                        t: "清除数据",
                        style: "warning",
                        fun: function () {
                            webLogic.removeOfflineFileData();
                        }
                    }, {
                        t: "提交上传",
                        style: "default",
                        fun: function () {
                            webLogic.saveOfflineFileCommentData();
                        }
                    }]
                });
            }
        })
    }
}

// web端离线文件临时存储
let webLogic = {
    // 离线状态下,要保存的文件批注数据
    addOfflineFileCommentData(fileId, data) {
        if (_dmStore.meeting?.nowmeeting?.id) {
            // 查询已存在的需要保存的文件ID
            _dmClient.set.getData("tempSaveWebFileIds" + _dmStore.meeting.nowmeeting.id, function (_ids) {
                _ids = _ids || [];
                if (!Array.isArray(_ids)) {
                    _ids = [];
                }
                // 是否已存在
                if (!(_ids && _ids.indexOf(fileId) >= 0)) {
                    _ids.push(fileId);
                }
                console.log("存储的文件ids", _ids);
                // 更新需要保存文件id
                _dmClient.set.setData("tempSaveWebFileIds" + _dmStore.meeting.nowmeeting.id, _ids, function () { });

                // 合并要保存的批注数据
                _dmClient.set.getData("tempFileData" + fileId, function (_oldData) {
                    try { _oldData = JSON.parse(_oldData); } catch (e) { }
                    if (_oldData && _oldData.length) {
                        // 合并数据
                        // let _oldData = [{ pageNum: 1, t: 1 }, { pageNum: 2, t: 2 }]
                        // let data = [{ pageNum: 2, t: 3 }, { pageNum: 3, t: 3 }]
                        try { data = JSON.parse(data); } catch (e) { }
                        for (let i = 0; i < data.length; i++) {
                            let pageNum = data[i].pageNum;
                            let has = false;
                            for (let j = 0; j < _oldData.length; j++) {
                                if (_oldData[j].pageNum == pageNum) {
                                    _oldData[j] = data[i];
                                    has = true;
                                }
                            }
                            if (!has) {
                                _oldData.push(data[i]);
                            }
                        }
                    }
                    else {
                        _oldData = data;
                    }
                    // 更新需要保存文件的批注数据
                    _dmClient.set.setData("tempFileData" + fileId, _oldData, function () { })

                });
            });
        }
    },

    // 取保存的临时文件批注数据
    getOfflineFileCommentData(fileId) {
        return new Promise((resolve, reject) => {
            // 查询已存在的需要保存的文件ID
            _dmClient.set.getData("tempFileData" + fileId, function (data) {
                try { data = JSON.parse(data); } catch (e) { }
                resolve(data);
            })
        });
    },

    // 联网后，将需要保存的文件批注数据保存到服务器
    saveOfflineFileCommentData() {
        // 查询已存在的需要保存的文件ID
        _dmClient.set.getData("tempSaveWebFileIds" + _dmStore.meeting.nowmeeting.id, function (_ids) {
            // 遍历临时存储的文件id
            let postSaveData = [];
            if (_ids.length) {
                for (let i = 0; i < _ids.length; i++) {
                    let fileId = _ids[i];
                    postSaveData[i] = new Promise((resolve, reject) => {
                        _dmStore.file.searchFile(fileId, function (_item) {
                            // 获取临时存储的批注数据
                            _dmClient.set.getData("tempFileData" + fileId, function (data) {
                                if (data) {
                                    data = JSON.stringify(data);
                                    // 提交接口
                                    _item.saveComment(data).then((_data) => {
                                        if (_data && _data.code == 0) {
                                            console.log("保存文件批注数据成功", fileId);
                                            // 删除临时存储的批注数据
                                            webLogic.removeOfflineFileData(fileId);
                                        }
                                        else {
                                            console.log("保存文件批注数据失败", fileId);
                                        }
                                        resolve();
                                    }).catch((err) => {
                                        reject(err);
                                    })
                                } else {
                                    console.log("没有需要保存的文件批注数据", fileId);
                                    resolve();
                                }
                            });
                        })
                    });
                }

                // 等待所有文件批注数据保存完成后，告知客户端，提交保存源文件
                Promise.all(postSaveData).then(() => {
                    console.log("所有文件批注数据保存完成");
                    _dmTool.tip.show("数据已保存完成");
                    // 告知客户端，提交保存源文件
                    // clientLogic.saveOrOfflineFileData();
                })
            } else {
                console.log("没有需要保存的文件批注数据");
                // 告知客户端，提交保存源文件
                // clientLogic.saveOrOfflineFileData();
            }
        })
    },
    // 删除离线状态下要保存的文件id批注数据
    removeOfflineFileData(fileId) {

        // 查询已存在的需要保存的源文件ID
        _dmClient.set.getData("tempSaveWebFileIds" + _dmStore.meeting.nowmeeting.id, function (_ids) {
            _ids = _ids || [];
            // 清除单个
            if (fileId) {
                let newArray = [];
                // 是否已存在
                if (_ids && _ids.indexOf(fileId) >= 0) {
                    newArray = _ids.filter(item => item !== fileId);
                }
                console.log("存储的文件ids", newArray);
                // 更新需要保存文件id
                _dmClient.set.setData("tempSaveWebFileIds" + _dmStore.meeting.nowmeeting.id, newArray, function () { })
                // 数据置空
                _dmClient.set.setData("tempFileData" + fileId, "", function () { })
            }
            // 清除所有
            else {
                // 清除临时数据集 
                _dmClient.set.setData("tempSaveWebFileIds" + _dmStore.meeting.nowmeeting.id, [], function () { })

                // 数据置空
                for (let i = 0; i < _ids.length; i++) {
                    let fileId = _ids[i];
                    _dmClient.set.setData("tempFileData" + fileId, "", function () { })
                }
            }
        })
    },
}

// 应用端离线文件临时存储
let clientLogic = {
    // // 记录源文件在离线状态下保存的ids
    // addOrOfflineFileData(fileId) {
    //     // 查询已存在的需要保存的源文件ID
    //     _dmClient.set.getData("tempSaveOrFileIds" + _dmStore.meeting.nowmeeting.id, function (_ids) {
    //         _ids = _ids || [];
    //         // 是否已存在
    //         if (!(_ids && _ids.indexOf(fileId) >= 0)) {
    //             _ids.push(fileId);
    //         }
    //         console.log("存储的源文件ids", _ids);
    //         // 更新需要保存文件id
    //         _dmClient.set.setData("tempSaveOrFileIds" + _dmStore.meeting.nowmeeting.id, _ids, function () { });

    //     });
    // },

    // // 联网后，将需要保存的源文件保存到服务器 涉及先后顺序，要先保存网页部分的部分数据，再进行源文件的保存，防止数据冲突
    // saveOrOfflineFileData() {
    //     // 查询已存在的需要保存的源文件ID
    //     _dmClient.set.getData("tempSaveOrFileIds" + _dmStore.meeting.nowmeeting.id, function (_ids) {
    //         // 告知客户端，提交保存源文件
    //         if (_ids.length) {
    //         }
    //         else {
    //             console.log("没有需要保存的源文件");
    //         }
    //     })
    // },

    // // 删除源文件在离线状态下保存的id
    // removeOrOfflineFileData(fileId) {
    //     // 查询已存在的需要保存的源文件ID
    //     _dmClient.set.getData("tempSaveOrFileIds" + _dmStore.meeting.nowmeeting.id, function (_ids) {
    //         _ids = _ids || [];
    //         let newArray = [];
    //         // 是否已存在
    //         if (_ids && _ids.indexOf(fileId) >= 0) {
    //             newArray = _ids.filter(item => item !== fileId);
    //         }
    //         console.log("存储的源文件ids", newArray);
    //         // 更新需要保存文件id
    //         _dmClient.set.setData("tempSaveOrFileIds" + _dmStore.meeting.nowmeeting.id, newArray, function () {
    //         })
    //     })
    // }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
        _dmStore = objectArg.dmStore;
    });
});


/** 合并输出对象 */
let moduleExport = Object.assign(ui, webLogic, clientLogic);
export default moduleExport;