package com.deskmedia.api.shoutsever;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.shout.entity.ShoutSever;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.RoleRoomRel;
import com.deskmedia.enumer.ShowNameMethod;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/shoutServer")
public class ShoutServerApi extends BaseApi {

    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Value("${upload.url}")
    private String uploadUrl;

    /**
     * Created with IntelliJ IDEA.
     * Description: 处理人员呼叫服务
     *
     * @param
     * @return 呼叫人员ID
     * @Author:yangjh
     * @Date: 2018/9/28 19:04
     */
    @Log(title = "处理人员呼叫服务", event = LogEvent.edit, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/updateShoutStatus")
    public ResultBean updateShoutStatus(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();

        try {
            String shoutID = params.getString("shoutID");
            Integer optStatus = params.getInteger("optStatus");

            if (BaseEntity.validPrimaryKey(shoutID)) {

                ShoutSever shoutSever = shoutSeverService.getById(shoutID);

                if(shoutSever == null) {
                    return result;
                }

                if(BaseEntity.validPrimaryKey(shoutSever.getMeetingId())){
                    //验证是否有会议访问资格
                    boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(shoutSever.getMeetingId()));
                    if (!browseQualifiedForUser) {
                        return error("您没有权限");
                    }
                }

                shoutSever.setPkid(shoutID);
                shoutSever.setStatus(optStatus);

                shoutSeverService.updateById(shoutSever);

                result.setData(shoutSever.getUserId());

                /*ShoutSever shoutSever = shoutSeverService.findOne(shoutID);
                Meeting meeting = shoutSever.getMeeting();
                User user = shoutSever.getUser();
                int shoutCount = 0;
                if (!ObjectUtils.isEmpty(meeting) && !ObjectUtils.isEmpty(user)) {
                    List<ShoutSever> shoutList = shoutSeverService.findApiShoutSeverAll(meeting.getPkid(), user.getPkid(), null);

                    for (ShoutSever item : shoutList) {
                        if (item.getStatus() == 0) {
                            shoutCount++;
                        }
                    }
                }

                result.setData(shoutCount);*/
            }
        } catch (Exception e) {
            throw new OtherException("处理呼叫服务执行出错！", e);
        }

        return result;
    }

    @Log(title = "呼叫服务列表", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/getShoutList")
    @PreAuthorize("@ss.hasPermission('meeting:call:list')")
    public ResultBean getShoutList(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        // 查询显示名称方式配置
        ShowNameMethod showNameMethodConfig = paramConfigBusinessService.getShowNameMethodConfig(contextTenant.getPkid());

        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String meetingId = params.getString("meetingId");
        MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
        Map<String, Object> shoutParams = new HashMap<>();
        shoutParams.put("searchVal", params.getString("shoutSearch"));
        shoutParams.put("meetingId", meetingId);
        shoutParams.put("topicId", meetingTopic.getPkid());
        shoutParams.put("showNameIs", showNameMethodConfig.equals(ShowNameMethod.showName));

        if(BaseEntity.validPrimaryKey(meetingId)){
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        // 获取分页集合数据
        IPage<Map<String, Object>> shoutSeverPage = shoutSeverService.findShoutSeverPage(pageNo, pageSize, shoutParams);

        //转为JSON返回
        List<JSONObject> shoutServerJsonList = shoutSeverPage.getRecords().stream().map(item -> {
            JSONObject shoutServerJson = new JSONObject();
            String PKID = MapUtil.getStr(item, "PKID");
            Date cellTime = MapUtil.getDate(item, "cell_time");
            String userName = MapUtil.getStr(item, "userName");
            String topicUserId = MapUtil.getStr(item, "topicUserId");
            Integer status = MapUtil.getInt(item, "status");
            String memo = MapUtil.getStr(item, "memo");

            shoutServerJson.put("uploadUrl", uploadUrl);
            shoutServerJson.put("PKID", PKID);
            shoutServerJson.put("memo", memo);
            shoutServerJson.put("userName", userName);
            shoutServerJson.put("topicUserId", topicUserId);
            shoutServerJson.put("status", status);
            shoutServerJson.put("cellTime", Optional.ofNullable(cellTime).map(o -> DateUtil.format(o, ConstKit.DEFAULT_DATE_SECOND_FORMAT)).orElse(""));
            return shoutServerJson;
        }).collect(Collectors.toList());

        shoutSeverPage.getRecords().clear();
        shoutSeverPage.getRecords().addAll(shoutServerJsonList);

        // 设置返回数据
        return result.setData(shoutSeverPage);
    }

    @Log(title = "删除服务", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/delShouts")
    @PreAuthorize("@ss.hasPermission('meeting:call:list')")
    public ResultBean delShouts(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();

        String[] shoutIDs = params.getString("shoutIDs").split(",");

        List<String> delShoutIDList = Arrays.asList(shoutIDs);

        if (delShoutIDList.size() > 0) {
            for(String shoutID : delShoutIDList){
                ShoutSever byId = shoutSeverService.getById(shoutID);
                if(byId == null) {
                    continue;
                }
                //验证是否有会议访问资格
                boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(byId.getMeetingId()));
                if (!browseQualifiedForUser) {
                    return error("您没有权限");
                }
            }
            List<String> topicUserIds = shoutSeverService.delShouts(delShoutIDList);
            result.setData(topicUserIds);
        }

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取指定人员未处理的呼叫
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/22 13:17
     */
    @PostMapping("/getUserShouts")
    public ResultBean getUserUntreatedShouts(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();

        String meetingId = params.getString("meetingID");
        String userId = params.getString("userID");

        if(BaseEntity.validPrimaryKey(meetingId)){
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        if (BaseEntity.validPrimaryKey(meetingId) && BaseEntity.validPrimaryKey(userId)) {
            List<ShoutSever> shoutList = shoutSeverService.getUntreatedShoutList(meetingId, userId);

            result.setData(shoutList);
        } else {
            throw new OtherException("传入参数有误！");
        }

        return result;
    }
}
