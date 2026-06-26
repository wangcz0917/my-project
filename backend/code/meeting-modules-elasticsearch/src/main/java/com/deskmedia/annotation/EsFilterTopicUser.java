package com.deskmedia.annotation;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * 标记该索引的数据只有指定的议题用户内能够搜索到
 * 被标记的索引必须包含字段 allow_topic_user_ids
 * @author chenjc
 * @date 2024/2/21 17:19
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD })
public @interface EsFilterTopicUser {

    String fieldName() default "allow_topic_user_ids";

}
