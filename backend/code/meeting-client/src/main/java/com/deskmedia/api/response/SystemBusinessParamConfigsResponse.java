package com.deskmedia.api.response;

import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class SystemBusinessParamConfigsResponse extends BaseResponse{
    private String configNo;
    private String configValue;
    private String configName;

    public static SystemBusinessParamConfigsResponse entity(ParamConfigBusiness param){
        SystemBusinessParamConfigsResponse response = new SystemBusinessParamConfigsResponse();
        response.setConfigNo(param.getConfigNo());
        response.setConfigValue(param.getConfigValue());
        response.setConfigName(param.getConfigName());
        return response;
    }

}
