package com.deskmedia.vo.websocket;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.util.StringUtils;

import java.util.Objects;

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
     * 会议室ID
     */
    private Long meetingId;
    /**
     * 会议室编号
     */
    private String roomNo;
    /**
     * 与会人员ID
     */
    private Long topicUserId;
    /**
     * 会议室终端ID
     */
    private Long roomNodeId;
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
        CLIENT(0,"客户端"),
        HG_DEVICE(10,"会管设备");

        int val;
        String name;

        ClientType(int val, String name) {
            this.val = val;
            this.name = name;
        }

        public static ClientType getClientType(int val){
            for (ClientType c: ClientType.values()) {
                if (c.getVal()==val){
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
        SessionKey key = (SessionKey) o;
        return Objects.equals(StringUtils.trimAllWhitespace(mac), StringUtils.trimAllWhitespace(key.mac));
    }

    @Override
    public int hashCode() {
        return Objects.hash(mac);
    }

}
