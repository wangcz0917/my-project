package com.deskmedia.business.user.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.User;
//import com.deskmedia.config.mybatis.IgnoreTenantIsolate;
import com.deskmedia.config.mybatis.IgnoreTenantIsolate;
import com.deskmedia.dto.SelectorUsersDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    IPage<User> selectlikeByDept(IPage<User> page, Map<String, Object> params);

    IPage<User> findUserPage(IPage<User> page, Map<String, Object> params);

    IPage<User> findUserPageByDept(IPage<User> page, Map<String, Object> params);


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
    User findNormalUserByNickName(@Param("nickName") String nickName, @Param("userIds") List<String> userIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据会议ID查找主持人
     *
     * @return
     * @Author:chenjh
     * @Date:2018/12/28
     */

    User getEmcee(@Param(value = "meetingId") String meetingId, @Param(value = "MIdentity") String mIdentity);


    /**
     * 根据部门编号查询部门下所有人员
     *
     * @param param
     * @param isShowName
     * @return
     * @Author:huangqiang
     */
    List<User> findUserByDeptIds(@Param("param") Map<String, String> param, @Param("isShowName") boolean isShowName);

    /**
     * Created with IntelliJ IDEA.
     * Description: 模糊查询人员
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2019/3/8 15:01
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
    @IgnoreTenantIsolate
    User findUserDataByUserCodeAndPwd(@Param("userCode") String userCode, @Param("userPwd") String userPwd);

    /**
     * 根据账号查询人员信息
     *
     * @param userCode
     * @return
     */
    @IgnoreTenantIsolate
    User findOneUserCode(@Param("userCode") String userCode);


    /**
     * 获取用户列表
     *
     * @param optionalCondition
     * @param userType          {@link com.deskmedia.enumer.UserType}
     * @param userStatus        {@link com.deskmedia.enumer.UserStatus}
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @author chenjiacheng
     * @since 2020/6/8 14:05
     */
    List<User> findUsersList(@Param("optionalCondition") Map<String, Object> optionalCondition, @Param("userTypes") List<Integer> userTypes, @Param("userStatuses") List<Integer> userStatuses);


    /**
     * 根据用户类型获取用户信息
     *
     * @param userType
     * @return
     */
    User findUserInfoByUserType(@Param("userType") List<Integer> userType);

    /**
     * 获取人员id和名称
     *
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @author yezhendong
     * @date 2020/10/19
     */
    List<User> findNormalUserList();

    /**
     * 根据名字获取临时人员
     *
     * @param nickname
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @author yezhendong
     * @date 2020/10/28
     */
    List<User> findTempUserListByNickName(String nickname);


    /**
     * 功能描述 获取没分配机构的人员
     *
     * @param
     * @return java.util.List<com.deskmedia.meeting.model.User>
     * @author wbb
     * @date 2019/9/19
     */
    List<User> getUserListWithNoDepart();

    IPage<User> getUserList(IPage<User> page, Map<String, Object> values);

    /**
     * @params: params map集合参数
     * @return: List<User> 用户集合
     * @author: huangqiang
     * @date: 2019/4/17-20:14
     * @description根据部门编号获取用户集合
     */
    List<User> getUsersByDeptId(Map<String, Object> params);

    /**
     * 获取部门下所有人员Ids
     *
     * @param departmentIds
     * @return
     */
    List<String> getUserIdsByDepartmentIds(List<String> departmentIds);

    String getUserName(@Param("id") String id);


    /**
     * 根据部门id获取人员列表
     *
     * @param departmentId
     * @return
     */
    List<User> selectByDepartmentId(@Param("departmentId") String departmentId);

    /**
     * Description: 根据账号获取用户信息
     */
    @IgnoreTenantIsolate
    List<User> findListByUserCode(String userCode);

    /**
     * 根据用户人员id集合查询人员集合数据
     *
     * @param userIds
     * @return java.util.List<com.deskmedia.core.user.entity.User>
     * @author yangaodi
     * @date 2021/7/19
     */
    List<User> findUserListByUserIds(@Param("userIds") List<String> userIds);


    /**
     * Created with IntelliJ IDEA.
     * Description: 查询当前会议的参会人员
     *
     * @param meetingId 可能为空
     * @return java.util.List<com.deskmedia.core.meeting.entity.TopicUser>
     * @Author:chenjiacheng
     * @Date:2018/7/17 13:32
     */
    List<User> findTopicUserByMeetingId(@Param("meetingId") String meetingId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 查询用户信息
     * 对接接口
     *
     * @Author:chenjh
     * @Date:2018/11/19 16:33
     */
    List<User> findExternalUser(@Param("param") Map<String, Object> param);

    /**
     * 清除人员指定身份卡ID
     *
     * @param cardIDs
     * @return
     */
    Integer updateNodeByBrUserCardID(@Param("cardIDs") List<String> cardIDs);


    /**
     * 根据条件获取用户列表
     *
     * @param params
     * @return java.util.List<com.deskmedia.business.user.entity.User>
     * @author chenjc
     * @date 9/7/2024 10:19
     */
    List<User> findListByParams(Map<String, Object> params);

    IPage<User> findPageByParams(IPage<User> page, @Param("params") SelectorUsersDTO params);

    List<User> findListByRoleIds(@Param("roleIds") List<String> roleIds);

    IPage<User> selectLikeByOutTime(IPage<User> page, @Param("params")Map<String, Object> params);

    Integer updateUnbindSecureLogin(@Param("userId") String userId);

}
