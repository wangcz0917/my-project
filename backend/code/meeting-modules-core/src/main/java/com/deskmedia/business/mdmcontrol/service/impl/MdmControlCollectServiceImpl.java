package com.deskmedia.business.mdmcontrol.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollect;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollectItemRel;
import com.deskmedia.business.mdmcontrol.entity.MdmControlItem;
import com.deskmedia.business.mdmcontrol.mapper.MdmControlCollectMapper;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectItemRelService;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectService;
import com.deskmedia.business.mdmcontrol.service.MdmControlItemService;
import com.deskmedia.enumer.mdmcontrol.MdmControlCollectTypeEnum;
import com.deskmedia.enumer.mdmcontrol.MdmControlItemEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
//import tk.mybatis.mapper.weekend.Weekend;
//import tk.mybatis.mapper.weekend.WeekendCriteria;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MdmControlCollectServiceImpl extends BaseServiceImpl<MdmControlCollectMapper, MdmControlCollect> implements MdmControlCollectService {

    @Autowired
    private MdmControlCollectMapper mdmControlCollectMapper;
    @Autowired
    private MdmControlCollectItemRelService mdmControlCollectItemRelService;
    @Autowired
    private MdmControlItemService mdmControlItemService;

    @Override
    public List<MdmControlCollect> findListByParams(Map<String, Object> params) {
        return mdmControlCollectMapper.findListByParams(params);
    }

    @Override
    public List<MdmControlCollect> findOrderListByIds(Set<String> ids) {

        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }

//        Weekend<MdmControlCollect> collectWeekend = Weekend.of(MdmControlCollect.class);
//        WeekendCriteria<MdmControlCollect, Object> collectWeekendCriteria = collectWeekend.weekendCriteria();
//        collectWeekendCriteria.andIn(BaseEntity::getPkid, ids);
//        collectWeekend.orderBy(MdmControlCollect::getSort).asc();
//        return super.findListByExample(collectWeekend);
        return super.list(new LambdaQueryWrapper<MdmControlCollect>().in(BaseEntity::getPkid, ids).orderByAsc(MdmControlCollect::getSort));
    }

    @Override
    public void saveSelectedItemList(MdmControlCollect mdmControlCollect, List<MdmControlCollect.SelectedItem> selectedItemList) {

        Set<String> selectedItemIds = selectedItemList.parallelStream().map(MdmControlCollect.SelectedItem::getItemId).collect(Collectors.toSet());

//        MdmControlCollectItemRel mdmControlCollectItemRelParam = new MdmControlCollectItemRel();
//        mdmControlCollectItemRelParam.setCollectId(mdmControlCollect.getPkid());
//        List<MdmControlCollectItemRel> mdmControlCollectItemRelList = mdmControlCollectItemRelService.queryListByWhere(mdmControlCollectItemRelParam);
        List<MdmControlCollectItemRel> mdmControlCollectItemRelList = mdmControlCollectItemRelService.list(new LambdaQueryWrapperX<MdmControlCollectItemRel>()
                .eq(MdmControlCollectItemRel::getCollectId, mdmControlCollect.getPkid()));
        Map<String, MdmControlCollectItemRel> collectItemRelMap = mdmControlCollectItemRelList.stream().collect(Collectors.toMap(MdmControlCollectItemRel::getItemId, e -> e, (k1, k2) -> k1));

        //删除未选中的
        Set<String> deleteRelIds = mdmControlCollectItemRelList.stream().filter(e -> !selectedItemIds.contains(e.getItemId())).map(BaseEntity::getPkid).collect(Collectors.toSet());
        mdmControlCollectItemRelService.removeByIds(deleteRelIds);

        List<MdmControlCollectItemRel> createRelList = new ArrayList<>();
        for (MdmControlCollect.SelectedItem selectedItem : selectedItemList) {

            MdmControlCollectItemRel collectItemRel = Optional.ofNullable(collectItemRelMap.get(selectedItem.getItemId())).orElseGet(MdmControlCollectItemRel::new);
            collectItemRel.setItemId(selectedItem.getItemId());
            collectItemRel.setCollectId(mdmControlCollect.getPkid());
            boolean setResult = collectItemRel.setNotEqualItemValue(selectedItem.getItemValue());

            if (BaseEntity.validPrimaryKey(collectItemRel.getPkid())) {
                if (setResult) {
                    mdmControlCollectItemRelService.updateById(collectItemRel);
                }
            } else {
                createRelList.add(collectItemRel);
            }
        }
        mdmControlCollectItemRelService.saveBatch(createRelList);
    }


    @Override
    public void deleteByCollectIds(List<String> collectIds) {
//        super.deleteByIds(MdmControlCollect.class, collectIds);
//        mdmControlCollectItemRelService.deleteByFieldValues(MdmControlCollectItemRel.Fields.collectId, collectIds);
        super.removeByIds(collectIds);
        mdmControlCollectItemRelService.remove(new LambdaQueryWrapper<MdmControlCollectItemRel>()
                .in(MdmControlCollectItemRel::getCollectId, collectIds));
    }

    @Override
    public List<MdmControlCollect> saveCopyMdmControlCollect(Set<String> mdmCollectIds, MdmControlCollectTypeEnum typeEnum) {
        if (CollectionUtil.isEmpty(mdmCollectIds)) {
            return new ArrayList<>();
        }

        List<MdmControlCollect> controlCollectList = super.listByIds(mdmCollectIds);
//        List<MdmControlCollectItemRel> controlCollectItemRelList = mdmControlCollectItemRelService.findByFieldValues(MdmControlCollectItemRel.Fields.collectId, controlCollectList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));
        List<MdmControlCollectItemRel> controlCollectItemRelList = mdmControlCollectItemRelService.list(new LambdaQueryWrapper<MdmControlCollectItemRel>()
                .in(MdmControlCollectItemRel::getCollectId, controlCollectList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet())));

        //置空控制组基础属性
        controlCollectList.parallelStream().forEach(e -> {
            e.setCopyBeforeId(e.getPkid());
            e.setPkid(null);
            e.setCreator(null);
            e.setCreateTime(null);
            e.setType(typeEnum.getValue());

        });

        //将控制组复制一份
        super.saveBatch(controlCollectList);
        //复制前和复制后的id映射
        Map<String, String> controlCollectIdMap = controlCollectList.parallelStream().collect(Collectors.toMap(MdmControlCollect::getCopyBeforeId, BaseEntity::getPkid));

        //删除可能无法匹配到新控制集合id的关联
        controlCollectItemRelList.removeIf(e -> BaseEntity.invalidPrimaryKey(controlCollectIdMap.get(e.getCollectId())));
        //置空控制组关联的控制项基础属性
        //保留控制项的值
        controlCollectItemRelList.parallelStream().forEach(e -> {
            String newCollectId = controlCollectIdMap.get(e.getCollectId());
            e.setCollectId(newCollectId);
            e.setPkid(null);
            e.setCreator(null);
            e.setCreateTime(null);
        });

        //将控制组关联的控制项复制一份
        mdmControlCollectItemRelService.saveBatch(controlCollectItemRelList);

        return controlCollectList;
    }


    @Override
    public void initDefaultData() {

        long existCount = super.count();
        if(existCount == 0){

            Map<String, Object> openControlDefaultValueMap = new HashMap<>();
            openControlDefaultValueMap.put(MdmControlItemEnum.turnOnEyeComfort.name(), true);
            openControlDefaultValueMap.put(MdmControlItemEnum.setNavigationBarDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setTaskButtonDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setHomeButtonDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setBackButtonDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setSendNotificationDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setAlarmDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setMultiWindowDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setFloatTaskDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setStatusBarDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.setStatusBarExpandPanelDisabled.name(), false);
            openControlDefaultValueMap.put(MdmControlItemEnum.addPersistentApp.name(), true);

            Map<String, Object> closeControlDefaultValueMap = new HashMap<>();
            closeControlDefaultValueMap.put(MdmControlItemEnum.turnOnEyeComfort.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setNavigationBarDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setTaskButtonDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setHomeButtonDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setBackButtonDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setSendNotificationDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setAlarmDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setMultiWindowDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setFloatTaskDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setStatusBarDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.setStatusBarExpandPanelDisabled.name(), true);
            closeControlDefaultValueMap.put(MdmControlItemEnum.addPersistentApp.name(), false);

            Set<String> openControlDefaultValueKeys = openControlDefaultValueMap.keySet();
            Set<String> closeControlDefaultValueKeys = closeControlDefaultValueMap.keySet();

            HashSet<Object> objects = new HashSet<>();
            objects.addAll(openControlDefaultValueKeys);
            objects.addAll(closeControlDefaultValueKeys);
            Map<String, MdmControlItem> mdmControlItemMap = mdmControlItemService.list(new LambdaQueryWrapperX<MdmControlItem>()
                    .in(MdmControlItem::getItemNo, objects)).stream().collect(Collectors.toMap(MdmControlItem::getItemNo, e -> e, (e1, e2) -> e1));


            MdmControlCollect openMdmControlCollect = new MdmControlCollect();
            openMdmControlCollect.setCollectName("开启管控");
            openMdmControlCollect.setSort(1);
            openMdmControlCollect.setType(MdmControlCollectTypeEnum.system.getValue());
            super.save(openMdmControlCollect);

            MdmControlCollect closeMdmControlCollect = new MdmControlCollect();
            closeMdmControlCollect.setCollectName("取消管控");
            closeMdmControlCollect.setSort(1);
            closeMdmControlCollect.setType(MdmControlCollectTypeEnum.system.getValue());
            super.save(closeMdmControlCollect);


            List<MdmControlCollectItemRel> mdmControlCollectItemRelList = new ArrayList<>();
            openControlDefaultValueMap.forEach((k,v) -> {
                MdmControlItem mdmControlItem = mdmControlItemMap.get(k);
                if(mdmControlItem != null){
                    MdmControlCollectItemRel collectItemRel = new MdmControlCollectItemRel();
                    collectItemRel.setCollectId(openMdmControlCollect.getPkid());
                    collectItemRel.setItemId(mdmControlItem.getPkid());
                    collectItemRel.setItemValue(v.toString());
                    mdmControlCollectItemRelList.add(collectItemRel);
                }
            });
            closeControlDefaultValueMap.forEach((k,v) -> {
                MdmControlItem mdmControlItem = mdmControlItemMap.get(k);
                if(mdmControlItem != null){
                    MdmControlCollectItemRel collectItemRel = new MdmControlCollectItemRel();
                    collectItemRel.setCollectId(closeMdmControlCollect.getPkid());
                    collectItemRel.setItemId(mdmControlItem.getPkid());
                    collectItemRel.setItemValue(v.toString());
                    mdmControlCollectItemRelList.add(collectItemRel);
                }
            });
            mdmControlCollectItemRelService.saveBatch(mdmControlCollectItemRelList);
        }else{
            log.info("已存在MDM数据，停止初始化默认数据");
        }

    }
}