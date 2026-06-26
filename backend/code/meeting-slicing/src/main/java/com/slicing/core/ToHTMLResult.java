package com.slicing.core;

/**
 * Created with IntelliJ IDEA.
 * Description: 转HTML结果信息
 * @Author:CHENJH
 * @Date:2019/8/9 14:00
 */
public class ToHTMLResult {

    /***
     * 结果状态码（两个状态码：0：成功，1：失败）
     */
    private Integer code;

    /***
     * 结果信息
     */
    private String msg;

    /***
     * 会议资料ID
     */
    private String meetingDatumId;

    /***
     * HTML存放地址
     */
    private String htmlPath;


    public Integer getCode() {
        return code;
    }

    public ToHTMLResult setCode(Integer code) {
        this.code = code;
        return this;
    }

    public String getMsg() {
        return msg;
    }

    public ToHTMLResult setMsg(String msg) {
        this.msg = msg;
        return this;
    }

    public String getMeetingDatumId() {
        return meetingDatumId;
    }

    public ToHTMLResult setMeetingDatumId(String meetingDatumId) {
        this.meetingDatumId = meetingDatumId;
        return this;
    }


    public ToHTMLResult() {

    }

    public String getHtmlPath() {
        return htmlPath;
    }

    public void setHtmlPath(String htmlPath) {
        this.htmlPath = htmlPath;
    }

    private ToHTMLResult(Integer code, String msg, String meetingDatumId, String htmlPath) {

        this.code = code;
        this.msg = msg;
        this.meetingDatumId = meetingDatumId;
        this.htmlPath = htmlPath;
    }

    public static ToHTMLResult success(String meetingDatumId, String htmlPath){
        return new ToHTMLResult(0, "切图成功", meetingDatumId,htmlPath);
    }

    public static ToHTMLResult error(String meetingDatumId, String msg, String htmlPath){
        return new ToHTMLResult(1, msg, meetingDatumId, htmlPath);
    }

}
