package com.deskmedia.business.voice.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_voice_sentence_history")
public class VoiceSentenceHistory extends BaseEntity {

	/***
	 * 初始排序
	 */
	public static final int DEFAULT_INITIAL_SORT = 1;

	/**
	 * 句子id
	 */
	@TableField("sentence_id")
	private String sentenceId;

	/**
	 * 修改前的内容
	 */
	@TableField("before_text")
	private String beforeText;

	/**
	 * 用户id
	 */
	@TableField("user_id")
	private String userId;


	/***
	 * 所属句子
	 */
	@TableField(exist = false)
	private VoiceSentence voiceSentence;

	/***
	 * 修改人
	 */
	@TableField(exist = false)
	private User user;

}
