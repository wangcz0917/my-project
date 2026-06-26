package com.deskmedia.api.navigation;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.notice.service.NoticeService;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.RolePermissRelService;
import com.deskmedia.business.user.service.UserDepartmentRelService;
import com.deskmedia.business.workflow.dto.TblWorkflowManageDTO;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.dto.NavigationImportMeetingDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FormatUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;


/**
 * Created with IntelliJ IDEA.
 * Description: 向导会议API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation/meeting")
public class NavigationMeetingApi extends BaseApi {

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ExtendFieldGroupService extendFieldGroupService;
    @Autowired
    private ExtendFieldGroupRelationService extendFieldGroupRelationService;
    @Autowired
    private ExtendFieldPropertyService extendFieldPropertyService;

    @Autowired
    private RoomMeetingService roomMeetingService;


    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblWorkflowApprovalService tblWorkflowApprovalService;
    @Autowired
    private NoticeService noticeService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private UserDepartmentRelService userDepartmentRelService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private MeetingDatumService meetingDatumService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    public String uploadUrl;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;

    /**
     * Created with IntelliJ IDEA.
     * Description: 指定会议信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/info")
    public ResultBean info(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        String meetingId = params.getString("meetingId");
        boolean isCopy = params.getBoolean("isCopy") != null && params.getBoolean("isCopy");

        Meeting meetingInfo = meetingService.getById(meetingId);


        //如果上次操作的会议为空则获取默认会议模板对应的会议
        if (meetingInfo == null) {

            MeetingTemplate meetingTemplate = meetingTemplateService.getOne(new LambdaQueryWrapperX<MeetingTemplate>()
                    .eq(MeetingTemplate::getIsDefault, true));

            meetingInfo = meetingService.getById(meetingTemplate.getRelMeetingId());
        }


        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meetingInfo.getPkid())).orElseGet(MeetingDetail::new);


        JSONObject meetingJson = new JSONObject();

        if (meetingInfo != null) {

            Date opent = meetingInfo.getOpenTime();
            Date colest = meetingInfo.getCloseTime();

            if (!isCopy && !meetingInfo.getType().equals(ConstKit.DEFAULT_TYPE_TWO)) {

                meetingJson.put("newMeetingId", meetingInfo.getPkid());
                meetingJson.put("meetingName", meetingInfo.getMeetingName());

            } else {

                opent = new Date();

                Calendar instance = Calendar.getInstance();
                instance.add(Calendar.HOUR, 2);
                colest = instance.getTime();
                meetingJson.put("templateMeetingId", meetingInfo.getPkid());
            }

            if (isCopy) {
                meetingJson.put("meetingName", meetingInfo.getMeetingName() + "-复制");
            }

            // 会议安排
            meetingJson.put("meetingSchedule", meetingInfo.getMeetingSchedule());
            meetingJson.put("openTime", DateUtil.format(opent, ConstKit.DEFAULT_DATE_FORMAT));
            meetingJson.put("closeTime", colest == null ? null : DateUtil.format(colest, ConstKit.DEFAULT_DATE_FORMAT));
            meetingJson.put("navigationId", meetingInfo.getNavigationId());
            meetingJson.put("encryptLevel", FormatUtils.formatEncryptLevel(meetingInfo.getEncryptLevel()));
            meetingJson.put("introduction", meetingInfo.getIntroduction());
            // 大屏欢迎词，用于预开始会议大屏显示的内容
            meetingJson.put("bigScreenWelcome", meetingDetail.getBigScreenWelcome());
            // 参会人员，手动输入的人员数据
            meetingJson.put("participants", meetingInfo.getParticipants());
            meetingJson.put("publicNodeIds", meetingDetail.getPublicNodeIds());
            meetingJson.put("remindTypes", NotificationMethod.getSplit(Optional.ofNullable(meetingInfo.getRemindType()).orElse(0)));

            User originatorUser = Optional.ofNullable(userService.getById(meetingInfo.getOriginator())).orElseGet(User::new);

            //会议发起人id
            meetingJson.put("originatorId", originatorUser.getPkid());
            //会议发起人昵称
            meetingJson.put("originatorName", originatorUser.getNickname());

            //  获取会议预约开关
            Boolean appointSwitch = boardroom.getCanAudit();
            //获取当前预约开关
            meetingJson.put("appointSwitch", appointSwitch);

            //获取当前鸿蒙配置
            meetingJson.put("hemSettingFlag", meetingDetail.getHemSettingFlag());
            //获取当前参会密码
            meetingJson.put("meetingPassword", meetingInfo.getMeetingPassword());
            meetingJson.put("projectionScreenCode", meetingDetail.getProjectionScreenCode());
            meetingJson.put("meetingTemplateId", meetingInfo.getMeetingTemplateId());
        }

        return new ResultBean(meetingJson);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 完成向导
     *
     * @return 会议类型
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/completeMeeting")
    public ResultBean completeMeeting(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");

        //会议ID不能为空
        if (meetingId == null) {
            throw new OtherException("更新会议信息失败");
        }


        Meeting meeting = meetingService.completeMeeting(meetingId, currSysUser().getPkid());
        return new ResultBean(meeting);
    }

    /**
     * 展示会议关联流程，不包括审批
     *
     * @param params
     * @return
     */
    @PostMapping("/getMeetingWorkflowAll")
    public ResultBean getMeetingWorkflowAll(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        JSONObject jsonObject = new JSONObject();
        List<TblWorkflowManageDTO> tblWorkflowManages = new ArrayList<>();
//        TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                .relationType(WorkflowRelationTypeEnum.MEETING_ID.getValue())
//                .relationId(meetingId)
//                .build();
        List<TblWorkflowRelation> tblWorkflowRelations = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                .eq(TblWorkflowRelation::getRelationType, WorkflowRelationTypeEnum.MEETING_ID.getValue())
                .eq(TblWorkflowRelation::getRelationId, meetingId));
        for (TblWorkflowRelation relation : tblWorkflowRelations) {
            TblWorkflowManageDTO tblWorkflowManage = (TblWorkflowManageDTO) tblWorkflowManageService.getById(relation.getWorkflowId());
//            TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                    .workflowId(relation.getWorkflowId())
//                    .build();
            List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.list(new LambdaQueryWrapperX<TblWorkflowNode>()
                    .eq(TblWorkflowNode::getWorkflowId, relation.getWorkflowId()));
            tblWorkflowManage.setTblWorkflowNodeList(workflowNodes);
            tblWorkflowManages.add(tblWorkflowManage);
        }
        jsonObject.put("TblWorkflowManageList", tblWorkflowManages);
        return new ResultBean(jsonObject);
    }


    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/createMeetingTopicWorkflow")
    public ResultBean createMeetingTopicWorkflow(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        createTopicFlow(meetingId);
        return new ResultBean();
    }


    private void createTopicFlow(String meetingId) {
        Meeting templateMeeting = meetingService.getById(meetingId);
//        TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                .relationType(WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue())
//                .relationId(templateMeeting.getMeetingTemplateId())
//                .build();
        List<TblWorkflowRelation> list = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                .eq(TblWorkflowRelation::getRelationType, WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue())
                .eq(TblWorkflowRelation::getRelationId, templateMeeting.getMeetingTemplateId()));
        if (CollectionUtil.isNotEmpty(list)) {
            String workflowId = null;
            for (TblWorkflowRelation relation : list) {
                TblWorkflowManage tblWorkflowManage = tblWorkflowManageService.getById(relation.getWorkflowId());
                if (tblWorkflowManage.getWorkflowType().equals(WorkflowTypeEnum.TASK_PROCESS.getValue())) {
//                    MeetingTopic meetingTopic = new MeetingTopic();
//                    meetingTopic.setMeetingId(meetingId);
                    List<MeetingTopic> topicList = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                            .eq(MeetingTopic::getMeetingId, meetingId));
                    for (MeetingTopic topic : topicList) {
//                        TblWorkflowRelation workflowRelation = TblWorkflowRelation.builder()
//                                .relationId(topic.getPkid())
//                                .relationType(WorkflowRelationTypeEnum.TOPIC_ID.getValue())
//                                .build();
                        List<TblWorkflowRelation> relations = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                                .eq(TblWorkflowRelation::getRelationId, topic.getPkid())
                                .eq(TblWorkflowRelation::getRelationType, WorkflowRelationTypeEnum.TOPIC_ID.getValue()));
                        if (CollectionUtil.isNotEmpty(relations)) {
                            workflowId = relations.get(0).getWorkflowId();
                            break;
                        }
                    }
                    if (workflowId == null) {
//                        TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                                .workflowId(tblWorkflowManage.getPkid())
//                                .build();
                        List<TblWorkflowNode> workflowNodes = tblWorkflowNodeService.list(new LambdaQueryWrapperX<TblWorkflowNode>()
                                .eq(TblWorkflowNode::getWorkflowId, tblWorkflowManage.getPkid()));
                        tblWorkflowManage.setPkid(null);
                        tblWorkflowManage.setCreateTime(null);
                        tblWorkflowManage.setUpdateTime(null);
                        tblWorkflowManage.setIsWorkflowTemplate(false);
                        workflowId = tblWorkflowManageService.insertAllWorkflowRelation(tblWorkflowManage, workflowNodes);
                    }
                    for (MeetingTopic topic : topicList) {
//                        TblWorkflowRelation realRelation = TblWorkflowRelation.builder()
//                                .relationId(topic.getPkid())
//                                .relationType(WorkflowRelationTypeEnum.TOPIC_ID.getValue())
//                                .build();
                        tblWorkflowRelationService.remove(new LambdaQueryWrapperX<TblWorkflowRelation>()
                                .eq(TblWorkflowRelation::getRelationId, topic.getPkid())
                                .eq(TblWorkflowRelation::getRelationType, WorkflowRelationTypeEnum.TOPIC_ID.getValue()));
                        TblWorkflowRelation workflowRelation = TblWorkflowRelation.builder()
                                .workflowId(workflowId)
                                .relationId(topic.getPkid())
                                .relationType(WorkflowRelationTypeEnum.TOPIC_ID.getValue())
                                .build();
                        tblWorkflowRelationService.save(workflowRelation);
                    }
                }
            }
        }
    }


    /**
     * 下载面部识别照导入模板
     */
    @RequestMapping("meetingImport/template")
    public void downloadMeetingImportTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {

        final File faceZipFile = FileUtil.file(uploadRoot.concat(FilePathEnum.meeting_import_temp_path.getValue()).concat("/会议导入模板.zip"));
        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=会议导入模板.zip");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        try (FileInputStream inputStream = new FileInputStream(faceZipFile);
             OutputStream out = response.getOutputStream()) {
            byte[] bytes = new byte[1024];
            int readLen = -1;
            while ((readLen = inputStream.read(bytes)) != -1) {
                out.write(bytes, 0, readLen);
                out.flush();
            }
        }
    }


    @PostMapping("meetingImport")
    public ResultBean meetingImport(@RequestPart(required = false, name = "file") MultipartFile multipartFile, @RequestPart(required = false, name = "meeting") NavigationImportMeetingDTO params) {

        Meeting meeting = meetingService.createMeetingByZip(multipartFile, params, checkPwdExtensionList);
        return success(meeting.getPkid());
    }
}
