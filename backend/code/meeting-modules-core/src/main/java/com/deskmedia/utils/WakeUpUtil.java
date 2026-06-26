package com.deskmedia.utils;

import com.deskmedia.base.ConstKit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.text.MessageFormat;

/**
 * @description: 唤醒工具类
 * @author: huangqiang
 * @date: 2019/8/29 16:51
 */
@Slf4j
public class WakeUpUtil {

    /**
     * 根据子网掩码和ip得到主机的广播地址
     * @param ip
     * @param subnetMask 子网编码
     * @return
     */
    public static String getBroadcastAddress(String ip, String subnetMask){
        String ipBinary = toBinary(ip);
        String subnetBinary = toBinary(subnetMask);
        String broadcastBinary = getBroadcastBinary(ipBinary, subnetBinary);
        String wholeBroadcastBinary=spiltBinary(broadcastBinary);
        return binaryToDecimal(wholeBroadcastBinary);
    }


    /**
     * 二进制的ip字符串转十进制
     * @param wholeBroadcastBinary
     * @return
     */
    private static String binaryToDecimal(String wholeBroadcastBinary){
        String[] strings = wholeBroadcastBinary.split("\\.");
        StringBuilder sb = new StringBuilder(40);
        for (int j = 0; j < strings.length ; j++) {
            String s = Integer.valueOf(strings[j], 2).toString();
            sb.append(s).append(".");
        }
        return sb.substring(0,sb.length()-1);
    }

    /**
     * 按8位分割二进制字符串
     * @param broadcastBinary
     * @return
     */
    private static String spiltBinary(String broadcastBinary){
        StringBuilder stringBuilder = new StringBuilder(40);
        char[] chars = broadcastBinary.toCharArray();
        int count=0;
        for (int j = 0; j < chars.length; j++) {
            if (count==8){
                stringBuilder.append(".");
                count=0;
            }
            stringBuilder.append(chars[j]);
            count++;
        }
        return stringBuilder.toString();
    }

    /**
     * 得到广播地址的二进制码
     * @param ipBinary
     * @param subnetBinary
     * @return
     */
    private static String getBroadcastBinary(String ipBinary, String subnetBinary){
        int i = subnetBinary.lastIndexOf('1');
        String broadcastIPBinary = ipBinary.substring(0,i+1);
        for (int j = broadcastIPBinary.length(); j < 32 ; j++) {
            broadcastIPBinary=broadcastIPBinary+"1";
        }
        return broadcastIPBinary;
    }

    /**
     * 字符串转二进制
     * @param content
     * @return
     */
    private static String toBinary(String content){
        String binaryString="";
        String[] ipSplit = content.split("\\.");
        for ( String split : ipSplit ) {
            String s = Integer.toBinaryString(Integer.valueOf(split));
            int length = s.length();
            for (int i = length; i <8 ; i++) {
                s="0"+s;
            }
            binaryString = binaryString +s;
        }
        return binaryString;
    }

    /**
     * 唤醒主机
     * @param ip         主机ip
     * @param mac     主机mac
     * @param subnetMask      主机子网掩码
     */
    public static void wakeUpDevice(String ip,String mac,String subnetMask){
        subnetMask = StringUtils.isEmpty(subnetMask) ? ConstKit.SUB_NET_MASK : subnetMask;
        ip=ip.trim();
        mac=mac.trim();
        subnetMask=subnetMask.trim();
        String broadcastAddress=getBroadcastAddress(ip,subnetMask);
        mac = mac.replace("-", "");
        log.info(MessageFormat.format("发送开机过滤之后命令参数，终端IP地址：{0}，广播地址：{1}，mac：{2}，端口号：{3}", ip, broadcastAddress, mac, 9));
        wakeBy(broadcastAddress,mac,9);
    }

    private static void wakeBy(String ip, String mac, int port) {
        //构建magic魔术包
        String MagicPacage = "FFFFFFFFFFFF";
        for (int i = 0; i < 16; i++) {
            MagicPacage += mac;
        }
        byte[] MPBinary = hexStr2BinArr(MagicPacage);
        try (DatagramSocket socket = new DatagramSocket(port);){
            InetAddress address = InetAddress.getByName(ip);
            DatagramPacket packet = new DatagramPacket(MPBinary, MPBinary.length, address, port);
            log.info(MessageFormat.format("发送开机命令，命令是：{0}", MPBinary));
            log.info(MessageFormat.format("发送udp数据包到广播地址，命令是：{0}", packet));
            //发送udp数据包到广播地址
            socket.send(packet);
            socket.close();
        } catch (IOException e) {
            log.error("发送udp数据包到广播地址失败", e);
        }
    }

    private static byte[] hexStr2BinArr(String hexString) {
        String hexStr = "0123456789ABCDEF";
        int len = hexString.length() / 2;
        byte[] bytes = new byte[len];
        byte high = 0;
        byte low = 0;
        for (int i = 0; i < len; i++) {
            high = (byte) ((hexStr.indexOf(hexString.charAt(2 * i))) << 4);
            low = (byte) hexStr.indexOf(hexString.charAt(2 * i + 1));
            bytes[i] = (byte) (high | low);
        }
        return bytes;
    }

}
