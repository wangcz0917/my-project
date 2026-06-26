package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointSelectorUserRespVO {

    private String pkid;

    private String nickname;

    private Integer encryptLevel;

    private String encryptLevelText;

    private Integer userType;

}
