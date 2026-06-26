package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingDatumCatalogue;
import com.deskmedia.dto.MeetingDatumCatalogueDTO;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

public interface MeetingDatumCatalogueService extends BaseService<MeetingDatumCatalogue> {

    /**
     * 根据参数获取会议资料目录列表
     * @param params
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatumCatalogue>
     * @author chenjc
     * @date 5/9/2024 16:39
     */
    List<MeetingDatumCatalogue> findListByParams(Map<String, Object> params);

    /**
     * 根据参数获取会议资料目录列表
     * @param params
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatumCatalogue>
     * @author chenjc
     * @date 5/9/2024 16:39
     */
    List<MeetingDatumCatalogue> findListByMeetingDatumCatalogueDTO(MeetingDatumCatalogueDTO meetingDatumCatalogueDTO);

    /**
     * 根据路径创建资料目录结构
     * @param cataloguesPaths Arrays.as([‘1级目录’,‘1.1级目录’,‘1.1.1级目录’])
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatumCatalogue>
     * @author chenjc
     * @date 5/9/2024 10:32
     */
    List<MeetingDatumCatalogue> saveMeetingDatumCatalogueByPaths(String meetingId, String topicId, String parentCatalogueId, List<String> cataloguesPaths);



    /**
     * 获取子级目录
     * @param catalogueId
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatumCatalogue>
     * @author chenjc
     * @date 5/9/2024 13:37
     */
    List<MeetingDatumCatalogue> findChildList(String catalogueId, String topicId);


    void deleteByIds(HashSet<String> ids);

    /**
     * 拖拽排序
     * @param id
     * @param targetId
     * @return void
     * @author chenjc
     * @date 5/9/2024 18:13
     */
    void updateSort(String id, String targetId);

    /**
     * 保存或更新会议资料目录
     * @param catalogue
     * @return void
     * @author chenjc
     * @date 6/9/2024 16:21
     */
    void saveMeetingDatumCatalogue(MeetingDatumCatalogue catalogue);
}
