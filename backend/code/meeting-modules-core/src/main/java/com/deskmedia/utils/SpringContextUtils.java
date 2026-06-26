package com.deskmedia.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;


/**
 * Spring ApplicationContext 工具类
 */
@Component
@SuppressWarnings("unchecked")
public class SpringContextUtils implements ApplicationContextAware {

	private static ApplicationContext applicationContext;

	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		SpringContextUtils.applicationContext = applicationContext;
	}

	public static <T> T getBean(String beanName) {
		if(applicationContext.containsBean(beanName)){
			return (T) applicationContext.getBean(beanName);
		}else{
			return null;
		}
	}

	public static <T> Map<String, T> getBeansOfType(Class<T> baseType){
		return applicationContext.getBeansOfType(baseType);
	}


	public static <T> T getBean(Class<T> baseType){
		return applicationContext.getBean(baseType);
	}


}