package com.deskmedia.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;


@Data
@Accessors(chain = true)
public class DatumUploadFileDTO {

    private String sourceName;
    private String uploadName;
    private String suffix;
    private Long size;
    private String path;
    private String fileFormatId;


    /**
     * 文件所属目录路径，根据该属性提供的路径一级级创建目录
     */
    private List<String> catalogues;

    /**
     * 外部系统文件id，该字段的会同时保存到会议资料表和资料表
     * @see com.deskmedia.business.meeting.entity.MeetingDatum#setNo(String)
     * @see com.deskmedia.business.meeting.entity.Datum#setExternalKey(String)
     */
    private String fileGuid;

    /**
     * 文件密级
     */
    private Integer encryptLevel;

}
