package com.deskmedia.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MenuDTO {

    private String pkid;

    private String name;

    private Integer category;

    private String code;

    private String permission;

    private String icon;

    private Boolean status;

    private Integer type;

    private String parentId;

    private String path;

    private String component;

    private String componentName;

    private Boolean visible;

    private Boolean alwaysShow;

    private Integer sort;

    /**
     * 搜索条件
     */
    private String search;

    /**
     * 要查询的菜单id集合
     */
    private Set<String> menuIds;



}
