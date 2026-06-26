package com.deskmedia.business.notice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.notice.entity.NoticeSendee;


import java.util.List;

public interface NoticeSendeeService extends BaseService<NoticeSendee> {



    /**
     * Created with IntelliJ IDEA.
     * Description: 根据通知与人员获取人员通知是否已读
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/29 9:33
     */
    NoticeSendee getOneByUserAndNotice(String userId, String noticeId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 将用户在该会议下的通知改为已读
     * @Author:chenjiacheng
     * @Date:2018/12/29 16:23
     * @return
     */
    void updateReadNotice(String meetingId, String userId);


    /**
     * 分页查询通知信息列表
     * @param noticeId
     * @return com.github.pagehelper.IPage<com.deskmedia.core.notice.entity.NoticeSendee>
     * @author yezhendong
     * @date 2019-07-18
     */
    IPage<NoticeSendee> getNoticeSendeeIPageByNoticeId(String noticeId, Integer pageNum, Integer pageSize);

    /**
     * 将用户接收到的指定通知改为已读
     * @Author chenjiacheng
     * @Date 2019/7/8 15:36
     * @param userId
     * @param noticeIds
     * @return void
     */
    void updateReadByNoticeIds(String userId, List<String> noticeIds);


    Integer findUserUnreadCount(String userId, String meetingId, String topicId, Integer[] noticeTypes);

}
