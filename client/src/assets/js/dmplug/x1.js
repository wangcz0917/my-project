/*! 讯飞听见 x1 v2.0.1 ~ (c) 2020 zwl */
/*字幕可以设为不显示，要显示会议纪要，先引用字幕，会自助调用纪要相关*/
let _dmApi, _dmTool, _dmStore;

var x1 = {
    x1Status: true,                                     //是否使用字幕功能
    x1RecordStatus: true,                              //是否使用记录功能
    x1RecordDiv: null,                                 //记录默认显示位置
    x1Ip: "192.168.0.82",                              //x1服务器IP地址
    updataPid: -1,                                     //当前会议历史更新序号，与后台通信使用
    sqlUrl: "",                                        //rootPath + "/xunfei/commitXunfeiRecord",                            //提交后台接口地址
    sqlUrlGet: "",                                     // rootPath + "/xunfei/getXunfeiRecordData",                         //获取后台接口地址
    nowData: -1,                                       //当前语句pid
    saveInterval: null,                                //定时保存
    intervalTime: 600000,                              //定时保存 默认60s
    wordNumber: 2,
    nickName: "",//
    //默认开启
    x1StatusNum: 0,                                    //开启状态

    x1LeftNum: 0.0,                                    //字幕定位，隐藏显示时使用

    x1Recorder: {
        libTxt: ""                                      //存档内容
        , checkNum: 2                                   //存档未段验证字数
        , keepTxt: ""                                   //保留待矫正内容
        , showPos: 0                                    //当前已显示语句数
        , defaultName: "主持人"                          //保留待矫正内容
        , nextName: ""                                  //保留待矫正内容
    },


    feedbackNum: 0,                                    //iframe反馈内容 

    //记录文本滚动及编辑状态
    focusStatus: false,                                //是否处于编辑状态
    focusTxt: "",                                      //当前焦点文本    

    //默认开启
    x1StartFun: function () {
        // $.ajax
        //     ({
        //         url: "http://" + x1.x1Ip + ":9001/startTrans",
        //         type: 'POST',
        //         dataType: "json",
        //         data: JSON.stringify({ url: "127.0.0.1", transId: "123" }),
        //         contentType: "application/json; charset=utf-8",
        //         success: function (data) {
        //             console.log(data.message)
        //         },
        //         // error: function () {
        //         //     setTimeout(function () {
        //         //         x1.x1StatusNum = x1.x1StatusNum + 1;
        //         //         console.log("讯飞未开启重试：" + x1.x1StatusNum)
        //         //         x1.x1StartFun()
        //         //     }, 3000)
        //         // }
        //     })
    },

    // 停止转写及录制
    x1StopFun: function () {
        $.ajax
            ({
                url: "http://" + x1.x1Ip + ":9001/stopTrans",
                type: 'POST',
                dataType: "json",
                data: JSON.stringify({ url: "127.0.0.1", transId: "123" }),
                contentType: "application/json; charset=utf-8",
                success: function (data) {
                    console.log(data.message)
                },
                error: function () {
                    console.log("关闭失败，或并未开启")
                }
            })
    },

    //服务端交互,iframe反馈内容
    receiveMessageFromIframePage: function (event) {
        function getUrlParam(paramname) {
            var reg = new RegExp("(^|&)" + paramname + "=([^&]*)(&|$)");
            var s = window.location.search.substr(1).match(reg);
            if (s != null) {
                return unescape(s[2]);
            }
            return null;
        }
        if (getUrlParam('host')) {
            sendData = "{\"type\":\"record\",\"txt\":\"" + escape(x1.filterSpan(unescape(event.data.msg))) + "\"}";
            wsSendMessage("all", sendData);
        }
        //反馈内容输出
        // $(".x1>div>div").html(unescape(event.data.msg));
        //使用记录功能时，执行
        if (x1.x1RecordStatus) {

            x1.x1RecordFun();          //文本内容
        }
    },

    //************************字幕********************
    x1: function (obj, zm, recordzm, opts, serverIP, pUrl, gUrl, nickName) {
        if ($(".x1").length > 0) {
            // 检查 display 是否为 none
            if ($('.x1').css('display') === 'none' && _dmApi.config.tenantSystem && _dmApi.config.tenantSystem.ENABLE_SPEECH_RECOGNITION == 1) {
                $(".x1").show();
            }
            return;
        }

        x1.x1Ip = serverIP;
        var testHtml = "http://" + x1.x1Ip + ":9001/test.html"
        //设置默认说话者
        x1.x1Recorder.defaultName = nickName ? nickName : i18next.t("发言人");
        x1.x1RecordDiv = obj;
        x1.x1Status = zm;
        x1.x1RecordStatus = recordzm;
        x1.sqlUrl = pUrl;
        x1.sqlUrlGet = gUrl;
        //建立连接
        x1.x1StartFun();

        //计时器任务  每5分钟保存一次发言记录
        x1.saveInterval = setInterval(function () {
            x1.recordExportFun(true, function () {
                console.log("实时保存您的发言信息。");
            })
        }, x1.intervalTime)

        //使用记录功能时，增加隐藏内容
        if (x1.x1RecordStatus) {
            if ($("#x1HideT").html() != undefined && $("#x1HideT").html() != "") { }
            else {
                $("body").append("<div id=\"x1HideT\" style=\"display: none;\"></div>");
            }
            if ($("#x1.x1RecordDiv").html() != undefined && $("#x1.x1RecordDiv").html() != "") { }
            else {
                $("body").append("<div id=\"x1.x1RecordDiv\"></div>");
                $("#x1.x1RecordDiv").css({
                    "width": "100%",
                    "height": "100%",
                    "position": "absolute",
                    "top": "0%",
                    "left": "0%",
                    "box-shadow": "0px 0px 1em rgba(0, 0, 0, 0.4)",
                    "border-radius": "0 0 5px 5px",
                    "background": "url(images/bg.png) no-repeat center",
                    "z-index": "9998",
                    "display": "none"
                })
                //引入会议纪要
                // $.ajax
                //     ({
                //         url: "record/index.html?rand=" + Math.random(),
                //         dataType: "html",
                //         success: function (ResponseStr) {
                //             $("#x1.x1RecordDiv").html(ResponseStr);
                //             //记录最小化
                //             $("#recordDivTopBtn").unbind().bind("click", $.debounce(dm.clickDelay, function () {
                //                 $("#x1.x1RecordDiv").animate({ "left": "200%" }, 500);
                //                 //增加会议纪要按钮
                //                 $("#x1RecordDivMin").show();
                //             }))

                //             $("#recordDivTopBtnOut").unbind().bind("click", $.debounce(dm.clickDelay, function () {
                //                 //记录导出
                //                 //x1.recordExportFun();
                //                 // 上传记录
                //                 console.log("上传记录")
                //                 x1.recordExportFun(true, function () {
                //                     // 上传成功
                //                     _dmTool.tip.show("上传记录成功！")

                //                 })
                //             }))

                //             //增加会议纪要按钮
                //             $("body").append("<div id=\"x1RecordDivMin\">会议记录</div>");
                //             $("#x1RecordDivMin").css({
                //                 "width": "36px",
                //                 "height": "120px",
                //                 "display": "block",
                //                 "text-align": "center",
                //                 "color": "rgb(108,176,241)",
                //                 "position": "absolute",
                //                 "top": "75%",
                //                 "right": "0px",
                //                 "background": "rgba(0,0,0,0.4)",
                //                 "border-radius": "0.5rem 0 0 0.5rem",
                //                 "padding": "10px",
                //                 "line-height": "30px",
                //                 "font-size": "24px"
                //             }).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                //                 $(this).hide();
                //                 $("#x1.x1RecordDiv").animate({ "left": "5%" }, 500);
                //             }))

                //             // 初始化获取后台数据
                //             // x1.reloadRecordFun();

                //             //内容滚动及编辑状态
                //             x1.x1RecordeScrollFun();
                //         }
                //     })
            }
        }

        var spanStyle = "width:1rem;font-size:0.8rem";

        if (!dm.isZhLang()) {
            spanStyle = "width:2rem;font-size:0.6rem;word-break: break-all;"   
        }

        var x1DivTempHtml = "<div class='x1'>"
        x1DivTempHtml += "        <div style='-webkit-box-flex:1; width:100%; height:100%; overflow:hidden;'>"
        x1DivTempHtml += "            <span style='width:100%' id='subtitles2'></span>"
        x1DivTempHtml += "            <span id='subtitles1'></span>"
        x1DivTempHtml += "            <span style='color: #ff9393;pointer-events:none;' id='subtitles'></span>"
        x1DivTempHtml += "        </div>"
        x1DivTempHtml += "        <span class='x1Btn' style=\"width:2rem; height:94%;flex-direction: column;line-height: 1.5; display:flex;align-items: center; text-align:center; border-left:1px #fff solid; color:#fff; margin:4px 5px auto 0;padding-left: 5px;\"><div class='x1Img'></div><span style='"+ spanStyle +"'>"+ i18next.t("隐藏") +"</span></span>"
        // <img style='width:1rem;height:0.88rem;margin:0.5rem 0' src='../images/ext2/caption.png'>
        x1DivTempHtml += "   </div>"
        $("body").append(x1DivTempHtml);
        $(".x1").css({
            "width": "48.8%",
            "height": "5.2rem",
            "position": "absolute",
            "top": "75%",
            "left": "25%",
            "z-index": "9999",
            "letter-spacing": "2px",
            "text-shadow": "0 0 2px black",
            "background": "rgba(0,0,0,0.4)",
            "color": "yellow",
            "line-height": "2.5rem",
            "padding": "0.1rem 0 0.12rem 20px",
            "border-radius": "5px",
            "overflow": "hidden",
            "display": "-webkit-box",
            "font-size": "1.2rem"
        });

        $(".x1").css(opts)
        // console.log(opts.left,"opts.leftopts.left");
        
        // $("body").append("<iframe id=\"iframeX1\" src=\"" + testHtml + "\" style=\"width: 84%; height:120px; position: absolute; left:-300%;\"></iframe>");
        //是否显示字幕
        if (x1.x1Status && _dmApi.config.tenantSystem && _dmApi.config.tenantSystem.ENABLE_SPEECH_RECOGNITION == 1) {
            // pad端是否重连语音识别
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.pad && dm.isInClient) {
                dm.getModule("HYJL").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.setReconnectVoice();
                })
            }
            $(".x1").show();
        }
        else {
            $(".x1").hide();
            return;
        }

        x1.x1LeftNum = $(".x1").position().left;
        //字幕滚动
        setInterval(function () {
            if ($('.x1>div').scrollTop() != (parseInt($(".x1>div")[0].scrollHeight) - $('.x1>div').height())) {
                $('.x1>div').animate({ scrollTop: $(".x1>div")[0].scrollHeight }, 60);
            }
        }, 1500)

        // 显示隐藏
        var shFun = function () {
            $(".x1").css("pointer-events", "none")
            // var e = window.event || arguments.callee.caller.arguments[0];
            // e.preventDefault();
            if ($(".x1").position().left < 0) {
                $(".x1").animate({ "left": x1.x1LeftNum + "px" }, function () {
                    $(".x1").css("pointer-events", "auto")
                })
                $(".x1Btn span").html(i18next.t("隐藏"))

            }
            else {
                $(".x1").animate({ "left": (widthX1 * -1) + $(".x1Btn").width() - 10 + "px" }, function () {
                    $(".x1").css("pointer-events", "auto")
                });
                $(".x1Btn span").html(i18next.t("字幕"))
            }
        };

        //隐藏显示字幕
        $(".x1Btn").unbind().bind("click touchstart", $.debounce(dm.clickDelay, function (event) {
            event.preventDefault();
            shFun();
        }));

        $(".x1Btn span").html(i18next.t("字幕"));
        // 点击字幕按钮
        $(".x1>div").unbind().bind("click touch", $.debounce(dm.clickDelay, function () {

            if(dm.uiPageUrl[dm.uiPageUrl.length-1].name!='HYJL'){
                if(dm.uiPageUrl[dm.uiPageUrl.length-1].name!='HYJY'){
                    dm.showModule("HYJL");
                }else{
                    $(".summaryConBLRecords").click()
                }
            }

            // if (!$(".mian").is(":visible") && !$("#land").is(":visible") && !$("#loading").is(":visible") && !_dmStore.share.isAdjourn) {
            //     dm.getModule("HYJL").then((moduleObj) => {
            //         if (!moduleObj) return;
            //         // moduleObj.initMeetingminutes();
            //     })
            // }
            // if ($("#meetMinutes").find(".meetMinutesC").children().length == 0) {
            //     dm.getModule("HYJL").then((moduleObj) => {
            //         if (!moduleObj) return;
            //         moduleObj.showRostrum();
            //         $(".x1Btn").click();
            //     })
            // }
        }))

        setTimeout(function () {
            $(".x1Btn").click();
        }, 500)


        //拖动事件绑定
        var x1X = 0.0;
        var x1Y = 0.0;
        var x1DivTop = 0.0;
        var x1DivLeft = 0.0;
        var canvasUseTouch = false;
        var mouseUseTouch = false;
        var width = $("body").width();
        var height = $("body").height();

        var widthX1 = $(".x1").width()
        var heightX1 = $(".x1").height()

        var ts = function (e) {
            canvasUseTouch = true;
            x1DivTop = $(".x1").position().top;
            x1DivLeft = $(".x1").position().left;
            x1X = getX(e.originalEvent);
            x1Y = getY(e.originalEvent);

            width = $("body").width();
            height = $("body").height();

            widthX1 = $(".x1").width()
            heightX1 = $(".x1").height()
        }
        var tm = function (e) {
            width = $("body").width();
            height = $("body").height();

            widthX1 = $(".x1").width()
            heightX1 = $(".x1").height()
            if (canvasUseTouch) {
                var tempX = x1DivLeft + (getX(e.originalEvent) - x1X);
                var tempY = x1DivTop + (getY(e.originalEvent) - x1Y);
                if (width - widthX1 > tempX) {
                    if (tempX <= 0) {
                        tempX = 0;
                    }
                }
                else {
                    tempX = width - widthX1;
                }
                $(".x1").css({ "left": parseInt(tempX) })
                if (height - heightX1 > tempY) {
                    if (tempY <= 0) {
                        tempY = 0;
                    }
                }
                else {
                    tempY = height - heightX1;
                }
                $(".x1").css({ "top": parseInt(tempY) })
            }
        }
        var te = function (e) {
            x1.x1LeftNum = $(".x1").position().left;
            canvasUseTouch = false;
            x1X = 0.0;
            x1Y = 0.0;
        }
        var md = function (e) {
            mouseUseTouch = true;
            x1DivTop = $(".x1").position().top;
            x1DivLeft = $(".x1").position().left;
            x1X = getX(e);
            x1Y = getY(e);

            width = $("body").width();
            height = $("body").height();

            widthX1 = $(".x1").width()
            heightX1 = $(".x1").height()
        }
        var mm = function (e) {
            width = $("body").width();
            height = $("body").height();

            widthX1 = $(".x1").width()
            heightX1 = $(".x1").height()
            if (mouseUseTouch) {
                var tempX = x1DivLeft + (getX(e) - x1X);
                var tempY = x1DivTop + (getY(e) - x1Y);
                if (width - widthX1 > tempX) {
                    if (tempX <= 0) {
                        tempX = 0;
                    }
                }
                else {
                    tempX = width - widthX1;
                }
                $(".x1").css({ "left": parseInt(tempX) })
                if (height - heightX1 > tempY) {
                    if (tempY <= 0) {
                        tempY = 0;
                    }
                }
                else {
                    tempY = height - heightX1;
                }
                $(".x1").css({ "top": parseInt(tempY) })
            }
        }
        var mu = function (e) {
            x1.x1LeftNum = $(".x1").position().left;
            mouseUseTouch = false;
            x1X = 0.0;
            x1Y = 0.0;
        }
        //获取坐标和设置
        var getX = function (e) {
            var pointX;
            if (canvasUseTouch) {
                pointX = e.touches[0].pageX;
            } else {
                pointX = e.clientX;
            }
            var x = pointX;
            return x;
        }
        var getY = function (e) {
            var pointY;
            if (canvasUseTouch) {
                pointY = e.touches[0].pageY;
            } else {
                pointY = e.clientY;
            }
            var y = pointY;
            return y;
        }
        $(".x1>div")
            .off("touchstart touchmove touchend mousedown mousemove mouseup mouseout")
            .on({ "touchstart": ts })
            .on({ "touchmove": tm })
            .on({ "touchend": te })
            .on({ "mousedown": md })
            .on({ "mousemove": mm })
            .on({ "mouseup": mu })
            .on({ "mouseleave": mu })
    },

    //获取后台数据初始化
    reloadRecordFun: function () {

        $.ajax({
            url: x1.sqlUrlGet,
            dataType: "json",
            type: 'get',
            data: "meetingId=" + _dmApi.GetBusData().GetMeetingInfo().meetingId,
            contentType: "application/json;charset=UTF-8",
            headers: {
                'Auth_code': _dmApi.GetBusData().config.auth_code,
                'roomNo': _dmApi.GetBusData().config.roomNo,
                'nodeMac': _dmApi.node.mac,
                'nodeId': _dmApi.GetBusData().config.nodeId,
                'roomId': _dmApi.GetBusData().config.roomId
            },
            success: function (data) {

                data = data.data;
                if (data.length > 0) {
                    var htmlStr = ""
                    //输出新增语句
                    for (var i = 0; i < data.length; i++) {
                        htmlStr += "<li data-id=\"" + data[i].pid + "\" data-edited=\"false\">"
                        htmlStr += "  <dl data-name=\"" + data[i].username + "\"><dd></dd><dt>" + data[i].username + "</dt></dl>"
                        htmlStr += "  <div class=\"showTxt\" contenteditable=\"true\">" + data[i].txt + "</div>"
                        htmlStr += "</li>"
                    }
                /**/ htmlStr += "<li class='tempLi'>"
                    htmlStr += "  <dl><dd>" + "</dd><dt>"+ i18next.t("验证中") +"</dt></dl>"
                    htmlStr += "  <div>"+ i18next.t("无") +"</div>"
                    htmlStr += "</li>"

                    $(x1.x1RecordDiv).html(htmlStr);
                    if (data.length > x1.wordNumber) {
                        x1.updataPid = data[data.length - 1].pid - x1.wordNumber;
                    }
                    else {
                        x1.updataPid = -1;
                    }
                    x1.nowData = data.length - 2;
                }
            }
        })
    },

    x1RecordFun: function () {
        var feedbackTxt = ""; //反馈内容
        var libTxtNew = "";   //准备新增加的内容
        x1.x1Recorder.keepTxt = "";
        $(".x1>div>div>span").each(function (index) {
            //过滤待验证的部分
            if ($(this).html().indexOf("<i") < 0) {
                feedbackTxt += x1.filterHTMLTag($(this).html())
            }
            else {
                //遍历待验证的内容
                x1.x1Recorder.keepTxt += "<span class='keepCheck'>" + x1.filterHTMLTagALl($(this).html()) + "</span>"
            }
        });
        var tPosObjTemp = x1.x1CheckBack(x1.x1Recorder.libTxt, feedbackTxt, x1.x1Recorder.checkNum);
        x1.feedbackNum++;
        //判断是否存在相同部分，有且只有一段相同的情况下
        if (tPosObjTemp.tPos > 0) {
            //新增内容
            libTxtNew = feedbackTxt.substring(tPosObjTemp.tPos + tPosObjTemp.num, feedbackTxt.length)
        }
        else {
            //开始自动校验
            if (x1.feedbackNum > 5 && tPosObjTemp.tPos == -1 && x1.x1Recorder.libTxt.length < 30) {
                x1.feedbackNum = 0;
                x1.x1Recorder.libTxt = "";
                $("#x1HideT").html("");
                $(x1.x1RecordDiv).html("");
                return;
            }
            if (tPosObjTemp.tPos == 0) {
                libTxtNew = feedbackTxt;
            }
            else {
                return;
            }
        }
        x1.x1Recorder.libTxt = x1.x1Recorder.libTxt + libTxtNew;
        //移除显示时未验证内容
        $("#x1HideT").find("span").remove();
        //增加显示内容
        $("#x1HideT").append(libTxtNew + x1.x1Recorder.keepTxt)

        x1.x1RecordUserFun();
    },

    //判断出现的次数
    x1CheckBack: function (source, checkTxt, num) {
        //源字数超过验证的字数时
        if (source.length >= num) {
            //取存档内容里最后需验证部分
            var libTxtTempLast = source.substring(source.length - num);
            //重复出现的次数
            var numT = (checkTxt.split(libTxtTempLast)).length - 1;
            if (numT > 1) {
                if (num > 40) {
                    return { tPos: -1, num: 0 };
                } else {
                    return x1.x1CheckBack(source, checkTxt, num + num);
                }
            }
            else if (numT == 1) {
                //存档的最后内容属于反馈内容的位置
                var tPos = checkTxt.indexOf(libTxtTempLast);
                return { tPos: tPos, num: num };
            }
            else {
                return { tPos: -1, num: 0 };
            }
        }
        else {
            return { tPos: 0, num: 0 };
        }
    },

    //处理显示用户
    x1RecordUserFun: function () {
        //无内容不处理
        if (x1.x1Recorder.libTxt == "") return;

        var recordTxt = x1.x1Recorder.libTxt;
        var tObj = x1.filterUser(recordTxt).split("||");
        var recordObjTemp = [];
        var htmlStr = ""
        //已显示句数少于要显示的总句数
        if (x1.x1Recorder.showPos < tObj.length - 1) {
            //遍历要新增的语句
            for (var i = x1.x1Recorder.showPos; i < tObj.length - 1; i++) {
                recordObjTemp.push({ name: x1.x1Recorder.defaultName, txt: tObj[i], status: false });
            }
            //换人
            if (x1.x1Recorder.nextName != "") {
                x1.x1Recorder.defaultName = x1.x1Recorder.nextName;
                x1.x1Recorder.nextName = "";
            }
            //输出新增语句
            for (var i = 0; i < recordObjTemp.length; i++) {
                x1.nowData += 1;
                htmlStr += "<li data-id=\"" + x1.nowData + "\" data-edited=\"" + recordObjTemp[i].status + "\">"
                htmlStr += "  <dl data-name=\"" + recordObjTemp[i].name + "\"><dd></dd><dt>" + recordObjTemp[i].name + "</dt></dl>"
                htmlStr += "  <div class=\"showTxt\" contenteditable=\"true\">" + recordObjTemp[i].txt + "</div>"
                htmlStr += "</li>"
            }
            x1.x1Recorder.showPos = tObj.length - 1;
        }
        else {

        }
        htmlStr += "<li class='tempLi'>"
        htmlStr += "  <dl><dd></dd><dt>"+ i18next.t("验证中") +"</dt></dl>"
        htmlStr += "  <div>" + tObj[tObj.length - 1] + x1.x1Recorder.keepTxt + "</div>"
        htmlStr += "</li>"
        $(x1.x1RecordDiv).find(".tempLi").remove();
        $(x1.x1RecordDiv).append(htmlStr);
    },

    x1RecordeScrollFun: function () {
        //字幕滚动
        setInterval(function () {
            $(x1.x1RecordDiv).find('div').focus(function () {
                x1.focusStatus = true;
                x1.focusTxt = $(this).html();
            }).blur(function () {
                x1.focusStatus = false;
                if (x1.focusTxt != $(this).html()) {
                    $(this).parent().attr("data-edited", "true");
                }
                else {

                }
            })
            var x1RecordScrollLen = 0;
            if ($(x1.x1RecordDiv).find("li").length > 1) {
                x1RecordScrollLen = $(x1.x1RecordDiv).find("li").eq(0).height();
            }
            //console.log($(x1.x1RecordDiv).scrollTop()+":"+(parseInt($(x1.x1RecordDiv)[0].scrollHeight)-$(x1.x1RecordDiv).height())+":"+x1RecordScrollLen*2)
            if ($(x1.x1RecordDiv).scrollTop() < (parseInt($(x1.x1RecordDiv)[0].scrollHeight) - $(x1.x1RecordDiv).height() - x1RecordScrollLen * 3) || x1.focusStatus) {

            }
            else {
                if ($(x1.x1RecordDiv).scrollTop() != (parseInt($(x1.x1RecordDiv)[0].scrollHeight) - $(x1.x1RecordDiv).height())) {
                    $(x1.x1RecordDiv).animate({ scrollTop: $(x1.x1RecordDiv)[0].scrollHeight }, 1000);
                }
            }
        }, 1000)
    },

    //纪录导出
    recordExportFun: function (type, callback) {
        //取数据内容
        var exportRecordObj = []
        $("#recordDivMain>li").each(function () {
            var did = $(this).attr("data-id");
            var dedited = $(this).attr("data-edited");
            var dusername = $(this).children("dl").attr("data-name");
            var dtxt = $(this).children("div").html();

            if (!did) {
                did = $("#recordDivMain>li").length - 1;
                dedited = true;
                dusername = x1.x1Recorder.nextName == "" ? x1.x1Recorder.defaultName : x1.x1Recorder.nextName;
            }
            exportRecordObj.push({ pid: did, editStatus: dedited, username: dusername, txt: dtxt })
        })
        //提交
        //console.log(JSON.stringify(exportRecordObj))
        //前台导出WORD文件
        if (!type) {
            //导出doc文件
            //列标题，逗号隔开，每一个逗号就是隔开一个单元格
            let str = ``;
            //增加\t为了不让表格显示科学计数法或者其他格式
            for (let i = 0; i < exportRecordObj.length; i++) {
                for (let item in exportRecordObj[i]) {
                    str += `${exportRecordObj[i][item] + '\t'}`;
                }
                str += '\n';
            }
            //encodeURIComponent解决中文乱码
            let uri = 'data:application/msword;charset=utf-8,\ufeff' + encodeURIComponent(x1.filterHTMLTagALl(str));
            //通过创建a标签实现
            let link = document.createElement("a");
            link.href = uri;
            //对下载的文件命名
            link.download = i18next.t("会议记录")+".doc";
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
        }

        //记录保存位置
        var allTxtNum = exportRecordObj.length;
        //要提交的数据
        var postRecord = [];
        if (allTxtNum > 0) {

            for (var i = 0; i < allTxtNum; i++) {
                if (x1.updataPid < i || exportRecordObj[i].editStatus == "true") {
                    postRecord.push({ pid: exportRecordObj[i].pid, username: exportRecordObj[i].username, txt: x1.filterHTMLTagALl(exportRecordObj[i].txt) });
                }
            }

            if (allTxtNum > x1.wordNumber) {
                x1.updataPid = allTxtNum - x1.wordNumber;
            }
            else {
                x1.updataPid = -1;
            }
            console.warn("记录到：" + x1.updataPid + "条")
            console.warn(postRecord);
            // 提交文本至后台数据库
            $.ajax({
                url: x1.sqlUrl,
                dataType: "json",
                type: 'post',
                data: JSON.stringify(postRecord),
                contentType: "application/json;charset=UTF-8",
                headers: {
                    'Auth_code': _dmApi.GetBusData().config.auth_code,
                    'roomNo': _dmApi.GetBusData().config.roomNo,
                    'nodeMac': _dmApi.node.mac,
                    'nodeId': _dmApi.GetBusData().config.nodeId,
                    'roomId': _dmApi.GetBusData().config.roomId
                },
                success: function () {

                    //成功是否

                    // 将修改过的状态，改成未修改状态
                    for (var i = 0; i < allTxtNum; i++) {
                        if (exportRecordObj[i].editStatus == "true" && i < x1.updataPid) {
                            $("#recordDivMain>li").eq(i).attr("data-edited", false);
                        }
                    }

                    // 回调
                    if (callback) {
                        callback();
                    }
                }
            })
        }
        else {
            // 无记录，无需提交
            x1.updataPid = -1;
        }
    },

    //=========================html标签过滤=开始==============================
    filterHTMLTag: function (msg) {
        var msg = msg.replace(/<span\/?[^>]*>/g, ''); //去除HTML Tag
        msg = msg.replace(/<\/?[^>]*span>/g, ''); //去除HTML Tag
        msg = msg.replace(/[|]*\n/, '') //去除行尾空格
        msg = msg.replace(/&nbsp;/ig, ''); //去掉nbsp
        //msg = msg.replace(/<\/?[^>]*>/g, ''); //去除HTML Tag
        return msg;
    },
    filterHTMLTagALl: function (msg) {
        var msg = msg.replace(/<\/?[^>]*>/g, ''); //去除HTML Tag
        msg = msg.replace(/<\/?[^>]*span>/g, ''); //去除HTML Tag
        msg = msg.replace(/[|]*\n/, '') //去除行尾空格
        msg = msg.replace(/&nbsp;/ig, ''); //去掉nbsp
        return msg;
    },
    filterUser: function (msg) {
        var msg = msg.replace(/。/ig, '。||');
        msg = msg.replace(/？/ig, '？||');
        msg = msg.replace(/！/ig, '！||');
        return msg;
    },
    filterSpan: function (msg) {
        var msg = msg.replace(/ style="overflow-wrap: break-word;"/ig, '');
        return msg;
    },
    x1SwitchFun: function (isShow) {
        if (isShow) {
            $(".x1").show()
        } else{
            $(".x1").hide()
        }
    },

    x1IsHideFun: function () {
        // $(".x1Btn").click();
    },

}

// $(document).ready(function () {
//     //对应显示区域,字幕，记录员字幕,字幕显示样式，链接地址，初始化用户名
//     if(dm.voiceMeeting=="true"){
//         x1("#recordDivMain", x1.x1Status, x1.x1RecordStatus, { "width": "60%", "left": "20%" }, x1.x1Ip, x1.sqlUrl, x1.sqlUrlGet, nickName);
//     }
// })

//监听iframe显示内容
window.addEventListener("message", x1.receiveMessageFromIframePage, false);

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
    });
})
export default x1;