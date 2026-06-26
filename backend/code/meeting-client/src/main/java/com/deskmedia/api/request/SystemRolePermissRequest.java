package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class SystemRolePermissRequest extends BaseRequest{

    @RequestField(describe = "角色id")
    private String roleId;
}
