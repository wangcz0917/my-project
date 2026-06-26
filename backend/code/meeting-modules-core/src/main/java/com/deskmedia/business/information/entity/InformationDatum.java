package com.deskmedia.business.information.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


/**
 * 信息发布-资料表
 * @author chenjc
 * @date 2023/8/18 10:51
 */
@Data
@FieldNameConstants
@TableName("tbl_information_datum")
public class InformationDatum extends BaseEntity {

    @TableField("information_id")
    private String informationId;

    @TableField("path")
    private String path;

    /**
     * 文件访问全路径
     */
    @TableField(exist = false)
    private String url;


}
