package com.deskmedia.enumer;

/***
 * 语音识别websocket命令头
 */
public enum VoiceMarking {

	//语音识别客户端连接
	asrClientConnect,
	//语音识别客户端发送音频数据
	asrClientSend,
	//响应操作
	asrResponse,
	//识别结果
	asrResult,
	//热词启用
	asrHotWordEnable,
	//语音转译完毕
	asrComplete,
	//语音识别关闭
	asrClose,
	asrCloseNotFinish,
	/*声纹识别*/
	asrVoiceprint,

	;


	public static VoiceMarking getVoiceMarking(String name){

		VoiceMarking[] values = VoiceMarking.values();

		for (int i = 0; i < values.length; i++) {
			if(values[i].name().equals(name)){
				return values[i];
			}
		}

		return null;
	}
}
