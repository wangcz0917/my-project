package com.deskmedia.business.device.service.impl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.device.entity.EquipmentMonitoringHistory;
import com.deskmedia.business.device.mapper.EquipmentMonitoringHistoryMapper;
import com.deskmedia.business.device.mapper.EquipmentMonitoringMapper;
import com.deskmedia.business.device.service.EquipmentMonitoringHistoryService;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class EquipmentMonitoringHistoryServiceImpl extends BaseServiceImpl<EquipmentMonitoringHistoryMapper, EquipmentMonitoringHistory> implements EquipmentMonitoringHistoryService {

    @Autowired
    private EquipmentMonitoringMapper equipmentMonitoringMapper;

    @Autowired
    private EquipmentMonitoringHistoryMapper equipmentMonitoringHistoryMapper;

    @Override
    public IPage<EquipmentMonitoringHistory> findPage(JSONObject params, int pageNumber, Integer rows) {
        IPage<EquipmentMonitoringHistory> page = new Page<>(pageNumber, rows);
        IPage<EquipmentMonitoringHistory> list = equipmentMonitoringHistoryMapper.findPageByParams(page, params);
        list.getRecords().stream().forEach(equMonitoringHistory -> {
            equMonitoringHistory.setFillTimeStr(DateUtil.format(equMonitoringHistory.getFillTime(), ConstKit.DEFAULT_DATE_SECOND_FORMAT));
        });
        return list;
    }

    @Override
    public void deleteEqumonitoringhistoryByDay(Integer day) {
        equipmentMonitoringHistoryMapper.deleteEqumonitoringhistoryByDay(day);
    }

    @Override
    public Integer equmonitoringhistoryCount(Integer day) {
        return equipmentMonitoringHistoryMapper.equmonitoringhistoryOuttimeCount(day);
    }
}
