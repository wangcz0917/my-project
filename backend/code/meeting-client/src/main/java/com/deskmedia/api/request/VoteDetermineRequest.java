package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Data
public class VoteDetermineRequest extends BaseRequest{

    /**
     * 用户id
     */
    @RequestField(describe = "用户id")
    private String userId;
    /**
     * 会议室终端id
     */
    @RequestField(describe = "会议室终端id")
    private String nodeId;
    /**
     * 投票id
     */
    @RequestField(describe = "投票id")
    private String voteId;
    /**
     * 投票项id列表
     */
    @RequestField(describe = "投票项id列表")
    private List<String> itemIds;
    /**
     * 投票项得分
     */
    @RequestField(describe = "投票项得分")
    private List<Integer> itemScores;
    /**
     * 投票评议
     */
    @RequestField(describe = "投票评议")
    private String voteComment;

}
