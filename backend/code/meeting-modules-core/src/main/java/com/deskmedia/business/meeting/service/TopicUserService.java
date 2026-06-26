package com.deskmedia.business.meeting.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.UserDataClassDTO;
import com.deskmedia.exception.OtherException;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;


public interface TopicUserService extends BaseService<TopicUser> {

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
    List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndUserId(String meetingId, String topicId, String userId);

    List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndUserIds(String meetingId, String topicId, List<String> userIds);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取终端参会人员
     *
     * @param meetingId
     * @param topicId
     * @param nodeId
     * @return com.deskmedia.core.meeting.entity.TopicUser
     * @Author:chenjiacheng
     * @Date:2018/7/17 15:40
     */
    TopicUser findApiNodeJoinUserInfo(String meetingId, String topicId, String nodeId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取与会人员数据
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/18 14:33
     */
    List<TopicUser> getTopicUsers(String meetingId, String topicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存中控人员布局数据
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/28 14:13
     */
    List<String> saveUserLayout(List<UserDataClassDTO> userLayoutList, String meetingId, String topicId, String tempSavPath, String uploadRoot, String location, String uploadUrl) throws IOException, InterruptedException;

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改人员与会身份
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/30 14:41
     */
    UserDataClassDTO updateUserRole(String meetingId, String topicId, UserDataClassDTO userData, String newRoleId, String location) throws OtherException;

    /**
     * Created with IntelliJ IDEA.
     * Description: 中控手动新增临时人员
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/8 13:45
     */
    Boolean addTempUserForCenter(User user, TopicUser topicUser, String tempSavPath, String rootPath);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取参会人员 仅包含和昵称
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2018/11/7 17:39
     */
    List<Map<String, Object>> findTopicUserMapInfoList(String topicId, boolean showNameIs);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据会议ID获取参会人员 根据用户ID分组
     *
     * @Author:chenjiacheng
     * @Date:2018/11/19 19:51
     */
    List<TopicUser> findTopicUserListByMeetingId(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 导入人员 如果人员不存在将创建人员
     *
     * @Author:chenjiacheng
     * @Date:2018/11/21 13:34
     */
    List<TopicUser> importUser(List<TopicUser> topicUsers);


    /**
     * 添加向导参与会议议题人员
     *
     * @param meetingId 会议编号
     * @param userIds   用户id字符串
     */
    void addNavigationJoinMeetingTopicUsers(String meetingId, String userIds);


    void copyTopicUserService(String newMeetingId, String tempMeetingTopicId, String newMeetingTopicId);

    /**
     * 复制会议下的参会人员
     *
     * @param newMeetingId
     * @param newMeetingTopicId
     */
    void copyMeetingUserService(String tempMeetingId, String newMeetingId, String newMeetingTopicId);

    /**
     * 功能描述: 根据会议编号和用户id集合获取 topicUser表主键集合
     *
     * @param: meetingId 会议编号
     * @param: uesrIds 用户编号集合
     * @return: topicUserId 主键集合
     * @auther: huangqiang
     * @date:
     */
    List<String> findTopicUserByMeetingIdAndUsersId(String meetingId, String userIds);


    /**
     * Created with IntelliJ IDEA.
     * Description:
     *
     * @param meetingId
     * @param topicId   如果议题为空则统计所有议题下的参会人员 人员去重
     * @return java.lang.Long
     * @Author:chenjiacheng
     * @Date:2018/12/26 15:23
     */
    Long findCountJoinMeetingUser(String meetingId, String topicId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取参会人员签到情况（忽略议题）
     *
     * @Author:chenjiacheng
     * @Date:2019/2/16 11:18
     */
    List<Map<String, Object>> findJoinUserSignListByMeetingId(String meetingId);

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
     * @Author: yangaodi
     * @Date: 2019年3月5日 14点30分
     */
    List<TopicUser> getTopicUserList(String meetingId, String userId);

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
    boolean getWhetherTheMobile(String meetingId, String currentTopicId, String handoverTopicId, String userId);



    /**
     * 重置签到状态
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
    int getIsThereAModerator(String meetingId, String topicId, String compereEntity);

    /**
     * 根据会议id、会议id、人员id、会议室编号、主持人标识获取所有或单个参会人员详细信息
     *
     * @param meetingId
     * @param topicId
     * @param userId
     * @param roomNo
     * @param compereSign
     * @param isShowName
     * @return java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @author YangAoDi
     * @date 2019/7/1 9:52
     */
    List<Map<String, Object>> getAllOrSingleAttendMeetingsMessageByMeetingIdAndTopicIdAndUserId(String meetingId, String topicId, String userId, String roomNo, String compereSign, boolean isShowName);

    /**
     * 切换议题时自动签到已签到人员
     *
     * @param meetingId
     * @param oldTopicId
     * @param newTopicId
     * @return void
     * @author yezhendong
     * @date 2019-07-05
     */
    void signTopicUsers(String meetingId, String oldTopicId, String newTopicId);


    /**
     * 指定参会人员入座
     *
     * @param meetingId
     * @param topicId
     * @param userId
     * @param nodeId
     * @return void
     * @Author chenjiacheng
     * @Date 2019/7/25 19:16
     */
    TopicUser updateMeetingUserSeat(String meetingId, String topicId, String userId, String nodeId);

    /**
     * 通过议题和会议查询主持人的议员编号集合
     *
     * @param meetingId
     * @param topicId
     * @return java.util.List<java.lang.Integer>
     * @author yhb
     * @date 2019/8/28
     */
    List<String> getHostTopicUserIds(String meetingId, String topicId);



    /**
     * 切换议题比对人员生成图片
     *
     * @param oldTopicId
     * @param newTopicId
     * @param tempSavPath
     * @param rootPath
     * @return void
     * @author yezhendong
     * @date 2020/1/16
     */
    void compareTopicAndCreateLayoutTemp(String oldTopicId, String newTopicId, String tempSavPath, String rootPath, String uploadUrl);


    /**
     * 将指定用户参加到会议中
     *
     * @param meetingId
     * @param attendUserIds
     * @return void
     * @author chenjiacheng
     * @since 2020/6/9 15:11
     */
    void saveUserAttendToMeeting(String meetingId, Set<String> attendUserIds);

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
     * 获取简单的用户参会信息（去重）
     *
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @author chenjiacheng
     * @since 2020/7/3 14:43
     */
    List<TopicUser> findDistinctSimpleAttendUserInfoByMeetingId(String meetingId);

    /**
     * 查找此昵称的会议人员
     *
     * @param meetingId
     * @param topicId
     * @param nickname
     * @param selectedUserIds 排除这些操作过的用户
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @author yezhendong
     * @date 2020/11/18
     */
    List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndNickname(String meetingId, String topicId, String nickname, List<String> selectedUserIds);


    /**
     * 更新会议表中，会议参会人数
     *
     * @param meetingId
     */
    void updateMeetingJoinUserNum(String meetingId);


    List<User> getUsersByMeetingId(String meetingId);

    /**
     * 根据会议ID以及角色id查询topicuserid
     **/
    List<String> getEmceeByMeetingId(String meetingId, String roleId);

    /**
     * 添加中控人员布局
     *
     * @param roomNo      会议室编号
     * @param meetingId   会议id
     * @param topicId     议题id
     * @param userIds     人员集合id
     * @param tempSavPath 前后屏模板图标
     * @param uploadRoot  文件上传根路径
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author yangaodi
     * @date 2021/9/8 17:37:48
     */
    List<UserDataClassDTO> addUserLayout(String roomNo, String meetingId, String topicId, List<String> userIds, String tempSavPath, String uploadRoot, String uploadUrl);

    /**
     * 删除中控人员布局
     *
     * @param roomNo      会议室编号
     * @param meetingId   会议id
     * @param topicId     议题id
     * @param userIds     人员集合id
     * @param tempSavPath 前后屏模板图标
     * @param uploadRoot  文件上传根路径
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author yangaodi
     * @date 2021/9/8 17:37:48
     */
    void deleteUserLayout(String roomNo, String meetingId, String topicId, List<String> userIds, String tempSavPath, String uploadRoot, String uploadUrl);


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
     * 获取当前议题下人员签到状态
     *
     * @param topicId
     * @param signType
     * @return
     */
    List<TopicUser> findTopicUserByTopicIdAndSignType(String topicId, Integer signType);

    /**
     * Created with IntelliJ IDEA.
     * Description: 對接參會人員接口
     * @Author:zhouixong
     * @Date:2022年6月21日18:47:56
     *
     */
    void createExternalTopicUser(JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除参会人员
     *
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/8/28 18:51
     */
    void delAll(List<String> topicUserIds);


    /**
     * 根据会议ID和人员ID获取参会信息
     * @param meetingIds
     * @param userIds
     * @return
     */
    List<TopicUser> findTopicUserByMeetingIdsAndUserIds(List<String> meetingIds, List<String> userIds);


    List<TopicUser> findTopicUserByTopicIds(List<String> topicIds);

    List<Map<String, Integer>> getMeetingStatistics(String userId, Integer year);

    String getTopicUserSignImgRelativePath(String uploadRoot, String signPath,String meetingId,String userId);


    /**
     * 删除参会用户
     * @author chenjc
     * @date 2024/5/9 17:50
     */
    void deleteByIds(Set<String> ids);

    /**
     * 置空参会人员的终端字段
     * 使用户离座的通用方法
     * @param params
     * @return void
     * @author chenjc
     * @date 2024/5/20 14:40
     */
    void updateNodeIdToNullByParam(Map<String, Object> params);

    /**
     * 根据议题ID集合查询参会人员信息
     * @param topicIds
     * @return java.util.List<com.alibaba.fastjson.JSONObject>
     * @author zhuzhengshuai
     * @date 2024/11/20
     */
    List<JSONObject> getTopicUserListByTopicId(List<String> topicIds);

    TopicUser saveExternalTopicUser(TopicUser topicUser);

    public List<String> saveUserLayoutLog(JSONObject params);
}
