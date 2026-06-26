package com.deskmedia.base;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.enums.SqlMethod;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.reflect.GenericTypeUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.deskmedia.business.other.mapper.BaseExtendMapper;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import com.deskmedia.utils.GenericityUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.binding.MapperMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通用service实现
 *
 * @author CJ -> 2018/8/3 15:39
 */
@Slf4j
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements BaseService<T> {

    @Autowired
    protected BaseMapper<T> baseMapper;

    @Autowired
    private BaseExtendMapper baseExtendMapper;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    public boolean save(T entity) {

        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(DatabaseAfterTransactionEvent.Action.CREATE, getRealGenericsClass(), entity));
        }

        return SqlHelper.retBool(this.getBaseMapper().insert(entity));
    }

    @Transactional(
            rollbackFor = {Exception.class}
    )
    @Override
    public boolean saveBatch(Collection<T> entityList, int batchSize) {
        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action createAction = DatabaseAfterTransactionEvent.Action.CREATE;
            entityList.stream().filter(o -> o instanceof DatabaseAfterTransactionEvent.Mark).forEach(o -> applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(createAction, realGenericsClass, o)));
        }

        return SqlHelper.retBool(this.getBaseMapper().insert(entityList, batchSize).size());
    }

    @Override
    public boolean update(T entity, Wrapper<T> updateWrapper) {
        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action createAction = DatabaseAfterTransactionEvent.Action.UPDATE;
            List<T> list = this.list(updateWrapper);
            list.parallelStream().filter(e -> e instanceof BaseEntity).map(e -> (BaseEntity) e).forEach(e -> applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(createAction, realGenericsClass, e)));
        }
        return SqlHelper.retBool(this.getBaseMapper().update(entity, updateWrapper));
    }

    @Override
    public boolean updateById(T entity) {
        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action createAction = DatabaseAfterTransactionEvent.Action.UPDATE;
            applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(createAction, realGenericsClass, entity));
        }
        return SqlHelper.retBool(this.getBaseMapper().updateById(entity));
    }

    @Override
    public boolean updateBatchById(Collection<T> entityList, int batchSize) {
        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action createAction = DatabaseAfterTransactionEvent.Action.UPDATE;
            List<T> list = this.listByIds(entityList.stream().map(e -> {
                BaseEntity baseEntity = (BaseEntity) e;
                return baseEntity.getPkid();
            }).collect(Collectors.toSet()));
            list.parallelStream().filter(e -> e instanceof BaseEntity).map(e -> (BaseEntity) e).forEach(e -> applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(createAction, realGenericsClass, e)));
        }

        String sqlStatement = this.getSqlStatement(SqlMethod.UPDATE_BY_ID);
        return this.executeBatch(entityList, batchSize, (sqlSession, entity) -> {
            MapperMethod.ParamMap<T> param = new MapperMethod.ParamMap();
            param.put("et", entity);
            sqlSession.update(sqlStatement, param);
        });
    }

    public boolean saveOrUpdate(T entity) {
        Class<T> entityClass = null;
        try {
            entityClass = (Class<T>) GenericityUtils.getClass(this);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        TableInfo tableInfo = TableInfoHelper.getTableInfo(entityClass);
        Assert.notNull(tableInfo, "error: can not execute. because can not find cache of TableInfo for entity!", new Object[0]);
        String keyProperty = tableInfo.getKeyProperty();
        Assert.notEmpty(keyProperty, "error: can not execute. because can not find column for id from entity!", new Object[0]);
        Object idVal = tableInfo.getPropertyValue(entity, tableInfo.getKeyProperty());
        if (!StringUtils.checkValNull(idVal) && !Objects.isNull(this.getById((Serializable) idVal))) {
            return this.updateById(entity);
        } else {
            return this.save(entity);
        }
    }

    @Override
    public boolean removeById(Serializable id) {
        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action actionType = DatabaseAfterTransactionEvent.Action.DELETE;

            List<T> deleteData = listByIds(Collections.singleton(id));
            applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(actionType, getRealGenericsClass(), deleteData));
        }
        return SqlHelper.retBool(this.getBaseMapper().deleteById(id));
    }

    @Override
    public boolean removeById(T entity) {
        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (entity instanceof BaseEntity && DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action actionType = DatabaseAfterTransactionEvent.Action.DELETE;
            BaseEntity baseEntity = (BaseEntity) entity;
            List<T> deleteData = listByIds(Collections.singleton(baseEntity.getPkid()));
            applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(actionType, getRealGenericsClass(), deleteData));
        }
        return SqlHelper.retBool(this.getBaseMapper().deleteById(entity));
    }


    @Override
    public boolean remove(Wrapper<T> queryWrapper) {
        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (queryWrapper.getEntity() instanceof BaseEntity && DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action actionType = DatabaseAfterTransactionEvent.Action.DELETE;
            BaseEntity baseEntity = (BaseEntity) queryWrapper.getEntity();
            List<T> deleteData = listByIds(Collections.singleton(baseEntity.getPkid()));
            applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(actionType, getRealGenericsClass(), deleteData));
        }
        return SqlHelper.retBool(this.getBaseMapper().delete(queryWrapper));
    }

    @Override
    public boolean removeByIds(Collection<?> list) {
        if (list != null) {
            list = CollUtil.removeNull(list);
        }
        if (list == null || list.isEmpty()) {
            return true;
        }
        //发布数据提交事件
        Class<T> realGenericsClass = getRealGenericsClass();
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action actionType = DatabaseAfterTransactionEvent.Action.DELETE;
            // 将集合转换为 Serializable 类型
            @SuppressWarnings("unchecked")
            Collection<? extends Serializable> idList = (Collection<? extends Serializable>) list;

            List<T> deleteData = listByIds(idList);
            applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(actionType, getRealGenericsClass(), deleteData));
        }

        return CollectionUtils.isEmpty(list) ? false : SqlHelper.retBool(this.getBaseMapper().deleteByIds(list));
    }

    @Override
    public Integer selectNextMaxSort() {

        Integer maxSort = ConstKit.DEFAULT_SORT;

        try {

            Class<T> entityClass = (Class<T>) GenericityUtils.getClass(this);

            TableName annotation = entityClass.getAnnotation(TableName.class);

            maxSort = baseExtendMapper.selectNextMaxSort(annotation.value());

        } catch (ClassNotFoundException e) {

            e.printStackTrace();
        }

        return maxSort;

    }

    @Override
    public Long selectNextMaxSortLong() {

        Long maxSort = Integer.valueOf(ConstKit.DEFAULT_SORT).longValue();

        try {

            Class<T> entityClass = (Class<T>) GenericityUtils.getClass(this);

            TableName annotation = entityClass.getAnnotation(TableName.class);

            maxSort = baseExtendMapper.selectNextMaxSortLong(annotation.value());

        } catch (ClassNotFoundException e) {

            e.printStackTrace();
        }

        return maxSort;


    }

    /**
     * 获取真实的泛型类型
     *
     * @return java.lang.Class<T>
     * @author chenjc
     * @date 2024/2/23 14:05
     */
    protected Class<T> getRealGenericsClass() {

        Class<? extends BaseServiceImpl> aClass = this.getClass();
        Type genericSuperclass = aClass.getGenericSuperclass();
        ParameterizedType parameterizedType = (ParameterizedType) genericSuperclass;
        Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
        Type genericType = actualTypeArguments[1];
        Class<T> clazz = (Class<T>) genericType;
        return clazz;
    }


    @Override
    public Map<String, T> getMapByIds(Collection<? extends Serializable> idList) {

        if (idList != null) {
            idList = idList.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        }

        if (CollUtil.isEmpty(idList)) {
            return new HashMap<>();
        }

        List<T> list = this.getBaseMapper().selectBatchIds(idList);

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }

        return list.stream()
                .collect(Collectors.toMap(
                        item -> ((BaseEntity) item).getPkid(), // 提取ID的方法
                        item -> item, // 映射到对象本身
                        (d1, d2) -> d1
                ));
    }

    @Override
    public Map<String, T> listMapByWrapper(Wrapper<T> queryWrapper) {
        List<T> list = baseMapper.selectList(queryWrapper);

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }

        return list.stream()
                .collect(Collectors.toMap(
                        item -> ((BaseEntity) item).getPkid(), // 提取ID的方法
                        item -> item, // 映射到对象本身
                        (d1, d2) -> d1
                ));
    }

    @Override
    public void removePhysicalByIds(Collection<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }

        Class<T> realGenericsClass = getRealGenericsClass();
        if (realGenericsClass.isAssignableFrom(BaseEntity.class)) {
            throw new RuntimeException("未知的数据库实体类，class=" + realGenericsClass.getName());
        }
        String tableName = Optional.ofNullable(realGenericsClass.getAnnotation(TableName.class)).map(TableName::value).orElse(null);
        if (StrUtil.isBlank(tableName)) {
            throw new RuntimeException("未知的表，class=" + realGenericsClass.getName());
        }

        //发布数据提交事件
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action actionType = DatabaseAfterTransactionEvent.Action.DELETE;

            //获取被删除数据
            List<T> deleteData = listByIds(ids);
            applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(actionType, getRealGenericsClass(), deleteData));
        }

        baseExtendMapper.deletePhysicalByFieldValues(tableName, BaseEntity.PRIMARY_KEY_COLUMN_NAME, ids);
    }

    @Override
    public void removePhysicalByFieldValues(String fieldName, Collection<?> fileValues) {
        if (CollUtil.isEmpty(fileValues)) {
            return;
        }

        Class<T> realGenericsClass = getRealGenericsClass();
        if (realGenericsClass.isAssignableFrom(BaseEntity.class)) {
            throw new RuntimeException("未知的数据库实体类，class=" + realGenericsClass.getName());
        }
        String tableName = Optional.ofNullable(realGenericsClass.getAnnotation(TableName.class)).map(TableName::value).orElse(null);
        if (StrUtil.isBlank(tableName)) {
            throw new RuntimeException("未知的表，class=" + realGenericsClass.getName());
        }

        Field field = null;
        try {
            field = realGenericsClass.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        TableField columnAnnotation = field.getAnnotation(TableField.class);
        String databaseColumName = Optional.ofNullable(columnAnnotation).map(TableField::value).orElse(StrUtil.toUnderlineCase(fieldName));

        //发布数据提交事件
        if (DatabaseAfterTransactionEvent.Mark.class.isAssignableFrom(realGenericsClass)) {
            DatabaseAfterTransactionEvent.Action actionType = DatabaseAfterTransactionEvent.Action.DELETE;

            //获取被删除数据
            List<T> deleteData = list(new QueryWrapper<T>().in(fieldName, fileValues));

            applicationEventPublisher.publishEvent(new DatabaseAfterTransactionEvent(actionType, getRealGenericsClass(), deleteData));
        }


        baseExtendMapper.deletePhysicalByFieldValues(tableName, databaseColumName, fileValues);
    }

    public List<T> listByIds(Collection<? extends Serializable> idList){

        if(CollUtil.isEmpty(idList)){
            return new ArrayList<>();
        }
        return super.listByIds(idList);
    }

}

