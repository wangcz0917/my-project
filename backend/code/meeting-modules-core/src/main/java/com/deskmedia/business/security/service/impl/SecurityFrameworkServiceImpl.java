package com.deskmedia.business.security.service.impl;

import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.security.service.SecurityFrameworkService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.MenuService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

public class SecurityFrameworkServiceImpl implements SecurityFrameworkService {

    @Resource
    private MenuService menuService;

    @Override
    public boolean hasPermission(String permission) {
        return hasAnyPermissions(permission);
    }

    @Override
    public boolean hasAnyPermissions(String... permissions) {
        User user = SystemContextHelper.getContextUser();
        if (user == null) {
            return false;
        }
        return menuService.hasAnyPermissions(user.getPkid(), permissions);
    }

    @Override
    public boolean hasRole(String role) {
        return false;
    }

    @Override
    public boolean hasAnyRoles(String... roles) {
        return false;
    }

    @Override
    public boolean hasScope(String scope) {
        return false;
    }

    @Override
    public boolean hasAnyScopes(String... scope) {
        return false;
    }
}
