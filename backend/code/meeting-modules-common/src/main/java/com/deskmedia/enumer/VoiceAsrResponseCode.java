package com.deskmedia.enumer;


/**
 *
 * 语音服务响应状态码
 * @author chenjiacheng
 * @since 2020/8/20 13:36
 */
public enum VoiceAsrResponseCode {

	START_SUCCESS(210, "开启语音识别成功"),
	START_FAIL(211, "开启语音识别失败"),
	CLOSE_SUCCESS(220, "关闭语音识别成功"),
	CLOSE_FAIL(221, "关闭语音识别失败"),

	;
	public int code;
	public String msg;

	VoiceAsrResponseCode(int code, String msg) {
		this.code = code;
		this.msg = msg;
	}
}
