// 文件解密

let _dmApi, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {
    // 打开文件时，加载待解密的文件id
    waitDecryptFileId: '',
    // 向客户端发送的解密方案枚举
    EncryptEnum: {
        // 清除
        Clear: 0,
        // 下载时解密 全局解密 
        Global: 1,
        // 使用时解密 随开随解、关闭时，删除
        Temp: 2
    },
    refreshThrottle:null,
}

/** 业务 接口调用、方法等 */
const logic = {

    // 检查文件解密状态
    checkDecryptFile: function (_fItem) {
        console.log("checkDecryptFile", _fItem)
        return new Promise(async (resolve, reject) => {
            // 未解密 
            if (dm.isEncrypt && _fItem.isDecryptStatus < 1) {
                state.waitDecryptFileId = _fItem.id;
                // 等待解密
                await logic.waitDecryptFile(_fItem);
                resolve();
            } else {
                // 无需解密或已解密，可直接打开
                resolve();
            }
        })
    },

    // 等待文件进行解密
    waitDecryptFile: function (_fItem) {
        return new Promise((resolve, reject) => {
            // 开始解密，等待解密完成
            _dmTool.alertBox.show({
                id: "decryptTip",
                type: "info",
                txt: `文件解密中，请稍等...`,
                isClose: true,
                onClose: function () {
                    // 手动关闭等待框,无需要解密
                    state.waitDecryptFileId = "";
                    logic.delDecryptFile(_fItem);
                }
            });

            // 暂时只处理,查看哪个文件解密对应的文件,不处理文件集合
            _dmClient.set.getFileDecrypt([_fItem.id], function (_result) {
                if (state.waitDecryptFileId == _result.id) {
                    state.waitDecryptFileId = "";
                    _dmTool.alertBox.hide({ id: "decryptTip" });
                    resolve();
                }
            });
        })
    },

    // 删除解密文件,取消解密
    delDecryptFile: function (_fItem) {

        /** 从打开记录中移除 */
        _dmStore.file.historyFileList.forEach(function (_item, _index) {
            if (_fItem && _fItem.fuid == _item.fuid) {
                _dmStore.file.historyFileList.splice(_index, 1);
                /** 刷新任务栏文件状态 */
                _dmStore.file.refreshBarFile();
            }
        })

        // 删除解密后的临时文件或取消解密
        if (dm.isEncrypt && !dm.sysEncrypt) {

            console.log("关闭文件，删除解密文件业务判断处理：", _fItem);

            // 在随开随关的方案下,取消解密时,需要删除临时文件,同时让其停止解密
            _dmClient.set.deleteDecryptFile("/" + _dmStore.meeting.nowmeeting.id + "/" + _fItem.topicId + "/" + _fItem.id);

            // 更新文件显示状态 0:开始解密 1:解密完成
            _fItem.isDecryptStatus = -1;
            _dmStore.downfile.updateFileProgress(_fItem);
        }
    },

    // 文件解密状态
    fileDecryptStatus: function (_fItem) {

        var fItemProgressStr = "";
        // 开始解密：0，解密完成：1
        if (_fItem.isDecryptStatus == 0) {
            fItemProgressStr = "<span class='croping'>解密中</span>";
        } else if (_fItem.isDecryptStatus == 1) {
            fItemProgressStr = "<span class='loadend'>正常</span>";
                    
            // 如果是加解密文件并且是下载时解密，解密完成之后再去询问进入协同
            if (dm.isEncrypt && dm.sysEncrypt && !_dmStore.share.get.syn.isSingle && _dmStore.share.get.syn.status && _dmStore.share.get.syn.fuid.split("_")[0] == _fItem.id) {
                _dmStore.share.send.enquireShareStatus(true);
            }
        }
        if (fItemProgressStr) {
            $(".fileStatus" + _fItem.id).html(fItemProgressStr);
            if (_fItem.updateSourceId && $(".fileStatus" + _fItem.updateSourceId)) {
                $(".fileStatus" + _fItem.updateSourceId).html(fItemProgressStr);
            }
        }
    },

}

/** 通信 websocket */
const socket = {
    listen: function () { },
    send: {}
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        socket.listen();

        Object.assign(_dmStore.decrypt, _dmTool.triggerBind(true));
    });
});

export default Object.assign(state, logic, socket);