package com.deskmedia.business.meeting.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.dto.MeetingTopicDTO;
import com.deskmedia.enumer.MeetingTopicStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface MeetingTopicMapper extends BaseMapper<MeetingTopic> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取正在进行的议题
     *
     * @param meetingId
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @Author:chenjiacheng
     * @Date:2018/7/17 16:04
     */
    MeetingTopic findProceedTmeetingtopic(String meetingId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议下全部议题
     *
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @Author:chenjiacheng
     * @Date:2018/7/17 16:04
     */
    List<MeetingTopic> findApiMeetingTopicByMeetingId(String meetingId);

    /**
     * 根据会议id查询所有议题集合以序号、id排序
     *
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingTopic>
     * @author yangaodi
     * @date 2022/4/2 17:22:46
     */
    List<MeetingTopic> findMeetingTopicSortByMeetingId(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议下全部议题
     *
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @Author:chenjiacheng
     * @Date:2018/7/17 16:04
     */
    List<MeetingTopic> findAllMeetingTopicByMeetingId(String meetingId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取会议下全部议题
     *
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @Author:chenjiacheng
     * @Date:2018/7/17 16:04
     */
    List<MeetingTopic> findMeetingTopicByParams(IPage<MeetingTopic> page, @Param("params") MeetingTopicDTO params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 将原会议议题状态全部改为指状态
     *
     * @param oldStatus
     * @param newStatus
     * @return
     * @Author:chenjiacheng
     * @Date:2018/10/31 16:41
     */
    void updateMeetingTopicAllStatus(@Param("oldStatus") Integer oldStatus, @Param("newStatus") Integer newStatus, @Param("meetingId") String meetingId);


    Integer findMeetingTopicMaxSort(String meetingId);

    /**
     * Description: 拖动后修改sort
     *
     * @param param
     * @Author Lidx -> 2018/12/5 11:38
     */
    void updateSortList(Map<String, Object> param);


    /**
     * 通过会议编号查找所有话题 按照排序号和主键排序
     *
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingTopic>
     * @author yhb
     * @date 2019/3/4
     */
    List<MeetingTopic> getSortedMeetingTopicsByMeetingId(String meetingId);


    /**
     * 该会议下所有议题状态修改为正常
     *
     * @param meetingId
     * @return void
     * @author yezhendong
     * @date 2019-06-21
     */
    void changeToRegular(String meetingId);

    /**
     * 根据会议和议题ID获取议题
     *
     * @param meetingId
     * @param topicIdList
     * @return
     */
    List<MeetingTopic> findMeetingTopicByMeetingIdAndTopicIdList(@Param("meetingId") String meetingId, @Param("topicIdList") List<String> topicIdList);

    /**
     * 获取会议下全部议题
     *
     * @param taskTopicId
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @author zhouxiong
     * @since 2022年2月18日09:17:37
     */
    List<MeetingTopic> findMeetingTopicBytaskTopicId(@Param("taskTopicId") String taskTopicId);


    List<MeetingTopic> findMeetingTopicByIds(@Param("topicIds") List<String> topicIds);


    void updateMeetingTopicStatusByIds(@Param("meetingTopicIds") List<String> meetingTopicIds, @Param("status") MeetingTopicStatus status);

    /**
     * 获取会议室管理员管理的议题
     *
     * @param topicIds
     * @param userId
     * @return
     */
    List<MeetingTopic> getRoomManagerTopicList(@Param("topicIds") Set<String> topicIds, @Param("userId") String userId);

    List<MeetingTopic> getUserAttendTopicList(@Param("topicIds") Set<String> topicIds, @Param("userId") String userId);
}
