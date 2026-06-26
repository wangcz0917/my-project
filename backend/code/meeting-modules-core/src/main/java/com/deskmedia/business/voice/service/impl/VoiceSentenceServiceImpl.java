package com.deskmedia.business.voice.service.impl;


import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.voice.entity.VoiceParagraph;
import com.deskmedia.business.voice.entity.VoiceSentence;
import com.deskmedia.business.voice.entity.VoiceSentenceHistory;
import com.deskmedia.business.voice.mapper.VoiceSentenceMapper;
import com.deskmedia.business.voice.service.VoiceParagraphService;
import com.deskmedia.business.voice.service.VoiceSentenceHistoryService;
import com.deskmedia.business.voice.service.VoiceSentenceService;
import com.deskmedia.dto.message.messagequeue.VoiceResultCache;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Service
public class VoiceSentenceServiceImpl extends BaseServiceImpl<VoiceSentenceMapper, VoiceSentence> implements VoiceSentenceService {

    @Autowired
    private VoiceSentenceMapper voiceSentenceMapper;
    @Autowired
    private VoiceSentenceHistoryService voiceSentenceHistoryService;
	@Autowired
	private VoiceParagraphService voiceParagraphService;

    @Override
    public List<VoiceSentence> findVoiceSentenceIds(List<String> ids) {
        return voiceSentenceMapper.findVoiceSentenceIds(ids);
    }
	@Override
	public List<VoiceSentence> findVoiceSentenceMarks(List<String> marks,String paragraphId) {
		if(ObjectUtils.isEmpty(marks)){
			throw new OtherException("缺少mark参数");
		}
		return voiceSentenceMapper.findVoiceSentenceMarks(marks, paragraphId);
	}

    @Override
    public void updateVoiceSentence(List<VoiceSentence> voiceSentences) {
        voiceSentences.forEach(super::updateById);
    }

	@Override
	public void updateSpeakerForSentence(VoiceParagraph voiceParagraph, String[] sentencesMarks, String userId) {
//		if(!ObjectUtils.isEmpty(voiceParagraph)){
//			voiceParagraph.setUserId(userId);
//			voiceParagraphService.update(voiceParagraph);
//		}
		for (String sentencesMark : sentencesMarks) {
			VoiceSentence sentence = new VoiceSentence();
            LambdaQueryWrapperX<VoiceSentence> queryWrapper = new LambdaQueryWrapperX<VoiceSentence>()
					.eq(VoiceSentence::getParagraphId, voiceParagraph.getPkid())
					.eq(VoiceSentence::getMark, sentencesMark);
			//获取段落下全部句子
			VoiceSentence targetSentences = getOne(queryWrapper);

			if (ObjectUtils.isEmpty(targetSentences)) {
				throw new OtherException("未获取到要交换的句子，"+sentencesMark);
			}
			targetSentences.setUserId(userId);
			updateById(targetSentences);
		}


	}

    @Override
    public void updateVoiceSentence(List<VoiceSentence> voiceSentences, List<VoiceSentenceHistory> voiceSentenceHistories) {

        //修改句子
        this.updateVoiceSentence(voiceSentences);

        //保存历史记录
        voiceSentenceHistoryService.saveBatch(voiceSentenceHistories);
    }

    @Override
    public void deleteVoiceSentenceIds(List<String> ids) {
        voiceSentenceMapper.deleteVoiceSentenceIds(ids);
    }

    @Override
    public void deleteVoiceSentenceNotIds(String paragraphId, List<String> ids) {
        voiceSentenceMapper.deleteVoiceSentenceNotIds(paragraphId, ids);
    }

    @Override
    public List<VoiceSentence> findVoiceSentenceByParagraphId(String paragraphId) {
        return voiceSentenceMapper.findVoiceSentenceByParagraphId(paragraphId);
    }

    @Override
    public List<VoiceSentence> findVoiceSentenceByParagraphIds(List<String> ids) {
        return voiceSentenceMapper.findVoiceSentenceByParagraphIds(ids);
    }
    @Override
    public List<VoiceSentence> findVoiceSentenceByParagraphIdsAsc(List<String> ids) {
        return voiceSentenceMapper.findVoiceSentenceByParagraphIdsAsc(ids);
    }

    @Override
    public void saveVoiceSentence(String voiceParagraphId, VoiceResultCache voiceResultCache) {


//        VoiceSentence voiceSentenceParams = new VoiceSentence();
//        voiceSentenceParams.setParagraphId(voiceParagraphId);
//        voiceSentenceParams.setMark(voiceResultCache.getMark());

        //验证句子是否新的句子
        VoiceSentence voiceSentence = this.getOne(new LambdaQueryWrapperX<VoiceSentence>()
                .eq(VoiceSentence::getParagraphId, voiceParagraphId)
                .eq(VoiceSentence::getMark, voiceResultCache.getMark()));

		//添加新的句子
        if (voiceSentence == null) {

//            VoiceSentence voiceSentenceListParams = new VoiceSentence();
//            voiceSentenceListParams.setParagraphId(voiceParagraphId);
            //获取段落下所有句子
            List<VoiceSentence> sentences = this.list(new LambdaQueryWrapperX<VoiceSentence>()
                    .eq(VoiceSentence::getParagraphId, voiceParagraphId));
            voiceSentence = new VoiceSentence();
            voiceSentence.setParagraphId(voiceParagraphId);
            voiceSentence.setMark(voiceResultCache.getMark());
            voiceSentence.setVoiceBeginTimestamp(voiceResultCache.getBeginTime() + VoiceSentence.START_AFTERSOUND_SECOND);
            //每个句子的结束时间增加余音
            voiceSentence.setVoiceEndTimestamp(voiceResultCache.getEndTime() + VoiceSentence.CLOSE_AFTERSOUND_SECOND);
            voiceSentence.setText(voiceResultCache.getText());
            voiceSentence.setSort(sentences.size() + 1);
			voiceSentence.setVoicePath(voiceResultCache.getAsrKey().getVoiceParagraph().getVoiceUrl());
            this.save(voiceSentence);

        }
		//更新原句子信息
        else {

            //每个句子的开始时间增加余音
            voiceSentence.setVoiceBeginTimestamp(voiceResultCache.getBeginTime() + VoiceSentence.START_AFTERSOUND_SECOND);
            //每个句子的结束时间增加余音
            voiceSentence.setVoiceEndTimestamp(voiceResultCache.getEndTime() + VoiceSentence.CLOSE_AFTERSOUND_SECOND);
            voiceSentence.setText(voiceResultCache.getText());
            this.updateById(voiceSentence);

        }

	}

	@Override
	public Integer updateParagraphIdByMark(String mark,String text,String oldParagraphId,String newParagraphId) {
		if(!ObjectUtils.isEmpty(oldParagraphId) && !ObjectUtils.isEmpty(mark) && !ObjectUtils.isEmpty(newParagraphId)){
			return voiceSentenceMapper.updateParagraphIdByMark(mark,text,oldParagraphId,newParagraphId);
		}else{
			throw new OtherException("缺少必要参数");
		}
    }
}