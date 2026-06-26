// 单机版本业务逻辑
var _dmClient, _dmTool, _dmApi, _dmStore;

/** 页面样式 */
import './css/public.less';

const state = {
    // 是否开启单机模式-数据采集开关 通过环境变量控制
    isDemo: dm.isDemo,
    // 数据正在采集中
    isStart: false,
    // 数据采集完成 正式使用
    isFinish: false,
}

const ui = {
    initBtn() {
        if (!$("#demoBtn").length) {
            // $("body").append("<div id='demoBtn'>数据采集</div><div id='demoHideBtn'></div>");
        }
        $("#demoBtn").show().off().on("click", () => {
            if (!state.isStart) {
                // if (_dmStore.meeting.meetingList.length == 1) {
                    if (_dmStore.meeting.nowmeeting.id) {
                        if (_dmApi.user.id) {
                            _dmTool.alertBox.show({
                                type: "info",
                                txt: "请确认是否开始数据采集，数据采集过程中请勿关闭页面。",
                                btn: [{
                                    t: "取消"
                                },
                                {
                                    t: "确认",
                                    style: "default",
                                    fun: function () {
                                        state.isStart = true;
                                        logic.start();
                                    }
                                }],
                                isClose: true
                            });
                        }
                        else {
                            _dmTool.tip.show("当前终端未确认人员，请先确认参会者");
                        }
                    }
                    else {
                        _dmTool.tip.show("当前没有确认会议，请先确认一个会议");
                    }
                // }
                // else {
                //     _dmTool.tip.show("数据采集只支持单个会议");
                // }
            }
            else {
                _dmTool.tip.show("数据采集中，请稍等！");
            }
        });

        let clickNum = 0;
        let clickTime = 0;
        $("#demoHideBtn").off().on("click", () => {

            clearTimeout(clickTime);

            clickNum++;
            if (clickNum > 4) {
                dm.isOnline = true;
                _dmTool.tip.show("可重置离线数据，请确认与服务器连接！");
                logic.init();
            }

            // 重置点击次数
            clickTime = setTimeout(() => {
                clickNum = 0;
            }, 3000);
        })
    },

  

    // 隐藏数据采集按钮
    hideBtn() {
        $("#demoBtn").hide();
    },
}

const logic = {
    /** 初始化 */
    init() {
        state.isStart = false;
        state.isFinish = false;

        // 初始化按钮
        ui.initBtn();
        logic.setConfig();
    },
    startGetData() {
        if (!state.isStart) {
            // if (_dmStore.meeting.meetingList.length == 1) {
                if (_dmStore.meeting.nowmeeting.id) {
                    if (_dmApi.user.id) {
                        _dmTool.alertBox.show({
                            type: "info",
                            txt: "请确认是否开始数据采集，数据采集过程中请勿关闭页面。",
                            btn: [{
                                t: "取消"
                            },
                            {
                                t: "确认",
                                style: "default",
                                fun: function () {
                                    state.isStart = true;
                                    logic.start();
                                }
                            }],
                            isClose: true
                        });
                    }
                    else {
                        _dmTool.tip.show("当前终端未确认人员，请先确认参会者");
                    }
                }
                else {
                    _dmTool.tip.show("当前没有确认会议，请先确认一个会议");
                }
            // }
            // else {
            //     _dmTool.tip.show("数据采集只支持单个会议");
            // }
        }
        else {
            _dmTool.tip.show("数据采集中，请稍等！");
        }
    },
    // 开始数据采集
    async start() {

        let moduleList = ["CHRY", "HYYC", "YTWJ", "HYTP", "FOLD", "HYQD", "YTRW", "HJFW", "JLTS", "DZBB", "JSQ", "HYJY", "WZLL", "GBCX", "SQ", "ZCKZ", "XHKZ","LIB","LIB-1","LIB-2","LIB-3","LIB-4",,"LIB-5",'QHYT'];

        // 使用 for...of 实现顺序执行
        for (let moduleKey in moduleList) {
            await new Promise(resolve => {
                var url=moduleList[moduleKey].split('-');
                dm.getModule(url[0]).then((moduleObj) => {
                    if (moduleObj) {
                        console.log("采集模块", moduleObj);
                        dm.showModule(url[0]);
                        $("#demoBtn").html("采集<br>" + parseInt(moduleKey / moduleList.length * 100) + "%");
                        if(url.length>1){
                            setTimeout(() => {
                                moduleObj.clickMuen(url[1]);
                            }, 500);
                        }
                

                        setTimeout(() => {
                            if (moduleObj.info.isFloat) {
                                dm.hideModule(url[0]);
                            }
                            resolve();
                        }, 1500);
                    }
                    else {
                        resolve();
                    }
                })
            })
        }
        logic.finish();
    },
    // 停止数据采集
    stop() {
        logic.init();
    },

    // 数据采集完成
    finish() {
        state.isStart = false;
        $("#demoBtn").text("数据采集");
        // 返回首页
        dm.backPageFun();
        setTimeout(function () {
            _dmTool.alertBox.show({
                type: "warning",
                txt: "数据采集完成，正式使用离线模式？<br>注：断网前，请确认文件均下载完成并能正常打开",
                btn: [{
                    t: "取消",
                    fun: function () {
                        state.isFinish = false;
                        logic.stop();
                    }
                },
                {
                    t: "确认",
                    style: "warning",
                    fun: function () {
                        state.isFinish = true;
                        // 开启单机模式后，主动断开网络
                        dm.isOnline = false;
                        _dmTool.tip.show("已开启离线模式，网络断开！");
                        ui.hideBtn();
                        logic.setConfig();
                    }
                }]
            });
        }, 1000);
    },
    // 获取历史设置00000000000000000000
    getConfig: function () {
        return new Promise((resolve, reject) => {
            _dmClient.set.getData("demoConfig", function (_isFinish) {
                resolve(_isFinish)
            })
        })
    },
    // 设置当前单机状态
    setConfig: function () {
        _dmClient.set.setData("demoConfig", state.isFinish, function () { });
    },
}

$(function () {
    /** 输出对象集合 */
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
    });
})

export default Object.assign(state, ui, logic);