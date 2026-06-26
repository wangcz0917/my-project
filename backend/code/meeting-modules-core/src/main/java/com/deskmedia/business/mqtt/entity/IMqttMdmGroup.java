package com.deskmedia.business.mqtt.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


/**
 * Created on 2023/4/17.
 * MDM分组表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_mdm_group")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttMdmGroup extends BaseEntity {


    /**
     * 组名
     */
    @JSONField(name = "mName")
    @TableField("name")
    private String name;

    /**
     * 设置
     */
    @JSONField(name = "mValue")
    @TableField("value")
    private String value;



    /**
     *
     */
    @TableField("sort")
    private Integer sort;

}
