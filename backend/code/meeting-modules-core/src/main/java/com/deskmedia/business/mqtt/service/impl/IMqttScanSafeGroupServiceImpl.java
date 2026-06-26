package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttScanSafeGroup;
import com.deskmedia.business.mqtt.entity.IMqttScanSafeGroupRel;
import com.deskmedia.business.mqtt.mapper.IMqttScanSafeGroupMapper;
import com.deskmedia.business.mqtt.service.IMqttScanSafeGroupRelService;
import com.deskmedia.business.mqtt.service.IMqttScanSafeGroupService;
import com.deskmedia.enumer.IMqttScanSafeTypeEnum;
import com.deskmedia.utils.StringTools;


import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttScanSafeGroupServiceImpl extends BaseServiceImpl<IMqttScanSafeGroupMapper, IMqttScanSafeGroup> implements IMqttScanSafeGroupService {

    @Resource
    private IMqttScanSafeGroupMapper imqttScanSafeGroupMapper;

    @Resource
    private IMqttScanSafeGroupRelService imqttScanSafeGroupRelService;

    @Override
    public IPage<IMqttScanSafeGroup> findIMqttScanSafeGroupPage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttScanSafeGroup> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        IPage<IMqttScanSafeGroup> list = imqttScanSafeGroupMapper.findIMqttScanSafeGroupParams(page, params);
        //组装安全扫描名字
        Map<String, String> mapBlueToothName = new HashMap<>();
        Map<String, String> mapWifiName = new HashMap<>();
        if (CollectionUtil.isNotEmpty(list.getRecords())) {
            //查询分组下的安全扫描
            List<IMqttScanSafeGroup> scanList = imqttScanSafeGroupMapper.findGroupRelScanSafe(list.getRecords().stream().map(IMqttScanSafeGroup::getPkid).collect(Collectors.toList()));
            //组装安全扫描名字
            mapBlueToothName = scanList.stream().filter(iMqttScanSafeGroup -> (iMqttScanSafeGroup != null && iMqttScanSafeGroup.getImqttScanSafe() != null && iMqttScanSafeGroup.getImqttScanSafe().getType().equals(IMqttScanSafeTypeEnum.BLUETOOTH.getCode()))).collect(Collectors.toMap(group -> "id" + group.getPkid(), group -> group.getImqttScanSafe().getName(), (val1, val2) -> val1 + "，" + val2));
            mapWifiName = scanList.stream().filter(iMqttScanSafeGroup -> (iMqttScanSafeGroup != null && iMqttScanSafeGroup.getImqttScanSafe() != null && iMqttScanSafeGroup.getImqttScanSafe().getType().equals(IMqttScanSafeTypeEnum.WIFI.getCode()))).collect(Collectors.toMap(group -> "id" + group.getPkid(), group -> group.getImqttScanSafe().getName(), (val1, val2) -> val1 + "，" + val2));
        }
        Map<String, String> finalMapBlueToothName = mapBlueToothName;
        Map<String, String> finalMapWifiName = mapWifiName;
        list.getRecords().stream().map(group -> {
            group.setBluetoothNames(finalMapBlueToothName.get("id" + group.getPkid()));
            group.setWifiNames(finalMapWifiName.get("id" + group.getPkid()));
            return group;
        }).collect(Collectors.toList());
        return list;
    }

    @Override
    public void deleteIMqttScanSafeGroups(String ids) {
        deleteIMqttScanSafeGroups(ids, null);
    }

    @Override
    public void deleteIMqttScanSafeGroupRelByGroups(String ids) {
        deleteIMqttScanSafeGroups(ids, false);
    }

    /**
     * 删除
     *
     * @param ids
     * @param singleDel:null默认，true：只删分组。false：只删组内记录
     */
    public void deleteIMqttScanSafeGroups(String ids, Boolean singleDel) {
        if (StringUtils.isNotEmpty(ids)) {
            List<String> list = StringTools.converStringToList(ids);
            if (singleDel == null || singleDel) {
                removeByIds(list);
            }
            if (singleDel == null || !singleDel) {
                //查询需要删除的记录
                List<IMqttScanSafeGroupRel> delList = imqttScanSafeGroupRelService.findRelByGroupAndScans(list, null);
                if (CollectionUtil.isNotEmpty(delList)) {
                    List<String> delIds = delList.stream().map(IMqttScanSafeGroupRel::getPkid).collect(Collectors.toList());
                    imqttScanSafeGroupRelService.removeByIds(delIds);
                }
            }
        }
    }
}
