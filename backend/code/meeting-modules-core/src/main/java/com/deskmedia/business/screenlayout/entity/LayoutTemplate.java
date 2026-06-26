package com.deskmedia.business.screenlayout.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Data
@FieldNameConstants
@TableName("tbl_layout_template")
public class LayoutTemplate extends BaseTenantEntity {

    /**
     * 消费者,单一线程， 进行处理业务逻辑
     */
    public static final ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = Executors.newSingleThreadScheduledExecutor();


    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;

    /**
     * 布局模板名称
     */
    @TableField("temp_name")
    private String tempName;

    /**
     * 布局类型：前屏布局=1,后屏布局=2,大屏布局=3
     */
    @TableField("temp_type")
    private Integer tempType;

    /**
     * 展现元素集：签到按钮=1,会议名=2,参会人名=4,参会人职位=8,参会人单位=16,自定义=32存储累加的值。
     */
    @TableField("show_element_colll")
    private Integer showElementColll;

    /**
     * 背景：后屏背景
     */
    @TableField("background_img")
    private String backgroundImg;

    /**
     * 创建类型：管理员创建=1,临时模板=2
     */
    @TableField("create_type")
    private Integer createType;

    /**
     * 是否为默认模板
     */
    @TableField("is_default")
    private Integer isDefault;

    /**
     * 是否私有
     */
    @TableField("is_secret")
    private Integer isSecret;

    @TableField(exist = false)
    private String previewImg;

    /**
     * 访问的ip地址
     */
    @TableField(exist = false)
    private String uploadUrl;


    /**
     * 模板布局方案
     */
    @TableField(exist = false)
    private List<LayoutTemplateScheme> layoutTemplateSchemeList;


}
