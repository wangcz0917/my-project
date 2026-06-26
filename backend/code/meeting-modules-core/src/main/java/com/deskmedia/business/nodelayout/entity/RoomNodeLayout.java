package com.deskmedia.business.nodelayout.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.enumer.RoomNodeLayoutIconEnum;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_room_node_layout")
public class RoomNodeLayout extends BaseEntity {


    /**
     * 会议室终端id
     */
    @TableField("room_node_id")
    private String roomNodeId;


    /**
     * 布局类型
     * @see RoomNodeLayoutIconEnum#type
     */
    @TableField("layout_type")
    private String layoutType;

    /**
     * 布局样式
     * @see RoomNodeLayoutIconEnum#style
     */
    @TableField("layout_style")
    private String layoutStyle;


    /**
     * 布局位置
     */
    @TableField("layout_point")
    private String layoutPoint;



}
