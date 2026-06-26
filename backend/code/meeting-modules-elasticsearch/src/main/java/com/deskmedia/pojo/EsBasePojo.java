package com.deskmedia.pojo;


import cn.hutool.core.util.ClassUtil;
import com.deskmedia.annotation.EsDocument;
import com.deskmedia.vo.EsSearchResultVo;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.SneakyThrows;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class EsBasePojo {

    public static String getTenantIndexName(String tenantId, Class<? extends EsBasePojo> indexClass){
        EsDocument annotation = indexClass.getAnnotation(EsDocument.class);
        return annotation.indexName().concat("_").concat(tenantId);
    }

    /**
     * 所有索引名列表
     * 通过反射获取所有标记{@link com.deskmedia.annotation.EsDocument}
     */
    public static Set<String> getEsAllIndexNames(){

        Class<EsBasePojo> esBasePojoClass = EsBasePojo.class;
        String name = esBasePojoClass.getPackage().getName();
        //获取实体类所在包下，所有租户基类的子类
        Set<Class<?>> tenantUnderClassSet = ClassUtil.scanPackageBySuper(name, esBasePojoClass);
        //租户下级实体类对应的表名
        Set<String> esDocumentSet = tenantUnderClassSet.parallelStream().filter(aClass -> aClass.isAnnotationPresent(EsDocument.class)).map(aClass -> {
            EsDocument esDocument = aClass.getDeclaredAnnotation(EsDocument.class);
            return esDocument.indexName();
        }).collect(Collectors.toSet());
        return esDocumentSet;
    }

    /**
     *
     * 获取属性的json别名
     */
    @SneakyThrows
    public static String getJsonPropertyValue(Class<?> classes, String fieldName){
        Field declaredField = classes.getDeclaredField(fieldName);
        JsonProperty annotation = declaredField.getAnnotation(JsonProperty.class);
        return annotation.value();
    }

    /**
     * 将对象转为Vo对象
     * @param
     * @return com.deskmedia.vo.EsSearchResultVo
     * @author chenjc
     * @date 12/7/2024 14:25
     */
    public abstract EsSearchResultVo pojoToSearchResultVo();





}
