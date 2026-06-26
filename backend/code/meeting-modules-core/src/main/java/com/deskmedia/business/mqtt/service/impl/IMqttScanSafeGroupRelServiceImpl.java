package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttScanSafe;
import com.deskmedia.business.mqtt.entity.IMqttScanSafeGroupRel;
import com.deskmedia.business.mqtt.mapper.IMqttScanSafeGroupRelMapper;
import com.deskmedia.business.mqtt.service.IMqttScanSafeGroupRelService;
import com.deskmedia.business.mqtt.service.IMqttScanSafeService;


import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created on 2023/4/19.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttScanSafeGroupRelServiceImpl extends BaseServiceImpl<IMqttScanSafeGroupRelMapper, IMqttScanSafeGroupRel> implements IMqttScanSafeGroupRelService {

    @Resource
    private IMqttScanSafeGroupRelMapper imqttScanSafeGroupRelMapper;

    @Resource
    private IMqttScanSafeService imqttScanSafeService;

    @Override
    public IPage<IMqttScanSafeGroupRel> findIMqttScanSafeGroupRelPage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttScanSafeGroupRel> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttScanSafeGroupRelMapper.findIMqttScanSafeGroupRelParams(page, params);
    }

    @Override
    public List<IMqttScanSafeGroupRel> findRelByGroupAndScans(List<String> groupIds, List<String> scanSafeIds) {
        if (CollectionUtil.isEmpty(groupIds) && CollectionUtil.isEmpty(scanSafeIds)) {
            return new ArrayList<>();
        }
        return imqttScanSafeGroupRelMapper.findRelByGroupAndScans(groupIds, scanSafeIds);
    }

    @Override
    public void saveRelByGroupAndScans(String groupId, String scanSafeIds) {
        List<IMqttScanSafeGroupRel> list = new ArrayList<>();
        if (groupId != null && StringUtils.isNotEmpty(scanSafeIds)) {
            //当前组员
            List<IMqttScanSafeGroupRel> thisGroup = findRelByGroupAndScans(Arrays.asList(groupId), null);
            List<String> groupRelScanSafeIdList = thisGroup.stream().map(IMqttScanSafeGroupRel::getScanSafeId).collect(Collectors.toList());
            //开始处理参数：scanSafeId
            List<String> scanSafeIdList = Arrays.stream(scanSafeIds.split(",")).distinct().collect(Collectors.toList());
            //传入的扫描是否可以添加
            List<IMqttScanSafe> scanSafeList = imqttScanSafeService.findByIds(scanSafeIdList);
            if (CollectionUtil.isNotEmpty(scanSafeList)) {
                scanSafeIdList = scanSafeList.stream().map(IMqttScanSafe::getPkid).collect(Collectors.toList());
                for (String id : scanSafeIdList) {
                    //如果是组员
                    if (groupRelScanSafeIdList.contains(id)) {
                        continue;
                    }
                    IMqttScanSafeGroupRel rel = new IMqttScanSafeGroupRel();
                    rel.setScanSafeId(id);
                    rel.setGroupId(groupId);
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
    public void deleteScanSafeGroupRelList(List<String> scanSafeIds) {
        imqttScanSafeGroupRelMapper.deleteScanSafeGroupRelList(scanSafeIds);
    }
}
