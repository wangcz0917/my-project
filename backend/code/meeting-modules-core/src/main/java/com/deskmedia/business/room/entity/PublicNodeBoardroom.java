package com.deskmedia.business.room.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldNameConstants;


@EqualsAndHashCode(callSuper = true)
@ApiModel(value="普通设备和会议室关联表<PublicNodeBoardroom>")
@Data
@FieldNameConstants
@TableName("tbl_public_node_boardroom")
public class PublicNodeBoardroom extends BaseEntity {

    /**
     * 会议室id
     */
    @TableField("boardroom_id")
    @ApiModelProperty(value = "会议室id")
    private String boardroomId;

    /**
     * 普通设备id
     */
    @TableField("public_node_id")
    @ApiModelProperty(value = "基础设备id")
    private String publicNodeId;


}
