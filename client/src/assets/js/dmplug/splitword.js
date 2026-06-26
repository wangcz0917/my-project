// 数据分词
var splitWord = {
    /** 用于显示的DOM */
    el: "",
    /** 词典库 */
    dict: "",
    /** 分词 */
    rs: [],
    /** 分完后的句子 */
    sentence: [],
    /** 初始化 */
    init: function (callback) {
        this.loadWord(function () {
            if (callback) {
                callback()
            }
        });
    },
    /** 入口格式化 */
    format: function (text, dom) {
        // 中文时，有用，其他语言时，直接赋值
        let that = this;
        setTimeout(() => {
            $(document).ready(function(){
                if (dm.isZhLang()) {
                    that.el = dom;
                    that.inText(text);
                }
                else {
                    dom.innerHTML = text;
                }
            })
        }, 500);
    },
    /** 输入 */
    inText: function (text) {
        this.rs = [];
        this.ideTxt(text);
        this.outText();
    },
    /** 输出 */
    outText: function () {
        var oldT = this.el.innerHTML;
        var dW = this.el.offsetWidth;
        this.el.innerHTML = "<i id='xmTestZi' style='display:inline-block;'>字</i>";
        var sW = document.getElementById("xmTestZi").offsetWidth;

        /** 单行最大字数 */
        var maxZiNum = parseInt(dW / sW);
        this.el.innerHTML = oldT;

        this.sentence = [];
        var zT = ""
        var zT2 = ""
        if (this.rs.length > 0) {
            for (var i = 0; i < this.rs.length; i++) {
                zT += this.rs[i];
                if (zT.length > maxZiNum) {
                    this.sentence.push(zT2);
                    zT = this.rs[i];
                }
                zT2 = zT;
            }
            this.sentence.push(zT2);

        }
        // 指定元素的所有计算样式
        let computedStyle = getComputedStyle(this.el);
        // 获取元素换行值
        let lineClampNum = computedStyle.getPropertyValue('-webkit-line-clamp');
        // 出现...省略号时文字居左对齐
        if (this.sentence.length > lineClampNum) {
            $(this.el).css({
                "text-align": "center",
                "line-height": " 1.1",
            })
        }
        var tT = ""
        for (var i = 0; i < this.sentence.length; i++) {
            // style='display:inline-block;'  去除
            tT += "<i style='display:block;'>" + this.sentence[i] + "</i>"
        }

        this.el.innerHTML = tT;
    },
    /** 解析 */
    ideTxt: function (text) {
        if (text.length < 2) {
            this.rs.push(text)
            return true;
        }
        var word = text.substring(0, 1) + "";
        var regExp = /\w/;
        var flag = new RegExp("[`~!@#$^&*()=|{}':;',\\[\\].<>《》/?~！@#￥……&*（）——|{}【】‘；：”“'。，、？ ]")

        /** 特殊符号不做处理返回单个符号 */
        if (flag.test(word)) {
            text = text.replace(word, "");
            this.rs.push(word);
            this.ideTxt(text);
            return
        }

        /** 英文 */
        if (regExp.test(word)) {
            var tmp = text.replace(/^\s*(\w+)\s*.*$/, "$1");
            text = text.replace(/^\s*\w+\s*/, "");
            this.rs.push(tmp);
            this.ideTxt(text);
            return;
        }

        var words = [];
        var end = 0;
        var start = -1;
        while ((start = this.dict.indexOf('\r\n' + word, end)) != -1) {
            end = this.dict.indexOf('\r\n', start + 1);
            if (start == -1 || end == -1) return false;
            if (start > end) return false;
            words.push(this.dict.substr(start, end - start).replace(/(\r\n|\s)/g, ""));
        }
        var tmp = this.decrease(text, words)
        text = text.replace(tmp, "");
        if (tmp != "" && tmp.replace(/\s/g, '') != "") {
            this.rs.push(tmp);
        }
        this.ideTxt(text);
    },
    /** 递减匹配关键字 */
    decrease: function (text, words) {
        var returnText = text
        var stringLength = text.length
        /** 循环传过来的字符串做匹配 */
        for (var j = 0; j < stringLength; j++) {
            /** 长度为一时返回 */
            if (returnText.length == 1) {
                j = stringLength + 1
            } else if (words.indexOf(returnText) < 0) {
                returnText = returnText.substr(0, returnText.length - 1);
                /** 匹配成功时返回 */
            } else {
                j = stringLength + 1
            }
        }

        return returnText
    },
    /** 加载词典库 */
    loadWord: function (callback) {
        var that = this;
        $.ajax({
            url: "./static/js/splitword/dict.txt",
            dataType: "text",
            success: function (data) {
                that.dict = data + "";
                if (callback) {
                    callback()
                }
            }
        })
    }
};

splitWord.init()

/** window.splitWord = splitWord; */
export default splitWord;