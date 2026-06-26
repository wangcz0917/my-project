package com.deskmedia.api.external;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.dto.MeetingStatusUpdateControlDTO;
import com.deskmedia.dto.TopicStatusUpdateControlDTO;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.MeetingTopicStatus;
import com.deskmedia.business.other.mapper.QuartzJobMapper;
import com.deskmedia.business.notice.service.NoticeService;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.other.service.impl.JobService;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.service.RolePermissRelService;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.voice.service.VoiceParagraphService;
import com.deskmedia.business.vote.service.VoteHistoryService;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.exception.OtherException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.regex.Pattern;


/**
 * Created with IntelliJ IDEA.
 * Description:  议题对接接口
 *
 * @Author:zhouxiong
 * @Date:2022年6月16日16:47:36
 */
@Slf4j
@RestController
@RequestMapping("/external/topic")
public class ExternalMeetingTopicApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(ExternalMeetingTopicApi.class);

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Value("${upload.url}")
    public String uploadUrl;

    /**
     * 获取议题列表
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/16
     */
    @PostMapping("/list")
    public ResultBean list(@RequestBody JSONObject params) {
        logger.info("OA获取议题列表接口传入参数：" + params);
        // 接入会议id
        String meetingGuid = params.getString("meetingGuid");
        // 接入议题id
        String topicGuid = params.getString("topicGuid");
        // 议题名称
        String topicName = params.getString("topicName");
        //席媒会议id
        String meetingId = null;

        if (meetingGuid != null && !meetingGuid.equals("")) {
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            if (meeting == null) {
                return error("未查询到相应会议id的会议！");
            }
            meetingId = meeting.getPkid();
        } else {
            return error("会议id不能为空！");
        }
        // 查询议题信息
        LambdaQueryChainWrapper<MeetingTopic> query = meetingTopicService.lambdaQuery();
        query.eq(MeetingTopic::getMeetingId, meetingId);
        if(StrUtil.isNotBlank(topicGuid)){
            query.eq(MeetingTopic::getExternalKey, topicGuid);
        }
        if(StrUtil.isNotBlank(topicName)){
            query.like(MeetingTopic::getTitle, "%"+topicName+"%");
        }

        List<MeetingTopic> meetingList = query.list();

        //返回数据
        JSONArray result = new JSONArray();
        //对返回数据进行处理
        for (MeetingTopic meetingTopic : meetingList) {
            JSONObject meetingTopicInfo = new JSONObject();
            meetingTopicInfo.put("meetingGuid", meetingGuid);
            meetingTopicInfo.put("topicGuid", meetingTopic.getExternalKey());
            meetingTopicInfo.put("pkid", meetingTopic.getPkid());
            meetingTopicInfo.put("topicName", meetingTopic.getTitle());
            meetingTopicInfo.put("status", meetingTopic.getStatus());
            meetingTopicInfo.put("content", meetingTopic.getContent());
            result.add(meetingTopicInfo);
        }
        // 返回数据
        return new ResultBean(result);
    }


    @PostMapping("/save")
    public ResultBean save(@RequestBody JSONObject params) {
        logger.info("OA创建会议议题接口传入参数：" + params);
        //接入对方会议id
        String meetingGuid = params.getString("meetingGuid");
        //接入对方议题id
        String topicGuid = params.getString("topicGuid");
        //议题名称
        String topicName = params.getString("topicName");
        //议题内容
        String tContent = params.getString("content");


        //对传入参数进行判断
        if (meetingGuid != null && !meetingGuid.equals("")) {
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            if (meeting == null) {
                return error("未查询到相应会议id的会议！");
            }
        } else {
            return error("会议id不能为空！");
        }

        if(StrUtil.isBlank(topicGuid)){
            throw new OtherException("议题id不能为空！");
        }

        if (topicName == null || topicName.equals("")) {
            return error("议题名称不能为空！");
        } else if (topicName.length() > 150) {
            return error("议题名称最多150字！");
        }

        //对应议题名称的验证规则
        String htmlStr = "<(?=p|P|div|DIV|a|A|h|H|br|BR)";
        String specialStr1 = "[\"\\\\/']";
        String specialStr2 = "[“”‘\\\\/]";
        String labelString = "[\\uD83C|\\uD83D|\\uD83E][\\uDC00-\\uDFFF][\\u200D|\\uFE0F]|[\\uD83C|\\uD83D|\\uD83E][\\uDC00-\\uDFFF]|[0-9|*|#]\\uFE0F\\u20E3|[0-9|#]\\u20E3|[\\u203C-\\u3299]\\uFE0F\\u200D|[\\u203C-\\u3299]\\uFE0F|[\\u2122-\\u2B55]|\\u303D|\\u3030";
        if (Pattern.compile(htmlStr).matcher(topicName).find()) {
            return error("禁止包含网页的特殊字符标签！");
        } else if (Pattern.compile(specialStr1).matcher(topicName).find() || Pattern.compile(specialStr2).matcher(topicName).find()) {
            return error("禁止包含特殊字符！");
        } else if (Pattern.compile(labelString).matcher(topicName).find()) {
            return error("禁止输入表情符号！");
        }

        //判断议题内容在不为空的情况下对议题内容进行判断
        if (StringUtils.isNotEmpty(tContent) && Pattern.compile(labelString).matcher(tContent).find()) {
            return error("禁止输入表情符号！");
        }

        meetingTopicService.createExternalMeetingTopic(params, currSysUser());
        return new ResultBean(topicGuid);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除议题
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/delete")
    public ResultBean deleteMeetingTopicByID(@RequestBody JSONObject params) {
        logger.info("OA删除会议议题接口传入参数：" + params);
        List<String> topicGuids = null;
        try{
            topicGuids = Optional.ofNullable(params.getJSONArray("topicGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        }catch (Exception e){
            throw new OtherException("请检查参数是否正确。", e);
        }


        // 循环判断要删除的编号，若有话题正在讨论就是非法删除操作
        Set<String> meetingTopicIds = new HashSet<>();
        for (Object id : topicGuids) {
            // 判空
            if (StrUtil.isEmpty(id.toString())) {
                continue;
            }
            // 查询
            MeetingTopic meetingTopic = meetingTopicService.getOne(new LambdaQueryWrapperX<MeetingTopic>().eq(MeetingTopic::getExternalKey, id));
            if (meetingTopic == null) {
                return error("未查询到相应议题id议题！");
            }
            // 判断
            if (MeetingTopicStatus.progress.getValue().equals(meetingTopic.getStatus())) {
                return error("无法删除正在进行中的议题！");
            }
            meetingTopicIds.add(meetingTopic.getPkid());
        }
        meetingTopicService.deleteByIds(meetingTopicIds);
        return new ResultBean().setMsg("删除成功！");
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除议题
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("update/status")
    public ResultBean updateStatus(@RequestBody JSONObject params) {

        logger.info("OA修改议题状态接口传入参数：" + params.toString());
        String topicGuid = params.getString("topicGuid");
        String meetingGuid = params.getString("meetingGuid");
        Integer status = params.getInteger("topicStatus");

        //议题id不能为空
        if (StringUtils.isEmpty(topicGuid)) {
            return error("议题接入id不能为空！");
        }

        Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));

        if(meeting == null){
            return error("未查询到会议！");
        }

        MeetingTopic meetingTopic = meetingTopicService.getOne(new LambdaQueryWrapperX<MeetingTopic>().eq(MeetingTopic::getMeetingId, meeting.getPkid()).eq(MeetingTopic::getExternalKey, topicGuid));
        if (meetingTopic == null) {
            return error("未查询到议题！");
        }

        MeetingTopicStatus meetingTopicStatus = Arrays.stream(MeetingTopicStatus.values()).filter(e -> e.getValue().equals(status)).findFirst().orElse(null);

        if (meetingTopicStatus == null) {
            return error("请输入正确的议题状态！");
        }

        TopicStatusUpdateControlDTO controlDTO = new TopicStatusUpdateControlDTO();
        controlDTO.setIsRefreshTable(true);
        controlDTO.setStatus(meetingTopicStatus);
        controlDTO.setUploadUrl(uploadUrl);
        meetingTopicService.updateMeetingTopicStatus(meetingTopic.getMeetingId(), meetingTopic.getPkid(), controlDTO);
        return new ResultBean(meetingTopic.getExternalKey());
    }
}

