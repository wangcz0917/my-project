//package com.deskmedia.component;
//
//import com.google.common.collect.Maps;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.BeansException;
//import org.springframework.beans.factory.config.BeanPostProcessor;
//import org.springframework.stereotype.Component;
//
//import java.util.Map;
//import java.util.Objects;
//
//@Component
//public class BeanInitCostTimeBeanPostProcessor implements BeanPostProcessor {
//
//    private static final Logger logger = LoggerFactory.getLogger(BeanInitCostTimeBeanPostProcessor.class);
//
//    private static final Map<String, Long> TIME_MAP = Maps.newConcurrentMap();
//
//    @Override
//    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
//        TIME_MAP.put(beanName, System.currentTimeMillis());
//        return bean;
//    }
//
//    @Override
//    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
//        if (Objects.nonNull(TIME_MAP.get(beanName))) {
//            logger.info("beanName {}, init cost {}ms", beanName, System.currentTimeMillis() - TIME_MAP.get(beanName));
//        }
//        return bean;
//    }
//}
