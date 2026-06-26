import "../../../../../assets/js/dmplug/keyBoard/css/simple-input-method.css";
import { openSoftBoard, hideAndroidBoard, closeSoftBoard } from "../../../../../assets/js/dmplug/keyBoard/js/useSoftBoard.js";
function canvasBlankFabric(dom, config) {
    /** 变量声明 */
    var mouseFrom = {},
        mouseTo = {},
        drawType = config.toolName,
        textbox = null,
        that = this;
    /*是否已绘制标记  用作保存时判断*/
    var isDraw = false;
    var canvasDomId = dom;
    var isstart = false;
    var toolsConfig = {
        /** 笔触宽度, */
        drawWidth: config.drawWidth || 2,
        /** 画笔颜色 */
        color: config.color || "red",
        fontSize: config.fontSize || 20,
        fontFamily: config.fontFamily || "黑体"
    };
    /** 当前绘制对象 */
    var drawingObject = null;
    /** 绘制移动计数器 */
    var moveCount = 1;
    /** 绘制状态 */
    var doDrawing = false;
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
    /** 初始化画板 */
    var canvas = new fabric.Canvas(dom, {
        width: config.width,
        height: config.height,
        isDrawingMode: false,
        /*canvas可以滚动*/
        allowTouchScrolling: true,
        selectable: false,
        selection: false,
        isComment: false,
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

    /** 设置自由绘颜色 */
    canvas.freeDrawingBrush.color = toolsConfig.color;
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

    /** 绑定画板事件 */
    canvas.on("mouse:down", function (options) {
        if (!isComment) {
            return;
        }
        that.deleteEmptyText();
        var xy = transformMouse(options.pointer.x, options.pointer.y);
        mouseFrom.x = xy.x;
        mouseFrom.y = xy.y;
        doDrawing = true;
        if (drawType == toolsEnum.Text) {
            drawing();
        } else if ((drawType == toolsEnum.Pen || drawType == toolsEnum.LaserPen) && (shareStatus.isShare || shareStatus.isBeShare)) {
            isstart = true;
            if (that.pathTempId == null) {
                that.pathTempId = guid();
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
            that.shareComm(shareData);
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
        if (drawType != toolsEnum.Text && drawType != toolsEnum.Select && drawType != toolsEnum.Eraser && (shareStatus.isShare || shareStatus.isBeShare) && options.currentTarget) {
            shareData.data =
            {
                type: STEnum.COMMENT,
                command: {
                    fileId: fileId,
                    isComment: isComment,
                    pageNum: that.pageNum,
                    commentData: {
                        type: drawType,
                        path: drawType === toolsEnum.Rectangle ? options.currentTarget.path : [],
                        stroke: toolsConfig.color,
                        strokeWidth: toolsConfig.drawWidth,
                        id: options.currentTarget.id,
                        tempId: that.pathTempId
                    }
                }
            };
            that.shareComm(shareData);
            that.pathTempId = null;
            /*激光笔绘制去除*/
            if (drawType === toolsEnum.LaserPen) {
                canvas.remove(options.currentTarget)
            }
        }
        var xy = transformMouse(options.pointer.x, options.pointer.y);
        mouseTo.x = xy.x;
        mouseTo.y = xy.y;
        drawingObject = null;
        moveCount = 1;
        doDrawing = false;
    });
    canvas.on("mouse:move", function (options) {
        if (!isComment) {
            return;
        }
        if (moveCount % 2 && !doDrawing) {
            /** 减少绘制频率 */
            return;
        }
        /** TODO 鼠标拖动时所选择的对象 options.target */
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
        if (shareStatus.isShare || shareStatus.isBeShare) {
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
            that.shareComm(shareData);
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

    /** 坐标转换 */
    function transformMouse(mouseX, mouseY) {
        return { x: mouseX / that.scale, y: mouseY / that.scale };
    }

    /** 绑定工具事件 */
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
        /** 取消当前选中 */
        canvas.discardActiveObject();
        canvas.renderAll();
    };

    /** 绘画方法 */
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

        if (drawType === toolsEnum.Pen || drawType === toolsEnum.LaserPen) {
            canvas.isDrawingMode = true;
            if ((shareStatus.isShare || shareStatus.isBeShare) && isstart && moveCount % 2 == 0) {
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
                that.shareComm(shareData);
                path = null;
            }
        } else {
            canvas.isDrawingMode = false;
        }
        switch (drawType) {
            /** 直线 */
            case "line":
                canvasObject = new fabric.Line([mouseFrom.x, mouseFrom.y, mouseTo.x, mouseTo.y], {
                    stroke: toolsConfig.color,
                    strokeWidth: toolsConfig.drawWidth
                });
                break;

            /** 椭圆 */
            case "ellipse":
                var left = mouseFrom.x,
                    top = mouseFrom.y;
                canvasObject = new fabric.Ellipse({
                    left: left,
                    top: top,
                    stroke: toolsConfig.color,
                    fill: "rgba(255, 255, 255, 0)",
                    originX: "center",
                    originY: "center",
                    rx: Math.abs(left - mouseTo.x),
                    ry: Math.abs(top - mouseTo.y),
                    strokeWidth: toolsConfig.drawWidth
                });
                break;
            /** 长方形 */
            case toolsEnum.Rectangle:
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
                /** 也可以使用fabric.Rect */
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

    /** 用于生成uuid */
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
        var path = new fabric.Path(data.path,{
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
                var path = new fabric.Path(newPath,{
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
                pathObj = new fabric.Path(data.path,{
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
            pathObj.set({
                id: data.id
            });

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
                pathObj = new fabric.Path(newPath,{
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
                pathObj = new fabric.Path(data.path,{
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
        if (drawType == toolsEnum.Select && o.selected.length > 0 && (shareStatus.isShare || shareStatus.isBeShare)) {
            var activeObjects = o.selected;
            canvas._discardActiveObject();
            canvas._setActiveObject(activeObjects[0]);
            canvas.renderAll();
            return;
        }
        if (drawType !== toolsEnum.Eraser || !o.target) return;
        var sharefun = function (id, type) {
            if (shareStatus.isShare || shareStatus.isBeShare) {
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
                that.shareComm(shareData);
            }
        };
        /** 框选 */
        if (o.target._objects) {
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
                /** 单选 */
                canvas.remove(o.target);
                sharefun(o.target.id, o.target.type);
            }

        }
        /** 取消当前选中 */
        canvas.discardActiveObject();
    };

    /*选择工具修改对象*/
    this.modifyingKlass = function (event) {

        var activeObject = event.target;
        activeObject.setCoords();
        canvas.renderAll();
        if (typeof currentMoveTimeout !== 'undefined')
            clearTimeout(currentMoveTimeout);

        currentMoveTimeout = setTimeout(function () {
            if (shareStatus.isShare || shareStatus.isBeShare) {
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
                that.shareComm(shareData);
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
        websocketObj.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareBlank", shareData, null, meetingId, null, null, [2, 3, 4], "Allow");
    };

    /*初始化已保存的数据渲染*/
    this.initData = function (jsonData) {
        /** canvas.loadFromJSON(JSON.parse(jsonData)); */
        canvas.loadFromJSON(jsonData);
        /*存在则直接重新渲染*/
        if (that.blacklist.length > 0) {
            that.redrawByBlacklist(that.blacklist)
        }
    };

    /*返回保存序列化数据 TODO 是否需要base64图片*/
    this.saveCommentData = function () {
        /**
         * return that.isDraw?{
         *     drawData:JSON.stringify(canvas.toJSON()),
         *     imgData:canvas.toDataURL(),
         *     pageNum:that.pageNum
         * }:null;
         */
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
            /** 退出文本编辑状态 */
            textbox.editable = false;
            textbox.exitEditing();
            if (textbox.text == "") {
                canvas.remove(textbox);
            }
            textbox = null;
        }
    };

}
window.canvasBlankFabric = canvasBlankFabric;