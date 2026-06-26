package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 中断升降命令
 * @author chenjc
 * @date 4/9/2024 13:58
 */
public enum NodeRiseFallCommand implements BaseEnum<String, String> {

    STANDARD_RISE_FALL_COMMAND("standardRiseFallCommand", "标准款升降命令"),
    ALUMINUM_RISE_FALL_COMMAND("aluminumRiseFallCommand", "全铝款升降命令"),
    SCREEN_AND_MIKE_RISE_FALL_COMMAND("screenAndMikeRiseFallCommand", "升降屏和麦秆共用一个切换版升降命令"),


    ;

    String value;
    String name;

    NodeRiseFallCommand(String value, String name) {
        this.value = value;
        this.name = name;
    }


    @Override
    public String getValue() {
        return value;
    }

    @Override
    public NodeRiseFallCommand setValue(String value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NodeRiseFallCommand setName(String name) {
        this.name = name;
        return this;
    }
}
