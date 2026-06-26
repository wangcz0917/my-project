package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.MeetingDatumCatalogue;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class DatumCatalogueListResponse extends BaseResponse{

    private String id;
    private String topicId;
    private String parentId;
    private String title;
    private Integer sort;

    public static DatumCatalogueListResponse entityTo(MeetingDatumCatalogue catalogue){
        DatumCatalogueListResponse response = new DatumCatalogueListResponse();
        response.setId(catalogue.getPkid());
        response.setTopicId(catalogue.getTopicId());
        response.setParentId(catalogue.getParentId());
        response.setTitle(catalogue.getTitle());
        response.setSort(catalogue.getSort());
        return response;
    }
}
