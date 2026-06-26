package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_datum_comment_data")
public class DatumCommentData extends BaseEntity implements DatabaseAfterTransactionEvent.Mark{

    /**
     * 批注图片缩放比（96/72）
     */
    public static final double COMMENT_IMAGE_ZOOM_IN = 1.33333;

    /**
     * 资料ID
     */
    @JSONField(name = "datumId")
    @TableField("meeting_datum_id")
    private String meetingDatumId;

    /**
     * 资料页
     */
    @TableField("datum_page_id")
    private String datumPageId;

    /**
     * 记录名称
     */
    @TableField("record_name")
    private String recordName;

    /**
     * 绘制数据
     */
    @TableField("draw_data")
    @JSONField(name = "drawData")
    private String drawData;

    /**
     * 导出图片
     */
    @TableField("export_image")
    private String exportImage;

    /**
     * 旋转角度
     */
    @TableField("rotate")
    private Integer rotate;

    /**
     * 批注页码
     */
    @TableField(exist = false)
    private Integer pageNum;

    /**
     * 批注文件名
     */
    @TableField(exist = false)
    private String datumTitle;

    /**
     * 获取存储批注图片文件夹
     * @param initPath
     * @return java.lang.String
     * @author chenjc
     * @date 4/7/2024 09:44
     */
    public static String datumCommentImageFolderPath(String initPath) {
        return initPath.substring(0, initPath.lastIndexOf("/")) + "/" + ConstKit.SLICING_IMA_FOLDER + "/" + ConstKit.USER_COMMENT_IMA_FOLDER + "/";
    }

    /**
     * 获取存储用户批注图片文件夹
     * @param initPath
     * @param userId
     * @return java.lang.String
     * @author chenjc
     * @date 4/7/2024 09:44
     */
    public static String userDatumCommentImageFolderPath(String initPath, String userId) {
        return datumCommentImageFolderPath(initPath) + "/" + userId;
    }

}
