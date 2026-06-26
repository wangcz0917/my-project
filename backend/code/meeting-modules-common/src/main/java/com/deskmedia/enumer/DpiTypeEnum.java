package com.deskmedia.enumer;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created on 2019/11/23.
 *
 * @author 叶振东
 */
@Getter
@AllArgsConstructor
public enum DpiTypeEnum {
    /**
     * 墨水屏分辨率
     */
    INK(1, "640*384"),

    /**
     * 桌牌分辨率800*480
     */
    TABLE_PLATE1(2, "800*480"),

    /**
     * 桌牌分辨率1024*600
     */
    TABLE_PLATE2(3, "1024*600"),

    /**
     * 桌牌分辨率1280*800
     */
    TABLE_PLATE3(4, "1280*800"),

    /**
     * 1080p分辨率
     */
    STANDARD(5, "1920*1080"),

    /**
     * 1080*1920
     */
    Por_Trait(6, "1080*1920"),

    /**
     * WiFi墨水屏640*384分辨率
     */
    WIFI_INK640x384(13, "640*384"),

    /**
     * WiFi墨水屏800*480分辨率
     */
    WIFI_INK800x480(14, "800*480");

    private int value;

    private String dpi;
}
