package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.ExtendFieldValue;

import java.util.List;

public interface ExtendFieldValueService extends BaseService<ExtendFieldValue> {


    List<ExtendFieldValue> findExtendFieldValueListByPropertyIds(List<String> propertyIds);




    /**
     * 获取业务表指定的拓展属性值
     * @param businessIds
     * @param propertyIds
     * @return
     */
    List<ExtendFieldValue> findExtendFieldValueListByBusinessIdsAndPropertyIds(List<String> businessIds, List<String> propertyIds);

    /**
     * 获取业务表指定的拓展属性值
     * @param businessId
     * @param propertyIds
     * @return
     */
    List<ExtendFieldValue> findExtendFieldValueListByBusinessIdAndPropertyIds(String businessId, List<String> propertyIds);


    void saveExtendFieldValueList(List<ExtendFieldValue> extendFieldValueList);


    /**
     *
     * 功能描述: 根据会议编号删除议题类型属性值
     *
     * @param:  topicId
     * @return:
     * @auther: huangqiang
     * @date:  2018/12/11
     */
    void delTPValueByTopicId(String topicId);

    void copyExtendField(String sourceBusinessId, String targetBusinessId);

    void deleteExtendFieldValueByBusinessIds(List<String> businessIds);
}
