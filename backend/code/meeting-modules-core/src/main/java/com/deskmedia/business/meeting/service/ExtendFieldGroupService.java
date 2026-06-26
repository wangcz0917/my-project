package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;

import java.util.List;
import java.util.Map;

public interface ExtendFieldGroupService extends BaseService<ExtendFieldGroup> {


    List<ExtendFieldGroup> findListByParams(Map<String, Object> params);

    List<ExtendFieldGroup> findExtendFieldGroupByGroupIds(List<String> groupIds);


    void deleteExtendFieldGroup(List<ExtendFieldGroup> extendFieldGroups);



    void saveExtendFieldGroup(ExtendFieldGroup extendFieldGroup);


    /**
     * 获取会议模板使用的指定类型的拓展信息分组
     * @param relationId
     * @return
     */
    ExtendFieldGroup findExtendFieldGroupByRelationId(String relationId);


    /**
     * 获取会议模板使用的指定类型的拓展信息分组
     * @param relationIds
     * @return
     */
    List<ExtendFieldGroup> findExtendFieldGroupByRelationIds(List<String> relationIds);

}
