package com.deskmedia.business.vote.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.vote.entity.VoteExclude;
import com.deskmedia.business.vote.mapper.VoteExcludeMapper;
import com.deskmedia.business.vote.service.VoteExcludeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class VoteExcludeServiceImpl extends BaseServiceImpl<VoteExcludeMapper, VoteExclude> implements VoteExcludeService {

    @Autowired
    private VoteExcludeMapper voteExcludeMapper;

    @Override
    public List<VoteExclude> findVoteExcludeByVoteIds(List<String> voteIds) {
        if (CollUtil.isEmpty(voteIds)) {
            return new ArrayList<>();
        }
        return voteExcludeMapper.findVoteExcludeByVoteIds(voteIds);
    }
}
