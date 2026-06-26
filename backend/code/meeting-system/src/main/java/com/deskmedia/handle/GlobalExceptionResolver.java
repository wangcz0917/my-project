package com.deskmedia.handle;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.extra.servlet.ServletUtil;
import cn.hutool.poi.excel.ExcelUtil;
import com.alibaba.fastjson.support.spring.FastJsonJsonView;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.JwtUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionResolver {
    @Autowired
    private LogCenterService logCenterService;

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionResolver.class);

    @ExceptionHandler(value = Exception.class)
    public ModelAndView defaultErrorHandler(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        int errorCode;
        String errorMsg;

        if (ex instanceof OtherException) {

            //其他错误
            errorCode = ConstKit.FAIL;
            errorMsg = ex.getMessage();

        } else if (ex.getCause() instanceof OtherException) {

            //其他错误
            errorCode = ConstKit.FAIL;
            errorMsg = ex.getCause().getMessage();

        } else if (ex instanceof IllegalArgumentException) {

            //其他错误
            errorCode = ConstKit.FAIL;
            errorMsg = ex.getMessage();

        } else if (ex instanceof HttpRequestMethodNotSupportedException) {
            //其他错误
            errorCode = ConstKit.FAIL;
            errorMsg = ex.getMessage();
        } else if (ex instanceof AccessDeniedException) {
            errorCode = ConstKit.FORBIDDEN;
            errorMsg = ex.getMessage();
        } else if (ex instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException validException = ((MethodArgumentNotValidException) ex);
            BindingResult result = validException.getBindingResult();
            String errorMessage = result.getFieldError() != null
                    ? result.getFieldError().getDefaultMessage() // 获取自定义的 message
                    : "参数校验失败";

            errorCode = ConstKit.FAIL;
            errorMsg = errorMessage;
        } else {
            // 系统错误
            errorMsg = "系统忙，请稍后再试！";
            errorCode = ConstKit.FAIL;
        }

        ModelAndView mv = new ModelAndView();
        FastJsonJsonView view = new FastJsonJsonView();
        Map<String, Object> attributes = new HashMap<>();
        //记录报错信息到日志表（过滤掉未登录）
        User contextUser = SystemContextHelper.getContextUser();
        if (!"未登录".equals(ex.getMessage()) && contextUser != null) {
            LogCenter logCenter = new LogCenter();
            logCenter.setSourceModule(MenuEnum.SYSTEM_MANAGE.getPermission());
            logCenter.setLogLevel(LogLevel.error.getValue());
            logCenter.setLogEvent(LogEvent.error.getValue());
            logCenter.setLogTitle("系统错误");
            logCenter.setLogMemo("系统错误");
            logCenter.setLogData(ExceptionUtil.stacktraceToString(ex));
            logCenter.setOperateUserId(contextUser.getPkid());
            logCenter.setHostIp(ServletUtil.getClientIP(request));
            logCenter.setCreateTime(new Date());
            logCenter.setUpdateTime(new Date());
            logCenterService.save(logCenter);
        }
        attributes.put("code", errorCode);
        attributes.put("msg", errorMsg);
        view.setAttributesMap(attributes);
        mv.setView(view);
        logger.error("访问" + request.getRequestURI() + " 发生错误, 错误信息:" + ex.getMessage(), ex);
        return mv;
    }

}