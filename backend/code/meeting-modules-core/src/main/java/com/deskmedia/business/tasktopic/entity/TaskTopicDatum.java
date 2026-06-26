package com.deskmedia.business.tasktopic.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


/**
 * @Description 任务议题资料对象
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Data
@FieldNameConstants
@TableName("tbl_task_topic_datum")
public class TaskTopicDatum extends BaseEntity {


    /**
     * 任务议题资料名称
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 任务议题资料对应的任务议题id
     */
    @TableField("task_topic_id")
    private String taskTopicId;

    /**
     * 任务议题资料状态
     */
    @TableField("status")
    private Integer status;

    /**
     * 任务议题资料初始路径
     */
    @TableField("file_init_path")
    private String fileInitPath;

    /**
     * 任务议题资料真实路径
     */
    @TableField("file_real_path")
    private String fileRealPath;

    /**
     * 任务议题资料文件的格式
     */
    @TableField("file_format")
    private String fileFormat;

    /**
     * 任务议题资料大小
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 任务议题资料后缀
     */
    @TableField("file_ext")
    private String fileExt;

    /**
     * 任务议题资料备注
     */
    @TableField("file_memo")
    private String fileMemo;

    /**
     * 任务议题资料用法
     */
    @JSONField(name = "fileiUsage")
    @TableField("file_usage")
    private Integer fileUsage;

    /**
     * 操作的用户id
     */
    @TableField("fill_user_id")
    private String fillUserId;

    /**
     * 扩展字段1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展字段2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展字段3
     */
    @TableField("ext3")
    private String ext3;

    /**
     * 文件是否携带密码
     */
    @TableField("has_password")
    private Boolean hasPassword;


    public TaskTopicDatum(String taskTopicId) {
        this.taskTopicId = taskTopicId;
    }

    public TaskTopicDatum() {

    }

}
