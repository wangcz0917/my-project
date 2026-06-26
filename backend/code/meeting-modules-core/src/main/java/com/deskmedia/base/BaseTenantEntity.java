package com.deskmedia.base;


import cn.hutool.core.util.ClassUtil;
import cn.hutool.core.util.ReflectUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Set;


/**
 * 所有租户下级数据表的实体类的基类
 * 这个类的所有子类对应的表中必须含有租户id字段
 * 这个类的所有子类对应的表将被租户拦截器拦截以过滤非当前租户数据
 * @see com.deskmedia.config.mybatis.TenantIsolateInterceptor
 * @author chenjc
 * @date 2024/1/2 14:02
 */
@Data
@FieldNameConstants
public class BaseTenantEntity extends BaseEntity{


    /**
     * 租户id 字段名
     */
    public static final String TENANT_ID_COLUMN = "tenant_id";

    /**
     * 租户id
     */
    @TableField(TENANT_ID_COLUMN)
    protected String tenantId;

    public static void main(String[] args) {

        Set<Class<?>> classSet = ClassUtil.scanPackageBySuper("com.deskmedia.business", BaseTenantEntity.class);

        classSet.forEach(aClass -> {
            TableName annotation = aClass.getAnnotation(TableName.class);
            System.out.println("update "+annotation.value()+" set tenant_id = '00000000000000000000000000000001' WHERE tenant_id = '1';");
        });
    }

}
