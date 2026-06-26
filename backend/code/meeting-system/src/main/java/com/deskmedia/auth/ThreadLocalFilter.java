package com.deskmedia.auth;

import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.UserType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * 用于处理当前请求线程的局部变量信息
 * @author chenjc
 * @date 2024/1/4 11:11
 */
public class ThreadLocalFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {

        try{

            HttpServletRequest request = (HttpServletRequest) servletRequest;
            String tenantId = request.getHeader(ConstKit.HEADER_TENANT);

            Object principal = Optional.ofNullable(SecurityContextHolder.getContext()).map(SecurityContext::getAuthentication).map(Authentication::getPrincipal).orElse(null);
            if(principal != null){
                LoginUserDetails loginUserDetails = (LoginUserDetails) principal;
                User user = loginUserDetails.getUser();
                //将登录用户存储到当前线程的局部变量中
                SystemContextHelper.setContextUser(user);
                //将用户的租户信息存储到当前线程的局部变量中
                //超级管理员可以选择不同的租户信息
                Tenant tenant = new Tenant();
                if(User.ADMIN_IDS.contains(user.getPkid())){

                    //如果本次请求没有指定租户则使用数据库中超级管理员默认的租户
                    if(BaseEntity.invalidPrimaryKey(tenantId)){
                        tenant.setPkid(user.getTenantId());
                    }else{
                        tenant.setPkid(tenantId);
                    }
                }
                //非超级管理员自己所在的租户
                else{
                    tenant.setPkid(user.getTenantId());
                }
                SystemContextHelper.setContextTenant(tenant);

            }

            filterChain.doFilter(servletRequest, servletResponse);
        }finally {

            //删除当前线程的局部变量
            SystemContextHelper.removeContextUser();
            SystemContextHelper.removeContextTenant();
        }

    }

}
