package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.mapper.MeetingUserMapper;
import com.deskmedia.business.meeting.mapper.TopicUserMapper;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.notice.mapper.NoticeSendeeMapper;
import com.deskmedia.business.other.service.impl.CacheService;
import com.deskmedia.business.other.service.impl.EmailService;
import com.deskmedia.business.other.service.impl.WebService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.shout.mapper.ShoutSeverMapper;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.mapper.*;
import com.deskmedia.business.user.service.*;
import com.deskmedia.business.vote.mapper.VoteHistoryMapper;
import com.deskmedia.dingding.DingHelper;
import com.deskmedia.dto.SelectorUsersDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.DefaultRolePermissionEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.MD5Utils;
import com.deskmedia.utils.ObjectUtil;
import com.deskmedia.utils.StringUtil;
import com.dingtalk.api.response.OapiUserGetResponse;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserServiceImpl extends BaseServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private CacheService cacheService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RoleService roleService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserDepartmentRelMapper userDepartmentRelMapper;
    @Autowired
    private UserPositionRelMapper userPositionRelMapper;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingUserMapper meetingUserMapper;
    @Autowired
    private UserMeetingShowValueMapper userMeetingShowValueMapper;
    @Autowired
    private TopicUserMapper topicUserMapper;
    @Autowired
    private VoteHistoryMapper voteHistoryMapper;
    @Autowired
    private NoticeSendeeMapper noticeSendeeMapper;
    @Autowired
    private ShoutSeverMapper shoutSeverMapper;
    @Autowired
    private RoleUserMapper roleUserMapper;
    @Autowired
    private DepartmentMapper departmentMapper;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private DingHelper dingHelper;
    @Autowired
    private EmailService mailService;
    @Resource
    private UserDepartmentRelService userDepartmentRelService;
    @Resource
    private UserPositionRelService userPositionRelService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private RoleRoomRelMapper roleRoomRelMapper;
    @Autowired
    private UserDetailService userDetailService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    @Autowired
    private ThreadPoolTaskExecutor commonThreadPool;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;



    @Value("${face.service}")
    public String type;
    @Value("${luxand.licence.key}")
    public String key;

    @Autowired
    private WebService webService;
    @Autowired
    private LogCenterService logCenterService;



    @Override
    public List<User> findListByParams(Map<String, Object> params) {
        return userMapper.findListByParams(params);
    }

    @Override
    public IPage<User> findPageByParams(IPage<User> page, SelectorUsersDTO params) {
        return userMapper.findPageByParams(page, params);
    }


    @Override
    public IPage<User> findPageByDept(Map<String, Object> params, int pageNo, int pageSize) {
        // 当前登录人员id
        String userId = SystemContextHelper.getContextUser().getPkid();
        // 查询当前登录人员角色是否是会务管理员角色权限
        boolean fang = roleUserService.findUserToRolePermission(userId, ConstKit.CONFERENCE_COORDINATOR);
        // 不允许操作权限的人员id集合
        List<String> noRoleUserIds = new ArrayList<>();
        // 判断是否是会务管理员角色权限
        if (fang) {
            // 是则查询所有属于会务管理员角色权限的人员id集合,不允许操作人员id
            noRoleUserIds = roleUserService.findUserIdsByPermission(ConstKit.CONFERENCE_COORDINATOR);
        }
        IPage<User> page = new Page<>(pageNo, pageSize);
        IPage<User> users = userMapper.selectlikeByDept(page, params);
        // 人员集合id
        List<String> userIds = users.getRecords().stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        // 根据人员id集合数据查询所有对应的角色数据
        List<RoleUser> roleUserList = roleUserService.findRoleUserListByUserIds(userIds);
        // 查询所有角色集合数据
        List<Role> roles = roleService.list();
        // 循环增加人员关联的数据
        List<User> records = users.getRecords();
        for (int i = 0; i < records.size(); i++) {
            // 人员数据对象
            User user = records.get(i);
            // 筛选出人员关联的角色id集合
            Set<String> roleIds = roleUserList.stream().filter(roleUser -> user.getPkid().equals(roleUser.getUserId()))
                    .map(RoleUser::getRoleId).collect(Collectors.toSet());
            // 筛选出角色id集合对应的角色对象名称字符串数据
            String roleNameStr = roles.stream().filter(role -> roleIds.contains(role.getPkid()))
                    .map(Role::getName).collect(Collectors.joining("，"));
            // 放入人员角色集合id中
            user.setRoleIds(roleIds);
            // 放入人员角色名称字符串集合中
            user.setRoleNameStr(roleNameStr);
            // 判断是否属于不可以操作集合数据中
            boolean contains = noRoleUserIds.contains(user.getPkid());
            // 放入对应的字段中
            user.setIsPermission(contains);
        }
        // 返回数据
        return users;
    }

    @Override
    public IPage<User> findUserPage(int pageNo, int pageSize, Map<String, Object> params) {
        IPage<User> page = new Page<>(pageNo, pageSize);
        IPage<User> userPage = userMapper.findUserPage(page, params);
        List<User> users = userPage.getRecords();
        // 人员集合id
        List<String> userIds = users.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        // 根据人员id集合数据查询所有对应的角色数据
        List<RoleUser> roleUserList = roleUserService.findRoleUserListByUserIds(userIds);
        // 查询所有角色集合数据
        List<Role> roles = roleService.list();
        // 循环增加人员关联的数据
        for (int i = 0; i < users.size(); i++) {
            // 人员数据对象
            User user = users.get(i);
            // 筛选出人员关联的角色id集合
            Set<String> roleIds = roleUserList.stream().filter(roleUser -> user.getPkid().equals(roleUser.getUserId()))
                    .map(RoleUser::getRoleId).collect(Collectors.toSet());
            // 筛选出角色id集合对应的角色对象名称字符串数据
            String roleNameStr = roles.stream().filter(role -> roleIds.contains(role.getPkid()))
                    .map(Role::getName).collect(Collectors.joining("，"));
            // 放入人员角色集合id中
            user.setRoleIds(roleIds);
            // 放入人员角色名称字符串集合中
            user.setRoleNameStr(roleNameStr);
        }
        // 返回数据
        return userPage;
    }

    @Override
    public IPage<User> findUserPageByDept(int pageNo, int pageSize, Map<String, Object> params) {
        IPage<User> page = new Page<>(pageNo, pageSize);
        return userMapper.findUserPageByDept(page, params);
    }

    @Override
    public IPage<User> findUserPageByDeptAll(int pageNo, int pageSize, Map<String, Object> params) {
        IPage<User> page = new Page<>(pageNo, pageSize);
        return userMapper.findUserPageByDept(page, params);
    }


    @Override
    public List<User> findByIds(Collection<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return super.listByIds(ids);
    }

    @Override
    public void deleteByIds(Collection<String> ids) {

        if (ids == null || ids.isEmpty()) {
            return;
        }
        List<User> userList = new ArrayList<User>();
        for (String id : ids) {
            User user = new User();
            user.setPkid(id);
            userList.add(user);
            super.removeById(id);

            // 删除议员

        }
        if (CollectionUtils.isEmpty(userList)) {
            return;
        }
        //关联删除人员列表
        this.delAllRelevance(userList);
        //关联删除管理人员
        this.delAllManageRelevance(userList);
    }

    @Override
    public TopicUser addApiCasualUser(String meetingId, String topicId, String nodeId) throws RuntimeException {

        String guestName = paramConfigBusinessService.findValueOrEnumDefault(meetingId, MeetingParamConfig.GUEST_NAME);

        guestName = StringUtils.isEmpty(guestName) ? "来宾" : guestName;

        Role defaultBeforeRole = roleService.findDefaultRoleByType(RoleType.customer.getValue());

        if (defaultBeforeRole == null) {
            throw new RuntimeException("未获取到默认前端角色");
        }

        //创建临时用户
        User user = new User();

        user.setExternalKey(UUID.randomUUID().toString());
        user.setUserName(guestName);
        user.setNickname(guestName);
        user.setUserType(UserType.normal.getValue());
        user.setUserSex(ConstKit.DEFAULT_TYPE_ZERO);
        user.setUserType(UserType.temp.getValue());
        user.setUserStatus(UserStatus.normal.getValue());
        // 临时用户默认密码123456
        user.setUserPwd(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD));
        // 临时用户默认序号
        user.setSort(User.DEFAULT_SORT);

        userMapper.insert(user);



        TopicUser resTopicUser = null;

        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        SystemContextHelper.setContextUser(user);

        //判断最小单位
        if (isMeetingUnit) {

            //获取所有议题
            List<MeetingTopic> meetingTopics = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                    .eq(MeetingTopic::getMeetingId, meetingId));


            if (meetingTopics != null) {

                List<TopicUser> topicUserList = meetingTopics.stream().map(meetingTopic -> {

                    //创建参会人员信息
                    TopicUser topicUser = new TopicUser();
                    topicUser.setTopicId(meetingTopic.getPkid());
                    topicUser.setUserId(user.getPkid());
                    topicUser.setNodeId(nodeId);
                    topicUser.setMeetingId(meetingId);
                    topicUser.setUserLayoutPoint("0,0");
                    topicUser.setTheFrontScreen(0L);
                    topicUser.setAfterTheScreen(0L);
                    topicUser.setUserSignStatus(UserSignTypeEnum.Absent.getValue());
                    topicUser.setParticipantsType(defaultBeforeRole.getPkid());
                    topicUser.setUserSignTime(null);
                    return topicUser;
                }).collect(Collectors.toList());
                topicUserService.saveBatch(topicUserList);
                resTopicUser = topicUserList.parallelStream().filter(e -> e.getTopicId().equals(topicId)).findFirst().orElse(null);

            }


        } else {

            //创建参会人员信息
            TopicUser topicUser = new TopicUser();
            topicUser.setTopicId(topicId);
            topicUser.setUserId(user.getPkid());
            topicUser.setNodeId(nodeId);
            topicUser.setMeetingId(meetingId);
            topicUser.setUserLayoutPoint("0,0");
            topicUser.setTheFrontScreen(0L);
            topicUser.setParticipantsType(defaultBeforeRole.getPkid());
            topicUser.setAfterTheScreen(0L);
            topicUser.setUserSignStatus(UserSignTypeEnum.Absent.getValue());
            topicUser.setUserSignTime(null);
            // 创建时间
            topicUser.setCreateTime(new Date());
            topicUserService.save(topicUser);
            resTopicUser = topicUser;
        }

        return resTopicUser;
    }


    @Override
    public TopicUser seatingTopicUserInfo(String meetingId, String topicId, String nodeId, String userId) {

        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);
        //获取当前用户参与的议题
        List<TopicUser> topicUsers = topicUserService.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, null, userId);

        TopicUser resTopicUser = null;
        List<TopicUser> topicUserSeatList = topicUsers.parallelStream().map(topicUser -> {

            //如果最小单位为议题 且当前循环的议题不等于操作的议题 则判断该议题是否调整过
            if (!isMeetingUnit && (!topicUser.getTopicId().equals(topicId))) {
                MeetingTopic meetingTopic = meetingTopicService.getById(topicUser.getTopicId());
                //如果当前议题调整过则不参与本次人员入座
                if (meetingTopic.getRowSeat()) {
                    return null;
                }
            }
            //已入座的不需要重复入座
            if (nodeId.equals(topicUser.getNodeId())) {
                return null;
            }

            //设置终端信息
            topicUser.setNodeId(nodeId);
            return topicUser;

        }).filter(Objects::nonNull).collect(Collectors.toList());
        List<String> topicUserSeatIds = topicUserSeatList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());

        if (CollUtil.isNotEmpty(topicUserSeatIds)) {
//            Weekend<TopicUser> topicUserWeekend = Weekend.of(TopicUser.class);
//            WeekendCriteria<TopicUser, Object> weekendCriteria = topicUserWeekend.weekendCriteria();
//            weekendCriteria.andIn(TopicUser::getPkid, topicUserSeatIds);
//            TopicUser topicUserSeatParam = new TopicUser();
//            topicUserSeatParam.setNodeId(nodeId);
//            topicUserService.updateByExample(topicUserSeatParam, topicUserWeekend);

            topicUserService.update(new LambdaUpdateWrapper<TopicUser>()
                    .set(TopicUser::getNodeId, nodeId)
                    .in(TopicUser::getPkid, topicUserSeatIds));

        }


        resTopicUser = topicUsers.parallelStream().filter(topicUser -> topicUser.getTopicId().equals(topicId)).findFirst().orElse(null);
        return resTopicUser;

    }

    @Override
    public void insertDptandRank(User user) {
        UserDepartmentRel rel = new UserDepartmentRel();
        rel.setUserId(user.getPkid());
        userDepartmentRelMapper.deleteByuserid(rel);
        if (!StringUtils.isEmpty(user.getDpts())) {
            for (String dptid : user.getDpts().split(",")) {
                UserDepartmentRel userDepartmentRel = new UserDepartmentRel();
                userDepartmentRel.setDepartmentId(dptid);
                userDepartmentRel.setUserId(user.getPkid());
                userDepartmentRelMapper.insert(userDepartmentRel);
            }
        }
        UserPositionRel userPositionRel1 = new UserPositionRel();
        userPositionRel1.setUserId(user.getPkid());
        userPositionRelMapper.deleteByuserid(userPositionRel1);
        if (!StringUtils.isEmpty(user.getGrouprank())) {
            for (String rankid : user.getGrouprank().split(",")) {
                UserPositionRel userPositionRel = new UserPositionRel();
                userPositionRel.setPositionId(rankid);
                userPositionRel.setUserId(user.getPkid());
                userPositionRelMapper.insert(userPositionRel);
            }
        }
    }

    public void insertDpt(User user) {
        UserDepartmentRel rel = new UserDepartmentRel();
        rel.setUserId(user.getPkid());
        if (!StringUtils.isEmpty(user.getDpts())) {
            userDepartmentRelMapper.deleteByuserid(rel);
            for (String dptid : user.getDpts().split(",")) {
                UserDepartmentRel userDepartmentRel = new UserDepartmentRel();
                userDepartmentRel.setDepartmentId(dptid);
                userDepartmentRel.setUserId(user.getPkid());
                userDepartmentRelMapper.insert(userDepartmentRel);
            }
        }
    }

    @Override
    public User saveUser(User user) {
        if (BaseEntity.invalidPrimaryKey(user.getPkid())) {

            user.setUserStatus(UserStatus.normal.getValue());
            user.setUserSex(user.getUserSex() == null ? ConstKit.DEFAULT_TYPE_ZERO : user.getUserSex());
            user.setUserType(UserType.systemManager.getValue());
            user.setUserPwd(MD5Utils.md5(StringUtils.isEmpty(user.getUserPwd()) ? paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD) : user.getUserPwd()));

            if (ObjectUtils.isEmpty(user.getNickname())) {
                user.setNickname(user.getUserName());
            }


            this.save(user);


            //获取业务管理的默认角色
//            Role roleParam = new Role();
//            roleParam.setType(RoleType.system.getValue());
//            roleParam.setIsDefault(true);
            Role defaultRole = roleService.list(new LambdaQueryWrapperX<Role>()
                    .eq(Role::getType, RoleType.system.getValue())
                    .eq(Role::getIsDefault, true)).stream().findAny().orElse(null);

            //判断默认角色数据不为空
            if (defaultRole != null) {
                //导出的新人员保存角色默认为普通人员
                RoleUser defaultRoleUser = new RoleUser();
                defaultRoleUser.setRoleId(defaultRole.getPkid());
                defaultRoleUser.setUserId(user.getPkid());
                roleUserService.save(defaultRoleUser);
            }

            user.setGrouprank(user.getGrouprank().replace("[", "").replace("]", ""));
            user.setDpts(user.getDpts().replace("[", "").replace("]", ""));
            this.insertDptandRank(user);

        } else {
            if (ObjectUtils.isEmpty(user.getNickname())) {
                user.setNickname(user.getUserName());
            }

            this.updateById(user);
            user.setGrouprank(user.getGrouprank().replace("[", "").replace("]", ""));
            user.setDpts(user.getDpts().replace("[", "").replace("]", ""));
            this.insertDptandRank(user);

        }
        return user;
    }

    @Override
    public User savenormalUser(User user) {

        User contextUser = SystemContextHelper.getContextUser();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        String dptStr = user.getDpts().replace("[", "").replace("]", "");
        String grouprankStr = user.getGrouprank().replace("[", "").replace("]", "");
        
        //更新排序号
        List<Department> departmentList = departmentService.listByIds(Arrays.asList(dptStr.split(",")));
        List<Position> positionList = positionService.listByIds(Arrays.asList(grouprankStr.split(",")));
        String userMinimumPositionSort = String.format(User.USER_TOTAL_SORT_FORMAT, positionList.stream().sorted(Comparator.comparing(Position::getSort)).map(Position::getSort).findFirst().orElse(Position.DEFAULT_POSITION_SORT));
        String userMinimumDepartmentSort = String.format(User.USER_TOTAL_SORT_FORMAT, departmentList.stream().sorted(Comparator.comparing(Department::getSort)).map(Department::getSort).findFirst().orElse(Department.DEFAULT_DEPARTMENT_SORT));
        user.setSort(userMinimumPositionSort + userMinimumDepartmentSort + String.format(User.USER_TOTAL_SORT_FORMAT, Optional.ofNullable(user.getUserSort()).orElse(User.DEFAULT_USER_SORT)));

        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        Map<Integer, String> userLevelConfigMap = paramConfigSystemService.findUserLevelConfigMap();
        if (BaseEntity.invalidPrimaryKey(user.getPkid())) {

            if(systemLevelSwitch){
                user.setUserStatus(UserStatus.authorizing.getValue());
                user.setAuthorizedContent("添加用户");
            }else{
                user.setUserStatus(UserStatus.normal.getValue());
            }

            if (StrUtil.isBlank(user.getNickname())) {
                user.setNickname(user.getUserName());
            }

            user.setUserSex(user.getUserSex() == null ? ConstKit.DEFAULT_TYPE_ZERO : user.getUserSex());
            user.setUserType(UserType.normal.getValue());
            user.setUserPwd(StrUtil.isBlank(user.getUserPwd()) ? paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD) : user.getUserPwd());
            user.setPwdEditDate(new Date());
            this.save(user);
            user.setGrouprank(grouprankStr);
            user.setDpts(dptStr);
            this.insertDptandRank(user);


            //获取业务管理的默认角色
            Role defaultRole = roleService.list(new LambdaQueryWrapperX<Role>().eq(Role::getType, RoleType.common.getValue()).eq(Role::getIsDefault, true)).stream().findAny().orElse(null);

            //判断默认角色数据不为空
            if (defaultRole != null) {
                //导出的新人员保存角色默认为普通人员
                RoleUser defaultRoleUser = new RoleUser();
                defaultRoleUser.setRoleId(defaultRole.getPkid());
                defaultRoleUser.setUserId(user.getPkid());
                roleUserService.save(defaultRoleUser);
            }

            logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.USER_MANAGE.getPermission(), "添加用户");

        } else {

            //获取用户修改前的信息
            User oldUser = getById(user.getPkid());
            //卡片id被清除
            if (oldUser != null && oldUser.getBorrowReturnCardId() != null && user.getBorrowReturnCardId() == null) {
                List<String> cardIDs = new ArrayList<>();
                cardIDs.add(oldUser.getBorrowReturnCardId());
                //解除原卡和人员绑定关系
                updateNodeByBrUserCardID(cardIDs);
            }
            if (ObjectUtils.isEmpty(user.getNickname())) {
                user.setNickname(user.getUserName());
            }
            if (StringUtils.isEmpty(user.getUserPwd())) {
                user.setUserPwd(null);
            }
            oldUser.setUserDetail(userDetailService.findByUserId(oldUser.getPkid()));
            List<Position> oldPositionList = positionService.listByIds(userPositionRelService.lambdaQuery().eq(UserPositionRel::getUserId, oldUser.getPkid()).list().stream().map(UserPositionRel::getPositionId).collect(Collectors.toSet()));
            List<Department> oldDepartmentList = departmentService.listByIds(userDepartmentRelService.lambdaQuery().eq(UserDepartmentRel::getUserId, oldUser.getPkid()).list().stream().map(UserDepartmentRel::getDepartmentId).collect(Collectors.toSet()));
            oldUser.setDptsText(CollUtil.join(oldDepartmentList.stream().map(Department::getName).collect(Collectors.toList()), ","));
            oldUser.setGrouprankText(CollUtil.join(oldPositionList.stream().map(Position::getName).collect(Collectors.toList()), ","));
            oldUser.setEncryptLevelText(Optional.ofNullable(oldUser.getEncryptLevel()).map(userLevelConfigMap::get).orElse(null));

            //获取修改后的信息
            List<Position> newPositionList = positionService.listByIds(Arrays.asList("".concat(user.getGrouprank()).split(",")));
            List<Department> newDepartmentList = departmentService.listByIds(Arrays.asList("".concat(user.getDpts()).split(",")));
            user.setDptsText(CollUtil.join(newDepartmentList.stream().map(Department::getName).collect(Collectors.toList()), ","));
            user.setGrouprankText(CollUtil.join(newPositionList.stream().map(Position::getName).collect(Collectors.toList()), ","));
            user.setEncryptLevelText(Optional.ofNullable(user.getEncryptLevel()).map(userLevelConfigMap::get).orElse(null));
            //获取改变的信息
            String editContent = this.getEditContent(user, oldUser);

            if(systemLevelSwitch && StrUtil.isNotBlank(editContent)){
                user.setUserStatus(UserStatus.authorizing.getValue());
                user.setAuthorizedContent(editContent);
            }else{
                user.setUserStatus(UserStatus.normal.getValue());
            }

            this.updateById(user);
            user.setGrouprank(Optional.ofNullable(user.getGrouprank()).orElse("").replace("[", "").replace("]", ""));
            user.setDpts(Optional.ofNullable(user.getDpts()).orElse("").replace("[", "").replace("]", ""));
            this.insertDptandRank(user);

            logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.USER_MANAGE.getPermission(), "修改用户信息", "修改用户‘"+oldUser.getNickname()+"’的信息，内容如下：" + editContent);
        }

        //保存用户详细信息
        {
            UserDetail userDetail = Optional.ofNullable(user.getUserDetail()).orElseGet(UserDetail::new);
            UserDetail existsUserDetail = Optional.ofNullable(userDetailService.findByUserId(user.getPkid())).orElseGet(UserDetail::new);
            existsUserDetail.setMacCheckClick(userDetail.getMacCheckClick());
            existsUserDetail.setMacCheckUsb(userDetail.getMacCheckUsb());
            existsUserDetail.setUserLanguage(Optional.ofNullable(userDetail.getUserLanguage()).orElse(UserLanguageEnum.chinese.getValue()));
            userDetailService.saveUserDetail(user.getPkid(), existsUserDetail);
        }


        return user;
    }

    @Override
    public User findUserByNickName(String nickName) {
        return userMapper.findUserByNickName(nickName);
    }

    @Override
    public User findNormalUserByNickName(String nickName, List<String> userIds) {
        return userMapper.findNormalUserByNickName(nickName, userIds);
    }

    @Override
    public User getEmcee(String meetingId, String mIdentity) {
        return userMapper.getEmcee(meetingId, mIdentity);
    }

    @Override
    public String getTuserName(String meetingId) {

        String userNames = "";
        Set<String> userIds = topicUserService.lambdaQuery().eq(TopicUser::getMeetingId, meetingId).list().stream().map(TopicUser::getUserId).collect(Collectors.toSet());
        if(CollUtil.isNotEmpty(userIds)){
            List<User> userList = super.lambdaQuery().in(BaseEntity::getPkid, userIds).orderByAsc(User::getSort).list();
            if(CollUtil.isNotEmpty(userList)){
                userNames = CollUtil.join(userList.stream().map(User::getUserName).collect(Collectors.toList()), ",");
            }
        }

        return userNames;
    }

    @Override
    public List<User> findUserByDeptIds(String deptIds, String userStatus, String userTypes, boolean isShowName) {
        Map<String, String> values = new HashMap<>();
        values.put("deptIds", deptIds);
        values.put("userStatus", userStatus);
        values.put("userTypes", userTypes);
        return userMapper.findUserByDeptIds(values, isShowName);
    }

    @Override
    public void delAllRelevance(List<User> user) {
        if (CollectionUtils.isEmpty(user)) {
            return;
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("list", user);
        //批量删除人员参会前后屏显示各参数值
        userMeetingShowValueMapper.delUserIdAll(param);
        //批量删除参会人员
        topicUserMapper.delUserIdAll(param);
        //批量删除会议投票记录
        voteHistoryMapper.delUserIdAll(param);
        //批量删除会议通知人员
        noticeSendeeMapper.delUserIdAll(param);
        //批量删除会议呼叫服务
        shoutSeverMapper.delUserIdAll(param);
        //批量删除meetingRelateUser表 @yhb
        meetingUserMapper.deleteUserIdAll(param);
        //批量删除人员与部门的关联表
        userDepartmentRelMapper.delUserIdAll(param);
    }

    @Override
    public void delAllManageRelevance(List<User> user) {
        if (CollectionUtils.isEmpty(user)) {
            return;
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("list", user);
        roleUserMapper.delAll(param);
        roleRoomRelMapper.delUserIdAll(param);
    }

    @Override
    public List<User> getUsersByName(String userName) {
        return userMapper.getUsersByName(userName);
    }


    @Override
    public User findUserDataByUserCodeAndPwd(String userCode, String userPwd) {
        return userMapper.findUserDataByUserCodeAndPwd(userCode, userPwd);
    }

    @Override
    public User findOneByUserCode(String userCode) {
        return userMapper.findOneUserCode(userCode);
    }


    @Override
    public List<User> findUsersList(Map<String, Object> optionalCondition, List<Integer> userTypes, List<Integer> userStatuses) {
        return userMapper.findUsersList(optionalCondition, userTypes, userStatuses);
    }





    @Override
    public Integer getValidMobileInfo(String phone) {
        Integer result = 0;
//        Example userExample = new Example(User.class);
//        userExample.and().andEqualTo("phone", phone);
//        List<User> users = userMapper.selectByExample(userExample);
        List<User> users = super.list(new LambdaQueryWrapperX<User>()
                .eq(User::getPhone, phone));
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(users)) {
            result = 1;
        }
        return result;
    }

    @Override
    public User dingCallBackAddUserInfo(String dingUserId, String accessToken) {


        UserDetail userDetail = Optional.ofNullable(userDetailService.getOne(new LambdaQueryWrapperX<UserDetail>().eq(UserDetail::getDingUserId, dingUserId))).orElseGet(UserDetail::new);
        User localUser = super.getById(userDetail.getUserId());


        if (ObjectUtils.isEmpty(localUser)) {
            //2.新增用户
            User user = new User();
            //如果是邀请的人员加入 则加入的都是同部门 所以只得到一个dingDeptId就行了
            Long dingDeptId = null;
            //根据id查询钉钉用户详情信息
            OapiUserGetResponse userInfo = dingHelper.getUserInfo(null, dingUserId, accessToken);
            //第一次加入只有一个部门  所以获取下表0的id就行了
            dingDeptId = userInfo.getDepartment().get(0);

            user.setPhone(userInfo.getMobile());
            user.setUserName(userInfo.getName());
            user.setUserCode(user.getUserName());
            user.setNickname(user.getUserName());
            user.setUserStatus(UserStatus.normal.getValue());
            user.setOfficeLocation(userInfo.getWorkPlace());
            user.setEmail(userInfo.getEmail());
            user.setUserType(UserType.normal.getValue());
            user.setUserPwd(MD5Utils.md5(StrUtil.isEmpty(user.getUserPwd()) ? paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD) : user.getUserPwd()));
            user.setUserNamePinyin(StringUtil.nameToPinyin(user.getUserName()));
            user.setUserInitials(StringUtil.getFirstSpell(user.getUserName()));
            userMapper.insert(user);


            //3.插入部门关联表
            Long finalDingDeptId = dingDeptId;
            Department department = departmentService.getOne(new LambdaQueryWrapperX<Department>()
                    .eq(Department::getDingId, finalDingDeptId));
            if (!ObjectUtils.isEmpty(department)) {
                UserDepartmentRel userDepartmentRel = new UserDepartmentRel();
                userDepartmentRel.setUserId(user.getPkid());
                userDepartmentRel.setDepartmentId(department.getPkid());
                userDepartmentRelMapper.insert(userDepartmentRel);
            }
            return user;
        } else {
            return localUser;
        }
    }

    @Override
    public void dingCallBackUpdateUserInfo(String dingUserId, String accessToken) {
        //1.判断本地是否有这个用户
        UserDetail userDetail = Optional.ofNullable(userDetailService.getOne(new LambdaQueryWrapperX<UserDetail>().eq(UserDetail::getDingUserId, dingUserId))).orElseGet(UserDetail::new);
        User localUser = super.getById(userDetail.getUserId());


        if (!ObjectUtils.isEmpty(localUser)) {
            //根据id查询钉钉用户详情信息
            OapiUserGetResponse userInfo = dingHelper.getUserInfo(null, dingUserId, accessToken);
            List<Long> department1 = userInfo.getDepartment();
            localUser.setPhone(userInfo.getMobile());
            localUser.setUserName(userInfo.getName());
            localUser.setNickname(userInfo.getName());
            localUser.setUserStatus(UserStatus.normal.getValue());
            localUser.setEmail(userInfo.getEmail());
            localUser.setUserType(UserType.normal.getValue());
            localUser.setSourceType(UserSourceType.DINGDING.getValue());
            userMapper.updateById(localUser);
            /*先删除当前用户的所有部门关系*/
            userDepartmentRelService.deleteByUserIds(Collections.singletonList(localUser.getPkid()));

            //3.更新部门关联表
            for (Long dingDeptId : department1) {
                Department department = departmentService.getOne(new LambdaQueryWrapperX<Department>()
                        .eq(Department::getDingId, dingDeptId));
                if (!ObjectUtils.isEmpty(department)) {
                    /*如果存在 则 新增关联关系*/
                    UserDepartmentRel userDepartmentRel = new UserDepartmentRel();
                    userDepartmentRel.setUserId(localUser.getPkid());
                    userDepartmentRel.setDepartmentId(department.getPkid());
                    userDepartmentRelMapper.insert(userDepartmentRel);
                } else {
                    throw new OtherException("不存在的部门");
                }
            }
        }
    }

    @Override
    public void dingCallBackDelUserInfo(String dingUserId, String accessToken) {
        //1.判断本地是否有这个用户
        UserDetail userDetail = Optional.ofNullable(userDetailService.getOne(new LambdaQueryWrapperX<UserDetail>().eq(UserDetail::getDingUserId, dingUserId))).orElseGet(UserDetail::new);
        User localUser = super.getById(userDetail.getUserId());

        if (!ObjectUtils.isEmpty(localUser)) {
            userMapper.deleteById(localUser.getPkid());
            userDepartmentRelService.deleteByUserIds(Collections.singletonList(localUser.getPkid()));
            userPositionRelService.deleteByUserid(localUser.getPkid());
        }
    }

    @Override
    public List<User> findUserListByUserIds(List<String> userIds) {
        return userMapper.findUserListByUserIds(userIds);
    }

    @Override
    public List<User> findTopicUserByMeetingId(String meetingId) {
        return userMapper.findTopicUserByMeetingId(meetingId);
    }


    @Override
    public User saveExternalnormalUser(User user) {
        if (BaseEntity.invalidPrimaryKey(user.getPkid())) {


            if (ObjectUtils.isEmpty(user.getNickname())) {
                user.setNickname(user.getUserName());
            }

            user.setUserStatus(UserStatus.normal.getValue());
            user.setUserSex(user.getUserSex() == null ? ConstKit.DEFAULT_TYPE_ZERO : user.getUserSex());
            user.setUserType(UserType.normal.getValue());
            user.setUserPwd(StrUtil.isEmpty(user.getUserPwd()) ? paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD) : MD5Utils.md5(user.getUserPwd()));

            this.save(user);

            user.setDpts(Optional.ofNullable(user.getDpts()).orElse("").replace("[", "").replace("]", ""));
            this.insertDpt(user);

            //获取业务管理的默认角色
            Role defaultRole = roleService.list(new LambdaQueryWrapperX<Role>().eq(Role::getType, RoleType.common.getValue()).eq(Role::getIsDefault, true)).stream().findAny().orElse(null);

            //判断默认角色数据不为空
            if (defaultRole != null) {
                //导出的新人员保存角色默认为普通人员
                RoleUser defaultRoleUser = new RoleUser();
                defaultRoleUser.setRoleId(defaultRole.getPkid());
                defaultRoleUser.setUserId(user.getPkid());
                roleUserService.save(defaultRoleUser);
            }
        } else {

            if (ObjectUtils.isEmpty(user.getNickname())) {
                user.setNickname(user.getUserName());
            }
            user.setUserPwd(StringUtils.isEmpty(user.getUserPwd()) ? null : MD5Utils.md5(user.getUserPwd()));
            this.updateById(user);

            user.setDpts(Optional.ofNullable(user.getDpts()).orElse("").replace("[", "").replace("]", ""));
            this.insertDpt(user);

        }

        return user;
    }

    @Override
    public List<User> findExternalUser(Map<String, Object> param) {
        return userMapper.findExternalUser(param);
    }

    @Override
    public void updateNodeByBrUserCardID(List<String> cardIDs) {
        if (!CollectionUtils.isEmpty(cardIDs)) {
            userMapper.updateNodeByBrUserCardID(cardIDs);
        }
    }


    @Override
    public void updateUserAndDetail(User user, UserDetail userDetail) {

        super.updateById(user);
        userDetailService.saveUserDetail(user.getPkid(), userDetail);
    }


    @Override
    public List<User> findListByRoleIds(List<String> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return new ArrayList<>();
        }
        return userMapper.findListByRoleIds(roleIds);
    }

    @Override
    public boolean validateUserCodeRepetition(String userCode, String userId) {

        User user = userMapper.findOneUserCode(userCode);
        if (user == null) {
            return false;
        } else {
            if (BaseEntity.invalidPrimaryKey(userId)) {
                return true;
            }
            return !user.getPkid().equals(userId);
        }
    }

    @Override
    public User initDefaultSuperAdminData() {



        //默认数据归属超管
        User user = super.getById(User.DEFAULT_SUPER_ADMIN_ID);
        if (user == null) {
            user = new User();
            user.setPkid(User.DEFAULT_SUPER_ADMIN_ID);
            user.setUserName("超级管理员");
            user.setNickname(user.getUserName());
            user.setUserNamePinyin("chaojiguanliyuan");
            user.setUserInitials("CJGLY");
            user.setUserSex(UserSex.secret.getValue());
            user.setSourceType(UserSourceType.MANUAL.getValue());
            user.setUserType(UserType.superManager.getValue());
            user.setUserCode("admin");
            user.setUserPwd("61dc72ac0063b1da50eaf1a651978095");
            user.setCompany("杭州席媒科技有限公司");
            user.setUserStatus(UserStatus.normal.getValue());
            user.setEncryptLevel(CollUtil.getLast(SystemParamConfig.UserLevelOptionConfig.userLevelOptionConfigList).getOptionValue());
            user.setPwdEditDate(new Date());
            user.setSort(User.DEFAULT_SORT);
            super.save(user);

            Role role = roleService.getOne(new LambdaQueryWrapperX<Role>().eq(Role::getCode, DefaultRolePermissionEnum.super_admin.getCode()));
            RoleUser roleUser = new RoleUser();
            roleUser.setUserId(user.getPkid());
            roleUser.setRoleId(role.getPkid());
            roleUserService.save(roleUser);
        }

        return user;
    }


    @Override
    public void initDefaultThreeAdminData() {

        //默认租户
        Tenant defaultTenant = new Tenant();
        defaultTenant.setPkid(Tenant.DEFAULT_TENANT_ID);
        SystemContextHelper.setContextTenant(defaultTenant);

        List<User> threeAdminUserList = super.listByIds(Arrays.asList(User.DEFAULT_XT_ADMIN_ID, User.DEFAULT_SQ_ADMIN_ID, User.DEFAULT_SJ_ADMIN_ID));

        User xtAdmin = threeAdminUserList.stream().filter(e -> e.getPkid().equals(User.DEFAULT_XT_ADMIN_ID)).findFirst().orElse(null);
        if (xtAdmin == null) {
            xtAdmin = new User();
            xtAdmin.setPkid(User.DEFAULT_XT_ADMIN_ID);
            xtAdmin.setUserName("系统管理员");
            xtAdmin.setNickname(xtAdmin.getUserName());
            xtAdmin.setUserNamePinyin("shenjiguanliyuan");
            xtAdmin.setUserInitials("SJGLY");
            xtAdmin.setUserSex(UserSex.secret.getValue());
            xtAdmin.setSourceType(UserSourceType.MANUAL.getValue());
            xtAdmin.setUserType(UserType.systemManager.getValue());
            xtAdmin.setUserCode("xtadmin");
            xtAdmin.setUserPwd("e10adc3949ba59abbe56e057f20f883e");
            xtAdmin.setUserStatus(UserStatus.normal.getValue());
            xtAdmin.setEncryptLevel(CollUtil.getLast(SystemParamConfig.UserLevelOptionConfig.userLevelOptionConfigList).getOptionValue());
            xtAdmin.setPwdEditDate(new Date());
            xtAdmin.setSort(User.DEFAULT_SORT);
            super.save(xtAdmin);

            Role role = roleService.getOne(new LambdaQueryWrapperX<Role>().eq(Role::getCode, DefaultRolePermissionEnum.xt_admin.getCode()));
            RoleUser roleUser = new RoleUser();
            roleUser.setUserId(User.DEFAULT_XT_ADMIN_ID);
            roleUser.setRoleId(role.getPkid());
            roleUserService.save(roleUser);
        }


        User bmAdmin = threeAdminUserList.stream().filter(e -> e.getPkid().equals(User.DEFAULT_SQ_ADMIN_ID)).findFirst().orElse(null);
        if (bmAdmin == null) {
            bmAdmin = new User();
            bmAdmin.setPkid(User.DEFAULT_SQ_ADMIN_ID);
            bmAdmin.setUserName("授权管理员");
            bmAdmin.setNickname(bmAdmin.getUserName());
            bmAdmin.setUserNamePinyin("shouquanguanliyuan");
            bmAdmin.setUserInitials("SQGLY");
            bmAdmin.setUserSex(UserSex.secret.getValue());
            bmAdmin.setSourceType(UserSourceType.MANUAL.getValue());
            bmAdmin.setUserType(UserType.systemManager.getValue());
            bmAdmin.setUserCode("sqadmin");
            bmAdmin.setUserPwd("e10adc3949ba59abbe56e057f20f883e");
            bmAdmin.setUserStatus(UserStatus.normal.getValue());
            bmAdmin.setEncryptLevel(CollUtil.getLast(SystemParamConfig.UserLevelOptionConfig.userLevelOptionConfigList).getOptionValue());
            bmAdmin.setPwdEditDate(new Date());
            bmAdmin.setSort(User.DEFAULT_SORT);
            super.save(bmAdmin);

            Role role = roleService.getOne(new LambdaQueryWrapperX<Role>().eq(Role::getCode, DefaultRolePermissionEnum.sq_admin.getCode()));
            RoleUser roleUser = new RoleUser();
            roleUser.setUserId(User.DEFAULT_SQ_ADMIN_ID);
            roleUser.setRoleId(role.getPkid());
            roleUserService.save(roleUser);
        }

        User sjAdmin = threeAdminUserList.stream().filter(e -> e.getPkid().equals(User.DEFAULT_SJ_ADMIN_ID)).findFirst().orElse(null);
        if (sjAdmin == null) {
            sjAdmin = new User();
            sjAdmin.setPkid(User.DEFAULT_SJ_ADMIN_ID);
            sjAdmin.setUserName("审计管理员");
            sjAdmin.setNickname(sjAdmin.getUserName());
            sjAdmin.setUserNamePinyin("shenjiguanliyuan");
            sjAdmin.setUserInitials("SJGLY");
            sjAdmin.setUserSex(UserSex.secret.getValue());
            sjAdmin.setSourceType(UserSourceType.MANUAL.getValue());
            sjAdmin.setUserType(UserType.systemManager.getValue());
            sjAdmin.setUserCode("sjadmin");
            sjAdmin.setUserPwd("e10adc3949ba59abbe56e057f20f883e");
            sjAdmin.setUserStatus(UserStatus.normal.getValue());
            sjAdmin.setEncryptLevel(CollUtil.getLast(SystemParamConfig.UserLevelOptionConfig.userLevelOptionConfigList).getOptionValue());
            sjAdmin.setPwdEditDate(new Date());
            sjAdmin.setSort(User.DEFAULT_SORT);
            super.save(sjAdmin);
            //给三元角色设置授权
            Role role = roleService.getOne(new LambdaQueryWrapperX<Role>().eq(Role::getCode, DefaultRolePermissionEnum.sj_admin.getCode()));
            RoleUser roleUser = new RoleUser();
            roleUser.setUserId(User.DEFAULT_SJ_ADMIN_ID);
            roleUser.setRoleId(role.getPkid());
            roleUserService.save(roleUser);
        }






    }

    @Override
    public IPage<User> getSelectorUsers(SelectorUsersDTO selectorUsersDTO) {
        //仅获取会务人员
        if (selectorUsersDTO.getOnlyMeetingServiceUser()) {
            // 获取会务角色
            Role role = roleService.getRoleByCode(ConstKit.MEETING_ADMIN_ROLE_CODE);
            Set<String> userIds = this.findListByRoleIds(Collections.singletonList(role.getPkid())).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());

            if (CollUtil.isEmpty(userIds)) {
                return new Page<>();
            }
            selectorUsersDTO.setUserIds(userIds);
        }

        //用户状态条件
        List<Integer> userStatuses = Collections.singletonList(UserStatus.normal.getValue());
        selectorUsersDTO.setUserStatuses(userStatuses);
        selectorUsersDTO.setExcludeUserIds(User.ADMIN_IDS);

        IPage<User> page = new Page<>(selectorUsersDTO.getPageNo(), selectorUsersDTO.getPageSize());
        IPage<User> userPageList = userMapper.findPageByParams(page, selectorUsersDTO);

        return userPageList.convert(e -> {
            e.setEncryptLevelText(paramConfigSystemService.getUserEncryptName(e.getEncryptLevel()));
            return e;
        });
    }


    @Override
    public User initDefaultMeetingServiceData() {


        //如果已经有会务则
        Role meetingServiceRoleList = roleService.getRoleByCode(ConstKit.MEETING_ADMIN_ROLE_CODE);
        List<RoleUser> meetingServiceRoleUserList = roleUserService.list(new LambdaQueryWrapperX<RoleUser>().in(RoleUser::getRoleId, meetingServiceRoleList.getPkid()));
        if (CollUtil.isNotEmpty(meetingServiceRoleUserList)) {
            log.warn("创建默认会议室管理员中止，已存在会务角色用户");
            return null;
        }

        String userDefaultPassword = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD);

        //初始化一个会务用户
        User user = super.list(new LambdaQueryWrapperX<User>().eq(User::getUserCode, "hysadmin")).stream().findFirst().orElse(null);
        if (user == null) {

            Role role = roleService.list(new LambdaQueryWrapperX<Role>().eq(Role::getCode, DefaultRolePermissionEnum.meeting_service.getCode())).stream().findFirst().orElse(null);

            if (role != null) {
                user = new User();
                user.setUserName("会议室管理员");
                user.setNickname(user.getUserName());
                user.setUserNamePinyin("hysguanliyuan");
                user.setUserInitials("HYSGLY");
                user.setUserSex(UserSex.secret.getValue());
                user.setSourceType(UserSourceType.MANUAL.getValue());
                user.setUserType(UserType.normal.getValue());
                user.setUserCode("hysadmin");
                user.setUserPwd(userDefaultPassword);
                user.setCompany("杭州席媒科技有限公司");
                user.setUserStatus(UserStatus.normal.getValue());
                user.setEncryptLevel(CollUtil.getLast(SystemParamConfig.UserLevelOptionConfig.userLevelOptionConfigList).getOptionValue());
                user.setPwdEditDate(new Date());
                user.setSort(User.DEFAULT_SORT);
                super.save(user);

                UserDetail userDetail = new UserDetail();
                userDetail.setUserLanguage(UserLanguageEnum.chinese.getValue());
                userDetailService.saveUserDetail(user.getPkid(), userDetail);

                RoleUser roleUser = new RoleUser();
                roleUser.setUserId(user.getPkid());
                roleUser.setRoleId(role.getPkid());
                roleUserService.save(roleUser);
            } else {
                log.warn("创建默认会议室管理员失败，因未获取到会务角色");
            }

        }

        return user;
    }


    @Override
    public IPage<User> getUserByOutTime(Map<String, Object> params, int pageNo, int pageSize) {
        IPage<User> page = new Page<>(pageNo, pageSize);
        IPage<User> users = userMapper.selectLikeByOutTime(page, params);
        return users;
    }

    @Override
    public Integer updateUnbindSecureLogin(String userId) {
        return userMapper.updateUnbindSecureLogin(userId);
    }



    public List<String> changeUnbindSecureLoginLog(JSONObject params){
        List<String> list = new ArrayList<>();
        String userId = params.getString("userId");
        User contextUser = SystemContextHelper.getContextUser();
        User user = this.getById(userId);
        StringBuffer unbindUser = new StringBuffer();
        unbindUser.append("管理员用户：’" + contextUser.getUserName() + "‘ 解除了登录错误超过次数限制的用户：‘"+user.getUserName()+"’");
        String title = "解绑登录超过次数限制的用户";
        String data = unbindUser.toString();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> deleteUserLog(JSONObject params){
        List<String> list = new ArrayList<>();
        List deleteIds = params.getObject("deleteIds", List.class);
        // 日志详情
        StringBuffer detailedLog = new StringBuffer("删除人员名称：");
        if(deleteIds.size()>0){
            for(Object i : deleteIds){
                User user = this.getById(String.valueOf(i));
                detailedLog.append(user.getUserName()+"("+paramConfigSystemService.getUserEncryptName(user.getEncryptLevel())+")，");
            }
            detailedLog.deleteCharAt(detailedLog.length()-1);
        }
        String title = "删除人员";
        String data = detailedLog.toString();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> setRoleLog(JSONObject params){
        List<String> list = new ArrayList<>();
        String title = "";
        String data = "";
        String userId = params.getString("userId");
        List<Integer> role = params.getObject("role", List.class);
        User currUserName = this.getById(userId);
        List<String> roleNameByUserId = roleService.findRoleNameByUserId(userId);
        List<String> roleName = new ArrayList<>();
        for (Integer roleId : role){
            Role role1 = roleService.getById(roleId);
            roleName.add(role1.getName());
        }

        if(role.isEmpty()){
            title = "为用户分配角色";
            data = "取消用户角色";
            //logCenterService.insertLog(request,  null, currSysUser().getPkid(), LogEvent.edit, LogLevel.info.getValue(), "User", "为用户分配角色", "取消用户角色");
        }else{
            StringBuffer dateile = new StringBuffer("修改用户"+currUserName.getNickname()+"的角色：");
            dateile.append("由"+org.apache.commons.lang.StringUtils.join(roleNameByUserId,"、"));
            dateile.append("改为" + org.apache.commons.lang.StringUtils.join(roleName,"、"));
            title = "为用户分配角色";
            data = dateile.toString();
            //logCenterService.insertLog(request,  null, currSysUser().getPkid(), LogEvent.edit, LogLevel.info.getValue(), "User", "为用户分配角色", dateile.toString());
        }
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> importUserLog(JSONObject params){
        List<String> list = new ArrayList<>();
        JSONArray importData = params.getJSONArray("importData");
        String title = "导入人员数据";
        StringBuilder data = new StringBuilder("新建");
        for (int i = 0; i < importData.size(); i++) {
            JSONObject userDataJson = importData.getJSONObject(i);
            String name = userDataJson.getString("name");
            Integer encryptLevel;
            try {
                String encryptLevelString = userDataJson.getString("encryptLevel");
                encryptLevel = paramConfigSystemService.getMeetingEncryptCode(encryptLevelString);
            } catch (NumberFormatException e) {
                encryptLevel = 1;
            }
            if(encryptLevel == null){
                data.append(name);
            }else{
                data.append(name).append("(").append(paramConfigSystemService.getUserEncryptName(encryptLevel)).append(");");
            }
        }
        list.add(title);
        list.add(data.toString());
        return list;
    }

    public List<String> changPwdLog(JSONObject params){
        List<String> list = new ArrayList<>();
        String userId = params.getString("userId");
        User user = this.getById(userId);
        String title = "修改用户密码";
        String data = "修改"+user.getUserName()+"密码";
        list.add(title);
        list.add(data);
        return list;
    }

    @Override
    public List<String> updateUserStatusLog(JSONObject params) {

        List<String> list = new ArrayList<>();
        List<String> userIds = Optional.ofNullable(params.getJSONArray("userIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        Integer status = params.getInteger("status");
        String statusName = UserStatus.getNameByValue(status);
        List<User> userList = this.lambdaQuery().in(BaseEntity::getPkid, userIds).list();
        String title = "修改用户状态";
        String data = MessageFormat.format("将用户：{0}的状态修改为：{1}", CollUtil.join(userList.stream().map(User::getNickname).collect(Collectors.toSet()), "、"), statusName);
        list.add(title);
        list.add(data);
        return list;
    }

    @Override
    public void updateBatchAuthorize(Integer status, String authorizedRemark) {

        User contextUser = SystemContextHelper.getContextUser();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        List<User> userList = super.lambdaQuery().eq(User::getUserStatus, UserStatus.authorizing.getValue()).list();
        if(CollUtil.isEmpty(userList)){
            return;
        }
        List<String> userNames = userList.stream().map(User::getNickname).collect(Collectors.toList());
        String logInfo = MessageFormat.format("批量授权用户：{0}，授权状态：{1}，授权备注：{2}", CollUtil.join(userNames, "、"), UserStatus.getNameByValue(status), authorizedRemark);
        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.USER_MANAGE.getPermission(), "批量授权用户", logInfo);

        Set<String> userIds = userList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        super.update(new LambdaUpdateWrapper<User>().in(BaseEntity::getPkid, userIds).set(User::getUserStatus, status).set(User::getAuthorizedRemark, authorizedRemark));
    }


    public String getEditContent(User newUser, User oldUser) {
        StringBuffer editContent = new StringBuffer();
        UserDetail oldUserDetail = Optional.ofNullable(oldUser.getUserDetail()).orElseGet(UserDetail::new);
        UserDetail newUserDetail = Optional.ofNullable(newUser.getUserDetail()).orElseGet(UserDetail::new);
        List<String> tempList = Collections.singletonList("空");

        String oldUserName = StrUtil.isBlank(oldUser.getUserName()) ? "空" : oldUser.getUserName();
        String newUserName = StrUtil.isBlank(newUser.getUserName()) ? "空" : newUser.getUserName();
        if (!oldUserName.equals(newUserName)) {
            editContent.append("用户名称由：“" + oldUserName + "”修改为：“" + newUserName + "”；\n");
        }

        String oldUserCode = StrUtil.isBlank(oldUser.getUserCode()) ? "空" : oldUser.getUserCode();
        String newUserCode = StrUtil.isBlank(newUser.getUserCode()) ? "空" : newUser.getUserCode();
        if (!oldUserCode.equals(newUserCode)) {
            editContent.append("人员账户由：“" + oldUserCode + "”修改为：“" + newUserCode + "”；\n");
        }

        String oldPhone = StrUtil.isBlank(oldUser.getPhone()) ? "空" : oldUser.getPhone();
        String newPhone = StrUtil.isBlank(newUser.getPhone()) ? "空" : newUser.getPhone();
        if (!oldPhone.equals(newPhone)) {
            editContent.append("电话号码由：“" + oldPhone + "”修改为：“" + newPhone + "”；\n");
        }

        String oldNickname = StrUtil.isBlank(oldUser.getNickname()) ? "空" : oldUser.getNickname();
        String newNickname = StrUtil.isBlank(newUser.getNickname()) ? "空" : newUser.getNickname();
        if (!oldNickname.equals(newNickname)) {
            editContent.append("人员昵称由：“" + oldNickname + "”修改为：“" + newNickname + "”；\n");
        }

        String oldEncryptLevel = StrUtil.isBlank(oldUser.getEncryptLevelText()) ? "空" : oldUser.getEncryptLevelText();
        String newEncryptLevel = StrUtil.isBlank(newUser.getEncryptLevelText()) ? "空" : newUser.getEncryptLevelText();
        if (!oldEncryptLevel.equals(newEncryptLevel)) {
            editContent.append("人员密级由：“" + oldEncryptLevel + "”修改为：“" + newEncryptLevel + "”；\n");
        }

        String oldUserSex = Optional.ofNullable(oldUser.getUserSex()).map(UserSex::getNameByCode).orElse("空");
        String newUserSex = Optional.ofNullable(newUser.getUserSex()).map(UserSex::getNameByCode).orElse("空");
        if (!oldUserSex.equals(newUserSex)) {
            editContent.append("用户性别由：“" + oldUserSex + "”修改为：“" + newUserSex + "”；\n");
        }

        String oldUserLanguage = Optional.ofNullable(oldUserDetail.getUserLanguage()).map(UserLanguageEnum::getNameByCode).orElse("空");
        String newUserLanguage = Optional.ofNullable(newUserDetail.getUserLanguage()).map(UserLanguageEnum::getNameByCode).orElse("空");
        if (!oldUserLanguage.equals(newUserLanguage)) {
            editContent.append("用户语言由：“" + oldUserLanguage + "”修改为：“" + newUserLanguage + "”；\n");
        }

        String oldCompany = StrUtil.isBlank(oldUser.getCompany()) ? "空" : oldUser.getCompany();
        String newCompany = StrUtil.isBlank(newUser.getCompany()) ? "空" : newUser.getCompany();
        if (!oldCompany.equals(newCompany)) {
            editContent.append("隶属公司由：“" + oldCompany + "”修改为：“" + newCompany + "”；\n");
        }

        String oldUserRank = StrUtil.isBlank(oldUser.getUserRank()) ? "空" : oldUser.getUserRank();
        String newUserRank = StrUtil.isBlank(newUser.getUserRank()) ? "空" : newUser.getUserRank();
        if (!oldUserRank.equals(newUserRank)) {
            editContent.append("职务由：“" + oldUserRank + "”修改为：“" + newUserRank + "”；\n");
        }


        List<String> oldUserDepartment = Optional.ofNullable(oldUser.getDptsText()).filter(StrUtil::isNotBlank).map(e -> Arrays.stream(e.split(",")).sorted().collect(Collectors.toList())).orElse(tempList);
        List<String> newUserDepartment = Optional.ofNullable(newUser.getDptsText()).filter(StrUtil::isNotBlank).map(e -> Arrays.stream(e.split(",")).sorted().collect(Collectors.toList())).orElse(tempList);
        if (!CollUtil.isEqualList(oldUserDepartment, newUserDepartment)) {
            editContent.append("所属部门由：“" + CollUtil.join(oldUserDepartment, "、") + "”修改为：“" + CollUtil.join(newUserDepartment, "、") + "”；\n");
        }

        List<String> oldUserPosition = Optional.ofNullable(oldUser.getGrouprankText()).filter(StrUtil::isNotBlank).map(e -> Arrays.stream(e.split(",")).sorted().collect(Collectors.toList())).orElse(tempList);
        List<String> newUserPosition = Optional.ofNullable(newUser.getGrouprankText()).filter(StrUtil::isNotBlank).map(e -> Arrays.stream(e.split(",")).sorted().collect(Collectors.toList())).orElse(tempList);
        if (!CollUtil.isEqualList(oldUserPosition, newUserPosition)) {
            editContent.append("职位由：“" + CollUtil.join(oldUserPosition, "、") + "”修改为：“" + CollUtil.join(newUserPosition, "、") + "”；\n");
        }

        String oldMacCheckClick =  StrUtil.isBlank(oldUserDetail.getMacCheckClick()) ? "空" : oldUserDetail.getMacCheckClick();
        String newMacCheckClick = StrUtil.isBlank(newUserDetail.getMacCheckClick()) ? "空" : newUserDetail.getMacCheckClick();
        if (!oldMacCheckClick.equals(newMacCheckClick)) {
            editContent.append("离线登录设备由：“" + oldMacCheckClick + "”修改为：“" + newMacCheckClick + "”；\n");
        }

        String oldMacCheckUsb =  StrUtil.isBlank(oldUserDetail.getMacCheckUsb()) ? "空" : oldUserDetail.getMacCheckUsb();
        String newMacCheckUsb = StrUtil.isBlank(newUserDetail.getMacCheckUsb()) ? "空" : newUserDetail.getMacCheckUsb();
        if (!oldMacCheckUsb.equals(newMacCheckUsb)) {
            editContent.append("设备检测地址由：“" + oldMacCheckUsb + "”修改为：“" + newMacCheckUsb + "”；\n");
        }

        String oldBorrowReturnCardId =  StrUtil.isBlank(oldUser.getBorrowReturnCardId()) ? "空" : oldUser.getBorrowReturnCardId();
        String newBorrowReturnCardId = StrUtil.isBlank(newUser.getBorrowReturnCardId()) ? "空" : newUser.getBorrowReturnCardId();
        if (!oldBorrowReturnCardId.equals(newBorrowReturnCardId)) {
            editContent.append("借阅卡ID由：“" + oldBorrowReturnCardId + "”修改为：“" + newBorrowReturnCardId + "”；\n");
        }

        String oldUserSort = Optional.ofNullable(oldUser.getSort()).map(e -> User.getRealUserSort(e).toString()).orElse("空");
        String newUserSort = Optional.ofNullable(newUser.getUserSort()).map(String::valueOf).orElse("空");
        if (!oldUserSort.equals(newUserSort)) {

            editContent.append("排序由：“" + oldUserSort + "”修改为：“" + newUserSort + "”；\n");
        }

        String oldContactInfo =  StrUtil.isBlank(oldUser.getContactInfo()) ? "空" : oldUser.getContactInfo();
        String newContactInfo = StrUtil.isBlank(newUser.getContactInfo()) ? "空" : newUser.getContactInfo();
        if (!oldContactInfo.equals(newContactInfo)) {
            editContent.append("联系信息由：“" + oldContactInfo + "”修改为：“" + newContactInfo + "”；\n");
        }

        String oldEmail =  StrUtil.isBlank(oldUser.getEmail()) ? "空" : oldUser.getEmail();
        String newEmail = StrUtil.isBlank(newUser.getEmail()) ? "空" : newUser.getEmail();
        if (!oldEmail.equals(newEmail)) {
            editContent.append("人员邮箱由：“" + oldEmail + "”修改为：“" + newEmail + "”；\n");
        }

        if(editContent.length() > 0){
            return editContent.toString();
        }
        return null;
    }


    /**
     * 重置指定用户的职位排序号
     * @param userIds
     * @author chenjc
     * @date 2025-07-23 16:41
     */
    public void resetUserPositionSort(List<String> userIds){

        if(CollUtil.isEmpty(userIds)){
            return;
        }
        Map<String, User> userMap = super.getMapByIds(userIds);

        List<UserPositionRel> userPositionRelList = userPositionRelService.lambdaQuery().in(UserPositionRel::getUserId, userIds).list();
        //获取被解除关系后的用户的所有职位，并设置其职位排序号为剩余职位中最小的职位
        Map<String, List<UserPositionRel>> userPositionRelMap = userPositionRelService.lambdaQuery().in(UserPositionRel::getUserId, userPositionRelList.stream().map(UserPositionRel::getUserId).collect(Collectors.toSet())).list().stream().collect(Collectors.groupingBy(UserPositionRel::getUserId));
        Map<String, Position> positionMap = positionService.getMapByIds(userPositionRelMap.values().stream().flatMap(Collection::stream).map(UserPositionRel::getPositionId).collect(Collectors.toSet()));

        for (String userId : userIds) {
            User user = userMap.get(userId);
            String userMinimumPositionSort = String.format(User.USER_TOTAL_SORT_FORMAT, Optional.ofNullable(userPositionRelMap.get(userId)).orElse(Collections.emptyList()).stream().map(e -> positionMap.get(e.getPositionId())).filter(Objects::nonNull).sorted(Comparator.comparing(Position::getSort)).map(Position::getSort).findFirst().orElse(Position.DEFAULT_POSITION_SORT));
            String newUserSort = StrUtil.replace(user.getSort(), 0, 4, userMinimumPositionSort);
            super.lambdaUpdate().set(User::getSort, newUserSort).eq(BaseEntity::getPkid, userId).update();
        }

    }

    /**
     * 重置指定用户的部门排序号
     * @param userIds
     * @author chenjc
     * @date 2025-07-23 16:41
     */
    public void resetUserDepartmentSort(List<String> userIds){

        if(CollUtil.isEmpty(userIds)){
            return;
        }

        Map<String, User> userMap = super.getMapByIds(userIds);

        List<UserDepartmentRel> userDepartmentRelList = userDepartmentRelService.lambdaQuery().in(UserDepartmentRel::getUserId, userIds).list();
        Map<String, List<UserDepartmentRel>> userDepartmentRelListMap = userDepartmentRelService.lambdaQuery().in(UserDepartmentRel::getUserId, userDepartmentRelList.stream().map(UserDepartmentRel::getUserId).collect(Collectors.toSet())).list().stream().collect(Collectors.groupingBy(UserDepartmentRel::getUserId));
        Map<String, Department> departmentMap = departmentService.getMapByIds(userDepartmentRelListMap.values().stream().flatMap(Collection::stream).map(UserDepartmentRel::getDepartmentId).collect(Collectors.toSet()));
        for (String userId : userIds) {
            User user = userMap.get(userId);
            String userMinimumDepartmentSort = String.format(User.USER_TOTAL_SORT_FORMAT, Optional.ofNullable(userDepartmentRelListMap.get(userId)).orElse(Collections.emptyList()).stream().map(e -> departmentMap.get(e.getDepartmentId())).filter(Objects::nonNull).sorted(Comparator.comparing(Department::getSort)).map(Department::getSort).findFirst().orElse(Department.DEFAULT_DEPARTMENT_SORT));
            String newUserSort = StrUtil.replace(user.getSort(), 4, 8, userMinimumDepartmentSort);
            super.lambdaUpdate().set(User::getSort, newUserSort).eq(BaseEntity::getPkid, userId).update();
        }


    }
}
