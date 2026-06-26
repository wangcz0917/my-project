package com.deskmedia.api.wifiscreen;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created on 14/10/2021.
 *
 * @author dengjunpeng
 */
@RestController
@RequestMapping("wifiTablePlate")
public class WifiTablePlateApi {

    private static Logger logger = LoggerFactory.getLogger(WifiTablePlateApi.class);

    @PostMapping("refreshStatus")
    private ResultBean refreshStatus(@RequestBody JSONObject jsonObj) {
        logger.info("WiFi墨水屏返回刷新数据的参数{}", jsonObj);
        return new ResultBean();
    }

}
