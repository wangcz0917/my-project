package com.deskmedia.aop;


import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseTenantEntity;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.exception.OtherException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 实体类公共属性设置切面
 * @author chenjc
 * @date 2023/11/15 16:05
 */
@Slf4j
@Aspect
@Component
public class DataCommonFieldAspect {

    //插入方法切面
    @Pointcut("execution(* com.deskmedia.base.BaseMapper.insert*(..))")
    public void insert(){
    }

    @Pointcut("execution (* com.deskmedia.base.BaseService.save*(..))")
    public void save(){
    }

    //更新方法切面
    @Pointcut("execution(* com.deskmedia.base.BaseMapper.update*(..))")
    public void update(){
    }

    /**
     * 向数据库插入数据时执行
     * @param p
     * @return void
     * @author chenjc
     * @date 2023/11/15 13:32
     */
    @Before(value = "insert() || save()")
    public void insertBefore(JoinPoint p) {
        Object[] args = p.getArgs();
        if(args != null && args.length != 0 && args[0] != null){
            Object param = args[0];
            //批量插入
            if(List.class.isAssignableFrom(param.getClass())){

                List paramList = (List) param;
                if(paramList.size() != 0 && paramList.get(0) instanceof BaseEntity){
                    paramList.forEach(entity -> setCommonProperty((BaseEntity) entity, true));
                }

            }
            //单个插入
            else{
                if(param instanceof BaseEntity){
                    setCommonProperty((BaseEntity) param, true);
                }
            }
        }
    }



    /**
     * 更新数据库数据时执行
     * @param p
     * @return void
     * @author chenjc
     * @date 2023/11/15 13:34
     */
    @Before(value = "update()")
    public void updateBefore(JoinPoint p) {
        Object[] args = p.getArgs();
        if(args != null && args.length != 0 && args[0] != null && args[0] instanceof BaseEntity){
            setCommonProperty((BaseEntity) args[0], false);
        }
    }


    /**
     * 设置实体类功能字段公共属性
     * @param entity
     * @return void
     * @author chenjc
     * @date 2023/11/4 16:07
     */
    public void setCommonProperty(BaseEntity entity, boolean isInsert){

        Date nowDate = new Date();
        //当前租户id
        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);
        //当前用户
        User contextUser = SystemContextHelper.getContextUser();

        if(contextUser == null){
            contextUser = new User();
            log.warn("设置实体类公共属性时，未获取到当前用户信息");
        }

        if(isInsert){
            if(entity.getCreateTime() == null){
                entity.setCreateTime(nowDate);
            }
            if(entity.getUpdateTime() == null){
                entity.setUpdateTime(nowDate);
            }
            if(entity.getUpdater() == null){
                entity.setUpdater(contextUser.getPkid());
            }
            if(entity.getCreator() == null){
                entity.setCreator(contextUser.getPkid());
            }
            entity.setDeleted(false);

        }else{
            entity.setUpdateTime(nowDate);

            if(entity.getUpdater() == null){
                entity.setUpdater(contextUser.getPkid());
            }
        }


        //如果继承了租户基类类则为租户字段赋值
        if(entity instanceof BaseTenantEntity){

            if(BaseEntity.invalidPrimaryKey(tenantId)){
                //允许日志数据指定或没有租户信息
                if(entity instanceof LogCenter){
                    tenantId = Optional.ofNullable(((LogCenter) entity).getTenantId()).orElse(BaseEntity.PRIMARY_KEY_INVALID_VALUE);
                }else{
                    throw new OtherException("未获取到租户信息");
                }
            }

            BaseTenantEntity tenantBase = (BaseTenantEntity) entity;
            //将当前操作用户的租户id赋予这条数据
            tenantBase.setTenantId(tenantId);
        }


    }

}
