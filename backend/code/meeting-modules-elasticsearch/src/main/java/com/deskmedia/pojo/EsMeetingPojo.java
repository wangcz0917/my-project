package com.deskmedia.pojo;

import com.deskmedia.annotation.*;
import com.deskmedia.enums.EsDataTypeEnum;
import com.deskmedia.vo.EsSearchResultVo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Set;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@EsDocument(indexName = "meeting")
@FieldNameConstants
public class EsMeetingPojo extends EsBasePojo{


    @EsPrimaryKeyField
    @EsSortField
    @EsFilterMeeting
    @JsonProperty("meeting_id")
    private String meetingId;

    @EsSearchMatchField
    @JsonProperty("meeting_name")
    private String meetingName;

    @EsSortField
    @JsonProperty("create_time")
    private Long createTime;

    @JsonProperty("encrypt_level")
    private Integer encryptLevel;

    @JsonProperty("allow_topic_user_ids")
    private Set<String> allowTopicUserIds;


    @Override
    public EsSearchResultVo pojoToSearchResultVo() {
        EsSearchResultVo esSearchResultVo = new EsSearchResultVo();
        esSearchResultVo.setId(this.getMeetingId());
        esSearchResultVo.setTitle(this.getMeetingName());
        esSearchResultVo.setType(EsDataTypeEnum.MEETING.getValue());
        esSearchResultVo.setCreateTime(this.getCreateTime());
        esSearchResultVo.setEncryptLevel(this.getEncryptLevel());
        return esSearchResultVo;
    }
}