let _dmTool;
let pSelf;

(function () {
    //创建当前时间
    var now = new Date();
    //创建变量
    var defaultSetting = {
        startDate: now,
        endDate: now,
        swiperOptions: {
            direction: 'vertical',
            centeredSlides: true,
            slidesPerView: 4,
            slideToClickedSlide: true,
            simulateTouch: touchCapable(),
            resistanceRatio: 0,
        }
    };
    //创建每个滑动区的id
    function createId() {
        var id = parseInt(new Date().getTime() + Math.random() * 999999999);
        return "datePicker_" + id;
    }
    //创建html片段
    var tpl =
        '   <div class="datePicker-container">' +
        '     <div class="kdp-box">' +
        '       <div class="kdp-header-container">' +
        '         <div class="kdp-title"></div>' +
        '       </div>' +
        '       <div class="kdp-top-container">' +
        '         <span>' + i18next.t("年份") + '</span><span>' + i18next.t("月份") + '</span><span>' + i18next.t("日") + '</span><span>' + i18next.t("小时") + '</span><span>' + i18next.t("分钟") + '</span>' +
        '       </div>' +
        '       <div class="kdp-content-container">' +
        '         <div class="year-container">' +
        '           <div class="year-swiper-container">' +
        '             <div class="swiper-wrapper">' +
        '             </div>' +
        '           </div>' +
        '         </div>' +
        '         <div class="month-container">' +
        '           <div class="month-swiper-container">' +
        '             <div class="swiper-wrapper">' +
        '             </div>' +
        '           </div>' +
        '         </div>' +
        '         <div class="date-container">' +
        '           <div class="date-swiper-container">' +
        '             <div class="swiper-wrapper">' +
        '             </div>' +
        '           </div>' +
        '         </div>' +
        '         <div class="hour-container">' +
        '           <div class="hour-swiper-container">' +
        '             <div class="swiper-wrapper">' +
        '             </div>' +
        '           </div>' +
        '         </div>' +
        '          <div class="minute-container">' +
        '           <div class="minute-swiper-container">' +
        '             <div class="swiper-wrapper">' +
        '             </div>' +
        '           </div>' +
        '         </div>' +
        '       </div>' +
        '       <div class="kdp-btn">' +
        '         <div class="kdp-cancel-btn">' + i18next.t('取消') + '</div>' +
        '         <div class="kdp-ok-btn">' + i18next.t('确定') + '</div>' +
        '       </div>' +
        '     </div>' +
        '   </div>'
    //创建点击事件
    $.fn.datePicker = function (opts) {
        var opt = $.extend(true, {}, defaultSetting, opts);
        return $(this).each(function (index, item) {
            $(item).attr({ 'readonly': true, "unselectable": "on" }).focus(function () {
                $(this).blur()
            });

            var self = this;
            this.title = $(this).attr('title');

            if ($(this).val()) {
                this.defaultVal = $(this).val();
            }
            else {
                this.defaultVal = format(new Date().getTime());
            }
            this.defaultYear = parseInt(this.defaultVal.split('-')[0]);
            this.defaultMonth = parseInt(this.defaultVal.split('-')[1]);
            this.defaultDate = parseInt(this.defaultVal.split('-')[2]);
            var timeRegex = /(\d{2}):(\d{2})$/;
            var matchResult = this.defaultVal.match(timeRegex);
            if (matchResult) {
                this.defaultHour = parseInt(matchResult[1]); // 获取小时部分
                this.defaultMinut = parseInt(matchResult[2]); // 获取分钟部分
            }

            this.container = $(tpl);
            this.pid = createId();
            this.container.attr('id', this.pid);

            $(pSelf).append(this.container);

            this.container.find('.kdp-title').text(this.title);

            var startYear = opt.startDate.getFullYear() - 5;
            var endYear = opt.endDate.getFullYear() + 5;

            //给年份增加swiper
            var yearTpl = '';
            for (var i = endYear; i >= startYear; i--) {
                yearTpl +=
                    '   <div class="swiper-slide" id="kdp_year_' + i + '">' +
                    '     <div class="val" data-value="' + i + '">' + i + '</div>' +
                    '   </div>';
            }
            this.container.find('.year-swiper-container .swiper-wrapper').html(yearTpl);

            //给月增加swiper
            var monthTpl = '';
            for (var i = 1; i <= 12; i++) {
                let iT = i;
                if (i < 10) {
                    iT = '0' + i;
                }
                monthTpl +=
                    '   <div class="swiper-slide" id="kdp_month_' + i + '">' +
                    '     <div class="val" data-value="' + iT + '">' + iT + '</div>' +
                    '   </div>';
            }
            this.container.find('.month-swiper-container .swiper-wrapper').html(monthTpl);

            //日增加
            function initDate(len, _activeIndex) {
                var _activeIndex = _activeIndex || 0;
                //存储当前日天数
                self.nowDateNum = len;

                var dateTpl = '';
                //获取原有的子元素熟练
                var dateChildDom = self.container.find('.date-swiper-container .swiper-wrapper');
                if (dateChildDom.children().length > 0) {
                    //在更换日数量，判断当前最后一个子元素的值是多少，然后把缺少的或多的去除掉
                    //不管返回的len为多少，都先加上，然后再删除
                    dateTpl +=
                        '   <div class="swiper-slide" id="kdp_date_' + 29 + '">' +
                        '     <div class="val" data-value="' + 29 + '">' + 29 + '</div>' +
                        '   </div>' +
                        '   <div class="swiper-slide" id="kdp_date_' + 30 + '">' +
                        '     <div class="val" data-value="' + 30 + '">' + 30 + '</div>' +
                        '   </div>' +
                        '   <div class="swiper-slide" id="kdp_date_' + 31 + '">' +
                        '     <div class="val" data-value="' + 31 + '">' + 31 + '</div>' +
                        '   </div>';
                    self.container.find('.date-swiper-container .swiper-wrapper').append(dateTpl);
                    if (len == 28) {
                        // 删除同id名的所有子节点
                        dateChildDom.children("#kdp_date_29").remove();
                        dateChildDom.children("#kdp_date_30").remove();
                        dateChildDom.children("#kdp_date_31").remove();
                    } else if (len == 29) {
                        // 只保留29的第一个子节点
                        dateChildDom.children("#kdp_date_29").not(":first").remove();
                        // 删除同id名的所有子节点
                        dateChildDom.children("#kdp_date_30").remove();
                        dateChildDom.children("#kdp_date_31").remove();
                    } else if (len == 30) {
                        // 只保留29的第一个子节点
                        dateChildDom.children("#kdp_date_29").not(":first").remove();
                        dateChildDom.children("#kdp_date_30").not(":first").remove();
                        // 删除同id名的所有子节点
                        dateChildDom.children("#kdp_date_31").remove();
                    }

                } else {
                    for (var i = 1; i <= len; i++) {
                        if (i < 10) {
                            i = '0' + i;
                        } else {
                            i = i;
                        }
                        dateTpl +=
                            '   <div class="swiper-slide" id="kdp_date_' + i + '">' +
                            '     <div class="val" data-value="' + i + '">' + i + '</div>' +
                            '   </div>';
                    }
                    self.container.find('.date-swiper-container .swiper-wrapper').append(dateTpl);
                }

                if (self.dateSwiper) {
                    self.dateSwiper.destroy();
                    self.dateSwiper = new _dmTool.Swiper('#' + self.pid + ' .date-swiper-container', $.extend(true, {}, opt.swiperOptions, {
                        initialSlide: _activeIndex,
                        mousewheel: {
                            eventsTarged: '.date-container',
                            sensitivity: 10000,
                            thresholdTime: 10,
                        },
                        on: {
                            slideChangeTransitionEnd: function () {
                                var swiper = this;
                                var val = $(swiper.slides[swiper.activeIndex]).find('.val').data('value');
                                self.selectedDate = val;
                                opt.changeHandler && opt.changeHandler([self.selectedYear, self.selectedMonth, self.selectedDate], self);
                            }
                        }
                    }));
                }

            }

            //给小时添加swiper
            var hourTpl = '';
            for (var i = 1; i < 24; i++) {
                let iT = i;
                if (i < 10) {
                    iT = '0' + i;
                }
                hourTpl +=
                    '   <div class="swiper-slide" id="kdp_hour_' + i + '">' +
                    '      <div class="val" data-value="' + iT + '">' + iT + '</div>' +
                    '   </div>';
            }
            this.container.find('.hour-swiper-container .swiper-wrapper').html(hourTpl);

            //给分钟添加swiper
            var minuteTpl = '';
            for (var i = 1; i <= 59; i++) {
                let iT = i;
                if (i < 10) {
                    iT = '0' + i;
                }
                minuteTpl +=
                    '   <div class="swiper-slide" id="kdp_minute_' + i + '">' +
                    '      <div class="val" data-value="' + iT + '">' + iT + '</div>' +
                    '   </div>';
            }
            this.container.find('.minute-swiper-container .swiper-wrapper').html(minuteTpl);

            //找出索引位置
            var initIndex1, initIndex2, initIndex3, initIndex4, initIndex5;
            if (self.defaultYear) {
                initIndex1 = $('#kdp_year_' + self.defaultYear).index();
            }
            if (self.defaultMonth) {
                initIndex2 = $('#kdp_month_' + self.defaultMonth).index();
            }
            if (self.defaultDate) {
                initIndex3 = $('#kdp_date_' + self.defaultDate).index();
            }
            if (self.defaultHour) {
                initIndex4 = $('#kdp_hour_' + self.defaultHour).index();
            }
            if (self.defaultMinut) {
                initIndex5 = $('#kdp_minute_' + self.defaultMinut).index();
            }

            show();

            //点击关闭时间选择器弹窗
            function hide() {

                try { self.yearSwiper.destroy() } catch (e) { }
                try { self.monthSwiper.destroy() } catch (e) { }
                try { self.dateSwiper.destroy() } catch (e) { }
                try { self.hourSwiper.destroy() } catch (e) { }
                try { self.minuteSwiper.destroy() } catch (e) { }

                $(self.container).remove();
                opt.hideHandler && opt.hideHandler(self);
            }
            //点击打开时间选择器弹窗
            function show() {
                bindSwiper();
                $(self.container).css({ display: 'block' });
                opt.showHandler && opt.showHandler(self);
            }
            //绑定swiper
            function bindSwiper() {
                try { self.yearSwiper.destroy() } catch (e) { }
                self.yearSwiper = new _dmTool.Swiper('#' + self.pid + ' .year-swiper-container', $.extend(true, {}, opt.swiperOptions, {
                    initialSlide: initIndex1,
                    mousewheel: {
                        eventsTarged: '.year-container',
                        sensitivity: 10000,
                        thresholdTime: 10,
                    },
                    on: {
                        slideChangeTransitionEnd: function () {
                            var swiper = this;
                            var val = $(swiper.slides[swiper.activeIndex]).find('.val').data('value') + "";
                            self.selectedYear = val;
                            initIndex1 = swiper.activeIndex;
                            if (self.monthSwiper && self.monthSwiper.slides && self.dateSwiper && self.dateSwiper.slides && self.hourSwiper && self.hourSwiper.slides && self.minuteSwiper && self.minuteSwiper.slides) {
                                self.selectedMonth = $(self.monthSwiper.slides[self.monthSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedDate = $(self.dateSwiper.slides[self.dateSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedHour = $(self.hourSwiper.slides[self.hourSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedMinute = $(self.minuteSwiper.slides[self.minuteSwiper.activeIndex]).find('.val').data('value') + "";

                                //根据当前值判断是否需要需要重置日选项
                                var systemDateNum = new Date(self.selectedYear, self.selectedMonth, 0).getDate()
                                if (self.nowDateNum !== systemDateNum) {
                                    //由于月份变更，日期数也变更，重置日默认值
                                    self.selectedDate = '01'
                                    //更改当前年，会改变 日 的值（28或者30 31）
                                    initDate(new Date(parseInt(val), parseInt(self.selectedMonth), 0, parseInt(self.selectedHour), parseInt(self.selectedMinute)).getDate());
                                }
                                opt.changeHandler && opt.changeHandler([self.selectedYear, self.selectedMonth, self.selectedDate, self.selectedHour, self.selectedMinute], self);
                            }
                        },
                    },
                }));

                try { self.monthSwiper.destroy() } catch (e) { }
                self.monthSwiper = new _dmTool.Swiper('#' + self.pid + ' .month-swiper-container', $.extend(true, {}, opt.swiperOptions, {
                    initialSlide: initIndex2,
                    mousewheel: {
                        eventsTarged: '.month-container',
                        sensitivity: 10000,
                        thresholdTime: 10,
                    },
                    on: {
                        slideChangeTransitionEnd: function () {
                            var swiper = this;
                            var val = $(swiper.slides[swiper.activeIndex]).find('.val').data('value');
                            self.selectedMonth = val;
                            initIndex2 = swiper.activeIndex;
                            if (self.yearSwiper && self.yearSwiper.slides && self.dateSwiper && self.dateSwiper.slides && self.hourSwiper && self.hourSwiper.slides && self.minuteSwiper && self.minuteSwiper.slides) {
                                self.selectedYear = $(self.yearSwiper.slides[self.yearSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedDate = $(self.dateSwiper.slides[self.dateSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedHour = $(self.hourSwiper.slides[self.hourSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedMinute = $(self.minuteSwiper.slides[self.minuteSwiper.activeIndex]).find('.val').data('value') + "";
                                //根据当前值判断是否需要需要重置日选项


                                var systemDateNum = new Date(self.selectedYear, self.selectedMonth, 0).getDate()
                                if (self.nowDateNum !== systemDateNum) {
                                    //由于月份变更，日期数也变更，重置日默认值
                                    self.selectedDate = '01'
                                    //更改当前年，会改变 日 的值（28或者30 31）
                                    initDate(new Date(parseInt(self.selectedYear), parseInt(self.selectedMonth), 0, parseInt(self.selectedHour), parseInt(self.selectedMinute), 0).getDate());
                                }
                                opt.changeHandler && opt.changeHandler([self.selectedYear, self.selectedMonth, self.selectedDate, self.selectedHour, self.selectedMinute], self);
                            }
                        }
                    }
                }));

                try { self.dateSwiper.destroy() } catch (e) { }
                self.dateSwiper = new _dmTool.Swiper('#' + self.pid + ' .date-swiper-container', $.extend(true, {}, opt.swiperOptions, {
                    initialSlide: initIndex3,
                    mousewheel: {
                        eventsTarged: '.date-container',
                        sensitivity: 10000,
                        thresholdTime: 10,
                    },
                    on: {
                        slideChangeTransitionEnd: function () {
                            var swiper = this;
                            var val = $(swiper.slides[swiper.activeIndex]).find('.val').data('value');
                            self.selectedDate = val;
                            initIndex3 = swiper.activeIndex;
                            if (self.yearSwiper && self.yearSwiper.slides && self.monthSwiper && self.monthSwiper.slides && self.hourSwiper && self.hourSwiper.slides && self.minuteSwiper && self.minuteSwiper.slides) {
                                self.selectedYear = $(self.yearSwiper.slides[self.yearSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedMonth = $(self.monthSwiper.slides[self.monthSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedHour = $(self.hourSwiper.slides[self.hourSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedMinute = $(self.minuteSwiper.slides[self.minuteSwiper.activeIndex]).find('.val').data('value') + "";
                                opt.changeHandler && opt.changeHandler([self.selectedYear, self.selectedMonth, self.selectedDate, self.selectedHour, self.selectedMinute], self);
                            }
                        }
                    }
                }));

                try { self.hourSwiper.destroy() } catch (e) { }
                self.hourSwiper = new _dmTool.Swiper('#' + self.pid + ' .hour-swiper-container', $.extend(true, {}, opt.swiperOptions, {
                    initialSlide: initIndex4,
                    mousewheel: {
                        eventsTarged: '.hour-container',
                        sensitivity: 10000,
                        thresholdTime: 10,
                    },
                    on: {
                        slideChangeTransitionEnd: function () {
                            var swiper = this;
                            var val = $(swiper.slides[swiper.activeIndex]).find('.val').data('value');
                            self.selectedHour = val;
                            initIndex4 = swiper.activeIndex;
                            if (self.yearSwiper && self.yearSwiper.slides && self.monthSwiper && self.monthSwiper.slides && self.dateSwiper && self.dateSwiper.slides && self.minuteSwiper && self.minuteSwiper.slides) {
                                self.selectedYear = $(self.yearSwiper.slides[self.yearSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedMonth = $(self.monthSwiper.slides[self.monthSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedDate = $(self.dateSwiper.slides[self.dateSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedMinute = $(self.minuteSwiper.slides[self.minuteSwiper.activeIndex]).find('.val').data('value') + "";
                                opt.changeHandler && opt.changeHandler([self.selectedYear, self.selectedMonth, self.selectedDate, self.selectedHour, self.selectedMinute], self);
                            }

                        }
                    }

                }));

                try { self.minuteSwiper.destroy() } catch (e) { }
                self.minuteSwiper = new _dmTool.Swiper('#' + self.pid + ' .minute-swiper-container', $.extend(true, {}, opt.swiperOptions, {
                    initialSlide: initIndex5,
                    mousewheel: {
                        eventsTarged: '.minute-container',
                        sensitivity: 10000,
                        thresholdTime: 10,
                    },
                    on: {
                        slideChangeTransitionEnd: function () {
                            var swiper = this;
                            var val = $(swiper.slides[swiper.activeIndex]).find('.val').data('value');
                            self.selectedMinute = val;
                            initIndex5 = swiper.activeIndex;
                            if (self.yearSwiper && self.yearSwiper.slides && self.monthSwiper && self.monthSwiper.slides && self.dateSwiper && self.dateSwiper.slides && self.hourSwiper && self.hourSwiper.slides) {
                                self.selectedYear = $(self.yearSwiper.slides[self.yearSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedMonth = $(self.monthSwiper.slides[self.monthSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedDate = $(self.dateSwiper.slides[self.dateSwiper.activeIndex]).find('.val').data('value') + "";
                                self.selectedHour = $(self.hourSwiper.slides[self.hourSwiper.activeIndex]).find('.val').data('value') + "";

                                opt.changeHandler && opt.changeHandler([self.selectedYear, self.selectedMonth, self.selectedDate, self.selectedHour, self.selectedMinute], self);
                            }

                        }
                    }
                }));

                initDate(new Date(parseInt(self.defaultYear), parseInt(self.defaultMonth), 0, parseInt(self.defaultHour), parseInt(self.defaultMinut), 0).getDate(), parseInt(self.defaultDate) - 1);
            }

            this.container.find('.kdp-cancel-btn').click(function () {
                hide();
                opt.cancelHandler && opt.cancelHandler(self);
            });
            this.container.find('.kdp-ok-btn').click(function () {
                var year = self.selectedYear || "", month = self.selectedMonth || "01", date = self.selectedDate || "01", hour = self.selectedHour || "59", minute = self.selectedMinute || "59";

                $(self).html(year + "-" + month + "-" + date + " " + hour + ":" + minute).addClass('hasValue');
                $(self).attr({
                    "year-val": year || "",
                    "month-val": month || "",
                    "date-val": date || "",
                    "hour-val": hour || "",
                    "minute-val": minute || "",
                    "format-val": year + "-" + month + "-" + date + ' ' + hour + ':' + minute || ""
                });
                opt.okHandler && opt.okHandler([year, month, date, hour, minute], self);
                hide();
            });
            $(self).getValue = function () {
                console.log("获取时间选择结果");
            }

        })
    };
    $.fn.datePickerVal = function () {
        var yearVal = $(this).attr('year-val') || "";
        var monthVal = $(this).attr('month-val') || "";
        var dateVal = $(this).attr('date-val') || "";
        var hourVal = $(this).attr('hour-val') || "";
        var minuteVal = $(this).attr('minute-val') || "";
        var formatVal = $(this).attr('format-val') || "";
        return [yearVal, monthVal, dateVal, hourVal, minuteVal, formatVal];
    }
    function format(dataString) {
        //dataString是整数，否则要parseInt转换
        var time = new Date(dataString);
        var year = time.getFullYear();
        var month = time.getMonth() + 1;
        var day = time.getDate();
        var hour = time.getHours();
        var minute = time.getMinutes();
        var second = time.getSeconds();
        return year + '-' + (month < 10 ? '0' + month : month) + '-' + (day < 10 ? '0' + day : day) + ' ' + (hour < 10 ? '0' + hour : hour) + ':' + (minute < 10 ? '0' + minute : minute);
    }
    // 检测设备是否支持触摸
    function touchCapable() {
        return (
            'ontouchstart' in window ||
            (window.DocumentTouch && document instanceof window.DocumentTouch) ||
            navigator.maxTouchPoints > 0 ||
            window.navigator.msMaxTouchPoints > 0
        );

    };
})();

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;

        dm.addPlugin().then((pluginObj) => {
            pSelf = pluginObj.dom;
        });
    });
})
