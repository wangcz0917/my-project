package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.ExtendFieldProperty;
import com.deskmedia.business.meeting.entity.ExtendFieldValue;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingDetail;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import lombok.AllArgsConstructor;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Data
public class MeetingDetailResponse extends BaseResponse{

    private String id;
    private Long openTime;
    private Long closeTime;
    private String meetingName;
    private String introduction;
    private Boolean sysThemeCustom;
    private String bigScreenWelcome;
    private Long updateTime;
    private Integer sort;
    private Integer meetingStatus;
    private String meetingPassword;
    private Integer encryptLevel;
    //创建人
    private String creatorId;
    //会议发起人
    private String originatorId;
    //会议发起人
    private String originatorName;


    //会议所在会议室
    private Set<String> roomNos;

    //拓展信息
    private List<ExtendProperty> extendProperties;

    @Data
    @Accessors(chain = true)
    @NoArgsConstructor
    public static class ExtendProperty{
        private String propertyName;
        private String propertyValue;

    }



    public static MeetingDetailResponse entityTo(Meeting meeting, MeetingDetail meetingDetail){

        MeetingDetailResponse response = new MeetingDetailResponse();
        response.setId(meeting.getPkid());
        response.setOpenTime(Optional.ofNullable(meeting.getOpenTime()).map(Date::getTime).orElse(0L));
        response.setCloseTime(Optional.ofNullable(meeting.getCloseTime()).map(Date::getTime).orElse(0L));
        response.setMeetingName(meeting.getMeetingName());
        response.setIntroduction(meeting.getIntroduction());
        response.setSysThemeCustom(true);
        response.setBigScreenWelcome(meetingDetail.getBigScreenWelcome());
        response.setSort(meeting.getSort());
        response.setMeetingPassword(meeting.getMeetingPassword());
        response.setEncryptLevel(meeting.getEncryptLevel());
        response.setMeetingStatus(meeting.getStatus());
        response.setCreatorId(meeting.getCreator());
        response.setOriginatorId(meeting.getOriginator());
        return response;
    }

    public static ExtendProperty entityTo(ExtendFieldProperty extendFieldProperty){
        ExtendProperty response = new ExtendProperty();
        response.setPropertyName(extendFieldProperty.getName());
        response.setPropertyValue(Optional.ofNullable(extendFieldProperty.getExtendFieldValue()).map(ExtendFieldValue::getValue).orElse(null));
        return response;
    }



}
