package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;
import com.deskmedia.business.meeting.entity.ExtendFieldProperty;
import com.deskmedia.business.meeting.entity.ExtendFieldValue;
import com.deskmedia.business.meeting.mapper.ExtendFieldPropertyMapper;
import com.deskmedia.business.meeting.service.ExtendFieldGroupService;
import com.deskmedia.business.meeting.service.ExtendFieldPropertyService;
import com.deskmedia.business.meeting.service.ExtendFieldValueService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.enumer.ExtendFieldUseType;
import com.deskmedia.exception.OtherException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ExtendFieldPropertyServiceImpl extends BaseServiceImpl<ExtendFieldPropertyMapper, ExtendFieldProperty> implements ExtendFieldPropertyService {


    @Autowired
    private ExtendFieldPropertyMapper extendFieldPropertyMapper;
    @Autowired
    private ExtendFieldValueService extendFieldValueService;
    @Autowired
    private ExtendFieldGroupService extendFieldGroupService;
    @Autowired
    private MeetingService meetingService;

    @Override
    public List<ExtendFieldProperty> findListByParams(Map<String, Object> params) {
        return extendFieldPropertyMapper.findListByParams(params);
    }

    @Override
    public void saveExtendFieldProperty(ExtendFieldProperty extendFieldProperty) {

        if (extendFieldProperty == null) {
            throw new OtherException("保存失败，未获取到拓展属性信息");
        }

        if (BaseEntity.validPrimaryKey(extendFieldProperty.getPkid())) {
//            super.updateSelective(extendFieldProperty);
            super.updateById(extendFieldProperty);
        } else {
            super.save(extendFieldProperty);
        }
    }

    @Override
    public void deleteExtendFieldProperties(List<ExtendFieldProperty> extendFieldProperties) {

        if (CollUtil.isEmpty(extendFieldProperties)) {
            return;
        }

        //获取属性id
        List<String> propertyIds = extendFieldProperties.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());

        //删除属性值
        List<ExtendFieldValue> valueList = extendFieldValueService.findExtendFieldValueListByPropertyIds(propertyIds);
        List<String> valueIds = valueList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
//        extendFieldValueService.deleteByIds(ExtendFieldValue.class, valueIds);
        extendFieldValueService.removeByIds(valueIds);
        //删除属性
//        super.deleteByIds(ExtendFieldProperty.class, propertyIds);
        super.removeByIds(propertyIds);
    }


    @Override
    public List<ExtendFieldProperty> findPropertiesByGroupIdAndRelationIdAndBusinessId(String groupId, String businessId) {

        //获取分组属性

//        List<ExtendFieldProperty> extendFieldPropertyList = super.findByFieldValues(ExtendFieldProperty.Fields.groupId, Collections.singletonList(groupId));
        List<ExtendFieldProperty> extendFieldPropertyList = super.list(new LambdaQueryWrapperX<ExtendFieldProperty>()
                .eq(ExtendFieldProperty::getGroupId, groupId));
        List<String> propertyIds = extendFieldPropertyList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取业务表的拓展属性值
        List<ExtendFieldValue> extendFieldValueList = extendFieldValueService.findExtendFieldValueListByBusinessIdAndPropertyIds(businessId, propertyIds);
        //按业务表主键分组
        Map<String, List<ExtendFieldValue>> businessPropertyMap = extendFieldValueList.parallelStream().collect(Collectors.groupingBy(ExtendFieldValue::getBusinessId));

        List<ExtendFieldValue> fieldValueList = Optional.ofNullable(businessPropertyMap.get(businessId)).orElseGet(ArrayList::new);
        Map<String, ExtendFieldValue> fieldValueMap = fieldValueList.parallelStream().collect(Collectors.toMap(ExtendFieldValue::getPropertyId, val -> val, (val1, val2) -> val2));

        List<ExtendFieldProperty> businessPropertyList = new ArrayList<>();
        for (ExtendFieldProperty extendFieldProperty : extendFieldPropertyList) {
            ExtendFieldProperty property = ObjectUtil.clone(extendFieldProperty);
            property.setExtendFieldValue(fieldValueMap.get(property.getPkid()));
            businessPropertyList.add(property);
        }

        //按照属性序号排序
        List<ExtendFieldProperty> businessPropertySortList = businessPropertyList.stream().sorted(Comparator.comparing(ExtendFieldProperty::getSort)).collect(Collectors.toList());
        return businessPropertySortList;
    }

    @Override
    public Map<String, List<ExtendFieldProperty>> findListContainValueBusinessIds(List<String> businessIds, ExtendFieldUseType useType) {


        Map<String, List<ExtendFieldProperty>> businessPropertyMapList = new HashMap<>();

        //获取关联表所使用的指定类型的拓展信息分组
        Map<String, Object> params = new HashMap<>();
        params.put("businessIds", businessIds);
        params.put("useType", useType.getValue());
        List<ExtendFieldGroup> fieldGroupList = extendFieldGroupService.findListByParams(params);
        Set<String> fieldGroupIds = fieldGroupList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        List<ExtendFieldProperty> groupPropertyList = new ArrayList<>();
        if (CollUtil.isNotEmpty(fieldGroupIds)) {
            //获取分组属性
            groupPropertyList = super.list(new LambdaQueryWrapperX<ExtendFieldProperty>()
                    .in(ExtendFieldProperty::getGroupId, fieldGroupIds));
        }
        List<String> propertyIds = groupPropertyList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取每个业务表的拓展属性值
        List<ExtendFieldValue> extendFieldValueList = extendFieldValueService.findExtendFieldValueListByBusinessIdsAndPropertyIds(businessIds, propertyIds);
        //按业务表主键分组
        Map<String, List<ExtendFieldValue>> businessPropertyMap = extendFieldValueList.parallelStream().collect(Collectors.groupingBy(ExtendFieldValue::getBusinessId));


        for (String businessId : businessIds) {

            List<ExtendFieldValue> fieldValueList = Optional.ofNullable(businessPropertyMap.get(businessId)).orElseGet(ArrayList::new);
            Map<String, ExtendFieldValue> fieldValueMap = fieldValueList.parallelStream().collect(Collectors.toMap(ExtendFieldValue::getPropertyId, val -> val, (val1, val2) -> val2));

            List<ExtendFieldProperty> businessPropertyList = new ArrayList<>();
            for (ExtendFieldProperty extendFieldProperty : groupPropertyList) {
                //因为每个业务表的拓展属性都一样，所以对象可以复用
                ExtendFieldProperty property = ObjectUtil.clone(extendFieldProperty);
                property.setExtendFieldValue(fieldValueMap.get(property.getPkid()));
                businessPropertyList.add(property);
            }

            //按照属性序号排序
            List<ExtendFieldProperty> businessPropertySortList = businessPropertyList.stream().sorted(Comparator.comparing(ExtendFieldProperty::getSort)).collect(Collectors.toList());
            businessPropertyMapList.put(businessId, businessPropertySortList);
        }

        return businessPropertyMapList;
    }

    @Override
    public List<ExtendFieldValue> saveExtendFieldValue(String businessId, List<ExtendFieldProperty.ExtendPropertyInfo> propertyValues) {
        List<ExtendFieldValue> newFieldValueList = new ArrayList<>();


        //获取原有的属性值
        List<String> propertyIds = propertyValues.stream().map(ExtendFieldProperty.ExtendPropertyInfo::getPropertyId).collect(Collectors.toList());
        List<ExtendFieldValue> oldFieldValueList = extendFieldValueService.findExtendFieldValueListByBusinessIdAndPropertyIds(businessId, propertyIds);
        Map<String, ExtendFieldValue> oldFieldValueMap = oldFieldValueList.stream().collect(Collectors.toMap(ExtendFieldValue::getPropertyId, val -> val, (val1, val2) -> val1));

        //2为每个属性赋值
        for (ExtendFieldProperty.ExtendPropertyInfo propertyValue : propertyValues) {
            String propertyId = propertyValue.getPropertyId();
            String value = propertyValue.getValue();
            //如果属性值存在则修改，否则新建一个
            ExtendFieldValue extendFieldValue = Optional.ofNullable(oldFieldValueMap.get(propertyId)).orElseGet(ExtendFieldValue::new);
            extendFieldValue.setPropertyId(propertyId);
            extendFieldValue.setBusinessId(businessId);
            extendFieldValue.setValue(value);
            newFieldValueList.add(extendFieldValue);
        }
        extendFieldValueService.saveExtendFieldValueList(newFieldValueList);
        return newFieldValueList;
    }

}
