package com.deskmedia.scheduler.task;

import com.deskmedia.scheduler.annotation.Job;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 测试用
 * @author Jun
 */
@Slf4j
@Component
public class Task {

    @Job("测试无参数方法")
    public void run(){
        log.debug("执行成功");
    }

    @Job("测试有参数方法")
    public void run1(String str){
        log.debug("执行成功，参数为： {}" , str);
    }
}
