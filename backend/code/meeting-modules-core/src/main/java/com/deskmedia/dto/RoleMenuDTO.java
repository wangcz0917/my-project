package com.deskmedia.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleMenuDTO {

    private String roleId;

    private String name;

    private String code;

    private String remark;

    private Integer type;

    private Boolean isDefault;

    private Set<String> menuIds;

}
