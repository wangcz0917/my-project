package com.deskmedia.api.response;

import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.base.BaseResponse;
import com.deskmedia.thread.ApplicationContextProvider;
import com.deskmedia.utils.FileUtils;
import lombok.Data;

import java.io.File;

@Data
public class DatumListResponse extends BaseResponse{

    private String id;
    private String catalogueId;
    private String title;
    private Long size;
    private String ext;
    private String initPath;
    private String realPath;
    private Integer processStatus;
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

    private Integer encryptLevel;

    private static FileUtils fileUtils;



    public static DatumListResponse entityTo(String rootPath, MeetingDatum meetingDatum, Datum datum){


        DatumListResponse response = new DatumListResponse();
        response.setId(meetingDatum.getPkid());
        response.setCatalogueId(meetingDatum.getCatalogueId());
        response.setTitle(datum.getTitle());
        response.setSize(datum.getFileSize());
        response.setExt(datum.getFileExt());
        response.setInitPath(datum.getInitPath());
        response.setRealPath(datum.getRealPath());
        response.setProcessStatus(meetingDatum.getProcessStatus());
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
        /*fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        fileUtils.downMinioFile(rootPath + "/" + pdfRelativePath);
        fileUtils.downMinioFile(rootPath + "/" + htmlZipRelativePath);
        fileUtils.downMinioFile(rootPath + "/" + dziZipRelativePath);
        fileUtils.downMinioFile(rootPath + "/" + pageZipRelativePath);
        File pdfFile = new File(rootPath + "/" + pdfRelativePath);
        File htmlZipFile = new File(rootPath + "/" + htmlZipRelativePath);
        File dziZipFile = new File(rootPath + "/" + dziZipRelativePath);
        File slicingZipFile = new File(rootPath + "/" + pageZipRelativePath);*/


        response.setPdfPath(pdfRelativePath);
        response.setHtmlPath(htmlZipRelativePath);
        response.setDziPath(dziZipRelativePath);
        response.setPagesZipPath(pageZipRelativePath);
        response.setEncryptLevel(meetingDatum.getEncryptLevel());
        return response;
    }



}
