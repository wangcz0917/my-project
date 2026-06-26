package com.deskmedia.api.system;


import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.voice.entity.VoiceHotWord;
import com.deskmedia.business.voice.service.VoiceHotWordService;
import com.deskmedia.dto.HuayuHotWordsDTO;
import com.deskmedia.dto.XunfeiHotWordsDTO;
import com.yjcloud.asr.sdk.AsrVocabClient;
import com.yjcloud.asr.sdk.vo.ResultInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.methods.PutMethod;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.commons.httpclient.methods.StringRequestEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@Slf4j
@RestController
@RequestMapping("hotword")
public class HotWordApi extends BaseApi {

	@Autowired
	private VoiceHotWordService voiceHotWordService;

	private static final String YUNJIA = "Yunjia";
	private static final String HUAYU = "Huayu";
	private enum VoiceProvider {
			YUNJIA,HUAYU,XUNFEI,TENCENT,JETVOICE
	};
    /***
	 * 语音识别服务提供者
	 */
	@Value("${voice.provider}")
	public String provider;

	/***
	 * 语音识别服务host
	 */
	@Value("${yunjia.host}")
	public String host;

	/***
	 * 设置热词url
	 */
	@Value("${yunjia.hot-word-url}")
	public String hotWordUrl;

	/***
	 * 除云嘉外的设置热词url
	 */
	@Value("${voice.hot-word-url}")
	public String voiceHotWordUrl;

	/***
	 * 您的 accessKeyId
	 */
	@Value("${yunjia.access-key-id}")
	public String accessKeyId;

	/***
	 * 您的 accessKeySecret
	 */
	@Value("${yunjia.access-key-secret}")
	public String accessKeySecret;


	/**
	 * 获取热词列表
	 * @author chenjiacheng
	 * @since 2020/9/1 17:05
	 * @param params
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("list")
	public ResultBean list(@RequestBody JSONObject params){

		String search = params.getString("search");
		int pageNo = params.getIntValue("pageNo");
		int pageSize = params.getIntValue("pageSize");
		IPage<VoiceHotWord> voiceHotWordPage = voiceHotWordService.findVoiceHotWordPage(pageNo, pageSize, search);
		return new ResultBean(voiceHotWordPage);
	}


	/**
	 * 保存热词
	 * @author chenjiacheng
	 * @since 2020/9/1 17:05
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("save")
	public ResultBean save(@RequestBody JSONObject params){

		String id = params.getString("id");

		String title = params.getString("title");
		String text = params.getString("text");
		Integer type = params.getInteger("type");
		Integer status = params.getInteger("status");

		if(StringUtils.isBlank(title)){
			return error("请输入热词标题");
		}

		if(StringUtils.isBlank(text)){
			return error("请输入热词内容");
		}

		Date nowDate = new Date();

		if(!ObjectUtils.isEmpty(id)){

			VoiceHotWord voiceHotWord = voiceHotWordService.getById(id);
			if(provider.equals(VoiceProvider.YUNJIA.name())){
				AsrVocabClient vocabClient = new AsrVocabClient(host, hotWordUrl, accessKeyId, accessKeySecret); // ⽣生成泛热词
				String[] wordArr = text.split("，");
				List<String> words = Arrays.asList(wordArr); //创建⾃自定义泛热词
				ResultInfoVO rs = null;
				try {

					rs = vocabClient.modifyVocab(voiceHotWord.getMark(), words);

					if(!rs.isOK()){
						return error("设置热词失败");
					}

				} catch (Exception e) {
					e.printStackTrace();
					log.error("设置热词失败");
					return error("设置热词失败");
				}
			}else if(provider.equals(VoiceProvider.HUAYU.name())){
				HashMap map = new HashMap();
				map.put("id",voiceHotWord.getMark());
				map.put("remark",title);
				map.put("name",title);
				/*一定要用中文逗号*/
				map.put("words",text.split("，"));
				String res = doPut(voiceHotWordUrl,JSONObject.toJSONString(map));
				HuayuHotWordsDTO huayuHotWordsDTO = JSONObject.parseObject(res, HuayuHotWordsDTO.class);
				if(StringUtils.isEmpty(huayuHotWordsDTO.getId())){
					log.error("设置热词失败");
					return error("设置热词失败");
				}
			}else if(provider.equals(VoiceProvider.XUNFEI.name())){
				HashMap map = new HashMap();
				/*一定要用中文逗号*/
				map.put("hotWords",text);
				String res = HttpUtil.post(voiceHotWordUrl,JSONObject.toJSONString(map));
				XunfeiHotWordsDTO xunfeiHotWordsDTO = JSONObject.parseObject(res, XunfeiHotWordsDTO.class);
				if(StringUtils.isEmpty(xunfeiHotWordsDTO.getStatus()) || !xunfeiHotWordsDTO.getStatus().equals("OK")){
					log.error("设置热词失败");
					return error("设置热词失败");
				}
			}
			else if(provider.equals(VoiceProvider.TENCENT.name())){
				Map<String, String> headers = cn.hutool.core.map.MapUtil.of(
						"Auth_code", authCode.get()
				);
				Map<String, Object> postParams = new HashMap<>();
				/*一定要用中文逗号*/
				postParams.put("words",text);
				postParams.put("name",title);
				postParams.put("id",voiceHotWord.getMark());
				postParams.put("ids",new ArrayList<>());
//				String res = HttpUtil.post(voiceHotWordUrl,postParams);
				String res = HttpUtil.createPost(voiceHotWordUrl).addHeaders(headers).form(postParams).execute().body();
				ResultBean resultBean = JSONObject.parseObject(res,ResultBean.class);
				if(StringUtils.isEmpty(res) || resultBean.getCode() == 1 ){
					log.error("设置热词失败");
					return error("设置热词失败");
				}
				voiceHotWord.setMark(resultBean.getMsg());
			}
			else if(provider.equals(VoiceProvider.JETVOICE.name())){
				JSONObject map = new JSONObject();
				map.put("schemeId",voiceHotWord.getMark());
				//发送delete请求接收响应体
				String res = HttpUtil.createRequest(Method.DELETE, voiceHotWordUrl).body(JSONObject.toJSONString(map)).execute().body();
				ResultBean resultBean = JSONObject.parseObject(res,ResultBean.class);
				if(StringUtils.isEmpty(res) || resultBean.getCode() == 1 ){
					log.error("删除热词失败");
					return error("删除热词失败,"+resultBean.getMsg());
				}

				Map<String, Object> postParams = new HashMap<>();
				/*一定要用中文逗号*/
				postParams.put("words",text.split("，"));
				postParams.put("schemeId",voiceHotWord.getTitle());
				res = HttpUtil.post(voiceHotWordUrl,JSONObject.toJSONString(postParams));
				resultBean = JSONObject.parseObject(res,ResultBean.class);
				if(resultBean.getCode() != 0 ){
					log.error("设置热词失败");
					return error("设置热词失败,"+resultBean.getMsg());
				}
			}
			voiceHotWord.setTitle(title);
			voiceHotWord.setText(text);
			voiceHotWord.setType(type);
			voiceHotWord.setStatus(status);
			voiceHotWordService.saveVoiceHotWord(voiceHotWord);
		}
		else{
			VoiceHotWord voiceHotWord = new VoiceHotWord();
			voiceHotWord.setTitle(title);
			voiceHotWord.setText(text);
			voiceHotWord.setType(type);
			voiceHotWord.setStatus(status);
			voiceHotWord.setCreateTime(nowDate);

			if(provider.equals(VoiceProvider.YUNJIA.name())){
				AsrVocabClient vocabClient = new AsrVocabClient(host, hotWordUrl, accessKeyId, accessKeySecret);
				// ⽣生成泛热词
				String[] wordArr = text.split(",");
				ResultInfoVO rs = null;
				List<String> words = Arrays.asList(wordArr); //创建⾃自定义泛热词
				try {
					rs = vocabClient.createVocab(words);
					if(!rs.isOK()){
						return error("设置热词失败");
					}
					voiceHotWord.setMark(rs.getId());

				} catch (Exception e) {
					e.printStackTrace();
					log.error("设置热词失败");
					return error("设置热词失败");
				}

			}else if(provider.equals(VoiceProvider.HUAYU.name())){
				HashMap map = new HashMap();
				map.put("remark",voiceHotWord.getTitle());
				map.put("name",voiceHotWord.getTitle());
				map.put("words",voiceHotWord.getText().split("，"));
				String res = HttpUtil.post(voiceHotWordUrl,JSONObject.toJSONString(map));
				HuayuHotWordsDTO huayuHotWordsDTO = JSONObject.parseObject(res, HuayuHotWordsDTO.class);
				if(StringUtils.isEmpty(huayuHotWordsDTO.getId())){
					log.error("设置热词失败");
					return error("设置热词失败");
				}
				voiceHotWord.setMark(huayuHotWordsDTO.getId());
			}
			else if(provider.equals(VoiceProvider.XUNFEI.name())){
				HashMap map = new HashMap();
				/*一定要用中文逗号*/
				map.put("hotWords",text);
				String res = HttpUtil.post(voiceHotWordUrl,JSONObject.toJSONString(map));
				XunfeiHotWordsDTO xunfeiHotWordsDTO = JSONObject.parseObject(res, XunfeiHotWordsDTO.class);
				if(StringUtils.isEmpty(xunfeiHotWordsDTO.getStatus()) || !xunfeiHotWordsDTO.getStatus().equals("OK")){
					log.error("设置热词失败");
					return error("设置热词失败");
				}
				/*讯飞接口无返回ID*/
				voiceHotWord.setMark("XUNFEI");
			}
			else if(provider.equals(VoiceProvider.TENCENT.name())){
				Map<String, String> headers = cn.hutool.core.map.MapUtil.of(
						"Auth_code", authCode.get()
				);
				HashMap map = new HashMap();
				/*一定要用中文逗号*/
				map.put("words",text);
				map.put("name",title);
				map.put("ids",new ArrayList<>());
				String res = HttpUtil.createPost(voiceHotWordUrl).addHeaders(headers).form(map).execute().body();
//				String res = HttpUtil.post(voiceHotWordUrl,map);
				ResultBean resultBean = JSONObject.parseObject(res,ResultBean.class);
				if(StringUtils.isEmpty(res) || resultBean.getCode() == 1 ){
					log.error("设置热词失败");
					return error("设置热词失败");
				}
				voiceHotWord.setMark(resultBean.getMsg());
			}else if(provider.equals(VoiceProvider.JETVOICE.name())){

				Map<String, Object> postParams = new HashMap<>();
				/*一定要用中文逗号*/
				postParams.put("words",text.split("，"));
				postParams.put("schemeId",title);
				String res = HttpUtil.post(voiceHotWordUrl,JSONObject.toJSONString(postParams));
				ResultBean resultBean = JSONObject.parseObject(res,ResultBean.class);
				if(resultBean.getCode() != 0 ){
					log.error("设置热词失败");
					return error("设置热词失败,"+resultBean.getMsg());
				}
				voiceHotWord.setMark(title);
			}
			voiceHotWordService.saveVoiceHotWord(voiceHotWord);
		}

		return success("保存成功");
	}


	/**
	 * 热词信息
	 * @author chenjiacheng
	 * @since 2020/9/1 17:05
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("info")
	public ResultBean info(@RequestBody JSONObject params){

		String id = params.getString("id");


		if(id == null){
			return error("id不能为空");
		}

		VoiceHotWord voiceHotWord = voiceHotWordService.getById(id);

		if(voiceHotWord == null){
			return error("未获取到热词信息，请刷新后重试");
		}

		return new ResultBean(voiceHotWord);
	}

	/**
	 * 获取热词列表
	 * @author chenjiacheng
	 * @since 2020/9/1 17:05
	 * @param params
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("delete")
	public ResultBean delete(@RequestBody JSONObject params){

		String hotWordIdString = params.getString("hotWordIds");

		if(StringUtils.isBlank(hotWordIdString)){
			return error("请选择要删除的数据");
		}

		List<String> ids = Arrays.asList(hotWordIdString.split(","));

		if(CollectionUtils.isEmpty(ids)){
			return error("请选择要删除的数据");
		}
		if(provider.equals(VoiceProvider.XUNFEI.name())){
			HashMap map = new HashMap();
			/*一定要用中文逗号*/
			map.put("hotWords","");
			String res = HttpUtil.post(voiceHotWordUrl,JSONObject.toJSONString(map));
			XunfeiHotWordsDTO xunfeiHotWordsDTO = JSONObject.parseObject(res, XunfeiHotWordsDTO.class);
			if(StringUtils.isEmpty(xunfeiHotWordsDTO.getStatus()) || !xunfeiHotWordsDTO.getStatus().equals("OK")){
				log.error("设置热词失败");
				return error("设置热词失败");
			}
		}
		if(provider.equals(VoiceProvider.TENCENT.name())){
			Map<String, String> headers = cn.hutool.core.map.MapUtil.of(
					"Auth_code", authCode.get()
			);
			List<String> realids = voiceHotWordService.findHotWordRealidByids(ids);
			HashMap map = new HashMap();
			map.put("ids",realids);
			String res = HttpUtil.createPost(voiceHotWordUrl).addHeaders(headers).form(map).execute().body();
//			String res = HttpUtil.post(voiceHotWordUrl,map);
			ResultBean resultBean = JSONObject.parseObject(res,ResultBean.class);
			if(StringUtils.isEmpty(res) || resultBean.getCode() == 1 ){
				log.error("设置热词失败");
				return error("设置热词失败");
			}
		}

		if(provider.equals(VoiceProvider.JETVOICE.name())){
			List<String> realids = voiceHotWordService.findHotWordRealidByids(ids);
			for (String realid : realids) {
				JSONObject map = new JSONObject();
				map.put("schemeId",realid);
				//发送delete请求接收响应体
				String res = HttpUtil.createRequest(Method.DELETE, voiceHotWordUrl).body(JSONObject.toJSONString(map)).execute().body();
				ResultBean resultBean = JSONObject.parseObject(res,ResultBean.class);
				if(StringUtils.isEmpty(res) || resultBean.getCode() == 1 ){
					log.error("删除热词失败");
					return error("删除热词失败,"+resultBean.getMsg());
				}
			}

		}
		voiceHotWordService.deleteVoiceHotWordIds(ids);
		return success("删除成功");
	}


	/**
	 * 热词开关
	 * @author chenjiacheng
	 * @since 2020/9/1 17:05
	 * @param params
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("switching")
	public ResultBean switching(@RequestBody JSONObject params){

		String id = params.getString("id");
		Integer status = params.getInteger("status");


		VoiceHotWord voiceHotWord = voiceHotWordService.getById(id);

		if(voiceHotWord == null){
			return error("未获取到热词信息，请刷新后重试");
		}

		voiceHotWord.setStatus(status);
		voiceHotWordService.updateSwitchingVoiceHotWord(voiceHotWord);
		return success("删除成功");
	}

	public static String doPut(String strUrl,String param){
		HttpClient httpclient = new HttpClient();
		String strReturn="";
		PutMethod httpput=new PutMethod(strUrl);
		try {
			if(param!=null)
			{
				RequestEntity entity = new StringRequestEntity(param, "application/json", "UTF-8");
				httpput.setRequestEntity(entity);
			}
			httpclient.executeMethod(httpput);
			byte[] bytes = httpput.getResponseBody();
			strReturn=  new String(bytes) ;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return strReturn;
	}



}
