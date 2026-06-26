package com.deskmedia.business.vote.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.vote.entity.VoteComment;
import com.deskmedia.business.vote.entity.VoteExclude;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoteCommentMapper extends BaseMapper<VoteComment> {

}
