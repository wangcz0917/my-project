/*
Version     :   V20.0.2109
*/
/**
 *
 * @param {容器DOM} container
 * @param {参数及按钮对象} paras
 * @param {绑定事件} events
 */
// dom对齐
import AlignUi from "./align";

export const MeetingControl = function (container, paras, events) {
  var self = this;

  this.paras = paras || {};
  this.events = events || {};

  // 当前会议
  this.meetingID = paras.meetingID;
  // 当前议题,议题模式下有用
  this.topicID = paras.topicID;

  // 临时数据，拖动时的临时存放变量
  this.tempData = {
    moveUser: ""
  };

  // 场景DOM
  this.container = container;
  // 桌子DOM
  this.divLayoutMainCenterDivBox = mcc_tools.createEle("div", "divLayoutMainCenterDivBox");
  // 桌子中心点位置（终端的集合DOM）
  this.divDefaultNodeArea = mcc_tools.createEle("div", "divDefaultNodeArea");

  // 禁用按钮
  this.btnDisabled = self.paras.btnDisabled;
  // 删除按钮
  this.btnDelete = self.paras.btnDelete;
  // 应用按钮
  this.btnApply = self.paras.btnApply;
  // 控制按钮
  this.btnControl = self.paras.btnControl;
  // 对齐方式，终端布局等地使用
  this.alignBtn = self.paras.alignBtn;
  // 对齐工具栏
  this.alignToolBar = self.paras.alignToolBar;
  // 对齐执行操作对象
  this.alignObj = null;

  // 默认背景图
  this.bgImg = null;
  // 终端集
  this.nodes = [];
  // 会议信息
  this.meetingInfo = {};
  // 参会人员
  this.persons = [];
  // 初始化参会人员数据
  this.initPersons = [];

  // 人员布局方案 图片样式等可选方案
  this.personPlans = self.paras.personPlans || [];
  // 终端布局方案 图片样式等可选方案
  this.nodePlans = self.paras.nodePlans || [];
  // 座位布局方案 图片样式等可选方案
  this.chairPlans = self.paras.chairPlans || [];

  // 中控模式
  this.layoutMode = $.extend({
    // 终端布局
    layout: false,
    // 选择开关 ctrl模式是否开启 点选
    select: false,
    // 是否启用人员管理
    person: false,
    // 是否启用终端控制
    control: false
  }, self.paras.layoutMode);

  // 事件部分
  // 加载背景图片信息
  this.eventImgLoad = self.events.eventImgLoad;
  // 加载终端信息
  this.eventNodeLoad = self.events.eventNodeLoad;
  // 加载会议信息
  this.eventMeetingLoad = self.events.eventMeetingLoad;
  // 加载参会人员信息
  this.eventPersonLoad = self.events.eventPersonLoad;

  this.userStatusEnums = JSON.parse(sessionStorage.getItem('emums')).userStatusEnums;

  // 布局元素触控事件
  this.eventAction = {
    // 点击事件
    click: self.events.click || function (e, data) {
      var busData = data || {
        // 元素ID号
        pkid: 0,
        // 用户ID号
        userID: "",
        // 元素类型【终端、位置、用户、设备】
        eleType: EleType.NODE || EleType.CHAIR || EleType.USER || EleType.EQUIP,
        // 中控模式
        layoutMode: self.layoutMode
      };

      // 触发类型
      switch (busData.eleType) {
        case EleType.NODE: {
          self.message("终端ACTION");
        } break;
        case EleType.CHAIR: {
          self.message("位置ACTION");
        } break;
        case EleType.USER: {
          self.message("用户ACTION");
        } break;
        case EleType.EQUIP: {
          self.message("设备ACTION");
        } break;
      }
    },
    // 触摸事件
    touch: self.events.click || function (e, data) {
      var that = e || self;
      that.eventAction.click(e, data);
    }
  };

  // 回调函数
  this.callbacks = {
    // 加载完成后回调函数
    load: self.events.callback_load || function (e) { },
    // 加载完背景图后回调函数
    loadbg: self.events.callback_loadbg || function () { },
    // 加载完会议下信息后回调函数
    meetingback: self.events.callback_meetingback || function () { }
  }

  // 操作选择提示框
  this.eventConfirm = self.events.eventConfirm || function (objData) {
    objData = objData || {
      title: "选择框",
      content: "...",
      buttons: [
        { "id": "success", "title": "close", "action": function () { }, "class": "" },
        { "id": "close", "title": "OK", "action": function () { }, "class": "" }]
    }
  };
  // 提示框
  this.message = self.events.eventPrompt || function (msg) {
    alert(msg);
  };

  // 初始化
  (function () {
    // 清空DOM
    $(self.container).html("");
    // 加载DOM结构
    self.container.appendChild(self.divLayoutMainCenterDivBox);
    self.divLayoutMainCenterDivBox.appendChild(self.divDefaultNodeArea);
    // 加载桌子
    self.loadBgImg(function (e) {
      // 加载数据
      self.Refreshs(e,)
    });
  })();
}

MeetingControl.prototype = {
  // 加载数据
  Refreshs: function (e, reload) {
    var self = this;
    // 加载终端
    self.loadNodes(e, function (e) {
      // 加载会议
      self.loadMeeting(e, function (e) {
        // 加载用户
        self.loadPerson(e, function (e) {
          // 元素绑定事件
          self.optControl(self);
          // 执行 加载完成后回调函数
          self.callbacks.load(self);
          // 绑定按钮单击事件
          self.events.bindEvent(self);
        });
      });
    }, reload);

  },



  // 加载布局背景
  loadBgImg: function (callback) {
    var self = this;
    var loadImg = function () {
      let userImgUrl = localStorage.getItem("setUserImgUrl")
      let layoutBackgroundPath = localStorage.getItem("layoutBackgroundPath");
      let loadLayoutBg = new Image();
      loadLayoutBg.src = userImgUrl + layoutBackgroundPath;
      // 加载背景图
      loadLayoutBg.onload = function(){
        self.bgImg = userImgUrl + layoutBackgroundPath;
        
        $(self.divLayoutMainCenterDivBox).css({
          "background": "url(" + this.src + ") no-repeat center",
          "width": "" + (this.width || 100) + "px",
          "height": "" + (this.height || 100) + "px"
        });
      }

      loadLayoutBg.onerror = function(){
        // 背景图加载失败时，拿本地默认图片进行渲染
        let defaultBg = new Image();
        defaultBg.src = require("../../../images/layoutDefaultBg.png");

        defaultBg.onload = function(){
          $(self.divLayoutMainCenterDivBox).css({
            "background": "url(" + this.src + ") no-repeat center",
            "width": "" + (this.width || 100) + "px",
            "height": "" + (this.height || 100) + "px"
          });
        }
      }

      self.callbacks.loadbg();
      if (callback) {
        callback(self);
      }
    };
    // 是否有固定背景图
    if (!self.bgImg) {
      // 是否有获取图片的方法
      if (self.eventImgLoad) {
        self.eventImgLoad(self, loadImg);
      }
      else {
        console.log("不存在获取桌子图片的方法！")
      }
    }
    else {
      loadImg(self.bgImg);
    }
  },
  /**
   * 加载终端数据
   * @param {事件} e
   * @param {回调} callback
   * @param {是否刷新} reload
   */
  loadNodes: function (e, callback, reload) {
    var self = e || this;

    var responseNodes = function (nodes, personPlans, nodePlans, chairPlans) {
      self.nodes = nodes || [];
      self.personPlans = personPlans || [];
      self.nodePlans = nodePlans || [];
      self.chairPlans = chairPlans || [];

      $(self.divDefaultNodeArea).html("");
      // 过滤掉已删除的终端
      nodes = self.getNodes(true);
      if (nodes && nodes.length > 0) {
        var strNodeContent = "";
        mcc_tools.defaultPoint = {
          X: -($(self.container).width() / 2) + 60,
          Y: ($(self.container).height() / 2) - 140
        };
        // 遍历终端通过类型区分显示图标及样式
        $(nodes).each(function (ni, nodeItem) {
          // 判断是否有设备类型图标   有座位时渲染终端和座位
          if (chairPlans.some(obj => obj.style === nodeItem.layoutChairStyle)) {
            strNodeContent += mcc_tools.makeObject.node(nodeItem);
            strNodeContent += mcc_tools.makeObject.chair(nodeItem);
          } else{
            strNodeContent += mcc_tools.makeObject.equip(nodeItem);
          }
          // if (["1", "3", "13"].indexOf(nodeItem.nodeType.toString()) >= 0) {
          //   // 包含用户入座
          //   strNodeContent += mcc_tools.makeObject.node(nodeItem);
          //   strNodeContent += mcc_tools.makeObject.chair(nodeItem);
          // } else if (["6", "7", "9", "10"].indexOf(nodeItem.nodeType.toString()) >= 0) {
          //   // 是否展示设备
          //   if (nodeItem.showIcon == "true") {
          //     strNodeContent += mcc_tools.makeObject.equip(nodeItem);
          //   }
          // } else {
          //   // 展示设备
          //   strNodeContent += mcc_tools.makeObject.equip(nodeItem);
          // }
        });
        $(self.divDefaultNodeArea).html(strNodeContent);

      } else {
        // 无终端时
        self.message("当前会议室无终端！");
      }
      if (callback) {
        callback(self);
      }
    }

    if (reload) {
      if (self.eventNodeLoad) {
        self.eventNodeLoad(self, responseNodes);
      }
    } else {
      if (self.nodes && self.nodes.length > 0) {
        responseNodes(self.nodes, self.personPlans, self.nodePlans, self.chairPlans);
      }
      else {
        if (self.eventNodeLoad) {
          self.eventNodeLoad(self, responseNodes);
        }
      }
    }
  },
  // 切换会议标准会议的状态
  changeMeet(meeting,leastUnit) {
    let topicsStatus = 3
    var meetingStatusArr = []
    // 议题状态
    if (leastUnit == 'topic') {
      if (!this.topicID) {
        topicsStatus = meeting.topics[0].topicStatus
      } else {
        meeting.topics.forEach((item)=>{
          if (item.topicID == this.topicID) {
            topicsStatus = item.topicStatus
          }
        })
      }
      // 议题状态
      meetingStatusArr = [
        { status: 0, color: "#abbac3", txt: "已结束" }
        , { status: 1, color: "#82af6f", txt: "未开始" }
        , { status: 2, color: "#2d8cf0", txt: "进行中" }
        , { status: 3, color: "#82af6f", txt: "未开始" }
      ]
      $(".topicsState").text(meetingStatusArr[topicsStatus].txt);
      $(".topicsState").css({"border":"1px solid" + meetingStatusArr[topicsStatus].color,"color":meetingStatusArr[topicsStatus].color});
    }
    // 会议状态
    meetingStatusArr = [
      { status: 0, color: "#82af6f", txt: "未开始" }
      , { status: 1, color: "#2d8cf0", txt: "进行中" }
      , { status: 2, color: "#abbac3", txt: "已结束" }
      , { status: 3, color: "#abbac3", txt: "已取消" }
      , { status: 4, color: "#abbac3", txt: "禁用" }
      , { status: 5, color: "#FFCC00", txt: "预开始" }
      , { status: 6, color: "", txt: "" }
      , { status: 7, color: "", txt: "" }
      , { status: 8, color: "#abbac3", txt: "未启用" }
      , { status: 9, color: "#f90", txt: "审批中" }
      , { status: 10, color: "#ed3f14", txt: "审核拒绝" }
    ]
    $(".meetingState").text(meetingStatusArr[meeting.meetingStatus].txt);
    $(".meetingState").css({"border":"1px solid" + meetingStatusArr[meeting.meetingStatus].color,"color":meetingStatusArr[meeting.meetingStatus].color});
    // console.log("当前会议状态：",meetingStatusArr[meeting.meetingStatus].txt)
  },
  /**
   * 加载会议数据
   * @param {事件} e
   * @param {回调} callback
   * @param {是否刷新} reload
   */
  loadMeeting: function (e, callback, reload) {
    var self = e || this;

    var writeMeeting = function (meeting,leastUnit) {
      if (meeting) {
        self.meetingInfo = meeting;
        self.changeMeet(meeting,leastUnit)
        self.callbacks.meetingback(self);
        if (callback) {
          callback(self);
        }
      }
    };

    if (reload) {
      if (self.eventMeetingLoad) {
        self.eventMeetingLoad(self, writeMeeting);
      }
    } else {
      if (self.layoutMode.layout) {
        if (callback) {
          callback(self);
        }
      }
      else {
        if (self.meetingInfo.pkid) {
          writeMeeting(self.meetingInfo);
        } else {
          if (self.eventMeetingLoad) {
            self.eventMeetingLoad(self, writeMeeting);
          }
        }
      }
    }
  },
  /**
   * 加载人员数据
   * @param {事件} e
   * @param {回调} callback
   * @param {是否刷新} reload
   */
  loadPerson: function (e, callback, reload) {
    var self = e || this;
    var personsSeated = function (persons) {
      // 清除位置上原有用户
      self.removePerson();
      self.persons = persons;
      persons = self.getPersons(true);
      if (persons && persons.length > 0) {
        // 初始化默认坐标
        mcc_tools.defaultPoint = {
          X: -($(self.container).width() / 2) + 60,
          Y: -($(self.container).height() / 2) + 20
        };
        var hasSeat = false;
        var strUserContent = "";
        $(persons).each(function (pIndex, pItem) {
          // 导入人员标记为EDIT_
          // if (importNodes && importNodes.length > 0 && importNodes.indexOf(pItem.nodeID) != -1) {
          //   pItem.os = "EDIT_";
          // }
          pItem.personLayout.style = mcc_tools.matchStyle("user", pItem.objectState, pItem);
          var nodeIDFlag = true;
          if (Number(pItem.nodeID) == 0) {
            nodeIDFlag = false;
          }
          if (pItem.nodeID && nodeIDFlag) {
            // 已入座用户
            var node = self.getNodeData(pItem.nodeID);
            if (node) {
              node.isSeat = pItem.userID;
            }
            $(self.divDefaultNodeArea)
              .children("div[data-type='chair'][keyVal='" + pItem.nodeID + "']")
              .attr("user", pItem.userID)
              .children().eq(0)
              .removeClass().addClass(pItem.personLayout.style)
              .next().html(pItem.userName);

            hasSeat = true;
          }
          else {
            // 未入座用户
            strUserContent += mcc_tools.makeObject.user(pItem);
          }
        });
        $(self.divDefaultNodeArea).append(strUserContent);
        // 显示选择按钮
        if (hasSeat) {
          $(self.btnControl).show();
        }
      } else {
        // 无人员时
        //既没人员又没设备时 按钮隐藏 (淮北矿业集团临时修复可被替换)
        if(self.nodes.length<1){
          $(self.btnControl).hide();
        }
        // 提示过多
        if (self.meetingInfo.meetingID != "") {
          self.message("请先添加与会人员！");
        }
      }
      if (callback) {
        callback(self);
      }
    };

    if (reload) {
      if (self.eventPersonLoad) {
        self.eventPersonLoad(self, personsSeated);
      }
    } else {
      if (self.layoutMode.layout) {
        if (callback) {
          callback(self);
        }
      }
      else {
        if (self.persons && self.persons.length > 0) {
          personsSeated(self.persons);
        }
        else {
          if (self.eventPersonLoad) {
            self.eventPersonLoad(self, personsSeated);
          }
        }
      }
    }
  },
  // 切换议题方法
  switchTopic: function (topicID) {
    var self = this;

    if ($(self.btnApply).is(":hidden")) {
      self.topicID = topicID;

      self.loadMeeting(self, function (e) {
        self.loadPerson(e, function (e) {
          // 元素绑定事件
          self.optControl(self);

          // self.message("议题已切换");
        }, true);
      });
    } else {
      self.eventConfirm('confirm', {
        title: "提示",
        content: "<p style='font-size: 14px;'>请确认是否保存当前布局？</p>",
        okText: '保存',
        cancelText: '不保存',
        onOk: () => {
          $(self.btnApply).click();
        },
        onCancel: () => {
          $(self.btnApply).fadeOut();
          self.topicID = topicID;

          self.loadMeeting(self, function (e) {
            self.loadPerson(e, function (e) {
              /!* 元素绑定事件 *!/
              self.optControl(self);

              // self.message("议题已切换");
            }, true);
          });
        },
        closable: true
      });
    }
  },
  // 切换会议方法
  switchMeeting: function (meetingID) {
    var self = this;

    if ($(self.btnApply).is(":hidden")) {
      self.meetingID = meetingID;
      self.topicID = "";
      self.loadMeeting(self, function (e) {
        self.loadPerson(e, function (e) {
          // 元素绑定事件
          self.optControl(self);
          // 执行 加载完成后回调函数
          self.callbacks.load(self);
          // 绑定按钮单击事件
          self.events.bindEvent(self);
        }, true);
      }, true);
    } else {
      self.eventConfirm('confirm', {
        title: "提示",
        content: "<p style='font-size: 14px;'>请确认是否保存当前布局？</p>",
        okText: '保存',
        cancelText: '不保存',
        onOk: () => {
          $(self.btnApply).click();
        },
        onCancel: () => {
          $(self.btnApply).fadeOut();
          self.meetingID = meetingID;
          self.topicID = "";
          self.loadMeeting(self, function (e) {
            self.loadPerson(e, function (e) {
              // 元素绑定事件
              self.optControl(self);
              // 执行 加载完成后回调函数
              self.callbacks.load(self);
            }, true);
          }, true);
        },
        closable: true
      });
    }
  },
  // 获取终端数据（可过滤已删除的终端）
  getNodes: function (isFilter) {
    var self = this;
    return isFilter ? self.nodes.filter(function (node, index) {
      if (node.os) {
        return node.os.indexOf("DEL") < 0;
      }
    }) : self.nodes;
  },
  // 获取指定终端数据
  getNodeData: function (nodeID) {
    var self = this;
    var node = $.grep(self.nodes, function (nItem) {
      return nItem.nodeId == nodeID;
    });

    return node.length > 0 ? node[0] : null;
  },
  // 获取已坐人的终端数据
  getNodesByUserSeat: function () {
    var self = this;

    var nodes = self.getNodesBySort();
    var persons = self.getPersons(true);
    $(nodes).each(function (nIndex, nItem) {
      var haveUser = false;
      $(persons).each(function (pIndex, pItem) {
        if (pItem.nodeID == nItem.nodeID) {
          nItem.isSeat = pItem.userID;
          // nItem.RankMode = (pItem.RankMode || RankMode.AUTO);
          haveUser = true;
        }
      });

      if (!haveUser) {
        nItem.isSeat = 0;
        // nItem.RankMode = RankMode.INIT;
      }
    });

    return nodes;
  },
  // 获取按Sort排序后的终端数据
  getNodesBySort: function () {
    var self = this;

    var nodes = self.nodes.sort(function (a, b) {
      var result = 1;
      var aSort = parseInt(a.sort);
      var bSort = parseInt(b.sort);
      if (aSort > bSort) {
        result = 1;
      }
      else if (aSort == bSort) {
        var aPKID = parseInt(a.nodeID);
        var bPKID = parseInt(b.nodeID);
        result = aPKID > bPKID ? 1 : -1;
      }
      else {
        result = -1;
      }

      return result;
    });

    return nodes;
  },
  // 获取参会人员数据（可过滤被删除的人员）
  getPersons: function (isFilter) {
    var self = this;
    return isFilter ?
      $.grep(self.persons, function (p) {
        return p.os && p.os.indexOf("DEL_") < 0;
      }) :
      self.persons;
  },
  // 获取指定参会人员数据
  getPersonData: function (userID) {
    var self = this;
    var person = $.grep(self.persons, function (pItem) {
      return pItem.userID == userID;
    });

    return person.length > 0 ? person[0] : null;
  },
  // 根据终端ID获取人员数据
  getPersonByNode: function (nodeID) {
    var self = this;
    var person = $.grep(self.persons, function (pItem) {
      return pItem.nodeID == nodeID;
    });

    return person.length > 0 ? person[0] : null;
  },
  // 获取按Sort排序后的人员数据
  getPersonBySort: function () {
    var that = this;

    // 排序【先按照UserSort,再按照UserID】
    var topicUsers =
      that.getPersons(true).sort(function (a, b) {
        var resultVal = 0;
        if (parseInt(a.userSort) > parseInt(b.userSort)) {
          resultVal = 1;
        }
        else if (parseInt(a.userSort) == parseInt(b.userSort)) {
          if (parseInt(a.userID) > parseInt(b.userID)) {
            resultVal = 1;
          }
          else {
            resultVal = -1;
          }
        }
        else {
          resultVal = -1;
        }

        return resultVal;
      });

    // 过滤自动排列状态
    // $(that.getMeetingTopicUserDatas(false)).each(function (index, item) {
    // item.AutoStatus = "";
    // });

    return topicUsers;
  },
  // 移除参会人员
  removePerson: function (e) {
    // 移除位置上的人员
    var self = e || this;
    $(self.divDefaultNodeArea)
      .children("div[data-type='chair'][user!='']")
      .attr("user", "").removeClass()
      .each(function (eIndex, eItem) {
        var node = self.getNodeData($(eItem).attr("keyVal"));
        if (node) {
          $(eItem).children().eq(0).removeClass()
            .addClass(node.layoutChairStyle)
            .next().html(node.nodeNo);
          node.isSeat = 0;
        }
      });

    // 移除人员
    $(self.divDefaultNodeArea).children("div[data-type='user']").remove();
  },
  /**
   * 操作控制中心【选择、拖动、排座】模式，layout与person||control不能同时为true
   * layoutMode : {
   *     layout: false,    是否为终端布局，无人员
   *     select: false,    点选模式，ctrl模式
   *     person: false,    是否支持人员控制排座
   *     control:false     是否支持终端选择控制
   * };
   */
  optControl: function (e) {
    var self = e || this;
    try {
      $(self.container).selectable("destroy");
    } catch (e) { }
    // 点击事件
    var eleClick = function (_this) {
      var eleType = null;
      //当点击判断是其他设备时 门牌设备单独区分出来 其他设备都是用设备来区分
      if ($(_this).attr("data-type") == "equip") {
        if ($(_this).find(".layoutDoorplate").length != 0) {
          eleType = EleType[$(_this).attr("data-type").toLocaleUpperCase()]
        } else {
          eleType = 1
        }
      } else {
        eleType = EleType[$(_this).attr("data-type").toLocaleUpperCase()]
      }
      var data = {
        pkid: $(_this).attr("keyVal"),
        nodeRelId: $(_this).attr("nodeRelId"),
        userID: $(_this).attr("user"),
        eleType: eleType,
        layoutMode: self.layoutMode
      };
      self.eventAction.click(self, data);
    };

    // 终端布局模式
    if (self.layoutMode.layout) {
      (function () {

        // 拖动及对齐事件
        var eleDrag = function (_this) {
          var nodeID = $(_this).attr("keyVal");
          var nodeType = $(_this).attr("data-type");
          var node = self.getNodeData(nodeID);
          if (node) {
            switch (nodeType) {
              case "node": {
                node.pointX = $(_this).position().left;
                node.pointY = $(_this).position().top;
                node.layoutDevicePoint = node.pointX + "," + node.pointY;
              } break;
              case "chair": {
                node.pointX = $(_this).position().left;
                node.pointY = $(_this).position().top;
                node.layoutChairPoint = node.pointX + "," + node.pointY;
              } break;
              case "equip": {
                node.pointX = $(_this).position().left;
                node.pointY = $(_this).position().top;
                node.layoutDevicePoint = node.pointX + "," + node.pointY;
              } break;
            }
            mcc_tools.nodeOS().edit(node);
          }
        };
        // 禁用按钮、对齐工具栏
        var eleDisabled = function () {
          //  禁用按钮，选中终端显示
          if ($("div.selected[data-type='node'],div.selected[data-type='equip']").length > 0) {
            $(self.btnDisabled).fadeIn();
            $(self.btnDelete).fadeIn();
          } else {
            $(self.btnDisabled).fadeOut();
            $(self.btnDelete).fadeOut();
          }
          // 对齐工具栏，选中任意东西显示
          if ($("div.selected[data-type='node'],div.selected[data-type='equip'],div.selected[data-type='chair']").length > 0) {
            $(self.alignToolBar).fadeIn();
          }
          else {
            $(self.alignToolBar).fadeOut();
          }
        };
        // 禁用按钮
        eleDisabled();

        $(self.divDefaultNodeArea).children("div[data-type='chair']").css("cursor", "default")
        $(self.divDefaultNodeArea).children("div[data-type='chair'],div[data-type='node']").css("cursor", "pointer");
        // 遍历所有被选中的
        let itemArr = [];
        // 区选中集合边界值
        let minPos = {
          node: { top: 0, left: 0, right: 0, bottom: 0 },
          box: { x: 0, y: 0 },
          maxLen: { top: 0, left: 0, right: 0, bottom: 0 }
        };

        $(self.divDefaultNodeArea)
          .children("div[data-type='chair'],div[data-type='node'],div[data-type='equip']")
          .draggable({}).draggable("destroy").unbind("click")
          .draggable(
            {
              // 限制拖动范围
              containment: self.container,
              // 拖住鼠标
              cursor: "move",
              // 移动一定值后算移动
              distance: 5,
              // 拖动超出不滚动
              scroll: false,
              // 拖动层级
              zIndex: 10000,
            },
            {
              start: function (event, ui) {
                // 盒子起始定位，算偏差量，区别小图与大图
                if ($(self.divLayoutMainCenterDivBox).hasClass("smallImg")) {
                  minPos.box.x = $(self.divLayoutMainCenterDivBox)[0].offsetLeft;
                  minPos.box.y = $(self.divLayoutMainCenterDivBox)[0].offsetTop;
                }
                else {
                  minPos.box.x = $(self.divDefaultNodeArea).offset().left - $(self.container).offset().left;
                  minPos.box.y = $(self.divDefaultNodeArea).offset().top - $(self.container).offset().top;
                }
                $(self.container).css({ "overflow": "hidden" });
                $(self.divDefaultNodeArea).find("div.selected").each(function (index, item) {
                  // 遍历选择的集合
                  let tT = $(item).position().top;
                  let lT = $(item).position().left;
                  let rT = lT + $(item).width();
                  let bT = tT + $(item).height();
                  itemArr.push({ pos: index, t: tT, l: lT, r: rT, b: bT });
                })

                if (!$(ui.helper.context).hasClass("selected")) {
                  let tT = ui.position.top;
                  let lT = ui.position.left;
                  let rT = lT + $(ui.helper.context).width();
                  let bT = tT + $(ui.helper.context).height();
                  itemArr.push({ pos: itemArr.length, t: tT, l: lT, r: rT, b: bT });
                }
                itemArr.forEach(function (item, index) {
                  // 集合形成的矩形边界值
                  let tN = minPos.node.top > item.t || minPos.node.top == 0 ? item.t : minPos.node.top;
                  let lN = minPos.node.left > item.l || minPos.node.left == 0 ? item.l : minPos.node.left;
                  let bN = minPos.node.bottom < item.b || minPos.node.bottom == 0 ? item.b : minPos.node.bottom;
                  let rN = minPos.node.right < item.r || minPos.node.right == 0 ? item.r : minPos.node.right;
                  minPos.node = { top: tN, left: lN, right: rN, bottom: bN };
                })
                // 可向左上角移动的最大距离
                let tM = minPos.node.top + minPos.box.y;
                let lM = minPos.node.left + minPos.box.x;
                let bM = $(self.container).height() - (minPos.node.bottom + minPos.box.y);
                let rM = $(self.container).width() - (minPos.node.right + minPos.box.x);
                minPos.maxLen = { top: tM, left: lM, right: rM, bottom: bM };

                // jquery升级后的获取dom处理
                minPos.w = ui.helper[0].offsetWidth;
                minPos.h = ui.helper[0].offsetHeight;
              },
              drag: function (event, ui) {
                if ($(self.divDefaultNodeArea).find("div.selected").length) {
                  // 移动的距离
                  let moveT = ui.position.top - ui.originalPosition.top;
                  let moveL = ui.position.left - ui.originalPosition.left;

                  // 上下限制
                  if (minPos.maxLen.top * -1 > moveT) {
                    ui.position.top = ui.originalPosition.top - minPos.maxLen.top;
                  }
                  else if (minPos.maxLen.bottom < moveT) {
                    ui.position.top = ui.originalPosition.top + minPos.maxLen.bottom;
                  }
                  else {
                    $(self.divDefaultNodeArea).find("div.selected").each(function (index, item) {
                      if (ui.helper.context != item && index == itemArr[index].pos) {
                        let tT = itemArr[index].t + moveT;
                        $(item).css({ "top": tT + "px" })
                      }
                    })
                  }
                  // 左右限制
                  if (minPos.maxLen.left * -1 > moveL) {
                    ui.position.left = ui.originalPosition.left - minPos.maxLen.left;
                  }
                  else if (minPos.maxLen.right < moveL) {
                    ui.position.left = ui.originalPosition.left + minPos.maxLen.right;
                  }
                  else {
                    $(self.divDefaultNodeArea).find("div.selected").each(function (index, item) {
                      if (ui.helper.context != item && index == itemArr[index].pos) {
                        let lT = itemArr[index].l + moveL;
                        $(item).css({ "left": lT + "px" })
                      }
                    })
                  }
                }
              },
              stop: function (event, ui) {
                $(self.container).css({ "overflow": "auto" });
                if($(self.divDefaultNodeArea).find("div.selected").length==0){
                  eleDrag(event.target);
                }
                $(self.divDefaultNodeArea).find("div.selected").each(function (index, item) {
                  eleDrag(item);
                })
                itemArr = [];
                minPos.node = { top: 0, left: 0, right: 0, bottom: 0 };
                eleDrag(this);
              }
            })
          .bind("click", function () {
            if (self.layoutMode.select) {
              $(this).toggleClass("selected");
              // 禁用按钮
              eleDisabled();
            }
            else {
              eleClick(this);
            }
          });

        $(self.container)
          .css({ "overflow": "auto" })
          .selectable({
            filter: "div[data-type='chair'],div[data-type='node'],div[data-type='equip']",
            start: function () {
              $(".ui-selectable-helper").remove();
              if (!self.layoutMode.select) {
                $(self.container).find("div[data-type='chair'],div[data-type='node'],div[data-type='equip']").removeClass("selected");
              }
            },
            selected: function (event, ui) {
              $(ui.selected).toggleClass("selected");
            },
            stop: function () {
              // 禁用按钮
              eleDisabled();
            }
          });

        // 对齐方式
        self.alignObj = new AlignUi();
        $(self.alignBtn).each(function () {
          $(this).unbind("click").bind("click", function () {
            // 对齐外框
            self.alignObj.el = "#divLayoutMainCenter";
            // 要被对齐的DOM
            self.alignObj.selectedEl = ".selected.ui-draggable";
            // 偏移量，定位的相当位置
            self.alignObj.movePoint = { t: $(self.alignObj.el).height() / 2, l: $(self.alignObj.el).width() / 2 };
            // 执行对齐方式
            let ef = $(this).attr("data-fun");
            self.alignObj.barFun(ef, function () {
              // 对齐有效并完成后
              $(self.alignObj.selectedEl).each(function () {
                eleDrag(this);
              })
            });
          })
        })
      })();
    }
    // 会议中控模式
    else {
      // 禁用按钮
      var eleDelBtn = function () {
        if ($("div.selected[data-type='user'],div.selected[data-type='chair'][user!='']").length > 0) {
          $(self.btnDisabled).show();
          $(self.btnDelete).show();
        } else {
          $(self.btnDisabled).hide();
          $(self.btnDelete).hide();
        }
      };
      // 控制按钮显示
      var eleControlBtn = function () {
        if ($("div.selected[data-type='node'],div.selected[data-type='equip']").length > 0) {
          $('#btnControlGroup').hide();
          $('#btnControlSingle').show();
        } else {
          $('#btnControlGroup').show();
          $('#btnControlSingle').hide();
        }
      };

      // 取消所有元素的拖动事件
      $(self.divDefaultNodeArea).children("div").off("click").removeClass("selected");
      // 隐藏删除按钮
      eleDelBtn()
      // try {
      //   $(self.divDefaultNodeArea).children("div").draggable({}).draggable("destroy")
      // } catch (e) { };

      // 调整鼠标悬浮样式
      $(self.divDefaultNodeArea).children("div[data-type='equip']").css("cursor", "default");
      $(self.divDefaultNodeArea).children("div[data-type='user'],div[data-type='node'],div[data-type='chair']").css("cursor", "pointer");

      // 确定当前模式可选对象
      var selectArr = [];
      if (self.layoutMode.person) {
        selectArr = ["div[data-type='chair'][user!='']", "div[data-type='user']"];
      }
      if (self.layoutMode.control) {
        selectArr.push("div[data-type='node'],div[data-type='equip']");
      }
      // 框选
      $(self.container)
        .css({ "overflow": "auto" })
        .selectable({
          filter: selectArr.join(","),
          // 移动指定位置后算选中，处理单击冲突问题
          distance: 5,
          start: function () {
            $(".ui-selectable-helper").remove();
            if (!self.layoutMode.select) {
              $(self.container).find(selectArr.join(",")).removeClass("selected");
            }
          },
          selected: function (event, ui) {
            $(ui.selected).toggleClass("selected");
          },
          stop: function () {
            eleDelBtn();
            eleControlBtn();
          }
        });

      if (self.layoutMode.person) {
        // 有人椅及未入座的人员
        $(self.divDefaultNodeArea)
          .children("div[data-type='chair'][user!=''],div[data-type='user']")
          .draggable({
            containment: self.container,
            // 拖动超出不滚动
            scroll: false,
            // 移动一定值后算移动
            distance: 10,
            // 拖动的对象置顶
            stack: "div[data-type='user']",
          }, {
            start: function (event, ui) {
              var that = this;

              // 记录移动用户
              self.tempData.moveUser = $(that).attr("user");

              switch ($(that).attr("data-type")) {
                case "chair":
                  // 人员离座,重新插入座位对象
                  (function () {
                    var nodeData = self.getNodeData($(that).attr("keyVal"));
                    $(self.divDefaultNodeArea).append(mcc_tools.makeObject.chair(nodeData));

                    // 将椅子对象改为人员状态
                    var mPerson = self.getPersonData(self.tempData.moveUser);
                    $(that).attr("data-type", "user")
                      .attr("keyVal", mPerson.pkID)
                      .css("z-index", "4")
                      .children().eq(0).removeClass()
                      .addClass(mPerson.personLayout.style.replace(" call", ''))
                      .next().html(mPerson.userName);
                  })();
                  break;
                case "user":
                  break;
              }
            },
            drag: function (event, ui) {
              if ($("#listBoxShow").length > 0) {
                $("#listBoxShow").fadeOut();
              }
            },
            stop: function (event, ui) {

              if ($("#listBoxShow").length > 0) {
                $("#listBoxShow").fadeIn();
              }
              // 先触发空白区域事件，再触发元素stop事件
              // 人员移动后位置记录
              var that = this;
              var userID = $(that).attr("user");
              (function () {
                if (userID) {
                  self.pdo().setPersonPst(userID, {
                    "pointX": $(that).position().left,
                    "pointY": $(that).position().top
                  });
                }
              })();
            }
          });
      }
      // 有人椅及未入座的人员
      $(self.divDefaultNodeArea)
        .children("div[data-type='chair'][user!=''],div[data-type='user']")
        .bind("click", function () {
          if (self.layoutMode.select) {
            if (self.layoutMode.person) {
              $(this).toggleClass("selected");
              eleDelBtn();
            }
            else {
              self.message("不可选择");
            }
          }
          else {
            if(!tempClick){
              eleClick(this);
            } else {
              tempClick = false
            }
          }
        });

      // 终端
      $(self.divDefaultNodeArea)
        .children("div[data-type='node'],div[data-type='equip']")
        .bind("click", function () {
          if (self.layoutMode.select) {
            if (self.layoutMode.control) {
              $(this).toggleClass("selected");
              eleControlBtn();
            }
            else {
              self.message("不可选择");
            }
          }
          else {
            eleClick(this);
          }
        });

      // 无人椅子或其他终端
      $(self.divDefaultNodeArea)
        .children("div[data-type='chair'][user='']")
        .bind("click", function () {
          if (self.layoutMode.select) {
            self.message("不可选择");
          }
          else {
            eleClick(this);
          }
        });


      // 用户拖到座位中
      $(self.divDefaultNodeArea)
        .children("div[data-type='chair']")
        .droppable({}).droppable("destroy")
        .droppable({
          drop: function (event, ui) {
            if ($("#listBoxShow").length > 0) {
              $("#listBoxShow").fadeIn();
            }

            var nodeID = $(this).attr("keyVal");
            // 位置上原有用户
            var userID = $(this).attr("user");
            // 拖入的用户
            var moveUserID = self.tempData.moveUser;
            if (moveUserID) {
              if (userID) {
                // 位置上有用户
                (function () {
                  var chairUser = self.getPersonData(userID);
                  var moveUser = self.getPersonData(moveUserID);
                  if (/*moveUser.nodeID != 0*/true) {
                    // 用户来着其他位置上【人员互换】
                    var oldNodeID = moveUser.nodeID;
                    self.personSeated(moveUserID, nodeID);
                    self.personSeated(userID, oldNodeID);
                    // 操作事件绑定
                    self.optControl(self);
                    self.refresh().person();
                  }
                  else {
                    // 用户入已入坐位置
                    self.eventConfirm({
                      message: "<span class='bigger-110'>" +
                        "<span style=\"font-weight:bold\">调换入座</span>：位置上的人员会离开位置，拖动的人员将入座。<br/>" +
                        "<span style=\"font-weight:bold\">入座移位</span>：拖动的人员将入座，位置上的人员依次往后移。</span>",
                      buttons:
                      {
                        "button":
                        {
                          "label": "取消",
                          "className": "btn-sm btn-radius",
                          "callback": function () {
                            moveUser.personLayout.pointY = parseFloat(chairUser.personLayout.pointY) - 80;
                            // 刷新人员显示
                            self.refresh().person();
                          }
                        },
                        "success":
                        {
                          "label": "调换入座",
                          "className": "btn-sm btn-success btn-radius",
                          "callback": function () {
                            // 原有用户离开位置
                            self.personLeaveSeat(chairUser.userID);
                            // 新用户入座
                            self.personSeated(moveUser.userID, nodeID);
                            // 操作事件绑定
                            self.optControl(self);
                          }
                        },
                        "danger":
                        {
                          "label": "入座移位",
                          "className": "btn-sm btn-info btn-radius",
                          "callback": function () {
                            // 入座移位 数据上重新处理
                            self.treatData().personPlugInSeat(moveUser.userID, nodeID);
                            // 刷新人员显示
                            self.refresh().person();
                          }
                        }
                      }
                    });
                  }
                })();
              }
              else {
                // 空位置
                (function () {
                  // 用户入座
                  self.personSeated(moveUserID, nodeID);
                  // 操作事件绑定
                  self.optControl(self);
                })();
              }
              self.tempData.moveUser = "";
            }
          }
        });

      // 拖动到空白区域时触发（清除移动人员或离座）
      $(self.container)
        .droppable({}).droppable("destroy")
        .droppable({
          drop: function (event, ui) {
            if (self.tempData.moveUser) {
              tempClick = true
              self.treatData().personLeaveSeat(self.tempData.moveUser);
              self.optControl();
              self.tempData.moveUser = "";
            }
          }
        });

    }
  },
  /**
   * 保存用户排列数据
   * @param {地址} requestPath
   * @param {回调} callback
   * @param {对象} $vue
   * @param {输入页面} location
   */
  saveLayoutUsers: function (requestPath, callback, $vue, location) {
    let self = this;

    // if (!$(self.btnApply).is(":hidden")) {
    $vue.$Spin.show({
      render: (h) => {
        return h('div', [
          h('Icon', {
            'class': 'demo-spin-icon-load',
            props: { type: 'load-a', size: 20 }
          }),
          h('div', 'Loading')
        ])
      }
    });

    let editData = self.persons;

    $vue.$app.post(requestPath, { "location": location, "meetingID": self.meetingID, "topicID": self.topicID, "layoutData": self.persons }).then((response) => {
      if (response.data.code == 0) {
        $(self.btnApply).hide();

        // 重新获取人员数据
        self.persons = [];
        self.refresh().person();

        if (self.layoutMode.select) {
          self.layoutMode.select = false;
        }

        self.message("保存成功！", response.data.code);
        // 关闭遮罩
        $vue.$Spin.hide();

        if (callback) {
          callback(self.initPersons, editData);
        }
      }
      else {
        self.message("处理出错！", response.data.code);
        // 关闭遮罩
        $vue.$Spin.hide();
      }
    });
    // }
  },

  /**
   * 删除保存人员
   * @param {地址} requestPath
   * @param {回调} callback
   * @param {对象} $vue
   */
  deleteSaveUsers: function (requestPath, callback, $vue) {
    let self = this;

    // if (!$(self.btnApply).is(":hidden")) {
    $vue.$Spin.show({
      render: (h) => {
        return h('div', [
          h('Icon', {
            'class': 'demo-spin-icon-load',
            props: { type: 'load-a', size: 20 }
          }),
          h('div', 'Loading')
        ])
      }
    });

    let editData = self.persons;

    $vue.$app.post(requestPath, { "meetingID": self.meetingID, "topicID": self.topicID, "layoutData": self.persons }).then((response) => {
      if (response.data.code == 0) {
        $(self.btnApply).hide();
        // 重新获取人员数据
        self.persons = [];
        self.refresh().person();
        // 关闭遮罩
        $vue.$Spin.hide();
        if (callback) {
          callback(editData);
        }
      }
      else {
        self.message("处理出错！", response.data.code);
      }
    });
    // }
  },
  /**
   * 保存终端布局数据
   * @param {地址} requestPath
   * @param {回调} callback
   * @param {对象} $vue
   */
  saveLayoutNodes: function (requestPath, callback, $vue) {
    var self = this;
    let roomNo = $vue.$store.state.app.meetingRoomNo;
    let nodeParams = [];
    self.nodes.map((item)=>{
      let layoutChairPoint = item.layoutChairPoint.split(",")
      let layoutDevicePoint = item.layoutDevicePoint.split(",")
      item.layoutChairPoint = Math.round(layoutChairPoint[0]) + "," + Math.round(layoutChairPoint[1]);
      item.layoutDevicePoint = Math.round(layoutDevicePoint[0]) + "," + Math.round(layoutDevicePoint[1]);
      nodeParams.push(
        {
          "os": item.os,
          "roomNodeId": item.roomNodeId,
          "layoutChairPoint": item.layoutChairPoint,
          "layoutDevicePoint": item.layoutDevicePoint,
          "nodeId": item.nodeId,
        }
      )
    })
    $vue.$app.post(requestPath, { "layoutData": nodeParams, roomNo }).then(response => {
      if (response.data.code == 0) {

        $(self.btnApply).fadeOut();
        // 初始化OS状态
        self.resetDataOS();

        self.message("保存成功！", response.data.code);
      }
      else {
        self.refresh().node();
        self.message(response.data.msg, response.data.code);
      }

      if (callback) {
        callback();
      }
    });
  },
  // 应用布局之后重置数据状态
  resetDataOS: function () {
    var data = this.getNodes();
    for (var i = data.length - 1; i >= 0; i--) {
      if (data[i].os.indexOf("DEL_") >= 0) {
        data.splice(i, 1);
      }
      else if (data[i].os.indexOf("ADD_") >= 0) {
        data[i].os = "INIT";
      }
      else if (data[i].os.indexOf("EDIT_") >= 0) {
        data[i].os = "INIT";
      }
    };
  },
  // 切换操作模式
  extAction: function () {
    var self = this;
    return {
      // 切换模式
      changeLayoutMode: (function () {
        return {
          // 终端布局
          layout: function (flag) {
            if (self.layoutMode.layout != flag) {
              self.layoutMode.layout = flag;
              self.refresh().all();
            }
          },
          // 选择Ctrl模式开始，点选||反选
          select: function (flag) {
            if (self.layoutMode.select != flag) {
              self.layoutMode.select = flag;
              self.refresh().regControl();
            }
          },
          // 人员操作
          person: function (flag) {
            if (self.layoutMode.person != flag) {
              self.layoutMode.person = flag;
              self.refresh().person();
            }
          },
          // 终端操作
          control: function (flag) {
            if (self.layoutMode.control != flag) {
              self.layoutMode.control = flag;
              self.refresh().node_Person();
            }
          }
        }
      })(),
      // 修改用户图标
      setUserIcon: function (user) {
        var that = this;
        user.personLayout.style = mcc_tools.matchStyle("user", user.objectState, user);

        $(self.divDefaultNodeArea)
          .find("div[data-type='chair'][user='" + user.userID + "'],div[data-type='user'][user='" + user.userID + "']")
          .children().eq(0).removeClass().addClass(user.personLayout.style)
          .next().html(user.userName);  // 修改人名用于修改临时人员信息时
      },
      // 修改会议状态
      updateMeetingStatus: function (ajaxPath, param, callBack) {
        $.post(ajaxPath + "?a=" + Math.random(), param, function (result) {
          if (result.code == 0) {
            self.message(result.msg);
            if (callBack)
              callBack(self);
          } else {
            self.message(result.msg, result.code);
          }
        }, "json");
      }
    };
  },
  // 刷新布局
  refresh: function () {
    var self = this;
    return {
      // 背景桌更换
      chart: function () {
        self.loadBgImg();
      },
      // 人员
      person: function () {
        var that = this;
        self.loadPerson(self, function () {
          that.regControl();
        });
      },
      // 终端及人员
      node_Person: function () {
        var that = this;
        self.loadNodes(self, function (e, event) {
          self.loadPerson(e, function () {
            that.regControl();
          });
        });
      },
      // 终端
      node: function () {
        var that = this;
        self.loadNodes(self, function (e, event) {
          that.regControl();
        }, true);
      },
      // 全部
      all: function () {
        var that = this;
        self.bgImg = null;
        self.loadBgImg(function (e) {
          self.loadNodes(e, function (e) {
            self.loadPerson(e, function () {
              that.regControl();
            }, true);
          }, true);
        });
      },
      regControl: function () {
        // 绑定拖选事件
        self.optControl();
        // 执行 加载完成后回调函数
        self.callbacks.load(self);
      }
    };
  },
  // 用户数据修改
  pdo: function () {
    var self = this;
    return {
      // 设置用户的坐标位置
      setPersonPst: function (userID, point) {
        var person = self.getPersonData(userID);
        if (point && person && person.os.indexOf("DEL_") < 0) {
          person.personLayout.pointX = point.pointX;
          person.personLayout.pointY = point.pointY;
          mcc_tools.personOS().edit(person);
        }
      }
    };
  },
  // 业务数据处理
  treatData: function (e) {
    var self = e || this;
    return {
      // 入座移位
      personPlugInSeat: function (userID, nodeID) {
        // 数据上 用户入座移位
        var that = this;
        var nodes = self.getNodesByUserSeat();
        var nodeIDFlag = true;
        if (Number(nodeID) == 0) {
          nodeIDFlag = false;
        }
        if (userID && nodeID && nodeIDFlag) {
          var selectedNode = false;
          var seatUserID = userID;
          $(nodes).each(function (nIndex, nItem) {
            if (seatUserID == 0) {
              // 无需要入座的用户
              return false;
            }

            if (!selectedNode) {
              // 找到入座的终端
              selectedNode = (nItem.nodeID == nodeID);
            }

            if (selectedNode) {
              // if (nItem.RankMode != RankMode.HM) {
              // 手动入座的不参与移位
              // }

              if (nItem.isSeat && nItem.isSeat > 0) {
                // 原终端上有人员
                var oldUserID = nItem.isSeat;
                // 待入座用户入座
                that.personSeated(seatUserID, nItem.nodeID);
                // 设定新的待入座人员
                seatUserID = oldUserID;
                // 最后一个终端上的人没位置坐
                if (nIndex == nodes.length - 1) {
                  var lastUser = self.getPersonData(seatUserID);
                  lastUser.personLayout.pointX = nItem.positionLayout.pointX;
                  lastUser.personLayout.pointY = parseFloat(nItem.positionLayout.pointY) - 80;
                }
              }
              else {
                // 原终端上无人员

                // 待入座用户入座
                that.personSeated(seatUserID, nItem.nodeID);
                // 无用户需要入座
                seatUserID = 0;
              }
            }
          });
        }
      },
      // 人员入座
      personSeated: function (userID, nodeID) {
        var that = this;
        var node = self.getNodeData(nodeID);
        var user = self.getPersonData(userID);

        if (node && user && user.os.indexOf("DEL_") < 0) {
          var nodeIDFlag = true;
          if (Number(user.nodeID) == 0) {
            nodeIDFlag = false;
          }
          if (user.nodeID && nodeIDFlag) {
            if (user.nodeID != node.nodeID) {
              that.personLeaveSeat(user.PKID);
            }
          }

          var nodeUser = self.getPersonByNode(node.nodeID);
          if (nodeUser && nodeUser.userID != user.userID) {
            // 当前终端中有用户
            that.personLeaveSeat(nodeUser.userID);
          }

          user.nodeID = node.nodeID;
          user.nodeRelID = node.nodeRelID;
          node.isSeat = user.userID;
          mcc_tools.personOS().edit(user);
        }
      },
      // 人员离座
      personLeaveSeat: function (userID) {
        var user = self.getPersonData(userID);
        var nodeIDFlag = true;
        if (Number(user.nodeID) == 0) {
          nodeIDFlag = false;
        }
        if (user && user.os.indexOf("DEL_") < 0 && nodeIDFlag) {
          var node = self.getNodeData(user.nodeID);
          if (node) {
            node.isSeat = 0;
          }
          user.nodeID = 0;
          user.nodeRelID = 0;
          mcc_tools.personOS().edit(user);
        }
      },
      // 移除选中的用户
      delUser: function (userID) {

        let users = self.getPersons(false);
        for (let i = users.length - 1; i >= 0; i--) {

          if (users[i].userID == userID) {

            self.persons[i].personLayout.pointX = 0;
            self.persons[i].personLayout.pointY = 0;

            self.persons[i].nodeID = 0;
            self.persons[i].nodeRelID = 0;

            mcc_tools.personOS().edit(users[i]);

            // if (users[i].os == "ADD_") {
            // users.splice(i, 1);
            // } else {
            // mcc_tools.personOS().del(users[i]);
            // }
          }
        }
      },
      // 增加参加议题的人员
      addUser: function (users) {
        // 数据格式与获取的一样
        if (users && users.length > 0) {
          $(users).each(function (i, user) {
            if (user && user.userID) {
              var person = self.getPersonData(user.userID);
              if (person) {
                if (person.os.indexOf("DEL_") >= 0) {
                  mcc_tools.personOS().edit(person);
                }
              }
              else {
                person = $.extend(true, {}, user);
                mcc_tools.personOS().add(person);
                self.persons.push(person);
              }
            }
          });

          self.refresh().person();
        }
      },
      // 增加临时用户
      addTempUser: function (user, nodeID) {
        if (user) {
          user.personLayout.style = mcc_tools.matchStyle("user", user.objectState, user);

          $(self.divDefaultNodeArea)
            .children("div[data-type='chair'][keyVal='" + nodeID + "']")
            .attr("user", user.userID)
            .children().eq(0).removeClass()
            .addClass(user.personLayout.style)
            .next().html(user.userName);

          self.persons.push(user);
        }
      },
      // 修改人员信息
      editUser: function (person) {
        $.each(self.persons, function (i, item) {
          if (item.userID == person.userID) {
            var x = item.personLayout.pointX;
            var y = item.personLayout.pointY;
            //@cs:解决先换位再修改，接口返回os为init造成换位置失败的原因
            var checkOsIndex =  -1;
            if( item.os == "EDIT_"){
              checkOsIndex = i;
            }
            item = $.extend(true, item, person);
            item.personLayout.pointX = x;
            item.personLayout.pointY = y;
            if(checkOsIndex != -1){
              if(self.persons[checkOsIndex].os == "INIT"){
                self.persons[checkOsIndex].os = "EDIT_";
                console.log("还原os：",self.persons[checkOsIndex].os);
              };
            };
          }
        });
      },
      // 删除终端
      delNode: function (nodeID) {
        var node = self.getNodeData(nodeID);
        if (node) {
          mcc_tools.nodeOS().del(node);
        }
      },
      // 新增终端
      addNode: function (node) {
        var newNode = $.extend(true, {}, node);
        var nodeData = self.getNodeData(newNode.nodeID);
        if (nodeData) {
          self.treatData().editNode(newNode);
        } else {
          self.nodes.push(newNode);

          self.refresh().node_Person();
        }
      },
      // 修改终端
      editNode: function (node) {
        $.each(self.nodes, function (ni, nItem) {
          if (nItem.nodeID == node.nodeID) {
            var x = nItem.nodeLayout.pointX;
            var y = nItem.nodeLayout.pointY;
            nItem = $.extend(true, nItem, node);
            nItem.nodeLayout.pointX = x;
            nItem.nodeLayout.pointY = y;

            self.refresh().node_Person();
          }
        });
      }
    };
  },
  // 用户离开终端
  personLeaveSeat: function (userID) {
    var self = this;
    var user = self.getPersonData(userID);
    if (user && user.os.indexOf("DEL_") < 0) {
      var nodeIDFlag = true;
      if (Number(user.nodeID) == 0) {
        nodeIDFlag = false;
      }
      if (user.nodeID && nodeIDFlag) {
        var node = self.getNodeData(user.nodeID);

        $(self.divDefaultNodeArea)
          .children("div[data-type='chair'][keyVal='" + user.nodeID + "'][user='" + user.userID + "']")
          .attr("user", "")
          .children().eq(0).removeClass()
          .addClass(node.layoutChairStyle)
          .next().html(node.NodeNo);

        user.nodeID = 0;
        user.nodeRelID = 0;
        node.isSeat = 0;
        user.personLayout.pointY = parseFloat(user.personLayout.pointY) - 80;
        mcc_tools.personOS().edit(user);

        if ($(self.divDefaultNodeArea).children("div[data-type='user'][keyVal='" + user.userID + "']").length == 0)
          $(self.divDefaultNodeArea).append(mcc_tools.makeObject.user(user));
      }
    }
  },
  // 用户入座终端
  personSeated: function (userID, nodeID) {
    var self = this;

    var node = self.getNodeData(nodeID);
    var user = self.getPersonData(userID);

    if (node && user && user.os.indexOf("DEL_") < 0) {
      var nodeIDFlag = true;
      if (Number(user.nodeID) == 0) {
        nodeIDFlag = false;
      }
      if (user.nodeID && nodeIDFlag) {
        // 用户已入座在终端中
        if (user.nodeID != node.nodeId) {
          self.personLeaveSeat(user.userID);
        }
      }

      var nodeUser = self.getPersonByNode(node.nodeId);
      if (nodeUser && nodeUser.userID != user.userID) {
        // 现有终端中有用户
        self.personLeaveSeat(nodeUser.userID);
      }

      user.nodeID = node.nodeId;
      user.nodeRelID = node.nodeRelID;
      node.isSeat = user.userID;

      let pointX = 0;
      let pointY = 0
      if (node.layoutChairPoint != 0) {
        let layoutChairPoint = node.layoutChairPoint.split(",");
        // 防止位置为NaN时获取位置报错问题
        pointX = parseInt(layoutChairPoint[0])?layoutChairPoint[0] + '': '0';
        pointY = parseInt(layoutChairPoint[1])?layoutChairPoint[1] + '': '0';
      }
      user.personLayout.pointX = pointX;
      user.personLayout.pointY = pointY;
      mcc_tools.personOS().edit(user);

      $(self.divDefaultNodeArea)
        .children("div[data-type='user'][user='" + user.userID + "']")
        .remove();

      $(self.divDefaultNodeArea)
        .children("div[data-type='chair'][keyVal='" + node.nodeId + "']")
        .attr("user", user.userID)
        .children().eq(0).removeClass()
        .addClass(user.personLayout.style)
        .next().html(user.userName);
    }
  },
  // 用户自动排列 isAllRowSeat：是否全部排座
  autoSeat: function (isAllSeat) {
    var self = this;
    var currUsers = [];
    $(self.divDefaultNodeArea)
      .children("div[data-type='chair'][user!='0'], div[data-type='user']")
      .each(function (i, item) {
        var userID = $(this).attr("user");
        if (currUsers.indexOf(userID) < 0) {
          currUsers.push(userID);
        }
      });
    var topicUsers = self.getPersons().filter(function (item, i) {
      return currUsers.indexOf(item.userID) >= 0;
    });
    // 排列议题人员数据
    // var topicUsers = self.getPersonBySort();
    // 排列管理终端
    var nodeEntities = self.getNodesByUserSeat().filter(function (nodeEn) {
      return self.chairPlans.some(obj => obj.style === nodeEn.layoutChairStyle)
    });

    if (isAllSeat) {
      // 全部排座
      self.removePerson();
      $.each(nodeEntities, function (nIndex, nodeEn) {
        // 判断当前终端是终端
        if (nIndex < topicUsers.length) {
          if (topicUsers[nIndex].userStatus == self.userStatusEnums.normal.value) {
            self.personSeated(topicUsers[nIndex].userID, nodeEn.nodeId);
          }
        }
      });
    }
    else {
      // 自动排座
      $(nodeEntities).each(function (nodeIndex, nodeEn) {
        // 有座位时进行排座
        if (self.chairPlans.some(obj => obj.style === nodeEn.layoutChairStyle)) {
          if (nodeEn.isSeat > 0) {// && nodeEn.RankMode == "HM"
            // 已经入座的终端
            return true;
          }
          else {
            $(topicUsers).each(function (userIndex, userEn) {
              var nodeIDFlag = true;
              if (Number(userEn.nodeID) == 0) {
                nodeIDFlag = false;
              }
              if (nodeIDFlag) {// && userEn.RankMode == "HM"
                // 用户已经入座 - 跳过该人员
                return true;
              }
              else {
                if (userEn.userStatus == self.userStatusEnums.normal.value) {
                  nodeEn.isSeat = userEn.userID;
                  // nodeEn.RankMode == "AUTO";
  
                  self.personSeated(userEn.userID, nodeEn.nodeId);
                }
                return false;
              }
            });
          }
        }
      });
    }

    // 重新绑定事件
    self.refresh().person();
    self.optControl();
  }
}

// 人员点击
var tempClick = false

const mcc_tools = {
  // 创建DOM
  createEle: function (eleType, id) {
    var nEle = document.createElement(eleType);
    nEle.id = id;
    return nEle;
  },
  nodeLayout:"",
  // 节点HTML
  makeObject: function () {
    return {
      // 终端
      node: function (data) {
        mcc_tools.nodeLayout = data;
        var nodeStyle = data.layoutDeviceStyle;
        let pointY = 0;
        let pointX = 0;
        if (data.layoutDevicePoint == 0) {
          pointY = 0;
          pointX = 0;
        } else{
          let layoutDevicePoint = data.layoutDevicePoint.split(",");
          pointX = layoutDevicePoint[0];
          pointY = layoutDevicePoint[1];
        }

        // 图标大小
        var uiWidth = 60;
        var uiHeight = 65;
        // 区域大小
        var AreaWidth = parseFloat($(self.container).css("width"));
        if (pointX == 0 && pointY == 0) {
          if (mcc_tools.defaultPoint.X > (AreaWidth / 2 - 60)) {
            mcc_tools.defaultPoint.X = -AreaWidth / 2 + 60;
            mcc_tools.defaultPoint.Y += uiHeight * 2;
          }
          mcc_tools.nodeLayout.pointX = pointX = mcc_tools.defaultPoint.X;
          mcc_tools.nodeLayout.pointY = pointY = mcc_tools.defaultPoint.Y;
          // 每项间隔位置
          mcc_tools.defaultPoint.X += uiWidth + 10;
        }

        return "<div data-type=\"node\" keyVal=\"" + data.nodeId + "\" nodeRelId=\"" + data.nodeRelID + "\" style=\"top:" + pointY + "px;left:" + pointX + "px;z-index:2\">" +
          "<div class=\"" + nodeStyle + "\"></div> " +
          "<div>" + data.nodeNo + "</div></div>";
      },
      // 椅子
      chair: function (data) {
        var positionLayout = data;
        var nodeStyle = data.layoutChairStyle;
        let pointY = 0;
        let pointX = 0;
        if (pointX == 0 && pointY == 0) {
          pointX = data.pointX;
          pointY = data.pointY + 60;
          positionLayout.pointX = data.pointX;
          positionLayout.pointY = data.pointY;
        }
        
        if (data.layoutChairPoint != 0) {
          let layoutChairPoint = data.layoutChairPoint.split(",");
          pointX = layoutChairPoint[0];
          pointY = layoutChairPoint[1];
        }
        

        return "<div data-type=\"chair\" keyVal=\"" + data.nodeId + "\" nodeRelId=\"" + data.nodeRelID + "\" user=\"\" style=\"top:" + pointY + "px;left:" + pointX + "px;z-index:2\">" +
          "<div  class=\"" + nodeStyle + "\"></div> " +
          "<div>" + data.nodeNo + "</div></div>";
      },
      // 其他设备
      equip: function (data) {
        var nodeStyle = data.layoutDeviceStyle;
        let pointY = 0;
        let pointX = 0;
        if (data.layoutDevicePoint == 0) {
          pointY = 0;
          pointX = 0;
        } else{
          let layoutDevicePoint = data.layoutDevicePoint.split(",");
          pointX = layoutDevicePoint[0];
          pointY = layoutDevicePoint[1];
        }
        if (!nodeStyle || nodeStyle == "0") {
          return "";
        }
        return "<div data-type=\"equip\" keyVal=\"" + data.nodeId + "\" nodeRelId=\"" + data.nodeRelID + "\" style=\"top:" + pointY + "px;left:" + pointX + "px\"><div class=\"" + nodeStyle + "\"></div> <div>" + data.nodeNo + "</div></div>";
      },
      // 人员
      user: function (data) {
        var personLayout = data.personLayout || _defaultLayoutVal.Person;
        var pointX = personLayout.pointX;
        var pointY = personLayout.pointY;
        // 图标大小
        var uiWidth = 60;
        var uiHeight = 70;
        // 区域高度
        var AreaHeight = parseFloat($(self.container).css("height"));
        var AreaWidth = parseFloat($(self.container).css("width"));

        var userStatus = true;
        if (pointX == 0 && pointY == 0) {
          userStatus = false;
        }
        if (mcc_tools.defaultPoint.X > (AreaWidth / 2 - 60)) {
          mcc_tools.defaultPoint.X = -AreaWidth / 2 + 60;
          mcc_tools.defaultPoint.Y += uiHeight + 10;
        }
        // pointX = mcc_tools.defaultPoint.X;
        // pointY = mcc_tools.defaultPoint.Y;

        // 每项间隔位置
        mcc_tools.defaultPoint.X += uiWidth + 10;

        return "<div class=\"" + (userStatus ? "" : "noShow") + "\" data-type=\"user\" keyVal=\"" + data.pkID + "\" user=\"" + data.userID + "\" style=\"top:" + pointY + "px;left:" + pointX + "px;z-index:3\">" +
          "<div class=\"" + personLayout.style.replace("call", "") + "\"></div> " +
          "<div>" + data.userName + "</div></div>";
      }
    }
  }(),
  // 匹配人员的标示图片
  matchStyle: function (eType, objState, pItem) {
    var style = " ";
    switch (eType) {
      case "user":
        style = "layoutUser";
        for (const key in pItem.objectState) {
          if (pItem.objectState[key]) {
            style += " " + key;
          }
        }
        break;
      case "node":
        break;
    }

    return style;
  },
  // 人员状态标识
  personOS: function () {
    $(self.btnApply).fadeIn();
    return {
      add: function (person) {
        if (person) {
          person.os = "ADD_";
        }
      },
      edit: function (person) {
        if (person) {
          person.os = (person.os == "ADD_" ? person.os : "EDIT_");
        }
      },
      del: function (person) {
        if (person) {
          person.os = "DEL_";
        }
      }
    };
  },
  // 终端状态标识
  nodeOS: function () {
    $(self.btnApply).fadeIn();
    return {
      add: function (node) {
        if (node) {
          node.os = "ADD_";
        }
      },
      edit: function (node) {
        if (node) {
          node.os = (node.os == "ADD_" ? node.os : "EDIT_");
        }
      },
      del: function (node) {
        if (node) {
          node.os = "DEL_";
        }
      }
    };
  },
  // 定位起始位
  defaultPoint: {
    X: -600,
    Y: -300
  }
};

// 默认布局
const _defaultLayoutVal = {
  Node: {
    nodeLayout: {
    },
    positionLayout: {
    }
  },
  Person: {
  }
}

// 布局元素类型
const EleType = {
  // 终端
  NODE: 1,
  // 位置
  CHAIR: 2,
  // 人员
  USER: 3,
  // 设备
  EQUIP: 4
}
/** 人员数据模版
 *（与获取人员数据接口返回格式相同）
 */
const PersonData = {
  pkID: "0",
  userID: "0",
  userName: "",
  roleID: "3",
  nodeID: "0",
  isSign: "0",
  userSort: "0",
  // DeptID: 0,
  os: "INIT",
  personLayout: {
    style: "layoutUser",
    pointX: "0",
    pointY: "0"
  },
  objectState: {
    eSex: "0",
    eRole: "普通人员",
    eCall: "0"
  }
}
const _personData = {
  DefaultUserIcon: {
    IconPath: "/UploadFile/nodeLayout/PositionImg/person.png",
    IconPointX: "0",
    IconPointY: "0",
    IconWidth: "56",
    IconHeight: "56"
  },
  HaveShout: "0",
  nodeID: "0",
  NodeNo: "0",
  os: "INIT",
  PKID: "0",
  ParticipantsType: "4",
  RankMode: "HM",
  UserID: "0",
  UserName: "",
  UserSex: "0",
  UserSort: "99"
}
// 终端数据模版
const NodeData = {
  nodeID: "0",
  NodeIP: "",
  Mac: "",
  nodeLayout: {
    IconID: "",
    pointX: "",
    pointY: "",
    IconPath: "",
    IconWidth: "",
    IconHeight: ""
  },
  positionLayout: {
    IconID: "",
    pointX: "",
    pointY: "",
    IconPath: "",
    IconWidth: "",
    IconHeight: ""
  },
  NodeNo: "0",
  EQNo: "0",
  NodeStatus: "1",
  NodeType: "2",
  NodeTName: "",
  PermitStatus: "1",
  Sort: "0",
  PositionIconList: [
    {
      IconID: "",
      IconPath: "",
      RoleType: "",
      IconType: "",
      IconWidth: "",
      IconHeight: ""
    }
  ],
  os: "INIT"
}
const _nodeData = {
  CurrfID: "",
  EQNo: "",
  Mac: "",
  NodeIP: "",
  NodeLayoutIcon: {
    IconHeight: "",
    IconID: "",
    IconPath: "/UploadFile/nodeLayout/NodeImg/1478739336img.png",
    IconPointX: "",
    IconPointY: "",
    IconWidth: "",
    WholeSort: ""
  },
  NodeNo: "",
  NodeStatus: "1",
  NodeType: "",
  os: "INIT",
  PKID: "",
  PositionIconColl: [],
  PositionLayoutIcon: {
    IconHeight: "",
    IconID: "",
    IconPath: "/UploadFile/nodeLayout/PositionImg/1455681246img.png",
    IconPointX: "",
    IconPointY: "",
    IconWidth: "",
    WholeSort: ""
  },
  ProjectID: "",
  SignalType: "",
  Sort: "99",
  VgaPort: "",
  VgaPort2: "",
};
