package com.deskmedia.utils;

import com.deskmedia.base.ConstKit;
import com.deskmedia.dto.TablePlateInfoDTO;
import com.deskmedia.exception.OtherException;
import com.deskmedia.exception.SendImgException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.deskmedia.TableSignUtils;
import org.deskmedia.vo.TablePlateInfo;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.deskmedia.utils.CRCUtil.*;
import static com.deskmedia.utils.HexUtil.*;
import static com.deskmedia.utils.SocketUtils.read;

/**
 * 桌牌刷新工具类（普通桌牌和墨水屏）
 * Created on 2019/8/6
 *
 * @author 叶振东
 */
@Slf4j
public class TablePlateUtils {

    /**
     * 默认连接超时时间
     */
    public static final int CONNECT_TIMEOUT = 5 * 1000;

    /**
     * 默认发送超时时间
     */
    public static final int SOCKET_TIMEOUT = 5 * 1000;

    /**
     * 是否在刷新桌牌
     */
    public static Boolean isRefreshing = false;

    /**
     * 使用五个线程刷新桌牌
     *
     * @param tablePlateInfoDTOS
     * @return void
     * @author yezhendong
     * @date 2019/8/6
     */
    public static void refreshTablePlates(List<TablePlateInfoDTO> tablePlateInfoDTOS) {
        refreshTablePlates(tablePlateInfoDTOS, 5);
    }

    /**
     * 使用自定义线程数刷新桌牌
     *
     * @param tablePlateInfoDTOS
     * @return void
     * @author yezhendong
     * @date 2019/8/6
     */
    public static void refreshTablePlates(List<TablePlateInfoDTO> tablePlateInfoDTOS, Integer threadNumber) {
        isRefreshing = true;
        ExecutorService normalTablePlateThreadPool = Executors.newFixedThreadPool(threadNumber);
        tablePlateInfoDTOS.forEach(tablePlateInfo -> normalTablePlateThreadPool.execute(() -> {
            String ip = tablePlateInfo.getIp();
            Integer port = tablePlateInfo.getPort() == null || tablePlateInfo.getPort() == 0 ? ConstKit.TABLE_PLATE_PORT : tablePlateInfo.getPort();
            String imgPath = tablePlateInfo.getImgUrl();
            try {
                log.info(MessageFormat.format("发送桌牌，IP：{0}，端口：{1}，图片地址：{2}", ip, port, imgPath));
                sendFile(ip, port, imgPath);
            } catch (Exception e) {
                log.error(tablePlateInfo.getIp() + "发送图片给桌牌失败，准备重试");
                try {
                    sendFile(ip, port, imgPath);
                } catch (Exception e2) {
                    log.error(tablePlateInfo.getIp() + "发送图片给桌牌重试失败");
                }
            }
        }));
        normalTablePlateThreadPool.shutdown();
        try {
            normalTablePlateThreadPool.awaitTermination(20, TimeUnit.MINUTES);
            log.info("桌牌刷新完成");
            isRefreshing = false;
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据频道数量创建线程发送墨水屏
     *
     * @param allInks
     * @return void
     * @author yezhendong
     * @date 2019/8/6
     */
    public static void refreshInks(List<TablePlateInfoDTO> allInks) {
        // 根据频道分组
        Map<Integer, List<TablePlateInfoDTO>> inkInfos = allInks.stream().collect(Collectors.groupingBy(TablePlateInfoDTO::getChannel));
        if (inkInfos != null) {
            ExecutorService inkThreadPool = Executors.newFixedThreadPool(1);
            for (Integer keySet : inkInfos.keySet()) {
                // 根据频道获取墨水屏数据
                List<TablePlateInfoDTO> inks = inkInfos.get(keySet);
                if (!inks.isEmpty()) {
                    inkThreadPool.execute(() -> inks.forEach(ink -> {
                        Integer channel = ink.getChannel();
                        String ip = ink.getIp();
                        Integer port = ink.getPort();
                        String imgFilePath = ink.getImgUrl();
                        Integer inkId = Integer.parseInt(ink.getInkId());
                        log.info(MessageFormat.format("发送墨水屏，频道：{0}，IP：{1}，端口：{2}，墨水屏ID：{3}， 图片地址：{4}", channel, ip, port, inkId, imgFilePath));

                        try {
                            sendFile(ip, port, inkId, imgFilePath);
                        } catch (OtherException | SendImgException e) {
                            log.error(e.getMessage());
                            retryInk(ip, port, inkId, imgFilePath);
                        } catch (IOException | InterruptedException e) {
                            log.error("发送墨水屏图片失败，尝试重试");
                            retryInk(ip, port, inkId, imgFilePath);
                        }
                    }));
                }
            }
            inkThreadPool.shutdown();
        } else {
            log.info("没有带水墨屏的升降机");
        }
    }

    /**
     * 向桌牌服务器发送图片
     *
     * @param ip
     * @param port
     * @param imgUrl
     * @return java.lang.String
     * @author yezhendong
     * @date 2019-07-13
     */
    public static void sendFile(String ip, Integer port, String imgUrl) throws IOException {
        Socket socket = null;
        FileInputStream fis = null;
        DataOutputStream dos = null;
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);
            File file = new File(imgUrl);
            if (file.exists()) {
                fis = new FileInputStream(file);
                dos = new DataOutputStream(socket.getOutputStream());

                //发送命令头
                byte[] cmdbytes = new byte[64];
                cmdbytes[0] = 0x55;
                cmdbytes[1] = 0x55;
                cmdbytes[2] = 0x55;
                cmdbytes[3] = 0x05;
                byte[] b1 = new byte[32];
                Random r = new Random();
                r.nextBytes(b1);
                System.arraycopy(b1, 0, cmdbytes, 4, 32);
                cmdbytes[57] = (byte) (file.length() >> 24 & 0xff);
                cmdbytes[58] = (byte) (file.length() >> 16 & 0xff);
                cmdbytes[59] = (byte) (file.length() >> 8 & 0xff);
                cmdbytes[60] = (byte) (file.length() & 0xff);
                cmdbytes[63] = 0x07;
                dos.write(cmdbytes, 0, cmdbytes.length);
                Thread.sleep(300);

                //等一个反馈
                byte[] buffer = read(socket.getInputStream());
                String info = new String(buffer, StandardCharsets.UTF_8);
                if (StringUtils.isNotEmpty(info)) {
                    log.info(ip + "发送命令头 反馈：" + info);
                }

                // 开始传输文件
                log.info(ip + "开始传输文件");
                byte[] bytes = new byte[1024];
                int length;
                long progress = 0;
                while ((length = fis.read(bytes, 0, bytes.length)) != -1) {
                    dos.write(bytes, 0, length);
                    Thread.sleep(10);
                    progress += length;
                    //log.info("| " + (100 * progress / file.length()) + "% |");
                }
                Thread.sleep(3000);

                cmdbytes[0] = 0x55;
                cmdbytes[1] = 0x55;
                cmdbytes[2] = 0x55;
                cmdbytes[3] = 0x05;
                cmdbytes[63] = 0x08;
                dos.write(cmdbytes, 0, cmdbytes.length);
                Thread.sleep(300);

                //等一个反馈
                byte[] buffer2 = read(socket.getInputStream());
                String info2 = new String(buffer2, StandardCharsets.UTF_8);
                if (StringUtils.isNotEmpty(info2) && !info2.contains("ok")) {
                    log.info(ip + "文件传输反馈：" + info2);
                }
                dos.flush();
                log.info(ip + "文件传输成功");
            } else {
                throw new OtherException(ip + "图片不存在，地址：" + imgUrl);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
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

    public static void retryInk(String ip, Integer port, Integer inkId, String imgPath) {
        try {

            Thread.sleep(1000);
            TableSignUtils.refreshInkTableSign_normalInk(ip, port, inkId, imgPath);
        } catch (Exception e) {
            log.error("重试发送墨水屏失败，尝试第二次");
            try {
                Thread.sleep(1000);
                sendFile(ip, port, inkId, imgPath);
            } catch (Exception e2) {
                log.error("重试发送墨水屏第二次失败，停止发送");
            }
        }
    }

    /**
     * 连接墨水屏控制器发送图片方法
     *
     * @param ip
     * @param port
     * @param inkId
     * @param imgFilePath
     * @return void
     * @author yezhendong
     * @date 2019/8/6
     */
    public static void sendFile(String ip, int port, int inkId, String imgFilePath) throws IOException, OtherException, SendImgException, InterruptedException {
        DataOutputStream dos = null;
        Socket socket = null;
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);
            File file = new File(imgFilePath);
            if (file.exists()) {
                dos = new DataOutputStream(socket.getOutputStream());
                String id = String.format("%03d", inkId);

                // 发送END防止异常导致未关闭
                String end = "XKM END\r\n";
                dos.write(end.getBytes(StandardCharsets.US_ASCII), 0, end.getBytes(StandardCharsets.US_ASCII).length);
                byte[] endBuffer = read(socket.getInputStream());

                // 发送唤醒帧
                String wakeUp = "XKM WAKEUP" + id + "\r\n";
                dos.write(wakeUp.getBytes(StandardCharsets.US_ASCII), 0, wakeUp.getBytes(StandardCharsets.US_ASCII).length);
                Thread.sleep(50);

                byte[] buffer = read(socket.getInputStream());
                String info = new String(buffer, StandardCharsets.US_ASCII);
                log.info("发送唤醒 反馈：" + info);
                if (StringUtils.isEmpty(info)) {
                    throw new OtherException("服务器未响应");
                }
                if (!info.contains("OK")) {
                    throw new OtherException("错误的反馈，停止发送图片");
                }

                // 发送图片头
                String cmd = String.format("%02d", inkId) + " 06 00 00 00 01";
                cmd = calCRC16(cmd);
                byte[] imgHeadData = hexStringToByteArray(cmd);
                dos.write(imgHeadData, 0, imgHeadData.length);
                Thread.sleep(50);

                byte[] buffer1 = read(socket.getInputStream());
                if (buffer1.length > 0) {
                    log.info("图片头发送成功");
                } else {
                    throw new OtherException("图片头发送失败");
                }

                log.info("开始传输文件");
                // 读取BMP图片像素点
                byte[] originalBytes = loadImage(imgFilePath);
                // 压缩图片
                byte[] compressBytes = compress(originalBytes);
                // 发送图片
                sendImage(inkId, compressBytes, dos, socket);

                // 发送图片刷新
                log.info("发送图片刷新");
                cmd = String.format("%02d", inkId) + " 06 00 00 00 02";
                cmd = calCRC16(cmd);
                byte[] freshData = hexStringToByteArray(cmd);
                dos.write(freshData, 0, freshData.length);
                Thread.sleep(50);

                byte[] buffer3 = read(socket.getInputStream());
                if (buffer3.length > 0) {
                    log.info("图片刷新发送成功");
                } else {
                    throw new OtherException("图片刷新发送异常");
                }

                // 发送结束帧
                log.info("发送结束帧：XKM END");
                dos.write(end.getBytes(StandardCharsets.US_ASCII), 0, end.getBytes(StandardCharsets.US_ASCII).length);
                dos.flush();
            } else {
                throw new OtherException(ip + "图片不存在，地址：" + imgFilePath);
            }

        } catch (ConnectException e) {
            log.error("无法连接到墨水屏发射端");
        } finally {
            if (dos != null) {
                dos.close();
            }
            if (socket != null) {
                socket.close();
            }
        }
    }

    /**
     * 发送图片方法
     *
     * @param compressBytes
     * @return void
     * @author yezhendong
     * @date 2019/8/6
     */
    private static void sendImage(int inkId, byte[] compressBytes, DataOutputStream dos, Socket socket) throws OtherException, SendImgException, IOException, InterruptedException {

        int progress = 0;
        for (int i = 0; i < compressBytes.length; i += 200) {
            int index = 200;
            if (compressBytes.length - i < 200) {
                index = compressBytes.length - i;
            }
            List<Byte> dataBytes = new ArrayList<>();
            dataBytes.add((byte) inkId);
            dataBytes.add((byte) 0x10);
            dataBytes.add((byte) 0x10);
            dataBytes.add((byte) 0x00);
            dataBytes.add((byte) 0x00);
            dataBytes.add((byte) (index / 2));
            dataBytes.add((byte) index);

            for (int j = 0; j < index; j++) {
                dataBytes.add(compressBytes[i + j]);
            }
            int crc = getCRC16(byteListToArray(dataBytes));
            dataBytes.add((byte) (crc % 256));
            dataBytes.add((byte) (crc / 256));
            byte[] data = byteListToArray(dataBytes);
            dos.write(data, 0, data.length);
            byte[] bytes = read(socket.getInputStream());
            if (bytes.length != 0) {
                // 进度条
                /*progress += index;
                if (progress % 2000 == 0) {
                    log.info("| " + (100 * progress / compressBytes.length) + "% |");
                }*/

            } else {
                throw new SendImgException("发送图片错误,进度| " + (100 * progress / compressBytes.length) + "% |");
            }
        }
        log.info("图片发送成功");

    }

    /**
     * 读取图片像素
     *
     * @param path
     * @return byte[]
     * @author yezhendong
     * @date 2019/8/7
     */
    private static byte[] loadImage(String path) throws OtherException {
        File img = new File(path);
        if (!img.exists()) {
            throw new OtherException("图片不存在\r\n");
        }
        BufferedImage image = null;
        try {
            image = ImageIO.read(img);
        } catch (Exception e) {
            throw new OtherException("图片读取失败\r\n");
        }

        int index = 0;
        int indexfor = 0;
        int sigdata = 0;
        byte[] data = new byte[61440];
        for (int i = 0; i < 384; i++) {
            for (int j = 0; j < 640; j++) {
                //获取像素
                int color = image.getRGB(j, i);
                int remore = (3 - (indexfor % 4)) * 2;
                int red = ((color & 0x00FF0000) >> 16);
                int green = ((color & 0x0000FF00) >> 8);
                int blue = color & 0x000000FF;
                if (red > 180) {
                    if (green > 180) {
                        sigdata += 0;
                    } else {
                        sigdata += (2 << remore);
                    }
                } else {
                    sigdata += (3 << remore);
                }
                if (indexfor % 4 == 3) {
                    data[index] = (byte) sigdata;
                    sigdata = 0;
                    index++;
                }
                indexfor++;
            }
        }
        return data;
    }


    /**
     * 压缩
     *
     * @param data
     * @return byte[]
     * @author yezhendong
     * @date 2019/8/6
     */
    private static byte[] compress(byte[] data) {
        int len = data.length;
        int count = 0;
        int index = 1;
        byte[] cpData = new byte[len];
        cpData[0] = 0x55;
        int cpSize = 1;

        //对连续重复数据进行压缩
        for (int i = 0; i < len - 3; ) {
            if (data[i] == (data[i + 1]) && data[i] == data[i + 2]) {
                while (true) {
                    if ((i < len - 1) && (data[i] == (data[i + 1]))) {
                        count++;
                        i++;
                    } else {
                        count += 1;
                        i++;
                        if (count <= 0xff) {
                            cpData[index] = 0x01;
                            cpData[index + 1] = data[i - 1];
                            cpData[index + 2] = (byte) count;
                            cpSize += 3;
                            index += 3;
                        } else {
                            cpData[index] = 0x05;
                            cpData[index + 1] = data[i - 1];
                            cpData[index + 2] = (byte) ((count >> 8) & 0xff);
                            cpData[index + 3] = (byte) (count & 0xff);
                            cpSize += 4;
                            index += 4;
                        }
                        break;
                    }
                }
                count = 0;
            } else {
                cpData[index] = data[i];
                cpSize++;
                index++;
                i++;
            }
        }
        cpData[cpSize++] = 0x55;
        //压缩之后的图像数据长度
        int backlen = cpSize;
        byte[] bytes = new byte[backlen];
        System.arraycopy(cpData, 0, bytes, 0, backlen);
        return bytes;
    }
}
