package com.deskmedia.business.system.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.room.entity.RoomTcpRel;
import com.deskmedia.business.room.service.RoomTcpRelService;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.mapper.TcpConfigMapper;
import com.deskmedia.business.system.service.TcpConfigService;


import com.deskmedia.enumer.ConfigEncoding;
import com.deskmedia.enumer.ConfigType;
import com.deskmedia.enumer.ConfigUse;
import com.deskmedia.enumer.ConfigEncoding;
import com.deskmedia.enumer.ConfigType;
import com.deskmedia.enumer.ConfigUse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TcpConfigServiceImpl extends BaseServiceImpl<TcpConfigMapper, TcpConfig> implements TcpConfigService {


    @Autowired
    private TcpConfigMapper tcpConfigMapper;
    @Autowired
    private RoomTcpRelService roomTcpRelService;

    @Override
    public void delAll(ArrayList<TcpConfig> tcpConfig) {

        Set<String> ids = tcpConfig.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(tcpConfig)) {
            return;
        }

        roomTcpRelService.remove(new LambdaQueryWrapperX<RoomTcpRel>()
                .in(RoomTcpRel::getTcpId, ids));
        super.removeByIds(ids);
    }

    @Override
    public List<TcpConfig> findRoomTCPConfig(String roomId, Integer use) {
        List<TcpConfig> tcpConfigs = tcpConfigMapper.findTCPConfigsByRoom(roomId, use);
        if (tcpConfigs == null || tcpConfigs.isEmpty()) {
            tcpConfigs = tcpConfigMapper.findDefaultTCPConfig(use);
        }
        return tcpConfigs;
    }

    @Override
    public IPage<TcpConfig> queryFuzzyPageListByWhere(JSONObject params, int pageNo, int pageSize) {
        IPage<TcpConfig> page = new Page<>(pageNo, pageSize);
        return tcpConfigMapper.selectFuzzyName(page, params);
    }

    @Override
    public Integer modifyTcpDefaultValue() {
        return tcpConfigMapper.modifyTcpDefaultValue();
    }


    @Override
    public void initDefaultTcpConfigData() {

        List<Integer> defaultTcpUseList = new ArrayList<>();
        defaultTcpUseList.add(ConfigUse.rise.getValue());
        defaultTcpUseList.add(ConfigUse.table.getValue());
        defaultTcpUseList.add(ConfigUse.straw.getValue());
        defaultTcpUseList.add(ConfigUse.schedule.getValue());
        defaultTcpUseList.add(ConfigUse.matrix.getValue());
        defaultTcpUseList.add(ConfigUse.speakHost.getValue());
        defaultTcpUseList.add(ConfigUse.screenMike.getValue());

        List<TcpConfig> existDefaultTcpList = super.list(new LambdaQueryWrapperX<TcpConfig>().in(TcpConfig::getUses, defaultTcpUseList));
        List<Integer> existDefaultTcpUseList = existDefaultTcpList.stream().map(TcpConfig::getUses).collect(Collectors.toList());
        List<TcpConfig> addDefaultTcpList = new ArrayList<>();

        if (!existDefaultTcpUseList.contains(ConfigUse.rise.getValue())) {
            TcpConfig tcpConfig = new TcpConfig();
            tcpConfig.setName("控制升降机");
            tcpConfig.setUses(ConfigUse.rise.getValue());
            tcpConfig.setType(ConfigType.network_to_serial_port.getValue());
            tcpConfig.setEncoding(ConfigEncoding.HEX.getValue());
            tcpConfig.setIp("192.168.88.141");
            tcpConfig.setPort(10006);
            tcpConfig.setIsDefault(1);
            tcpConfig.setIsEnable(1);
            addDefaultTcpList.add(tcpConfig);
        }


        if (!existDefaultTcpUseList.contains(ConfigUse.table.getValue())) {
            TcpConfig tcpConfig = new TcpConfig();
            tcpConfig.setName("控制桌牌");
            tcpConfig.setUses(ConfigUse.table.getValue());
            tcpConfig.setType(ConfigType.network_to_serial_port.getValue());
            tcpConfig.setEncoding(ConfigEncoding.HEX.getValue());
            tcpConfig.setIp("192.168.88.142");
            tcpConfig.setPort(10006);
            tcpConfig.setIsDefault(0);
            tcpConfig.setIsEnable(1);
            addDefaultTcpList.add(tcpConfig);
        }


        if (!existDefaultTcpUseList.contains(ConfigUse.straw.getValue())) {
            TcpConfig tcpConfig = new TcpConfig();
            tcpConfig.setName("控制麦秆");
            tcpConfig.setUses(ConfigUse.straw.getValue());
            tcpConfig.setType(ConfigType.network_to_serial_port.getValue());
            tcpConfig.setEncoding(ConfigEncoding.HEX.getValue());
            tcpConfig.setIp("192.168.88.143");
            tcpConfig.setPort(10006);
            tcpConfig.setIsDefault(0);
            tcpConfig.setIsEnable(1);
            addDefaultTcpList.add(tcpConfig);
        }


        if (!existDefaultTcpUseList.contains(ConfigUse.schedule.getValue())) {
            TcpConfig tcpConfig = new TcpConfig();
            tcpConfig.setName("控制关机");
            tcpConfig.setUses(ConfigUse.schedule.getValue());
            tcpConfig.setType(ConfigType.service.getValue());
            tcpConfig.setEncoding(ConfigEncoding.ASCII.getValue());
            tcpConfig.setIp("192.168.88.3");
            tcpConfig.setPort(2013);
            tcpConfig.setIsDefault(0);
            tcpConfig.setIsEnable(1);
            addDefaultTcpList.add(tcpConfig);
        }


        if (!existDefaultTcpUseList.contains(ConfigUse.matrix.getValue())) {

            TcpConfig tcpConfig = new TcpConfig();
            tcpConfig.setName("控制矩阵");
            tcpConfig.setUses(ConfigUse.matrix.getValue());
            tcpConfig.setType(ConfigType.network_to_serial_port.getValue());
            tcpConfig.setEncoding(ConfigEncoding.ASCII.getValue());
            tcpConfig.setIp("192.168.88.144");
            tcpConfig.setPort(10006);
            tcpConfig.setIsDefault(0);
            tcpConfig.setIsEnable(1);
            addDefaultTcpList.add(tcpConfig);
        }


        if (!existDefaultTcpUseList.contains(ConfigUse.speakHost.getValue())) {
            TcpConfig tcpConfig = new TcpConfig();
            tcpConfig.setName("控制发言主机");
            tcpConfig.setUses(ConfigUse.speakHost.getValue());
            tcpConfig.setType(ConfigType.network_to_serial_port.getValue());
            tcpConfig.setEncoding(ConfigEncoding.HEX.getValue());
            tcpConfig.setIp("192.168.88.145");
            tcpConfig.setPort(10006);
            tcpConfig.setIsDefault(0);
            tcpConfig.setIsEnable(1);
            addDefaultTcpList.add(tcpConfig);
        }


        if (!existDefaultTcpUseList.contains(ConfigUse.screenMike.getValue())) {
            TcpConfig tcpConfig = new TcpConfig();
            tcpConfig.setName("升降器和麦秆共用升降配置");
            tcpConfig.setUses(ConfigUse.screenMike.getValue());
            tcpConfig.setType(ConfigType.network_to_serial_port.getValue());
            tcpConfig.setEncoding(ConfigEncoding.HEX.getValue());
            tcpConfig.setIp("192.168.88.146");
            tcpConfig.setPort(10006);
            tcpConfig.setIsDefault(0);
            tcpConfig.setIsEnable(1);
            addDefaultTcpList.add(tcpConfig);
        }

        super.saveBatch(addDefaultTcpList);
    }
}
