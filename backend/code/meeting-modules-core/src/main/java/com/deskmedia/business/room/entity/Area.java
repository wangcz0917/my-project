package com.deskmedia.business.room.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@ApiModel(value="区域<Area>")
@Data
@FieldNameConstants
@TableName("tbl_area")
public class Area extends BaseTenantEntity {

    /**
     * 顶级楼层区域id
     */
    public static final String TOP_AREA_PARENT_ID = "00000000000000000000000000000000";

    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;

    /**
     * 父级楼层id
     */
    @TableField("area_parent_id")
    private String areaParentId;

    /**
     * 路径，当前目录到顶级目录id，多个用斜杠间隔
     */
    @TableField("area_path")
    private String areaPath;

    /**
     * 楼层名称
     */
    @TableField("area_name")
    @ApiModelProperty(value="区域名称",required = true)
    private String areaName;


    /**
     * 楼层类型
     */
    @TableField("area_type")
    @ApiModelProperty(value = "区域类型")
    private Integer areaType;

    /**
     * 楼层描述
     */
    @TableField("area_description")
    @ApiModelProperty(value = "区域描述")
    private String areaDescription;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;


    /**
     * 子节点数量
     * @author chenjc
     * @date 2024-10-09 15:33
     */
    @TableField(exist = false)
    private Integer childTotal;
}
