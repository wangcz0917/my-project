package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;
import com.deskmedia.business.meeting.entity.MeetingTemplateExtendRelation;
import com.deskmedia.business.meeting.mapper.MeetingTemplateExtendRelationMapper;
import com.deskmedia.business.meeting.service.ExtendFieldGroupService;
import com.deskmedia.business.meeting.service.MeetingTemplateExtendRelationService;
import com.deskmedia.enumer.ExtendFieldUseType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MeetingTemplateExtendRelationServiceImpl extends BaseServiceImpl<MeetingTemplateExtendRelationMapper, MeetingTemplateExtendRelation> implements MeetingTemplateExtendRelationService {

    @Autowired
    private MeetingTemplateExtendRelationMapper meetingTemplateExtendRelationMapper;
    @Autowired
    private ExtendFieldGroupService extendFieldGroupService;



    @Override
    public List<ExtendFieldGroup> findExtendFieldGroupByMeetingTemplateId(String meetingTemplateId) {

//        MeetingTemplateExtendRelation param = new MeetingTemplateExtendRelation();
//        param.setMeetingTemplateId(meetingTemplateId);
//        List<MeetingTemplateExtendRelation> meetingTemplateExtendRelationList = super.queryListByWhere(param);
        List<MeetingTemplateExtendRelation> meetingTemplateExtendRelationList = super.list(new LambdaQueryWrapperX<MeetingTemplateExtendRelation>()
                .eq(MeetingTemplateExtendRelation::getMeetingTemplateId, meetingTemplateId));
        List<String> extendFiledGroupIds = meetingTemplateExtendRelationList.stream().map(MeetingTemplateExtendRelation::getExtendFieldGroupId).collect(Collectors.toList());
        return extendFieldGroupService.findExtendFieldGroupByGroupIds(extendFiledGroupIds);
    }

    @Override
    public ExtendFieldGroup findExtendFieldGroupByMeetingTemplateIdAndUseType(String meetingTemplateId, ExtendFieldUseType useType) {
        return meetingTemplateExtendRelationMapper.findExtendFieldGroupByMeetingTemplateIdAndUseType(meetingTemplateId, useType);
    }

    @Override
    public List<MeetingTemplateExtendRelation> findByMeetingTemplateId(String meetingTemplateId) {
//        MeetingTemplateExtendRelation param = new MeetingTemplateExtendRelation();
//        param.setMeetingTemplateId(meetingTemplateId);
//        return super.queryListByWhere(param);
        return super.list(new LambdaQueryWrapperX<MeetingTemplateExtendRelation>()
                .eq(MeetingTemplateExtendRelation::getMeetingTemplateId, meetingTemplateId));
    }

    @Override
    public void deleteByMeetingTemplateIdAndGroupIds(String meetingTemplateId, List<String> groupIds) {
        if(CollUtil.isEmpty(groupIds)){
            return;
        }
        meetingTemplateExtendRelationMapper.deleteByMeetingTemplateIdAndGroupIds(meetingTemplateId, groupIds);
    }


    @Override
    public void saveMeetingTemplateExtendRelation(String meetingTemplateId, List<ExtendFieldGroup> extendFieldGroupList) {
        if(CollUtil.isEmpty(extendFieldGroupList)){
            return;
        }

        //获取新选择的分组id
        List<String> newExtendGroupIds = extendFieldGroupList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取之前选择的分组
        List<ExtendFieldGroup> oldExtendGroupList = this.findExtendFieldGroupByMeetingTemplateId(meetingTemplateId);
        List<String> oldExtendGroupIds = oldExtendGroupList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //如果新选择的分组和之前的不一样，则删除之前选择的关联
        List<String> deleteExtendGroupIds = oldExtendGroupIds.stream().filter(old -> !newExtendGroupIds.contains(old)).collect(Collectors.toList());
        this.deleteByMeetingTemplateIdAndGroupIds(meetingTemplateId, deleteExtendGroupIds);

        //保存选择的分组
        if(CollUtil.isNotEmpty(extendFieldGroupList)){
            List<MeetingTemplateExtendRelation> newRelationList = new ArrayList<>();
            for (ExtendFieldGroup extendFieldGroup : extendFieldGroupList) {
                MeetingTemplateExtendRelation newRelation = new MeetingTemplateExtendRelation();
                newRelation.setMeetingTemplateId(meetingTemplateId);
                newRelation.setExtendFieldGroupId(extendFieldGroup.getPkid());
                newRelationList.add(newRelation);
            }
            this.saveBatch(newRelationList);
        }

    }

    @Override
    public void deleteByMeetingTemplateId(String meetingTemplateId) {
        meetingTemplateExtendRelationMapper.deleteByMeetingTemplateId(meetingTemplateId);
    }
}
