package com.deskmedia.business.assignment.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 任务节点表
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_assignment_node")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblAssignmentNode extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务id
     */
    @TableField("assignment_id")
    private String assignmentId;

    /**
     * 节点名称
     */
    @TableField("name")
    private String name;

    /**
     * 节点状态 0：未完成，1：已完成
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    @TableField(exist = false)
    private List<TblAssignmentNodeExecute> tblAssignmentNodeExecuteList;

    @TableField(exist = false)
    private Integer assignmentCompletionRate;

    @TableField(exist = false)
    private String initiateUserName;

    @TableField(exist = false)
    private String dutyUserName;

    @TableField(exist = false)
    private String dutyUserId;

    @TableField(exist = false)
    private String topicName;

    @TableField(exist = false)
    private String topicId;
}
