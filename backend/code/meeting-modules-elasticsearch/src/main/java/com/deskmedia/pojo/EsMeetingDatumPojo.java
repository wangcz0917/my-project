package com.deskmedia.pojo;

import com.deskmedia.annotation.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enums.EsDataTypeEnum;
import com.deskmedia.vo.EsSearchResultVo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Set;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@EsDocument(indexName = "meeting_datum")
@FieldNameConstants
public class EsMeetingDatumPojo extends EsBasePojo{

    @EsPrimaryKeyField
    @EsSortField
    @JsonProperty(value = "meeting_datum_id")
    private String meetingDatumId;

    @JsonProperty(value = "topic_id")
    private String topicId;

    @EsFilterMeeting
    @JsonProperty(value = "meeting_id")
    private String meetingId;

    @EsSearchMatchField
    @JsonProperty(value = "file_name")
    private String fileName;

    @JsonProperty(value = "file_suffix")
    private String fileSuffix;

    @EsSortField
    @JsonProperty(value = "create_time")
    private Long createTime;

    @EsSearchMatchField
    @JsonProperty(value = "file_content")
    private String fileContent;

    @JsonProperty("encrypt_level")
    private Integer encryptLevel;

    @EsFilterTopicUser
    @JsonProperty("allow_topic_user_ids")
    private Set<String> allowTopicUserIds;


    
    @JsonIgnore
    private String filePassword;
    @JsonIgnore
    private MeetingParamConfig.DatumEncryptConfig datumEncryptConfig;

    @Override
    public EsSearchResultVo pojoToSearchResultVo() {

        EsSearchResultVo esSearchResultVo = new EsSearchResultVo();
        esSearchResultVo.setId(this.getMeetingDatumId());
        esSearchResultVo.setTitle(this.getFileName());
        esSearchResultVo.setSuffix(this.getFileSuffix());
        esSearchResultVo.setType(EsDataTypeEnum.MEETING_DATUM.getValue());
        esSearchResultVo.setCreateTime(this.getCreateTime());
        esSearchResultVo.setEncryptLevel(this.getEncryptLevel());
        return esSearchResultVo;
    }
}