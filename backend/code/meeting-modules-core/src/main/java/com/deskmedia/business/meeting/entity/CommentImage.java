package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


/**
 * Created on 2020/7/6.
 *
 * @author 叶振东
 */
@EqualsAndHashCode(callSuper = true)
@TableName("tbl_comment_image")
@Data
@FieldNameConstants
@Accessors(chain = true)
public class CommentImage extends BaseEntity implements DatabaseAfterTransactionEvent.Mark{

    @TableField("meeting_datum_id")
    private String meetingDatumId;

    @TableField("meeting_id")
    private String meetingId;

    @TableField("topic_id")
    private String topicId;

    @TableField("user_id")
    private String userId;

    @TableField("name")
    private String name;

    @TableField("file_path")
    private String filePath;

    @TableField("`base64`")
    private String base64;


    @TableField(exist = false)
    private String thumbnail;
}
