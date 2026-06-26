package com.deskmedia.api.request;


import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class RoomNodeLayoutListRequest extends BaseRequest{

    /**
     * 会议室终端id
     */
    @RequestField(describe = "会议室终端id")
    private List<String> roomNodeIds;

}
