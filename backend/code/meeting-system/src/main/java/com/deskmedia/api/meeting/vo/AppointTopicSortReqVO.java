package com.deskmedia.api.meeting.vo;

import com.deskmedia.base.PageParam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class AppointTopicSortReqVO extends PageParam {

    @NotEmpty(message = "topicIds不能为空")
    private List<String> topicIds;

}
