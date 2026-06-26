package com.deskmedia.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class TopicSaveDTO {

    private String id;
    private String title;

    /**
     * 删除标记
     */
    private Boolean deleted;

}
