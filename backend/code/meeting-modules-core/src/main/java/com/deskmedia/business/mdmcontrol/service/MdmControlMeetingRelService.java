package com.deskmedia.business.mdmcontrol.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.mdmcontrol.entity.MdmControlMeetingRel;

import java.util.List;
import java.util.Set;

public interface MdmControlMeetingRelService extends BaseService<MdmControlMeetingRel> {


    void saveMdmControlMeetingRel(String meetingId, Set<String> mdmCollectIds);

    void deleteMdmControlMeetingRel(String meetingId, Set<String> mdmCollectIds);


    void saveMdmControlActive(String meetingId, String collectId, Boolean active);


    void deleteByMeetingIds(Set<String> meetingIds);

    /**
     * 从会议模板中复制MDM配置到指定会议中
     */
    void saveMdmControlMeetingRelFromTemplate(String newMeetingId, String templateMeetingId);
}