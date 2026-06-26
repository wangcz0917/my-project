package com.deskmedia.api.response;

import com.deskmedia.business.user.entity.User;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class UserListResponse extends BaseResponse{

    private String id;
    private String nickname;
    private String userNamePinyin;

    public static UserListResponse entityTo(User user){
        UserListResponse response = new UserListResponse();
        response.setId(user.getPkid());
        response.setNickname(user.getNickname());
        response.setUserNamePinyin(user.getUserNamePinyin());
        return response;
    }
}
