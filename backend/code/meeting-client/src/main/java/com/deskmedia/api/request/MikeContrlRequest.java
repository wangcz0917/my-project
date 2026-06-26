package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class MikeContrlRequest extends BaseRequest{

    @RequestField(describe = "是否开启")
    private boolean isOpen;
    @RequestField(describe = "是否采音")
    private boolean isVoicePickup;
    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "议题id")
    private String topicId;
    @RequestField(describe = "mac地址")
    private String mac;
    @RequestField(describe = "用户名称")
    private String userName;
    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "麦克风编号")
    private String mikeNo;
    @RequestField(describe = "会议室编号")
    private String roomNo;

    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean open) {
        isOpen = open;
    }

    public boolean isVoicePickup() {
        return isVoicePickup;
    }

    public void setVoicePickup(boolean voicePickup) {
        isVoicePickup = voicePickup;
    }

    public String getMeetingId() {
        return meetingId;
    }

    public void setMeetingId(String meetingId) {
        this.meetingId = meetingId;
    }

    public String getTopicId() {
        return topicId;
    }

    public void setTopicId(String topicId) {
        this.topicId = topicId;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMikeNo() {
        return mikeNo;
    }

    public void setMikeNo(String mikeNo) {
        this.mikeNo = mikeNo;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }
}
