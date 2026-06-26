/** usb打开 */
let _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "usb打开",
        /** 模块标识 */
        nickTitle: "USB",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
    /** 判断u盘是否插入 */
    hasUsb: false,
    /** 头部路径 */
    disk: "",
    /** 头部路径 */
    url: "",
    // 当前路径下的文件 
    list: [],
    // 全文件对象 windows
    usbDataDb: []
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#usbDiv",
    /** 外层容器 */
    pSelf: null,
    /** 移动对象 */
    moveObj: null,
    /** 数据 */
    state: {
        /** 盘符 */
        disk: "",
        /** 路径 */
        url: "",
        /** 当前显示列表 */
        list: []
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append("<div id='usbDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {

        this.state.disk = obj.disk;
        this.state.url = obj.url;
        this.state.list = obj.list;

        this.init(this.pSelf);

        this.showFun();
        this.eventFun();
    },
    /** 显示 */
    showFun: function () {
        if (state.hasUsb) {
            $(this.self).addClass("active");
            this.domFun();
        } else {
            _dmTool.tipInfo.show("info", i18next.t("未检测到U盘"));
        }
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if (this.vm) {
            this.vm.unmount();
        }

        /** 销毁 */
        if (this.moveObj) {
            this.moveObj.destroy();
            this.moveObj = null;
        }

        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");
            $(this.self).removeClass("active");
            dm.stickFun($(this.self), "no");
            $(this.self).remove();
        }
    },
    // 自动滚动到顶部
    scrollTopFun: function () {
        $(this.self + " .usbDivMainBox").scrollTop(0);
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        /** 是否已初始化过，load页面时是否需要重复初始化 */
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        // 当前目录列表
                        list: []
                    }
                },
                template: `
                    <div class="usbDivTop">
                        <div>{{backTxt("U盘文件")}}</div>
                        <label class="userDivTopClose"></label>
                    </div>
                    <div class="usbDivMain">
                        <div class="usbDivMainTop" v-html="getUsbPathDom()"></div>
                        <div class="usbDivMainTxt">
                            <span class="listF">{{backTxt("文件名")}}</span>
                            <span class="listS">{{backTxt("文件大小")}}</span>
                            <span class="listE">{{backTxt("类型")}}</span>
                            <span class="listT">{{backTxt("最后修改日期")}}</span>
                        </div>
                        <div :class="['usbDivMainBox',(list.length>0?'':'noFile')]">
                            <!-- 非第一级文件夹时，显示上一级按钮 -->
                            <li v-if="getPrevView()" class="usbBack">
                                <span>
                                    <i class="fold"></i>
                                    <label>... ({{backTxt("上级目录")}})</label>
                                </span>
                                <span></span>
                                <span></span>
                                <span></span>
                            </li>
                            <li v-for="(item,index) in list" :key="index" class="usbBtn" 
                                :data-title="item.title" 
                                :data-path="item.path" 
                                :data-orPath="item.orPath" 
                                :data-ext="item.ext">
                                <span class="listF">
                                    <i :class="['fileExt',item.ext]"></i>
                                    <label>{{item.title}}</label>
                                </span>
                                <span class="listS">{{item.ext=="fold"?"-":getSize(item.size)}}</span>
                                <span class="listE">{{item.ext=="fold"?backTxt("文件夹"):backTxt("文件")}}</span>
                                <span class="listT">{{item.ext=="fold"?"-":getTime(item.time)}}</span>
                            </li>
                            <div v-if="list.length==0" class="usbNullStyle nullStyle2"><label>{{backTxt("暂无数据")}}</label></div>
                        </div>
                        <div class="usbDivMainBtn">
                            <span class="btnStyle2 usbDivMainBtnRefesh"><i></i><span>{{backTxt("刷新")}}</span></span>
                            <span class="btnStyle1 usbDivMainBtnUp"><i></i><span>{{backTxt("上传")}}</span></span>
                        </div>
                    </div>
                    <div class="usbDivBottom">
                        <span class="userDivBottomTag">{{backTxt("共")}} {{list.length}} {{backTxt("个项目")}}</span>
                        <span class="userDivBottomTagCheck"></span>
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
                    // 路径
                    getUsbPathDom: () => {
                        var domStr = ""
                        if (that.state.url != '' && that.state.url != 'null') {
                            var pathArr = that.state.url.split("/");
                            if (pathArr.length > 0) {
                                domStr += `<span class="levelItem" data-level="1" data-path="null" data-orPath="null">` + that.state.disk + `</span>`
                                for (var i = 0; i < pathArr.length; i++) {
                                    var _path = ''
                                    for (var j = 0; j <= i; j++) {
                                        _path += pathArr[j];
                                        if (j < i) {
                                            _path += "/";
                                        }
                                    }
                                    domStr += `<span class="levelItem" data-level="` + (i + 2) + `" data-path="` + _path + `" data-orPath="` + (that.state.disk + '/' + _path) + `">` + pathArr[i] + `</span>`
                                }
                            }
                            else {
                                domStr += `<span class="levelItem" data-level="1" data-path="null" data-orPath="null">` + that.state.disk + `</span>`
                            }
                        }
                        else {
                            domStr += `<span class="levelItem" data-level="1" data-path="null" data-orPath="null">` + that.state.disk + `</span>`
                        }
                        return domStr;
                    },
                    // 返回上级目录
                    getPrevView: () => {
                        var isShow = false;
                        if (that.state.url != "" && that.state.url != "null") {
                            var pathArr = that.state.url.split("/");
                            if (pathArr.length > 0) {
                                isShow = true;
                            }
                        }
                        return isShow;
                    },
                    // 格式化大小
                    getSize: (size) => {
                        return dm.sizeFormat(size)
                    },
                    // 格式化时间
                    getTime: (time) => {
                        return _dmTool.timeStatus.formatDate(time, 7) + " " + _dmTool.timeStatus.formatDate(time, 3)
                    }
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.list = [];
        that.vueObj.list = that.state.list;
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
        this.moveFun();

        // 选中项
        var selectItem = function () {
            /** 选中个数 */
            var checkT = $(that.self).find(".usbBtn.active").length;
            if (checkT > 0) {
                $(that.self).find(".userDivBottomTagCheck").html(i18next.t("已选择") + checkT + i18next.t("个文件"));
            } else {
                $(that.self).find(".userDivBottomTagCheck").html("");
            }
        }

        /** 返回 */
        clickFun(".userDivTopClose", function () {
            $(that.self).find(".usbBtn.active").removeClass("active");
            selectItem();
            that.hideFun();
        });
        /** 返回上一级 */
        clickFun(".usbBack", function () {
            $(that.self).find(".usbBtn.active").removeClass("active");
            selectItem();
            var level = $(that.self).find(".levelItem").length;
            var path = $(that.self).find(".levelItem").eq(level - 2).attr("data-path");
            var orPath = $(that.self).find(".levelItem").eq(level - 2).attr("data-orPath");
            /** 点击文件夹 */
            that.trigger("foldClick", {
                level: level - 1,
                path: path,
                orPath: orPath != 'null' ? "/" + orPath : "null",
            });
        });

        /** 跳转到指定文件夹 */
        clickFun(".levelItem", function (_this) {
            $(that.self).find(".usbBtn.active").removeClass("active");
            selectItem();
            /** 点击文件夹 */
            that.trigger("foldClick", {
                level: $(_this).attr("data-level"),
                path: $(_this).attr("data-path"),
                orPath: $(_this).attr("data-orPath") != 'null' ? "/" + $(_this).attr("data-orPath") : "null",
            });
        });

        /** 点击文件或文件夹 */
        clickFun(".usbBtn", function (_this) {
            var ext = $(_this).attr("data-ext");
            if (ext == "fold") {
                $(that.self).find(".usbBtn.active").removeClass("active");
                var level = $(that.self).find(".levelItem").length;
                /** 点击文件夹 */
                that.trigger("foldClick", {
                    level: level + 1,
                    path: $(_this).attr("data-path"),
                    orPath: $(_this).attr("data-orPath"),
                });

            } else if (_dmStore.file.fileExt.docExt.indexOf(ext) >= 0 || _dmStore.file.fileExt.excelExt.indexOf(ext) >= 0 || _dmStore.file.fileExt.imgExt.indexOf(ext) >= 0 || _dmStore.file.fileExt.mp4Ext.indexOf(ext) >= 0) {

                /** 点击可上传的文件 */
                if ($(_this).hasClass("active")) {
                    $(_this).removeClass("active")
                } else {
                    if ($(_this).attr("data-title").length > 100) {
                        _dmTool.tip.show("文件名超过100个字符，不可上传！");
                        return;
                    }
                    dm.getModule("WJSC").then((moduleObj) => {
                        var hasUpFile = false;
                        var fileOrPath = $(_this).attr("data-orPath");
                        moduleObj.usbPlanData.forEach(fItem => {
                            if (fItem.path == fileOrPath) {
                                hasUpFile = true;
                            }
                        });
                        if (hasUpFile) {
                            _dmTool.tip.show("该文件已经在上传队列中！");
                        }
                        else {
                            $(_this).addClass("active")
                            selectItem();
                        }
                    })
                }
            }
            else {
                _dmTool.tip.show("该文件不支持上传！");
            }
            selectItem();
        })

        /** 刷新 */
        clickFun(".usbDivMainBtnRefesh", function () {
            $(that.self).find(".usbBtn.active").removeClass("active");
            selectItem();
            that.trigger("refeshClick", {});
        });

        /** 上传 */
        clickFun(".usbDivMainBtnUp", function () {
            var _fileList = []
            $(that.self).find(".usbBtn.active").each(function (index, item) {
                _fileList.push({
                    id: "fileTemp" + parseInt(Math.random() * 100000000),
                    path: $(item).attr("data-orPath")
                })
            })

            if ($(that.self).find(".usbBtn.active").length > 0) {
                that.trigger("submitClick", {
                    fileList: _fileList
                });
            } else {
                _dmTool.tip.show("请先选择要上传的文件")
            }
        });
    },
    /** 窗口移动 */
    moveFun: function () {
        dm.stickFun($(this.self));
        if (!this.moveObj) {
            this.moveObj = new _dmTool.DragBind($(".usbDivTop"), $(this.self));
        }
    }
};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     * @param {boolean} _isRefesh 是否为刷新数据
     */
    show(_dom, _data, _isRefesh) {
        if (!_isRefesh) {
            /** 触发获取数据 */
            _dmClient.set.getUsbData("null,1");
        }

        view.dataFun({
            disk: state.disk,
            url: state.url,
            list: state.list
        });

        // 滚动到顶部
        view.scrollTopFun();

        /** 刷新U盘目录 */
        view.on("refeshClick", function (args) {
            _dmTool.tip.show("刷新目录");
            _dmClient.set.getUsbData("null,1");
        })

        /** 上传文件 */
        view.on("submitClick", function (args) {
            dm.showModule("XZYT", { fileList: args.fileList });
        })

        /** 打开文件夹 */
        view.on("foldClick", function (args) {
            if (_dmTool.equipmentType.sysType == "win") {
                logic.updateUsbView(state.disk, args.path);
            }
            else {
                _dmClient.set.getUsbData(args.orPath + "," + args.level);
            }
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /**
     * 当前U盘展示的路径
     * @param {*} _disk 当前盘符
     * @param {*} _path 当前路径
     * @param {*} _usbData 当前目录数据
     */
    updateUsbView: function (_disk, _path, _usbData) {
        // 结果
        var resultList = [];
        var usbListData = _usbData || state.usbDataDb;

        if (_path) {
            // 根目录
            if (_path == "null") {
                for (var i = 0; i < usbListData.length; i++) {
                    if (usbListData[i].path == usbListData[i].title) {
                        resultList.push(usbListData[i]);
                    }
                }
            }
            else {
                for (var i = 0; i < usbListData.length; i++) {
                    var fileItemFold = usbListData[i].path.replace('/' + usbListData[i].title, '');
                    if (fileItemFold == _path && fileItemFold != usbListData[i].path) {
                        resultList.push(usbListData[i]);
                    }
                }
            }
        }

        state.disk = _disk;
        state.url = _path;
        state.list = resultList;

        logic.show(view.pSelf, '', true);
    },
    wintest: function () {
        var win = [
            {
                "title": "System Volume Information",
                "time": "2024-05-23 18:52:06.6305058",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/System Volume Information",
                "path": "System Volume Information"
            },
            {
                "title": "新建文件夹",
                "time": "2024-05-23 18:52:06.6305058",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/新建文件夹",
                "path": "新建文件夹"
            },
            {
                "title": "测试资料",
                "time": "2024-05-23 18:52:06.6305058",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料",
                "path": "测试资料"
            },
            {
                "title": "CAD",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/CAD",
                "path": "测试资料/CAD"
            },
            {
                "title": "excel",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/excel",
                "path": "测试资料/excel"
            },
            {
                "title": "ofd",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/ofd",
                "path": "测试资料/ofd"
            },
            {
                "title": "pdf",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/pdf",
                "path": "测试资料/pdf"
            },
            {
                "title": "ppt",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/ppt",
                "path": "测试资料/ppt"
            },
            {
                "title": "word",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/word",
                "path": "测试资料/word"
            },
            {
                "title": "其他格式",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/其他格式",
                "path": "测试资料/其他格式"
            },
            {
                "title": "图片",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/图片",
                "path": "测试资料/图片"
            },
            {
                "title": "大图片",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/大图片",
                "path": "测试资料/大图片"
            },
            {
                "title": "视频",
                "time": "2024-05-23 18:51:58.5809945",
                "size": 0,
                "ext": "fold",
                "orPath": "F:/测试资料/视频",
                "path": "测试资料/视频"
            },
            {
                "title": "ss.docx",
                "time": "2024-08-14 09:54:34.0008481",
                "size": 0,
                "ext": "docx",
                "orPath": "F:/新建文件夹/ss.docx",
                "path": "新建文件夹/ss.docx"
            },
            {
                "title": "9-临床导师库20220531.xlsx",
                "time": "2024-01-09 16:42:20.468032",
                "size": 878085,
                "ext": "xlsx",
                "orPath": "F:/测试资料/excel/9-临床导师库20220531.xlsx",
                "path": "测试资料/excel/9-临床导师库20220531.xlsx"
            },
            {
                "title": "临床导师库20220606-三院.xlsx",
                "time": "2024-01-09 16:42:22.0036616",
                "size": 213612,
                "ext": "xlsx",
                "orPath": "F:/测试资料/excel/临床导师库20220606-三院.xlsx",
                "path": "测试资料/excel/临床导师库20220606-三院.xlsx"
            },
            {
                "title": "母盘更新内容 .xlsx",
                "time": "2024-01-09 16:42:04.6185307",
                "size": 9786,
                "ext": "xlsx",
                "orPath": "F:/测试资料/excel/母盘更新内容 .xlsx",
                "path": "测试资料/excel/母盘更新内容 .xlsx"
            },
            {
                "title": "移动端应用测试体系.xls",
                "time": "2024-01-09 16:42:21.0980864",
                "size": 22016,
                "ext": "xls",
                "orPath": "F:/测试资料/excel/移动端应用测试体系.xls",
                "path": "测试资料/excel/移动端应用测试体系.xls"
            },
            {
                "title": "2021迅控公司简介.pdf",
                "time": "2024-01-09 16:41:36.9096275",
                "size": 16134245,
                "ext": "pdf",
                "orPath": "F:/测试资料/pdf/2021迅控公司简介.pdf",
                "path": "测试资料/pdf/2021迅控公司简介.pdf"
            },
            {
                "title": "北分座谈-理财产品0327.pdf",
                "time": "2024-01-09 16:42:18.7622973",
                "size": 1010388,
                "ext": "pdf",
                "orPath": "F:/测试资料/pdf/北分座谈-理财产品0327.pdf",
                "path": "测试资料/pdf/北分座谈-理财产品0327.pdf"
            },
            {
                "title": "席媒无纸化MDM介绍（宣传册） .pdf",
                "time": "2024-01-09 16:42:18.2540286",
                "size": 1901862,
                "ext": "pdf",
                "orPath": "F:/测试资料/pdf/席媒无纸化MDM介绍（宣传册） .pdf",
                "path": "测试资料/pdf/席媒无纸化MDM介绍（宣传册） .pdf"
            },
            {
                "title": "设备参数--中科国声枪式麦克独立升降器产品介绍（20230524）.pdf",
                "time": "2024-01-09 16:42:03.3273777",
                "size": 347202,
                "ext": "pdf",
                "orPath": "F:/测试资料/pdf/设备参数--中科国声枪式麦克独立升降器产品介绍（20230524）.pdf",
                "path": "测试资料/pdf/设备参数--中科国声枪式麦克独立升降器产品介绍（20230524）.pdf"
            },
            {
                "title": "计算机网络技术基础.ppt",
                "time": "2024-01-09 16:41:43.0000173",
                "size": 1103360,
                "ext": "ppt",
                "orPath": "F:/测试资料/ppt/计算机网络技术基础.ppt",
                "path": "测试资料/ppt/计算机网络技术基础.ppt"
            },
            {
                "title": "mysql5.7安装手册.doc",
                "time": "2024-01-09 16:41:13.2763192",
                "size": 35840,
                "ext": "doc",
                "orPath": "F:/测试资料/word/mysql5.7安装手册.doc",
                "path": "测试资料/word/mysql5.7安装手册.doc"
            },
            {
                "title": "从乌镇再出发 携手共建网络空间命运共同体.docx",
                "time": "2024-01-09 16:41:16.4884597",
                "size": 238901,
                "ext": "docx",
                "orPath": "F:/测试资料/word/从乌镇再出发 携手共建网络空间命运共同体.docx",
                "path": "测试资料/word/从乌镇再出发 携手共建网络空间命运共同体.docx"
            },
            {
                "title": "董事局第三十二次会议.docx",
                "time": "2024-01-09 16:41:20.5411005",
                "size": 26118,
                "ext": "docx",
                "orPath": "F:/测试资料/word/董事局第三十二次会议.docx",
                "path": "测试资料/word/董事局第三十二次会议.docx"
            },
            {
                "title": "席媒案例-某人大会议室.jpg",
                "time": "2024-01-09 16:40:48.8647917",
                "size": 274935,
                "ext": "jpg",
                "orPath": "F:/测试资料/图片/席媒案例-某人大会议室.jpg",
                "path": "测试资料/图片/席媒案例-某人大会议室.jpg"
            },
            {
                "title": "席媒案例-某学院.jpg",
                "time": "2024-01-09 16:40:34.6107181",
                "size": 292383,
                "ext": "jpg",
                "orPath": "F:/测试资料/图片/席媒案例-某学院.jpg",
                "path": "测试资料/图片/席媒案例-某学院.jpg"
            },
            {
                "title": "席媒案例-某省常委会.jpg",
                "time": "2024-01-09 16:40:32.230645",
                "size": 237706,
                "ext": "jpg",
                "orPath": "F:/测试资料/图片/席媒案例-某省常委会.jpg",
                "path": "测试资料/图片/席媒案例-某省常委会.jpg"
            },
            {
                "title": "席媒案例-某行政中心.jpg",
                "time": "2024-01-09 16:41:12.9283345",
                "size": 491920,
                "ext": "jpg",
                "orPath": "F:/测试资料/图片/席媒案例-某行政中心.jpg",
                "path": "测试资料/图片/席媒案例-某行政中心.jpg"
            },
            {
                "title": "席媒案例-某银行总行.jpg",
                "time": "2024-01-09 16:40:32.5911676",
                "size": 236726,
                "ext": "jpg",
                "orPath": "F:/测试资料/图片/席媒案例-某银行总行.jpg",
                "path": "测试资料/图片/席媒案例-某银行总行.jpg"
            },
            {
                "title": "席媒案例-某集团总部.jpg",
                "time": "2024-01-09 16:40:31.8678058",
                "size": 263511,
                "ext": "jpg",
                "orPath": "F:/测试资料/图片/席媒案例-某集团总部.jpg",
                "path": "测试资料/图片/席媒案例-某集团总部.jpg"
            },
            {
                "title": "习大大视察边防队伍无纸化会议室-电子桌牌.mp4",
                "time": "2024-01-09 16:39:56.3281386",
                "size": 6474346,
                "ext": "mp4",
                "orPath": "F:/测试资料/视频/习大大视察边防队伍无纸化会议室-电子桌牌.mp4",
                "path": "测试资料/视频/习大大视察边防队伍无纸化会议室-电子桌牌.mp4"
            },
            {
                "title": "F:\\",
                "time": "0001-01-01 00:00:00",
                "size": 0,
                "ext": "",
                "orPath": "F:/",
                "path": ""
            }
        ]
        state.hasUsb = true;
        _dmClient.get.openfilelist("F:", "null", win);
    }
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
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