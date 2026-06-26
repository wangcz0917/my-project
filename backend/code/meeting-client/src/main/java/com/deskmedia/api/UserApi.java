package com.deskmedia.api;


import cn.hutool.core.codec.Base64Encoder;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.api.request.*;
import com.deskmedia.api.response.*;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.*;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.other.service.DingApiService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.tenant.service.TenantService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.UserFaceDiscern;
import com.deskmedia.business.user.service.*;
import com.deskmedia.dto.UserMeetingStatisticsDayDTO;
import com.deskmedia.dto.UserMeetingStatisticsMonthDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserDetail;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.*;
import org.ehcache.CacheManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("user")
public class UserApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(UserApi.class);

    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private CacheManager cacheManager;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private UserDetailService userDetailService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private UserFaceDiscernService userFaceDiscernService;
    @Autowired
    private DingApiService dingApiService;
    @Autowired
    private TenantService tenantService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private DatumService datumService;


    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;
    @Value("${face.passRate}")
    public float facePassRate;
    @Value("${luxand.licence.key}")
    public String luxandLicenceKey;


    /**
     * 获取用户参加的议题列表
     *
     * @return void
     * @author chenjc
     * @date 2023/12/25 13:50
     */
    @Log(title = "获取用户参加的议题列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("attend/topics")
    public ResultBean attendTopics(@RequestBody UserAttendTopicsRequest request) {

        ArrayList<UserAttendTopicsResponse> responses = new ArrayList<>();

        if (StrUtil.isBlank(request.getMeetingId())) {
            return fail("请输入终端id");
        }

        if (StrUtil.isBlank(request.getUserId())) {
            return fail("请输入用户id");
        }

        //获取用户参与的议题
//        Weekend<TopicUser> topicUserWeekend = Weekend.of(TopicUser.class);
//        WeekendCriteria<TopicUser, Object> weekendCriteria = topicUserWeekend.weekendCriteria();
//        weekendCriteria.andEqualTo(TopicUser::getMeetingId, request.getMeetingId());
//        weekendCriteria.andEqualTo(TopicUser::getUserId, request.getUserId());
        Set<String> userAttendTopicIds = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getMeetingId, request.getMeetingId())
                .eq(TopicUser::getUserId, request.getUserId())).stream().map(TopicUser::getTopicId).collect(Collectors.toSet());
        List<MeetingTopic> meetingTopicList = meetingTopicService.listByIds(userAttendTopicIds);
        for (MeetingTopic meetingTopic : meetingTopicList) {
            responses.add(UserAttendTopicsResponse.entityTo(meetingTopic));
        }


        return ok(responses);
    }


    /**
     * 用户通过用户名和密码登录
     *
     * @return com.deskmedia.base.ResultBean<java.lang.Boolean>
     * @Author chenjiacheng
     * @Date 2019/7/1 15:16
     */
    @Log(title = "用户通过用户名和密码登录", event = LogEvent.login, module = MenuEnum.CLIENT)
    @PostMapping("login")
    public ResultBean login(@RequestBody UserLoginRequest request) {

        String userCode = request.getUserCode();
        String password = request.getPassword();
        String cardNumber = request.getCardNumber();
        String userId = request.getUserId();

        User user = null;
        //用户名密码登录
        if (StrUtil.isNotBlank(userCode) && StrUtil.isNotBlank(password)) {
            user = userService.findUserDataByUserCodeAndPwd(request.getUserCode(), request.getPassword());
            if(user == null){
                return fail("用户名或密码错误");
            }
        }
        //刷卡登录
        else if (StrUtil.isNotBlank(cardNumber)) {
            User userParam = new User();
            userParam.setUserCardNumber(cardNumber);
            List<User> userList = userService.list(new LambdaQueryWrapperX<User>()
                    .eq(User::getUserCardNumber, cardNumber));

            if (CollUtil.isEmpty(userList)) {
                return fail("该卡号未绑定用户");
            }

            if (userList.size() > 1) {
                return fail("该卡号绑定了多个用户");
            }

            user = userList.stream().findFirst().orElse(null);
            if (user == null) {
                return fail("该卡号未绑定用户");
            }
        }
        //用户id登录
        else if (StrUtil.isNotBlank(userId)) {
            user = userService.getById(userId);
        }
        //未知登录参数
        else {
            return fail("参数错误");
        }


        if (user == null) {
            return fail("未获取到用户");
        }

        //验证用户类型
        if (UserType.superManager.getValue().equals(user.getUserType())) {
            return fail("请使用普通用户登录");
        }
        AuthInfo authInfo = getAuthInfo();
        //验证用户与设备是否为同一租户
        if(authInfo.getTenantId() != null){
            if(!authInfo.getTenantId().equals(user.getTenantId())){
                return fail("未获取到用户");
            }
        }

        //设置用户详细信息
        user.setUserDetail(Optional.ofNullable(userDetailService.findByUserId(user.getPkid())).orElseGet(UserDetail::new));
        UserInfoResponse response = UserInfoResponse.entityTo(user);

        authInfo.setUserId(user.getPkid());
        authInfo.setTenantId(user.getTenantId());
        updateAuthInfo(authInfo);
        return ok(response);
    }


    /**
     * 将用户入座到指定终端下
     *
     * @return com.deskmedia.base.ResultBean<com.deskmedia.vo.TopicUserInfo>
     * @Author chenjiacheng
     * @Date 2019/7/1 15:24
     */
    @Log(title = "将用户入座到指定终端下", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("seat")
    public ResultBean seat(@RequestBody UserSeatRequest request) {

        //用户id
        String userId = request.getUserId();
        //终端id
        String nodeId = request.getNodeId();
        //会议id
        String meetingId = request.getMeetingId();
        //是否来宾
        Boolean isGuest = request.getIsGuest();


        if (!isGuest && BaseEntity.invalidPrimaryKey(userId)) {
            return fail("非来宾用户，userId不能为空");
        }

        if (BaseEntity.invalidPrimaryKey(nodeId)) {
            return fail("请输入终端id");
        }

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }

        Node node = nodeService.getById(nodeId);
        if (node == null) {
            return fail("未获取到终端信息");
        }

        MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
        if (meetingTopic == null) {
            return fail("未获取到议题信息");
        }


        //判断所选人员是否参会
        if (!isGuest) {
//            TopicUser paramTopicUser = new TopicUser();
//            paramTopicUser.setMeetingId(meetingTopic.getMeetingId());
//            paramTopicUser.setTopicId(meetingTopic.getPkid());
//            paramTopicUser.setUserId(userId);
            long count = topicUserService.count(new LambdaQueryWrapperX<TopicUser>()
                    .eq(TopicUser::getMeetingId, meetingTopic.getMeetingId())
                    .eq(TopicUser::getTopicId, meetingTopic.getPkid())
                    .eq(TopicUser::getUserId, userId));

            if (count == 0) {
                return fail("该用户未参加本次会议或议题，请重新选择");
            }
        }

        TopicUser seatTopicUser = null;

        //来宾用户
        if (isGuest) {
            // ------------------检测位置坐人--------------------
//            TopicUser topicUserConflict = new TopicUser();
//            topicUserConflict.setMeetingId(meetingTopic.getMeetingId());
//            topicUserConflict.setTopicId(meetingTopic.getPkid());
//            topicUserConflict.setNodeId(nodeId);
            List<TopicUser> topicUsers = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                    .eq(TopicUser::getMeetingId, meetingTopic.getMeetingId())
                    .eq(TopicUser::getTopicId, meetingTopic.getPkid())
                    .eq(TopicUser::getNodeId, nodeId));

            if (CollUtil.isNotEmpty(topicUsers)) {
                TopicUser topicUser2 = topicUsers.parallelStream().filter(topicUser1 -> topicUser1.getUserId() != null && BaseEntity.validPrimaryKey(topicUser1.getUserId())).findAny().orElse(null);
                if (topicUser2 != null) {
                    return fail("该位置已坐人了");
                }
            }
            // --------------------------------------
            //保存临时用户并入座
            seatTopicUser = userService.addApiCasualUser(meetingTopic.getMeetingId(), meetingTopic.getPkid(), nodeId);

            try {
                layoutTemplateService.createScreenAndRefresh(meetingTopic.getMeetingId(), seatTopicUser, FilePathEnum.layout_template_path.getValue(), uploadRoot);
            } catch (Exception e) {
                logger.error("刷新生成来宾前屏/桌牌图片失败", e);
            }
        }
        //指定用户
        else {

            //获取当前用户参与的议题
//            TopicUser topicUserParam = new TopicUser();
//            topicUserParam.setMeetingId(meetingId);
//            topicUserParam.setTopicId(meetingTopic.getPkid());
//            topicUserParam.setUserId(userId);
//            topicUserParam.setNodeId(nodeId);
            seatTopicUser = topicUserService.getOne(new LambdaQueryWrapperX<TopicUser>()
                    .eq(TopicUser::getMeetingId, meetingId)
                    .eq(TopicUser::getTopicId, meetingTopic.getPkid())
                    .eq(TopicUser::getUserId, userId)
                    .eq(TopicUser::getNodeId, nodeId));
            //未入座
            if (seatTopicUser == null) {
                SystemContextHelper.setContextUser(new User(userId));
                seatTopicUser = topicUserService.updateMeetingUserSeat(meetingTopic.getMeetingId(), meetingTopic.getPkid(), userId, nodeId);
                try {
                    layoutTemplateService.createScreenAndRefresh(meetingTopic.getMeetingId(), seatTopicUser, FilePathEnum.layout_template_path.getValue(), uploadRoot);
                } catch (Exception e) {
                    logger.error("刷新生成前屏/桌牌图片失败", e);
                }
            }
        }

        //获取入座用户信息
        User seatUser = userService.getById(seatTopicUser.getUserId());


        //获取每个参会用户的角色
        Map<String, Role> roleIdToRoleMap = roleService.findRoleListByRoleIds(Collections.singletonList(seatTopicUser.getParticipantsType())).parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, role -> role));
        UserSeatResponse seatResponse = UserSeatResponse.entityTo(seatTopicUser, seatUser);
        //设置角色信息
        seatResponse.setParticipateRole(UserSeatResponse.entityTo(roleIdToRoleMap.get(seatTopicUser.getParticipantsType())));
        AuthInfo authInfo = getAuthInfo();
        authInfo.setUserId(seatUser.getPkid());
        updateAuthInfo(authInfo);


        return ok(seatResponse);
    }

    /**
     * 用户离座,将用户从指定终端下离座 如果最小单位为议题则将用户从当前
     * 议题下离座，如果最小单位为会议则将用户在所有议题下离座
     *
     * @return com.deskmedia.base.ResultBean<java.lang.Boolean>
     * @Author chenjiacheng
     * @Date 2019/7/1 16:04
     */
    @Log(title = "用户离座", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("leave")
    public ResultBean leave(@RequestBody UserLeaveRequest request) {

        //用户id
        String userId = request.getUserId();
        //会议id
        String meetingId = request.getMeetingId();
        //终端id 从指定终端上离座
        String nodeId = request.getNodeId();
        //议题id
        String topicId;

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return fail("请输入用户id");
        }

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }

        //根据最小单位决定是否设置议题
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        if (MeetingUnitEnum.topic.equals(meetingUnitConfig)) {
            MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
            topicId = meetingTopic.getPkid();
        } else {
            topicId = null;
        }

        TopicUser seatTopicUser = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getUserId, userId)
                .eq(TopicUser::getMeetingId, meetingId)
                .eq(TopicUser::getTopicId, topicId)).stream().findFirst().orElse(null);

        if (seatTopicUser != null) {
            seatTopicUser.setUser(userService.getById(userId));
        }

        List<String> editUserIds = Collections.singletonList(userId);
        if (CollUtil.isNotEmpty(editUserIds)) {

            List<TopicUser> editUsers = topicUserService.findTopicUserByMeetingIdAndTopicIdAndUserIds(meetingId, topicId, editUserIds);
            Map<String, User> userMap = userService.getMapByIds(editUsers.stream().map(TopicUser::getUserId).collect(Collectors.toSet()));
            editUsers.forEach(e -> e.setUser(userMap.get(e.getUserId())));

            //离坐之后将对应终端桌牌刷成空白
            List<String> noPeopleNodeIds = editUsers.stream().filter(topicUser -> ObjectUtil.isNotNull(topicUser.getNodeId())).map(TopicUser::getNodeId).collect(Collectors.toList());
            if (MeetingUnitEnum.meeting.equals(meetingUnitConfig)) {
                //获取当前进行的议题
                MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
                topicId = meetingTopic.getPkid();
            }
            if(noPeopleNodeIds.size() > 0){
                String finalTopicId = topicId;
                new Thread(() -> {
                    // 生成人员前后屏
                    layoutTemplateService.createLayoutTemp(new ArrayList<>(), noPeopleNodeIds, meetingId, finalTopicId, FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);
                }).start();
            }
        }

        //用户离座
        Map<String, Object> params = new HashMap<>();
        params.put("nodeIds", Collections.singletonList(nodeId));
        params.put("userIds", Collections.singletonList(userId));
        params.put("meetingIds", Collections.singletonList(meetingId));
        //如果议题模式则仅离座当前议题
        params.put("topicIdIds", BaseEntity.invalidPrimaryKey(topicId) ? null : Collections.singletonList(topicId));
        topicUserService.updateNodeIdToNullByParam(params);

        //置空token用户信息
        AuthInfo authInfo = getAuthInfo();
        authInfo.setUserId(null);
        updateAuthInfo(authInfo);

        return ok();
    }


    /**
     *
     * 获取用户信息
     * @return com.deskmedia.base.ResultBean<java.lang.Boolean>
     * @Author chenjiacheng
     * @Date 2019/7/1 16:04
     */
    @Log(title = "获取用户信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("info")
    public ResultBean info(@RequestBody UserInfoRequest request) {

        //用户id
        String userId = request.getUserId();

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return fail("请输入用户id");
        }

        User user = userService.getById(userId);

        if (user == null) {
            return fail("未获取到用户信息");
        }

        //设置用户详细信息
        user.setUserDetail(Optional.ofNullable(userDetailService.findByUserId(user.getPkid())).orElseGet(UserDetail::new));
        UserInfoResponse response = UserInfoResponse.entityTo(user);
        return ok(response);
    }


    /**
     * 用户扫码登录
     *
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/8 13:57
     */
    @Log(title = "用户扫码登录", event = LogEvent.login, module = MenuEnum.CLIENT)
    @PostMapping("scanLogin")
    public ResultBean scanLogin(@RequestBody UserScanLoginRequest request) {

        String nodeId = request.getNodeId();
        String userId = request.getUserId();

        if (BaseEntity.invalidPrimaryKey(nodeId)) {
            return fail("终端id不能为空");
        }

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return fail("用户id不能为空");
        }


//        RoomNodeRel roomNodeRelParam = new RoomNodeRel();
//        roomNodeRelParam.setNodeId(nodeId);
        List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .eq(RoomNodeRel::getNodeId, nodeId));

        RoomNodeRel roomNodeRel = roomNodeRelList.stream().findFirst().orElse(null);
        if (roomNodeRel == null) {
            throw new OtherException(MessageFormat.format("用户扫码登陆时，未获取到会议室终端信息，终端id={0}， 用户id={1}", nodeId, userId));
        }

        WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfigByRoomNo(roomNodeRel.getRoomNo());

        JSONObject json = new JSONObject();
        json.put("userId", Base64Encoder.encode(String.valueOf(userId)));

        //通知门牌登录
        String meetingReloadCommand = SocketSend.composeSendInfo(WebSocketMarking.userScanLogin.value, json.toJSONString(), null, null, null, new String[]{nodeId}, new Integer[]{ClientType.DOORPLATE.getValue()});
        sendWebSocketSimpleCommand(webSocketConfig, meetingReloadCommand);

        return ok();

    }


    /**
     * 钉钉免登
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/19 14:14
     */
    @Log(title = "钉钉免登", event = LogEvent.login, module = MenuEnum.CLIENT)
    @PostMapping("dingFreeLogin")
    public ResultBean dingFreeLogin(@RequestBody UserDingFreeLoginRequest request) {

        String code = request.getCode();
        String tenantId = request.getTenantId();

        if (StrUtil.isBlank(code)) {
            return fail("请输入登录授权码");
        }


        if (StrUtil.isBlank(tenantId)) {
            return fail("租户id不能为空");
        }

        Tenant tenant = tenantService.getById(tenantId);
        if (tenant == null) {
            return fail("未获取到租户信息");
        }

        //设置当前租户到系统上下文中
        SystemContextHelper.setContextTenant(tenant);
        //获取用户信息
        User user = userService.getById(code);
        if(user == null){
            user = dingApiService.freeLogin(tenantId, code);
        }

        if (user == null) {
            return fail("未获取到用户信息");
        }

        UserInfoResponse userInfoResponse = UserInfoResponse.entityTo(user);

        //更新用户及token
        AuthInfo authInfo = new AuthInfo();
        authInfo.setUserId(user.getPkid());
        authInfo.setTenantId(tenant.getPkid());
        updateAuthInfo(authInfo);
        return ok(userInfoResponse);
    }


    /**
     * 用户签到
     *
     * @Author chenjiacheng
     * @Date 2019/7/1 16:24
     */
    @Log(title = "用户签到", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("sign")
    public ResultBean sign(@RequestBody UserSignRequest request) {


        //用户id
        String userId = request.getUserId();
        //会议id
        String meetingId = request.getMeetingId();
        //手写签到
        String signature = request.getSignature();

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return fail("请输入用户id");
        }

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }

        //保存手写签到
        if (StrUtil.isNotBlank(signature)) {

            String finalUserId = userId;
            String finalMeetingId = meetingId;
            new Thread(() -> {

                //保存用户签到图片
                try {
                    attachmentService.uploadBase64(signature, "png", uploadRoot + FilePathEnum.user_sign_path.getValue() + finalMeetingId + "/", finalUserId);
                } catch (Exception e) {
                    logger.error("保存用户签到图片失败", e);
                }

            }).start();

        }

        Date nowDate = new Date();
        // 当前会议最小单位是否是会议模式
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isLeastUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);
        //如果当前会议是会议模式，修改當前人员在所有终端下的操作
        if (isLeastUnit) {
            //获取被修改签到的用户

//            TopicUser topicUserParam = new TopicUser();
//            topicUserParam.setMeetingId(meetingId);
//            topicUserParam.setUserId(userId);
            List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                    .eq(TopicUser::getMeetingId, meetingId)
                    .eq(TopicUser::getUserId, userId));

            if (topicUserList != null && topicUserList.size() > 0) {
                for (TopicUser topicUser : topicUserList) {
                    topicUser.setUserSignStatus(UserSignTypeEnum.SignIn.getValue());
                    topicUser.setUserSignTime(nowDate);
                    topicUser.setUpdateTime(nowDate);
                    topicUserService.updateById(topicUser);
                }
            } else {
                return fail("未获取到参会人员信息");
            }
        } else {

            //获取进行中的议题
            MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
            if (meetingTopic == null) {
                return fail("未获取到议题信息");
            }

            //获取议题参会用户
//            TopicUser topicUserParam = new TopicUser();
//            topicUserParam.setMeetingId(meetingId);
//            topicUserParam.setTopicId(meetingTopic.getPkid());
//            topicUserParam.setUserId(userId);
            TopicUser topicUser = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                    .eq(TopicUser::getMeetingId, meetingId)
                    .eq(TopicUser::getTopicId, meetingTopic.getPkid())
                    .eq(TopicUser::getUserId, userId)).stream().findFirst().orElse(null);
            if (topicUser == null) {
                return fail("未获取到参会人员信息");
            }

            topicUser.setUserSignStatus(UserSignTypeEnum.SignIn.getValue());
            topicUser.setUserSignTime(nowDate);
            topicUser.setUpdateTime(nowDate);
            topicUserService.updateById(topicUser);
        }
        return ok(true);
    }

    /**
     * 用户参会
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2025-03-31 15:06
     */
    @Log(title = "用户参会", event = LogEvent.add, module = MenuEnum.CLIENT)
    @PostMapping("attendMeeting")
    public ResultBean attendMeeting(@RequestBody UserAttendMeetingRequest request) {


        //用户id
        String userId = request.getUserId();
        //会议id
        String meetingId = request.getMeetingId();
        //角色id
        String roleId = request.getRoleId();

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return fail("请输入用户id");
        }

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }

        //获取角色信息
        Role role = Optional.ofNullable(roleId).filter(BaseEntity::validPrimaryKey).map(e -> roleService.getById(e)).orElse(null);

        //如果角色为空 则获取默认前端角色
        if (role == null) {
            role = roleService.getOne(new LambdaQueryWrapperX<Role>().eq(Role::getIsDefault, true).eq(Role::getType, RoleType.customer.getValue()));
            if (role == null) {
                throw new OtherException("获取参会人员角色失败，请通知管理员去角色权限管理中创建");
            }
        }


        // 当前会议最小单位是否是会议模式
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isLeastUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);
        //如果当前会议是会议模式，修改當前人员在所有终端下的操作
        if (isLeastUnit) {

            List<MeetingTopic> meetingTopicList = meetingTopicService.lambdaQuery().eq(MeetingTopic::getMeetingId, meetingId).list();
            List<TopicUser> topicUserList = new ArrayList<>();
            for (MeetingTopic meetingTopic : meetingTopicList) {
                TopicUser topicUser = new TopicUser();
                topicUser.setUserId(userId);
                topicUser.setMeetingId(meetingId);
                topicUser.setTopicId(meetingTopic.getPkid());
                topicUser.setParticipantsType(role.getPkid());
                topicUser.setUserSignStatus(UserSignTypeEnum.Absent.getValue());
                topicUserList.add(topicUser);
            }
            topicUserService.saveBatch(topicUserList);
        } else {

            //获取进行中的议题
            MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
            if (meetingTopic == null) {
                return fail("未获取到议题信息");
            }

            //获取议题参会用户
            TopicUser topicUser = topicUserService.list(new LambdaQueryWrapperX<TopicUser>().eq(TopicUser::getMeetingId, meetingId).eq(TopicUser::getTopicId, meetingTopic.getPkid()).eq(TopicUser::getUserId, userId)).stream().findFirst().orElse(null);
            if (topicUser == null) {
                topicUser = new TopicUser();
                topicUser.setUserId(userId);
                topicUser.setMeetingId(meetingId);
                topicUser.setTopicId(meetingTopic.getPkid());
                topicUser.setParticipantsType(role.getPkid());
                topicUser.setUserSignStatus(UserSignTypeEnum.Absent.getValue());
                topicUserService.save(topicUser);
            }

        }
        return ok(true);
    }

    /**
     * 修改用户信息
     *
     * @return com.deskmedia.base.ResultBean<java.lang.Boolean>
     * @author chenjiacheng
     * @date 2019/7/1 16:47
     */
    @Log(title = "修改用户信息", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("edit")
    public ResultBean edit(@RequestBody UserEditRequest request) {

        //请求信息中的参数列表，仅用来验证参数是否存在
        String userId = request.getUserId();
        String oldPassword = request.getOldPassword();
        String newPassword = request.getNewPassword();
        String nickname = request.getNickname();
        String userName = request.getUserName();
        String avatar = request.getAvatar();
        String emailVerifyCode = request.getEmailVerifyCode();
        String smsVerifyCode = request.getSmsVerifyCode();
        String phone = request.getPhone();
        String email = request.getEmail();
        Integer userLanguage = request.getUserLanguage();


        if (userId == null) {
            return fail("未获取到用户信息");
        }

        User user = userService.getById(userId);

        if (user == null) {
            return fail("未获取到用户信息");
        }

        UserDetail userDetail = Optional.ofNullable(userDetailService.findByUserId(userId)).orElseGet(UserDetail::new);

        //如果密码不为空则认为用户在修改密码
        if (StrUtil.isNotBlank(oldPassword) || StrUtil.isNotBlank(newPassword)) {

            if (StrUtil.isEmpty(oldPassword)) {
                return fail("请输入原密码");
            }

            if (StrUtil.isEmpty(newPassword)) {
                return fail("请输入新密码");
            }

            //如果原密码正确则设置新密码
            if (user.getUserPwd().equals(oldPassword)) {
                user.setUserPwd(newPassword);
            } else {
                return fail("修改失败,原始密码错误");
            }
        }

        //修改用户头像
        if (StrUtil.isNotBlank(avatar)) {

            try {

                String fileName = FilePathEnum.user_avatar_path.getValue() + FileUtils.getFileName(ConstKit.USER_FACE_FORMAT);

                //base64转成图片
                fileUtils.base64StrToImage(avatar, uploadRoot + fileName);

                //保存上传的头像
                user.setAvatarPath(fileName);

            } catch (Exception e) {
                return fail("上传头像失败");
            }
        }


        //修改名称
        if (StrUtil.isNotBlank(userName)) {
            user.setUserName(userName);
        }

        //修改昵称
        if (StrUtil.isNotBlank(nickname)) {

            //验证昵称是否存在
//            User validateUser = new User();
//            validateUser.setNickname(nickname);
            User validateUser = userService.getOne(new LambdaQueryWrapperX<User>()
                    .eq(User::getNickname, nickname));

            //昵称已被使用
            if (validateUser != null && !validateUser.getPkid().equals(userId)) {
                return fail("昵称已被使用");
            }

            user.setNickname(nickname);
        }

        //手机号和原来的不一致
        if (phone != null && !phone.equals(user.getPhone())) {

            //需要验证短信验证码
            //手机号不为空或空字符串
            if (StrUtil.isNotBlank(phone.trim())) {

                //验证手机号码是否已绑定
//                User userParam = new User();
//                userParam.setPhone(phone);
                List<User> users = userService.list(new LambdaQueryWrapperX<User>()
                        .eq(User::getPhone, phone));
                if (users != null && users.size() >= 1) {
                    return fail("该手机号码已绑定用户");
                }

                if (StringUtils.isEmpty(smsVerifyCode)) {
                    return fail("请输入短信验证码");
                }

                String validateCode = CacheUtils.getVerifyCode(cacheManager, phone);

                if (StringUtils.isEmpty(validateCode)) {
                    return fail("请先获取短信验证码");
                }

                if (!validateCode.equals(smsVerifyCode)) {
                    return fail("短信验证码不正确");
                } else {
                    CacheUtils.removeVerifyCode(cacheManager, phone);
                }

                user.setPhone(phone);
            }
        }


        //邮箱和原来的不一致
        if (email != null && !email.equals(user.getEmail())) {

            //需要验证邮箱验证码
            //邮箱不为空或空字符串
            if (StrUtil.isNotBlank(email.trim())) {
                if (StringUtils.isEmpty(emailVerifyCode)) {
                    return fail("请输入邮箱验证码");
                }

                String validateCode = CacheUtils.getVerifyCode(cacheManager, email);

                if (StringUtils.isEmpty(validateCode)) {
                    return fail("请先获取邮箱验证码");
                }

                if (!validateCode.equals(emailVerifyCode)) {
                    return fail("邮箱验证码不正确");
                } else {
                    CacheUtils.removeVerifyCode(cacheManager, email);
                }

                user.setEmail(email);
            }
        }
        if(userLanguage != null){
            userDetail.setUserLanguage(userLanguage);
        }

        //保存修改
        userService.updateUserAndDetail(user, userDetail);

        return ok();
    }


    //===============================================以下为附加接口=================================================

    /**
     * 判断当前议题是否有主持人【该方法从升降机复制 ==> 用于主持人分享功能】
     *
     * @param meetingId 当前会议编号
     * @param topicId   当前议题编号
     * @return com.deskmedia.base.ResultBean
     * @author yhb copy from yangaodi
     * @date 2019/11/11
     */
    @PostMapping("/getIsThereAModerator")
    public ResultBean getIsThereAModerator(String meetingId, String topicId) {
        // 判断
        if (meetingId == null) {
            throw new OtherException("会议id不能为空");
        }
        if (topicId == null) {
            MeetingTopic proceedTmeetingtopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
            if (proceedTmeetingtopic == null) {
                throw new OtherException("该议题不存在");
            }
            topicId = proceedTmeetingtopic.getPkid();
        }
        boolean isThereAModerator = false;
        // 获取主持人角色信息
        Role roleByCode = roleService.getRoleByCode(ConstKit.CHAIRPERSON);
        //得到当前会议议题中的主持人数量
        List<TopicUser> list = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                .eq(TopicUser::getMeetingId, meetingId)
                .eq(TopicUser::getTopicId, topicId)
                .eq(TopicUser::getParticipantsType, roleByCode.getPkid()));
        int isThereAModeratorCount = list.size();
        //判断数量是否大于零
        if (isThereAModeratorCount > 0) {
            //大于则标识有主持人
            isThereAModerator = true;
        }
        return ok(isThereAModerator);
    }

    /**
     * 获取主持人的议员编号（topicUserIDs）【该方法从升降机复制 ==> 用于主持人分享功能】
     *
     * @param meetingId 当前会议编号
     * @param topicId   当前议题编号
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/11/11
     */
    @RequestMapping("/getHostTopicUserIds")
    public ResultBean getHostTopicUserIds(String meetingId, String topicId) {
        // 判断
        if (meetingId == null) {
            throw new OtherException("会议id不能为空");
        }
        if (topicId == null) {
            MeetingTopic proceedTmeetingtopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
            if (proceedTmeetingtopic == null) {
                throw new OtherException("该议题不存在");
            }
            topicId = proceedTmeetingtopic.getPkid();
        }
        // 查询
        List<String> topicUserIds = topicUserService.getHostTopicUserIds(meetingId, topicId);
        return ok(topicUserIds);
    }


    /**
     * 用户列表
     *
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/8 13:57
     */
    @PostMapping("list")
    public ResultBean list(@RequestBody UserListRequest request) {

        //一些可选的条件
        Map<String, Object> optionalCondition = new HashMap<>();
        optionalCondition.put("search", request.getSearch());
        optionalCondition.put("departmentId", request.getDepartmentId());

        //用户类型条件
        List<Integer> userTypes = Arrays.asList(UserType.normal.getValue(), UserType.work.getValue(), UserType.clerk.getValue());
        //用户状态条件
        List<Integer> userStatuses = Collections.singletonList(UserStatus.normal.getValue());

        //获取用户列表
        List<User> userList = userService.findUsersList(optionalCondition, userTypes, userStatuses);
        //转为相应结构
        List<UserListResponse> responses = userList.parallelStream().map(UserListResponse::entityTo).collect(Collectors.toList());
        return ok(responses);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取用户前屏图片，如果没有则生成
     *
     * @Author:chenjiacheng
     * @Date:2018/10/19 10:06
     */
    @RequestMapping("beforeScreenPicture")
    public void beforeScreenPicture(HttpServletResponse response, @RequestBody UserBeforeScreenPictureRequest request) throws IOException {

        String imageType = Optional.ofNullable(request.getImageType()).orElse(UserBeforeScreenPictureRequest.DEFAULT_IMAGE_TYPE);
        String nodeMac = request.getNodeMac();

        if (StrUtil.isBlank(nodeMac)) {
            throw new OtherException("请输入终端mac地址");
        }


//        Node nodeParam = new Node();
//        nodeParam.setMac(nodeMac);
        Node node = nodeService.getOne(new LambdaQueryWrapperX<Node>()
                .eq(Node::getMac, nodeMac));

        if (node == null) {
            throw new OtherException("未获取到终端信息");
        }
        logger.info("获取终端前屏成功" + node.getNodeNo());

//        RoomNodeRel roomNodeRelParam = new RoomNodeRel();
//        roomNodeRelParam.setNodeId(node.getPkid());
        List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .eq(RoomNodeRel::getNodeId, node.getPkid()));
        //升降器或桌牌只会授权在一个会议室，所以取任意一个会议室终端信息
        RoomNodeRel roomNodeRel = roomNodeRelList.stream().findAny().orElse(null);

        //防止终端未关联到会议室
        if (roomNodeRel == null) {
            this.getBeforeScreen(null, null, null, null, response, false, imageType);
            return;
        }


        try {


            Map<String, Object> params = new HashMap<>();
            params.put("roomNos", Collections.singletonList(roomNodeRel.getRoomNo()));
            params.put("statuses", Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
            params.put("type", MeetingTypeEnum.ORDINARY.getValue());
            Meeting meeting = meetingService.findMeetingListByParams(params).stream().findFirst().orElse(null);

            String meetingId = null;
            String userId = null;
            //当前会议的状态，是否是在开会
            boolean meetingOpening = false;
            if (meeting != null) {
                meetingOpening = MeetingStatus.progress.getValue().equals(meeting.getStatus()) || MeetingStatus.prepare.getValue().equals(meeting.getStatus());
                meetingId = meeting.getPkid();
                MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
                if (BaseEntity.validPrimaryKey(roomNodeRel.getNodeId())) {
                    TopicUser topicUser = topicUserService.findApiNodeJoinUserInfo(meetingId, meetingTopic.getPkid(), roomNodeRel.getNodeId());
                    if (topicUser != null) {
                        userId = topicUser.getUserId();
                    }
                }
            }


            //判断是否没有会议没有人员入座
            if (!meetingOpening || StrUtil.isBlank(meetingId) || StrUtil.isBlank(userId)) {
                //没有则刷默认前屏图片
                this.getBeforeScreen(roomNodeRel.getRoomNo(), null, null, roomNodeRel.getNodeId(), response, false, imageType);
            } else {
                //否则刷新已有的前屏
                this.getBeforeScreen(null, meetingId, userId, null, response, true, imageType);
            }

        } catch (Exception e) {
            //异常则刷新默认的图片
            logger.error(MessageFormat.format("获取用户前屏图片失败并返回默认的图片，客户端请求参数={0}", JSONObject.toJSONString(request)), e);
            this.getBeforeScreen(roomNodeRel.getRoomNo(), null, null, roomNodeRel.getNodeId(), response, false, imageType);

        }
    }

    /**
     * 刷新指定的图片
     *
     * @param meetingId
     * @param userId
     * @param response
     * @param status
     * @return void
     * @author gxx
     * @date 2019/8/12 15:48
     */
    public void getBeforeScreen(String roomNo, String meetingId, String userId, String nodeId, HttpServletResponse response, boolean status, String imageType) throws IOException {

        FileInputStream beforeScreenInputStream = null;


        ByteArrayOutputStream byteArrayOutputStream = null;
        String beforeScName = "";
        try (OutputStream fileOutputStream = response.getOutputStream()) {
            //图片文件名称
            String fileName;
            //判断是否刷指定图片的状态 true:刷新已有的前屏 false:刷新默认前屏
            if (status) {
                //刷新已有的前屏
                //前屏文件名称 1:前屏
                beforeScName = meetingId + "-" + userId + "-" + 1;
                //读取前屏图片
                if (minioEnabled) {
                    fileUtils.downMinioFile(uploadRoot + FilePathEnum.layout_template_path.getValue() + "/" + meetingId + "/" + beforeScName + ".jpg");
                }
                File beforeScreenFile = new File(uploadRoot + FilePathEnum.layout_template_path.getValue() + "/" + meetingId + "/" + beforeScName + ".jpg");


                //如果该用户的前屏图片不存在
                if (!beforeScreenFile.exists()) {
                    User user = userService.getById(userId);
                    logger.warn("未获取到用户的前屏图片，正在重新生成;用户昵称" + user.getNickname() + " 会议id：" + meetingId + " 前屏名称：" + beforeScName + " 文件地址：" + uploadRoot + FilePathEnum.layout_template_path.getValue() + "/" + meetingId + "/" + beforeScName + ".jpg");

                    MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);

                    List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                            .eq(TopicUser::getMeetingId, meetingId)
                            .eq(TopicUser::getUserId, userId));
                    topicUserList.forEach(e -> e.setUser(user));

                    // 生成人员前后屏
                    layoutTemplateService.createLayoutTemp(topicUserList, new ArrayList<>(), meetingId, meetingTopic.getPkid(), FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);

                    //如果该用户的前屏图片不存在
                    if (!beforeScreenFile.exists()) {
                        throw new OtherException("未获取到用户的前屏图片，二次生成失败;用户昵称" + user.getNickname() + " 会议id：" + meetingId + " 前屏名称：" + beforeScName + " 文件地址：" + uploadRoot + FilePathEnum.layout_template_path.getValue() + "/" + meetingId + "/" + beforeScName + ".jpg");
                    }
                }
                beforeScreenInputStream = new FileInputStream(beforeScreenFile);
                byteArrayOutputStream = new ByteArrayOutputStream();
                if (!beforeScreenFile.getName().endsWith(imageType)) {
                    ImgUtil.convert(beforeScreenInputStream, imageType, byteArrayOutputStream);
                } else {
                    IoUtil.copy(beforeScreenInputStream, byteArrayOutputStream);
                }
                fileName = URLEncoder.encode(beforeScName, "UTF-8");

                //logger.info("获取用户前屏成功" + userService.getById(userId).getNickname() + "大小" + byteArrayOutputStream.size() + "图片地址" + beforeScreenFile.getAbsolutePath());
            } else {
                // 获取终端绑定的前屏
                RoomNodeRel roomNodeRel = roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(nodeId, roomNo);
                LayoutTemplate layoutTemplate1;
                if (roomNodeRel != null && roomNodeRel.getLayoutTemplateId() != null) {
                    layoutTemplate1 = layoutTemplateService.getById(roomNodeRel.getLayoutTemplateId());
                } else {
                    //判断是否存在新款前屏模板
                    LayoutTemplate newFrontDefaultTemplate = layoutTemplateService.getNewFrontDefaultTemplate();
                    if (ObjectUtil.isNotNull(newFrontDefaultTemplate)) {
                        layoutTemplate1 = newFrontDefaultTemplate;
                    } else {
                        //查询默认前屏地址
                        layoutTemplate1 = layoutTemplateService.getDefaultBeforeScreenTemplate();
                    }
                }
                beforeScName = "/UploadFile/LayoutTemplate/Background/800-400.jpg";
                if (layoutTemplate1 != null) {
                    beforeScName = layoutTemplate1.getBackgroundImg();
                }
                if (minioEnabled) {
                    fileUtils.downMinioFile(uploadRoot + beforeScName);
                }
                //读取默认前屏图片
                File beforeScreenFile = new File(uploadRoot + beforeScName);
                //如果默认的前屏图片不存在
                if (!beforeScreenFile.exists()) {
                    logger.error("未获取到默认前屏图片，请检查基础数据;会议id：" + meetingId + " 前屏名称：" + beforeScName + " 文件地址：" + uploadRoot + FilePathEnum.layout_template_path.getValue() + "/" + meetingId + "/" + beforeScName + ".jpg");
                    throw new OtherException("未获取到默认前屏图片，请检查基础数据");
                }
                byteArrayOutputStream = new ByteArrayOutputStream();
                beforeScreenInputStream = new FileInputStream(beforeScreenFile);
                if (!beforeScName.endsWith(imageType)) {
                    ImgUtil.convert(beforeScreenInputStream, imageType, byteArrayOutputStream);
                } else {
                    IoUtil.copy(beforeScreenInputStream, byteArrayOutputStream);
                }

                fileName = URLEncoder.encode("default", "UTF-8");
            }
            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + "." + imageType);
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Cache-Control", "no-cache");
            response.setDateHeader("Expires", 0);
            fileOutputStream.write(byteArrayOutputStream.toByteArray());
            fileOutputStream.flush();
        } catch (Exception e) {
            logger.error("前屏错误", e);
        } finally {


            if (beforeScreenInputStream != null) {
                beforeScreenInputStream.close();
            }

            if (byteArrayOutputStream != null) {
                byteArrayOutputStream.close();
            }
            if (minioEnabled) {
                try {
                    File newFile = FileUtil.newFile(uploadRoot + FilePathEnum.layout_template_path.getValue() + "/" + meetingId + "/" + meetingId + "-" + userId + "-" + 1 + ".jpg");
                    File file = FileUtil.newFile(uploadRoot + beforeScName);
                    if (newFile.isFile() && newFile.exists()) {
                        newFile.delete();
                    }
                    if (file.isFile() && file.exists()) {
                        file.delete();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }


    }


    /**
     * 获取人脸特征列表
     *
     * @author chenjc
     * @date 2023/11/10 9:08
     */
    @Log(title = "获取人脸特征列表", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("face/list")
    public ResultBean faceList() {
        List<UserFaceDiscern> userFaceDiscerns = userFaceDiscernService.list(new LambdaQueryWrapperX<UserFaceDiscern>()
                .eq(UserFaceDiscern::getStatus, UserFaceDiscernStatus.verifying_success.getValue()));
        List<UserFaceListResponse> responses = userFaceDiscerns.parallelStream().map(e -> UserFaceListResponse.entityTo(e, uploadUrl)).collect(Collectors.toList());
        return ok(responses);
    }


    /**
     * 更新用户人脸库状态
     *
     * @author chenjc
     * @date 2023/11/10 9:08
     */
    @Log(title = "更新用户人脸库状态", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("updateFaceStatus")
    public ResultBean updateFaceStatus(@RequestBody UserUpdateFaceStatusRequest request) {
        String userId = request.getUserId();
        if (userId == null) {
            logger.error("更新用户人脸库状态失败，userId为空");
            return fail("用户id不能为空");
        }

        userFaceDiscernService.updateUserFaceFail(userId);
        return ok();
    }


    /**
     * 获取用户参会统计（月度）
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/12/26 10:49
     */
    @Log(title = "获取用户参会统计（月度）", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("meetingStatistics/day")
    public ResultBean meetingStatisticsDay(@RequestBody MeetingUserMeetingDayRequest request) {

        String userId = request.getUserId();
        String startDate = request.getStartDate();
        String endDate = request.getEndDate();

        if (StrUtil.isBlank(userId)) {
            return fail("用户id不能为空");
        }

        if (StrUtil.isBlank(startDate) || StrUtil.isBlank(endDate)) {
            return fail("开始时间或结束时间不能为空");
        }

        List<UserMeetingStatisticsDayDTO> statisticsDayDTOS = meetingService.findUserMeetingStatisticsDay(userId, startDate, endDate);
        List<UserMeetingStatisticsDayResponse> monthlyMeetingCountList = statisticsDayDTOS.stream().map(e -> new UserMeetingStatisticsDayResponse().setDay(e.getDay()).setCount(e.getCount())).collect(Collectors.toList());
        return ok(monthlyMeetingCountList);
    }


    /**
     * 获取用户参会统计（年度）
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/12/26 10:49
     */
    @Log(title = "获取用户参会统计（年度）", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("meetingStatistics/month")
    public ResultBean meetingStatisticsMonth(@RequestBody UserMeetingStatisticsMonthRequest request) {

        String userId = request.getUserId();
        String year = request.getYear();

        if (StrUtil.isBlank(userId)) {
            return fail("用户id不能为空");
        }

        if (StrUtil.isBlank(year)) {
            return fail("年份不能为空");
        }

        List<UserMeetingStatisticsMonthDTO> statisticsMonthDTOS = meetingService.findUserMeetingStatisticsMonth(userId, year);
        List<UserMeetingStatisticsMonthResponse> monthlyMeetingCountList = statisticsMonthDTOS.stream().map(e -> new UserMeetingStatisticsMonthResponse().setMonth(e.getMonth()).setCount(e.getCount())).collect(Collectors.toList());
        return ok(monthlyMeetingCountList);
    }


}

