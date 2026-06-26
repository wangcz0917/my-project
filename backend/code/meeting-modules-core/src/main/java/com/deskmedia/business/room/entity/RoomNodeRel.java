package com.deskmedia.business.room.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.system.entity.SerialPortConfig;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_room_node_rel")
public class RoomNodeRel extends BaseEntity {


    /**
     * 会议室编号
     */
    @TableField("room_no")
    private String roomNo;

    /**
     * 终端ID号
     */
    @TableField("node_id")
    private String nodeId;


    /**
     * 启用状态
     */
    @TableField("is_enable")
    private Boolean isEnable;


    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 前屏模板id
     */
    @TableField("layout_template_id")
    @JSONField(name = "layoutTempID")
    private String layoutTemplateId;



    /**
     * 关联的会议室终端id
     */
    @TableField("related_room_node_id")
    private String relatedRoomNodeId;




    /***
     * 终端信息
     */
    @TableField(exist = false)
    private Node node;

    /**
     * 领用信息
     */
    @TableField(exist = false)
    private BorrowReturnRegister borrowReturnRegister;

    /***
     * TCP配置
     */
    @TableField(exist = false)
    private TcpConfig tcpConfig;

    /***
     * 串口配置
     */
    @TableField(exist = false)
    private SerialPortConfig serialPortConfig;

    /***
     * websocket配置
     */
    @TableField(exist = false)
    private WebSocketConfig webSocketConfig;

    /**
     * 当前会议室终端关联的会议室终端信息
     */
    @TableField(exist = false)
    private RoomNodeRel roomNodeRel;

    /**
     * 当前会议室终端关联的会议室信息
     */
    @TableField(exist = false)
    private Boardroom boardroom;

}
