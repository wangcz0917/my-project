package com.deskmedia.business.system.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.system.mapper.LogCenterMapper;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.UserType;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;


import com.deskmedia.utils.IPAdrressUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.*;


@Service
public class LogCenterServiceImpl extends BaseServiceImpl<LogCenterMapper, LogCenter> implements LogCenterService {


    @Autowired
    private LogCenterMapper logCenterMapper;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private UserService userService;

    @Override
    public IPage<LogCenter> findLogPage(JSONObject params, int pageNo, Integer pageSize) {

        IPage<LogCenter> page = new Page<>(pageNo, pageSize);
        IPage<LogCenter> logCenterPageInfo = logCenterMapper.findLogCenterListByParams(page, params);

        logCenterPageInfo.getRecords().parallelStream().forEach(e -> {
            e.setEventName(LogEvent.getNameByValue(e.getLogEvent()));
            e.setLogData(e.getLogDataBytes() == null ? null : new String(e.getLogDataBytes(), StandardCharsets.UTF_8));
        });

        return logCenterPageInfo;
    }

    @Override
    public void delAll(Set<String> logIds) {
        if (logIds == null) {
            return;
        }

        super.removeByIds(logIds);
    }

    @Override
    public LogCenter getRecentLoginLog() {
        return logCenterMapper.getRecentLoginLog();
    }

    @Override
    public IPage<LogCenter> findSjadminLogPage(JSONObject params, int pageNo, int pageSize) {
        IPage<LogCenter> page = new Page<>(pageNo, pageSize);
        return logCenterMapper.findSjLogCenterListByParams(page, params);
    }

    @Override
    public List<LogCenter> downloadLog(JSONObject params, User user) {
        List<LogCenter> result = new ArrayList<>();
        IPage<LogCenter> page = new Page<>(1, -1);
        // 如果是超级系统管理员  查所有日志
        if (UserType.superManager.getValue().equals(user.getUserType())) {
            result = logCenterMapper.findLogCenterListByParams(page, params).getRecords();
            return result;
        }

        // 查询登录用户的角色信息
        if (User.DEFAULT_XT_ADMIN_ID.equals(user.getPkid())) {

            // 系统管理员查看所有的异常日志
            params.put("logRank", LogLevel.error.getValue());
            result = logCenterMapper.findLogCenterListByParams(page, params).getRecords();
        } else if (User.DEFAULT_SJ_ADMIN_ID.equals(user.getPkid())) {

            // 安全审计员  查看系统管理员和安全密保的日志
            params.put("inCreateIds", Arrays.asList(User.DEFAULT_XT_ADMIN_ID, User.DEFAULT_SQ_ADMIN_ID));
            result = logCenterMapper.findLogCenterListByParams(page, params).getRecords();
        } else if (User.DEFAULT_SQ_ADMIN_ID.equals(user.getPkid())) {

            // 安全保密员  查看除了这三元和admin以外的所有日志
            params.put("notInCreateIds", Arrays.asList(User.DEFAULT_SUPER_ADMIN_ID, User.DEFAULT_XT_ADMIN_ID, User.DEFAULT_SJ_ADMIN_ID, User.DEFAULT_SQ_ADMIN_ID));
            result = logCenterMapper.findLogCenterListByParams(page, params).getRecords();
        } else {
            //其他用户只查询自己的
            params.put("inCreateIds", Collections.singletonList(user.getPkid()));
            result = logCenterMapper.findLogCenterListByParams(page, params).getRecords();
        }
        return result;
    }

    @Override
    public void insertLog(HttpServletRequest request, String serialNumber, String userId, LogEvent event, Integer logLevel, String moudle, String title, String... args) {
        if (request!=null){
            save(getInsertLog(request, serialNumber, userId, event, logLevel, moudle, title, args));
        }
    }

    @Override
    public LogCenter getInsertLog(HttpServletRequest request, String serialNumber, String userId, LogEvent event, Integer logLevel, String moudle, String title, String... args) {
        //创建并保存操作日志
        LogCenter logCenter = new LogCenter();

        String detail = String.join("", args);
        logCenter.setLogTitle(title);
        logCenter.setLogEvent(0);
        logCenter.setLogMemo(detail);

        logCenter.setLogEvent(event.getValue());
        logCenter.setLogLevel(logLevel);

        if(request!=null){
            logCenter.setHostIp(IPAdrressUtil.getIpAdrress(request));
        }

        logCenter.setOperateUserId(userId);
        logCenter.setSourceModule(moudle);

        Date date = new Date();
        logCenter.setCreateTime(date);
        return logCenter;
    }

    public List<String> getLogListLog(JSONObject params){
        User user = SystemContextHelper.getContextUser();
        user = userService.getById(user.getPkid());
        List<String> list = new ArrayList<>();
        String title = "打开系统日志页面";
        String data = user.getUserName()+"打开系统日志页面";
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> downloadLogLog(){
        User user = SystemContextHelper.getContextUser();
        user = userService.getById(user.getPkid());
        List<String> list = new ArrayList<>();
        String title = "下载系统日志";
        String data = user.getUserName()+"下载系统日志";
        list.add(title);
        list.add(data);
        return list;
    }
}
