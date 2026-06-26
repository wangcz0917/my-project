package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

@Data
@FieldNameConstants
@TableName("tbl_datum")
public class Datum extends BaseEntity {

    /**
     * 外部系统key
     */
    @JSONField(name = "guid")
    @TableField("external_key")
    private String externalKey;

    /**
     * 文件标题
     */
    @TableField("title")
    @JSONField(name = "fTitle")
    private String title;

    /**
     * 文件状态：正常=1,归档=2,禁用=3,删除=4
     */
    @TableField("status")
    @JSONField(name = "fStatus")
    private Integer status;

    /**
     * 初始文件：文件相对路径
     */
    @TableField("init_path")
    private String initPath;

    /**
     * 文件相对路径
     */
    @TableField("real_path")
    private String realPath;

    /**
     * 文件格式
     */
    @TableField("file_format_id")
    private String fileFormatId;

    /**
     * 文件大小
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 文件扩展名
     */
    @TableField("file_ext")
    private String fileExt;

    /**
     * 文件描述
     */
    @TableField("memo")
    private String memo;


    /**
     * 使用方式：公共=1,私有=2,会议=4
     */
    @TableField("usages")
    @JSONField(name = "usage")
    private Integer usages;


    /**
     * pdf路径
     */
    @TableField("pdf_path")
    private String pdfPath;

    /**
     * HTML路径
     */
    @TableField("html_path")
    private String htmlPath;

    /**
     * 文件页压缩路径（padv16压缩文件解压模式使用）
     */
    @TableField("zip_path")
    private String zipPath;

    /**
     * 是否成功压缩PPT源文件
     */
    @TableField("is_success_compression")
    private Boolean isSuccessCompression;


    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展3
     */
    @TableField("ext3")
    private String ext3;




    @TableField(exist = false)
    private User createUser;

    /***
     * 对应文件格式缩略图
     */
    @TableField(exist = false)
    private String fileFormatThumb;

    /***
     * 限制操作
     */
    @TableField(exist = false)
    private Integer limitOpt;


    @TableField(exist = false)
    private FileFormat fileFormatInfo;

    /**
     * 访问的ip地址
     */
    @TableField(exist = false)
    private String uploadUrl;


    /**
     * 访问的ip地址
     */
    @TableField(exist = false)
    private String uploadFileName;

}
