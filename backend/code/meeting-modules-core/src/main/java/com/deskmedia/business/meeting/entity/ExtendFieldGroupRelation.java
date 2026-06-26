package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_extend_field_group_relation")
public class ExtendFieldGroupRelation extends BaseEntity {

    @TableField("group_id")
    private String groupId;

    @TableField("relation_id")
    private String relationId;

}
