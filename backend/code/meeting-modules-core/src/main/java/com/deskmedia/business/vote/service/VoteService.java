package com.deskmedia.business.vote.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.vote.entity.Vote;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface VoteService extends BaseService<Vote> {


    /**
     * 根据参数获取投票列表
     *
     * @param params
     * @return java.util.List<com.deskmedia.business.vote.entity.Vote>
     * @author chenjc
     * @date 26/6/2024 11:38
     */
    List<Vote> findListByParams(Map<String, Object> params);

    IPage<Vote> findPageByParams(IPage<Vote> page, Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改投票状态，插入投票记录
     *
     * @param voteId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/7/20 15:15
     */
    void changeStatus(String voteId, Integer voteStatus);

    void updateTotalNum(String meetingId, String voteId);

    /**
     * 根据当前进行的议题 更新总票数，并且更新投票状态，插入投票记录
     *
     * @param voteId
     * @param voteStatus
     * @param topicId
     * @param meetingId
     * @return void
     * @author yhb
     * @date 2019/3/6
     */
    void updateTotalNumAndChangeStatus(String voteId, Integer voteStatus, String topicId, String meetingId);

    Vote findApiByVoteId(String voteId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除投票
     *
     * @param ids
     * @return void
     * @Author:guoxiongxiong
     * @Date:2018/8/28 18:51
     */
    void deleteByIds(Set<String> ids);

    /**
     * Created with IntelliJ IDEA.
     * Description: 添加投票
     *
     * @param vote
     * @param user
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/4 13:16
     */
    void saveVote(Vote vote, User user);

    /**
     * Created with IntelliJ IDEA.
     * Description: 将模板会议下的投票复制到新会议下
     *
     * @param tempMeetingId
     * @param newMeetingId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/5 10:54
     */
    void copyVoteInfo(String tempMeetingId, String newMeetingId, String tempTopicId, String newTopicId);

    Integer findVoteMaxSort(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改投票项
     *
     * @Author:chenjiacheng
     * @Date:2018/11/23 9:43
     */
    void editVoteItem(Vote vote);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取全部投票未投人员昵称，并且是当前议题下，除去未入座的人员信息
     *
     * @Author:chenjiacheng
     * @Date:2019/2/16 17:35
     */
    List<String> findNotVoteNicknameList(String meetingId, String voteId, String topicId, List<String> excludeUserIds);


    /**
     * 根据会议id集合获取投票列表
     *
     * @param meetingIds
     * @return java.util.List<com.deskmedia.core.vote.entity.Vote>
     * @Author chenjiacheng
     * @Date 2019/7/11 14:02
     */
    List<Vote> findVotesByMeetingIds(List<String> meetingIds);

    /**
     * 定时投票并发送websocket
     *
     * @param vote
     * @param topicId
     * @param meetingId
     * @return void
     * @author yezhendong
     * @date 2019/8/29
     */
    void voteTiming(Vote vote, String topicId, String meetingId);

    /**
     * 移除map中的定时投票
     *
     * @param meetingId
     * @return void
     * @author yezhendong
     * @date 2019/9/23
     */
    void cancelVoteTiming(String meetingId);

    /**
     * 投票排序
     *
     * @param params
     * @return void
     * @author yezhendong
     * @date 2019/9/27
     */
    void updateSortList(JSONObject params);

    ByteArrayOutputStream exportExcel(Vote vote);


}
