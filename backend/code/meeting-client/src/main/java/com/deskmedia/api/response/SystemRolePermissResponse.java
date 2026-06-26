package com.deskmedia.api.response;

import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class SystemRolePermissResponse extends BaseResponse{

    private String name;
    private String identify;

    public static SystemRolePermissResponse entityTo(Permission permission){
        SystemRolePermissResponse response = new SystemRolePermissResponse();
        response.setName(permission.getName());
        response.setIdentify(permission.getIdentity());
        return response;
    }
}
