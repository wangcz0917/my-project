function canvasFabric(dom, config) {

    var that = this;

    // 变量声明
    // 批注起点
    var mouseFrom = {};
    // 批注终点
    var mouseTo = {};
    // 批注工具
    var drawType = config.toolName;
    // 文字输入框
    var textbox = null;

    /*是否已绘制标记  用作保存时判断*/
    var isDraw = config.isDraw || false;
    // 画布的id
    var canvasDomId = dom;
    // 单笔批注中
    var isstart = false;

    /*当前是否为双指操作*/
    var isDoubleFinger = false;
    // 批注当前一笔中,是否处于双指操作
    var historyHasDoubleDraw = false;
    // 批注配置
    var toolsConfig = {
        // 默认笔触宽度
        drawWidth: config.drawWidth || 2,
        // 默认画笔颜色
        color: config.color || "red",
        // 默认字号大小
        fontSize: config.fontSize || 20,
        // 默认字体
        fontFamily: config.fontFamily || "黑体"
    };
    // 当前绘制对象 长方形、椭圆、直线等临时对象，用于绘制时移除上一操作
    var drawingObject = null;
    // 操作笔迹超时对象
    var currentMoveTimeout;
    // 是否开启了批注
    var isComment = config.isComment || false;
    // 用户id
    var userId = config.userId;
    /*不显示人名单  黑名单*/
    this.blacklist = config.blackUserList;
    /*当前正在批注笔画的标记位*/
    var pathIndex = 0;
    /*缩放比率*/
    this.scale = config.scale;
    // 最后使用的工具
    var lastTools = toolsEnum.Pen;
    //初始化画板
    var canvas = new fabric.Canvas(dom, {
        width: config.width,
        height: config.height,
        // 是否为笔或激光笔工具
        isDrawingMode: false,
        /*canvas是否支持滚动*/
        allowTouchScrolling: true,
        // 是否开启可选模式
        selectable: false,
        // 是否开启组选模式
        selection: false,
        // 是否开启了批注
        isComment: isComment
    });

    // ****手笔分离事件-开始*****
    var domPself = document.getElementById(dom).parentElement.parentElement;
    domPself.addEventListener('pointerdown', function (event) {
        // 手笔分离没开启，意味着没有检测到过笔，发现是笔操作后，自动开启手笔分离
        if (!that.isSeparByPencil && event.pointerType == 'pen') {
            that.isSeparByPencil = true;
            // 检测到笔
            config.checkedPen();
        }
        // 判断电磁笔
        if (that.isSeparByPencil) {
            switch (event.pointerType) {

                case 'pen': {
                    /*切换铅笔*/
                    if (event.button == 0) {

                        isComment = true;
                        canvas.isComment = true;
                        if (drawType == toolsEnum.Pen) {
                            canvas.isDrawingMode = true;
                        }

                        // 落笔展开批注栏功能
                        config.openMarktoolFun();
                    }
                    /*切换橡皮*/
                    else if (event.button == 5) {

                        lastTools = drawType;
                        isComment = true;
                        canvas.isComment = true;
                        that.changeTools(toolsEnum.Eraser);
                    }
                }
                    break;
                default: {

                    /*关闭批注*/
                    isComment = false;
                    canvas.isComment = false;
                }
                    break;
            }
        }
    }, true);
    domPself.addEventListener('pointerup', function (event) {
        if (that.isSeparByPencil) {
            switch (event.pointerType) {
                case 'pen': {
                    /*切换橡皮*/
                    if (event.button == 5) {
                        /*需要做延迟 不然太快执行导致无法选中对象*/
                        setTimeout(function () {
                            // 切换成原来的工具
                            isComment = true;
                            canvas.isComment = true;
                            that.changeTools(lastTools);
                            if (drawType == toolsEnum.Pen) {
                                canvas.isDrawingMode = true;
                            }
                        }, 500);
                    }
                }
                    break;
            }
        }
    }, false);
    // ****手笔分离事件-结束*****

    canvas.setZoom(that.scale);

    // 是否有电磁笔,进行手笔分离
    this.isSeparByPencil = config.isSeparByPencil || false;
    // 文件页id
    this.id = config.id;
    // fabric canvas对象
    this.canvas = canvas;
    // 临时GUID
    this.pathTempId = null;
    /*未完成的笔画对象id*/
    var tempPencilMap = new Map();
    // 协同状态
    this.shareStatus = config.shareStatus || {
        isShare: false
    };

    //设置自由绘颜色
    canvas.freeDrawingBrush.color = toolsConfig.color;
    //设置自由绘笔触
    canvas.freeDrawingBrush.width = toolsConfig.drawWidth;

    //绑定画板事件
    canvas.on("mouse:down", function (options) {
        // 未开启批注 或 双指操作时
        if (!isComment || isDoubleFinger) {
            return;
        }

        //清空双指历史操作记录
        historyHasDoubleDraw = false;

        that.deleteEmptyText();
        var xy = transformMouse(options.pointer.x, options.pointer.y);
        mouseFrom.x = xy.x;
        mouseFrom.y = xy.y;
        if (drawType == toolsEnum.Text) {
            drawing();
        } else if ((drawType == toolsEnum.Pen || drawType == toolsEnum.LaserPen) && that.shareStatus.isShare) {
            isstart = true;
            if (that.pathTempId == null) {
                that.pathTempId = guid();
            }
            var commentData = {
                type: toolsEnum.Pen,
                path: [],
                stroke: toolsConfig.color,
                strokeWidth: toolsConfig.drawWidth,
                id: null,
                tempId: that.pathTempId
            };
            config.shareComm(STEnum.COMMENT, commentData);
        }
        if (!isDraw && drawType != toolsEnum.LaserPen) {
            isDraw = true;
            // that.trigger("drawing");
        }
    });
    canvas.on("mouse:up", function (options) {
        pathIndex = 0;
        isstart = false;
        mouseFrom.x = 0;
        mouseFrom.y = 0;
        if (!isComment) {
            return;
        }
        // 只有笔和文本时发送绘制事件（缩略图）
        if (isDraw && (drawType === toolsEnum.Pen || drawType === toolsEnum.Text)) {
            if (!(isDoubleFinger || historyHasDoubleDraw)) {
                that.trigger("drawing");
            }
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
        if (drawType != toolsEnum.Text && drawType != toolsEnum.Select && drawType != toolsEnum.Eraser && that.shareStatus.isShare && options.currentTarget) {
            var pathT = function () {
                // 矩形
                if (drawType === toolsEnum.Rectangle) {
                    return options.currentTarget.path;
                }
                // 椭圆
                else if (drawType === toolsEnum.Ellipse) {
                    return {
                        left: options.currentTarget.left,
                        top: options.currentTarget.top,
                        rx: options.currentTarget.rx,
                        ry: options.currentTarget.ry
                    }
                }
                // 直线
                else if (drawType === toolsEnum.Line) {
                    return {
                        fx: options.currentTarget.x1,
                        fy: options.currentTarget.y1,
                        tx: options.currentTarget.x2,
                        ty: options.currentTarget.y2
                    }
                }
            }
            var commentData = {
                type: drawType,
                path: pathT(),
                stroke: toolsConfig.color,
                strokeWidth: toolsConfig.drawWidth,
                id: options.currentTarget.id,
                tempId: that.pathTempId
            };
            config.shareComm(STEnum.COMMENT, commentData);
            that.pathTempId = null;
        }
        /*激光笔绘制去除*/
        if (drawType === toolsEnum.LaserPen) {
            canvas.remove(options.currentTarget)
        }
        /*双指不分享  双指翻页在调整模式下会被删掉选中部分*/
        if (isDoubleFinger && drawType === toolsEnum.Pen) {
            canvas.remove(options.currentTarget);
        }
        var xy = transformMouse(options.pointer.x, options.pointer.y);
        mouseTo.x = xy.x;
        mouseTo.y = xy.y;
        drawingObject = null;
    });
    canvas.on("mouse:move", function (options) {
        // 未开启批注 或 未开始批注 或 双指操作时
        if (!isComment || !isstart || isDoubleFinger) {
            return;
        }

        //TODO 鼠标拖动时所选择的对象 options.target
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
        if (that.shareStatus.isShare) {
            var commentData = {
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
            };
            config.shareComm(STEnum.COMMENT, commentData);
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
        // 单笔生成后，验证是否为双指操作，如果是，刚则删除该笔
        if ((isDoubleFinger || historyHasDoubleDraw) && e.target.id == undefined) {
            canvas.remove(e.target);
            if (that.shareStatus.isShare) {
                var commentData = {
                    type: toolsEnum.Delete,
                    tempId: that.pathTempId
                };
                config.shareComm(STEnum.COMMENT, commentData);
            }
        }
    });

    //坐标转换
    function transformMouse(mouseX, mouseY) {
        return { x: mouseX / that.scale, y: mouseY / that.scale };
    }

    // 清空双指绘制
    this.clearDoubleDraw = function (e) {
        if (e) {
            historyHasDoubleDraw = true;
            isDoubleFinger = true;
            canvas.isComment = false;
        }
        else {
            isDoubleFinger = false;
            canvas.isComment = true;
        }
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

    //绘画方法
    function drawing() {
        if (!isDraw && drawType != toolsEnum.LaserPen) {
            isDraw = true;
            // that.trigger("drawing");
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
            if (that.shareStatus.isShare && isstart) {
                /* 将当前点坐标专为path坐标*/
                var a = canvas.freeDrawingBrush;
                var pointerData = a.convertPointsToSVGPath(a._points);
                if (pathIndex == 0) {
                    pathIndex = pointerData.length - 1;
                } else {
                    pointerData = pointerData.splice(pathIndex);
                    pathIndex = pathIndex + pointerData.length - 1;
                }
                var commentData = {
                    type: drawType,
                    path: pointerData,
                    stroke: toolsConfig.color,
                    strokeWidth: toolsConfig.drawWidth,
                    tempId: that.pathTempId
                };
                config.shareComm(STEnum.COMMENT, commentData);
                path = null;
            }
        } else {
            canvas.isDrawingMode = false;
        }
        switch (drawType) {
            //直线
            case toolsEnum.Line:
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
            //椭圆
            case toolsEnum.Ellipse:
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
            //长方形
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
                onComplete: function () { }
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
        isDraw = true;
        that.trigger("drawing");
        var path = new fabric.Path(data.path, {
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

        isDraw = true;
        that.trigger("drawing");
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

        isDraw = true;
        that.trigger("drawing");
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
        isDraw = true;
        that.trigger("drawing");
        var pathObj = this.getObjectById(data.tempId, "path");
        if (data.tempId && !data.id) {
            tempPencilMap.set(data.tempId, data.tempId);
            if (pathObj) {
                var newPath = pathObj.path.splice(0, pathObj.path.length - 1).concat(data.path);
                canvas.remove(pathObj);
                var path = new fabric.Path(newPath, {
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
                pathObj = new fabric.Path(data.path, {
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
            if (pathObj) pathObj.visible = false;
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
                pathObj = new fabric.Path(newPath, {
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
                pathObj = new fabric.Path(data.path, {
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
        isDraw = true;
        that.trigger("drawing");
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
        if (drawType == toolsEnum.Select && o.selected.length > 0 && that.shareStatus.isShare) {
            var activeObjects = o.selected;
            canvas._discardActiveObject();
            canvas._setActiveObject(activeObjects[0]);
            canvas.renderAll();
            return;
        }
        if (drawType !== toolsEnum.Eraser || !o.target) return;
        var sharefun = function (_arr) {
            if (that.shareStatus.isShare) {
                var commentData = {
                    group: _arr,
                    type: drawType
                };
                config.shareComm(STEnum.COMMENT, commentData);
            }
        };
        if (o.target._objects) { // 框选
            var _removeArr = [];
            o.target._objects.forEach(item => {
                /*绘画完成的才能擦除*/
                if (!tempPencilMap.get(item.id)) {
                    canvas.remove(item);
                    _removeArr.push({
                        id: item.id,
                        type: item.type
                    })
                }
            })
            sharefun(_removeArr);
        } else {
            /*绘画完成的才能擦除*/
            if (!tempPencilMap.get(o.target.id)) {
                canvas.remove(o.target); // 单选
                sharefun([{
                    id: o.target.id,
                    type: o.target.type
                }]);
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
            if (that.shareStatus.isShare) {
                var commentData = {
                    top: activeObject.top,
                    left: activeObject.left,
                    scaleX: activeObject.scaleX,
                    scaleY: activeObject.scaleY,
                    angle: activeObject.angle,
                    id: activeObject.id,
                    type: activeObject.type
                };
                config.shareComm(STEnum.Comment_Move, commentData);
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
        data?.group.forEach(item => {
            canvas.remove(that.getObjectById(item.id, item.type));
        })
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

    /**
     * 返回保存序列化数据
     * @param {是否清除状态} isClearStatus 
     * @returns 
     */
    this.saveCommentData = function (isClearStatus) {
        // return that.isDraw?{
        //     canvasData:JSON.stringify(canvas.toJSON()),
        //     imgData:canvas.toDataURL(),
        // }:null;
        if (isClearStatus) {
            isDraw = false;
            that.trigger("drawClear");
            canvas.getObjects().forEach(function (item) {
                item.isNew = false;
            });
        }
        return JSON.stringify(canvas.toJSON());
    };

    /*取消保存方法*/
    this.cancelSaveCommentData = function () {
        isDraw = false;
        that.trigger("drawClear");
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
        isDraw = true;
        that.trigger("drawing");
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
        if (canvas.cacheCanvasEl) {
            canvas.setWidth(0);
            canvas.setHeight(0);
            canvas.dispose();
            $("#" + canvasDomId).remove();
        }
    };

    /*开关批注*/
    this.setComment = function (comment) {
        isComment = comment;
        canvas.isComment = comment;
        if (drawType == toolsEnum.Pen || drawType == toolsEnum.LaserPen) {
            canvas.isDrawingMode = comment;
        }
        that.deleteEmptyText();

        // 关闭批注时，取消选中
        if (!comment) {
            that.cancalSelectionObj();
        }
    };

    /*缩放、旋转canvas*/
    this.changeDrawArea = function () {

        var _args = arguments || {};
        var scale = _args[0];
        var _width = _args[1] || $("#" + canvasDomId).width();
        var _height = _args[2] || $("#" + canvasDomId).height();
        let _rotate = _args[3] ?? 0;
        let _rotatePos = _args[4] ?? { x: 0, y: 0 };

        // 旋转画布下面的所有对象
        var rotateCanvasObjects = function (canvas, angleInDegrees) {

            // 通过角度计算弧度
            var angleInRadians = fabric.util.degreesToRadians(angleInDegrees);

            // 取画布的中心点
            var canvasCenter = new fabric.Point(_rotatePos.x, _rotatePos.y);

            // 旋转后的中心位偏移量
            var moveT = 0;
            var moveL = 0;
            if (angleInDegrees % 180 == 90) {
                moveT = _rotatePos.y - _rotatePos.x;
                moveL = _rotatePos.x - _rotatePos.y;
            }

            // 遍历当前画布下的所有对象
            canvas.getObjects().forEach(function (obj) {
                // 取对象的点
                var currentPos = new fabric.Point(obj.left, obj.top);

                // 围绕中心点旋转
                var rotatedPos = fabric.util.rotatePoint(currentPos, canvasCenter, angleInRadians);

                // 确保角度在0~359之间
                let rotateTemp = (obj.angle + angleInDegrees) % 360;
                if (rotateTemp < 0) {
                    rotateTemp = 360 + rotateTemp;
                }
                // 更新每个对象的定位及角度
                obj.set({
                    left: rotatedPos.x - moveL,
                    top: rotatedPos.y - moveT,
                    angle: rotateTemp
                });
            });
        }

        if (_rotate > 0) {
            rotateCanvasObjects(canvas, _rotate);
        }

        canvas.setWidth(_width);
        canvas.setHeight(_height);
        canvas.setZoom(scale);
        that.scale = scale;
        return true;
    };

    /*当前页是否开启了批注状态*/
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

    //注册事件
    this._events = [];
    /**
     * 注册事件
     * @param {事件名称} eventName 
     * @param {触发回调方法} handler 
     */
    this.on = function (eventName, handler) {
        if (!this._events[eventName]) {
            this._events[eventName] = [];
        }
        this._events[eventName].push(handler);
    };

    /**
     * 触发事件
     * @param {事件名称} eventName 
     * @param  {参数} args 
     */
    this.trigger = function (eventName, ...args) {
        if (this._events[eventName]) {
            this._events[eventName].forEach(handler => {
                handler.call(this, ...args);
            });
        }
    }

    /**
     * 关闭事件
     * @param {事件名称} eventName 
     * @param {事件的回调方法} handler 
     */
    this.off = function (eventName, handler) {
        if (this._events[eventName]) {
            this._events[eventName] = this._events[eventName].filter(h => h !== handler);
        }
    }

}

export default canvasFabric;