package com.deskmedia.business.auditlog.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.auditlog.entity.LoginLog;
import com.deskmedia.business.auditlog.mapper.LoginLogMapper;
import com.deskmedia.business.auditlog.service.LoginLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class LoginLogServiceImpl extends BaseServiceImpl<LoginLogMapper, LoginLog> implements LoginLogService {
    @Override
    public String test() {
        log.info("执行切面方法");
        return "ok";
    }

    @Override
    public String test2(JSONObject params) {
        log.info("params:"+params.toJSONString());
        return params.toJSONString();
    }

    @Override
    public String test3(MultipartFile file) {
        log.info("file:"+file.getName());
        return file.getName();
    }
}
