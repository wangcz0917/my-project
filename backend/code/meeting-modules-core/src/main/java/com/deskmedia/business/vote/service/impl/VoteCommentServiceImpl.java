package com.deskmedia.business.vote.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.vote.entity.VoteComment;
import com.deskmedia.business.vote.mapper.VoteCommentMapper;
import com.deskmedia.business.vote.service.VoteCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VoteCommentServiceImpl extends BaseServiceImpl<VoteCommentMapper, VoteComment> implements VoteCommentService {

    @Autowired
    private VoteCommentMapper voteCommentMapper;

}
