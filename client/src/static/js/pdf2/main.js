// websocket类型枚举
var dmEnum = {
    clientType: {
        ASR_SERVICE: 13,
        CLIENT: 0,
        DOORPLATE: 8,
        ELEVATOR: 2,
        ELEVATOR_BIG_SCREEN: 4,
        GUIDE: 11,
        HG_DEVICE: 12,
        MOUSE_CONTROL: 17,
        PAD_MOUSE_CONTROL: 18,
        PAD: 3,
        PAD_BIG_SCREEN: 5,
        PAD_CONTROL: 9,
        RDP_CLIENT: 14,
        SYSTEM: 1,
        TEA_ROOM: 7,
        TELEVISION: 10,
        TE_CLIENT: 16,
        VM_CLIENT: 15,
        WAIT_ROOM: 6,
    }
}
//**分享类型 */
var STEnum = {
    NULL: 0,
    /**开始分享 */
    OpenShare: 1,
    /**关闭分享 */
    CloseShare: 2,
    /**开启批注 */
    OpenComment: 3,
    /**开启批注 */
    CloseComment: 4,
    /**清除批注 */
    Comment_Clear: 5,
    /**批注 */
    COMMENT: 6,
    /**滚动 */
    SCROLL_PAGE: 7,
    /**保存页面批注**/
    SaveComment: 8,
    /**取消保存页面批注*/
    Comment_CancelSave: 9,
    /*已绘制对象移动*/
    Comment_Move: 10,
    /**上下步 显示隐藏对应批注*/
    Comment_Step: 11,
    /*删除双指操作对象*/
    Comment_Delete: 13,
    /*滚动模式切换*/
    SCROLL_MODEL: 14,
    /*控制模式切换*/
    control_MODEL: 15,
}
/*批注工具枚举*/
var toolsEnum = {
    /**笔 */
    Pen: "Pencil",
    /**清除 */
    Eraser: "Eraser",
    /**选择 */
    Select: "Select",
    /**文本 */
    Text: "Textbox",
    /*激光笔*/
    LaserPen: "Laserpen",
    /*矩形*/
    Rectangle: "Rectangle",
    /*圆形*/
    Ellipse: "Ellipse",
    /**直线 */
    Line: "Line",
    /*双指删除*/
    Delete: "Delete"
};

// 文件批注，笔触颜色
var penConfig = {
    colors: [
        { text: '黑色', color: '#3A3A3A' },
        { text: '梅红色', color: '#FF00FF' },
        { text: '鲜绿色', color: '#00FF00' },
        { text: '深蓝色', color: '#0000FF' },
        { text: '黄色', color: '#FFFF00' },
        { text: '淡蓝色', color: '#0099FF' },
        { text: '紫色', color: '#9900FF' },
        { text: '橘黄色', color: '#FF9900' }
    ],
    pensizes: [2, 4, 6, 8, 10, 11, 12, 13, 14],
    // 字体
    textType: ['微软雅黑', '宋体', '楷体', '仿宋'],
    // 字体
    textSize: ['18', '16', '14', '12'],
};

// 文件对象存储
var folder = new Map();

// 对外方法
var dmPdf = {
    /**
     * 打开文件
     * @param {*} _url 文件路径
     * @param {*} _fileConifg 参数
     * @returns 
     */
    openPdf: function (_url, _fileConifg) {
        // 统一字号
        $("html,body").css({ "font-size": _fileConifg.const.fontsize + "px" });
        penConfig = _fileConifg.const.penConfig;
        dmEnum.clientType = _fileConifg.const.clientType;

        // 加载页面
        return new Promise(function (res, rej) {
            openFile(_url, _fileConifg, function () {
                // 加载完成回调
                res()
            });
        })
    },
    // 窗口大小变化
    resize: function (_fsize) {
        // 统一字号
        $("html,body").css({ "font-size": _fsize + "px" });
    },
    /**
     * 恢复书签定位
     * @param {*} _fileId 文件Id
     * @param {*} _data //"page=13&zoom=,-16,678 1"
     */
    backtoMark: function (_fileId, _data) {
        folder.get(_fileId).setInitialView(_data);
    },
    // 发送关闭协同命令
    sendCloseShare: function (_fileId,) {
        folder.get(_fileId).shareBefore().closeShare();
    },
    // 发送协同命令
    sendShare: function (_fileId, _synControl) {
        folder.get(_fileId).shareBefore().openShare(_synControl);
    },
    /**
     * 单独发送协同命令
     * @param {*} _fileId 文件ID
     * @param {*} _synControl 协同模式
     * @param {*} limit 指定用户或终端
     * @param {*} _ask 是否主动询问
     */
    singleSendShare: function (_fileId, _synControl, limit, _ask) {
        folder.get(_fileId).share().OpenShareLate(_synControl, limit, _ask);
    },
    // 切换遮罩状态
    // changeShadeStatus: function (_fileId, _type) {
    //     if (_type) {
    //         folder.get(_fileId).changeStatus().shadeShow();
    //     } else {
    //         folder.get(_fileId).changeStatus().shadeHide();
    //     }
    // },
    // 接收协同数据
    getShareData: function (_data) {
        if (folder.has(_data.page.datum)) {
            folder.get(_data.page.datum).beShare(_data)
        }
    },
    // 触控笔连接状态变更
    changePenStatus: function (_fileId, _status) {
        folder.get(_fileId).changePenStatus(_status);
    }
}