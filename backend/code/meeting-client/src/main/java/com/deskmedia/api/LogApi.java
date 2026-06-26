package com.deskmedia.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.system.service.LogCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("log")
public class LogApi extends BaseApi {
    @Autowired
    private LogCenterService logCenterService;

    @PostMapping("/uploadLog")
    public ResultBean uploadLog(@RequestBody JSONObject params) {
        List<LogCenter> list = JSON.parseArray(params.getString("LogCenterList"), LogCenter.class);
         logCenterService.saveBatch(list);
        return ok();
    }
}
