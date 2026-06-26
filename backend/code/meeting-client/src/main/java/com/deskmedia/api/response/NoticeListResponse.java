package com.deskmedia.api.response;

import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class NoticeListResponse extends BaseResponse{

    private String id;
    private String meetingId;
    private String title;
    private String content;
    private Integer type;
    private Integer status;
    private Long time;

    /**
     * 是否已读
     */
    private Boolean isRead;

    public static NoticeListResponse entityTo(Notice notice){
        NoticeListResponse response = new NoticeListResponse();
        response.setId(notice.getPkid());
        response.setMeetingId(notice.getMeetingId());
        response.setTitle(notice.getTitle());
        response.setContent(notice.getContent());
        response.setType(notice.getType());
        response.setStatus(notice.getStatus());
        response.setTime(notice.getCreateTime().getTime());
        response.setIsRead(notice.getIsRead());
        return response;

    }


}
