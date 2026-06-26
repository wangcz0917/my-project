package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingDatumCatalogue;
import com.deskmedia.dto.MeetingDatumCatalogueDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface MeetingDatumCatalogueMapper extends BaseMapper<MeetingDatumCatalogue> {


    List<MeetingDatumCatalogue> findChildList(@Param("catalogueId") String catalogueId, @Param("topicId") String topicId);

    List<MeetingDatumCatalogue> findListByParams(@Param("params") Map<String, Object> params);

    List<MeetingDatumCatalogue> findListByMeetingDatumCatalogueDTO(@Param("params") MeetingDatumCatalogueDTO meetingDatumCatalogueDTO);

    void updateSort(@Param("topicId") String topicId, @Param("parentId") String parentId, @Param("startSort") Integer startSort, @Param("endSort") Integer endSort, @Param("operator") String operator);
}
