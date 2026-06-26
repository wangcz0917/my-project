package com.deskmedia.api.voice;


import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.other.service.impl.CacheService;
import com.deskmedia.business.voice.entity.VoiceParagraph;
import com.deskmedia.business.voice.service.VoiceParagraphService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

/**
 * 语音相关接口
 * @author chenjiacheng
 * @since 2020/11/4 14:37
 */
@RestController
@RequestMapping("/voice")
public class VoiceApi extends BaseApi {


	@Value("${voice.host}")
	public String voiceHost;
	@Autowired
	private VoiceParagraphService voiceParagraphService;
	@Autowired
	private CacheService cacheService;


	@PostMapping("meetingVoices")
	public ResultBean meetingVoices(@RequestBody JSONObject params){

		int pageNo = params.getIntValue("pageNo");
		int pageSize = params.getIntValue("pageSize");

		String meetingId = params.getString("meetingId");
		String search = params.getString("search");


		if(!BaseEntity.validPrimaryKey(meetingId)){
			return error("会议id不能为空");
		}

		IPage<VoiceParagraph> paragraphPage = voiceParagraphService.findMeetingVoiceParagraphList(pageNo, pageSize, meetingId, search);

		return new ResultBean(paragraphPage);
	}

	@PostMapping("getVoiceprint")
	public ResultBean getVoiceprint(@RequestBody JSONObject jsonParams){

		int pageNo = jsonParams.getIntValue("pageNo");
		int pageSize = jsonParams.getIntValue("pageSize");

		String userName = jsonParams.getString("userName");
		Map<String, Object> params = new HashMap<>();
		params.put("pageNo", pageNo);
		params.put("pageSize",pageSize);
		params.put("userName", userName);
		Map<String, String> headers = MapUtil.of(
				"Auth_code", authCode.get()
		);
		String str = HttpUtil.createPost(voiceHost + "/voice/getVoiceprint").addHeaders(headers).form(params).execute().body();
		ResultBean resultBean = JSONObject.parseObject(str,ResultBean.class);
		return resultBean;
	}


	@PostMapping("delVoiceprint")
	public ResultBean delVoiceprint(@RequestBody JSONObject jsonParams){

		String id = jsonParams.getString("id");
		Map<String, Object> params = new HashMap<>();
		params.put("id", id);
		Map<String, String> headers = MapUtil.of(
				"Auth_code",  authCode.get()
		);
		String str = HttpUtil.createPost(voiceHost + "/voice/delVoiceprint").addHeaders(headers).form(params).execute().body();
		ResultBean resultBean = JSONObject.parseObject(str,ResultBean.class);
		return resultBean;
	}

	@PostMapping("updateParagrapId")
	public void updateParagrapId(@RequestBody JSONObject jsonParams){
		String meetingId = jsonParams.getString("meetingId");
		String paragrapId = jsonParams.getString("paragrapId");
		cacheService.set(meetingId,paragrapId);
	}

	/**
	 * 开关麦克风
	 */
	@PostMapping("/mikeContrl")
	public ResultBean mikeContrl(@RequestBody JSONObject mikeContrlRequest) {
		Map<String, Object> params = new HashMap<>();
		params.put("isOpen", mikeContrlRequest.getBooleanValue("isOpen"));
		params.put("isVoicePickup",mikeContrlRequest.getBooleanValue("isVoicePickup"));
		params.put("meetingId", mikeContrlRequest.getString("meetingId"));
		params.put("topicId", mikeContrlRequest.getString("topicId"));
		params.put("mac", mikeContrlRequest.getString("mac"));
		params.put("userName", mikeContrlRequest.getString("userName"));
		params.put("userId", mikeContrlRequest.getString("userId"));
		params.put("mikeNo", mikeContrlRequest.getString("mikeNo"));
		Map<String, String> headers = MapUtil.of(
				"Auth_code",  authCode.get()
		);
		String str = HttpUtil.createPost(voiceHost + "/mic/voiceContrl").addHeaders(headers).form(params).execute().body();
		ResultBean resultBean = JSONObject.parseObject(str,ResultBean.class);
		return resultBean;
	}
}
