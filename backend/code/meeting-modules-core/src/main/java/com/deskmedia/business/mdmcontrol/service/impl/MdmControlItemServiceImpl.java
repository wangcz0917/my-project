package com.deskmedia.business.mdmcontrol.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollectItemRel;
import com.deskmedia.business.mdmcontrol.entity.MdmControlItem;
import com.deskmedia.business.mdmcontrol.mapper.MdmControlItemMapper;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectItemRelService;
import com.deskmedia.business.mdmcontrol.service.MdmControlItemService;
import com.deskmedia.enumer.mdmcontrol.MdmControlItemEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MdmControlItemServiceImpl extends BaseServiceImpl<MdmControlItemMapper, MdmControlItem> implements MdmControlItemService {

    @Autowired
    private MdmControlItemMapper mdmControlItemMapper;
    @Autowired
    private MdmControlCollectItemRelService mdmControlCollectItemRelService;


    @Override
    public List<MdmControlItem> findSortAll() {
        return mdmControlItemMapper.findSortAll();
    }

    @Override
    public void initMdmControlItemToDatabase() {

        List<MdmControlItem> mdmControlItemList = super.list();
        Map<String, MdmControlItem> mdmControlItemMap = mdmControlItemList.stream().collect(Collectors.toMap(MdmControlItem::getItemNo, e -> e, (no1, no2) -> no1));

        List<MdmControlItem> addMdmControlItemEnumList = new ArrayList<>();
        List<MdmControlItem> updateMdmControlItemEnumList = new ArrayList<>();


        Set<String> mdmControlItemEnumNos = Arrays.stream(MdmControlItemEnum.values()).map(e -> e.name()).collect(Collectors.toSet());

        for (MdmControlItemEnum controlItemEnum : MdmControlItemEnum.values()) {
            MdmControlItem mdmControlItem = Optional.ofNullable(mdmControlItemMap.get(controlItemEnum.name())).orElseGet(MdmControlItem::new);

            String itemName = mdmControlItem.getItemName();
            String itemValue = mdmControlItem.getItemValue();
            String description = mdmControlItem.getDescription();
            Integer sort = mdmControlItem.getSort();
            Integer itemValueType = mdmControlItem.getItemValueType();
            Boolean isDisable = mdmControlItem.getIsDisable();

            mdmControlItem.setItemNo(controlItemEnum.name());
            mdmControlItem.setItemName(controlItemEnum.getName());
            mdmControlItem.setItemValue(String.valueOf(controlItemEnum.getDefaultValue()));
            mdmControlItem.setItemValueType(controlItemEnum.getValueType().getValue());
            mdmControlItem.setDescription(controlItemEnum.getDescribe());
            mdmControlItem.setSort(controlItemEnum.getSort());
            mdmControlItem.setIsDisable(controlItemEnum.getIsDisable());

            if(BaseEntity.invalidPrimaryKey(mdmControlItem.getPkid())){
                addMdmControlItemEnumList.add(mdmControlItem);
            }else{
                //只有枚举发生变化才更新
                if(!itemName.equals(controlItemEnum.getName()) || !itemValue.equals(String.valueOf(controlItemEnum.getDefaultValue())) || !description.equals(controlItemEnum.getDescribe()) || !sort.equals(controlItemEnum.getSort()) || !itemValueType.equals(controlItemEnum.getValueType().getValue()) || !isDisable.equals(controlItemEnum.getIsDisable())){
                    updateMdmControlItemEnumList.add(mdmControlItem);
                }
            }
        }

        for (MdmControlItem mdmControlItem : updateMdmControlItemEnumList) {
//            super.updateSelective(mdmControlItem);
            super.updateById(mdmControlItem);
        }

        //删除数据库中存在，但枚举中未定义的配置项
        List<MdmControlItem> undefineItemList = mdmControlItemList.stream().filter(e -> !mdmControlItemEnumNos.contains(e.getItemNo())).collect(Collectors.toList());
        Set<String> undefineItemIds = undefineItemList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        this.deleteByIds(undefineItemIds);

        super.saveBatch(addMdmControlItemEnumList);
    }

    @Override
    public void deleteByIds(Set<String> ids) {
        if(CollUtil.isEmpty(ids)){
            return;
        }

//        mdmControlCollectItemRelService.deletePhysicalByFieldValues(MdmControlCollectItemRel.Fields.itemId, ids);
        super.removePhysicalByIds(ids);
        mdmControlCollectItemRelService.remove(new LambdaQueryWrapperX<MdmControlCollectItemRel>()
                .in(MdmControlCollectItemRel::getItemId, ids));
        super.removeByIds(ids);
    }
}