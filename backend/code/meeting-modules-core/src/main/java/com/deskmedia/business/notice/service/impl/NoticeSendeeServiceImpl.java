package com.deskmedia.business.notice.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.business.notice.entity.NoticeSendee;
import com.deskmedia.business.notice.mapper.NoticeSendeeMapper;
import com.deskmedia.business.notice.service.NoticeSendeeService;


import com.deskmedia.business.notice.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoticeSendeeServiceImpl extends BaseServiceImpl<NoticeSendeeMapper, NoticeSendee> implements NoticeSendeeService {


    @Autowired
    private NoticeSendeeMapper noticeSendeeMapper;
    @Autowired
    private NoticeService noticeService;


    @Override
    public NoticeSendee getOneByUserAndNotice(String userId, String noticeId) {
        return noticeSendeeMapper.getOneByUserAndNotice(userId, noticeId);
    }

    @Override
    public void updateReadNotice(String meetingId, String userId) {
        List<Notice> noticeList = null;
        //获取用户在该会议是下的未读通知
        if(BaseEntity.validPrimaryKey(meetingId)){
            noticeList = noticeService.lambdaQuery().eq(Notice::getMeetingId, meetingId).list();
        }

        LambdaUpdateChainWrapper<NoticeSendee> updateChainWrapper = super.lambdaUpdate().set(NoticeSendee::getIsRead, true);
        if(CollUtil.isNotEmpty(noticeList)){
            updateChainWrapper.in(NoticeSendee::getNoticeId, noticeList.stream().map(BaseEntity::getPkid).collect(Collectors.toList()));
        }
        updateChainWrapper.eq(NoticeSendee::getReceiverId, userId).update();
    }

    @Override
    public IPage<NoticeSendee> getNoticeSendeeIPageByNoticeId(String noticeId, Integer pageNum, Integer pageSize) {
        IPage<NoticeSendee> page = new Page<>(pageNum, pageSize);
        return noticeSendeeMapper.getNoticeSendeeByNoticeId(page, noticeId);
    }

    @Override
    public void updateReadByNoticeIds(String userId, List<String> noticeIds) {
        noticeSendeeMapper.updateReadByNoticeId(userId, noticeIds);
    }

    @Override
    public Integer findUserUnreadCount(String userId, String meetingId, String topicId, Integer[] noticeTypes) {
        return noticeSendeeMapper.findUserUnreadCount(userId, meetingId, topicId, noticeTypes);
    }
}
