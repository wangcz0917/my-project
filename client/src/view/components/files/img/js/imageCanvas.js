/** 画板 */
let _dmApi, _dmStore;
//画板
var imageCanvas = function (obj) {
    // DOM对象canvas
    this.canvas = null;
    //笔画颜色
    this.penColor = 'red';
    // jquery对象
    this.canvasObjDiv = $("." + obj).eq(0);
    // 是否画线
    this.isDraw = false;
    // canvas内容
    this.sCommentContext = null;
    // 离头部距离
    this.topLen = 0;
    // 离左边距离
    this.leftLen = 0;
    // 画笔的内容数据集合
    this.brushContentDataList = {
        // 人员id
        id: _dmApi.user.id,
        // 画笔的坐标数据
        points: [],
        // 是否结束
        isEnd: false,
        // 设备分辨率宽度
        width: this.canvasObjDiv.width(),
        // 设备分辨率高度
        height: this.canvasObjDiv.height(),
    };
    // 记录发送的下标
    this.coords = 0;
    // 记录执行到的坐标值
    this.moveToxy = null;

    //定义宽高
    this.reSize = function (pDiv) {
        var sSignCanvas = document.getElementsByClassName(obj)[0];
        sSignCanvas.width = $("." + pDiv).eq(0).width();
        sSignCanvas.height = $("." + pDiv).eq(0).height();
    };
    //事件绑定
    this.bindTouchMouseFun = function () {
        // 当前的canvas对象用于绑定触发事件
        var canvas = this.canvas;
        // 画笔线的粗细值
        var lineWidth = 0;
        // 是否是鼠标按下
        var isMousedown = false;
        // 生命局域对值
        var that = this;
        // 每次画线的下标
        var index = 0;
        // 开始画线过程的事件
        var startT = function (e) {
            // 按压的值用于画线的粗细大小
            var pressure = 0.1;
            // 设置是否画线
            that.isDraw = true;
            // 声明坐标的值
            var x, y;
            // 判断获取事件的值是否有效
            if (e.touches && e.touches[0] && typeof e.touches[0]["force"] !== "undefined") {
                // 有效
                // 判断按压的值大于零
                if (e.touches[0]["force"] > 0) {
                    // 获取按压的值
                    pressure = e.touches[0]["force"];
                }
                // 获取x坐标
                x = e.touches[0].pageX;
                // 获取y坐标
                y = e.touches[0].pageY;
            } else {
                // 无效则设置按压的默认值
                pressure = 1.0;
                // 获取事件的x坐标
                x = e.pageX;
                // 获取事件的y坐标
                y = e.pageY;
            }
            // 设置鼠标是否按下的值
            isMousedown = true;
            // 根据按压的值计算出画线的粗细值
            lineWidth = Math.log(pressure + 1) * 30;
            // 计算y坐标离头部的距离
            y = y - that.topLen;
            x = x - that.leftLen;
            // 把数据放入画笔的内容全局变量数据集合中
            that.brushContentDataList.points.push({
                x: x,
                y: y,
                lineWidth: lineWidth,
                index: index++,
                event: "startT",
            });
            // 设置是否结束值
            that.brushContentDataList.isEnd = false;
            // 根据人员的id执行画笔操作
            that.performBrushOperation();
        };
        // 移动画线过程的事件
        var moveT = function (e) {
            // 判断鼠标是否按下，没有按下则阻止原本作用
            if (!isMousedown) return e.preventDefault();
            // 按压的值用于画线的粗细大小
            var pressure = 0.1;
            // 设置是否画线
            that.isDraw = true;
            // 声明坐标的值
            var x, y;
            // 判断获取事件的值是否有效
            if (e.touches && e.touches[0] && typeof e.touches[0]["force"] !== "undefined") {
                // 判断按压的值大于零
                if (e.touches[0]["force"] > 0) {
                    // 获取按压的值
                    pressure = e.touches[0]["force"];
                }
                // 获取x坐标
                x = e.touches[0].pageX;
                // 获取y坐标
                y = e.touches[0].pageY;
            } else {
                // 无效则设置按压的默认值
                pressure = 1.0;
                // 获取事件的x坐标
                x = e.pageX;
                // 获取事件的y坐标
                y = e.pageY;
            }
            // 根据按压的值计算出画线的粗细值
            lineWidth = (Math.log(pressure + 1) * 40 * 0.2 + lineWidth * 0.8);
            // 计算y坐标离头部的距离
            y = y - that.topLen;
            x = x - that.leftLen;
            // 把数据放入画笔的内容全局变量数据集合中
            that.brushContentDataList.points.push({
                x: x,
                y: y,
                lineWidth: lineWidth,
                index: index++,
                event: "moveT",
            });
            // 根据人员的id执行画笔操作
            that.performBrushOperation();
        };
        // 结束画线过程的事件
        var endT = function (e) {
            // 按压的值用于画线的粗细大小
            var pressure = 0.1;
            // 设置是否画线
            that.isDraw = true;
            // 声明坐标的值
            var x, y;
            // 判断获取事件的值是否有效
            if (e.touches && e.touches[0] && typeof e.touches[0]["force"] !== "undefined") {
                // 判断按压的值大于零
                if (e.touches[0]["force"] > 0) {
                    // 获取按压的值
                    pressure = e.touches[0]["force"];
                }
                // 获取x坐标
                x = e.touches[0].pageX;
                // 获取y坐标
                y = e.touches[0].pageY;
            } else {
                // 无效则设置按压的默认值
                pressure = 1.0;
                // 获取事件的x坐标
                x = e.pageX;
                // 获取事件的y坐标
                y = e.pageY;
            }
            if (!x && !y) {
                // 获取x坐标
                x = e.changedTouches? e.changedTouches[0].pageX : 0;
                // 获取y坐标
                y = e.changedTouches? e.changedTouches[0].pageY : 0;
            }
            // 计算y坐标离头部的距离
            y = y - that.topLen;
            x = x - that.leftLen;
            // 设置鼠标是否按下的值
            isMousedown = false;
            // 把数据放入画笔的内容全局变量数据集合中
            that.brushContentDataList.points.push({
                x: x,
                y: y,
                lineWidth: lineWidth,
                index: index++,
                event: "endT",
            });
            // 设置是否结束值
            that.brushContentDataList.isEnd = true;
            // 根据人员的id执行画笔操作
            that.performBrushOperation();
            // 下标初始化
            index = 0;
            // 画笔线的粗细值初始化
            lineWidth = 0;
        };

        // 绑定开始过程事件
        canvas.addEventListener("touchstart", startT);
        canvas.addEventListener("mousedown", startT);
        // 绑定移动过程事件
        canvas.addEventListener("touchmove", moveT);
        canvas.addEventListener("mousemove", moveT);
        // 绑定结束过程事件
        canvas.addEventListener("touchend", endT);
        canvas.addEventListener("touchleave", endT);
        canvas.addEventListener("mouseup", endT);
    };

    // 执行画笔操作
    this.performBrushOperation = function () {
        // canvas内容
        var context = this.sCommentContext;
        // 设置颜色
        context.strokeStyle = this.penColor;
        // 设置线段接头
        context.lineCap = 'round';
        // 设置线连接类型
        context.lineJoin = 'round';
        // 设置线宽
        context.lineWidth = 3;
        // 获取根据人员的id获取个人画笔的数据内容
        var first = this.brushContentDataList;
        // 获取人员对应的画笔坐标数据集合
        var points = first.points;
        // 判断是否有画到上次的坐标值
        if (this.moveToxy) {
            // 有则开启画路径
            context.beginPath();
            // 有则根据上次的坐标值进行开始的点
            context.moveTo(this.moveToxy.x, this.moveToxy.y);
        } else {
            // 没有则开启画路径
            context.beginPath();
            // 没有则以第一个点画开始的点
            context.moveTo(points[0].x, points[0].y);
        }
        // 坐标点判断是否大于3个值
        if (points.length >= 3) {
            // 是则获取最后的下标值
            var l = points.length - 1;
            // 是则计算出贝塞尔曲线绘制图形的结束x点
            var xc = (points[l].x + points[l - 1].x) / 2;
            // 是则计算出贝塞尔曲线绘制图形的结束y点
            var yc = (points[l].y + points[l - 1].y) / 2;
            // 用贝塞尔曲线绘制图形
            context.quadraticCurveTo(points[l - 1].x, points[l - 1].y, xc, yc);
            // 绘制已定义的路径
            context.stroke();
            // 记录画到结束的点的坐标值
            this.moveToxy = { x: xc, y: yc };
        } else {
            // 否则根据第一个点画线
            context.lineTo(points[0].x, points[0].y);
            // 绘制已定义的路径
            context.stroke();
        }
        // 获取执行的最后一个点是否是结束的
        var isEndT = points[points.length - 1] && points[points.length - 1].event === "endT";
        // 判断发送的坐标集合与上一个集合间隔二个或则是最后一个点的发送
        if ((this.coords + 2) <= points.length || isEndT) {
            // 根据下标值截取部分画笔数据
            var point = points.slice(this.coords, isEndT ? points.length : this.coords + 2);
            // 一个人员画笔的内容数据集合
            var oneBrushList = {
                // 人员id
                id: first.id,
                // 画笔的坐标数据
                points: point,
                // 是否结束
                isEnd: first.isEnd,
                // 设备分辨率宽度
                width: first.width,
                // 设备分辨率高度
                height: first.height,
                //笔画颜色
                penColor: this.penColor,
                // 当前操作
                event: 'draw-canavs'
                // 文件id 解决被协同打开过慢
                // fileId:dmMethod.datumSeeID
            }
            // 重新定义下标值
            this.coords = this.coords + 2;
            // 判断是否是分享中或者是被分享中
            if (_dmStore.share.set.syn.status || _dmStore.share.set.syn.synControl || _dmStore.share.get.syn.status) {
                /** 发送画笔的数据 */
                this.annotateTheBrush(oneBrushList);
            }



            // if (dmMethod.isSharePictures) {
            //     // 发送画笔的数据
            //     this.annotateTheBrush(oneBrushList);
            // }else
            // //只发给大屏
            // if(dmData.bigscreenData.fileUseSpecial){
            //     bigScreenUi.bigScreenUnShareDealwith("doShareBigImagePaint",oneBrushList);
            // }
        }
        // 判断是否结束
        if (isEndT) {
            // 判断结束的坐标值大于3
            if (points.length >= 3) {
                // 开启画路径
                context.beginPath();
                // 根据上次的坐标值进行开始的点
                context.moveTo(this.moveToxy.x, this.moveToxy.y);
                // 最后集合坐标值的下标值
                var l = points.length - 1;
                // 用贝塞尔曲线绘制图形
                context.quadraticCurveTo(points[l].x, points[l].y, points[l].x, points[l].y);
                // 绘制已定义的路径
                context.stroke();
            }
            // 人员画笔的数据初始化
            this.brushContentDataList.points = [];
            // 重新定义记录画到的坐标值
            this.moveToxy = null;
            // 重新定义下标值
            this.coords = 0;
        }
    };
    // 批注的画笔命令
    this.annotateTheBrush = function (brushList) {
        if (_dmStore.share.set.syn.status || _dmStore.share.get.syn.status) {
            _dmStore.img.send.bigShareFun(brushList)
        }
        // 发起图片批注画笔的命令
        // _command_Send_Pad_BigScreen_Elevator("annotateTheBrushCommand",brushList);
    };

    //清空画板
    this.clearsCanvasid = function () {
        this.sCommentContext.clearRect(0, 0, this.canvasObjDiv.width(), this.canvasObjDiv.height());
    };
    //生成数据内容
    this.getCanvasImg = function () {
        var sCanvasUrl = document.getElementsByClassName(obj)[0].toDataURL("image/png");
        return sCanvasUrl;
    };
    //插入图片
    this.setCanvasImg = function (img, w, h) {
        this.sCommentContext = document.getElementsByClassName(obj)[0].getContext("2d");
        this.sCommentContext.drawImage(img, 0, 0, w, h)
    };
    //生成数据内容
    this.getCanvasBase64 = function () {
        return this.getCanvasImg();//.replace("data:image/jpeg;base64,", "").replace("data:image/png;base64,", "");
    };


    //初始化
    this.init = function () {
        // 初始化之前先清除canvas的所有绑定的事件
        $(".pen canvas").remove();
        // 在创建一个空的canvas
        $(".pen").html("<canvas class=\"penCanvas\"></canvas>");
        this.canvasObjDiv = $("." + obj).eq(0);
        this.canvas = document.getElementsByClassName(obj)[0];
        this.sCommentContext = this.canvas.getContext("2d");
        this.topLen = parseInt(this.canvasObjDiv.offset().top);
        this.leftLen = parseInt(this.canvasObjDiv.offset().left);
        this.canvasObjDiv.unbind();
        this.bindTouchMouseFun();
    };

    // 存入过滤分享的数据
    this.storeFilteredData = function (data) {
        // 分享者分辨率与被分享者X比例
        var X = this.brushContentDataList.width / data.width;
        // 分享者分辨率与被分享者Y比例
        var Y = this.brushContentDataList.height / data.height;
        // 查询本地数据中是否已经有存在该人员分享的信息
        var some = _dmStore.img.shareBrushList.some(function (item) {
            return item.id === data.id;
        });
        // 判断是否存在
        if (some) {
            // 存在则把该人员的画笔数据坐标遍历
            data.points.map(function (value, index, array) {
                // 计算x坐标对应的比列
                value.x = value.x * X;
                // 计算y坐标对应的比列
                value.y = value.y * Y;
                // 放入对应的人员数据中
                _dmStore.img.shareBrushList.filter(value => value.id === data.id)[0].points.push(value)
            })
            //画笔颜色设置
            _dmStore.img.shareBrushList.filter(value => value.id === data.id)[0].penColor = data.penColor;
        } else {
            // 判断是否有初始的点值
            if (data.points && data.points.length > 0) {
                // 存在则把该人员的画笔数据坐标遍历
                data.points.map(function (value, index, array) {
                    // 计算x坐标对应的比列
                    value.x = value.x * X;
                    // 计算y坐标对应的比列
                    value.y = value.y * Y;
                })
            }
            // 不存在则本地数据添加该人员画笔的数据信息
            _dmStore.img.shareBrushList.push(data)
        }
        // 执行分享过来的画笔信息
        this.execute();
    };
    // 执行分享过来的画笔数据
    this.execute = function () {
        // 获取一个用于在画布上绘图的环境
        var context = document.getElementsByClassName("penCanvas")[0].getContext("2d");
        // 设置线段接头
        context.lineCap = 'round';
        // 设置线连接类型
        context.lineJoin = 'round';
        // 设置线宽
        context.lineWidth = 3;
        // 每个人员执行到画笔数据的下标值集合
        var userMapIndex = _dmStore.img.userMapIndex;
        // 每个人员对应画到的坐标值集合
        var userMapXy = _dmStore.img.userMapXy;
        // 循环分享过来的人员画笔数据
        for (var i = 0; i < _dmStore.img.shareBrushList.length; i++) {
            // 获取每个人员对应的数据
            var first = _dmStore.img.shareBrushList[i];
            // 设置颜色
            context.strokeStyle = first.penColor ? first.penColor : 'red';
            // 获取每个人员对应的画笔坐标数据集合
            var points = first.points;
            // 判断人员是否之前执行过画笔数据是则使用对应的下标值，否则使用默认0
            var newVar = userMapIndex.get(first.id) ? userMapIndex.get(first.id) - 1 : 0;
            // 根据值对应循环需要执行的画笔坐标值
            for (var j = newVar; j < points.length; j++) {
                // 判断是否有画到上次的坐标值
                if (userMapXy.size > 0 && userMapXy.get(first.id)) {
                    // 有则开启画路径
                    context.beginPath();
                    // 有则根据上次的坐标值进行开始的点
                    context.moveTo(userMapXy.get(first.id).x, userMapXy.get(first.id).y);
                } else {
                    // 没有则开启画路径
                    context.beginPath();
                    // 没有则以第一个点画开始的点
                    context.moveTo(points[0].x, points[0].y);
                }
                // 坐标点判断是否大于3个值
                if (j >= 2) {
                    // 是则获取当前的下标值
                    var l = j;
                    // 是则计算出贝塞尔曲线绘制图形的结束x点
                    var xc = (points[l].x + points[l - 1].x) / 2;
                    // 是则计算出贝塞尔曲线绘制图形的结束y点
                    var yc = (points[l].y + points[l - 1].y) / 2;
                    // 用贝塞尔曲线绘制图形
                    context.quadraticCurveTo(points[l - 1].x, points[l - 1].y, xc, yc);
                    // 绘制已定义的路径
                    context.stroke();
                    // 记录画到结束的点的坐标值
                    userMapXy.set(first.id, { x: xc, y: yc });
                } else {
                    // 否则根据第一个点画线
                    context.quadraticCurveTo(points[0].x, points[0].y, points[0].x, points[0].y);
                    // 绘制已定义的路径
                    context.stroke();
                }
            }
            // 获取执行的最后一个点是否是结束的
            var isEndT = points[points.length - 1] && points[points.length - 1].event === "endT";
            // 设置人员执行画笔数据的下标值
            userMapIndex.set(first.id, points.length);
            // 判断是否结束
            if (isEndT) {
                // 判断结束的坐标值大于3
                if (points.length >= 3) {
                    // 开启画路径
                    context.beginPath();
                    // 根据上次的坐标值进行开始的点
                    context.moveTo(userMapXy.get(first.id).x, userMapXy.get(first.id).y);
                    // 最后集合坐标值的下标值
                    var l = points.length - 1;
                    // 用贝塞尔曲线绘制图形
                    context.quadraticCurveTo(points[l].x, points[l].y, points[l].x, points[l].y);
                    // 绘制已定义的路径
                    context.stroke();
                }
                // 结束清空对应人员的坐标值数据
                first.points = [];
                // 删除人员执行画笔数据的下标值
                userMapIndex.delete(first.id);
                // 删除人员记录画到的坐标值
                userMapXy.delete(first.id);
            }
        }
    }


    //初始化
    this.init();
}
// 分享画笔的业务
var shareBrush = {
    // 存入过滤分享的数据
    storeFilteredData: function (data) {
        // 分享者分辨率与被分享者X比例
        var X = dmMethod.penCanvasObj.brushContentDataList.width / data.width;
        // 分享者分辨率与被分享者Y比例
        var Y = dmMethod.penCanvasObj.brushContentDataList.height / data.height;
        // 查询本地数据中是否已经有存在该人员分享的信息
        var some = _dmStore.img.shareBrushList.some(function (item) {
            return item.id === data.id;
        });
        // 判断是否存在
        if (some) {
            // 存在则把该人员的画笔数据坐标遍历
            data.points.map(function (value, index, array) {
                // 计算x坐标对应的比列
                value.x = value.x * X;
                // 计算y坐标对应的比列
                value.y = value.y * Y;
                // 放入对应的人员数据中
                _dmStore.img.shareBrushList.filter(value => value.id === data.id)[0].points.push(value)
            })
            //画笔颜色设置
            _dmStore.img.shareBrushList.filter(value => value.id === data.id)[0].penColor = data.penColor;
        } else {
            // 判断是否有初始的点值
            if (data.points && data.points.length > 0) {
                // 存在则把该人员的画笔数据坐标遍历
                data.points.map(function (value, index, array) {
                    // 计算x坐标对应的比列
                    value.x = value.x * X;
                    // 计算y坐标对应的比列
                    value.y = value.y * Y;
                })
            }
            // 不存在则本地数据添加该人员画笔的数据信息
            _dmStore.img.shareBrushList.push(data)
        }
        // 执行分享过来的画笔信息
        shareBrush.execute();
    },
    // 执行分享过来的画笔数据
    execute: function () {
        // 获取一个用于在画布上绘图的环境
        var context = document.getElementsByClassName("penCanvas")[0].getContext("2d");
        // 设置线段接头
        context.lineCap = 'round';
        // 设置线连接类型
        context.lineJoin = 'round';
        // 设置线宽
        context.lineWidth = 3;
        // 每个人员执行到画笔数据的下标值集合
        var userMapIndex = dmMethod.userMapIndex;
        // 每个人员对应画到的坐标值集合
        var userMapXy = dmMethod.userMapXy;
        // 循环分享过来的人员画笔数据
        for (var i = 0; i < _dmStore.img.shareBrushList.length; i++) {
            // 获取每个人员对应的数据
            var first = _dmStore.img.shareBrushList[i];
            // 设置颜色
            context.strokeStyle = first.penColor ? first.penColor : 'red';
            // 获取每个人员对应的画笔坐标数据集合
            var points = first.points;
            // 判断人员是否之前执行过画笔数据是则使用对应的下标值，否则使用默认0
            var newVar = userMapIndex.get(first.id) ? userMapIndex.get(first.id) - 1 : 0;
            // 根据值对应循环需要执行的画笔坐标值
            for (var j = newVar; j < points.length; j++) {
                // 判断是否有画到上次的坐标值
                if (userMapXy.size > 0 && userMapXy.get(first.id)) {
                    // 有则开启画路径
                    context.beginPath();
                    // 有则根据上次的坐标值进行开始的点
                    context.moveTo(userMapXy.get(first.id).x, userMapXy.get(first.id).y);
                } else {
                    // 没有则开启画路径
                    context.beginPath();
                    // 没有则以第一个点画开始的点
                    context.moveTo(points[0].x, points[0].y);
                }
                // 坐标点判断是否大于3个值
                if (j >= 2) {
                    // 是则获取当前的下标值
                    var l = j;
                    // 是则计算出贝塞尔曲线绘制图形的结束x点
                    var xc = (points[l].x + points[l - 1].x) / 2;
                    // 是则计算出贝塞尔曲线绘制图形的结束y点
                    var yc = (points[l].y + points[l - 1].y) / 2;
                    // 用贝塞尔曲线绘制图形
                    context.quadraticCurveTo(points[l - 1].x, points[l - 1].y, xc, yc);
                    // 绘制已定义的路径
                    context.stroke();
                    // 记录画到结束的点的坐标值
                    userMapXy.set(first.id, { x: xc, y: yc });
                } else {
                    // 否则根据第一个点画线
                    context.quadraticCurveTo(points[0].x, points[0].y, points[0].x, points[0].y);
                    // 绘制已定义的路径
                    context.stroke();
                }
            }
            // 获取执行的最后一个点是否是结束的
            var isEndT = points[points.length - 1] && points[points.length - 1].event === "endT";
            // 设置人员执行画笔数据的下标值
            userMapIndex.set(first.id, points.length);
            // 判断是否结束
            if (isEndT) {
                // 判断结束的坐标值大于3
                if (points.length >= 3) {
                    // 开启画路径
                    context.beginPath();
                    // 根据上次的坐标值进行开始的点
                    context.moveTo(userMapXy.get(first.id).x, userMapXy.get(first.id).y);
                    // 最后集合坐标值的下标值
                    var l = points.length - 1;
                    // 用贝塞尔曲线绘制图形
                    context.quadraticCurveTo(points[l].x, points[l].y, points[l].x, points[l].y);
                    // 绘制已定义的路径
                    context.stroke();
                }
                // 结束清空对应人员的坐标值数据
                first.points = [];
                // 删除人员执行画笔数据的下标值
                userMapIndex.delete(first.id);
                // 删除人员记录画到的坐标值
                userMapXy.delete(first.id);
            }
        }
    }
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmStore = objectArg.dmStore;
    });
})

window.imageCanvas = imageCanvas