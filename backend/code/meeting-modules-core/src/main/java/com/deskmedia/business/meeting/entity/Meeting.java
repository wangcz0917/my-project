package com.deskmedia.business.meeting.entity;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.annotation.Note;
import com.deskmedia.base.BaseTenantEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.navigation.entity.Navigation;
import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.exception.ParamValidationException;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import com.deskmedia.enumer.MeetingStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.StringUtils;
import org.apache.soap.Constants;
import org.apache.soap.Fault;
import org.apache.soap.SOAPException;
import org.apache.soap.rpc.Call;
import org.apache.soap.rpc.Parameter;
import org.apache.soap.rpc.Response;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;
import java.util.regex.Pattern;


@Data
@FieldNameConstants
@TableName("tbl_meeting")
public class Meeting extends BaseTenantEntity implements DatabaseAfterTransactionEvent.Mark {

    /**
     * 表示会议被占用的状态集合 当某个时间段存在以下状态的会议时，表示这个时间段不能创建新的会议
     */
    public static final List<Integer> MEETING_OCCUPIED_STATUSES = new ArrayList<>();

    /**
     * 表示会议处于不能开始的状态
     */
    public static final List<Integer> MEETING_UNABLE_OPEN_STATUSES = new ArrayList<>();

    static {

        MEETING_OCCUPIED_STATUSES.add(MeetingStatus.progress.getValue());
        MEETING_OCCUPIED_STATUSES.add(MeetingStatus.prepare.getValue());
        MEETING_OCCUPIED_STATUSES.add(MeetingStatus.notStarted.getValue());
        MEETING_OCCUPIED_STATUSES.add(MeetingStatus.SHZ.getValue());

        MEETING_UNABLE_OPEN_STATUSES.add(MeetingStatus.disable.getValue());
        MEETING_UNABLE_OPEN_STATUSES.add(MeetingStatus.enabled.getValue());
        MEETING_UNABLE_OPEN_STATUSES.add(MeetingStatus.SHZ.getValue());
        MEETING_UNABLE_OPEN_STATUSES.add(MeetingStatus.SHJJ.getValue());

    }

    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;

    /**
     * 会议模板
     */
    @TableField("meeting_template_id")
    @JSONField(name = "meetingTempId")
    private String meetingTemplateId;


    /**
     * 会议向导
     */
    @TableField("navigation_id")
    private String navigationId;

    /**
     * 会议名称
     */
    @TableField("meeting_name")
    @Note("会议名称")
    private String meetingName;

    /**
     * 会议安排
     */
    @TableField("meeting_schedule")
    private String meetingSchedule;

    /**
     * 开会时间
     */
    @TableField("open_time")
    @Note("开会时间")
    private Date openTime;

    /**
     * 闭会时间
     */
    @TableField("close_time")
    @Note("闭会时间")
    private Date closeTime;

    /**
     * 实际开始时间
     */
    @TableField("real_open_time")
    private Date realOpenTime;

    /**
     * 实际闭会时间
     */
    @TableField("real_close_time")
    private Date realCloseTime;

    /**
     * 会议介绍
     */
    @TableField("introduction")
    @Note("会议介绍")
    private String introduction;


    /**
     * 会议状态0：未开始（审核通过）、1：进行中、2：已结束、3：已取消、4：禁用、5：预开始、8：未启用、9：审核中、10：审核拒绝
     */
    @JSONField(name = "mStatus")
    @TableField("status")
    private Integer status;


    /**
     * 会议类型：普通会议=1,模板会议=2
     */
    @JSONField(name = "mType")
    @TableField("type")
    private Integer type;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 参会密码
     */
    @TableField("meeting_password")
    @Note("参会密码")
    private String meetingPassword;

    /**
     * 会议密级
     *
     * @see
     */
    @TableField("encrypt_level")
    @Note("会议密级")
    private Integer encryptLevel;

    /**
     * 提醒类型(多选)：1=短信,2=邮件,4=电话,8=微信
     */
    @TableField("remind_type")
    private Integer remindType;


    /**
     * 发起人
     */
    @TableField("originator")
    private String originator;


    /**
     * 参会人员，手动输入的人员数据
     */
    @TableField("participants")
    @Note("参会人员")
    private String participants;


    /**
     * 拓展字段
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 拓展字段
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 拓展字段
     */
    @TableField("ext3")
    private String ext3;


    @TableField(exist = false)
    private String statusName;


    @TableField(exist = false)
    private String boardroomId;

    /***
     * 多个会议室名用逗号隔开
     */
    @TableField(exist = false)
    private String roomNames;

    /***
     * 会议室名
     */
    @TableField(exist = false)
    private String roomName;


    @TableField(exist = false)
    private Navigation navigation;


    @TableField(exist = false)
    private Long userId;


    @TableField(exist = false)
    private String userIds;

    @TableField(exist = false)
    private String deptIds;

    @TableField(exist = false)
    private String roleIds;
    /**
     * 周几
     */
    @ApiModelProperty(value = "周几")
    @TableField(exist = false)
    private String week;

    /***
     * 会议下的参会人数
     */
    @TableField(exist = false)
    private Integer meetingNum;


    @TableField(exist = false)
    private List<TopicUser> topicUserList = new ArrayList<>();

    @TableField(exist = false)
    private List<MeetingTopic> meetingTopicList = new ArrayList<>();

    @TableField(exist = false)
    private List<Vote> voteList = new ArrayList<>();

    @TableField(exist = false)
    private List<Notice> noticeList = new ArrayList<>();

    /***
     * 发起人用户信息
     */
    @TableField(exist = false)
    private String originatorName;

    /***
     * 发起人用户信息
     */
    @TableField(exist = false)
    private String creatorName;


    /***
     * 会议所在会议室信息
     */
    @TableField(exist = false)
    private Boardroom boardroom;

    //通知接收人
    @TableField(exist = false)
    private Set<User> noticeReceiveUsers = new HashSet<>();


    @ApiModelProperty(value = "文件列表")
    @TableField(exist = false)
    private List<Datum> datumList;


    @ApiModelProperty(value = "人员排座")
    @TableField(exist = false)
    private List<RoomNodeLayout> meetingLayoutList;

    @ApiModelProperty(value = "审核人员")
    @TableField(exist = false)
    private String auditInfo;


    /**
     * 下一个会议主题
     */
    @ApiModelProperty(value = "下一个会议主题")
    @TableField(exist = false)
    private String nextMeetingName;


    /**
     * 会议开始时间格式化
     */
    @ApiModelProperty(value = "会议开始时间格式化")
    @TableField(exist = false)
    private String start;

    /**
     * 会议结束时间格式化
     */
    @ApiModelProperty(value = "会议结束时间格式化")
    @TableField(exist = false)
    private String end;


    @ApiModelProperty(value = "会议名称")
    @TableField(exist = false)
    private String title;

    /**
     * 会议室下的设备集合数据
     */
    @TableField(exist = false)
    private List<PublicNode> publicNodes = new ArrayList<>();

    /**
     * 会议下参会人员的名称集合字符串
     */
    @TableField(exist = false)
    private String userNameStr;

    /***
     * 会议创建者的部门名称
     */
    @TableField(exist = false)
    private String deptName;

    /***
     * 会议详细信息
     */
    @TableField(exist = false)
    private MeetingDetail meetingDetail;

    @TableField(exist = false)
    private List<String> hostNameList;

    /**
     * 会议打包状态
     */
    @TableField(exist = false)
    private Integer meetingPackageStatus;

    public static String getService(String user) {
        URL url = null;
        try {
            url = new URL(
                    "http://192.168.0.100:8080/ca3/services/caSynrochnized");
        } catch (MalformedURLException mue) {
            return mue.getMessage();
        }
        // This is the main SOAP object
        Call soapCall = new Call();
        // Use SOAP encoding
        soapCall.setEncodingStyleURI(Constants.NS_URI_SOAP_ENC);
        // This is the remote object we're asking for the price
        soapCall.setTargetObjectURI("urn:xmethods-caSynrochnized");
        // This is the name of the method on the above object
        soapCall.setMethodName("getUser");
        // We need to send the ISBN number as an input parameter to the method
        Vector soapParams = new Vector();

        // name, type, value, encoding style
        Parameter isbnParam = new Parameter("userName", String.class, user,
                null);
        soapParams.addElement(isbnParam);
        soapCall.setParams(soapParams);
        try {
            // Invoke the remote method on the object
            Response soapResponse = soapCall.invoke(url, "");
            // Check to see if there is an error, return "N/A"
            if (soapResponse.generatedFault()) {
                Fault fault = soapResponse.getFault();
                String f = fault.getFaultString();
                return f;
            } else {
                // read result
                Parameter soapResult = soapResponse.getReturnValue();
                // get a string from the result
                return soapResult.getValue().toString();
            }
        } catch (SOAPException se) {
            return se.getMessage();
        }
    }

    /**
     * 获取会议记录名称
     */
    public String getMeetingMinutesFileName() {
        return this.getMeetingName() != null ? this.getMeetingName().replaceAll("[\\\\\\\\/:*?\\\"<>|]", "") + "会议记录.doc" : "会议记录.doc";
    }


    public String getDay() {
        return DateUtil.format(openTime, ConstKit.DEFAULT_DATE_DAY_FORMAT);
    }


    public static void checkSpecialCharacter(String text) throws ParamValidationException {

        //对应会议名称的验证规则
        String htmlStr = "<(?=p|P|div|DIV|a|A|h|H|br|BR)";
        String specialStr1 = "[\"\\\\/']";
        String specialStr2 = "[“”‘\\\\/]";
        String labelString = "[\\uD83C|\\uD83D|\\uD83E][\\uDC00-\\uDFFF][\\u200D|\\uFE0F]|[\\uD83C|\\uD83D|\\uD83E][\\uDC00-\\uDFFF]|[0-9|*|#]\\uFE0F\\u20E3|[0-9|#]\\u20E3|[\\u203C-\\u3299]\\uFE0F\\u200D|[\\u203C-\\u3299]\\uFE0F|[\\u2122-\\u2B55]|\\u303D|\\u3030";
        if (Pattern.compile(htmlStr).matcher(text).find()) {
            throw new ParamValidationException("禁止包含网页的特殊字符标签！");
        } else if (Pattern.compile(specialStr1).matcher(text).find() || Pattern.compile(specialStr2).matcher(text).find()) {
            throw new ParamValidationException("禁止包含特殊字符！");
        } else if (Pattern.compile(labelString).matcher(text).find()) {
            throw new ParamValidationException("禁止输入表情符号！");
        }

    }

}

