package com.deskmedia.handle;

import com.alibaba.fastjson.support.spring.FastJsonJsonView;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.auth.exception.WecahtUnboundException;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.exception.OtherException;
import com.deskmedia.exception.UnauthenticatedException;
import com.deskmedia.exception.UnauthorizedException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.JwtUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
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
    public ModelAndView defaultErrorHandler(HttpServletRequest request,
                                            HttpServletResponse response, Object handler, Exception ex) {
        int errorCode;
        String errorMsg;


        if(ex instanceof UnauthenticatedException){
            //未登录
            errorCode = ConstKit.NOT_LOGIN;
            errorMsg = ex.getMessage();

        } else if (ex instanceof UnauthorizedException) {
            //不存在 未授权
            errorCode = ConstKit.NOT_PERMISSIONS;
            errorMsg = ex.getMessage();
        } else if(ex instanceof WecahtUnboundException){
            //TODO 微信未授权
            errorCode = 0;
            //errorCode = ConstKit.WECAHT_UNBOUND;
            errorMsg = ex.getMessage();
        } else if (ex instanceof OtherException) {

            //其他错误
            errorCode = ConstKit.FAIL;
            errorMsg = ex.getMessage();

        } else if (ex instanceof IllegalArgumentException){

            //其他错误
            errorCode = ConstKit.FAIL;
            errorMsg = ex.getMessage();

        } else if (ex instanceof HttpMessageNotReadableException) {
            //其他错误
            errorCode = ConstKit.FAIL;
            errorMsg = ex.getMessage();
        }  else if (ex instanceof HttpRequestMethodNotSupportedException) {
            //其他错误
            errorCode = ConstKit.FAIL;
            errorMsg = ex.getMessage();
        }  else {
            // 系统错误
            errorMsg = "系统忙，请稍后再试！";
            errorCode = ConstKit.FAIL;
            //打印错误
            ex.printStackTrace();
        }



        ModelAndView mv = new ModelAndView();
        FastJsonJsonView view = new FastJsonJsonView();
        Map<String, Object> attributes = new HashMap<>();
        // 记录报错信息到日志表
        LogCenter logCenter = new LogCenter();
        logCenter.setSourceModule("system");
        logCenter.setLogLevel(LogLevel.error.getValue());
        logCenter.setLogEvent(LogEvent.error.getValue());
        logCenter.setLogTitle("系统错误");
        logCenter.setLogData(ExceptionUtils.getStackTrace(ex));

        //根据授权码去缓存中查找授权信息
        //获取授权码
        String authCode = request.getHeader(ConstKit.HEADER_AUTH_CODE);
        AuthInfo authInfo = null;
        //根据授权码去缓存中查找授权信息
        if (!StringUtils.isEmpty(authCode)) {
            authInfo = JwtUtils.decode(authCode, AuthInfo.class);
        }
        logCenter.setOperateUserId(authInfo == null ? null : authInfo.getUserId());
        logCenter.setCreateTime(new Date());
        logCenter.setUpdateTime(new Date());
        try{
            logCenterService.save(logCenter);
        }catch (Exception e){
            logger.error("写入日志发生错误", e);
        }
        attributes.put("code", errorCode);
        attributes.put("msg", errorMsg);
        view.setAttributesMap(attributes);
        mv.setView(view);

        logger.error("访问" + request.getRequestURI() + " 发生错误, 错误信息:" + ex.getMessage(), ex);

        return mv;
    }

}