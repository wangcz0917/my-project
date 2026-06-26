package cn.hzdeskmedia.config.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * webSocketConfig
 * @author Jun -> 2018/12/6 17:44
 * @since 1.0
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Override
    public void registerWebSocketHandlers(@NonNull WebSocketHandlerRegistry registry) {
        //支持webSocket
        registry.addHandler(new WebSocketEndpoint(), "/socket/init*").addInterceptors(new HandshakeInterceptor()).setAllowedOrigins("*");
        //支持sockJs
        //registry.addHandler(new WebSocketEndPoint(), "/sockJs/socketServer").addInterceptors(new HandshakeInterceptor()).withSockJS()
    }

}

