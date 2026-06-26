package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class RoomPublicNodeListRequest extends BaseRequest{

    @RequestField(describe = "会议室编号")
    private String roomNo;
}
