//package com.deskmedia.business.meeting.service.impl;
//
//import com.alibaba.fastjson.JSONObject;
//import com.deskmedia.base.BaseEntity;
//import com.deskmedia.base.BaseServiceImpl;
//import com.deskmedia.base.ConstKit;
//import com.deskmedia.business.meeting.entity.*;
//import com.deskmedia.business.meeting.mapper.MeetingAuditRecordMapper;
//import com.deskmedia.business.meeting.service.*;
//import com.deskmedia.business.notice.service.NoticeSendeeService;
//import com.deskmedia.business.notice.service.NoticeService;
//import com.deskmedia.business.other.service.impl.JobService;
//import com.deskmedia.business.room.mapper.BoardroomMapper;
//import com.deskmedia.business.system.service.WebSocketService;
//import com.deskmedia.business.user.entity.User;
//import com.deskmedia.business.user.service.RoleUserService;
//import com.deskmedia.business.user.service.UserDepartmentRelService;
//import com.deskmedia.business.user.service.UserService;
//import com.deskmedia.business.room.entity.Boardroom;
//import com.deskmedia.business.room.entity.RoomMeeting;
//import com.deskmedia.business.system.service.impl.ParamItemValueServiceImpl;
//import com.deskmedia.enumer.*;
//import com.deskmedia.exception.OtherException;
//import com.deskmedia.utils.FormatUtils;
//import com.github.pagehelper.Page;
//
//
//import org.apache.commons.lang3.StringUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.util.CollectionUtils;
//
//import javax.annotation.Resource;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//public class MeetingAuditRecordServiceImpl extends BaseServiceImpl<MeetingAuditRecord> implements MeetingAuditRecordService {
//
//    private static final Logger logger = LoggerFactory.getLogger(MeetingAuditRecordServiceImpl.class);
//
//    @Autowired
//    private MeetingAuditRecordMapper meetingauditrecordMapper;
//    @Autowired
//    private MeetingService meetingService;
//    @Autowired
//    private ParamItemValueServiceImpl paraItemValueService;
//    @Autowired
//    private UserDepartmentRelService userDepartmentRelService;
//    @Autowired
//    private MeetingAppointService meetingAppointService;
//    @Autowired
//    private MeetingTopicService meetingTopicService;
//    @Autowired
//    private TopicUserService topicUserService;
//    @Autowired
//    private NoticeService noticeService;
//    @Autowired
//    private RoleUserService roleUserService;
//    @Autowired
//    private UserService userService;
//    @Autowired
//    private NoticeSendeeService noticeSendeeService;
//    @Autowired
//    private BoardroomMapper boardroomMapper;
//    @Autowired
//    private WebSocketService webSocketService;
//    @Autowired
//    private JobService jobService;
//    @Resource
//    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;
//    @Override
//    public IPage<JSONObject> findMeetingAuditRecordByUserId(Integer pageNo, Integer pageSize, String roomNo,  String userId, Map<String, Object> optionalConditions) {
//
//        // 获取分页数据
//        Page page = PageHelper.startPage(pageNo, pageSize);
//
//        List<MeetingAuditRecord> meetingAuditRecordByUserId = meetingauditrecordMapper.findMeetingAuditRecordByUserId(roomNo, userId, optionalConditions);
//
//        List<JSONObject> meetingAuditRecordJsons = meetingAuditRecordByUserId.stream().map(meetingAuditRecord -> {
//
//            JSONObject meetingAuditRecordJson = new JSONObject();
//
//            //会议信息
//            Meeting meeting = meetingAuditRecord.getMeeting();
//
//            //会议预约信息
//            //MeetingAppoint meetingAppoint = meetingAuditRecord.getMeetingAppoint();
//
//            // 会议信息中放入审批数据id
//            //meeting.setAppointId(meetingAppoint.getPkid());
//            //预约人信息
//            User meetingAppointUser = Optional.ofNullable(meeting.getOriginatorUser()).orElseGet(User::new);
//
//            meetingAuditRecordJson.put("auditId", meetingAuditRecord.getPkid());
//            //meetingAuditRecordJson.put("appointId", meetingAppoint.getPkid());
//            meetingAuditRecordJson.put("meetingId", meeting.getPkid());
//            meetingAuditRecordJson.put("meetingName", meeting.getMeetingName());
//            meetingAuditRecordJson.put("openTime", meeting.getOpenTime());
//            meetingAuditRecordJson.put("closeTime", meeting.getCloseTime());
//            //meetingAuditRecordJson.put("createTime", meetingAppoint.getCreateTime());
//            meetingAuditRecordJson.put("appointNickname", meetingAppointUser.getNickname());
//            meetingAuditRecordJson.put("meeting", meeting);
//
//            meetingAuditRecordJson.put("auditStatus", meetingAuditRecord.getStatus());
//            meetingAuditRecordJson.put("auditRemark", meetingAuditRecord.getRemark());
//
//            return meetingAuditRecordJson;
//
//        }).collect(Collectors.toList());
//        // 设置返回分页的数据
//        IPage<JSONObject> jsonObjectIPage = new IPage<>(page);
//        // 重新设置数据，保证分页中的数据不变
//        jsonObjectIPage.setList(meetingAuditRecordJsons);
//        // 返回数据
//        return jsonObjectIPage;
//    }
//
//    @Override
//    public void deleteMeetingAuditRecordByMeetingIds(List<String> meetingIds) {
//        meetingauditrecordMapper.deleteMeetingAuditRecordByMeetingIds(meetingIds);
//    }
//
//    @Override
//    public void deleteMeetingAuditRecordByAuditIds(List<String> auditIds) {
//        meetingauditrecordMapper.deleteMeetingAuditRecordByAuditIds(auditIds);
//    }
//
//    @Override
//    public void updateMeetingAuditRecordStatusByMeetingIds(List<String> meetingIds, Integer auditRecordStatus) {
//        meetingauditrecordMapper.updateMeetingAuditRecordStatusByMeetingIds(meetingIds, auditRecordStatus);
//    }
//
//    @Override
//    public void updateMeetingAuditStatus(MeetingAuditRecord meetingAuditRecord, String meetingAppointId, String currentUserId, Boolean remind) throws OtherException {
//
////        synchronized (this){
////
////            //检查预约信息
////            //MeetingAppoint meetingAppoint = new MeetingAppoint();
////            meetingAppoint.setPkid(meetingAppointId);
////            meetingAppoint = meetingAppointService.queryOne(meetingAppoint);
////
////
////            if(meetingAppoint == null){
////                throw new OtherException("会议预约信息不存在");
////            }
////
////            //验证预约是否已经审批过
////            if(!meetingAppoint.getStatus().equals(MeetingAppointStatus.auditing.getValue())){
////                throw new OtherException("会议预约审批已结束");
////            }
////
////            //获取会议信息
////            Meeting meeting = meetingService.queryById(meetingAppoint.getMeetingId());
////
////            //更新审核状态
////            super.updateSelective(meetingAuditRecord);
////
////            //删除同级别的其他审批
////            meetingauditrecordMapper.deleteSameLevelOtherAuditRecord(meetingAppoint.getMeetingId(), meetingAuditRecord.getLevel(), meetingAuditRecord.getPkid());
////
////
////
////            //审核不通过
////            if(meetingAuditRecord.getStatus().equals(MeetingAuditStatus.notPass.getValue())){
////
////                //更新预约状态
////                meetingAppoint.setStatus(MeetingAppointStatus.notPass.getValue());
////                meetingAppointService.update(meetingAppoint);
////
////                //会议通知
////                noticeService.saveSendNoticeInfo(meeting, currentUserId, NoticeType.noPassAudit, MeetingRemindEvent.MEETING_AUDIT_REFUSE);
////
////            }
////            //审核通过
////            else if(meetingAuditRecord.getStatus().equals(MeetingAuditStatus.pass.getValue())){
////
////                //创建下级审核
////                int nextAuditLevel = meetingAuditRecord.getLevel() + 1;
////
////
////
////                //获取最大审批级别
////                int maxAuditLevel = 0;
////                try{
////                    String auditLevelConfig = paraItemValueService.getByParaConfigByPNo(ConstKit.APPOINT_AUDIT_LEVEL);
////                    maxAuditLevel = Integer.parseInt(auditLevelConfig);
////                }catch (Exception e){
////                    throw new OtherException("参数异常，请检查系统参数配置", e);
////                }
////
////                //跳出循环检测（当下一级审批不包含自己时为true）
////                boolean breakAuditAuplicateTest;
////
////                //审批去重检测
////                //检查下级审批人员是否包含自己（当前审批用户）
////                while (nextAuditLevel <= maxAuditLevel){
////
////                    //默认跳出去重检测
////                    breakAuditAuplicateTest = true;
////
////                    //发起人的上级列表
////                    List<User> superiorUsers = userDepartmentRelService.findSuperiorAuditUserByUserId(meeting.getOriginator(), nextAuditLevel);
////
////                    if(!CollectionUtils.isEmpty(superiorUsers)){
////
////                        for (User superiorUser : superiorUsers) {
////
////                            //如果下级审批人员包含自己就跳过下级审批
////                            if(superiorUser != null && superiorUser.getPkid().equals(currentUserId)){
////                                nextAuditLevel++;
////                                breakAuditAuplicateTest = false;
////                                break;
////                            }
////                        }
////
////                        //如果下级审批人员不包含自己就跳出审批去重检测
////                        if(breakAuditAuplicateTest){
////                            break;
////                        }
////
////                    }else{
////                        break;
////                    }
////                }
////
////                //创建下一审核
////                boolean nextAuditRecord = createNextAuditRecord(meetingAppoint, nextAuditLevel);
////
////                //已经达到审批级别
////                if(!nextAuditRecord){
////
////
////                    //更新会议状态
////                    meeting.setStatus(MeetingStatus.notStarted.getValue());
////                    meetingService.updateSelective(meeting);
////
////                    //更新预约状态
////                    meetingAppoint.setStatus(MeetingAppointStatus.pass.getValue());
////                    meetingAppoint.setUpdateTime(new Date());
////                    meetingAppointService.update(meetingAppoint);
////
////                    //会议通知
////                    noticeService.saveSendNoticeInfo(meeting, currentUserId, NoticeType.passAudit, MeetingRemindEvent.MEETING_AUDIT_PASS);
////
////                }
////                //下一级审批发送通知
////                else{
////                    //会议通知
////                    noticeService.saveSendNoticeInfo(meeting, currentUserId, NoticeType.waitAudit, MeetingRemindEvent.MEETING_AUDIT);
////                }
////
////            }
////
////        }
//
//    }
//
//
////    @Override
////    public boolean createNextAuditRecord(MeetingAppoint meetingAppoint, Integer nextAuditLevel) throws OtherException {
////
////        return false;
////    }
//
//    @Override
//    public List<MeetingAuditRecord> findMeetingAuditRecord(String meetingId) {
//        return meetingauditrecordMapper.findMeetingAuditRecord(meetingId, null);
//    }
//
//    @Override
//    public Meeting findMeetingAuditDetail(String meetingId,Boolean isPower, String userId) {
//
//        Meeting meetingAuditDetail = meetingauditrecordMapper.findMeetingAuditDetail(meetingId);
//
//        if(meetingAuditDetail != null){
//
//            //获取会议议题及资料
//            List<MeetingTopic> meetingTopics = meetingTopicService.findAllMeetingTopicDatumsByMeetingId(meetingId);
//
//            //获取每个议题的参会人员
//            List<TopicUser> topicUsers = topicUserService.findSimpleAttendUserInfoByMeetingId(meetingId);
//            Map<String, List<TopicUser>> topicUsersMap = topicUsers.stream().collect(Collectors.groupingBy(TopicUser::getTopicId, Collectors.toList()));
//            meetingTopics.forEach(meetingTopic -> meetingTopic.setTopicUsers(topicUsersMap.get(meetingTopic.getPkid())));
//
//            //待参加会议、历史会议只查询自己参加的议题、有权限查看的资料
//            if(isPower!=null && isPower){
//                User user = userService.queryById(userId);
//                //是否开启资料密级
//                String encryptLevelStatus = StringUtils.isEmpty(paraItemValueService.getPValueByPNo(ConstKit.ENCRYPT_LEVEL_SWITCH)) ? ConstKit.DEFAULT_INTEGER_TYPE_ZERO.toString() : paraItemValueService.getPValueByPNo(ConstKit.ENCRYPT_LEVEL_SWITCH);
//                //资料权限根据资料id分组
//                Map<String, List<String>> datumUserAccesstLimitGroup = Optional.ofNullable(meetingDatumUserAccesstLimitService.queryAll())
//                        .orElse(new ArrayList<>())
//                        .stream().collect(Collectors.groupingBy(MeetingDatumUserAccesstLimit::getMeetingDatumId, Collectors.mapping(MeetingDatumUserAccesstLimit::getUserId, Collectors.toList())));
//
//                meetingTopics = meetingTopics.stream()
//                        //过滤出当前人员参加的议题
//                        .filter(v -> Optional.ofNullable(v.getTopicUsers()).orElse(new ArrayList<>()).stream().map(TopicUser::getUserId).collect(Collectors.toList()).contains(user.getPkid()))
//                        .peek(v->{
//                            List<MeetingDatum> meetingDatums = Optional.ofNullable(v.getMeetingDatums()).orElse(new ArrayList<>());
//                            //会议是否开启资料查看权限
//                            if(ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(meetingAuditDetail.getSecretLevel())){
//                                meetingDatums = meetingDatums.stream()
//                                        //资料选择全部人员可见或查看权限中包含当前人员
//                                        .filter(meetingDatum -> DatumAccessLimitEnum.All_USER.getValue().equals(meetingDatum.getAccessLimit()) || datumUserAccesstLimitGroup.get(meetingDatum.getPkid()).contains(user.getPkid()))
//                                        .collect(Collectors.toList());
//                            }
//                            //资料密级
//                            if (ConstKit.ENCRYPT_LEVEL_ON.equals(encryptLevelStatus)) {
//                                //查询当前用户密级
//                                Integer encryptLevel = FormatUtils.formatEncryptLevel(user.getEncryptLevel());
//                                meetingDatums = meetingDatums.stream()
//                                        .filter(meetingDatum -> meetingDatum.getEncryptLevel() == null || encryptLevel >= meetingDatum.getEncryptLevel())
//                                        .collect(Collectors.toList());
//                            }
//                            v.setMeetingDatums(meetingDatums);
//                        }).collect(Collectors.toList());
//            }
//
//            meetingAuditDetail.setMeetingTopicList(meetingTopics);
//            //获取审批记录
//            List<MeetingAuditRecord> meetingAuditRecord = this.findMeetingAuditRecord(meetingId);
//            meetingAuditDetail.setMeetingAuditRecords(meetingAuditRecord);
//        }
//
//        return meetingAuditDetail;
//    }
//
//
//    @Override
//    public List<User> findAuditUsers(String meetingId, Integer auditStatus) {
//        return meetingauditrecordMapper.findAuditUsers(meetingId, auditStatus);
//    }
//
//    @Override
//    public List<MeetingAuditRecord> findMeetingAuditRecord(String meetingId, Map<String, Object> optionalConditions) {
//        return meetingauditrecordMapper.findMeetingAuditRecord(meetingId, optionalConditions);
//    }
//
//    @Override
//    public boolean updateMeetingAudit(MeetingAuditRecord meetingAuditRecord) {
//       // MeetingAppoint meetingAppoint = meetingAuditRecord.getMeetingAppoint();
//        //获取会议信息
////        Meeting meeting = meetingService.queryById(meetingAppoint.getMeetingId());
////        //更新审核状态
////        super.updateSelective(meetingAuditRecord);
////        /*后面因发送消息开了线程  且上一步做了数据库更新操作  所以后面的查询是查询不到的*/
////        meeting.setMeetingAuditRecords(Collections.singletonList(meetingAuditRecord));
////        //删除同级别的其他审批
////        meetingauditrecordMapper.deleteOtherAuditRecord(meetingAppoint.getMeetingId(), meetingAuditRecord.getPkid());
////
////        //审核不通过
////        if(meetingAuditRecord.getStatus().equals(MeetingAuditStatus.notPass.getValue())){
////
////            //更新预约状态
////            meetingAppoint.setStatus(MeetingAppointStatus.notPass.getValue());
////            meetingAppointService.update(meetingAppoint);
////
////            meeting.setStatus(MeetingStatus.SHJJ.getValue());
////            // 增加会议最终审核人员数据
////            /*meeting.setAuditUserId(meetingAuditRecord.getUserId());
////            meeting.setAuditUserName(meetingAuditRecord.getAuditNickname());
////            meeting.setAuditStatus(meetingAuditRecord.getStatus());*/
////            meetingService.updateSelective(meeting);
////            //会议通知（未通过通知本人）
////            noticeService.saveSendNoticeInfo(meeting,meetingAuditRecord.getUserId() , NoticeType.noPassAudit, MeetingRemindEvent.MEETING_AUDIT_REFUSE);
////            //通知设备刷新
////            //webSocketService.sendWebscoketClient(MeetingOperationWarEnum.MANAGE, meeting.getRoomNo(), ReturnSocketTypeEnum.UPDATE_MEETING);
////        } else if(meetingAuditRecord.getStatus().equals(MeetingAuditStatus.pass.getValue())){  //审核通过
////
////            //更新会议状态
////            meeting.setStatus(MeetingStatus.notStarted.getValue());
////            // 增加会议最终审核人员数据
////            /*meeting.setAuditUserId(meetingAuditRecord.getUserId());
////            meeting.setAuditUserName(meetingAuditRecord.getAuditNickname());
////            meeting.setAuditStatus(meetingAuditRecord.getStatus());*/
////            meetingService.updateSelective(meeting);
////
////            //更新预约状态
////            meetingAppoint.setStatus(MeetingAppointStatus.pass.getValue());
////            meetingAppoint.setUpdateTime(new Date());
////            meetingAppointService.update(meetingAppoint);
////            // 添加定时任务
////            jobService.addMeetingStaticJob(meeting);
////            //会议通知（通过通知所有人）
////            noticeService.saveSendNoticeInfo(meeting, meetingAuditRecord.getUserId(), NoticeType.passAudit, MeetingRemindEvent.MEETING_AUDIT_PASS);
////            noticeService.saveSendNoticeInfo(meeting, meetingAuditRecord.getUserId(), NoticeType.meeting, MeetingRemindEvent.MEETING_START);
////            //通知设备刷新
////            //webSocketService.sendWebscoketClient(MeetingOperationWarEnum.MANAGE, meeting.getRoomNo(), ReturnSocketTypeEnum.UPDATE_MEETING);
////        }
//
//        return true;
//    }
//
//    @Override
//    public Integer queryCountEffective(MeetingAuditRecord meetingAuditRecord) {
//        return meetingauditrecordMapper.queryCountEffective(meetingAuditRecord);
//    }
//
//    @Override
//    public List<RoomMeeting> findMeetingRoomListByAuditRecord(MeetingAuditRecord meetingAuditRecord) {
//        return meetingauditrecordMapper.findMeetingRoomListByAuditRecord(meetingAuditRecord);
//    }
//
//    @Override
//    public MeetingAuditRecord findMeetingAuditRecordByMeetingId(String meetingId) {
//        return meetingauditrecordMapper.findAuditRecordByMeetingId(meetingId);
//    }
//}
