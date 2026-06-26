package com.deskmedia.dto;

import com.deskmedia.enumer.config.MeetingParamConfig;
import lombok.Data;

/**
 * 会议资料保存控制信息
 * @author chenjc
 * @date 2024/4/19 15:34
 */
@Data
public class DatumSaveControlInfoDTO {


    /**
     * 会议id
     */
    private String meetingId;

    /**
     * 会议议题id
     */
    private String meetingTopicId;

    /**
     * 会议资料目录id
     */
    private String catalogueId;

    /**
     * 会议资料id
     */
    private String meetingDatumId;

    /**
     * 源会议资料资料id，客户端修改源文件并保存，会产生一份新文件，修改源指向被修改文件
     */
    private String updateSourceId;

    /**
     * 资料id
     */
    private String datumId;

    /**
     * 资料名称，如会议纪要.doc，若不指定则直接使用文件本身的名字，并且如果有重复的情况自动添加去重标识
     */
    private String datumTitle;

    /**
     * 文件介绍
     */
    private String datumMemo;

    /**
     * 是添加还是编辑状态
     */
    private Boolean isEditRemoveFile;

    /**
     * 允许修改的用户id 以英文逗号分隔
     */
    private String modifyUserIds;

    /**
     * 允许查看的用户id 以英文逗号分隔
     */
    private String viewUserIds;

    /**
     * 访问限制：全部用户=1,特定用户=2,
     */
    private Integer accessLimit;
    /**
     * 文件密级
     */
    private Integer encryptLevel;
    /**
     * 是否是红头文件
     */
    private Boolean hasRedHeaderFile;
    /**
     * 是否禁止客户端下载文件
     */
    private Boolean clientNotDownLoad;

    /**
     * 是否清空批注数据
     * 该属性在修改源文件时用到，值为false时将保留批注数据
     */
    private Boolean isRetainCommentData;

    /**
     * 是否清空文件页数据
     * 该属性在修改源文件时用到，值为false时将保留批注数据
     */
    private Boolean isRetainDatumPageData;

    /**
     * 文件是否已被加密
     * 该属性在修改源文件时用到，客户端上传的文件是加密后的文件
     */
    private Boolean isEncrypted;

    /**
     * 会议资料加密配置
     */
    private MeetingParamConfig.DatumEncryptConfig encryptSourceFile;
}
