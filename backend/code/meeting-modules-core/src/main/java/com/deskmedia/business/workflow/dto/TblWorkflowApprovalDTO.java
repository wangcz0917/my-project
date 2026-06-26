package com.deskmedia.business.workflow.dto;

import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

@Data
@FieldNameConstants
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class TblWorkflowApprovalDTO extends TblWorkflowApproval {

    private static final long serialVersionUID = 1L;

    private String meetingName;

    private String relationName;

    private Integer workflowType;

    private String meetingId;

    private String creatorName;

    private String relationId;

    private Integer relationType;
}
