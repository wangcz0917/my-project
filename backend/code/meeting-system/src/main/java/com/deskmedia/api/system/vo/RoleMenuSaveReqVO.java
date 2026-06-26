package com.deskmedia.api.system.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleMenuSaveReqVO {

    private String pkid;

    @NotEmpty(message = "name不能为空")
    private String name;

    /**
     * 菜单分类：后台系统=1,升降机前端=2
     */
    @NotNull(message = "category不能为空")
    private Integer category;

    @NotEmpty(message = "permission不能为空")
    private String permission;

    private String icon;

    @NotNull(message = "status不能为空")
    private Boolean status;

    private String parentId;

    @NotEmpty(message = "path不能为空")
    private String path;

    private String component;

    private String componentName;

    @NotNull(message = "visible不能为空")
    private Boolean visible;

    @NotNull(message = "alwaysShow不能为空")
    private Boolean alwaysShow;

    @NotNull(message = "sort不能为空")
    private Integer sort;

    @NotNull(message = "type不能为空")
    private Integer type;

}
