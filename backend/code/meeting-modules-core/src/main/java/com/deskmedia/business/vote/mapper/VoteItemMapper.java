package com.deskmedia.business.vote.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.vote.entity.VoteItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface VoteItemMapper extends BaseMapper<VoteItem> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取默认投票项
     *
     * @param voteId
     * @return com.deskmedia.core.vote.entity.VoteItem
     * @Author:chenjiacheng
     * @Date:2018/8/7 10:31
     */
    VoteItem findDefaultItem(String voteId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取投票结果统计
     *
     * @param voteId
     * @return com.deskmedia.core.vote.entity.VoteItem
     * @Author:guoxiongxiong
     * @Date:2018/8/7 10:31
     */
    List<Map<String, Object>> findVoteItemHistoryByVoteId(@Param("voteId") String voteId, @Param("askOffAndExcludeUserIds") List<String> askOffAndExcludeUserIds);

    /**
     * 6.10.2.获取投票项信息（包含得票数）
     *
     * @param voteId 投票id
     * @return com.deskmedia.core.vote.entity.VoteItem
     * @Author chenjiacheng
     * @Date 2019/7/8 10:51
     */
    List<VoteItem> findVoteItemByVoteId(String voteId);

    /**
     * 删除投票项
     *
     * @param voteParam
     * @return void
     * @author yezhendong
     * @date 2020/12/24
     */
    void delAll(Map<String, Object> voteParam);

    /**
     * 根据投票的id获取投票项集合信息
     *
     * @param voteId
     * @return java.util.List<com.deskmedia.core.vote.entity.VoteItem>
     * @author yangaodi
     * @date 2020/11/10
     */
    List<VoteItem> findVoteItemListByVoteId(String voteId);

    List<VoteItem> findVoteItemByVoteIds(@Param("voteIds") List<String> voteIds);
}
