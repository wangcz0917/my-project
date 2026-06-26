package com.deskmedia.thread;

import cn.hutool.core.util.ObjectUtil;
import com.deskmedia.enumer.ControlDataReadTypeEnum;
import lombok.SneakyThrows;

import java.io.InputStream;
import java.net.Socket;
import java.util.Map;

public class ControlMsgReadThread implements Runnable {
    private Socket socket;
    private Map<String, String> map;
    private ControlDataReadTypeEnum type;
    private String port;
    private static final Long TIME_OUT = 5000L;
    private static final String pre = "444D4000";

    public ControlMsgReadThread(Socket socket, Map<String, String> map, ControlDataReadTypeEnum type, String port) {
        this.socket = socket;
        this.map = map;
        this.type = type;
        this.port = port;
    }


    @SneakyThrows
    @Override
    public void run() {
        InputStream is = socket.getInputStream();
        long start = System.currentTimeMillis();
        while (true) {
            int available = is.available();
            if (available != 0) {
                byte[] bt = new byte[available];
                is.read(bt);
                String hexString = BinaryToHexString(bt).replaceAll(" " , "")
                        .replaceAll("444D0100024F4BDEF8","")
                        .replaceAll("444D0100024E4F8DF8","");//去除空格
                System.out.println("收到消息:"+hexString);
                if (isListenPortMsg(hexString) && hexString.contains(type.getFeature())) {
                    map.put(type.getMessage(), hexString);
                    is.close();
                    socket.close();
                    break;
                }
            }
            if (System.currentTimeMillis() - start > TIME_OUT) {
                map.put(type.getMessage(), "");
                break;
            }
            Thread.sleep(200);
        }
    }


    //判断是否是需要监听的中控口号返回的数据
    public boolean isListenPortMsg(String hexString) {
        String rPort = "";
        try {
            rPort = hexString.substring(pre.length() + 2, pre.length() + 4);
        } catch (Exception e) {
            return false;
        }
        return ObjectUtil.equal(rPort, port);
    }


    //将字节数组转换为16进制字符串
    public String BinaryToHexString(byte[] bytes) {
        String hexStr = "0123456789ABCDEF";
        String result = "";
        String hex = "";
        for (byte b : bytes) {
            hex = String.valueOf(hexStr.charAt((b & 0xF0) >> 4));
            hex += String.valueOf(hexStr.charAt(b & 0x0F));
            result += hex + " ";
        }
        return result;
    }
}