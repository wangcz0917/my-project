package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.ExtendFieldValue;
import com.deskmedia.business.meeting.mapper.ExtendFieldValueMapper;
import com.deskmedia.business.meeting.service.ExtendFieldValueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class ExtendFieldValueServiceImpl extends BaseServiceImpl<ExtendFieldValueMapper, ExtendFieldValue> implements ExtendFieldValueService {


    @Autowired
    private ExtendFieldValueMapper extendFieldValueMapper;

    @Override
    public List<ExtendFieldValue> findExtendFieldValueListByPropertyIds(List<String> propertyIds) {
        if(CollUtil.isEmpty(propertyIds)){
            return new ArrayList<>();
        }
        return extendFieldValueMapper.findExtendFieldValueListByPropertyIds(propertyIds);
    }


    @Override
    public List<ExtendFieldValue> findExtendFieldValueListByBusinessIdsAndPropertyIds(List<String> businessIds, List<String> propertyIds) {
        if(CollUtil.isEmpty(businessIds) || CollUtil.isEmpty(propertyIds)){
            return new ArrayList<>();
        }
        return extendFieldValueMapper.findExtendFieldValueListByBusinessIdsAndPropertyIds(businessIds, propertyIds);
    }

    @Override
    public List<ExtendFieldValue> findExtendFieldValueListByBusinessIdAndPropertyIds(String businessId, List<String> propertyIds) {

        if(CollUtil.isEmpty(propertyIds)){
            return new ArrayList<>();
        }
        return extendFieldValueMapper.findExtendFieldValueListByBusinessIdsAndPropertyIds(Collections.singletonList(businessId), propertyIds);
    }

    @Override
    public void saveExtendFieldValueList(List<ExtendFieldValue> extendFieldValueList) {

        List<ExtendFieldValue> saveValueList = extendFieldValueList.parallelStream().filter(val -> BaseEntity.invalidPrimaryKey(val.getPkid())).collect(Collectors.toList());
        List<ExtendFieldValue> updateValueList = extendFieldValueList.parallelStream().filter(val -> BaseEntity.validPrimaryKey(val.getPkid())).collect(Collectors.toList());

        //单个更新
        updateValueList.parallelStream().forEach(super::updateById);
        //批量新增
        super.saveBatch(saveValueList);
    }



    @Override
    public void delTPValueByTopicId(String topicId) {

    }

    @Override
    public void copyExtendField(String sourceBusinessId, String targetBusinessId) {
        //获取原议题属性值
//        List<ExtendFieldValue> templateExtendValueList = super.findByFieldValues(ExtendFieldValue.Fields.businessId, Collections.singletonList(sourceBusinessId));
        List<ExtendFieldValue> templateExtendValueList = super.list(new LambdaQueryWrapperX<ExtendFieldValue>()
                .eq(ExtendFieldValue::getBusinessId, sourceBusinessId));

        if(CollUtil.isEmpty(templateExtendValueList)){
            return;
        }

        List<ExtendFieldValue> newTopicExtendFieldValueList = new ArrayList<>();
        for (ExtendFieldValue extendFieldValue : templateExtendValueList) {
            ExtendFieldValue newTopicExtendFieldValue = new ExtendFieldValue();
            newTopicExtendFieldValue.setValue(extendFieldValue.getValue());
            newTopicExtendFieldValue.setPropertyId(extendFieldValue.getPropertyId());
            newTopicExtendFieldValue.setBusinessId(targetBusinessId);
            newTopicExtendFieldValueList.add(newTopicExtendFieldValue);
        }

        extendFieldValueMapper.insertBatch(newTopicExtendFieldValueList);
    }

    @Override
    public void deleteExtendFieldValueByBusinessIds(List<String> businessIds) {
        if(CollUtil.isEmpty(businessIds)){
            return;
        }
        extendFieldValueMapper.deleteExtendFieldValueByBusinessIds(businessIds);
    }
}
