package com.deskmedia.business.screenlayout.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.system.entity.SystemFont;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_layout_template_detail")
public class LayoutTemplateDetail extends BaseEntity {

    /**
     * 布局模板
     */
    @TableField("template_id")
    @JSONField(name = "tempId")
    private String templateId;


    /**
     * 系统文本字体id
     */
    @TableField("system_font_id")
    private String systemFontId;

    /**
     * 元素类型：会议名=1,参会人员=2,人员职务=3,人员单位=4,签到按钮=5,自定义=6
     */
    @TableField("element_type")
    private Integer elementType;

    /**
     * 元素起点：存储方式:(12,36)
     */
    @JSONField(name = "eleStartPoint")
    @TableField("element_start_point")
    private String elementStartPoint;

    /**
     * 元素宽
     */
    @JSONField(name = "eleWidth")
    @TableField("element_width")
    private Double elementWidth;

    /**
     * 元素高
     */
    @JSONField(name = "eleHeight")
    @TableField("element_height")
    private Double elementHeight;

    /**
     * 文本大小
     */
    @TableField("text_size")
    private Double textSize;

    /**
     * 文本颜色
     */
    @TableField("text_color")
    private String textColor;

    /**
     * 水平对齐方式：左对齐=1,居中=2,右对齐=3
     */
    @TableField("horizontal_align")
    private Integer horizontalAlign;

    /**
     * 垂直对齐方式：上对齐=1,居中=2,下对齐=3
     */
    @TableField("vertical_align")
    private Integer verticalAlign;


    /**
     * 模板方案
     */
    @TableField("scheme_id")
    private String schemeId;

    /**
     * 默认值
     */
    @TableField("element_default_value")
    @JSONField(name = "eleDefaultValue")
    private String elementDefaultValue;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 换行
     */
    @TableField("word_wrap")
    private Integer wordWrap;

    /**
     * 字间距
     */
    @TableField("word_space")
    private Double wordSpace;

    /**
     * 行间距
     */
    @TableField("row_pitch")
    private Double rowPitch;

    /**
     * 竖屏元素内容
     */
    @TableField("text_content")
    private String textContent;


    /**
     * 字体信息
     */
    @TableField(exist = false)
    private SystemFont systemFont;


}
