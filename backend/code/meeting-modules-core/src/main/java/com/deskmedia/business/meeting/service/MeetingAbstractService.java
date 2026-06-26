package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingAbstract;

public interface MeetingAbstractService extends BaseService<MeetingAbstract> {

    void getMeetingAbstract(String meetingId,String tenantId);

}
