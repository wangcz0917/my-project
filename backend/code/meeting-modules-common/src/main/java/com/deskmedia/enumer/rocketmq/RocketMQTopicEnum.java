package com.deskmedia.enumer.rocketmq;

import java.util.Arrays;
import java.util.List;

/**
 * rocketmq所有主题枚举
 * @author chenjc
 * @date 2024-09-11 10:13
 */
public enum RocketMQTopicEnum {

    test("测试主题", Arrays.asList(RocketMQTagEnum.test_tag1, RocketMQTagEnum.test_tag2)),
    asrVoice("语音识别主题", Arrays.asList()),

    ;
    
    /**
     * 主题描述
     */
    String describe;

    /**
     * 主题中包含的tag列表
     */
    List<RocketMQTagEnum> tags;

    RocketMQTopicEnum( String describe, List<RocketMQTagEnum> tags) {
        this.describe = describe;
        this.tags = tags;
    }

}
