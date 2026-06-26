package com.deskmedia.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class EsSearchCondition {

    private String searchContent;


    private String filerMeetingId;
    private Set<String> filerUserIds;
    private Set<String> filerTopicUserIds;
}
