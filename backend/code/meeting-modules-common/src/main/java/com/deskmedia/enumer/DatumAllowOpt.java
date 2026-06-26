package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 会议资料允许操作枚举
 *
 * @Author:chenjiacheng
 * @Date:2019年4月23日 17点47分
 */
public enum DatumAllowOpt implements BaseEnum<String, Integer> {

    view(1,"查看"),
    download(2,"下载"),
    modify(4,"修改"),
    delete(8,"删除"),
    all(255,"全操作");

    Integer value;
    String name;

    DatumAllowOpt(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public DatumAllowOpt setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public DatumAllowOpt setName(String name) {
        this.name = name;
        return this;
    }

    public static boolean contain(Integer val, DatumAllowOpt datumAllowOpt){
        return (val & datumAllowOpt.value) == datumAllowOpt.value;
    }
}
