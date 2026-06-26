package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingDatumUserAccessLimit;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface MeetingDatumUserAccesstLimitMapper extends BaseMapper<MeetingDatumUserAccessLimit> {



    /**
     * 功能描述: 查询该资料获取访问权限人员
     * @param:
     * @return:
     * @auther:
     * @date:
     */
    List<String> findDatumUserAccesstLimitByDatumId(@Param("datumId") String datumId);

    /**
     * 获取资料权限id
     * @param userId
     * @param meetingDatumIdList
     * @return java.util.Map<java.lang.Long,com.deskmedia.core.entity.DatumUserAccesstLimit>
     * @author yezhendong
     * @date 2020/11/11
     */
    @MapKey("meetingDatumId")
    Map<String, MeetingDatumUserAccessLimit> findDatumUserAccesstLimitMapByDatumIdList(@Param("meetingDatumIdList") List<String> meetingDatumIdList, @Param("userId") String userId);


}
