package com.deskmedia.business.meeting.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.DatumCommentData;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface DatumCommentDataMapper extends BaseMapper<DatumCommentData> {


    /**
     * 通过会议文件查询批注信息
     *
     * @param meetingDatumId
     * @return java.util.List<com.deskmedia.core.meeting.entity.DatumCommentData>
     * @author yhb
     * @date 2020/11/14
     */
    @MapKey("datumPageId")
    Map<String, DatumCommentData> getDatumCommentDataByMeetingDatumId(String meetingDatumId);


    List<DatumCommentData> findDatumCommentDataByMeetingDatumId(String meetingDatumId);

    List<DatumCommentData> getFileDatumCommentDataByUserId(String userId);

    List<String> getMeetingDatumIdsByUserId(String userId);

    /**
     * 获取用户针对指定资料的批注列表
     *
     * @param meetingDatumId
     * @param userId
     * @return java.util.List<com.deskmedia.business.meeting.entity.DatumCommentData>
     * @author chenjc
     * @date 2024/4/22 17:00
     */
    List<DatumCommentData> findListByMeetingDatumIdAndUserId(@Param("meetingDatumId") String meetingDatumId, @Param("userId") String userId);


    /**
     * 根据参数获取批注资料id （根据会议资料id去重）
     *
     * @param params
     * @return java.util.List<com.deskmedia.business.meeting.entity.DatumCommentData>
     * @author chenjc
     * @date 2024-10-12 15:36
     */
    List<DatumCommentData> findDatumCommentDataHistory(IPage<DatumCommentData> page, @Param("params") Map<String, Object> params);
}
