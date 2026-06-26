package com.deskmedia.auth;

import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SpringSecurity需要的用户详情
 *
 * @author hjh
 * @date 2023/3/1
 */
public class LoginUserDetails implements UserDetails {
    private User user;
    private List<Permission> permissionList;

    public LoginUserDetails(User umsAdmin, List<Permission> permissionList) {
        this.user = umsAdmin;
        this.permissionList = permissionList;
    }

    public User getUser() {
        return this.user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        //返回当前用户的权限
        return permissionList.stream()
                .filter(permission -> permission.getIdentity() != null)
                .map(permission -> new SimpleGrantedAuthority(permission.getIdentity()))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return user.getUserPwd();
    }

    @Override
    public String getUsername() {
        return user.getUserCode();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE;
    }
}
