package com.deskmedia.api.meeting;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.MeetingNavigationStep;
import com.deskmedia.business.meeting.service.MeetingNavigationStepService;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.deskmedia.log.LogLevel.info;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议步骤
 *
 * @Author:huangqiang
 */
@RestController
@RequestMapping("/meeting/navpst")
public class MeetingNavPstApi extends BaseApi {

    @Autowired
    private MeetingNavigationStepService meetingNavigationStepService;

    /**
     * 实时同步会议步骤
     *
     * @param param
     * @return
     */
    @PostMapping("/syncNavigationStep")
    public ResultBean syncNavigationStep(@RequestBody JSONObject param) {
        if(param.get("meetingId") == null){
            throw new OtherException("会议编号不能为空");
        }
        if(param.get("navigationId") == null){
            throw new OtherException("会议向导编号不能为空");
        }
        if(param.get("itemId") == null){
            throw new OtherException("会议向导选项编号不能为空");
        }
        meetingNavigationStepService.megerMeetingNavpst(param.getString("meetingId"), param.getString("navigationId"), param.getInteger("itemId"));

        return new ResultBean(info);
    }

    @PostMapping("/findNavigationItem")
    public ResultBean findNavigationItem(@RequestBody JSONObject param) {
        String navigationItemId = null;
        MeetingNavigationStep meetingNavigationStep = meetingNavigationStepService.findNavigationItemIdPstBymeetingId(param.getString("meetingId"));
        if (meetingNavigationStep != null) {
            navigationItemId = meetingNavigationStep.getNavigationItemId();
        }
        return new ResultBean(navigationItemId);
    }
}
