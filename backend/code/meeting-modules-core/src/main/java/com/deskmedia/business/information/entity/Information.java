package com.deskmedia.business.information.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;

/**
 * 信息发布表
 * @author chenjc
 * @date 2023/8/18 10:51
 */
@Data
@FieldNameConstants
@TableName("tbl_information")
public class Information extends BaseTenantEntity {

    @TableField("title")
    private String title;

    @TableField("type")
    private Integer type;

    @TableField("content")
    private String content;

    @TableField("state")
    private Integer state;

    @TableField("sort")
    private Long sort;



    @TableField(exist = false)
    private User createrUser;


    @TableField(exist = false)
    private User updaterUser;


    @TableField(exist = false)
    private List<InformationDatum> infoDatumList;

    /**
     * 需要删除的资料文件
     */
    @TableField(exist = false)
    private List<String> delInfoDatumIds;



}
