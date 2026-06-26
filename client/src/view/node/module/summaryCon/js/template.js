
// import { createEditor }  from './lib/editor.js';
const { createEditor } = window.wangEditor;

class editerTemplate {
    constructor(dom, _templateId) {

        // 容器DOM
        this.dom = dom;
        //  编辑器
        this.editor = null;
        // 模板
        this.template = [
            {
                id: "1",
                title: "默认模板",
                template: `
                    <div id="formContainer" style="font-size: 18px;line-height: 1.8;">
                        <div style="color: #666; flex: 1; text-align:center;font-size: 20px;font-weight: bold; margin-bottom: 20px;"><span style="outline: none;" data-name="meetingName" contenteditable="true">中共XX市人民检察院党组</span><span>会议纪要</span></div>
                        <ul id="editableForm">
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >时间:</label>
                                <span style="color: #666; flex: 1;"  data-name="meetingTime" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >地点:</label>
                                <span style="color: #666; flex: 1;"  data-name="address" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >出席:</label>
                                <span style="color: #666; flex: 1;"  data-name="attend" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >缺席:</label>
                                <span style="color: #666; flex: 1;"  data-name="absent" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >列席:</label>
                                <span style="color: #666; flex: 1;"  data-name="presence" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >记录:</label>
                                <span style="color: #666; flex: 1;"  data-name="recorder" contenteditable="true"></span>
                            </li>
                        </ul>
                    </div>
                    <div id="editorContainer" style="font-size: 18px;line-height: 1.8;"></div>
                `
            },
            {
                id: "2",
                title: "红头模板",
                template: `
                    <div id="formContainer" style="font-size: 18px;line-height: 1.8;">
                        <div data-name="meetingName" contenteditable="true" style="width: 100%;margin-bottom:30px;font-size:36px;font-family:"方正小标宋简体";text-align:center;letter-spacing:15px;color:red;">中共XX市人民检察院党组</div>
                        <div style="width: 100%;margin-bottom:30px;font-size:36px;font-family:"方正小标宋简体";text-align:center;letter-spacing:15px;color:red;">会议纪要</div>
                        <div style="width:100%;height:3px;background:red;margin-bottom:20px;"></div>
                        <ul id="editableForm">
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >时间:</label>
                                <span style="color: #666; flex: 1;"  data-name="meetingTime" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >地点:</label>
                                <span style="color: #666; flex: 1;"  data-name="address" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >出席:</label>
                                <span style="color: #666; flex: 1;"  data-name="attend" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >缺席:</label>
                                <span style="color: #666; flex: 1;"  data-name="absent" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >列席:</label>
                                <span style="color: #666; flex: 1;"  data-name="presence" contenteditable="true"></span>
                            </li>
                            <li style="display: flex;margin: 0 10px 15px 10px;" >
                                <label  style="width: 4em;letter-spacing: 0.5em;font-weight: bold;color: #333;"  >记录:</label>
                                <span style="color: #666; flex: 1;"  data-name="recorder" contenteditable="true"></span>
                            </li>
                        </ul>
                    </div>
                    <div id="editorContainer" style="font-size: 18px;line-height: 1.8;"></div>
                `
            }
        ];

        // 数据
        this.formData = [
            { name: 'meetingName', value: "" },
            { name: 'meetingTime', value: "" },
            { name: 'address', value: "" },
            { name: 'attend', value: "" },
            { name: 'absent', value: "" },
            { name: 'presence', value: "" },
            { name: 'recorder', value: "" }
        ];

        // 纪要测试内容
        this.editorData = "";

        // 初始化
        this.init = function () {
            // 假数据
            this.editorData =
                "<h4>会前学习：（同党组会议议题处理笺）</h4>" +
                "<p style='text-indent:20px'>赵红领学：1.杨林兴书记的签批；2.关于转发中央纪委国家监委等《查；胡运汉领学：中共泸州；</p>" +
                "<h4>议题一：传达全精神</h4>" +
                "<p style='text-indent:20px'>由录音转化软件转化每一名领导的发言内容，党组秘书可以现场进行修改。建议该记录形成两个版本，一个版本为转化原告，一个版本为党组秘书修改搞。</p>" +
                "<h4>议题二：关于全省高</h4>" +
                "<p style='text-indent:20px'>该会议记录形成后，党组秘书修改稿需要经各院领导签字核对，但是院领导签字核对不作为必要流程。</p>";

            this.formData = [
                { name: 'meetingName', value: "中共XX市人民检察院党组" },
                { name: 'meetingTime', value: "2025年1月1日" },
                { name: 'address', value: "八楼党组会议室" },
                { name: 'attend', value: "刘孝勇（主持）、赵  红、胡运汉、王忠杰、洪明贵、宋利梅" },
                { name: 'absent', value: "李发扬（年休假）" },
                { name: 'presence', value: "李哲川、宋明坤、詹惠杰、张锐（议题四、六、七）、王小平（议题四）、龚淳（议题五、六、七、八、九）、何正阳（议题五、六）、杨静（议题五、十）、韩小玲（议题五、九）、傅仕萍（议题六、九）、林小青（议题七、八）、武俐明（议题八）、孙发平（议题八）、沈跃（议题九）、骆昌国（议题九）、林知秋（议题十一、十二）、庄  宁（议题十三）" },
                { name: 'recorder', value: "周应斌" }
            ]
        };

       /**
         * 模板视图
         * @param {*} _templateId 模板ID
         */
        this.templateView = function (_templateId,templateContent) {
            var that = this;
            if(templateContent){
                // that.getDataCon(templateContent)
                that.dom.html(templateContent);
                return
            }
            for (var i = 0; i < this.template.length; i++) {
                if (this.template[i].id == _templateId) {
                    that.getDataCon(this.template[i].template)
                }
            }
        };

        // 带内容的视图
        this.getDataCon = function (_html) {
            var that = this;
            this.dom.html(_html);

            // 根据name属性绑定数据
            this.formData.forEach((item) => {
                that.dom.find("[data-name='" + item.name + "']").text(item.value).on("input", function (e) {
                    that.formData.forEach((_item) => {
                        if (_item.name == item.name) {
                            _item.value = this.textContent;
                        }
                    })
                });
            });

            if (this.editor) this.editor.destroy();

            // 初始化纪要内容区域编辑器
            this.editor = createEditor({
                selector: "#editorContainer",
                html: this.editorData,
                config: {
                    placeholder: i18next.t("请输入纪要内容..."),
                    onChange(_editor) {
                        const html = _editor.getHtml();
                        that.editorData = html;
                    },
                },
                mode: "default"
            });
        }

        // 替换数据
        this.changesData = function(formData,editorData){
            this.formData=formData
            this.editorData=editorData
        },

        // 替换模板
        this.changesTheme = function(data){
            var themeData=[]
            data.map((item,index)=>{
                themeData.push({
                    id: item.pkid,
                    title: item.templateName,
                    template: item.templateContent
                })
            })
            this.template=themeData
        },

        // 带内容的视图
        this.view = function (_html) {
            var that = this;

            this.dom.html(_html);

            var editerContent = this.dom.find("#editorContainer").html();
            this.dom.find("#editorContainer").html("");

        
            // 把纪要中的数据单独摘出去存储起来
            this.formData = [
                { name: 'meetingName', value: this.dom.find("[data-name='meetingName']").html()},
                { name: 'meetingTime', value: this.dom.find("span[data-name='meetingTime']").html() },
                { name: 'address', value: this.dom.find("span[data-name='address']").html() },
                { name: 'attend', value: this.dom.find("span[data-name='attend']").html() },
                { name: 'absent', value: this.dom.find("span[data-name='absent']").html() },
                { name: 'presence', value: this.dom.find("span[data-name='presence']").html() },
                { name: 'recorder', value: this.dom.find("span[data-name='recorder']").html() }
            ]
            // 初始化纪要内容区域编辑器
            this.editor = createEditor({
                selector: "#editorContainer",
                html: editerContent,
                config: {
                    placeholder: i18next.t("请输入纪要内容..."),
                    onChange(_editor) {
                        const html = _editor.getHtml();
                        that.editorData = html;
                    },
                },
                mode: "default"
            });




        }

        // 导出html
        this.exportHtml = function (fontSize) {
            // 
            return `<div id="formContainer" style="font-size: `+fontSize+` ;line-height: 1.8;">` + this.dom.find("#formContainer").html() + `</div><div id="editorContainer" style="font-size: 18px;line-height: 1.8;">` + this.editor.getHtml() + `</div>`;
        }

        this.init();
    }
}
// 将类添加到 window 对象
window.editerTemplate = editerTemplate;