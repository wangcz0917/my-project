/** 管控详情 */
let _dmTool, _dmApi;

/** 页面样式 */
import './css/public.less';

/** 模块视图 */
const mdmDetail = {
    // 窗体对象
    dialogObj: null,
    /** 显示框 */
    show: function (_nowMdmGroup) {
        var that = this;
        var mdmListDom = "";
        for (var i = 0; i < _nowMdmGroup.controlItemList.length; i++) {
            var _c_item = _nowMdmGroup.controlItemList[i];
            mdmListDom += `
                <li>
                    <div>
                        <span class="listTitle">`+ _c_item.itemName + `</span>
                        <span class="listTxt">`+ _c_item.description + `</span>
                    </div>
                    <div class="listStatus `+ (_c_item.itemValueType == dm.sysEnum.mdmItemValueTypeEnum.bool ? (_c_item.itemValue == "true" ? "active" : "") : "active") + `">
                        ` + (_c_item.itemValueType == dm.sysEnum.mdmItemValueTypeEnum.bool ? (_c_item.itemValue == "true" ? i18next.t("开启") : i18next.t("关闭")) : i18next.t("值:") + _c_item.itemValue) + `
                    </div>
                </li>
            `
        };
        if (mdmListDom == "") {
            mdmListDom = "<div class='null'></div>"
        }

        that.dialogObj = new _dmTool.formBox(
            "mdmInfoBox",
            {
                title: i18next.t("控制详情"),
                formContent: `
                    <div id="mdmInfoBoxMain">
                        <div class="mdmInfoBoxMainTop">
                            <div></div>
                            <div>
                                <span class="groupTitle">`+ _nowMdmGroup.collectName + `</span>
                                <span class="groupTxt">`+ (_nowMdmGroup.description || '-') + `</span>
                            </div>
                        </div>
                        <div class="mdmInfoBoxMainList">
                            <div class="mdmInfoBoxMainListHeader">
                                <span>`+ i18next.t("管控名称") + `</span>
                                <span>`+ i18next.t("状态") + `</span>
                            </div>
                            <div class="mdmInfoBoxMainListBody">`+ mdmListDom + `</div>
                        </div>
                    </div>
                `,
                btn: [],
                init: function () { }
            });
    },
    /** 隐藏 */
    hide: function () {
        var that = this;
        that.dialogObj.hideFun();
    },
};

$(function () {
    /** 输出对象集合 */
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
    });
});

export default mdmDetail;