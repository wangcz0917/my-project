package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class SystemBusinessParamConfigsRequest extends BaseRequest{

    /**
     * 业务id，取值可以是租户id，会议室id，会议id
     */
    @RequestField(describe = "业务id")
    private String businessId;

    /**
     * 配置编号，对应不同业务的配置编号
     */
    @RequestField(describe = "配置编号")
    private List<String> configNos;

}
