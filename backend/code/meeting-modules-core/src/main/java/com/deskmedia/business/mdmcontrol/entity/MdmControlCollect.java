package com.deskmedia.business.mdmcontrol.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_mdm_control_collect")
public class MdmControlCollect extends BaseTenantEntity {

    /**
     * 名称
     */
    @TableField("collect_name")
    private String collectName;


    /**
     * 类型
     * @see com.deskmedia.enumer.mdmcontrol.MdmControlCollectTypeEnum
     */
    @TableField("type")
    private Integer type;


    /**
     * 排序号
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 复制前的ID，仅在复制控制集合时使用
     */
    @TableField(exist = false)
    private String copyBeforeId;

    @Data
    public static class SelectedItem{
        private String itemId;
        private String itemValue;

        public SelectedItem() {
        }

        public SelectedItem(String itemId, String itemValue) {
            this.itemId = itemId;
            this.itemValue = itemValue;
        }
    }

    public static JSONObject entityManageJson(MdmControlCollect e){
        JSONObject mdmControlJson = new JSONObject();
        mdmControlJson.put("id", e.getPkid());
        mdmControlJson.put("name", e.getCollectName());
        mdmControlJson.put("sort", e.getSort());
        return mdmControlJson;
    }

}
