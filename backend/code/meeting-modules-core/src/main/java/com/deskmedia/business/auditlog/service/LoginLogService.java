package com.deskmedia.business.auditlog.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.auditlog.entity.LoginLog;
import org.springframework.web.multipart.MultipartFile;

public interface LoginLogService extends BaseService<LoginLog> {
    public String test();

    public String test2(JSONObject params);

    public String test3(MultipartFile file);
}
