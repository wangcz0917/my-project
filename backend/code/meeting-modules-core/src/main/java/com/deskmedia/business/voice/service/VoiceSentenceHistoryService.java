package com.deskmedia.business.voice.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.voice.entity.VoiceSentenceHistory;

import java.util.List;

public interface VoiceSentenceHistoryService extends BaseService<VoiceSentenceHistory> {
    /**
     * 功能描述:
     *  <根据句子ID获取历史信息>
     * @Param: [sentenceId]
     * @Return: java.util.List<com.deskmedia.core.voice.entity.VoiceSentenceHistory>
     * @Author: xupeng
     * @Date: 2020/11/5
     */
    List<VoiceSentenceHistory> findVoiceHistoryBySentenceIds(List<String> sentenceIds);
}
