package com.deskmedia.business.assignment.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

/**
 * <p>
 * 任务节点执行记录
 * </p>
 *
 * @author lyk
 * @since 2024-01-16
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_assignment_node_execute_record")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblAssignmentNodeExecuteRecord extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务节点执行id
     */
    @TableField("node_execute_id")
    private String nodeExecuteId;

    /**
     * 执行进度
     */
    @TableField("record_rate")
    private Integer recordRate;

    /**
     * 记录备注
     */
    @TableField("remark")
    private String remark;


}
