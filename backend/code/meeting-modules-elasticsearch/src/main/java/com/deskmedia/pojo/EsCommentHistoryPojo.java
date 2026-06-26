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
@EsDocument(indexName = "comment_history")
@FieldNameConstants
public class EsCommentHistoryPojo extends EsBasePojo{

    @EsPrimaryKeyField
    @JsonProperty("comment_object_id")
    private String commentObjectId;

    @JsonProperty("comment_object_type")
    private String commentObjectType;

    @EsFilterMeeting
    @JsonProperty("meeting_id")
    private String meetingId;



    @EsSearchMatchField
    @JsonProperty("title")
    private String title;

    @EsSortField
    @JsonProperty("create_time")
    private Long createTime;

    @EsFilterUser
    @JsonProperty("allow_user_list")
    private Set<String> allowUserList;



    @Override
    public EsSearchResultVo pojoToSearchResultVo() {

        EsSearchResultVo esSearchResultVo = new EsSearchResultVo();
        esSearchResultVo.setId(commentObjectId);
        esSearchResultVo.setTitle(title);
        esSearchResultVo.setCreateTime(createTime);
        esSearchResultVo.setSuffix(null);
        esSearchResultVo.setType(EsDataTypeEnum.COMMENT_HISTORY.getValue());
        esSearchResultVo.setCommentObjectType(commentObjectType);
        return esSearchResultVo;
    }

}
