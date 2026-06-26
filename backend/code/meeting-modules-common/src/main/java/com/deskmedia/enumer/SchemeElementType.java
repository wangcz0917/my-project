package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * Created with IntelliJ IDEA.
 * Description: 方案元素类型
 * @Author:chenjiacheng
 * @Date:2018/11/27 13:44
 */
public enum SchemeElementType implements BaseEnum<String, Integer> {

    defaulted(0,"默认"),
    userName(1,"名称"),
    department(2,"单位"),
    position(4,"职位");

    Integer value;
    String name;

    SchemeElementType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public SchemeElementType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public SchemeElementType setName(String name) {
        this.name = name;
        return this;
    }

    public static String getSchemeElementType(Integer key) {
        String str = "";

        switch (key) {
            case 0:
                str = SchemeElementType.defaulted.getName();
                break;
            case 1:
                str = SchemeElementType.userName.getName();
                break;
            case 2:
                str = SchemeElementType.department.getName();
                break;
            case 4:
                str = SchemeElementType.position.getName();
                break;
        }

        return str;
    }

}
