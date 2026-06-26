package com.deskmedia.wecom;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.enumer.qywechat.QYwechatEnum;
import com.deskmedia.business.other.service.WechatQYUserService;
import com.deskmedia.business.other.service.impl.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class WxMeetingNoticeHelper {

    @Autowired
    private WechatQYUserService wechatQYUserService;

    @Autowired
    private CacheService cacheService;

    public void sendMessageLink(List<String> touser, String page, String msgtype, String appid, String title, List<ContentItem> contentItems) {
        Map<String, Object> params = new HashMap<>();
        params.put("touser", touser);
        params.put("msgtype", msgtype);
        Map<String, Object> miniprogramNotice = new HashMap<>();
        miniprogramNotice.put("appid", appid);
        miniprogramNotice.put("page", page);
        miniprogramNotice.put("title", title);
        miniprogramNotice.put("content_item", contentItems);
        params.put("miniprogram_notice", miniprogramNotice);
        String body = HttpUtil.post("https://qyapi.weixin.qq.com/cgi-bin/linkedcorp/message/send?access_token=" + getToken(), params);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer errcode = jsonObject.getInteger("errcode");
        String errmsg = jsonObject.getString("errmsg");
        if (errcode != 0) {
            throw new RuntimeException(errmsg);
        }
    }

    public void sendMessageLink(List<Integer> touser, String msgtype, String appid, String title, Integer agentid, String description, String url) {
        Map<String, Object> params = new HashMap<>();
        params.put("touser", touser);
        params.put("msgtype", msgtype);
        Map<String, Object> miniprogramNotice = new HashMap<>();
        miniprogramNotice.put("appid", appid);
        miniprogramNotice.put("url", url);
        miniprogramNotice.put("title", title);
        miniprogramNotice.put("description", description);
        miniprogramNotice.put("agentid", agentid);
        params.put("miniprogram_notice", miniprogramNotice);
        String body = HttpUtil.post("https://qyapi.weixin.qq.com/cgi-bin/linkedcorp/message/send?access_token=" + getToken(), params);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer errcode = jsonObject.getInteger("errcode");
        String errmsg = jsonObject.getString("errmsg");
        if (errcode != 0) {
            throw new RuntimeException(errmsg);
        }
    }


    /**
     * 添加日程方法 返回议程id
     */
    public String addSchedule(List<Integer> touser, String summary, Integer organizer, Long startTime, Long endTime) {
        if (touser.isEmpty()) {
            return "";
        }
        Map<String, Object> params = new HashMap<>();
        List<Map<String, String>> attendees = new ArrayList<>();
        for (Integer id : touser) {
            Map<String, String> info = new HashMap<>();
            info.put("userid", id.toString());
            attendees.add(info);
        }
        Map<String, Object> schedule = new HashMap<>();
        schedule.put("organizer", organizer.toString());
        schedule.put("start_time", startTime);
        schedule.put("end_time", endTime);
        schedule.put("attendees", attendees);
        schedule.put("summary", summary);
        params.put("schedule", schedule);

        String body = HttpUtil.post(" https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/add?access_token=" + getToken(), params);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer errcode = jsonObject.getInteger("errcode");
        String errmsg = jsonObject.getString("errmsg");
        if (errcode != 0) {
            throw new RuntimeException(errmsg);
        }
        return jsonObject.getString("schedule_id");
    }

    /**
     * 取消议程
     */
    public void cancelSchedule(String scheduleId) {
        if (StrUtil.isBlank(scheduleId)) {
            return;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("schedule_id", scheduleId);
        String body = HttpUtil.post(" https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/del?access_token=" + getToken(), params);
        JSONObject jsonObject = JSON.parseObject(body);
        Integer errcode = jsonObject.getInteger("errcode");
        String errmsg = jsonObject.getString("errmsg");
        if (errcode != 0) {
            throw new RuntimeException(errmsg);
        }
    }


    private String getToken() {
        wechatQYUserService.getAccessToken();
        return cacheService.get(QYwechatEnum.TOKEN.getCode()).toString();
    }
}
