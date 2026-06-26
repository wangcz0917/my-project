package com.deskmedia.api.system.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleAssignRoleMenuReqVO {

    @NotBlank(message = "roleId不能为空")
    private String roleId;

    @NotBlank(message = "name不能为空")
    private String name;

    @NotBlank(message = "code不能为空")
    private String code;

    private String remark;

    @NotNull(message = "type不能为空")
    private Integer type;

    @NotNull(message = "isDefault不能为空")
    private Boolean isDefault;

    private Set<String> menuIds;

}
