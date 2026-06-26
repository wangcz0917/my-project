let _dmApi, _dmTool, _dmStore;

let minutes = (require("../main.js").default);

//语音识别界面的功能执行
var asrUi = {

    // 根据判断来进入无发言页面还是选择人员页面
    initialize: function () {
        $(".captionB>div").removeClass("showCon")
        if (false) {
            $(".noPresenter").addClass("showCon");
            // 加载无发言页面事件
            asrUi.noPresenterFun();
        } else {
            // 获取所有人员的信息 自己进入语音内容
            // $(".changesPresenter").addClass("showCon")
            if (minutes.bulletinStatus) {
                $(".briefReport").addClass("showCon");
            } else {
                $(".noPresenter").addClass("showCon");
            }

            // 加载选择人员页面事件
            // asrUi.changesPresenterFun();
            // 在进入页面后直接显示数据
            asrUi.shouCon();

        }

    },

    // 无发言页面事件
    noPresenterFun: function () {
        // 添加新段点击事件
        $(".noPresenterTB").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

        }))

        // 上一条点击事件
        $(".noPresenterBRP").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {

            e.stopPropagation();
            if (!minutes.isRedact) {

                //   if(!minutes.pitchChanges){
                $(".noPresenterTCItem.amend").find(".rightEditText").html(minutes.oldDiv)
                //   }

                // 清除原本的内容 
                minutes.sel = null;
                minutes.range = null;

                $(".noPresenterTCItemRBAud").find("audio").remove();
                $(".noPresenterTCItemRBAud").hide();
                $(".frequency").hide();

                $(".pitchOn").removeClass("pitchOn")
                $(".audioOn").removeClass("audioOn")

                var oldid = $(".noPresenterTCItem.amend").attr("data-id")


                var prev = $(".noPresenterTCItem.amend").prevAll(".noPresenterTCItem:not(.redact)")[0]
                $(".noPresenterTCItem.amend").removeClass("amend");
                // window.getSelection().empty()

                if (prev != undefined) {
                    $(prev).addClass("amend");
                } else {
                    if ($(".noPresenterTCItem.amend").length == 1) {
                        return false
                    } else {
                        $(".noPresenterT").scrollTop(0)
                        $($(".noPresenterTCItem:not(.redact)")[0]).addClass("amend")
                    }


                    // console.log("没有数据显示")
                    // _dmTool.tip.show("已无数据显示");
                }
                // $(".noPresenterTCItem.amend").removeClass("amend");
                // 取消文本选中



                var id = $(".noPresenterTCItem.amend").attr("data-id")

                minutes.oldDiv = $(".noPresenterTCItem.amend").find(".rightEditText").html()

                $(".noPresenterTCItem.amend").find(".rightEditText").html("编辑中")


                if (oldid != undefined) {
                    asrLogic.sendEditParagraphSocket({ paragraphId: oldid, editState: false })
                }
                asrLogic.sendEditParagraphSocket({ paragraphId: id, editState: true })

                asrUi.divPlace();

            }

        }))

        // 下一条点击事件
        $(".noPresenterBRN").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {

            e.stopPropagation();

            if (!minutes.isRedact) {
                // if(!minutes.pitchChanges){
                $(".noPresenterTCItem.amend").find(".rightEditText").html(minutes.oldDiv)
                // }

                // 清除原本的内容 
                minutes.sel = null;
                minutes.range = null;

                $(".noPresenterTCItemRBAud").find("audio").remove();
                $(".noPresenterTCItemRBAud").hide();
                $(".frequency").hide();

                $(".pitchOn").removeClass("pitchOn")
                $(".audioOn").removeClass("audioOn")

                // $(".noPresenterTCItemRBAud").hide();

                var oldid = $(".noPresenterTCItem.amend").attr("data-id")

                var next = $(".noPresenterTCItem.amend").nextAll(".noPresenterTCItem:not(.redact)")[0]
                $(".noPresenterTCItem.amend").removeClass("amend")
                // window.getSelection().empty()
                if (next != undefined) {

                    $(next).addClass("amend");
                } else {
                    // $(".noPresenterTCItem.amend").removeClass("amend")
                    // console.log("没有数据显示")
                    // _dmTool.tip.show("已无数据显示");
                    $(".noPresenterT").scrollTop(0)
                    $($(".noPresenterTCItem:not(.redact)")[0]).addClass("amend")
                }
                // $(".noPresenterTCItem.amend").removeClass("amend");
                // 取消文本选中
                // // window.getSelection().empty()
                // $(next).addClass("amend");

                var id = $(".noPresenterTCItem.amend").attr("data-id")

                minutes.oldDiv = $(".noPresenterTCItem.amend").find(".rightEditText").html()

                $(".noPresenterTCItem.amend").find(".rightEditText").html("编辑中")
                // if(!minutes.isRedact){
                if (oldid != undefined) {
                    asrLogic.sendEditParagraphSocket({ paragraphId: oldid, editState: false })
                }

                asrLogic.sendEditParagraphSocket({ paragraphId: id, editState: true })
                // }

                asrUi.divPlace();

            }

        }))

        // 人员筛选功能
        $(".noPresenterBLS").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            if ($(this).hasClass("select")) {
                $(this).removeClass("select")
                $(".noPresenterTP").hide();
            } else {
                $(this).addClass("select")
                $(".noPresenterTP").show();
                // 筛选人员的点击方法
                asrUi.screening()
            }
        }))

        // 议题筛选功能
        $(".noPresenterBLT").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            //  获取会议议题并且渲染
            asrUi.meetingTopic();

        }))

        // 点击筛选整体关闭筛选页面
        $(".noPresenterTP").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            $(".noPresenterTP").hide();
            $(".noPresenterBLS").removeClass("select")
        }))

        // 设置功能
        $(".noPresenterBLSE").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            $(".captionB>div").removeClass("showCon")
            $(".changesPresenter").addClass("showCon")
            // 加载选择人员页面事件
            asrUi.changesPresenterFun();
        }))

        // 屏蔽他人发言
        $(".shield").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            if ($(".examine1").hasClass("pitchOn1")) {
                $(".examine1").removeClass("pitchOn1")
                minutes.searchOpinionStatus = []
                // minutes.searchOpinionStatus.push(0)
                // minutes.searchOpinionStatus=0
            }
            // $(".examine1").removeClass("pitchOn1")
            if ($(this).hasClass("pitchOn1")) {
                $(this).removeClass("pitchOn1")
                // 获取录音的数据
                asrUi.getParagraphList(minutes.searchUserIds, function () {
                    // 滚动到最低部
                    asrUi.meetingRecordScrollBottom();
                });
            } else {
                $(this).addClass("pitchOn1")
                // 获取录音的数据
                asrUi.getParagraphList([_dmApi.user.id], function () {
                    // 滚动到最低部
                    asrUi.meetingRecordScrollBottom();
                });
            }

        }))

        // 左下角待批示按钮
        $(".examine1").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

            if ($(this).find("span span").html() == 0) {
                _dmTool.tip.show("当前无待批示的内容！");
                return false;
            }

            if ($(".shield").hasClass("pitchOn1")) {
                $(".shield").removeClass("pitchOn1")
                // 获取录音的数据
                // asrUi.getParagraphList(minutes.searchUserIds);

            }

            if ($(this).hasClass("pitchOn1")) {
                $(this).removeClass("pitchOn1")


                $(".noPresenterTLeft>div").removeClass("showCrew")
                $(".noPresenterTLeft>div[data-id=" + minutes.searchUserIds[0] + "]").addClass("showCrew")

                minutes.searchOpinionStatus = []
                // minutes.searchOpinionStatus.push(0)
                // minutes.searchOpinionStatus=0
                // 获取录音的数据
                asrUi.getParagraphList(minutes.searchUserIds, function () {
                    // 滚动到最低部
                    asrUi.meetingRecordScrollBottom();
                });

            } else {
                $(this).addClass("pitchOn1")

                if ($(".showCrew").attr("data-id") != _dmApi.user.id) {
                    // $(".noPresenterTLeft>div[data-id="+_dmApi.user.id+"]").click()
                    $(".noPresenterTLeft>div").removeClass("showCrew")
                    $(".noPresenterTLeft>div[data-id=" + _dmApi.user.id + "]").addClass("showCrew")
                }

                minutes.searchOpinionStatus = []
                minutes.searchOpinionStatus.push(minutes.opinionStatus.REVISE_DRAFT)
                // minutes.searchOpinionStatus=minutes.opinionStatus.REVISE_DRAFT
                // 获取录音的数据
                asrUi.getParagraphList([_dmApi.user.id], function () {
                    // 滚动到最低部
                    asrUi.meetingRecordScrollBottom();
                });

            }
        }))

        // 纪要导出
        $(".statement").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

            dmLogic.ExportMeetingMinutes();
        }));

        // 加段事件
        $(".noPresenterBLA").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {
            e.stopPropagation();
            var parents = $(".amend")

            if (minutes.range == null && $(".amend").length == 0) {
                asrUi.addItem("append", "", $(".noPresenterTC"))
            } else {
                if (minutes.range == null) {
                    asrUi.addItem("after", "", parents)
                } else {
                    if ($(minutes.range.commonAncestorContainer.parentNode).prevAll().length == 0 && minutes.range.startOffset == 0) {
                        asrUi.addItem("before", "", parents)
                    } else {
                        asrUi.addItem("after", "", parents)
                    }
                }
            }
        }))

        // 点击删除
        $(".noPresenterBLC").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

            if ($(".noPresenterTCItem.amend").length == 0) {
                // console.log("请选择需要删除的内容！")
                _dmTool.tip.show("请选择需要删除的内容！");
            } else {

                var txtStr = "";
                txtStr += "<li class='i18n QX' data='QUXIAO'>取消</li>"
                txtStr += "<li class='i18n L1' data='QR'>确认</li>"

                dm.openBox("您确认要删除内容？", txtStr, "NQRYZXHCX");

                $(".QX").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                    dm.closeBox()
                }))

                var id = $(".noPresenterTCItem.amend").attr("data-id")

                $(".L1").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                    _dmApi.GetBusData().SetDeleteParagraph({ paragraphId: id }, function (result) {
                        if (result.code == 0) {
                            // 获取录音的数据
                            asrUi.getParagraphList(minutes.searchUserIds);

                            // 发送删除的内容
                            asrLogic.changesDeleteSocket({ nowUser: _dmApi.user.id, paragraphId: id })

                            dm.closeBox()
                        }
                    })
                }))
            }
        }));

        // 点击换段
        $(".noPresenterBLH").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            var tit = "";
            var tit1 = "";
            var tit2 = ""

            if (minutes.range == null) {
                // console.log("无选中内容！")
                _dmTool.tip.show("无选中内容！");
                return false;
            }

            //  焦点所处的内容
            var data = minutes.range.startContainer.data
            // 当前被分割的元素  开头
            var parentStart = $(minutes.range.startContainer.parentNode);

            // 当前被分割的元素的id  开头
            var parentStartId = parentStart.attr("data-spanid");
            // 当前被分割的元素的id  结尾
            var parentEndId = $(minutes.range.endContainer.parentNode).attr("data-spanid");


            // 被分割元素的id
            var id = parentStart.attr("data-spanId")
            var nextId = parentStart.next().attr("data-spanId");

            // 当前人员的id
            var userId = parentStart.parents(".noPresenterTCItemRBCon").attr("data-userId");
            // 父元素
            var parent = parentStart.parent();
            // 当前的内容模块页面
            var parentsId = parentStart.parents(".noPresenterTCItem").attr("data-id");
            // 当前分割元素下的兄弟元素
            var nextAll = parentStart.nextAll()

            // 传给后台的数据
            var sentenceIds = [];

            $(".noPresenterTCItemRBCon span.pitchOn").each(function (index, item) {
                sentenceIds.push($(item).attr("data-spanid"))
            })

            _dmApi.GetBusData().SetSwapParagraph({
                paragraphId: parentsId,
                userId: userId,
                sentenceIds: sentenceIds
            }, function (result) {
                if (result.code == 0) {
                    // 获取录音的数据
                    asrUi.getParagraphList(minutes.searchUserIds, function () {
                        $(".noPresenterTCItem").each(function (index, item) {
                            if ($(item).attr("data-id") == parentsId) {
                                var dataCon = $(item)[0].outerHTML + $(item).next()[0].outerHTML
                                asrLogic.changesSwitchSocket({
                                    nowUser: _dmApi.user.id,
                                    prevId: parentsId,
                                    dataCon: dataCon
                                })
                            }
                        })
                    });
                } else {
                    _dmTool.tip.show(result.msg);
                }
            })

        }))


        // 设置发言
        $(".setSpeak").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            // console.log("设置发言")

            _dmTool.alertBox.show({
                type: "info",
                txt: "确认切换发言人员！",
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "default",
                    fun: function () {
                        var userId = $(".noPresenterTLeft>div.showCrew").attr("data-id")
                        // 通知讯飞X1服务器改变当前 通知当前设备保存信息
                        var pamas = {}
                        pamas.userId = userId

                        minutes.send.changesSpeak(pamas)
                    }
                }],
                isClose: true
            });

        }))

    },

    // 选择人员页面事件
    changesPresenterFun: function () {
        // 操作人员点击方法
        asrUi.operating();
    },

    // 渲染筛选人员页面的人员内容 type 1为已经全选内容 2为都未选功能  tit 为在标题上显示的文字数据
    applyFiltrate: function (type, tit) {
        var str = '';
        for (var i = 0; i < minutes.attendUsers.length; i++) {
            // if(type==1){
            //     // for(var j=0;j<minutes.searchUserIds.length;j++){
            //     //     if(minutes.searchUserIds[j]==minutes.pitchUsers[i].id){

            //     //     }
            //     // }
            //     str +='<div data-userId="'+minutes.pitchUsers[i].id+'" class="noPresenterTPItem active">'
            // }else{
            str += '<div data- data-userId="' + minutes.attendUsers[i].id + '" class="noPresenterTPItem">'
            // }
            str += ' <div></div>'
            str += ' <span>' + minutes.attendUsers[i].nickname + '</span>'
            str += '</div>'
        }
        $(".noPresenterTPCon").html(str)

        if (type == 1) {
            // 默认选中效果
            $(".noPresenterTPItem").each(function (index, item) {
                for (var i = 0; i < minutes.searchUserIds.length; i++) {
                    if ($(item).attr("data-userId") == minutes.searchUserIds[i]) {
                        $(item).addClass("active")
                    }
                }
            })

            var num = minutes.attendUsers.concat(minutes.pitchUsers).filter(function (v, i, arr) {
                return arr.indexOf(v) === arr.lastIndexOf(v);
            });

        }

        // 标题的数据渲染内容文字
        $(".noPresenterTPTit span").html(tit)
    },

    // 筛选人员的点击方法   可获取数据渲染页面
    meetingTopic: function () {

        $(".noPresenterTPTit span").html("请筛选议题")
        $(".noPresenterTP").show();
        var str = "";
        var classType;

        // 获取段落的iD
        _dmApi.GetBusData().GetTopicListArray(true, function (that, result) {
            // if (result.code == 0) {
            // 清空 当前选中议题的id 和获取段落的数据
            // minutes.searchTopicIds = []
            minutes.topicData = result
            // for (var i = 0; i < result.length; i++) {
            //     minutes.searchTopicIds.push(result[i].pkid)
            // }

            for (var i = 0; i < minutes.topicData.length; i++) {
                if (minutes.topicData[i].tStatus == dmData.meetingTopicStatus.regular || minutes.topicData[i].tStatus == dmData.meetingTopicStatus.normal) {
                    classType = "classType1"
                } else if (minutes.topicData[i].tStatus == dmData.meetingTopicStatus.over || minutes.topicData[i].tStatus == dmData.meetingTopicStatus.deleted) {
                    classType = "classType2"
                } else {
                    classType = "classType3"
                }

                str += '<div class="meetTopic ' + classType + '" data-pkid="' + minutes.topicData[i].pkid + '" data-tStatus="' + minutes.topicData[i].tStatus + '"><span>' + minutes.topicData[i].title + '</span><div class="meetTopicImg"></div></div>'
            }

            $(".noPresenterTPCon").html(str)

            for (var i = 0; i < minutes.searchTopicIds.length; i++) {
                $(".noPresenterTPCon .meetTopic").each(function (index, item) {
                    if ($(item).attr("data-pkid") == minutes.searchTopicIds[i]) {
                        $(item).addClass("active")
                    }
                })
            }

            $(".meetTopic").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {
                e.stopPropagation()
                minutes.searchTopicIds = []
                if ($(this).hasClass("active")) {
                    $(this).removeClass("active")
                } else {
                    $(this).addClass("active")
                }

                $(".meetTopic").each(function (index, item) {
                    if ($(item).hasClass("active")) {
                        minutes.searchTopicIds.push($(item).attr("data-pkid"))
                    }
                });

                // 获取录音的数据
                asrUi.getParagraphList(minutes.searchUserIds, function () {
                    // 滚动到最低部
                    asrUi.meetingRecordScrollBottom();
                });

            }));

        })

    },

    // 筛选人员的点击方法   可获取数据渲染页面
    screening: function () {

        asrUi.applyFiltrate(1, "请选择需要显示的人员");

        // 点击人员选择内容
        $(".noPresenterTPItem").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {
            e.stopPropagation()
            var userIds = []
            if ($(this).hasClass("active")) {
                $(this).removeClass("active")
            } else {
                $(this).addClass("active")
            }

            $(".noPresenterTPItem.active").each(function (index, item) {
                userIds.push($(item).attr("data-userId"))
            })

            minutes.searchUserIds = userIds
            // 获取录音的数据
            asrUi.getParagraphList(userIds, function () {
                // 滚动到最低部
                asrUi.meetingRecordScrollBottom();
            });

        }))
    },

    // 筛选人员的点击方法  可获取数据渲染页面
    operating: function () {
        // 渲染所有操作人员
        var str = ""
        for (var i = 0; i < minutes.attendUsers.length; i++) {
            str += '<div class="changesPresenterTCItem active" data-id="' + minutes.attendUsers[i].id + '">'
            str += ' <div class="changesPresenterTCItemI"></div>'
            str += ' <sapn class="changesPresenterTCItemT">' + minutes.attendUsers[i].nickname + '</sapn>'
            str += '</div>'
        }

        $(".changesPresenterTC").html(str)

        // 单个人员点击
        $(".changesPresenterTCItem").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            if ($(this).hasClass("active")) {
                $(this).removeClass("active")
            } else {
                $(this).addClass("active")
            }

            if ($(".changesPresenterTCItem.active").length == $(".changesPresenterTCItem:not('.pointer')").length) {
                $(".changesPresenterBS").addClass("active")
            } else {
                $(".changesPresenterBS").removeClass("active")
            }
        }))

        // 全选点击效果
        $(".changesPresenterBS").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            if ($(this).hasClass("active")) {
                $(this).removeClass("active")
                $(".changesPresenterTCItem:not('.pointer')").removeClass("active")
            } else {
                $(this).addClass("active")
                $(".changesPresenterTCItem:not('.pointer')").addClass("active")
            }
        }))

        // 下一步点击事件
        $(".changesPresenterBN").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            // 清空选中的数据
            minutes.pitchUsers = [];
            if ($(".changesPresenterTCItem.active").length != 0) {
                $(".changesPresenterTCItem.active").each(function (index, item) {
                    for (var i = 0; i < minutes.attendUsers.length; i++) {
                        if ($(item).attr("data-id") == minutes.attendUsers[i].id) {
                            minutes.pitchUsers.push(minutes.attendUsers[i])
                        }
                    }

                })

                $(".captionB>div").removeClass("showCon")
                $(".noPresenter").addClass("showCon");

                var userIds = []
                for (var i = 0; i < minutes.pitchUsers.length; i++) {
                    userIds.push(minutes.pitchUsers[i].id)
                }

                minutes.searchUserIds = userIds
                // 获取录音的数据
                asrUi.getParagraphList(userIds);


            } else {
                // console.log("选择操作的人员！")
            }

        }))
    },

    // 在进入页面后直接显示数据
    shouCon: function () {
        var str = ""
        minutes.pitchUsers = [];
        for (var i = 0; i < minutes.attendUsers.length; i++) {
            // if(minutes.attendUsers[i].permissionIdentities.length!=0 /* TODO 注释掉以便于所有人查看 && minutes.attendUsers[i].permissionIdentities[0]==dmData.rolePermissionIdentify.standing*/){
            minutes.pitchUsers.push(minutes.attendUsers[i])
            if(dmMethod.asrInfo.isSpeak==minutes.attendUsers[i].id){
                str += '<div class="statement1" data-topicUserId="' + minutes.attendUsers[i].topicUserId + '" data-id="' + minutes.attendUsers[i].id + '"><div class="userHead"></div><span>' + minutes.attendUsers[i].nickname + '</span></div>'
            }else{
                str += '<div data-topicUserId="' + minutes.attendUsers[i].topicUserId + '" data-id="' + minutes.attendUsers[i].id + '"><div class="userHead"></div><span>' + minutes.attendUsers[i].nickname + '</span></div>'
            }
         
            // }

        }

        $(".noPresenterTLeft").html(str)

        var userIds = []

        // 选中当前人员的内容并且置顶 dmLogic.isStandingRole()
        if (true) {
            $(".noPresenterTLeft>div[data-id=" + _dmApi.user.id + "]").addClass("showCrew")
            $(".noPresenterTLeft").prepend($(".noPresenterTLeft>div[data-id=" + _dmApi.user.id + "]"))
        } else {
            $($(".noPresenterTLeft>div")[0]).addClass("showCrew")
        }

        // 委员退出后在进入重新渲染发言人员
        // if(minutes.makeStatement.length!=0){
        //     for(var i=0;i<minutes.makeStatement.length;i++){
        //         $(".noPresenterTLeft>div[data-topicUserId="+minutes.makeStatement[i]+"]").addClass("statement1")
        //         if(i==minutes.makeStatement.length-1){
        //             $(".noPresenterTLeft").prepend($(".noPresenterTLeft>div[data-topicUserId="+minutes.makeStatement[i]+"]"))
        //         }
        //     }
        // }


        // for (var i = 0; i < minutes.pitchUsers.length; i++) {
        // dmLogic.isStandingRole() 
        if (true) {
            userIds.push(_dmApi.user.id)
        } else {
            userIds.push(minutes.pitchUsers[0].id)
        }
        // }

        minutes.searchUserIds = userIds

        // // 右侧人员选择功能
        asrUi.personnelSelection()


        // 获取段落的iD
        // _dmApi.GetBusData().GetTopicListArray(true,function (that,result) {
        // if (result.code == 0) {
        // 清空 当前选中议题的id 和获取段落的数据
        minutes.searchTopicIds = []
        minutes.topicData = _dmStore.meeting.nowmeeting.topics
        for (var i = 0; i < _dmStore.meeting.nowmeeting.topics.length; i++) {
            minutes.searchTopicIds.push(_dmStore.meeting.nowmeeting.topics[i].id)
        }
        // }
        // 获取录音的数据
        asrUi.getParagraphList(userIds, function () {
            // 滚动到最低部
            asrUi.meetingRecordScrollBottom();

        });

        // })

        // 是否显示添加数据框 以及事件的赋予
        asrUi.showAddBox();
    },

    // 是否显示添加数据框 以及事件的赋予
    showAddBox: function () {
        if (minutes.voiceMeeting == "false") {
            $(".noPresenterTAdd").show()

            $(".noPresenterTAdd .noPresenterTAddB").unbind();

            $(".noPresenterTAdd .noPresenterTAddB").focus(function () {

                $(".noPresenterTAdd .noPresenterTAddB").html("")
                $(".noPresenterTAdd .noPresenterTAddB").removeClass("fontColor")
            })

            $(".noPresenterTAdd .noPresenterTAddB").unbind("click").bind("click", $.debounce(dm.clickDelay, function (e) {
                // 调用键盘
                // wiOpenOSK();
                e.stopPropagation()
            }))

            $(".noPresenterTAdd .noPresenterTAddB").blur(function (e) {
                // 关闭键盘
                // wiCloseOSK();
                e.stopPropagation()
                if ($(".noPresenterTAdd .noPresenterTAddB").html() == "请输入您要发送的内容" || $(".noPresenterTAdd .noPresenterTAddB").html() == "") {
                    $(".noPresenterTAdd .noPresenterTAddB").addClass("fontColor")
                    $(".noPresenterTAdd .noPresenterTAddB").html("请输入您要发送的内容")
                    return false
                }

                var prevId = null
                var userId = $(".noPresenterTLeft .showCrew").attr("data-id")
                var titCon = $(".noPresenterTAdd .noPresenterTAddB").html()
                _dmApi.addParagraphFun({
                    meetingId: _dmStore.meeting.nowmeeting.id,
                    preParagraphId: prevId,
                    userId: userId,
                    text: titCon
                }, function (result) {
                    $(".noPresenterTAdd .noPresenterTAddB").addClass("fontColor")
                    $(".noPresenterTAdd .noPresenterTAddB").html("请输入您要发送的内容")
                    asrUi.getParagraphList(minutes.searchUserIds)

                })
            })

            $(".noPresenterTAdd .noPresenterTAddBtn").unbind().bind("click", $.debounce(dm.clickDelay, function () {
                // console.log($(this).html())
                if ($(".noPresenterTAdd .noPresenterTAddB").html() == "请输入您要发送的内容" || $(".noPresenterTAdd .noPresenterTAddB").html() == "") {
                    _dmTool.tip.show("发送的内容不能为空！");
                    $(".noPresenterTAdd .noPresenterTAddB").addClass("fontColor")
                    $(".noPresenterTAdd .noPresenterTAddB").html("请输入您要发送的内容")
                    return false
                }

                var prevId = null
                var userId = $(".noPresenterTLeft .showCrew").attr("data-id")
                var titCon = $(".noPresenterTAdd .noPresenterTAddB").html()
                _dmApi.addParagraphFun({
                    meetingId: _dmStore.meeting.nowmeeting.id,
                    preParagraphId: prevId,
                    userId: userId,
                    text: titCon
                }, function (result) {
                    $(".noPresenterTAdd .noPresenterTAddB").addClass("fontColor")
                    $(".noPresenterTAdd .noPresenterTAddB").html("请输入您要发送的内容")
                    asrUi.getParagraphList(minutes.searchUserIds)

                })
            }))
        }

    },

    // 获取录音的数据
    getParagraphList: function (userIds, callback) {

        // 获取数据渲染待批示的数量
        // asrUi.getInstructions();

        minutes.newgetBlurId = null;
        var params = {
            meetingId: _dmStore.meeting.nowmeeting.id,
            userIds: userIds,
            topicIds: minutes.searchTopicIds,
            opinionStatus: minutes.searchOpinionStatus
        }
        _dmApi.paragraphListFun(params, function (result) {
            if (result.code == 0) {
                // var data=[{"voiceUrl":"","voiceSentences":[{"beginTimestamp":0,"histories":[],"id":2,"text":"sdsdf","endTimestamp":0,"mark":""}],"createTime":"2022-04-25 11:01:16","commentUrl":"","finished":true,"id":2,"opinionStatus":1,"user":{"phone":"","nickname":"李清照","avatarPath":"","rank":"","company":"","id":445},"meetingTopic":{"topicStatus":2,"topicId":5243,"topicTitle":"门牌议题测试1111"}},{"voiceUrl":"","voiceSentences":[{"beginTimestamp":0,"histories":[],"id":1,"text":"sdfsd","endTimestamp":0,"mark":""}],"createTime":"2022-04-25 11:01:14","commentUrl":"","finished":true,"id":1,"opinionStatus":1,"user":{"phone":"","nickname":"李清照","avatarPath":"","rank":"","company":"","id":445},"meetingTopic":{"topicStatus":2,"topicId":5243,"topicTitle":"门牌议题测试1111"}}]
                asrUi.meetingRecordScrollBottom();

                // 加载无发言页面事件
                asrUi.noPresenterFun();
                // 显示设置按钮
                $(".noPresenterBLSE").css("display", "flex");

                // asrUi.pageRendering(result.data)
                // 渲染录音页面点击事件
                asrUi.applyRecord(result.data, function () {
                    if (callback) {
                        callback();
                    }
                })

            } else {
                var num = [];
                asrUi.applyRecord(num, function () {
                    if (callback) {
                        callback();
                    }
                })
            }
        })

    },


    // 常委身份页面渲染
    standingStatus: function (data, callback) {
        // 渲染获取的内容的数据
        var str = ''
        if (data.length == 0) {
            asrUi.noDataShow()
        } else {
            // console.log(data)
            // var data=data.reverse()
            // console.log(data)
            for (var i = 0; i < data.length; i++) {

                str += '<div class="noPresenterTCItem" data-id="' + data[i].id + '" data-userId="' + data[i].user.id + '">'
                str += ' <div class="noPresenterTCItemL">'
                str += '     <div class="noPresenterTCItemLI" data-userId="' + data[i].user.id + '"></div>'
                str += '     <div class="noPresenterTCItemLN">' + data[i].user.nickname + '<span></span></div>'
                str += ' </div>'
                str += ' <div class="noPresenterTCItemR">'
                str += '     <div class="noPresenterTCItemRT"></div>'
                str += '     <div class="noPresenterTCItemRB">'
                str += '         <div class="noPresenterTCItemRBTIt">'
                str += '             <div class="noPresenterTCItemRBTItL">'
                str += '                 <span class="time">' + data[i].createTime + '</span>'

                // TODO  只有特殊版本才需要批示 只有委员本人才会有批示显示
                /*           if(data[i].user.id==_dmApi.user.id){
                               if (data[i].opinionStatus == minutes.opinionStatus.FIRST_DRAFT) {
           
                                   //如果批示图片存在
                                   if(data[i].commentUrl){
                                       str += '<span class="typeP apply">已批示</span>'
                                       str += '<span class="typeP examine view_comment" data-commentUrl="'+data[i].commentUrl+'">查看批示</span>'
                                   }
           
                               } else if (data[i].opinionStatus == minutes.opinionStatus.REVISE_DRAFT) {
                                   str += '<span class="typeP written wait_comment">待批示</span>'
           
                               } else {
                                   str += '<span class="typeP signature">已签字</span>'
                               }
                           }*/



                // str +='                     <span class="compile">编辑内容</span>'

                str += '             </div>'

                str += '             <div class="noPresenterTCItemRBTItR">'
                // str +='                 <div></div>'
                // str +='                 <span class="rightEditText" data-editUserId="'+data[i].id+'">'+asrUi.getMaxTime(data[i].id,data[i].voiceSentences)+'</span>'
                // if (minutes.bulletinStatus) {

                // } else {
                //     str += asrUi.getMaxTime(data[i].id, data[i].voiceSentences)
                // }

                str += '             </div>'

                str += '         </div>'


                // if (minutes.bulletinStatus) {
                str += '         <div contenteditable="false" class="noPresenterTCItemRBCon" data-userId="' + data[i].user.id + '" >'
                // } else {
                //     str += '         <div contenteditable="true" class="noPresenterTCItemRBCon" data-userId="' + data[i].user.id + '" >'
                // }

                if (data[i].voiceSentences.length != 0) {
                    for (var j = 0; j < data[i].voiceSentences.length; j++) {
                        str += '<span data-spanId="' + data[i].voiceSentences[j].id + '" data-mark="' + data[i].voiceSentences[j].mark + '" data-begin="' + data[i].voiceSentences[j].beginTimestamp + '" data-end="' + data[i].voiceSentences[j].endTimestamp + '">' + data[i].voiceSentences[j].text.replaceAll(" ", "&nbsp;") + '</span>'
                    }
                }


                // if(str=="" || str==undefined){
                //     // str +='          <div class="bgholder">请输入内容</div>'
                //     str +='         <div contenteditable="true" class="noPresenterTCItemRBCon" data-id="5" >'
                // }else{
                //     str +='         <div contenteditable="true" class="noPresenterTCItemRBCon" data-id="5">'
                //     str +=              str
                // }

                str += '         </div>'
                str += '         <div class="noPresenterTCItemRBAud">'
                // str +='             <audio controls="controls" controlsList="nodownload" oncontextmenu="return false">'
                // str +='                 <source src="'+data[i].voiceUrl+'" type="audio/mpeg" />'
                // str +='             </audio>'
                str += '         </div>'
                // if (data[i].voiceUrl != "") {
                //     str += '                 <span class="frequency" data-aduioUrl="' + data[i].voiceUrl + '">'
                //     str += '                     <img src="images/video.png" alt="">'
                //     str += '                     <div>播放音频</div>'
                //     str += '                 </span>'
                // }
                if (data[i].opinionStatus == minutes.opinionStatus.REVISE_DRAFT && data[i].user.id == _dmApi.user.id) {
                    str += '<span class="beginWritten">开始批示</span>'
                }


                if (data[i].opinionStatus == minutes.opinionStatus.FINAL_DRAFT) {
                    str += '<div class="signature1">' + data[i].user.nickname + '已签字</div>'
                }


                str += '     </div>'
                str += ' </div>'
                str += '</div>'

            }

            $(".noPresenterTC").html(str);
        }


        if (callback) {
            callback();
        }

    },

    // 书记员身份页面渲染
    secretaryStatus: function (data, callback) {
        // 渲染获取的内容的数据
        var str = ''
        if (data.length == 0) {
            asrUi.noDataShow()
        } else {
            for (var i = 0; i < data.length; i++) {
                // console.log(data)
                if (data[i].opinionStatus == minutes.opinionStatus.REVISE_DRAFT || data[i].opinionStatus == minutes.opinionStatus.FINAL_DRAFT) {
                    str += '<div class="noPresenterTCItem prohibit" data-id="' + data[i].id + '" data-userId="' + data[i].user.id + '">'
                } else {
                    str += '<div class="noPresenterTCItem" data-id="' + data[i].id + '" data-userId="' + data[i].user.id + '">'
                }

                str += ' <div class="noPresenterTCItemL">'
                str += '     <div class="noPresenterTCItemLI" data-userId="' + data[i].user.id + '"></div>'
                str += '     <div class="noPresenterTCItemLN">' + data[i].user.nickname + '<span></span></div>'
                str += '     <div class="noPresenterTCItemLG" data-userId="' + data[i].user.id + '"><span></span>更换</div>'
                str += ' </div>'
                str += ' <div class="noPresenterTCItemR">'
                str += '     <div class="noPresenterTCItemRT"></div>'
                str += '     <div class="noPresenterTCItemRB">'
                str += '         <div class="noPresenterTCItemRBTIt">'
                str += '             <div class="noPresenterTCItemRBTItL">'
                str += '                 <span class="time">' + data[i].createTime + '</span>'

                /*
                                if (data[i].opinionStatus == minutes.opinionStatus.FIRST_DRAFT) {
                                    str += '<span class="typeP apply apply_comment">申请批示</span>'
                
                                    //如果批示图片存在
                                    if(data[i].commentUrl){
                                        str += '<span class="typeP examine view_comment" data-commentUrl="'+data[i].commentUrl+'">查看批示</span>'
                                    }
                
                                } else if (data[i].opinionStatus == minutes.opinionStatus.REVISE_DRAFT) {
                                    str += '<span class="typeP written">待批示</span>'
                                } else {
                                    str += '<span class="typeP signature">已签字</span>'
                                }*/

                str += '             </div>'
                str += '             <div class="noPresenterTCItemRBTItR">'
                str += asrUi.getMaxTime(data[i].id, data[i].voiceSentences)
                str += '             </div>'
                str += '         </div>'
                str += '         <div contenteditable="true" class="noPresenterTCItemRBCon" data-userId="' + data[i].user.id + '" >'

                if (data[i].voiceSentences.length != 0) {
                    for (var j = 0; j < data[i].voiceSentences.length; j++) {
                        if (data[i].voiceSentences[j].text == "" && data[i].voiceSentences.length == 1) {
                            str += '<span data-spanId="' + data[i].voiceSentences[j].id + '" data-mark="' + data[i].voiceSentences[j].mark + '" data-begin="' + data[i].voiceSentences[j].beginTimestamp + '" data-end="' + data[i].voiceSentences[j].endTimestamp + '">' + data[i].voiceSentences[j].text.replaceAll(" ", "&nbsp;") + '</span>'
                        } else {
                            str += '<span data-spanId="' + data[i].voiceSentences[j].id + '" data-mark="' + data[i].voiceSentences[j].mark + '" data-begin="' + data[i].voiceSentences[j].beginTimestamp + '" data-end="' + data[i].voiceSentences[j].endTimestamp + '">' + data[i].voiceSentences[j].text.replaceAll(" ", "&nbsp;") + '</span>'
                        }

                    }
                }

                str += '         </div>'
                str += '         <div class="noPresenterTCItemRBAud">'
                str += '         </div>'

                if (data[i].voiceUrl != "") {
                    str += '                 <span class="frequency" data-aduioUrl="' + data[i].voiceUrl + '">'
                    // str += '                     <img src="images/asr/video.png" alt="">'
                    str += '                         <div class="frequencyImg"></div>'
                    str += '                     <div>播放音频</div>'
                    str += '                 </span>'
                }

                if (data[i].opinionStatus == minutes.opinionStatus.FINAL_DRAFT) {
                    str += '<div class="signature1">' + data[i].user.nickname + '已签字</div>'
                }

                str += '     </div>'
                str += ' </div>'
                str += '</div>'

            }

            $(".noPresenterTC").html(str);
        }


        if (callback) {
            callback();
        }
    },

    // 简报身份页面渲染
    bulletinStatus: function (data, callback) {
        // 渲染获取的内容的数据
        var str = ''

        if (data.length == 0) {
            asrUi.noDataShow()
        } else {
            for (var i = 0; i < data.length; i++) {
                if (data[i].opinionStatus == minutes.opinionStatus.FINAL_DRAFT) {


                    str += '<div class="noPresenterTCItem" data-id="' + data[i].id + '">'
                    str += ' <div class="noPresenterTCItemL">'
                    str += '     <div class="noPresenterTCItemLI" data-userId="' + data[i].user.id + '"></div>'
                    str += '     <div class="noPresenterTCItemLN">' + data[i].user.nickname + '<span></span></div>'
                    str += ' </div>'
                    str += ' <div class="noPresenterTCItemR">'
                    str += '     <div class="noPresenterTCItemRT"></div>'
                    str += '     <div class="noPresenterTCItemRB">'
                    str += '         <div class="noPresenterTCItemRBTIt">'
                    str += '             <div class="noPresenterTCItemRBTItL">'
                    str += '                 <span class="time">' + data[i].createTime + '</span>'
                    str += '             </div>'
                    str += '             <div class="noPresenterTCItemRBTItR">'
                    str += '             </div>'
                    str += '         </div>'
                    str += '         <div contenteditable="false" class="noPresenterTCItemRBCon" data-userId="' + data[i].user.id + '" >'
                    if (data[i].voiceSentences.length != 0) {
                        for (var j = 0; j < data[i].voiceSentences.length; j++) {
                            str += '<span data-spanId="' + data[i].voiceSentences[j].id + '" data-mark="' + data[i].voiceSentences[j].mark + '" data-begin="' + data[i].voiceSentences[j].beginTimestamp + '" data-end="' + data[i].voiceSentences[j].endTimestamp + '">' + data[i].voiceSentences[j].text.replaceAll(" ", "&nbsp;") + '</span>'
                        }
                    }

                    str += '         </div>'
                    str += '         <div class="noPresenterTCItemRBAud">'
                    str += '         </div>'

                    if (data[i].opinionStatus == minutes.opinionStatus.FINAL_DRAFT) {
                        str += '<div class="signature1">' + data[i].user.nickname + '已签字</div>'
                    }

                    str += '     </div>'
                    str += ' </div>'
                    str += '</div>'
                }
            }

            $(".noPresenterTC").html(str);

        }


        if (callback) {
            callback();
        }
    },

    // 渲染录音内容  可获取数据渲染页面  以及内容的点击事件的绑定
    applyRecord: function (data, callback) {

        if ($(".noPresenterTCItem.amend").length != 0) {
            asrLogic.sendEditParagraphSocket({ paragraphId: $(".noPresenterTCItem.amend").attr("data-id"), editState: false })
        }

        // 是否有以及编辑的内容
        minutes.isRedact = false;


        if (data != undefined) {

            // if(data.length==0){
            //     //当列表无数据时的内容显示
            //     asrUi.noDataShow()
            //     // return false
            // }

            //书记员 dmLogic.hasPermission(dmData.rolePermissionIdentify.secretary)
            if (true) {

                asrUi.secretaryStatus(data, function () {
                    if (callback) {

                        // 发送信息获取当前正在编辑的人员
                        // asrLogic.changesRedactSocket({nowUser: _dmApi.user.id})
                        // 加载点击事件
                        asrUi.btnFun()
                        // 加载焦点等触发事件
                        asrUi.blur();
                        $(".noPresenterB>div").css({ "opacity": "1" })
                        $(".noPresenterBL").css({ "pointer-events": "none", "opacity": "0" })
                        $(".shield,.examine1,.statement,.noPresenterBR .noPresenterBLT").hide();

                        // 判断是否为X1 以及当前人员为主持人
                        if (_dmStore.user.isHost && minutes.voiceMeeting == "X1") {
                            $(".setSpeak").show()
                        } else {
                            $(".setSpeak").hide()
                        }

                        callback();
                    }
                });

                // 点击关闭按钮
                $(".captionTRClose").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

                    // // 当前页面标识
                    // var thisPageName = dm.uiPageUrl[dm.uiPageUrl.length - 1].nickname;
                    // // 判断当前页面是否在首页
                    // if (thisPageName === "HOME") {
                    //     // 通知客户端在首页页面
                    //     ispagehome(true);
                    // }
                    // //关闭客户端
                    // // wiCloseApp();
                    // $(".mian").hide();
                    // //顶部菜单重复置顶
                    // wiShowBar();
                    // 返回首页
                    dm.backPageFun();

                }))

                // 点击最小化按钮
                $(".captionTRShrink").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                    //最小化客户端
                    wiMinApp();
                    //顶部菜单重复置顶
                    wiShowBar();
                }));



            }
            //简报员
            else if (dmLogic.hasPermission(dmData.rolePermissionIdentify.briefing)) {
                asrUi.bulletinStatus(data, function () {

                    if (callback) {
                        callback();
                        $(".noPresenterB>div").css({ "opacity": "1" })
                        $(".noPresenterBL").css({ "pointer-events": "none", "opacity": "0" })
                        $(".shield,.examine1,.noPresenterBRP,.noPresenterBRN").hide()
                        // 判断是否为X1 以及当前人员为主持人
                        if (_dmStore.user.isHost && minutes.voiceMeeting == "X1") {
                            $(".setSpeak").show()
                        } else {
                            $(".setSpeak").hide()
                        }

                    }

                });

                // 点击关闭按钮
                $(".captionTRClose").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                    // 当前页面标识
                    var thisPageName = dm.uiPageUrl[dm.uiPageUrl.length - 1].nickname;
                    // 判断当前页面是否在首页
                    if (thisPageName === "HOME") {
                        // 通知客户端在首页页面
                        ispagehome(true);
                    }
                    //顶部菜单重复置顶
                    wiShowBar();
                    //关闭客户端
                    // wiCloseApp();
                }))

                // 点击最小化按钮
                $(".captionTRShrink").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                    //最小化客户端
                    wiMinApp();
                }));
            }
            //委员
            else {
                asrUi.standingStatus(data, function () {
                    if (callback) {
                        callback();
                        $(".noPresenterB>div").css({ "opacity": "1" })
                        $(".noPresenterBL").css({ "pointer-events": "none", "opacity": "0" })
                        $(".noPresenterBRP,.noPresenterBRN,.statement ,.noPresenterBLT,.shield").hide()
                        // 判断是否为X1 以及当前人员为主持人
                        if (_dmStore.user.isHost && minutes.voiceMeeting == "X1") {
                            $(".setSpeak").show()
                        } else {
                            $(".setSpeak").hide()
                        }

                    }
                });

                // 委员隐藏最小化按钮
                $(".captionTRShrink").hide()

                // 点击关闭按钮
                $(".captionTRClose").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                    // 当前页面标识
                    var thisPageName = dm.uiPageUrl[dm.uiPageUrl.length - 1].nickname;
                    // 判断当前页面是否在首页
                    if (thisPageName === "HOME") {
                        // 通知客户端在首页页面
                        ispagehome(true);
                    }
                    $(".mian").hide();
                }))

            }
        }
        if ($(".noPresenterTC .noPresenterTCItem").length != 0) {
            // $(".noPresenterTC .noPresenterTCItem:last").outerHeight(true)
            var height = $(".noPresenterT").height() - $(".noPresenterTC .noPresenterTCItem:last-child").outerHeight(true) + 40
            var width = $(".noPresenterTC .noPresenterTCItem:last-child").outerWidth(true)
            $(".noPresenterTC").append("<div style='height:" + Math.abs(height) + "px;width:" + width + "px'></div>")
        }


        // 页面有新内容添加要加载的其中的状态属性按钮
        asrUi.state()

    },

    //当列表无数据时的内容显示
    noDataShow: function () {
        var str = ""
        // str +='<img class="noPresenterTi" src="images/asr/noPresenterT.png" alt="">'
        str += '<div class="noPresenterTi"></div>'
        str += '<div class="noPresenterTT">当前无数据</div>'
        // str +='<div class="noPresenterTB"><div class="noPresenterTBI"></div><span>添加新段</span></div>'

        $(".noPresenterTC").html(str)

        // $(".noPresenterTB").unbind().bind("click touch", $.debounce(dm.clickDelay,function () {
        //     $(".noPresenterBLA").click();
        // }))
    },

    // 页面有新内容添加要加载的其中的状态属性按钮
    state() {
        // 取消选中文字黏贴事件
        // $('.noPresenterTCItemRBCon').on('paste',function(){
        //     return false;
        // });
        // 取消选中文字拖动事件
        $('.noPresenterTCItemRB').delegate('.noPresenterTCItemRBCon', 'dragover drop', function (event) {
            //prevent drag and drop
            event.preventDefault();
            return false;
        });

        // 取消选中文字拖动事件
        // $('.noPresenterTCItemRBCon').bind('dragover drop', function(event){
        //     event.preventDefault();
        //     return false;
        // });

        // 头像显示人员信息
        $(".noPresenterTCItemL>.noPresenterTCItemLI").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            var userId = $(this).attr("data-userId")
            //获取当前参会了用户列表
            _dmApi.GetBusData().GetSpecifiedUserInfo({ userId: userId }, function (result) {

                if (result.code == 0) {
                    asrUi.showCaptionUser(result.data)
                }
            })
        }))


        // // 滚动到最低部
        // asrUi.meetingRecordScrollBottom();

        $(".beginWritten").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            $(this).parents(".noPresenterTCItem").find(".wait_comment").click()
        }))


        // 点击批注按钮
        $(".wait_comment").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            var time = $(this).prevAll(".time").text();
            var text = $(this).parents(".noPresenterTCItemRB").find(".noPresenterTCItemRBCon").text()
            var userId = $(this).parents(".noPresenterTCItem").attr("data-userId")
            var id = $(this).parents(".noPresenterTCItem").attr("data-id")

            $(".rostrumAduio").css("display", "flex");
            dm.loadDivUi("数据转化中...", 1.5, null, false, function () {
                $(".rostrumBC").scrollTop(0)
                $(".rostrumAduio").css("opacity", "1");

                // 开启批示功能
                $(".rostrumBBE").click();
            });


            // 清空历史撤回
            minutes.imgs = [];

            $(".rostrumBCTime").html(time);
            $(".rostrumBCTime").attr("data-id", id);
            $(".rostrumBCTime").attr("data-userId", userId);

            $(".rostrumBCon").html(text)

            // 功能按钮显示
            $(".rostrumBB").css("display", "flex")

            $(".rostrumBCon").after('<canvas id="canvas"></canvas>')

            // 画布渲染文字
            myAction.drawText(text, 50, 0, 1380);

            // 批注页面点击事件
            asrUi.postilBtn();
        }));


        // 点击申请按钮
        $(".apply_comment").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

            //段落id
            var paragraphId = $(this).parents(".noPresenterTCItem").attr("data-id");
            //用户id
            var userId = $(this).parents(".noPresenterTCItem").attr("data-userId");

            asrLogic.applyComment(paragraphId, function (result) {

                if (result.code == 0) {
                    //发送待批示提示
                    asrLogic.sendChangesoParagraphOpinion({ paragraphId: paragraphId, speakUserId: userId, opinionStatus: minutes.opinionStatus.REVISE_DRAFT });
                    //获取录音的数据
                    asrUi.getParagraphList(minutes.searchUserIds);
                } else {
                    _dmTool.tip.show(result.msg);
                }

            });
        }));

        // 点击查看按钮
        $(".view_comment").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            // 清除文本选中防止滑动的时候清空内容
            // window.getSelection().empty()
            var time = $(this).prevAll(".time").text();
            var text = $(this).parents(".noPresenterTCItemRB").find(".noPresenterTCItemRBCon").text()
            var userId = $(this).parents(".noPresenterTCItem").attr("data-userId")
            var id = $(this).parents(".noPresenterTCItem").attr("data-id")
            var commenturl = $(this).attr("data-commenturl");

            $(".rostrumAduio").css("display", "flex");
            dm.loadDivUi("数据获取中...", 0.5, null, false, function () {
                $(".rostrumBC").scrollTop(0)
                $(".rostrumAduio").css("opacity", "1");
            });

            // $(".rostrumAduio").css({"display":"flex","opacity":"1"});
            // $(".rostrumBC").scrollTop(0);



            // var width=$(".rostrumBC").width();
            // $(".canvas").css("width",width)
            $(".rostrumBCTime").html(time);
            $(".rostrumBCTime").attr("data-id", id);
            $(".rostrumBCTime").attr("data-userId", userId);

            $(".rostrumBCon").html(text)
            $(".rostrumBCon").after('<img style="width:100%" src="' + commenturl + '" alt="">')
            // $(".rostrumBCon").css("background","url("+commenturl+")");

            // 功能按钮隐藏
            $(".rostrumBB").hide()


            // 批注页面点击事件
            asrUi.postilBtn();
        }));
    },

    // 批注页面内容初始化
    postilInitialize() {
        // 页面隐藏
        $(".rostrumAduio").hide();
        $(".rostrumAduio").css("opacity", "0")

        // 清除画布或者图片文件
        $(".rostrumBCon").next().remove();

        // 清除按钮效果
        $(".rostrumBBE,.rostrumBBD").removeClass("active")

        // 初始化还原按钮
        $(".rostrumBBD,.rostrumBBR,.rostrumBBB").hide();
        $(".rostrumBBT").css("display", "flex")

        // 滚动还原
        $(".rostrumBC").css({ "overflow-y": "auto", "overflow-x": "hidden" })
        $(".rostrumBRoll,.rostrumBRollL").hide();
    },

    // 批注页面点击事件
    postilBtn() {
        // 批注页面内容初始化
        // asrUi.postilInitialize();

        // 退出批注
        $(".rostrumT img").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            // 页面隐藏
            $(".rostrumAduio").hide();

            // 批注页面内容初始化
            asrUi.postilInitialize();

            if ($(".examine1").hasClass("pitchOn1") || $(".shield").hasClass("pitchOn1")) {
                // if($(".noPresenterTCItem").length==1 && $(".examine1").hasClass("pitchOn1")){
                //     minutes.searchOpinionStatus=0
                //     // 获取录音的数据
                //     asrUi.getParagraphList(minutes.searchUserIds);
                // }else{
                // 获取录音的数据
                asrUi.getParagraphList([_dmApi.user.id]);
                // }

            } else {
                // 获取录音的数据
                asrUi.getParagraphList(minutes.searchUserIds);
            }
        }))

        // 转译有误
        $(".rostrumBBE").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            if ($(".rostrumBB .active").length == 0) {
                // $(".rostrumBCon").after('<canvas id="canvas"></canvas>')
                // var text=$(".rostrumBCon").html()
                // 开启画笔功能
                // myAction.drawText(text,50, 0, 1380);
                // 开启画笔功能
                myAction.openBrush();
                $(".rostrumBC").css({ "overflow-y": "hidden", "overflow-x": "hidden" })

                var heightBg = $(".rostrumBC").outerHeight(true) - $(".rostrumBCTime").outerHeight(true);
                var heightCon = $(".rostrumBCon").outerHeight(true);
                if (heightCon > heightBg) {
                    var zoom = heightBg / heightCon
                    var topZoom = $(".rostrumBC").scrollTop() / heightCon
                    $(".rostrumBRollBg1,.rostrumBRollLBg1").css({ "height": $(".rostrumBRollCon1").height() * zoom, "top": $(".rostrumBRollCon1").height() * topZoom })
                    $(".rostrumBRoll,.rostrumBRollL").show();
                    // // 获取以及滚动的距离
                    minutes.bgTop = $(".rostrumBRollCon1").height() * topZoom
                    // minutes.bgTop=$(".rostrumBRollCon").height()*scrollZoom

                }
            }

            if ($(this).hasClass("active")) {
                // $("#canvas").remove();
                $(this).removeClass("active");
                $(".rostrumBBD,.rostrumBBR,.rostrumBBB").hide()
                $(".rostrumBBT").css("display", "flex");

                $(".rostrumAduio #canvas").unbind();
                $(".rostrumBC").css({ "overflow-y": "auto", "overflow-x": "hidden" })
                $(".rostrumBRoll,.rostrumBRollL").hide();

                return false;
            }


            $(".rostrumBBD").removeClass("active");
            $(this).addClass("active");
            minutes.context.strokeStyle = "#ffa800";
            $(".rostrumBBD,.rostrumBBR,.rostrumBBB").css("display", "flex")
            $(".rostrumBBT").hide();
        }))

        // 需要删除
        $(".rostrumBBD").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            $(".rostrumBBE").removeClass("active")
            $(this).addClass("active")
            minutes.context.strokeStyle = "#f40000"
        }))

        // 撤销批示
        $(".rostrumBBR").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            var img = minutes.imgs.pop()
            var imgs = minutes.imgs[minutes.imgs.length - 1]
            // 当为0时刷新画布
            if (minutes.imgs.length == 0) {
                var text = $(".rostrumBCon").text();
                // 画布渲染文字
                myAction.drawText(text, 50, 0, 1380, true);
                return false
            }
            minutes.context.putImageData(imgs, 0, 0);
        }))

        // 保存批示
        $(".rostrumBBB").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

            dm.cavasBoxSign(function () {
                $("#signSaveBtn").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                    if (!dm.signCanvasObj.isDraw) {
                        _dmTool.tip.show("请签字确认！");
                    } else {
                        //提交成功
                        // dmLogic.signSaveFun();
                        asrUi.signatureTrue();
                    }
                }))
            });
            $("#cavasBoxDivCenterTopTxtSign").html("请在框内签字确认:")

        }))

        // 确认无误
        $(".rostrumBBT").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            var paragraphId = $(".rostrumBCTime").attr("data-id")
            var userId = $(".rostrumBCTime").attr("data-userId")

            asrLogic.paragraphSignature(paragraphId, function (result) {
                if (result.code == 0) {

                    $(".rostrumAduio").hide();

                    // 批注页面内容初始化
                    asrUi.postilInitialize();

                    // 获取录音的数据
                    // asrUi.getParagraphList(minutes.searchUserIds);
                    if ($(".examine1").hasClass("pitchOn1") || $(".shield").hasClass("pitchOn1")) {
                        if ($(".noPresenterTCItem").length == 1 && $(".examine1").hasClass("pitchOn1")) {
                            $(".examine1").removeClass("pitchOn1")
                            minutes.searchOpinionStatus = []
                            // minutes.searchOpinionStatus.push(0)
                            // minutes.searchOpinionStatus=0
                            // 获取录音的数据
                            asrUi.getParagraphList(minutes.searchUserIds);
                        } else {
                            // 获取录音的数据
                            asrUi.getParagraphList([_dmApi.user.id]);
                        }

                    } else {
                        // 获取录音的数据
                        asrUi.getParagraphList(minutes.searchUserIds);
                    }

                    //发送确认无误
                    asrLogic.sendChangesoParagraphOpinion({ paragraphId: paragraphId, speakUserId: userId, opinionStatus: minutes.opinionStatus.FINAL_DRAFT });
                }
            })
        }))

    },

    // 签字确认事件
    signatureTrue() {
        var c = $(".rostrumB canvas")[0];
        var cxt = c.getContext("2d");
        var image = new Image();
        image.src = c.toDataURL("image/png");
        var commentData = c.toDataURL("image/png")

        var userId = $(".rostrumBCTime").attr("data-userId")
        var id = $(".rostrumBCTime").attr("data-id")
        var signData = dm.signCanvasObj.getCanvasImg()

        // console.log(dm.signCanvasObj.getCanvasImg())

        asrLogic.saveComment(id, commentData, signData, userId, function (result) {
            if (result.code == 0) {
                $(".rostrumAduio").hide();
                $("#canvas").remove();

                dm.closeCavasBoxSign();
                dm.signCanvasObj = null;

                // 批注页面内容初始化
                asrUi.postilInitialize();

                // 获取录音的数据
                // asrUi.getParagraphList(minutes.searchUserIds);

                // 根据当前的状态的获取数据
                if ($(".examine1").hasClass("pitchOn1") || $(".shield").hasClass("pitchOn1")) {
                    if ($(".noPresenterTCItem").length == 1 && $(".examine1").hasClass("pitchOn1")) {
                        $(".examine1").removeClass("pitchOn1")
                        minutes.searchOpinionStatus = []
                        // minutes.searchOpinionStatus.push(0)
                        // minutes.searchOpinionStatus=0
                        // 获取录音的数据
                        asrUi.getParagraphList(minutes.searchUserIds);
                    } else {
                        // 获取录音的数据
                        asrUi.getParagraphList([_dmApi.user.id]);
                    }

                } else {
                    // 获取录音的数据
                    asrUi.getParagraphList(minutes.searchUserIds);
                }

                _dmApi.GetBusData().GetParagraphInfo({ paragraphId: id }, function (result) {

                    //发送初稿提示
                    asrLogic.sendChangesoParagraphOpinion({ paragraphId: id, speakUserId: userId, opinionStatus: minutes.opinionStatus.FINAL_DRAFT, commentUrl: result.data.commentUrl });

                });
            }
        })
    },


    // 双击播放音频事件
    palyAudioSpan() {
        /*非语音识别模式下 取消双击播放文字功能*/
        var flag = minutes.voiceMeeting === "false" ? false : true;
        if (flag) {
            // 双击播放音频
            $(".noPresenterTCItemRBCon span").unbind().bind("dblclick", function () {
                $(".frequency").hide()
                $(".frequency").find("audio").remove();
                $(".audioOn").removeClass("audioOn")
                $(this).addClass("audioOn")
                asrUi.playAidou($(this))
            })
        }

    },

    // 加载点击事件
    btnFun() {
        // 隐藏点击下一页以及上一页的功能按钮
        $(".noPresenterBR .btnAud").removeClass("point")


        // 点击其他内容时取消
        $(".noPresenter").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {

            e.stopPropagation();

            $(".frequency").hide();
            minutes.sel = null;
            minutes.range = null;

            $(".noPresenterTCItem.amend:not(.redact)").find(".rightEditText").html(minutes.oldDiv)
            minutes.oldDiv = null;

            var id = $(".noPresenterTCItem.amend").attr("data-id")

            $(".noPresenterTCItemRBCon span").removeClass("audioOn")
            $(".noPresenterTCItemRBCon span").removeClass("pitchOn")
            $(".noPresenterTCItem").removeClass("amend");
            // 取消文本选中
            // window.getSelection().empty()

            // 暂停关闭所有音频
            $(".noPresenterTCItemRBAud").hide()
            $("audio").remove()
            // $("audio").pause();

            if (id != undefined) {
                asrLogic.sendEditParagraphSocket({ paragraphId: id, editState: false })
            }

            // 关闭点击上一条以及下一条事件
            $(".noPresenterBR .btnAud").addClass("point");
        }))

        // 点击录音内容
        $(".noPresenterTCItem").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {
            e.stopPropagation()

            // 取消文本选中
            // window.getSelection().empty()

            asrUi.clickItem($(this));

            if ($(".noPresenterTCItem.amend .pitchOn").length == 0) {
                minutes.sel = null;
                minutes.range = null;
            }

        }))

        // 点击更换按钮更改人员
        $(".noPresenterTCItemLG").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

            var id = $(this).attr("data-userId")

            asrUi.applyFiltrate(2, "请选择需要更换的人员");

            var that = $(this)
            // 弹出选择框 按钮样式更改 全选修改
            $(".noPresenterTP").show();
            $(".noPresenterBLS").addClass("select");
            $(".noPresenterTPItem").removeClass("active")

            $(".noPresenterTPCon [data-userId=" + id + "]").addClass("active");


            // 弹框人员点击事件的赋予
            $(".noPresenterTPItem").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {
                e.stopPropagation();

                if ($(this).hasClass("active")) {
                    return false;
                }
                $(".noPresenterTPItem").removeClass("active")
                $(this).addClass("active")
                var name = $(this).find("span").html()
                var userId = $(this).attr("data-userId");
                that.find(".noPresenterTCItemLN").html(name)
                var paragraphId = $(".noPresenterTCItem.amend").attr("data-id")

                _dmApi.GetBusData().GetUpdateParagraphUser({
                    paragraphId: paragraphId,
                    userId: userId
                }, function (result) {
                    if (result.code == 0) {
                        // 获取录音的数据
                        asrUi.getParagraphList(minutes.searchUserIds);
                        $(".noPresenterTP").hide();
                        $(".noPresenterBLS").removeClass("select");

                        // 取消选中
                        asrLogic.sendEditParagraphSocket({ paragraphId: paragraphId, editState: false })

                        // 发送请求更换人员
                        asrLogic.changesStaffSocket({
                            nowUser: _dmApi.user.id,
                            paragraphId: paragraphId,
                            userId: userId
                        })


                    }
                })


            }))
        }))

        // 点击音频打开
        $(".frequency").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            // e.stopPropagation();
            $(this).hide();
            $("audio").remove()
            $(".noPresenterTCItemRBAud").hide();

            var str = ''

            str += '             <audio controls="controls" controlsList="nodownload" oncontextmenu="return false">'
            str += '                 <source src="' + $(this).attr("data-aduiourl") + '?i=' + new Date().getTime() + '" type="audio/Wav" />'
            str += '             </audio>'

            $(this).parents(".noPresenterTCItemRB").find(".noPresenterTCItemRBAud").html(str)

            var start = 0.5;
            var end;
            $(this).parents(".noPresenterTCItemRB").find(".noPresenterTCItemRBAud").show();

            if ($(this).parents(".noPresenterTCItem").find(".pitchOn").length != 0) {
                start = (parseInt($(this).parents(".noPresenterTCItem").find(".pitchOn").attr("data-begin")) / 1000).toFixed(1)
                // end=$(this).parents(".noPresenterTCItem").find(".pitchOn").attr("data-end")

                // (parseInt($(minutes.range.startContainer.parentNode).attr("data-begin")) / 1000).toFixed(1)
            }

            var audio = $(this).parents(".noPresenterTCItemRB").find(".noPresenterTCItemRBAud audio")[0]


            // 加载音频监听事件
            asrUi.reloadAudio(audio)


            setTimeout(function () {
                audio.currentTime = start
                // 音频开始播放
                audio.play();
            }, 500)


        }))

        // 双击播放音频事件
        asrUi.palyAudioSpan();


        // 保存点击的内容
        $(".noPresenterTCItemRBCon").bind("click touch", $.debounce(dm.clickDelay, function (e) {

            // 调用键盘
            // wiOpenOSK();
            e.stopPropagation();

            asrUi.clickItem($(this).parents(".noPresenterTCItem"));
            minutes.sel = window.getSelection();
            minutes.range = minutes.sel.getRangeAt(0);
            // minutes.range.deleteContents();
            //
            if ($(minutes.range.endContainer.parentNode).attr("data-spanid") == $(minutes.range.startContainer.parentNode).attr("data-spanid")) {

                // if($(minutes.range.startContainer.parentElement).hasClass("pitchOn")){
                // if($(".noPresenterTCItemRBCon span.pitchOn").length!=1){
                //     $(".noPresenterTCItemRBCon span").removeClass("pitchOn")
                // }else{
                //     $(minutes.range.startContainer.parentElement).removeClass("pitchOn");
                // }


                //     minutes.sel = null;
                //     minutes.range = null;
                // }else{

                $(".noPresenterTCItemRBCon span").removeClass("pitchOn")
                $(minutes.range.startContainer.parentElement).addClass("pitchOn")

                // }

            } else {
                $(".noPresenterTCItemRBCon span").removeClass("pitchOn")
                $(minutes.range.startContainer.parentElement).addClass("pitchOn")
                $(minutes.range.endContainer.parentElement).addClass("pitchOn")

                $(minutes.range.startContainer.parentElement).nextAll().each(function (index, item) {

                    if ($(item).hasClass("pitchOn")) {
                        return false;
                    } else {
                        $(item).addClass("pitchOn")
                    }
                })
            }

            if ($(this).next().is(":visible")) {
                var audio = $(this).next().find("audio")[0]
                if (audio.paused) {
                    audio.currentTime = (parseInt($(minutes.range.startContainer.parentNode).attr("data-begin")) / 1000).toFixed(1)
                    audio.addEventListener("playing", function () {
                        if (!audio.paused) {
                            $(".audioOn").removeClass("audioOn");
                            $(minutes.range.startContainer.parentNode).addClass("audioOn");
                        }

                    });
                }

            }


        }))


    },

    // 获取点击键盘按下获取改变的数据内容
    getChangesData() {
        var oldCon = minutes.getBlurId;
        var numberCon = [];
        var num = [];
        var number = 0;       //内容相同的数量

        if ($(".amend .noPresenterTCItemRBCon span").length == 0) {
            oldCon.each(function (index, item) {
                numberCon.push({ "id": $(item).attr("data-spanid"), "mark": $(item).attr("data-mark"), "text": "" })
            })
        } else {
            $(".amend .noPresenterTCItemRBCon span").each(function (index1, item1) {
                numberCon.push({ "id": $(item1).attr("data-spanid"), "mark": $(item1).attr("data-mark"), "text": $(item1).html() })
            })

            oldCon.each(function (index, item) {
                num.push({ "id": $(item).attr("data-spanid"), "mark": $(item).attr("data-mark"), "text": "" })
            })

            for (var i = 0; i < numberCon.length; i++) {
                for (var j = 0; j < num.length; j++) {
                    if (num[j].id == numberCon[i].id) {
                        num.splice(j, 1)
                    }
                }
            }

            var numberCon = num.concat(numberCon);


        }


        return { "userId": window.parent._dmApi.user.id, "updateSentences": numberCon }
    },


    // 输入的获取焦点以及失去焦点事件
    blur: function () {

        // 点击键盘触发事件
        $('.noPresenterTCItemRBCon').keyup(function (event) {

            // 是否有编辑的内容
            minutes.isRedact = true;

            var data = asrUi.getChangesData()

            data.id = $(this).parents(".noPresenterTCItem.amend").attr("data-id");
            data.nowUser = _dmApi.user.id

            asrLogic.changesConSocket(data)

        })

        $('.noPresenterTCItemRBCon').keydown(function (event) {

            if (event.keyCode == 13 || event.charCode == 13) {
                // event.preventDefault();
                event.preventDefault();

                minutes.sel = window.getSelection();
                minutes.range = minutes.sel.getRangeAt(0);
                var lengths = $(minutes.range.endContainer).text().length
                if ($(minutes.range.endContainer.parentNode).next("span").length == 0 && (minutes.range.endOffset == lengths || minutes.range.endOffset == 0) && $(minutes.range.endContainer).nextAll().length == 0) {
                    $(minutes.range.endContainer.parentNode).append("<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;")
                } else {
                    document.execCommand('InsertHTML', true, '<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;');
                }

            }



        });

        // 获取焦点判断
        $(".noPresenterTCItemRBCon").focus(function () {
            // minutes.sel = window.getSelection();
            // minutes.range = minutes.sel.getRangeAt(0);

            if (minutes.newgetBlurId == $(this).parents(".noPresenterTCItem").attr("data-id")) {

            } else {
                // minutes.getBlurId=null
                minutes.newgetBlurId = $(this).parents(".noPresenterTCItem").attr("data-id")
                minutes.getBlurId = $(this).children().clone();
            }
        });

        // 失去焦点判断
        $(".noPresenterTCItemRBCon").blur(function () {
            // 关闭键盘
            // wiCloseOSK();

            minutes.sel = null;
            minutes.range = null;

            var oldCon = minutes.getBlurId;
            var numberCon = [];
            var num = [];
            var number = 0;       //内容相同的数量

            if ($(".noPresenterTCItem.amend").hasClass("now") && !minutes.isAllow) {
                _dmTool.tip.show("无保存实时语音的权限！");
                return false
            }

            if (minutes.voiceMeeting == "true") {
                if ($(".amend .noPresenterTCItemRBCon span").length == 0) {
                    oldCon.each(function (index, item) {
                        numberCon.push({ "id": $(item).attr("data-spanid"), "text": "" })
                    })
                } else {
                    $(".amend .noPresenterTCItemRBCon span").each(function (index1, item1) {
                        numberCon.push({ "id": $(item1).attr("data-spanid"), "text": $(item1).html() })
                    })

                    oldCon.each(function (index, item) {
                        num.push({ "id": $(item).attr("data-spanid"), "text": "" })
                    })

                    for (var i = 0; i < numberCon.length; i++) {
                        for (var j = 0; j < num.length; j++) {
                            if (num[j].id == numberCon[i].id) {
                                num.splice(j, 1)
                            }
                        }
                    }

                    var numberCon = num.concat(numberCon);


                }

                oldCon.each(function (index, item) {
                    for (var i = 0; i < numberCon.length; i++) {
                        if (numberCon[i].id == $(item).attr("data-spanid") && numberCon[i].text == $(item).html()) {
                            number++
                        }

                    }
                })

                if (number != oldCon.length) {

                    var oldid = $(this).parents(".noPresenterTCItem").attr("data-id")
                    //更新句子信息  编辑句子信息
                    _dmApi.updateSentenceFun({
                        userId: _dmApi.user.id,
                        updateSentences: JSON.stringify(numberCon)
                    }, function (result) {

                        if (result.code == 0) {
                            // minutes.sel = null;
                            // minutes.range = null;
                            asrLogic.sendEditParagraphSocket({ paragraphId: oldid, editState: false })
                            // 获取录音的数据
                            asrUi.getParagraphList(minutes.searchUserIds);
                            $(".captionShade").hide();

                        }
                    })
                }


            } else {
                var dataCon = [{ id: "", text: "" }]
                numberCon = $(".amend .noPresenterTCItemRBCon span").html()
                var oldConTitle = oldCon.html()

                dataCon[0].text = numberCon
                dataCon[0].id = $(".amend .noPresenterTCItemRBCon span").attr("data-spanid")

                if ($(".noPresenterTLeft>div.showCrew").attr("data-id") == minutes.isSpeak && $(".caption").hasClass("active")) {
                    asrLogic.countDownSave();
                }

                if (numberCon != oldConTitle) {

                    var oldid = $(this).parents(".noPresenterTCItem").attr("data-id")
                    //更新句子信息  编辑句子信息
                    _dmApi.updateSentenceFun({
                        userId: _dmApi.user.id,
                        updateSentences: JSON.stringify(dataCon)
                    }, function (result) {

                        if (result.code == 0) {
                            // minutes.sel = null;
                            // minutes.range = null;
                            asrLogic.sendEditParagraphSocket({ paragraphId: oldid, editState: false })
                            // 获取录音的数据
                            asrUi.getParagraphList(minutes.searchUserIds);
                            $(".captionShade").hide();

                        }
                    })

                }



            }


        });
    },

    // 播放音频功能
    playAidou: function (obj) {
        $("audio").remove()
        $(".noPresenterTCItemRBAud").hide();
        //
        // var start = $(minutes.range.startContainer.parentNode).attr("data-begin")
        // var end = $(minutes.range.endContainer.parentNode).attr("data-end")
        //
        // var url=obj.parents(".noPresenterTCItem").find(".frequency").attr("data-aduiourl")
        //
        // url=url.split("/")
        //
        // var videoStart=url[url.length-2]
        //
        // start = parseInt((start-videoStart) / 1000)
        // end = parseInt((end-videoStart) / 1000)
        //
        //
        //


        // console.log(start,end)

        var str = ''

        str += '             <audio controls="controls" controlsList="nodownload" oncontextmenu="return false">'
        str += '                 <source src="' + obj.parents(".noPresenterTCItem").find(".frequency").attr("data-aduiourl") + '?i=' + new Date().getTime() + '" type="audio/Wav" />'
        str += '             </audio>'

        obj.parents(".noPresenterTCItemRB").find(".noPresenterTCItemRBAud").html(str)

        // var start;
        // var end;
        obj.parents(".noPresenterTCItemRB").find(".noPresenterTCItemRBAud").show();

        var audio = obj.parents(".noPresenterTCItemRB").find(".noPresenterTCItemRBAud audio")[0]

        start = (parseInt($(minutes.range.startContainer.parentNode).attr("data-begin")) / 1000).toFixed(1)
        end = (parseInt($(minutes.range.endContainer.parentNode).attr("data-end")) / 1000).toFixed(1)

        // 当前播放的音频
        if (start == 0) {
            start = 0.5
        }
        audio.currentTime = start
        audio.ontimeupdate = function () {
            if (audio.currentTime > end) {
                audio.pause();
                end = audio.duration
                // 加载音频监听事件
                asrUi.reloadAudio(audio)

            }
        }

        setTimeout(function () {
            // 音频开始播放
            audio.play();
        }, 500)
    },

    // 加载音频二次监听事件覆盖
    reloadAudio: function (audio) {
        audio.ontimeupdate = function () {
            $(".noPresenterTCItem.amend .noPresenterTCItemRBCon span").each(function (index, item) {
                if (audio.currentTime.toFixed(1) - 0.2 > $(item).attr("data-begin") / 1000) {
                    if (!audio.paused) {
                        $(".audioOn").removeClass("audioOn")
                        $(item).addClass("audioOn")
                    }
                }
            })

        }
    },

    // 渲染人员信息
    showCaptionUser: function (data) {
        // 显示弹框
        $(".captionUser").show();
        $(".captionUserCTCT").html(data.nickname)
        $(".captionUserCTCC").html(data.company == "" ? "无" : data.company)
        $(".captionUserCTCZ .captionUserCTCZC").html(data.rank == "" ? "无" : data.rank)
        $(".captionUserCTCS .captionUserCTCZC").html(data.phone == "" ? "无" : data.phone)
        // 关闭弹框
        $(".captionUserCT2").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            $(".captionUser").hide();
        }))
    },

    // 页面滚动到最低部
    meetingRecordScrollBottom: function () {
        var num = 0;
        $(".noPresenterTCItem").each(function (index, item) {
            num = num + $(item).outerHeight(true)
        })

        $(".noPresenterT").scrollTop(0)
    },

    // 换行添加新的内容         dir 添加方法 before after append  str 有值的话就是会添加新的内容 parents需要添加的父元素
    addItem: function (dir, str, parents, callback) {

        var name = ''
        var id = ''
        var itemCon = ""

        asrUi.applyFiltrate(2, "请选择人员");

        // 弹出选择框
        $(".noPresenterTP").show();
        $(".noPresenterBLS").addClass("select");
        $(".noPresenterTPItem").removeClass("active")

        // 弹框人员点击事件的赋予
        $(".noPresenterTPItem").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {

            if ($(".noPresenterTCItem").length == 0) {
                $(".noPresenterTC").html("")
            }

            e.stopPropagation();
            $(".captionShade").show();
            $(".frequency").hide();
            $(this).addClass("active")
            name = $(this).find("span").html()
            id = $(this).attr("data-userId")
            $(".noPresenterTP").hide();
            $(".noPresenterBLS").removeClass("select");

            itemCon += '<div class="noPresenterTCItem amend stick" >'
            itemCon += ' <div class="noPresenterTCItemL">'
            itemCon += '     <div class="noPresenterTCItemLI"></div>'
            itemCon += '     <span class="noPresenterTCItemLN" data-userId="' + id + '">' + name + '<span></span></span>'
            itemCon += ' </div>'
            itemCon += ' <div class="noPresenterTCItemR">'
            itemCon += '     <div class="noPresenterTCItemRT"></div>'
            itemCon += '     <div class="noPresenterTCItemRB">'
            itemCon += '         <div class="noPresenterTCItemRBTIt">'
            itemCon += '             <div class="noPresenterTCItemRBTItL">'
            itemCon += '                 <span class="time">' + asrUi.getTime() + '</span>'
            // itemCon +='                 <span class="frequency">'
            // itemCon +='                     <img src="images/video.png" alt="">'
            // itemCon +='                     <span>播放音频</span>'
            // itemCon +='                 </span>'
            itemCon += '             </div>'
            itemCon += '             <div class="noPresenterTCItemRBTItR">'
            itemCon += '                 <div></div>'
            itemCon += '                 <span>编辑中</span>'
            itemCon += '             </div>'
            itemCon += '         </div>'

            if (str == "" || str == undefined) {
                // itemCon +='          <div class="bgholder">请输入内容</div>'
                itemCon += '         <div contenteditable="true" class="noPresenterTCItemRBCon" data-id="5" >'
            } else {
                itemCon += '         <div contenteditable="true" class="noPresenterTCItemRBCon" data-id="5">'
                itemCon += str
            }

            itemCon += '         </div>'
            // itemCon +='         <div class="noPresenterTCItemRBAud">'
            // itemCon +='             <audio controls="controls" controlsList="nodownload" oncontextmenu="return false">'
            // itemCon +='                 <source src="demo.mp3" type="audio/mpeg" />'
            // itemCon +='             </audio>'
            itemCon += '         </div>'
            itemCon += '     </div>'
            itemCon += ' </div>'
            itemCon += '</div>'

            $(".noPresenterTCItem").removeClass("amend")
            // 取消文本选中
            // window.getSelection().empty()

            if (dir == "before") {
                parents.before(itemCon)
            } else if (dir == "after") {
                parents.after(itemCon)
            } else {
                parents.append(itemCon)
            }

            // 点击输入内容不被其他事件影响
            $(".noPresenterTCItem.amend.stick").unbind().bind("click touch", $.debounce(dm.clickDelay, function (e) {
                e.stopPropagation()
            }))

            // 点击加段的背景页面
            $(".captionShade").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                // dm.openBox("确认添加内容！","<li class='QX' onclick='dm.closeBox()'>取消</li><li class='L1'>确认</li>")

                // $(".QX").unbind().bind("click touch", $.debounce(dm.clickDelay,function(){

                // })

                // $(".L1").unbind().bind("click touch", $.debounce(dm.clickDelay,function(){
                var userId = $(".stick.noPresenterTCItem").find(".noPresenterTCItemLN").attr("data-userId");
                if ($(".stick.noPresenterTCItem").prev().attr("data-id") == undefined) {
                    var prevId = null;
                } else {
                    var prevId = $(".stick.noPresenterTCItem").prev().attr("data-id");
                }


                var titCon = $(".stick.noPresenterTCItem").find(".noPresenterTCItemRBCon").html()
                if (titCon == "请输入段落内容") {
                    titCon = "";
                }
                _dmApi.addParagraphFun({
                    meetingId: _dmStore.meeting.nowmeeting.id,
                    preParagraphId: prevId,
                    userId: userId,
                    text: titCon
                }, function (result) {
                    if (result.code == 0) {
                        $(".captionShade").hide();
                        // 获取录音的数据
                        asrUi.getParagraphList(minutes.searchUserIds, function () {
                            $(".noPresenterTCItem").each(function (index, item) {
                                if ($(item).attr("data-id") == prevId || prevId == null) {
                                    if ($(".noPresenterTCItem").length == 1) {
                                        var dataCon = $(".noPresenterTCItem")[0].outerHTML
                                    } else {
                                        var dataCon = $(item).next()[0].outerHTML
                                    }
                                    asrLogic.changesAddSocket({
                                        nowUser: _dmApi.user.id,
                                        prevId: prevId,
                                        dataCon: dataCon
                                    })
                                }
                            })
                        });

                        // 取消之前的内容锁定
                        asrLogic.sendEditParagraphSocket({ paragraphId: prevId, editState: false })

                    }
                })
            }))

            if (callback) {
                callback();
            }

            asrUi.applyRecord();

            minutes.sel = null
            minutes.range = null
            $(".noPresenterTCItemRBCon span").removeClass("pitchOn")


            asrUi.checkValue(".noPresenterTCItemRBCon[data-id='5']", '请输入段落内容');

            // 根据添加的内容调整位置
            asrUi.divPlace()


        }))

    },

    // 输入改变内容
    checkValue: function (obj, tipText) {
        $(obj).focus(function () {
            if ($(obj).text() == tipText) {
                $(obj).text("");
                $(obj).css("color", "rgba(68,68,68,1)")
            }
        });
        $(obj).blur(function () {
            if ($(obj).text() == "") {
                $(obj).text(tipText);
                $(obj).css("color", "rgba(152,152,152,1)")
            }
        });
        if ($.trim($(obj).text()) == "") {
            $(obj).text(tipText);
            $(obj).css("color", "rgba(152,152,152,1)")
        }
    },


    // 根据距离啊来判断位置
    divPlace: function () {
        var outerHeight = 0
        $(".amend").prevAll().each(function (index, item) {
            outerHeight += $($(item)[0]).outerHeight(true)
        })

        $(".noPresenterT").scrollTop(outerHeight)
    },

    noPresenterTLeftClick: function (speakUserId, callBack) {
        $(".noPresenterTLeft>div[data-id=" + speakUserId + "]").click();
        if (callBack) {
            callBack();
        }
    },

    // 获取数据判断当前页面并且进行跳转
    getDataCon: function (id) {
        if ($(".caption").hasClass("active")) {
            asrUi.dataConSkip(id)
        } else {
            new Promise((resolve, reject) => {
                asrLogic.initMeetingminutes();
                resolve();
            }).then(() => {
                setTimeout(function () {
                    asrUi.dataConSkip(id)
                }, 1000)

            })
            // asrLogic.initMeetingminutes()


        }
    },

    dataConSkip: function (id) {
        var outerHeight = 0
        setTimeout(function () {
            $(".noPresenterTCItem").each(function (index, item) {
                if ($(item).attr("data-id") == id) {
                    $(item).addClass("headerBox")
                    $(item).prevAll().each(function (index, item) {
                        outerHeight += $($(item)[0]).outerHeight(true)
                    })

                    $(".noPresenterT").scrollTop(outerHeight)
                    $("#tooltip").hide();

                    setTimeout(function () {
                        $(item).removeClass("headerBox")
                    }, 5000)
                }
            })
        }, 500)

    },

    instructionsTrue: function (id) {
        $(".noPresenterTCItem").each(function (index, item) {
            if ($(item).attr("data-id") == id) {
                var text = $(item).find(".noPresenterTCItemLN").text();

                if ($(item).find('.signature1').length == 0) {
                    $(item).find('.noPresenterTCItemRB').after('<div class="signature1">' + text + '已签字</div>')
                }
            }
        })
    },


    // $("iframe.iframe1")[0].contentWindow.asrUi.hideX1();
    // 隐藏快捷语音条
    hideX1: function () {
        window.parent.$(".x1").hide()
    },

    // 显示快捷语音调整
    showX1: function () {
        window.parent.$(".x1").show()
    },

    // 获取时间内容
    getTime: function () {
        var myDate = new Date;
        var year = myDate.getFullYear(); //获取当前年
        var mon = myDate.getMonth() + 1; //获取当前月
        var date = myDate.getDate(); //获取当前日
        var h = myDate.getHours();//获取当前小时数(0-23)
        var m = myDate.getMinutes();//获取当前分钟数(0-59)
        // var s = myDate.getSeconds();//获取当前秒
        // var week = myDate.getDay();
        // var weeks = ["星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六"];
        return year + "-" + mon + "-" + date + " " + h + ":" + m;
        // $("#time").html(year + "年" + mon + "月" + date + "日" + weeks[week]);
    },

    // 获取更改人员中最大的时间
    getMaxTime: function (id, data) {
        var dataCon = [];   //所有时间的数组
        if (data.length == 0) {
            // var title=
            return '<div style="display:none"></div><span class="rightEditText noEditor">未编辑</span>'
            // return "未编辑"
        } else {
            // for(var o=0)
            var hisNull = 0;
            for (var i = 0; i < data.length; i++) {
                var hisNum = data[i].histories.length;

                for (var j = 0; j < data[i].histories.length; j++) {
                    data[i].histories[j].createDate = asrUi.changesTime(data[i].histories[j].createDate)
                    dataCon.push(data[i].histories[j])
                }
            }

            // for(var i=0;i<)
            var result = Math.max(...dataCon.map(x => x.createDate));
            for (var i = 0; i < dataCon.length; i++) {
                if (dataCon[i].createDate == result) {
                    if (window.parent._dmApi.user.id == dataCon[i].userId) {
                        return '<div></div><span class="rightEditText">已编辑（我）</span>'
                    } else {
                        return '<div></div><span class="rightEditText">已编辑（' + dataCon[i].nickname + '）</span>'
                    }
                }
            }

            return '<div style="display:none"></div> <span class="rightEditText noEditor">未编辑</span>'
        }


    },

    // 获取时间戳
    changesTime: function (nowTime) {
        var thisTime = nowTime;
        thisTime = thisTime.replace(/-/g, '/');
        var time = new Date(thisTime);
        time = time.getTime();
        return time
    },

    clickItem: function (obj) {
        var oldid = $(".noPresenterTCItem.amend").attr("data-id")


        $(".frequency").hide();
        if (obj.find(".noPresenterTCItemRBAud").is(":visible")) {
            obj.find(".frequency").hide()
        } else {
            obj.find(".frequency").css({ "display": "flex" })
        }
        var oldDiv = $(".noPresenterTCItem.amend")
        if (minutes.oldDiv != null) {
            $(".noPresenterTCItem.amend").find(".noPresenterTCItemRBTItR .rightEditText").html(minutes.oldDiv)
        }

        minutes.oldDiv = obj.find(".noPresenterTCItemRBTItR .rightEditText").html()

        $(".noPresenterTCItem").removeClass("amend")


        if (obj.find(".noPresenterTCItemRBAud").is(":hidden")) {
            $(".noPresenterTCItemRBAud").hide();
            $("audio").remove()
        }


        obj.addClass("amend")
        // 开启上一条以及下一条的事件
        $(".noPresenterBR .btnAud").removeClass("point")

        obj.find(".noPresenterTCItemRBTItR>span").html("编辑中")

        // 清空所有选中内容以及保存的数据
        $(".noPresenterTCItem:not(.amend) .noPresenterTCItemRBCon span.pitchOn").removeClass("pitchOn")

        // 当前选中内容的id以及人员的id
        var id = obj.attr("data-id")

        if (oldid == id) {

            return false;
        } else {
            $(".audioOn").removeClass("audioOn")
        }

        if (oldid != undefined) {
            asrLogic.sendEditParagraphSocket({ paragraphId: oldid, editState: false })
        }

        asrLogic.sendEditParagraphSocket({ paragraphId: id, editState: true })

    },


    // 运行动画
    runAnimation: function (obj, classStr, css0, css1, callBack) {
        var css0 = css0 || false;
        var css1 = css1 || false;
        var callBack = callBack || function () {
        };
        if (css0) {
            $(obj).css(css0);
        }
        $(obj).addClass(classStr).on("webkitAnimationEnd", function () {
            $(this).off("webkitAnimationEnd").removeClass(classStr);
            if (css1) {
                $(obj).css(css1);
            }
            callBack();
        });
    },

    //加载公共的系统时间,读秒计时器
    timeClock: function () {
        var dateTimeStr = new Date();
        var newVar = dateTimeStr.getTime();
        var date = new Date(newVar);
        var Y = date.getFullYear();
        var M = (date.getMonth() + 1 < 10 ? '0' + (date.getMonth() + 1) : date.getMonth() + 1);
        var D = (date.getDate() < 10 ? '0' + (date.getDate()) : date.getDate());
        ;
        var h = date.getHours();
        var m = date.getMinutes();
        var s = date.getSeconds();

        //顶部显示时间
        // $(".mainTopCenterTimeWatch").html((h > 9 ? h : ("0" + h)) + ":" + (m > 9 ? m : ("0" + m)) + ":" + (s > 9 ? s : ("0" + s)));
        // $(".mainTopCenterTime").html(h + ":" + (m > 9 ? m : ("0" + m)) + ":" + (s > 9 ? s : ("0" + s)));
        var timeTemp = "";
        //判断是否是英语主题
        // if (dm.theme == "d") {
        //     var monthArray = ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"];
        //     var index = parseInt(M) - 1;
        //     timeTemp = monthArray[index] + " " + D + "," + " " + Y;
        // } else {
        timeTemp = Y + "/" + M + "/" + D + " " + (h > 9 ? h : ("0" + h)) + ":" + (m > 9 ? m : ("0" + m));
        // }
        $(".mainTopCenterTime").html(timeTemp);
    },

    //会议记录滚动到底部
    meetingRecordRollingBotton: function () {

        // 页面滚动到最低部
        var num = 0;
        $(".noPresenterTCItem").each(function (index, item) {
            num = num + $(item).outerHeight(true)
        })

        $(".noPresenterT").scrollTop(0)

    },

    //发言列表滚动到底部
    rostrumScrollBottom: function () {

        // 页面滚动到最低部
        var num = 0;
        $(".rostrumCBItem").each(function (index, item) {
            num = num + $(item).outerHeight(true)
        })

        $(".rostrumCB").scrollTop(0)

    },

    // 获取待批示的数量
    getInstructions: function () {

        var userIds = []
        userIds.push(_dmApi.user.id)
        _dmApi.GetBusData().GetParagraphList({
            meetingId: _dmStore.meeting.nowmeeting.id,
            userIds: userIds,
            topicIds: minutes.searchTopicIds,
            opinionStatus: minutes.searchOpinionStatus
        }, function (result) {
            var num = 0
            for (var i = 0; i < result.data.length; i++) {
                if (result.data[i].opinionStatus == minutes.opinionStatus.REVISE_DRAFT && result.data[i].user.id == _dmApi.user.id) {
                    num = num + 1
                }
            }

            if (num > 0) {
                $(".examine1.btn1 span").html("<span>" + num + "</span>" + "条待批示")
                $(".examine1.btn1 span").css("color", "red")
                $(".examine1.btn1 div").css("background-image", "url('images/asr/examine2.png')")
            } else {
                $(".examine1.btn1 span").html("<span>" + num + "</span>" + "条待批示")
                $(".examine1.btn1 span").css("color", "#444444")
                $(".examine1.btn1 div").css("background-image", "url('images/asr/examine.png')")
            }

        })
    },

    // 根据获取的数据来显示批示情况中的选中功能
    addProhibit: function (id) {
        $(".noPresenterTCItem").each(function (index, item) {
            if ($(item).attr("data-id") == id) {
                $(item).addClass("prohibit")
            }
        })
    },

    // 根据获取的数据来隐藏批示情况中的选中功能
    removeProhibit: function (id) {
        $(".noPresenterTCItem").each(function (index, item) {
            if ($(item).attr("data-id") == id) {
                $(item).removeClass("prohibit")
                // $(item).removeClass("redact")
            }
        })
    },

    // 右侧人员选择功能
    personnelSelection: function () {
        $(".noPresenterTLeft>div").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
            // 清除文本选中防止滑动的时候清空内容
            // window.getSelection().empty()

            if (minutes.voiceMeeting == "X1" && minutes.isAdminSave) {

                var id = $(".noPresenterTLeft>div.showCrew").attr("data-id")
                if (id == minutes.isSpeak && $(".noPresenterTCItem.now").length != 0) {
                    minutes.recordArrObj = []
                    asrLogic.countDownSave();
                    minutes.saveSuccess = true
                }

            }

            if (minutes.voiceSignDisplay) {
                minutes.searchOpinionStatus = []
            } else {
                if ($(this).attr("data-id") != _dmApi.user.id && true) {  //
                    minutes.searchOpinionStatus.push(minutes.opinionStatus.FIRST_DRAFT)
                    minutes.searchOpinionStatus.push(minutes.opinionStatus.REVISE_DRAFT)
                } else {
                    minutes.searchOpinionStatus = []
                }
            }

            // minutes.searchOpinionStatus=0
            $(".examine1.btn1").removeClass("pitchOn1")
            $(".noPresenterTLeft>div").removeClass("showCrew")
            $(this).addClass("showCrew")
            minutes.searchUserIds = [];
            minutes.searchUserIds.push($(this).attr("data-id"))
            //获取录音的数据
            asrUi.getParagraphList(minutes.searchUserIds, function () {
                if (minutes.voiceMeeting == "X1") {

                    if ($(".noPresenterTLeft>div.showCrew").attr("data-id") == minutes.isSpeak && minutes.saveSuccess) {
                        minutes.recordArrObj.forEach(function (item, index) {
                            if (index != 0) {
                                $($(".noPresenterTCItem")[minutes.saveIndex]).find(".noPresenterTCItemRBCon>span").append(item.txt)
                            }
                        })
                    }

                }
            });
        }))
    },
}

//语音识别相关业务
var asrLogic = {

    //apiUriRoot:"http://192.168.90.162:8093",

    // 传过来的数据以及方法
    asrLogicData: {},

    /**
     * 语音识别操作响应结果
     */
    asrResponse: function (response) {
        if (response.topicUserId == dmData.nowUser.topicUserId) {
            _dmTool.tip.show(response.content);
        }

        if (asrLogic.enums.asrResponseCode.CLOSE_SUCCESS == response.code) {
            for (var i = 0; i < minutes.makeStatement.length; i++) {
                if (minutes.makeStatement[i] == response.topicUserId) {
                    minutes.makeStatement.splice(i, 1)
                }
            }
            /*TODO 待完善*/
            // if($(".noPresenterTLeft>div.statement1").attr("data-topicUserId") == response.topicUserId){
            $(".noPresenterTLeft>div.showCrew").click();

            // $(".noPresenterTLeft>div").removeClass("statement1");
            $(".noPresenterTLeft>div[data-topicUserId=" + response.topicUserId + "]").removeClass("statement1");
            if ($(".statement1").length == 0) {
                $(".noPresenterTLeft").prepend($(".noPresenterTLeft>div[data-topicUserId=" + dmData.nowUser.topicUserId + "]"))
            }
            /*   //    TODO 如果在会议记录页面 重新渲染识别列表
               if($(".noPresenterTLeft>div.showCrew").attr("data-id") == _dmApi.user.id){
                   setTimeout(function () {
                       asrUi.getParagraphList([_dmApi.user.id],function(){
                           // 滚动到最低部
                           asrUi.meetingRecordScrollBottom();
                       });
                   },2000);
               }*/





        }

        if (asrLogic.enums.asrResponseCode.START_SUCCESS == response.code) {

            minutes.makeStatement.push(response.topicUserId)
            // $(".noPresenterTLeft>div").removeClass("statement1");
            $(".noPresenterTLeft>div[data-topicUserId=" + response.topicUserId + "]").addClass("statement1");
            $(".noPresenterTLeft").prepend($(".noPresenterTLeft>div[data-topicUserId=" + response.topicUserId + "]"))
            $("#subtitles").html("");
            $("#subtitles1").html("");

        }

    },


    /**
     * 编辑段落
     */
    editParagraph: function (params) {
        asrLogic.receiveEditParagraphSocket(params);
    },

    /**
     * 显示字幕
     */
    realTimeSubtitles: function (params) {

        //显示字幕
        if (params.finished == true) {

            $("#subtitles").html("");

            $("#subtitles1").append(params.text);

        } else {

            $("#subtitles").html(params.text);

        }

        //显示识别结果
        var showVoiceResult = function (voiceResult) {

            //实时显示发言列表
            asrLogic.realTimeShowRostrum(voiceResult);

            //除简报员角色外，实时显示会议记录
            if (!dmLogic.isBriefing() && voiceResult.userId) {

                var tempSearchUserIds = [];
                for (let i = 0; i < minutes.searchUserIds.length; i++) {
                    tempSearchUserIds.push(minutes.searchUserIds[i].toString());
                }

                //发言人是否当前用户屏蔽
                if ($.inArray(voiceResult.userId.toString(), tempSearchUserIds) >= 0) {
                    //实时显示会议记录
                    asrLogic.realTimeShowMeetingRecord(voiceResult);
                } else {
                    // $(".noPresenterTLeft>div").removeClass("statement1");
                    // $(".noPresenterTLeft>div[data-id="+voiceResult.userId+"]").addClass("statement1");
                    // $(".noPresenterTLeft").prepend($(".noPresenterTLeft>div.statement1"))
                    // if($(".noPresenterTLeft>div.showCrew").attr("data-id")==voiceResult.userId){
                    //     $(".noPresenterTCItem[data-userId="+voiceResult.userId+"]").show();
                    // }else{
                    //     $(".noPresenterTCItem[data-userId="+voiceResult.userId+"]").hide();
                    // }
                }
            }
        };

        //如果当前用户自己的发言或书记员则不用等待
        if ((params.userId && params.userId == _dmApi.user.id) || dmLogic.isSecretary()) {
            showVoiceResult(params);
        }
        //否在定时从待显示列表里获取识别结果
        else {

            //必须是矫正后的句子
            if (params.finished) {

                //先存到数组中
                asrLogic.waitingShowResultArray.push(params);

                //如果计时器不存在，则创建计时器
                if (minutes.voiceDelayTimer == 0) {

                    minutes.voiceDelayTimer = setInterval(function () {

                        var voiceResult = asrLogic.waitingShowResultArray.splice(0, 1)[0];

                        //如果没有结果则不显示
                        if (!voiceResult) {
                            return;
                        }

                        //显示结果
                        showVoiceResult(voiceResult);

                    }, dm.voiceDelay * 1000);
                }
            }

        }
    },

    maiganSwitch: function () {


        $.post(apiUriRoot + "/test/nowNode", { mac: _dmApi.node.mac }, function (result) {

            if (result.data.mikeNo) {

                if ($("#maigan_switch").hasClass("maigan_active")) {
                    //取消当前正在发言的人员提示
                    // $(".noPresenterTLeft>div").removeClass("statement1")
                    $.get(apiUriRoot + "/test/speakHost", { command: "E000" + result.data.mikeNo + "ZZ" });
                    $("#maigan_switch").removeClass("maigan_active");

                } else {

                    $.get(apiUriRoot + "/test/speakHost", { command: "E001" + result.data.mikeNo + "ZZ" });
                    $("#maigan_switch").addClass("maigan_active");
                }

            } else {
                _dmTool.tip.show("获取终端麦秆编号失败!");
            }

        });

    },


    // 显示发言列表页面
    showRostrum: function () {
        var str = "";

        if ($(".x1").position().left > 0) {
            $(".x1Btn").click();
        }

        _dmApi.GetBusData().GetparagraphAllList({ meetingId: _dmStore.meeting.nowmeeting.id }, function (result) {

            if (result.code == 0) {


                for (var i = 0; i < result.data.length; i++) {
                    if (result.data[i].user.id == _dmApi.user.id) {
                        str += '<div class="rostrumCBItem itemR" data-id=' + result.data[i].id + '>'
                    } else {
                        str += '<div class="rostrumCBItem itemL" data-id=' + result.data[i].id + '>'
                    }
                    // str +='<div class="rostrumCBItem itemL">'
                    str += ' <div class="rostrumCBItemP">'
                    str += '     <img src="minutes/images/changesPresenterTCItemI3.png" alt="">'
                    if (result.data[i].user.id == _dmApi.user.id) {
                        str += '     <span>我</span>'

                    } else {
                        str += '     <span>' + result.data[i].user.nickname + '</span>'
                    }

                    str += ' </div>'
                    str += ' <div class="rostrumCBItemT">'
                    str += '     <div class="arrows"></div>'
                    str += '     <div class="rostrumCBItemTime">' + result.data[i].createTime + '</div>'
                    str += '     <div class="rostrumCBItemTit">'
                    for (var j = 0; j < result.data[i].voiceSentences.length; j++) {
                        str += '     <span data-mark=' + result.data[i].voiceSentences[j].mark + ' >' + result.data[i].voiceSentences[j].text + '</span>'
                    }
                    str += '     </div>'
                    str += ' </div>'
                    str += '</div>'
                }

                $(".rostrumCB").html(str);

                // 页面滚动到最低部
                asrUi.rostrumScrollBottom();

            }
        })

        // }
        // })

        $(".rostrum").show();

        dm.runAnimation(".rostrum", "pagein", "", { "opacity": "1", "-webkit-transform": " scale(1)" }, function () {
            // $(".mainContentDiv").animate({ "opacity": "1" });
            // dm.openContent(data.nickname, data.pagetype, 1, '');
            $(".rostrumCT>img").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {
                dm.closeBoxFun("rostrum");
                if ($(".x1").position().left < 0) {
                    $(".x1Btn").click();
                }

            }));
        });

        dm.runAnimation(".rostrum>div", "pagebig1", "", { "opacity": "1", "-webkit-transform": " scale(1)" });
    },

    //实时显示到发言记录
    realTimeShowRostrum: function (params) {

        var userId = params.userId;
        var paragraphId = params.paragraphId;
        var mark = params.mark;
        var text = params.text;
        var finished = params.finished;

        //段落是否已经在列表中
        var paragraphElement = $(".rostrumCBItem[data-id='" + paragraphId + "']");
        if (paragraphElement.length != 0) {

            //防止重复渲染，只保留一个段落
            for (let i = 0; i < paragraphElement.length - 1; i++) {
                $(paragraphElement).remove();
            }

            //句子是否已经在段落中
            var sentenceElemet = $(".rostrumCBItem[data-id='" + paragraphId + "'] .rostrumCBItemTit").find("span[data-mark=\"" + mark + "\"]");

            //句子已存在
            if (sentenceElemet.length != 0) {

                //非中间数据
                if (finished) {

                    _dmApi.GetBusData().GetSentenceInfo({
                        paragraphId: paragraphId,
                        sentenceMark: mark
                    }, function (result) {

                        if (result.code == 0) {

                            var sentenceInfo = result.data;

                            sentenceElemet.attr("data-spanid", sentenceInfo.id);
                            sentenceElemet.attr("data-begin", sentenceInfo.beginTimestamp);
                            sentenceElemet.attr("data-end", sentenceInfo.endTimestamp);
                            sentenceElemet.css({
                                "color": "rgba(68,68,68,1)",
                                "pointer-events": "auto"
                            });
                            sentenceElemet.html(text);
                        }


                    });
                } else {
                    sentenceElemet.html(text);
                }
            }
            //句子不存在
            else {

                var html;

                if (finished) {
                    html = "<span style='color:rgba(68,68,68,1);pointer-events:none' data-mark=\"" + mark + "\">" + text + "</span>"
                } else {
                    html = "<span style='color:#ff9393; pointer-events:none' data-mark=\"" + mark + "\">" + text + "</span>"
                }

                $(".rostrumCBItem[data-id='" + paragraphId + "'] .rostrumCBItemTit").append(html);
            }

        } else {

            _dmApi.GetBusData().GetParagraphInfo({ paragraphId: paragraphId }, function (result) {

                if (result.code == 0) {

                    var paragraphInfo = result.data;

                    _dmApi.GetBusData().GetSpecifiedUserInfo({ userId: userId }, function (result) {

                        if (result.code == 0) {

                            var userInfo = result.data;
                            var isMeClass = _dmApi.user.id == userId ? "itemR" : "itemL";
                            var avatarPath = result.data.avatarPath ? result.data.avatarPath : "minutes/images/changesPresenterTCItemI3.png";
                            var html =
                                "<div class=\"rostrumCBItem " + isMeClass + "\" data-id=" + paragraphInfo.id + ">" +
                                "	<div class=\"rostrumCBItemP\"><img src=\"" + dm.userImg(avatarPath) + "\" alt=\"\"> <span>" + userInfo.nickname + "</span></div>\n" +
                                "	<div class=\"rostrumCBItemT\">\n" +
                                "		<div class=\"arrows\"></div>\n" +
                                "		<div class=\"rostrumCBItemTime\">" + paragraphInfo.createTime + "</div>\n" +
                                "		<div class=\"rostrumCBItemTit\">\n";



                            if (finished) {
                                html += "<span style='color:rgba(68,68,68,1);pointer-events:none' data-mark=\"" + mark + "\">" + text + "</span>"
                            } else {
                                html += "<span style='color:#ff9393; pointer-events:none' data-mark=\"" + mark + "\">" + text + "</span>"
                            }

                            html += "	</div>\n";
                            html += "</div>";

                            $("#rostrum .rostrumCB").append(html);

                        }
                    });
                }

            });
        }

        // 页面滚动到最低部
        asrUi.rostrumScrollBottom();

    },





    /**
     * 初始化
     * @param meetingId
     *
     * @param commSocket
     */
    init: function (meeting, user, commSocket) {

        //初始化当前会议信息
        dmInfo.nowMeeting = {
            id: meeting.id,
            name: meeting.meetingName,
        };

        //初始化当前参会用户信息
        dmInfo.nowUser = {
            id: user.id,
            topicUserId: user.topicUserId,
            nickname: user.nickName,
        };

        //初始化websocket对象
        dmInfo.commSocket = commSocket;

        //获取当前参会了用户列表
        // busData.getData().attendUsers({meetingId: dmData.meeting.id}, function (result) {

        //     if (result.code == 0) {
        //         minutes.attendUsers = result.data
        //         asrUi.initialize();
        //     }
        // })
    },

    initMeetingminutes: function () {

        // asrLogic.asrLogicData=asrLogicData
        // 语音条如果显示就让它收回去
        if ($(".x1").position() && $(".x1").position().left > 0) {
            $(".x1Btn").click();
        }
        //显示会议记录页面
        // $(".mian").show();
        // 通知客户端不在首页页面
        // ispagehome(false);
        //顶部菜单不重复置顶
        // wiHideBar();

        $(".captionTC").html(_dmStore.meeting.nowmeeting.meetingName)

        //获取当前参会了用户列表 接口还没有移植 暂时用原有的数据 处理后使用
        // _dmApi.attendUsersFun({meetingId: _dmStore.meeting.nowmeeting.id}, function (result) {
        //     if (result.code == 0) {
        //         minutes.attendUsers = result.data
        //         asrUi.initialize();
        //     }
        // })
        minutes.attendUsers = []
        var userList = _dmStore.user.userList
        for (var i = 0; i < userList.length; i++) {
            userList[i].id = userList[i].id
            userList[i].nickname = userList[i].user.nickname
            userList[i].topicUserId = userList[i].topicId
            minutes.attendUsers.push(userList[i])
        }

        asrUi.initialize();

    },

    initMeetingminutesHide: function () {
        // 语音条如果显示就让它收回去
        // if($(".x1").position() && $(".x1").position().left>0){
        //     $(".x1Btn").click();
        // }
        // //显示会议记录页面
        // $(".mian").show();
        //顶部菜单不重复置顶
        // wiHideBar();
        $(".captionTC").html(dmData.nowMeeting.meetingName)

        //获取当前参会了用户列表
        // _dmApi.GetBusData().GetAttendUsers({meetingId: _dmStore.meeting.nowmeeting.id}, function (result) {

        //     if (result.code == 0) {
        //         minutes.attendUsers = result.data
        //         asrUi.initialize();
        //     }
        // })

    },


    /**
     * 编辑段落
     */
    receiveEditParagraphSocket: function (params) {

        //如果当前操作人不是自己
        if (params && params.paragraphId && params.userId != _dmApi.user.id) {

            //段落元素
            var paragraphElement = $(".noPresenterTCItem[data-id=" + params.paragraphId + "]");

            if (params.editState) {

                minutes.title = $(paragraphElement).find(".rightEditText").html()

                minutes.pitchChanges = false;

                //已被该用户占用
                if ($(paragraphElement).attr("data-editUserId") == params.userId) {
                    return;
                }

                //设置禁止编辑
                $(paragraphElement).addClass("redact");
                $(paragraphElement).find(".rightEditText").html("编辑中（" + params.userNickname + "）");
                $(paragraphElement).attr("data-editUserId", params.userId);
            }
            //解除占用
            else {

                if (minutes.pitchChanges) {
                    $(paragraphElement).find(".rightEditText").removeClass("noEditor").prev().show();
                    $(paragraphElement).find(".rightEditText").html("已编辑（" + params.userNickname + "）");
                } else {
                    $(paragraphElement).find(".rightEditText").html(minutes.title);
                }

                //设置进制编辑
                $(paragraphElement).removeClass("redact");
                // $(paragraphElement).find(".rightEditText").html("未编辑");
                $(paragraphElement).attr("data-editUserId", "");

            }
        }
    },

    /**
     * 发送编辑段落socket命令
     */
    sendEditParagraphSocket: function (params) {

        if (minutes.voiceMeeting == "X1" && !minutes.isAdminSave && params.paragraphId == minutes.saveConId) {
            return false
        }

        // console.log("发送编辑段落socket命令", params);

        var pamas = {}
        pamas.paragraphId = params.paragraphId
        pamas.editState = params.editState
        pamas.userId = _dmApi.user.id
        pamas.userNickname = _dmApi.user.nickname

        minutes.send.asrParagraphEdit(pamas)

    },


    /**
     * 发送编辑段落内容的socket命令
     */
    changesConSocket: function (params) {

        // console.log("发送编辑段落内容的socket命令", params);

        if (minutes.voiceMeeting == "X1" && !minutes.isAdminSave && params.id == minutes.saveConId) {
            return false
        }

        minutes.send.asrChangesConEdit(params)

    },

    // 获取到当他人编辑内容时的同步进行更改
    getDataChanges: function (data) {
        //如果当前操作人不是自己
        if (data && data.userId != _dmApi.user.id) {
            minutes.pitchChanges = true;
            $(".noPresenterTCItem").each(function (index, item) {
                if ($(item).attr("data-id") == data.id) {
                    $(item).find(".noPresenterTCItemRBCon span").each(function (indexs, items) {
                        for (var i = 0; i < data.updateSentences.length; i++) {
                            // if(data.updateSentences[i].id==undefined){
                            //     return false;
                            // }
                            if (data.updateSentences[i].mark == $(items).attr("data-mark")) {
                                $(items).html(data.updateSentences[i].text)
                            }
                        }
                    })
                }
            })
        }
    },

    /**
     * 发送更换人员的socket命令
     */
    changesStaffSocket: function (params) {

        minutes.send.asrChangesStaffEdit(params)

    },

    // 当他人更换人员时触发的方法内容
    getStaffChanges: function (data) {
        $(".noPresenterTCItem").each(function (index, item) {
            if ($(item).attr("data-id") == data.paragraphId) {
                for (var i = 0; i < minutes.attendUsers.length; i++) {
                    if (minutes.attendUsers[i].id == data.userId) {
                        $(item).find(".noPresenterTCItemLN").html(minutes.attendUsers[i].nickname)
                        $(item).find(".noPresenterTCItemLG").attr("data-userId", minutes.attendUsers[i].id)
                        $(item).find(".noPresenterTCItemLI").attr("data-userId", minutes.attendUsers[i].id)

                    }
                }
            }

        })
    },

    /**
     * 发送删除内容的socket命令
     */
    changesDeleteSocket: function (params) {
        minutes.send.asrChangesDeleteEdit(params)
    },

    getDeletechanges: function (data) {

        $(".noPresenterTCItem").each(function (index, item) {
            if ($(item).attr("data-id") == data.paragraphId) {
                $(item).remove();
                if ($(".noPresenterTCItem").length == 0) {
                    //当列表无数据时的内容显示
                    asrUi.noDataShow();
                }
            }

        })

    },

    /**
     * 发送添加新内容的socket命令
     */
    changesAddSocket: function (params) {

        minutes.send.asrChangesAddEdit(params)

    },

    getAddchanges: function (data) {

        // 如果在简报人员中添加段 是不会被渲染上去的
        if (dmLogic.isBriefing()) {
            return false;
        }


        if (data.prevId == null) {

            $(".noPresenterTC").html("")
            if ($(".noPresenterT").scrollTop() == 0) {
                $(".noPresenterT").scrollTop(1)
            }
            // $(".noPresenterTC").append(data.dataCon);
            $(".noPresenterTC").prepend(data.dataCon);

            // 委员判断是否是属于他的内容如果是显示批示信息不然就隐藏
            if (dmLogic.isStandingRole()) {
                $(".noPresenterTCItem").each(function (index, item) {
                    if ($(item).attr("data-id") == data.prevId) {
                        var obj = $(item).next();
                        obj.find(".noPresenterTCItemLG").hide();
                        obj.find(".apply_comment").remove();
                    }
                })

                $(".noPresenterTCItemRBCon").attr("contenteditable", "false")

                return false;
            }

            // 加载点击事件
            asrUi.btnFun()
            // 页面有新内容添加要加载的其中的状态属性按钮
            asrUi.state()
            // 加载焦点等触发事件
            asrUi.blur();

            return false
        }


        $(".noPresenterTCItem").each(function (index, item) {

            if ($(item).attr("data-id") == data.prevId) {
                $(item).after(data.dataCon);

                // 简报隐藏处 以签字外的信息
                if (dmLogic.isBriefing()) {
                    $(".time").nextAll().hide();
                }


                // 委员和简报隐藏左上放人员提示
                if (dmLogic.isBriefing() || dmLogic.isStandingRole()) {
                    $(".noPresenterTCItemRBTItR").hide()
                }


                // 委员判断是否是属于他的内容如果是显示批示信息不然就隐藏
                if (dmLogic.isStandingRole()) {
                    $(".noPresenterTCItem").each(function (index, item) {
                        if ($(item).attr("data-userId") != _dmApi.user.id) {
                            $(item).find(".time").nextAll().hide();
                        }

                        if ($(item).attr("data-id") == data.prevId) {
                            var obj = $(item).next();
                            obj.find(".noPresenterTCItemLG").hide();
                            obj.find(".apply_comment").remove();
                        }
                    })

                    $(".noPresenterTCItemRBCon").attr("contenteditable", "false")

                    return false

                }



                // 加载点击事件
                asrUi.btnFun()
                // 页面有新内容添加要加载的其中的状态属性按钮
                asrUi.state()
                // 加载焦点等触发事件
                asrUi.blur();
            }
        })

    },

    /**
     * 发送换段的内容的socket命令
     */
    changesSwitchSocket: function (params) {

        minutes.send.asrChangesSwitchEdit(params)
    },

    getSwitchchanges: function (data) {

        // 如果在简报人员中换段 是不会被渲染上去的
        if (dmLogic.isBriefing()) {
            return false;
        }

        $(".noPresenterTCItem").each(function (index, item) {
            if ($(item).attr("data-id") == data.prevId) {

                $(item).after(data.dataCon);
                $(item).remove();

                // 简报隐藏处 以签字外的信息
                if (dmLogic.isBriefing()) {
                    $(".time").nextAll().hide();
                }


                // 委员和简报隐藏左上放人员提示
                if (dmLogic.isBriefing() || dmLogic.isStandingRole()) {
                    $(".noPresenterTCItemRBTItR").hide()
                }

                // 委员判断是否是属于他的内容如果是显示批示信息不然就隐藏
                if (dmLogic.isStandingRole()) {
                    $(".noPresenterTCItem").each(function (index, item) {
                        if ($(item).attr("data-userId") != _dmApi.user.id) {
                            $(item).find(".time").nextAll().hide();
                        }
                    })

                    $(".noPresenterTCItemLG").hide();
                    $(".noPresenterTCItemRBCon").attr("contenteditable", "false")


                    return false
                }




                // 加载点击事件
                asrUi.btnFun()
                // 页面有新内容添加要加载的其中的状态属性按钮
                asrUi.state()
                // 加载焦点等触发事件
                asrUi.blur();
            }
        })

    },


    /***
     * 实时显示到会议记录中
     */
    realTimeShowMeetingRecord: function (params) {


        var userId = params.userId;
        var paragraphId = params.paragraphId;
        var mark = params.mark;
        var text = params.text;
        var finished = params.finished;

        //段落是否已经在列表中
        var paragraphElement = $(".noPresenterTCItem[data-id='" + paragraphId + "']");
        if (paragraphElement.length != 0) {

            //防止重复渲染，只保留一个段落
            for (let i = 0; i < paragraphElement.length - 1; i++) {
                $(paragraphElement).remove();
            }

            //句子是否已经在段落中
            var sentenceElemet = $(".noPresenterTCItem[data-id='" + paragraphId + "'] .noPresenterTCItemRBCon").find("span[data-mark=\"" + mark + "\"]");

            //句子已存在
            if (sentenceElemet.length != 0) {
                if ($($(".noPresenterTC .noPresenterTCItem")[0]).attr("data-id") != paragraphId) {
                    $(".noPresenterTC").prepend($(".noPresenterTCItem[data-id=" + paragraphId + "]")[0])
                }


                //非中间数据
                if (finished) {

                    _dmApi.GetBusData().GetSentenceInfo({
                        paragraphId: paragraphId,
                        sentenceMark: mark
                    }, function (result) {
                        var sentenceInfo = result.data;

                        sentenceElemet.attr("data-spanid", sentenceInfo.id);
                        sentenceElemet.attr("data-begin", sentenceInfo.beginTimestamp);
                        sentenceElemet.attr("data-end", sentenceInfo.endTimestamp);
                        sentenceElemet.css({
                            "color": "rgba(68,68,68,1)",
                            "pointer-events": "auto"
                        });
                        sentenceElemet.html(text);
                        // 双击播放音频事件
                        asrUi.palyAudioSpan();
                    });
                } else {
                    sentenceElemet.html(text);
                }
            }
            //句子不存在
            else {

                var html;

                if (finished) {
                    html = "<span style='color:rgba(68,68,68,1);pointer-events:none' data-mark=\"" + mark + "\">" + text + "</span>"
                } else {
                    html = "<span style='color:#ff9393; pointer-events:none' data-mark=\"" + mark + "\">" + text + "</span>"
                }

                $(".noPresenterTCItem[data-id='" + paragraphId + "']").addClass("prohibit")
                $(".noPresenterTCItem[data-id='" + paragraphId + "'] .noPresenterTCItemRBCon").append(html);

            }

        } else {

            _dmApi.GetBusData().GetParagraphInfo({ paragraphId: paragraphId }, function (result) {

                var paragraphInfo = result.data;

                if (dmLogic.isStandingRole()) {
                    var contenteditable = false
                } else {
                    var contenteditable = true
                }

                _dmApi.GetBusData().GetSpecifiedUserInfo({ userId: userId }, function (result) {

                    var userInfo = result.data;
                    var html = ""
                    html += "<div class=\"noPresenterTCItem prohibit\" data-id=\"" + paragraphInfo.id + "\" data-userId=\"" + userId + "\">\n"
                    html += "	<div class=\"noPresenterTCItemL\">\n"
                    html += "		<div class=\"noPresenterTCItemLI\" data-userId=\"" + userInfo.id + "\"></div>\n"
                    html += "		<span class=\"noPresenterTCItemLN\" data-userId=\"" + userInfo.id + "\">" + userInfo.nickname + "<span>\n"
                    html += "		</span></span> \n"
                    if (dmLogic.isSecretary()) {
                        html += "		<span class=\"noPresenterTCItemLG\" data-userId=\"" + userInfo.id + "\"><span></span>更换</span>\n"
                    }

                    html += "	</div>\n"
                    html += "	<div class=\"noPresenterTCItemR\">\n"
                    html += "		<div class=\"noPresenterTCItemRT\"></div>\n"
                    html += "		<div class=\"noPresenterTCItemRB\">\n"
                    html += "			<div class=\"noPresenterTCItemRBTIt\">\n"
                    html += "				<div class=\"noPresenterTCItemRBTItL\">\n"
                    html += "				<span class=\"time\">" + paragraphInfo.createTime + "</span>\n"
                    html += "				</div>\n"
                    if (dmLogic.isSecretary()) {
                        html += "				<div class=\"noPresenterTCItemRBTItR\">\n"
                        html += "					<div style='display:none'></div>\n"
                        html += "				<span class=\"rightEditText noEditor\" data-editUserId=\"\">未编辑</span></div>\n"

                    }
                    html += "			</div>\n"
                    html += "			<div contenteditable=" + contenteditable + " class=\"noPresenterTCItemRBCon\" data-userId=\"" + userInfo.id + "\">\n"

                    if (finished) {
                        html += "<span style='color:rgba(68,68,68,1);pointer-events:none' data-mark=\"" + mark + "\">" + text + "</span>"
                    } else {
                        html += "<span style='color:#ff9393; pointer-events:none' data-mark=\"" + mark + "\">" + text + "</span>"
                    }

                    html += "			</div>\n"
                    html += "			<div class=\"noPresenterTCItemRBAud\"></div>\n"




                    if (dmLogic.isSecretary()) {

                        html += "			<span class=\"frequency\" data-aduiourl=\"" + paragraphInfo.voiceUrl + "\">\n"
                        html += "				<img src=\"images/asr/video.png\" alt=\"\">\n"
                        html += "				<div>播放音频</div>\n"
                        html += "			</span>\n"
                    }




                    html += "		</div>\n"
                    html += "	</div>\n"
                    html += "</div>";

                    if ($(".noPresenterTCItem").length == 0) {
                        $(".noPresenterTC").html(html);
                    } else {
                        if ($(".noPresenterT").scrollTop() == 0) {
                            $(".noPresenterT").scrollTop(1)
                        }
                        // $(".noPresenterTC").append(html);
                        $(".noPresenterTC").prepend(html);
                        $(".noPresenterTC").css({ height: "auto" })
                    }





                    if (!dmLogic.isStandingRole()) {
                        // 加载点击事件
                        asrUi.btnFun()
                        // 加载焦点等触发事件
                        asrUi.blur();
                        // 页面有新内容添加要加载的其中的状态属性按钮
                        asrUi.state()
                    }

                });



            });
        }

        if ($(".noPresenterTCItem[data-id=" + paragraphId + "]").outerHeight(true) > $(".noPresenterT").height() - 150) {
            // 当前添加的数据内容大于页面的高度不在触发滚动事件
        } else {
            // 滚动到最低部
            asrUi.meetingRecordScrollBottom();
        }

        this.addConScroll(paragraphElement)

        if (paragraphElement) { }


        //书记员绑定按钮事件
        if (dmLogic.isSecretary()) {
            // 页面有新内容添加要加载的其中的状态属性按钮
            asrUi.state()
        }
    },


    //添加内容过多的话自动滚动
    addConScroll: function (item) {
        var height = item.outerHeight(true);
        var allHeight = $(".noPresenterT").outerHeight(true)



        if (height > allHeight && $(".noPresenterT").scrollTop() + allHeight < height) {
            $(".noPresenterT").scrollTop(height - allHeight + 200)
        }
    },

    //申请批示
    applyComment: function (paragraphId, callback) {

        _dmApi.GetBusData().SetApplyComment({ paragraphId: paragraphId }, function (result) {

            if (callback) {
                callback(result);
            }
        });

    },

    //保存批示
    saveComment: function (paragraphId, commentData, signData, userId, callback) {

        _dmApi.GetBusData().SetSaveComment({ paragraphId: paragraphId, commentData: commentData, signData: signData, userId: userId }, function (result) {

            if (callback) {
                callback(result);
            }
        });

    },

    //段落签名
    paragraphSignature: function (paragraphId, callback) {

        _dmApi.GetBusData().SetParagraphSignature({ paragraphId: paragraphId }, function (result) {

            if (callback) {
                callback(result);
            }

        });

    },

    /**
     * 发送获取正在编辑的内容的信息的socket命令
     */
    changesRedactSocket: function (params) {

        minutes.send.asrChangesRedactEdit(params)

    },

    /***
     * 发送段落意见状态更改
     */
    sendChangesoParagraphOpinion: function (params) {
        minutes.send.asrChangesOpinion(params)
    },


    /***
     * 接收段落意见状态更改
     */
    receiveChangesoParagraphOpinion: function (params) {

        var paragraphId = params.paragraphId;
        var speakUserId = params.speakUserId;
        var opinionStatus = params.opinionStatus;
        var commentUrl = params.commentUrl;

        if (paragraphId && opinionStatus && speakUserId) {

            //段落元素
            var paragraphElement = $(".noPresenterTCItem[data-id=" + params.paragraphId + "]");

            //修订稿
            if (opinionStatus == minutes.opinionStatus.REVISE_DRAFT) {


                //发言人为当前用户
                if (speakUserId == _dmApi.user.id) {

                    if (dmLogic.isStandingRole()) {
                        dm.showtooltip(dmData.nowUser.nickName + "委员,您有一条待批示的发言", function () {
                            // 自动页面跳转和点击
                            asrUi.noPresenterTLeftClick(speakUserId, function () {
                                asrUi.getDataCon(paragraphId);
                            })


                        });
                    }

                    if (minutes.searchOpinionStatus == minutes.opinionStatus.REVISE_DRAFT) {
                        // 获取待审批录音的数据
                        asrUi.getParagraphList([_dmApi.user.id]);
                    } else {
                        // 获取录音的数据
                        asrUi.getParagraphList(minutes.searchUserIds);
                    }

                }

                //当前用户为书记员
                if (dmLogic.isSecretary()) {
                    //设置不能修改
                    asrUi.addProhibit(paragraphId);
                    //隐藏申请批示按钮
                    $(paragraphElement).find(".apply").hide();
                    //隐藏查看批示按钮
                    $(paragraphElement).find(".view_comment").hide();
                    //添加批示中按钮
                    // $(paragraphElement).find(".noPresenterTCItemRBTItL").append("<span class=\"typeP written\">待批示</span>");
                }



            }
            //初稿
            else if (opinionStatus == minutes.opinionStatus.FIRST_DRAFT) {

                //当前用户为书记员
                if (dmLogic.isSecretary()) {

                    dm.showtooltip("您有一条待修订的发言", function () {
                        // 自动页面跳转和点击
                        $(".noPresenterTLeft>div[data-id=" + speakUserId + "]").click();
                        asrUi.getDataCon(paragraphId);
                    });

                    //设置能修改
                    asrUi.removeProhibit(paragraphId);

                    //隐藏待批示按钮
                    // $(paragraphElement).find(".written").hide();
                    // //添加申请批示按钮
                    // $(paragraphElement).find(".noPresenterTCItemRBTItL").append("<span class=\"typeP apply apply_comment\">申请批示</span>");
                    // //添加查看批示按钮
                    // $(paragraphElement).find(".noPresenterTCItemRBTItL").append("<span class=\"typeP examine view_comment\" data-commenturl=\""+commentUrl+"\">查看批示</span>");


                }

            }
            //终稿
            else {

                //判断如果是委员
                if (dmLogic.isStandingRole()) {
                    //发言人为当前用户
                    if (speakUserId != _dmApi.user.id) {
                        //显示已签字签名
                        asrUi.instructionsTrue(paragraphId);
                    }
                }

                if (dmLogic.isSecretary()) {

                    //隐藏待批示按钮
                    $(paragraphElement).find(".written").hide();
                    //添加已签字按钮
                    $(paragraphElement).find(".noPresenterTCItemRBTItL").append("<span class=\"typeP signature\">已签字</span>");
                    //显示已签字签名
                    asrUi.instructionsTrue(paragraphId);

                }

                //简报员
                if (dmLogic.isBriefing()) {
                    // 获取录音的数据
                    asrUi.getParagraphList(minutes.searchUserIds);
                }

            }

            if (dmLogic.isSecretary()) {

                // 页面有新内容添加要加载的其中的状态属性按钮
                asrUi.state()

            }
        }
    },

    getRedactchanges: function (data) {
        asrLogic.sendEditParagraphSocket({
            paragraphId: $(".noPresenterTCItem.amend").attr("data-id"),
            editState: true
        })

    },

    //语音转译完毕处理
    asrCompleteHandle: function (params) {
        var paragraphId = params.paragraphId;
        if (dmLogic.isSecretary()) {
            $(".noPresenterTCItem").each(function (index, item) {
                if ($(item).attr("data-id") == paragraphId) {
                    if (!$(item).find(".apply_comment").is(":visible")) {
                        // TODO params.isDelete == true
                        if (params.isDelete) {
                            $(item).remove()
                        } else {
                            // $(item).find('.noPresenterTCItemRBTItL').append('<span class="typeP apply apply_comment">申请批示</span>')
                            // 页面有新内容添加要加载的其中的状态属性按钮
                            asrUi.state()
                        }

                    }

                }
            })
        }

    },

    //发送结束语音识别命令
    sendAsrClose() {

        try {
            // _commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("asrClose", JSON.stringify({mac:_dmApi.node.mac}), null,null,null,null, [dmData.clientType.ASR_SERVICE],"Allow");
        } catch (e) {
        }
    },


    // 讯飞发送数据单独处理
    iFlytekDataDispose(data) {
        var dataObj = JSON.parse(unescape(data.txt));
        minutes.isSpeak = data.userId
        // if (minutes.recordArrObj.length == 0 &&  dataObj.type === "1") {
        //     minutes.recordArrObj.push({ id: minutes.isSpeak, txt: "" ,type:dataObj.type})
        // }
        if (dataObj.type === "1" && dataObj.message != "") {
            minutes.recordArrObj.push({ id: minutes.isSpeak, txt: "", type: dataObj.type })
        }
        // 当前用户发言内容
        var nowUserTxt = minutes.recordArrObj[minutes.recordArrObj.length - 1].txt;
        // 最后词是检验还是完成，0校验中
        if (nowUserTxt.indexOf(" ") != -1) {
            nowUserTxt = nowUserTxt.substring(0, nowUserTxt.indexOf(" "));
        }
        minutes.recordArrObj[minutes.recordArrObj.length - 1].txt = nowUserTxt + (dataObj.type === "0" ? " " : "") + dataObj.message;

        // if(dataObj.type === "1" && dataObj.message!=""){
        //     minutes.recordArrObj.push({ id: minutes.isSpeak, txt: "",type:dataObj.type })
        // }

        if (true) {
            // 字幕条内容DOM对象
            var x1ZmObj = $(".x1>div");
            if (dataObj.type === "1") {
                x1ZmObj.find("#subtitles").html("")
                x1ZmObj.find("#subtitles1").append(dataObj.message)


                if ($(".caption").hasClass("active")) {
                    // 当前发言人员 发言样式
                    $(".noPresenterTLeft>div").removeClass("statement1")
                    $(".noPresenterTLeft>div[data-id=" + minutes.isSpeak + "]").addClass("statement1")
                }

                if ($(".caption").hasClass("active") && $(".noPresenterTLeft>div.showCrew").attr("data-id") == minutes.isSpeak) {

                    if (asrLogic.judgeDiv() != 'no') {


                        $($(".noPresenterTCItem")[minutes.saveIndex]).find(".noPresenterTCItemRBCon>span.checkoutData").html("")


                        $($(".noPresenterTCItem")[minutes.saveIndex]).find(".noPresenterTCItemRBCon>span:not('.checkoutData')").addClass("winData")


                        $($(".noPresenterTCItem")[minutes.saveIndex]).find(".noPresenterTCItemRBCon>span.winData").append(dataObj.message)
                    }


                    if ($(".noPresenterTCItem.now").is(":visible") && asrLogic.judgeDiv() == 'no') {
                        $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.checkoutData").html("")
                        $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.winData").append(dataObj.message)
                    }
                }


            } else {
                x1ZmObj.find("#subtitles").html(dataObj.message)

                if ($(".caption").hasClass("active") && $(".noPresenterTLeft>div.showCrew").attr("data-id") == minutes.isSpeak) {

                    if (asrLogic.judgeDiv() != 'no') {

                        if ($($(".noPresenterTCItem")[minutes.saveIndex]).find(".noPresenterTCItemRBCon>span.checkoutData").length == 0) {
                            $($(".noPresenterTCItem")[minutes.saveIndex]).find(".noPresenterTCItemRBCon").append("<span class='checkoutData'></span>")
                        }


                        $($(".noPresenterTCItem")[minutes.saveIndex]).find(".noPresenterTCItemRBCon>span.checkoutData").html("")


                        // $($(".noPresenterTCItem")[asrLogic.judgeDiv()]).find(".noPresenterTCItemRBCon>span").addClass("checkoutData")


                        $($(".noPresenterTCItem")[minutes.saveIndex]).find(".noPresenterTCItemRBCon>span.checkoutData").append(dataObj.message)
                    }

                    if ($(".noPresenterTCItem.now").is(":visible") && asrLogic.judgeDiv() == 'no') {
                        $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.checkoutData").html("")
                        $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.checkoutData").append(dataObj.message)
                    }
                }
            }
        }

        // 
        if ($(".caption").hasClass("active") && $(".noPresenterTCItem.now").length == 0) {
            // 渲染历史数据
            asrLogic.iFlytekDataChanges()
        }


    },

    // 判断是否有
    judgeDiv() {

        var num = 0
        var data = "no"
        if (minutes.saveConId == null) {
            return data
        }

        $(".noPresenterTC .noPresenterTCItem").each(function (index, item) {

            if ($(item).attr("data-id") == minutes.saveConId && $(item).attr("data-userId") == minutes.isSpeak) {
                $(item).addClass("now")
                minutes.saveIndex = index
                data = "yes"
                return data
            } else {
                num++
            }

            if (num == $(".noPresenterTC .noPresenterTCItem").length) {
                return data
            }
        })
    },


    GetBusDataCon(meetingId, preParagraphId, userId, text, isCover, callBack) {
        _dmApi.addXunFeiVoiceX1DataFun({
            meetingId: meetingId,
            preParagraphId: preParagraphId,
            userId: userId,
            text: text,
            isCover: isCover
        }, function (result) {

            if (result.code == 0) {
                var pamas = {}
                pamas.preParagraphId = result.data
                minutes.isAllow = true
                pamas.userId = _dmApi.user.id

                minutes.send.controlSave(pamas)

                if (callBack) {
                    callBack(result.data)
                }

            }

        })
    },


    // 全局方法定时自动保存内容
    setTimeoutSave() {

        if (_dmStore.user.isHost && minutes.isAdminSave) {

            dm.setTimeoutSave = setTimeout(function () {
                if ($(".noPresenterTLeft>div.showCrew").attr("data-id") == minutes.isSpeak && $(".caption").hasClass("active")) {
                    asrLogic.countDownSave();
                } else {
                    asrLogic.nocountDownSave();
                }
                this.setTimeoutSave();
            }, 600000)
        }

    },


    // 不在当前页面时保存的数据
    nocountDownSave(type, callBack) {
        if (_dmStore.user.isHost && minutes.isAdminSave) {
            if (minutes.recordArrObj.length != 0) {
                var preParagraphId = minutes.saveConId
                var userId = minutes.isSpeak
                var text = ""
                var meetingId = _dmStore.meeting.nowmeeting.id
                minutes.recordArrObj.forEach(function (item, index) {
                    text = text + item.txt
                })

                if (type == 1) {
                    minutes.recordArrObj = []
                }

                asrLogic.GetBusDataCon(meetingId, preParagraphId, userId, text, false, function (res) {
                    // $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.winData").attr("data-spanid",res);
                    // $(".noPresenterTCItem.now").removeClass("now")

                    minutes.recordArrObj = []
                    if (type == 1) {
                        minutes.saveConId = null
                    } else {
                        minutes.saveConId = res
                    }

                    if (callBack) {
                        callBack()
                    }

                })


            }
        }

    },

    // 切换人员后操作数据
    layoutData(isSpeak) {
        if (_dmStore.user.isHost) {
            if ($(".noPresenterTLeft>div.showCrew").attr("data-id") == minutes.isSpeak && $(".caption").hasClass("active")) {
                asrLogic.countDownSave(1);
            } else {
                asrLogic.nocountDownSave(1);
            }
            minutes.isSpeak = isSpeak
        }

    },

    // 当前页面保存保存数据内容
    countDownSave(type, callBack) {
        if (_dmStore.user.isHost && minutes.isAdminSave) {
            if ($(".noPresenterTCItem.now").length != 0) {
                var preParagraphId = null
                if ($(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.winData").attr("data-spanid") != undefined) {
                    preParagraphId = $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.winData").attr("data-spanid")
                }

                var userId = $(".noPresenterTLeft .showCrew").attr("data-id")
                var text = $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.winData").html()
                var meetingId = _dmStore.meeting.nowmeeting.id

                if (type == 1) {
                    minutes.recordArrObj = []
                }

                asrLogic.GetBusDataCon(meetingId, preParagraphId, userId, text, true, function (res) {

                    $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.winData").attr("data-spanid", res);
                    // $(".noPresenterTCItem.now").removeClass("now")
                    if (type == 1) {
                        minutes.saveConId = null
                        $(".noPresenterTCItem.now").removeClass("now")
                    } else {
                        minutes.saveConId = res
                    }

                    if (callBack) {
                        callBack()
                    }

                })
            }

        }

    },

    // 如果当前页面是会议纪录后触发的内容
    iFlytekDataChanges() {
        if (minutes.recordArrObj.length != 0) {
            minutes.recordArrObj.forEach(function (item, index) {
                if ($(".noPresenterTLeft>div.showCrew").attr("data-id") == item.id) {

                    var nickname = $(".noPresenterTLeft>div.showCrew>span").html()

                    if ($(".noPresenterTCItem.now").is(":visible") || ($(".noPresenterTCItem").attr("data-id") == minutes.saveConId && $(".noPresenterTCItem").attr("data-userId") == item.id)) {
                        $(".noPresenterTCItem.now").find(".noPresenterTCItemRBCon>span.winData").append(item.txt)
                    } else {
                        var html = ""
                        html += "<div class=\"noPresenterTCItem now\"  data-userId=\"" + item.id + "\" data-preParagraphId=\"" + minutes.saveConId + "\">\n"
                        html += "	<div class=\"noPresenterTCItemL\">\n"
                        html += "		<div class=\"noPresenterTCItemLI\" data-userId=\"" + item.id + "\"></div>\n"
                        html += "		<span class=\"noPresenterTCItemLN\" data-userId=\"" + item.id + "\">" + nickname + "<span>\n"
                        html += "		</span></span> \n"
                        //  if(dmLogic.isSecretary()){
                        //     html +=  "		<span class=\"noPresenterTCItemLG\" data-userId=\"" + userInfo.id + "\"><span></span>更换</span>\n" 
                        //  }

                        html += "	</div>\n"
                        html += "	<div class=\"noPresenterTCItemR\">\n"
                        html += "		<div class=\"noPresenterTCItemRT\"></div>\n"
                        html += "		<div class=\"noPresenterTCItemRB\">\n"
                        html += "			<div class=\"noPresenterTCItemRBTIt\">\n"
                        html += "				<div class=\"noPresenterTCItemRBTItL\">\n"
                        html += "				<span class=\"time\">2020-02-02</span>\n"
                        html += "				</div>\n"
                        // if(dmLogic.isSecretary()){
                        //     html +=   "				<div class=\"noPresenterTCItemRBTItR\">\n" 
                        //     html +=   "					<div style='display:none'></div>\n" 
                        //     html +=   "				<span class=\"rightEditText noEditor\" data-editUserId=\"\">未编辑</span></div>\n" 

                        // }
                        html += "			</div>\n"
                        html += "			<div contenteditable=true class=\"noPresenterTCItemRBCon\" data-userId=\"" + item.id + "\">\n"

                        // if(item.type==1){
                        html += "<span class='winData'>" + minutes.recordArrObj[0].txt + "</span>"
                        // }else{
                        html += "<span class='checkoutData'></span>"
                        // }

                        html += "			</div>\n"
                        html += "			<div class=\"noPresenterTCItemRBAud\"></div>\n"




                        // if(dmLogic.isSecretary()) {

                        //     html +=   "			<span class=\"frequency\" data-aduiourl=\""+paragraphInfo.voiceUrl+"\">\n"
                        //     html +=	"				<img src=\"images/asr/video.png\" alt=\"\">\n"
                        //     html +=	"				<div>播放音频</div>\n"
                        //     html +=	"			</span>\n"
                        // }




                        html += "		</div>\n"
                        html += "	</div>\n"
                        html += "</div>";

                        if ($(".noPresenterTCItem").length == 0) {
                            $(".noPresenterTC").html(html);
                        } else {
                            if ($(".noPresenterT").scrollTop() == 0) {
                                $(".noPresenterT").scrollTop(1)
                            }
                            // $(".noPresenterTC").append(html);
                            $(".noPresenterTC").prepend(html);
                            $(".noPresenterTC").css({ height: "auto" })
                        }
                        $(".noPresenterT").scrollTop(1)
                        // 加载点击事件
                        asrUi.btnFun()
                        // 页面有新内容添加要加载的其中的状态属性按钮
                        asrUi.state()
                        // 加载焦点等触发事件
                        asrUi.blur();

                    }

                }
            })
        }
    },

}

$(function () {
    /** 输出对象集合 */
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
    })
})
export { asrLogic }