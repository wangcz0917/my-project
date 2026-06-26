package com.deskmedia.business.meeting.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.io.File;
import java.util.List;

@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_meeting_datum_catalogue")
public class MeetingDatumCatalogue extends BaseEntity{

    /**
     * 会议议题内最顶级目录id
     */
    public static final String LEVEL_PARENT_ID = "00000000000000000000000000000000";

    /**
     * 会议
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 议题id
     */
    @TableField("topic_id")
    private String topicId;

    /**
     * 父标题ID
     */
    @TableField("parent_id")
    private String parentId;

    /**
     * 目录标题
     */
    @TableField("title")
    private String title;

    /**
     * 路径，当前目录到顶级目录id，多个用斜杠间隔
     */
    @TableField("path")
    private String path;

    /**
     * 排序序号
     */
    @TableField("sort")
    private Integer sort;
    
    /**
     *
     * @param null
     * @return 
     * @author chenjc
     * @date 7/9/2024 09:07
     */
    @TableField(exist = false)
    List<File> childFileList;

    /**
     * 原id，复制资料目录时使用
     */
    @TableField(exist = false)
    String oldId;
}
