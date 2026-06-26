package com.deskmedia.api.meeting;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.api.meeting.convert.MeetingConvert;
import com.deskmedia.api.meeting.vo.*;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.*;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FileSizeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

import static com.deskmedia.log.LogLevel.info;


@Slf4j
@RestController
@RequestMapping("/meeting-appoint")
public class MeetingAppointApi extends BaseApi {

    @Resource
    private BoardroomService boardroomService;
    @Resource
    private MeetingService meetingService;
    @Resource
    private RoomMeetingService roomMeetingService;
    @Resource
    private MeetingTemplateService meetingTemplateService;
    @Resource
    private ExtendFieldGroupRelationService extendFieldGroupRelationService;
    @Resource
    private ExtendFieldPropertyService extendFieldPropertyService;
    @Resource
    private MeetingDetailService meetingDetailService;
    @Resource
    private MeetingTemplateExtendRelationService meetingTemplateExtendRelationService;
    @Resource
    private ExtendFieldGroupService extendFieldGroupService;
    @Resource
    private MeetingUserService meetingUserService;
    @Resource
    private UserService userService;
    @Resource
    private MeetingTopicService meetingTopicService;
    @Resource
    private MeetingNavigationStepService meetingNavigationStepService;
    @Resource
    private TaskTopicService taskTopicService;
    @Resource
    private ParamConfigBusinessService paramConfigBusinessService;
    @Resource
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Resource
    private MeetingDatumService meetingDatumService;
    @Resource
    private DatumService datumService;
    @Resource
    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Value("${upload.root}")
    private String uploadRoot;

    @PostMapping("boardroom/page")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean page(@RequestBody @Valid AppointBoardroomPageReqVO boardroomReqVO) {
        // VO转成DTO
        BoardroomDTO boardroomDTO = MeetingConvert.INSTANCE.convertBoardroomDTO(boardroomReqVO);
        boardroomDTO.getMeetingDTO().setType(MeetingTypeEnum.ORDINARY.getValue());

        IPage<Boardroom> page = boardroomService.findPage(boardroomDTO);
        return new ResultBean(MeetingConvert.INSTANCE.convertBoardroomPage(page));
    }

    @PostMapping("/meeting-list")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean meetingList(@RequestBody @Valid AppointMeetingsReqVO appointMeetingsReqVO) {
        MeetingDTO meetingDTO = MeetingConvert.INSTANCE.convertMeetingDTO(appointMeetingsReqVO);
        meetingDTO.setType(MeetingTypeEnum.ORDINARY.getValue());

        List<Meeting> meetings = meetingService.findMeetingListByMeetingDTO(meetingDTO);
        List<String> meetingIds = meetings.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取每个会议所在的会议室
        Map<String, Set<String>> meetingRoomNosMap = roomMeetingService.findRoomMeetingListByMeetingIds(meetingIds).stream().collect(Collectors.groupingBy(RoomMeeting::getMeetingId, Collectors.mapping(RoomMeeting::getRoomNo, Collectors.toSet())));
        //隐藏保密会议名
        meetingService.shadowSecrecyMeetingName(meetings);
        return new ResultBean(MeetingConvert.INSTANCE.covertMeetingReqsList(meetings, meetingRoomNosMap));

    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议全部模板
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("meeting-template/list")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean meetingTemplateList() {
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        MeetingTemplateDTO meetingTemplateDTO = MeetingTemplateDTO.builder().tenantId(contextTenant.getPkid()).build();
        List<MeetingTemplate> meetingTemplateList = meetingTemplateService.findMeetingTemplateListByDTO(meetingTemplateDTO);
        return new ResultBean(MeetingConvert.INSTANCE.convertMeetingTemplatesRespList(meetingTemplateList));

    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 指定会议信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("navigation/meeting-info")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean navigationMeetingInfo(@RequestBody @Valid AppointNavigationMeetingInfoReqVO navigationMeetingInfoReqVO) {
        if (!meetingService.validateUserMeetingOperationPermission(Collections.singleton(navigationMeetingInfoReqVO.getMeetingId()))) {
            return error("您没有权限");
        }
        Meeting meetingInfo = meetingService.getNavigationMeetingInfo(navigationMeetingInfoReqVO.getMeetingId(), navigationMeetingInfoReqVO.getIsCopy());
        return new ResultBean(MeetingConvert.INSTANCE.convertNavigationMeetingInfoRespVO(meetingInfo, meetingInfo.getMeetingDetail()));
    }

    @Log(title = "向导添加会议", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingServiceImpl.saveCopyMeetingLog")
    @PostMapping("/meeting-copy")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    @Transactional(rollbackFor = Exception.class)
    public ResultBean copy(@RequestBody @Valid AppointMeetingCopyReqVO appointMeetingCopyReqVO) {


        //当前用户信息
        User user = SystemContextHelper.getContextUser();
        Meeting meeting;
        //更新会议
        if (BaseEntity.validPrimaryKey(appointMeetingCopyReqVO.getPkid())) {

            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(appointMeetingCopyReqVO.getPkid()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }

            meeting = meetingService.getById(appointMeetingCopyReqVO.getPkid());
            MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);
            BeanUtil.copyProperties(appointMeetingCopyReqVO, meeting);
            BeanUtil.copyProperties(appointMeetingCopyReqVO.getMeetingDetail(), meetingDetail);
            meeting.setMeetingDetail(meetingDetail);
            //更新向导会议
            meetingService.updateNavigationMeeting(meeting);

        }
        //创建会议
        else {
            //获取模板会议信息
            Meeting templateMeeting = meetingService.getById(appointMeetingCopyReqVO.getTemplateMeetingId());
            if (templateMeeting == null) {
                return error("未获取到模板会议信息，请刷新后重试");
            }


            MeetingCopyDTO meetingCopyDTO = MeetingConvert.INSTANCE.convertMeetingCopyDTO(appointMeetingCopyReqVO);

            boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
            //如果系统等级开关为开启状态，则会议默认开启资料查看权限
            if(systemLevelSwitch){
                Map<MeetingParamConfig, Object> meetingParamConfigMap = new HashMap<>();
                meetingParamConfigMap.put(MeetingParamConfig.ENABLE_FILE_AUTHORITY, 1);
                meetingCopyDTO.setMeetingParamConfigMap(meetingParamConfigMap);
            }

            meetingCopyDTO.setCheckMdmConfig(true);
            meeting = meetingService.copyMeetingInfo(meetingCopyDTO, uploadRoot + FilePathEnum.cut_img_path.getValue(), uploadRoot + FilePathEnum.layout_template_path.getValue(), user);

        }

        //拓展字段-会议
        {
            //1获取输入的拓展属性及值
            List<ExtendFieldProperty.ExtendPropertyInfo> propertyValues = Optional.ofNullable(appointMeetingCopyReqVO.getExtendPropertyInfos())
                    .orElseGet(ArrayList::new)
                    .stream()
                    .map(source -> {
                        ExtendFieldProperty.ExtendPropertyInfo target = new ExtendFieldProperty.ExtendPropertyInfo();
                        BeanUtil.copyProperties(source, target);
                        // 如果有其他字段需要映射，在这里补充逻辑
                        return target;
                    })
                    .collect(Collectors.toList());
            //2保存议题拓展字段分组关联
            extendFieldGroupRelationService.saveMeetingExtendFieldGroupRelation(meeting);
            //3保存拓展属性及值
            extendFieldPropertyService.saveExtendFieldValue(meeting.getPkid(), propertyValues);
        }

        //建立会议室会议关联
        roomMeetingService.saveRoomMeeting(meeting.getPkid(), appointMeetingCopyReqVO.getMainRoomNo(), appointMeetingCopyReqVO.getBranchRoomNos());

        return new ResultBean(meeting);
    }

//    @Log(title = "获取会议拓展属性", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/meetingProperties")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean meetingProperties(@RequestBody JSONObject params) {

        String meetingTemplateId = params.getString("meetingTemplateId");

        String meetingId = params.getString("meetingId");


        //会议所有使用的字段分组是由会议模板决定，所以会议模板id不能为空
        if (BaseEntity.invalidPrimaryKey(meetingTemplateId)) {
            return error("请输入会议模板");
        }

        //如果会议id存在则查询会议
        Meeting meeting = BaseEntity.validPrimaryKey(meetingId) ? meetingService.getById(meetingId) : null;

        //添加会议，返回会议模板所使用会议类型分组下的属性列表
        ExtendFieldGroup meetingExtendGroup = null;
        if (meeting == null) {
            meetingExtendGroup = meetingTemplateExtendRelationService.findExtendFieldGroupByMeetingTemplateIdAndUseType(meetingTemplateId, ExtendFieldUseType.meeting);
        }
        //修改会议，返回会议所使用会议类型分组下的属性列表
        else {
            meetingExtendGroup = extendFieldGroupService.findExtendFieldGroupByRelationId(meeting.getPkid());
        }

        List<ExtendFieldProperty> propertyList = null;
        if (meetingExtendGroup != null) {
            //获取会议拓展字段及属性
            propertyList = extendFieldPropertyService.findPropertiesByGroupIdAndRelationIdAndBusinessId(meetingExtendGroup.getPkid(), meetingId);
        } else {
            propertyList = new ArrayList<>();
        }

        return new ResultBean(propertyList);
    }

    @PostMapping("meeting-user-list")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean meetingUserList(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        if (!meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId))) {
            return error("您没有权限");
        }

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("meetingId", meetingId);
        List<MeetingUser> meetingUserList = meetingUserService.findListByParams(queryParams);

        //获取用户信息
        Map<String, User> userMap = userService.getMapByIds(meetingUserList.parallelStream().map(MeetingUser::getUserId).collect(Collectors.toSet()));
        //设置会议参与人员的用户信息
        meetingUserList.removeIf(meetingUser -> userMap.get(meetingUser.getUserId()) == null);
        meetingUserList.forEach(meetingUser -> meetingUser.setUser(userMap.get(meetingUser.getUserId())));

        //转为响应结构
        List<JSONObject> meetingUserJsonList = new ArrayList<>();
        for (MeetingUser meetingUser : meetingUserList) {
            User user = meetingUser.getUser();
            JSONObject meetingUserJson = new JSONObject();
            meetingUserJson.put("pkid", user.getPkid());
            meetingUserJson.put("nickname", user.getNickname());
            meetingUserJson.put("sort", user.getSort());
            meetingUserJsonList.add(meetingUserJson);
        }

        meetingUserJsonList.sort(Comparator.comparing((JSONObject e) -> Optional.ofNullable(e.getString("sort")).orElse(User.DEFAULT_SORT)).thenComparing(e -> e.getString("pkid")));
        return new ResultBean(meetingUserJsonList);
    }

    @Log(title = "获取用户选择器列表", event = LogEvent.search, module = MenuEnum.USER_MANAGE)
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    @PostMapping("selector-users")
    public ResultBean selectorUsers(@RequestBody @Valid AppointSelectorUsersReqVO appointSelectorUsersReqVO) {
        SelectorUsersDTO selectorUsersDTO = MeetingConvert.INSTANCE.convertSelectorUsersDTO(appointSelectorUsersReqVO);
        IPage<User> userIPage = userService.getSelectorUsers(selectorUsersDTO);
        return new ResultBean(MeetingConvert.INSTANCE.convertSelectorUserPage(userIPage));
    }

    @Log(title = "向导添加会议参会人员", event = LogEvent.add, module = MenuEnum.SYSTEM_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingTopicServiceImpl.meetingUserSaveLog")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    @PostMapping("/meeting-user/save")
    public ResultBean meetingUserSave(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        String userIds = params.getString("userIds");
        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }
        if (!meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId))) {
            return error("您没有权限");
        }

        meetingUserService.addNavigationMeetingRelatedUser(meetingId, userIds);
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议下全部议题
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    @PostMapping("/topic-list")
    public ResultBean topicList(@RequestBody AppointTopicListReqVO appointTopicListReqVO) {
        if (!meetingService.validateUserMeetingOperationPermission(Collections.singleton(appointTopicListReqVO.getMeetingId()))) {
            return error("您没有权限");
        }
        MeetingTopicDTO meetingTopicDTO = MeetingConvert.INSTANCE.convertTopicDTO(appointTopicListReqVO);
        List<MeetingTopic> meetingTopicList = meetingTopicService.findMeetingTopicByParams(meetingTopicDTO);
        User user = SystemContextHelper.getContextUser();
        meetingTopicList.forEach(meetingTopic -> meetingTopic.setCreatorName(user.getNickname()));
        return new ResultBean(MeetingConvert.INSTANCE.convertTopicList(meetingTopicList));
    }

    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    @PostMapping("/topic-properties")
    public ResultBean topicProperties(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        String topicId = params.getString("topicId");

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return error("请输入议题所属会议id");
        }

        Meeting meeting = meetingService.getById(meetingId);
        if (meeting == null) {
            return error("未获取到议题所属的会议信息");
        }


        //如果议题id存在则查询议题
        MeetingTopic meetingTopic = BaseEntity.validPrimaryKey(topicId) ? meetingTopicService.getById(topicId) : null;

        //添加议题，返回会议模板所使用议题类型分组下的属性列表
        ExtendFieldGroup topicExtendGroup = null;
        if (meetingTopic == null) {
            topicExtendGroup = meetingTemplateExtendRelationService.findExtendFieldGroupByMeetingTemplateIdAndUseType(meeting.getMeetingTemplateId(), ExtendFieldUseType.topic);
        }
        //修改议题，返回议题所使用议题类型分组下的属性列表
        else {
            topicExtendGroup = extendFieldGroupService.findExtendFieldGroupByRelationId(meetingTopic.getPkid());
        }

        List<ExtendFieldProperty> propertyList = null;
        if (topicExtendGroup != null) {
            //获取议题拓展字段及属性
            propertyList = extendFieldPropertyService.findPropertiesByGroupIdAndRelationIdAndBusinessId(topicExtendGroup.getPkid(), Optional.ofNullable(meetingTopic).map(BaseEntity::getPkid).orElse(null));
        } else {
            propertyList = new ArrayList<>();
        }
        return new ResultBean(propertyList);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导添加议题
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    //@Log(title = "会议向导添加议题", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    @PostMapping(value = "/topic-save")
    public ResultBean topicSave(HttpServletRequest request, @RequestBody @Valid AppointTopicSaveReqVO appointTopicSaveReqVO) {
        if (BaseEntity.validPrimaryKey(appointTopicSaveReqVO.getPkid())) {
            // 修改议题，判断是否有当前议题的操作权限
            Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(appointTopicSaveReqVO.getPkid()));
            if (!topicPermission) {
                return error("您没有权限");
            }
        } else {
            // 如果添加议题判断当前用户是否有会议操作权限
            Boolean meetingPermission = meetingService.validateUserMeetingOperationPermission(Collections.singleton(appointTopicSaveReqVO.getMeetingId()));
            if (!meetingPermission) {
                return error("您没有权限");
            }
        }
        MeetingTopicDTO meetingTopicDTO = MeetingConvert.INSTANCE.convertTopicDTO(appointTopicSaveReqVO);
        meetingTopicService.mergeTopicAndTpvalue(request, meetingTopicDTO);
        return new ResultBean();
    }

    /**
     * Description: 拖动后修改sort
     *
     * @Author Lidx -> 2018/12/5 11:37
     * @Return ResultBean
     */
    @PostMapping("topic/update-sort")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean topicUpdateSort(@RequestBody @Valid AppointTopicSortReqVO appointTopicSortReqVO) {
        if (!meetingTopicService.validateUserTopicOperationPermission(new HashSet<>(appointTopicSortReqVO.getTopicIds()))) {
            return error("您没有权限");
        }
        meetingTopicService.updateSortList(appointTopicSortReqVO.getTopicIds(), appointTopicSortReqVO.getPageNo(), appointTopicSortReqVO.getPageSize());
        return new ResultBean("修改成功");
    }

    /**
     * 实时同步会议步骤
     *
     * @param param
     * @return
     */
    @PostMapping("/sync-navigation-step")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean syncNavigationStep(@RequestBody JSONObject param) {
        if (param.get("meetingId") == null) {
            throw new OtherException("会议编号不能为空");
        }
        if (param.get("navigationId") == null) {
            throw new OtherException("会议向导编号不能为空");
        }
        if (param.get("itemId") == null) {
            throw new OtherException("会议向导选项编号不能为空");
        }
        meetingNavigationStepService.megerMeetingNavpst(param.getString("meetingId"), param.getString("navigationId"), param.getInteger("itemId"));

        return new ResultBean(info);
    }

    @PostMapping("/find-navigation-item")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean findNavigationItem(@RequestBody JSONObject param) {
        String navigationItemId = null;
        MeetingNavigationStep meetingNavigationStep = meetingNavigationStepService.findNavigationItemIdPstBymeetingId(param.getString("meetingId"));
        if (meetingNavigationStep != null) {
            navigationItemId = meetingNavigationStep.getNavigationItemId();
        }
        return new ResultBean(navigationItemId);
    }

    @RequestMapping("task-topic-list")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean taskTopicList(@RequestBody JSONObject params) {

        Integer pageNo = params.getIntValue("pageNo");
        Integer pageSize = params.getIntValue("pageSize");

        String meetingId = params.getString("meetingId");

        //当前登录人员id
        String currUserId = currSysUser().getPkid();

        params.put("userId", currUserId);

        JSONObject taskTopics = taskTopicService.getAdoptTaskTopicListUserId(pageNo, pageSize, params);

        return new ResultBean(taskTopics);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导删除议题
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "会议向导删除议题", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingTopicServiceImpl.delMeetingTopicLog")
    @PostMapping("/topic-del")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean topicDel(@RequestBody @Valid AppointTopicDelReqVO appointTopicDelReqVO) {
        Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(appointTopicDelReqVO.getTopicIds());
        if (!topicPermission) {
            return error("您没有权限");
        }
        meetingTopicService.deleteByIds(appointTopicDelReqVO.getTopicIds());
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导议题信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/topic-info/{id}")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean topicInfo(@PathVariable String id) {
        if (!meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(id))) {
            return error("您没有权限");
        }

        //获取会议议题信息
        MeetingTopic meetingTopic = meetingTopicService.getById(id);

        if (meetingTopic == null) {
            throw new OtherException("未获取到议题信息");
        }

        return new ResultBean(MeetingConvert.INSTANCE.convertTopicInfo(meetingTopic));
    }

    /**
     * 获取会议详情
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/1 13:56
     */
    @PostMapping("/audit/detail")
    public ResultBean auditDetail(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        if (meetingId == null) {
            return error("会议id不能为空");
        }

        User currUser = currSysUser();
        boolean isPower = params.getBoolean("isPower") != null && params.getBoolean("isPower");

        Meeting meeting = meetingService.getById(meetingId);

        if (meeting == null) {
            return error("未获取到会议信息");
        }
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);


        Set<String> userIds = new HashSet<>();
        userIds.add(meeting.getCreator());
        userIds.add(meeting.getOriginator());
        Map<String, User> userMap = userService.listByIds(userIds).stream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));

        //转为JSON（只返回需要的字段）
        JSONObject meetingJson = new JSONObject();

        //基础的会议信息
        {
            //创建人
            User createUser = Optional.ofNullable(userMap.get(meeting.getCreator())).orElseGet(User::new);
            //发起人
            User originatorUser = Optional.ofNullable(userMap.get(meeting.getOriginator())).orElseGet(User::new);
            //会议室
            Boardroom boardroom = Optional.ofNullable(meeting.getBoardroom()).orElseGet(Boardroom::new);

            meetingJson.put("meetingName", meeting.getMeetingName());
            meetingJson.put("roomName", boardroom.getRoomName());
            meetingJson.put("originatorName", originatorUser.getNickname());
            meetingJson.put("createName", createUser.getNickname());
            meetingJson.put("openTime", meeting.getOpenTime());
            meetingJson.put("closeTime", meeting.getCloseTime());
            meetingJson.put("createTime", meeting.getCreateTime());
            // 实际开始会议时间
            meetingJson.put("realOpenTime", meeting.getRealOpenTime());
            // 实际结束会议时间
            meetingJson.put("realCloseTime", meeting.getRealCloseTime());
            //
            meetingJson.put("introduction", meeting.getIntroduction());
            // 大屏欢迎词，用于预开始会议大屏显示的内容
            meetingJson.put("bigScreenWelcome", meetingDetail.getBigScreenWelcome());
            // 会议安排
            meetingJson.put("meetingSchedule", meeting.getMeetingSchedule());
            meetingJson.put("meetingPassword", meeting.getMeetingPassword());
            meetingJson.put("encryptLevel", meeting.getEncryptLevel());
            ParamConfigBusiness paramConfigBusiness = paramConfigBusinessService.findOne(boardroom.getPkid(), ConstKit.PROJECTION_SCREEN);
            String projectionScreenCode = "";
            if (paramConfigBusiness != null && ConstKit.DEFAULT_BOOLEAN_TYPE_TRUE.equals(paramConfigBusiness.getConfigValue())) {
                projectionScreenCode = meetingDetail.getProjectionScreenCode();
            }

            meetingJson.put("projectionScreenCode", projectionScreenCode);
            meetingJson.put("originator", meeting.getOriginator());
            meetingJson.put("creator", meeting.getCreator());

        }


        //获取会议预约记录
        return new ResultBean(meetingJson);
    }

    @PostMapping("/datum/catalogue-list")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean catalogueList(@RequestBody @Valid AppointDatumCatalogueListReqVO appointDatumCatalogueListReqVO) {
        if (!meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(appointDatumCatalogueListReqVO.getTopicId()))) {
            return error("您没有权限");
        }
        MeetingDatumCatalogueDTO meetingDatumCatalogueDTO = MeetingConvert.INSTANCE.convertDatumCatalogueDTO(appointDatumCatalogueListReqVO);
        List<MeetingDatumCatalogue> meetingDatumCatalogueList = meetingDatumCatalogueService.findListByMeetingDatumCatalogueDTO(meetingDatumCatalogueDTO);
        return new ResultBean(MeetingConvert.INSTANCE.convertDatumCatalogueList(meetingDatumCatalogueList));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 所有会议资料
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/datum-list")
    public ResultBean datumList(@RequestBody @Valid AppointMeetingDatumListReqVO appointDatumListReqVO) {
        if (!meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(appointDatumListReqVO.getTopicId()))) {
            return error("您没有权限");
        }
        MeetingDatumDTO meetingDatumDTO = MeetingConvert.INSTANCE.convertDatumDTO(appointDatumListReqVO);
        //获取目录及子级目录
        if (StrUtil.isNotBlank(appointDatumListReqVO.getCatalogueId())) {
            Set<String> catalogueIds = meetingDatumCatalogueService.findChildList(appointDatumListReqVO.getCatalogueId(), appointDatumListReqVO.getTopicId()).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            catalogueIds.add(appointDatumListReqVO.getCatalogueId());
            meetingDatumDTO.setCatalogueIds(catalogueIds);
        }
        List<MeetingDatum> meetingDatumList = meetingDatumService.findMeetingDatumListByMeetingDatumDTO(meetingDatumDTO);
        return new ResultBean(MeetingConvert.INSTANCE.convertDatumList(meetingDatumList));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description:
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/datum-info/{id}")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean datumInfo(@PathVariable String id) {
        if (!meetingDatumService.validateUserMeetingDatumPermission(Collections.singleton(id))) {
            return error("您没有权限");
        }

        //获取资料信息
        MeetingDatum meetingDatum = meetingDatumService.getById(id);
        JSONObject info = new JSONObject();
        //转为JSON数据
        if (meetingDatum != null) {

            //获取资料库信息
            Datum datum = datumService.getById(meetingDatum.getDatumId());

            //查询资料限制访问人员
            List<MeetingDatumUserAccessLimit> accessLimitList = meetingDatumUserAccesstLimitService.lambdaQuery().eq(MeetingDatumUserAccessLimit::getMeetingDatumId, meetingDatum.getPkid()).list();
            //防止空指针
            if (datum == null) {
                datum = new Datum();
            }

            info.put("meetingDatumId", meetingDatum.getPkid());
            info.put("datumId", datum.getPkid());
            info.put("datumMemo", datum.getMemo());
            info.put("datumName", datum.getTitle());
            info.put("datumUrl", datum.getInitPath());
            info.put("meetingTopicId", meetingDatum.getTopicId());
            info.put("accessLimitList", accessLimitList);
            info.put("encryptLevel", meetingDatum.getEncryptLevel());
        }

        return new ResultBean(info);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导删除资料
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "会议向导删除资料", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/datum-del")
    @PreAuthorize("@ss.hasPermission('meeting:appointment:list')")
    public ResultBean datumDel(@RequestBody @Valid AppointMeetingDatumDelReqVO appointMeetingDatumDelReqVO) {

        if (!meetingDatumService.validateUserMeetingDatumPermission(appointMeetingDatumDelReqVO.getMeetingDatumIds())) {
            return error("您没有权限");
        }

        meetingDatumService.deleteByIds(appointMeetingDatumDelReqVO.getMeetingDatumIds());

        return new ResultBean();
    }
}
