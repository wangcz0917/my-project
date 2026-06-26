package com.deskmedia.annotation;

import co.elastic.clients.elasticsearch._types.SortOrder;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记去重属性 仅第一个属性有效
 * @author chenjc
 * @date 2024/2/21 17:19
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD })
public @interface EsDistinctField {


}
