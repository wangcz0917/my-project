package com.deskmedia.dto;

import com.deskmedia.base.PageParam;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingTemplateDTO {

    /**
     * 模板名称
     */
    private String name;

    /**
     * 租户id
     */
    private String tenantId;

}
