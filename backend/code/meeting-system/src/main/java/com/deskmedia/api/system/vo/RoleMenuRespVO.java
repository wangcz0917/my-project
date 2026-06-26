package com.deskmedia.api.system.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleMenuRespVO {

    private String pkid;

    private String name;

    private String permission;

    private Integer category;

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

}
