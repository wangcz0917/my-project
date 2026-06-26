package com.deskmedia.dingding;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.ttl.TransmittableThreadLocal;
import com.aliyun.dingtalkcalendar_1_0.Client;
import com.aliyun.dingtalkcalendar_1_0.models.*;
import com.aliyun.dingtalkrooms_1_0.models.QueryMeetingRoomListHeaders;
import com.aliyun.dingtalkrooms_1_0.models.QueryMeetingRoomListRequest;
import com.aliyun.dingtalkrooms_1_0.models.QueryMeetingRoomListResponse;
import com.aliyun.dingtalkrooms_1_0.models.QueryMeetingRoomListResponseBody;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.base.UrlConstant;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.exception.BaseException;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.DateUtil;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.*;
import com.dingtalk.api.response.*;
import com.google.gson.Gson;
import com.taobao.api.ApiException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Slf4j
@Component
public class DingHelper {

    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    /**
     * 钉钉ACCESS_TOKEN 有效期为7200秒，有效期内重复获取，会返回相同的access_token，并自动续期。
     */
    private static final ThreadLocal<String> accessTokenThreadLocal = new TransmittableThreadLocal<>();

    /**
     * 返回状态 ok
     */
    private static final Long OK = 0L;


    /**
     * 获取钉钉accessToken
     */
    public String dingAccessToken() {

        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);
        if(BaseEntity.invalidPrimaryKey(tenantId)){
            throw new OtherException("获取钉钉ACCESS_TOKEN失败，未获取到租户id");
        }

        TenantParamConfig.DingTalkAppConfig dingApplicationConfig = this.getTenantDingApplicationConfig(tenantId);
        DefaultDingTalkClient client = new DefaultDingTalkClient(DingUrlConstant.URL_GET_TOKEN);
        OapiGettokenRequest request = new OapiGettokenRequest();
        request.setAppkey(dingApplicationConfig.getAppKey());
        request.setAppsecret(dingApplicationConfig.getAppSecret());
        request.setHttpMethod("GET");
        try {
            OapiGettokenResponse response = client.execute(request);
            //如果不为空则更新当前token
            if (!StringUtils.isEmpty(response.getAccessToken())) {
                return response.getAccessToken();
            }
        } catch (Exception e) {
            throw new OtherException("获取钉钉ACCESS_TOKEN失败", e);
        }

        return null;
    }


    /**
     * 发送工作通知消息
     *
     * @param dingUserIds 钉钉用户id
     * @param title       标题
     * @return void
     * @author chenjiacheng
     * @since 2020/12/15 10:08
     */
    public void sendMessageLink(List<String> dingUserIds, String title, String text, String url) {
        String accessToken = dingAccessToken();
        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);
        if(BaseEntity.invalidPrimaryKey(tenantId)){
            throw new OtherException("发送工作通知消息失败，未获取到租户信息");
        }

        TenantParamConfig.DingTalkAppConfig dingApplicationConfig = this.getTenantDingApplicationConfig(tenantId);

        DingTalkClient client = new DefaultDingTalkClient(UrlConstant.URL_MESSAGE_CORPCONVERSATION_ASYNCSEND_V2);
        OapiMessageCorpconversationAsyncsendV2Request request = new OapiMessageCorpconversationAsyncsendV2Request();
        try {
            request.setUseridList(String.join(",", dingUserIds));
            request.setAgentId(Long.parseLong(dingApplicationConfig.getAgentId()));
            request.setToAllUser(false);

            OapiMessageCorpconversationAsyncsendV2Request.Msg msg = new OapiMessageCorpconversationAsyncsendV2Request.Msg();
            msg.setActionCard(new OapiMessageCorpconversationAsyncsendV2Request.ActionCard());
            msg.getActionCard().setTitle(title);
            //#号后的空格不要删，否在就没有大标题效果，详情参加markdown语法
            msg.getActionCard().setMarkdown("#### " + text);
            msg.getActionCard().setSingleTitle("点击查看详情");
            msg.getActionCard().setSingleUrl(url);
            msg.setMsgtype("action_card");
            request.setMsg(msg);

            OapiMessageCorpconversationAsyncsendV2Response response = client.execute(request, accessToken);

            if (!OK.toString().equals(response.getErrcode().toString())) {
                throw new Exception("钉钉接口：发送工作通知消息失败");
            }

        } catch (Exception e) {
            //第一失败就重连一次
            OapiMessageCorpconversationAsyncsendV2Response response = null;
            try {
                response = client.execute(request, accessToken);
            } catch (ApiException apiException) {
                apiException.printStackTrace();
                throw new BaseException("钉钉接口：发送工作通知消息失败");
            }

            if (!OK.toString().equals(response.getErrcode().toString())) {
                throw new BaseException("钉钉接口：发送工作通知消息失败");
            }
        }
    }


    /**
     * 创建钉钉日程
     *
     * @param summary     日程名称
     * @param startTime   开始时间戳 精确到秒
     * @param endTime     结束时间戳 精确到秒
     * @param organizerId 日程发起人id
     * @param dingUserIds 日程参与人员id
     */
    @SneakyThrows
    public String createSchedule(String summary, Date startTime, Date endTime, String address, String organizerId, List<String> dingUserIds) {
        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);
        if(BaseEntity.invalidPrimaryKey(tenantId)){
            throw new OtherException("创建钉钉日程失败，未获取到租户信息");
        }

        String accessToken = dingAccessToken();
        TenantParamConfig.DingTalkAppConfig dingApplicationConfig = this.getTenantDingApplicationConfig(tenantId);
        DingTalkClient client = new DefaultDingTalkClient(UrlConstant.CREATE_DINGING_SCHEDULE);
        OapiCalendarV2EventCreateRequest req = new OapiCalendarV2EventCreateRequest();
        OapiCalendarV2EventCreateRequest.Event obj1 = new OapiCalendarV2EventCreateRequest.Event();
        List<OapiCalendarV2EventCreateRequest.Attendee> list3 = new ArrayList<>();
        for (String dingUserId : dingUserIds) {
            OapiCalendarV2EventCreateRequest.Attendee obj4 = new OapiCalendarV2EventCreateRequest.Attendee();
            obj4.setUserid(dingUserId);
            list3.add(obj4);
        }
        obj1.setAttendees(list3);
        obj1.setCalendarId("primary");
//        obj1.setDescription("这是一个测试的日程啊");
        OapiCalendarV2EventCreateRequest.DateTime obj5 = new OapiCalendarV2EventCreateRequest.DateTime();
// obj5.setDate("2019-09-15");
        obj5.setTimestamp(endTime.getTime() / 1000);
        obj5.setTimezone("Asia/Shanghai");
        obj1.setEnd(obj5);
        OapiCalendarV2EventCreateRequest.Attendee obj6 = new OapiCalendarV2EventCreateRequest.Attendee();
        obj6.setUserid(organizerId);
        obj1.setOrganizer(obj6);
        OapiCalendarV2EventCreateRequest.DateTime obj7 = new OapiCalendarV2EventCreateRequest.DateTime();
// obj7.setDate("2019-09-15");
        obj7.setTimestamp(startTime.getTime() / 1000);
        obj7.setTimezone("Asia/Shanghai");
        obj1.setStart(obj7);
        obj1.setSummary(summary);
        OapiCalendarV2EventCreateRequest.OpenCalendarReminderVo obj8 = new OapiCalendarV2EventCreateRequest.OpenCalendarReminderVo();
        obj8.setMethod("app");
        obj8.setMinutes(5L);
        obj1.setReminder(obj8);
        OapiCalendarV2EventCreateRequest.LocationVo obj9 = new OapiCalendarV2EventCreateRequest.LocationVo();
//        obj9.setLatitude("30.285228");
//        obj9.setLongitude("120.017022");
        obj9.setPlace(address);
        obj1.setLocation(obj9);
//        obj1.setNotificationType("NONE");
        req.setEvent(obj1);
        req.setAgentid(Long.parseLong(dingApplicationConfig.getAgentId()));
        OapiCalendarV2EventCreateResponse rsp = client.execute(req, accessToken);
        String body = rsp.getBody();
        JSONObject jsonObject = JSON.parseObject(body);
        Integer errcode = jsonObject.getInteger("errcode");
        if (errcode != 0) {
            String errmsg = jsonObject.getString("errmsg");
            throw new RuntimeException(errmsg);
        }
        return jsonObject.getJSONObject("result").getString("event_id");
    }


    /**
     * 取消日程
     *
     * @param eventId 日程id
     */
    @SneakyThrows
    public void cancelSchedule(String eventId) {
        String accessToken = dingAccessToken();
        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);
        if(BaseEntity.invalidPrimaryKey(tenantId)){
            throw new OtherException("创建钉钉日程失败，未获取到租户信息");
        }

        TenantParamConfig.DingTalkAppConfig dingApplicationConfig = this.getTenantDingApplicationConfig(tenantId);

        DingTalkClient client = new DefaultDingTalkClient(UrlConstant.CANCEL_DINGING_SCHEDULE);
        OapiCalendarV2EventCancelRequest req = new OapiCalendarV2EventCancelRequest();
        req.setCalendarId("primary");
        req.setEventId(eventId);
        req.setAgentid(Long.parseLong(dingApplicationConfig.getAgentId()));
        OapiCalendarV2EventCancelResponse rsp = client.execute(req, accessToken);
        String body = rsp.getBody();
        JSONObject jsonObject = JSON.parseObject(body);
        Integer errcode = jsonObject.getInteger("errcode");
        if (errcode != 0) {
            String errmsg = jsonObject.getString("errmsg");
            throw new RuntimeException(errmsg);
        }
    }

    /**
     * 取消日程
     * @param unInoId
     * @param eventId
     */
    @SneakyThrows
    public void cancelSchedule2(String unInoId,String eventId) {
        if(StringUtils.isEmpty(unInoId)){
            throw new OtherException("取消日程未获取到创建人unInoId");
        }
        String accessToken = dingAccessToken();
        Client client = new Client(getConfig());
        DeleteEventHeaders deleteEventHeaders = new DeleteEventHeaders();
        deleteEventHeaders.xAcsDingtalkAccessToken = accessToken;
        client.deleteEventWithOptions(unInoId,"primary",eventId,deleteEventHeaders,new RuntimeOptions());
    }


    /**
     * 创建日程
     * @param summary
     * @param startTime
     * @param endTime
     * @param organizerId
     * @param dingUserIds
     * @return
     */
    @SneakyThrows
    public String createSchedule2(String summary, Date startTime, Date endTime, List<Boardroom> boardroomList, String organizerId, List<String> dingUserIds) {
        String accessToken = dingAccessToken();

        Set<String> boardroomNos = boardroomList.stream().map(Boardroom::getRoomNo).collect(Collectors.toSet());

        Client client = new Client(getConfig());
        CreateEventHeaders createEventHeaders = new CreateEventHeaders();
        createEventHeaders.xAcsDingtalkAccessToken = accessToken;
        CreateEventRequest createEventRequest = new CreateEventRequest();
        //日程会议标题
        createEventRequest.setSummary(summary);
        //开始时间
        CreateEventRequest.CreateEventRequestStart createEventRequestStart = new CreateEventRequest.CreateEventRequestStart();
        createEventRequestStart.setDateTime(DateUtil.dateFormat(startTime,"yyyy-MM-dd'T'HH:mm:ss")+"+08:00");
        createEventRequestStart.setTimeZone("Asia/Shanghai");
        createEventRequest.setStart(createEventRequestStart);
        //结束时间
        CreateEventRequest.CreateEventRequestEnd createEventRequestEnd = new CreateEventRequest.CreateEventRequestEnd();
        createEventRequestEnd.setDateTime(DateUtil.dateFormat(endTime,"yyyy-MM-dd'T'HH:mm:ss")+"+08:00");
        createEventRequestEnd.setTimeZone("Asia/Shanghai");
        createEventRequest.setEnd(createEventRequestEnd);
        //是否全天日程
        createEventRequest.setIsAllDay(false);
        //设置参会人员
        if(!CollectionUtils.isEmpty(dingUserIds)) {
            List<CreateEventRequest.CreateEventRequestAttendees> attendeesList = new ArrayList<>();
            dingUserIds.forEach(e->{
                DingUserInfo.UserInfo userInfo = getUserInfo(e);
                if(Objects.nonNull(userInfo)) {
                    CreateEventRequest.CreateEventRequestAttendees attendees = new CreateEventRequest.CreateEventRequestAttendees();
                    attendees.setId(userInfo.getUnionid());
                    attendeesList.add(attendees);
                }
            });
            createEventRequest.setAttendees(attendeesList);
        }
        //设置地址
        CreateEventRequest.CreateEventRequestLocation location = new CreateEventRequest.CreateEventRequestLocation();
        location.setDisplayName(CollUtil.join(boardroomList.stream().map(Boardroom::getAddress).collect(Collectors.toSet()), ","));
        createEventRequest.setLocation(location);
        CreateEventResponse createEventResponse = client.createEventWithOptions(organizerId,"primary",createEventRequest,createEventHeaders,new RuntimeOptions());
        //添加指定会议室
        if(CollUtil.isNotEmpty(boardroomList)) {
            //预定会议室需要日程会议超过30分钟
            long minutesDifference = DateUtil.durationBetween(startTime,endTime);
            if(minutesDifference>=30) {
                addRooms(organizerId, "primary", createEventResponse.getBody().getId(), boardroomNos);
            }else{
                log.error("调用钉钉接口预定会议室失败会议时间不足30分钟");
            }
        }
        log.error("调用钉钉接口创建日程成功");
        return createEventResponse.getBody().getId();
    }


    /**
     * 获取钉钉用户详情
     * @param userId
     * @return
     */
    @SneakyThrows
    public DingUserInfo.UserInfo getUserInfo(String userId) {
        String accessToken = dingAccessToken();
        DingTalkClient client = new DefaultDingTalkClient(UrlConstant.URL_USER_V2_INFO);
        OapiV2UserGetRequest req = new OapiV2UserGetRequest();
        req.setUserid(userId);
        req.setLanguage("zh_CN");
        req.setHttpMethod("GET");
        OapiV2UserGetResponse rsp = client.execute(req, accessToken);
        String body = rsp.getBody();
        // 解析对象
        Gson gson = new Gson();
        DingUserInfo dingUserInfo = gson.fromJson(body, DingUserInfo.class);
        if (!dingUserInfo.getErrcode().equals("0")) {
            log.error("调用钉钉接口获取用户详情失败{}", dingUserInfo.getErrmsg());
            return null;
        }
        return dingUserInfo.getResult();
    }

    /**
     * @param
     * @return
     * @description 获取人员信息
     * @author Jianyi
     * @date 2021/5/13 13:17
     */
    public OapiUserGetResponse getUserInfo(ExecutorService executorService, String userId, String accessToken) {
        if (executorService != null) {
            Future future = executorService.submit(new Callable() {
                @Override
                public OapiUserGetResponse call() throws Exception {
                    DingTalkClient client = new DefaultDingTalkClient(DingUrlConstant.URL_USER_GET);
                    OapiUserGetRequest req = new OapiUserGetRequest();
                    req.setUserid(userId);
                    req.setHttpMethod("GET");
                    OapiUserGetResponse rsp = null;
                    try {
                        //System.out.println(Thread.currentThread().getName()+"执行了线程池方法");
                        rsp = client.execute(req, accessToken);
                    } catch (ApiException e) {
                        rsp = client.execute(req, accessToken);
                        e.printStackTrace();
                    }
                    assert rsp != null;
                    return rsp;
                }
            });
            try {
                return (OapiUserGetResponse) future.get();
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
            return null;
        } else {
            DingTalkClient client = new DefaultDingTalkClient(DingUrlConstant.URL_USER_GET);
            OapiUserGetRequest req = new OapiUserGetRequest();
            req.setUserid(userId);
            req.setHttpMethod("GET");
            OapiUserGetResponse rsp = null;
            try {
                rsp = client.execute(req, accessToken);
            } catch (ApiException e) {
                e.printStackTrace();
            }
            assert rsp != null;
            return rsp;
        }
    }


    /**
     * 获取会议室列表
     * @param userId
     * @return
     */
    @SneakyThrows
    public List<QueryMeetingRoomListResponseBody.QueryMeetingRoomListResponseBodyResult> getRoomList(String tenantId, String userId){
        String accessToken = dingAccessToken();
        com.aliyun.dingtalkrooms_1_0.Client client = new com.aliyun.dingtalkrooms_1_0.Client(getConfig());
        QueryMeetingRoomListHeaders queryMeetingRoomListHeaders = new QueryMeetingRoomListHeaders();
        queryMeetingRoomListHeaders.xAcsDingtalkAccessToken = accessToken;
        QueryMeetingRoomListRequest queryMeetingRoomListRequest = new QueryMeetingRoomListRequest();
        queryMeetingRoomListRequest.setMaxResults(20);
        DingUserInfo.UserInfo userInfo = getUserInfo(userId);
        if(Objects.isNull(userInfo)){
            log.error("调用钉钉接口获取会议室失败");
            throw new OtherException("调用钉钉接口获取会议室失败");
        }
        queryMeetingRoomListRequest.setUnionId(userInfo.getUnionid());
        QueryMeetingRoomListResponse roomListResponse = client.queryMeetingRoomListWithOptions(queryMeetingRoomListRequest, queryMeetingRoomListHeaders, new RuntimeOptions());
        return roomListResponse.getBody().getResult();
    }




    /**
     * 获取配置
     * @return
     * @throws Exception
     */
    public Config getConfig() throws Exception {
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config();
        config.protocol = "https";
        config.regionId = "central";
        return config;
    }

    /**
     * 查询日程信息
     * @param userId
     * @param calendarId
     * @param eventId
     * @return
     */
    @SneakyThrows
    public GetEventResponseBody querySchedule(String userId, String calendarId, String eventId) {
        String accessToken = dingAccessToken();
        Client client = new Client(getConfig());
        GetEventHeaders getEventHeaders = new GetEventHeaders();
        getEventHeaders.xAcsDingtalkAccessToken = accessToken;
        GetEventRequest request = new GetEventRequest();
        request.setMaxAttendees(100L);
        GetEventResponse eventResponse =client.getEventWithOptions(userId, calendarId, eventId,request, getEventHeaders, new RuntimeOptions());
        return eventResponse.getBody();
    }

    /**
     * 日程添加会议室
     * @param userId
     * @param calendarId
     * @param eventId
     * @return
     */
    @SneakyThrows
    public AddMeetingRoomsResponseBody addRooms(String userId, String calendarId, String eventId, Set<String> roomIds) {
        String accessToken = dingAccessToken();
        Client client = new Client(getConfig());
        AddMeetingRoomsHeaders addMeetingRoomsHeaders = new AddMeetingRoomsHeaders();
        addMeetingRoomsHeaders.xAcsDingtalkAccessToken = accessToken;
        AddMeetingRoomsRequest request = new AddMeetingRoomsRequest();
        List<AddMeetingRoomsRequest.AddMeetingRoomsRequestMeetingRoomsToAdd> rooms = new ArrayList<>(roomIds.stream().map(e -> new AddMeetingRoomsRequest.AddMeetingRoomsRequestMeetingRoomsToAdd().setRoomId(e)).collect(Collectors.toSet()));
        request.setMeetingRoomsToAdd(rooms);
        AddMeetingRoomsResponse addMeetingRoomsWithOptions =client.addMeetingRoomsWithOptions(userId, calendarId, eventId, request,addMeetingRoomsHeaders, new RuntimeOptions());
        return addMeetingRoomsWithOptions.getBody();
    }

    /**
     * 根据UnionId获取钉钉userId
     * @param userUnionId
     * @return
     */
    @SneakyThrows
    public String getDingUserIdByUserUnionId( String userUnionId){
        String accessToken = dingAccessToken();
        //根据用户unionId获取钉钉用户id
        DingTalkClient client3 = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/user/getbyunionid");
        OapiUserGetbyunionidRequest req = new OapiUserGetbyunionidRequest();
        req.setUnionid(userUnionId);
        OapiUserGetbyunionidResponse rsp = client3.execute(req, accessToken);
        if(rsp.isSuccess()){
            OapiUserGetbyunionidResponse.UserGetByUnionIdResponse result = rsp.getResult();
            String dingUserId = result.getUserid();
            return dingUserId;
        }else{
            log.error("调用钉钉接口获取用户失败{}", rsp.getErrmsg());
            throw new OtherException("获取用户失败");
        }
    }



    public TenantParamConfig.DingTalkAppConfig getTenantDingApplicationConfig(String tenantId){

        //获取当前租户的钉钉应用配置
        ParamConfigBusiness paramConfigBusiness = paramConfigBusinessService.findOne(tenantId, TenantParamConfig.DINGDING_APPLICATION_CONFIG.name());
        TenantParamConfig.DingTalkAppConfig dingTalkAppConfig = null;
        try{
            dingTalkAppConfig = Optional.ofNullable(paramConfigBusiness).map(ParamConfigBusiness::getConfigValue).filter(StrUtil::isNotBlank).map(e -> JSONObject.parseObject(e, TenantParamConfig.DingTalkAppConfig.class)).orElse(null);
        }catch (Exception e){
            throw new OtherException("获取租户钉钉应用配置失败", e);
        }
        if(dingTalkAppConfig == null){
            throw new OtherException("获取租户钉钉应用配置失败");
        }

        return dingTalkAppConfig;
    }



    /**
     * @param
     * @return
     * @description 部门人员获取
     * @author Jianyi
     * @date 2021/5/13 11:55
     */
    public List<OapiUserSimplelistResponse.Userlist> getDingUserByDeptId(Long deptId, String accessToken) {
        DingTalkClient client = new DefaultDingTalkClient(DingUrlConstant.URL_USER_SIMPLELIST);
        OapiUserSimplelistRequest req = new OapiUserSimplelistRequest();
        req.setDepartmentId(deptId);
        req.setHttpMethod("GET");
        OapiUserSimplelistResponse rsp = null;
        try {
            rsp = client.execute(req, accessToken);
        } catch (ApiException e) {
            //重试一次
            try {
                rsp = client.execute(req, accessToken);
            } catch (ApiException apiException) {
                apiException.printStackTrace();
            }
            e.printStackTrace();
        }
        assert rsp != null;
        return rsp.getUserlist();
    }



    /**
     * 获取钉钉部门详情
     *
     * @param
     * @return
     * @author Jianyi
     * @date 2021/5/14 11:34
     */
    public OapiV2DepartmentGetResponse.DeptGetResponse getDetailDingDeptByDeptId(String deptId, String accessToken) {
        //获取钉钉部门数据
        DingTalkClient client = new DefaultDingTalkClient(DingUrlConstant.URL_DEPARTMENT_DETAIL);
        OapiV2DepartmentGetRequest req = new OapiV2DepartmentGetRequest();
        req.setDeptId(Long.valueOf(deptId));
        req.setHttpMethod("GET");
        OapiV2DepartmentGetResponse rsp = null;
        try {
            rsp = client.execute(req, accessToken);
        } catch (ApiException e) {
            e.printStackTrace();
        }

        assert rsp != null;
        return rsp.getResult();
    }


    /**
     * 获取钉钉部门列表数据
     *
     * @param deptId
     * @param accessToken
     * @param fetchChild
     * @return
     */
    public List<OapiDepartmentListResponse.Department> getDingDeptByDeptId(String deptId, String accessToken, Boolean fetchChild) {
        //获取钉钉部门数据
        DingTalkClient client = new DefaultDingTalkClient(DingUrlConstant.URL_DEPARTMENT_LIST);
        OapiDepartmentListRequest req = new OapiDepartmentListRequest();
        req.setFetchChild(fetchChild);
        req.setId(deptId);
        req.setHttpMethod("GET");
        OapiDepartmentListResponse rsp = null;
        try {
            rsp = client.execute(req, accessToken);
        } catch (ApiException e) {
            e.printStackTrace();
        }
        assert rsp != null;
        if (rsp.getDepartment().size() == 0) {
        }
        return rsp.getDepartment();
    }
}
