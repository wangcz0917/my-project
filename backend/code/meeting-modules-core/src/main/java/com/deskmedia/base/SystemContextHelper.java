package com.deskmedia.base;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;

/**
 * 系统上下文信息
 * @author chenjc
 * @date 2023/11/4 16:22
 */
public class SystemContextHelper {

    private static final ThreadLocal<User> userThreadLocal = new TransmittableThreadLocal<>();
    private static final ThreadLocal<Tenant> tenantThreadLocal = new TransmittableThreadLocal<>();


    public static void setContextUser(User user){
        userThreadLocal.set(user);
    }

    public static User getContextUser(){
        return userThreadLocal.get();
    }

    public static void removeContextUser(){
        userThreadLocal.remove();
    }


    public static void setContextTenant(Tenant tenant){
        tenantThreadLocal.set(tenant);
    }

    public static Tenant getContextTenant(){
        return tenantThreadLocal.get();
    }

    public static void removeContextTenant(){
        tenantThreadLocal.remove();
    }


}
