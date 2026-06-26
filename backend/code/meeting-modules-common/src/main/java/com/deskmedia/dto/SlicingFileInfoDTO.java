package com.deskmedia.dto;

import lombok.Data;

@Data
public class SlicingFileInfoDTO {

    /**
     * 会议id
     */
    private String meetingId;
    /**
     * 会议资料id
     */
    private String meetingDatumId;
    /**
     * 文件存储名
     */
    private String fileName;
    /**
     * 是否切图
     */
    private Boolean isSlicing;
    /**
     * 是否包含密码
     */
    private Boolean hasPassword;
    /**
     * 密码
     */
    private String password;
    /**
     * 源文件名
     */
    private String title;
    /**
     * 源文件相对路径
     */
    private String initPath;
    /**
     * 是否红头文件
     */
    private Boolean hasRedHeaderFile;
    /**
     * 文件处理方式 指的是对应文件格式选择的期望处理方式
     */
    private Integer processMethod;
    /**
     * pdf转换方式，指的是如何把文件转换为pdf
     */
    private Integer pdfConvertType;
    /**
     * 文件是否加密
     */
    private Boolean isEncrypt;
}
