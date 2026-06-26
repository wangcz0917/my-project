package com.deskmedia.api.response;

import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteItem;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Accessors(chain = true)
public class VoteListResponse extends BaseResponse{

    private String id;
    private String topicId;
    private String title;
    private Boolean isAnonymous;
    private Boolean isHadVoted;
    private Integer isMultiple;
    private Integer doneType;
    private Integer itemType;

    private Integer status;
    private Integer timing;
    private Long updateTime;

    private List<String> excludeUserIds;
    private List<Item> items;

    private Integer sort;


    @Data
    private static class Item{
        private String id;
        private Boolean isDefault;
        private String itemName;
        private Integer sort;
    }

    public static VoteListResponse entityTo(Vote vote){

        VoteListResponse response = new VoteListResponse();
        response.setId(vote.getPkid());
        response.setTopicId(vote.getTopicId());
        response.setTitle(vote.getTitle());
        response.setIsAnonymous(vote.getIsAnonymous());
        response.setIsMultiple(vote.getIsMultiple());
        response.setItemType(vote.getItemType());
        response.setStatus(vote.getStatus());
        response.setTiming(vote.getTiming());
        response.setUpdateTime(vote.getUpdateTime().getTime());
        response.setDoneType(vote.getDoneType());
        response.setSort(vote.getSort());
        return response;

    }


    public static List<Item> entityTo(List<VoteItem> voteItemList){

        List<Item> items = voteItemList.stream().sorted(Comparator.comparing(VoteItem::getSort)).map(voteItemEntity -> {
            Item item = new Item();
            item.setId(voteItemEntity.getPkid());
            item.setItemName(voteItemEntity.getItemName());
            item.setIsDefault(voteItemEntity.getIsDefault());
            item.setSort(voteItemEntity.getSort());
            return item;
        }).collect(Collectors.toList());

        return items;

    }
}
