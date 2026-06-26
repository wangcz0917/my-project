package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;
import com.deskmedia.business.meeting.entity.ExtendFieldGroupRelation;
import com.deskmedia.business.meeting.entity.ExtendFieldProperty;
import com.deskmedia.business.meeting.entity.ExtendFieldValue;
import com.deskmedia.business.meeting.mapper.ExtendFieldGroupMapper;
import com.deskmedia.business.meeting.mapper.MeetingDatumMapper;
import com.deskmedia.business.meeting.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class ExtendFieldGroupServiceImpl extends BaseServiceImpl<ExtendFieldGroupMapper, ExtendFieldGroup> implements ExtendFieldGroupService {


    @Autowired
    private ExtendFieldGroupMapper extendFieldGroupMapper;
    @Autowired
    private ExtendFieldPropertyService extendFieldPropertyService;
    @Autowired
    private ExtendFieldValueService extendFieldValueService;
    @Autowired
    private ExtendFieldGroupRelationService extendFieldGroupRelationService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingDatumMapper meetingDatumMapper;


    @Override
    public List<ExtendFieldGroup> findListByParams(Map<String, Object> params) {
        return extendFieldGroupMapper.findListByParams(params);
    }

    @Override
    public List<ExtendFieldGroup> findExtendFieldGroupByGroupIds(List<String> groupIds) {
        if(CollUtil.isEmpty(groupIds)){
            return new ArrayList<>();
        }
        return extendFieldGroupMapper.findExtendFieldGroupByGroupIds(groupIds);
    }


    @Override
    public void deleteExtendFieldGroup(List<ExtendFieldGroup> extendFieldGroups) {

        if(CollUtil.isEmpty(extendFieldGroups)){
            return;
        }

        //获取组id
        List<String> groupIds = extendFieldGroups.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());

        //删除组所有关联
//        List<ExtendFieldGroupRelation> relationList = extendFieldGroupRelationService.findByFieldValues(ExtendFieldGroupRelation.Fields.groupId, groupIds);
        List<ExtendFieldGroupRelation> relationList = extendFieldGroupRelationService.list(new LambdaQueryWrapperX<ExtendFieldGroupRelation>()
                .in(ExtendFieldGroupRelation::getGroupId, groupIds));

        List<String> relationIds = relationList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
//        extendFieldGroupRelationService.deleteByIds(ExtendFieldGroupRelation.class, relationIds);
        extendFieldGroupRelationService.removeByIds(relationIds);
        //删除组内所有属性
//        List<ExtendFieldProperty> propertyList = extendFieldPropertyService.findByFieldValues(ExtendFieldProperty.Fields.groupId, groupIds);
        List<ExtendFieldProperty> propertyList = extendFieldPropertyService.list(new LambdaQueryWrapperX<ExtendFieldProperty>()
                .in(ExtendFieldProperty::getGroupId, groupIds));
        List<String> propertyIds = propertyList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
//        extendFieldPropertyService.deleteByIds(ExtendFieldProperty.class, propertyIds);
        extendFieldPropertyService.removeByIds(propertyIds);
        //删除组内所有属性值
        List<ExtendFieldValue> valueList = extendFieldValueService.findExtendFieldValueListByPropertyIds(propertyIds);
        List<String> valueIds = valueList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
//        extendFieldValueService.deleteByIds(ExtendFieldValue.class, valueIds);
        extendFieldValueService.removeByIds(valueIds);
        //删除组
//        super.deleteByIds(ExtendFieldGroup.class, groupIds);
        super.removeByIds(groupIds);

    }



    @Override
    public void saveExtendFieldGroup(ExtendFieldGroup extendFieldGroup) {

        if(extendFieldGroup.getIsDefault() && extendFieldGroup.getUseType() != null){
            //将原来的类型置为非默认
            extendFieldGroupMapper.updateNotDefault(extendFieldGroup.getUseType());
        }

        if (BaseEntity.validPrimaryKey(extendFieldGroup.getPkid())) {
//            super.updateSelective(extendFieldGroup);
            super.updateById(extendFieldGroup);

        } else {
            super.save(extendFieldGroup);
        }

    }

    @Override
    public ExtendFieldGroup findExtendFieldGroupByRelationId(String relationId) {
        if(BaseEntity.invalidPrimaryKey(relationId)){
            return null;
        }
        return extendFieldGroupMapper.findExtendFieldGroupByRelationIds(Collections.singletonList(relationId)).stream().findAny().orElse(null);
    }

    @Override
    public List<ExtendFieldGroup> findExtendFieldGroupByRelationIds(List<String> relationIds) {
        if(CollUtil.isEmpty(relationIds)){
            return new ArrayList<>();
        }
        return extendFieldGroupMapper.findExtendFieldGroupByRelationIds(relationIds);
    }
}
