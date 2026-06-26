package com.deskmedia.business.vote.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteHistory;


import java.util.List;

public interface VoteHistoryService extends BaseService<VoteHistory> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取用户投票记录
     *
     * @param voteId
     * @param userId
     * @return java.util.List<com.deskmedia.core.vote.entity.VoteHistory>
     * @Author:chenjiacheng
     * @Date:2018/7/19 13:17
     */
    List<VoteHistory> findVoteHistoryByVoteIdAndUserId(String voteId, String userId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取某一项的投票总数
     *
     * @param voteId
     * @param itemId
     * @param askOffAndExcludeUserIds
     * @return java.lang.Long
     * @Author:chenjiacheng
     * @Date:2018/7/19 14:15
     */
    Integer findCountVoteHistoryByVoteIdAndItemId(String voteId, String itemId, List<String> askOffAndExcludeUserIds);


    /**
     * Created with IntelliJ IDEA.
     * Description: 用户投票
     *
     * @param userId
     * @param nodeId
     * @param vote
     * @param voteItemIds
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/7/20 16:13
     */
    void confirmVote(String userId, String nodeId, Vote vote, List<String> voteItemIds, List<Integer> itemScores, String commentContent);


    /**
     * 保存投票记录打分集合
     *
     * @param userId          人员id
     * @param nodeId      会议室终端id
     * @param vote            投票信息
     * @param voteHistoryList 投票分数集合
     * @return void
     * @author yangaodi
     * @date 2020/11/10
     */
    void saveVoteHistoryScoringList(String userId, String nodeId, Vote vote, List<VoteHistory> voteHistoryList);

    /**
     * 根据投票id获取投票结果的集合数据，柱状图数据与饼状图数据
     *
     * @param voteId 投票的id
     * @return com.alibaba.fastjson.JSONObject
     * @author yangaodi
     * @date 2020/11/10
     */
    JSONObject getViewResultsListByVoteId(String voteId);

    /**
     * 根据人员id与投票id集合查询存在的投票id集合
     *
     * @param voteIdList
     * @param userId
     * @return java.util.List<java.lang.Integer>
     * @author yangaodi
     * @date 2020/11/11
     */
    List<String> findExistVoteIdsByUserIdAndVoteIds(List<String> voteIdList, String userId);



    /**
     * 获取投票记录，不包括请假和不参与投票的人员
     *
     * @param voteId
     * @param askOffAndExcludeUserIds
     * @param pageSize
     * @param pageNo
     * @return
     */
    IPage<VoteHistory> findVoteHistoryListByVoteIdAndAskOffAndExcludeUserIds(String voteId, List<String> askOffAndExcludeUserIds, Integer pageNo, Integer pageSize);

}
