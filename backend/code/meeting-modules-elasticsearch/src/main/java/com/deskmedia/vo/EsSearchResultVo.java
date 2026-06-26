package com.deskmedia.vo;


import lombok.Data;

@Data
public class EsSearchResultVo {


    private String id;
    private String title;
    private Integer type;
    private Long createTime;
    private String suffix;
    private String commentObjectType;
    private Integer encryptLevel;

}
