package com.deskmedia.business.user.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserDetail;
import com.deskmedia.dto.SelectorUsersDTO;
import com.deskmedia.enumer.UserStatus;

import javax.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public interface UserService extends BaseService<User> {


    List<User> findListByParams(Map<String, Object> params);

    IPage<User> findPageByParams(IPage<User> page, SelectorUsersDTO params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 新增临时用户（来宾）
     *
     * @param meetingId 会议ID
     * @param topicId   议题ID
     * @param nodeId    终端id
     * @return java.lang.Long
     * @Author:chenjiacheng
     * @Date:2018/7/17 10:33
     */
    TopicUser addApiCasualUser(String meetingId, String topicId, String nodeId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 未入座的参会人员安排入座
     *
     * @param meetingId
     * @param topicId
     * @param nodeId
     * @param userId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/7/17 13:22
     */
    TopicUser seatingTopicUserInfo(String meetingId, String topicId, String nodeId, String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 部门职务中间表录入
     *
     * @param user
     * @return void
     * @Author:CHENJH
     * @Date:2018/10/23 13:22
     */
    void insertDptandRank(User user);


    /**
     * 根据部门获取用户列表
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return com.github.pagehelper.IPage<com.deskmedia.core.user.entity.User>
     * @author yezhendong
     * @date 2019-04-23
     */
    IPage<User> findPageByDept(Map<String, Object> params, int pageNo, int pageSize);

    /**
     * 查询没有部门的人员
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return com.github.pagehelper.IPage<com.deskmedia.core.user.entity.User>
     * @author YangAoDi
     * @date 2019/8/8 9:15
     */

    IPage<User> findUserPage(int pageNo, int pageSize, Map<String, Object> params);

    /**
     * 根据部门ID获取管理员集合
     *
     * @param pageNo
     * @param pageSize
     * @param params
     * @return com.github.pagehelper.IPage<com.deskmedia.core.user.entity.User>
     * @author yezhendong
     * @date 2019-04-23
     */
    IPage<User> findUserPageByDept(int pageNo, int pageSize, Map<String, Object> params);

    /**
     * 根据部门ID获取管理员集合（不分页）
     *
     * @param pageNo
     * @param pageSize
     * @param params
     * @return com.github.pagehelper.IPage<com.deskmedia.core.user.entity.User>
     * @author yezhendong
     * @date 2019-04-23
     */
    IPage<User> findUserPageByDeptAll(int pageNo, int pageSize, Map<String, Object> params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取指定人员实体集合
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/26 19:49
     */
    List<User> findByIds(Collection<String> ids);


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除用户
     *
     * @Author:chenjiacheng
     * @Date:2018/11/7 16:33
     */
    void deleteByIds(Collection<String> ids);

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存修改管理员信息
     *
     * @Author:chenjh
     * @Date:2018/11/19 16:33
     */
    User saveUser(User user);

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存修改普通用户信息
     *
     * @Author:chenjh
     * @Date:2018/11/19 16:33
     */
    User savenormalUser(User user);


    /**
     * 根据名称或昵称查询用户
     *
     * @param nickName
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @author yezhendong
     * @date 2019-03-02
     */
    User findUserByNickName(String nickName);

    /**
     * 根据名称或昵称查询普通用户，排除list中的人员
     *
     * @param nickName
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @author yezhendong
     * @date 2019-03-02
     */
    User findNormalUserByNickName(String nickName, List<String> userIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据会议ID查找主持人
     *
     * @return
     * @Author:chenjh
     * @Date:2018/12/28
     */
    User getEmcee(String meetingId, String mIdentity);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据会议ID查找参会人名
     *
     * @return
     * @Author:chenjh
     * @Date:2018/12/28
     */
    String getTuserName(String meetingId);

    /**
     * 根据部门编号查询部门下所有人员
     *
     * @param deptIds    部门编号字符串
     * @param userStatus 用户状态 (查询 正常和临时人员)
     * @param userTypes  用户类型 (不包含超级管理员 和 管理员)
     * @return
     * @Author:huangqiang
     */
    List<User> findUserByDeptIds(String deptIds, String userStatus, String userTypes, boolean isShowName);

    /**
     * Description: 批量删除人员关联信息
     *
     * @param user 会议信息
     * @Author Lidx -> 2018/12/7 15:21
     */
    void delAllRelevance(List<User> user);

    /**
     * Description: 批量删除管理人员关联信息
     *
     * @Author Lidx -> 2018/12/13 17:19
     * @Return
     */
    void delAllManageRelevance(List<User> user);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据人名模糊查询
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2019/3/8 15:04
     */
    List<User> getUsersByName(String userName);


    /**
     * 根据用户名与密码查询人员信息
     *
     * @param userCode
     * @param userPwd
     * @return com.deskmedia.core.user.entity.User
     * @author zlz
     * @date 2020/3/27 15:37:42
     */
    User findUserDataByUserCodeAndPwd(String userCode, String userPwd);

    /**
     * 根据账号查询人员信息
     *
     * @param userCode
     * @return
     */
    User findOneByUserCode(String userCode);


    /**
     * 获取用户列表
     *
     * @param optionalCondition
     * @param userTypes         {@link com.deskmedia.enumer.UserType}
     * @param userStatuses      {@link com.deskmedia.enumer.UserStatus}
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @author chenjiacheng
     * @since 2020/6/8 14:05
     */
    List<User> findUsersList(Map<String, Object> optionalCondition, List<Integer> userTypes, List<Integer> userStatuses);



    /**
     * 获取部门下所有人员Ids
     *
     * @param departmentId
     * @return
     */


    /**
     * 验证手机号码是否存在
     *
     * @param phone
     * @return
     */
    Integer getValidMobileInfo(String phone);

    User dingCallBackAddUserInfo(String dingUserId, String accessToken);

    void dingCallBackUpdateUserInfo(String dingUserId, String accessToken);

    void dingCallBackDelUserInfo(String dingUserId, String accessToken);

    /**
     * 根据用户人员id集合查询人员集合数据
     *
     * @param userIds
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @author yangaodi
     * @date 2021/7/19
     */
    List<User> findUserListByUserIds(List<String> userIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 查询当前会议的参会人员
     *
     * @param meetingId 可能为空
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @Author:chenjiacheng
     * @Date:2018/7/17 13:32
     */
    List<User> findTopicUserByMeetingId(String meetingId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 保存修改普通用户信息
     * 对接接口
     *
     * @Author:chenjh
     * @Date:2018/11/19 16:33
     */
    User saveExternalnormalUser(User user);

    /**
     * Created with IntelliJ IDEA.
     * Description: 查询用户信息
     * 对接接口
     *
     * @Author:zhouxiong
     * @Date:2022年7月18日11:00:43
     */
    List<User> findExternalUser(Map<String, Object> param);

    /**
     * 清除人员指定身份卡ID
     *
     * @param cardIDs
     */
    void updateNodeByBrUserCardID(List<String> cardIDs);


    /**
     * 更新用户及用户详细信息
     *
     * @param user
     * @param userDetail
     * @return void
     * @author chenjc
     * @date 2023/11/6 10:30
     */
    void updateUserAndDetail(User user, UserDetail userDetail);


    /**
     * 获取用户拥有指定角色的用户
     *
     * @param roleIds
     * @return java.util.List<com.deskmedia.business.user.entity.User>
     * @author chenjc
     * @date 2024/4/11 17:18
     */
    List<User> findListByRoleIds(List<String> roleIds);

    /**
     * 验证用户名是否重复
     *
     * @param userCode
     * @param userId
     * @return boolean
     * @author chenjc
     * @date 18/7/2024 16:47
     */
    boolean validateUserCodeRepetition(String userCode, String userId);

    /**
     * 初始化默认超管数据
     *
     * @author chenjc
     * @date 2024-10-10 10:40
     */
    User initDefaultSuperAdminData();

    /**
     * 初始化默认三员数据
     *
     * @author chenjc
     * @date 2024-10-10 10:40
     */
    void initDefaultThreeAdminData();

    /**
     * 初始化默认会务数据
     * @author chenjc
     * @date 2024-10-10 10:40
     */
    User initDefaultMeetingServiceData();

    /**
     * 获取可选人员列表
     *
     * @param selectorUsersDTO
     * @return
     */
    IPage<User> getSelectorUsers(SelectorUsersDTO selectorUsersDTO);

    /**
     * 根据用户过期时间查询用户
     *
     * @param params
     * @return
     */
    IPage<User> getUserByOutTime(Map<String, Object> params, int pageNo, int pageSize);

    Integer updateUnbindSecureLogin(String userId);

    List<String> changeUnbindSecureLoginLog(JSONObject params);

    List<String> deleteUserLog(JSONObject params);

    List<String> setRoleLog(JSONObject params);

    List<String> importUserLog(JSONObject params);

    List<String> changPwdLog(JSONObject params);

    List<String> updateUserStatusLog(JSONObject params);

    void updateBatchAuthorize(Integer status, String authorizedRemark);

    void resetUserPositionSort(List<String> userIds);

    void resetUserDepartmentSort(List<String> userIds);
}
