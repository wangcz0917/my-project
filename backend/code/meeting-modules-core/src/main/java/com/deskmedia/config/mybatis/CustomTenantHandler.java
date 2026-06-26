package com.deskmedia.config.mybatis;

import cn.hutool.core.util.ClassUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.deskmedia.base.BaseTenantEntity;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CustomTenantHandler implements TenantLineHandler {

    /**
     * //     * 实体类所在包
     * //
     */
    private static final String SCAN_ENTITY_PACKAGE = "com.deskmedia.business";

    /**
     * 租户实体类基类
     */
    private static final Class<BaseTenantEntity> SCAN_ENTITY_BASE_CLASS = BaseTenantEntity.class;

    @Override
    public Expression getTenantId() {
        // 假设有一个租户上下文，能够从中获取当前用户的租户
        Tenant tenant = SystemContextHelper.getContextTenant();
        if (tenant == null) {
            throw new IllegalStateException("未找到租户 ID");
        }
        // 返回租户ID的表达式，LongValue 是 JSQLParser 中表示 bigint 类型的 class
        return new StringValue(tenant.getPkid());
    }

    @Override
    public String getTenantIdColumn() {
        return "tenant_id";
    }

    @Override
    public boolean ignoreTable(String tableName) {
        User user = SystemContextHelper.getContextUser();
        if (user == null) {
            return true;
        }
        Set<Class<?>> tenantUnderClassSet = ClassUtil.scanPackageBySuper(SCAN_ENTITY_PACKAGE, SCAN_ENTITY_BASE_CLASS);
        Set<String> tenantTableNameSet = tenantUnderClassSet.parallelStream().filter(aClass -> aClass.isAnnotationPresent(TableName.class)).map(aClass -> {
            TableName table = aClass.getDeclaredAnnotation(TableName.class);
            return table.value();
        }).collect(Collectors.toSet());
        // 动态判断是否忽略租户
        return TenantContext.isIgnoreTenant() && !tenantTableNameSet.contains(tableName);
    }
}
