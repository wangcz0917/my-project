package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;
import com.deskmedia.business.meeting.entity.ExtendFieldGroupRelation;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.mapper.ExtendFieldGroupRelationMapper;
import com.deskmedia.business.meeting.service.ExtendFieldGroupRelationService;
import com.deskmedia.business.meeting.service.ExtendFieldValueService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplateExtendRelationService;
import com.deskmedia.enumer.ExtendFieldUseType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ExtendFieldGroupRelationServiceImpl extends BaseServiceImpl<ExtendFieldGroupRelationMapper, ExtendFieldGroupRelation> implements ExtendFieldGroupRelationService {

    @Autowired
    private ExtendFieldGroupRelationMapper extendFieldGroupRelationMapper;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTemplateExtendRelationService meetingTemplateExtendRelationService;
    @Autowired
    private ExtendFieldValueService extendFieldValueService;

    @Override
    public List<ExtendFieldGroupRelation> findListByParams(Map<String, Object> params) {
        if (CollUtil.isEmpty(params)) {
            return new ArrayList<>();
        }
        return extendFieldGroupRelationMapper.findListByParams(params);
    }


    @Override
    public void saveExtendFieldGroupRelation(List<ExtendFieldGroupRelation> extendFieldGroupRelations) {
        super.saveBatch(extendFieldGroupRelations);
    }

    @Override
    public void deleteExtendFieldGroupByRelationIds(List<String> relationIds) {

        if (CollUtil.isEmpty(relationIds)) {
            return;
        }

        extendFieldGroupRelationMapper.deleteExtendFieldGroupRelationId(relationIds);
        extendFieldValueService.deleteExtendFieldValueByBusinessIds(relationIds);
    }


    @Override
    public void saveMeetingExtendFieldGroupRelation(Meeting meeting) {

        if (meeting == null) {
            log.error("保存会议拓展信息分组关联时保存失败，参数会议对象为空");
            return;
        }

        //获取会议模板所使用的会议类型的拓展字段分组信息
        ExtendFieldGroup topicExtendGroup = meetingTemplateExtendRelationService.findExtendFieldGroupByMeetingTemplateIdAndUseType(meeting.getMeetingTemplateId(), ExtendFieldUseType.meeting);
        if (topicExtendGroup == null) {
            log.error("保存会议拓展信息分组关联时保存失败，未获取到会议类型拓展信息分组");
            return;
        }

        //2保存议题拓展字段分组关联
        ExtendFieldGroupRelation groupRelation = new ExtendFieldGroupRelation();
        groupRelation.setRelationId(meeting.getPkid());
        groupRelation.setGroupId(topicExtendGroup.getPkid());

        //没有与该分组关联的情况下，建立关联
//        List<ExtendFieldGroupRelation> isExists = super.queryListByWhere(groupRelation);
        List<ExtendFieldGroupRelation> isExists = super.list(new LambdaQueryWrapperX<ExtendFieldGroupRelation>()
                .eq(ExtendFieldGroupRelation::getRelationId, meeting.getPkid())
                .eq(ExtendFieldGroupRelation::getGroupId, topicExtendGroup.getPkid()));
        if (CollUtil.isEmpty(isExists)) {
            this.saveExtendFieldGroupRelation(Collections.singletonList(groupRelation));
        }
    }

    @Override
    public void saveTopicExtendFieldGroupRelation(MeetingTopic meetingTopic) {

        if (meetingTopic == null) {
            log.error("保存议题拓展信息分组关联时保存失败，参数议题对象为空");
            return;
        }
        //1议题的拓展属性是由会议模板决定的，所以再获取会议模板
        Meeting meeting = meetingService.getById(meetingTopic.getMeetingId());
        if (meeting == null) {
            log.error("保存议题拓展信息分组关联时保存失败，未获取到会议信息");
            return;
        }

        ExtendFieldGroup topicExtendGroup = meetingTemplateExtendRelationService.findExtendFieldGroupByMeetingTemplateIdAndUseType(meeting.getMeetingTemplateId(), ExtendFieldUseType.topic);

        if (topicExtendGroup == null) {
            log.error("保存议题拓展信息分组关联时保存失败，未获取到议题类型拓展信息分组");
            return;
        }

        //2保存议题拓展字段分组关联
        ExtendFieldGroupRelation groupRelation = new ExtendFieldGroupRelation();
        groupRelation.setRelationId(meetingTopic.getPkid());
        groupRelation.setGroupId(topicExtendGroup.getPkid());

        //没有与该分组关联的情况下，建立关联
        List<ExtendFieldGroupRelation> isExists = super.list(new LambdaQueryWrapperX<ExtendFieldGroupRelation>()
                .eq(ExtendFieldGroupRelation::getRelationId, meetingTopic.getPkid())
                .eq(ExtendFieldGroupRelation::getGroupId, topicExtendGroup.getPkid()));
        if (CollUtil.isEmpty(isExists)) {
            this.saveExtendFieldGroupRelation(Collections.singletonList(groupRelation));
        }
    }
}
