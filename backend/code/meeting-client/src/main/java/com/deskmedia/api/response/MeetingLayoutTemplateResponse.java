package com.deskmedia.api.response;

import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateScheme;
import com.deskmedia.business.system.entity.SystemFont;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Data
public class MeetingLayoutTemplateResponse extends BaseResponse{

    /**
     * 布局模板名称
     */
    private String templateName;

    /**
     * 布局模板类型
     */
    private Integer templateType;

    /**
     * 布局模板背景图
     */
    private String templateImg;

    /**
     * 布局方案列表
     */
    private List<Schema> schemaList;


    /**
     * 布局方案
     */
    @Data
    public static class Schema{

        /**
         * 方案名
         */
        private String schemaName;


        /**
         * 方案元素类名
         */
        private Integer elementType;


        /**
         * 方案名
         */
        private Integer elementNum;

        /**
         * 方案名
         */
        private Integer sort;

        /**
         * 方案名
         */
        private Boolean isDefault;
        
        /**
         * 布局方案详细列表
         */
        private List<SchemaDetail> schemaDetailList; 

    }


    /**
     * 布局方案详细
     */
    @Data
    public static class SchemaDetail{



        /**
         * 方案元素类名
         */
        private Integer elementType;


        /**
         * 方案元素位置
         */
        private String elementPoint;

        /**
         * 方案元素宽度
         */
        private Double elementWidth;

        /**
         * 方案元素高度
         */
        private Double elementHeight;

        /**
         * 方案元素字体大小
         */
        private Double elementTextSize;


        /**
         * 方案元素字体颜色
         */
        private String elementTextColor;


        /**
         * 水平对齐方式
         */
        private Integer elementHorizontalAlign;

        /**
         * 垂直对齐方式
         */
        private Integer elementVerticalAlign;

        /**
         * 字体族名称
         */
        private String fontFamilyName;
    }

    public static Schema entityTo(LayoutTemplateScheme layoutTemplateScheme){
        Schema schema = new Schema();
        schema.setSchemaName(layoutTemplateScheme.getName());
        schema.setElementType(layoutTemplateScheme.getElementType());
        schema.setElementNum(layoutTemplateScheme.getElementNum());
        //防止排序时报空
        schema.setSort(Optional.ofNullable(layoutTemplateScheme.getSort()).orElse(0));
        schema.setIsDefault(layoutTemplateScheme.getIsDefault() != null && !layoutTemplateScheme.getIsDefault().equals(0));
        schema.setSchemaDetailList(layoutTemplateScheme.getLayoutTemplateDetails().stream().map(MeetingLayoutTemplateResponse::entityTo).collect(Collectors.toList()));
        return schema;
    }

    public static SchemaDetail entityTo(LayoutTemplateDetail layoutTemplateDetail){
        SchemaDetail schemaDetail = new SchemaDetail();
        schemaDetail.setElementType(layoutTemplateDetail.getElementType());
        schemaDetail.setElementWidth(layoutTemplateDetail.getElementWidth());
        schemaDetail.setElementHeight(layoutTemplateDetail.getElementHeight());
        schemaDetail.setElementPoint(layoutTemplateDetail.getElementStartPoint());
        schemaDetail.setElementTextSize(layoutTemplateDetail.getTextSize());
        schemaDetail.setElementTextColor(layoutTemplateDetail.getTextColor());
        schemaDetail.setElementHorizontalAlign(layoutTemplateDetail.getHorizontalAlign());
        schemaDetail.setElementVerticalAlign(layoutTemplateDetail.getVerticalAlign());
        schemaDetail.setFontFamilyName(Optional.ofNullable(layoutTemplateDetail.getSystemFont()).map(SystemFont::getFontFamilyName).orElse(null));
        return schemaDetail;
    }

}
