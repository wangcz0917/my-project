package com.deskmedia.api.response;

import com.deskmedia.business.mdmcontrol.entity.MdmControlCollectItemRel;
import com.deskmedia.business.mdmcontrol.entity.MdmControlItem;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MeetingMdmControlListResponse extends BaseResponse{

    private String collectId;
    private String collectName;
    private Boolean isActive;
    private Long updateTime;

    private List<ControlItem> controlItemList = new ArrayList<>();


    @Data
    public static class ControlItem{

        private String itemNo;
        private String itemName;
        private String itemValue;
        private Integer itemValueType;
        private String description;
        private Integer sort;
    }

    public static ControlItem entityTo(MdmControlCollectItemRel collectItemRel, MdmControlItem controlItemEntity){

        ControlItem controlItem = new ControlItem();
        controlItem.setItemValue(collectItemRel.getItemValue());
        controlItem.setItemNo(controlItemEntity.getItemNo());
        controlItem.setItemName(controlItemEntity.getItemName());
        controlItem.setItemValueType(controlItemEntity.getItemValueType());
        controlItem.setDescription(controlItemEntity.getDescription());
        controlItem.setSort(controlItemEntity.getSort());
        return controlItem;
    }

}
