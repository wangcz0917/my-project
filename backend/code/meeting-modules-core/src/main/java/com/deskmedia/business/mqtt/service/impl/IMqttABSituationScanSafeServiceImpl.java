package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttABSituationScanSafe;
import com.deskmedia.business.mqtt.entity.IMqttScanSafe;
import com.deskmedia.business.mqtt.mapper.IMqttABSituationScanSafeMapper;
import com.deskmedia.business.mqtt.service.IMqttABSituationScanSafeService;
import com.deskmedia.business.mqtt.service.IMqttScanSafeService;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created on 2023/4/25.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttABSituationScanSafeServiceImpl extends BaseServiceImpl<IMqttABSituationScanSafeMapper, IMqttABSituationScanSafe> implements IMqttABSituationScanSafeService {

    @Resource
    private IMqttABSituationScanSafeMapper imqttABSituationScanSafeMapper;
    @Autowired
    private IMqttScanSafeService imqttScanSafeService;

    @Override
    public IPage<IMqttABSituationScanSafe> findIMqttABSituationScanSafePage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttABSituationScanSafe> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttABSituationScanSafeMapper.findIMqttABSituationScanSafeParams(page, params);
    }

    @Override
    public List<IMqttABSituationScanSafe> findRelBySituationsAndScanSafes(List<String> situationIds, List<String> scanSafeIds) {
        if (CollectionUtil.isEmpty(situationIds) && CollectionUtil.isEmpty(scanSafeIds)) {
            return new ArrayList<>();
        }
        return imqttABSituationScanSafeMapper.findRelBySituationsAndScanSafes(situationIds, scanSafeIds);
    }

    @Override
    public void deleteRelBySituationsAndScanSafes(List<String> situationIds, List<String> scanSafeIds) {
        //查询需要删除的记录
        List<IMqttABSituationScanSafe> delList = findRelBySituationsAndScanSafes(situationIds, scanSafeIds);
        //先删除所有终端关联
        if (CollectionUtil.isNotEmpty(delList)) {
            List<String> delIds = delList.stream().map(IMqttABSituationScanSafe::getPkid).collect(Collectors.toList());
            removeByIds(delIds);
        }
    }

    @Override
    public void saveRelBySituationAndScanSafes(String situation, String scanSafeIds) {
        List<IMqttABSituationScanSafe> list = new ArrayList<>();
        if (situation != null && StringUtils.isNotEmpty(scanSafeIds)) {
            //当前场景下安全扫描
            List<IMqttABSituationScanSafe> thisSituation = findRelBySituationsAndScanSafes(Collections.singletonList(situation), null);
            List<String> situationScanSafeList = thisSituation.stream().map(IMqttABSituationScanSafe::getScanSafeId).collect(Collectors.toList());
            //开始处理scanSafeId
            String[] scanSafeIdArray = scanSafeIds.split(",");
            //去重转int
            List<String> scanSafeIdList = Arrays.stream(scanSafeIdArray).distinct().map(id -> String.valueOf(id)).collect(Collectors.toList());
            //传入的扫描是否可以添加
            List<IMqttScanSafe> scanSafeList = imqttScanSafeService.findByIds(scanSafeIdList);
            if (CollectionUtil.isNotEmpty(scanSafeList)) {
                scanSafeIdList = scanSafeList.stream().map(IMqttScanSafe::getPkid).collect(Collectors.toList());
                for (String id : scanSafeIdList) {
                    //如果是组员
                    if (situationScanSafeList.contains(id)) {
                        continue;
                    }
                    IMqttABSituationScanSafe rel = new IMqttABSituationScanSafe();
                    rel.setScanSafeId(id);
                    rel.setSituationId(situation);
                    list.add(rel);
                }
            }
        }
        if (list.size() > 0) {
            //保存
            saveBatch(list);
        }
    }

    @Override
    public void deleteSituScanSafeList(List<String> situationIds, List<String> scanSafeIds) {
        imqttABSituationScanSafeMapper.deleteSituScanSafeList(situationIds, scanSafeIds);
    }
}
