let _dmTool;

/** 通过服务器时间，计算本地时间 */
const timeStatus = {

    /** 服务器的时间数值 */
    sysTime: 0,
    /** 时间校准 */
    timeReq: null,
    timeSet: null,
    /** 系统时间，格式化 */
    time: "2099-12-31 23:49:59",

    /** 初始化服务器时间 */
    init: function (_dateTime) {
        this.sysTime = _dateTime.getTime() + _dateTime.getTimezoneOffset() * 60000 + 8 * 3600000;
        // this.sysTime = _dateTime;
    },

    /** 时间校准 */
    timeFun: function () {
        var that = this;
        /** 第一次取时间，全局 */
        var date = null
        if(this.sysTime== 0) {
            date = new Date();
        }else{
            date = new Date(this.sysTime);
        }

        const year = date.getFullYear();
        const month = ('0' + (date.getMonth() + 1)).slice(-2); // 月份从0开始，所以要加1  
        const day = ('0' + date.getDate()).slice(-2);
        const hours = ('0' + date.getHours()).slice(-2);
        const minutes = ('0' + date.getMinutes()).slice(-2);
        const seconds = ('0' + date.getSeconds()).slice(-2);

        this.time = year + '-' + month + '-' + day + ' ' + hours + ":" + minutes + ":" + seconds;

        /** 定时刷新 */
        if (this.timeSet) {
            clearTimeout(this.timeSet);
        }
        if (this.timeReq) {
            cancelAnimationFrame(this.timeReq);
            this.timeReq = null; // 清空ID，防止重复调用  
        }

        /** 取本机时间 */
        var nodeTimeFun = function () {
            that.timeSet = setTimeout(() => {

                var dayArray = that.time.split(" ");
                var strT = ""
                if (dayArray[0].indexOf('-') >= 0) strT = dayArray[0].split("-");
                var numArray = dayArray[1].split(":");

                numArray[2]++;
                if (numArray[2] > 59) {
                    numArray[2] = 0;
                    numArray[1]++;
                    if (numArray[1] > 59) {
                        numArray[1] = 0;
                        numArray[0]++;
                        if (numArray[0] >= 24) {
                            numArray[0] = 0;
                        }
                    }
                }

                var dyT = strT[0];
                var dmT = strT[1] <= 9 ? "0" + parseInt(strT[1]) : strT[1];
                var ddT = strT[2] <= 9 ? "0" + parseInt(strT[2]) : strT[2];
                var hT = numArray[0] <= 9 ? "0" + parseInt(numArray[0]) : numArray[0];
                var mT = numArray[1] <= 9 ? "0" + parseInt(numArray[1]) : numArray[1];
                var sT = numArray[2] <= 9 ? "0" + parseInt(numArray[2]) : numArray[2];

                that.time = dyT + "-" + dmT + "-" + ddT + " " + hT + ":" + mT + ":" + sT

                /** 更新界面时间 */
                /** [年，月，日，星期，时，分，秒] */
                var nowTime = that.formatDate(that.time, 11);
                that.trigger("timeChange", { time: nowTime });

                that.timeReq = requestAnimFrame(nodeTimeFun);
            }, 1000);
        };

        that.timeReq = requestAnimFrame(nodeTimeFun);

    },
    /**
     * 格式化日期时间
     * @param {*} _data 日期时间，支持时间缀、yyyy-mm-dd hh:mm:ss、yyyy/mm/dd hh:mm:ss、 new Date()等多种方式
     * @param {*} e 
     * @returns 
     */
    formatDate: function (_data, e) {
        // 格式化日期时间
        var _formatDate = function (_dataTime) {
            let date;

            // 根据输入类型进行处理  
            if (typeof _dataTime === 'number') {
                // 假设输入是毫秒级时间戳  
                date = new Date(_dataTime);
            } else if (typeof _dataTime === 'string') {
                // 确保输入是数字字符串  
                if (_dataTime.match(/^\d+$/)) {
                    const customTimestamp = parseInt(_dataTime);
                    date = new Date(customTimestamp);
                } else {
                    // 尝试解析字符串为日期  
                    let parsedDate = new Date(_dataTime);
                    if (!isNaN(parsedDate.getTime())) {
                        date = parsedDate;
                    } else {
                        let timeTemp = _dataTime.replace(/-/g, '/');
                        let parsedDate = new Date(timeTemp);
                        if (!isNaN(parsedDate.getTime())) {
                            date = parsedDate;
                        } else {
                            return false;
                        }
                    }
                }
            } else if (_dataTime instanceof Date) {
                // 已经是Date对象，直接使用  
                date = _dataTime;
            } else {
                return false;
            }

            // 格式化日期为 yyyy-mm-dd hh:mm:ss  
            const year = date.getFullYear();
            const month = ('0' + (date.getMonth() + 1)).slice(-2); // 月份从0开始，所以要加1  
            const day = ('0' + date.getDate()).slice(-2);
            const hours = ('0' + date.getHours()).slice(-2);
            const minutes = ('0' + date.getMinutes()).slice(-2);
            const seconds = ('0' + date.getSeconds()).slice(-2);

            return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
        }

        var formatDateTime = _formatDate(_data);
        if (formatDateTime) {
            /** 取日期 */
            var dayArray = formatDateTime.split(" ");
            var strT = ""
            if (dayArray[0].indexOf('-') >= 0) strT = dayArray[0].split("-");
            var numArray = dayArray[1].split(":")

            var dyT = strT[0];
            var dmT = ('0' + strT[1]).slice(-2);
            var ddT = ('0' + strT[2]).slice(-2);
            var hT = ('0' + numArray[0]).slice(-2);
            var mT = ('0' + numArray[1]).slice(-2);
            var sT = ('0' + numArray[2]).slice(-2);

            /** 区分上下午 */
            var txt = "";
            var num1 = "";
            if (hT > 12) {
                txt = "下午";
                num1 = parseInt(hT) - 12;
            } else {
                txt = "上午";
                num1 = parseInt(hT);
            }
            num1 = num1 <= 9 ? "0" + num1 : num1;

            /** 星 期 */
            var weekDay = ["星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六"];
            var myDate = new Date(Date.parse(formatDateTime.replace(/-/g, "/")));
            var weekT = weekDay[myDate.getDay()];
            
            switch (e) {
                /** y/m/d 星期 */
                case 0:
                    return dyT + "/" + dmT + "/" + ddT + " " + i18next.t(weekT);
                    break;
                /** 年月日（星期）时分 */
                case 1:
                    if (dm.isZhLang()) {
                        return dyT + "年" + dmT + "月" + ddT + "日" + "（" + weekT + "）" + txt + num1 + ":" + mT;
                    } else {
                        return dyT + "/" + dmT + "/" + ddT + " " + hT + ":" + mT;
                    }
                    break;
                /** 年月日 时分 */
                case 2:
                    if (dm.isZhLang()) {
                        return dyT + "年" + dmT + "月" + ddT + "日" + " " + hT + ":" + mT;
                    } else {
                        return dyT + "/" + dmT + "/" + ddT + " " + hT + ":" + mT;
                    }
                    break;
                /** h:s */
                case 3:
                    return hT + ":" + mT;
                    break;
                /** y/m/d h:s */
                case 4:
                    return dyT + "/" + dmT + "/" + ddT + " " + hT + ":" + mT;
                    break;
                /** 月日 week */
                case 5:
                    if (dm.isZhLang()) {
                        return dmT + "月" + ddT + "日" + " " + weekT;
                    } else {
                        return dmT + "-" + ddT + " " + i18next.t(weekT);
                    }
                    break;
                /** 月日 时分 */
                case 6:
                    if (dm.isZhLang()) {
                        return dmT + "月" + ddT + "日" + " " + hT + ":" + mT
                    } else {
                        return dmT + "/" + ddT + " " + hT + ":" + mT
                    }
                    break;
                /** y-m-d */
                case 7:
                    return dyT + "-" + dmT + "-" + ddT
                    break;
                /** 年月日 */
                case 8:
                    if (dm.isZhLang()) {
                        return dyT + "年" + dmT + "月" + ddT + "日"
                    } else {
                        return dyT + "/" + dmT + "/" + ddT
                    }
                    break;
                /** 星期 */
                case 9:
                    return i18next.t(weekT)
                    break;
                /** H:M:S */
                case 10:
                    return hT + ":" + mT + ":" + sT
                    break;
                /** [年，月，日，星期，时，分，秒] */
                case 11:
                    return [dyT, dmT, ddT, i18next.t(weekT), hT, mT, sT]
                    break;
                /** y/m/d */
                case 12:
                    return dyT + "/" + dmT + "/" + ddT
                    break;
                /** yyyy-mm-dd hh:mm:ss*/
                case 13:
                    return dyT + "-" + dmT + "-" + ddT + " " + hT + ":" + mT + ":" + mT
                    break;
            }
        } else {
            return "-"
        }
    },
    /** 通过秒，格式化时间 */
    formatTime: function (e) {
        var mT = parseInt(e / 60);
        var sT = e - parseInt(e / 60) * 60;
        var hT = 0;
        if (mT > 59) {
            hT = parseInt(mT / 60)
            mT = mT - hT * 60;
        }
        hT = hT < 10 ? "0" + hT.toString() : hT;
        mT = mT < 10 ? "0" + mT.toString() : mT;
        sT = sT < 10 ? "0" + sT.toString() : sT;
        return hT + ":" + mT + ":" + sT;
    },
    // 返回与当前时间的距离
    timeAgo: function (date) {
        const seconds = Math.floor((new Date() - date) / 1000);
        let interval = seconds / 31536000;

        if (interval > 1) {
            return Math.floor(interval) + i18next.t("年前");
        }
        interval = seconds / 2592000;
        if (interval > 1) {
            return Math.floor(interval) + i18next.t("个月前");
        }
        interval = seconds / 86400;
        if (interval > 1) {
            return Math.floor(interval) + i18next.t("天前");
        }
        interval = seconds / 3600;
        if (interval > 1) {
            return Math.floor(interval) + i18next.t("小时前");
        }
        interval = seconds / 60;
        if (interval > 1) {
            return Math.floor(interval) + i18next.t("分钟前");
        }
        return Math.floor(seconds) + i18next.t("秒前");
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        Object.assign(timeStatus, _dmTool.triggerBind(true));
    })
})

export default timeStatus;