package com.deskmedia.business.mqtt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


/**
 * Created on 2023/4/10.
 * 人员分组关联表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_user_group_rel")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttUserGroupRel extends BaseEntity {

    /**
     * 分组id
     */
    @TableField("group_id")
    private String groupId;

    /**
     *
     */
    @TableField("node_id")
    private String nodeId;

    /**
     *
     */
    @TableField("sort")
    private Integer sort;


    @TableField(exist = false)
    private IMqttUserGroup imqttUserGroup;

    @TableField(exist = false)
    private BorrowReturnRegister borrowReturnRegister;
}
