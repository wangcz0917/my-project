package com.deskmedia.business.voice.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.voice.entity.VoiceSentenceHistory;
import com.deskmedia.business.voice.mapper.VoiceSentenceHistoryMapper;
import com.deskmedia.business.voice.service.VoiceSentenceHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VoiceSentenceHistoryServiceImpl extends BaseServiceImpl<VoiceSentenceHistoryMapper, VoiceSentenceHistory> implements VoiceSentenceHistoryService {

    @Autowired
    VoiceSentenceHistoryMapper voiceSentenceHistoryMapper;

    @Override
    public List<VoiceSentenceHistory> findVoiceHistoryBySentenceIds(List<String> sentenceIds) {
        return voiceSentenceHistoryMapper.findVoiceHistoryBySentenceIds(sentenceIds);
    }
}
