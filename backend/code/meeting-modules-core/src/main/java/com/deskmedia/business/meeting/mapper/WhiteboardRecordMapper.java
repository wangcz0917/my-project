package com.deskmedia.business.meeting.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.CommentImage;
import com.deskmedia.business.meeting.entity.WhiteboardRecord;
import com.deskmedia.business.tenant.entity.Tenant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface WhiteboardRecordMapper extends BaseMapper<WhiteboardRecord> {

    IPage<WhiteboardRecord> findPage(IPage<WhiteboardRecord> page, @Param("params") Map<String, Object> params);

}
