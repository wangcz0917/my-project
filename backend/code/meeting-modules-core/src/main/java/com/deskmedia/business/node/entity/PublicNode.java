package com.deskmedia.business.node.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldNameConstants;


@EqualsAndHashCode(callSuper = true)
@ApiModel(value="普通设备<PublicNode>")
@Data
@FieldNameConstants
@TableName("tbl_public_node")
public class PublicNode extends BaseEntity {

    /**
     * 照片
     */
    @ApiModelProperty(value = "照片地址")
    @TableField("img")
    private String img;

    /**
     * 缩略图
     */
    @ApiModelProperty(value = "缩略图")
    @TableField("small_img")
    private String smallImg;

    /**
     * 终端名称
     */
    @ApiModelProperty(value = "终端名称")
    @TableField("node_name")
    private String nodeName;

    /**
     * 排序
     */
    @ApiModelProperty(value = "排序")
    @TableField("sort")
    private Integer sort;

    /**
     * 访问的ip地址
     */
    @TableField(exist = false)
    private String uploadUrl;
}
