package com.deskmedia.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

/**
 * @param
 * @description:
 * @author: huangqiang
 * @date: 2019/8/8 13:21
 */
public class InputOutputUtil {

    /**
     * 关闭输入流
     * @param stream
     */
    public static void closeInputStream(InputStream stream){
        if(stream != null){
            try {
                stream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 关闭输出流
     * @param stream
     */
    public static void closeOutputStream(OutputStream stream){
        if(stream != null){
            try {
                stream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 关闭socket
     * @param socket
     */
    public static void closeSocket(Socket socket){
        if(socket != null){
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
