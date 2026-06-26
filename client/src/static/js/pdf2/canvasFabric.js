
function canvasFabric(dom, config) {
    //变量声明
    var mouseFrom = {},
        mouseTo = {},
        drawType = config.toolName,
        textbox = null,
        that = this;
    /*是否已绘制标记  用作保存时判断*/
    var isDraw = config.isDraw || false;
    var canvasDomId = dom;
    var isstart = false;
    /*是否为双手指情况*/
    var isDoubleFinger = false;
    var toolsConfig = {
        drawWidth: config.drawWidth || 2, //笔触宽度,
        color: config.color || "red", //画笔颜色
        fontSize: config.fontSize || 20,
        fontFamily: config.fontFamily || "黑体"
    };
    var drawingObject = null; //当前绘制对象
    var moveCount = 1; //绘制移动计数器
    var doDrawing = false; // 绘制状态
    var upHeight = 0;
    var currentMoveTimeout;
    var blackShapeMap = new Map();
    var isComment = config.isComment || false;
    var fileId = config.fileId;
    var userId = config.userId;
    var meetingId = config.meetingId;
    var nickName = config.nickName;
    /*websocket对象*/
    var websocketObj = config.websocketObj;
    /*不显示人名单  黑名单*/
    this.blacklist = config.blackUserList;
    /*当前正在批注笔画的标记位*/
    var pathIndex = 0;
    /*缩放比率*/
    this.scale = config.scale;
    var lastTools = toolsEnum.Pen;
    //初始化画板
    var canvas = new fabric.Canvas(dom, {
        width: config.width,
        height: config.height,
        isDrawingMode: false,
        /*canvas可以滚动*/
        allowTouchScrolling: true,
        selectable: false,
        selection: false,
        isComment: isComment,
        // 是否开放手笔分离
        isSeparByPencil: config.isSeparByPencil || false,
        /*手笔分离事件*/
        /*切换铅笔*/
        changeToPencilFun: function () {
            canvas.isComment = true;
            isComment = true;
            if (drawType == toolsEnum.Pen) {
                canvas.isDrawingMode = true;
            }
        },
        /*切换橡皮*/
        changeToEraserFun: function () {
            lastTools = drawType;
            canvas.isComment = true;
            isComment = true;
            that.changeTools(toolsEnum.Eraser);
        },
        /*切换回原先工具*/
        changeToLasrToolFun: function () {
            canvas.isComment = true;
            isComment = true;
            that.changeTools(lastTools);
            if (drawType == toolsEnum.Pen) {
                canvas.isDrawingMode = true;
            }
        },
        /*关闭批注*/
        fingerTouchFun: function () {
            isComment = false;
            canvas.isComment = false;
        },
        //落笔展开批注栏功能
        openMarktoolFun: config.openMarktoolFun,
        // 触控笔状态变更
        changePenStatus: function (_status) {
            canvas.isSeparByPencil = _status;
        }
    });

    canvas.setZoom(that.scale);
    this.pageNum = config.pageNum;
    this.id = config.id;
    this.canvas = canvas;
    this.pathTempId = null;
    var commentObj = config.commentObj;
    /*未完成的笔画对象id*/
    var tempPencilMap = new Map();
    var shareStatus = config.shareStatus;

    canvas.freeDrawingBrush.color = toolsConfig.color; //设置自由绘颜色
    canvas.freeDrawingBrush.width = toolsConfig.drawWidth;

    var shareData = {
        sender: {
            user: userId,
            name: nickName,
            color: toolsConfig.color
        },
        page: {
            "page": that.id,
            "pageNum": that.pageNum,
            "scale": that.scale,
            "datum": fileId
        },
        data: {
            type: STEnum.COMMENT,
            command: {

            }
        }

    };

    //绑定画板事件
    canvas.on("mouse:down", function (options) {
        if (!isComment) {
            return;
        }
        upHeight = options.e.currentTarget.clientHeight
        /*批注情况下的双指翻页 防止图画*/
        if (options.e.touches && options.e.touches.length > 1) {
            isDoubleFinger = true;
            return;
        }
        that.deleteEmptyText();
        var xy = transformMouse(options.pointer.x, options.pointer.y);
        mouseFrom.x = xy.x;
        mouseFrom.y = xy.y;
        doDrawing = true;
        if (drawType == toolsEnum.Text) {
            drawing();
        } else if ((drawType == toolsEnum.Pen || drawType == toolsEnum.LaserPen) && (shareStatus.isShare || shareStatus.isBeShare || shareStatus.isUpBigscreen || shareStatus.isUpBigscreen)) {
            isstart = true;
            if (that.pathTempId == null) {
                that.pathTempId = guid();
            }
            /*双指不分享*/
            if (isDoubleFinger) {
                return;
            }
            shareData.data = {
                type: STEnum.COMMENT,
                command: {
                    fileId: fileId,
                    isComment: isComment,
                    pageNum: that.pageNum,
                    commentData: {
                        type: toolsEnum.Pen,
                        path: [],
                        stroke: toolsConfig.color,
                        strokeWidth: toolsConfig.drawWidth,
                        id: null,
                        tempId: that.pathTempId
                    }
                }
            };
            if (shareStatus.isUpBigscreen) {
                that.shareCommToBs(shareData);
            }
            if (shareStatus.isShare || shareStatus.isBeShare) {
                that.shareComm(shareData);
            }
        }
        if (!isDraw && drawType != toolsEnum.LaserPen) {
            isDraw = true;
            commentObj.isDraw = true;
        }
    });
    canvas.on("mouse:up", function (options) {
        pathIndex = 0;
        isstart = false;
        moveCount = 1;
        mouseFrom.x = 0;
        mouseFrom.y = 0;
        if (!isComment) {
            return;
        }
        /*赋予id*/
        if (options.currentTarget && !options.currentTarget.id) {
            options.currentTarget.id = guid();
        }
        if (drawType == toolsEnum.Pen && options.currentTarget) {
            options.currentTarget.userId = userId;
        }
        pathIndex = 0;
        /*选择工具 文字工具 擦除工具 不在鼠标离开时做发送*/
        if (drawType != toolsEnum.Text && drawType != toolsEnum.Select && drawType != toolsEnum.Eraser && (shareStatus.isShare || shareStatus.isBeShare || shareStatus.isUpBigscreen) && options.currentTarget) {
            var pathT = function () {
                if (drawType === toolsEnum.Rectangle) {// 矩形
                    return options.currentTarget.path;
                }
                else if (drawType === toolsEnum.Ellipse) {// 椭圆
                    return {
                        left: options.currentTarget.left,
                        top: options.currentTarget.top,
                        rx: options.currentTarget.rx,
                        ry: options.currentTarget.ry
                    }
                }
                else if (drawType === toolsEnum.Line) {// 直线
                    return {
                        fx: options.currentTarget.x1,
                        fy: options.currentTarget.y1,
                        tx: options.currentTarget.x2,
                        ty: options.currentTarget.y2
                    }
                }
            }
            shareData.data =
            {
                type: STEnum.COMMENT,
                command: {
                    fileId: fileId,
                    isComment: isComment,
                    pageNum: that.pageNum,
                    commentData: {
                        type: drawType,
                        path: pathT(),
                        stroke: toolsConfig.color,
                        strokeWidth: toolsConfig.drawWidth,
                        id: options.currentTarget.id,
                        tempId: that.pathTempId
                    }
                }
            };
            if (shareStatus.isUpBigscreen) {
                that.shareCommToBs(shareData);
            }
            if (shareStatus.isShare || shareStatus.isBeShare) {
                that.shareComm(shareData);
            }
            that.pathTempId = null;
            /*激光笔绘制去除*/
            if (drawType === toolsEnum.LaserPen) {
                canvas.remove(options.currentTarget)
            }
        }
        /*双指不分享  双指翻页在调整模式下会被删掉选中部分*/
        if (isDoubleFinger && (drawType === toolsEnum.Pen && drawType === toolsEnum.LaserPen)) {
            canvas.remove(options.currentTarget);
            isDoubleFinger = false;
        } else {
            isDoubleFinger = false;
        }
        var xy = transformMouse(options.pointer.x, options.pointer.y);
        mouseTo.x = xy.x;
        mouseTo.y = xy.y;
        drawingObject = null;
        moveCount = 1;
        doDrawing = false;
    });
    canvas.on("mouse:move", function (options) {
        // console.log(Number(options.pointer.y) + 50,upHeight,doDrawing)
        // if(Number(options.pointer.y) + 50 > upHeight && doDrawing){
        //     if ($('.promptWindow').length == 0) {
        //         systemUi.promptWindow("当前批注超出页面范围")
        //     }
        // }
        // if(Number(options.pointer.y) - 50 < 0 && doDrawing){
        //     if ($('.promptWindow').length == 0) {
        //         systemUi.promptWindow("当前批注超出页面范围")
        //     }
        // }
        if (!isComment || !isstart) {
            return;
        }
        /*批注情况下的双指翻页 防止图画*/
        if (options.e.touches && options.e.touches.length > 1) {
            isDoubleFinger = true;
            return;
        }
        // if (moveCount % 2 && !doDrawing) {
        //     //减少绘制频率
        //     return;
        // }
        //TODO 鼠标拖动时所选择的对象 options.target
        moveCount++;
        var xy = transformMouse(options.pointer.x, options.pointer.y);
        mouseTo.x = xy.x;
        mouseTo.y = xy.y;
        if (drawType != toolsEnum.Text) {
            drawing();
        }
    });

    /*选择创建*/
    canvas.on("selection:created", function (e) {
        that.selectionCreated(e);
    });

    canvas.on('text:changed', function (e) {
        if (shareStatus.isShare || shareStatus.isBeShare || shareStatus.isUpBigscreen) {
            shareData.data = {
                type: STEnum.COMMENT,
                command: {
                    commentData: {
                        top: e.target.top,
                        left: e.target.left,
                        zoomX: e.target.zoomX,
                        zoomY: e.target.zoomY,
                        fontSize: e.target.fontSize,
                        fontFamily: e.target.fontFamily,
                        type: toolsEnum.Text,
                        text: e.target.text,
                        fill: e.target.fill,
                        id: e.target.id
                    }
                }
            };
            if (shareStatus.isUpBigscreen) {
                that.shareCommToBs(shareData);
            }
            if (shareStatus.isShare || shareStatus.isBeShare) {
                that.shareComm(shareData);
            }
        }
    });

    canvas.on('object:moving', function (e) {
        that.modifyingKlass(e);
    });
    canvas.on('object:scaling', function (e) {
        that.modifyingKlass(e);
    });
    canvas.on('object:rotating', function (e) {
        that.modifyingKlass(e);
    });
    canvas.on('object:added', function (e) {
        if (isDoubleFinger && e.target.id == undefined) {
            canvas.remove(e.target);
            if (shareStatus.isShare || shareStatus.isBeShare || shareStatus.isUpBigscreen) {
                shareData.data = {
                    type: STEnum.COMMENT,
                    command: {
                        fileId: fileId,
                        isComment: isComment,
                        pageNum: that.pageNum,
                        commentData: {
                            type: toolsEnum.Delete,
                            tempId: that.pathTempId
                        }
                    }
                };
                if (shareStatus.isUpBigscreen) {
                    that.shareCommToBs(shareData);
                }
                if (shareStatus.isShare || shareStatus.isBeShare) {
                    that.shareComm(shareData);
                }
            }
            isDoubleFinger = false;
        }
    });

    //坐标转换
    function transformMouse(mouseX, mouseY) {
        return { x: mouseX / that.scale, y: mouseY / that.scale };
    }

    //绑定工具事件
    this.changeTools = function (tool) {
        drawType = tool;
        canvas.isDrawingMode = false;
        that.deleteEmptyText();
        /*切换工具时 取消可选中状态  补丁 使用surface pen的时候 需要提前让已绘制对象能够选中 因为其滑动时无法触发drawing方法*/

        canvas.getObjects().forEach((item) => {
            item.selectable = (drawType != toolsEnum.Eraser && drawType != toolsEnum.Select) ? false : true;
        });

        if (drawType == toolsEnum.Pen || drawType == toolsEnum.LaserPen) {
            canvas.isDrawingMode = true;
        } else if (drawType == toolsEnum.Eraser || drawType == toolsEnum.Select) {
            canvas.selection = true;
            canvas.skipTargetFind = false;
            canvas.selectable = true;
        }
        // 取消当前选中
        canvas.discardActiveObject();
        canvas.renderAll();
    }
    // 上下步
    this.setStep = function (e, callback) {
        var that = this;
        var idT = "";
        var commentT = canvas.getObjects();
        if (!e) {
            for (var i = commentT.length - 1; i >= 0; i--) {
                if (commentT[i].visible) {
                    // commentT.splice(i, 1);
                    commentT[i].visible = false;
                    idT = commentT[i].id;
                    break;
                }
            }
        }
        else {
            for (var i = 0; i < commentT.length; i++) {
                if (!commentT[i].visible) {
                    commentT[i].visible = true;
                    idT = commentT[i].id;
                    break;
                }
            }
        }
        if (callback) {
            callback(idT);
        }
        this.changeTools(drawType);
        /*存在则直接重新渲染*/
        if (that.blacklist.length > 0) {
            that.redrawByBlacklist(that.blacklist)
        }
    }

    // 协同被上下步
    this.beStep = function (id, e) {
        var that = this;
        var commentT = canvas.getObjects();
        for (var i = commentT.length - 1; i >= 0; i--) {
            if (commentT[i].id == id) {
                commentT[i].visible = e;
                break;
            }
        }
        this.changeTools(drawType);
        /*存在则直接重新渲染*/
        if (that.blacklist.length > 0) {
            that.redrawByBlacklist(that.blacklist)
        }
    };

    // 节流
    function throttle(fn, delay) { //fn需要执行的方法 delay间隔时间
        clearTimeout(fn.timeoutId);
        fn.timeoutId = setTimeout(function () {
            fn.call();
        }, delay);
    };
    //绘画方法
    function drawing() {
        if (!isDraw && drawType != toolsEnum.LaserPen) {
            isDraw = true;
            commentObj.isDraw = true;
        }
        if (drawingObject) {
            canvas.remove(drawingObject);
        }
        var canvasObject = null;
        let allObj = canvas.getObjects();
        if (drawType == toolsEnum.Select || drawType == toolsEnum.Eraser) {
            canvas.selection = true;
            canvas.isDrawingMode = false;
            allObj.forEach((item) => {
                item.selectable = true;
            });
        } else {
            canvas.selection = false;
            allObj.forEach((item) => {
                item.selectable = false;
            });
        }
        if (isDoubleFinger) {
            return;
        }
        if (drawType === toolsEnum.Pen || drawType === toolsEnum.LaserPen) {
            canvas.isDrawingMode = true;
            if ((shareStatus.isShare || shareStatus.isBeShare || shareStatus.isUpBigscreen) && isstart) {
                /*      _.throttle(function(options) {
                          // 执行事件
                      }, 100)*/
                /* 将当前点坐标专为path坐标*/
                var a = canvas.freeDrawingBrush;
                var pointerData = a.convertPointsToSVGPath(a._points);
                if (pathIndex == 0) {
                    pathIndex = pointerData.length - 1;
                } else {
                    pointerData = pointerData.splice(pathIndex);
                    pathIndex = pathIndex + pointerData.length - 1;
                }
                shareData.data = {
                    isComment: isComment,
                    type: STEnum.COMMENT,
                    command: {
                        commentData: {
                            type: drawType,
                            path: pointerData,
                            stroke: toolsConfig.color,
                            strokeWidth: toolsConfig.drawWidth,
                            tempId: that.pathTempId
                        }
                    }
                };
                if (shareStatus.isUpBigscreen) {
                    that.shareCommToBs(shareData);
                }
                if (shareStatus.isShare || shareStatus.isBeShare) {
                    that.shareComm(shareData);
                }
                path = null;
            }
        } else {
            canvas.isDrawingMode = false;
        }
        switch (drawType) {
            case toolsEnum.Line: //直线
                var tT = toolsConfig.drawWidth / 2;
                canvasObject = new fabric.Line([mouseFrom.x, mouseFrom.y - tT, mouseTo.x - tT, mouseTo.y - tT], {
                    stroke: toolsConfig.color,
                    strokeWidth: toolsConfig.drawWidth
                });
                canvasObject.set({
                    userId: userId,
                    selectable: false,
                    isNew: true,
                })
                break;

            case toolsEnum.Ellipse: //椭圆
                var left = mouseFrom.x,
                    top = mouseFrom.y,
                    tx = Math.abs(left - mouseTo.x),
                    ty = Math.abs(top - mouseTo.y);
                canvasObject = new fabric.Ellipse({
                    left: left,
                    top: top,
                    stroke: toolsConfig.color,
                    fill: "rgba(255, 255, 255, 0)",
                    originX: "center",
                    originY: "center",
                    rx: tx,
                    ry: ty,
                    strokeWidth: toolsConfig.drawWidth,
                });
                canvasObject.set({
                    userId: userId,
                    selectable: false,
                    isNew: true,
                })
                break;
            case toolsEnum.Rectangle: //长方形
                var path =
                    "M " +
                    mouseFrom.x +
                    " " +
                    mouseFrom.y +
                    " L " +
                    mouseTo.x +
                    " " +
                    mouseFrom.y +
                    " L " +
                    mouseTo.x +
                    " " +
                    mouseTo.y +
                    " L " +
                    mouseFrom.x +
                    " " +
                    mouseTo.y +
                    " L " +
                    mouseFrom.x +
                    " " +
                    mouseFrom.y +
                    " z";
                canvasObject = new fabric.Path(path, {
                    userId: userId,
                    stroke: toolsConfig.color,
                    strokeWidth: toolsConfig.drawWidth,
                    fill: "rgba(255, 255, 255, 0)",
                    selectable: false,
                    isNew: true
                });
                canvas.renderAll();
                //也可以使用fabric.Rect
                break;
            case toolsEnum.Select:
                break;
            case toolsEnum.Text:
                textbox = new fabric.Textbox("", {
                    userId: userId,
                    width: 300,
                    left: mouseFrom.x,
                    top: mouseFrom.y,
                    fontSize: toolsConfig.fontSize,
                    fontFamily: toolsConfig.fontFamily,
                    borderColor: "#2c2c2c",
                    fill: toolsConfig.color,
                    /*缩放等功能*/
                    hasControls: true,
                    selectable: false,
                    isNew: true
                });
                /*新增唯一ID*/
                textbox.id = guid();
                canvas.add(textbox);
                textbox.enterEditing();
                textbox.hiddenTextarea.focus();
                // dmMethod.focusPage =  that.pageNum;
                break;
            default:
                break;
        }
        if (canvasObject) {
            canvasObject.id = guid();
            canvas.add(canvasObject);
            drawingObject = canvasObject;
        }
    }

    //用于生成uuid
    function S4() {
        return (((1 + Math.random()) * 0x10000) | 0).toString(16).substring(1);
    }
    function guid() {
        return (S4() + S4() + "-" + S4() + "-" + S4() + "-" + S4() + "-" + S4() + S4() + S4());
    }

    /*移动已绘制的图形  canvas对象  图形对象 移动目标值*/
    this.moveObj = function (canvas, obj, value) {
        if (obj) {
            obj.animate({
                left: value.left,
                top: value.top,
                scaleX: value.scaleX,
                scaleY: value.scaleY,
                angle: value.angle
            }, {
                duration: 500,
                onChange: function () {
                    obj.setCoords();
                    canvas.renderAll();

                },
                onComplete: function () {

                }
            });
        }
    };
    /*根据id获取已绘制对象*/
    this.getObjectById = function (id, type) {
        var allObjets = canvas.getObjects(type);
        for (var i = 0; i < allObjets.length; i++) {
            if (allObjets[i].id === id)
                return allObjets[i];
        }
        return null;
    };
    /*根据信息移动修改已绘制对象*/
    this.modifyingKlassByData = function (data) {
        that.moveObj(canvas, that.getObjectById(data.id, data.type), data)
    };

    /*根据路径绘制*/
    this.addPath = function (data, userIdVal) {
        commentObj.isDraw = true;
        var path = new fabric.Path(data.path);
        path.set({
            selectable: false,
            userId: userIdVal,
            id: data.id,
            strokeWidth: data.strokeWidth,
            stroke: data.stroke,
            fill: ""
        });
        /* 屏蔽某个人的批注 */
        if (that.blacklist.length > 0 && that.blacklist.indexOf(userIdVal) > -1) {
            path.visible = false;
        }
        canvas.add(path);
    };
    /**圆 */
    this.addEllipsePath = function (data, userIdVal) {

        commentObj.isDraw = true;
        var path = new fabric.Ellipse({
            left: data.path.left,
            top: data.path.top,
            stroke: data.stroke,
            fill: "rgba(255, 255, 255, 0)",
            originX: "center",
            originY: "center",
            rx: data.path.rx,
            ry: data.path.ry,
            strokeWidth: data.strokeWidth,
            selectable: false,
            userId: userIdVal,
            id: data.id,
        });
        /* 屏蔽某个人的批注 */
        if (that.blacklist.length > 0 && that.blacklist.indexOf(userIdVal) > -1) {
            path.visible = false;
        }
        canvas.add(path);
    };

    /**线 */
    this.addLinePath = function (data, userIdVal) {

        commentObj.isDraw = true;
        var path = new fabric.Line([data.path.fx, data.path.fy, data.path.tx, data.path.ty], {
            stroke: data.stroke,
            strokeWidth: data.strokeWidth,

            selectable: false,
            userId: userIdVal,
            id: data.id,
        });
        /* 屏蔽某个人的批注 */
        if (that.blacklist.length > 0 && that.blacklist.indexOf(userIdVal) > -1) {
            path.visible = false;
        }
        canvas.add(path);
    };


    /*根据路径绘制铅笔对象
    * 根据目前方法  单独移除并重绘的方式相对 改变对象高宽后整体重绘 更节约开销*/
    this.addPencilPath = function (data, userIdVal) {
        commentObj.isDraw = true;
        var pathObj = this.getObjectById(data.tempId, "path");
        if (data.tempId && !data.id) {
            tempPencilMap.set(data.tempId, data.tempId);
            if (pathObj) {
                var newPath = pathObj.path.splice(0, pathObj.path.length - 1).concat(data.path);
                canvas.remove(pathObj);
                var path = new fabric.Path(newPath);
                path.set({
                    selectable: false,
                    strokeLineCap: "round",
                    strokeLineJoin: "round",
                    userId: userIdVal,
                    id: data.tempId,
                    strokeWidth: data.strokeWidth,
                    stroke: data.stroke,
                    fill: ""
                });
                /* 屏蔽某个人的批注 */
                if (that.blacklist.length > 0 && that.blacklist.indexOf(userIdVal) > -1) {
                    path.visible = false;
                }
                canvas.add(path);
            } else {
                pathObj = new fabric.Path(data.path);
                pathObj.set({
                    selectable: false,
                    userId: userIdVal,
                    strokeLineCap: "round",
                    strokeLineJoin: "round",
                    id: data.tempId,
                    strokeWidth: data.strokeWidth,
                    stroke: data.stroke,
                    fill: ""
                });
                canvas.add(pathObj);
            }

        } else if (data.tempId && data.id) {
            tempPencilMap.delete(data.tempId);
            if (pathObj) {
                pathObj.set({ id: data.id });
            }
        }
        /* 屏蔽某个人的批注 */
        if (that.blacklist.length > 0 && that.blacklist.indexOf(userIdVal) > -1) {
            pathObj.visible = false;
            canvas.renderAll();
        }
    };


    /*激光笔*/
    this.addLaserPath = function (data, userIdVal) {
        var pathObj = this.getObjectById(data.tempId, "path");
        if (data.tempId && !data.id) {
            if (pathObj) {
                var newPath = pathObj.path.splice(0, pathObj.path.length - 1).concat(data.path);
                canvas.remove(pathObj);
                pathObj = new fabric.Path(newPath);
                pathObj.set({
                    strokeLineCap: "round",
                    strokeLineJoin: "round",
                    userId: userIdVal,
                    id: data.tempId,
                    strokeWidth: data.strokeWidth,
                    stroke: data.stroke,
                    fill: ""
                });
                canvas.add(pathObj);
            } else {
                pathObj = new fabric.Path(data.path);
                pathObj.set({
                    selectable: false,
                    userId: userIdVal,
                    strokeLineCap: "round",
                    strokeLineJoin: "round",
                    id: data.tempId,
                    strokeWidth: data.strokeWidth,
                    stroke: data.stroke,
                    fill: ""
                });
                canvas.add(pathObj);
            }
        } else if (data.tempId && data.id) {
            canvas.remove(pathObj);
        }
    };



    /*删除双指缩放所画的*/
    this.deletePath = function (data, userIdVal) {
        var pathObj = this.getObjectById(data.tempId, "path");
        if (data.tempId && !data.id) {
            if (pathObj) {
                canvas.remove(pathObj);
            }
        }
    };



    /*根据文字变化绘制*/
    this.changeTextObjet = function (data, userIdVal) {
        commentObj.isDraw = true;
        var textobj = this.getObjectById(data.id, data.type.toLowerCase());
        if (textobj) {
            textobj.set({
                userId: userIdVal,
                text: data.text,
                fill: data.fill,
                fontSize: data.fontSize,
                fontFamily: data.fontFamily,
                selectable: false,
                selected: false,
            });
            /* 屏蔽某个人的批注 */
            if (that.blacklist.length > 0 && that.blacklist.indexOf(userIdVal) > -1) {
                textobj.visible = false;
            }
            canvas.renderAll();
        } else {
            textbox = new fabric.Textbox(data.text, {
                userId: userIdVal,
                width: 300,
                zoomX: data.zoomX,
                zoomY: data.zoomY,
                id: data.id,
                left: data.left,
                top: data.top,
                fontSize: data.fontSize,
                fontFamily: data.fontFamily,
                fill: data.fill,
                /*缩放等功能*/
                hasControls: true,
                selectable: false,
            });
            /* 屏蔽某个人的批注 */
            if (that.blacklist.length > 0 && that.blacklist.indexOf(userIdVal) > -1) {
                textbox.visible = false;
            }
            canvas.add(textbox);
        }
    };

    /*橡皮、选择 工具  针对选择事件*/
    this.selectionCreated = function (o) {
        /*选择工具 多选的情况下*/
        if (drawType == toolsEnum.Select && o.selected.length > 0 && (shareStatus.isShare || shareStatus.isBeShare || shareStatus.isUpBigscreen)) {
            var activeObjects = o.selected;
            canvas._discardActiveObject();
            canvas._setActiveObject(activeObjects[0]);
            canvas.renderAll();
            return;
        }
        if (drawType !== toolsEnum.Eraser || !o.target) return;
        var sharefun = function (id, type) {
            if (shareStatus.isShare || shareStatus.isBeShare || shareStatus.isUpBigscreen) {
                shareData.data = {
                    type: STEnum.COMMENT,
                    command: {
                        fileId: fileId,
                        isComment: isComment,
                        pageNum: that.pageNum,
                        commentData: {
                            id: id,
                            type: drawType,
                            objType: type
                        }
                    }
                };
                if (shareStatus.isUpBigscreen) {
                    that.shareCommToBs(shareData);
                }
                if (shareStatus.isShare || shareStatus.isBeShare) {
                    that.shareComm(shareData);
                }
            }
        };
        if (o.target._objects) { // 框选
            o.target._objects.forEach(item => {
                /*绘画完成的才能擦除*/
                if (!tempPencilMap.get(item.id)) {
                    canvas.remove(item);
                    sharefun(item.id, item.type);
                }
            })
        } else {
            /*绘画完成的才能擦除*/
            if (!tempPencilMap.get(o.target.id)) {
                canvas.remove(o.target); // 单选
                sharefun(o.target.id, o.target.type);
            }

        }
        canvas.discardActiveObject(); // 取消当前选中
    };

    /*选择工具修改对象*/
    this.modifyingKlass = function (event) {

        var activeObject = event.target;
        activeObject.setCoords();
        canvas.renderAll();
        if (typeof currentMoveTimeout !== 'undefined')
            clearTimeout(currentMoveTimeout);

        currentMoveTimeout = setTimeout(function () {
            if (shareStatus.isShare || shareStatus.isBeShare || shareStatus.isUpBigscreen) {
                shareData.data = {
                    type: STEnum.Comment_Move,
                    command: {
                        fileId: fileId,
                        isComment: isComment,
                        pageNum: that.pageNum,
                        commentData: {
                            top: activeObject.top,
                            left: activeObject.left,
                            scaleX: activeObject.scaleX,
                            scaleY: activeObject.scaleY,
                            angle: activeObject.angle,
                            id: activeObject.id,
                            type: activeObject.type
                        }
                    }
                };
                if (shareStatus.isUpBigscreen) {
                    that.shareCommToBs(shareData);
                }
                if (shareStatus.isShare || shareStatus.isBeShare) {
                    that.shareComm(shareData);
                }

            }
        }, 25);
    };

    /*取消选中*/
    this.cancalSelectionObj = function () {
        canvas.discardActiveObject();
        canvas.renderAll();
    };


    /*魔棒擦除*/
    this.deleteSelectionObj = function (data) {
        canvas.remove(that.getObjectById(data.id, data.objType));
    };

    /*命令发送*/
    this.shareComm = function (shareData) {
        websocketObj.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareComment", shareData, null, meetingId, null, null, [dmEnum.clientType.PAD, dmEnum.clientType.ELEVATOR, dmEnum.clientType.ELEVATOR_BIG_SCREEN, dmEnum.clientType.PAD_BIG_SCREEN], "Allow")
    };

    /*命令发送*/
    this.shareCommToBs = function (shareData) {
        websocketObj.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareComment", shareData, null, meetingId, null, null, [dmEnum.clientType.ELEVATOR_BIG_SCREEN, dmEnum.clientType.PAD_BIG_SCREEN], "Allow");
    };

    /*初始化已保存的数据渲染*/
    this.initData = function (jsonData) {
        if (jsonData) {
            jsonData instanceof Object ? canvas.loadFromJSON(jsonData) : canvas.loadFromJSON(JSON.parse(jsonData));
        } else {
            canvas.loadFromJSON({});
        }
        /*存在则直接重新渲染*/
        if (that.blacklist.length > 0) {
            that.redrawByBlacklist(that.blacklist)
        }
    };

    /*返回保存序列化数据 TODO 是否需要base64图片*/
    this.saveCommentData = function () {
        // return that.isDraw?{
        //     canvasData:JSON.stringify(canvas.toJSON()),
        //     imgData:canvas.toDataURL(),
        //     pageNum:that.pageNum
        // }:null;
        isDraw = false;
        commentObj.isDraw = false;
        canvas.getObjects().forEach(function (item) {
            item.isNew = false;
        });
        return JSON.stringify(canvas.toJSON());
    };
    /*取消保存方法*/
    this.cancelSaveCommentData = function () {
        isDraw = false;
        commentObj.isDraw = false;
        canvas.getObjects().forEach(function (item) {
            if (item.isNew) {
                canvas.remove(item);
            }
        });
    };

    /*获取当前画板快照*/
    this.getSnapshot = function () {
        return JSON.stringify(canvas.toJSON());
    };

    /*获取当前页面图片*/
    this.getBase64Pic = function () {
        return canvas.toDataURL();
    };

    /*笔触颜色*/
    this.setColor = function (colorOfPen) {
        toolsConfig.color = colorOfPen;
        canvas.freeDrawingBrush.color = toolsConfig.color;
        shareData.sender.color = toolsConfig.color;
        that.deleteEmptyText();
    };
    /*笔触大小*/
    this.setDrawWidth = function (drawWidthValue) {
        toolsConfig.drawWidth = drawWidthValue;
        canvas.freeDrawingBrush.width = toolsConfig.drawWidth;
        that.deleteEmptyText();
    };

    /*文字字体*/
    this.setfontFamily = function (fontFamilyValue) {
        toolsConfig.fontFamily = fontFamilyValue;
        that.deleteEmptyText();
    };

    /*文字大小*/
    this.setfontSize = function (fontSizeValue) {
        toolsConfig.fontSize = fontSizeValue;
        that.deleteEmptyText();
    };
    /*清空画板*/
    this.clearCanvas = function () {
        commentObj.isDraw = true;
        isDraw = true;
        canvas.clear();
    };

    /*是否有批注  已批注页*/
    this.hadDrawed = function () {
        return canvas.getObjects().length > 0;
    };

    /*根据黑名单 不显示*/
    this.redrawByBlacklist = function (blackUserList) {
        that.blacklist = blackUserList;
        canvas.getObjects().forEach(function (item) {
            if (that.blacklist.indexOf(item.userId) > -1) {
                item.visible = false;
            } else {
                item.visible = true;
            }
        });
        canvas.renderAll();
    };

    /*销毁整个对象*/
    this.disposeAll = function () {
        canvas.setWidth(0);
        canvas.setHeight(0);
        canvas.dispose();
        $("#" + canvasDomId).remove();
    };

    /*开关批注*/
    this.setComment = function (comment) {
        isComment = comment;
        canvas.isComment = comment;
        if (drawType == toolsEnum.Pen || drawType == toolsEnum.LaserPen) {
            canvas.isDrawingMode = comment;
        }
        that.deleteEmptyText();
    };

    /*缩放canvas*/
    this.changeDrawArea = function () {
        var _args = arguments || {};
        var scale = _args[0];
        var _width = _args[1] || $("#" + canvasDomId).width();
        var _height = _args[2] || $("#" + canvasDomId).height();
        canvas.setWidth(_width);
        canvas.setHeight(_height);
        canvas.setZoom(scale);
        that.scale = scale;
        return true;
    };
    /*当前页是否批注状态*/
    this.isComment = function () {
        return isComment;
    };

    /*退出当前编辑并且删除当前textbox*/
    this.deleteEmptyText = function () {
        if (textbox) {
            //退出文本编辑状态
            textbox.editable = false;
            textbox.exitEditing();
            if (textbox.text == "") {
                canvas.remove(textbox);
            }
            textbox = null;
        }
    };

    this.isDraw = function () {
        return isDraw;
    };

    this.setIsDraw = function (isdraw) {
        isDraw = isdraw;
        commentObj.isDraw = isdraw;
    };

    this.reDrawCanvas = function () {
        return new canvasFabric(dom, config);
    }

}
