package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.entity.MeetingDatumCatalogue;
import com.deskmedia.business.meeting.mapper.MeetingDatumCatalogueMapper;
import com.deskmedia.business.meeting.service.MeetingDatumCatalogueService;
import com.deskmedia.business.meeting.service.MeetingDatumService;
import com.deskmedia.dto.MeetingDatumCatalogueDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MeetingDatumCatalogueServiceImpl extends BaseServiceImpl<MeetingDatumCatalogueMapper, MeetingDatumCatalogue> implements MeetingDatumCatalogueService {

    @Autowired
    private MeetingDatumCatalogueMapper meetingDatumCatalogueMapper;
    @Autowired
    private MeetingDatumService meetingDatumService;

    @Override
    public List<MeetingDatumCatalogue> findListByParams(Map<String, Object> params) {
        return meetingDatumCatalogueMapper.findListByParams(params);
    }

    @Override
    public List<MeetingDatumCatalogue> findListByMeetingDatumCatalogueDTO(MeetingDatumCatalogueDTO meetingDatumCatalogueDTO) {
        return meetingDatumCatalogueMapper.findListByMeetingDatumCatalogueDTO(meetingDatumCatalogueDTO);
    }

    @Override
    public List<MeetingDatumCatalogue> saveMeetingDatumCatalogueByPaths(String meetingId, String topicId, String parentCatalogueId, List<String> cataloguesPaths) {

        if (CollUtil.isEmpty(cataloguesPaths)) {
            return new ArrayList<>();
        }

        MeetingDatumCatalogue parentMeetingDatumCatalogue = super.getById(parentCatalogueId);
        //没有上级目录，直接从从顶级目录开始
        if (parentMeetingDatumCatalogue == null) {
            parentMeetingDatumCatalogue = new MeetingDatumCatalogue();
            parentMeetingDatumCatalogue.setPkid(MeetingDatumCatalogue.LEVEL_PARENT_ID);
            parentMeetingDatumCatalogue.setPath("");
        }

        //按顺序创建目录
        List<MeetingDatumCatalogue> meetingDatumCatalogues = new ArrayList<>();
        for (String catalogueTitle : cataloguesPaths) {
            MeetingDatumCatalogue existMeetingDatumCatalogue = super.getOne(new LambdaQueryWrapperX<MeetingDatumCatalogue>()
                    .eq(MeetingDatumCatalogue::getMeetingId, meetingId)
                    .eq(MeetingDatumCatalogue::getTopicId, topicId)
                    .eq(MeetingDatumCatalogue::getParentId, parentMeetingDatumCatalogue.getPkid())
                    .eq(MeetingDatumCatalogue::getTitle, catalogueTitle));
            if (existMeetingDatumCatalogue == null) {
                MeetingDatumCatalogue meetingDatumCatalogue = new MeetingDatumCatalogue();
                meetingDatumCatalogue.setMeetingId(meetingId);
                meetingDatumCatalogue.setTopicId(topicId);
                meetingDatumCatalogue.setParentId(parentMeetingDatumCatalogue.getPkid());
                meetingDatumCatalogue.setTitle(catalogueTitle);
                meetingDatumCatalogue.setPath(parentMeetingDatumCatalogue.getPath() + "/" + parentMeetingDatumCatalogue.getPkid());

                //设置排序号
//                MeetingDatumCatalogue meetingDatumCatalogueCountParam = new MeetingDatumCatalogue();
//                meetingDatumCatalogueCountParam.setMeetingId(meetingId);
//                meetingDatumCatalogueCountParam.setTopicId(topicId);
//                meetingDatumCatalogueCountParam.setParentId(parentMeetingDatumCatalogue.getPkid());
                long brotherTotal = super.count(new LambdaQueryWrapperX<MeetingDatumCatalogue>()
                        .eq(MeetingDatumCatalogue::getMeetingId, meetingId)
                        .eq(MeetingDatumCatalogue::getTopicId, topicId)
                        .eq(MeetingDatumCatalogue::getParentId, parentMeetingDatumCatalogue.getPkid()));
                meetingDatumCatalogue.setSort((int) ++brotherTotal);

                super.save(meetingDatumCatalogue);
                //做下一个元素的上级目录
                parentMeetingDatumCatalogue = meetingDatumCatalogue;
                meetingDatumCatalogues.add(meetingDatumCatalogue);
            } else {
                //做下一个元素的上级目录
                parentMeetingDatumCatalogue = existMeetingDatumCatalogue;
                meetingDatumCatalogues.add(existMeetingDatumCatalogue);
            }

        }
        return meetingDatumCatalogues;
    }


    @Override
    public List<MeetingDatumCatalogue> findChildList(String catalogueId, String topicId) {
        return meetingDatumCatalogueMapper.findChildList(catalogueId, topicId);
    }


    @Override
    public void deleteByIds(HashSet<String> ids) {

        if (CollUtil.isEmpty(ids)) {
            return;
        }

        //获取目录的子目录
        Set<String> childIds = ids.parallelStream().flatMap(e -> this.findChildList(e, null).stream().map(BaseEntity::getPkid)).collect(Collectors.toSet());
        ids.addAll(childIds);

//        Weekend<MeetingDatum> meetingDatumWeekend = Weekend.of(MeetingDatum.class);
//        WeekendCriteria<MeetingDatum, Object> meetingDatumObjectWeekendCriteria = meetingDatumWeekend.weekendCriteria();
//        meetingDatumObjectWeekendCriteria.andIn(MeetingDatum::getCatalogueId, ids);
        List<MeetingDatum> meetingDatumList = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                .in(MeetingDatum::getCatalogueId, ids));
        Set<String> meetingDatumIds = meetingDatumList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        meetingDatumService.deleteByIds(meetingDatumIds);
        super.removeByIds(ids);
    }

    @Override
    public void updateSort(String id, String targetId) {

        synchronized (this) {

            MeetingDatumCatalogue catalogue = super.getById(id);
            MeetingDatumCatalogue targetCatalogue = super.getById(targetId);
            Boolean moveUp = targetCatalogue.getSort() < catalogue.getSort();
            Integer startSort;
            Integer endSort;
            String operator;
            if (moveUp) {
                operator = "+";
                startSort = targetCatalogue.getSort();
                endSort = catalogue.getSort();
            } else {
                operator = "-";
                startSort = catalogue.getSort();
                endSort = targetCatalogue.getSort();
            }
            meetingDatumCatalogueMapper.updateSort(catalogue.getTopicId(), catalogue.getParentId(), startSort, endSort, operator);
            catalogue.setSort(targetCatalogue.getSort());
            super.updateById(catalogue);

        }
    }

    @Override
    public void saveMeetingDatumCatalogue(MeetingDatumCatalogue catalogue) {

        if (BaseEntity.validPrimaryKey(catalogue.getPkid())) {
            super.updateById(catalogue);
        } else {
            super.save(catalogue);
        }
    }
}
