package com.deskmedia.api.response;


import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class RoomNodeLayoutListResponse extends BaseResponse{

    /**
     * 会议室终端id
     */
    private String roomNodeId;

    /**
     * 布局样式
     */
    private String style;

    /**
     * 布局位置
     */
    private String point;

    /**
     * 布局类型
     */
    private String layoutType;


    public static RoomNodeLayoutListResponse entityTo(RoomNodeLayout roomNodeLayout){

        RoomNodeLayoutListResponse response = new RoomNodeLayoutListResponse();
        response.setRoomNodeId(roomNodeLayout.getRoomNodeId());
        response.setPoint(roomNodeLayout.getLayoutPoint());
        response.setStyle(roomNodeLayout.getLayoutStyle());
        response.setLayoutType(roomNodeLayout.getLayoutType());
        return response;
    }
}
