package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.dto.http.response.SlicingResponse;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.FieldNameConstants;

/**
 * 资料页
 */
@Data
@FieldNameConstants
@ToString
@TableName("tbl_meeting_datum_page")
public class MeetingDatumPage extends BaseEntity {

    @TableField("meeting_datum_id")
    private String meetingDatumId;

    @TableField("page_num")
    private Integer pageNum;

    @TableField("img_path")
    private String imgPath;

    @TableField("thumbnail")
    private String thumbnail;

    @TableField("img_size")
    private Long imgSize;

    @TableField("img_height")
    private Double imgHeight;

    @TableField("img_width")
    private Double imgWidth;

    @TableField("init_img_path")
    private String initImgPath;

    @TableField(exist = false)
    private DatumCommentData datumCommentData;

    public static MeetingDatumPage toEntity(SlicingResponse.SlicingPage slicingPage){
        MeetingDatumPage meetingDatumPage = new MeetingDatumPage();
        meetingDatumPage.setMeetingDatumId(slicingPage.getMeetingDatumId());
        meetingDatumPage.setPageNum(slicingPage.getPageNum());
        meetingDatumPage.setImgPath(slicingPage.getImgPath());
        meetingDatumPage.setThumbnail(slicingPage.getThumbnail());
        meetingDatumPage.setImgSize(slicingPage.getImgSize());
        meetingDatumPage.setImgHeight(slicingPage.getImgHeight());
        meetingDatumPage.setImgWidth(slicingPage.getImgWidth());
        meetingDatumPage.setInitImgPath(slicingPage.getInitImgPath());

        return meetingDatumPage;
    }

}
