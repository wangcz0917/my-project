package com.deskmedia.api;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.DatumCommentData;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 会议资料
 *
 * @Author:chenjiacheng
 * @Date:2018/11/27 15:38
 */
@Slf4j
@RestController
@RequestMapping("/meetingDatum")
public class MeetingDatumApi extends BaseApi {


    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;






    /**
     * 获取个人批注文件
     * @return
     */
    @Log(title = "获取个人批注文件", event = LogEvent.search, module = MenuEnum.CLIENT)
    @RequestMapping("/getFileDatumCommentByUser")
    public ResultBean getFileDatumCommentByUser(@RequestBody JSONObject params){
        String userId = params.getString("userId");
        if (userId == null){
            userId = getCurrentUser().getPkid();
        }
        List<DatumCommentData> datumCommentDataList = datumCommentDataService.getFileDatumCommentByUser(userId);
        return  ok(datumCommentDataList);
    }
}
