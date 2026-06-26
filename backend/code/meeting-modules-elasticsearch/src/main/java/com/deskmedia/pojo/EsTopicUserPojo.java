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
@EsDocument(indexName = "topic_user")
@FieldNameConstants
public class EsTopicUserPojo extends EsBasePojo{


    @EsPrimaryKeyField
    @EsSortField
    @JsonProperty("topic_user_id")
    private String topicUserId;

    @JsonProperty("topic_id")
    private String topicId;

    @EsFilterMeeting
    @JsonProperty("meeting_id")
    private String meetingId;

    @EsDistinctField
    @JsonProperty("user_id")
    private String userId;

    @EsSearchMatchField
    @JsonProperty("nick_name")
    private String nickName;

    @EsSearchMatchField
    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("encrypt_level")
    private Integer encryptLevel;

    @EsSortField
    @JsonProperty("create_time")
    private Long createTime;




    @Override
    public EsSearchResultVo pojoToSearchResultVo() {
        EsSearchResultVo esSearchResultVo = new EsSearchResultVo();
        esSearchResultVo.setId(this.getUserId());
        esSearchResultVo.setTitle(this.getNickName());
        esSearchResultVo.setType(EsDataTypeEnum.USER.getValue());
        esSearchResultVo.setCreateTime(this.getCreateTime());
        esSearchResultVo.setEncryptLevel(this.getEncryptLevel());
        return esSearchResultVo;
    }
}