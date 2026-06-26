package com.slicing.core;


/**
 * Created with IntelliJ IDEA.
 * Description: 转HTML信息实体类
 * @Author:CHENJH
 * @Date:2019/3/2 13:37
 */
public class HTMLConvertInfo {


    /***
     * 文件上传根路径
     */
    private String uploadRootPath;

    /***
     * HTML文件夹相对地址
     */
    private String htmlFolderPath;

    /***
     * 文件存放相对地址
     */
    private String sourceFilePath;

    /***
     * 文件名称
     */
    private String sourceFileName;

    /***
     * 文件后缀
     */
    private String sourceSuffix;


    /***
     * 会议资料ID
     */
    private String meetingDatumId;

    /***
     * 转换过程中的错误信息/成功信息
     */
    private String message;


    /***
     * 该文件完成后的回调地址
     */
    private String callbakUrl;

    /***
     * HTML高度
     */
    private Integer htmlHiget;

    /***
     * HTML宽度
     */
    private Integer htmlwidth;




    public HTMLConvertInfo() {
    }


    public HTMLConvertInfo(String uploadRootPath, String sourceFilePath, String sourceFileName, String sourceSuffix,  String meetingDatumId, String callbakUrl, String htmlFolderPath, Integer htmlHiget, Integer htmlwidth) {
        this.uploadRootPath = uploadRootPath;
        this.sourceFilePath = sourceFilePath;
        this.sourceFileName = sourceFileName;
        this.sourceSuffix = sourceSuffix;
        this.meetingDatumId = meetingDatumId;
        this.callbakUrl = callbakUrl;
        this.htmlFolderPath = htmlFolderPath;
        this.htmlHiget = htmlHiget;
        this.htmlwidth = htmlwidth;
    }

    public String getUploadRootPath() {
        return uploadRootPath;
    }

    public void setUploadRootPath(String uploadRootPath) {
        this.uploadRootPath = uploadRootPath;
    }

    public String getSourceFilePath() {
        return sourceFilePath;
    }

    public void setSourceFilePath(String sourceFilePath) {
        this.sourceFilePath = sourceFilePath;
    }

    public String getSourceFileName() {
        return sourceFileName;
    }

    public void setSourceFileName(String sourceFileName) {
        this.sourceFileName = sourceFileName;
    }

    public String getSourceSuffix() {
        return sourceSuffix;
    }

    public void setSourceSuffix(String sourceSuffix) {
        this.sourceSuffix = sourceSuffix;
    }

    public Integer getHtmlHiget() {
        return htmlHiget;
    }

    public void setHtmlHiget(Integer htmlHiget) {
        this.htmlHiget = htmlHiget;
    }

    public Integer getHtmlwidth() {
        return htmlwidth;
    }

    public void setHtmlwidth(Integer htmlwidth) {
        this.htmlwidth = htmlwidth;
    }

    public String getMeetingDatumId() {
        return meetingDatumId;
    }

    public String getHtmlFolderPath() {
        return htmlFolderPath;
    }

    public void setHtmlFolderPath(String htmlFolderPath) {
        this.htmlFolderPath = htmlFolderPath;
    }

    public HTMLConvertInfo setMeetingDatumId(String meetingDatumId) {
        this.meetingDatumId = meetingDatumId;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public String setMessage(String message) {
        this.message = message;
        return message;
    }

    public String getCallbakUrl() {
        return callbakUrl;
    }

    public HTMLConvertInfo setCallbakUrl(String callbakUrl) {
        this.callbakUrl = callbakUrl;
        return this;
    }


}
