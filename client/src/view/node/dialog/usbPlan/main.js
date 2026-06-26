/** U盘上传进度条 */
let _dmTool, _dmStore, _dmWebsocket;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "U盘上传进度条,文件上传",
        /** 模块标识 */
        nickTitle: "WJSC",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
    // 上传的文件
    usbPlanData: [],
    // 上传完成的文件id
    fileIds: [],
    // 上传该文件的议题id
    topicId: [],
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#usbPlan",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        /** 获取的数据 */
        usbPlanData: []
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append("<div id='usbPlan'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function () {
        this.state.usbPlanData = state.usbPlanData;
        this.showFun();
    },

    /** 显示 */
    showFun: function () {

        this.init(this.pSelf);

        $(this.self).addClass("active");
        this.domFun();

    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if (this.vm) {
            this.vm.unmount();
        }

        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },

    /** 数据可视化 */
    domFun: function () {
        var that = this;
        /** 是否已初始化过，load页面时是否需要重复初始化 */
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        /** 获取的数据 */
                        usbPlanData: [],
                        // 进度框样式
                        isAllView: false,
                        // 总进度
                        progress: 0,
                    }
                },
                template: `
                    <!-- 总的进度 -->
                    <div v-show='isAllView' class="usbPlanS">                        
                        <div class="usbPlanSBox">
                            <div :class="['usbPlanSBoxCircle',progress<=50? 'less50':'']">
                                <div class="usbPlanSBoxCircleOut"></div>
                                <div class="usbPlanSBoxCircleIn"></div>
                                <div class="usbPlanSBoxCircleTxt">{{progress}}%</div>
                                <div class="usbPlanSBoxCircleHideR">
                                    <div class="rotateL" :style="{transform: progress>50?'rotate('+(180/50*(progress-50))+'deg)':'rotate(0deg)'}">
                                        <div class="blockerL">
                                            <div class="usbPlanSBoxCircleHideL">
                                                <div class="rotateR" :style="{transform: progress<=50?'rotate(-'+(180-180/50*progress)+'deg)':'rotate(0deg)'}">
                                                    <div class="blockerR"></div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <label class="usbPlanSBoxLabel">{{backTxt("正在上传")}}</label>
                        </div>
                    </div>

                    <!-- 所有文件的进度 -->
                    <div v-show='!isAllView' class="usbPlanI">
                        
                        <div class="usbPlanIT">
                            <div class="usbPlanITL">
                                <div class="usbPlanITLC">{{backTxt("上传进度")}}</div>
                            </div>
                            <!--<div class="userDivTopClose"></div>-->
                            <div class="usbPlanITR"></div>
                        </div>
                
                        <div class="usbPlanIB">   
                            <label class="usbPlanIBLabel">{{backTxt("上传中")}}<span>（{{getEndNum()}}/{{usbPlanData.length}}）</span></label>
                            <div :class="['usbPlanItem',item.status=='1'?'under':(item.status=='2'?'achieve':'fail')]" v-for="item in usbPlanData" :key="item.id" >
                                <div :class="['usbPlanItemI','fileExt',item.ext]"></div>
                                <div class="usbPlanItemC">
                                    <div class="usbPlanItemCL">
                                        <div class="usbPlanItemCT">
                                            <div class="usbPlanItemCTit">{{item.title}}</div>
                                            <div class="usbPlanItemCNum" v-if="item.status=='1'">{{item.progress}}%</div>
                                            <div class="usbPlanItemCNum" v-else-if="item.status=='2'">{{backTxt("上传完成")}}</div>
                                            <div class="usbPlanItemCNum" v-else>{{backTxt("上传异常")}}</div>
                                        </div>
                                        <div class="usbPlanItemCB">
                                            <div class="usbPlanItemCBT">
                                                <i :style='{width:item.progress+"%"}'></i>
                                            </div>
                                        </div>
                                    </div>
                                    <!--<div class="usbPlanItemCR" :data-id="item.id"></div>-->
                                </div>
                            </div>
                        </div>
                    </div>`,
                created() { },
                mounted() {
                    /** vue初始化完成 */
                    $(that.self).addClass("vueMounted");
                },
                methods: {
                    // 返回文本
                    backTxt: function (txt) {
                        return i18next.t(txt);
                    },
                    // 返回当前已完成数量
                    getEndNum: () => {
                        var endNum = 0;
                        that.state.usbPlanData.map(item => {
                            if (item.progress == 100) {
                                endNum++;
                            }
                        })
                        return endNum;
                    }
                },
                computed: {
                },
                /** 数据变化 */
                updated() {

                    var endProgress = 0;
                    that.state.usbPlanData.map(item => {
                        endProgress += parseInt(item.progress);
                    })
                    that.vueObj.progress = parseInt(endProgress / that.state.usbPlanData.length * 10) / 10;

                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }

        that.vueObj.usbPlanData = [];
        that.vueObj.usbPlanData = that.state.usbPlanData;
    },

    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        /** 返回 */
        clickFun(".userDivTopClose", function () {
            that.hideFun();
        });

        // 取消上传文件
        // clickFun(".usbPlanItemCR", function (_this) {
        //     _dmTool.alertBox.show({
        //         type: "warning",
        //         txt: "确认取消该上传文件？",
        //         btn: [{
        //             t: "确认",
        //             style: "warning",
        //             fun: function () {
        //                 var fId = $(_this).attr("data-id");
        //                 var nowFileItem = state.usbPlanData.find(fItem => fItem.id == fId);
        //                 // 存在且未上传完成
        //                 if (nowFileItem && nowFileItem != 100) {
        //                     _dmTool.tip.show("取消文件上传,并调用客户端方法：" + fId);
        //                     // 移除项
        //                     let filteredPeople = state.usbPlanData.filter(fItem => fItem.id !== fId);
        //                     state.usbPlanData = filteredPeople;
        //                     if (state.usbPlanData.length > 0) {
        //                         view.dataFun();
        //                     }
        //                     else {
        //                         _dmTool.tip.show("无文件需要上传！");
        //                         view.hideFun();
        //                     }
        //                 }
        //                 else {
        //                     _dmTool.tip.show("文件已上传完成，不可取消！");
        //                 }
        //             }
        //         }],
        //         isClose: true
        //     });
        // });

        /** 隐藏具体内容 返回总的显示 */
        clickFun(".usbPlanITR", function () {
            that.vueObj.isAllView = true;
        });

        /** 隐藏具体内容 返回总的显示 */
        clickFun(".usbPlanSBox", function () {
            that.vueObj.isAllView = false;
        });
    },
};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     */
    show(_dom, _data) {
        // 议题id
        state.topicId = _data.topicId;

        // 合并
        _data.fileList.forEach(fItem => {
            var isIn = false;
            state.usbPlanData.forEach(oldItem => {
                if (fItem.path == oldItem.path) {
                    isIn = true;
                }
            })

            if (!isIn) {
                state.usbPlanData.push(fItem);
            }
        })

        state.usbPlanData.forEach(listItem => {
            if (!listItem.title) {
                var fArr = listItem.path.split("/");
                listItem.title = fArr[fArr.length - 1] || 0;
                var eArr = fArr[fArr.length - 1].split(".")
                listItem.ext = eArr[eArr.length - 1] || '';

                listItem.status = listItem.status || "1";
                listItem.progress = listItem.progress || 0;
            }
        });
        view.dataFun();
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    // 更新进度
    updataProgress(_updataData) {
        state.usbPlanData.map(item => {
            if (item.id == _updataData.id) {
                item.progress = _updataData.progress;
                item.status = _updataData.status;
            }
        })
        view.dataFun();

        // 是否完成
        var endNum = 0;
        state.usbPlanData.map(item => {
            if (item.progress == 100) {
                state.fileIds.push(item.id);
                endNum++;
            }
        })
        if (state.usbPlanData.length == endNum) {
            // 清除上传完成的记录
            state.usbPlanData = [];

            logic.hide();
            _dmTool.tip.show("文件上传完成！");
            let data = {
                topicId: state.topicId
            }
            setTimeout(() => {
                // 更新议题列表，并下载文件
                _dmStore.file.getSingleTopicFile(data, "add");

                let sendData = {
                    topicId: data.topicId,
                    isDownload: true,
                    topicIds: [],
                    delIds: [],
                    fileIds: state.fileIds,
                    meetingId: _dmStore.meeting.nowmeeting.id,
                }
                socket.send.sendDatumReload(encodeURI(JSON.stringify(sendData)));
                state.fileIds = [];
            }, 500);
        }
    }
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {
        /** 发送命令 */
        sendDatumReload: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("datumReload", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
        },
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmWebsocket = objectArg.dmWebsocket;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        view.pSelf = objectArg.dom;
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;