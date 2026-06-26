package com.deskmedia.api.response;


import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class RoomListResponse extends BaseResponse{

    private String id;

    private String name;

    private String roomNo;

    private Boolean canAudit;

    private String address;

    private String backgroundImageUrl;

    private Integer maxUserNum;



    public static RoomListResponse entityTo(Boardroom boardroom){

        RoomListResponse response = new RoomListResponse();
        response.setId(boardroom.getPkid());
        response.setName(boardroom.getRoomName());
        response.setRoomNo(boardroom.getRoomNo());
        response.setCanAudit(boardroom.getCanAudit());
        response.setAddress(boardroom.getDetailedAddress());
        response.setMaxUserNum(boardroom.getMaxUserNum());
        response.setBackgroundImageUrl(boardroom.getLayoutBackgroundPath());
        return response;
    }


}
