package com.deskmedia.utils;

import com.deskmedia.enumer.ConfigEncoding;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

public class HexUtil {

    public static String convertHexToString(String hex) {

        StringBuilder sb = new StringBuilder();
        StringBuilder sb2 = new StringBuilder();

        for (int i = 0; i < hex.length() - 1; i += 2) {

            String s = hex.substring(i, (i + 2));
            int decimal = Integer.parseInt(s, 16);
            sb.append((char) decimal);
            sb2.append(decimal);
        }

        return sb.toString();
    }



    public static byte[] getCommandByte(String command, Integer encoding) {
        byte[] commandByte = null;
        //对命令重新编码
        if (encoding == ConfigEncoding.HEX.getValue()) {
            commandByte = HexUtil.hexStringToBytes(command);
        } else if (encoding == ConfigEncoding.ASCII.getValue()) {
            commandByte = AsciiUtils.getAscii(command).getBytes();
        } else {
            try {
                commandByte = command.getBytes("UTF-8");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }
        return commandByte;
    }

    /**
     * 字节流转成十六进制表示
     */
    public static String encode(byte[] src) {
        String strHex = "";
        StringBuilder sb = new StringBuilder("");
        for (int n = 0; n < src.length; n++) {
            strHex = Integer.toHexString(src[n] & 0xFF);
            sb.append((strHex.length() == 1) ? "0" + strHex : strHex); // 每个字节由两个字符表示，位数不够，高位补0
        }
        return sb.toString().trim();
    }

    /**
     * 字符串转成字节流
     */
    public static byte[] decode(String src) {
        int m = 0, n = 0;
        int byteLen = src.length() / 2; // 每两个字符描述一个字节
        byte[] ret = new byte[byteLen];
        for (int i = 0; i < byteLen; i++) {
            m = i * 2 + 1;
            n = m + 1;
            int intVal = Integer.decode("0x" + src.substring(i * 2, m) + src.substring(m, n));
            ret[i] = Byte.valueOf((byte) intVal);
        }
        return ret;
    }

    /**
     * 字符串转化成为16进制字符串
     *
     * @param hexString
     * @return
     */
    public static byte[] hexStringToBytes(String hexString) {
        if (hexString == null || hexString.equals("")) {
            return null;
        } else {
            hexString = hexString.replace(" ", "");
        }
        hexString = hexString.toUpperCase();
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) (charToByte(hexChars[pos]) << 4 | charToByte(hexChars[pos + 1]));
        }
        return d;
    }

    private static byte charToByte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }

    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || src.length <= 0) {
            return null;
        }
        for (int i = 0; i < src.length; i++) {
            int v = src[i] & 0xFF;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }

    public static String CalcSum(String cmddata) {
        byte[] tmpdata = hexStringToBytes(cmddata);

        if (tmpdata == null || tmpdata.length < 9) {
            return "00";
        }

        int d = 0;
        for (int i = 0; i < 9; i++) {
            d += tmpdata[i];
        }
        d = d - 0xff;
        String Y = String.format("%04x", d);
        return Y.substring(Y.length() - 2, Y.length());
    }

    /**
     * 十六进制数组转byte数组
     *
     * @param s
     * @return byte[]
     * @author yezhendong
     * @date 2019/8/5
     */
    public static byte[] hexStringToByteArray(String s) {
        s = s.replaceAll(" ", "");
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }

    /**
     * byte数组转十六进制字符串
     *
     * @param bytes
     * @return java.lang.String
     * @author yezhendong
     * @date 2019/8/6
     */
    public static String byteArrayToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            String hex = Integer.toHexString(bytes[i] & 0xFF);
            if (hex.length() < 2) {
                sb.append(0);
            }
            sb.append(hex.toUpperCase()).append(" ");
        }
        if (sb.length() > 0) {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }

    /**
     * byte列表转byte数组
     *
     * @param byteList
     * @return byte[]
     * @author yezhendong
     * @date 2019/8/5
     */
    public static byte[] byteListToArray(List<Byte> byteList) {
        byte[] bytes = null;
        if (byteList != null && !byteList.isEmpty()) {
            bytes = new byte[byteList.size()];
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = byteList.get(i);
            }
        }
        return bytes;
    }

    /**
     * 格式化为十六进制字符串，Integer类型
     * @param number
     * @return java.lang.String
     * @author yezhendong
     * @date 2019/11/21
     */
    public static String formatHex(Integer number) {
        return formatHex(number, 2);
    }

    /**
     * 格式化为任意位数十六进制字符串
     * @param number
     * @param bit
     * @return java.lang.String
     * @author yezhendong
     * @date 2019/11/21
     */
    public static String formatHex(Integer number, Integer bit) {
        List<String> cmds = new ArrayList<>();
        bit = bit == null || bit == 0 ? 2 : bit * 2;
        String s = String.format("%" + bit + "s", Integer.toHexString(number).toUpperCase()).replace(" ", "0");
        for (int i = 0; i < s.length(); i += 2) {
            cmds.add(s.substring(i, i + 2).toUpperCase());
        }
        return StringUtils.join(cmds.toArray(), " ");
    }
}