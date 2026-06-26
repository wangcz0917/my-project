package cn.hzdeskmedia.vo.websocket;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hzdeskmedia.vo.websocket.message.Command;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.*;

/**
 * WebSocket Session key
 *
 * @author Jun -> 2019/7/26 10:04
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class SessionKey {

    /***
     * 0表示无效的主键值，等价于null或空字符串
     */
    public static final String  PRIMARY_KEY_INVALID_VALUE = "0";


    /**
     * 终端Id
     */
    private String id;
    /**
     * 终端IP
     */
    private String ip;
    /**
     * 终端mac
     */
    private String mac;
    /**
     * 会议ID
     */
    private String meetingId;
    /**
     * 会议室编号
     */
    private List<String> roomNos;
    /**
     * 与会人员ID
     */
    private String topicUserId;
    /**
     * 会议室终端ID
     */
    private String roomNodeId;
    /**
     * ???
     */
    private Boolean leastUnit;
    /**
     * 是否接受数据
     */
    private Boolean isReceive;

    /**
     * 用户类型
     */
    private ClientType clientType;

    /**
     * 登录时间
     */
    private Long loginTime;

    /**
     * 设备类型
     */
    public enum ClientType {
        /**
         * 設備类型
         */
        SYSTEM(1, "后台系统"),
        ELEVATOR(2, "升降机"),
        PAD(3, "PAD"),
        ELEVATOR_BIG_SCREEN(4, "升降机大屏"),
        PAD_BIG_SCREEN(5, "PAD大屏"),
        WAIT_ROOM(6, "侯会室"),
        TEA_ROOM(7, "茶水间"),
        DOORPLATE(8, "门牌"),
        PAD_CONTROL(9, "PAD中控"),
        CLIENT(0, "客户端"),
        GUIDE(11, "导览屏"),
        HG_DEVICE(10,"会管设备"),
        WAIT_SCREEN(14,"侯会屏"),

        ;

        int val;
        String name;

        ClientType(int val, String name) {
            this.val = val;
            this.name = name;
        }

        public static ClientType getClientType(int val) {
            for (ClientType c : ClientType.values()) {
                if (c.getVal() == val) {
                    return c;
                }
            }
            return null;
        }

        public int getVal() {
            return val;
        }

        public void setVal(int val) {
            this.val = val;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SessionKey that = (SessionKey) o;
        return mac.equals(that.mac) && (loginTime == null || loginTime.equals(that.loginTime));
    }

    @Override
    public int hashCode() {
        return Objects.hash(mac, loginTime);
    }

    /**
     * 验证id是否为无效值
     * @param id
     * @return boolean
     * @author chenjc
     * @date 2023/9/25 11:30
     */
    public static boolean invalidPrimaryKey(String id){
        return !validPrimaryKey(id);
    }


    /**
     * 验证id是否为有效值
     * @param id
     * @return boolean
     * @author chenjc
     * @date 2023/9/25 11:30
     */
    public static boolean validPrimaryKey(String id){

        if(StrUtil.isBlank(id)){
            return false;
        }

        return !PRIMARY_KEY_INVALID_VALUE.equals(id.trim());
    }

    /**
     * 判断指定的连接key是否符合允许条件 连接必须满足条件中的每组限制
     * @param sessionKey
     * @param limitAllow
     * @return boolean
     * @author chenjc
     * @date 2024/4/30 14:22
     */
    public static boolean isAllow(SessionKey sessionKey, Command.CommandData.Target.Limit limitAllow){

        List<String> emptyList = Collections.emptyList();

        List<String> allowRoomNos = Optional.ofNullable(limitAllow.getRoomNos()).orElse(emptyList);
        List<String> allowMeetingIds = Optional.ofNullable(limitAllow.getMeetingIds()).orElse(emptyList);
        List<String> allowRoomNodeIds = Optional.ofNullable(limitAllow.getRoomNodeIds()).orElse(emptyList);
        List<String> allowTopicUserIds = Optional.ofNullable(limitAllow.getTopicUserIds()).orElse(emptyList);
        List<SessionKey.ClientType> allowClientTypes = Optional.ofNullable(limitAllow.getClientTypes()).orElseGet(ArrayList::new);

        //删除空字符串等脏数据
        allowRoomNos.removeIf(StrUtil::isBlank);
        allowMeetingIds.removeIf(StrUtil::isBlank);
        allowRoomNodeIds.removeIf(StrUtil::isBlank);
        allowTopicUserIds.removeIf(StrUtil::isBlank);

        // 如果满足允许roomNos条件（存在交集） 选择发送
        boolean allowRoomsCondition = CollUtil.isEmpty(allowRoomNos) || CollUtil.isNotEmpty(CollUtil.intersection(allowRoomNos, sessionKey.getRoomNos()));
        // 如果满足允许meetingIds条件，选择发送
        boolean allowMeetingCondition = CollUtil.isEmpty(allowMeetingIds) || allowMeetingIds.contains(sessionKey.getMeetingId());
        // 如果满足允许roomNodeIds条件，选择发送
        boolean allowRoomNodeIdsCondition = CollUtil.isEmpty(allowRoomNodeIds) ||  allowRoomNodeIds.contains(sessionKey.getRoomNodeId());
        // 如果满足允许topicUserIds条件，选择发送
        boolean allowTopicUserIdsCondition = CollUtil.isEmpty(allowTopicUserIds) || allowTopicUserIds.contains(sessionKey.getTopicUserId());
        // 如果满足允许clientTypes条件，选择发送
        boolean allowClientTypesCondition = CollUtil.isEmpty(allowClientTypes) ||  allowClientTypes.contains(sessionKey.getClientType());

        //针对一个允许的条件，连接必须全部满足
        return allowRoomsCondition && allowMeetingCondition && allowRoomNodeIdsCondition && allowTopicUserIdsCondition && allowClientTypesCondition;
    }


    /**
     * 判断指定的连接key是否符合拒绝条件 连接只要满足条件中的任意一组限制
     * @param sessionKey
     * @param limitDeny
     * @return boolean
     * @author chenjc
     * @date 2024/4/30 14:22
     */
    public static boolean isDeny(SessionKey sessionKey, Command.CommandData.Target.Limit limitDeny){

        List<String> emptyList = Collections.emptyList();

        List<String> denyRoomNos = Optional.ofNullable(limitDeny.getRoomNos()).orElse(emptyList);
        List<String> denyMeetingIds = Optional.ofNullable(limitDeny.getMeetingIds()).orElse(emptyList);
        List<String> denyRoomNodeIds = Optional.ofNullable(limitDeny.getRoomNodeIds()).orElse(emptyList);
        List<String> denyTopicUserIds = Optional.ofNullable(limitDeny.getTopicUserIds()).orElse(emptyList);
        List<SessionKey.ClientType> denyClientTypes = Optional.ofNullable(limitDeny.getClientTypes()).orElseGet(ArrayList::new);

        //删除空字符串等脏数据
        denyRoomNos.removeIf(StrUtil::isBlank);
        denyMeetingIds.removeIf(StrUtil::isBlank);
        denyRoomNodeIds.removeIf(StrUtil::isBlank);
        denyTopicUserIds.removeIf(StrUtil::isBlank);

        // 如果满足允许roomNos条件（存在交集） 选择发送
        boolean denyRoomsCondition = CollUtil.isNotEmpty(CollUtil.intersection(denyRoomNos, sessionKey.getRoomNos()));
        // 如果满足允许meetingIds条件，选择发送
        boolean denyMeetingCondition = denyMeetingIds.contains(sessionKey.getMeetingId());
        // 如果满足允许roomNodeIds条件，选择发送
        boolean denyRoomNodeIdsCondition = denyRoomNodeIds.contains(sessionKey.getRoomNodeId());
        // 如果满足允许topicUserIds条件，选择发送
        boolean denyTopicUserIdsCondition = denyTopicUserIds.contains(sessionKey.getTopicUserId());
        // 如果满足允许clientTypes条件，选择发送
        boolean denyClientTypesCondition = denyClientTypes.contains(sessionKey.getClientType());

        //针对一个拒绝的条件，只要满足其中一组就算作拒绝
        return denyRoomsCondition || denyMeetingCondition || denyRoomNodeIdsCondition || denyTopicUserIdsCondition || denyClientTypesCondition;
    }




}
