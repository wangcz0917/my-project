package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.meeting.entity.MeetingAbstract;
import com.deskmedia.business.meeting.mapper.MeetingAbstractMapper;
import com.deskmedia.business.meeting.service.MeetingAbstractService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.voice.service.VoiceParagraphService;
//import com.openai.client.OpenAIClient;
//import com.openai.client.okhttp.OpenAIOkHttpClient;
//import com.openai.core.http.StreamResponse;
//import com.openai.models.chat.completions.ChatCompletionChunk;
//import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class MeetingAbstractServiceImpl extends BaseServiceImpl<MeetingAbstractMapper, MeetingAbstract> implements MeetingAbstractService {


    @Autowired
    private VoiceParagraphService voiceParagraphService;
    @Autowired
    private MeetingAbstractService meetingAbstractService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Override
    public void getMeetingAbstract(String meetingId,String tenantId) {
        JSONArray voiceParagraphs =voiceParagraphService.findVoiceParagraphExportStructure4ab(meetingId);
        if(ObjectUtils.isEmpty(voiceParagraphs)){
            return;
        }

        String key = paramConfigBusinessService.findValueOrEnumDefault(tenantId, TenantParamConfig.QIANWEN_APIKEY);
        if(!ObjectUtil.isNotNull(key) ){
            log.warn("不存在总结摘要 APIkey");
            return;
        }

        Generation gen = new Generation();
        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content("You are a helpful assistant.")
                .build();
        Message systemMsg1 = Message.builder()
                .role(Role.USER.getValue())
                .content(String.valueOf(voiceParagraphs))
                .build();
        Message userMsg = Message.builder()
                .role(Role.USER.getValue())
                .content("请总结以上会议谈话形成会议摘要")
                .build();
        GenerationParam param = GenerationParam.builder()
                // 若没有配置环境变量，请用阿里云百炼API Key将下行替换为：.apiKey("sk-xxx")
                .apiKey(key)
                // 模型列表：https://help.aliyun.com/zh/model-studio/getting-started/models
                .model("qwen-long")
                .messages(Arrays.asList(systemMsg, systemMsg1,userMsg))
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();
        GenerationResult result = null;
        try {
            result = gen.call(param);
        } catch (NoApiKeyException e) {
            log.error("获取摘要失败"+e.getMessage());
        } catch (InputRequiredException e) {
            log.error("获取摘要失败"+e.getMessage());
        }
        log.info(result.getOutput().getChoices().get(0).getMessage().getContent());
        //先查询是否有会议摘要
        List<MeetingAbstract> meetingAbstractList = meetingAbstractService.list(new LambdaQueryWrapper<MeetingAbstract>().eq(MeetingAbstract::getMeetingId,meetingId));
        if (!ObjectUtils.isEmpty(meetingAbstractList)){
            //删除原先的
            for (MeetingAbstract anAbstract : meetingAbstractList) {
                meetingAbstractService.removeById(anAbstract.getPkid());
            }
        }
        MeetingAbstract meetingAbstract = new MeetingAbstract();
        meetingAbstract.setMeetingId(meetingId);
        meetingAbstract.setContent(String.valueOf(result.getOutput().getChoices().get(0).getMessage().getContent()));
        meetingAbstractService.save(meetingAbstract);
    }

}
