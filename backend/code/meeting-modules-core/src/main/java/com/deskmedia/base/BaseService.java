package com.deskmedia.base;

/**
 * 通用service
 *
 * @author CJ -> 2018/8/3 15:39
 */

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface BaseService<T> extends IService<T> {

    boolean save(T entity);

    /**
     * 批量插入
     *
     * @param entityList
     * @return
     */
    default boolean saveBatch(Collection<T> entityList) {
        return this.saveBatch(entityList, 1000);
    }

    boolean saveBatch(Collection<T> entityList, int batchSize);

    default boolean update(Wrapper<T> updateWrapper) {
        return this.update(null, updateWrapper);
    }

    boolean update(T entity, Wrapper<T> updateWrapper);

    boolean updateById(T entity);

    default boolean updateBatchById(Collection<T> entityList) {
        return this.updateBatchById(entityList, 1000);
    }

    boolean updateBatchById(Collection<T> entityList, int batchSize);

    boolean saveOrUpdate(T entity);

    boolean removeById(Serializable id);

    boolean removeById(T entity);

    boolean remove(Wrapper<T> queryWrapper);

    boolean removeByIds(Collection<?> list);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取最大排序号
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 14:47
     */
    Integer selectNextMaxSort();

    /**
     * 获取最大排序号
     *
     * @return java.lang.Long
     * @author chenjc
     * @date 2023/8/24 11:01
     */
    Long selectNextMaxSortLong();

    Map<String, T> getMapByIds(Collection<? extends Serializable> idList);

    Map<String, T> listMapByWrapper(Wrapper<T> queryWrapper);

    /**
     * 物理删除，根据指定主键
     *
     * @param ids
     * @return java.util.List<T>
     * @author chenjc
     * @date 2024/4/10 17:50
     */
    void removePhysicalByIds(Collection<String> ids);

    /**
     * 物理删除，根据指定属性及属性值
     *
     * @param fieldName
     * @param fileValues
     * @return java.util.List<T>
     * @author chenjc
     * @date 2024/4/10 17:50
     */
    void removePhysicalByFieldValues(String fieldName, Collection<?> fileValues);

    /**
     * 根据id获取列表
     * @param idList
     * @return java.util.List<T>
     * @author chenjc
     * @date 2025-01-02 15:33
     */
    List<T> listByIds(Collection<? extends Serializable> idList);

}
