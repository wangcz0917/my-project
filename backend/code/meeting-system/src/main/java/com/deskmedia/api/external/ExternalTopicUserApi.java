package com.deskmedia.api.external;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.deskmedia.base.*;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.enumer.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.UUIDUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description:  参会人员对接接口
 *
 * @Author:zhouxiong
 * @Date:2022年6月16日16:47:36
 */
@Slf4j
@RestController
@RequestMapping("/external/user")
public class ExternalTopicUserApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(ExternalTopicUserApi.class);

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private UserService userService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private NodeService nodeService;

    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.url}")
    private String uploadUrl;

    /**
     * 获取参会人员列表
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/16
     */
    @PostMapping("/getTopicUsernfo")
    public ResultBean getTopicUsernfo(@RequestBody JSONObject params) {
        logger.info("OA获取参会人员列表接口传入参数：" + params);
        // 接入会议id
        String meetingGuid = params.getString("meetingGuid");
        //席媒会议id
        String meetingId = null;
        if (meetingGuid != null && !meetingGuid.equals("")) {
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            if (meeting == null) {
                return error("未查询到相应会议id的会议！");
            }
            meetingId = meeting.getPkid();
        } else {
            return error("会议id不能为空！");
        }

        // 接入议题id
        List<String> topicGuids = null;
        //无纸化议题
        List<MeetingTopic> meetingTopicList = null;
        try{
            topicGuids = Optional.ofNullable(params.getJSONArray("topicGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
            meetingTopicList = CollUtil.isNotEmpty(topicGuids) ? meetingTopicService.lambdaQuery().in(MeetingTopic::getExternalKey, topicGuids).list() : Collections.emptyList();
            List<String> existTopicGuids = meetingTopicList.stream().map(MeetingTopic::getExternalKey).filter(StrUtil::isNotBlank).collect(Collectors.toList());
            Set<String> unknownTopicGuids = topicGuids.stream().filter(e -> !existTopicGuids.contains(e)).collect(Collectors.toSet());
            if(CollUtil.isNotEmpty(unknownTopicGuids)){
                return error("未知的议题唯一ID：" + CollUtil.join(unknownTopicGuids, ","));
            }
        }catch (Exception e){
            throw new OtherException("请检查议题参数是否正确。", e);
        }

        String userGuid = params.getString("userGuid");
        String userId = null;
        if(StrUtil.isNotBlank(userGuid)){
            userId = userService.lambdaQuery().eq(User::getExternalKey, userGuid).list().stream().findFirst().map(BaseEntity::getPkid).orElse(null);
        }

        //返回数据
        JSONArray result = new JSONArray();
        LambdaQueryChainWrapper<TopicUser> queryChainWrapper = topicUserService.lambdaQuery();
        queryChainWrapper.eq(TopicUser::getMeetingId, meetingId);
        if(StrUtil.isNotBlank(userId)){
            queryChainWrapper.eq(TopicUser::getUserId, userId);        }
        if(CollUtil.isNotEmpty(meetingTopicList)){
            queryChainWrapper.in(TopicUser::getTopicId, meetingTopicList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));
        }else {
            meetingTopicList = meetingTopicService.lambdaQuery().eq(MeetingTopic::getMeetingId, meetingId).list();
        }

        List<TopicUser> topicUserList = queryChainWrapper.list();
        Map<String, User> userMap = userService.getMapByIds(topicUserList.stream().map(TopicUser::getUserId).collect(Collectors.toSet()));
        Map<String, List<TopicUser>> topicUserMap = topicUserList.stream().collect(Collectors.groupingBy(TopicUser::getTopicId));

        //对返回数据进行处理
        for (MeetingTopic meetingTopic : meetingTopicList) {
            JSONObject meetingTopicInfo = new JSONObject();
            meetingTopicInfo.put("topicGuid", meetingTopic.getExternalKey());
            meetingTopicInfo.put("topicName", meetingTopic.getTitle());

            JSONArray topicUserJsonList = new JSONArray();
            //查询议题下的人员
            List<TopicUser> topicUsers = topicUserMap.getOrDefault(meetingTopic.getPkid(), Collections.emptyList());
            if (CollectionUtil.isNotEmpty(topicUsers)) {
                for (TopicUser topicUser : topicUsers) {
                    User user = userMap.get(topicUser.getUserId());
                    if(user == null){
                        continue;
                    }

                    JSONObject topicUserInfo = new JSONObject();
                    topicUserInfo.put("userGuid", user.getExternalKey());
                    topicUserInfo.put("userName", user.getUserName());
                    topicUserInfo.put("nodeId", topicUser.getNodeId());
                    topicUserJsonList.add(topicUserInfo);
                }
            }
            meetingTopicInfo.put("topicUserList", topicUserJsonList);
            result.add(meetingTopicInfo);
        }


        // 返回数据
        return new ResultBean(result);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除参会人员
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/delete")
    public ResultBean deleteMeetingTopicByID(@RequestBody JSONObject params) {
        logger.info("OA删除参会人员接口传入参数：" + params);
        // 接入会议id
        String meetingGuid = params.getString("meetingGuid");
        // 接入议题id
        String topicGuid = params.getString("topicGuid");
        // 接入人员id
        List<String> userGuids = null;
        try{
            userGuids = Optional.ofNullable(params.getJSONArray("userGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        }catch (Exception e){
            throw new OtherException("请检查参数是否正确。", e);
        }



        //席媒会议id
        String meetingId = null;
        //席媒议题id
        String topicId = null;

        //接入方会议id判断
        if (meetingGuid != null && !meetingGuid.equals("")) {
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            if (meeting == null) {
                return error("未查询到相应会议id的会议！");
            }
            meetingId = meeting.getPkid();
        } else {
            return error("会议id不能为空！");
        }

        //接入方议题id判断
        if (topicGuid != null && !topicGuid.equals("")) {
            MeetingTopic meetingTopic = meetingTopicService.getOne(new LambdaQueryWrapperX<MeetingTopic>().eq(MeetingTopic::getExternalKey, topicGuid));
            if (meetingTopic == null) {
                return error("未查询到相应议题id的议题！");
            }
            topicId = meetingTopic.getPkid();
        }

        List<User> userList = null;
        if(CollUtil.isNotEmpty(userGuids)){
            userList = userService.lambdaQuery().in(User::getExternalKey, userGuids).list();
        }
        if(CollUtil.isEmpty(userList)){
            return error("未查询到要删除的参会用户！");
        }

        List<String> userIds = userList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        Boardroom boardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meetingId);
        // 添加中控人员布局
        topicUserService.deleteUserLayout(boardroom.getRoomNo(), meetingId, topicId, userIds, FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);

        return new ResultBean().setMsg("删除成功！");
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 新增参会人员
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/save")
    public ResultBean save(@RequestBody JSONObject params) {
        logger.info("OA创建参会人员接口传入参数：" + params);
        //会议的接入id
        String meetingGuid = params.getString("meetingGuid");
        //议题的接入id
        String topicGuid = params.getString("topicGuid");
        //人员的接入id
        String userGuid = params.getString("userGuid");
        //参会人员名称
        String topicUserName = params.getString("topicUserName");
        //参会人员绑定的终端mac
        String nodeMac = params.getString("nodeMac");
        //參會人员角色身份
        String roleId = params.getString("roleId");


        //席媒会议id
        String meetingId = null;
        //席媒议题id
        String topicId = null;

        if (meetingGuid != null && !meetingGuid.equals("")) {
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            if (meeting == null) {
                return error("未查询到相应会议id的会议！");
            }
            meetingId = meeting.getPkid();
        } else {
            return error("会议id不能为空！");
        }
        Boardroom boardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meetingId);


        if (topicGuid != null && !topicGuid.equals("")) {
            MeetingTopic meetingTopic = meetingTopicService.getOne(new LambdaQueryWrapperX<MeetingTopic>().eq(MeetingTopic::getExternalKey, topicGuid));
            if (meetingTopic == null) {
                return error("未查询到相应议题id的议题！");
            }
            topicId = meetingTopic.getPkid();
        }

        if (roleId != null && !roleId.equals("")) {
            Role role = roleService.getOne(new LambdaQueryWrapperX<Role>().eq(Role::getPkid, roleId));
            if (role == null) {
                return error("未查询到相应的角色！");
            }
        }


        //生成随机id作为用户的GUID
        userGuid = StrUtil.isNotBlank(userGuid) ? userGuid : UUIDUtils.getUUID();
        JSONObject topicUserInfo = new JSONObject();
        topicUserInfo.put("userGuid", userGuid);
        topicUserInfo.put("topicUserName", topicUserName);
        topicUserInfo.put("roomNo", boardroom.getRoomNo());
        topicUserInfo.put("nodeMac", nodeMac);
        topicUserInfo.put("roleId", roleId);
        topicUserInfo.put("meetingId", meetingId);
        topicUserInfo.put("topicId", topicId);
        topicUserService.createExternalTopicUser(topicUserInfo);

        return new ResultBean(userGuid).setMsg("参会人员添加成功！");
    }

    /**
     * 修改参会人员状态
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/16
     */
    @PostMapping("/update")
    public ResultBean update(@RequestBody JSONObject params) {
        logger.info("OA修改参会人员接口传入参数：" + params);
        //会议的接入id
        String meetingGuid = params.getString("meetingGuid");
        //议题的接入id
        String topicGuid = params.getString("topicGuid");
        // 接入人员id
        String userGuid = params.getString("userGuid");
        //參會人员角色身份
        String roleId = params.getString("roleId");
        //參會人员签到状态
        Integer signStatus = params.getInteger("signStatus");
        //终端mac
        String nodeMac = params.getString("nodeMac");
        //席媒会议id
        String meetingId = null;
        //席媒议题id
        String topicId = null;
        //席媒人员id
        String userId = null;
        //席媒终端id
        String nodeId = null;

        if(signStatus != null){
            UserSignTypeEnum userSignTypeEnum = Arrays.stream(UserSignTypeEnum.values()).filter(e -> e.getValue().equals(signStatus)).findFirst().orElse(null);
            if(userSignTypeEnum == null){
                return error("请输入正确的签到状态！");
            }
        }


        if (meetingGuid != null && !meetingGuid.equals("")) {
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            if (meeting == null) {
                return error("未查询到相应会议id的会议！");
            }
            meetingId = meeting.getPkid();
        } else {
            return error("会议id不能为空！");
        }

        if (topicGuid != null && !topicGuid.equals("")) {
            MeetingTopic meetingTopic = meetingTopicService.getOne(new LambdaQueryWrapperX<MeetingTopic>().eq(MeetingTopic::getExternalKey, topicGuid));
            if (meetingTopic == null) {
                return error("未查询到相应议题id的议题！");
            }
            topicId = meetingTopic.getPkid();
        }

        //判断人员id
        if (StringUtils.isEmpty(userGuid)) {
            return error("人员id不能为空！");
        } else {
            User user = userService.getOne(new LambdaQueryWrapperX<User>().eq(User::getExternalKey, userGuid));
            if (user == null) {
                return error("未查询到相应人员id的人员！");
            }
            userId = user.getPkid();
        }

        if (roleId != null && !roleId.equals("")) {
            Role role = roleService.getOne(new LambdaQueryWrapperX<Role>().eq(Role::getPkid, roleId));
            if (role == null) {
                return error("未查询到相应的角色！");
            }
        }

        Boardroom boardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meetingId);
        if(StrUtil.isNotBlank(nodeMac)){
            Node node = nodeService.lambdaQuery().eq(Node::getMac, nodeMac).one();
            if (node == null) {
                return error("未查询到相应的终端！");
            }

            RoomNodeRel roomNodeRel = roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(node.getPkid(), boardroom.getRoomNo());
            if (roomNodeRel == null) {
                return error("未获取到会议室终端信息");
            }

            if (!roomNodeRel.getIsEnable()) {
                return error("会议室终端未启用！");
            }

            nodeId = node.getPkid();
        }

        TopicUser topicUser = topicUserService.lambdaQuery().eq(TopicUser::getMeetingId, meetingId).eq(TopicUser::getTopicId, topicId).eq(TopicUser::getUserId, userId).list().stream().findFirst().orElse(null);
        if (topicUser == null) {
            return error("未查询到相应人员参会信息！");
        }


        if(signStatus != null){
            if(UserSignTypeEnum.SignIn.getValue().equals(signStatus)){
                topicUser.setUserSignTime(new Date());
            }
            topicUser.setUserSignStatus(signStatus);
        }

        if(roleId != null){
            topicUser.setParticipantsType(roleId);
        }

        topicUser.setNodeId(nodeId);

        topicUserService.saveExternalTopicUser(topicUser);

        // 返回数据
        return new ResultBean();
    }

}

