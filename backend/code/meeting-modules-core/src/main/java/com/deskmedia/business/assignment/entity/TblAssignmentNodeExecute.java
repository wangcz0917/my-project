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
 * 任务节点执行表
 * </p>
 *
 * @author lyk
 * @since 2023-12-18
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_assignment_node_execute")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblAssignmentNodeExecute extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务节点id
     */
    @TableField("assignment_node_id")
    private String assignmentNodeId;

    /**
     * 任务节点执行人id
     */
    @TableField("execute_user_id")
    private String executeUserId;

    /**
     * 任务节点执行来源id，默认为空
     */
    @TableField("execute_from_id")
    private String executeFromId;

    /**
     * 完成状态 0：待确认，1：已完成，2：未完成，3：已转交
     */
    @TableField("complete_status")
    private Integer completeStatus;

    /**
     * 完成进度
     */
    @TableField("complate_rate")
    private Integer complateRate;

    /**
     * 完成备注
     */
    @TableField("complete_remark")
    private String completeRemark;

    @TableField(exist = false)
    private String executeUserName;

    @TableField(exist = false)
    private String assignmentStartTime;

    @TableField(exist = false)
    private String assignmentDescription;

    @TableField(exist = false)
    private List<TblAssignmentNodeExecuteRecord> tblAssignmentNodeExecuteRecordList;

    @TableField(exist = false)
    private String company;

    @TableField(exist = false)
    private String userRank;

}
