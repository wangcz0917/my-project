package com.deskmedia.utils;


import com.deskmedia.base.ConstKit;
import com.deskmedia.enumer.ConfigEncoding;
import com.deskmedia.enumer.ControlDataReadTypeEnum;
import com.deskmedia.thread.AddSocketThread;
import com.deskmedia.thread.ControlMsgReadThread;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SocketUtils {

    private static final Logger LOG = LoggerFactory.getLogger(SocketUtils.class);

    private static final String READ_STATUS = "44 4D  01 00 00 A3 92";

    public static final Map<String, Socket> socketMap = new ConcurrentHashMap<>();


    public static synchronized boolean heartbeatDetection(Socket socket) {
        String hostAddress = socket.getInetAddress().getHostAddress();
        int port = socket.getPort();
        try {
            Thread.sleep(300);
            OutputStream os = socket.getOutputStream();
            os.write(HexUtil.hexStringToByteArray(READ_STATUS));
            os.flush();
        } catch (Exception e) {
            new Thread(new AddSocketThread(hostAddress, port)).start();
            return false;
        }
        return true;
    }


    /**
     * 使用静态socket发送命令
     *
     * @param ip
     * @param port
     * @param command
     * @param encoding
     * @return void
     * @author yezhendong
     * @date 2019-06-04
     */
    public static synchronized void send(String ip, Integer port, String command, Integer encoding) {

        Socket socket = null;
        OutputStream os = null;
        DataOutputStream dos = null;
        try {
            String key = ip + "#" + port;
            socket = new Socket(ip, port);
            os = socket.getOutputStream();
            dos = new DataOutputStream(os);
            os.write(HexUtil.getCommandByte(command, encoding));
            os.flush();
            dos.flush();
            Thread.sleep(300);
        } catch (Exception e) {
            InputOutputUtil.closeSocket(socket);
            e.printStackTrace();
        } finally {
            InputOutputUtil.closeOutputStream(os);
            InputOutputUtil.closeOutputStream(dos);
            InputOutputUtil.closeSocket(socket);
        }
        LOG.info("发送socket命令 {}, ", MessageFormat.format("发送socket命令 IP:{0}, 端口号:{1} 命令:{2}, 命令编码格式:{3}", ip, port, command, ConfigEncoding.getNameByValue(encoding)));
    }

    /**
     * 发送默认编码格式且单条命令socket
     *
     * @param ip
     * @param port
     * @param command
     */
    public static void send(String ip, Integer port, String command) {

        //1、创建客户端socket，指定服务器地址和端口号
        Socket socket = null;
        OutputStream os = null;
        PrintWriter pw = null;
        try {
            socket = new Socket(ip, port);
            //2、获取输出流，向服务端发送信息
            //字节输出流
            os = socket.getOutputStream();
            //将输出流包装为打印流
            pw = new PrintWriter(os);
            pw.write(command);
            pw.flush();
            LOG.info("发送socket命令 {}, ", MessageFormat.format("发送socket命令 IP:{0}, 端口号:{1} 命令:{2}", ip, port, command));
        } catch (IOException e) {
            InputOutputUtil.closeOutputStream(os);
            InputOutputUtil.closeSocket(socket);
            e.printStackTrace();
        } finally {
            pw.close();
            InputOutputUtil.closeOutputStream(os);
            InputOutputUtil.closeSocket(socket);
        }
    }


    /**
     * 发送默认编码格式且单条命令socket
     *
     * @param ip
     * @param port
     * @param command
     * @param encoding
     * @param rs
     * @param temperatureAndHumidity
     */
    public static synchronized void send(String ip, Integer port, String command, Integer encoding, Map<String, String> rs, ControlDataReadTypeEnum temperatureAndHumidity, String controlPort) {

        Socket socket = null;
        OutputStream os = null;
        DataOutputStream dos = null;
        try {
            socket = new Socket(ip, port);
            //开启消息监听线程
            new Thread(new ControlMsgReadThread(socket, rs, temperatureAndHumidity, controlPort)).start();
            os = socket.getOutputStream();
            dos = new DataOutputStream(os);
            os.write(HexUtil.getCommandByte(command, encoding));
            os.flush();
            dos.flush();
            Thread.sleep(300);
        } catch (Exception e) {
            InputOutputUtil.closeSocket(socket);
            e.printStackTrace();
            throw new RuntimeException("socket连接异常");
        }
        LOG.info("发送socket命令 {}, ", MessageFormat.format("发送socket命令 IP:{0}, 端口号:{1} 命令:{2}, 命令编码格式:{3}", ip, port, command, ConfigEncoding.getNameByValue(encoding)));
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 发送socket
     *
     * @param command  命令
     * @param encoding 编码格式
     * @return
     * @Author:chenjiacheng
     * @Date:2018/12/5 9:19
     */
    public static void socketSend(String IP, Integer port, String command, Integer encoding) throws IOException {


        if (port == null || port.intValue() == 0) {
            port = ConstKit.DEFAULT_SERIAL_PORT;
        }

        Socket socket = null;
        DataOutputStream dos = null;

        try {

            //1、创建客户端Socket，指定服务器地址和端口
            socket = new Socket(IP, port);
            //2、获取输出流，向服务器发送信息
            OutputStream os = socket.getOutputStream();

            byte[] commandByte;

            //对命令重新编码
            if (ConfigEncoding.HEX.getValue().equals(encoding)) {

                commandByte = HexUtil.hexStringToBytes(command);
            } else if (ConfigEncoding.ASCII.getValue().equals(encoding)) {
                commandByte = AsciiUtils.getAscii(command).getBytes();
            } else {

                commandByte = command.getBytes(StandardCharsets.UTF_8);
            }

            dos = new DataOutputStream(socket.getOutputStream());

            os.write(commandByte);
            dos.flush();


            LOG.info("发送socket命令 {}, ", MessageFormat.format("IP:{0}, 端口号:{1}, 命令:{2}, 命令编码格式:{3}", IP, port, command, ConfigEncoding.getNameByValue(encoding)));

        } finally {

            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (dos != null) {
                try {
                    dos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 读取数据方法
     *
     * @param inputStream
     * @return byte[]
     * @author yezhendong
     * @date 2019/8/6
     */
    public static byte[] read(InputStream inputStream) {
        return read(inputStream, null);
    }

    /**
     * 读取定长数据方法
     *
     * @param inputStream
     * @return byte[]
     * @author yezhendong
     * @date 2019/8/6
     */
    public static byte[] read(InputStream inputStream, Integer length) {
        try {
            // 避免获取0的情况
            int firstByte = inputStream.read();
            length = length == null ? inputStream.available() + 1 : length;
            byte[] bytes = new byte[length];
            bytes[0] = (byte) firstByte;
            inputStream.read(bytes, 1, length - 1);
            return bytes;
        } catch (IOException e) {
            return new byte[0];
        }
    }

}
