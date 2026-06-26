package cn.hzdeskmedia.vo.websocket.message;


import cn.hzdeskmedia.vo.websocket.SessionKey;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Jun -> 2019/7/25 15:03
 */
@Slf4j
@lombok.Data
@Accessors(chain = true)
public class Command {

    @JSONField(name = "CommandHeader")
    private CommandHeader commandHeader;
    @JSONField(name = "CommandData")
    private CommandData commandData;

    /**
     * 获取command对象，用法如下：
     * {@link cn.hzdeskmedia.config.websocket.WebSocketEndpoint#disconnect}
     *
     * @param limits : 限制
     * @return ：返回
     */
    public static Command getCommand(CommandData.Data data, CommandData.Target.Limit... limits) {
        //log.debug("getCommand:{}.", command)
        return new Command()
                .setCommandHeader(
                        new CommandHeader().setCommandType(
                                new CommandHeader.CommandType().setDispatch(CommandHeader.CommandType.Type.SEND.getValue())).setVisitor(
                                new CommandHeader.Visitor().setClientType((CommandHeader.Visitor.ClientType.SYSTEM.val)).setVisitTime(
                                        new Date())))
                .setCommandData(
                        new CommandData().setTarget(
                                new CommandData.Target().setLimits(Arrays.asList(limits))).setData(data));
    }

    @lombok.Data
    @Accessors(chain = true)
    public static class CommandData {

        /**
         * 发送的数据
         */
        @JSONField(name = "Data")
        private Data data;
        /**
         * 发送给哪些人
         */
        @JSONField(name = "Target")
        private Target target;

        @lombok.Data
        @Accessors(chain = true)
        public static class Target {

            /**
             * 消息限制
             */
            @JSONField(name = "Limit")
            private List<Limit> limits;

            @lombok.Data
            @Accessors(chain = true)
            public static class Limit {

                /**
                 * 限制类型 Allow允许，deny不允许
                 */
                @JSONField(name = "Type")
                private Type type;
                /**
                 * 会议id集合
                 */
                @JSONField(name = "Meetings")
                private List<String> meetingIds;
                /**
                 * 会议室名集合
                 */
                @JSONField(name = "Rooms")
                private List<String> roomNos;
                /**
                 * 与会人员id集合
                 */
                @JSONField(name = "Users")
                private List<String> topicUserIds;
                /**
                 * 会议室终端id集合
                 */
                @JSONField(name = "Nodes")
                private List<String> roomNodeIds;
                /**
                 * 终端类型
                 */
                @JSONField(name = "ClientTypes", deserializeUsing = ClientTypesDeserializer.class)
                private List<SessionKey.ClientType> clientTypes;

                public enum Type {
                    /**
                     * 允许
                     */
                    Allow,
                    /**
                     * 禁止
                     */
                    Deny
                }

                public Limit setMeetingIds(List<String> meetingIds) {

                    if(meetingIds != null){
                        this.meetingIds = meetingIds.stream().filter(temp -> temp != null).collect(Collectors.toList());
                    }

                    return this;
                }

                public Limit setRoomNos(List<String> roomNos) {

                    if(roomNos != null){
                        this.roomNos = roomNos.stream().filter(temp -> temp != null).collect(Collectors.toList());
                    }
                    return this;
                }

                public Limit setTopicUserIds(List<String> topicUserIds) {

                    if(topicUserIds != null){
                        this.topicUserIds = topicUserIds.stream().filter(temp -> temp != null).collect(Collectors.toList());
                    }
                    return this;
                }

                public Limit setRoomNodeIds(List<String> roomNodeIds) {
                    if(roomNodeIds != null){
                        this.roomNodeIds = roomNodeIds.stream().filter(temp -> temp != null).collect(Collectors.toList());
                    }
                    return this;
                }

                public Limit setClientTypes(List<SessionKey.ClientType> clientTypes) {
                    if(clientTypes != null){
                        this.clientTypes = clientTypes.stream().filter(temp -> temp != null).collect(Collectors.toList());
                    }
                    return this;
                }
            }
        }

        @lombok.Data
        @Accessors(chain = true)
        public static class Data {
            /**
             * 消息标题
             */
            @JSONField(name = "DataMarking")
            private String dataMarking;
            /**
             * 消息内容
             */
            @JSONField(name = "DataContent")
            private String dataContent;

            public enum DataMarkingEnum {
                /**
                 * 多媒體會議
                 */
                multimedia,
                /**
                 * 终端申请接入
                 */
                nodeApply,
                /**
                 * 终端授权
                 */
                nodeAuth,
                /**
                 * 终端取消授权
                 */
                nodeCancelAuth,
                /**
                 * 上大屏-申请
                 */
                nodeUpBigScreenApply,
                /**
                 * 上大屏-审核
                 */
                nodeUpBigScreenCheck,
                /**
                 * 上大屏
                 */
                nodeUpBigScreen,
                /**
                 * 下大屏
                 */
                nodeDownBigScreen,
                /**
                 * 同屏-申请
                 */
                nodeSameScreenApply,
                /**
                 * 同屏-审核
                 */
                nodeSameScreenCheck,
                /**
                 * 同屏
                 */
                nodeSameScreen,
                /**
                 * 关机
                 */
                nodeShutdown,
                /**
                 * 会议开始
                 */
                meetingStart,
                /**
                 * 会议结束
                 */
                meetingStop,
                /**
                 * 人员入座
                 */
                userSeat,
                /**
                 * 人员离座
                 */
                userLeave,
                /**
                 * 人员离座—管理系统
                 */
                userSystemLeave,
                /**
                 * 人员参会角色变更
                 */
                userRoleChange,
                /**
                 * 议题开始
                 */
                topicStart,
                /**
                 * 议题更新
                 */
                topicReload,
                /**
                 * 资料更新
                 */
                datumReload,
                /**
                 * 切图完成（回调）
                 */
                datumSlicingCallback,
                /**
                 * 文件批注
                 */
                shareComment,
                /**
                 * 呼叫发起
                 */
                shoutReload,
                /**
                 * 呼叫处理
                 */
                shoutDeal,
                /**
                 * 呼叫取消
                 */
                shoutCancel,
                /**
                 * 发送通知
                 */
                noticeSend,
                /**
                 * 发送通知
                 */
                noticeSendWait,
                /**
                 * 投票更新
                 */
                voteReload,
                /**
                 * 投票发起
                 */
                voteStart,
                /**
                 * 投票完成（公布）
                 */
                voteEnd,
                /**
                 * 投票取消
                 */
                voteCancel,
                /**
                 * 发送消息
                 */
                messageSend,
                /**
                 * 模块切换
                 */
                moduleSwitch,
                /**
                 * 初始化（刷新）
                 */
                refresh,
                /**
                 * 断开连接
                 */
                disconnect,
            }
        }
    }

    @lombok.Data
    @Accessors(chain = true)
    public static class CommandHeader {
        /**
         * 发送者
         */
        @JSONField(name = "Visitor")
        private Visitor visitor;
        /**
         * 发送命令类型
         */
        @JSONField(name = "CommandType")
        private CommandType commandType;

        @lombok.Data
        @Accessors(chain = true)
        public static class Visitor {
            /**
             * 会议室名
             */
            @JSONField(name = "Rooms")
            private List<String> roomNos;
            /**
             * 会议id
             */
            @JSONField(name = "Meeting")
            private String meetingId;
            /**
             * 与会人员id
             */
            @JSONField(name = "User")
            private String topicUserId;
            /**
             * 会议室终端id
             */
            @JSONField(name = "Node")
            private String roomNodeId;
            /**
             * 发送时间
             */
            @JSONField(name = "VisitTime", format = "yyyy-MM-dd HH:mm:ss.SSS")
            private Date visitTime;
            /**
             * ???
             */
            @JSONField(name = "LeastUnit")
            private Boolean leastUnit;

            /**
             * 类型
             */
            @JSONField(name = "ClientType")
            private Integer clientType;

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
                CLIENT(0, "客户端");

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


//
//            /**
//             * 用戶類型
//             */
//            @JSONField(name = "Type")
//            private Long type;
//
//            public enum Type {
//                /**
//                 * 字段名稱
//                 */
//                ELEVATOR(1, "升降機"),
//                BIG_SCREEN(2, "大屏"),
//                PAD(3, "平板"),
//                DOOR_TABLET(4, "門牌"),
//                TV(5, "電視機"),
//                CARD_TABLET(6, "桌牌"),
//                ELEVATOR_TABLET(7, "升降桌牌"),
//                ELEVATOR_MIC(8, "升降麥稈"),
//                X(9, "虛擬機"),
//                Y(10, "虛擬終端"),
//                MULTIMEDIA(11, "視頻設備"),
//                SYSTEM(100, "系统"),
//                FIRMWARE(888, "固件");
//                int value;
//                String name;
//
//                Type(int value, String name) {
//                    this.value = value;
//                    this.name = name;
//                }
//
//                public int getValue() {
//                    return this.value;
//                }
//
//                public String getName() {
//                    return this.name;
//                }
//            }
        }

        @lombok.Data
        @Accessors(chain = true)
        public static class CommandType {
            /**
             * 类型
             */
            @JSONField(name = "Dispatch")
            private Integer dispatch;

            public enum Type {
                /**
                 * 链接 = Connect = 1;
                 * 发送 = Send = 3;
                 * 释放 = Replace = 4;
                 * 接收 = Receive = 6;
                 * 存储 = Storage = 7;
                 * 发送并存储 = Send_Storage = 103007;
                 * 接收并存储 = Receive_Storage = 106007;
                 */
                CONNECT(1),
                SEND(3),
                REPLACE(4),
                RECEIVE(6),
                STORAGE(7),
                MULTIMEDIA(8),
                PING(9),
                PONG(10),
                SEND_STORAGE(103007),
                RECEIVE_STORAGE(106007);

                Type(Integer value) {
                    this.value = value;
                }

                private final Integer value;

                public Integer getValue() {
                    return this.value;
                }

                public static Type getType(Integer value) {
                    for (Type t : Type.values()) {
                        if (t.value == value.intValue()) {
                            return t;
                        }
                    }
                    return null;
                }
            }

        }
    }
}


//package cn.hzdeskmedia.vo.websocket.message;
//
//import com.alibaba.fastjson.annotation.JSONField;
//import lombok.Data;
//
///**
// * @author Jun -> 2019/7/25 15:03
// */
//@Data
//public class Command {
//
//    @JSONField(name = "CommandHeader")
//    private CommandHeader commandHeader;
//    @JSONField(name = "CommandData")
//    private CommandData commandData;
//
//}
