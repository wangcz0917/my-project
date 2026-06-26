package com.deskmedia.config;


import com.deskmedia.auth.filter.CORSFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Created with IntelliJ IDEA.
 * Description: filter配置
 *
 * @Author:chenjiacheng
 * @Date: 9:27
 */
@Configuration
public class FilterConfig {

    /**
     * Created with IntelliJ IDEA.
     * Description: 注册过滤器
     *
     * @Author:chenjiacheng
     * @Date: 9:40
     */
    @Bean
    public FilterRegistrationBean corsFilterRegistration() {

        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setFilter(new CORSFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(1);
        return registration;
    }

}
