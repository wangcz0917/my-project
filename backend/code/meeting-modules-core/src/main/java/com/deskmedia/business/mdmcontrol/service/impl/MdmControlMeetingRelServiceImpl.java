package com.deskmedia.business.mdmcontrol.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollect;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollectItemRel;
import com.deskmedia.business.mdmcontrol.entity.MdmControlItem;
import com.deskmedia.business.mdmcontrol.entity.MdmControlMeetingRel;
import com.deskmedia.business.mdmcontrol.mapper.MdmControlMeetingRelMapper;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectItemRelService;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectService;
import com.deskmedia.business.mdmcontrol.service.MdmControlItemService;
import com.deskmedia.business.mdmcontrol.service.MdmControlMeetingRelService;
import com.deskmedia.enumer.mdmcontrol.MdmControlCollectTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
//import tk.mybatis.mapper.weekend.Weekend;
//import tk.mybatis.mapper.weekend.WeekendCriteria;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MdmControlMeetingRelServiceImpl extends BaseServiceImpl<MdmControlMeetingRelMapper, MdmControlMeetingRel> implements MdmControlMeetingRelService {

    @Autowired
    private MdmControlMeetingRelMapper mdmControlMeetingRelMapper;
    @Autowired
    private MdmControlCollectService mdmControlCollectService;
    @Autowired
    private MdmControlCollectItemRelService mdmControlCollectItemRelService;

    @Override
    public void saveMdmControlMeetingRel(String meetingId, Set<String> mdmCollectIds) {


        //剔除已有的防止重复复制
        MdmControlMeetingRel mdmControlMeetingRelParam = new MdmControlMeetingRel();
        mdmControlMeetingRelParam.setMeetingId(meetingId);
//        Set<String> existCollectIds = super.queryListByWhere(mdmControlMeetingRelParam).stream().map(MdmControlMeetingRel::getCollectId).collect(Collectors.toSet());
        Set<String> existCollectIds = mdmControlMeetingRelMapper.selectList(new LambdaQueryWrapperX<MdmControlMeetingRel>()
                        .eq(MdmControlMeetingRel::getMeetingId, meetingId))
                .stream().map(MdmControlMeetingRel::getCollectId).collect(Collectors.toSet());
        mdmCollectIds.removeAll(existCollectIds);

        List<MdmControlCollect> copyMdmControlCollectList = mdmControlCollectService.listByIds(mdmCollectIds);
        Map<String, List<MdmControlCollectItemRel>> mdmControlItemListMap = mdmControlCollectItemRelService.list(new LambdaQueryWrapperX<MdmControlCollectItemRel>()
                .in(MdmControlCollectItemRel::getCollectId, mdmCollectIds)).stream().collect(Collectors.groupingBy(MdmControlCollectItemRel::getCollectId));
        for (MdmControlCollect mdmControlCollect : copyMdmControlCollectList) {
            String oldControlId = mdmControlCollect.getPkid();
            mdmControlCollect.setType(MdmControlCollectTypeEnum.meeting.getValue());
            mdmControlCollect.setPkid(null);
            mdmControlCollect.setCreateTime(null);
            mdmControlCollect.setCreator(null);
            mdmControlCollect.setUpdateTime(null);
            mdmControlCollect.setUpdater(null);
            mdmControlCollectService.save(mdmControlCollect);
            List<MdmControlCollectItemRel> mdmControlCollectItemRelList = mdmControlItemListMap.get(oldControlId);
            if (CollUtil.isNotEmpty(mdmControlCollectItemRelList)) {
                mdmControlCollectItemRelList.parallelStream().forEach(e -> {
                    e.setCollectId(mdmControlCollect.getPkid());
                    e.setPkid(null);
                    e.setCreateTime(null);
                    e.setCreator(null);
                    e.setUpdateTime(null);
                    e.setUpdater(null);
                });
            }
        }
        mdmControlCollectItemRelService.saveBatch(new ArrayList<>(mdmControlItemListMap.values().stream().flatMap(Collection::stream).collect(Collectors.toSet())));

        //建立会议与新控制集合关联
        List<MdmControlMeetingRel> controlMeetingRelList = copyMdmControlCollectList.stream().map(collect -> {
            MdmControlMeetingRel mdmControlMeetingRel = new MdmControlMeetingRel();
            mdmControlMeetingRel.setMeetingId(meetingId);
            mdmControlMeetingRel.setCollectId(collect.getPkid());
            mdmControlMeetingRel.setIsActive(false);
            return mdmControlMeetingRel;
        }).collect(Collectors.toList());

        super.saveBatch(controlMeetingRelList);
    }


    @Override
    public void deleteMdmControlMeetingRel(String meetingId, Set<String> mdmCollectIds) {

        if (CollUtil.isEmpty(mdmCollectIds)) {
            return;
        }

        LambdaQueryWrapperX<MdmControlMeetingRel> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.eq(MdmControlMeetingRel::getMeetingId, meetingId);
        wrapperX.in(MdmControlMeetingRel::getCollectId, mdmCollectIds);

        super.remove(wrapperX);

        mdmControlCollectItemRelService.remove(new LambdaQueryWrapperX<MdmControlCollectItemRel>()
                .in(MdmControlCollectItemRel::getCollectId, mdmCollectIds));

    }

    @Override
    public void saveMdmControlActive(String meetingId, String collectId, Boolean active) {

        //取消其他管控
        if(active){
            super.lambdaUpdate().set(MdmControlMeetingRel::getIsActive,false).eq(MdmControlMeetingRel::getMeetingId, meetingId).update();
        }

        MdmControlMeetingRel mdmControlMeetingRel = super.getOne(new LambdaQueryWrapperX<MdmControlMeetingRel>().eq(MdmControlMeetingRel::getMeetingId, meetingId).eq(MdmControlMeetingRel::getCollectId, collectId));
        if (mdmControlMeetingRel != null) {
            mdmControlMeetingRel.setIsActive(active);
            super.updateById(mdmControlMeetingRel);
        }
    }


    @Override
    public void deleteByMeetingIds(Set<String> meetingIds) {
        if (CollUtil.isEmpty(meetingIds)) {
            return;
        }

//        super.deleteByFieldValues(MdmControlMeetingRel.Fields.meetingId, meetingIds);
        super.remove(new LambdaQueryWrapperX<MdmControlMeetingRel>()
                .in(MdmControlMeetingRel::getMeetingId, meetingIds));
    }


    @Override
    public void saveMdmControlMeetingRelFromTemplate(String newMeetingId, String templateMeetingId) {
        List<MdmControlMeetingRel> controlMeetingRelList = this.list(new LambdaQueryWrapperX<MdmControlMeetingRel>().eq(MdmControlMeetingRel::getMeetingId, templateMeetingId));
        Set<String> selectCollectIds = controlMeetingRelList.stream().map(MdmControlMeetingRel::getCollectId).collect(Collectors.toSet());

        List<MdmControlCollect> mdmControlCollectList = mdmControlCollectService.saveCopyMdmControlCollect(selectCollectIds, MdmControlCollectTypeEnum.meeting);
        Map<String, String> mdmControlCollectOldIdMap = mdmControlCollectList.parallelStream().collect(Collectors.toMap(MdmControlCollect::getCopyBeforeId, BaseEntity::getPkid));

        //将关联关系复制一遍，保留激活状态和更新时间
        for (MdmControlMeetingRel mdmControlMeetingRel : controlMeetingRelList) {
            mdmControlMeetingRel.setMeetingId(newMeetingId);
            mdmControlMeetingRel.setCollectId(mdmControlCollectOldIdMap.get(mdmControlMeetingRel.getCollectId()));
            mdmControlMeetingRel.setPkid(null);
            mdmControlMeetingRel.setCreator(null);
            mdmControlMeetingRel.setCreateTime(null);
            mdmControlMeetingRel.setUpdater(null);
        }
        this.saveBatch(controlMeetingRelList);
    }
}