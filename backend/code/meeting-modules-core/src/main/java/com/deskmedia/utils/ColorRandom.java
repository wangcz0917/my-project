package com.deskmedia.utils;

import java.util.Random;

/**
 * Created with IntelliJ IDEA.
 * Description: 随机生成颜色代码
 *
 * @Author:guoxiongxiong
 * @Date:18:28 2018/9/19
 */
public class ColorRandom {

    public static String getRandColorCode() {
        String r, g, b;
        Random random = new Random();
        r = Integer.toHexString(random.nextInt(256)).toUpperCase();
        g = Integer.toHexString(random.nextInt(256)).toUpperCase();
        b = Integer.toHexString(random.nextInt(256)).toUpperCase();
        r = r.length() == 1 ? "0" + r : r;
        g = g.length() == 1 ? "0" + g : g;
        b = b.length() == 1 ? "0" + b : b;
        return r + g + b;
    }
}

