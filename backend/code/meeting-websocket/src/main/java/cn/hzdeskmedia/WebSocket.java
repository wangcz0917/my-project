package cn.hzdeskmedia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * @author : Jun -> 2018/12/4 11:10
 * @since : v1.0.0
 */
@SpringBootApplication
@EnableCaching
public class WebSocket {
    public static void main(String[] args) {
        SpringApplication.run(WebSocket.class, args);
    }
}
