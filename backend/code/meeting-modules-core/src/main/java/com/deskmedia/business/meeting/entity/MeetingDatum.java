package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import com.deskmedia.enumer.DatumSaveMethodEnum;
import com.deskmedia.enumer.FileProcessStatusEnum;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;
import java.util.Map;

@Data
@FieldNameConstants
@TableName("tbl_meeting_datum")
public class MeetingDatum extends BaseEntity implements DatabaseAfterTransactionEvent.Mark{

    /**
     * 默认文件保存方式
     * @author chenjc
     * @date 2024/3/29 15:12
     */
    public static DatumSaveMethodEnum DEFAULT_DATUM_SAVE_METHOD = DatumSaveMethodEnum.COVER_ORIGIN_FILE;

    /**
     * 默认文件保存方式
     * @author chenjc
     * @date 2024/3/29 15:12
     */
    public static String PERSONAL_FILE_TITLE_SUFFIX = "个人新文件";

    /**
     * 编号
     */
    @JSONField(name = "dNo")
    @TableField("no")
    private String no;

    /**
     * 会议
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 议题
     */
    @TableField("topic_id")
    private String topicId;

    /**
     * 资料
     */
    @TableField("datum_id")
    private String datumId;

    /**
     * 会议资料目录id
     */
    @TableField("catalogue_id")
    private String catalogueId;

    /**
     * 修改源
     */
    @TableField("update_source_id")
    private String updateSourceId;

    /**
     * 验证序列号
     */
    @TableField("serial_number")
    private String serialNumber;

    /**
     * 访问限制：全部用户=1,特定用户=2,
     */
    @TableField("access_limit")
    private Integer accessLimit;

    /**
     * 处理状态
     * @see FileProcessStatusEnum
     */
    @TableField("process_status")
    private Integer processStatus;

    /**
     * 处理方式
     * @see com.deskmedia.enumer.FileProcessMethodEnum
     */
    @TableField("process_method")
    private Integer processMethod;

    /**
     * 处理结果
     * @see com.deskmedia.enumer.FileProcessMethodEnum
     */
    @TableField("process_result")
    private Integer processResult;

    /**
     * 文件总页数
     */
    @TableField("file_page_count")
    private Integer filePageCount;

    /**
     * 原生查看方式
     * @see com.deskmedia.enumer.SourceViewMethodEnum
     */
    @TableField("source_view_method")
    private Integer sourceViewMethod;

    /**
     * 翻页方式
     * @see com.deskmedia.enumer.PageTurnMethodEnum
     */
    @TableField("page_turn_method")
    private Integer pageTurnMethod;

    /**
     * 演示模式
     * @see com.deskmedia.enumer.DemonstrateModeEnum
     */
    @TableField("demonstrate_mode")
    private Integer demonstrateMode;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;



    /**
     * 资料密级
     */
    @TableField("encrypt_level")
    private Integer encryptLevel;

    /**
     * 是否有密码
     */
    @TableField("has_password")
    private Boolean hasPassword;

    /**
     * 密码
     */
    @TableField("password")
    private String password;

    /**
     * 是否是红头文件
     */
    @TableField("has_red_header_file")
    private Boolean hasRedHeaderFile;

    /**
     * 关联的任务议题文件Id
     */
    @TableField("task_topic_datum_id")
    private String taskTopicDatumId;

    /**
     * 是否是禁止客户端下载文件
     */
    @TableField("client_not_download")
    private Boolean clientNotDownLoad;


    @TableField(exist = false)
    private Datum datum;

    @TableField(exist = false)
    private MeetingDatumUserAccessLimit meetingDatumUserAccessLimit;


    @TableField(exist = false)
    private List<MeetingDatumPage> meetingDatumPageList;

    /**
     * 会议文件资料是否被修改过标识
     */
    @TableField(exist = false)
    private Boolean isBeModified;

    /**
     * 修改过的个人新文件id
     */
    @TableField(exist = false)
    private String newFileId;

    /**
     * 文件目录集合
     */
    @TableField(exist = false)
    private List<Map<String, Object>> datumCatalogueList;

    /**
     * 创建人
     */
    @TableField(exist = false)
    private User creatorUser;



}
