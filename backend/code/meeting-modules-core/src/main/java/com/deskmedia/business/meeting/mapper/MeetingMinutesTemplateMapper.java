package com.deskmedia.business.meeting.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingMinutesTemplate;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * (TblMeetingMinutesTemplate)表数据库访问层
 *
 * @author chenjh
 * @since 2024-12-09 11:02:56
 */
@Repository
public interface MeetingMinutesTemplateMapper extends BaseMapper<MeetingMinutesTemplate> {
    void updateTemlat4Default();

    IPage<MeetingMinutesTemplate> getMinutesTemplateByName(IPage<MeetingMinutesTemplate> page, @Param("name") String name, @Param("uploadUrl") String uploadUrl);
}

