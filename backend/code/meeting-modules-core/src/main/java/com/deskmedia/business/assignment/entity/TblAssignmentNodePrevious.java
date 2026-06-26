package com.deskmedia.business.assignment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 * 任务节点前置关系表
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_assignment_node_previous")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblAssignmentNodePrevious extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 前置任务节点id
     */
    private String previousNodeId;


}
