package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.*;

@Data
public class TopicAttendUsersResponse extends BaseResponse{

    private String id;
    private String company;
    private String phone;
    private Integer encryptLevel;
    private String nickname;
    private String userRank;
    private Integer userSex;
    private String avatarPath;
    private String contactInfo;

    private String topicUserId;
    private String nodeId;
    private Integer userIsSign;
    private String signPath;
    private Long signTime;
    private Integer userSort;

    private ParticipateRole participateRole;

    private String sort;

    /**
     * 参会角色
     */
    @Data
    public static class ParticipateRole{

        private String id;
        private String name;

        public static ParticipateRole entityTo(Role role){
            ParticipateRole participateRole = new ParticipateRole();
            participateRole.setId(role.getPkid());
            participateRole.setName(role.getName());
            return participateRole;
        }
    }




    public static TopicAttendUsersResponse entityTo(TopicUser topicUser, User user){

        TopicAttendUsersResponse response = new TopicAttendUsersResponse();
        response.setId(user.getPkid());
        response.setCompany(user.getCompany());
        response.setContactInfo(user.getContactInfo());
        response.setPhone(user.getPhone());
        response.setEncryptLevel(user.getEncryptLevel());
        response.setNickname(user.getNickname());
        response.setUserRank(user.getUserRank());
        response.setUserSex(user.getUserSex());
        response.setAvatarPath(user.getAvatarPath());
        response.setUserSort(User.getRealUserSort(user.getSort()));
        response.setSort(user.getSort());
        response.setTopicUserId(topicUser.getPkid());
        response.setNodeId(topicUser.getNodeId());
        response.setUserIsSign(topicUser.getUserSignStatus());
        response.setSignPath(topicUser.getSignImgPath());
        response.setSignTime(Optional.ofNullable(topicUser.getUserSignTime()).map(Date::getTime).orElse(null));

        return response;

    }
    

}
