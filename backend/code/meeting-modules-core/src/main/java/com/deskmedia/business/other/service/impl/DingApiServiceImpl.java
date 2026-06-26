package com.deskmedia.business.other.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.dingtalkrooms_1_0.models.QueryMeetingRoomListResponseBody;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingDetail;
import com.deskmedia.business.meeting.entity.MeetingTemplate;
import com.deskmedia.business.meeting.service.ExtendFieldGroupService;
import com.deskmedia.business.meeting.service.MeetingDetailService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.other.service.DingApiService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Area;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.AreaService;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.service.*;
import com.deskmedia.dingding.DingHelper;
import com.deskmedia.dingding.DingUrlConstant;
import com.deskmedia.dto.MeetingCopyDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.MD5Utils;
import com.deskmedia.utils.MapUtil;
import com.deskmedia.utils.StringUtil;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiUserGetuserinfoRequest;
import com.dingtalk.api.response.OapiDepartmentListResponse;
import com.dingtalk.api.response.OapiUserGetResponse;
import com.dingtalk.api.response.OapiUserGetuserinfoResponse;
import com.dingtalk.api.response.OapiV2DepartmentGetResponse;
import com.taobao.api.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DingApiServiceImpl implements DingApiService {
    @Autowired
    CacheService cacheService;
    @Autowired
    DingHelper dingHelper;
    @Autowired
    DepartmentService departmentService;
    @Autowired
    UserService userService;
    @Autowired
    UserDepartmentRelService userDepartmentRelService;
    @Autowired
    BoardroomService boardroomService;
    @Autowired
    AreaService areaService;
    @Autowired
    MeetingTemplateService meetingTemplateService;
    @Autowired
    ExtendFieldGroupService extendFieldGroupService;
    @Autowired
    MeetingService meetingService;
    @Autowired
    RoomMeetingService roomMeetingService;
    @Autowired
    private UserDetailService userDetailService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private AreaService iAreaService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;


    @Value("${upload.root}")
    private String uploadRoot;

    @Override
    public ResultBean synchronizeDingUser() {
        //获取accessToken
        String accessToken = dingHelper.dingAccessToken();
        //查询本地部门数据
        List<Department> departmentList = departmentService.list();
        boolean b = synchronizeDept(accessToken, departmentList);
        if (b) {
            return new ResultBean(ResultBean.SUCCESS, "同步成功", null);
        } else {
            return new ResultBean(ResultBean.FAIL, "同步失败", null);
        }
    }

    private Boolean synchronizeDept(String accessToken, List<Department> departmentList) {


        //1.找出钉钉部门和本地不一样的地方 更改本地的部门属性  除了parentId
        Map<Long, Department> dingIdToLocalDepartmentMap = departmentList.stream().filter(x -> !org.springframework.util.StringUtils.isEmpty(x.getDingId())).collect(Collectors.toMap(Department::getDingId, Department -> Department));
        //获取钉钉所有部门列表
        List<OapiDepartmentListResponse.Department> dingDepartmentList = dingHelper.getDingDeptByDeptId(null, accessToken, true);

        //获取最新的部门列表（包含本地部门和钉钉部门）
        List<Department> allDepartmentList = dingDepartmentList.parallelStream().map(dingDepartment -> {

            //获取钉钉的部门领导id取第一个
            OapiV2DepartmentGetResponse.DeptGetResponse rsp = dingHelper.getDetailDingDeptByDeptId(String.valueOf(dingDepartment.getId()), accessToken);
            List<String> deptManagerUseridList = rsp.getDeptManagerUseridList();
            String dingDirectorId = null;
            if (CollUtil.isNotEmpty(deptManagerUseridList)) {
                dingDirectorId = deptManagerUseridList.get(0);
            }

            Department localDepartment = dingIdToLocalDepartmentMap.get(dingDepartment.getId());

            //如果本地没有这个部门，则新增一个
            if (localDepartment == null) {
                localDepartment = new Department();
            }

            //设置最新的钉钉部门信息
            localDepartment.setDingDirectorId(dingDirectorId);
            localDepartment.setName(dingDepartment.getName());
            localDepartment.setDingId(dingDepartment.getId());
            //钉钉部门的parentId为空，表示这是一个顶级部门
            localDepartment.setDingParentId(dingDepartment.getParentid());
            return localDepartment;
        }).collect(Collectors.toList());

        //批量添加新部门
        List<Department> newDepartmentList = allDepartmentList.parallelStream().filter(department -> BaseEntity.invalidPrimaryKey(department.getPkid())).collect(Collectors.toList());
        departmentService.saveBatch(newDepartmentList);

        //钉钉部门id到本地部门id映射
        Map<Long, String> dingIdToLocalId = allDepartmentList.parallelStream().collect(Collectors.toMap(Department::getDingId, BaseEntity::getPkid));
        //设置每个部门的上级id
        allDepartmentList.parallelStream().forEach(department -> {
            //钉钉部门的上级id为空表示这一顶级部门
            if (department.getDingParentId() == null) {
                department.setParentId(Department.DEPARTMENT_TOP_ID);
            } else {
                department.setParentId(dingIdToLocalId.get(department.getDingParentId()));
            }
        });
        //单个更新每个部门的上级部门id
        allDepartmentList.forEach(department -> departmentService.updateById(department));


        //查询本地部门人员数据
//        List<User> localUserList = userService.queryListByWhere(new User() {{
//            setUserType(UserType.normal.getValue());
//        }});
        List<User> localUserList = userService.list(new LambdaQueryWrapperX<User>()
                .eq(User::getUserType, UserType.normal.getValue()));

        //获取并设置本地用户的用户详情
        List<String> localUserIds = localUserList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        Map<String, UserDetail> localUserIdToUserDetailMap = userDetailService.findListByUserIds(localUserIds).stream().collect(Collectors.toMap(UserDetail::getUserId, u -> u));
        localUserList.parallelStream().forEach(u -> u.setUserDetail(localUserIdToUserDetailMap.get(u.getPkid())));
        //本地用户MAP
        Map<String, User> dingUserIdToUserMap = localUserList.parallelStream().collect(Collectors.toMap(User::getPhone, u -> u, (u1, u2) -> u1));

        //获取每个部门下的用户
        List<User> saveOrUpdateUserList = allDepartmentList.parallelStream().map(department -> {

            List<User> saveOrUpdateUserListTemp = Optional.ofNullable(dingHelper.getDingUserByDeptId(department.getDingId(), accessToken)).orElseGet(ArrayList::new).parallelStream().map(u -> {
                OapiUserGetResponse dingUser = dingHelper.getUserInfo(null, u.getUserid(), accessToken);
                //手机号码相同，则认为是同一个用户
                User user = Optional.ofNullable(dingUserIdToUserMap.get(dingUser.getMobile())).orElseGet(User::new);
                user.setUserName(dingUser.getName());
                user.setUserCode(StringUtil.nameToPinyin(dingUser.getName()));
                user.setNickname(dingUser.getName());
                user.setEmail(dingUser.getEmail());
                user.setUserType(UserType.normal.getValue());
                user.setUserStatus(UserStatus.normal.getValue());
                user.setSourceType(UserSourceType.DINGDING.getValue());
                user.setPhone(dingUser.getMobile());
                user.setOfficeLocation(dingUser.getWorkPlace());
                user.setUserPwd(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD));
                user.setUserNamePinyin(StringUtil.nameToPinyin(user.getUserName()));
                user.setUserInitials(StringUtil.getFirstSpell(user.getUserName()));
                user.setSourceType(UserSourceType.DINGDING.getValue());
                user.setSort(User.DEFAULT_SORT);
                UserDetail userDetail = Optional.ofNullable(user.getUserDetail()).orElseGet(UserDetail::new);
                userDetail.setDingUserId(dingUser.getUserid());
                user.setUserDetail(userDetail);
                user.setDepartmentId(department.getPkid());
                return user;
            }).collect(Collectors.toList());

            //保存当前部门下的用户列表
            department.setUserList(saveOrUpdateUserListTemp);
            return saveOrUpdateUserListTemp;

        }).flatMap(Collection::stream).collect(Collectors.toList());

        //因为人员可能在多个部门下, 所以最后根据钉钉用户id去重
        Set<String> existsDingUserIds = new HashSet<>();
        saveOrUpdateUserList.removeIf((u) -> {
            String dingUserId = u.getUserDetail().getDingUserId();
            boolean contains = existsDingUserIds.contains(dingUserId);
            existsDingUserIds.add(dingUserId);
            return contains;
        });

        //钉钉用户id到本地用户信息映射
        Map<String, User> dingUserIdToLocalUser = saveOrUpdateUserList.parallelStream().collect(Collectors.toMap(user -> user.getUserDetail().getDingUserId(), u -> u, (u1, u2) -> u1));

        //单个更新旧用户
        saveOrUpdateUserList.stream().filter(u -> BaseEntity.validPrimaryKey(u.getPkid())).forEach(u -> {
            userService.updateById(u);
        });

        //批量添加新用户
        List<User> newUserList = saveOrUpdateUserList.parallelStream().filter(u -> BaseEntity.invalidPrimaryKey(u.getPkid())).collect(Collectors.toList());
        userService.saveBatch(newUserList);
        List<UserDetail> userDetailList = newUserList.parallelStream().peek(user -> user.getUserDetail().setUserId(user.getPkid())).map(User::getUserDetail).collect(Collectors.toList());
        userDetailService.saveBatch(userDetailList);


        //删除用户与其他部门之间的关联
        List<String> userIds = saveOrUpdateUserList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        userDepartmentRelService.deleteByUserIds(userIds);
        List<UserDepartmentRel> userDepartmentRelList = allDepartmentList.parallelStream().map(department -> {
            return department.getUserList().parallelStream().map(userTemp -> {
                User user = dingUserIdToLocalUser.get(userTemp.getUserDetail().getDingUserId());
                UserDepartmentRel userDepartmentRel = new UserDepartmentRel();
                userDepartmentRel.setUserId(user.getPkid());
                userDepartmentRel.setDepartmentId(department.getPkid());
                return userDepartmentRel;
            }).collect(Collectors.toList());

        }).flatMap(Collection::stream).collect(Collectors.toList());
        userDepartmentRelService.saveBatch(userDepartmentRelList);

        return true;
    }


    @Override
    public void handleRoom(JSONObject obj) {
        String eventSubType = obj.getString("eventSubType");
        //会议室名称
        String roomName = obj.getString("roomName");
        //会议室在钉钉上的id
        String roomId = obj.getString("roomId");
        //会议室容量
        Integer capacity = obj.getInteger("capacity");
        //会议室设备类型
        String label = obj.getString("labels");
        if (eventSubType.equals(DingCallbackConstant.ROOM_CREATE)) {
            Boardroom boardroom = new Boardroom();
            User user = null;
//            List<User> users = userService.queryListByWhere(new User() {{
//                setUserType(UserType.superManager.getValue());
//            }});
            List<User> users = userService.list(new LambdaQueryWrapperX<User>()
                    .eq(User::getUserType, UserType.superManager.getValue()));
            if (!ObjectUtils.isEmpty(users) && users.size() > 0) {
                user = users.get(0);
            } else {
//                List<User> users2 = userService.queryListByWhere(new User());
                List<User> users2 = userService.list();
                user = users2.get(0);
            }
            boardroom.setType((Integer) cacheService.get(ConstKit.DingConfigEnum.DING_CREATE_ROOM_TYPE.key));
            boardroom.setRoomName(roomName);
            //设置楼层
            Area area = new Area();
            String areaStr = "";
            String address = "";
//            List<Area> areaList = areaService.queryListByWhere(new Area() {{
//                setDeleted(false);
//            }});
            List<Area> areaList = areaService.list();
            if (!ObjectUtils.isEmpty(areaList)) {
                area = areaList.get(0);
                areaStr = "/" + area.getPkid() + "/";
                address = area.getAreaName();
            } else {
                log.error("无楼层");
                throw new NullPointerException("数据库无楼层");
            }
            boardroom.setAddress(address);
            boardroom.setAreaId(area.getPkid());
            //设置最大人数
            if (!ObjectUtils.isEmpty(capacity)) {
                boardroom.setMaxUserNum(capacity);
            } else {
                boardroom.setMaxUserNum(Boardroom.MAX_USER_NUM);
            }
            //设置会议室编号
            boardroom.setRoomNo(roomId);
            //设置启用状态 1启用 3禁用 没有启用状态的枚举或者字典直接用常量
            boardroom.setStatus(BoardRoomStatus.enabled.getValue());
            boardroomService.addRoom(boardroom, user, FilePathEnum.layout_template_path.getValue());

        } else if (eventSubType.equals(DingCallbackConstant.ROOM_UPDATE)) {
            Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomId);
            if (!ObjectUtils.isEmpty(boardroom)) {
                boardroom.setMaxUserNum(capacity);
                boardroom.setRoomName(roomName);
                //设置会议室编号
                boardroom.setRoomNo(roomId);
                boardroomService.updateDingCallBackRoom(boardroom);
            } else {
                log.warn("本地找不到该会议室");
            }
        } else if (eventSubType.equals(DingCallbackConstant.ROOM_DELETE)) {
            Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomId);
            if (!ObjectUtils.isEmpty(boardroom)) {
                boardroomService.removeById(boardroom.getPkid());
            } else {
                log.warn("本地找不到该会议室");
            }
        }
    }

    @Override
    public void handleMeeting(JSONObject obj) {
        String eventSubType = obj.getString("eventSubType");
        //事件触发前的状态,枚举值详见状态流转
        String preStatus = obj.getString("preStatus");
        //预定id
        String bookId = obj.getString("bookId");
        //是否是审批预定
        Boolean isApproval = obj.getBoolean("isApproval");
        //会议名称
        String title = obj.getString("title");
        //预定时间
        Date bookTime = obj.getDate("bookTime");

        //会议室id。
        String roomNo = obj.getString("roomId");
        //会议室名称
        String roomName = obj.getString("roomName");
        //用户名称
        String userName = obj.getString("userName");
        //存放会议模板
        Map<String, Object> map = new HashMap<>();
        String templateMeetingId = null;

        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息");
        }

        //会议预定成功
        if (eventSubType.equals(DingCallbackConstant.ROOM_MEETING_SUCCESS)) {
            //开始时间
            Date startTime = obj.getDate("startTime");
            //结束时间
            Date endTime = obj.getDate("endTime");
            //钉钉的用户id
            String dingUserId = obj.getString("userId");
            //根据钉钉id获取本地用户信息
            UserDetail userDetail = Optional.ofNullable(userDetailService.getOne(new LambdaQueryWrapperX<UserDetail>()
                            .eq(UserDetail::getDingUserId, dingUserId)))
                    .orElseGet(UserDetail::new);
            User user = userService.getById(userDetail.getUserId());

//            MeetingTemplate meetingTemplateParam = new MeetingTemplate();
//            meetingTemplateParam.setTenantId(boardroom.getTenantId());
//            meetingTemplateParam.setIsDefault(true);
            MeetingTemplate defaultMeetingTemplate = meetingTemplateService.list(new LambdaQueryWrapperX<MeetingTemplate>()
                            .eq(MeetingTemplate::getIsDefault, true)
                            .eq(MeetingTemplate::getTenantId, boardroom.getTenantId()))
                    .stream().findFirst().orElse(null);

            // 获取模板信息
            if (defaultMeetingTemplate == null) {
                throw new OtherException("请联系管理员设置默认会议模板");
            }

            templateMeetingId = defaultMeetingTemplate.getPkid();


            //模仿添加会议向导第一步
            createMeeting(user, MapUtil.getString(map, "meetingId"), roomNo, roomName + System.currentTimeMillis(), startTime, endTime, templateMeetingId);
            createTemplateMeetingStepTwo(MapUtil.getString(map, "meetingId"), user, roomNo, bookId);
        }//预定中
        else if (eventSubType.equals(DingCallbackConstant.ROOM_MEETING_APPROVALING)) {

        } //取消预定
        else if (eventSubType.equals(DingCallbackConstant.ROOM_MEETING_CANCEL)) {

            List<MeetingDetail> meetingDetails = meetingDetailService.list(new LambdaQueryWrapperX<MeetingDetail>()
                    .eq(MeetingDetail::getDingBookId, bookId));
            Set<String> meetingIds = meetingDetails.parallelStream().map(MeetingDetail::getMeetingId).collect(Collectors.toSet());
            if (!ObjectUtils.isEmpty(meetingIds)) {
                meetingService.deleteByIds(meetingIds);
            }
        }//会议人员改变
        else if (eventSubType.equals(DingCallbackConstant.ROOM_MEETING_MEMBERS_CHANGES)) {

        }
    }

    @Override
    public User freeLogin(String tenantId, String code) {
        String accessToken = dingHelper.dingAccessToken();
        DingTalkClient client = new DefaultDingTalkClient(DingUrlConstant.URL_USER_INFO);
        OapiUserGetuserinfoRequest request = new OapiUserGetuserinfoRequest();
        request.setCode(code);
        request.setHttpMethod("GET");
        OapiUserGetuserinfoResponse response = null;
        try {
            response = client.execute(request, accessToken);
            log.info(response.getBody());
        } catch (ApiException e) {
            e.printStackTrace();
        }
        log.info("response.getUserid()____" + response.getUserid());
        String dingUserId = response.getUserid();
        if (ObjectUtils.isEmpty(dingUserId)) {
            throw new OtherException("请求钉钉免密登录接口失败");
        }
        OapiUserGetResponse dingUser = dingHelper.getUserInfo(null, dingUserId, accessToken);
        UserDetail userDetail = userDetailService.getOne(new LambdaQueryWrapperX<UserDetail>().eq(UserDetail::getDingUserId, dingUserId));
        User user = userDetail == null ? null : userService.getById(userDetail.getUserId());
        if (user == null) {
            user = new User();
            user.setUserName(dingUser.getName());
            user.setNickname(dingUser.getName());
            user.setUserNamePinyin(StringUtil.nameToPinyin(dingUser.getName()));
            user.setUserInitials(StringUtil.getFirstSpell(dingUser.getName()));
            user.setUserCode(StringUtil.nameToPinyin(dingUser.getName()));

            user.setEmail(dingUser.getEmail());
            user.setPhone(dingUser.getMobile());
            user.setOfficeLocation(dingUser.getWorkPlace());
            user.setUserPwd(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD));
            user.setUserType(UserType.normal.getValue());
            user.setSourceType(UserSourceType.DINGDING.getValue());
            user.setUserStatus(UserStatus.normal.getValue());
            userService.save(user);

            UserDetail newUserDetail1 = new UserDetail();
            newUserDetail1.setDingUserId(dingUserId);
            newUserDetail1.setUserId(user.getPkid());
            userDetailService.saveUserDetail(user.getPkid(), newUserDetail1);

//            Role roleParam = new Role();
//            roleParam.setName(UserType.normal.getName());
            Role role = roleService.getOne(new LambdaQueryWrapperX<Role>()
                    .eq(Role::getName, UserType.normal.getName()));

            //添加默认角色
            if (role != null) {
                RoleUser roleUser = new RoleUser();
                roleUser.setUserId(user.getPkid());
                roleUser.setRoleId(role.getPkid());
                roleUserService.save(roleUser);
            }
        }


        return user;
    }

    private void createMeeting(User user, String meetingId, String roomNo, String meetingName, Date startTime, Date endTime, String templateMeetingId) {
        String originatorId = user.getPkid(); // 发起人id

        //创建会议
        //获取模板会议信息
        MeetingTemplate templateMeeting = meetingTemplateService.getById(templateMeetingId);
        if (templateMeeting == null) {
            log.error("未获取到模板会议信息，请刷新后重试");
        }
        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        JSONObject params = new JSONObject();
        params.put("createName", user.getUserName());
        params.put("canAudit", 0);
        params.put("roomNo", roomNo);
        params.put("roomId", boardroom.getPkid());
        params.put("templateMeetingId", templateMeeting.getRelMeetingId());
        params.put("meetingName", meetingName);
        params.put("openTime", startTime);
        params.put("closeTime", endTime);

        params.put("checkUser", false);
        params.put("checkTopic", false);
        params.put("checkData", false);
        params.put("checkVote", false);
        //会议复制信息
        MeetingCopyDTO meetingCopyDto = MeetingCopyDTO.converToMeetingCopy(params);
        meetingCopyDto.setCreator(user.getPkid());
        meetingCopyDto.setOriginator(user.getPkid());
        meetingService.copyMeetingInfo(meetingCopyDto, uploadRoot + FilePathEnum.cut_img_path.getValue(), uploadRoot + FilePathEnum.layout_template_path.getValue(), user);
    }


    /**
     * 完善会议模板
     *
     * @param meetingId
     * @param user
     * @param roomNo
     * @param bookId    钉钉预定id
     * @return
     * @author Jianyi
     * @date 2021/5/19 11:43
     */
    private void createTemplateMeetingStepTwo(String meetingId, User user, String roomNo, String bookId) {
        //会议ID不能为空
        if (meetingId == null) {
            throw new OtherException("更新会议信息失败");
        }

        //插入到RoomMeeting表中
        roomMeetingService.saveRoomMeeting(meetingId, roomNo, null);
        Meeting meeting = meetingService.completeMeeting(meetingId, user.getPkid());
        meeting.setStatus(MeetingStatus.notStarted.getValue());
        meetingService.updateById(meeting);

        //更新会议详情
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);
        meetingDetail.setDingBookId(bookId);
        meetingDetailService.saveMeetingDetail(meeting.getPkid(), meetingDetail);

    }

    /**
     * 同步钉钉会议室
     */
    @Override
    public ResultBean dingSynchronizationRooms(User user) {

        String userTenantId = user.getTenantId();
        UserDetail userDetail = Optional.ofNullable(userDetailService.findByUserId(SystemContextHelper.getContextUser().getPkid())).orElseGet(UserDetail::new);

        if (Objects.isNull(userDetail) || StringUtils.isEmpty(userDetail.getDingUserId())) {
            throw new OtherException("未获取到钉钉账号信息");
        }
        List<QueryMeetingRoomListResponseBody.QueryMeetingRoomListResponseBodyResult> roomList = dingHelper.getRoomList(userTenantId, userDetail.getDingUserId());
        if (CollectionUtils.isEmpty(roomList)) {
            throw new OtherException("钉钉会议室列表为空");
        }
        Boardroom entity = new Boardroom();
        roomList.forEach(e -> {
//            entity.setRoomName(e.getRoomName());
            Boardroom boardroom1 = boardroomService.getOne(new LambdaQueryWrapperX<Boardroom>()
                    .eq(Boardroom::getRoomName, e.getRoomName()));
            if (Objects.isNull(boardroom1) || Objects.isNull(boardroom1.getPkid())) {
                Boardroom boardroom = new Boardroom();
                boardroom.setRoomNo(e.getRoomId());
                boardroom.setRoomName(e.getRoomName());
                //设置楼层
                Area area = new Area();
                String areaStr = "";
                String address = "";
                List<Area> areaList = iAreaService.list();
                if (!ObjectUtils.isEmpty(areaList)) {
                    area = areaList.get(0);
                    areaStr = "/" + area.getPkid() + "/";
                    address = area.getAreaName();
                } else {
                    throw new NullPointerException("数据库无楼层");
                }
                //设置最大人数
                if (!ObjectUtils.isEmpty(e.getRoomCapacity())) {
                    boardroom.setMaxUserNum(e.getRoomCapacity());
                } else {
                    boardroom.setMaxUserNum(10);
                }
                boardroom.setAddress(address);
                boardroom.setAreaId(area.getPkid());
                boardroom.setDetailedAddress(StringUtils.isEmpty(e.getRoomLocation().desc) ? e.getRoomName() : e.getRoomLocation().desc);
                boardroom.setStatus(BoardRoomStatus.enabled.getValue());
                boardroom.setCanAudit(false);
                boardroom.setSort(2);
                boardroomService.addRoom(boardroom, user, FilePathEnum.layout_template_path.getValue());
            } else {
                boardroom1.setRoomNo(e.getRoomId());
                boardroom1.setDetailedAddress(StringUtils.isEmpty(e.getRoomLocation().desc) ? e.getRoomName() : e.getRoomLocation().desc);
                boardroomService.updateRoom(boardroom1, user);
            }
        });
        return new ResultBean(ResultBean.SUCCESS, "同步成功", null);
    }
}
