package com.deskmedia.business.meeting.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.dto.UserAttendInfoDTO;


import java.util.List;
import java.util.Map;

public interface MeetingStatisticsService {



    /**
     * Created with IntelliJ IDEA.
     * Description: 获取年月的会议部分信息和出席/缺席人数
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/04 16:16
     */
    List<Map<String,Object>> getMeetingInfoByMonth(String yearMonth);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据会议ID获取出席人/缺席人
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/04 16:16
     */
    Map<String,Object> getaAttendByMeetingID(String meetingID);

    /**
     * Created with IntelliJ IDEA.
     * Description: 按照条件，分页查询用户出席率
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/04 16:16
     */
    IPage<UserAttendInfoDTO> findPageByNoDept(Map<String, Object> params, int pageNo, int pageSize);

    /**
     * Created with IntelliJ IDEA.
     * Description: 按照条件，查询全部用户出席率
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/04 16:16
     */
    List<Map<String, Object>> findUserInfoByNoDept(Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据用户ID获取用户出席信息
     *
     * @return
     * @Author:huyl
     * @Date:2021/08/25 18:16
     */
    List<Map<String,Object>> getUserAttendInfoByUserId(Map<String, Object> condition);
}
