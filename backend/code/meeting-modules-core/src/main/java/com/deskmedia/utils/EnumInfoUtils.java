package com.deskmedia.utils;

import com.deskmedia.dto.EnumInfoDTO;
import com.deskmedia.exception.OtherException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

/**
 * @program: MeetingResearch
 * @description: 对枚举操作的工具类
 * @author: YangAoDi
 * @create: 2019-09-04 10:35
 **/
public class EnumInfoUtils {

    private static final Logger logger = LoggerFactory.getLogger(EnumInfoUtils.class);


    /**
     * 枚举类中标识与value转map对象
     * @param enumClass
     * @return java.util.Map<java.lang.String,java.lang.Object>
     * @author YangAoDi
     * @date 2019/9/4 11:20
     */
    public static Map<String,Object> getEnumValueMap(Class enumClass){
        return getEnumMap(enumClass,"getValue");
    }

    /**
     * 枚举类中标识code转map对象
     */
    public static Map<String,Object> getEnumCodeMap(Class enumClass){
        return getEnumMap(enumClass,"getCode");
    }

    /**
     * 枚举类中标识name转map对象
     */
    public static Map<String,Object> getEnumNameMap(Class enumClass){
        return getEnumMap(enumClass,"getName");
    }

    /**
     * 枚举类中标识转map对象
     * @param enumClass
     * @return java.util.Map<java.lang.String,java.lang.Object>
     * @author Yuanlx
     * @date 2023/2/13 11:20
     */
    public static Map<String,Object> getEnumMap(Class enumClass,String methodName){
        Map<String, Object> stringObjectHashMap = new HashMap<>();
        // 获取枚举类的常量值
        Enum[] enumConstants = (Enum[]) enumClass.getEnumConstants();
        // 转换成数组
        List<Enum> enums = Arrays.asList(enumConstants);
        // 反射得到枚举类中的方法
        Method getMethod = null;
        try {
            getMethod = enumClass.getMethod(methodName);
        } catch (NoSuchMethodException e) {
            return stringObjectHashMap;
        }
        // 循环数组得到枚举的类型
        for (Enum enumOne : enums) {
            try {
                // 枚举类中的标识
                String name = (enumOne).name();
                // 枚举类中的标识Code值
                Object invoke = getMethod.invoke(enumOne);
                // 放入map对象
                stringObjectHashMap.put(name,invoke);
            } catch (IllegalAccessException e) {
                throw new OtherException("获取枚举类中数据失败！");
            } catch (InvocationTargetException e) {
                throw new OtherException("获取枚举类中数据失败！");
            }
        }
        return stringObjectHashMap;
    }

    /**
     * 获取枚举类并返回EnumInfo对象Value值
     * @param enumName
     * @param enumClass
     * @return com.deskmedia.core.entity.other.EnumInfo
     * @author yezhendong
     * @date 2019/9/4
     */
    public static EnumInfoDTO getEnumValueMap(String enumName, Class enumClass){
        EnumInfoDTO enumInfoDTO = new EnumInfoDTO().setName(enumName);
        enumInfoDTO.setEnums(getEnumValueMap(enumClass));
        return enumInfoDTO;
    }

    /**
     * 获取枚举类并返回EnumInfo对象Code值
     */
    public static EnumInfoDTO getEnumCodeMap(String enumName, Class enumClass){
        EnumInfoDTO enumInfoDTO = new EnumInfoDTO().setName(enumName);
        enumInfoDTO.setEnums(getEnumCodeMap(enumClass));
        return enumInfoDTO;
    }

    /**
     * 获取枚举类并返回EnumInfo对象Name值
     */
    public static EnumInfoDTO getEnumNameMap(String enumName, Class enumClass){
        EnumInfoDTO enumInfoDTO = new EnumInfoDTO().setName(enumName);
        enumInfoDTO.setEnums(getEnumNameMap(enumClass));
        return enumInfoDTO;
    }


    /**
     * 根据枚举值获取枚举
     * 该方法要求被访问枚举类有一个名为value的属性
     * @author chenjiacheng
     * @since 2020/6/3 14:26
     * @param value
     * @param classes
     * @return T
     */
    public static <T>T getEnumByValue(Object value, Class<T> classes){

        if(value == null){
            return null;
        }

        try{

            Enum[] enumConstants = (Enum[]) classes.getEnumConstants();

            for(int i = 0, len = enumConstants.length; i < len; i++){

                Enum enumConstant = enumConstants[i];

                Field field = classes.getDeclaredField("value");
                field.setAccessible(true);

                if(value.equals(field.get(enumConstant))){
                    return (T) enumConstant;
                }
            }

        }catch (Exception e){
            logger.error("获取枚举信息失败", e);
        }

        return null;
    }

    /**
     * 根据枚举值类型获取枚举列表
     * @author chenjiacheng
     * @since 2020/6/3 14:26
     * @param classes
     * @return List<T>
     */
    public static <T> List<T> getEnums(Class<T> classes){

        try{
            return (List<T>) Arrays.asList((Enum[]) classes.getEnumConstants());
        }catch (Exception e){
            logger.error("获取枚举信息失败", e);
        }

        return new ArrayList<>();
    }

}
