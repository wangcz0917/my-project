package com.deskmedia.api.login.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthParamConfigRespVO {

    /**
     * 系统参数配置
     */
    private List<SystemConfigVO> systemConfigList;


    /**
     * 业务参数配置
     */
    private List<BusinessConfigVO> businessConfigList;

    /**
     * uploadUrl地址
     */
    private String uploadUrl;

    /**
     * 枚举对象
     */
    private List<EnumVO> enums;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SystemConfigVO {

        /**
         * 配置名
         */
        private String configName;

        /**
         * 配置编号
         */
        private String configNo;

        /**
         * 配置值
         */
        private String configValue;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BusinessConfigVO {

        /**
         * 业务id
         */
        private String businessId;

        /**
         * 业务类型
         */
        private Integer businessType;

        /**
         * 配置编号
         */
        private String configNo;

        /**
         * 配置名
         */
        private String configName;

        /**
         * 配置值
         */
        private String configValue;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EnumVO {

        /***
         * 枚举名称
         */
        private String name;

        /***
         * 枚举Map
         */
        private Map<String, Object> enums;
    }
}
