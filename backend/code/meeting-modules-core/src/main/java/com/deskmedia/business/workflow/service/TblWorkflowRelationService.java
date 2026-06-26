package com.deskmedia.business.workflow.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 流程关联表 服务类
 * </p>
 *
 * @author lyk
 * @since 2023-12-04
 */
public interface TblWorkflowRelationService extends BaseService<TblWorkflowRelation> {
    List<TblWorkflowRelation> getListByTblWorkflowRelation(TblWorkflowRelation tblWorkflowRelation);

    void deleteALLByRelationId(String workflowRelationId);

    /**
     * 创建会议审核流程
     * 如果返回null表示流程未创建（或未绑定模板）
     * @param meeting
     * @return com.deskmedia.business.workflow.entity.TblWorkflowRelation
     * @author chenjc
     * @date 1/7/2024 15:52
     */
    TblWorkflowManage createMeetingWorkFlow(Meeting meeting);

    void createMeetingTopicWorkFlow(Meeting meeting, MeetingTopic meetingTopic);

    List<TblWorkflowRelation> findListByParams( Map<String, Object> params);

}
