package com.deskmedia.pojo;

import com.deskmedia.annotation.*;
import com.deskmedia.enums.EsDataTypeEnum;
import com.deskmedia.vo.EsSearchResultVo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Set;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@EsDocument(indexName = "assignment")
public class EsAssignmentPojo extends EsBasePojo{

    @EsPrimaryKeyField
    @EsSortField
    @JsonProperty("assignment_id")
    private String assignmentId;

    @EsFilterMeeting
    @JsonProperty(value = "meeting_id")
    private String meetingId;

    @EsSearchMatchField
    @JsonProperty("assignment_title")
    private String assignmentTitle;

    @EsSearchMatchField
    @JsonProperty("assignment_description")
    private String assignmentDescription;

    @EsSortField
    @JsonProperty("create_time")
    private Long createTime;

    @EsFilterUser
    @JsonProperty("allow_user_list")
    private Set<String> allowUserList;



    @Override
    public EsSearchResultVo pojoToSearchResultVo() {
        EsSearchResultVo esSearchResultVo = new EsSearchResultVo();
        esSearchResultVo.setId(this.getAssignmentId());
        esSearchResultVo.setTitle(this.getAssignmentTitle());
        esSearchResultVo.setType(EsDataTypeEnum.ASSIGNMENT.getValue());
        esSearchResultVo.setCreateTime(this.getCreateTime());
        return esSearchResultVo;
    }
}