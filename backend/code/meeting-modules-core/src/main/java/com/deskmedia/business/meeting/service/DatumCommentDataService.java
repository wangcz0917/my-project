package com.deskmedia.business.meeting.service;

import com.aspose.cad.internal.J.I;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.DatumCommentData;
import com.deskmedia.dto.CommentCanvasDataDTO;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface DatumCommentDataService extends BaseService<DatumCommentData> {


    void deleteByMeetingDatumIds(Set<String> meetingDatumIds);

    List<DatumCommentData> findDatumCommentDataByMeetingDatumId(String meetingDatumId);

    List<DatumCommentData> getFileDatumCommentByUser(String userId);

    List<String> getMeetingDatumIdsByUserId(String userId);

    /**
     * 网页-保存批注信息，不操作文件（不产生新文件，不覆盖源文件，不生产批注图片）
     *
     * @param meetingDatumId
     * @param userId
     * @param commentCanvasDataList
     * @author chenjiacheng
     * @since 2020/5/11 10:39
     */
    void saveDatumCommentData(String meetingDatumId, String userId, List<CommentCanvasDataDTO> commentCanvasDataList);


    List<DatumCommentData> findListByMeetingDatumIdAndUserId(String meetingDatumId, String userId);

    /**
     * 根据参数获取批注资料id （根据会议资料id去重）
     *
     * @param params
     * @return java.util.List<com.deskmedia.business.meeting.entity.DatumCommentData>
     * @author chenjc
     * @date 2024-10-12 15:36
     */
    List<DatumCommentData> findDatumCommentDataHistory(IPage<DatumCommentData> page, Map<String, Object> params);

}
