package com.deskmedia.dto.message.messagequeue;


import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/***
 * 响应结果
 */
@Slf4j
@Data
@Accessors(chain = true)
@ToString
public class VoiceResultCache {

	/***
	 * 消息id
	 */
	private AsrKey asrKey;

	/***
	 * 识别结果
	 */
	private String text;

	/***
	 * 开始时间
	 */
	private int beginTime;

	/***
	 * 结束时间
	 */
	private int endTime;

	/***
	 * 表示是否完整的一句话
	 */
	private boolean finished;

	/***
	 * 句子标记
	 */
	private String mark;
	/***
	 * 声纹识别发言人名
	 */
	private String userName;
	/***
	 * 声纹识别发言人id
	 */
	private String userId;

	/**
	 * 无效数据
	 */
	private boolean invalid = false;




}
