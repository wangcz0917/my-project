//package com.deskmedia.business.meeting.service.impl;
//
//import cn.hutool.core.util.ObjectUtil;
//import com.alibaba.fastjson.JSONObject;
//import com.deskmedia.base.BaseEntity;
//import com.deskmedia.base.BaseServiceImpl;
//import com.deskmedia.base.ConstKit;
//import com.deskmedia.base.ResultBean;
//import com.deskmedia.business.meeting.entity.*;
//import com.deskmedia.business.meeting.mapper.*;
//import com.deskmedia.business.meeting.service.*;
//import com.deskmedia.business.notice.service.NoticeService;
//import com.deskmedia.business.other.service.impl.JobService;
//import com.deskmedia.business.other.service.impl.WebService;
//import com.deskmedia.business.room.mapper.BoardroomMapper;
//import com.deskmedia.business.room.service.RoomMeetingService;
//import com.deskmedia.business.system.service.ParamConfigItemService;
//import com.deskmedia.business.user.mapper.UserMapper;
//import com.deskmedia.business.user.service.PermissionService;
//import com.deskmedia.business.user.service.RolePermissRelService;
//import com.deskmedia.business.user.service.RoleUserService;
//import com.deskmedia.business.user.service.UserService;
//import com.deskmedia.business.room.entity.Boardroom;
//import com.deskmedia.business.room.entity.RoomMeeting;
//import com.deskmedia.business.user.entity.Permission;
//import com.deskmedia.business.user.entity.RolePermissRel;
//import com.deskmedia.business.user.entity.RoleUser;
//import com.deskmedia.business.user.entity.User;
//import com.deskmedia.dto.ClientMeetingSaveDto;
//import com.deskmedia.dto.MeetingCopyDto;
//import com.deskmedia.enumer.*;
//import com.deskmedia.exception.OtherException;
//import com.deskmedia.vo.SysConst;
//import com.github.pagehelper.Page;
//
//
//import com.github.pagehelper.page.PageMethod;
//import com.google.common.base.Joiner;
//import com.google.common.collect.Lists;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.util.CollectionUtils;
//import tk.mybatis.mapper.entity.Example;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//@Slf4j
//public class MeetingAppointServiceImpl extends BaseServiceImpl<MeetingAppoint> implements MeetingAppointService {
//
//    @Autowired
//    private MeetingAppointMapper meetingappointMapper;
//    @Autowired
//    private MeetingService meetingService;
//    @Autowired
//    private MeetingAuditRecordService meetingAuditRecordService;
//    @Autowired
//    private RoomMeetingService roomMeetingService;
//    @Autowired
//    private TopicUserMapper topicUserMapper;
//    @Autowired
//    private TopicUserService topicUserService;
//    @Autowired
//    private NoticeService noticeService;
//    @Autowired
//    private WebService webService;
//    @Autowired
//    private BoardroomMapper boardroomMapper;
//
//    @Autowired
//    private UserMapper userMapper;
//    @Autowired
//    private MeetingMapper meetingMapper;
//    @Autowired
//    private MeetingTopicMapper meetingTopicMapper;
//    @Autowired
//    private DatumService datumService;
//    @Autowired
//    private UserService userService;
//
//    @Autowired
//    private MeetingUserService meetingUserService;
//    @Autowired
//    private ParamConfigItemService paramConfigItemService;
//    @Autowired
//    private JobService jobService;
//    @Autowired
//    private MeetingAppointService meetingOrderService;
//
//    @Autowired
//    private PermissionService permissionService;
//    @Autowired
//    private RolePermissRelService rolePermissRelService;
//    @Autowired
//    private RoleUserService roleUserService;
//    @Autowired
//    private MeetingAuditRecordMapper meetingAuditRecordMapper;
//    @Autowired
//    private MeetingDetailService meetingDetailService;
//
//
//
//
//    @Override
//    public MeetingAppoint createAppointMeeting(MeetingCopyDto meetingCopyDto, MeetingAppoint meetingAppoint, String cutImgPath, String layoutTemplatePath, Set<String> attendUserIds,Boolean isClient) throws OtherException {
//
//        //创建会议预约信息
//        Meeting newMeetingInfo = meetingService.copyMeetingInfo(meetingCopyDto, cutImgPath, layoutTemplatePath, new User(meetingCopyDto.getCreateId()));
//
//        //创建与与会议室关联
//        roomMeetingService.saveRoomMeeting(newMeetingInfo.getPkid(), Collections.singletonList(meetingCopyDto.getRoomNo()));
//
//        //添加会议参会人员
//        topicUserService.saveUserAttendToMeeting(newMeetingInfo.getPkid(), attendUserIds);
//
//        //保存会议预约信息
//        meetingAppoint.setMeetingId(newMeetingInfo.getPkid());
//        meetingAppoint.setMeeting(newMeetingInfo);
//        meetingAppoint.setBoardroomId(meetingCopyDto.getRoomId());
//
//
//        Date currentDate = new Date();
//
//        //创建下级审核，并验证是否还有下一级审核
//        boolean nextAuditRecord = meetingAuditRecordService.createNextAuditRecord(meetingAppoint, ConstKit.START_AUDIT_LEVEL);
//
//        //需要审核
//        if (nextAuditRecord) {
//
//            //修改会议预约状态
//            meetingAppoint.setStatus(MeetingAppointStatus.auditing.getValue());
//            meetingAppoint.setUpdateTime(currentDate);
//            //发送通知
//            if(isClient){
//                noticeService.saveSendNoticeInfo(newMeetingInfo, meetingCopyDto.getCreateId(), NoticeType.waitAudit, MeetingRemindEvent.MEETING_AUDIT);
//            }
//        } else { //不需要审核
//
//            //修改会议预约状态
//            meetingAppoint.setStatus(MeetingAppointStatus.pass.getValue());
//            meetingAppoint.setUpdateTime(currentDate);
//
//            //修改会议状态
//            Meeting updateMeetingParams = new Meeting();
//            updateMeetingParams.setPkid(newMeetingInfo.getPkid());
//            updateMeetingParams.setStatus(MeetingStatus.notStarted.getValue());
//            meetingService.updateSelective(updateMeetingParams);
//            // 添加定时任务
//            jobService.addMeetingStaticJob(newMeetingInfo);
//            noticeService.saveSendNoticeInfo(newMeetingInfo, meetingCopyDto.getCreateId(), NoticeType.meeting, MeetingRemindEvent.MEETING_START);
//
//        }
//        meetingAppoint.setBoardroomId(meetingCopyDto.getRoomId());
//        meetingAppoint.setDeleted(false);
//        meetingAppoint.setInitiatorUserId(meetingCopyDto.getCreateId());
//        meetingAppoint.setInitiatorName(meetingCopyDto.getCreateName());
//        meetingAppoint.setAuditStatus(MeetingAuditStatus.wait.getValue()); // 审核中
//        meetingAppoint.setOpenTime(meetingCopyDto.getOpenTime());
//        meetingAppoint.setCloseTime(meetingCopyDto.getCloseTime());
//        save(meetingAppoint);
//
//
//        // 发送websocket到前端
//        //webSocketConfigService.sendWebscoketClient(MeetingOperationWarEnum.MANAGE, newMeetingInfo.getRoomNo(), ReturnSocketTypeEnum.INSERT_MEETING);
//        return meetingAppoint;
//    }
//
//
//    @Override
//    public Meeting updateReissueMeeting(ClientMeetingSaveDto clientMeetingSaveDto, String currentUserId) throws OtherException {
//
//        Meeting meeting;
//        Date currentDate = new Date();
//
//        //先更新会议信息
//        meetingService.updateClientUpdateMeeting(clientMeetingSaveDto, false);
//
//        //会议预约信息
//        MeetingAppoint meetingAppoint = new MeetingAppoint();
//        meetingAppoint.setMeetingId(clientMeetingSaveDto.getMeetingId());
//        meetingAppoint = super.queryOne(meetingAppoint);
//
//        if (meetingAppoint != null) {
//
//
//            //清空审核记录
//            MeetingAuditRecord deleteAuditParam = new MeetingAuditRecord();
//            deleteAuditParam.setMeetingId(clientMeetingSaveDto.getMeetingId());
//            meetingAuditRecordService.delete(deleteAuditParam);
//
//
//            //创建下级审核，并验证是否还有下一级审核
//            boolean nextAuditRecord = meetingAuditRecordService.createNextAuditRecord(meetingAppoint, ConstKit.START_AUDIT_LEVEL);
//
//            //需要审核
//            if (nextAuditRecord) {
//
//                //修改会议预约状态
//                meetingAppoint.setStatus(MeetingAppointStatus.auditing.getValue());
//                meetingAppoint.setUpdateTime(currentDate);
//
//                //修改会议状态为未启用
//                meeting = meetingService.queryById(meetingAppoint.getMeetingId());
//                meeting.setStatus(MeetingStatus.enabled.getValue());
//                meetingService.updateSelective(meeting);
//
//                noticeService.saveSendNoticeInfo(meeting, currentUserId, NoticeType.waitAudit, MeetingRemindEvent.MEETING_AUDIT);
//
//            }
//            //不需要审核
//            else {
//
//                //修改会议预约状态
//                meetingAppoint.setStatus(MeetingAppointStatus.auditing.getValue());
//                meetingAppoint.setUpdateTime(currentDate);
//
//                //修改会议状态
//                meeting = new Meeting();
//                meeting.setPkid(meetingAppoint.getPkid());
//                meeting.setStatus(MeetingStatus.notStarted.getValue());
//                meetingService.updateSelective(meeting);
//            }
//
//            super.updateSelective(meetingAppoint);
//        }
//        //非预约会议
//        else {
//
//            //修改会议状态
//            meeting = new Meeting();
//            meeting.setPkid(clientMeetingSaveDto.getMeetingId());
//            meeting.setStatus(MeetingStatus.notStarted.getValue());
//            meetingService.updateSelective(meeting);
//        }
//
//        return meeting;
//    }
//
//    @Override
//    public IPage<JSONObject> findMeetingAppointByUserId(Integer pageNo, Integer pageSize, String roomNo, String userId, Map<String, Object> optionalConditions) {
//
//        // 获取分页数据
//        Page page = PageHelper.startPage(pageNo, pageSize);
//
//        List<MeetingAppoint> meetingAppoints = meetingappointMapper.findMeetingAppointByUserId(roomNo, userId, optionalConditions, MeetingStatus.enabled.getValue());
//
//        //转为JSON格式
//        List<JSONObject> meetingAppointJsons = meetingAppoints.stream().map(meetingAppoint -> {
//
//            JSONObject meetingAppointJson = new JSONObject();
//
//            //获取会议信息
//            Meeting meeting = meetingAppoint.getMeeting();
//
//            //当前审批信息
//            List<MeetingAuditRecord> auditRecords = meetingAuditRecordService.findMeetingAuditRecord(meeting.getPkid());
//
//            //当前最大审批级别
//            Integer maxLevel = auditRecords.stream().map(MeetingAuditRecord::getLevel).max(Integer::compareTo).orElse(0);
//
//            //获取最高级别的审核信息
//            List<MeetingAuditRecord> maxAuditList = auditRecords.stream().filter((a) -> a.getLevel().equals(maxLevel)).collect(Collectors.toList());
//
//            String auditNickname;
//            String auditRemark = null;
//
//            //审批已结束
//            if (meetingAppoint.getStatus().equals(MeetingAppointStatus.pass.getValue()) || meetingAppoint.getStatus().equals(MeetingAppointStatus.notPass.getValue())) {
//                MeetingAuditRecord fianlAuditResult = maxAuditList.stream().findFirst().orElseGet(MeetingAuditRecord::new);
//                auditNickname = fianlAuditResult.getAuditNickname();
//                auditRemark = fianlAuditResult.getRemark();
//
//            } else {
//                auditNickname = maxAuditList.stream().map(MeetingAuditRecord::getAuditNickname).collect(Collectors.joining(","));
//            }
//
//            meetingAppointJson.put("appointId", meetingAppoint.getPkid());
//            meetingAppointJson.put("meetingId", meeting.getPkid());
//            meetingAppointJson.put("meetingName", meeting.getMeetingName());
//            meetingAppointJson.put("openTime", meeting.getOpenTime());
//            meetingAppointJson.put("closeTime", meeting.getCloseTime());
//            meetingAppointJson.put("createTime", meetingAppoint.getCreateTime());
//            meetingAppointJson.put("meetingStatus", meeting.getStatus());
//            meetingAppointJson.put("appointStatus", meetingAppoint.getStatus());
//            meetingAppointJson.put("auditRemark", auditRemark);
//            meetingAppointJson.put("auditNickname", auditNickname);
//            meetingAppointJson.put("meeting", meeting);
//
//            meetingAppointJson.put("meetingTempId", meeting.getMeetingTemplateId());
//            meetingAppointJson.put("navigationId", meeting.getNavigationId());
//
//            return meetingAppointJson;
//
//        }).collect(Collectors.toList());
//        // 设置返回分页的数据
//        IPage<JSONObject> jsonObjectIPage = new IPage<>(page);
//        // 重新设置数据，保证分页中的数据不变
//        jsonObjectIPage.setList(meetingAppointJsons);
//        // 返回数据
//        return jsonObjectIPage;
//    }
//
//
//    @Override
//    public Integer findProcessMeetingByAppointId(List<String> appointIds, Integer meetingProcessStatus) {
//        return meetingappointMapper.findProcessMeetingByAppointId(appointIds, meetingProcessStatus);
//    }
//
//
//    @Override
//    public void deleteByAppointList(List<MeetingAppoint> meetingAppoints) {
//
//        if (!CollectionUtils.isEmpty(meetingAppoints)) {
//
//            List<String> appointIds = meetingAppoints.stream().map(MeetingAppoint::getPkid).collect(Collectors.toList());
//
//            //要删除的会议ids
//            List<String> meetingIds = meetingAppoints.stream().map(MeetingAppoint::getMeetingId).collect(Collectors.toList());
//
//            //删除预约信息
//            meetingappointMapper.deleteMeetingAppointByIds(appointIds);
//
//            if (!CollectionUtils.isEmpty(meetingIds)) {
//
//                //删除审核记录
//                meetingAuditRecordService.deleteMeetingAuditRecordByMeetingIds(meetingIds);
//                //删除会议信息
//                meetingService.delAll(meetingIds.stream().map(Object::toString).collect(Collectors.toCollection(ArrayList::new)));
//            }
//        }
//    }
//
//
//    @Override
//    public List<MeetingAppoint> findMeetingAppointByMeetingIds(List<String> meetingIds) {
//        return meetingappointMapper.findMeetingAppointByMeetingIds(meetingIds);
//    }
//
//    @Override
//    public void updateCancelByAppointIds(List<String> appointIds, String currentUserId) {
//
//        List<MeetingAppoint> meetingAppoints = this.findMeetingAppointByIds(appointIds);
//
//        //会议ids
//        List<String> meetingIds = meetingAppoints.stream().map(MeetingAppoint::getMeetingId).collect(Collectors.toList());
//
//        //修改预约状态
//        meetingappointMapper.updateMeetingAppointStatusByAppointIds(appointIds, MeetingAppointStatus.cancel.getValue());
//        //修改审核状态
//        meetingAuditRecordService.updateMeetingAuditRecordStatusByMeetingIds(meetingIds, MeetingAuditStatus.cancel.getValue());
//
//        for (String meetingId : meetingIds) {
//            //修改会议状态为未启用
//            Meeting meeting = meetingService.queryById(meetingId);
//            /*审核通过的才能取消会议 发通知*/
//            if(!meeting.getStatus().equals(MeetingStatus.SHZ.getValue())&&!meeting.getStatus().equals(MeetingStatus.enabled.getValue())){
//                noticeService.saveSendNoticeInfo(meeting, currentUserId, NoticeType.meetingCancel, MeetingRemindEvent.MEETING_CANCEL);
//            }
//            // 更新会议表中审核数据
//            MeetingAuditRecord meetingAuditRecord = new MeetingAuditRecord();
//
////            List<MeetingAuditRecord> meetingAuditRecords = meetingAuditRecordService.findMeetingAuditRecord(meetingId);
//            /*//普通人员取消会议增加审核表数据
//            if(!userIds.contains(currentUserId)){
//                List<Integer> collect = meetingAuditRecords.stream().map(v -> v.getUserId()).collect(Collectors.toList());
//                if(!collect.contains(currentUserId)){
//                    MeetingAuditRecord newMeetingAuditRecord = new MeetingAuditRecord();
//                    BeanUtils.copyProperties(meetingAuditRecords.get(0),newMeetingAuditRecord);
//                    newMeetingAuditRecord.setUserId(currentUserId);
//                    newMeetingAuditRecord.setAuditNickname(null);
//                    newMeetingAuditRecord.setPkid(null);
//                    meetingAuditRecordMapper.insert(newMeetingAuditRecord);
//                }
//            }*/
//
//
//            meetingAuditRecord.setUserId(currentUserId);
//            meetingAuditRecord.setMeetingId(meetingId);
//            meetingAuditRecord=meetingAuditRecordService.queryOne(meetingAuditRecord);
//            /*//会议审核时取消会议
//            if(!meetingAuditRecords.isEmpty() && meetingAuditRecords.size()>1){
//                meetingAuditRecord.setUserId(currentUserId);
//                meetingAuditRecord.setMeetingId(meetingId);
//                meetingAuditRecord=meetingAuditRecordService.queryOne(meetingAuditRecord);
//            }else {
//                //会议已审核后取消会议
//                meetingAuditRecord.setMeetingId(meetingId);
//                meetingAuditRecord=meetingAuditRecordService.queryOne(meetingAuditRecord);
//            }*/
//
//
//            meeting.setStatus(MeetingStatus.canceled.getValue());
//            meetingService.updateSelective(meeting);
//            if (meetingAuditRecord!=null){
//                //删除同级别的其他审批
//                meetingAuditRecordMapper.deleteOtherAuditRecord(meetingId, meetingAuditRecord.getPkid());
//            }
//
//            //更新预约表中审核数据(审核状态、审核时间、审核备注、审核人员id)
//            MeetingAppoint meetingAppoint = new MeetingAppoint();
//            meetingAppoint.setMeetingId(meeting.getPkid());
//            meetingAppoint = this.queryOne(meetingAppoint);
//            meetingAppoint.setAuditStatus(MeetingAuditStatus.cancel.getValue());
//            meetingAppoint.setAuditTime(new Date());
//            meetingAppoint.setAuditUserId(currentUserId);
//            meetingappointMapper.updateByPrimaryKeySelective(meetingAppoint);
//
//
//        }
//
//    }
//
//
//    @Override
//    public List<MeetingAppoint> findMeetingAppointByIds(List<String> appointIds) {
//        return meetingappointMapper.findMeetingAppointByIds(appointIds);
//    }
//
//
//    @Override
//    public void updateAppointMeeting(Meeting meeting, Boolean isReissueAppoint, Boolean isUpdateDatetime, String currentUserId) throws OtherException {
//
//        //向导更新会议信息
//        meetingService.updateNavigationMeeting(meeting);
//        jobService.updateMeetingStaticJob(meeting);
//
//        //更新会议详细信息
//        MeetingDetail meetingDetail = meeting.getMeetingDetail();
//        if(meetingDetail != null){
//            meetingDetailService.saveMeetingDetail(meeting.getPkid(), meetingDetail);
//        }
//
//
//        MeetingAppoint meetingAppoint = new MeetingAppoint();
//        meetingAppoint.setMeetingId(meeting.getPkid());
//        meetingAppoint = super.queryOne(meetingAppoint);
//
//        //是否存在会议预约信息
//        if (meetingAppoint != null) {
//
//            //预约提醒类型变更
////			if(meeting.getRemindType().equals(meeting.getRemindType())){
////				meetingAppoint.setRemindType(meeting.getRemindType());
////
////			}
//            //重新发起预约
//            if (isReissueAppoint) {
//
//                //清空之前的审批记录
//                meetingAuditRecordService.deleteMeetingAuditRecordByMeetingIds(Collections.singletonList(meeting.getPkid()));
//                //创建新的审批信息
//                meetingAuditRecordService.createNextAuditRecord(meetingAppoint, ConstKit.START_AUDIT_LEVEL);
//                //修改预约状态
//                meetingAppoint.setStatus(MeetingAppointStatus.auditing.getValue());
//
//                //发送通知
//                noticeService.saveSendNoticeInfo(meeting, currentUserId, NoticeType.waitAudit, MeetingRemindEvent.MEETING_AUDIT);
//            }
//            //非重新发起
//            else {
//
//                //如果修改了会议时间则发送通知提醒
//                if (isUpdateDatetime) {
//
//                    //发送给参会人和审核人
//                    meeting.getNoticeReceiveUsers().addAll(topicUserService.findDistinctSimpleAttendUserInfoByMeetingId(meeting.getPkid()).stream().filter(topicUserLoop -> topicUserLoop.getUser() != null).map(TopicUser::getUser).collect(Collectors.toList()));
//                    meeting.getNoticeReceiveUsers().addAll(meetingAuditRecordService.findAuditUsers(meeting.getPkid(), MeetingAuditStatus.wait.getValue()));
//
//                    new Thread(() -> noticeService.sendMeetingRemind(meeting, MeetingRemindEvent.MEETING_CHANGE)).start();
//
//                }
//
//            }
//
//
//            updateSelective(meetingAppoint);
//
//        }
//    }
//
//
//    @Override
//    public synchronized ResultBean addPointMeeting(Meeting meeting, MeetingOperationWarEnum operationWay) {
//        if (meeting.getCloseTime().compareTo(new Date()) < 0) {
//            throw new OtherException("会议结束时间不能小于当前时间");
//        }
//
///*        Example example = new Example(Meeting.class);
//        example.and().andEqualTo("meetingName", meeting.getMeetingName());
//        if (meetingMapper.selectCountByExample(example) > 0) {
//            throw new OtherException("该会议名称已存在");
//        }*/
//
//        //不同访问端获取不同的用户信息
//        User user;
//        if (operationWay.equals(MeetingOperationWarEnum.MANAGE)) {
//            user = webService.currentAdminUser();
//        } else if (operationWay.equals(MeetingOperationWarEnum.WECHAT)) {
//            user = webService.currentWeixinUser();
//        } else {
//            user = webService.currentDeviceUser();
//        }
//
//        MeetingAppoint meetingOrder = new MeetingAppoint();
//        Boardroom boardroomByRoomNo = boardroomMapper.findBoardroomByRoomNo(meeting.getRoomNo());
//        if (null != boardroomByRoomNo) {
//            meetingOrder.setBoardroomId(boardroomByRoomNo.getPkid());
//        }
//        meetingOrder.setOpenTime(meeting.getOpenTime());
//        meetingOrder.setCloseTime(meeting.getCloseTime());
//        meetingOrder.setCreator(user.getPkid());
//        meetingOrder.setInitiatorUserId(user.getPkid());
//        meetingOrder.setCreateTime(new Date());
//        meetingOrder.setInitiatorName(user.getNickname());
//        meetingOrder.setDeleted(false);
//        //会议信息表
//        meeting.setExternalKey(UUID.randomUUID().toString());
//        meetingOrder.setAuditStatus(MeetingAppointStatus.auditing.getValue());
//        meetingMapper.insert(meeting);
//
//
//        //当前会议室信息
//        Boardroom boardroom = boardroomMapper.selectByPrimaryKey(meetingOrder.getBoardroomId());
//
//
//        meetingOrder.setMeetingId(meeting.getPkid());
//
//
//        //创建下级审核，并验证是否还有下一级审核
//        boolean nextAuditRecord = meetingAuditRecordService.createNextAuditRecord(meetingOrder, ConstKit.START_AUDIT_LEVEL);
//
//        //需要审核
//        if (nextAuditRecord) {
//
//            //修改会议预约状态
//            meetingOrder.setStatus(MeetingAppointStatus.auditing.getValue());
//            meetingOrder.setAuditStatus(MeetingAppointStatus.auditing.getValue());
//            meetingOrder.setUpdateTime(new Date());
//            //发送通知
//            noticeService.saveSendNoticeInfo(meeting, meeting.getCreator(), NoticeType.waitAudit, MeetingRemindEvent.MEETING_AUDIT);
//            meeting.setStatus(MeetingStatus.SHZ.getValue());
//        } else { //不需要审核
//
//            //修改会议预约状态
//            meetingOrder.setStatus(MeetingAppointStatus.pass.getValue());
//            meetingOrder.setAuditStatus(MeetingAppointStatus.pass.getValue());
//            meetingOrder.setUpdateTime(new Date());
//
//            //修改会议状
//            meeting.setStatus(MeetingStatus.notStarted.getValue());
//
//        }
//
//		/*//如果会议审核是关闭状态的 会议预约状态就是审核完毕未开始
//		if (boardroom.getCanAudit().equals(MeetingAuditLimitEnum.CLOSE.getCode())) {
//			//如果关闭审核判断当前时间有没有冲突会议。有冲突会议不能提交保存。 0523 wbb
//			if (judgeAddMeetingConflict(meeting)) {
//				throw new OtherException("当前会议跟其他会议冲突,请确认后重试");
//			}
//
//			meetingOrder.setAuditStatus(MeetingStatus.notStarted.getValue());
//			//设置审核时间
//			meetingOrder.setAuditTime(new Date());
//			//如果预约时间大于当前时间设置会议状态为进行中  0523 wbb
//			meeting.setmStatus(DateUtil.getJudgeMeetingStatus(meeting.getOpenTime()));
//		}*/
//
//        //保存会议预约记录
//        meetingappointMapper.insert(meetingOrder);
//
//        //获取预约人
//        User creator = userMapper.selectByPrimaryKey(meeting.getCreator());
//        if (creator != null) {
//            meeting.setExternalKey(creator.getExternalKey());
//        }
//        meeting.setCreateTime(new Date());
//        meeting.setExternalKey(boardroom.getExternalKey());
//
//        Example exampleMeeting = new Example(Meeting.class);
//        exampleMeeting.and().andEqualTo("roomNo", meeting.getRoomNo()).andEqualTo("type", 2);
//        List<Meeting> meetings = meetingMapper.selectByExample(exampleMeeting);
//        meeting.setMeetingTemplateId(meetings.get(0).getMeetingTemplateId());
//        meeting.setNavigationId(meetings.get(0).getNavigationId());
//        //会议类型
//        meeting.setType(MeetingTypeEnum.ORDINARY.getValue());
//
//        meetingService.updateSelective(meeting);
//
//        //关联会议室和会议
//        RoomMeeting roomMeeting = new RoomMeeting();
//        roomMeeting.setMeetingId(meeting.getPkid());
//        roomMeeting.setRoomNo(meeting.getRoomNo());
//        roomMeetingService.save(roomMeeting);
//
//
//        //保存议题信息
//        MeetingTopic meetingTopic = new MeetingTopic();
//        meetingTopic.setCreator(user.getPkid());
//        meetingTopic.setRowSeat(false);
//        meetingTopic.setCreateTime(new Date());
//        meetingTopic.setSort(99);
//        meetingTopic.setExt1("");
//        meetingTopic.setExt2("");
//        meetingTopic.setExt3("");
//        meetingTopic.setContent("");
//        meetingTopic.setMeetingId(meeting.getPkid());
//        meetingTopic.setExternalKey(cn.hutool.core.lang.UUID.fastUUID().toString());
//        meetingTopic.setTitle("默认议题");
//        meetingTopic.setTopicTypeId(null);
//        meetingTopic.setCreateType(2);
//        meetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
//        meetingTopicMapper.insertSelective(meetingTopic);
//
//
//        //保存会议资料
//        datumService.addMeetingDatum(meeting, meetingTopic.getPkid(), meeting.getDatumList());
//
//        List<String> userIds = Lists.newLinkedList();
//        //微信,参会人员传值和后台不同
//        if (operationWay.equals(MeetingOperationWarEnum.WECHAT)) {
//            for (TopicUser item : meeting.getTopicUserList()) {
//                if (item.getParticipantsType().equals(UserSelectorTypeEnum.DEPT.getCode())) {
//                    List<String> ids = userService.getUserIdsByDepartmentId(item.getUserId());
//                    if (!ids.isEmpty()) {
//                        userIds.addAll(ids);
//                    }
//                } else {
//                    userIds.add(item.getUserId());
//                }
//            }
//        } else {
//            userIds = userService.getUserIdsByRoleIdsAndDeptIds(meeting.getRoleIds(), meeting.getDeptIds(), meeting.getUserIds());
//        }
//
//        //会议参会人员列表添加
//        if (userIds.size() > 0) {
//            //添加参会人员
//            meetingUserService.addNavigationMeetingRelatedUser(meeting.getPkid(), Joiner.on(",").join(userIds));
//        }
//
//        //修改会议信息
//        meetingMapper.updateByPrimaryKeySelective(meeting);
//
//        //会议审核通过（未开始）执行业务逻辑
//        if (meeting.getStatus().equals(MeetingStatus.notStarted.getValue()) || meeting.getStatus().equals(MeetingStatus.progress.getValue())) {
//
//            //添加会议状态任务job
//            jobService.addMeetingStaticJob(meeting);
//            //发送websocket到客户端 根据客户端类型和后台类型
//            //webSocketConfigService.sendWebscoketClient(operationWay, boardroom.getRoomNo(), ReturnSocketTypeEnum.INSERT_MEETING);
//            String userIdStr = Joiner.on(",").join(userIds);
//            if (StringUtils.isNotBlank(userIdStr)) {
//                userIdStr += "," + meeting.getCreator() + "," + meetingOrder.getInitiatorUserId();
//            } else {
//                userIdStr += meeting.getCreator() + "," + meetingOrder.getInitiatorUserId();
//            }
////            List<Node> roomNodeList = nodeMapper.getRoomNodeByNodeType(RoomNodeCategoryEnum.YYP.getCode());
////            for (Node item : roomNodeList) {
////                webSocketService.sendMsg(item.getPkid(), new SysSocketResult(ReturnEnum.SUCCESS.getCode(), ReturnSocketTypeEnum.INSERT_MEETING, userIdStr));
////            }
//
//        }
//
//        return new ResultBean(meeting);
//    }
//
//
//    @Override
//    public ResultBean updateMeetingAndMeetingOrder(Meeting meetingParam, MeetingOperationWarEnum operationWay) {
//        Meeting meeting = meetingService.queryById(meetingParam.getPkid());
//        String oldCreator = meeting.getCreator();
//        if (meeting != null) {
//
//            if (meeting.getStatus().equals(MeetingStatus.SHZ.getValue()) || meeting.getStatus().equals(MeetingStatus.notStarted.getValue())) {
//                if (meetingParam.getRoomNo() == null) {
//                    meetingParam.setRoomNo(meeting.getRoomNo());
//                }
//            } else if (meeting.getStatus().equals(MeetingStatus.SHJJ.getValue())) {
//                throw new OtherException("该会议已经被拒绝,不允许修改,有疑问请联系审核人员!");
//            } else if (meeting.getStatus().equals(MeetingStatus.progress.getValue())) {
//                throw new OtherException("该会议已经正在进行中,不允许修改,有疑问请联系审核人员!");
//            } else if (meeting.getStatus().equals(MeetingStatus.ended.getValue())) {
//                throw new OtherException("该会议已经结束,不允许修改,有疑问请联系审核人员!");
//            } else if (meeting.getStatus().equals(MeetingStatus.canceled.getValue())) {
//                throw new OtherException("该会议已经被取消,不允许修改,有疑问请联系审核人员!");
//            }
//
//            boolean sendMsg = meeting.getOpenTime().compareTo(meetingParam.getOpenTime()) != 0 || meeting.getCloseTime().compareTo(meetingParam.getCloseTime()) != 0 || !meeting.getRoomNo().equals(meetingParam.getRoomNo());
//
//            //会议时间或者或者地点是否变更。
//
//            //首先拿到当前会议室信息 看预约该会议室是否要审核
//            Example example = new Example(Boardroom.class);
//            example.and().andEqualTo("roomNo", meeting.getRoomNo());
//            List<Boardroom> boardrooms = boardroomMapper.selectByExample(example);
//            if (null == boardrooms) {
//                throw new OtherException("该会议室不存在");
//            }
//            Boardroom boardroom = boardrooms.get(0);
//            Boolean canAudit = boardroom.getCanAudit();
//            //如果会议审核是关闭状态的 会议预约状态就是审核完毕未开始
//			/*if (canAudit.equals(MeetingAuditLimitEnum.CLOSE.getCode())) {
//				//会议状态为 未开始审核通过
//				meeting.setmStatus(MeetingStatus.notStarted.getValue());
//				//如果会议审核是开启状态的 议预约状态就是审核中
//			} else if (canAudit.equals(MeetingAuditLimitEnum.OPEN.getCode())) {
//				//会议状态也是审核中
//				meeting.setmStatus(MeetingStatus.SHZ.getValue());
//			}*/
//
//
//			meeting.setOpenTime(meetingParam.getOpenTime());
//			meeting.setCloseTime(meetingParam.getCloseTime());
//			meeting.setMeetingName(meetingParam.getMeetingName());
//			meeting.setRoomNo(meetingParam.getRoomNo());
//			meeting.setIsSecrecy(meetingParam.getIsSecrecy());
//			meetingService.updateSelective(meeting);
//
//
//
//            MeetingAppoint meetingOrder = queryOne(new MeetingAppoint().setMeetingId(meeting.getPkid()));
//            String oldInitiator = meetingOrder.getInitiatorUserId();
//            List<User> userList = userMapper.getUserByMeetingId(meeting.getPkid());
//            if (meetingOrder != null) {
//                if (!canAudit) {
//                    meetingOrder.setAuditStatus(MeetingStatus.notStarted.getValue());
//                    //设置审核时间
//                    meetingOrder.setAuditTime(new Date());
//                    //拖动会议 服务端发送通知给客户端
//                    //webSocketConfigService.sendWebscoketClient(operationWay, meetingParam.getRoomNo(), ReturnSocketTypeEnum.UPDATE_MEETING);
//                    String userIdStr = StringUtils.join(userList.stream().distinct().map(User::getPkid).collect(Collectors.toList()), ",");
//                    if (StringUtils.isNotBlank(userIdStr)) {
//                        userIdStr += "," + meeting.getCreator() + "," + meetingOrder.getInitiatorUserId() + "," + oldCreator + "," + oldInitiator;
//                    } else {
//                        userIdStr += meeting.getCreator() + "," + meetingOrder.getInitiatorUserId() + "," + oldCreator + "," + oldInitiator;
//                    }
////                    List<Node> roomNodeList = nodeMapper.getRoomNodeByNodeType(RoomNodeCategoryEnum.YYP.getCode());
////                    for (Node item : roomNodeList) {
////                        webSocketService.sendMsg(item.getPkid(), new SysSocketResult(ReturnEnum.SUCCESS.getCode(), ReturnSocketTypeEnum.UPDATE_MEETING, userIdStr));
////                    }
//                    //如果会议审核是开启状态的 议预约状态就是审核中
//                } else {
//                    //会议预约审核中
//                    meetingOrder.setAuditStatus(MeetingStatus.SHZ.getValue());
//                    meetingOrder.setAuditTime(null);
//                }
//                meetingOrder.setOpenTime(meetingParam.getOpenTime());
//                meetingOrder.setCloseTime(meetingParam.getCloseTime());
//                meetingOrder.setBoardroomId(boardroom.getPkid());
//                meetingOrder.setUpdateTime(new Date());
//                updateSelective(meetingOrder);
//            }
//        }
//        return new ResultBean("预约会议成功");
//    }
//
//    @Override
//    public IPage<MeetingAppoint> getMyOrderMeetings(String userId, String boardroomId, Date startTime, Date endTime, Integer auditStatus, String search, Integer sysPage, Integer sysRows) {
//        Map<String, Object> params = new HashMap<>();
//        params.put("userId", userId);
//        params.put("boardroomId", boardroomId);
//        params.put("openTime", startTime);
//        params.put("closeTime", endTime);
//        params.put("auditStatus", auditStatus);
//        params.put("search", search);
//        PageMethod.startPage(sysPage, sysRows);
//        List<MeetingAppoint> myOrderMeetings = meetingappointMapper.getMyOrderMeetings(params);
//        return new IPage(myOrderMeetings);
//    }
//
//    @Override
//    public List<String> getCurrentUserBoardroomIds(User currentUser, Integer type) {
//
//        return new ArrayList<>();
//    }
//
//
//    @Override
//    public List<String> wxFindAllOneselfJoinMeetingIds(String userId) {
//        return meetingappointMapper.wxFindAllOneselfJoinMeetingIds(userId);
//    }
//
//    @Override
//    public List<String> wxFindAllOneselfReserveMeetingIds(String userId) {
//        return meetingappointMapper.wxFindAllOneselfReserveMeetingIds(userId);
//    }
//
//
//    @Override
//    public ResultBean updateAuditMeeting(User user, String meetingOrderId, Integer meetingStatus, String auditRemark) {
//        MeetingAppoint meetingOrder = meetingappointMapper.getByIdNotDel(meetingOrderId);
//        if (meetingOrder == null) {
//            throw new OtherException("预约记录不存在");
//        }
//        Boardroom orderBoardroom = boardroomMapper.selectByPrimaryKey(meetingOrder.getBoardroomId());
//        MeetingAppoint meetingAppoint = meetingOrderService.queryById(meetingOrderId);
//
//        if (meetingStatus.equals(MeetingStatus.notStarted.getValue()) && meetingOrder.getCloseTime().compareTo(new Date()) < 0) {
//            throw new OtherException("会议时间已过期,请点击拒绝按钮");
//        }
////        if (!meetingOrder.getAuditStatus().equals(MeetingAuditEnumStatus.auditing.getValue())) {
////            throw new OtherException("请勿重复审核");
////        }
//        //获取审核信息
//        MeetingAuditRecord meetingAuditRecord = new MeetingAuditRecord();
//        meetingAuditRecord.setMeetingId(meetingAppoint.getMeetingId());
//        meetingAuditRecord.setUserId(user.getPkid());
//        meetingAuditRecord.setStatus(MeetingAuditStatus.wait.getValue());
//        meetingAuditRecord = meetingAuditRecordService.queryOne(meetingAuditRecord);
//        if(ObjectUtil.isNotNull(meetingAuditRecord)){
//            //设置审核信息
//            //meetingAuditRecord.setMeetingAppoint(meetingAppoint);
//            meetingAuditRecord.setStatus(meetingStatus);
//            meetingAuditRecord.setRemark(auditRemark);
//            meetingAuditRecord.setUpdateTime(new Date());
//            meetingAuditRecord.setAuditNickname(user.getNickname());
//            // 更新审核状态 新逻辑
//            meetingAuditRecordService.updateMeetingAudit(meetingAuditRecord);
//        }
//
//        meetingOrder.setAuditRemark(auditRemark);
//        meetingOrder.setAuditTime(new Date());
//        meetingOrder.setAuditStatus(meetingStatus);
//        if (ObjectUtil.equal(meetingStatus, MeetingAuditEnumStatus.pass.getValue())) {
//            meetingOrder.setStatus(MeetingAppointStatus.pass.getValue());
//        } else if (ObjectUtil.equal(meetingStatus, MeetingAuditEnumStatus.notPass.getValue())) {
//            meetingOrder.setStatus(MeetingAppointStatus.notPass.getValue());
//        }
//
//        meetingOrder.setAuditUserId(user.getPkid());
//        meetingappointMapper.updateByPrimaryKeySelective(meetingOrder);
//
//        //更新会议状态
//        Meeting meeting = meetingService.queryById(meetingOrder.getMeetingId());
//
//        if(meeting != null){
//            if (meetingStatus.equals(MeetingAuditEnumStatus.pass.getValue())) {
//                meeting.setStatus(MeetingStatus.notStarted.getValue());
//            } else if (meetingStatus.equals(MeetingAuditEnumStatus.notPass.getValue())) {
//                meeting.setStatus(MeetingStatus.SHJJ.getValue());
//            }
//            meetingMapper.updateByPrimaryKeySelective(meeting);
//        }
//
//
//        //  拒绝取消其他会议
//        /*if (!org.apache.commons.collections4.CollectionUtils.isEmpty(meetingList)) {
//            meetingList.forEach(meeting ->
//            {
//                Integer[] meetStatus = new Integer[]{MeetingStatus.SHZ.getValue()};
//                List<Meeting> meetings = meetingService.lookBoardroomMeetingIsConflict(meeting.getOpenTime(), meeting.getCloseTime(), meeting.getRoomNo(), meetStatus, meeting.getPkid());
//                if (!org.apache.commons.collections4.CollectionUtils.isEmpty(meetings)) {
//                    meetings.forEach(meet ->
//                    {
//                        Meeting mt = new Meeting();
//                        mt.setPkid(meet.getPkid());
//                        mt.setFillTime(new Date());
//                        mt.setStatus(MeetingStatus.SHJJ.getValue());
//                        meetingService.updateSelective(mt);
//
//
//                        MeetingAppoint meetOrder = queryOne(new MeetingAppoint().setMeetingId(meet.getPkid()));
//                        meetOrder.setAuditStatus(MeetingStatus.SHJJ.getValue());
//                        meetOrder.setAuditTime(new Date());
//                        meetingappointMapper.updateByPrimaryKeySelective(meetOrder);
//
//                    });
//                }
//            });
//        }*/
//
//        return new ResultBean();
//    }
//
//    @Override
//    public ResultBean updateCancel(User user, String meetingOrderId) {
//        Example example = new Example(MeetingAppoint.class);
//        example.and().andEqualTo("isDel", SysConst.NO_IS_DEL).andEqualTo("pkid", meetingOrderId);
//        MeetingAppoint meetingOrder = meetingappointMapper.selectOneByExample(example);
//        if (meetingOrder != null) {
//            Boardroom boardroom = boardroomMapper.selectByPrimaryKey(meetingOrder.getBoardroomId());
//            //会议预约表实体类
//            Example meetingExample = new Example(Meeting.class);
//            meetingExample.or().andEqualTo("deleted", SysConst.NO_IS_DEL).andEqualTo("pkid", meetingOrder.getMeetingId());
//            Example.Criteria criteria = meetingExample.createCriteria();
//            meetingExample.and(criteria.andEqualTo("meetingStatus", MeetingStatus.notStarted.getValue()).orEqualTo("meetingStatus", MeetingStatus.SHZ.getValue()));
//            List<Meeting> meetingList = meetingMapper.selectByExample(meetingExample);
//            if (meetingList.isEmpty()) {
//                throw new OtherException("会议状态已改变，请重新加载");
//            }
//            //目前一对一只拿第一个
//            Meeting meeting = meetingList.get(0);
//            //判断是否可以取消
//            if (!((meeting.getCreator().equals(user.getPkid()) || meetingOrder.getInitiatorUserId().equals(user.getPkid())) && (meeting.getStatus().equals(MeetingStatus.notStarted.getValue()) || meeting.getStatus().equals(MeetingStatus.SHZ.getValue())))) {
//                throw new OtherException("没有取消权限");
//            }
//            Integer oldMeetingStatus = meeting.getStatus();
//            meeting.setStatus(MeetingStatus.canceled.getValue());
//            meetingMapper.updateByPrimaryKeySelective(meeting);
//            jobService.delMeetingStaticJob(meeting.getPkid());
//
//            //发送通知
//            List<String> userIds = topicUserMapper.getMeetingUserIds(meeting.getPkid());
//            if (oldMeetingStatus.equals(MeetingStatus.SHZ.getValue())) {
////				noticeService.addSendMeetingCancelMsg(meeting, Arrays.asList(meetingOrder.getInitiator(), meeting.getCreator()));
//            } else if (oldMeetingStatus.equals(MeetingStatus.notStarted.getValue())) {
//                userIds.add(meetingOrder.getInitiatorUserId());
//                userIds.add(meeting.getCreator());
//
//                //推送socket设备端会议
//                //webSocketService.sendWebscoketClient(MeetingOperationWarEnum.WECHAT, boardroom.getRoomNo(), ReturnSocketTypeEnum.CANCEL_MEETING);
//            }
//
//
//            return new ResultBean();
//        } else {
//            throw new OtherException("会议不存在");
//        }
//    }
//
//    @Override
//    public List<String> getAuditConferenceUserIds() {
//        // 根据会议人员权限标识查询权限数据
//        Permission permission = permissionService.queryOne(new Permission() {{
//            setIdentity(ConstKit.CONFERENCE_COORDINATOR);
//        }});
//        // 根据权限id查询对应的角色表数据信息
//        List<RolePermissRel> rolePermissRels = rolePermissRelService.queryListByWhere(new RolePermissRel() {{
//            setPermissId(permission.getPkid());
//        }});
//        // 角色id集合
//        List<String> roleIds = rolePermissRels.stream().map(RolePermissRel::getRoleId).collect(Collectors.toList());
//        // 根据角色id集合查询对应的人员id集合数据
//        List<RoleUser> roleUserList = roleUserService.findRoleUserListByRoleIds(roleIds);
//        // 人员id集合
//        List<String> userIds = roleUserList.stream().map(RoleUser::getUserId).collect(Collectors.toList());
//        // 返回数据
//        return userIds;
//    }
//
//
//    @Override
//    public MeetingAppoint getMeetingAppointByMeetingId(String meetingId) {
//
//        MeetingAppoint meetingAppoint = new MeetingAppoint();
//        meetingAppoint.setMeetingId(meetingId);
//        return super.queryOne(meetingAppoint);
//    }
//}
