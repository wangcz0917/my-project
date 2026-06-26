package com.deskmedia.api.meeting;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.business.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 议题用户
 *
 * @author chenjc
 * @date 2024/4/9 17:22
 */
@RestController
@RequestMapping("meetingTopicUser")
public class MeetingTopicUserApi extends BaseApi {

    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private RoleService roleService;

    @PostMapping("list")
    public ResultBean list(@RequestBody JSONObject params) {
        //转为响应结构
        List<JSONObject> topicUserJsonList = new ArrayList<>();

        Integer userType = params.getInteger("userType");
        List<String> topicIds = Optional.ofNullable(params.getJSONArray("topicIds")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new);
        Set<String> setTopicIds = new HashSet<>(topicIds);
        //修改 校验是否有当前议题的权限
        Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(setTopicIds);
        Boolean attendTopic = meetingTopicService.validateUserAttendTopicPermission(setTopicIds);
        if (!topicPermission && !attendTopic) {
            return error("您没有权限");
        }

        List<TopicUser> topicUserList = topicUserService.findTopicUserByTopicIds(topicIds);
        if(CollUtil.isEmpty(topicUserList)){
            return new ResultBean(topicUserJsonList);
        }
        //获取参会人员用户信息
        LambdaQueryChainWrapper<User> userLambdaQuery = userService.lambdaQuery();
        userLambdaQuery.in(User::getPkid, topicUserList.parallelStream().map(TopicUser::getUserId).collect(Collectors.toSet()));
        if(userType != null){
            userLambdaQuery.eq(User::getUserType, userType);
        }

        Map<String, Role> roleMap = roleService.getMapByIds(topicUserList.stream().map(TopicUser::getParticipantsType).collect(Collectors.toSet()));
        Map<String, User> userMap = userLambdaQuery.list().stream().collect(Collectors.toMap(item -> ((BaseEntity) item).getPkid(),item -> item, (d1, d2) -> d1));;

        //设置议题参与人员的用户信息
        topicUserList.removeIf(topicUser -> userMap.get(topicUser.getUserId()) == null);
        topicUserList.forEach(topicUser -> topicUser.setUser(userMap.get(topicUser.getUserId())));

        for (TopicUser topicUser : topicUserList) {
            Role role = roleMap.get(topicUser.getParticipantsType());
            User user = topicUser.getUser();

            if(user == null || role == null){
                continue;
            }

            JSONObject topicUserJson = new JSONObject();
            topicUserJson.put("topicUserId", topicUser.getPkid());
            topicUserJson.put("topicId", topicUser.getTopicId());
            topicUserJson.put("nickName", user.getNickname());
            topicUserJson.put("userId", user.getPkid());
            topicUserJson.put("userNamePinyin", user.getUserNamePinyin());
            topicUserJson.put("node", topicUser.getNodeId());
            topicUserJson.put("company", user.getCompany());
            topicUserJson.put("phone", user.getPhone());
            topicUserJson.put("roleName", role.getName());
            topicUserJson.put("userStatus", user.getUserStatus());
            topicUserJson.put("encryptLevel", user.getEncryptLevel());
            topicUserJson.put("authorizedRemark", user.getAuthorizedRemark());
            topicUserJson.put("sort", Optional.ofNullable(user.getSort()).orElse(User.DEFAULT_SORT));
            topicUserJsonList.add(topicUserJson);
        }
        topicUserJsonList.sort(Comparator.comparing((JSONObject e) -> Optional.ofNullable(e.getString("sort")).orElse(User.DEFAULT_SORT)).thenComparing(e -> e.getString("userId")));
        return new ResultBean(topicUserJsonList);
    }


}
