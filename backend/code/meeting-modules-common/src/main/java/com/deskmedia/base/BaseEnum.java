package com.deskmedia.base;

/**
 * 枚举基础接口
 * 用于声明和统一获取值和名称的方法
 * @Author chenjiacheng
 * @Date 2019/9/5 14:46
 */
public interface BaseEnum<K,V> {

    V getValue();

    BaseEnum setValue(V value);

    K getName();

    BaseEnum setName(K name);


    static <T> T getEnumByValue(Class<T> classes, Object val){

        if(val == null){
            return null;
        }

        if(classes.isEnum()){
            for (T baseEnum : classes.getEnumConstants()) {

                if(baseEnum instanceof BaseEnum){
                    BaseEnum enumConstant = (BaseEnum) baseEnum;
                    if(enumConstant.getValue().equals(val)){
                        return (T) enumConstant;
                    }
                }
            }
        }

        return null;
    }



}
