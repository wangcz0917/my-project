package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.deskmedia.base.*;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.RoleUser;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.mapper.RoleMapper;
import com.deskmedia.business.user.mapper.RoleUserMapper;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.business.user.service.*;
import com.deskmedia.enumer.UserStatus;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class RoleUserServiceImpl extends BaseServiceImpl<RoleUserMapper, RoleUser> implements RoleUserService {


    @Autowired
    private RoleUserMapper roleUserMapper;
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private UserService userService;
    @Autowired
    private LogCenterService logCenterService;

    @Override
    public List<RoleUser> findRoleUserList(Map<String, Object> params) {
        return roleUserMapper.findRoleUserList(params);
    }

    @Override
    public void SetUserRole(String userId, List<String> roleIds) {
        Map<String, Object> condition = new HashMap<>();
        condition.put("userId", userId);
        List<RoleUser> list = roleUserMapper.findRoleUserList(condition);
        if (CollUtil.isNotEmpty(list)) {
            Set<String> roleUserIds = list.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            super.removePhysicalByIds(roleUserIds);
        }

        List<RoleUser> roleUserList = new ArrayList<>();
        for (Integer i = 0; i < roleIds.size(); i++) {
            RoleUser userRole = new RoleUser();
            userRole.setRoleId(roleIds.get(i));
            userRole.setUserId(userId);
            roleUserList.add(userRole);
        }
        super.saveBatch(roleUserList);
    }

    @Override
    public void delUserRole(String userId, String roleId) {
//        Example example=new Example( RoleUser.class);
//        example.and().andEqualTo("userId",userId ).andEqualTo("roleId",roleId );
//        roleUserMapper.deleteByExample(example);
        roleUserMapper.delete(new LambdaQueryWrapperX<RoleUser>()
                .eq(RoleUser::getRoleId, roleId)
                .eq(RoleUser::getUserId, userId));
    }

    @Override
    public void addUserRole(String userId, String roleId) {
//        Example example=new Example( RoleUser.class);
//        example.and().andEqualTo("userId",userId ).andEqualTo("roleId",roleId );
//        int count=roleUserMapper.selectCountByExample(example);
        long count = roleUserMapper.selectCount(new LambdaQueryWrapperX<RoleUser>()
                .eq(RoleUser::getRoleId, roleId)
                .eq(RoleUser::getUserId, userId));
        if (count == 0) {
            RoleUser roleUser = new RoleUser();
            roleUser.setRoleId(roleId);
            roleUser.setUserId(userId);
            roleUserMapper.insert(roleUser);
        }
    }

    @Override
    public Set<String> getRoleIdsByUserId(String userId) {
//        Example example = new Example(RoleUser.class);
//        example.and().andEqualTo("userId", userId);
//        List<RoleUser> roleUsers = roleUserMapper.selectByExample(example);
        List<RoleUser> roleUsers = roleUserMapper.selectList(new LambdaQueryWrapperX<RoleUser>()
                .eq(RoleUser::getUserId, userId));
        return roleUsers.stream().map(RoleUser::getRoleId).collect(Collectors.toSet());
    }

    @Override
    public List<RoleUser> findRoleUserListByUserIds(List<String> userIds) {
        return CollUtil.isNotEmpty(userIds) ? roleUserMapper.findRoleUserListByUserIds(userIds) : new ArrayList<RoleUser>();
    }

    @Override
    public List<RoleUser> findRoleUserListByRoleIds(List<String> roleIds) {
        return CollUtil.isNotEmpty(roleIds) ? roleUserMapper.findRoleUserListByRoleIds(roleIds) : new ArrayList<RoleUser>();
    }

    @Override
    public boolean findUserToRolePermission(String userId, String permission) {

        // 当前登录人员id
        RoleUser roleUser = new RoleUser();
        roleUser.setUserId(userId);
        //当前用户的角色
//        List<RoleUser> userRoleList = roleUserService.queryListByWhere(roleUser);
        List<RoleUser> userRoleList = roleUserService.list(new LambdaQueryWrapperX<RoleUser>()
                .eq(RoleUser::getUserId, userId));
        Set<String> userRoleIds = userRoleList.parallelStream().map(RoleUser::getRoleId).collect(Collectors.toSet());
        //获取拥有指定权限的角色
        List<Role> permissionRoleList = roleService.findListByPermissionIdentify(permission);
        Set<String> permissionRoleIds = permissionRoleList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toSet());

        //用户是否指定权限
        boolean hasPermission = StrUtil.isNotEmpty(userRoleIds.stream().filter(permissionRoleIds::contains).findAny().orElse(null));
        return hasPermission;
    }

    @Override
    public List<String> findUserIdsByPermission(String permission) {
        return roleUserMapper.findUserIdsByPermission(permission);
    }

    @Override
    public void setBatchUserRole(List<String> userIds, List<String> roleIds) {
        if(CollUtil.isEmpty(userIds)){
            return;
        }

        Map<String, User> userMap = userService.getMapByIds(userIds);
        User contextUser = SystemContextHelper.getContextUser();

        //获取用户修改前的的角色集合
        Set<String> previousUserRoleIds = roleUserService.lambdaQuery().in(RoleUser::getUserId, userIds).list().stream().map(RoleUser::getRoleId).collect(Collectors.toSet());

        roleUserMapper.deleteByIds(userIds);
        // 判断角色id集合不为空
        if (CollectionUtil.isNotEmpty(roleIds)) {
            List<Role> roles1 = roleService.listByIds(roleIds);
            // 获取有效的角色id
            roleIds = roles1.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        }
        // 新增的人员角色集合对象
        ArrayList<RoleUser> roleUsers = new ArrayList<>();
        // 在循环人员与角色批量新增
        for (String userId : userIds) {
            for (String roleId : roleIds) {
                // 创建角色与人员对应对象
                RoleUser roleUser = new RoleUser();
                // 设置人员id
                roleUser.setUserId(userId);
                // 设置角色id
                roleUser.setRoleId(roleId);
                // 放入新增的集合中
                roleUsers.add(roleUser);
            }
        }
        // 判断数据不为空
        if (CollectionUtil.isNotEmpty(roleUsers)) {
            // 批量新增
            roleUserMapper.insertBatch(roleUsers);
        }

        //如果这些用户不包含会务角色，则撤销用户会议室管理的权限
        List<Role> conferenceCoordinatorRoleList = roleService.findListByPermissionIdentify(ConstKit.CONFERENCE_COORDINATOR);
        Set<String> conferenceCoordinatorRoleIds = conferenceCoordinatorRoleList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        boolean haveConferenceCoordinatorRole = CollUtil.containsAny(roleIds, conferenceCoordinatorRoleIds);
        if (!haveConferenceCoordinatorRole) {
            List<RoomUserRel> roomUserRelList = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>().in(RoomUserRel::getUserId, userIds));
            roomUserRelService.removeByIds(roomUserRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));
        }

        //如果系统等级开关为开启状态，修改用户角色后需要审核
        Map<String, Role> roleMap = roleService.getMapByIds(CollUtil.unionDistinct(roleIds, previousUserRoleIds));
        String userText = userMap.values().stream().map(User::getNickname).collect(Collectors.joining(","));
        String previousRoleText = Optional.ofNullable(previousUserRoleIds.stream().map(roleId -> roleMap.get(roleId).getName()).collect(Collectors.joining(","))).filter(StrUtil::isNotBlank).orElse("无");
        String presentRoleText = Optional.ofNullable(roleIds.stream().map(roleId -> roleMap.get(roleId).getName()).collect(Collectors.joining(","))).filter(StrUtil::isNotBlank).orElse("无");
        String authorizedContent = MessageFormat.format("角色由{0}改为{1}", previousRoleText, presentRoleText);
        String logMemo = MessageFormat.format("用户{0}的角色由{1}改为{2}", userText, previousRoleText, presentRoleText);

        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        if(systemLevelSwitch){
            userService.update(new LambdaUpdateWrapper<User>().set(User::getUserStatus, UserStatus.authorizing.getValue()).set(User::getAuthorizedContent, authorizedContent).in(BaseEntity::getPkid, userIds));
        }

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.USER_MANAGE.getPermission(), "修改用户角色", logMemo);
    }


}
