package com.deskmedia.api.navigation;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.meeting.entity.MeetingLayoutTemp;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.meeting.service.MeetingLayoutTempService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议向导前后屏API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation/screen")
public class NavigationScreenApi extends BaseApi {


    @Autowired
    private LayoutTemplateService layoutTemplateService;

    @Autowired
    private MeetingLayoutTempService meetingLayoutTempService;

    /**
     * Created with IntelliJ IDEA.
     * Description: 所有会议默认前后屏模板
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/defaultScreen")
    public ResultBean defaultScreen(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }

        //获取会议的模板
        List<MeetingLayoutTemp> meetingLayoutTemps = meetingLayoutTempService.findMeetingLayoutTempByMeetingId(meetingId);


        JSONArray defaultLayoutTemplateArray = new JSONArray();

        //如果会议没有选择模板则获取默认模板
        if (meetingLayoutTemps == null || meetingLayoutTemps.isEmpty()) {
//            LayoutTemplate defaultLayoutTemplateParams = new LayoutTemplate();
//            defaultLayoutTemplateParams.setIsDefault(1);
            //只查询管理员创建的模板
//            defaultLayoutTemplateParams.setCreateType(ConstKit.DEFAULT_TYPE_ONE);
            List<LayoutTemplate> defaultLayoutTemplateList = layoutTemplateService.list(new LambdaQueryWrapperX<LayoutTemplate>()
                    .eq(LayoutTemplate::getIsDefault, 1)
                    .eq(LayoutTemplate::getCreateType, ConstKit.DEFAULT_TYPE_ONE));

            for (LayoutTemplate layoutTemplate : defaultLayoutTemplateList) {

                //获取模板不能为空
                if(layoutTemplate == null){
                    continue;
                }

                JSONObject layoutTemplateJson = new JSONObject();

                layoutTemplateJson.put("pkid", layoutTemplate.getPkid());
                layoutTemplateJson.put("name", layoutTemplate.getTempName());
                layoutTemplateJson.put("type", layoutTemplate.getTempType());
                defaultLayoutTemplateArray.add(layoutTemplateJson);
            }


        } else {


            for (MeetingLayoutTemp meetingLayoutTemp : meetingLayoutTemps) {

                LayoutTemplate layoutTemplate = layoutTemplateService.getById(meetingLayoutTemp.getTemplateId());

                //获取模板不能为空
                if(layoutTemplate == null){
                    continue;
                }

                JSONObject layoutTemplateJson = new JSONObject();

                layoutTemplateJson.put("pkid", layoutTemplate.getPkid());
                layoutTemplateJson.put("name", layoutTemplate.getTempName());
                layoutTemplateJson.put("type", layoutTemplate.getTempType());
                defaultLayoutTemplateArray.add(layoutTemplateJson);
            }

        }

        return new ResultBean(defaultLayoutTemplateArray);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 选中模板
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "选中模板", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/saveScreen")
    public ResultBean saveScreen(@RequestBody JSONObject params) {

        if (!BaseEntity.validPrimaryKey(params.getString("meetingId"))) {
            throw new OtherException("未获取到会议信息");
        }

        if (!BaseEntity.validPrimaryKey(params.getString("beforeScreenId"))) {
            throw new OtherException("请选择前屏模板");
        }

        meetingLayoutTempService.updateMeetingLayoutTemplate(params);

        return new ResultBean();
    }

    /**
     * 获取当前会议关联的模板
     * @return
     * @author zhouxiong
     * @date 2022/10/25
     */
    @PostMapping("getMeetingScreen")
    public ResultBean getMeetingScreen(@RequestBody JSONObject params) {

        //获取当前会议id
        String meetingId = params.getString("meetingId");

        //查找当前会议关联的会议模板
        List<LayoutTemplate> layoutTemplates = layoutTemplateService.findLayoutTemplateByMeetingId(meetingId);

        return new ResultBean(layoutTemplates);
    }
}
