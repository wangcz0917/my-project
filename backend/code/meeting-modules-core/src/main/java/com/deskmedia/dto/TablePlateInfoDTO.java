package com.deskmedia.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * 桌牌信息类
 * @author 叶振东
 * @date 2019/8/6
 */
@Data
public class TablePlateInfoDTO {
    /**
     * 墨水屏频道
     */
    private Integer channel;

    /**
     * 墨水屏编号
     */
    private String inkId;

    /**
     * 人员id
     */
    private String userId;

    /**
     * 墨水屏IP
     */
    private String ip;

    /**
     * 墨水屏端口
     */
    private Integer port;

    /**
     * 墨水屏图片url地址
     */
    private String imgUrl;

    /**
     * 终端类型
     */
    private Integer nodeType;

    /**
     * 图片数据
     */
    private JSONObject imageData;

    /**
     * 排序号
     */
    private int sort;

    /**
     * 发送命令的时间
     */
    private Long sentTime;

    /**
     * 设备ID
     */
    private String nodeId;

    /**
     * 墨水屏图片http url连接
     */
    private String httpUrl;

    /**
     * 终端mac
     */
    private String mac;


}
