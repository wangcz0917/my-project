package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class RoomNodeRequest extends BaseRequest{

    @RequestField(describe = "会议室编号")
    private String roomNo;
    @RequestField(describe = "终端id")
    private String nodeId;
}
