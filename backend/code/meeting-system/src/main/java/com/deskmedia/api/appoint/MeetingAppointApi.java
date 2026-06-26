//package com.deskmedia.api.appoint;
//
//import com.alibaba.fastjson.JSONObject;
//import com.deskmedia.base.BaseApi;
//import com.deskmedia.base.BaseEntity;
//import com.deskmedia.base.ConstKit;
//import com.deskmedia.base.ResultBean;
//import com.deskmedia.business.meeting.entity.*;
//import com.deskmedia.business.meeting.service.*;
//import com.deskmedia.business.param.entity.ParamConfigBusiness;
//import com.deskmedia.business.param.service.ParamConfigBusinessService;
//import com.deskmedia.business.user.service.UserService;
//import com.deskmedia.enumer.*;
//import com.deskmedia.business.node.entity.PublicNode;
//import com.deskmedia.business.node.service.PublicNodeService;
//import com.deskmedia.business.room.entity.Boardroom;
//import com.deskmedia.business.room.service.BoardroomService;
//import com.deskmedia.business.room.service.AreaService;
//import com.deskmedia.business.user.entity.User;
//import org.apache.commons.collections4.CollectionUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.util.StringUtils;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
///**
// * 会议预约
// *
// * @author chenjiacheng
// * @since 2020/6/1 11:59
// */
//@RestController
//@RequestMapping("meeting/appoint")
//public class MeetingAppointApi extends BaseApi {
//
//    @Autowired
//    private BoardroomService boardroomService;
//    @Autowired
//    private PublicNodeService publicNodeService;
//    @Autowired
//    private AreaService areaService;
//    @Autowired
//    private MeetingTemplateService meetingTemplateService;
//    @Autowired
//    private MeetingDetailService meetingDetailService;
//    @Autowired
//    private ParamConfigBusinessService paramConfigBusinessService;
//    @Autowired
//    private UserService userService;
//
//    @Autowired
//    private MeetingService meetingService;
//    @Value("${upload.url}")
//    private String uploadUrl;
//
//
//
//    /**
//     * 我的预约
//     *
//     * @param params
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjiacheng
//     * @since 2020/6/1 13:56
//     */
//    @PostMapping("myself")
//    public ResultBean myself(@RequestBody JSONObject params) {
//
//        User user = currSysUser();
//
//        String roomNo = params.getString("roomNo");
//        Boardroom boardroom = gethandleCurrentRoom(roomNo);
//
//        int pageNo = params.getIntValue("pageNo");
//        int pageSize = params.getIntValue("pageSize");
//
//        //可选条件
//        Map<String, Object> optionalConditions = new HashMap<>();
//        optionalConditions.put("meetingName", params.getString("meetingName"));
//        optionalConditions.put("meetingStartDate", params.getString("meetingStartDate"));
//        optionalConditions.put("meetingEndDate", params.getString("meetingEndDate"));
//        optionalConditions.put("appointStatus", params.getString("appointStatus"));
//        // 不查询会议状态限制,不查询未启用的状态
//        optionalConditions.put("notStatus", new Integer[]{MeetingStatus.enabled.getValue()});
//
//        //获取会议预约记录
//        return new ResultBean();
//
//    }
//
//
//
//    /**
//     * 删除预约
//     *
//     * @param appointIds
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjiacheng
//     * @since 2020/6/1 13:56
//     */
//    @PostMapping("delete/appoint")
//    public ResultBean deleteAppoint(@RequestBody List<String> appointIds) {
//
//        if (CollectionUtils.isEmpty(appointIds)) {
//            return error("请选择要删除的预约");
//        }
//
//        //检查是否有正在进行中的会议
//        //Integer processMeetingByAppointId = meetingAppointService.findProcessMeetingByAppointId(appointIds, MeetingStatus.progress.getValue());
////        if (processMeetingByAppointId > 0) {
////            return error("已经开始的会议无法删除，请先结束会议");
////        }
//
//
//        //删除预约记录
//        //meetingAppointService.deleteByAppointList(meetingAppointService.findMeetingAppointByIds(appointIds));
//
//        return new ResultBean();
//
//    }
//
//
//    /**
//     * 会议的预约审核记录
//     *
//     * @param params
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjiacheng
//     * @since 2020/6/1 13:56
//     */
//    @PostMapping("audit/record")
//    public ResultBean auditRecord(@RequestBody JSONObject params) {
//
//        String meetingId = params.getString("meetingId");
//
//        if (meetingId == null) {
//            return error("会议id不能为空");
//        }
//
//        //获取审核记录并转为JSON（仅返回需要的字段）
////        List<JSONObject> auditRecordJsons = meetingAuditRecordService.findMeetingAuditRecord(meetingId).stream().map(auditRecord -> {
////
////            JSONObject auditRecordJson = new JSONObject();
////            auditRecordJson.put("auditNickname", auditRecord.getAuditNickname());
////            auditRecordJson.put("auditStatus", auditRecord.getStatus());
////            auditRecordJson.put("auditRemark", auditRecord.getRemark());
////            return auditRecordJson;
////
////        }).collect(Collectors.toList());
//
//        return new ResultBean();
//
//    }
//
//
//    /**
//     * 我的审批
//     *
//     * @param params
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjiacheng
//     * @since 2020/6/1 13:56
//     */
//    @PostMapping("myself/audit")
//    public ResultBean myselfAudit(@RequestBody JSONObject params) {
//
//        User user = currSysUser();
//
//        String roomNo = params.getString("roomNo");
//
//        Boardroom boardroom = gethandleCurrentRoom(roomNo);
//
//        int pageNo = params.getIntValue("pageNo");
//        int pageSize = params.getIntValue("pageSize");
//
//        //可选条件
//        Map<String, Object> optionalConditions = new HashMap<>();
//        optionalConditions.put("meetingName", params.getString("meetingName"));
//        optionalConditions.put("meetingStartDate", params.getString("meetingStartDate"));
//        optionalConditions.put("meetingEndDate", params.getString("meetingEndDate"));
//        optionalConditions.put("auditStatus", params.getString("auditStatus"));
//        // 不查询会议状态限制,不查询未启用的状态
//        optionalConditions.put("notStatus", new Integer[]{MeetingStatus.enabled.getValue()});
//
//        optionalConditions.put("auditStatusAsc", true);
//
//        //获取会议预约记录
//        return new ResultBean();
//    }
//
//
//    /**
//     * 预约审核
//     *
//     * @param params
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjiacheng
//     * @since 2020/6/1 13:56
//     */
//    @PostMapping("audit")
//    public ResultBean audit(@RequestBody JSONObject params) {
//
//        Date currentDate = new Date();
//
//        //会议id
//        String meetingId = params.getString("meetingId");
//        //审核状态
//        Integer auditStatus = params.getInteger("auditStatus");
//        //审核备注
//        String auditRemark = params.getString("auditRemark");
//
//
//        if (meetingId == null) {
//            return error("会议id不能为空");
//        }
//        if (auditStatus == null) {
//            return error("审核结果不能为空");
//        }
//        if (StringUtils.isEmpty(auditRemark)) {
//            return error("请输入审核备注");
//        }
//
//        User user = currSysUser();
//
//        //获取审核信息
//        //MeetingAuditRecord meetingAuditRecord = new MeetingAuditRecord();
////        meetingAuditRecord.setMeetingId(meetingId);
////        meetingAuditRecord.setUserId(user.getPkid());
////        meetingAuditRecord.setAuditNickname(user.getNickname());
////        meetingAuditRecord.setStatus(MeetingAuditStatus.wait.getValue());
////        meetingAuditRecord = meetingAuditRecordService.queryOne(meetingAuditRecord);
////        //审核信息不能为空
////        if (meetingAuditRecord == null) {
////            return error("无审核权限！");
////        }
//
//        //获取预约信息
//        //MeetingAppoint meetingAppoint = new MeetingAppoint();
////        meetingAppoint.setMeetingId(meetingId);
////        meetingAppoint = meetingAppointService.queryOne(meetingAppoint);
////        //预约信息不能为空
////        if (meetingAppoint == null) {
////            return error("无审核权限！");
////        }
////        //验证预约是否已经审批过
////        if (!meetingAppoint.getStatus().equals(MeetingAppointStatus.auditing.getValue())) {
////            throw new OtherException("会议预约审批已结束");
////        }
//
//        //设置审核信息
//        //meetingAuditRecord.setMeetingAppoint(meetingAppoint);
////        meetingAuditRecord.setStatus(auditStatus);
////        meetingAuditRecord.setRemark(auditRemark);
////        meetingAuditRecord.setUpdateTime(currentDate);
//
//        // 更新审核状态 新逻辑 loongya
//
//        //meetingAuditRecordService.updateMeetingAudit(meetingAuditRecord);
//        // 查询会议信息
//        Meeting meeting = meetingService.getById(meetingId);
//        // 会议创建人员、发起人员数据
//        ArrayList<String> integers = new ArrayList<>();
//        // 创建人员id
//        integers.add(meeting.getCreator());
//        // 发起人员id
//        integers.add(meeting.getOriginator());
//        // 返回数据
//        return new ResultBean(integers);
//    }
//
//
//    /**
//     * 我的审批
//     *
//     * @param params
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjiacheng
//     * @since 2020/6/1 13:56
//     */
//    @PostMapping("audit/detail")
//    public ResultBean auditDetail(@RequestBody JSONObject params) {
//
//        String meetingId = params.getString("meetingId");
//        if (meetingId == null) {
//            return error("会议id不能为空");
//        }
//
//        User currUser = currSysUser();
//        boolean isPower= params.getBoolean("isPower") != null && params.getBoolean("isPower");
//
//        Meeting meeting = meetingService.getById(meetingId);
//
//        if (meeting == null) {
//            return error("未获取到会议信息");
//        }
//        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);
//
//
//        Set<String> userIds = new HashSet<>();
//        userIds.add(meeting.getCreator());
//        userIds.add(meeting.getOriginator());
//        Map<String, User> userMap = userService.listByIds(userIds).stream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));
//
//        //转为JSON（只返回需要的字段）
//        JSONObject meetingJson = new JSONObject();
//
//        //基础的会议信息
//        {
//            //创建人
//            User createUser = Optional.ofNullable(userMap.get(meeting.getCreator())).orElseGet(User::new);
//            //发起人
//            User originatorUser = Optional.ofNullable(userMap.get(meeting.getOriginator())).orElseGet(User::new);
//            //会议室
//            Boardroom boardroom = Optional.ofNullable(meeting.getBoardroom()).orElseGet(Boardroom::new);
//
//            meetingJson.put("meetingName", meeting.getMeetingName());
//            meetingJson.put("roomName", boardroom.getRoomName());
//            meetingJson.put("originatorName", originatorUser.getNickname());
//            meetingJson.put("createName", createUser.getNickname());
//            meetingJson.put("openTime", meeting.getOpenTime());
//            meetingJson.put("closeTime", meeting.getCloseTime());
//            meetingJson.put("createTime", meeting.getCreateTime());
//            // 实际开始会议时间
//            meetingJson.put("realOpenTime", meeting.getRealOpenTime());
//            // 实际结束会议时间
//            meetingJson.put("realCloseTime", meeting.getRealCloseTime());
//            //
//            meetingJson.put("introduction", meeting.getIntroduction());
//            // 大屏欢迎词，用于预开始会议大屏显示的内容
//            meetingJson.put("bigScreenWelcome", meetingDetail.getBigScreenWelcome());
//            // 会议安排
//            meetingJson.put("meetingSchedule", meeting.getMeetingSchedule());
//            meetingJson.put("meetingPassword", meeting.getMeetingPassword());
//            meetingJson.put("encryptLevel", meeting.getEncryptLevel());
//            ParamConfigBusiness paramConfigBusiness = paramConfigBusinessService.findOne(boardroom.getPkid(), ConstKit.PROJECTION_SCREEN);
//            String projectionScreenCode = "";
//            if (paramConfigBusiness != null && ConstKit.DEFAULT_BOOLEAN_TYPE_TRUE.equals(paramConfigBusiness.getConfigValue())) {
//                projectionScreenCode = meetingDetail.getProjectionScreenCode();
//            }
//
//            meetingJson.put("projectionScreenCode", projectionScreenCode);
//        }
//
//
//        //获取会议预约记录
//        return new ResultBean(meetingJson);
//    }
//
//
//    /**
//     * 删除审核
//     *
//     * @param auditIds
//     * @return com.deskmedia.base.ResultBean
//     * @author chenjiacheng
//     * @since 2020/6/1 13:56
//     */
//    @PostMapping("delete/audit")
//    public ResultBean deleteAudit(@RequestBody List<String> auditIds) {
//
//        if (CollectionUtils.isEmpty(auditIds)) {
//            return error("请选择要删除的审核");
//        }
//
//        //meetingAuditRecordService.deleteMeetingAuditRecordByAuditIds(auditIds);
//
//        return new ResultBean();
//    }
//
//
//    /**
//     * 获取审核的会务人员数据
//     *
//     * @return com.deskmedia.base.ResultBean
//     * @author yangaodi
//     * @date 2021/7/17
//     */
//    @PostMapping("/getAuditConferenceUser")
//    public ResultBean getAuditConferenceUser() {
//        // 获取审核的会务人员数据
//        //List<String> userIds = meetingAppointService.getAuditConferenceUserIds();
//        // 返回数据
//        return new ResultBean();
//    }
//
//    /**
//     * 获取会场资源信息
//     *
//     * @param params
//     * @return
//     */
//    @PostMapping("/findRoomPublicNode")
//    public ResultBean findRoomPublicNode(@RequestBody JSONObject params) {
//        String roomId = params.getString("roomId");
//        if (roomId == null) {
//            return error("获取会场资源信息失败");
//        }
//        // 获取基础设施数据
//        List<PublicNode> publicNodeList = publicNodeService.queryNodeListByBoarmroomId(roomId);
//        // 循环增加后台访问文件ip地址
//        publicNodeList.forEach(item -> item.setUploadUrl(uploadUrl));
//        return new ResultBean(publicNodeList);
//    }
//
//}
