package cn.hzdeskmedia.redis;

/**
 * Created on 2022/3/31.
 * Redis发送频道消息的类型枚举
 *
 * @author 杨敖迪
 */
public enum MessageTypeEnum {
    /**
     * 频道消息的类型为命令
     */
    Command(1, "命令"),
    /**
     * 频道消息的类型为移除
     */
    Remove(2, "移除"),
    ;

    Integer value;
    String name;

    MessageTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * 根据枚举值获取枚举对应的名称
     *
     * @param value
     * @return
     */
    public static String getNameByCode(Integer value) {
        for (MessageTypeEnum e : values()) {
            if (e.getValue().equals(value)) {
                return e.getName();
            }
        }
        return null;
    }

    /**
     * 根据枚举名称获取枚举对应的值
     *
     * @param name
     * @return
     */
    public static Integer getValueByCode(String name) {
        for (MessageTypeEnum e : values()) {
            if (e.getName().equals(name)) {
                return e.getValue();
            }
        }
        return null;
    }

}
