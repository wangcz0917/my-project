package com.deskmedia.api.request;

import com.alibaba.fastjson.annotation.JSONField;
import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class NodeAuthRequest extends BaseRequest{

    /**
     * 终端Mac地址
     */
    @RequestField(describe = "终端Mac地址")
    private String nodeMac;



}
