package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.MeetingUser;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.mapper.MeetingUserMapper;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.MeetingUserService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.RoleType;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.IUtils;
import org.apache.commons.collections4.ListUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class MeetingUserServiceImpl extends BaseServiceImpl<MeetingUserMapper, MeetingUser> implements MeetingUserService {


    @Autowired
    private MeetingUserMapper meetingUserMapper;

    @Autowired
    private MeetingTopicService meetingTopicService;

    @Autowired
    private TopicUserService topicUserService;

    @Autowired
    private MeetingService meetingService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserService userService;

    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Override
    public List<MeetingUser> findListByParams(Map<String, Object> params) {
        return meetingUserMapper.findListByParams(params);
    }

    @Override
    public void copyMeetingRelatedUserService(String templateMeetingId, String meetingId) {

        //获取原会议参会人员
//        List<MeetingUser> oldMeetingUsers = meetingUserMapper.select(new MeetingUser() {{
//            setMeetingId(templateMeetingId);
//        }});
        List<MeetingUser> oldMeetingUsers = meetingUserMapper.selectList(new LambdaQueryWrapperX<MeetingUser>()
                .eq(MeetingUser::getMeetingId, templateMeetingId));

        if (oldMeetingUsers == null || oldMeetingUsers.isEmpty()) {
            return;
        }


        List<MeetingUser> newMeetingUsers = new ArrayList<>();

        for (MeetingUser oldMeetingUser : oldMeetingUsers) {

            MeetingUser newMeetingUser = new MeetingUser();
            newMeetingUser.setMeetingId(meetingId);
            newMeetingUser.setUserId(oldMeetingUser.getUserId());
            newMeetingUser.setPkid(null);
            this.save(newMeetingUser);

        }

        //meetingRelatedUserMapper.insertList(newMeetingRelatedUsers);

    }

    @Override
    public void addNavigationMeetingRelatedUser(String meetingId, String userIds) {
//        MeetingUser meetingUserParam = new MeetingUser();
//        meetingUserParam.setMeetingId(meetingId);

        //不管新增会议人员还是删除 先清空会议下人员 然后再新增
        remove(new LambdaQueryWrapperX<MeetingUser>().eq(MeetingUser::getMeetingId, meetingId));

        TopicUser topicUser = new TopicUser();
        topicUser.setMeetingId(meetingId);

        // 获取模板中的已经排座的人员id列表
        Set<String> topicUsers = topicUserService.getTopicUsers(meetingId, null)
                .stream().map(tu -> String.valueOf(tu.getUserId())).collect(Collectors.toSet());
        //清空议题下所有人员
        //topicUserService.delete(topicUser);

        //根据会议编号查询会议议题  会议编号 议题编号 会议人员编号 参会人员类型
        List<MeetingTopic> meetingTopics = meetingTopicService.findApiMeetingTopicByMeetingId(meetingId);
        //创建一个与会人员集合用于批量新增
        List<TopicUser> topicUserList = new ArrayList<>();

        //获取客户端默认角色
        Role role = roleService.findDefaultRoleByType(RoleType.customer.getValue());

        if(role == null){
            throw new OtherException("未获取到默认前端角色");
        }

        List<String> userList = IUtils.converStringToList(userIds);

        if(CollectionUtil.isNotEmpty(userList)) {

            List<MeetingUser> meetingUsers = new ArrayList<>();

            for (String userId : userList) {
                MeetingUser meetingUser = new MeetingUser(meetingId, userId);
                meetingUsers.add(meetingUser);
            }


            // 去除已模板中已配置的人员，防止排座信息被清空
//            if (userList != null && userList.size() > 0) {
//                userList.removeAll(topicUsers);
//            }

            // 将String集合改为Integer集合
            List<String> newUserList = new ArrayList<>();
            for (String stringId : userList) {
                newUserList.add(stringId);
            }

            //循环往议题加人
            for (MeetingTopic meetingTopic : meetingTopics) {
                // 取该议题下的所有议员
//                TopicUser thisTopicUser = new TopicUser();
//                thisTopicUser.setTopicId(meetingTopic.getPkid());
//                List<TopicUser> users = this.topicUserService.queryListByWhere(thisTopicUser);
                List<TopicUser> users = this.topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                        .eq(TopicUser::getTopicId, meetingTopic.getPkid()));
                // 打包成集合
                //if( users != null && users.size() > 0){
                    List<String> topicUserIdList = new ArrayList<>();
                    for (TopicUser thisUser : users) {
                        topicUserIdList.add(thisUser.getUserId());
                    }
                    // 取两集合的交集
                    List<String> subtract = ListUtils.subtract(newUserList, topicUserIdList);

                    for (String userId : subtract) {
                        TopicUser topicUserParam = new TopicUser();
                        topicUserParam.setMeetingId(meetingId);//会议编号
                        topicUserParam.setTopicId(meetingTopic.getPkid());//议题编号
                        topicUserParam.setUserId(userId);//人员编号
                        topicUserParam.setParticipantsType(role.getPkid()); //参会人员类型暂时默认为2
                        // 创建时间
                        topicUserParam.setCreateTime(new Date());
                        topicUserList.add(topicUserParam);//放入list集合
                    }
              //  }


            }
            /**批量新增与会人员*/
            if (CollectionUtil.isNotEmpty(topicUserList)) {
                topicUserService.saveBatch(topicUserList);
            }
            //添加参会人员
            if (CollectionUtil.isNotEmpty(meetingUsers)) {
                saveBatch(meetingUsers);
            }
            // 更新会议表中，会议参会人数
            /*List<String> silist = topicUserService.getTopicUserIdsDistinctByMeetingId(meetingId);
            // 修改会议中参会人员数量
            meetingService.updateSelective(new Meeting() {{
                // 会议id
                setPkid(meetingId);
                // 参数人员数量
                setJoinUserNum(silist != null ? silist.size() : 0);
            }});*/
        }
    }



    @Override
    public void  copyMeetingUsers(String templateMeetingId, String meetingId){
        List<String> userList = this.topicUserService.getTopicUserIdsDistinctByMeetingId(templateMeetingId);

        List<MeetingUser> newMeetingUsers = new ArrayList<>();
        for (String userId : userList){

            MeetingUser newMeetingUser = new MeetingUser();
            newMeetingUser.setMeetingId(meetingId);
            newMeetingUser.setUserId(userId);
            newMeetingUsers.add(newMeetingUser);
        }

        for (String userId : userList){
            TopicUser newTopicUser = new TopicUser();
            newTopicUser.setUserId(userId);
            newTopicUser.setMeetingId(meetingId);
            topicUserService.save(newTopicUser);
        }
        meetingUserMapper.insertBatch(newMeetingUsers);

    }

    @Override
    public void deleteUsersWithEncrypt(String meetingId, Integer encryptLevel) {
        meetingUserMapper.deleteUsersWithEncrypt(meetingId, encryptLevel);
    }


    @Override
    public void deleteMeetingRelatedUsers(String meetingId, List<String> userIds) {

        if(CollUtil.isEmpty(userIds)){
            return;
        }

        super.removePhysicalByIds(super.lambdaQuery().eq(MeetingUser::getMeetingId, meetingId).in(MeetingUser::getUserId, userIds).list().stream().map(BaseEntity::getPkid).collect(Collectors.toList()));
        topicUserService.removePhysicalByIds(topicUserService.lambdaQuery().eq(TopicUser::getMeetingId, meetingId).in(TopicUser::getUserId, userIds).list().stream().map(BaseEntity::getPkid).collect(Collectors.toList()));
    }

    public List<String> saveNavigationRelatedUserLog(JSONObject params){
        String userIds = params.getString("userIds");
        String meetingId = params.getString("meetingId");

        String collect1 = null;
        if(!StringUtils.isEmpty(userIds)){
            List<String> list = Arrays.asList(userIds.split(","));
            if( list.size() > 0){
                List<String> integerList = list.stream().map(String::valueOf).collect(Collectors.toList());
                List<User> userListByUserIds = userService.findUserListByUserIds(integerList);
                userListByUserIds.forEach(
                        user -> user.setUserName(user.getUserName()+"("+ paramConfigSystemService.getUserEncryptName(user.getEncryptLevel()) +")")
                );
                collect1 = userListByUserIds.stream().map(user -> user.getUserName()).collect(Collectors.joining(","));
            }
        }
        String detailedLog = "在"+ meetingService.getById(meetingId).getMeetingName()+ "会议("+ paramConfigSystemService.getMeetingEncryptName(meetingService.getById(meetingId).getEncryptLevel()) +")”+“<br/>添加参会人员:"+collect1;
        List<String> list = new ArrayList<>();
        String title = "向导添加参会人员";
        String data = detailedLog.toString();
        list.add(title);
        list.add(data);
        return list;
    }
}
