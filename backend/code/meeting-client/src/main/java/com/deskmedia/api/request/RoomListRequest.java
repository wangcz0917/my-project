package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class RoomListRequest extends BaseRequest{

    @RequestField(describe = "会议室编号")
    private List<String> roomNos;

    @RequestField(describe = "排除指定会议室编号列表")
    private List<String> excludeRoomNos;

    @RequestField(describe = "基础设备id列表")
    private List<String> publicNodeIds;

    @RequestField(describe = "会议室状态")
    private List<Integer> statuses;

    @RequestField(describe = "会议室最大人数")
    private Integer maxUserNum;



}
