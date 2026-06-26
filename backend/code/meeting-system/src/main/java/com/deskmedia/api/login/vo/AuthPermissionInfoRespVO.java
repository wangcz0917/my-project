package com.deskmedia.api.login.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthPermissionInfoRespVO {

    private UserVO user;

    private Set<String> roles;

    private Set<String> permissions;

    private List<MenuVO> menus;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserVO {

        private String pkid;

        private String nickname;

        private String avatarPath;

        private String deptNames;

        private String company;

        private String userRank;

        private String phone;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MenuVO {

        private String pkid;

        private String externalKey;

        private String code;

        private String name;

        private String icon;

        private String parentId;

        private String path;

        private String component;

        private String componentName;

        private Boolean visible;

        private Boolean alwaysShow;

        private String permission;

        /**
         * 子路由
         */
        private List<MenuVO> children;

    }
}
