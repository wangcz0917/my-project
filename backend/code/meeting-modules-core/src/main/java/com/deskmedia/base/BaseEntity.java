package com.deskmedia.base;

import cn.hutool.core.util.ClassUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.*;
import com.deskmedia.utils.UUIDUtils;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.util.Date;
import java.util.Set;

/**
 * Created with IntelliJ IDEA.
 * Description: 实体层层基础类
 *
 * @Author:chenjiacheng
 * @Date: 9:51
 */
@Data
@FieldNameConstants
public class BaseEntity implements Serializable {

    /***
     * 0表示无效的主键值，等价于null或空字符串
     */
    public static final String PRIMARY_KEY_INVALID_VALUE = "0";

    /***
     * 主键列名
     */
    public static final String PRIMARY_KEY_COLUMN_NAME = "pkid";


    @TableId(type = IdType.ASSIGN_UUID)
    protected String pkid;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    protected Date createTime;

    /**
     * 创建人id
     */
    @TableField(value = "creator")
    protected String creator;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    protected Date updateTime;

    /**
     * 更新人id
     */
    @TableField(value = "updater")
    protected String updater;

    /**
     * 是否删除
     */
    @TableLogic
    @TableField(value = "deleted")
    protected Boolean deleted;

    /**
     * 赋予自身主键
     * @author chenjc
     * @date 6/9/2024 17:54
     */
    public void setSelfPrimaryKey(){
        this.setPkid(UUIDUtils.getUUID());
    }


    /**
     * 验证id是否为无效值
     *
     * @param id
     * @return boolean
     * @author chenjc
     * @date 2023/9/25 11:30
     */
    public static boolean invalidPrimaryKey(String id) {
        return !validPrimaryKey(id);
    }


    /**
     * 验证id是否为有效值
     *
     * @param id
     * @return boolean
     * @author chenjc
     * @date 2023/9/25 11:30
     */
    public static boolean validPrimaryKey(String id) {

        if (StrUtil.isBlank(id)) {
            return false;
        }

        return !PRIMARY_KEY_INVALID_VALUE.equals(id.trim());
    }

    /**
     * 置空创建信息
     * @author chenjc
     * @date 2025-01-18 16:46
     */
    public void emptyCreateInfo(){
        this.setCreator(null);
        this.setCreateTime(null);
    }



    public static void main(String[] args) {

        Set<Class<?>> classSet = ClassUtil.scanPackageBySuper("com.deskmedia.business", BaseEntity.class);

        classSet.forEach(aClass -> {
            TableName annotation = aClass.getAnnotation(TableName.class);
            try{
                System.out.println("TRUNCATE table "+annotation.value()+";");
            }catch (Exception e){

            }
        });
    }



}
