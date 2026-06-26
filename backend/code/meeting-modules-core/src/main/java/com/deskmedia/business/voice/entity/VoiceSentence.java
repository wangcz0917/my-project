package com.deskmedia.business.voice.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_voice_sentence")
public class VoiceSentence extends BaseEntity {

	/***
	 * 初始排序
	 */
	public static final int DEFAULT_INITIAL_SORT = 1;

	/***
	 * 每个句子的开始时间增加余音（单位：豪秒）
	 */
	public static final int START_AFTERSOUND_SECOND = 0;

	/***
	 * 每个句子的结束时间增加余音（单位：豪秒）
	 */
	public static final int CLOSE_AFTERSOUND_SECOND = 500;


	/**
	 * 段落id
	 */
	@TableField("paragraph_id")
	private String paragraphId;

	/**
	 * 语音识别内容
	 */
	@TableField("text")
	private String text;

	/**
	 * 句子标记，第三方接口对每句话的标识
	 */
	@TableField("mark")
	private String mark;

	/**
	 * 语音开始位置
	 */
	@TableField("voice_begin_timestamp")
	private Integer voiceBeginTimestamp;

	/**
	 * 语音结束位置
	 */
	@TableField("voice_end_timestamp")
	private Integer voiceEndTimestamp;

	/**
	 * 语音文件
	 */
	@TableField("voice_path")
	private String voicePath;

	/**
	 * 排序
	 */
	@TableField("sort")
	private Integer sort;


	@TableField("user_id")
	private String UserId;

	/***
	 * 所属段落
	 */
	@TableField(exist = false)
	private VoiceParagraph voiceParagraph;
	/***
	 * 发言人
	 */
	@TableField(exist = false)
	private String nickname;

	/***
	 * 句子修改记录
	 */
	@TableField(exist = false)
	private List<VoiceSentenceHistory> voiceSentenceHistories;


	/***
	 * 获取指定句子的上一句结束时间
	 * @param allSentences
	 * @param sentencesId
	 * @return
	 */
	public static int getFrontSentenceEndTimestamp(List<VoiceSentence> allSentences, String sentencesId){


		for (int i = 0; i < allSentences.size(); i++) {

			if(allSentences.get(i).getPkid().equals(sentencesId)){

				if(i == 0){
					return 0;
				}else{
					return allSentences.get(i - 1).getVoiceEndTimestamp();
				}

			}

		}

		return 0;

	}

}
