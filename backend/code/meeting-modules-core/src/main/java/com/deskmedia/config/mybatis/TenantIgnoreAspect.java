package com.deskmedia.config.mybatis;

import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TenantIgnoreAspect {
    @Before("@annotation(IgnoreTenantIsolate)")
    public void before() {
        TenantContext.setIgnoreTenant(false);
    }

    @After("@annotation(IgnoreTenantIsolate)")
    public void after() {
        TenantContext.clear();
    }
}
