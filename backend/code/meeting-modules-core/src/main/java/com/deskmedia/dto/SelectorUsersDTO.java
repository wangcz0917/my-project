package com.deskmedia.dto;

import com.deskmedia.base.PageParam;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class SelectorUsersDTO extends PageParam {

    private String departmentId;

    private String search;

    private Boolean onlyMeetingServiceUser;

    private Set<String> userIds;

    private List<Integer> userTypes;

    private List<Integer> userStatuses;

    private List<String> excludeUserIds;
}
