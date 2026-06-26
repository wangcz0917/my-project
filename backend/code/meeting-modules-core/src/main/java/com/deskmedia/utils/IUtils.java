package com.deskmedia.utils;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IUtils {


    /**
     * 根据总数来线程进行分组
     *
     * @param executeCount 执行总数量
     * @param threadSize   线程个数
     * @param groupIndex   第几组
     * @return
     */
    public static int getThreadExecutionsGroupBy(int executeCount, int threadSize, int groupIndex) {

        int avg = executeCount / threadSize;

        int mod = executeCount % threadSize;

        int singleData = groupIndex * avg - 1;

        if (threadSize == groupIndex) {

            singleData = groupIndex * avg + mod;
        }


        return singleData;

    }

    public static int getStartRow(Integer pageNo, Integer pageSize) {
        int startRow = 0;
        if (pageNo == 0) {

            return startRow;
        }
        startRow = (pageNo - 1) * pageSize + 1;
        return startRow;
    }

    public static int getEndRow(Integer pageNo, Integer pageSize) {
        int endRow = pageSize;
        if (pageNo == 0) {

            return endRow;
        }
        return pageNo * endRow;
    }

    /**
     * 判断该对象 是否为空 或者 为 null
     *
     * @param obj
     * @return
     */
    public static boolean isNotBlank(Object obj) {
        if (obj != null && obj != "") {
            return true;
        }
        return false;
    }

    public static boolean isBlank(Object obj) {
        if (obj == null || obj == "") {
            return true;
        }
        return false;
    }


    /**
     * 例如 529/KbMlPhJUXY1/KbMlPhJUXY1.doc
     * 根据最后一位"/"截取以当前下标返回字符串
     *
     * @param index 为true当前下标加1 false不加
     * @return KbMlPhJUXY1.doc
     */
    public static String lastObjectSplit(String str, String whatCut, boolean index) {
        if (index) {

            str = str.substring(str.lastIndexOf(whatCut) + 1);
        } else {

            str = str.substring(str.lastIndexOf(whatCut));
        }
        return str;
    }

    /**
     * xxx.jpg
     * 以{.}截取获得前缀
     *
     * @param str
     * @param whatCut
     * @return xxx
     */
    public static String prefixObjectSplit(String str, String whatCut) {
        return str.substring(0, str.lastIndexOf(whatCut));
    }

    /**
     * 字符串后面拼接
     *
     * @param str
     * @param lastStr
     * @return str+lastStr
     */
    public static String strLastAppend(String str, String lastStr) {
        return str.concat(lastStr);
    }

    /**
     * 字符串拼接
     *
     * @param args
     * @return
     */
    public static String strConcate(Object... args) {
        StringBuffer strBuff = new StringBuffer();
        for (Object object : args) {
            strBuff.append(object);
        }
        return strBuff.toString();
    }

    /**
     * @param size     线程个数
     * @param fileSize pdf文档个数
     * @param index    第几个线程
     * @return
     */
    public static Map<Integer, List<Integer>> getCutPdfFileIndex(int size, int fileSize, int index) {
        Map<Integer, List<Integer>> map = new HashMap<Integer, List<Integer>>();


        List<Integer> fileIndexList = new ArrayList<Integer>();

        // index 默认为 1
        int fileIndex = 0;
        for (int i = 1; i <= size; i++) {
            if (index == i) {
                for (int j = 0; j < fileSize; j++) {
                    fileIndex = index + j * size;
                    if (fileIndex <= fileSize) {
                        fileIndexList.add(fileIndex);
                    }
                }
                map.put(i, fileIndexList);
            }
        }
        return map;
    }

    public static String converString(String strs) {
        if (StringUtils.isNotBlank(strs)) {
            String[] idStrs = strs.trim().split(",");
            if (null != idStrs && idStrs.length > 0) {
                StringBuffer sbf = new StringBuffer("");
                for (String str : idStrs) {
                    if (StringUtils.isNotBlank(str)) {
                        sbf.append("'").append(str.trim()).append("'").append(",");
                    }
                }
                if (sbf.length() > 0) {
                    sbf = sbf.deleteCharAt(sbf.length() - 1);
                    return sbf.toString();
                }
            }
        }
        return "";
    }

    public static List<String> converStringToList(String strs) {
        if (StringUtils.isNotBlank(strs)) {
            String[] idStrs = strs.trim().split(",");
            if (null != idStrs && idStrs.length > 0) {
                List<String> strsList = new ArrayList<String>();
                for (String str : idStrs) {
                    if (StringUtils.isNotBlank(str)) {
                        strsList.add(str.trim());
                    }
                }
                if (strsList.size() > 0) {
                    return strsList;
                }
            }
        }
        return null;
    }

    public static String convertListToString(List<String> strlist) {
        StringBuffer sb = new StringBuffer();
        if (CollectionUtils.isNotEmpty(strlist)) {
            for (int i = 0; i < strlist.size(); ++i) {
                if (i == 0) {
                    sb.append("'").append((String) strlist.get(i)).append("'");
                } else {
                    sb.append(",").append("'").append((String) strlist.get(i)).append("'");
                }
            }
        }

        return sb.toString();
    }

    //设置权限
    public static Integer sumRights(List<String> rights) {
        Integer num = 0;
        for (String value : rights) {
            num = num + Integer.parseInt(value);
        }
        return num;
    }

    //读取权限
    public static boolean testRights(Integer sum, int targetRights) {
        boolean result;
        if ((sum & targetRights) == targetRights) {
            result = true;
        } else {
            result = false;
        }
        return result;
    }

    /**
     * 把 wss地址访问转换成 ws地址访访问 用于切图成功时链接内部websocket发送命令
     * 不影响其他的使用规则，如果不是wss的访问地址则返回原来的地址
     * 只用于切图成功之后的链接转换
     * @param wssAddress 链接websocket的地址
     * @return java.lang.String
     * @author YangAoDi
     * @date 2019/9/6 14:36
     */
    public static String wssConversionWs(String wssAddress){
        String wss = "wss";
        // 判断是否是wss访问地址
        if (wssAddress.indexOf(wss) != -1) {
            // 是则截取掉第一个冒号的前缀
            String substring1 = wssAddress.substring(wssAddress.indexOf(":") + 1);
            // 再次检查是否存在冒号
            int i1 = substring1.lastIndexOf(":");
            // 判断是否有端口号
            if (i1!=-1){
                // 有则直接加ws前缀
                wssAddress="ws:"+substring1;
            }else {
                // 没有则增加端口号默认8070 并增加ws前缀
                String[] split = substring1.split("/");
                StringBuffer buffer = new StringBuffer();
                int t=0;
                for (int j = 0; j < split.length; j++){
                    if (!StringUtils.isEmpty(split[j])){
                        buffer.append(split[j]);
                        if (t==0){
                            buffer.append(":8070");
                            t++;
                        }
                        if (split.length!=j+1){
                            buffer.append("/");
                        }
                    }
                    System.out.println(j);
                }
                wssAddress="ws://"+buffer.toString();
            }
        }

        // 返回结果
        return wssAddress;
    }

    /**
     * 特殊字符转译
     * @param sting
     * @return java.lang.String
     * @author YangAoDi
     * @date 2019/9/21 18:10
     */
    public static String symbolConvert(String sting){
        if (StringUtils.isNotEmpty(sting)) {
            sting = sting.replaceAll("&", "&amp;")
                    .replaceAll("<", "&lt;")
                    .replaceAll(">", "&gt;");
        }
        return sting;
    }

    /**
     * 去除文件夹中不能输入的特殊字符
     * @param string
     * @return java.lang.String
     * @author YangAoDi
     * @date 2019/9/25 9:42
     */
    public static String removerSpecial(String string) {
        if (StringUtils.isNotEmpty(string)) {
        // 声明特殊字符
        String special = "\'/:*?\"<>|";
        // 创建stringBuffer对象，用于储存过滤之后的数据
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < string.length(); i++) {
            String c = String.valueOf(string.charAt(i));
            if (special.indexOf(c) < 0) {
                stringBuffer.append(c);
            }
        }
        return stringBuffer.toString();
        }
        return string;
    }

}
