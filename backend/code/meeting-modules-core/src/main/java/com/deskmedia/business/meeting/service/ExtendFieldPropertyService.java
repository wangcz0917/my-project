package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.ExtendFieldProperty;
import com.deskmedia.business.meeting.entity.ExtendFieldValue;
import com.deskmedia.enumer.ExtendFieldUseType;

import java.util.List;
import java.util.Map;

public interface ExtendFieldPropertyService extends BaseService<ExtendFieldProperty> {

    List<ExtendFieldProperty> findListByParams(Map<String, Object> params);


    void saveExtendFieldProperty(ExtendFieldProperty extendFieldProperty);

    void deleteExtendFieldProperties(List<ExtendFieldProperty> extendFieldProperties);





    /**
     * 获取指定拓展字段分组下属性及值
     * @param groupId
     * @param businessId
     * @return java.util.List<com.deskmedia.business.meeting.entity.ExtendFieldProperty>
     * @author chenjc
     * @date 2024/1/15 15:29
     */
    List<ExtendFieldProperty> findPropertiesByGroupIdAndRelationIdAndBusinessId(String groupId, String businessId);


    /**
     * 根据不同的拓展字段分组类型，获取拓展属性字段及值
     * @param businessIds
     * @return
     */
    Map<String, List<ExtendFieldProperty>> findListContainValueBusinessIds(List<String> businessIds, ExtendFieldUseType useType);


    List<ExtendFieldValue> saveExtendFieldValue(String businessId, List<ExtendFieldProperty.ExtendPropertyInfo> propertyValues);




}
