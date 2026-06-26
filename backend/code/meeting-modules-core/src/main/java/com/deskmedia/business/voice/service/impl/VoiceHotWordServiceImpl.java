package com.deskmedia.business.voice.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.voice.entity.VoiceHotWord;
import com.deskmedia.business.voice.mapper.VoiceHotWordMapper;
import com.deskmedia.business.voice.service.VoiceHotWordService;
import com.deskmedia.enumer.VoiceHotWordStatus;


import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VoiceHotWordServiceImpl extends BaseServiceImpl<VoiceHotWordMapper, VoiceHotWord> implements VoiceHotWordService {

    @Autowired
    private VoiceHotWordMapper voiceHotWordMapper;

    @Override
    public IPage<VoiceHotWord> findVoiceHotWordPage(int pageNo, int pageSize, String search) {

        IPage<VoiceHotWord> page = new Page<>(pageNo, pageSize);
        return voiceHotWordMapper.findVoiceHotWordPage(page, search);
    }

    @Override
    public void deleteVoiceHotWordIds(List<String> ids) {
        ids.forEach(super::removeById);
    }

    @Override
    public VoiceHotWord findEnableHotWord() {

//        VoiceHotWord voiceHotWord = new VoiceHotWord();
//        voiceHotWord.setStatus(VoiceHotWordStatus.enable.getValue());
        List<VoiceHotWord> voiceHotWords = super.list(new LambdaQueryWrapperX<VoiceHotWord>()
                .eq(VoiceHotWord::getStatus, VoiceHotWordStatus.enable.getValue()));

        if (CollectionUtils.isEmpty(voiceHotWords)) {
            return null;
        }

        //取列表没什么意义，只是防止多个启用数据
        return voiceHotWords.get(0);
    }


    @Override
    public void saveVoiceHotWord(VoiceHotWord voiceHotWord) {


        //如果是启用状态
        if (VoiceHotWordStatus.enable.getValue().equals(voiceHotWord.getStatus())) {
            voiceHotWordMapper.updateVoiceHotWordDisable(VoiceHotWordStatus.disable.getValue(), VoiceHotWordStatus.enable.getValue());
        }

        if (BaseEntity.validPrimaryKey(voiceHotWord.getPkid())) {
            super.updateById(voiceHotWord);
        } else {
            super.save(voiceHotWord);
        }

    }

    @Override
    public void updateSwitchingVoiceHotWord(VoiceHotWord voiceHotWord) {

        voiceHotWordMapper.updateVoiceHotWordDisable(VoiceHotWordStatus.disable.getValue(), VoiceHotWordStatus.enable.getValue());
        super.updateById(voiceHotWord);
    }

    @Override
    public List<String> findHotWordRealidByids(List<String> ids) {

        return voiceHotWordMapper.findHotWordRealidByids(ids);
    }
}
