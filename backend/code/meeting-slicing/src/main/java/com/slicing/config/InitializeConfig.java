package com.slicing.config;

import com.slicing.init.InitFontComponent;
import com.slicing.init.InitRetryComponent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class InitializeConfig implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private InitRetryComponent initRetryComponent;
    @Autowired
    private InitFontComponent initFontComponent;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {

        //先初始化字体库，再拉取未切图文件进行切图
        CompletableFuture.runAsync(initFontComponent.init()).thenRunAsync(() -> {
            initRetryComponent.init();
        });

    }
}
