package com.deskmedia.aop;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.*;
import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseRequest;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.log.LogReadType;
import com.deskmedia.utils.IPAdrressUtil;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;


/**
 *
 * @author 叶振东
 * @date 2019-04-25
 */
//@Aspect
@Component
public class LogAspect {

    private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);

    @Autowired
    private LogCenterService logCenterService;

    @Around(value = "@annotation(log)")
    public Object around(ProceedingJoinPoint joinPoint, Log log) throws Throwable {

        //操作结果

        Object result;

        //获取请求信息
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = requestAttributes.getRequest();

        try {

            result = joinPoint.proceed();
            // 参数名
            String[] argNames = ((MethodSignature)joinPoint.getSignature()).getParameterNames();
            // 参数值
            Object[] args = joinPoint.getArgs();
            Map<Object, Object> objectMap = new HashMap<>(16);
            //joinPoint中的参数名与参数值一一对应，所以组装成map对象
            for (int i = 0; i < argNames.length; i++) {
                objectMap.put(argNames[i],args[i]);
            }

            //记录日志
            new LogRecord(request, joinPoint, log,objectMap).start();

        } catch (Throwable throwable) {

            //记录日志
            new LogRecord(request, joinPoint, log, throwable).start();

            throw throwable;
        }

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存日志记录
     * @Author:chenjiacheng
     * @Date:2018/11/28 10:04
     */
    class LogRecord extends Thread {


        /***
         * 连接点信息
         */
        private final ProceedingJoinPoint joinPoint;

        /***
         * 请求信息
         */
        private final HttpServletRequest request;

        /***
         * 日志注解
         */
        private final Log log;

        /**
         *  请求传的参数
         */
        private Map<Object, Object> objectMap;

        /***
         * 错误信息
         */
        private Throwable throwable;

        public LogRecord(HttpServletRequest request, ProceedingJoinPoint joinPoint, Log log,Map<Object, Object> objectMap) {
            this.request = request;
            this.joinPoint = joinPoint;
            this.log = log;
            this.objectMap=objectMap;
        }

        public LogRecord(HttpServletRequest request, ProceedingJoinPoint joinPoint, Log log, Throwable throwable) {
            this.request = request;
            this.joinPoint = joinPoint;
            this.log = log;
            this.throwable = throwable;
        }

        @Override
        public void run() {

            try {

                User contextUser = SystemContextHelper.getContextUser();
                if(contextUser == null){
                    return;
                }


                //当前时间
                Date nowDate = new Date();

                String title = log.title();
                Integer readType = (Integer) objectMap.get("readType");
                if (readType!=null){
                    String valueByCode = LogReadType.getValueByCode(readType);
                    title=valueByCode;
                }
                LogEvent event = log.event();
                MenuEnum menuEnum = log.module();
                //默认等级为信息
                LogLevel logLevel = LogLevel.info;
                //方法调用参数
                String argsInfo = null;

                //非文件类解析参数信息
                String contentType = request.getHeader("Content-Type");
                if (!log.event().equals(LogEvent.file)) {

                    if(contentType != null &&  !contentType.contains("multipart") && ArrayUtil.isNotEmpty(joinPoint.getArgs())){
                        List<Object> paramList = Arrays.asList(joinPoint.getArgs()).stream().filter(e -> e instanceof BaseRequest).collect(Collectors.toList());

                        for (Object param : paramList) {

                            if(param instanceof BaseRequest){

                                //自定义 PropertyFilter 过滤器
                                PropertyFilter propertyFilter = (object, name, value) -> {
                                    try {

                                        if(value == null){
                                            return false;
                                        }

                                        if(value instanceof MultipartFile){
                                            return false;
                                        }

                                        Field declaredField = object.getClass().getDeclaredField(name);
                                        RequestField requestField = declaredField.getAnnotation(RequestField.class);
                                        if(requestField != null){
                                            String describe = requestField.describe();
                                            if(StrUtil.isNotBlank(describe)){
                                                return true;
                                            }
                                        }
                                    } catch (NoSuchFieldException e) {
                                        logger.error("保存日志时解析参数失败", e);
                                    }
                                    return false;
                                };
                                //将属性输出为中文
                                NameFilter valueFilter = (object, name, value) -> {
                                    try {

                                        Field declaredField = object.getClass().getDeclaredField(name);
                                        RequestField requestField = declaredField.getAnnotation(RequestField.class);
                                        if(requestField != null){
                                            String describe = requestField.describe();
                                            if(StrUtil.isNotBlank(describe)){
                                                return describe;
                                            }
                                        }
                                    } catch (NoSuchFieldException e) {
                                        logger.error("保存日志时解析参数失败", e);
                                    }
                                    return name;
                                };

                                argsInfo = JSON.toJSONString(param, new SerializeFilter[]{propertyFilter, valueFilter}, SerializerFeature.PrettyFormat);
                                break;
                            }
                        }
                    }
                }


                //错误信息
                if(throwable != null){
                    logLevel = LogLevel.error;
                }

                //创建并保存操作日志
                LogCenter logCenter = new LogCenter();

                logCenter.setLogTitle(title);
                logCenter.setLogMemo(argsInfo);

                logCenter.setLogEvent(event.getValue());
                logCenter.setLogLevel(logLevel.getValue());
                logCenter.setOperateUserId(contextUser.getPkid());
                logCenter.setSourceModule(menuEnum.getPermission());
                logCenter.setHostIp(ServletUtil.getClientIP(request));

                logCenter.setCreateTime(nowDate);

                logCenterService.save(logCenter);



            }catch (Exception e){
                logger.error("错误", e);
            }

        }

    }


}
