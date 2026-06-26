package com.deskmedia.business.voice.entity;


import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HtmlUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.utils.IUtils;
import com.deskmedia.utils.UUIDUtils;
import lombok.Data;
import lombok.experimental.FieldNameConstants;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 语音段落
 * @author chenjiacheng
 * @since 2020/8/18 9:40
 */
@Data
@FieldNameConstants
@TableName("tbl_voice_paragraph")
public class VoiceParagraph extends BaseEntity {

	/***
	 * 初始排序
	 */
	public static final int DEFAULT_INITIAL_SORT = 1;

	/***
	 * 语音文件后缀
	 */
	public static final String VOICE_FILE_SUFFIX = "wav";

	/***
	 * 批示文件后缀
	 */
	public static final String COMMENT_FILE_SUFFIX = "jpg";

	/**
	 * 用户id
	 */
	@TableField("user_id")
	private String userId;

	/**
	 * 会议id
	 */
	@TableField("meeting_id")
	private String meetingId;

	/**
	 * 议题id
	 */
	@TableField("topic_id")
	private String topicId;

	/**
	 * 语音文件路径
	 */
	@TableField("voice_path")
	private String voicePath;

	/**
	 * 是否完成
	 */
	@TableField("finished")
	private Boolean finished;

	/**
	 * 意见状态 1：初稿、2：修订稿、3：终稿
	 */
	@TableField("opinion_status")
	private Integer opinionStatus;

	/**
	 * 批注图片路径
	 */
	@TableField("comment_path")
	private String commentPath;

	/**
	 * 签名图片路径
	 */
	@TableField("sign_path")
	private String signPath;

	/**
	 * voice服务的段落id
	 */
	@TableField("guid")
	private String guid;

	/**
	 * 排序
	 */
	@TableField("sort")
	private Integer sort;



	/***
	 * 音频文件绝对路径
	 */
	@TableField(exist = false)
	private String voiceAbsolutePath;

	/***
	 * 发言人信息
	 */
	@TableField(exist = false)
	private User user;

	/***
	 * 句子集合
	 */
	@TableField(exist = false)
	private List<VoiceSentence> voiceSentences;

	/***
	 * 会议议题信息
	 */
	@TableField(exist = false)
	private MeetingTopic meetingTopic;

	/**
	 * 生成语音音频文件路径
	 * @author chenjiacheng
	 * @since 2020/8/18 13:45
	 * @param meetingId
	 * @param userId
	 * @return java.lang.String
	 */
	public static String getVoicePath(String meetingId, String userId, String suffix){
		return String.format("/%s/%s/%s.%s", meetingId, userId, UUIDUtils.getUUID(), suffix);
	}


	/**
	 * 将语音段落信息封装为会议记录JSON数据
	 * 结构如下：
	 * [{
	 *     //议题名称
	 *     topicTitle:一号议题,
	 *     //发言列表
	 *     speaks:[{
	 *         //发言人昵称
	 *         nickname:"李白",
	 *         //发言内容
	 *         content:"床前明月光，疑是地上霜。举头望明月，低头思故乡。",
	 *         //发言时间
	 *         datetime:"2020-9-15 13:54"
	 *     }]
	 * }]
	 * @author chenjiacheng
	 * @since 2020/9/15 11:57
	 * @param topicParagraphs 每个议题下的发言记录
	 * @return com.alibaba.fastjson.JSONObject
	 */
	public static JSONArray getMeetingMinutesSpeakJson(Map<MeetingTopic, List<VoiceParagraph>> topicParagraphs){

		JSONArray speakJsons = new JSONArray();

		for (Map.Entry<MeetingTopic, List<VoiceParagraph>> entry : topicParagraphs.entrySet()) {
			MeetingTopic key = entry.getKey();
			List<VoiceParagraph> value = entry.getValue();
			speakJsons.add(JSONObject.parseObject(JSONObject.toJSONString(ExportStruct.generatorExportStruct(key, value))));
		}

		return speakJsons;

	}

	public static JSONArray getMeetingMinutesSpeakJson4Ab(Map<MeetingTopic, List<VoiceParagraph>> topicParagraphs){

		JSONArray speakJsons = new JSONArray();

		for (Map.Entry<MeetingTopic, List<VoiceParagraph>> entry : topicParagraphs.entrySet()) {
			MeetingTopic key = entry.getKey();
			List<VoiceParagraph> value = entry.getValue();
			speakJsons.add(JSONObject.parseObject(JSONObject.toJSONString(ExportStruct.generatorExportStruct4Ab(key, value))));
		}

		return speakJsons;

	}


	/**
	 * 会议记录导出结构信息
	 * @author chenjiacheng
	 * @since 2020/9/15 11:49
	 */
	@Data
@FieldNameConstants
	private static class ExportStruct{

		/***
		 * 议题标题
		 */
		private String topicTitle;

		/***
		 * 发言列表
		 */
		private List<Speak> speaks;

		/***
		 * 每个议题的导出信息
		 * @param meetingTopic
		 * @param voiceParagraphs
		 * @return
		 */
		public static ExportStruct generatorExportStruct(MeetingTopic meetingTopic, List<VoiceParagraph> voiceParagraphs){
			ExportStruct exportStruct = new ExportStruct();
			exportStruct.topicTitle = meetingTopic.getTitle();
			/* 需要判断是否为声纹识别模式  新增声纹识别逻辑*/
//			exportStruct.speaks = voiceParagraphs.stream().map(Speak::generatorSpeak).collect(Collectors.toList());
			List<Speak> speakList = new ArrayList<>();
			for (VoiceParagraph voiceParagraph : voiceParagraphs) {
				speakList.addAll(Speak.generatorSpeakBySentence(voiceParagraph));
			}
			exportStruct.speaks = speakList;
			return exportStruct;
		}

		public static ExportStruct generatorExportStruct4Ab(MeetingTopic meetingTopic, List<VoiceParagraph> voiceParagraphs){
			ExportStruct exportStruct = new ExportStruct();
			exportStruct.topicTitle = meetingTopic.getTitle();
			/* 需要判断是否为声纹识别模式  新增声纹识别逻辑*/
//			exportStruct.speaks = voiceParagraphs.stream().map(Speak::generatorSpeak).collect(Collectors.toList());
			List<Speak> speakList = new ArrayList<>();
			for (VoiceParagraph voiceParagraph : voiceParagraphs) {
				speakList.addAll(Speak.generatorSpeakBySentence4Ab(voiceParagraph));
			}
			exportStruct.speaks = speakList;
			return exportStruct;
		}


		/**
		 * 发言信息
		 * @author chenjiacheng
		 * @since 2020/9/15 11:54
		 */
		@Data
@FieldNameConstants
		private static class Speak{

			/***
			 * 发言人昵称
			 */
			private String nickname;

			/***
			 * 发言内容
			 */
			private List<String> contents;

			/***
			 * 发言时间
			 */
			private String datetime;

			/**
			 * 批注地址
			 */
			private String commentPath;

			/**
			 * 语音地址
			 */
			private String voicePath;

			/**
			 * 导出文件名上的时间
			 */
			private String dateFile;


			/***
			 * 生成发言信息
			 * @param voiceParagraph
			 * @return
			 */
			public static Speak generatorSpeak(VoiceParagraph voiceParagraph){
					String uuid = UUIDUtils.getUUID();
					Speak speak = new Speak();
					String content = Optional.ofNullable(voiceParagraph.getVoiceSentences().stream().map(VoiceSentence::getText).collect(Collectors.joining())).orElse("");
					content = content.replaceAll("<br>", uuid).replaceAll("&nbsp;","");
					content = HtmlUtil.cleanHtmlTag(content);
					content = IUtils.symbolConvert(content);
					content = content.replaceAll(uuid, "<w:br/>");

					//首行缩进
					content = "\t" + content;
					if(ObjectUtils.isEmpty(voiceParagraph.getUser())){
						speak.nickname ="";
					}else{
						speak.nickname = ObjectUtils.isEmpty(voiceParagraph.getUser().getUserName())?voiceParagraph.getUser().getNickname():voiceParagraph.getUser().getUserName();
					}

					speak.contents = Arrays.asList(content.split("<w:br/>"));
					speak.datetime = DateUtil.format(voiceParagraph.createTime, ConstKit.DEFAULT_DATE_FORMAT);
					speak.dateFile = DateUtil.format(voiceParagraph.createTime, ConstKit.DEFAULT_DATE_SECOND_FORMAT_FILE);
					speak.commentPath = voiceParagraph.getCommentPath();
					speak.voicePath = voiceParagraph.getVoicePath();
					return speak;
			}


			/***
			 * 生成发言信息
			 * @param voiceParagraph
			 * @return
			 */
			public static List<Speak> generatorSpeakBySentence(VoiceParagraph voiceParagraph){
				List<Speak> speakList = new ArrayList<>();
				String mark = "";
				for (VoiceSentence voiceSentence : voiceParagraph.getVoiceSentences()) {
					if(voiceSentence == null || voiceParagraph.getUser() == null){
						continue;
					}
					String uuid = UUIDUtils.getUUID();
					Speak speak = new Speak();
					String content = voiceSentence.getText();//Optional.ofNullable(voiceParagraph.getVoiceSentences().stream().map(VoiceSentence::getText).collect(Collectors.joining())).orElse("");
					content = content.replaceAll("<br>", uuid).replaceAll("&nbsp;","");
					content = HtmlUtil.cleanHtmlTag(content);
					content = IUtils.symbolConvert(content);
					content = content.replaceAll(uuid, "<w:br/>");

					//首行缩进
					content = "\t" + content;
					speak.nickname =ObjectUtils.isEmpty(voiceSentence.getNickname())?voiceParagraph.getUser().getNickname():voiceSentence.getNickname();
					speak.contents = Arrays.asList(content.split("<w:br/>"));
					speak.datetime = DateUtil.format(voiceSentence.getCreateTime(), ConstKit.DEFAULT_DATE_FORMAT);
					speak.dateFile = DateUtil.format(voiceParagraph.createTime, ConstKit.DEFAULT_DATE_SECOND_FORMAT_FILE);
					speak.commentPath = voiceParagraph.getCommentPath();
					speak.voicePath = voiceParagraph.getVoicePath();
					/*合并同一个发言人*/
					if(mark.equals(speak.nickname)){
						List<String> oldText = new ArrayList<>();
						oldText.addAll(speakList.get(speakList.size()-1).contents);
						oldText.addAll(speak.contents);
						speakList.get(speakList.size()-1).contents = oldText;
						continue;
					}
					speakList.add(speak);

					mark = speak.nickname;
				}
				return speakList;
			}


			public static List<Speak> generatorSpeakBySentence4Ab(VoiceParagraph voiceParagraph){
				List<Speak> speakList = new ArrayList<>();
				String mark = "";
				for (VoiceSentence voiceSentence : voiceParagraph.getVoiceSentences()) {
					String uuid = UUIDUtils.getUUID();
					Speak speak = new Speak();
					String content = voiceSentence.getText();//Optional.ofNullable(voiceParagraph.getVoiceSentences().stream().map(VoiceSentence::getText).collect(Collectors.joining())).orElse("");
					content = content.replaceAll("<br>", uuid).replaceAll("&nbsp;","");
					content = HtmlUtil.cleanHtmlTag(content);
					content = IUtils.symbolConvert(content);
					content = content.replaceAll(uuid, "<w:br/>");

					//首行缩进
					content = "\t" + content;
					speak.nickname =ObjectUtils.isEmpty(voiceSentence.getNickname())?voiceParagraph.getUser().getNickname():voiceSentence.getNickname();
					speak.contents = Arrays.asList(content.split("<w:br/>"));
					speak.datetime = DateUtil.format(voiceSentence.getCreateTime(), ConstKit.DEFAULT_DATE_FORMAT);
//					speak.dateFile = DateUtil.format(voiceParagraph.createTime, ConstKit.DEFAULT_DATE_SECOND_FORMAT_FILE);
					speak.commentPath = voiceParagraph.getCommentPath();
//					speak.voicePath = voiceParagraph.getVoicePath();
					/*合并同一个发言人*/
					if(mark.equals(speak.nickname)){
						List<String> oldText = new ArrayList<>();
						oldText.addAll(speakList.get(speakList.size()-1).contents);
						oldText.addAll(speak.contents);
						speakList.get(speakList.size()-1).contents = oldText;
						continue;
					}
					speakList.add(speak);

					mark = speak.nickname;
				}
				return speakList;
			}

		}

	}





}
