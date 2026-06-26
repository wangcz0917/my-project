package com.deskmedia.business.other.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;


@Mapper
public interface BaseExtendMapper {





    /**
     * Created with IntelliJ IDEA.
     * Description: 获取SORT最大值
     * @param tableName 表名
     * @Author:chenjiacheng
     * @Date:2018/11/22 14:56
     */
    Integer selectNextMaxSort(@Param("tableName") String tableName);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取SORT最大值
     * @param tableName 表名
     * @Author:chenjiacheng
     * @Date:2018/11/22 14:56
     */
    Long selectNextMaxSortLong(@Param("tableName") String tableName);

    /**
     * 根据指定属性删除
     * @param tableName
     * @param fieldName
     * @param fieldValues
     * @return java.util.List<T>
     * @author chenjc
     * @date 2024/4/10 17:50
     */
    void deleteByFieldValues(@Param("tableName") String tableName, @Param("fieldName") String fieldName, @Param("fieldValues") Collection<?> fieldValues);

    /**
     * 根据指定字段物理删除数据
     * @param tableName
     * @param fieldName
     * @param fieldValues
     * @return java.util.List<T>
     * @author chenjc
     * @date 2024/4/10 17:50
     */
    void deletePhysicalByFieldValues(@Param("tableName") String tableName, @Param("fieldName") String fieldName, @Param("fieldValues") Collection<?> fieldValues);


}
