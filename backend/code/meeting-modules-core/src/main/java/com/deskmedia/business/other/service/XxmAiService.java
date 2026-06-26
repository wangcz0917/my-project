package com.deskmedia.business.other.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.dto.XxmAiDTO;

public interface XxmAiService extends BaseService<Meeting> {

    /**
     * 席小媒方法
     * @param xxmAiDTO
     * @param roomNo
     * @return void
     * @author yezhendong
     * @date 2020/10/20
     */
    void xxmAiInitialize(XxmAiDTO xxmAiDTO, String roomNo);
}
