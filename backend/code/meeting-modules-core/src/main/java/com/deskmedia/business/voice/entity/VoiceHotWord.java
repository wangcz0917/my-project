package com.deskmedia.business.voice.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


/**
 * 语音热词
 * @author chenjiacheng
 * @since 2020/9/1 15:27
 */
@Data
@FieldNameConstants
@TableName("tbl_voice_hotword")
public class VoiceHotWord extends BaseEntity {

	/**
	 * 热词标题
	 */
	@TableField("title")
	private String title;

	/**
	 * 热词内容（每个热词之间用英文逗号分隔）
	 */
	@TableField("text")
	private String text;

	/**
	 * 热词标识（第三方热词对每组热词的唯一标识）
	 */
	@TableField("mark")
	private String mark;

	/**
	 * 类型
	 */
	@TableField("type")
	private Integer type;

	/**
	 * 状态
	 */
	@TableField("status")
	private Integer status;




}
