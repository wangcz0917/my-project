package com.deskmedia.business.vote.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.vote.entity.VoteExclude;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface VoteExcludeMapper extends BaseMapper<VoteExclude> {

    List<VoteExclude> findVoteExcludeByVoteIds(@Param("voteIds") List<String> voteIds);
}
