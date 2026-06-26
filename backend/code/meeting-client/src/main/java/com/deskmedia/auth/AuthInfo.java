package com.deskmedia.auth;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.enumer.*;
import lombok.Data;
import lombok.experimental.Accessors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 授权信息
 *
 * @Author:chenjiacheng
 * @Date: 2018/5/10 9:18
 */
@Data
@Accessors(chain = true)
public class AuthInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger logger = LoggerFactory.getLogger(AuthInfo.class);

    /***
     * 会议室编号
     */
    private String roomNo;

    /***
     * 会议室ID
     */
    private String roomId;

    /***
     * 终端MAC地址
     */
    private String nodeMac;

    /***
     * 终端IP地址
     */
    private String nodeIp;

    /***
     * 终端主键
     */
    private String nodeId;

    /***
     * 用户ID（当前用户）
     */
    private String userId;
    /***
     * 用户ID（当前用户）
     */
    private String nickName;

    /***
     * 会议ID（当前会议ID）
     */
    private String meetingId;

    /***
     * 议题ID（当前议题ID）
     */
    private String topicId;

    /***
     * 微信用户id
     */
    private String wechatUserId;



    /***
     * 租户id
     */
    private String tenantId;

    public AuthInfo() {
    }

    public AuthInfo(String nodeIp) {
        this.nodeIp = nodeIp;
    }

    public AuthInfo(String roomNo, String nodeMac, String nodeId) {
        this.roomNo = roomNo;
        this.nodeMac = nodeMac;
        this.nodeId = nodeId;
    }

    public AuthInfo(String roomNo, String nodeMac, String nodeId, String roomId, String roomNodeId) {
        this.roomNo = roomNo;
        this.nodeMac = nodeMac;
        this.nodeId = nodeId;
        this.roomId = roomId;
        this.nodeId = roomNodeId;
    }


    public static void main(String[] args) {

        Map<String, Class> enumMap = new HashMap<>();


        enumMap.put("meetingStatus", MeetingStatus.class);

        //议题状态（topicStatus）
        enumMap.put("topicStatus", MeetingTopicStatus.class);

        //投票状态（voteStatus）
        enumMap.put("voteStatus", VoteStatus.class);

        //投票类型（voteType）
        enumMap.put("voteType", VoteItemTypeEnum.class);

        //终端类型（nodeType）
        enumMap.put("nodeType", NodeTypeEnum.class);

        //呼叫状态（shoutStatus）
        enumMap.put("shoutStatus", ShoutStatus.class);

        //呼叫类型（shoutType）
        enumMap.put("shoutType", ShoutType.class);

        //文件格式类型（fileModel）
        enumMap.put("fileModel", FileFormatModel.class);

        enumMap.put("userSex", UserSex.class);

        //切图状态
        enumMap.put("cropStatus", FileProcessStatusEnum.class);

        //终端信号控制类型（signalType）
        enumMap.put("signalType", SignalType.class);
        //注册类型
        enumMap.put("clientType", ClientType.class);

        //文件访问限制
        enumMap.put("datumAccessLimit", DatumAccessLimitEnum.class);

        //资料允许操作权限
        enumMap.put("datumAllowOpt", DatumAllowOpt.class);


        //文件格式操作限制
        enumMap.put("fileFormatLimitOpt", FileFormatLimitOpt.class);

        //批注文件保存方式
        enumMap.put("datumSaveWay", DatumSaveWay.class);

        //用户关联类型
        enumMap.put("userRelationType", UserRelationType.class);

        //会预约数据类型
        enumMap.put("meetingAppointDataType", MeetingAppointDataType.class);

        //会议预约状态
        enumMap.put("meetingAppointStatus", MeetingAppointStatus.class);

        //会议审核状态状态
        enumMap.put("meetingAuditStatus", MeetingAuditStatus.class);

        //通知类型
        enumMap.put("noticeType", NoticeType.class);

        //发送邮箱类型
        enumMap.put("sendEmailType", SendEmailType.class);

        //发送短信类型
        enumMap.put("sendSmsType", SendSmsType.class);

        //会议提醒类型
        enumMap.put("remindType", NotificationMethod.class);

        enumMap.put("doorLockStatus",DoorLockStatus.class);

        // 项目版本类型枚举类
        enumMap.put("versionType",VersionTypeEnum.class);

        // 会议密级类型枚举类
//        enumMap.put("encryptLevel",EncryptLevelEnum.class);

        // 平板系统枚举类
        enumMap.put("runningSystemVersion",RunningSystemVersion.class);
        // 平板系统枚举类Code值（实体枚举ConstKit）
        enumMap.put("runningSystemVersionCode",RunningSystemVersion.class);
        // 平板系统枚举类Name值
        enumMap.put("runningSystemVersionName",RunningSystemVersion.class);
        // 主题配置枚举
        enumMap.put("themeType",ThemeType.class);

        JSONArray objects = new JSONArray();


        enumMap.forEach((k,v) -> {

            JSONObject jsonObject = new JSONObject();
            JSONArray objects1 = new JSONArray();


            for (Object enumConstant : v.getEnumConstants()) {

                Enum ee = (Enum) enumConstant;

                BaseEnum baseEnum = (BaseEnum) enumConstant;


                JSONObject jsonObject1 = new JSONObject();
                jsonObject1.put("key", ee.name());
                jsonObject1.put("value", baseEnum.getValue());
                jsonObject1.put("discript", baseEnum.getName());

                objects1.add(jsonObject1);

            }

            jsonObject.put("name", k);
            jsonObject.put("enums", objects1);

            objects.add(jsonObject);

        });
        System.out.println(JSON.toJSONString(objects));
        System.out.println("-------------");
        String jsonString = JSON.toJSONString(objects, SerializerFeature.PrettyFormat);
        System.out.println(jsonString);

    }

}
