package com.deskmedia.api.navigation;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.dto.MeetingTopicDTO;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.FileProcessStatusEnum;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.*;


/**
 * Created with IntelliJ IDEA.
 * Description: 向导议题API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation/topic")
public class NavigationTopicApi extends BaseApi {

    @Autowired
    private ExtendFieldGroupService extendFieldGroupService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private UserService userService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private ExtendFieldPropertyService extendFieldPropertyService;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingUserService meetingUserService;

    @Autowired
    private TaskTopicService taskTopicService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private MeetingDetailService meetingDetailService;


    @Value("${upload.root}")
    private String uploadRoot;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导添加议题
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "会议向导添加议题", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE)
    @PostMapping(value = "/add")
    public ResultBean add(HttpServletRequest request, @RequestBody JSONObject param) {
        param.put("rowSeat", false);
        meetingTopicService.mergeTopicAndTpvalue(request, new MeetingTopicDTO());
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导添加议题
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping(value = "/addDefault")
    public ResultBean addDefault(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");

        boolean flag = false;
//        MeetingTopic topicTemple = new MeetingTopic();
//        topicTemple.setMeetingId(meetingId);
        List<MeetingTopic> meetingTopics = this.meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                .eq(MeetingTopic::getMeetingId, meetingId));
        if (meetingTopics == null || meetingTopics.size() == 0) {
            flag = true;
        }

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }


        try {

            meetingTopicService.addDefaultTopic(meetingId, currSysUser().getPkid());
        } catch (Exception e) {
            throw new OtherException("添加默认议题失败", e);
        }

        // 查询会议人员表
//        MeetingUser theUser = new MeetingUser();
//        theUser.setMeetingId(meetingId);
        List<MeetingUser> meetingUsers = meetingUserService.list(new LambdaQueryWrapperX<MeetingUser>()
                .eq(MeetingUser::getMeetingId, meetingId));
        // 取字符串
        StringBuffer str = new StringBuffer();
        for (MeetingUser eachUser : meetingUsers) {
            str.append(eachUser.getUserId()).append(",");
        }
        if (str.length() > 1) {
            str.deleteCharAt(str.length() - 1);
        }
        // 执行 添加议员的方法
        meetingUserService.addNavigationMeetingRelatedUser(meetingId, str.toString());


//        if (flag) {
//            // 查询议题
//            MeetingTopic thisMeetingTopic = new MeetingTopic();
//            thisMeetingTopic.setMeetingId(meetingId);
//            List<MeetingTopic> thisMeetingTopics = meetingTopicService.queryListByWhere(thisMeetingTopic);
//            // 会执行这个方法说明这个会议下只有这一个议题，获取该议题类型
//            MeetingTopic meetingTopic = thisMeetingTopics.get(0);
//            // 获取刚插入的默认议题编号
//            String topicId = meetingTopic.getPkid();
//
//            // 查询该议题下的所有议员
//            MeetingRelatedUser relatedUser = new MeetingRelatedUser();
//            relatedUser.setMeetingId(meetingId);
//            List<MeetingRelatedUser> thisMeetingUsers = meetingRelatedUserService.queryListByWhere(relatedUser);
//
//            // 遍历
//            for (MeetingRelatedUser meetingRelatedUser : thisMeetingUsers) {
//                TopicUser thisTopicUser = new TopicUser();
//                thisTopicUser.setTopicId(topicId);
//                thisTopicUser.setUserId(meetingRelatedUser.getUserId());
//                thisTopicUser.setMeetingId(meetingId);
//                // 参与者类型
//                thisTopicUser.setParticipantsType(ConstKit.DEFAULT_TYPE_TWO);
//                // 插入
//                topicUserService.save(thisTopicUser);
//            }
//            // 如果查不到会议人员关系表 就查议题人员表
//            if (thisMeetingUsers == null || thisMeetingUsers.size()<1) {
//                TopicUser thisUser = new TopicUser();
//                thisUser.setMeetingId(meetingId);
//                List<Integer> userList = topicUserService.getTopicUserIdsDistinctByMeetingId(meetingId);
//                // 循环插入
//                for (String userId : userList) {
//                    TopicUser thisTopicUser = new TopicUser();
//                    thisTopicUser.setTopicId(topicId);
//                    thisTopicUser.setUserId(userId);
//                    thisTopicUser.setMeetingId(meetingId);
//                    // 参与者类型
//                    thisTopicUser.setParticipantsType(ConstKit.DEFAULT_TYPE_TWO);
//                    // 插入
//                    topicUserService.save(thisTopicUser);
//                }
//
//            }
//        }
        return new ResultBean();
    }




    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导议题信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/info")
    public ResultBean info(@RequestBody JSONObject param) {

        //获取会议议题信息
        MeetingTopic meetingTopic = meetingTopicService.getById(param.getString("meetingTopicId"));

        if (meetingTopic == null) {
            throw new OtherException("未获取到议题信息");
        }

        //获取议题类型
        JSONArray topicTypeArray = new JSONArray();

        JSONObject meetingTopicJson = new JSONObject();
        meetingTopicJson.put("pkid", meetingTopic.getPkid());
        meetingTopicJson.put("title", meetingTopic.getTitle());
        meetingTopicJson.put("content", meetingTopic.getContent());
        meetingTopicJson.put("meetingId", meetingTopic.getMeetingId());
        meetingTopicJson.put("columnPeople", meetingTopic.getColumnPeople());
        meetingTopicJson.put("keySpeaker", meetingTopic.getKeySpeaker());
        meetingTopicJson.put("topicTypeArray", topicTypeArray);

        return new ResultBean(meetingTopicJson);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导默认议题信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/defaultInfo")
    public ResultBean defaultInfo(@RequestBody JSONObject param) {

        //获取会议议题信息
        MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(param.getString("meetingId"));

        if (meetingTopic == null) {

            throw new OtherException("未获取到议题信息");
        }

        //获取议题类型
        JSONArray topicTypeArray = new JSONArray();

        JSONObject meetingTopicJson = new JSONObject();
        meetingTopicJson.put("pkid", meetingTopic.getPkid());
        meetingTopicJson.put("title", meetingTopic.getTitle());
        meetingTopicJson.put("tContent", meetingTopic.getContent());
        meetingTopicJson.put("meetingId", meetingTopic.getMeetingId());
        meetingTopicJson.put("topicTypeArray", topicTypeArray);

        return new ResultBean(meetingTopicJson);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导议题排序
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "会议向导议题排序", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/sort")
    public ResultBean sort(@RequestBody JSONObject param) {

        String beforeTopicId = param.getString("beforeTopicId");
        String afterTopicId = param.getString("afterTopicId");

        meetingTopicService.meetingTopicSort(beforeTopicId, afterTopicId);

        return new ResultBean();
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 将任务议题转化为会议议题
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/addTaskList")
    public ResultBean addTaskList(HttpServletRequest request, @RequestBody JSONObject param) {

        String taskTopicIds = param.getString("taskTopicIds");
        String meetingId = param.getString("meetingId");

        if (StrUtil.isEmpty(taskTopicIds)) {
            return error("请选择需要添加的任务议题！");
        }
        String[] selectTaskTopicIdArray = taskTopicIds.split(",");
        List<String> selectIds = Arrays.asList(selectTaskTopicIdArray);

        List<TaskTopic> taskTopics = taskTopicService.getTaskTopicListByTaskTopicIds(selectIds);


        param.put("uploadRoot", uploadRoot);

        param.put("uploadFileTaskTopicDatumFile", FilePathEnum.uploadFile_task_topic_datumFile.getValue());

        param.put("checkPwdExtensionList", checkPwdExtensionList);
        param.put("cutImg",FilePathEnum.cut_img_path.getValue());

        //将任务议题批量添加无纸化议题
        meetingTopicService.addTopicListByTaskTopic(taskTopics,param);

        return new ResultBean();
    }
}
