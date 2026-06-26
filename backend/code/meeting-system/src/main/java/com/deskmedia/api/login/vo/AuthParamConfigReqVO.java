package com.deskmedia.api.login.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthParamConfigReqVO {

    /**
     * 系统参数配置
     */

    private Set<String> systemConfigList;

    /**
     * 业务参数配置
     */
    private List<BusinessConfigVO> businessConfigList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BusinessConfigVO {

        @NotEmpty(message = "业务参数id不能为空")
        private String businessId;

        @NotEmpty(message = "业务参数类型不能为空")
        private Integer businessType;

        @NotEmpty(message = "业务参数编号不能为空")
        private List<String> configNos;
    }
}
