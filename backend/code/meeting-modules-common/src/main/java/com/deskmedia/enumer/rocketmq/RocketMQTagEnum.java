package com.deskmedia.enumer.rocketmq;

/**
 * rocketmq所有主题的标签枚举，命名格式 主题名_标签名
 * @date 2024-09-11 10:13
 */
public enum RocketMQTagEnum {

    test_tag1("测试标签1"),
    test_tag2("测试标签2"),

    ;
    String describe;

    RocketMQTagEnum(String describe) {
        this.describe = describe;
    }

}
