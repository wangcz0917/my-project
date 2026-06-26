package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface TopicUserMapper extends BaseMapper<TopicUser> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据条件获取参会人员列表
     *
     * @param meetingId 可能为空
     * @param topicId   可能为空
     * @param userId    可能为空
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @Author:chenjiacheng
     * @Date:2018/7/17 13:32
     */
    List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndUserId(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("userId") String userId);

    /**
     * 根据条件获取参会人员列表
     *
     * @param meetingId
     * @param topicId
     * @param userIds
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @author yezhendong
     * @date 2019-07-05
     */
    List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndUserIds(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("userIds") List<String> userIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取终端参会人员
     *
     * @param meetingId
     * @param topicId
     * @param nodeId
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @Author:chenjiacheng
     * @Date:2018/7/17 13:32
     */
    TopicUser findApiNodeJoinUserInfo(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("nodeId") String nodeId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取参会人员 仅包含和昵称
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2018/11/7 17:39
     */
    List<Map<String, Object>> findTopicUserMapInfoList(@Param("topicId") String topicId, @Param("showNameIs") boolean showNameIs);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据会议ID获取参会人员 根据用户ID分组
     *
     * @Author:chenjiacheng
     * @Date:2018/11/19 19:51
     */
    List<TopicUser> findTopicUserListByMeetingId(String meetingId);

    /**
     * 移除终端上的参会人员
     *
     * @param meetingId
     * @param topicId
     * @param nodeId
     * @return void
     * @Author chenjiacheng
     * @Date 2019/9/5 11:51
     */
    void updateNodeLeave(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("nodeId") String nodeId);


    /**
     * Description: 通过会议Id批量删除参会人员
     *
     * @Author Lidx -> 2018/12/7 14:43
     */
    void delAll(Map<String, Object> param);

    /**
     * Description: 通过人员Id批量删除参会人员
     *
     * @Author Lidx -> 2018/12/7 14:43
     */
    void delUserIdAll(Map<String, Object> param);

    /**
     * 功能描述: 根据会议编号和用户id集合获取 topicUser表主键集合
     *
     * @param: meetingId 会议编号
     * @param: uesrIds 用户编号集合
     * @return: topicUserId 主键集合
     * @auther: huangqiang
     * @date:
     */
    List<String> findTopicUserByMeetingIdAndUsersId(@Param("meetingId") String meetingId, @Param("userIds") String userIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 统计参会人员数量
     *
     * @Author:chenjiacheng
     * @Date:2018/12/26 15:04
     */
    Long findCountJoinMeetingUser(@Param("meetingId") String meetingId, @Param("topicId") String topicId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取参会人员签到情况（忽略议题）
     *
     * @Author:chenjiacheng
     * @Date:2019/2/16 11:18
     */
    List<Map<String, Object>> findJoinUserSignListByMeetingId(@Param("meetingId") String meetingId);

    /**
     * 通过会议编号 查找用户编号（去重）
     *
     * @param meetingId
     * @return java.util.List<java.lang.Long>
     * @author yhb
     * @date 2019/3/4
     */
    List<String> getTopicUserIdsDistinctByMeetingId(String meetingId);

    /**
     * Description: 根据会议Id（meetingId）、用户Id(userId)、终端Id(nodeId)得到议题人员list
     *
     * @param meetingId 会议Id（meetingId）
     * @param userId    用户Id(userId)
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @Author: yangaodi
     * @Date: 2019年3月5日 14点30分
     */
    List<TopicUser> getTopicUserList(@Param("meetingId") String meetingId, @Param("userId") String userId);

    /**
     * 根据会议id、当前议题id、切换的议题id判断议题中人员位置是否移动了 true:没有移动，false:移动了
     *
     * @param meetingId       会议id
     * @param currentTopicId  当前的议题id
     * @param handoverTopicId 切换的议题id
     * @param userId          用户id
     * @return java.lang.String
     * @author YangAoDi
     * @date 2019/7/9 11:57
     */
    boolean getWhetherTheMobile(@Param("meetingId") String meetingId, @Param("currentTopicId") String currentTopicId, @Param("handoverTopicId") String handoverTopicId, @Param("userId") String userId);

    /**
     * 根据会议id、当前议题id、切换的议题id判断议题中人员角色是否修改了 true:没有修改，false:修改了
     *
     * @param meetingId
     * @param currentTopicId
     * @param handoverTopicId
     * @param userId
     * @return java.lang.Boolean
     * @author yezhendong
     * @date 2019/9/23
     */
    Boolean getIsChangeRole(@Param("meetingId") String meetingId, @Param("currentTopicId") String currentTopicId, @Param("handoverTopicId") String handoverTopicId, @Param("userId") String userId);


    /**
     * 会议结束时将该会议室人员状态重置
     *
     * @param meetingId
     */
    void resetSignStatus(String meetingId);

    /**
     * 根据会议id、议题id、主持人的字段标识查询当前会议议题中是否有主持人
     *
     * @param meetingId
     * @param topicId
     * @param compereEntity
     * @return int
     * @author YangAoDi
     * @date 2019/6/26 18:29
     */
    int getIsThereAModerator(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("compereEntity") String compereEntity);

    /**
     * 获得上个议题已签到的人员id列表
     *
     * @param meetingId
     * @param topicId
     * @return java.util.List<java.lang.Long>
     * @author yezhendong
     * @date 2019-07-05
     */
    List<String> getSignedUserIdsByMeetignIdAndTopicId(@Param("meetingId") String meetingId, @Param("topicId") String topicId);

    /**
     * 更新议题签到信息
     *
     * @param meetingId
     * @param topicId
     * @return java.util.List<java.lang.Long>
     * @author yezhendong
     * @date 2019-07-05
     */
    void updateSignedUsers(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("userIds") List<String> userIds);


    /**
     * 通过议题和会议查询主持人的议员编号集合
     *
     * @param meetingId
     * @param topicId
     * @return java.util.List<java.lang.Integer>
     * @author yhb
     * @date 2019/8/28
     */
    List<String> getHostTopicUserIds(@Param("meetingId") String meetingId, @Param("topicId") String topicId);



    /**
     * 呼叫根据会议id和用户id获取参会人员id
     *
     * @param meetingId
     * @param topicId
     * @param userIds
     * @return void
     * @author yezhendong
     * @date 2019/9/25
     */
    List<String> getTopicUserIdsByUserIds(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("userIds") List<String> userIds);



    /**
     * 获取简单的用户参会信息
     *
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @author chenjiacheng
     * @since 2020/7/3 14:43
     */
    List<TopicUser> findSimpleAttendUserInfoByMeetingId(String meetingId);


    /**
     * 查找此昵称的会议人员
     *
     * @param meetingId
     * @param topicId
     * @param nickname
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @author yezhendong
     * @date 2020/11/18
     */
    List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndNickname(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("nickname") String nickname, @Param("selectedUserIds") List<String> selectedUserIds);




    /**
     * 获取会议参会人员id
     *
     * @param meetingId
     * @return
     * @author: zhangs
     * @date: 2019/5/29 14:17
     **/
    List<String> getMeetingUserIds(@Param("meetingId") String meetingId);

    List<String> getMeetingIdsByUserId(@Param("userId") String userId);


    List<User> getUsersByMeetingId(@Param("meetingId") String meetingId);

    List<String> getEmceeByMeetingId(@Param(value = "meetingId")String meetingId,@Param(value = "roleId")String roleId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 查询当前会议所有议题的参会人员
     *
     * @param meetingId 可能为空
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @Author:zhouxiong
     * @Date:2022年3月22日17:20:45
     */
    List<TopicUser> findAllTopicUserByMeetingId(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 查询当前会议所有议题的签到参会人员
     *
     * @param meetingId 可能为空
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @Author:zhouxiong
     * @Date:2022年3月22日17:20:45
     */
    List<TopicUser> findAllTopicSignUserByMeetingId(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 查询当前会议所有议题的请假人员
     *
     * @param meetingId 可能为空
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @Author:zhouxiong
     * @Date:2022年3月22日17:20:45
     */
    List<TopicUser> findAllTopicLeaveUserByMeetingId(String meetingId);


    /**
     * 根据会议ID和人员ID获取参会信息
     * @param meetingIds
     * @param userIds
     * @return
     */
    List<TopicUser> findTopicUserByMeetingIdsAndUserIds(@Param("meetingIds") List<String> meetingIds, @Param("userIds") List<String> userIds);

    List<Map<String, Integer>> getMeetingStatistics(@Param("userId") String userId, @Param("year") Integer year);

    List<TopicUser> findTopicUserByTopicIds(@Param("topicIds") List<String> topicIds);

    /**
     * 置空参会人员的终端字段
     * 通用的用户离座方法
     * @param params
     * @return void
     * @author chenjc
     * @date 2024/5/20 14:40
     */
    void updateNodeIdToNullByParam(@Param("params") Map<String, Object> params);
    /**
     * 查询会议议题人员以及设备数据
     * @param meetingID
     * @param topicId
     * @param userIds
     * @return java.util.List<com.deskmedia.core.entity.TopicUser>
     * @author zhuzhengshuai
     * @date 2024/9/4
     */
    List<TopicUser> findMeetingTopicUserData(@Param("meetingId") String meetingID, @Param("topicId") String topicId, @Param("userIds") List<String> userIds);
}

