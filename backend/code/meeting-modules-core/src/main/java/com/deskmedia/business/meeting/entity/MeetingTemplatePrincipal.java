package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 * 会议类型关联表，负责人关联表
 * </p>
 *
 * @author lyk
 * @since 2024-01-10
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_meeting_template_principal")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MeetingTemplatePrincipal extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 会议类型id
     */
    @TableField("template_id")
    private String templateId;

    /**
     * 负责人用户id
     */
    @TableField("responsible_user")
    private String responsibleUser;

    /**
     * 负责人用户用户名
     */
    @TableField(exist = false)
    private String responsibleUserName;


}
