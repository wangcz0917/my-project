package com.deskmedia.socket;


import javax.websocket.*;

@ClientEndpoint()
public class SocketClient {

    @OnOpen
    public void onOpen(Session session) {

        System.out.println("客户端onOpen");
    }

    @OnMessage
    public void onMessage(String message) {
        System.out.println("客户端onMessage onMessage: " + message);
    }

    @OnClose
    public void onClose() {

        System.out.println("客户端onClose");
    }
}
