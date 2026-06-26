package com.slicing.socket;


import javax.websocket.*;

@ClientEndpoint()
public class SocketClient {

    @OnOpen
    public void onOpen(Session session) {
    }

    @OnMessage
    public void onMessage(String message) {
    }

    @OnClose
    public void onClose() {
    }
}
