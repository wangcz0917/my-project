package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.Set;

@Data
public class SystemConfigurationRequest extends BaseRequest{

    /**
     * 参数编号列表
     */
    @RequestField(describe = "参数编号列表")
    private Set<String> configNos;
}
