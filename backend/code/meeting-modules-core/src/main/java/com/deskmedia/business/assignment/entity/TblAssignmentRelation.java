package com.deskmedia.business.assignment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 * 任务关联表
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_assignment_relation")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblAssignmentRelation extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务id
     */
    private String assignmentId;

    /**
     * 关联id
     */
    private String relationId;

    /**
     * 关联类型 1：会议，2：议题，3：投票，4：会议纪要  5：审批id 6 任务议题id
     */
    private Integer relationType;


}
