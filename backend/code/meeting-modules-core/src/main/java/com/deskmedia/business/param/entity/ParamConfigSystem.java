package com.deskmedia.business.param.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.enumer.ParamConfigBusinessType;
import com.deskmedia.enumer.config.BoardroomParamConfig;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.stream.Stream;

/**
 * 业务参数配置
 * @author chenjc
 * @date 2024/1/17 17:58
 */
@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_param_config_system")
public class ParamConfigSystem extends BaseEntity {


    /**
     * 配置名称
     */
    @TableField("config_name")
    private String configName;

    /**
     * 配置编号
     * @see com.deskmedia.enumer.config.SystemParamConfig
     *
     */
    @TableField("config_no")
    private String configNo;

    /**
     * 配置内容
     */
    @TableField("config_value")
    private String configValue;

    /**
     * 授权内容
     */
    @TableField("authorized_value")
    private String authorizedValue;

    /**
     * 授权状态
     * @see com.deskmedia.enumer.ParamConfigSystemAuthorizedStatus
     */
    @TableField("authorized_status")
    private Integer authorizedStatus;

    /**
     * 授权意见
     */
    @TableField("authorized_remark")
    private String authorizedRemark;



    /**
     * 返回给后端管理系统的JSON
     * @param entity
     * @return com.alibaba.fastjson.JSONObject
     * @author chenjc
     * @date 2024/1/17 19:32
     */
    public static JSONObject entityBackendJson(ParamConfigSystem entity, String uploadUrl){
        JSONObject configJson = new JSONObject();
        configJson.put("configId", entity.getPkid());
        configJson.put("configNo", entity.getConfigNo());
        configJson.put("configName", entity.getConfigName());
        configJson.put("configValue", entity.getConfigValue());
        configJson.put("authorizedValue", entity.getAuthorizedValue());
        configJson.put("authorizedStatus", entity.getAuthorizedStatus());
        configJson.put("authorizedRemark", entity.getAuthorizedRemark());

        configJson.put("uploadUrl", uploadUrl);
        return configJson;
    }

    public static <T> T getConfigItemByNo(Class<T> classes, String configNo){
        return Stream.of(classes.getEnumConstants()).map(enumConst -> (Enum) enumConst).filter(anEnum -> anEnum.name().equals(configNo)).map(anEnum -> (T) anEnum).findAny().orElse(null);
    }

}
