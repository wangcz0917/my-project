package com.deskmedia.api.response;

import cn.hutool.core.util.StrUtil;
import com.deskmedia.business.user.entity.UserFaceDiscern;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Optional;

@Data
public class UserFaceListResponse extends BaseResponse{

    private String userId;
    private String faceToken;
    private String imagePath;


    public static UserFaceListResponse entityTo(UserFaceDiscern faceDiscern, String uploadUrl){
        UserFaceListResponse response = new UserFaceListResponse();
        response.setUserId(faceDiscern.getUserId());
        response.setFaceToken(faceDiscern.getFaceToken());
        response.setImagePath(Optional.ofNullable(faceDiscern.getImgPath()).filter(StrUtil::isNotBlank).map(uploadUrl::concat).orElse(null));
        return response;
    }
}
