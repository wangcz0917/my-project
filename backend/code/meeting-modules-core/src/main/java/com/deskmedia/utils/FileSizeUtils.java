package com.deskmedia.utils;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public class FileSizeUtils {


    //获取到的size为：1705230
    //定义GB的计算常量
    private static final int GB = 1024 * 1024 * 1024;
    //定义MB的计算常量
    private static final int MB = 1024 * 1024;
    //定义KB的计算常量
    private static final int KB = 1024;

    public static String setSize(Double size) {

        if(size == null){

            return "0";
        }

        //格式化小数
        DecimalFormat df = new DecimalFormat("0.00");
        String resultSize = "";
        if (size / GB >= 1) {
            //如果当前Byte的值大于等于1GB
            resultSize = df.format(size / (double) GB) + "GB   ";
        } else if (size / MB >= 1) {
            //如果当前Byte的值大于等于1MB
            resultSize = df.format(size / (double) MB) + "MB   ";
        } else if (size / KB >= 1) {
            //如果当前Byte的值大于等于1KB
            resultSize = df.format(size / (double) KB) + "KB   ";
        } else {
            resultSize = size + "B   ";
        }

        return resultSize;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 字节转兆
     * @Author:chenjiacheng
     * @Date:2018/12/21 15:26
     */
    public static Double getByteConverMega(Double size) {

        if(size == null){
            return 0D;
        }

        return new BigDecimal(new Double(size / (double) (1024 * 1024)).toString()).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 兆转字节
     * @Author:chenjiacheng
     * @Date:2018/12/21 15:26
     */
    public static Double getMegaConverByte(Double size) {

        if(size == null){
            return 0D;
        }

        return new BigDecimal(new Double((size ) * (double) (1024 * 1024)).toString()).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
    }
}
