package com.deskmedia.api.response;

import com.deskmedia.business.user.entity.User;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class UserCardLoginResponse extends BaseResponse{


    /***
     * 会议人员(UserID)
     */
    private String id;

    /***
     * 用户昵称(Nickname)
     */
    private String nickname;

    /***
     * 用户性别(UserSex),枚举值【用户性别】
     */
    private Integer userSex;

    /***
     * 职位职称(UserRank)
     */
    private String userRank;

    /***
     * 隶属公司(Company)
     */
    private String company;

    /***
     * 用户邮箱(Email)
     */
    private String email;

    /***
     * 手机号码(Phone)
     */
    private String phone;

    /***
     * 头像地址(AvatarPath)
     */
    private String avatarPath;

    /***
     * 小头像地址(SmallAvatarPath)
     */
    private String smallAvatarPath;

    /***
     * 联系信息(ContactInfo)
     */
    private String contactInfo;

    /***
     * 联系信息(ContactInfo)
     */
    private String sort;

    public static UserCardLoginResponse entityTo(User user) {
        UserCardLoginResponse response = new UserCardLoginResponse();
        response.setId(user.getPkid());
        response.setNickname(user.getNickname());
        response.setPhone(user.getPhone());
        response.setUserSex(user.getUserSex());
        response.setUserRank(user.getUserRank());
        response.setCompany(user.getCompany());
        response.setEmail(user.getEmail());
        response.setAvatarPath(user.getAvatarPath());
        response.setSmallAvatarPath(user.getSmallAvatarPath());
        response.setContactInfo(user.getContactInfo());
        response.setSort(user.getSort());
        return response;
    }
}
