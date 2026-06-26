
/** API数据接口 请求事件以及地址封装 */
import dmApi from "../assets/js/ajaxdata/api.js";
/** websocket 调用的方法 */
import dmWebsocket from "../assets/js/websocket/websocket.js";

/** 插件工具 */
let dmTool = {
    timeStatus: (require("../assets/js/dmplug/time.js").default),            // 服务器计时
    x1: (require("../assets/js/dmplug/x1.js").default),                      // 语音识别
    domResize: (require("../assets/js/dmplug/resize.js").default),           // 窗口大小变化
    splitWord: (require("../assets/js/dmplug/splitword.js").default),        // 标题分词
    equipmentType: (require("../assets/js/dmplug/systype.js").default),      // 设备类型
    triggerBind: (require("../assets/js/dmplug/trigger.js").default),        // 事件监听
    DragBind: (require("../assets/js/dmplug/drag.js").default),              // 移动对象
    watermark: (require('../assets/js/dmplug/watermark/view.js').default),   // 水印
    // SreenToImg: (require("../assets/js/lib/html2canvas/html2canvas.js")),    // 截屏
    Swiper: require("../assets/js/lib/swiper/swiper-bundle.min.js"),         // 轮播图
    FastClick: require('../assets/js/lib/fastclick.js'),                     // 点击延迟处理
    keyBoard: require('../assets/js/dmplug/keyBoard/main.js'),               // 键盘
    tip: require("../assets/js/dmplug/tip/main.js"),                         // 短提示
    tipInfo: require("../assets/js/dmplug/tipinfo/main.js"),                 // 状态提示
    Debounce: (require("../assets/js/dmplug/debounce.js").default),          // 频繁调用
    Throttle: (require("../assets/js/dmplug/throttle.js").default),           // 频繁调用
    // 涉及配色方案的插件
    alertBox: require('../components/alertbox/main.js'),                     // 弹出框确认框
    calc: require("../components/calc/main.js"),                             // 计算器    
    calendar: require("../components/calendar/main.js"),                     // 日历    
    ClockTip: require("../components/clock/main.js").default,                // 计时器    
    news: require("../components/news/main.js"),                             // 右上角消息提示框    
    loadTip: require('../components/loadtip/main.js'),                       // 加载框
    datepicker: require("../components/datepicker/main.js"),                 // 日期时间选择器
    // 页面插件
    progressBar: (require("../view/components/progressbar/main.js").default),     // 进度条
    topMenu: (require("../view/components/topmenu/main.js").default),             // 头部菜单栏
    taskbar: (require("../view/components/taskbar/main.js").default),             // 菜单栏 / 任务栏
    formBox: (require('../view/components/formbox/main.js').default),             // 详情、审批、表单框，容器
    initLoadingPage: (require('../view/components/initLoadingPage/main.js').default),             // 初始化加载页面
    DrawTool: (require("../view/components/files/components/drawTool/main.js").default),             // 画图工具

};
window.dmTool = dmTool;

/** 业务主入口 在对应终端的initLoad中引入 */
let dmStore = {
    // 页面业务
    // login: (require("../view/" + buildEnvType + "/login/main.js").default),     // 终端授权、登录、会议选择及用户选择确认业务

    // meeting: (require("./modules/meeting.js").default),         // 当前会议、会议列表、我的会议、会议信息、切换会议
    // topic: (require("./modules/topic.js").default),             // 议题文件、切换议题
    // user: (require("./modules/user.js").default),               // 参会人员 当前用户、用户信息框
    // vote: (require("./modules/vote.js").default),               // 投票 列表 发起 结果

    // downfile: (require("./file/downfile.js").default),          // 文件下载
    // file: (require("./file/file.js").default),                  // 常用文件查看
    // blank: (require("./file/blank.js").default),                // 截屏批注、白板
    // xlsx: (require("./file/xlsx.js").default),                  // xlsx文件查看
    // img: (require("./file/img.js").default),                    // 图片查看
    // video: (require("./file/video.js").default),                // 视频查看
    // h5: (require("./file/h5slide.js").default),                 // H5演示文稿

    // share: (require("./share/share.js").default),               // 顶部菜单、同屏、上大屏、协同
}
window.dmStore = dmStore;

// 引入页面模块集合
require("../view/" + buildEnvType + "/main.js").default;

let dmClient;
/** 加载客户端方法-----start----- */
if (buildEnvType == "doorplate" || buildEnvType == "waitscreen") {
    // 鸿蒙os/openharmony
    if (dmTool.equipmentType.sysType == 'harmony') {
        dmClient = (require("./interface/node/main.js").default);
    }
    else {
        dmClient = (require("./interface/door/main.js").default);
    }
}
else {
    dmClient = (require("./interface/node/main.js").default);
}
window.dmClient = dmClient;
/** 加载客户端方法-----end----- */

export {
    dmApi, dmWebsocket, dmTool, dmStore, dmClient
}