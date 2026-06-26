package com.deskmedia.business.mdmcontrol.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_mdm_control_collect_item_rel")
public class MdmControlCollectItemRel extends BaseEntity {


    /**
     * 控制组id
     */
    @TableField("collect_id")
    private String collectId;

    /**
     * 控制项id
     */
    @TableField("item_id")
    private String itemId;

    /**
     * 控制项值
     */
    @TableField("item_value")
    private String itemValue;

    public boolean setNotEqualItemValue(String itemValue){
        //如果相同就不修改
        if(this.itemValue != null && this.itemValue.equals(itemValue)){
            return false;
        }else{
            this.itemValue = itemValue;
        }
        return true;
    }

}
