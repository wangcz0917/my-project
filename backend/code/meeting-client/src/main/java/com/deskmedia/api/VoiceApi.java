package com.deskmedia.api;

import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.api.request.*;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.other.service.impl.CacheService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.service.TcpConfigService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.voice.entity.VoiceParagraph;
import com.deskmedia.business.voice.entity.VoiceSentence;
import com.deskmedia.business.voice.entity.VoiceSentenceHistory;
import com.deskmedia.business.voice.service.VoiceParagraphService;
import com.deskmedia.business.voice.service.VoiceSentenceService;
import com.deskmedia.enumer.ConfigUse;
import com.deskmedia.enumer.VoiceParagraphOpinionStatus;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.NumberUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 语音相关接口
 *
 * @author chenjiacheng
 * @since 2020/8/17 11:50
 */
@Slf4j
@RestController
@RequestMapping("voice")
public class VoiceApi extends BaseApi {


	@Autowired
	private VoiceParagraphService voiceParagraphService;
	@Autowired
	private VoiceSentenceService voiceSentenceService;
	@Autowired
	private MeetingTopicService meetingTopicService;
	@Autowired
	private TopicUserService topicUserService;
	@Autowired
	private UserService userService;
	@Autowired
	private CacheService cacheService;
	@Autowired
	private NodeService nodeService;
	@Autowired
	private RoomNodeRelService nodeRelService;
	@Autowired
	private BoardroomService boardroomService;
	@Autowired
	private TcpConfigService tcConfigService;

	@Value("${voice.host}")
	public String voiceHost;


	/**
	 * 获取会议下指定用户的发言记录
	 *
	 * @param opinionStatus 意见状态 0表示全部状态
	 * @param meetingId
	 * @param userIds   用户列表
	 * @return com.deskmedia.core.base.ResultBean<java.util.List>
	 * @author chenjiacheng
	 * @since 2020/8/17 13:07
	 */
	@PostMapping("paragraphList")
	public ResultBean paragraphList(String meetingId, @RequestParam(required = false) List<Integer> opinionStatus, @RequestParam(required = false) List<String> topicIds, @RequestParam(required = false) List<String> userIds) {

		List<JSONObject> voiceParagraphJsons = new LinkedList<>();


		if (meetingId == null) {
			return fail("会议id不能为空");
		}


		//获取会议下指定用户的发言信息
		List<VoiceParagraph> voiceParagraphs = voiceParagraphService.findVoiceParagraphList(meetingId, opinionStatus, topicIds, userIds);

		//会议议题键值对
		Map<String, MeetingTopic> meetingTopicMap = meetingTopicService.findApiMeetingTopicByMeetingId(meetingId).stream().collect(Collectors.toMap(MeetingTopic::getPkid, (topic) -> topic, (oldTopic, newTopic) -> newTopic));

		//转为JSON
		for (VoiceParagraph voiceParagraph : voiceParagraphs) {

			JSONObject paragraphJson = new JSONObject();
			JSONObject paragraphUserJson = new JSONObject();
			JSONObject paragraphTopciJson = new JSONObject();
			//List<JSONObject> paragraphSentenceJsons = new ArrayList<>();

			//发言用户信息
			{

				User user = Optional.ofNullable(voiceParagraph.getUser()).orElseGet(User::new);
				paragraphUserJson.put("id", user.getPkid());
				paragraphUserJson.put("nickname", user.getNickname());
				paragraphUserJson.put("avatarPath", StringUtils.isEmpty(user.getAvatarPath()) ? null : uploadUrl + user.getAvatarPath());
				paragraphUserJson.put("company", user.getCompany());
				paragraphUserJson.put("rank", user.getUserRank());
				paragraphUserJson.put("phone", user.getPhone());

			}


			//议题信息
			{

				MeetingTopic meetingTopic = meetingTopicMap.get(voiceParagraph.getTopicId());

				if(meetingId != null && meetingTopic !=null){

					paragraphTopciJson.put("topicId", meetingTopic.getPkid());
					paragraphTopciJson.put("topicTitle", meetingTopic.getTitle());
				}

			}

			List<VoiceSentence> sentences = Optional.ofNullable(voiceParagraph.getVoiceSentences()).orElseGet(ArrayList::new);

			List<JSONObject> paragraphSentenceJsons = new ArrayList<>();
			for (VoiceSentence voiceSentence : sentences) {
				//句子历史信息
				List<VoiceSentenceHistory> voiceSentenceHistories = Optional.ofNullable(voiceSentence.getVoiceSentenceHistories()).orElseGet(ArrayList::new);
				List<JSONObject> sentenceHistoryJsons = new ArrayList<>();
				for (VoiceSentenceHistory voiceSentenceHistory : voiceSentenceHistories) {
					JSONObject sentenceHistoryJson = new JSONObject();
					User user = Optional.ofNullable(voiceSentenceHistory.getUser()).orElseGet(User::new);
					sentenceHistoryJson.put("beforeText", voiceSentenceHistory.getBeforeText());
					sentenceHistoryJson.put("userId", user.getPkid());
					sentenceHistoryJson.put("nickname", user.getNickname());
					sentenceHistoryJson.put("createDate", voiceSentenceHistory.getCreateTime());
					sentenceHistoryJsons.add(sentenceHistoryJson);
				}

				//句子信息
				JSONObject paragraphSentenceJson = new JSONObject();
				paragraphSentenceJson.put("id", voiceSentence.getPkid());
				paragraphSentenceJson.put("text", voiceSentence.getText());
				paragraphSentenceJson.put("mark", voiceSentence.getMark());

				paragraphSentenceJson.put("beginTimestamp", voiceSentence.getVoiceBeginTimestamp());
				paragraphSentenceJson.put("endTimestamp", voiceSentence.getVoiceEndTimestamp());
				if(!ObjectUtils.isEmpty(voiceSentence.getUserId())){
					User user = userService.getById(voiceSentence.getUserId());
					paragraphSentenceJson.put("userId", user.getPkid());
					paragraphSentenceJson.put("nickname", user.getNickname());
				}
				paragraphSentenceJson.put("histories", sentenceHistoryJsons);
				paragraphSentenceJsons.add(paragraphSentenceJson);
			}


			paragraphJson.put("voiceUrl", voiceParagraph.getVoicePath());
			paragraphJson.put("voiceSentences", paragraphSentenceJsons);


			paragraphJson.put("id", voiceParagraph.getPkid());
			paragraphJson.put("createTime", voiceParagraph.getCreateTime());
			paragraphJson.put("user", paragraphUserJson);
			paragraphJson.put("opinionStatus", voiceParagraph.getOpinionStatus());
			paragraphJson.put("commentUrl", StringUtils.isEmpty(voiceParagraph.getCommentPath()) ? null : uploadUrl + voiceParagraph.getCommentPath());
			paragraphJson.put("finished", voiceParagraph.getFinished());
			paragraphJson.put("meetingTopic", paragraphTopciJson);

			voiceParagraphJsons.add(paragraphJson);
		}

		return ok(voiceParagraphJsons);
	}




	/**
	 * 获取会议下指定用户的发言记录 分页
	 *
	 * @return com.deskmedia.core.base.ResultBean<java.util.List>
	 * @author chenjiacheng
	 * @since 2020/8/17 13:07
	 */
	@PostMapping("paragraphListByPaging")
	public ResultBean paragraphListByPaging(@RequestBody VoiceRecondRequest request) {

		List<JSONObject> voiceParagraphJsons = new LinkedList<>();


		if (request.getMeetingId() == null) {
			return fail("会议id不能为空");
		}


		//获取会议下指定用户的发言信息
		IPage<VoiceParagraph> voiceParagraphs = voiceParagraphService.findVoiceParagraphListByPageNo(request.getMeetingId(), request.getOpinionStatus(), request.getTopicIds(), request.getUserIds(),request.getPageNo(),request.getPageSize());

		//会议议题键值对
		Map<String, MeetingTopic> meetingTopicMap = meetingTopicService.findApiMeetingTopicByMeetingId(request.getMeetingId()).stream().collect(Collectors.toMap(MeetingTopic::getPkid, (topic) -> topic, (oldTopic, newTopic) -> newTopic));

		//转为JSON
		for (VoiceParagraph voiceParagraph : voiceParagraphs.getRecords()) {

			JSONObject paragraphJson = new JSONObject();
			JSONObject paragraphUserJson = new JSONObject();
			JSONObject paragraphTopciJson = new JSONObject();
			//发言用户信息
			{

				User user = Optional.ofNullable(voiceParagraph.getUser()).orElseGet(User::new);
				paragraphUserJson.put("id", user.getPkid());
				paragraphUserJson.put("nickname", user.getNickname());
				paragraphUserJson.put("avatarPath", StringUtils.isEmpty(user.getAvatarPath()) ? null : uploadUrl + user.getAvatarPath());
				paragraphUserJson.put("company", user.getCompany());
				paragraphUserJson.put("rank", user.getUserRank());
				paragraphUserJson.put("phone", user.getPhone());

			}

			//议题信息
			{

				MeetingTopic meetingTopic = meetingTopicMap.get(voiceParagraph.getTopicId());

				if(request.getMeetingId() != null && meetingTopic !=null){

					paragraphTopciJson.put("topicId", meetingTopic.getPkid());
					paragraphTopciJson.put("topicTitle", meetingTopic.getTitle());

				}

			}

			List<VoiceSentence> sentences = Optional.ofNullable(voiceParagraph.getVoiceSentences()).orElseGet(ArrayList::new);

			List<JSONObject> paragraphSentenceJsons = new ArrayList<>();
			for (VoiceSentence voiceSentence : sentences) {
				//句子历史信息
				List<VoiceSentenceHistory> voiceSentenceHistories = Optional.ofNullable(voiceSentence.getVoiceSentenceHistories()).orElseGet(ArrayList::new);
				List<JSONObject> sentenceHistoryJsons = new ArrayList<>();
				for (VoiceSentenceHistory voiceSentenceHistory : voiceSentenceHistories) {
					JSONObject sentenceHistoryJson = new JSONObject();
					User user = Optional.ofNullable(voiceSentenceHistory.getUser()).orElseGet(User::new);
					sentenceHistoryJson.put("beforeText", voiceSentenceHistory.getBeforeText());
					sentenceHistoryJson.put("userId", user.getPkid());
					sentenceHistoryJson.put("nickname", user.getNickname());
					sentenceHistoryJson.put("createDate", voiceSentenceHistory.getCreateTime());
					sentenceHistoryJsons.add(sentenceHistoryJson);
				}

				//句子信息
				JSONObject paragraphSentenceJson = new JSONObject();
				paragraphSentenceJson.put("id", voiceSentence.getPkid());
				paragraphSentenceJson.put("text", voiceSentence.getText());
				paragraphSentenceJson.put("mark", voiceSentence.getMark());
				paragraphSentenceJson.put("path", voiceSentence.getVoicePath());
				paragraphSentenceJson.put("beginTimestamp", voiceSentence.getVoiceBeginTimestamp());
				paragraphSentenceJson.put("endTimestamp", voiceSentence.getVoiceEndTimestamp());
				/*当前句子真实发言人*/
				if(!ObjectUtils.isEmpty(voiceSentence.getUserId())){
					User user = userService.getById(voiceSentence.getUserId());
					if(!ObjectUtils.isEmpty(user)){
						paragraphSentenceJson.put("userId", user.getPkid());
						paragraphSentenceJson.put("nickname", user.getNickname());
					}
				}
				paragraphSentenceJson.put("histories", sentenceHistoryJsons);
				paragraphSentenceJsons.add(paragraphSentenceJson);
			}


			paragraphJson.put("voiceUrl",  uploadUrl + voiceParagraph.getVoicePath());
			paragraphJson.put("voiceSentences", paragraphSentenceJsons);

			paragraphJson.put("id", voiceParagraph.getPkid());
			paragraphJson.put("createTime", voiceParagraph.getCreateTime());
			paragraphJson.put("user", paragraphUserJson);
			paragraphJson.put("opinionStatus", voiceParagraph.getOpinionStatus());
			paragraphJson.put("commentUrl", StringUtils.isEmpty(voiceParagraph.getCommentPath()) ? null : uploadUrl + voiceParagraph.getCommentPath());
			paragraphJson.put("finished", voiceParagraph.getFinished());
			paragraphJson.put("meetingTopic", paragraphTopciJson);
			paragraphJson.put("sort", voiceParagraph.getSort());

			voiceParagraphJsons.add(paragraphJson);
		}
		IPage<JSONObject> pageInfos = new Page<>();
		pageInfos.setPages(voiceParagraphs.getPages());
		pageInfos.setCurrent(voiceParagraphs.getCurrent());
		pageInfos.setRecords(voiceParagraphJsons);
		pageInfos.setTotal(voiceParagraphs.getTotal());
		return ok(pageInfos);
	}



	/**
	 * 获取会议下的发言列表
	 * @return com.deskmedia.core.base.ResultBean<java.util.List>
	 * @author chenjiacheng
	 * @since 2020/8/17 13:07
	 */
	@PostMapping("paragraphAllList")
	public ResultBean paragraphAllList(String meetingId) {

		if (meetingId == null) {
			return fail("会议id不能为空");
		}

		List<JSONObject> voiceParagraphJsons = new LinkedList<>();


		//获取会议下指定用户的发言信息
		List<VoiceParagraph> voiceParagraphs = voiceParagraphService.findVoiceParagraphList(meetingId, null, null, null);

		//段落议题id集合
		Set<String> voiceParagraphIds = voiceParagraphs.stream().map(VoiceParagraph::getTopicId).collect(Collectors.toSet());

		//转为JSON
		for (VoiceParagraph voiceParagraph : voiceParagraphs) {

			JSONObject paragraphJson = new JSONObject();
			JSONObject paragraphUserJson = new JSONObject();
			List<JSONObject> paragraphSentenceJsons = new ArrayList<>();

			//发言用户信息
			{

				User user = Optional.ofNullable(voiceParagraph.getUser()).orElseGet(User::new);
				paragraphUserJson.put("id", user.getPkid());
				paragraphUserJson.put("nickname", user.getNickname());
				paragraphUserJson.put("avatarPath", StringUtils.isEmpty(user.getAvatarPath()) ? null : uploadUrl + user.getAvatarPath());
				paragraphUserJson.put("company", user.getCompany());
				paragraphUserJson.put("rank", user.getUserRank());
				paragraphUserJson.put("phone", user.getPhone());

			}


			//段落句子信息
			{

				List<VoiceSentence> voiceSentences = Optional.ofNullable(voiceParagraph.getVoiceSentences()).orElseGet(ArrayList::new);

				for (VoiceSentence voiceSentence : voiceSentences) {

					//句子信息
					JSONObject paragraphSentenceJson = new JSONObject();
					paragraphSentenceJson.put("id", voiceSentence.getPkid());
					paragraphSentenceJson.put("text", voiceSentence.getText());
					paragraphSentenceJson.put("mark", voiceSentence.getMark());
					paragraphSentenceJson.put("beginTimestamp", voiceSentence.getVoiceBeginTimestamp());
					paragraphSentenceJson.put("endTimestamp",voiceSentence.getVoiceEndTimestamp());
					paragraphSentenceJsons.add(paragraphSentenceJson);
				}
			}

			paragraphJson.put("id", voiceParagraph.getPkid());
			paragraphJson.put("voiceUrl", StringUtils.isEmpty(voiceParagraph.getVoicePath()) ? null : uploadUrl + voiceParagraph.getVoicePath());
			paragraphJson.put("createTime", voiceParagraph.getCreateTime());
			paragraphJson.put("user", paragraphUserJson);
			paragraphJson.put("voiceSentences", paragraphSentenceJsons);
			paragraphJson.put("opinionStatus", voiceParagraph.getOpinionStatus());
			paragraphJson.put("commentUrl", StringUtils.isEmpty(voiceParagraph.getCommentPath()) ? null : uploadUrl + voiceParagraph.getCommentPath());


			voiceParagraphJsons.add(paragraphJson);
		}

		return ok(voiceParagraphJsons);
	}




	/***
	 * 添加语音段落
	 * @param addParagraphRequest
	 * @return
	 */
	@PostMapping("addParagraph")
	public ResultBean addParagraph(@RequestBody AddParagraphRequest addParagraphRequest) {

//		if (ObjectUtils.isEmpty(addParagraphRequest.getUserId())) {
//			return fail("发言用户id不能为空");
//		}


		Date nowDate = new Date();


		synchronized (this) {

			String topicId = null;
			Integer sort = null;

			//在指定的段落后加段
			if(!ObjectUtils.isEmpty(addParagraphRequest.getPreParagraphId())){

				//获取前一段信息
				VoiceParagraph preParagraphInfo = voiceParagraphService.getById(addParagraphRequest.getPreParagraphId());

				if (preParagraphInfo == null) {
					return fail("未获取到前一个段落的信息");
				}

				sort = preParagraphInfo.getSort() + 1;
				topicId = preParagraphInfo.getTopicId();

				//更新该段落之后的段落sort值+1
				 voiceParagraphService.incrementSortForMeeting(addParagraphRequest.getMeetingId(), preParagraphInfo.getSort());
			}

			else{

				MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(addParagraphRequest.getMeetingId());

				if(meetingTopic == null){
					return fail("未获取到议题信息");
				}

				topicId = meetingTopic.getPkid();
				sort = Optional.ofNullable(voiceParagraphService.findParagraphMacSort(addParagraphRequest.getMeetingId())).orElse(VoiceParagraph.DEFAULT_INITIAL_SORT);
			}


			//句子信息
			VoiceParagraph voiceParagraph = new VoiceParagraph();
			voiceParagraph.setMeetingId(addParagraphRequest.getMeetingId());
			voiceParagraph.setTopicId(topicId);
			voiceParagraph.setUserId(addParagraphRequest.getUserId());
			voiceParagraph.setCreateTime(nowDate);
			voiceParagraph.setCreateTime(nowDate);
			voiceParagraph.setSort(sort);
			voiceParagraph.setVoicePath(null);
			voiceParagraph.setFinished(true);
			voiceParagraph.setOpinionStatus(VoiceParagraphOpinionStatus.FIRST_DRAFT.getValue());

			return ok(voiceParagraphService.saveAddParagraph(voiceParagraph, addParagraphRequest.getText()));
		}

	}


	/**
	 * 换段
	 * 将指定段落下的句子换到另一个新的段落下
	 *
	 * @param paragraphId 指定的段落id
	 * @param userId      新段落的发言人id
	 * @param sentenceIds 选中的句子id集合
	 * @return com.deskmedia.base.ResultBean
	 * @author chenjiacheng
	 * @since 2020/8/18 11:06
	 */
	@PostMapping("swapParagraph")
	public ResultBean swapParagraph(String paragraphId, String userId, @RequestParam(required = false) List<String> sentenceIds) {

		if (paragraphId == null) {
			return fail("段落id不能为空");
		}

		if (CollectionUtils.isEmpty(sentenceIds)) {
			return fail("请选择要交换的句子");
		}




		synchronized (this) {

			//获取句子信息
			VoiceParagraph oldVoiceParagraph = voiceParagraphService.getById(paragraphId);

			//获取段落下全部句子
			List<VoiceSentence> allSentences = voiceSentenceService.findVoiceSentenceByParagraphId(paragraphId);

			if (oldVoiceParagraph == null) {
				return fail("未获取指定的段落信息");
			}

			//正在识别中，不允许换段
			if(!oldVoiceParagraph.getFinished()){
				return fail("正在识别中，不允许换段");
			}

			if (CollectionUtils.isEmpty(allSentences)) {
				return fail("未获取到要交换的句子");
			}


			//超过一句话才进行换段
			if (allSentences.size() > 1) {

				//创建新的
				String targetAbsolutePath =  oldVoiceParagraph.getVoicePath();
				String sourceAbsolutePath = oldVoiceParagraph.getVoicePath();

				//获取不需要交换的句子
				List<VoiceSentence> keepSourceSentences = new ArrayList<>();

				//获取需要交换的句子
				List<VoiceSentence> waitSwapSentences = new ArrayList<>();

				//开始截取的位置
				int beginTimestamp = 0;

				//结束截取的位置
				int endTimestamp = 0;

				//需要交换的第一个句子的位置
				int swapOneSentencesIndex = 0;


				for (int i = 0; i < allSentences.size(); i++) {


					VoiceSentence sentence = new VoiceSentence();
					BeanUtils.copyProperties(allSentences.get(i), sentence);


					//验证是否为需要修改的句子
					if (sentenceIds.contains(sentence.getPkid())) {


						//添加到等待交换的集合中
						waitSwapSentences.add(sentence);
						//第一句话
						if (waitSwapSentences.size() == 1) {

							swapOneSentencesIndex = keepSourceSentences.size();

							//如果是第一句话，则从音频开始截取时间，否则从指定时间截取
							if (i == 0) {
								beginTimestamp = -1;
							} else {
								beginTimestamp = allSentences.get(i).getVoiceBeginTimestamp();
							}
						}

						//最后一句话
						if (waitSwapSentences.size() == (sentenceIds.indexOf(sentence.getPkid()) + 1)) {

							//如果是最后一句话，则截取到音频结束时间，否则从指定时间截取
							if (i == allSentences.size() - 1) {
								endTimestamp = -1;
							} else {
								endTimestamp = allSentences.get(i).getVoiceEndTimestamp();
							}
						}
					} else {
						keepSourceSentences.add(sentence);
					}
				}

				//生成新文件路径
				String newVoicePath;

				//特殊情况，如果全部句子需要交换则不进行交换
				if (allSentences.size() != waitSwapSentences.size()) {

					try {


						//更新源段落文件信息
						oldVoiceParagraph.setVoicePath(oldVoiceParagraph.getVoicePath());

					} catch (Exception e) {
						log.error("进行语音换段操作时，截取源音频文件失败", e);
						return fail("截取源音频文件失败");
					}


					//计算裁去的句子总时长
					int subtractCountTime = 0;
					{

						//需要交换的最后一句话的结束时间-需要交换的第一句话的开始时间
						subtractCountTime = waitSwapSentences.get(waitSwapSentences.size() - 1).getVoiceEndTimestamp() - waitSwapSentences.get(0).getVoiceBeginTimestamp();

						//如果是第一段，要加上0到第一句话开始之间的时间
						/*if (waitSwapSentences.get(0).getSort().equals(VoiceSentence.DEFAULT_INITIAL_SORT)) {
							subtractCountTime += Math.abs(0 - allSentences.get(0).getVoiceBeginTimestamp());
						}*/

						//如果是第一句话被交换，要加上0到第一句话开始之间的时间
						if(waitSwapSentences.get(0).getPkid().equals(allSentences.get(0).getPkid())){
							subtractCountTime += Math.abs(0 - waitSwapSentences.get(0).getVoiceBeginTimestamp());
						}

					}


					//重置每句话的开始与结束时间
					for (int i = swapOneSentencesIndex; i < keepSourceSentences.size(); i++) {
						VoiceSentence voiceSentence = keepSourceSentences.get(i);
						voiceSentence.setVoiceBeginTimestamp(NumberUtils.unableNegative(voiceSentence.getVoiceBeginTimestamp() - subtractCountTime));
						voiceSentence.setVoiceEndTimestamp(NumberUtils.unableNegative(voiceSentence.getVoiceEndTimestamp() - subtractCountTime));
					}

					//上一个句子的音频结束时间
					int previousSentenceVoiceEndTimestamp = 0;



					//修改句子信息
					for (int i = 0; i < waitSwapSentences.size(); i++) {

						VoiceSentence sentence = waitSwapSentences.get(i);


						int frontSentenceEndTimestamp = VoiceSentence.getFrontSentenceEndTimestamp(allSentences, sentence.getPkid());

						//重新设置句子音频开始和结束时间戳

						//第一个句子
						if (i == 0) {

							//第一句话
							if(sentence.getPkid().equals(allSentences.get(0).getPkid())){
								previousSentenceVoiceEndTimestamp = allSentences.get(0).getVoiceBeginTimestamp();
							}

							sentence.setVoiceEndTimestamp(NumberUtils.unableNegative(previousSentenceVoiceEndTimestamp + sentence.getVoiceEndTimestamp() - sentence.getVoiceBeginTimestamp()));
							sentence.setVoiceBeginTimestamp(previousSentenceVoiceEndTimestamp);

						} else {

							//当前句子的开始与上一个句子的差值
							int frontSentenceDifference = sentence.getVoiceBeginTimestamp() - frontSentenceEndTimestamp;
							sentence.setVoiceEndTimestamp(NumberUtils.unableNegative(frontSentenceDifference + previousSentenceVoiceEndTimestamp + sentence.getVoiceEndTimestamp() - sentence.getVoiceBeginTimestamp()));
							sentence.setVoiceBeginTimestamp(frontSentenceDifference + previousSentenceVoiceEndTimestamp);
						}



						previousSentenceVoiceEndTimestamp = sentence.getVoiceEndTimestamp();

						//设置新的段落id
						//将id置空
						sentence.setPkid(null);

					}

					VoiceParagraph newVoiceParagraph = new VoiceParagraph();
					BeanUtils.copyProperties(oldVoiceParagraph, newVoiceParagraph);

					//指定发言人
					newVoiceParagraph.setPkid(null);
					newVoiceParagraph.setUserId(userId);
					newVoiceParagraph.setSort(newVoiceParagraph.getSort() + 1);
					//设置新的音频文件路径（相对路径）
					newVoiceParagraph.setVoicePath(oldVoiceParagraph.getVoicePath());

					//换段
					voiceParagraphService.swapParagraph(oldVoiceParagraph, newVoiceParagraph, waitSwapSentences, keepSourceSentences);

				}
			}
		}

		return ok();
	}


	/**
	 * 删除指定的段落
	 *
	 * @param paragraphId
	 * @return com.deskmedia.base.ResultBean
	 * @author chenjiacheng
	 * @since 2020/8/18 11:06
	 */
	@PostMapping("deleteParagraph")
	public ResultBean deleteParagraph(@RequestBody JSONObject paragraphId) {

		if (ObjectUtils.isEmpty(paragraphId)) {
			return fail("段落id不能为空");
		}

		VoiceParagraph voiceParagraph = voiceParagraphService.getById(paragraphId.getString("paragraphId"));
		if(ObjectUtils.isEmpty(voiceParagraph)){
			return fail("不存在的段落id："+paragraphId);
		}
		//段落是否完成
		if(!voiceParagraph.getFinished()){
			return fail("正在识别中，不允许删除");
		}

		if (voiceParagraph != null) {
			voiceParagraphService.deleteParagraph(voiceParagraph);
		} else {
			log.warn("删除语音段落时，未获取到语音段落信息， 语音段落id{}", paragraphId);
		}

		return ok();
	}



	/**
	 * 指定段落的发言人
	 *
	 * @param paragraphId
	 * @param userId
	 * @return com.deskmedia.base.ResultBean
	 * @author chenjiacheng
	 * @since 2020/8/20 16:51
	 */
	@PostMapping("updateParagraphUser")
	public ResultBean swapParagraphUser(String paragraphId, String userId) {

		if (paragraphId == null) {
			return fail("段落id不能为空");
		}

		if (userId == null) {
			return fail("用户id不能为空");
		}

		VoiceParagraph voiceParagraph = voiceParagraphService.getById(paragraphId);

		//不能为空
		if (voiceParagraph != null) {

			voiceParagraph.setUserId(userId);
			voiceParagraphService.updateById(voiceParagraph);

			return ok();
		} else {
			return fail("未获取到指定段落信息");
		}
	}

	/**
	 * 修改句子
	 * 参数实例：[{"id":100,"text":"床前明月光"}]
	 *
	 * @param updateSentences
	 * @return com.deskmedia.base.ResultBean
	 * @author chenjiacheng
	 * @since 2020/8/20 16:51
	 */
	@PostMapping("updateSentence")
	public ResultBean updateSentence(@RequestBody UpdateSentenceRequest updateSentences) {

		log.error("修改句子 参数={}", updateSentences);

		Date nowDate = new Date();

		if(ObjectUtils.isEmpty(updateSentences.getParagraphId())){
			throw new OtherException("缺少段落id参数");
		}

		if (!ObjectUtils.isEmpty(updateSentences) && !ObjectUtils.isEmpty(updateSentences.getUpdateSentences())) {


			//等待更新的句子
			List<VoiceSentence> waitUpdateSentence = new ArrayList<>();

			//句子的历史记录
			List<VoiceSentenceHistory> waitSaveSentenceHistory = new ArrayList<>();

			//获取要更新的句子信息
			Map<String, VoiceSentence> sentenceMap = voiceSentenceService.findVoiceSentenceMarks(updateSentences.getUpdateSentences().stream().filter(updateSentence -> updateSentence.getMark() != null).map(updateSentence -> updateSentence.getMark()).collect(Collectors.toList()),updateSentences.getParagraphId()).stream().collect(Collectors.toMap(VoiceSentence::getMark, (sentence) -> sentence, (first, last) -> first));


			for (UpdateSentenceRequest.SentenceInfo sentenceInfo : updateSentences.getUpdateSentences()) {


				VoiceSentence voiceSentence = sentenceMap.get(sentenceInfo.getMark());

				//验证句子是否修改
				if (voiceSentence != null && !sentenceInfo.getText().equals(voiceSentence.getText())) {

					//创建句子的修改记录
					VoiceSentenceHistory voiceSentenceHistory = new VoiceSentenceHistory();
					voiceSentenceHistory.setUserId(updateSentences.getUserId());
					voiceSentenceHistory.setSentenceId(sentenceInfo.getId());
					//句子未修改前的内容
					voiceSentenceHistory.setBeforeText(voiceSentence.getText());
					voiceSentenceHistory.setCreateTime(nowDate);
					//句子修改后的内容
					voiceSentence.setText(sentenceInfo.getText());
					waitUpdateSentence.add(voiceSentence);
					waitSaveSentenceHistory.add(voiceSentenceHistory);
				}

			}

			voiceSentenceService.updateVoiceSentence(waitUpdateSentence, waitSaveSentenceHistory);
		} else {
			return fail("未获取到要更新的句子信息");
		}

		return ok();

	}


	/**
	 * 获取段落信息
	 *
	 * @param paragraphId
	 * @return com.deskmedia.vo.VoiceParagraphVo
	 * @author chenjiacheng
	 * @since 2020/9/7 16:56
	 */
	@PostMapping("/paragraph/info")
	public ResultBean paragraphInfo(@RequestBody String paragraphId) {
		VoiceParagraph voiceParagraph = voiceParagraphService.getById(paragraphId);
		JSONObject paragraphJson = new JSONObject();
		paragraphJson.put("id", voiceParagraph.getPkid());
		paragraphJson.put("voiceUrl", voiceParagraph.getVoicePath());
		paragraphJson.put("createTime", voiceParagraph.getCreateTime());
		paragraphJson.put("opinionStatus", voiceParagraph.getOpinionStatus());
		paragraphJson.put("commentUrl", StringUtils.isEmpty(voiceParagraph.getCommentPath()) ? null : uploadUrl + voiceParagraph.getCommentPath());

		return ok(paragraphJson);
	}


	/**
	 * 获取句子信息
	 *
	 * @param getSentenceInfoRequest
	 * @return com.deskmedia.vo.VoiceParagraphVo
	 * @author chenjiacheng
	 * @since 2020/9/7 16:56
	 */
	@PostMapping("/sentence/info")
	public ResultBean sentenceInfo(@RequestBody GetSentenceInfoRequest getSentenceInfoRequest) {

		VoiceSentence voiceSentence = new VoiceSentence();
		LambdaQueryWrapperX<VoiceSentence> lambdaQueryWrapperX = new LambdaQueryWrapperX<>();
		if (StringUtils.isNotBlank(getSentenceInfoRequest.getSentenceMark()) && getSentenceInfoRequest.getParagraphId() != null) {
//			voiceSentence.setParagraphId(getSentenceInfoRequest.getParagraphId());
//			voiceSentence.setMark(getSentenceInfoRequest.getSentenceMark());
			lambdaQueryWrapperX.eq(VoiceSentence::getParagraphId, getSentenceInfoRequest.getParagraphId());
			lambdaQueryWrapperX.eq(VoiceSentence::getMark, getSentenceInfoRequest.getSentenceMark());
		} else {
			if(ObjectUtils.isEmpty(getSentenceInfoRequest.getSentenceId())){
				throw new OtherException("缺少句子id");
			}
			lambdaQueryWrapperX.eq(VoiceSentence::getPkid, getSentenceInfoRequest.getSentenceId());
//			voiceSentence.setPkid(getSentenceInfoRequest.getSentenceId());
		}

		voiceSentence = voiceSentenceService.getOne(lambdaQueryWrapperX);

		//句子信息
		JSONObject paragraphSentenceJson = new JSONObject();
		paragraphSentenceJson.put("id", voiceSentence.getPkid());
		paragraphSentenceJson.put("text", voiceSentence.getText());
		paragraphSentenceJson.put("mark", voiceSentence.getMark());
		paragraphSentenceJson.put("path", voiceSentence.getVoicePath());
		if(!ObjectUtils.isEmpty(voiceSentence.getUserId())){
			User user = userService.getById(voiceSentence.getUserId());
			if(!ObjectUtils.isEmpty(user)){
				paragraphSentenceJson.put("userName",user.getNickname());
			}
		}
		paragraphSentenceJson.put("beginTimestamp", voiceSentence.getVoiceBeginTimestamp());
		paragraphSentenceJson.put("endTimestamp",voiceSentence.getVoiceEndTimestamp());
		return ok(paragraphSentenceJson);
	}





	/**
	 * 申请批示
	 * @author chenjiacheng
	 * @since 2020/9/11 14:09
	 * @param paragraphId
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("/apply/comment")
	public ResultBean applyComment(String paragraphId){

		if (paragraphId == null) {
			return fail("段落id不能为空");
		}

		VoiceParagraph voiceParagraph = voiceParagraphService.getById(paragraphId);

		//不能为空
		if (voiceParagraph == null) {
			return fail("未获取到指定段落信息");
		}

		//段落是否完成
		if(!voiceParagraph.getFinished()){
			return fail("正在识别中，不允许申请批示");
		}

		voiceParagraph.setOpinionStatus(VoiceParagraphOpinionStatus.REVISE_DRAFT.getValue());
		voiceParagraphService.updateById(voiceParagraph);
		return ok();
	}


	/**
	 * 段落签名
	 * @author chenjiacheng
	 * @since 2020/9/11 14:09
	 * @param paragraphId
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("/paragraph/signature")
	public ResultBean paragraphSignature(String paragraphId){

		if (paragraphId == null) {
			return fail("段落id不能为空");
		}

		VoiceParagraph voiceParagraph = voiceParagraphService.getById(paragraphId);

		//不能为空
		if (voiceParagraph == null) {
			return fail("未获取到指定段落信息");
		}

		voiceParagraph.setOpinionStatus(VoiceParagraphOpinionStatus.FINAL_DRAFT.getValue());
		voiceParagraphService.updateById(voiceParagraph);
		return ok();
	}


	/**
	 * 开关麦克风
	 */
	@PostMapping("/mikeContrl")
	public ResultBean mikeContrl(@RequestBody MikeContrlRequest mikeContrlRequest) {
		Map<String, Object> params = new HashMap<>();
		params.put("isOpen", mikeContrlRequest.isOpen());
		params.put("isVoicePickup",mikeContrlRequest.isVoicePickup());
		params.put("meetingId", mikeContrlRequest.getMeetingId());
		params.put("topicId", mikeContrlRequest.getTopicId());
		params.put("mac", mikeContrlRequest.getMac());
		params.put("userName", mikeContrlRequest.getUserName());
		params.put("userId", mikeContrlRequest.getUserId());
		params.put("mikeNo", mikeContrlRequest.getMikeNo());
		params.put("roomNo", mikeContrlRequest.getRoomNo());
		Map<String, String> headers = MapUtil.of(
				"Auth_code", authCode.get()
		);
		//获取终端信息
		Node node = nodeService.findNodeDetailInfoByMac(mikeContrlRequest.getMac());
		if(ObjectUtils.isEmpty(node)){
			throw new OtherException("未获取到终端信息");
		}
		TopicUser topicUser = topicUserService.findApiNodeJoinUserInfo(mikeContrlRequest.getMeetingId(), mikeContrlRequest.getTopicId(), node.getPkid());
		if(ObjectUtils.isEmpty(topicUser)){
			throw new OtherException("未获取到参会人员信息");
		}
		if(!ObjectUtils.isEmpty(topicUser.getUserId())){
			User user = userService.getById(topicUser.getUserId());
			if(!ObjectUtils.isEmpty(user)){
				params.put("userName",user.getNickname());
				params.put("userId", user.getPkid());
			}
		}
		if(!ObjectUtils.isEmpty(node.getMikeNo())){
			RoomNodeRel roomNodeRel = nodeRelService.getOne(new LambdaQueryWrapperX<RoomNodeRel>().eq(RoomNodeRel::getNodeId, node.getPkid()));
			if(!ObjectUtils.isEmpty(roomNodeRel)){
				Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNodeRel.getRoomNo());
				if(!ObjectUtils.isEmpty(boardroom)){
					List<TcpConfig> tcpConfigs = tcConfigService.findRoomTCPConfig(boardroom.getPkid(), ConfigUse.speakHost.getValue());
					if(!ObjectUtils.isEmpty(tcpConfigs)){
						params.put("ip", tcpConfigs.get(0).getIp());
						params.put("port", tcpConfigs.get(0).getPort());
						params.put("mikeNo", node.getMikeNo());
					}
				}
			}
		}

		String str = HttpUtil.createPost(voiceHost + "/mic/voiceContrl").addHeaders(headers).form(params).execute().body();
		ResultBean resultBean = JSONObject.parseObject(str,ResultBean.class);
		return resultBean;
	}

	/**
	 * 语音识别开关状态
	 */
	@PostMapping("/mikeStatus")
	public ResultBean mikeStatus(@RequestBody JSONObject jsonObject) {
		String meetingId = jsonObject.getString("meetingId");
		String mac = jsonObject.getString("mac");
		if(ObjectUtils.isEmpty(meetingId)){
			throw new OtherException("缺少必要参数");
		}
		Map<String, Object> params = new HashMap<>();
		params.put("meetingId", meetingId);
		params.put("mac", mac);
		Map<String, String> headers = MapUtil.of(
				"Auth_code", authCode.get()
		);
		String str = HttpUtil.createPost(voiceHost + "/mic/mikeStatus").addHeaders(headers).form(params).execute().body();
		ResultBean resultBean = JSONObject.parseObject(str,ResultBean.class);
		return resultBean;
	}


	/**
	 * 修改句子 注册声纹
	 */
	@PostMapping("/updateSpeakerForSentence")
	public ResultBean updateSpeakerForSentence(@RequestBody UpdateAndRegisterRequest updateAndRegisterRequest) {
		if(ObjectUtils.isEmpty(updateAndRegisterRequest.getSentencesMarks())
				|| ObjectUtils.isEmpty(updateAndRegisterRequest.getParagraphId())
				|| ObjectUtils.isEmpty(updateAndRegisterRequest.getUserName())
				|| ObjectUtils.isEmpty(updateAndRegisterRequest.getUserId())){
			return fail("缺少必要参数");
		}
		VoiceParagraph voiceParagraph = voiceParagraphService.getById(updateAndRegisterRequest.getParagraphId());
		if(ObjectUtils.isEmpty(voiceParagraph)){
			return fail("不存在的段落");
		}
		voiceSentenceService.updateSpeakerForSentence(voiceParagraph, updateAndRegisterRequest.getSentencesMarks(), updateAndRegisterRequest.getUserId());
		if(updateAndRegisterRequest.isRegister()){
			Map<String, Object> params = new HashMap<>();
			params.put("paragraphId", voiceParagraph.getPkid());
			params.put("sentencesMarks",updateAndRegisterRequest.getSentencesMarks());
			params.put("SpeakerId", updateAndRegisterRequest.getUserId());
			params.put("userName", updateAndRegisterRequest.getUserName());
			Map<String, String> headers = MapUtil.of(
					"Auth_code", authCode.get()
			);
			String str = HttpUtil.createPost(voiceHost + "/voice/registerPrintByParagraph").addHeaders(headers).form(params).execute().body();
			return JSONObject.parseObject(str,ResultBean.class);
		}

		return ok("更新成功");
	}




	/**
	 * 整理句子段落
	 */
	@PostMapping("/updateSentenceForParagraph")
	public synchronized ResultBean updateSentenceForParagraph(@RequestBody List<VoiceParagraph> requests) {
		if(ObjectUtils.isEmpty(requests)){
			return fail("缺少必要参数");
		}
		//登录信息
		AuthInfo authInfo = getAuthInfo();
		//用户id
		String userId = authInfo.getUserId();

//		for (VoiceParagraph request : requests) {
//			for (VoiceSentence voiceSentence : request.getVoiceSentences()) {
//				if(ObjectUtils.isEmpty(voiceSentence.getMark())){
//					throw new OtherException("缺少句子mark参数");
//				}
//			}
//		}
		List<VoiceParagraph> voiceParagraphs = voiceParagraphService.updateSentenceForParagraph(requests,userId);
//		VoiceParagraph voiceParagraph = voiceParagraphs.get(voiceParagraphs.size()-1);
//		Map<String, Object> params = new HashMap<>();
//		params.put("meetingId", voiceParagraph.getMeetingId());
//		params.put("paragrapId", voiceParagraph.getPkid());
//		Map<String, String> headers = MapUtil.of(
//				"Auth_code", authCode.get()
//		);
//		HttpUtil.createPost(voiceHost + "/voice/updateParagrapId").addHeaders(headers).form(params).execute().body();
		return ok(voiceParagraphs);
	}


	/**
	 * 合并段落
	 */
	@PostMapping("/mergeParagraph")
	public ResultBean mergeParagraph(@RequestBody MergeParagraphRequest mergeParagraphRequest) {
		if(ObjectUtils.isEmpty(mergeParagraphRequest.getPreParagraphId())||ObjectUtils.isEmpty(mergeParagraphRequest.getLastParagraphId())){
			return fail("缺少必要参数");
		}

		return ok(voiceParagraphService.updateMergeParagraph(mergeParagraphRequest.getPreParagraphId(),mergeParagraphRequest.getLastParagraphId()));
	}



	/**
	 * 拆分自编辑段落
	 */
	@PostMapping("/splitParagraph")
	public ResultBean splitParagraph(@RequestBody VoiceParagraph splitParagraphRequests) {
		if(ObjectUtils.isEmpty(splitParagraphRequests)){
			return fail("缺少必要参数");
		}
		return ok(voiceParagraphService.updateSplitParagraph(splitParagraphRequests));
	}

	/**
	 * 拆分自编辑段落
	 */
	@PostMapping("/splitParagraphs")
	public ResultBean splitParagraphs(@RequestBody List<VoiceParagraph> splitParagraphRequests) {
		if(ObjectUtils.isEmpty(splitParagraphRequests)){
			return fail("缺少必要参数");
		}
		return ok(voiceParagraphService.updateSplitParagraphs(splitParagraphRequests));
	}

	/**
	 * 拆分自编辑段落
	 */
	@PostMapping("/getVoiceUrlByPid")
	public ResultBean getVoiceUrlByPid(@RequestBody JSONObject jsonObject) {
		String paragraphId = jsonObject.getString("paragraphId");
		if(ObjectUtils.isEmpty(paragraphId)){
			return fail("缺少必要参数");
		}
		VoiceParagraph voiceParagraph = voiceParagraphService.getById(paragraphId);
		if(!ObjectUtils.isEmpty(voiceParagraph)){
			return ok(uploadUrl+voiceParagraph.getVoicePath());
		}else{
			return fail("不存在语音记录");
		}

	}

	/**
	 * 拆分自编辑段落
	 */
	@PostMapping("/getRequestUrl")
	public ResultBean getRequestUrl() {
		return ok(uploadUrl);
	}

//	public static void main(String[] args) throws Exception {
//			File file  = new File("C:\\Users\\desktop\\Desktop\\output123.doc");
//			file.createNewFile();
//			//创建Word Document对象
//			Document document = new Document(file.getAbsolutePath());
//
//			DocumentBuilder builder = new DocumentBuilder(document);
//			//通过insertHtml功能插入html片段(此处通过读取网页内容方式实现），实际可根据项目从库中获取
//			builder.insertHtml("<div class=\"ql-editor\" data-gramm=\"false\" contenteditable=\"true\" data-placeholder=\"写点什么吧 ~\"><p style=\"margin-bottom: 11px; text-align: center;\"><strong>菜市场上厕所会议通知</strong></p><p style=\"margin-bottom: 8px;\">一、会议时间：2024-12-06 23:30:00</p><p style=\"margin-bottom: 8px;\">二、会议地点：</p><p style=\"margin-bottom: 8px;\">三、会议形式： 现场会 </p><p style=\"margin-bottom: 8px;\">四、参会人员：</p><p style=\"margin-bottom: 8px;\"><br></p><p style=\"margin-bottom: 8px;\"><br></p><p style=\"margin-bottom: 8px;\">五、会议议程：</p><p style=\"margin-bottom: 8px;\">1、默认议题</p><p style=\"margin-bottom: 8px;\">腾讯会议直播链接：</p><p style=\"margin-bottom: 8px;\">Teams会议直播链接：</p></div><div class=\"ql-clipboard\" contenteditable=\"true\" tabindex=\"-1\"></div>");
//			//保存word文件
//			document.save(file.getAbsolutePath(), SaveFormat.DOCX);
//			//保存PDF文件
//			//document.save("/app/result.docx",SaveFormat.PDF);
//			//save是一个多重载方法，也可以保存成流返回给前端
//	}

}
