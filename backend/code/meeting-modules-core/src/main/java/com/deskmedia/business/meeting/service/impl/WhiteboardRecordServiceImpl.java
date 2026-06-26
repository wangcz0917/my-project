package com.deskmedia.business.meeting.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.meeting.entity.WhiteboardRecord;
import com.deskmedia.business.meeting.mapper.WhiteboardRecordMapper;
import com.deskmedia.business.meeting.service.WhiteboardRecordService;
import com.deskmedia.business.tenant.entity.Tenant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


@Service
public class WhiteboardRecordServiceImpl extends BaseServiceImpl<WhiteboardRecordMapper, WhiteboardRecord> implements WhiteboardRecordService {
    @Autowired
    private WhiteboardRecordMapper whiteboardRecordMapper;

    @Override
    public IPage<WhiteboardRecord> findPage(Integer pageNum, Integer pageSize, Map<String, Object> params) {
        IPage<WhiteboardRecord> page = new Page<>(pageNum, pageSize);
        return whiteboardRecordMapper.findPage(page, params);
    }

    @Override
    public List<WhiteboardRecord> findListByParams(Map<String, Object> params) {
        return this.findPage(0, -1, params).getRecords();
    }
}
