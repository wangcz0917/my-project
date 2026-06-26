package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_white_board_record")
public class WhiteboardRecord extends BaseEntity implements DatabaseAfterTransactionEvent.Mark{


    /**
     * 生成批注图片后缀
     */
    public static String COMMENT_IMAGE_SUFFIX = "jpg";

    /**
     * 会议编号
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 议题id
     */
    @TableField("topic_id")
    private String topicId;

    /**
     * 用户编号
     */
    @TableField("user_id")
    private String userId;

    /**
     * 电子白板名称
     */
    @TableField("name")
    private String name;



    /**
     * 批注信息
     */
    @TableField("draw_data")
    private String drawData;

    /**
     * 文件路径（暂未用到）
     */
    @TableField("file_path")
    private String filePath;



}
