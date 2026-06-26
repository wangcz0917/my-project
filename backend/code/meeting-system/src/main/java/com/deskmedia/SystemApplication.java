package com.deskmedia;

import com.deskmedia.utils.SpringBeanUtil;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;




@SpringBootApplication
@EnableScheduling
@EnableTransactionManagement
@MapperScan("com.deskmedia.business.**.mapper")
public class SystemApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext applicationContext = SpringApplication.run(SystemApplication.class, args);
        new SpringBeanUtil().setApplicationContext(applicationContext);

    }


}