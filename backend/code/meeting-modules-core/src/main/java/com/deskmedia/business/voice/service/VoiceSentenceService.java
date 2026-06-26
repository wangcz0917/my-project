package com.deskmedia.business.voice.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.business.voice.entity.VoiceParagraph;
import com.deskmedia.business.voice.entity.VoiceSentence;
import com.deskmedia.business.voice.entity.VoiceSentenceHistory;
import com.deskmedia.dto.message.messagequeue.VoiceResultCache;

import java.util.List;

public interface VoiceSentenceService extends BaseService<VoiceSentence> {


	/**
	 * 查询句子
	 * @author chenjiacheng
	 * @since 2020/8/18 11:31
	 * @param ids
	 * @return java.util.List<com.deskmedia.core.voice.entity.VoiceSentence>
	 */
	List<VoiceSentence> findVoiceSentenceIds(List<String> ids);
	List<VoiceSentence> findVoiceSentenceMarks(List<String> marks,String paragraphId);


	/**
	 * 批量更新句子
	 * @author chenjiacheng
	 * @since 2020/8/20 17:10
	 * @param voiceSentences
	 * @return void
	 */
	void updateVoiceSentence(List<VoiceSentence> voiceSentences);


	/**
	 * 更新句子发言人
	 */
	void updateSpeakerForSentence(VoiceParagraph voiceParagraph,String[] sentencesMarks,String userId);

	/**
	 * 批量更新句子，并保存历史记录
	 * @author chenjiacheng
	 * @since 2020/8/20 17:10
	 * @param voiceSentences
	 * @return void
	 */
	void updateVoiceSentence(List<VoiceSentence> voiceSentences, List<VoiceSentenceHistory> voiceSentenceHistories);

	/**
	 * 批量删除句子
	 * @author chenjiacheng
	 * @since 2020/8/26 9:32
	 * @param ids
	 * @return void
	 */
	void deleteVoiceSentenceIds(List<String> ids);

	/**
	 * 批量删除句子
	 * @author chenjiacheng
	 * @since 2020/8/26 9:32
	 * @param paragraphId
	 * @param ids
	 * @return void
	 */
	void deleteVoiceSentenceNotIds(String paragraphId, List<String> ids);

	/**
	 * 获取段落下所有句子
	 * @author chenjiacheng
	 * @since 2020/8/18 11:31
	 * @param paragraphId
	 * @return java.util.List<com.deskmedia.core.voice.entity.VoiceSentence>
	 */
	List<VoiceSentence> findVoiceSentenceByParagraphId(String paragraphId);

	/**
	 * 功能描述:
	 *  <获取段落下所有句子>
	 * @Param: [ids]
	 * @Return: java.util.List<com.deskmedia.core.voice.entity.VoiceSentence>
	 * @Author: xupeng
	 * @Date: 2020/11/5
	 */
	List<VoiceSentence> findVoiceSentenceByParagraphIds(List<String> ids);
	List<VoiceSentence> findVoiceSentenceByParagraphIdsAsc(List<String> ids);
	/**
	 * 功能描述:
	 * 保存通过mq获取的句子信息
	 */

	void saveVoiceSentence(String voiceParagraphId, VoiceResultCache voiceResultCache);
	/**
	 * 功能描述:
	 * 根据段落id以及句子mark 来更新句子归属以及句子文字
	 */
	Integer updateParagraphIdByMark(String mark,String text,String oldParagraphId,String newParagraphId);

}
