package com.deskmedia.business.meeting.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.dto.UserAttendInfoDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface MeetingStatisticsMapper {


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取某一年的会议数量
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/04 16:16
     */
    List<Map<String, Object>> getMeetingStatisticsByYear(@Param("dateyear") String dateyear);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取某一年的会议数量
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/04 16:16
     */
    Map<String, Object> getMeetingAttendByMonth(@Param("datatime") String datatime, @Param("month") String month);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取某一年的会议信息
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年3月22日17:05:39
     */
    List<Meeting> getMeetingListByMonth(@Param("datatime") String datatime, @Param("month") String month);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据年月获取全部会议的部分信息
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/04 16:16
     */
    List<Map<String, Object>> getMeetingByYearAndMonth(@Param("yearMonth") String yearMonth);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据会议ID，查询会议下的出席人
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/04 16:16
     */
    List<String> getAttendUserByMeetingID(@Param("meetingID") String meetingID);

    // Description: 根据会议ID，查询会议下的缺席人
    List<String> getAbsentUserByMeetingID(@Param("meetingID") String meetingID);

    // Description: 根据会议ID，查询会议下的会议室名和会议时间
    Map<String, Object> getNameAndTimeByMeetingID(@Param("meetingID") String meetingID);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据一些参数查询用户信息及出席率
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/25 16:16
     */
    List<UserAttendInfoDTO> selectUserAttendByDept(Map<String, Object> params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据用户ID获取该用户的出席信息
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/25 18:16
     */
    List<Map<String, Object>> getUserAttendInfoByUserId(Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据一些参数查询用户信息
     *
     * @return
     * @Author:zhouxiong
     * @Date:2021/08/25 16:16
     */
    IPage<UserAttendInfoDTO> selectUserByDept(IPage<UserAttendInfoDTO> page, Map<String, Object> params);
}
