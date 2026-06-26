package com.deskmedia.business.notice.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.notice.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {


    List<Notice> findUserNoticeByMeetingIdandType(@Param("meetingId") String meetingId, @Param("type") Integer type);

    /**
     * 获取人员在当前会议下的通知集合
     *
     * @param meetingId
     * @param userId
     * @param topicId
     * @param noticeTypes
     * @return java.util.List<com.deskmedia.core.notice.entity.Notice>
     * @Author chenjiacheng
     * @Date 2019/7/8 15:05
     */
    IPage<Notice> findUserNoticeByMeetingId(IPage<Notice> page, @Param("userId") String userId, @Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("noticeTypes") Integer[] noticeTypes);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议通知
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:guoxiongxiong
     * @Date:2018/7/17 16:01
     */
    IPage<Notice> findListByParams(IPage<Notice> page, @Param("params") Map<String, Object> params);

    Integer findNoticeMaxSort(String meetingId);

    /**
     * Description: 批量删除会议通知
     *
     * @Author Lidx -> 2018/12/7 16:15
     */
    void delAll(Map<String, Object> param);

    Notice getLastMeetingNotice(Notice notice);


    /**
     * 获取指定通知的详细信息
     *
     * @param noticeId
     * @return com.deskmedia.core.notice.entity.Notice
     * @author chenjiacheng
     * @since 2020/6/29 17:24
     */
    Notice findClientNoticeDetailByNoticeId(String noticeId);


    /**
     * 分类读取通知
     *
     * @param userId
     * @param noticeTypes
     * @return void
     * @author chenjiacheng
     * @since 2020/7/3 15:21
     */
    void updateNoticeClassifyRead(@Param("userId") String userId, @Param("noticeTypes") List<Integer> noticeTypes);

    /**
     * 根据人员id查询微信通知信息集合
     *
     * @param userId
     * @return java.util.List<com.deskmedia.core.notice.entity.Notice>
     * @author yangaodi
     * @date 2021/12/30 10:21:17
     */
    IPage<Notice> wxFindNoticeListByUserId(IPage<Notice> page, @Param("userId") String userId);

    /**
     * 获取用户在指定会议下收到的全部通知
     *
     * @param userId
     * @param meetingIds
     * @return java.util.List<com.deskmedia.core.notice.entity.Notice>
     * @Author chenjiacheng
     * @Date 2019/7/11 18:23
     */
    List<Notice> findNoticesByUserIdMeetingIds(@Param("userId") String userId, @Param("meetingIds") List<String> meetingIds);

}
