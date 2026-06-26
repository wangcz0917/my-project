package com.deskmedia.business.voice.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.voice.entity.VoiceSentenceHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface VoiceSentenceHistoryMapper extends BaseMapper<VoiceSentenceHistory> {

    /**
     * 功能描述:
     *  <根据句子ID获取历史信息>
     * @Param: [sentenceId]
     * @Return: java.util.List<com.deskmedia.core.voice.entity.VoiceSentenceHistory>
     * @Author: xupeng
     * @Date: 2020/11/5
     */
    List<VoiceSentenceHistory> findVoiceHistoryBySentenceIds(@Param("ids") List<String> ids);
}
