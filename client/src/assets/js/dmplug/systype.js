
/** 检测设备类型 */
var equipmentType = {
    /** 终端类型 */
    sysType: null,
    /** 操作系统型号 */
    sysTypeItem: "win",
    /** 系统类型 */
    checkSys: function (userAgent) {
        var ouserAgent = userAgent ? userAgent : navigator.userAgent;
        let agent = navigator.userAgent.toLowerCase()
        let windows = agent.indexOf("win") > -1 || agent.indexOf("wow") > -1
        // ios应用
        if (/(iPhone|iPad|iPod|iOS|Macintosh)/i.test(ouserAgent) || ouserAgent == "ios") {
            equipmentType.sysType = "ios";
            if (/(Macintosh)/i.test(ouserAgent)) {
                equipmentType.sysTypeItem = "mac";
            } else {
                equipmentType.sysTypeItem = "ipad";
            }
        }
        // 安卓应用
        else if (/(Android)/i.test(ouserAgent) || ouserAgent == "az" || ouserAgent == "winaz" || /(huawei)/i.test(ouserAgent.toLowerCase())) {
            equipmentType.sysType = "az";
            if (/(huawei)/i.test(ouserAgent.toLowerCase())) {
                equipmentType.sysTypeItem = "harmony";
            }
            else if (ouserAgent == "winaz") {
                equipmentType.sysTypeItem = "winaz";
            } else {
                equipmentType.sysTypeItem = "android";
            }
        }
        else if (agent == "QtWebEngine" || /(qtwebengine)/i.test(ouserAgent.toLowerCase()) || /(winqt)/i.test(ouserAgent.toLowerCase())) {
            if (/(windows)/i.test(ouserAgent.toLowerCase()) || /(winqt)/i.test(ouserAgent.toLowerCase())) {
                // qt开发的window版本
                equipmentType.sysType = "winqt";
                equipmentType.sysTypeItem = "winqt";
            }
            else {
                // 国产化
                equipmentType.sysType = "gc";
                equipmentType.sysTypeItem = "gc";
            }
        }
        // C#开发的window版本
        else if (windows || agent == "deskmeidaclient" || agent == "deskmedia") {
            equipmentType.sysType = "win";
            equipmentType.sysTypeItem = "win";
        }
        // 鸿蒙next
        else if (/(openharmony)/i.test(ouserAgent.toLowerCase())) {
            equipmentType.sysType = "harmony";
            equipmentType.sysTypeItem = "harmonyOS";
        }
        // 国产化
        else {
            equipmentType.sysType = "gc";
            equipmentType.sysTypeItem = "gc";
        }
    },
}

equipmentType.checkSys()

export default equipmentType;