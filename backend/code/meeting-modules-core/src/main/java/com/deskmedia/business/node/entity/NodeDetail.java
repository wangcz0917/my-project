package com.deskmedia.business.node.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.enumer.NodeTypeEnum;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Arrays;
import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_node_detail")
public class NodeDetail extends BaseEntity {

    /**
     * 拥有升降关联的终端类型
     */
    public static List<Integer> haveElevatorNodeTypes = Arrays.asList(NodeTypeEnum.elevator.getValue(), NodeTypeEnum.bigScreen.getValue());


    /**
     * 终端id
     */
    @JSONField(name = "eid")
    @TableField("node_id")
    private String nodeId;


    /**
     * VGA端口入
     */
    @TableField("vga_port")
    private Integer vgaPort;

    /**
     * VGA端口出
     */
    @TableField("vga_port2")
    private Integer vgaPort2;


    /**
     * 流媒体
     */
    @TableField("live")
    private String live;

    /**
     * 信号类型：流媒体=1,矩阵=2,流媒体和矩阵=3
     */
    @TableField("signal_type")
    private Integer signalType;

    /**
     * 桌牌端口
     */
    @TableField("node_port")
    private Integer nodePort;

    /**
     * 墨水屏频道
     */
    @TableField("channel")
    private Integer channel;


}
