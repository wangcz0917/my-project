package com.deskmedia.api.response;

import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.io.File;

@Data
public class DatumSaveCommentResponse extends BaseResponse{

    private String id;
    private String title;
    private Long size;
    private String ext;
    private String initPath;
    private String realPath;
    private Integer processMethod;
    private Integer processResult;


    private String formatModelId;
    private String updateSourceId;
    private Integer accessLimit;

    private Boolean hasPassword;
    private String password;
    private Long updateTime;
    private Integer sort;

    private String pagesZipPath;

    private Integer sourceViewMethod;
    private Integer pageTurnMethod;
    private Integer demonstrateMode;

    private String pdfPath;
    private String htmlPath;
    private String dziPath;



    public static DatumSaveCommentResponse entityTo(String rootPath, MeetingDatum meetingDatum, Datum datum){

        //在个人新文件标题后面，添加标识
        String datumTitle = BaseEntity.invalidPrimaryKey(meetingDatum.getUpdateSourceId()) ? datum.getTitle() : datum.getTitle() + "-" + MeetingDatum.PERSONAL_FILE_TITLE_SUFFIX;

        DatumSaveCommentResponse response = new DatumSaveCommentResponse();
        response.setId(meetingDatum.getPkid());
        response.setTitle(datumTitle);
        response.setSize(datum.getFileSize());
        response.setExt(datum.getFileExt());
        response.setInitPath(datum.getInitPath());
        response.setRealPath(datum.getRealPath());
        response.setProcessMethod(meetingDatum.getProcessMethod());
        response.setProcessResult(meetingDatum.getProcessResult());
        response.setUpdateSourceId(meetingDatum.getUpdateSourceId());
        response.setHasPassword(meetingDatum.getHasPassword());
        response.setUpdateTime(meetingDatum.getUpdateTime().getTime());
        response.setFormatModelId(datum.getFileFormatId());
        response.setSort(meetingDatum.getSort());
        response.setSourceViewMethod(meetingDatum.getSourceViewMethod());
        response.setPageTurnMethod(meetingDatum.getPageTurnMethod());
        response.setDemonstrateMode(meetingDatum.getDemonstrateMode());

        String pdfRelativePath = datum.getInitPath().replaceAll( datum.getFileExt().toLowerCase(), "pdf");
        String htmlZipRelativePath = datum.getInitPath().replaceAll("." + datum.getFileExt().toLowerCase(), "_html.zip");
        String dziZipRelativePath = datum.getInitPath().replaceAll("." + datum.getFileExt().toLowerCase(), "_dzi.zip");
        String pageZipRelativePath = datum.getInitPath().replaceAll("." + datum.getFileExt().toLowerCase(), "_page.zip");

        File pdfFile = new File(rootPath + "/" + pdfRelativePath);
        File htmlZipFile = new File(rootPath + "/" + htmlZipRelativePath);
        File dziZipFile = new File(rootPath + "/" + dziZipRelativePath);
        File slicingZipFile = new File(rootPath + "/" + pageZipRelativePath);


        response.setPdfPath(pdfFile.exists() ? pdfRelativePath : null);
        response.setHtmlPath(htmlZipFile.exists() ? htmlZipRelativePath : null);
        response.setDziPath(dziZipFile.exists() ? dziZipRelativePath : null);
        response.setPagesZipPath(slicingZipFile.exists() ? pageZipRelativePath : null);

        return response;
    }



}
