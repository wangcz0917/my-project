package com.deskmedia.api;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.api.request.TopicListRequest;
import com.deskmedia.api.request.TopicAttendUsersRequest;
import com.deskmedia.api.request.TopicUpdateStatusRequest;
import com.deskmedia.api.response.TopicListResponse;
import com.deskmedia.api.response.TopicAttendUsersResponse;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.service.PermissionService;
import com.deskmedia.business.user.service.RolePermissRelService;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.dto.MeetingDTO;
import com.deskmedia.dto.TopicStatusUpdateControlDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.tasktopic.service.TaskTopicDetailsService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 议题模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@Slf4j
@RestController
@RequestMapping("topic")
public class TopicApi extends BaseApi {

    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private UserService userService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private ExtendFieldGroupService extendFieldGroupService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private TaskTopicDetailsService taskTopicDetailsService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private ExtendFieldPropertyService extendFieldPropertyService;
    @Autowired
    private ExtendFieldGroupRelationService extendFieldGroupRelationService;
    @Autowired
    private ExtendFieldValueService extendFieldValueService;


    @Value("${upload.root}")
    private String uploadRoot;

    /**
     * 获取用户参加的议题列表
     * @return void
     * @author chenjc
     * @date 2023/12/25 13:50
     */
    @Log(title = "获取用户参加的议题列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list")
    public ResultBean list(@RequestBody TopicListRequest request){

        ArrayList<TopicListResponse> responses = new ArrayList<>();

        if(StrUtil.isBlank(request.getMeetingId())){
            return fail("请输入会议id");
        }

        Meeting meeting = meetingService.getById(request.getMeetingId());

        if(meeting == null){
            return fail("未获取到会议信息");
        }

        //指定了用户id
        List<String> userAttendTopicIds = new ArrayList<>();
        if(BaseEntity.validPrimaryKey(request.getUserId())){
            //先获取用户参与的议题id
            userAttendTopicIds = Optional.ofNullable(topicUserService.getTopicUserList(request.getMeetingId(), request.getUserId())).orElseGet(ArrayList::new).parallelStream().map(TopicUser::getTopicId).collect(Collectors.toList());
        }

        //获取会议下所有议题列表
        List<MeetingTopic> meetingTopicList = meetingTopicService.findTopicListByMeetingIdAndTopicId(request.getMeetingId(), userAttendTopicIds);
        List<String> topicIds = meetingTopicList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());

//        Weekend<ExtendFieldGroupRelation> weekend1 = Weekend.of(ExtendFieldGroupRelation.class);
//        weekend1.weekendCriteria().andIn(ExtendFieldGroupRelation::getRelationId, topicIds);

        //获取每个议题拓展信息
        Map<String, List<ExtendFieldProperty>> topicPropertiesMap = extendFieldPropertyService.findListContainValueBusinessIds(topicIds, ExtendFieldUseType.topic);

        for (MeetingTopic meetingTopic : meetingTopicList) {
            TopicListResponse response = TopicListResponse.entityTo(meetingTopic);

            //设置每个议题的拓展信息
            List<ExtendFieldProperty> topicPropertyList = Optional.ofNullable(topicPropertiesMap.get(meetingTopic.getPkid())).orElseGet(ArrayList::new);
            List<TopicListResponse.ExtendProperty> properties = topicPropertyList.stream().map(TopicListResponse::entityTo).collect(Collectors.toList());
            response.setExtendProperties(properties);
            responses.add(response);
        }

        return ok(responses);
    }



    /**
     * 议题参加用户列表
     * @return void
     * @author chenjc
     * @date 2023/12/25 13:50
     */
    @Log(title = "议题参加用户列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("attendUsers")
    public ResultBean attendUsers(@RequestBody TopicAttendUsersRequest request){

        ArrayList<TopicAttendUsersResponse> responses = new ArrayList<>();

        if(StrUtil.isBlank(request.getTopicId())){
            return fail("请输入议题id");
        }

        List<TopicUser> topicUserList = topicUserService.findTopicUserByTopicIds(Collections.singletonList(request.getTopicId()));

        //获取每个参会用户的信息
        List<String> topicUserIds = topicUserList.parallelStream().map(TopicUser::getUserId).collect(Collectors.toList());
        List<User> userList = userService.findUserListByUserIds(topicUserIds);
        Map<String, User> userIdToUserMap = Optional.ofNullable(userList).orElseGet(ArrayList::new).parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, user -> user, (user1, user2) -> user1));

        //获取每个参会用户的角色
        List<String> userRoleIds = topicUserList.parallelStream().map(TopicUser::getParticipantsType).collect(Collectors.toList());
        List<Role> roleList = roleService.findRoleListByRoleIds(userRoleIds);
        Map<String, Role> roleIdToRoleMap = roleList.parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, role -> role));


        for (TopicUser topicUser : topicUserList) {
            User user = userIdToUserMap.get(topicUser.getUserId());
            //验证用户信息是否存在
            if(user == null){
                continue;
            }

            TopicAttendUsersResponse.ParticipateRole participateRole = null;
            Role topicUserRole = roleIdToRoleMap.get(topicUser.getParticipantsType());
            //参会角色不能为空
            if(topicUserRole != null){
                participateRole = TopicAttendUsersResponse.ParticipateRole.entityTo(topicUserRole);
            }

            TopicAttendUsersResponse response = TopicAttendUsersResponse.entityTo(topicUser, user);
            //设置参会人员的签到图片
            String userSignImgRelativePath = topicUserService.getTopicUserSignImgRelativePath(uploadRoot, FilePathEnum.user_sign_path.getValue(), topicUser.getMeetingId(), topicUser.getUserId());
            response.setSignPath(userSignImgRelativePath);


            response.setParticipateRole(participateRole);

            responses.add(response);
        }

        responses.sort(Comparator.comparing((TopicAttendUsersResponse e) -> Optional.ofNullable(e.getSort()).orElse(User.DEFAULT_SORT)).thenComparing(TopicAttendUsersResponse::getId));

        return ok(responses);
    }


    /**
     * 修改议题信息
     * 目前仅支持修改指定议题的状态，如果修改为进行中则该会议下其他进行中的议题被修改为已结束
     *
     * @return com.deskmedia.base.ResultBean<java.lang.Boolean>
     * @Author chenjiacheng
     * @Date 2019/7/10 14:28
     */
    @Log(title = "修改议题信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("updateStatus")
    public ResultBean updateStatus(@RequestBody TopicUpdateStatusRequest request) {

        String topicId = request.getTopicId();
        Integer status = request.getStatus();

        if(BaseEntity.invalidPrimaryKey(topicId)){
            return fail("请输入议题id");
        }

        if(status == null){
            return fail("请输入议题状态");
        }

        MeetingTopicStatus meetingTopicStatus = Arrays.stream(MeetingTopicStatus.values()).filter(e -> e.getValue().equals(status)).findFirst().orElse(null);
        if(meetingTopicStatus == null){
            return fail("请输入正确的议题状态");
        }

        MeetingTopic meetingTopic = meetingTopicService.getById(topicId);
        if(meetingTopic == null){
            return fail("请输入议题状态");
        }

        if(meetingTopic.getStatus().equals(status)){
            return fail("请勿重复修改");
        }

        //修改议题信息
        TopicStatusUpdateControlDTO controlDTO = new TopicStatusUpdateControlDTO();
        controlDTO.setIsRefreshTable(true);
        controlDTO.setStatus(meetingTopicStatus);
        controlDTO.setUploadUrl(uploadUrl);
        meetingTopicService.updateMeetingTopicStatus(meetingTopic.getMeetingId(), meetingTopic.getPkid(), controlDTO);


        return ok();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取议题信息
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/getTopic")
    public ResultBean getMeetingTopicByID(@RequestBody JSONObject params) {
        String meetingTopicId = params.getString("meetingTopicId");
        MeetingTopic meetingTopic = meetingTopicService.getById(meetingTopicId);
        JSONArray topicTypeArray = new JSONArray();
        meetingTopic.setTypearray(topicTypeArray);
        return new ResultBean(meetingTopic);
    }

}
