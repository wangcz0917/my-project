package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class UserSeatResponse extends BaseResponse{

    private String id;
    private String userCode;
    private String phone;
    private String contactInfo;
    private Integer encryptLevel;
    private String nickname;
    private String userRank;
    private Integer userSex;
    private String avatarPath;
    private String company;

    private String topicUserId;
    private String nodeId;
    private Integer userIsSign;
    private String signPath;
    private Integer sort;

    private ParticipateRole participateRole;

    /**
     * 参会角色
     */
    @Data
    public static class ParticipateRole{

        private String id;
        private String name;

    }


    public static UserSeatResponse entityTo(TopicUser topicUser, User user){

        UserSeatResponse response = new UserSeatResponse();
        response.setId(user.getPkid());
        response.setUserCode(user.getUserCode());
        response.setCompany(user.getCompany());
        response.setContactInfo(user.getContactInfo());
        response.setPhone(user.getPhone());
        response.setEncryptLevel(user.getEncryptLevel());
        response.setNickname(user.getNickname());
        response.setUserRank(user.getUserRank());
        response.setUserSex(user.getUserSex());

        response.setAvatarPath(user.getAvatarPath());

        response.setTopicUserId(topicUser.getPkid());
        response.setNodeId(topicUser.getNodeId());
        response.setUserIsSign(topicUser.getUserSignStatus());
        response.setSignPath(topicUser.getSignImgPath());
        response.setSort(User.getRealUserSort(user.getSort()));

        return response;

    }

    public static ParticipateRole entityTo(Role role){
        ParticipateRole participateRole = new ParticipateRole();
        if(role == null){
            return participateRole;
        }
        participateRole.setId(role.getPkid());
        participateRole.setName(role.getName());
        return participateRole;
    }


}
