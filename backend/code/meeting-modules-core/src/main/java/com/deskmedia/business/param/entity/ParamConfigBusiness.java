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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * 业务参数配置
 * @author chenjc
 * @date 2024/1/17 17:58
 */
@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_param_config_business")
public class ParamConfigBusiness extends BaseEntity {

    /**
     * 关联业务主键关联不同类型的业务表主键
     */
    @TableField("business_id")
    private String businessId;

    /**
     * 关联业务类型 1：租户表、2：会议室、3：会议
     * @see com.deskmedia.enumer.ParamConfigBusinessType
     *
     */
    @TableField("business_type")
    private Integer businessType;

    /**
     * 配置名称
     */
    @TableField("config_name")
    private String configName;

    /**
     * 配置编号
     * @see com.deskmedia.enumer.ParamConfigBusinessItem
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
     * 配置数据类型,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
     */
    @TableField("config_data_type")
    private Integer configDataType;

    /**
     * 配置描述
     */
    @TableField("config_description")
    private String configDescription;

    /**
     *
     * 临时字段：唯一表示符，值为businessId+configNo，用于去除重复配置
     */
    @TableField(exist = false)
    private String uniqueIdentifier;

    /**
     * 返回给后端管理系统的JSON
     * @param entity
     * @return com.alibaba.fastjson.JSONObject
     * @author chenjc
     * @date 2024/1/17 19:32
     */
    public static JSONObject entityBackendJson(ParamConfigBusiness entity){
        JSONObject configJson = new JSONObject();
        configJson.put("configId", entity.getPkid());
        configJson.put("businessId", entity.getBusinessId());
        configJson.put("businessType", entity.getBusinessType());
        configJson.put("configNo", entity.getConfigNo());
        configJson.put("configName", entity.getConfigName());
        configJson.put("configValue", entity.getConfigValue());
        configJson.put("configDataType",entity.getConfigDataType());
        configJson.put("configDescription", entity.getConfigDescription());
        return configJson;
    }

    public static Class<? extends Enum> getConfigItemClassByType(ParamConfigBusinessType businessType){

        if(businessType == null){
            return null;
        }

        int businessTypeVal = businessType.getValue();

        if(ParamConfigBusinessType.tenant.getValue().equals(businessTypeVal)){
            return TenantParamConfig.class;
        }
        if(ParamConfigBusinessType.boardroom.getValue().equals(businessTypeVal)){
            return BoardroomParamConfig.class;
        }
        if(ParamConfigBusinessType.meeting.getValue().equals(businessTypeVal)){
            return MeetingParamConfig.class;
        }

        return null;

    }

    public static <T> T getConfigItemByNo(Class<T> classes, String configNo){
       return Stream.of(classes.getEnumConstants()).map(enumConst -> (Enum) enumConst).filter(anEnum -> anEnum.name().equals(configNo)).map(anEnum -> (T) anEnum).findAny().orElse(null);
    }






    /**
     * 生成默认参数配置
     * @author chenjc
     * @date 2024/3/14 10:52
     */
    public static List<ParamConfigBusiness> generateDefaultParamConfigBusinessList(String businessId, ParamConfigBusinessType configType) throws NoSuchFieldException, IllegalAccessException {

        Class<? extends BaseEnum> enumClass = configType.getConfigEnumClass();
        List<ParamConfigBusiness> paramConfigBusinessList = new ArrayList<>();

        for (BaseEnum enumConstant : enumClass.getEnumConstants()) {

            Enum baseEnum = (Enum) enumConstant;
            String configValue = Optional.ofNullable(enumConstant.getValue()).map(Object::toString).orElse(null);
            String configName = Optional.ofNullable(enumConstant.getName()).map(Object::toString).orElse(null);
            ParamConfigBusiness configBusiness = new ParamConfigBusiness();
            configBusiness.setBusinessId(businessId);
            configBusiness.setBusinessType(configType.getValue());
            configBusiness.setConfigNo(baseEnum.name());
            configBusiness.setConfigValue(configValue);
            configBusiness.setConfigName(configName);
            configBusiness.setConfigDescription(null);
            paramConfigBusinessList.add(configBusiness);
        }

        return paramConfigBusinessList;
    }





}
