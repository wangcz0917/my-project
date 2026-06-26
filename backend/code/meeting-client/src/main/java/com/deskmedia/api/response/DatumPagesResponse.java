package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.DatumCommentData;
import com.deskmedia.business.meeting.entity.MeetingDatumPage;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Data
public class DatumPagesResponse extends BaseResponse{

    /**
     * 资料页id
     */
    private String id;
    private Integer pageNum;
    private Long imgSize;
    private Double imgWidth;
    private Double imgHeight;
    private String imgPath;
    private String initImgPath;
    private String thumbnail;
    private String drawData;
    private Integer rotate;
    private List<String> drawDataList;


    private Long updateTime;

    public static DatumPagesResponse entity(MeetingDatumPage meetingDatumPage){

        DatumPagesResponse response = new DatumPagesResponse();

        response.setId(meetingDatumPage.getPkid());
        response.setPageNum(meetingDatumPage.getPageNum());
        response.setImgSize(meetingDatumPage.getImgSize());
        response.setImgWidth(meetingDatumPage.getImgWidth());
        response.setImgHeight(meetingDatumPage.getImgHeight());
        response.setImgPath(meetingDatumPage.getImgPath());
        response.setInitImgPath(meetingDatumPage.getInitImgPath());
        response.setThumbnail(meetingDatumPage.getThumbnail());
        response.setUpdateTime(meetingDatumPage.getUpdateTime() == null ? null : meetingDatumPage.getUpdateTime().getTime());

        return response;
    }


}
