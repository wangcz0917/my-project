package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.Arrays;
import java.util.Set;

@Data
public class NodeControlRequest extends BaseRequest{

    @RequestField(describe = "会议室编号")
    private Set<String> roomNos;

    /**
     * 终端编号列表，为空表示指定会议室下的所有终端
     */
    @RequestField(describe = "终端编号列表")
    private Set<String> nodeIds;

    /**
     * 动作枚举
     * @see Action
     *
     */
    @RequestField(describe = "动作枚举")
    private String action;

    public enum Action{
        rise, decline, stop, power_on, power_off
    }

    public static Action getAction(String val){
        return Arrays.stream(Action.values()).filter(e -> e.name().equals(val)).findFirst().orElse(null);
    }
}
