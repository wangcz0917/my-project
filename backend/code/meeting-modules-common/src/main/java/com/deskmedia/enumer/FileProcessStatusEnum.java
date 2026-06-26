package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 会议资料文件切图状态
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public  enum FileProcessStatusEnum implements BaseEnum<String, Integer> {

    notcrop(0, "未切图"),
    decline(1, "不切图"),
    password(2, "携带密码"),
    password_error(3, "密码错误"),
    unknown_error(4, "存在问题"),
    croping(7, "切图中"),
    already(8, "已切图"),
    failure(9, "切图失败"),
    filedistroy(10, "文件破损");

    Integer value;
    String name;

    FileProcessStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public FileProcessStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public FileProcessStatusEnum setName(String name) {
        this.name = name;
        return this;
    }
}
