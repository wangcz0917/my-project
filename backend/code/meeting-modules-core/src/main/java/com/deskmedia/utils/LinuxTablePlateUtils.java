package com.deskmedia.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import com.deskmedia.dto.TablePlateInfoDTO;
import com.deskmedia.exception.OtherException;
import lombok.extern.slf4j.Slf4j;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.deskmedia.utils.CRCUtil.calCRC32;
import static com.deskmedia.utils.HexUtil.*;
import static com.deskmedia.utils.SocketUtils.*;

/**
 * Linux桌牌工具类
 * Created on 2019/11/22.
 *
 * @author 叶振东
 */
@Slf4j
public class LinuxTablePlateUtils {

    /**
     * 默认连接超时时间
     */
    public static final int CONNECT_TIMEOUT = 5 * 1000;

    /**
     * 默认发送超时时间
     */
    public static final int SOCKET_TIMEOUT = 5 * 1000;

    /**
     * 状态map
     */
    private static final Map<Integer, String> stateMap = new HashMap<>();

    // 初始化状态码
    static {
        stateMap.put(0, "正常");
        stateMap.put(1, "CRC校验出错");
        stateMap.put(2, "数据解析异常");
        stateMap.put(3, "文件校验出错");
        stateMap.put(4, "设备内存不足");

        stateMap.put(100, "背景文件存在");
        stateMap.put(101, "背景文件不存在");
        stateMap.put(102, "背景文件读取错误");
        stateMap.put(103, "字库文件存在");
        stateMap.put(104, "字库文件不存在");
        stateMap.put(105, "刷图数据不存在");
        stateMap.put(106, "字库文件接收完成");
        stateMap.put(107, "背景文件接收完成");
        stateMap.put(108, "超出屏幕范围");
        stateMap.put(109, "字体文件校验成功");
        stateMap.put(110, "背景文件校验成功");

        stateMap.put(200, "文件校验出错");
        stateMap.put(206, "字体接收失败");
        stateMap.put(207, "背景接收失败");
        stateMap.put(209, "字体文件校验失败");
        stateMap.put(210, "背景文件校验失败");
        stateMap.put(211, "图片分辨率不匹配");
        stateMap.put(300, "系统执行出错");

    }


    /**
     * 检测桌牌状态
     * @param ip
     * @param port
     * @return com.alibaba.fastjson.JSONObject
     * @author yezhendong
     * @date 2020/11/6
     */
    public static JSONObject checkStatus(String ip, Integer port) throws IOException {
        Socket socket = null;
        DataOutputStream dos = null;
        try {
            if (port == null) {
                port = ConstKit.LINUX_TABLE_PLATE_PORT;
            }
            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);
            dos = new DataOutputStream(socket.getOutputStream());
            String hex = "02 00 00";
            String crc = calCRC32(hex);
            String cmd = concatHex("44 4D", hex, "00 00 00 00", crc);
            byte[] cmdBytes = hexStringToBytes(cmd);
            dos.write(cmdBytes, 0, cmdBytes.length);
            Thread.sleep(300);
            //等一个反馈.
            byte[] buffer = read(socket.getInputStream());
            if (buffer.length > 13) {
                byte[] res = new byte[buffer.length - 13];
                System.arraycopy(buffer, 5, res, 0, buffer.length - 13);
                String info = new String(res, StandardCharsets.UTF_8);
                return JSON.parseObject(info);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            try {
                if (dos != null) {
                    dos.close();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 使用自定义线程数发送桌牌
     *
     * @param tablePlateInfoDTOS
     * @return void
     * @author yezhendong
     * @date 2019/8/6
     */
    public static void sendBackgroundsToLinuxTablePlate(List<TablePlateInfoDTO> tablePlateInfoDTOS, Integer imageId, Integer threadNumber) {
        ExecutorService linuxTablePlateThreadPool = Executors.newFixedThreadPool(threadNumber);
        tablePlateInfoDTOS.forEach(tablePlateInfo -> linuxTablePlateThreadPool.execute(() -> {
            String ip = tablePlateInfo.getIp();
            Integer port = tablePlateInfo.getPort() == null || tablePlateInfo.getPort() == 0 ? ConstKit.LINUX_TABLE_PLATE_PORT : tablePlateInfo.getPort();
            String imgPath = tablePlateInfo.getImgUrl();
            try {
                log.info(MessageFormat.format("发送背景图，IP：{0}，端口：{1}，图片id：{2}，图片地址：{3}", ip, port, imageId, imgPath));
                sendBackground(ip, port, imageId, imgPath);
            } catch (Exception e) {
                log.error("发送背景图给桌牌失败，准备重试");
                try {
                    sendBackground(ip, port, imageId, imgPath);
                } catch (Exception e2) {
                    log.error("发送背景图给桌牌重试失败");
                }
            }
        }));
        linuxTablePlateThreadPool.shutdown();
    }

    /**
     * 使用自定义线程数刷新桌牌
     *
     * @param tablePlateInfoDTOS
     * @return void
     * @author yezhendong
     * @date 2019/8/6
     */
    public static void sendDataToLinuxTablePlate(List<TablePlateInfoDTO> tablePlateInfoDTOS, Integer imageId, Integer threadNumber) {
        ExecutorService linuxTablePlateThreadPool = Executors.newFixedThreadPool(threadNumber);
        tablePlateInfoDTOS.forEach(tablePlateInfo -> linuxTablePlateThreadPool.execute(() -> {
            String ip = tablePlateInfo.getIp();
            Integer port = tablePlateInfo.getPort() == null || tablePlateInfo.getPort() == 0 ? ConstKit.LINUX_TABLE_PLATE_PORT : tablePlateInfo.getPort();
            JSONObject imageData = tablePlateInfo.getImageData();
            try {
                log.info(MessageFormat.format("发送数据，IP：{0}，端口：{1}", ip, port));
                sendGenerateData(ip, port, imageData);
            } catch (Exception e) {
                log.error("发送数据给桌牌失败，准备重试");
                try {
                    sendGenerateData(ip, port, imageData);
                } catch (Exception e2) {
                    log.error("发送数据给桌牌重试失败");
                }
            }
        }));
        linuxTablePlateThreadPool.shutdown();
    }

    /**
     * 新桌牌直接刷图片
     *
     * @param ip
     * @param port
     * @param filePath
     * @return void
     * @author yezhendong
     * @date 2019/11/21
     */
    public static void sendLastImage(String ip, Integer port, String filePath) throws IOException {
        Socket socket = null;
        FileInputStream fis = null;
        DataOutputStream dos = null;
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);
            File file = new File(filePath);
            if (file.exists()) {
                fis = new FileInputStream(file);
                dos = new DataOutputStream(socket.getOutputStream());

                byte[] imageData = new byte[fis.available()];
                fis.read(imageData);
                String fileCrc = calCRC32(byteArrayToHexString(imageData));
                // 文件信息数据(数据长度+背景图编号+文件总长度+文件校验)
                String hex = concatHex("65 00 08", formatHex(imageData.length, 4), fileCrc);
                String crc = calCRC32(hex);
                String cmd = concatHex("44 4D", hex, "00 00 00 00", crc);
                //发送文件信息数据
                byte[] cmdBytes = hexStringToBytes(cmd);
                dos.write(cmdBytes, 0, cmdBytes.length);

                //等一个反馈
                byte[] buffer = read(socket.getInputStream());
                if (buffer.length > 0) {
                    if (buffer.length > 13) {
                        String info = getState(buffer);
                        log.info(ip + "发送文件信息反馈：" + info);
                    }
                    // 分包传输
                    sendFile(socket, dos, imageData);
                } else {
                    log.error(ip + "桌牌无响应");
                }
            }
        } catch (OtherException e) {
            log.error(ip + "桌牌无响应");
        } finally {
            try {
                if (fis != null) {
                    fis.close();
                }
                if (dos != null) {
                    dos.close();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 新桌牌发送背景图
     *
     * @param ip
     * @param port
     * @param filePath
     * @return void
     * @author yezhendong
     * @date 2019/11/21
     */
    public static void sendBackground(String ip, Integer port, Integer imageNum, String filePath) throws IOException {
        Socket socket = null;
        FileInputStream fis = null;
        DataOutputStream dos = null;
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);
            File file = new File(filePath);
            if (file.exists()) {
                fis = new FileInputStream(file);
                dos = new DataOutputStream(socket.getOutputStream());

                byte[] imageData = new byte[fis.available()];
                fis.read(imageData);
                String fileCrc = calCRC32(byteArrayToHexString(imageData));
                // 文件信息数据(数据长度+背景图编号+文件总长度+文件校验)
                String hex = concatHex("66", formatHex(9), formatHex(imageNum, 1), formatHex(imageData.length, 4), fileCrc);
                String crc = calCRC32(hex);
                String cmd = concatHex("44 4D", hex, "00 00 00 00", crc);
                //发送文件信息数据
                byte[] cmdBytes = hexStringToBytes(cmd);
                dos.write(cmdBytes, 0, cmdBytes.length);

                //等一个反馈
                byte[] buffer = read(socket.getInputStream());
                if (buffer.length > 0) {
                    if (buffer.length > 13) {
                        String info = getState(buffer);
                        log.info(ip + "发送文件信息反馈：" + info);
                    }
                    // 分包传输
                    sendFile(socket, dos, imageData);
                } else {
                    log.error(ip + "桌牌无响应");
                }
            }
        } catch (OtherException e) {
            log.error(ip + "桌牌无响应");
        } finally {
            try {
                if (fis != null) {
                    fis.close();
                }
                if (dos != null) {
                    dos.close();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 分包传输文件
     *
     * @param socket
     * @param dos
     * @param fileData
     * @return void
     * @author yezhendong
     * @date 2019/11/22
     */
    private static void sendFile(Socket socket, DataOutputStream dos, byte[] fileData) throws IOException, OtherException {
        int progress = 0;
        int total = fileData.length % 1024 == 0 ? fileData.length / 1024 : fileData.length / 1024 + 1;
        for (int i = 0; i < fileData.length; i += 1024) {
            byte[] sendData;
            int length = 1024;
            // 不足1024重新设置长度
            if (fileData.length - i <= 1024) {
                length = fileData.length - i;
            }
            // 拷贝当前包数据
            sendData = new byte[length];
            System.arraycopy(fileData, i, sendData, 0, length);
            progress++;
            String hex2 = concatHex("70", formatHex(4 + sendData.length), formatHex(progress), formatHex(total), byteArrayToHexString(sendData));
            String crc2 = calCRC32(hex2);
            String cmd2 = concatHex("44 4D", hex2, "00 00 00 00", crc2);
            // 发送命令
            byte[] cmdBytes2 = hexStringToBytes(cmd2);
            dos.write(cmdBytes2, 0, cmdBytes2.length);

            // 接收定长反馈，最后一包不读取校验
            byte[] buffer2 = read(socket.getInputStream(), 28);
            if (buffer2.length == 0) {
                throw new OtherException("桌牌无响应");
            }

            // 打印进度
            if (progress % 20 == 0 || progress == total) {
                //log.info("当前第" + progress + "包，共" + total + "包");
                log.info("| " + (100 * progress / total) + "% |");
            }
        }

        // 读取校验反馈
        byte[] buffer3 = read(socket.getInputStream(), 30);
        if (buffer3.length > 13) {
            String info = getState(buffer3);
            log.info("保存反馈：" + info);
        }

        // 读取保存反馈
        byte[] buffer4 = read(socket.getInputStream(), 30);
        if (buffer4.length > 13) {
            String info = getState(buffer4);
            log.info("保存反馈：" + info);
        }
    }

    /**
     * 新桌牌刷数据
     *
     * @param ip
     * @param port
     * @return void
     * @author yezhendong
     * @date 2019/11/21
     */
    public static void sendGenerateData(String ip, Integer port, JSONObject data) throws IOException {
        Socket socket = null;
        DataOutputStream dos = null;
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);
            dos = new DataOutputStream(socket.getOutputStream());
            byte[] bytes = data.toString().getBytes(StandardCharsets.UTF_8);
            String hex = concatHex("33", formatHex(bytes.length), byteArrayToHexString(bytes));
            String crc = calCRC32(hex);
            String cmd = concatHex("44 4D", hex, "00 00 00 00", crc);
            //发送命令
            byte[] cmdBytes = hexStringToBytes(cmd);
            dos.write(cmdBytes, 0, cmdBytes.length);

            //等一个反馈
            byte[] buffer = read(socket.getInputStream());
            if (buffer.length > 0) {
                if (buffer.length > 13) {
                    String info = getState(buffer);
                    log.info(ip + "发送文件信息反馈：" + info);
                }
            } else {
                log.error(ip + "桌牌无响应");
            }
        } finally {
            try {
                if (dos != null) {
                    dos.close();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 预览背景
     *
     * @param ip
     * @param port
     * @param data
     * @return void
     * @author yezhendong
     * @date 2019/11/22
     */
    public static void viewBackground(String ip, Integer port, JSONObject data) throws IOException {
        Socket socket = null;
        DataOutputStream dos = null;
        try {

            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);
            dos = new DataOutputStream(socket.getOutputStream());
            byte[] bytes = data.toString().getBytes(StandardCharsets.UTF_8);
            String hex = concatHex("36", formatHex(bytes.length), byteArrayToHexString(bytes));
            String crc = calCRC32(hex);
            String cmd = concatHex("44 4D", hex, "00 00 00 00", crc);
            //发送命令
            byte[] cmdBytes = hexStringToBytes(cmd);
            dos.write(cmdBytes, 0, cmdBytes.length);

            //等一个反馈
            byte[] buffer = read(socket.getInputStream());
            if (buffer.length > 13) {
                String info = getState(buffer);
                log.info("预览背景反馈：" + info);
            }
        } finally {
            try {
                if (dos != null) {
                    dos.close();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 上传字库
     *
     * @param ip
     * @param port
     * @param fontName
     * @param fontPath
     * @return void
     * @author yezhendong
     * @date 2019/11/22
     */
    public static void sendFont(String ip, Integer port, String fontName, String fontPath) throws IOException {
        Socket socket = null;
        FileInputStream fis = null;
        DataOutputStream dos = null;
        try {

            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);
            File file = new File(fontPath);
            if (file.exists()) {
                fis = new FileInputStream(file);
                dos = new DataOutputStream(socket.getOutputStream());

                byte[] fontData = new byte[fis.available()];
                fis.read(fontData);
                String fileCrc = calCRC32(byteArrayToHexString(fontData));
                // 字库名称byte数组
                byte[] fontNameBytes = fontName.getBytes(StandardCharsets.UTF_8);
                // 文件信息数据(数据长度+字库名长度+字库名+文件总长度+文件校验)
                String hex = concatHex("67", formatHex(9 + fontNameBytes.length), formatHex(fontNameBytes.length, 1),
                        byteArrayToHexString(fontNameBytes), formatHex(fontData.length, 4), fileCrc);
                String crc = calCRC32(hex);
                String cmd = concatHex("44 4D", hex, "00 00 00 00", crc);
                //发送文件信息
                byte[] cmdBytes = hexStringToBytes(cmd);
                dos.write(cmdBytes, 0, cmdBytes.length);

                //等一个反馈
                byte[] buffer = read(socket.getInputStream());
                if (buffer.length > 0) {
                    if (buffer.length > 13) {
                        String info = getState(buffer);
                        log.info(ip + "发送文件信息反馈：" + info);
                    }

                    // 分包传输
                    sendFile(socket, dos, fontData);
                } else {
                    log.info(ip +"桌牌无响应");
                }
            }
        } catch (OtherException e) {
            log.info(ip +"桌牌无响应");
        } finally {
            try {
                if (fis != null) {
                    fis.close();
                }
                if (dos != null) {
                    dos.close();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 拼接十六进制
     *
     * @param hex
     * @return java.lang.String
     * @author yezhendong
     * @date 2019/11/22
     */
    private static String concatHex(String... hex) {
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : hex) {
            stringBuilder.append(s);
            stringBuilder.append(" ");
        }
        return stringBuilder.toString();
    }

    /**
     * 新桌牌获取反馈
     *
     * @param bytes
     * @return byte[]
     * @author yezhendong
     * @date 2019/11/21
     */
    private static String getState(byte[] bytes) {
        byte[] res = new byte[bytes.length - 13];
        System.arraycopy(bytes, 5, res, 0, bytes.length - 13);
        String resString = "";
        try {
            JSONObject result = JSON.parseObject(new String(res, StandardCharsets.UTF_8));
            int state = result.getInteger("state");
            resString = stateMap.get(state);
        } catch (Exception e) {
            resString = "解析错误，数据：" + new String(res, StandardCharsets.UTF_8);
        }
        return resString;
    }
    /**
     * java中telnet测试IP和端口号是否连通
     *
     * @param ip
     * @param port
     * @return boolean
     * @author yangaodi
     * @date 2021/12/15 19:45:20
     */
    public static boolean telnetPort(String ip, Integer port) throws IOException {
        // 创建连接对象
        Socket connect = new Socket();
        // 设置默认连接不通的
        boolean res = false;
        // 建立连接
        connect.connect(new InetSocketAddress(ip, port), 3000);
        // 能telnet通返回true，否则返回false，//通过现有方法查看连通状态
        res = connect.isConnected();
        // 关闭连接
        connect.close();
        // 返回结果
        return res;
    }

    /**
     * 使用自定义线程数控制桌牌
     *
     * @param tablePlateInfoDTOS
     * @return void
     */
    public static void controlLinuxTablePlate(List<TablePlateInfoDTO> tablePlateInfoDTOS, Integer threadNumber, String actionType) {
        // 根据数据量创建线程
        ExecutorService linuxTablePlateThreadPool = Executors.newFixedThreadPool(threadNumber);
        // 数据线程执行
        tablePlateInfoDTOS.forEach(tablePlateInfo -> linuxTablePlateThreadPool.execute(() -> {
            // 数据id
            String ip = tablePlateInfo.getIp();
            // 数据端口号
            Integer port = tablePlateInfo.getPort() == null || tablePlateInfo.getPort() == 0 ? ConstKit.LINUX_TABLE_PLATE_PORT : tablePlateInfo.getPort();
            try {
                // 打印日志
                log.info(MessageFormat.format("发送数据，IP：{0}，端口：{1}", ip, port));
                // 桌牌发送升降/停止
                riseOrDown(ip, port, actionType);
                // 异常捕获
            } catch (Exception e) {
                // 打印错误
                log.error("控制桌牌失败，准备重试");
                try {
                    // 再次桌牌发送升降/停止
                    riseOrDown(ip, port, actionType);
                    // 再次异常捕获
                } catch (Exception e2) {
                    // 打印错误
                    log.error("控制桌牌失败,重试失败");
                }
            }
        }));
        // 线程执行之后关闭
        linuxTablePlateThreadPool.shutdown();
    }

    /**
     * 桌牌升降/停止
     *
     * @param ip
     * @param port
     * @param actionType 01	下降 02	上升 03	停止
     */
    public static void riseOrDown(String ip, Integer port, String actionType) throws IOException {
        // 发送命令对象
        Socket socket = null;
        // 数据输出流
        DataOutputStream dos = null;
        // 异常捕获
        try {
            // 判断端口号是否为空
            if (port == null) {
                // 为空默认赋值端口号
                port = ConstKit.LINUX_TABLE_PLATE_PORT;
            }
            // 创建发送命令对象
            socket = new Socket();
            // 连接
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            // 设置超时时间
            socket.setSoTimeout(SOCKET_TIMEOUT);
            // 创建数据输出流对象
            dos = new DataOutputStream(socket.getOutputStream());
            // 组装发送命令
            String hex = "80 00 01 " + actionType;
            // 输出校验字符串，与crc16需求不同
            String crc = calCRC32(hex);
            // 拼接十六进制
            String cmd = concatHex("44 4D", hex, "00 00 00 00", crc);
            // 字符串转化成为16进制字符串
            byte[] cmdBytes = hexStringToBytes(cmd);
            // 写入数据
            dos.write(cmdBytes, 0, cmdBytes.length);
            // 异常捕获
        } catch (Exception e) {
            // 错误打印
            log.error(ip + ":");
            e.printStackTrace();
        } finally {
            // 最后关闭
            try {
                if (dos != null) {
                    dos.close();
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
