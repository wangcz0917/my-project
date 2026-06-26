package com.deskmedia.business.voice.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.voice.entity.VoiceParagraph;
import com.deskmedia.business.voice.entity.VoiceSentence;
import com.deskmedia.business.voice.entity.VoiceSentenceHistory;
import com.deskmedia.business.voice.mapper.VoiceParagraphMapper;
import com.deskmedia.business.voice.service.VoiceParagraphService;
import com.deskmedia.business.voice.service.VoiceSentenceHistoryService;
import com.deskmedia.business.voice.service.VoiceSentenceService;
import com.deskmedia.enumer.VoiceParagraphOpinionStatus;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.UUIDUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VoiceParagraphServiceImpl extends BaseServiceImpl<VoiceParagraphMapper, VoiceParagraph> implements VoiceParagraphService {

    @Autowired
    private VoiceParagraphMapper voiceParagraphMapper;
    @Autowired
    private VoiceSentenceService voiceSentenceService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    UserService userService;
    @Autowired
    VoiceSentenceHistoryService voiceSentenceHistoryService;
    @Autowired
    private FileUtils fileUtils;

    @Override
    public List<VoiceParagraph> findVoiceParagraphList(String meetingId, List<Integer> opinionStatus, List<String> topicIds, List<String> userIds) {
//		获取段落信息
		IPage<VoiceParagraph> page = new Page<>(1, -1);
        IPage<VoiceParagraph> voiceParagraphList = voiceParagraphMapper.findVoiceParagraphWhereIn(page,meetingId, opinionStatus, topicIds, userIds);
        if (voiceParagraphList == null || voiceParagraphList.getRecords().size() == 0) return voiceParagraphList.getRecords();
//		获取语音句子
        List<String> paragraphIdList = voiceParagraphList.getRecords().stream().map(VoiceParagraph::getPkid).collect(Collectors.toList());
        List<VoiceSentence> voiceSentenceList = voiceSentenceService.findVoiceSentenceByParagraphIds(paragraphIdList);
        if (voiceSentenceList == null || voiceSentenceList.size() == 0) return voiceParagraphList.getRecords();
//		获取历史语音句子
        List<String> sentenceIdList = voiceSentenceList.stream().map(VoiceSentence::getPkid).collect(Collectors.toList());
        List<VoiceSentenceHistory> historyList = voiceSentenceHistoryService.findVoiceHistoryBySentenceIds(sentenceIdList);
        if (historyList != null && historyList.size() > 0) {
//			拼接句子和历史句子
            voiceSentenceList.forEach(voiceSentence -> {
                voiceSentence.setVoiceSentenceHistories(historyList.stream().filter(voiceSentenceHistory -> voiceSentenceHistory.getSentenceId().equals(voiceSentence.getPkid())).collect(Collectors.toList()));
            });
        }
//		拼接段落和句子
        voiceParagraphList.getRecords().forEach(voiceParagraph -> {
            voiceParagraph.setVoiceSentences(voiceSentenceList.stream().filter(voiceSentence -> voiceSentence.getParagraphId().equals(voiceParagraph.getPkid())).collect(Collectors.toList()));
        });

        return voiceParagraphList.getRecords();
    }

	@Override
	public void incrementSortForMeeting(String meetingId, Integer sort) {
		if(org.springframework.util.ObjectUtils.isEmpty(meetingId) || org.springframework.util.ObjectUtils.isEmpty(sort)){
			throw new OtherException("会议id以及sort不能为空");
		}
		voiceParagraphMapper.incrementSortForMeeting(meetingId, sort);
	}

	@Override
	public VoiceParagraph saveAddParagraph(VoiceParagraph voiceParagraph, String text) {

        //该会议下的大于该排序的段落全都自增1
        voiceParagraphMapper.updateSortIncrementGreaterSort(voiceParagraph.getMeetingId(), voiceParagraph.getSort());

        //添加新的段落
        super.save(voiceParagraph);

        //添加句子
        VoiceSentence voiceSentence = new VoiceSentence();
        voiceSentence.setParagraphId(voiceParagraph.getPkid());
        voiceSentence.setSort(VoiceSentence.DEFAULT_INITIAL_SORT);
        voiceSentence.setText(text);
        voiceSentence.setVoiceBeginTimestamp(0);
        voiceSentence.setVoiceEndTimestamp(0);
		voiceSentence.setMark(UUIDUtils.getUUID());
        voiceSentenceService.save(voiceSentence);
		voiceParagraph.setVoiceSentences(Collections.singletonList(voiceSentence));
		return voiceParagraph;
    }


    @Override
    public void swapParagraph(VoiceParagraph oldVoiceParagraph, VoiceParagraph newVoiceParagraph, List<VoiceSentence> newSentences, List<VoiceSentence> updateSourceSentences) {

        //该会议下的大于该排序的段落全都自增1
        voiceParagraphMapper.updateSortIncrementGreaterSort(newVoiceParagraph.getMeetingId(), newVoiceParagraph.getSort());

        //添加新的段落
        super.save(newVoiceParagraph);

        //设置段落的id
        newSentences.forEach(sentence -> sentence.setParagraphId(newVoiceParagraph.getPkid()));
        voiceSentenceService.saveBatch(newSentences);

        voiceSentenceService.updateVoiceSentence(updateSourceSentences);
        voiceSentenceService.deleteVoiceSentenceNotIds(oldVoiceParagraph.getPkid(), updateSourceSentences.stream().map(VoiceSentence::getPkid).collect(Collectors.toList()));

        //更新原的段落
        super.updateById(oldVoiceParagraph);
    }

    @Override
    public void deleteParagraph(VoiceParagraph voiceParagraph) {

        if (voiceParagraph == null) {
            return;
        }

        String voicePath = voiceParagraph.getVoicePath();

        super.removeById(voiceParagraph.getPkid());

//		VoiceSentence deleteParam = new VoiceSentence();
//		deleteParam.setParagraphId(voiceParagraph.getPkid());
        voiceSentenceService.remove(new LambdaQueryWrapperX<VoiceSentence>()
                .eq(VoiceSentence::getParagraphId, voiceParagraph.getPkid()));

        try {

            if (StringUtils.isNotBlank(voicePath)) {
                fileUtils.delete(voicePath);
            }

        } catch (Exception e) {
            log.warn("删除语音段落时，删除文件失败，文件路径{}", voicePath, e);
        }

    }

    @Override
    public Integer findParagraphMacSort(String meetingId) {
        return voiceParagraphMapper.findParagraphMacSort(meetingId);
    }


    @Override
    public JSONArray findVoiceParagraphExportStructure(String meetingId) {

        //每个议题下的发言记录
        LinkedHashMap<MeetingTopic, List<VoiceParagraph>> topicParagraphs = new LinkedHashMap<>();
        meetingTopicService.findAllMeetingTopicByMeetingId(meetingId).forEach(meetingTopic -> {
            List<VoiceParagraph> voiceParagraphs = voiceParagraphMapper.findVoiceParagraphExportStructure(meetingTopic.getPkid(), null/*VoiceParagraphOpinionStatus.FINAL_DRAFT.getValue()*/);


			if (ObjectUtils.isEmpty(voiceParagraphs)){ return;}
//		获取语音句子
			List<String> paragraphIdList = voiceParagraphs.stream().map(VoiceParagraph::getPkid).collect(Collectors.toList());
			List<VoiceSentence> voiceSentenceList = voiceSentenceService.findVoiceSentenceByParagraphIdsAsc(paragraphIdList);
			if (voiceSentenceList == null || voiceSentenceList.size() == 0) return ;
			voiceSentenceList.forEach(voiceSentence -> {
				if(!ObjectUtils.isEmpty(voiceSentence.getUserId())){
					User user = userService.getById(voiceSentence.getUserId());
					if(!ObjectUtils.isEmpty(user)){
						voiceSentence.setNickname(user.getNickname());
					}
				}
			});
//		拼接段落和句子
			voiceParagraphs.forEach(voiceParagraph -> {
				voiceParagraph.setUser(userService.getById(voiceParagraph.getUserId()));
				voiceParagraph.setVoiceSentences(voiceSentenceList.stream().filter(voiceSentence -> voiceSentence.getParagraphId().equals(voiceParagraph.getPkid())).collect(Collectors.toList()));
			});
            topicParagraphs.put(meetingTopic, voiceParagraphs);
        });

        return VoiceParagraph.getMeetingMinutesSpeakJson(topicParagraphs);
    }


    @Override
    public JSONArray findVoiceParagraphExportStructure4ab(String meetingId) {

        //每个议题下的发言记录
        LinkedHashMap<MeetingTopic, List<VoiceParagraph>> topicParagraphs = new LinkedHashMap<>();
        meetingTopicService.findAllMeetingTopicByMeetingId(meetingId).forEach(meetingTopic -> {
            List<VoiceParagraph> voiceParagraphs = voiceParagraphMapper.findVoiceParagraphExportStructure(meetingTopic.getPkid(), null/*VoiceParagraphOpinionStatus.FINAL_DRAFT.getValue()*/);


			if (ObjectUtils.isEmpty(voiceParagraphs)){ return;}
//		获取语音句子
			List<String> paragraphIdList = voiceParagraphs.stream().map(VoiceParagraph::getPkid).collect(Collectors.toList());
			List<VoiceSentence> voiceSentenceList = voiceSentenceService.findVoiceSentenceByParagraphIds(paragraphIdList);
			if (voiceSentenceList == null || voiceSentenceList.size() == 0) return ;
			voiceSentenceList.forEach(voiceSentence -> {
				if(!ObjectUtils.isEmpty(voiceSentence.getUserId())){
					User user = userService.getById(voiceSentence.getUserId());
					if(!ObjectUtils.isEmpty(user)){
						voiceSentence.setNickname(user.getNickname());
					}
				}
			});
//		拼接段落和句子
			voiceParagraphs.forEach(voiceParagraph -> {
				voiceParagraph.setUser(userService.getById(voiceParagraph.getUserId()));
				voiceParagraph.setVoiceSentences(voiceSentenceList.stream().filter(voiceSentence -> voiceSentence.getParagraphId().equals(voiceParagraph.getPkid())).collect(Collectors.toList()));
			});
            topicParagraphs.put(meetingTopic, voiceParagraphs);
        });

        return VoiceParagraph.getMeetingMinutesSpeakJson4Ab(topicParagraphs);
    }

    @Override
    public IPage<VoiceParagraph> findMeetingVoiceParagraphList(int pageNo, int pageSize, String meetingId, String search) {

        IPage<VoiceParagraph> page = new Page<>(pageNo, pageSize);
        return voiceParagraphMapper.findMeetingVoiceParagraphList(page, meetingId, search);
    }

    @Override
    public void deleteVoiceParagraph(String meetingId, String topicId) {

        //获取需要删除的段落
//		VoiceParagraph voiceParagraphParams = new VoiceParagraph();
//		voiceParagraphParams.setMeetingId(meetingId);
//		voiceParagraphParams.setTopicId(topicId);
//		voiceParagraphParams.setFinished(true);
        List<VoiceParagraph> voiceParagraphs = super.list(new LambdaQueryWrapperX<VoiceParagraph>()
                .eq(VoiceParagraph::getMeetingId, meetingId)
                .eq(VoiceParagraph::getTopicId, topicId)
                .eq(VoiceParagraph::getFinished, true));

        List voiceParagraphIds = voiceParagraphs.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        //删除段落
        if (CollectionUtils.isNotEmpty(voiceParagraphIds)) {

            //获取需要删除的句子
            List<VoiceSentence> voiceSentences = voiceSentenceService.findVoiceSentenceByParagraphIds(voiceParagraphIds);
            List<String> sentenceIds = voiceSentences.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

            //删除句子
            if (CollectionUtils.isNotEmpty(sentenceIds)) {

                List<VoiceSentenceHistory> histories = voiceSentenceHistoryService.findVoiceHistoryBySentenceIds(sentenceIds);
                List historyIds = histories.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

                //删除句子历史
                voiceSentenceHistoryService.removeByIds(historyIds);
                //删除句子
                voiceSentenceService.deleteVoiceSentenceIds(sentenceIds);
            }


            removeByIds(voiceParagraphIds);
        }

    }

    @Override
    public void deleteVoiceFile(String meetingId, String topicId, String uploadRoot) {

//        VoiceParagraph voiceParagraphParams = new VoiceParagraph();
//        voiceParagraphParams.setMeetingId(meetingId);
//        voiceParagraphParams.setTopicId(topicId);
        //只删除发言完毕的内容
//        voiceParagraphParams.setFinished(true);

        List<VoiceParagraph> voiceParagraphs = super.list(new LambdaQueryWrapperX<VoiceParagraph>()
                .eq(VoiceParagraph::getMeetingId, meetingId)
                .eq(VoiceParagraph::getTopicId, topicId)
                .eq(VoiceParagraph::getFinished, true));

        if (CollectionUtils.isNotEmpty(voiceParagraphs)) {

            //删除文件
            voiceParagraphs.forEach(voiceParagraph -> {

                if (StringUtils.isNotBlank(voiceParagraph.getVoicePath())) {
                    fileUtils.delete(uploadRoot + voiceParagraph.getVoicePath());
                }

                if (StringUtils.isNotBlank(voiceParagraph.getCommentPath())) {
                    fileUtils.delete(uploadRoot + voiceParagraph.getCommentPath());
                }

            });

        }
    }

    @Override
    public String saveXunFeiVoiceX1Data(String meetingId, String preParagraphId, String userId, String text, Boolean isCover, MeetingTopic meetingTopic) {
        // 当前时间
        Date date = new Date();
        // 加同步锁
        synchronized (this) {
            // 判断指定的段落数据id是否不为空
            if (preParagraphId != null) {
                // 查询上一个落段的句子数据并覆盖
//                VoiceSentence voiceSentence = new VoiceSentence();
                // 放入落段id
//                voiceSentence.setParagraphId(preParagraphId);
                // 查询句子
                VoiceSentence voiceSentence1 = voiceSentenceService.getOne(new LambdaQueryWrapperX<VoiceSentence>()
                        .eq(VoiceSentence::getParagraphId, preParagraphId));
                // 创建修改句子的对象
                VoiceSentence voiceSentence2 = new VoiceSentence();
                // 设置id
                voiceSentence2.setPkid(voiceSentence1.getPkid());
                // 判断是否是覆盖
                if (isCover != null && isCover) {
                    // 覆盖则重新修改内容
                    // 设置内容
                    voiceSentence2.setText(text);
                } else {
                    // 不覆盖则衔接上一条信息
                    // 设置内容
                    voiceSentence2.setText(voiceSentence1.getText().concat(text));
                }
                // 修改句子
                voiceSentenceService.updateById(voiceSentence2);
            } else {
                // 为空则添加一个新的落端
                // 获取段落在会议下的序号
                Integer sort = Optional.ofNullable(this.findParagraphMacSort(meetingId)).orElse(VoiceParagraph.DEFAULT_INITIAL_SORT);
                // 创建新的段落信息对象
                VoiceParagraph voiceParagraph = new VoiceParagraph();
                // 放入会议id数据
                voiceParagraph.setMeetingId(meetingId);
                // 放入议题id数据
                voiceParagraph.setTopicId(meetingTopic.getPkid());
                // 放入人员id数据
                voiceParagraph.setUserId(userId);
                // 放入创建时间数据
                voiceParagraph.setCreateTime(date);
                // 放入序号
                voiceParagraph.setSort(sort);
                // 放入语音地址
                voiceParagraph.setVoicePath(null);
                // 放入是否说完了
                voiceParagraph.setFinished(true);
                // 放入语音段落意见状态
                voiceParagraph.setOpinionStatus(VoiceParagraphOpinionStatus.FIRST_DRAFT.getValue());
                // 该会议下的大于该排序的段落全都自增1
                voiceParagraphMapper.updateSortIncrementGreaterSort(voiceParagraph.getMeetingId(), voiceParagraph.getSort());
                // 添加新的段落
                super.save(voiceParagraph);
                // 创建添加句子的对象
                VoiceSentence voiceSentence = new VoiceSentence();
                // 设置落段id
                voiceSentence.setParagraphId(voiceParagraph.getPkid());
                // 设置排序
                voiceSentence.setSort(VoiceSentence.DEFAULT_INITIAL_SORT);
                // 设置内容
                voiceSentence.setText(text);
                // 设置声音开始时间戳
                voiceSentence.setVoiceBeginTimestamp(0);
                // 设置声音结束时间戳
                voiceSentence.setVoiceEndTimestamp(0);
                // 保存句子
                voiceSentenceService.save(voiceSentence);
                // 返回保存的落段的id
                preParagraphId = voiceParagraph.getPkid();
            }
            // 返回数据
            return preParagraphId;
        }
    }

    @Override
	public VoiceParagraph createVoiceParagraph(String meetingId, String topicId, String userId, String rootPath, String voicePath, String paragraphId) {
        Date nowDate = new Date();

        VoiceParagraph voiceParagraphParams = new VoiceParagraph();
        voiceParagraphParams.setMeetingId(String.valueOf(meetingId));
        Integer paragraphMacSort = Optional.ofNullable(findParagraphMacSort(String.valueOf(meetingId))).orElse(0);

        VoiceParagraph voiceParagraph = new VoiceParagraph();
        voiceParagraph.setMeetingId(String.valueOf(meetingId));
        voiceParagraph.setTopicId(String.valueOf(topicId));
        voiceParagraph.setUserId(String.valueOf(userId));
        voiceParagraph.setCreateTime(nowDate);
        voiceParagraph.setUpdateTime(nowDate);
        voiceParagraph.setSort(paragraphMacSort + 1);
		voiceParagraph.setVoicePath(voicePath);
        voiceParagraph.setVoiceAbsolutePath(null);
        voiceParagraph.setFinished(false);
        voiceParagraph.setOpinionStatus(VoiceParagraphOpinionStatus.FIRST_DRAFT.getValue());
		voiceParagraph.setGuid(paragraphId);

        save(voiceParagraph);

        return voiceParagraph;
    }



	@Override
	public IPage<VoiceParagraph> findVoiceParagraphListByPageNo(String meetingId, List<Integer> opinionStatus, List<String> topicIds, List<String> userIds,int pageNo,int pageSize) {
//		获取段落信息
		IPage<VoiceParagraph> page = new Page<>(pageNo, pageSize);
		IPage<VoiceParagraph>  voiceParagraphList = voiceParagraphMapper.findVoiceParagraphWhereIn(page,meetingId, opinionStatus, topicIds, userIds);
		// 关闭分页参数

		if (voiceParagraphList == null || voiceParagraphList.getRecords().size() == 0) return voiceParagraphList;
//		获取语音句子
		List<String> paragraphIdList = voiceParagraphList.getRecords().stream().map(VoiceParagraph::getPkid).collect(Collectors.toList());
		List<VoiceSentence> voiceSentenceList = voiceSentenceService.findVoiceSentenceByParagraphIds(paragraphIdList);
		if (voiceSentenceList == null || voiceSentenceList.size() == 0) return voiceParagraphList;
//		获取历史语音句子
		List<String> sentenceIdList = voiceSentenceList.stream().map(VoiceSentence::getPkid).collect(Collectors.toList());
		List<VoiceSentenceHistory> historyList = voiceSentenceHistoryService.findVoiceHistoryBySentenceIds(sentenceIdList);
		if (historyList != null && historyList.size() > 0) {
//			拼接句子和历史句子
			voiceSentenceList.forEach(voiceSentence -> {
				voiceSentence.setVoiceSentenceHistories(historyList.stream().filter(voiceSentenceHistory -> voiceSentenceHistory.getSentenceId().equals(voiceSentence.getPkid())).collect(Collectors.toList()));
			});
		}
//		拼接段落和句子
		voiceParagraphList.getRecords().forEach(voiceParagraph -> {
			voiceParagraph.setVoiceSentences(voiceSentenceList.stream().filter(voiceSentence -> voiceSentence.getParagraphId().equals(voiceParagraph.getPkid())).collect(Collectors.toList()));
		});
		return  voiceParagraphList;
	}

	@Override
	public List<VoiceParagraph> updateSentenceForParagraph(List<VoiceParagraph> request,String userId) {

//		for (int i = 0; i < request.size(); i++) {
			VoiceParagraph voiceParagraph  = request.get(0);
			if(org.springframework.util.ObjectUtils.isEmpty(voiceParagraph.getVoiceSentences())){
				throw new OtherException("句子信息未提交");
			}
			/*判断是否已经分过段落*/
			List<VoiceSentence> checkId = voiceSentenceService.findVoiceSentenceMarks(Arrays.asList(voiceParagraph.getVoiceSentences().get(0).getMark().toString()), voiceParagraph.getPkid());
			if(!ObjectUtils.isEmpty(checkId) && !checkId.get(0).getParagraphId().equals(voiceParagraph.getPkid())){
				log.warn("已分段的句子："+voiceParagraph.getVoiceSentences().get(0).getMark());
				return null;
			}
			VoiceParagraph voiceParagraphOld = getById(voiceParagraph.getPkid());
			/*初稿为开启创建的编辑段落 需要重新新建*/
			if(ObjectUtils.isEmpty(voiceParagraphOld)){
				throw new OtherException("不存在的段落");
			}
			Integer sort = voiceParagraphOld.getSort();
//			if(VoiceParagraphOpinionStatus.FIRST_DRAFT.getValue().equals(voiceParagraphOld.getOpinionStatus())){
				voiceParagraph.setOpinionStatus(VoiceParagraphOpinionStatus.REVISE_DRAFT.getValue());
				voiceParagraph.setPkid(null);
				voiceParagraph.setVoicePath(voiceParagraphOld.getVoicePath());
				voiceParagraph.setGuid(voiceParagraphOld.getGuid());
				voiceParagraph.setMeetingId(voiceParagraphOld.getMeetingId());
				voiceParagraph.setTopicId(voiceParagraphOld.getTopicId());
				voiceParagraph.setFinished(voiceParagraphOld.getFinished());
				voiceParagraph.setCreateTime(voiceParagraphOld.getCreateTime());
				voiceParagraph.setCreator(userId);
				voiceParagraph.setSort(sort);
				if(ObjectUtils.isEmpty(voiceParagraph.getUserId())){
					throw new OtherException("缺少段落发言人id");
				}
				save(voiceParagraph);
//			}
			List<VoiceSentence> backList = new ArrayList<>();
			for (VoiceSentence voiceSentence : voiceParagraph.getVoiceSentences()) {
				voiceSentenceService.updateParagraphIdByMark(voiceSentence.getMark(),voiceSentence.getText(),voiceParagraphOld.getPkid(),voiceParagraph.getPkid());
				backList.add(voiceSentence);
			}
			voiceParagraph.setVoiceSentences(backList);

		//更新该段落之后的段落sort值+1
		incrementSortForMeeting(voiceParagraphOld.getMeetingId(), voiceParagraphOld.getSort());
//			第二段
		VoiceParagraph voiceParagraph2  = request.get(1);
		sort++;
		voiceParagraph2.setSort(sort);
		this.updateById(voiceParagraph2);;
		List<VoiceSentence> backList2 = new ArrayList<>();
		if(org.springframework.util.ObjectUtils.isEmpty(voiceParagraph2.getVoiceSentences())){
			throw new OtherException("句子信息未提交");
		}
		for (VoiceSentence voiceSentence : voiceParagraph2.getVoiceSentences()) {
			backList2.add(voiceSentence);
		}
		voiceParagraph2.setVoiceSentences(backList2);

		 request = new ArrayList<>();
		 request.add(voiceParagraph);
		 request.add(voiceParagraph2);
//		}
		return request;
	}

	@Override
	public String updateMergeParagraph(String preParagraphId, String lastParagraphId) {
		VoiceParagraph voiceParagraphPre = getById(preParagraphId);
		if(ObjectUtils.isEmpty(voiceParagraphPre)){
			throw new OtherException("前段不存在");
		}
		VoiceParagraph voiceParagraphLast = getById(lastParagraphId);
		if(ObjectUtils.isEmpty(voiceParagraphLast)){
			throw new OtherException("后段不存在");
		}
		if(!ObjectUtils.isEmpty(voiceParagraphPre.getGuid()) && !ObjectUtils.isEmpty(voiceParagraphLast.getGuid()) && !voiceParagraphPre.getGuid().equals(voiceParagraphLast.getGuid())){
			voiceParagraphPre.setGuid(voiceParagraphPre.getGuid()+","+voiceParagraphLast.getGuid());
			updateById(voiceParagraphPre);

		}
		List<VoiceSentence> sentences = voiceSentenceService.findVoiceSentenceByParagraphId(voiceParagraphLast.getPkid());
		for (VoiceSentence sentence : sentences) {
			sentence.setParagraphId(voiceParagraphPre.getPkid());
			voiceSentenceService.updateById(sentence);
		}
		removeById(voiceParagraphLast);
		return voiceParagraphPre.getPkid();
	}

	@Override
	public List<VoiceParagraph> updateSplitParagraph(VoiceParagraph voiceParagraph) {
		List<VoiceParagraph> result = new ArrayList<>();
		VoiceParagraph voiceParagraphInfact = getById(voiceParagraph.getPkid());
		if(ObjectUtils.isEmpty(voiceParagraphInfact)){
			throw new OtherException("不存在的段落");
		}
		if(!ObjectUtils.isEmpty(voiceParagraph.getVoiceSentences()) && voiceParagraph.getVoiceSentences().size() == 2){

			VoiceSentence voiceSentenceFirst = voiceSentenceService.getOne(new LambdaQueryWrapperX<VoiceSentence>().eq(VoiceSentence::getMark, voiceParagraph.getVoiceSentences().get(0).getMark()).eq(VoiceSentence::getParagraphId, voiceParagraphInfact.getPkid()));
			if(!ObjectUtils.isEmpty(voiceSentenceFirst)){
				voiceSentenceFirst.setText(voiceParagraph.getVoiceSentences().get(0).getText());
				voiceSentenceService.updateById(voiceSentenceFirst);
			}

			VoiceParagraph voiceParagraphScd = ObjectUtil.clone(voiceParagraphInfact);
			voiceParagraphScd.setOpinionStatus(VoiceParagraphOpinionStatus.REVISE_DRAFT.getValue());
			voiceParagraphScd.setPkid(null);
			voiceParagraphScd.setSort(voiceParagraphInfact.getSort()+1);
			save(voiceParagraphScd);
			VoiceSentence voiceSentenceNew =  ObjectUtil.clone(voiceSentenceFirst);
			voiceSentenceNew.setPkid(null);
			voiceSentenceNew.setText(voiceParagraph.getVoiceSentences().get(1).getText());
			voiceSentenceNew.setParagraphId(voiceParagraphScd.getPkid());
			voiceSentenceNew.setMark(UUIDUtils.getUUID());
			voiceSentenceService.save(voiceSentenceNew);

			voiceParagraph.setVoiceSentences(Collections.singletonList(voiceSentenceFirst));
			result.add(voiceParagraph);
			voiceParagraphScd.setVoiceSentences(Collections.singletonList(voiceSentenceNew));
			result.add(voiceParagraphScd);
		}else{
			throw new OtherException("参数不符合规则");
		}

		return result;
	}



	@Override
	public List<VoiceParagraph> updateSplitParagraphs(List<VoiceParagraph>  voiceParagraph) {
		List<VoiceParagraph> result = new ArrayList<>();
		if(!ObjectUtils.isEmpty(voiceParagraph) && voiceParagraph.size() == 2){
			//重复句子
			VoiceSentence sentenceRepeat = new VoiceSentence();
			//处理第一段
				VoiceParagraph paragraphFirst = voiceParagraph.get(0);
				VoiceParagraph oldParagraphSecd = voiceParagraph.get(1);

				paragraphFirst = getById(paragraphFirst.getPkid());
				if(ObjectUtils.isEmpty(paragraphFirst)){
					throw new OtherException("不存在的段落");
				}
				List<VoiceSentence> first = new ArrayList<>();
			for (VoiceSentence voiceSentence :  voiceParagraph.get(0).getVoiceSentences()) {
				VoiceSentence voiceSentenceFirst = voiceSentenceService.getOne(new LambdaQueryWrapperX<VoiceSentence>().eq(VoiceSentence::getMark, voiceSentence.getMark()).eq(VoiceSentence::getParagraphId, paragraphFirst.getPkid()));
				if(!ObjectUtils.isEmpty(voiceSentenceFirst)){
					voiceSentenceFirst.setText(voiceSentence.getText());
					voiceSentenceService.updateById(voiceSentenceFirst);
					first.add(voiceSentenceFirst);
				}

				for (VoiceSentence sentence : oldParagraphSecd.getVoiceSentences()) {
					if(voiceSentence.getMark().equals(sentence.getMark())){
						sentenceRepeat = sentence;
						break;
					}
				}
			}
			/*返回*/
			paragraphFirst.setVoiceSentences(first);
			result.add(paragraphFirst);

			if(ObjectUtils.isEmpty(sentenceRepeat)){
				throw new OtherException("不存在需要拆分的句子mark");
			}

			VoiceParagraph voiceParagraphScd = ObjectUtil.clone(paragraphFirst);
			voiceParagraphScd.setOpinionStatus(VoiceParagraphOpinionStatus.REVISE_DRAFT.getValue());
			voiceParagraphScd.setPkid(null);
			voiceParagraphScd.setSort(paragraphFirst.getSort()+1);
			save(voiceParagraphScd);
			//新增 新拆分的句子
			VoiceSentence voiceSentenceNew =  ObjectUtil.clone(sentenceRepeat);
			voiceSentenceNew.setPkid(null);
			voiceSentenceNew.setParagraphId(voiceParagraphScd.getPkid());
			voiceSentenceNew.setMark(UUIDUtils.getUUID());
			voiceSentenceService.save(voiceSentenceNew);
			List<VoiceSentence> voiceSentences = new ArrayList<>();
			//修改原先的句子
			for (VoiceSentence voiceSentence : oldParagraphSecd.getVoiceSentences()) {
				if(voiceSentence.getMark().equals(sentenceRepeat.getMark())){
					voiceSentences.add(voiceSentenceNew);
				}else{
					voiceSentenceService.updateParagraphIdByMark(voiceSentence.getMark(),voiceSentence.getText(),oldParagraphSecd.getPkid(),voiceParagraphScd.getPkid());
					voiceSentences.add(voiceSentence);
				}
			}

			voiceParagraphScd.setVoiceSentences(voiceSentences);
			result.add(voiceParagraphScd);
		}else{
			throw new OtherException("参数不符合规则");
		}

		return result;
	}
}
