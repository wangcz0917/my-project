package com.deskmedia.api.system.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleMenuPermissionRespVO {

    /**
     * 后台管理菜单
     */
    private List<RoleMenuPermissionRespVO.MenuVO> systemMenus;

    /**
     * 客户端菜单
     */
    private List<RoleMenuPermissionRespVO.MenuVO> clientMenus;

    /**
     * 选中的菜单id集合
     */
    private Set<String> menuIds;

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

        private Set<String> menuIds;

        private List<RoleMenuPermissionRespVO.MenuVO> children;
    }

}
