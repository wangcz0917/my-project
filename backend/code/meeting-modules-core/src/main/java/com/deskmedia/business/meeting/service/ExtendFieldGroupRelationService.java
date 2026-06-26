package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.ExtendFieldGroupRelation;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;

import java.util.List;
import java.util.Map;

public interface ExtendFieldGroupRelationService extends BaseService<ExtendFieldGroupRelation> {

    List<ExtendFieldGroupRelation> findListByParams(Map<String, Object> params);

    void saveExtendFieldGroupRelation(List<ExtendFieldGroupRelation> extendFieldGroupRelations);

    /**
     * 删除拓展字段使用关联，并删除使用的拓展字段属性值
     * @param relationIds
     * @return void
     * @author chenjc
     * @date 2024/1/16 17:14
     */
    void deleteExtendFieldGroupByRelationIds(List<String> relationIds);
    void saveMeetingExtendFieldGroupRelation(Meeting meeting);

    void saveTopicExtendFieldGroupRelation(MeetingTopic topic);



}
