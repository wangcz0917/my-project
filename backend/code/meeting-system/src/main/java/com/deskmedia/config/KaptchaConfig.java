package com.deskmedia.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class KaptchaConfig {

    @Bean
    public DefaultKaptcha producer() {
        DefaultKaptcha defaultKaptcha = new DefaultKaptcha();
        Properties properties = new Properties();
        // 配置文本内容范围
        properties.put("kaptcha.textproducer.char.string", "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
        // 配置验证码长度
        properties.put("kaptcha.textproducer.char.length", "4");
        // 配置字体
        properties.put("kaptcha.textproducer.font.names", "宋体,楷体,微软雅黑");
        // 配置字体大小
        properties.put("kaptcha.textproducer.font.size", "30");
        // 配置字体颜色
        properties.put("kaptcha.textproducer.font.color", "blue");
        // 配置边框
        properties.put("kaptcha.border", "yes");
        // 配置边框颜色
        properties.put("kaptcha.border.color", "105,179,90");
        // 配置边框粗细
        properties.put("kaptcha.border.thickness", "2");
        // 配置图片宽度
        properties.put("kaptcha.image.width", "120");
        // 配置图片高度
        properties.put("kaptcha.image.height", "36");
        // 配置图片实现类
        properties.put("kaptcha.image.impl", "com.google.code.kaptcha.impl.DefaultImageCreator");
        // 配置验证码文本字符间隔
        properties.put("kaptcha.textproducer.char.space", "5");

        // 将配置应用到defaultKaptcha对象
        Config config = new Config(properties);
        defaultKaptcha.setConfig(config);

        return defaultKaptcha;
    }
}
