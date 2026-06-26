package com.deskmedia.dto.message.messagequeue;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 语音服务响应信息
 * @author chenjiacheng
 * @since 2020/8/20 13:35
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class AsrResponse {


	/***
	 * 响应状态码
	 */
	private Integer code;


	/***
	 * 相应内容
	 */
	private String content;
	private String userName;
	private String topicUserId;
	private String meetingId;
	private String topicId;
	private String userId;
	private String mac;
	private String voiceUrl;
	private String paragraphId;

}
