package com.deskmedia.business.system.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;
import java.awt.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_system_font")
public class SystemFont extends BaseEntity {


    public static final String DEFAULT_SYSTEM_FONT_NAME = "黑体";

    /**
     * 字体缓存，避免生成前屏图片时重复创建字体，key：无纸化字体id
     * @author chenjc
     * @date 2024-09-26 15:42
     */
    public static final Map<String, Font> FONT_CACHE_MAP = new ConcurrentHashMap<>();

    /**
     * 字体名称
     */
    @TableField("font_name")
    private String fontName;

    /**
     * 字体族名称（字体时实际使用的名称，一般为英文）
     */
    @TableField("font_family_name")
    private String fontFamilyName;


    /**
     * 字体存储路径
     */
    @TableField("font_path")
    private String fontPath;


}
