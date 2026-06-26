package com.deskmedia.api.response;

import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserDetail;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Optional;

@Data
public class UserInfoResponse extends BaseResponse{


    /***
     * 会议人员(UserID)
     */
    private String id;

    /**
     * 用户名
     */
    private String userCode;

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
     * 用户序号(ContactInfo)
     */
    private Integer sort;

    /***
     * 用户类型
     */
    private Integer userType;

    /***
     * 用户语言
     */
    private Integer userLanguage;

    /***
     * 用户密级
     */
    private Integer encryptLevel;


    /***
     * 用户状态
     */
    private Integer userStatus;

    public static UserInfoResponse entityTo(User user) {
        UserDetail userDetail = Optional.ofNullable(user.getUserDetail()).orElseGet(UserDetail::new);
        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getPkid());
        response.setUserCode(user.getUserCode());
        response.setNickname(user.getNickname());
        response.setPhone(user.getPhone());
        response.setUserSex(user.getUserSex());
        response.setUserRank(user.getUserRank());
        response.setCompany(user.getCompany());
        response.setEmail(user.getEmail());
        response.setAvatarPath(user.getAvatarPath());
        response.setSmallAvatarPath(user.getSmallAvatarPath());
        response.setContactInfo(user.getContactInfo());
        response.setSort(User.getRealUserSort(user.getSort()));
        response.setUserType(user.getUserType());
        response.setUserLanguage(userDetail.getUserLanguage());
        response.setEncryptLevel(user.getEncryptLevel());
        response.setUserStatus(user.getUserStatus());

        return response;
    }
}
