package com.deskmedia.api.response;

import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.system.entity.WebSocketConfig;
import lombok.AllArgsConstructor;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SystemConfigurationResponse extends BaseResponse{

    private String configNo;
    private String configValue;
    

    public static SystemConfigurationResponse entity(ParamConfigSystem paramConfigSystem) {
        SystemConfigurationResponse response = new SystemConfigurationResponse();
        response.setConfigNo(paramConfigSystem.getConfigNo());
        response.setConfigValue(paramConfigSystem.getConfigValue());
        return response;
    }

    public static SystemConfigurationResponse entity(WebSocketConfig webSocketConfig) {
        SystemConfigurationResponse response = new SystemConfigurationResponse();
        response.setConfigNo("websocket");
        response.setConfigValue(webSocketConfig == null ? "" : webSocketConfig.getAddress());
        return response;
    }


}
