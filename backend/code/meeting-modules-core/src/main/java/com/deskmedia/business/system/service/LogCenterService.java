package com.deskmedia.business.system.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.log.LogEvent;


import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public interface LogCenterService extends BaseService<LogCenter> {

    IPage<LogCenter> findLogPage(JSONObject params, int pageNo, Integer pageSize);

    void delAll(Set<String> logIds);

    /**
     * 查询最近一次登录日志
     * @param
     * @return com.deskmedia.log.Log
     * @author yezhendong
     * @date 2019-04-23
     */
    LogCenter getRecentLoginLog();

    /**
     * 安全审计员查询日志
     * @param params
     * @param pageNo
     * @param pageSize
     * @return com.github.pagehelper.IPage<com.deskmedia.core.system.entity.LogCenter>
     * @author yhb
     * @date 2019/4/25
     */
    IPage<LogCenter> findSjadminLogPage(JSONObject params, int pageNo, int pageSize);

    /**
     * 根据查询条件和操作人员下载日志信息
     * @param params
     * @param user
     */
    List<LogCenter> downloadLog(JSONObject params, User user);

    void insertLog(HttpServletRequest request, String serialNumber, String userId, LogEvent event, Integer logLevel, String moudle, String title, String... args);

    LogCenter getInsertLog(HttpServletRequest request, String serialNumber, String userId, LogEvent event,Integer logLevel, String moudle, String title, String... args);

    public List<String> getLogListLog(JSONObject params);

    public List<String> downloadLogLog();

}
