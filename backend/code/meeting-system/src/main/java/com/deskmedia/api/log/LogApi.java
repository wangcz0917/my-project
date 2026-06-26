package com.deskmedia.api.log;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import cn.hutool.poi.excel.StyleSet;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.UserEncryptLevelEnum;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.UserType;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.Module;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.ModuleService;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;

import com.deskmedia.utils.IPAdrressUtil;
import org.apache.poi.ss.usermodel.CellStyle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 日志管理
 *
 * @Author:guoxiongxiong
 * @Date:11:20 2018/9/27
 */
@RestController
@RequestMapping("/log")
public class LogApi extends BaseApi {
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private ModuleService moduleService;
    @Autowired
    private UserService userService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @PostMapping("/list")
    public ResultBean logList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        return new ResultBean(logCenterService.findLogPage(params, pageNo, pageSize));
    }

    /**
     * 分权查看日志系统
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/4/25
     */
    @Log(title = "查看系统日志", event = LogEvent.search, module = MenuEnum.LOG_MANAGE, methodFullName = "com.deskmedia.business.system.service.impl.LogCenterServiceImpl.getLogListLog")
    @PostMapping("/getLogList")
    public ResultBean getLogList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        ResultBean result = new ResultBean();
        IPage<LogCenter> page = new Page<>();

        User user = currSysUser();

        // 如果是超级系统管理员  查所有日志
        if (UserType.superManager.getValue().equals(user.getUserType())) {
            page = logCenterService.findLogPage(params, pageNo, pageSize);
            result.setData(page);
            return result;
        }

        // 查询登录用户的角色信息
        if (User.DEFAULT_XT_ADMIN_ID.equals(user.getPkid())) {

            // 系统管理员查看所有的异常日志
            params.put("logRank", LogLevel.error.getValue());
            page = logCenterService.findLogPage(params, pageNo, pageSize); result.setData(page);
            return result;
        } else if (User.DEFAULT_SJ_ADMIN_ID.equals(user.getPkid())) {

            // 安全审计员可查看系统管理员、授权管理员和业务用户的登录和操作日志
            params.put("notInCreateIds",Arrays.asList(User.DEFAULT_SJ_ADMIN_ID, User.DEFAULT_SUPER_ADMIN_ID));
            page = logCenterService.findLogPage(params, pageNo, pageSize);
            result.setData(page);
            return result;
        } else if (User.DEFAULT_SQ_ADMIN_ID.equals(user.getPkid())) {

            // 授权管理员查看安全审计员的登录、操作日志，可对日志进行汇总统计，定期生成日志审计报告。
            params.put("inCreateIds", Arrays.asList(User.DEFAULT_SJ_ADMIN_ID));
            page = logCenterService.findLogPage(params, pageNo, pageSize);
            result.setData(page);
            return result;
        }else{
            //其他用户只查询自己的
            params.put("inCreateIds", Collections.singletonList(user.getPkid()));
            params.put("tenantId", user.getTenantId());
            page = logCenterService.findLogPage(params, pageNo, pageSize);
            result.setData(page);
            return result;
        }

    }


    @Log(title = "删除日志", event = LogEvent.del, module = MenuEnum.LOG_MANAGE)
    @PostMapping("/delete")
    public ResultBean deleteFormatByID(@RequestBody JSONObject params) {
        String deleteId = params.getString("deleteId");
        String[] deleteIdArray = deleteId.split(",");
        Set<String> deleteIds = new HashSet<>();
        for (int i = 0; i < deleteIdArray.length; i++) {
            deleteIds.add(deleteIdArray[i]);
        }

        if(CollUtil.isEmpty(deleteIds)){
            return error("请选择要删除的日志");
        }

        // 获取密级配置
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        List<LogCenter> logCenterList = logCenterService.lambdaQuery().eq(BaseEntity::getPkid, deleteIds).list();
        if(systemLevelSwitch){
            long unbackupCount = logCenterList.parallelStream().filter(e -> e.getBackupFlag() != null && !e.getBackupFlag()).count();
            if(unbackupCount > 0){
                return error("请将需要删除的日志导出备份");
            }
        }

        logCenterService.delAll(deleteIds);
        return new ResultBean();
    }

    @PostMapping("/moduleList")
    public ResultBean moduleList() {
        List<Module> list = moduleService.list();
        JSONArray element = new JSONArray();
        JSONObject meetingDefaultJson = new JSONObject();
        meetingDefaultJson.put("value", "");
        meetingDefaultJson.put("label", "选择模块");
        element.add(meetingDefaultJson);
        for (Integer i = 0; i < list.size(); i++) {
            JSONObject meetingJson = new JSONObject();
            meetingJson.put("value", list.get(i).getNo());
            meetingJson.put("label", list.get(i).getName());
            element.add(meetingJson);
        }
        return new ResultBean(element);
    }

    @PostMapping("/logEventList")
    public ResultBean logEventList() {
        LogEvent[] values = LogEvent.values();
        JSONArray element = new JSONArray();
        JSONObject meetingDefaultJson = new JSONObject();
        meetingDefaultJson.put("value", "");
        meetingDefaultJson.put("label", "选择事件");
        element.add(meetingDefaultJson);

        for (LogEvent value : values) {
            JSONObject meetingJson = new JSONObject();
            meetingJson.put("value", value.getValue());
            meetingJson.put("label", value.getName());
            element.add(meetingJson);
        }
        return new ResultBean(element);
    }

    /**
     * 获取最近一次登录时间
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019-04-23
     */
    @PostMapping("/recentLoginLog")
    public ResultBean recentLoginLog() {
        LogCenter logCenter = logCenterService.getRecentLoginLog();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formatDate = "";
        if (logCenter != null) {
            Date date = logCenter.getCreateTime();
            formatDate = simpleDateFormat.format(date);
        }
        return new ResultBean(formatDate);
    }

    /**
     * 上传日志
     * @return
     */
    @PostMapping("/uploadLog")
    public ResultBean uploadLog(@RequestBody JSONObject params, HttpServletRequest request) {
        LogCenter logCenter = new LogCenter();
        String pkid = params.getString("pkid");
        User user = SystemContextHelper.getContextUser();
        user = userService.getById(user.getPkid());
        LogCenter log = logCenterService.getById(pkid);
        String title = "查看系统日志";
        String userName = userService.getById(log.getOperateUserId()).getUserName();
        String memo = user.getUserName()+"查看"+userName+"主键id为"+pkid+"的系统日志";
        logCenter.setLogTitle(title);
        logCenter.setLogMemo(memo);
        logCenter.setLogEvent(LogEvent.search.getValue());
        logCenter.setLogLevel(LogLevel.info.getValue());
        logCenter.setOperateUserId(Optional.ofNullable(SystemContextHelper.getContextUser()).map(BaseEntity::getPkid).orElse(null));
        logCenter.setSourceModule(MenuEnum.LOG_MANAGE.getPermission());
        logCenter.setMoudlerName(MenuEnum.LOG_MANAGE.getMenuName());
        logCenter.setCreateTime(new Date());
        if(request!=null){
            logCenter.setHostIp(IPAdrressUtil.getIpAdrress(request));
        }
        logCenterService.save(logCenter);
        return new ResultBean();
    }

    /**
     * 下载日志信息
     *
     * @param request
     * @param response
     */
    @Log(title = "下载日志", event = LogEvent.file, module = MenuEnum.LOG_MANAGE, methodFullName = "com.deskmedia.business.system.service.impl.LogCenterServiceImpl.downloadLogLog")
    @RequestMapping("/downloadLog")
    public void downloadLog(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String logModule = request.getParameter("logModule");
        String logEvent = request.getParameter("logEvent");
        String logRank = request.getParameter("logRank");
        String logSearch = request.getParameter("logSearch");
        String beginTime = request.getParameter("beginTime");
        String endTime = request.getParameter("endTime");
        JSONObject params = new JSONObject();
        params.put("logModule", logModule);
        params.put("logEvent", logEvent);
        params.put("logRank", logRank);
        params.put("logSearch", logSearch);
        params.put("beginTime", beginTime);
        params.put("endTime", endTime);
        //获取当前操作用户
        User user = currSysUser();
        List<LogCenter> logCenterListByParams = logCenterService.downloadLog(params, user);
        Set<String> logIds = logCenterListByParams.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        List<Map<String, String>> dataMap = new ArrayList<>();
        ExcelWriter writer = ExcelUtil.getWriter(true);


        for (int i = 0; i < logCenterListByParams.size(); i++) {
            LogCenter logCenter = logCenterListByParams.get(i);
            Map<String, String> value = new LinkedHashMap<>();
            String eventName, logLevel;
            //处理事件名称
            Integer logEventId = logCenter.getLogEvent();
            eventName = Optional.ofNullable(LogEvent.getNameByValue(logEventId)).orElse(LogEvent.error.getName());

            //处理日志等级
            Integer logLevel1 = logCenter.getLogLevel();
            String end;
            switch (logLevel1) {
                case 1:
                    logLevel = "信息";
                    end = "成功";
                    break;
                case 2:
                    logLevel = "警告";
                    end = "失败";
                    break;
                case 3:
                    logLevel = "报错";
                    end = "失败";
                    break;
                case 4:
                    logLevel = "致使错误";
                    end = "失败";
                    break;
                default:
                    logLevel = "调试";
                    end = "成功";
                    break;
            }
            //对日期格式化
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String dateString = formatter.format(logCenter.getCreateTime());
            value.put("createTime", dateString);
            value.put("optUser", logCenter.getUserName());
            value.put("hostIP", logCenter.getHostIp());
            value.put("logTitle", logCenter.getLogTitle());
            value.put("moudlerName", logCenter.getMoudlerName());
            value.put("eventName", eventName);
            value.put("logLevel", logLevel);
            value.put("end", end);
            value.put("logMemo", logCenter.getLogMemo());
            dataMap.add(value);
        }

        // 定义单元格背景色
        StyleSet style = writer.getStyleSet();
        // 第二个参数表示是否也设置头部单元格背景
        CellStyle headCellStyle = style.getHeadCellStyle();
        headCellStyle.setFillBackgroundColor((short) 13);
        writer.addHeaderAlias("createTime", "操作时间");
        // 人员账户
        writer.addHeaderAlias("optUser", "操作用户名称");
        writer.addHeaderAlias("hostIP", "操作用户IP地址");
        writer.addHeaderAlias("logTitle", "日志标题");
        writer.addHeaderAlias("moudlerName", "来源模块");
        writer.addHeaderAlias("eventName", "事件名称");
        writer.addHeaderAlias("logLevel", "日志等级");
        writer.addHeaderAlias("end", "结果");
        writer.addHeaderAlias("logMemo", "日志描述");

        response.setContentType("application/vnd.ms-excel;charset=utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("人员导入模板.xlsx", "utf-8"));
        ServletOutputStream out = response.getOutputStream();
        writer.write(dataMap);
        writer.setColumnWidth(0, 30);
        writer.setColumnWidth(1, 30);
        writer.setColumnWidth(2, 30);
        writer.setColumnWidth(3, 30);
        writer.setColumnWidth(4, 30);
        writer.setColumnWidth(5, 30);
        writer.setColumnWidth(6, 30);
        writer.setColumnWidth(7, 30);
        //out为OutputStream，需要写出到的目标流
        writer.flush(out);
        // 关闭writer，释放内存
        writer.close();
        StringBuffer details = new StringBuffer("用户：").append(user.getUserName());
        if(null != paramConfigSystemService.getUserEncryptName(user.getEncryptLevel()) && !"".equals(paramConfigSystemService.getUserEncryptName(user.getEncryptLevel()))){
            details.append("(" + paramConfigSystemService.getUserEncryptName(user.getEncryptLevel()) +")");
        }
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        details.append("于时间：" + formatter.format(new Date()) + " 进行了日志导出的操作");
        logCenterService.insertLog(request, null, user.getPkid(), com.deskmedia.log.LogEvent.other, LogLevel.info.getValue(),MenuEnum.LOG_MANAGE.getPermission(),"日志导出",details.toString());

        //导出后更新日志备份标识
        if(CollUtil.isNotEmpty(logIds)){
            logCenterService.update(new LambdaUpdateWrapper<LogCenter>().set(LogCenter::getBackupFlag, true).eq(BaseEntity::getPkid, logIds));
        }
    }
}

