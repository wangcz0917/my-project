package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 文件格式操作限制
 * @Auther: huangqiang
 * @Date: 2018/12/14 11:09
 * @Description:
 */
public enum FileFormatLimitOpt implements BaseEnum<String, Integer> {

    /**
     * 上传
     */
    UPLOAD(1, "上传"),

    /**
     * 下载
     */
    DOWNLOAD(2, "下载"),

    /**
     * 预览
     */
    PREVIEW(4, "预览"),

    /**
     * 切图
     */
    CUT_PHOTO(8, "切图"),

    /**
     * 批注
     */
    POSTIL(16, "批注");

    private Integer value;

    private String name;

    FileFormatLimitOpt(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public FileFormatLimitOpt setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public FileFormatLimitOpt setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 判断是否有指定操作限制 返回true表示有
     * @Author:chenjiacheng
     * @Date:2018/12/21 16:36
     */
    public static boolean valitaOpt(int limitOpt, int opt){
        return (limitOpt & opt) == opt;
    }
}
