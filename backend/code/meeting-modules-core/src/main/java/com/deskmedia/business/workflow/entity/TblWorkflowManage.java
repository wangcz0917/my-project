package com.deskmedia.business.workflow.entity;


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
 * 流程管理表
 * </p>
 *
 * @author lyk
 * @since 2023-11-10
 */
@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tbl_workflow_manage")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TblWorkflowManage extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 外部系统key
     */
    private String externalKey;

    /**
     * 流程名称
     */
    private String workflowName;

    /**
     * 流程类型0会议流程 1会议纪要流程 2议题任务流程3议题审核流程
     */
    private Integer workflowType;

    /**
     * 是否流程模板
     */
    private Boolean isWorkflowTemplate;

    /**
     * 流程状态 0 未开始 1进行中 2已结束 3已终止
     */
    private Integer workflowStatus;

    /**
     * 用于显示流程密级分支数量
     */
    private String workflowNodeEncryptLevel;


    /**
     * 扩展1
     */
    private String ext1;

    /**
     * 扩展2
     */
    private String ext2;

    /**
     * 扩展3
     */
    private String ext3;


    @TableField(exist = false)
    private List<TblWorkflowNode> tblWorkflowNodeList;
}
