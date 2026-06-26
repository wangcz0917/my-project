package com.deskmedia.business.vote.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteHistory;
import com.deskmedia.business.vote.entity.VoteItem;
import com.deskmedia.business.vote.mapper.VoteItemMapper;
import com.deskmedia.business.vote.service.VoteHistoryService;
import com.deskmedia.business.vote.service.VoteItemService;
import com.deskmedia.enumer.VoteDoneType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class VoteItemServiceImpl extends BaseServiceImpl<VoteItemMapper, VoteItem> implements VoteItemService {

    @Autowired
    private VoteItemMapper voteItemMapper;


    @Override
    public VoteItem findDefaultItem(String voteId) {
        return voteItemMapper.findDefaultItem(voteId);
    }

    @Override
    public List<VoteItem> findVoteItemByVoteId(String voteId) {
        return voteItemMapper.findVoteItemByVoteId(voteId);
    }

    @Override
    public List<Map<String, Object>> findVoteItemHistoryByVoteId(String voteId, List<String> askOffAndExcludeUserIds) {
        return voteItemMapper.findVoteItemHistoryByVoteId(voteId, askOffAndExcludeUserIds);
    }


    @Override
    public List<VoteItem> findVoteItemListByVoteId(String voteId) {
        return voteItemMapper.findVoteItemListByVoteId(voteId);
    }

    @Override
    public List<VoteItem> findVoteItemByVoteIds(List<String> voteIds) {
        if (CollUtil.isEmpty(voteIds)) {
            return new ArrayList<>();
        }
        return voteItemMapper.findVoteItemByVoteIds(voteIds);
    }


}
