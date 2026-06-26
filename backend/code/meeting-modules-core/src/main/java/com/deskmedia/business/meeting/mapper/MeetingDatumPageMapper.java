package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingDatumPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface MeetingDatumPageMapper extends BaseMapper<MeetingDatumPage> {




    /**
     *  通过文件id 按照页码排序查找所有切页
     * @param meetingDatumId
     * @return java.util.List<com.deskmedia.core.meeting.entity.DatumPage>
     * @author yhb
     * @date 2019/2/27 0027
     */
    List<MeetingDatumPage>  getDatumPageOrderByPageNumber(String meetingDatumId);

}
