package com.deskmedia.api.dingding;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.dingtalkcalendar_1_0.models.GetEventResponseBody;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.DingCallbackConstant;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.tenant.service.TenantService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.other.service.DingApiService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dingding.DingHelper;
import com.deskmedia.dto.MeetingSaveDto;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.NotificationMethod;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.DateUtil;
import com.deskmedia.utils.StringUtil;
import com.dingtalk.oapi.lib.aes.DingTalkEncryptor;
import com.dingtalk.oapi.lib.aes.Utils;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import java.text.ParseException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author Jiangy
 */
@ApiOperation("钉钉接口")
@RestController
@RequestMapping("dingApi")
@Slf4j
public class DingApi {
    @Autowired
    private DingApiService dingApiService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private UserService userService;
    @Autowired
    private DingHelper dingHelper;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private TenantService tenantService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Value("${upload.url}")
    public String uploadUrl;
    @Value("${upload.root}")
    public String uploadRoot;

    @ApiOperation("钉钉人员同步")
    @GetMapping("synchronizeDingUser")
    public ResultBean synchronizeDingUser() {
        return dingApiService.synchronizeDingUser();
    }

    @ApiOperation("钉钉会议室同步")
    @GetMapping("dingSynchronizationRooms")
    public ResultBean dingSynchronizationRooms() {
        return dingApiService.dingSynchronizationRooms(SystemContextHelper.getContextUser());
    }

    /**
     * 钉钉回调事件
     * @param json
     * @param signature
     * @param timestamp
     * @param nonce
     * @param tenantId 回调地址后添加的租户id参数，以兼容多租户
     * @return java.util.Map<java.lang.String, java.lang.String>
     * @author chenjc
     * @date 2024/3/29 16:52
     */
    @ResponseBody
    @RequestMapping(value = "/callback", method = RequestMethod.POST)
    @PermitAll
    public Map<String, String> callback(@RequestBody(required = false) JSONObject json, String signature, String timestamp, String nonce, String tenantId) {
        String params = " signature:" + signature + " timestamp:" + timestamp + " nonce:" + nonce + " json:" + json + "tenantId:" + tenantId;



        try {

            if(BaseEntity.invalidPrimaryKey(tenantId)){
                throw new OtherException("钉钉回调事件：请求参数未携带租户id");
            }

            Tenant tenant = tenantService.getById(tenantId);
            if(tenant == null){
                throw new OtherException("钉钉回调事件：未获取到租户信息");
            }

            //将终端所在租户存储到当前线程的局部变量中
            if(BaseEntity.validPrimaryKey(tenant.getPkid())){
                SystemContextHelper.setContextTenant(tenant);
            }

            //获取租户的钉钉配置
            TenantParamConfig.DingTalkAppConfig dingApplicationConfig = dingHelper.getTenantDingApplicationConfig(tenant.getPkid());
            DingTalkEncryptor dingTalkEncryptor = new DingTalkEncryptor(dingApplicationConfig.getToken(), dingApplicationConfig.getAesKey(), dingApplicationConfig.getAppKey());

            //从post请求的body中获取回调信息的加密数据进行解密处理
            String encryptMsg = json.getString("encrypt");
            String plainText = dingTalkEncryptor.getDecryptMsg(signature, timestamp, nonce, encryptMsg);
            JSONObject obj = JSON.parseObject(plainText);
            //获取accessToken
            String accessToken = dingHelper.dingAccessToken();
            //根据回调数据类型做不同的业务处理
            String eventType = obj.getString("EventType");
            String dingUserId="";
            switch (eventType) {
                case DingCallbackConstant.BPMS_TASK_CHANGE:
                    log.info("收到审批任务进度更新: " + plainText);
                    //inventoryProcessService.saveDingTaskChange(JSONObject.parseObject(plainText, DingCallbackTask.class));
                    break;
                case DingCallbackConstant.BPMS_INSTANCE_CHANGE:
                    log.info("收到审批实例状态更新: " + plainText);
                    //inventoryProcessService.saveDingInstanceChange(JSONObject.parseObject(plainText, DingCallbackInstance.class));
                    break;
                case DingCallbackConstant.USER_ADD_ORG:
                    log.info("通讯录用户增加: " + plainText);
                    JSONArray userIdArrAdd = obj.getJSONArray("UserId");
                    dingUserId = (String) userIdArrAdd.get(0);
                    if (userIdArrAdd != null) {
                        userService.dingCallBackAddUserInfo(dingUserId, accessToken);
                    }
                    break;
                case DingCallbackConstant.USER_MODIFY_ORG:
                    log.info("通讯录用户更改: " + plainText);
                    JSONArray userIdArr = obj.getJSONArray("UserId");
                    dingUserId = (String) userIdArr.get(0);
                    if (!StringUtil.isEmpty(dingUserId)) {
                        userService.dingCallBackUpdateUserInfo(dingUserId, accessToken);
                    }
                    break;
                case DingCallbackConstant.USER_LEAVE_ORG:
                    log.info("通讯录用户离职: " + plainText);
                    JSONArray userIdArrDel = obj.getJSONArray("UserId");
                    dingUserId = (String) userIdArrDel.get(0);
                    if (userIdArrDel != null) {
                        userService.dingCallBackDelUserInfo(dingUserId, accessToken);
                    }
                    break;
                case DingCallbackConstant.USER_ACTIVE_ORG:
                    log.info("加入企业后用户激活: " + plainText);
                    break;
                case DingCallbackConstant.ORG_DEPT_CREATE:
                    log.info("通讯录企业部门创建: " + plainText);
                    JSONArray deptIdArray = obj.getJSONArray("DeptId");
                    Object dingDeptId = deptIdArray.get(0);
                    departmentService.dingCallBackAddDeptInfo(dingDeptId.toString(), accessToken);
                    break;
                case DingCallbackConstant.ORG_DEPT_MODIFY:
                    log.info("通讯录企业部门修改: " + plainText);
                    JSONArray deptIdArrayUpdate = obj.getJSONArray("DeptId");
                    if (deptIdArrayUpdate != null) {
                        departmentService.dingCallBackUpdateDeptInfo(deptIdArrayUpdate, accessToken);
                    }
                    break;
                case DingCallbackConstant.ORG_DEPT_REMOVE:
                    log.info("通讯录企业部门删除: " + plainText);
                    JSONArray deptIdArrayDel = obj.getJSONArray("DeptId");
                    if (deptIdArrayDel != null) {
                        departmentService.dingCallBackDelDeptInfo(deptIdArrayDel, accessToken);
                    }
                    break;
                case DingCallbackConstant.MEETINGROOM_ROOM_INFO:
                    //判断是创建还是更新还是删除
                    log.info("会议室创建、更新、删除等: " + plainText);
                    dingApiService.handleRoom(obj);
                    break;
                case DingCallbackConstant.MEETINGROOM_BOOK:
                    log.info("会议室预定等事件，预定成功、取消等: " + plainText);
                    dingApiService.handleMeeting(obj);
                case DingCallbackConstant.CALENDAR_EVENT_CHANGE:
                    // 日程变更
                    String changeType = obj.getString("ChangeType");
                    String calendarEventId = obj.getString("CalendarEventId");
                    String calendarId = obj.getString("CalendarId");
                    JSONArray unionIdList = obj.getJSONArray("UnionIdList");

                    if(unionIdList.size()==0){
                        log.error("钉钉回调，未传递UnionIdList字段！");
                        break;
                    }
                    //设置当前线程的用户信息
                    //获取日程详情
                    GetEventResponseBody getEventResponseBody = dingHelper.querySchedule( unionIdList.get(0).toString(),calendarId,calendarEventId);
                    //获取钉钉userId
                    dingUserId = dingHelper.getDingUserIdByUserUnionId(getEventResponseBody.getOrganizer().getId());
                    Map<String, Object> param = new HashMap<>();
                    param.put("dingUserId",dingUserId);
                    List<User> users= userService.findExternalUser(param);
                    if(CollectionUtils.isEmpty(users)){
                        log.error("钉钉回调，用户不存在！");
                        break;
                    }
                    User user = users.get(0);

                    //将登录用户存储到当前线程的局部变量中
                    if(BaseEntity.validPrimaryKey(user.getPkid())){
                        SystemContextHelper.setContextUser(user);
                    }

                    Meeting meeting = meetingService.getScheduleMeeting(calendarEventId);
                    switch (changeType){
                        case "created":
                            //根据日程创建会议
                            if(Objects.nonNull(stringRedisTemplate.opsForValue().get("ding_schedule_id"+calendarEventId))){
                                log.error("钉钉日程会议已存在！" + calendarEventId);
                                //直接返回防止重复调用
                                break;
                                //throw new OtherException("钉钉日程会议已存在");
                            }
                            stringRedisTemplate.opsForValue().set("ding_schedule_id"+calendarEventId,calendarEventId,30L, TimeUnit.SECONDS);
                            createMeeting(tenant.getPkid(), calendarEventId,calendarId,unionIdList,"");
                            log.info("钉钉日程创建会议成功----------------------");
                            break;
                        case "updated":
                            //根据日程更新会议
                            if(Objects.isNull(meeting)) {
                                log.error("更新---未找到钉钉日程会议！" + calendarEventId);
                                throw new OtherException("未找到钉钉日程会议");
                            }
                            createMeeting(tenant.getPkid(), calendarEventId, calendarId, unionIdList, meeting.getPkid());
                            log.info("钉钉日程更新会议成功----------------------");
                            break;
                        case "cancelled":
                            //根据日程取消会议
                            if(Objects.isNull(meeting)) {
                                log.error("取消---未找到钉钉日程会议！" + calendarEventId);
                                //直接返回防止重复调用
                                break;
//                                throw new OtherException("取消---未找到钉钉日程会议");
                            }
                            meetingService.cancelMeeting(meeting,meeting.getCreator());
                            log.info("钉钉日程取消会议成功----------------------");
                            break;
                        case "deleteView":
                            //根据日程删除会议
                            if(Objects.isNull(meeting)) {
                                log.error("删除---未找到钉钉日程会议！" + calendarEventId);
                                //直接返回防止重复调用
                                break;
//                                throw new OtherException("删除---未找到钉钉日程会议");
                            }
                            deleteMeeting(meeting);
                            log.info("钉钉日程删除会议成功----------------------");
                            break;
                    }
                default:
                    break;

            }
            // 返回success的加密信息表示回调处理成功


            Map<String, String> encryptedMap = dingTalkEncryptor.getEncryptedMap(DingCallbackConstant.CALLBACK_RESPONSE_SUCCESS, System.currentTimeMillis(), Utils.getRandomStr(8));

            log.info("返回签名信息：" + JSONObject.toJSONString(encryptedMap));

            return encryptedMap;
        } catch (Exception e) {
            //失败的情况，应用的开发者应该通过告警感知，并干预修复
            log.error("process callback failed！" + params, e);
            return null;
        }

    }



    /**
     * 创建或更新日程会议
     * @param calendarEventId
     * @param calendarId
     * @param unionIdList
     * @param meetingId
     * @throws ParseException
     */
    @SneakyThrows
    private void createMeeting(String tenantId, String calendarEventId, String calendarId, JSONArray unionIdList, String meetingId) throws ParseException {
        //获取创建人
        String userId = unionIdList.get(0).toString();
        //获取日程详情
        GetEventResponseBody getEventResponseBody = dingHelper.querySchedule(userId,calendarId,calendarEventId);
        MeetingSaveDto meetingSaveDto = new MeetingSaveDto();
        meetingSaveDto.setMeetingName(getEventResponseBody.getSummary());
        //获取钉钉userId
        String dingUserId = dingHelper.getDingUserIdByUserUnionId(getEventResponseBody.getOrganizer().getId());
        Map<String, Object> param = new HashMap<>();
        param.put("dingUserId",dingUserId);
        List<User> users= userService.findExternalUser(param);
        if(CollectionUtils.isEmpty(users)){
            log.error("创建用户不存在！" + getEventResponseBody.getOrganizer().getDisplayName());
            throw new OtherException("创建用户不存在");
        }
        meetingSaveDto.setOriginatorId(users.get(0).getPkid());
        //设置默认会议室
        meetingSaveDto.setMainRoomNo( "DEFAULT");
        //存在会议室设置为指定会议室
        List<GetEventResponseBody.GetEventResponseBodyMeetingRooms> meetingRooms=getEventResponseBody.getMeetingRooms();
        if(!CollectionUtils.isEmpty(meetingRooms)){
            meetingSaveDto.setMainRoomNo(meetingRooms.get(0).getRoomId());
        }
        meetingSaveDto.setStartDate(DateUtil.timeToStringDate(getEventResponseBody.getStart().getDateTime()));
        meetingSaveDto.setEndData(DateUtil.timeToStringDate(getEventResponseBody.getEnd().getDateTime()));
        // 添加会议提醒类型
        meetingSaveDto.setRemindType(NotificationMethod.dingding.getValue());
        HashSet<Integer> remindTypes = new HashSet<>();
        //默认发送钉钉提醒
        remindTypes.add(NotificationMethod.dingding.getValue());
        meetingSaveDto.setRemindTypes(remindTypes);
        meetingSaveDto.setDingScheduleId(calendarEventId);
        meetingSaveDto.setAttendUserIds(getAttendUserIds(tenantId, getEventResponseBody.getAttendees()));
        meetingSaveDto.setMeetingId(meetingId);
        meetingService.saveMiniAppMeeting(meetingSaveDto, users.get(0).getPkid(), uploadRoot + FilePathEnum.cut_img_path.getValue(), uploadRoot + FilePathEnum.layout_template_path.getValue());
    }


    /**
     * 删除日程会议
     * @param meeting
     */
    private void deleteMeeting(Meeting meeting){
        // 判断
        if (null != meeting && MeetingStatus.progress.getValue().equals(meeting.getStart())) {
            log.error("无法删除正在进行中的会议");
            return;
        }
        Set<String> meetingList = new HashSet<>();
        meetingList.add(meeting.getPkid());
        meetingService.deleteByIds(meetingList);
    }
    /**
     * 获取参会者
     * @param attendees
     * @return
     */
    private Set<String> getAttendUserIds(String tenantId, List<GetEventResponseBody.GetEventResponseBodyAttendees> attendees){
        Set<String> userIds = new HashSet<>();
        attendees.forEach(e->{
            //获取钉钉userId
            String dingUserId = dingHelper.getDingUserIdByUserUnionId(e.getId());
            Map<String, Object> param = new HashMap<>();
            param.put("dingUserId",dingUserId);
            List<User> users= userService.findExternalUser(param);
            if(!CollectionUtils.isEmpty(users)){
                userIds.add(users.get(0).getPkid());
            }
        });
        return userIds;
    }




}
