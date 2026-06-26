package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.mapper.TopicUserMapper;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.screenlayout.service.impl.LayoutTemplateServiceImpl;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.Position;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.*;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteHistory;
import com.deskmedia.business.vote.service.VoteHistoryService;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.dto.UserDataClassDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.IUtils;
import com.deskmedia.utils.UUIDUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.listener.Topic;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
public class TopicUserServiceImpl extends BaseServiceImpl<TopicUserMapper, TopicUser> implements TopicUserService {

    @Autowired
    private TopicUserMapper topicUserMapper;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private UserService userService;
    @Autowired
    private LayoutTemplateServiceImpl layoutTemplateService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private WhiteboardRecordService whiteboardRecordService;
    @Autowired
    private VoteService voteService;
    @Autowired
    private VoteHistoryService voteHistoryService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private CommentImageService commentImageService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private NodeService nodeService;

    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;


    @Override
    public List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndUserId(String meetingId, String topicId, String userId) {
        return topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, topicId, userId);
    }

    @Override
    public List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndUserIds(String meetingId, String topicId, List<String> userIds) {
        return topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserIds(meetingId, topicId, userIds);
    }

    @Override
    public TopicUser findApiNodeJoinUserInfo(String meetingId, String topicId, String nodeId) {
        return topicUserMapper.findApiNodeJoinUserInfo(meetingId, topicId, nodeId);
    }

    @Override
    public List<TopicUser> getTopicUsers(String meetingID, String topicID) {
//        TopicUser topicUser = new TopicUser();
//        topicUser.setMeetingId(meetingID);
//        topicUser.setTopicId(topicID);
        return topicUserMapper.selectList(new LambdaQueryWrapperX<TopicUser>().eq(TopicUser::getMeetingId, meetingID).eq(TopicUser::getTopicId, topicID));
    }


    @Override
    public List<String> saveUserLayout(List<UserDataClassDTO> userLayoutList, String meetingID, String topicID, String tempSavPath, String uploadRoot, String location, String uploadUrl) throws OtherException, IOException, InterruptedException {


        LambdaQueryWrapperX<MeetingTopic> meetingTopicLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        meetingTopicLambdaQueryWrapperX.eq(MeetingTopic::getMeetingId, meetingID);
        meetingTopicLambdaQueryWrapperX.orderByAsc(MeetingTopic::getSort, BaseEntity::getCreateTime);

        // 获取当前会议议题集合
        List<MeetingTopic> topicList = meetingTopicService.list(meetingTopicLambdaQueryWrapperX);
        // 获取第一个议题
        MeetingTopic meetingFirstTopic = topicList.stream().findFirst().orElse(null);

        if (meetingFirstTopic == null) {
            throw new OtherException("未获取到会议议题，请刷新后重试");
        }

        // 调动人员id列表
        List<String> userIds = new ArrayList<>();

        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingID);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        //获取所有角色信息
        List<Role> roles = roleService.list();
        roles = roles.stream().sorted(Comparator.comparing(Role::getIsDefault, Comparator.reverseOrder())).collect(Collectors.toList());
        //获取客户端默认角色
        Role defaultBeforeRole = roles.stream().filter(thisRole -> ObjectUtil.equal(RoleType.customer.getValue(), thisRole.getType())).findFirst().get();

        //获取人员信息
        List<String> allUserIds = userLayoutList.stream().map(UserDataClassDTO::getUserID).distinct().collect(Collectors.toList());
        List<User> userList = userService.findByIds(allUserIds);
        //获取议题人员信息
        List<TopicUser> topicUsers = topicUserMapper.findMeetingTopicUserData(meetingID, null, allUserIds);

        List<Role> finalRoles = roles;
        for (UserDataClassDTO userDataClassDTO : userLayoutList) {
            if ("INIT".equals(userDataClassDTO.os)) {
                continue;
            }
            //修改或添加人员布局
            else if ("EDIT_".equals(userDataClassDTO.os) || "ADD_".equals(userDataClassDTO.os)) {
                DecimalFormat decimalFormat = new DecimalFormat("0.00");
                String layoutPoint = decimalFormat.format(userDataClassDTO.personLayout.pointX) + "," + decimalFormat.format(userDataClassDTO.personLayout.pointY);

                for (MeetingTopic meetingTopic : topicList) {
                    // 查询所有符合条件的数据
                    List<TopicUser> topicUserList = topicUsers.stream().filter(thisTopUser -> ObjectUtils.nullSafeEquals(thisTopUser.getTopicId(), meetingTopic.getPkid())
                            && ObjectUtils.nullSafeEquals(thisTopUser.getUserId(), userDataClassDTO.userID)).collect(Collectors.toList());

                    //当前议题是否加入本次排座
                    boolean isRanked = false;
                    //会议模式下所有议题的布局一致，每个议题都重新参与投票
                    if (isMeetingUnit) {
                        isRanked = true;
                    }
                    //议题模式下
                    else {
                        //当前议题排序
                        if (topicID.equals(meetingTopic.getPkid())) {
                            isRanked = true;
                        }
                        //非当前议题
                        else {
                            //修改的是第一个议题，且当前议题没有手动排座过
                            if (topicID.equals(meetingFirstTopic.getPkid()) && !meetingTopic.getRowSeat()) {
                                isRanked = true;
                            }
                        }
                    }

                    // 解决查询数据会有多条的情况，把查询的数据根据pkid排序取第一个，把其他的删除掉，因为不存在议题下存在多个相同的人员
                    TopicUser topicuser = null;

                    // 判断数据是否不为空并且一条数据
                    if (CollectionUtil.isNotEmpty(topicUserList) && topicUserList.size() == ConstKit.DEFAULT_TYPE_ONE) {
                        // 获取一条数据
                        topicuser = topicUserList.get(ConstKit.DEFAULT_TYPE_ZERO);
                        // 判断数据不为空并且大于一条数据的
                    } else if (CollectionUtil.isNotEmpty(topicUserList) && topicUserList.size() > ConstKit.DEFAULT_TYPE_ONE) {
                        // 进行PKId降序排序操作获取第一条数据并删除其他的数据
                        List<TopicUser> topicUserList1 = topicUserList.stream().sorted(Comparator.comparing(BaseEntity::getPkid, Comparator.reverseOrder())).collect(Collectors.toList());
                        // 获取第一条数据
                        topicuser = topicUserList1.get(ConstKit.DEFAULT_TYPE_ZERO);
                        // 移除获取到的数据
                        topicUserList1.remove(ConstKit.DEFAULT_TYPE_ZERO);
                        // 获取id集合
                        List<String> topicUserIds = topicUserList1.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
                        // 删除其他数据
                        topicUserService.removeByIds(topicUserIds);
                    }

                    if (isRanked && topicuser != null) {
                        // 修改
                        topicuser.setNodeId(userDataClassDTO.nodeID);
                        topicuser.setUserLayoutPoint(layoutPoint);

                        //入座前先移除该座位上的用户
                        if(BaseEntity.validPrimaryKey(userDataClassDTO.nodeID)){
                            Map<String, Object> params = new HashMap<>();
                            params.put("nodeIds", Collections.singletonList(userDataClassDTO.nodeID));
                            params.put("meetingIds", Collections.singletonList(meetingID));
                            params.put("topicIds", Collections.singletonList(meetingTopic.getPkid()));
                            this.updateNodeIdToNullByParam(params);
                        }


                        super.updateById(topicuser);
                    }

                    // 添加 当前议题下添加人员同步到其他议题
                    if ("ADD_".equals(userDataClassDTO.os) && topicuser == null && isRanked) {
                        // 新增
                        topicuser = new TopicUser();
                        topicuser.setMeetingId(meetingID);
                        topicuser.setTopicId(meetingTopic.getPkid());
                        topicuser.setUserId(userDataClassDTO.userID);
                        //查询user
                        User user = userList.stream().filter(thisUser -> ObjectUtils.nullSafeEquals(thisUser.getPkid(), userDataClassDTO.userID)).findFirst().get();
                        topicuser.setUser(user);
                        //查询role
                        Role role = finalRoles.stream().filter(thisRole -> ObjectUtils.nullSafeEquals(thisRole.getPkid(), userDataClassDTO.roleID)).findFirst().get();
                        //获取客户端默认角色
                        topicuser.setRole(role);
                        topicuser.setParticipantsType(role == null ? defaultBeforeRole.getPkid() : role.getPkid());
                        topicuser.setUserLayoutPoint(layoutPoint);


                        // 则添加议题人员
                        topicuser.setNodeId(userDataClassDTO.nodeID);
                        // 创建时间
                        topicuser.setCreateTime(new Date());

                        //入座前先移除该座位上的用户
                        if(BaseEntity.validPrimaryKey(userDataClassDTO.nodeID)){
                            Map<String, Object> params = new HashMap<>();
                            params.put("nodeIds", Collections.singletonList(userDataClassDTO.nodeID));
                            params.put("meetingIds", Collections.singletonList(meetingID));
                            params.put("topicIds", Collections.singletonList(meetingTopic.getPkid()));
                            this.updateNodeIdToNullByParam(params);
                        }

                        // 保存议题人员数据
                        super.save(topicuser);

                    }
                }
            }
            //删除人员
            else if ("DEL_".equals(userDataClassDTO.os)) {
                for (MeetingTopic meetingTopic : topicList) {
                    //当前议题是否加入本次排座
                    boolean isRanked = false;
                    //会议模式下所有议题的布局一致，每个议题都重新参与投票
                    if (isMeetingUnit) {
                        isRanked = true;
                    }
                    //议题模式下
                    else {
                        //当前议题排序
                        if (topicID.equals(meetingTopic.getPkid())) {
                            isRanked = true;
                        }
                        //非当前议题
                        else {
                            //修改的是第一个议题，且当前议题没有手动排座过
                            if (topicID.equals(meetingFirstTopic.getPkid()) && !meetingTopic.getRowSeat()) {
                                isRanked = true;
                            }
                        }
                    }

                    // 判断是否删除
                    if (isRanked) {
                        topicUserService.removeByIds(topicUsers.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));
                    }
                }
            }
            userIds.add(userDataClassDTO.userID);
        }

        if (!userIds.isEmpty()) {
            updateMeetingJoinUserNum(meetingID);
            // 向导排座不算次数；中控第一次排座同步到其他议题，后面不同步
            if ("control".equals(location) && MeetingUnitEnum.topic.equals(meetingUnitConfig)) {
                // 将当前议题设为已调整
                MeetingTopic meetingTopic = meetingTopicService.getById(topicID);
                meetingTopic.setRowSeat(true);
                meetingTopicService.updateById(meetingTopic);
            }
        }

        return userIds;
    }

    /**
     * 桌牌刷新
     *
     * @param topicUserList  会议参会人员信息
     * @param userLayoutList 会议人员布局信息
     * @param meetingId      会议ID
     * @param topicId        　议题ID
     * @param imgSavePath    　图片保存路径
     * @param rootPath
     * @param uploadUrl
     * @return void
     * @author zhuzhengshuai
     * @date 2024/9/26
     */
    public void refreshTableNode(List<TopicUser> topicUserList, List<UserDataClassDTO> userLayoutList, String meetingId, String topicId, String imgSavePath, String rootPath, String uploadUrl) {
        //变更的参会人员信息
        List<TopicUser> editUsers = new ArrayList<>();
        //刷空白图的设备信息
        List<String> noPeopleNodeIds = new ArrayList<>();

        //比较原有议题人员终端数据以及最新布局的人员终端数据
        for (TopicUser topicUser : topicUserList) {
            UserDataClassDTO userDataClass = userLayoutList.stream().filter(userLayout -> ObjectUtil.equal(topicUser.getUserId(), userLayout.getUserID())).findFirst().get();
            //最新布局的人员终端ID与原有不一致则表示有变动需要重新刷图
            if (!ObjectUtil.equal(userDataClass.getNodeID(), topicUser.getNodeId())) {
                if (ObjectUtil.isNotNull(topicUser.getNodeId()) && !StringUtils.equals(topicUser.getNodeId(), "0")) {
                    noPeopleNodeIds.add(topicUser.getNodeId());
                }

                if (StringUtils.isNotEmpty(userDataClass.getNodeID()) && !StringUtils.equals(userDataClass.getNodeID(), "0")) {
                    topicUser.setNodeId(userDataClass.getNodeID());
                    editUsers.add(topicUser);
                }
            }
        }

        //空白图设备筛选
        List<String> nodeIds = editUsers.stream().map(TopicUser::getNodeId).collect(Collectors.toList());
        noPeopleNodeIds = noPeopleNodeIds.stream().filter(nodeId -> !nodeIds.contains(nodeId)).collect(Collectors.toList());

        // 生成人员前后屏
        List<String> finalNoPeopleNodeIds = noPeopleNodeIds;
        new Thread(() -> {
            layoutTemplateService.createLayoutTemp(editUsers, finalNoPeopleNodeIds, meetingId, topicId, imgSavePath, rootPath, uploadUrl);
        }).start();
    }


    @Override
    public UserDataClassDTO updateUserRole(String meetingID, String topicID, UserDataClassDTO userData, String newRoleId, String location) throws OtherException {
        // 获取当前会议议题集合
        List<MeetingTopic> topicList = meetingTopicService.findApiMeetingTopicByMeetingId(meetingID);

        // 根据议题排序，获取第一个议题
        MeetingTopic meetingTopic = meetingTopicService.findMeetingTopicSortByMeetingId(meetingID).get(0);

        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingID);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        //获取客户端默认角色
        Role defaultBeforeRole = roleService.findDefaultRoleByType(RoleType.customer.getValue());

        if (defaultBeforeRole == null) {
            throw new OtherException("未获取到默认前端角色");
        }

        topicList.forEach(topicEn -> {
            // 如果是议题模式==>只修改当前议题  如果是会议模式==>走原来逻辑 @yhb
            boolean flag;

            if (isMeetingUnit) {
                // 会议模式下，当前用户所有议题的参会身份都要修改
                flag = true;
            } else {
                // 议题模式下
                if (meetingTopic.getPkid().equals(topicID)) {
                    // 如果是第一个议题，后面没主动操作过的议题身份都跟着变动。如果不是第一个议题，只变更当前议题的身份
                    flag = !topicEn.getRowSeat() || meetingTopic.getPkid().equals(topicEn.getPkid());
                } else {
                    flag = topicID.equals(topicEn.getPkid());
                }
            }
            if (flag) {
                TopicUser topicuser = topicUserMapper.selectOne(new LambdaQueryWrapperX<TopicUser>()
                        .eq(TopicUser::getUserId, userData.userID)
                        .eq(TopicUser::getTopicId, topicEn.getPkid()));
                Role role = roleService.getById(newRoleId);

                if (topicuser == null) {
                    // 新增
                    topicuser = new TopicUser();
                    topicuser.setMeetingId(meetingID);
                    topicuser.setTopicId(topicEn.getPkid());
                    topicuser.setUserId(userData.userID);
                    //查询user
                    User user = userService.getById(userData.userID);
                    topicuser.setUser(user);
                    if (role != null) {
                        topicuser.setRole(role);
                    } else {
                        topicuser.setParticipantsType(defaultBeforeRole.getPkid());
                        topicuser.setRole(defaultBeforeRole);
//                        topicuser.setRole(2);
                    }

                    topicuser.setNodeId(userData.nodeID);

                    String layoutPoint = userData.personLayout.pointX + "," + userData.personLayout.pointY;
                    topicuser.setUserLayoutPoint(layoutPoint);

                    // 创建时间
                    topicuser.setCreateTime(new Date());
                    super.save(topicuser);
                } else {
                    if (role != null) {
                        topicuser.setParticipantsType(role.getPkid());
                    } else {
                        topicuser.setParticipantsType(defaultBeforeRole.getPkid());
                        topicuser.setRole(defaultBeforeRole);
//                        topicuser.setRole(2);
                    }

                    super.updateById(topicuser);
                }
            }
        });


        // 中控改身份才设置议题为已调整
        if ("control".equals(location)) {
            // 将当前议题设为已调整
            topicChanged(topicID, topicList);
        }

        TopicUser currTopicUser = topicUserMapper.selectOne(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getUserId, userData.userID)
                .eq(TopicUser::getTopicId, topicID));

        User user = userService.getById(currTopicUser.getUserId());

        //用户不能为空
        if (user == null) {
            throw new OtherException("未获取到用户信息，请刷新后重试");
        }

        Role role = roleService.getById(currTopicUser.getParticipantsType());
        //权限不能为空
        if (user == null) {
            throw new OtherException("未获取到权限信息，请刷新后重试");
        }

        //判断用户是否有主持控制权限
        boolean roleIsAdmin = ConstKit.CHAIRPERSON.equals(role.getCode());

        currTopicUser.setUser(user);
        currTopicUser.setRole(role);

        currTopicUser.setIsAdmin(roleIsAdmin);

        return UserDataClassDTO.GetUserData(currTopicUser);
    }

    private void topicChanged(String topicID, List<MeetingTopic> topicList) {
        MeetingTopic meetingTopic = meetingTopicService.getById(topicID);
        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingTopic.getMeetingId());
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        if (!isMeetingUnit) {
            topicList.forEach(topicEn -> {
                // 判断议题列表中等于当前议题
                if (topicEn.getPkid().equals(topicID)) {
                    // 设置为操作过的状态
                    topicEn.setRowSeat(true);
                    // 修改议题数据
                    meetingTopicService.updateById(topicEn);
                }
            });
        }
    }

    @Override
    public Boolean addTempUserForCenter(User user, TopicUser topicUser, String tempSavPath, String rootPath) {
        boolean result = false;

        if (!ObjectUtils.isEmpty(user)) {
            if (BaseEntity.invalidPrimaryKey(user.getPkid())) {
                userService.save(user);
            }

            if (StrUtil.isNotEmpty(user.getPkid())) {
                topicUser.setUserId(user.getPkid());
                topicUser.setUser(user);

                String meetingID = topicUser.getMeetingId();
                String topicID = topicUser.getTopicId();

                // 根据userID和topicID检验当前人员是否已添加
//                TopicUser topicUserE = new TopicUser();
//                topicUserE.setUserId(user.getPkid());
//                topicUserE.setTopicId(topicID);
//                List<TopicUser> existTopicUser = super.queryListByWhere(topicUserE);
                List<TopicUser> existTopicUser = super.list(new LambdaQueryWrapperX<TopicUser>()
                        .eq(TopicUser::getUserId, user.getPkid())
                        .eq(TopicUser::getTopicId, topicID));
                if (existTopicUser.size() > 0) {
                    throw new OtherException("该人员已存在于当前会议！");
                }

                //获取会议单位
                MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingID);
                boolean isTopicUnit = MeetingUnitEnum.topic.equals(meetingUnitConfig);

                // 获取当前会议议题集合
                List<MeetingTopic> topicList = meetingTopicService.findApiMeetingTopicByMeetingId(meetingID);

                topicList.forEach(topicEn -> {
                    if (!(isTopicUnit && topicEn.getRowSeat() && !topicID.equals(topicEn.getPkid()))) {
                        //如果终端上有人则起立，让出座位
                        Map<String, Object> params = new HashMap<>();
                        params.put("nodeIds", Collections.singletonList(topicUser.getNodeId()));
                        params.put("meetingIds", Collections.singletonList(meetingID));
                        params.put("topicIds", Collections.singletonList(topicEn.getPkid()));
                        this.updateNodeIdToNullByParam(params);

                        if (topicID.equals(topicEn.getPkid())) {
                            // 创建时间
                            topicUser.setCreateTime(new Date());
                            // 为了使topicUser的pkId不为null
                            super.save(topicUser);
                        } else {
                            TopicUser topicUserEn = new TopicUser();
                            BeanUtils.copyProperties(topicUser, topicUserEn);
                            topicUserEn.setPkid(null);
                            topicUserEn.setTopicId(topicEn.getPkid());
                            // 创建时间
                            topicUserEn.setCreateTime(new Date());

                            super.save(topicUserEn);
                        }
                    }
                });

                // 将当前议题设为已调整
                topicChanged(topicID, topicList);
                // 创建前屏
                layoutTemplateService.createScreenAndRefresh(meetingID, topicUser, tempSavPath, rootPath);
                result = true;

            }
        }

        return result;
    }


    @Override
    public List<Map<String, Object>> findTopicUserMapInfoList(String topicId, boolean showNameIs) {
        return topicUserMapper.findTopicUserMapInfoList(topicId, showNameIs);
    }

    @Override
    public List<TopicUser> findTopicUserListByMeetingId(String meetingId) {
        return topicUserMapper.findTopicUserListByMeetingId(meetingId);
    }

    @Override
    public List<TopicUser> importUser(List<TopicUser> topicUsers) {

        if (topicUsers == null || topicUsers.isEmpty()) {
            return new ArrayList<>();
        }


        String meetingId = topicUsers.stream().findAny().map(TopicUser::getMeetingId).orElse(null);
        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);


        for (TopicUser topicUser : topicUsers) {


            User user = topicUser.getUser();

            if (StrUtil.isEmpty(user.getPkid())) {
                userService.save(user);
            }
            topicUser.setUserId(user.getPkid());
            // 创建时间
            topicUser.setCreateTime(new Date());

            //如果最小单位是会议
            if (isMeetingUnit) {

                //将原入坐人员离座
                topicUserMapper.updateNodeLeave(topicUser.getMeetingId(), null, topicUser.getNodeId());
            } else {
                //将原入坐人员离座
                topicUserMapper.updateNodeLeave(topicUser.getMeetingId(), topicUser.getTopicId(), topicUser.getNodeId());
            }
        }
        super.saveBatch(topicUsers);
        // 返回保存的数据
        return topicUsers;
    }

    @Override
    public void addNavigationJoinMeetingTopicUsers(String meetingId, String userIds) {
        //根据会议编号查询会议议题  会议编号 议题编号 会议人员编号 参会人员类型
        List<MeetingTopic> meetingTopics = meetingTopicService.findApiMeetingTopicByMeetingId(meetingId);
        //创建一个与会人员集合用于批量新增
        List<TopicUser> topicUserList = new ArrayList<>();
        //将用户userIds字符串转化为List集合
        List<String> userIdArray = IUtils.converStringToList(userIds);
        //获取客户端默认角色
        Role role = roleService.findDefaultRoleByType(RoleType.customer.getValue());
        if (role == null) {
            throw new OtherException("未获取到默认前端角色");
        }
        //往各个议题下循环添加人员
        for (MeetingTopic meetingTopic : meetingTopics) {
            for (String userId : userIdArray) {
                //如果该用户已参会就跳过
                if (isTopicUserExists(meetingId, null, userId)) {
                    continue;
                }
                //创建一个topicuser对象
                TopicUser topicUser = new TopicUser();
                topicUser.setMeetingId(meetingId);//会议编号
                topicUser.setTopicId(meetingTopic.getPkid());//议题编号
                topicUser.setUserId(userId);//人员编号
                topicUser.setParticipantsType(role.getPkid()); //参会人员类型暂时默认为2
                // 创建时间
                topicUser.setCreateTime(new Date());
                topicUserList.add(topicUser);//放入list集合
            }
        }
        /**批量新增与会人员*/
        if (CollectionUtil.isNotEmpty(topicUserList)) {
//            topicUserMapper.insertList(topicUserList);
            topicUserMapper.insert(topicUserList);
        }
    }

    @Override
    public void copyTopicUserService(String newMeetingId, String tempMeetingTopicId, String newMeetingTopicId) {


        //获取原参会人员
//        List<TopicUser> oldTopicUsers = topicUserMapper.select(new TopicUser() {{
//            setTopicId(tempMeetingTopicId);
//        }});
        List<TopicUser> oldTopicUsers = topicUserMapper.selectList(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getTopicId, tempMeetingTopicId));


        //参会人员不为空
        if (oldTopicUsers == null || oldTopicUsers.isEmpty()) {
            return;
        }


        List<TopicUser> newTopicUsers = new ArrayList<>();

        for (TopicUser oldTopicUser : oldTopicUsers) {

            TopicUser newTopicUser = new TopicUser();

            //复制原参会人员信息
            BeanUtils.copyProperties(oldTopicUser, newTopicUser);
            newTopicUser.setTopicId(newMeetingTopicId);
            newTopicUser.setPkid(null);
            newTopicUser.setMeetingId(newMeetingId);
            // 创建时间
            newTopicUser.setCreateTime(new Date());
            newTopicUsers.add(newTopicUser);
        }

//        topicUserMapper.insertList(newTopicUsers);
        topicUserMapper.insertBatch(newTopicUsers);
    }

    @Override
    public void copyMeetingUserService(String tempMeetingId, String newMeetingId, String newMeetingTopicId) {
        //获取原参会人员
        List<TopicUser> oldTopicUsers = topicUserService.findTopicUserListByMeetingId(tempMeetingId);


        //参会人员不为空
        if (oldTopicUsers == null || oldTopicUsers.isEmpty()) {
            return;
        }


        List<TopicUser> newTopicUsers = new ArrayList<>();

        for (TopicUser oldTopicUser : oldTopicUsers) {

            TopicUser newTopicUser = new TopicUser();

            //复制原参会人员信息
            newTopicUser.setUserId(oldTopicUser.getUserId());
            newTopicUser.setParticipantsType(oldTopicUser.getParticipantsType());

            newTopicUser.setTopicId(newMeetingTopicId);
            newTopicUser.setPkid(null);
            newTopicUser.setMeetingId(newMeetingId);
            // 创建时间
            newTopicUser.setCreateTime(new Date());
            newTopicUsers.add(newTopicUser);
        }

        topicUserMapper.insertBatch(newTopicUsers);
    }


    @Override
    public List<String> findTopicUserByMeetingIdAndUsersId(String meetingId, String userIds) {
        List<String> topicUserByMeetingIdAndUsersId = topicUserMapper.findTopicUserByMeetingIdAndUsersId(meetingId, userIds);
        return topicUserByMeetingIdAndUsersId;
    }

    @Override
    public Long findCountJoinMeetingUser(String meetingId, String topicId) {
        return topicUserMapper.findCountJoinMeetingUser(meetingId, topicId);
    }

    @Override
    public List<Map<String, Object>> findJoinUserSignListByMeetingId(String meetingId) {
        return topicUserMapper.findJoinUserSignListByMeetingId(meetingId);
    }

    @Override
    public List<String> getTopicUserIdsDistinctByMeetingId(String meetingId) {
        return topicUserMapper.getTopicUserIdsDistinctByMeetingId(meetingId);
    }

    /**
     * 判断用户是否已参会
     *
     * @param meetingId
     * @param topicId
     * @param userId
     * @return
     */
    public boolean isTopicUserExists(String meetingId, String topicId, String userId) {
        boolean result = false;
        //查询已存在议题下的人员
        List<TopicUser> topicUsers = getTopicUsers(meetingId, topicId);
        for (TopicUser topicUser : topicUsers) {
            if (userId.equals(topicUser.getUserId())) {
                result = true;
                break;
            }
        }
        return result;
    }

    @Override
    public List<TopicUser> getTopicUserList(String meetingId, String userId) {
        return topicUserMapper.getTopicUserList(meetingId, userId);
    }

    @Override
    public boolean getWhetherTheMobile(String meetingId, String currentTopicId, String handoverTopicId, String userId) {
        // 判断是否更换了人员
        boolean isMove = topicUserMapper.getWhetherTheMobile(meetingId, currentTopicId, handoverTopicId, userId);
        if (isMove) {
            // 判断是否切换了身份
            return topicUserMapper.getIsChangeRole(meetingId, currentTopicId, handoverTopicId, userId);
        }
        return false;
    }



    /* @Override
  public Map<String,Object> updateUserLayout(String nodeId, String meetingId, String topicId,String userId,String roomNo) {
      //首先查找到该终端的座位坐标
      Map<String, Object> param = new HashMap<>(8);
      param.put("nodeId",nodeId);
      param.put("roomNo",roomNo);
      param.put("layoutObjType", LayoutObjType.chairIcon.getValue());
      RoomNodeLayout roomNodeLayout = roomNodeLayoutMapper.findRoomNodeLayout(param);
      HashMap<String, Object> paramMap = new HashMap<>(6);
      TopicUser getTopicUser = null;
      if(roomNodeLayout != null) {
          //根据坐标查看该会议室下该会议的终端有没有人在位置上
          TopicUser topicUser = new TopicUser();
          topicUser.setMeetingId(meetingId);
          topicUser.setTopicId(topicId);
          topicUser.setUserLayoutPoint(roomNodeLayout.getLayoutPoint());
          TopicUser findTopicUser = topicUserMapper.selectOne(topicUser);
          //该座位有人情况下   移除该人员
          if(findTopicUser != null){
              findTopicUser.setUserLayoutPoint(null);
              findTopicUser.setNodeId(null);
              topicUserMapper.updateByPrimaryKeySelective(findTopicUser);
          }
          //然后将点击的人员放在该座位上
          TopicUser topicUser1 = new TopicUser();
          topicUser1.setMeetingId(meetingId);
          topicUser1.setTopicId(topicId);
          topicUser1.setUserId(userId);
          getTopicUser = topicUserMapper.selectOne(topicUser1);
          //没有修改过的终端Id
          Integer getNodeId = getTopicUser.getNodeId();
          getTopicUser.setUserLayoutPoint(roomNodeLayout.getLayoutPoint());
          getTopicUser.setNodeId(nodeId);
          topicUserMapper.updateByPrimaryKeySelective(getTopicUser);
          //查询会议室Id
          if(getNodeId != null && getNodeId!=0) {
              RoomNodeRel roomNodeRel = new RoomNodeRel();
              roomNodeRel.setNodeId(getNodeId);
              roomNodeRel.setRoomNo(roomNo);
              RoomNodeRel findRoomNodeRel = roomNodeRelMapper.selectOne(roomNodeRel);
              HashMap<String, Object> params = new HashMap<>(6);
              params.put("topicUserId",getTopicUser.getPkid());
              params.put("nodeId",getNodeId);
              params.put("roomNodeId",findRoomNodeRel.getPkid());
              return params;
          }else{
              paramMap.put("topicUserId",getTopicUser.getPkid());
              return paramMap;
          }
      }else{
          paramMap.put("topicUserId",getTopicUser.getPkid());
          return paramMap;
      }
  }*/


    @Override
    public void resetSignStatus(String meetingId) {
        topicUserMapper.resetSignStatus(meetingId);

    }

    @Override
    public int getIsThereAModerator(String meetingId, String topicId, String compereEntity) {
        return topicUserMapper.getIsThereAModerator(meetingId, topicId, compereEntity);
    }

    @Override
    public List<Map<String, Object>> getAllOrSingleAttendMeetingsMessageByMeetingIdAndTopicIdAndUserId(String meetingId, String topicId, String userId, String roomNo, String compereSign, boolean isShowName) {
        //return topicUserMapper.getAllOrSingleAttendMeetingsMessageByMeetingIdAndTopicIdAndUserId(meetingId, topicId, userId, roomNo, compereSign, isShowName);
        return new ArrayList<>();
    }


    @Override
    public void signTopicUsers(String meetingId, String oldTopicId, String newTopicId) {
        List<String> userIds = topicUserMapper.getSignedUserIdsByMeetignIdAndTopicId(meetingId, oldTopicId);
        if (!userIds.isEmpty()) {
            topicUserMapper.updateSignedUsers(meetingId, newTopicId, userIds);
        }
    }


    @Override
    public TopicUser updateMeetingUserSeat(String meetingId, String topicId, String userId, String nodeId) {
        return userService.seatingTopicUserInfo(meetingId, topicId, nodeId, userId);
    }

    @Override
    public List<String> getHostTopicUserIds(String meetingId, String topicId) {
        return topicUserMapper.getHostTopicUserIds(meetingId, topicId);
    }


    @Override
    public void compareTopicAndCreateLayoutTemp(String oldTopicId, String newTopicId, String tempSavPath, String rootPath, String uploadUrl) {
        // 查询切换新的议题人员数据
//        List<TopicUser> newTopicList = StrUtil.isEmpty(newTopicId) ? new ArrayList<>() : topicUserMapper.select(new TopicUser() {{
//            setTopicId(newTopicId);
//        }});
        List<TopicUser> newTopicList = StrUtil.isEmpty(newTopicId) ? new ArrayList<>() : topicUserMapper.selectList(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getTopicId, newTopicId));
        // 查询之前旧的议题人员数据
//        List<TopicUser> oldTopicList = StrUtil.isEmpty(oldTopicId) ? new ArrayList<>() : topicUserMapper.select(new TopicUser() {{
//            setTopicId(oldTopicId);
//        }});
        List<TopicUser> oldTopicList = StrUtil.isEmpty(oldTopicId) ? new ArrayList<>() : topicUserMapper.selectList(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getTopicId, oldTopicId));
        /**
         * 业务：当前议题切换到下一个议题的时候，过滤出那些改变的议题人员数据，用于只刷新这些人员数据
         */
        // 要操作新的议题人员集合
        ArrayList<TopicUser> newTopicUsers = new ArrayList<>();
        // 新议题人员放入操作集合中
        newTopicUsers.addAll(newTopicList);
        // 循环新的议题人员数据剔除上次议题人员重复人员与设备的数据
        newTopicUsers.forEach(item -> {
            // 循环上次的议题人员数据
            oldTopicList.forEach(item1 -> {
                // 判断新的议题人员中数据与旧数据是否相同
                if (item.getUserId() != null && item.getNodeId() != null && item.getUserId().equals(item1.getUserId()) && item.getNodeId().equals(item1.getNodeId())) {
                    // 新议题人员的数据与旧议题人员的数据相同不刷桌牌，则移除数据
                    newTopicList.remove(item);
                }
            });
        });
        /**
         * 业务：旧议题人员中的数据比新的议题人员数据多，导致切换议题的时候上个议题人员在下个议题中没有入座，导致桌牌不会刷空白，剔除相同的数据，保留之前旧议题的数据
         */
        // 要操作的旧议题人员集合
        ArrayList<TopicUser> oldTopicUsers = new ArrayList<>();
        // 旧议题人员放入操作集合中
        oldTopicUsers.addAll(oldTopicList);
        // 循环旧的议题人员数据剔除新议题人员中重复数据的议题人员，留下多出来的议题人员数据刷空白数据
        oldTopicUsers.forEach(item -> {
            // 循环新议题人员数据
            newTopicUsers.forEach(item1 -> {
                // 判断旧的议题人员中数据与新数据是否相同
                if (item.getUserId() != null && item.getNodeId() != null && item.getUserId().equals(item1.getUserId()) && item.getNodeId().equals(item1.getNodeId())) {
                    // 旧议题人员的数据与新议题的数据相同不刷桌牌，则移除数据
                    oldTopicList.remove(item);
                }
            });
        });
        /**
         * 业务:刷新空白桌牌的数据中剔除新议题人员下需要刷新人员的桌牌数据，保证刷人员的时候不会刷成上个议题的空白数据
         */
        // 要操作的议题人员集合
        ArrayList<TopicUser> topicUsers = new ArrayList<>();
        // 刷空白桌牌的议题人员放入操作集合中
        topicUsers.addAll(oldTopicList);
        // 刷空白的在根据终端id剔除需要刷新桌牌的议题人员
        topicUsers.forEach(item -> {
            // 循环需要刷桌牌的议题人员数据
            newTopicList.forEach(item1 -> {
                // 判断刷空白的议题人员数据中的终端id与刷桌牌的终端id是否相同
                if (item.getNodeId() != null && item.getNodeId().equals(item1.getNodeId())) {
                    // 相同则移除刷空白的数据
                    oldTopicList.remove(item);
                }
            });
        });
        // 得到的需要刷桌牌的议题人员数据
        List<TopicUser> tableTopicList = newTopicList.stream().filter(item -> BaseEntity.validPrimaryKey(item.getNodeId())).collect(Collectors.toList());
        // 得到的需要刷空白桌牌的议题人员数据
        List<String> noPeopleNodeIds = oldTopicList.stream().map(TopicUser::getNodeId).filter(thisNodeId -> ObjectUtil.isNotNull(thisNodeId)).collect(Collectors.toList());

        //
        if (tableTopicList.size() > 0 || noPeopleNodeIds.size() > 0) {
            ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
            singleThreadExecutor.execute(() -> {
                // 生成人员前后屏
                layoutTemplateService.createLayoutTemp(tableTopicList, noPeopleNodeIds, tableTopicList.get(0).getMeetingId(), newTopicId, tempSavPath, rootPath, uploadUrl);
            });
            singleThreadExecutor.shutdown();
        }
    }


    @Override
    public void saveUserAttendToMeeting(String meetingId, Set<String> attendUserIds) {


        if (CollectionUtils.isEmpty(attendUserIds)) {
            return;
        }

        //获取默认参会角色
        Role defaultBeforeRole = roleService.findDefaultRoleByType(RoleType.customer.getValue());

        //获取会议议题
        List<MeetingTopic> meetingTopics = meetingTopicService.findAllMeetingTopicByMeetingId(meetingId);

        //每个议题下的参会人员
        List<TopicUser> topicUsers = new ArrayList<>();


        for (MeetingTopic meetingTopic : meetingTopics) {

            for (String attendUserId : attendUserIds) {

                TopicUser topicUser = new TopicUser();

                topicUser.setMeetingId(meetingId);
                topicUser.setTopicId(meetingTopic.getPkid());
                topicUser.setUserId(attendUserId);
                topicUser.setParticipantsType(defaultBeforeRole.getPkid());
                topicUser.setNodeId(null);
                topicUser.setTheFrontScreen(0L);
                topicUser.setAfterTheScreen(0L);
                // 创建时间
                topicUser.setCreateTime(new Date());
                topicUsers.add(topicUser);
            }
        }

        super.saveBatch(topicUsers);
    }

    @Override
    public List<TopicUser> findSimpleAttendUserInfoByMeetingId(String meetingId) {
        return topicUserMapper.findSimpleAttendUserInfoByMeetingId(meetingId);
    }

    @Override
    public List<TopicUser> findDistinctSimpleAttendUserInfoByMeetingId(String meetingId) {

        //辅助去重
        Set<String> existingUserIds = new HashSet<>();
        List<TopicUser> topicUserList = topicUserService.lambdaQuery().eq(TopicUser::getMeetingId, meetingId).list();
        Map<String, User> userMap = userService.getMapByIds(topicUserList.stream().map(TopicUser::getUserId).collect(Collectors.toList()));
        topicUserList.forEach(e -> e.setUser(userMap.get(e.getUserId())));
        return topicUserList.stream().filter(topicUser -> existingUserIds.add(topicUser.getUserId())).collect(Collectors.toList());
    }

    @Override
    public List<TopicUser> findTopicUserByMeetingIdAndTopicIdAndNickname(String meetingId, String topicId, String nickname, List<String> selectedUserIds) {
        return topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndNickname(meetingId, topicId, nickname, selectedUserIds);
    }


    @Override
    public void updateMeetingJoinUserNum(String meetingID) {


        /*//更新会议表中，会议参会人数
        List<String> silist = topicUserMapper.getTopicUserIdsDistinctByMeetingId(meetingID);
        Meeting me = new Meeting();
        if (silist != null) {
            me.setJoinUserNum(silist.size());
        } else {
            me.setJoinUserNum(0);
        }
        me.setPkid(meetingID);
        meetingService.updateSelective(me);
        Meeting meet = meetingService.queryById(meetingID);
        //通知设备刷新
        //webSocketService.sendWebscoketClient(MeetingOperationWarEnum.MANAGE, meet.getRoomNo(), ReturnSocketTypeEnum.UPDATE_MEETING);*/
    }

    @Override
    public List<User> getUsersByMeetingId(String meetingId) {
        return topicUserMapper.getUsersByMeetingId(meetingId);
    }

    @Override
    public List<String> getEmceeByMeetingId(String meetingId, String roleId) {
        return topicUserMapper.getEmceeByMeetingId(meetingId, roleId);
    }

    @Override
    public List<UserDataClassDTO> addUserLayout(String roomNo, String meetingId, String topicId, List<String> userIds, String tempSavPath, String uploadRoot, String uploadUrl) {

        Tenant contextTenant = SystemContextHelper.getContextTenant();

        //获取当前会议议题集合，并按照排序号排序
        List<MeetingTopic> topicList = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>().eq(MeetingTopic::getMeetingId, meetingId).orderByAsc(MeetingTopic::getSort));
        //获取当前会议第一个议题id（按照排序号升序排序）
        String meetingFirstTopicId = topicList.stream().findFirst().map(BaseEntity::getPkid).orElse(null);

        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);

        // 循环人员添加
        for (String userId : userIds) {
            // 循环议题增加人员
            for (MeetingTopic topic : topicList) {

                if (!topic.getPkid().equals(topicId)) {
                    //议题模式且议题已调整过座位，则不参与后续的人员排座
                    if(MeetingUnitEnum.topic.equals(meetingUnitConfig) && topic.getRowSeat()){
                        continue;
                    }
                    //如果当前操作的不是第一个议题则后续议题人员不跟随
                    if(!topicId.equals(meetingFirstTopicId)){
                        continue;
                    }
                }


                // 查询出
                TopicUser topicuser = topicUserMapper.selectOne(new LambdaQueryWrapperX<TopicUser>().eq(TopicUser::getUserId, userId).eq(TopicUser::getTopicId, topic.getPkid()));
                // 判断当前议题下查询出来的数据不等于空 不等于空则人员已经在该议题中了，修改数据
                if (topicuser != null) {
                    super.updateById(topicuser);
                }
                //为空则添加 当前议题下添加人员同步到其他议题
                else {
                    topicuser = new TopicUser();
                    // 创建时间
                    topicuser.setCreateTime(new Date());
                    topicuser.setMeetingId(meetingId);
                    topicuser.setTopicId(topic.getPkid());
                    topicuser.setUserId(userId);
                    //查询user
                    User user = userService.getById(userId);
                    topicuser.setUser(user);
                    //查询role,默认普通人员id
                    Role role = roleService.findDefaultRoleByType(RoleType.customer.getValue());
                    topicuser.setRole(role);
                    topicuser.setParticipantsType(role.getPkid());
                    topicuser.setNodeId(null);
                    super.save(topicuser);
                }
            }
        }
        // 根据条件获取参会人员列表
        List<TopicUser> editUsers = topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserIds(meetingId, topicId, userIds);
        // 更新会议表中，会议参会人数
        updateMeetingJoinUserNum(meetingId);
        // 将当前议题设为已调整
        topicChanged(topicId, topicList);
        // 线程执行生成人员前后屏
        List<TopicUser> finalEditUsers = editUsers;
        new Thread(() -> {
            // 生成人员前后屏
            layoutTemplateService.createLayoutTemp(finalEditUsers, new ArrayList<>(), meetingId, topicId, tempSavPath, uploadRoot, uploadUrl);
        }).start();
        // 人员数据类型对象
        List<UserDataClassDTO> resultData = new ArrayList<>();
        // 获取当前会议未处理的呼叫
        UserDataClassDTO._shoutList = shoutSeverService.getUntreatedShoutList(meetingId);
        // 循环议题人员
        editUsers.forEach(item -> {
            // 查询人员数据
            User user = userService.getById(item.getUserId());
            // 参会人员不能为空
            if (user == null) {
                return;
            }
            // 查询角色
            Role role = roleService.getById(item.getParticipantsType());
            // 判断用户是否有主持控制权限
            boolean roleIsAdmin = ConstKit.CHAIRPERSON.equals(role.getCode());
            // 查询显示名称方式配置
            ShowNameMethod showNameMethodConfig = paramConfigBusinessService.getShowNameMethodConfig(contextTenant.getPkid());

            // 判断是否是配置的名称 是则都显示用户姓名 不是则都显示昵称
            user.setUserName(showNameMethodConfig.equals(ShowNameMethod.showName) ? user.getUserName() : user.getNickname());
            user.setNickname(showNameMethodConfig.equals(ShowNameMethod.showName) ? user.getUserName() : user.getNickname());
            //判断人员的名称与昵称是否大于10位，是则截取省略
            user.setUserName(user.getUserName().length() > 10 ? user.getUserName().substring(0, 10) + "……" : user.getUserName());
            user.setNickname(user.getNickname().length() > 10 ? user.getNickname().substring(0, 10) + "……" : user.getNickname());
            //获取当前人员所属的部门
            List<Department> departments = departmentService.getDeptListByUserId(user.getPkid());
            user.setDepartmentList(departments);
            //获取当前人员所属职位
            List<Position> positions = positionService.getPosiByUserId(user.getPkid());
            user.setPositionList(positions);
            // 放入人员数据
            item.setUser(user);
            // 放入角色数据
            item.setRole(role);
            // 放入是否是主持人控制权限数据
            item.setIsAdmin(roleIsAdmin);
            // 所有添加的人员叔数据组装数据对象放入返回对象中
            resultData.add(UserDataClassDTO.GetUserDataAndUserSort(item));
        });
        // 返回数据
        return resultData;
    }

    @Override
    public void deleteUserLayout(String roomNo, String meetingId, String topicId, List<String> userIds, String tempSavPath, String uploadRoot, String uploadUrl) {
        // 获取当前会议议题集合，并按照排序号排序
        List<MeetingTopic> topicList = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>().eq(MeetingTopic::getMeetingId, meetingId).orderByAsc(MeetingTopic::getSort));
        //获取当前会议第一个议题id（按照排序号升序排序）
        String meetingFirstTopicId = topicList.stream().findFirst().map(BaseEntity::getPkid).orElse(null);

        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);

        //删除人员的议题人员id集合
        List<String> deleteUserIds = new ArrayList<>();
        List<String> deleteTopicIds = new ArrayList<>();
        for (String userId : userIds) {
            for (MeetingTopic topic : topicList) {

                if (!topic.getPkid().equals(topicId)) {
                    //议题模式且议题已调整过座位，则不参与后续的人员排座
                    if(MeetingUnitEnum.topic.equals(meetingUnitConfig) && topic.getRowSeat()){
                        continue;
                    }
                    //如果当前操作的不是第一个议题则后续议题人员不跟随
                    if(!topicId.equals(meetingFirstTopicId)){
                        continue;
                    }
                }


                deleteUserIds.add(userId);
                deleteTopicIds.add(topic.getPkid());
            }
        }

        //没有需要删除的参会用户
        if (CollUtil.isEmpty(deleteUserIds) || CollUtil.isEmpty(deleteTopicIds)) {
            return;
        }

        // 根据条件获取参会人员列表
        List<TopicUser> editUsers = topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserIds(meetingId, topicId, userIds);
        // 更新会议表中，会议参会人数
        updateMeetingJoinUserNum(meetingId);
        // 将当前议题设为已调整
        topicChanged(topicId, topicList);
        //删除人员则把对应入座终端刷成空白
        List<String> noPeopleNodeIds = editUsers.stream().filter(topicUser -> ObjectUtil.isNotNull(topicUser.getNodeId())).map(TopicUser::getNodeId).collect(Collectors.toList());
        if(noPeopleNodeIds.size() > 0){
            new Thread(() -> {
                // 生成人员前后屏
                layoutTemplateService.createLayoutTemp(new ArrayList<>(), noPeopleNodeIds, meetingId, topicId, tempSavPath, uploadRoot, uploadUrl);
            }).start();
        }

        List<TopicUser> deleteTopicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>().in(TopicUser::getUserId, deleteUserIds).in(TopicUser::getTopicId, deleteTopicIds));
        topicUserService.deleteByIds(deleteTopicUserList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toSet()));

        //删除用户的电子白板记录
//        Weekend<WhiteboardRecord> whiteboardRecordWeekend = Weekend.of(WhiteboardRecord.class);
//        WeekendCriteria<WhiteboardRecord, Object> whiteboardCriteria = whiteboardRecordWeekend.weekendCriteria();
//        whiteboardCriteria.andEqualTo(WhiteboardRecord::getMeetingId, meetingId);
//        whiteboardCriteria.andEqualTo(WhiteboardRecord::getTopicId, topicId);
//        whiteboardCriteria.andIn(WhiteboardRecord::getUserId, userIds);
//        whiteboardRecordService.deleteByExample(whiteboardRecordWeekend);
        whiteboardRecordService.remove(new LambdaQueryWrapperX<WhiteboardRecord>()
                .eq(WhiteboardRecord::getMeetingId, meetingId)
                .eq(WhiteboardRecord::getTopicId, topicId)
                .in(WhiteboardRecord::getUserId, userIds));


        //删除了那些议题下的用户，就删除这些议题下资料的批注
//        Weekend<MeetingDatum> meetingDatumWeekend = Weekend.of(MeetingDatum.class);
//        WeekendCriteria<MeetingDatum, Object> meetingDatumCriteria = meetingDatumWeekend.weekendCriteria();
//        meetingDatumCriteria.andEqualTo(MeetingDatum::getMeetingId, meetingId);
//        meetingDatumCriteria.andIn(MeetingDatum::getTopicId, deleteTopicUserList.stream().map(TopicUser::getTopicId).collect(Collectors.toSet()));
//        List<MeetingDatum> meetingDatumList = meetingDatumService.findListByExample(meetingDatumWeekend);
        List<MeetingDatum> meetingDatumList = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                .eq(MeetingDatum::getMeetingId, meetingId)
                .in(MeetingDatum::getTopicId, deleteTopicUserList.stream().map(TopicUser::getTopicId).collect(Collectors.toSet())));
        Set<String> meetingDatumIds = meetingDatumList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(meetingDatumIds)) {
            //删除用户的批注记录
//            Weekend<DatumCommentData> datumCommentDataWeekend = Weekend.of(DatumCommentData.class);
//            WeekendCriteria<DatumCommentData, Object> datumCommentDataCriteria = datumCommentDataWeekend.weekendCriteria();
//            datumCommentDataCriteria.andIn(DatumCommentData::getMeetingDatumId, meetingDatumIds);
//            datumCommentDataCriteria.andIn(DatumCommentData::getCreator, userIds);
//            whiteboardRecordService.deleteByExample(datumCommentDataWeekend);
            datumCommentDataService.remove(new LambdaQueryWrapperX<DatumCommentData>()
                    .in(DatumCommentData::getMeetingDatumId, meetingDatumIds)
                    .in(DatumCommentData::getCreator, userIds));

            //删除用户大图批注
//            Weekend<CommentImage> commentImageWeekend = Weekend.of(CommentImage.class);
//            WeekendCriteria<CommentImage, Object> commentImageCriteria = commentImageWeekend.weekendCriteria();
//            //删除了那些议题下的用户，就删除这些议题下大图的批注
//            commentImageCriteria.andIn(CommentImage::getMeetingDatumId, meetingDatumIds);
//            commentImageCriteria.andIn(CommentImage::getUserId, userIds);
//            commentImageService.deleteByExample(commentImageWeekend);
            commentImageService.remove(new LambdaQueryWrapperX<CommentImage>()
                    .in(CommentImage::getMeetingDatumId, meetingDatumIds)
                    .in(CommentImage::getUserId, userIds));
        }

    }

    @Override
    public List<TopicUser> findAllTopicUserByMeetingId(String meetingId) {
        return topicUserMapper.findAllTopicUserByMeetingId(meetingId);
    }

    @Override
    public List<TopicUser> findAllTopicSignUserByMeetingId(String meetingId) {
        return topicUserMapper.findAllTopicSignUserByMeetingId(meetingId);
    }

    @Override
    public List<TopicUser> findAllTopicLeaveUserByMeetingId(String meetingId) {
        return topicUserMapper.findAllTopicLeaveUserByMeetingId(meetingId);
    }


    @Override
    public List<TopicUser> findTopicUserByTopicIdAndSignType(String topicId, Integer signType) {
//        TopicUser topicUser = new TopicUser();
//        topicUser.setTopicId(topicId);
//        topicUser.setUserSignStatus(signType);
//        return super.queryListByWhere(topicUser);
        return super.list(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getTopicId, topicId)
                .eq(TopicUser::getUserSignStatus, signType));
    }

    @Override
    public void createExternalTopicUser(JSONObject params) {
        //人员的接入id
        String userGuid = params.getString("userGuid");
        //参会人员名称
        String topicUserName = params.getString("topicUserName");

        //参会人员绑定的终端mac
        String nodeMac = params.getString("nodeMac");
        //參會人员角色身份
        String roleId = params.getString("roleId");

        //席媒会议id
        String meetingId = params.getString("meetingId");
        //席媒议题id
        String topicId = params.getString("topicId");


        //获取角色信息
        Role role = Optional.ofNullable(roleId).filter(BaseEntity::validPrimaryKey).map(e -> roleService.getById(e)).orElse(null);

        //如果角色为空 则获取默认前端角色
        if (role == null) {
            role = roleService.getOne(new LambdaQueryWrapperX<Role>().eq(Role::getIsDefault, true).eq(Role::getType, RoleType.customer.getValue()));
            if (role == null) {
                throw new OtherException("获取参会人员角色失败，请通知管理员去角色权限管理中创建");
            }
        }


        User user = userService.getOne(new LambdaQueryWrapperX<User>().eq(User::getExternalKey, userGuid));
        //如果没有查询到对应人员信息，创建正式人员信息
        if (user == null) {
            user = new User();
            user.setUserName(topicUserName);
            user.setNickname(topicUserName);
            user.setEncryptLevel(null);
            user.setUserPwd(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD));
            user.setUserSex(UserSex.secret.getValue());
            user.setUserStatus(UserStatus.normal.getValue());
            //创建普通人员
            if(StrUtil.isNotBlank(userGuid)){
                user.setExternalKey(userGuid);
                user.setUserType(UserType.normal.getValue());
            }
            //如果对接方没有传入用户id，则根据用户信息创建临时人员信息
            else{
                user.setExternalKey(UUIDUtils.getUUID());
                user.setUserType(UserType.temp.getValue());
            }

            userService.save(user);
        }
        String nodeId = null;
        Boardroom boardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meetingId);
        if(StrUtil.isNotBlank(nodeMac)){
            Node node = nodeService.lambdaQuery().eq(Node::getMac, nodeMac).one();
            if (node == null) {
                throw new OtherException("未查询到相应的终端！");
            }

            RoomNodeRel roomNodeRel = roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(node.getPkid(), boardroom.getRoomNo());
            if (roomNodeRel == null) {
                throw new OtherException("未获取到会议室终端信息");
            }

            if (!roomNodeRel.getIsEnable()) {
                throw new OtherException("会议室终端未启用！");
            }

            nodeId = node.getPkid();
        }

        TopicUser topicUser = topicUserService.lambdaQuery().eq(TopicUser::getTopicId, topicId).eq(TopicUser::getUserId, user.getPkid()).oneOpt().orElseGet(TopicUser::new);
        topicUser.setExternalKey(user.getExternalKey());
        topicUser.setUserId(user.getPkid());
        topicUser.setMeetingId(meetingId);
        topicUser.setTopicId(topicId);
        topicUser.setNodeId(nodeId);
        topicUser.setParticipantsType(role.getPkid());
        topicUser.setUserSignStatus(UserSignTypeEnum.Absent.getValue());

        topicUserService.saveExternalTopicUser(topicUser);
    }

    @Override
    public void delAll(List<String> topicUserIds) {
        for (String id : topicUserIds) {
            //删除议题人员
            topicUserService.removeById(id);
        }
    }


    @Override
    public List<TopicUser> findTopicUserByMeetingIdsAndUserIds(List<String> meetingIds, List<String> userIds) {
        return topicUserMapper.findTopicUserByMeetingIdsAndUserIds(meetingIds, userIds);
    }

    @Override
    public List<TopicUser> findTopicUserByTopicIds(List<String> topicIds) {
        if (CollUtil.isEmpty(topicIds)) {
            return new ArrayList<>();
        }
        return topicUserMapper.findTopicUserByTopicIds(topicIds);
    }

    @Override
    public List<Map<String, Integer>> getMeetingStatistics(String userId, Integer year) {
        return topicUserMapper.getMeetingStatistics(userId, year);
    }


    public String getTopicUserSignImgRelativePath(String uploadRoot, String signPath, String meetingId, String userId) {

        // 定义图片路径
        String signImgRelativePath = signPath + "/" + meetingId + "/" + userId + ".png";
        String signImgAbsolutePath = uploadRoot + signImgRelativePath;
        // 读取图片
        File file = new File(signImgAbsolutePath);
        if (minioEnabled) {
            fileUtils.downMinioFile(signImgAbsolutePath);
        }
        // 如果图片存在
        if (file.exists()) {

            //返回人员手写签到图片地址
            return signImgRelativePath;
        }

        return null;
    }

    @Override
    public void deleteByIds(Set<String> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }

        List<TopicUser> topicUserList = super.listByIds(ids);
        super.removeByIds(ids);
        Set<String> meetingIds = topicUserList.stream().map(TopicUser::getMeetingId).collect(Collectors.toSet());
        Set<String> topicIds = topicUserList.stream().map(TopicUser::getTopicId).collect(Collectors.toSet());
        Set<String> userIds = topicUserList.stream().map(TopicUser::getUserId).collect(Collectors.toSet());

        List<Vote> voteList = voteService.list(new LambdaQueryWrapperX<Vote>()
                .inIfPresent(Vote::getTopicId, topicIds));
        Set<String> voteIds = voteList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());

        //删除参会人员的投票历史记录
        voteHistoryService.remove(new LambdaQueryWrapperX<VoteHistory>()
                .inIfPresent(VoteHistory::getVoteId, voteIds)
                .inIfPresent(VoteHistory::getVoteUserId, userIds));

        //删除参会人员的白板批注记录
        whiteboardRecordService.remove(new LambdaQueryWrapperX<WhiteboardRecord>()
                .inIfPresent(WhiteboardRecord::getMeetingId, meetingIds)
                .inIfPresent(WhiteboardRecord::getUserId, userIds));

    }


    @Override
    public void updateNodeIdToNullByParam(Map<String, Object> params) {

        if (CollUtil.isEmpty(params)) {
            return;
        }
        topicUserMapper.updateNodeIdToNullByParam(params);
    }

    @Override
    public List<JSONObject> getTopicUserListByTopicId(List<String> topicIds) {
        List<TopicUser> topicUserList = topicUserService.findTopicUserByTopicIds(topicIds);
        //获取用户信息
        Map<String, User> userMap = userService.getMapByIds(topicUserList.parallelStream().map(TopicUser::getUserId).collect(Collectors.toSet()));
        //设置议题参与人员的用户信息
        topicUserList.removeIf(topicUser -> userMap.get(topicUser.getUserId()) == null);
        topicUserList.forEach(topicUser -> topicUser.setUser(userMap.get(topicUser.getUserId())));
        //对议题参与人员进行排序，按照用户姓名的拼音
        topicUserList.sort(Comparator.comparing(topicUser -> Optional.ofNullable(topicUser).map(TopicUser::getUser).map(User::getUserNamePinyin).orElse("")));

        //转为响应结构
        List<JSONObject> topicUserJsonList = new ArrayList<>();
        for (TopicUser topicUser : topicUserList) {
            User user = topicUser.getUser();
            JSONObject topicUserJson = new JSONObject();
            topicUserJson.put("topicUserId", topicUser.getPkid());
            topicUserJson.put("topicId", topicUser.getTopicId());
            topicUserJson.put("nickName", user.getNickname());
            topicUserJson.put("userId", user.getPkid());
            topicUserJson.put("userNamePinyin", user.getUserNamePinyin());
            topicUserJsonList.add(topicUserJson);
        }
        return topicUserJsonList;
    }

    @Override
    public TopicUser saveExternalTopicUser(TopicUser topicUser) {


        //入座前先移除该座位上的用户
        if(BaseEntity.validPrimaryKey(topicUser.getNodeId())){
            Map<String, Object> params = new HashMap<>();
            params.put("nodeIds", Collections.singletonList(topicUser.getNodeId()));
            params.put("meetingIds", Collections.singletonList(topicUser.getMeetingId()));
            params.put("topicIds", Collections.singletonList(topicUser.getTopicId()));
            this.updateNodeIdToNullByParam(params);
        }

        topicUser.setNodeId(Optional.ofNullable(topicUser.getNodeId()).orElse("0"));
        super.saveOrUpdate(topicUser);

        return topicUser;
    }

    public List<String> saveUserLayoutLog(JSONObject params){
        List<String> seatInfo = new ArrayList<>();
        JSONArray layoutArr = params.getJSONArray("layoutData");
        List<UserDataClassDTO> userLayoutList = layoutArr.toJavaList(UserDataClassDTO.class);
        for (UserDataClassDTO dto : userLayoutList) {
            // 只处理有效的设备绑定关系
            if (dto.getNodeID() != null && !"INIT".equals(dto.getOs()) && !"DEL_".equals(dto.getOs())) {
                seatInfo.add("用户 " + userService.getById(dto.getUserID()).getUserName() + " 入座设备 " + nodeService.getById(dto.getNodeID()).getNodeNo());
            }
        }

        List<String> list = new ArrayList<>();
        list.add("新增用户入座");
        list.add(String.join(", ", seatInfo));
        return list;
    }
}
