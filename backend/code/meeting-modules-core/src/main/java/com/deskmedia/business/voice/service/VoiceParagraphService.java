package com.deskmedia.business.voice.service;


import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.voice.entity.VoiceParagraph;
import com.deskmedia.business.voice.entity.VoiceSentence;


import java.util.List;

public interface VoiceParagraphService extends BaseService<VoiceParagraph> {


	/**
	 * 获取指定会议下的语音识别段落
	 * @author chenjiacheng
	 * @since 2020/8/17 13:41
	 * @param meetingId
	 * @param opinionStatus
	 * @param topicIds
	 * @param userIds 指定用户
	 * @return java.util.List<com.deskmedia.core.voice.entity.VoiceParagraph>
	 */
	List<VoiceParagraph> findVoiceParagraphList(String meetingId, List<Integer> opinionStatus, List<String> topicIds, List<String> userIds);

	/*
	* 将指定的段落排序号+1
	* */
	void incrementSortForMeeting(String meetingId, Integer sort);


	/**
	 * 手工添加段
	 * @author chenjiacheng
	 * @since 2020/8/18 10:37
	 * @param voiceParagraph
	 * @param text
	 * @return void
	 */
	VoiceParagraph saveAddParagraph(VoiceParagraph voiceParagraph, String text);


	/**
	 * 换段
	 * 将指定段落下的句子换到另一个新的段落下
	 * 并将源句子删除
	 * @author chenjiacheng
	 * @since 2020/8/18 11:06
	 * @param oldVoiceParagraph 原始段落信息
	 * @param newVoiceParagraph 新的段落信息
	 * @param newSentences 需要交换的句子集合
	 * @param keepSourceSentences 需要保留的源句子id
	 */
	void swapParagraph(VoiceParagraph oldVoiceParagraph, VoiceParagraph newVoiceParagraph, List<VoiceSentence> newSentences, List<VoiceSentence> keepSourceSentences);


	/**
	 * 删除语音段落
	 * 同时删除该语音段落的句子、音频文件
	 * @author chenjiacheng
	 * @since 2020/8/18 14:48
	 * @param voiceParagraph
	 * @return void
	 */
	void deleteParagraph(VoiceParagraph voiceParagraph);


	/**
	 * 获取指定会议下，最大段落排序号
	 * @author chenjiacheng
	 * @since 2020/8/28 11:39
	 * @param meetingId
	 * @return java.lang.Integer
	 */
	Integer findParagraphMacSort(String meetingId);


	/**
	 * 获取语音段落导出信息，该方法仅用来做导出使用
	 * @author chenjiacheng
	 * @since 2020/9/15 14:18
	 * @param meetingId
	 * @return java.util.List<com.deskmedia.core.voice.entity.VoiceParagraph>
	 */
	public JSONArray findVoiceParagraphExportStructure(String meetingId);

	public JSONArray findVoiceParagraphExportStructure4ab(String meetingId);



	/**
	 * 获取会议下的语音识别列表
	 * @author chenjiacheng
	 * @since 2020/11/4 14:59
	 * @param pageNo
	 * @param pageSize
	 * @param meetingId
	 * @param search
	 * @return java.util.List<com.deskmedia.core.voice.entity.VoiceParagraph>
	 */
	public IPage<VoiceParagraph> findMeetingVoiceParagraphList(int pageNo, int pageSize, String meetingId, String search);


	/**
	 * 删除语音记录
	 * @author chenjiacheng
	 * @since 2020/11/14 17:38
	 * @param meetingId
	 * @param topicId
	 * @return void
	 */
	public void deleteVoiceParagraph(String meetingId, String topicId);

	/**
	 * 删除语音段落文件
	 * @author chenjiacheng
	 * @since 2020/11/14 17:10
	 * @param meetingId
	 * @param topicId 精确到议题
	 * @param uploadRoot
	 * @return void
	 */
	public void deleteVoiceFile(String meetingId, String topicId, String uploadRoot);

	/**
	 * 保存讯飞语音X1段落数据业务
	 *
	 * @param meetingId
	 * @param preParagraphId
	 * @param userId
	 * @param text
	 * @param isCover
	 * @param meetingTopic
	 * @return java.lang.Long
	 * @author yangaodi
	 * @date 2021/11/16 13:37:53
	 */
	String saveXunFeiVoiceX1Data(String meetingId, String preParagraphId, String userId, String text, Boolean isCover, MeetingTopic meetingTopic);



	VoiceParagraph createVoiceParagraph(String meetingId, String topicId, String userId, String rootPath, String voicePath, String paragraphId);

    IPage<VoiceParagraph> findVoiceParagraphListByPageNo(String meetingId, List<Integer> opinionStatus, List<String> topicIds, List<String> userIds,int pageNo,int pageSize);

	List<VoiceParagraph> updateSentenceForParagraph(List<VoiceParagraph> request,String userId);
	/**合并段落 以前面的为首*/
	String updateMergeParagraph(String preParagraphId,String lastParagraphId);

	/**拆分自主转写的段落*/
	List<VoiceParagraph> updateSplitParagraph(VoiceParagraph voiceParagraphs);
	/**拆分自主转写的段落*/
	List<VoiceParagraph> updateSplitParagraphs(List<VoiceParagraph>  voiceParagraphs);
}


