package com.deskmedia.business.vote.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.vote.entity.Vote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface VoteMapper extends BaseMapper<Vote> {

    /**
     * 根据参数获取投票列表
     * @param params
     * @return java.util.List<com.deskmedia.business.vote.entity.Vote>
     * @author chenjc
     * @date 26/6/2024 11:38
     */
    List<Vote> findListByParams(@Param("params") Map<String, Object> params);

    IPage<Vote> findPageByParams(IPage<Vote> page, @Param("params") Map<String, Object> params);


    Integer findVoteMaxSort(String meetingId);

    /**
     * Description: 批量删除会议投票
     *
     * @Author Lidx -> 2018/12/7 13:06
     */
    void delAll(Map<String, Object> param);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取全部投票未投人员昵称，并且是当前议题下，除去未入座的人员信息
     *
     * @Author:chenjiacheng
     * @Date:2019/2/16 17:35
     */
    List<String> findNotVoteNicknameList(@Param(value = "meetingId") String meetingId, @Param(value = "voteId") String voteId, @Param(value = "topicId") String topicId, @Param("excludeUserIds") List<String> excludeUserIds);

    /**
     * 根据会议id集合获取投票列表
     *
     * @param meetingIds
     * @return java.util.List<com.deskmedia.core.vote.entity.Vote>
     * @Author chenjiacheng
     * @Date 2019/7/11 14:02
     */
    List<Vote> findVotesByMeetingIds(@Param("meetingIds") List<String> meetingIds);

    /**
     * 投票排序
     *
     * @param param
     * @return void
     * @author yezhendong
     * @date 2019/9/27
     */
    void updateSortList(Map<String, Object> param);

}
