package com.deskmedia.dto;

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
public class MeetingDatumCatalogueDTO {

    private String meetingId;

    private String topicId;

    private String parentId;

    private Set<String> topicIds;

    /**
     * MeetingDatumCatalogue主键集合
     */
    private Set<String> ids;

}
