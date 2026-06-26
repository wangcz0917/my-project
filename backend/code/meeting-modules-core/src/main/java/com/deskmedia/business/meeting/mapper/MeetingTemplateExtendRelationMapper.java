package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;
import com.deskmedia.business.meeting.entity.MeetingTemplateExtendRelation;
import com.deskmedia.enumer.ExtendFieldUseType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface MeetingTemplateExtendRelationMapper extends BaseMapper<MeetingTemplateExtendRelation> {


    void deleteByMeetingTemplateIdAndGroupIds(@Param("meetingTemplateId") String meetingTemplateId, @Param("groupIds") List<String> groupIds);


    /**
     * 获取会议模板使用的指定类型的拓展字段分组
     * @param meetingTemplateId
     * @param useType
     * @return com.deskmedia.business.meeting.entity.ExtendFieldGroup
     * @author chenjc
     * @date 2024/1/15 14:38
     */
    ExtendFieldGroup findExtendFieldGroupByMeetingTemplateIdAndUseType(@Param("meetingTemplateId") String meetingTemplateId,  @Param("useType") ExtendFieldUseType useType);

    void deleteByMeetingTemplateId(@Param("meetingTemplateId") String meetingTemplateId);
}
