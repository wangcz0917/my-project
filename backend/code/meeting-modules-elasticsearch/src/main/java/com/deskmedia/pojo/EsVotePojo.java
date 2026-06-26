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
@EsDocument(indexName = "vote")
@FieldNameConstants
public class EsVotePojo extends EsBasePojo{

    @EsPrimaryKeyField
    @EsSortField
    @JsonProperty("vote_id")
    private String voteId;

    @JsonProperty(value = "topic_id")
    private String topicId;

    @EsFilterMeeting
    @JsonProperty(value = "meeting_id")
    private String meetingId;

    @EsSearchMatchField
    @JsonProperty("vote_name")
    private String voteName;

    @EsSortField
    @JsonProperty("create_time")
    private Long createTime;

    @EsFilterTopicUser
    @JsonProperty("allow_topic_user_ids")
    private Set<String> allowTopicUserIds;


    @Override
    public EsSearchResultVo pojoToSearchResultVo() {
        EsSearchResultVo esSearchResultVo = new EsSearchResultVo();
        esSearchResultVo.setId(this.getVoteId());
        esSearchResultVo.setTitle(this.getVoteName());
        esSearchResultVo.setType(EsDataTypeEnum.VOTE.getValue());
        esSearchResultVo.setCreateTime(this.getCreateTime());
        return esSearchResultVo;
    }
}