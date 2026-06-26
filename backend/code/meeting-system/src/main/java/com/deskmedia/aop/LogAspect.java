package com.deskmedia.aop;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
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
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;



/**
 * Created with IntelliJ IDEA.
 * Description: 日志切面
 *
 * @Date:2018/10/15 11:01
 */
@Aspect
@Component
public class LogAspect {

    private final ThreadLocal<LogCenter> logThreadLocal = new ThreadLocal<>();

    @Autowired
    private LogCenterService logCenterService;

    @Autowired
    private ThreadPoolTaskExecutor commonThreadPool;

    private final ApplicationContext applicationContext;

    public LogAspect(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 日志切点
     */
    @Pointcut("execution (public * com.deskmedia.api.*.*.*(..))")
    public void logAspect() {
    }

    /**
     * 前置通知
     *
     * @param joinPoint
     * @throws Throwable
     */
    @Before(value = "@annotation(log) && logAspect()")
    public void doBefore(JoinPoint joinPoint, Log log) throws Throwable {
        try {
            User contextUser = SystemContextHelper.getContextUser();
            if(contextUser == null){
                return;
            }
            HttpServletRequest request = ((ServletRequestAttributes) Objects
                    .requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();

            // 参数名
            String[] argNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
            // 参数值
            Object[] args = joinPoint.getArgs();
            Map<Object, Object> objectMap = new HashMap<>(16);
            //joinPoint中的参数名与参数值一一对应，所以组装成map对象
            for (int i = 0; i < argNames.length; i++) {
                objectMap.put(argNames[i], args[i]);
            }
            //当前时间
            Date nowDate = new Date();
            String title = log.title();
            LogEvent event = log.event();
            String memo = log.memo();
            MenuEnum module = log.module();
            LogLevel logLevel = LogLevel.info;
            Integer readType = (Integer) objectMap.get("readType");
            if (readType != null) {
                String valueByCode = LogReadType.getValueByCode(readType);
                title = valueByCode;
            }
            //方法调用参数
            String argsStr = null;
            //包含文件
            boolean containsFile = request.getHeader("Content-Type").contains("multipart");
            //非文件类 保存参数
            if (!log.event().equals(LogEvent.file) && !containsFile) {

                if (args == null || args.length == 0) {
                    argsStr = null;
                } else {
                    // 过滤掉非业务参数
                    List<Object> filteredArgs = Arrays.stream(args)
                            .filter(arg -> !isExcludedParam(arg))
                            .collect(Collectors.toList());

                    // 如果只剩下一个参数且是 @RequestBody 对象，直接序列化它
                    if (filteredArgs.size() == 1) {
                        argsStr = JSONObject.toJSONString(filteredArgs.get(0));
                    } else if (filteredArgs.isEmpty()) {
                        argsStr = null;
                    } else {
                        // 混合参数（如表单提交）序列化为数组
                        argsStr = JSONObject.toJSONString(filteredArgs);
                    }
                }
            }
            //当事件为保存时 判断是修改/添加
            List<String> stringList = new ArrayList<>();
            if (log.event() == LogEvent.save) {

                //从参数中获取PKID 如果存在且不为空则认定为修改 否则新增
                if (StringUtils.isNotEmpty(argsStr)) {
                    String trimmed = argsStr.trim();
                    if (trimmed.startsWith("[") && trimmed.endsWith("]")){
                        argsStr = JSONArray.parseArray(argsStr).get(0).toString();
                    }
                    JSONObject arsgJson = JSONObject.parseObject(argsStr);
                    if (StringUtils.isNotEmpty(arsgJson.getString("PKID"))) {
                        event = LogEvent.add;
                    } else {
                        event = LogEvent.edit;
                    }

                }
            }
            //执行定制方法
            if (StringUtils.isNotEmpty(log.methodFullName())){
                String json = "";
                try {
                    json = JSON.toJSONString(args);
                }catch (Exception e){

                }
                if (StrUtil.isNotEmpty(json)){
                    args = new Object[]{JSON.parseArray(json).get(0)};
                }
                stringList = invokeCustomMethod(log.methodFullName(), args);
                if (CollectionUtil.isNotEmpty(stringList)){
                    title = stringList.get(0);
                    argsStr = stringList.get(1);
                }
            }


            LogCenter logCenter = new LogCenter();
            // 创建人信息请根据实际项目获取方式获取
            if (StringUtils.isNotEmpty(log.methodFullName())){
                logCenter.setLogMemo(argsStr);
            }else {
                logCenter.setLogMemo(replaceKeys(argsStr, ConstKit.ApiParamExplainMap));
            }
            logCenter.setLogEvent(event.getValue());
            logCenter.setSourceModule(module.getPermission());
            logCenter.setLogTitle(title);
            logCenter.setLogLevel(logLevel.getValue());
            logCenter.setHostIp(ServletUtil.getClientIP(request));
            logCenter.setOperateUserId(contextUser.getPkid());
            logCenter.setCreateTime(nowDate);
            logThreadLocal.set(logCenter);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 返回通知
     *
     * @param ret
     */
    @AfterReturning(pointcut = "@annotation(log) && logAspect()", returning = "ret")
    public void doAfterReturning(Object ret, Log log) {
        LogCenter logCenter = logThreadLocal.get();
        if (logCenter != null) {
            commonThreadPool.execute(new SaveLogThread(logCenter, logCenterService));
            logThreadLocal.remove();
        }
    }

    /**
     * 异常通知
     *
     * @param e
     */
    @AfterThrowing(pointcut = "@annotation(log) && logAspect()", throwing = "e")
    public void doAfterThrowable(Throwable e, Log log) {
        LogCenter logCenter = logThreadLocal.get();
        if (logCenter != null) {
            // 设置日志级别
            if (e instanceof OtherException || e.getCause() instanceof OtherException) {
                logCenter.setLogEvent(LogLevel.warning.getValue());
            } else {
                logCenter.setLogEvent(LogLevel.error.getValue());
            }
            logCenter.setLogTitle(e.getMessage());
            commonThreadPool.execute(new SaveLogThread(logCenter, logCenterService));
            logThreadLocal.remove();
        }
    }

    /**
     * 保存日志线程
     *
     * @author CL
     */
    private static class SaveLogThread extends Thread {
        private final LogCenter logCenter;
        private final LogCenterService logCenterService;

        public SaveLogThread(LogCenter logCenter, LogCenterService logCenterService) {
            this.logCenter = logCenter;
            this.logCenterService = logCenterService;
        }

        @Override
        public void run() {
            logCenterService.save(logCenter);
        }
    }

    private List<String> invokeCustomMethod(String methodFullName, Object[] args) {
        try {
            // 解析类名和方法名
            int lastDotIndex = methodFullName.lastIndexOf('.');
            String className = methodFullName.substring(0, lastDotIndex);
            String methodName = methodFullName.substring(lastDotIndex + 1);

            // 加载类
            Class<?> clazz = Class.forName(className);

            List<Object> filteredArgs = Arrays.stream(args)
                    .filter(arg -> !isExcludedParam(arg))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            // 查找匹配参数类型的方法
            Class<?>[] paramTypes = new Class[filteredArgs.size()];
            for (int i = 0; i < filteredArgs.size(); i++) {
                paramTypes[i] = filteredArgs.get(i).getClass();
            }


            Method method = clazz.getMethod(methodName, paramTypes);

            // 创建实例并调用方法
            Object instance = applicationContext.getBean(clazz); // 替代 clazz.newInstance()
            return (List<String>) method.invoke(instance, filteredArgs.toArray());

        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke custom method: " + methodFullName, e);
        }
    }

    // 判断参数是否需要排除
    private boolean isExcludedParam(Object arg) {
        return arg instanceof MultipartFile
                || arg instanceof HttpServletRequest
                || arg instanceof HttpServletResponse
                || arg instanceof BindingResult;
    }

    /**
     * 替换JSON字符串中的key为map中对应的value
     * @param jsonStr 原始JSON字符串
     * @param keyValueMap key-value映射关系
     * @return 替换后的JSON字符串
     */
    public String replaceKeys(String jsonStr, Map<String, String> keyValueMap) {
        Object parsed = JSON.parse(jsonStr);

        if (parsed instanceof JSONObject) {
            return replaceKeysInObject((JSONObject) parsed, keyValueMap).toJSONString();
        } else if (parsed instanceof JSONArray) {
            return replaceKeysInArray((JSONArray) parsed, keyValueMap).toJSONString();
        }

        return jsonStr; // 如果不是对象或数组，直接返回原字符串
    }

    private JSONObject replaceKeysInObject(JSONObject jsonObject, Map<String, String> keyValueMap) {
        JSONObject result = new JSONObject();

        for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
            String originalKey = entry.getKey();
            Object value = entry.getValue();

            // Skip processing if the key is "tenant_id"
            if ("tenantId".equals(originalKey)) {
                continue;
            }

            // 处理key替换
            String newKey = keyValueMap.getOrDefault(originalKey, originalKey);

            // 递归处理嵌套结构
            if (value instanceof JSONObject) {
                value = replaceKeysInObject((JSONObject) value, keyValueMap);
            } else if (value instanceof JSONArray) {
                value = replaceKeysInArray((JSONArray) value, keyValueMap);
            }

            result.put(newKey, value);
        }

        return result;
    }

    private JSONArray replaceKeysInArray(JSONArray jsonArray, Map<String, String> keyValueMap) {
        JSONArray result = new JSONArray();

        for (Object item : jsonArray) {
            if (item instanceof JSONObject) {
                result.add(replaceKeysInObject((JSONObject) item, keyValueMap));
            } else if (item instanceof JSONArray) {
                result.add(replaceKeysInArray((JSONArray) item, keyValueMap));
            } else {
                result.add(item);
            }
        }

        return result;
    }
}
