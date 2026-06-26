package com.deskmedia.filter;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CustomAnnotationProcessor implements BeanPostProcessor {

    private final Map<String, Integer> annotationCache = new ConcurrentHashMap<>();


    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (bean.getClass().isAnnotationPresent(RequestMapping.class)) {
            Class<?> interfaceClass = bean.getClass();
            for (Method method : interfaceClass.getMethods()) {
                // 判断该方法上是否存在指定的注解（这里示意为@YourAnnotation）
                if (method.isAnnotationPresent(NoEncryption.class)) {
                    RequestMapping classRequestMapping = interfaceClass.getAnnotation(RequestMapping.class);
                    String key = null;
                    if (classRequestMapping.value()[0]!=null){
                        key = "/"+classRequestMapping.value()[0]+"/"+method.getName();
                    }else {
                        key= "/"+method.getName();
                    }
                    annotationCache.put(key, 1);
                }
            }
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }

    public Map<String, Integer> getAnnotationCache(){
        return annotationCache;
    }

    public void setAnnotationCache(String path){
        annotationCache.put(path, 1);
    }
}

