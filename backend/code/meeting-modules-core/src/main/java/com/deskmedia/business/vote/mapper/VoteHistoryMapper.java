package com.deskmedia.business.vote.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.vote.entity.VoteHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface VoteHistoryMapper extends BaseMapper<VoteHistory> {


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
    List<VoteHistory> findVoteHistoryByVoteIdAndUserId(@Param(value = "voteId") String voteId, @Param(value = "userId") String userId);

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
    Integer findCountVoteHistoryByVoteIdAndItemId(@Param(value = "voteId") String voteId, @Param(value = "itemId") String itemId, @Param("askOffAndExcludeUserIds") List<String> askOffAndExcludeUserIds);


    /**
     * Description: 通过人员id批量删除会议投票记录
     *
     * @Author Lidx -> 2018/12/7 13:14
     */
    void delUserIdAll(Map<String, Object> param);

    /**
     * 根据投票的id与项目id获取投票记录集合信息
     *
     * @param voteId
     * @param itemId
     * @return java.util.List<com.deskmedia.core.vote.entity.VoteHistory>
     * @author yangaodi
     * @date 2020/11/10
     */
    List<VoteHistory> findVoteHistoryListByVoteId(@Param(value = "voteId") String voteId, @Param(value = "itemId") String itemId);

    /**
     * 根据人员id与投票id集合查询存在的投票id集合
     *
     * @param voteIdList
     * @param userId
     * @return java.util.List<java.lang.Integer>
     * @author yangaodi
     * @date 2020/11/11
     */
    List<String> findExistVoteIdsByUserIdAndVoteIds(@Param("voteIdList") List<String> voteIdList, @Param(value = "userId") String userId);

    /**
     * 获取投票记录，不包括请假和不参与投票的人
     *
     * @param voteId
     * @param askOffAndExcludeUserIds
     * @return
     */
    IPage<VoteHistory> findVoteHistoryListByVoteIdAndAskOffAndExcludeUserIds(IPage<VoteHistory> page, @Param("voteId") String voteId, @Param("askOffAndExcludeUserIds") List<String> askOffAndExcludeUserIds);

}
