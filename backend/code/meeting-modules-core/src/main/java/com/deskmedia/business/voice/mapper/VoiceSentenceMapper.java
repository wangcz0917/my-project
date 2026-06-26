package com.deskmedia.business.voice.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.voice.entity.VoiceSentence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface VoiceSentenceMapper extends BaseMapper<VoiceSentence> {


	/**
	 * 查询句子
	 * @author chenjiacheng
	 * @since 2020/8/18 11:31
	 * @param ids
	 * @return java.util.List<com.deskmedia.core.voice.entity.VoiceSentence>
	 */
	List<VoiceSentence> findVoiceSentenceIds(@Param("ids") List<String> ids);
	List<VoiceSentence> findVoiceSentenceMarks(@Param("marks") List<String> marks,@Param("paragraphId") String paragraphId);



	/**
	 * 批量删除句子
	 * @author chenjiacheng
	 * @since 2020/8/26 9:32
	 * @param ids
	 * @return void
	 */
	void deleteVoiceSentenceIds(@Param("ids") List<String> ids);


	/**
	 * 批量删除句子
	 * @author chenjiacheng
	 * @since 2020/8/26 9:32
	 * @param paragraphId
	 * @param ids
	 * @return void
	 */
	void deleteVoiceSentenceNotIds(@Param("paragraphId") String paragraphId, @Param("ids") List<String> ids);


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
	List<VoiceSentence> findVoiceSentenceByParagraphIds(@Param("ids") List<String> ids);
	List<VoiceSentence> findVoiceSentenceByParagraphIdsAsc(@Param("ids") List<String> ids);
	Integer updateParagraphIdByMark(@Param("mark") String mark,@Param("text") String text,@Param("oldParagraphId") String oldParagraphId,@Param("newParagraphId") String newParagraphId);
}
