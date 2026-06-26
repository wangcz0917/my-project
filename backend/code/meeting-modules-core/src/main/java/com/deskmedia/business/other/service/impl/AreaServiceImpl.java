package com.deskmedia.business.other.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.room.entity.Area;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.mapper.AreaMapper;
import com.deskmedia.business.room.service.AreaService;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author: huangjh
 * @date: 2019/4/9 13:15
 */
@Service
public class AreaServiceImpl extends BaseServiceImpl<AreaMapper, Area> implements AreaService {

    @Autowired
    private AreaMapper areaMapper;
    @Autowired
    private BoardroomService boardroomService;


    @Override
    public List<Area> findListByParams(Map<String, Object> params) {
        return areaMapper.findListByParams(params);
    }


    @Override
    public void delete(Set<String> ids) {

        //删除会议室楼层使用情况
//        List<Boardroom> boardroomList = boardroomService.findByFieldValues(Boardroom.Fields.areaId, ids);
        List<Boardroom> boardroomList = boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                .in(Boardroom::getAreaId, ids));
        for (Boardroom boardroom : boardroomList) {
            boardroom.setAreaId(null);
            boardroomService.updateById(boardroom);
        }

        super.removeByIds(ids);
    }



    @Override
    public void updateSort(List<String> sordedAreaIds) {

        if (CollUtil.isEmpty(sordedAreaIds)) {
            return;
        }


        Map<String, Area> mapArea = super.getMapByIds(sordedAreaIds);
        if (CollUtil.isEmpty(mapArea)) {
            return;
        }

        int startSort = 1;


        for (String areaId : sordedAreaIds) {
            Area area = mapArea.get(areaId);
            if (area == null) {
                continue;
            }
            area.setSort(startSort++);
            super.updateById(area);
        }
    }
}