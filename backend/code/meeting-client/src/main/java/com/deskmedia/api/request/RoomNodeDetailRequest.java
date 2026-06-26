package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class RoomNodeDetailRequest extends BaseRequest{
    @RequestField(describe = "终端id")
    private String nodeId;
}
