package com.deskmedia.business.notice.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.notice.entity.NoticeSendee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface NoticeSendeeMapper extends BaseMapper<NoticeSendee> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据通知与人员获取人员通知是否已读
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/29 9:33
     */
    public NoticeSendee getOneByUserAndNotice(@Param("userId") String userId, @Param("noticeId") String noticeId);

    /**
     * Description: 批量删除会议通知人员
     * @Author Lidx -> 2018/12/7 16:22
     */
    void delAll(Map<String,Object> param);

    /**
     * Description: 通过人员id批量删除会议通知人员
     *
     * @Author Lidx -> 2018/12/7 13:14
     */
    void delUserIdAll(Map<String, Object> param);



    /**
     * 删除通知时删除通知接收者中的数据
     * @param noticeId
     * @return void
     * @author yezhendong
     * @date 2019-03-28
     */
    void deleteByNoticeId(Object noticeId);

    /**
     * 根据noticeId查找通知信息
     * @param noticeId
     * @return java.util.List<com.deskmedia.core.notice.entity.NoticeSendee>
     * @author yezhendong
     * @date 2019-07-18
     */
    IPage<NoticeSendee> getNoticeSendeeByNoticeId(IPage<NoticeSendee> page, @Param("noticeId") String noticeId);

    /**
     * 将用户接收到的指定通知改为已读
     * @Author chenjiacheng
     * @Date 2019/7/8 15:36
     * @param userId
     * @param noticeIds
     * @return void
     */
    void updateReadByNoticeId(@Param("userId") String userId, @Param("noticeIds") List<String> noticeIds);


    Integer findUserUnreadCount(@Param("userId") String userId, @Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("noticeTypes") Integer[] noticeTypes);
}
