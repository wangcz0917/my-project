package com.deskmedia.business.vote.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteItem;

import java.io.OutputStream;
import java.util.List;
import java.util.Map;

public interface VoteItemService extends BaseService<VoteItem> {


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
     * 获取投票项信息（包含得票数）
     * @Author chenjiacheng
     * @Date 2019/7/8 10:51
     * @param voteId 投票id
     * @return com.deskmedia.core.vote.entity.VoteItem
     */
    List<VoteItem> findVoteItemByVoteId(String voteId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取投票项列表
     *
     * @param voteId
     * @param askOffAndExcludeUserIds
     * @return com.deskmedia.core.vote.entity.VoteItem
     * @Author:chenjiacheng
     * @Date:2018/8/7 10:31
     */
    List<Map<String, Object>> findVoteItemHistoryByVoteId(String voteId, List<String> askOffAndExcludeUserIds);

    /**
     * 根据投票的id获取投票项集合信息
     * @param voteId
     * @return java.util.List<com.deskmedia.core.vote.entity.VoteItem>
     * @author yangaodi
     * @date 2020/11/10
     */
    List<VoteItem> findVoteItemListByVoteId(String voteId);

    List<VoteItem> findVoteItemByVoteIds(List<String> voteIds);


}
