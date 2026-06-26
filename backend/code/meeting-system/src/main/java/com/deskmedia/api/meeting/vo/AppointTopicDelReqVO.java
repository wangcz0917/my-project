package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointTopicDelReqVO {

    /**
     * 议题id集合
     */
    @NotEmpty(message = "topicIds不能为空")
    private Set<String> topicIds;

}
