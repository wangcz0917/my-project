package com.deskmedia.business.voice.mapper;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.voice.entity.VoiceParagraph;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface VoiceParagraphMapper extends BaseMapper<VoiceParagraph> {


    /**
     * 获取指定会议下的语音识别段落
     *
     * @param meetingId
     * @param opinionStatus
     * @param topicIds
     * @param userIds       指定用户
     * @return java.util.List<com.deskmedia.core.voice.entity.VoiceParagraph>
     * @author chenjiacheng
     * @since 2020/8/17 13:41
     */
    List<VoiceParagraph> findVoiceParagraphList(@Param("meetingId") String meetingId, @Param("opinionStatus") Integer opinionStatus, @Param("topicIds") List<Long> topicIds, @Param("userIds") List<Integer> userIds);


    /**
     * 将会议下大于指定排序的段落自增1
     * 该方法需做并发控制
     *
     * @param meetingId
     * @param sort
     * @return void
     * @author chenjiacheng
     * @since 2020/8/18 10:54
     */
    void updateSortIncrementGreaterSort(@Param("meetingId") String meetingId, @Param("sort") Integer sort);

    /**
     * 获取指定会议下，最大段落排序号
     *
     * @param meetingId
     * @return java.lang.Integer
     * @author chenjiacheng
     * @since 2020/8/28 11:39
     */
    Integer findParagraphMacSort(@Param("meetingId") String meetingId);

    /**
     * 获取语音段落导出信息，该方法仅用来做导出使用
     *
     * @param meetingTopicId
     * @param opinionStatus  {@link com.deskmedia.enumer.VoiceParagraphOpinionStatus}
     * @return java.util.List<com.deskmedia.core.voice.entity.VoiceParagraph>
     * @author chenjiacheng
     * @since 2020/9/15 14:18
     */
    List<VoiceParagraph> findVoiceParagraphExportStructure(@Param("meetingTopicId") String meetingTopicId, @Param("opinionStatus") Integer opinionStatus);


    /**
     * 获取会议下的语音识别列表
     *
     * @return com.deskmedia.core.voice.entity.VoiceParagraph
     * @author chenjiacheng
     * @since 2020/11/4 14:42
     */
    public IPage<VoiceParagraph> findMeetingVoiceParagraphList(IPage<VoiceParagraph> page, @Param("meetingId") String meetingId, @Param("search") String search);

    IPage<VoiceParagraph> findVoiceParagraphWhereIn(IPage<VoiceParagraph> page, @Param("meetingId") String meetingId, @Param("opinionStatus") List<Integer> opinionStatus, @Param("topicIds") List<String> topicIds, @Param("userIds") List<String> userIds);

    /*更新指定会议的段落sort+1*/
    void incrementSortForMeeting(@Param("meetingId") String meetingId, @Param("sort") Integer sort);
}
