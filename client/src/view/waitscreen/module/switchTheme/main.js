/** 主题切换页面 */

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "议题提示",
        /** 模块标识 */
        nickTitle: "YTTS",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.modulePage
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#waitscreenBox",
    /** 数据 */
    state: {
        nowtopics:{},
        time:null,
    },
    /** 初始化 */
    init: function (_self,data) {
        console.log("初始化")

        if(data){
            this.state.nowtopics=data
        }

        /** DOM结构 */
        if (!$(this.self).length) {
            // <div></div>
            // <div class="waitscreenBoxConTT"></div>
            _self.append(`
                <div id="waitscreenBox">
                    <div class="waitscreenBoxCon">
                        <div class="waitscreenBoxConT">
                            <div class="waitscreenBoxConTI"></div>
                          
                            <div class="father">
                                <div class="progress" id="myElement" style="--progress:100%; --last:0%">
                                    <div>10</div>
                                </div>
                            </div>
                        </div>
                        <div class="waitscreenBoxConB">
                            <div class="waitscreenBoxConBT">议题：副总经济师、人力资源部主任李盛作民主评议领导干部说明副总经济师</div>
                            <div class="waitscreenBoxConBB">
                                <!-- <div class="waitscreenBoxConItem">
                                    <div class="waitscreenBoxConItemI unit"></div>
                                    <div class="waitscreenBoxConItemH">汇报单位：</div>
                                    <div class="waitscreenBoxConItemT">福建省税务局</div>
                                </div> -->
                                <div class="waitscreenBoxConItem">
                                    <div class="waitscreenBoxConItemI personnel"></div>
                                    <div class="waitscreenBoxConItemH">列席人员：</div>
                                    <div class="waitscreenBoxConItemT">白居易、王安石、孟浩然、李白、杜甫、王维、张大千、谢霆锋、张柏芝、刘德华、张卫健、张康、刘柳、一级巡视员全体</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            `);
        }
        this.dataFun();
        this.showFun();
    },
    /** 数据更新 */
    dataFun: function () {
        var that=this
        // this.state.nowmeeting
        var nowtopics=that.state.nowtopics
        $(that.self).find(".waitscreenBoxConBT").html("议题："+nowtopics.title)

        var str=""
        nowtopics.extendProperties.map((item,index)=>{

    
            str+='<div class="waitscreenBoxConItem">'
            // str+='      <div class="waitscreenBoxConItemI personnel"></div>'
            str+='      <div class="waitscreenBoxConItemH">'+item.propertyName+'</div><span class="waitscreenBoxConItemHS">：</span>'
            str+='      <div class="waitscreenBoxConItemT">'+(item.propertyValue?item.propertyValue:"--")+'</div>'
            str+='</div>'

        })

            str+=" <div class='waitscreenBoxConItem'>"
            str+="      <div class='waitscreenBoxConItemI personnel'></div>"
            str+="      <div class='waitscreenBoxConItemH'>主讲人：</div>"
            str+="      <div class='awaitscreenCBItemCIC'>"+(nowtopics.keySpeaker?nowtopics.keySpeaker:'----')+"</div>"
            str+="      </div>"

            str+=" <div class='waitscreenBoxConItem'>"
            str+="      <div class='waitscreenBoxConItemI personnel'></div>"
            str+="      <div class='waitscreenBoxConItemH'>列席人员：</div>"
            str+="      <div class='awaitscreenCBItemCIC'>"+(nowtopics.columnPeople?nowtopics.columnPeople:'----')+"</div>"
            str+="      </div>"


            str+="    <div class='waitscreenBoxConItem'>"
            str+="      <div class='waitscreenBoxConItemI unit '></div>"
            str+="      <div class='waitscreenBoxConItemH'>议题内容：</div>"


            // var userCon='----'
            // if(nowtopics.users.length>0){
            //     var userData=[]
            //     nowtopics.users.map((items,index)=>{
            //         // console.log(items)
            //         userData.push(items.nickname)
            //     })
                
            //     userCon=userData.join('，')
            // }
             str+="      <div class='waitscreenBoxConItemT'>"+(nowtopics.content?nowtopics.content:'----')+"</div>"
            str+=" </div>"
        $(that.self).find(".waitscreenBoxConBB").html(str)
    },
    /** 显示 */
    showFun: function () {
        var that=this
        $(this.self).find(".themeListNew").removeClass("themeListSelected");
        switch($("body").attr("class").split(" ")[0]){
          case "black" :
            $(this.self).find($(".themeListNew")[0]).addClass("themeListSelected");
          break;
    
          case "artblue" :
            $(this.self).find($(".themeListNew")[1]).addClass("themeListSelected");
          break;
        }

        var num=20
        var element = document.getElementById('myElement');
        $(this.self).find("#myElement div").html(num)
        element.style.setProperty('--progress', '100%');
        if(this.state.time){
            clearInterval(that.state.time)
        }
        that.state.time=setInterval(function(){
            num--
            $(that.self).find("#myElement div").html(num)
            element.style.setProperty('--progress', num*5+'%');
            if(num==0){
                clearInterval(that.state.time)
                that.hideFun()
            }
        },1000)
    
        this.eventFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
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

        clickFun(".themeListNew",function(_this,_index){
            $("body").removeAttr('class');
            switch(_index) {
                case 0 :
                    $("body").addClass("black")
                    break;
                case 1 :
                    $("body").addClass("artblue")
                    break;
            }

            dm.showModule("HYXX");
        })
    }
};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     */
    show(_dom, _data) {
        view.init(_dom,_data);
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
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
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;