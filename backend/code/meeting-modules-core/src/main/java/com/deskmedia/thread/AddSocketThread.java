package com.deskmedia.thread;

import com.deskmedia.utils.SocketUtils;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.Socket;

public class AddSocketThread implements Runnable {
    private String ip;
    private Integer port;

    private static Logger LOG = LoggerFactory.getLogger(AddSocketThread.class);

    public AddSocketThread(String ip, Integer port) {
        this.ip = ip;
        this.port = port;
    }


    @SneakyThrows
    @Override
    public void run() {
        boolean flag = true;
        while (flag) {
            try {
                Socket socket = new Socket(ip, port);
                SocketUtils.socketMap.put(ip + "#" + port, socket);
                LOG.info(String.format("ip:%s 端口号:%d socket连接成功", ip, port));
                //开启线程监听socket信息
                new Thread(new MonitorThread(socket)).start();
                flag = false;
            } catch (IOException e) {
                Thread.sleep(1000);
                LOG.warn(String.format("ip:%s 端口号:%d socket连接失败", ip, port));
            }
        }
    }
}