package com.deskmedia.business.mqtt.entity;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Date;

/**
 * Created on 2023/4/10.
 * 场景表
 * @author yuanlingxiang
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_mqtt_absituation")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class IMqttABSituation extends BaseEntity {



    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;


    /**
     *
     */
    @TableField("room_no")
    private String roomNo;

    /**
     * 场景名称
     */
    @TableField("situation_name")
    private String situationName;

    /**
     *
     */
    @TableField("open_time")
    private Date openTime;

    /**
     *
     */
    @TableField("close_time")
    private Date closeTime;

    /**
     *
     */
    @JSONField(name = "sStatus")
    @TableField("status")
    private Integer status;

    /**
     *
     */
    @JSONField(name = "sType")
    @TableField("type")
    private Integer type;

    /**
     *
     */
    @JSONField(name = "creatorName")
    @TableField("creatorName")
    private String creatorName;



    /**
     * 生效开关   0:关闭，1：开启
     */
    @TableField("control_switch")
    private Integer controlSwitch;

    /**
     * MDM设置
     */
    @TableField("hem_setting_flag")
    private String hemSettingFlag;

    /**
     * 电子围栏监控   0:开启，1：关闭，-1：功能关闭
     */
    @TableField("blue_tooth_switch")
    private Integer blueToothSwitch;

    /**
     * wifi管控   0:开启，1：关闭，-1：功能关闭
     */
    @TableField("wifi_switch")
    private Integer wifiSwitch;


    /**
     * 对象赋值
     * 支持params字段类型：String,Integer,Long,sBoolean,Date
     * @param params
     * @param im
     * @return
     */
    public IMqttABSituation initByParam(JSONObject params,IMqttABSituation im){
        try {
            Field[] fields = im.getClass().getDeclaredFields();
            for (Field field: fields) {
                String fieldName = field.getName(); // 取出实体类中的属性名称
                Class<?> fieldType = field.getType();
                //数据完整
                if(StringUtils.isNotEmpty(fieldName) && fieldType != null){
                    //方法名首字母需要大写
                    Method method = im.getClass().getDeclaredMethod("set"+StringUtils.capitalize(fieldName), fieldType);
                    //三种类型赋值
                    if(fieldType.equals(String.class) && method != null){
                        method.invoke(im, params.getString(fieldName));
                    }
                    if(fieldType.equals(Integer.class) && method != null){
                        method.invoke(im, params.getInteger(fieldName));
                    }
                    if(fieldType.equals(Long.class) && method != null){
                        method.invoke(im, params.getLong(fieldName));
                    }
                    if(fieldType.equals(Boolean.class) && method != null){
                        method.invoke(im, params.getBoolean(fieldName));
                    }
                    //日期(兼容date与String(yyyy-MM-dd HH:mm:ss)格式数据)
                    if(fieldType.equals(Date.class) && method != null){
                        try {
                            Date date;
                            try {
                                date = DateUtil.parse(params.getString(fieldName), "yyyy-MM-dd HH:mm:ss");
                            }catch (Exception e){
                                date = params.getDate(fieldName);
                            }
                            if(method != null){
                                method.invoke(im, date);
                            }
                        }catch (Exception e){
                            System.out.println("实体类赋值["+fieldName+"]失败！");
                        }
                    }
                }
            }
        }catch (Exception e){
            System.out.println("实体类赋值失败！");
        }
        //pkid 不在当前类 ，只能单独设置
        im.setPkid(params.getString("pkid"));
        return im;
    }



}
