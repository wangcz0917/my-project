package com.deskmedia.api.system.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleMenuListRespVO {

    private List<MenuVO> systemMenus;

    private List<RoleMenuListRespVO.MenuVO> clientMenus;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MenuVO {
        private String pkid;

        private String name;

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

        private List<RoleMenuListRespVO.MenuVO> children;
    }
}
