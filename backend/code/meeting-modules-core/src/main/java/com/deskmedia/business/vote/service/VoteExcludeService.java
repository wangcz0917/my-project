package com.deskmedia.business.vote.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.vote.entity.VoteExclude;

import java.util.List;

public interface VoteExcludeService extends BaseService<VoteExclude> {

    List<VoteExclude> findVoteExcludeByVoteIds(List<String> voteIds);
}
