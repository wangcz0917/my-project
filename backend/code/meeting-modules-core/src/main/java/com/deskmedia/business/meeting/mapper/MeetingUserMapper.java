package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface MeetingUserMapper extends BaseMapper<MeetingUser> {


    List<MeetingUser> findListByParams(@Param("params") Map<String, Object> params);



    /**
     * 通过人员Id批量删除会议人员关系
     * @param param
     * @return void
     * @author yhb
     * @date 2019/3/27
     */
    void deleteUserIdAll(Map<String, Object> param);

    /**
     * 根据密级重新筛选人员
     * @param meetingId
     * @param encryptLevel
     * @return void
     * @author yezhendong
     * @date 2019/11/19
     */
    void deleteUsersWithEncrypt(@Param("meetingId") String meetingId, @Param("encryptLevel") Integer encryptLevel);


    void deleteMeetingRelatedUsers(@Param("meetingId") String meetingId, @Param("userIds") List<String> userIds);

}
