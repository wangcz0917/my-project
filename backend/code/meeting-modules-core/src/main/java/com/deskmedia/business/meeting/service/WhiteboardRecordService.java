package com.deskmedia.business.meeting.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.CommentImage;
import com.deskmedia.business.meeting.entity.WhiteboardRecord;

import java.util.List;
import java.util.Map;

public interface WhiteboardRecordService extends BaseService<WhiteboardRecord> {


    IPage<WhiteboardRecord> findPage(Integer pageNum, Integer pageSize, Map<String, Object> params);

    List<WhiteboardRecord> findListByParams(Map<String, Object> params);
}
