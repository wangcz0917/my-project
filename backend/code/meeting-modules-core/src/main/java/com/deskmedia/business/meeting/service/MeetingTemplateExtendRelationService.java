package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;
import com.deskmedia.business.meeting.entity.MeetingTemplateExtendRelation;
import com.deskmedia.enumer.ExtendFieldUseType;

import java.util.List;

public interface MeetingTemplateExtendRelationService extends BaseService<MeetingTemplateExtendRelation> {


    List<ExtendFieldGroup> findExtendFieldGroupByMeetingTemplateId(String meetingTemplateId);

    /**
     * 获取会议模板使用的指定类型的拓展字段分组
     * @param meetingTemplateId
     * @param useType
     * @return com.deskmedia.business.meeting.entity.ExtendFieldGroup
     * @author chenjc
     * @date 2024/1/15 14:39
     */
    ExtendFieldGroup findExtendFieldGroupByMeetingTemplateIdAndUseType(String meetingTemplateId, ExtendFieldUseType useType);


    List<MeetingTemplateExtendRelation> findByMeetingTemplateId(String meetingTemplateId);

    void deleteByMeetingTemplateIdAndGroupIds(String meetingTemplateId, List<String> groupIds);
    void saveMeetingTemplateExtendRelation(String meetingTemplateId, List<ExtendFieldGroup> extendFieldGroupList);

    void deleteByMeetingTemplateId(String meetingTemplateId);


}
