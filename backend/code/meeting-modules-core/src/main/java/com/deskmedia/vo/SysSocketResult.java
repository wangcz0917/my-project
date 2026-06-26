package com.deskmedia.vo;

import com.deskmedia.enumer.ReturnSocketTypeEnum;
import lombok.Data;

/**
 * websocket返回类
 *
 * @author: zhangs
 * @date: 2019/4/17 14:40
 */
@Data
public class SysSocketResult<T> {
    /**
     * 消息标题类型
     * */
    ReturnSocketTypeEnum type;
    /**
     * 状态编码
     */
    Integer code;
    /**
     * mac地址
     */
    String nodeMac;

    /**
     * 设备id
     */
    Integer nodeId;
    /**
     * 消息类型
     */
    int infoType;
    /**
     * 发送内容
     * */
    T data;
    /**
     * 是否显示
     * */
    int isShow;
    /**
     * 发送时刻 MM:ss
     * */
    String sendTime;

    public SysSocketResult() {
    }

    public SysSocketResult(ReturnSocketTypeEnum type, int isShow){
        this.type=type;
        this.isShow=isShow;
    }
    public SysSocketResult(ReturnSocketTypeEnum type, int infoType, T data, int isShow, String sendTime) {
        this.type=type;
        this.infoType=infoType;
        this.data=data;
        this.isShow=isShow;
        this.sendTime=sendTime;
    }

    public SysSocketResult(Integer code, ReturnSocketTypeEnum type, T data){
        this.type = type;
        this.code = code;
        this.data = data;
    }

    public SysSocketResult(Integer code, ReturnSocketTypeEnum type, T data, String mac){
        this.type = type;
        this.code = code;
        this.data = data;
        this.nodeMac = mac;
    }
}
