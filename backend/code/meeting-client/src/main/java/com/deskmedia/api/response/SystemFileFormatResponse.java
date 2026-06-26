package com.deskmedia.api.response;

import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.Map;


@Data
@Accessors(chain = true)
public class SystemFileFormatResponse extends BaseResponse{

    private String id;
    private String name;
    private String bigIcon;
    private String littleIcon;
    private String extensionName;
    private Integer limit;
    private Integer model;
    private Long maxSize;
    private Integer sourceViewMethod;
    private Integer pageTurnMethod;
    private Integer demonstrateMode;
    private Long updateTime;


    public static SystemFileFormatResponse entityTo(FileFormat fileFormat){
        SystemFileFormatResponse response = new SystemFileFormatResponse();
        response.setId(fileFormat.getPkid());
        response.setName(fileFormat.getName());
        response.setBigIcon(fileFormat.getBigIcon());
        response.setLittleIcon(fileFormat.getSmallIcon());
        response.setExtensionName(fileFormat.getExtension());
        response.setLimit(fileFormat.getLimitOperate());
        response.setModel(fileFormat.getModel());
        response.setMaxSize(fileFormat.getMaxSize());
        response.setSourceViewMethod(fileFormat.getSourceViewMethod());
        response.setPageTurnMethod(fileFormat.getPageTurnMethod());
        response.setDemonstrateMode(fileFormat.getDemonstrateMode());
        response.setUpdateTime(fileFormat.getUpdateTime().getTime());
        return response;
    }
}
