package com.deskmedia.business.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_file_format")
public class FileFormat extends BaseEntity {

    /**
     * 格式名称
     */
    @TableField("name")
    private String name;

    /**
     * 扩展名
     */
    @TableField("extension")
    private String extension;

    /**
     * 大图标
     */
    @TableField("big_icon")
    private String bigIcon;

    /**
     * 小图标
     */
    @TableField("small_icon")
    private String smallIcon;

    /**
     * 状态：未使用=0,正常=1,禁用=2
     */
    @TableField("status")
    private Integer status;

    /**
     * 格式类型：办公文件=1,视频文件=2,音频文件=3,图片文件=4,其他文件=5
     */
    @TableField("`model`")
    private Integer model;

    /**
     * 限制大小
     */
    @TableField("max_size")
    private Long maxSize;


    /**
     * 限制操作：上传=1,下载=2,预览=4,切图=8,批注=16
     *
     * @see com.deskmedia.enumer.FileFormatLimitOpt
     */
    @TableField("limit_operate")
    private Integer limitOperate;

    /**
     * 文件处理方式
     *
     * @see com.deskmedia.enumer.FileProcessMethodEnum
     */
    @TableField("process_method")
    private Integer processMethod;

    /**
     * pdf转换方式
     */
    @TableField("pdf_convert_type")
    private Integer pdfConvertType;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;


    /**
     * 原生查看方式
     *
     * @see com.deskmedia.enumer.SourceViewMethodEnum
     */
    @TableField("source_view_method")
    private Integer sourceViewMethod;

    /**
     * 翻页方式
     *
     * @see com.deskmedia.enumer.PageTurnMethodEnum
     */
    @TableField("page_turn_method")
    private Integer pageTurnMethod;

    /**
     * 演示模式
     *
     * @see com.deskmedia.enumer.DemonstrateModeEnum
     */
    @TableField("demonstrate_mode")
    private Integer demonstrateMode;


    /**
     * 临时变量图片删除状态  0:代表未删除,1:代表删除
     */
    @TableField(exist = false)
    private String fileStatus;


    @TableField(exist = false)
    private String maxSizeStr;

    /**
     * 访问的ip地址
     */
    @TableField(exist = false)
    private String uploadUrl;

}
