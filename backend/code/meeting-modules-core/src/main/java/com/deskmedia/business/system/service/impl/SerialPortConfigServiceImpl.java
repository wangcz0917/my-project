package com.deskmedia.business.system.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.room.entity.RoomSerialPortRel;
import com.deskmedia.business.room.mapper.RoomSerialPortRelMapper;
import com.deskmedia.business.system.entity.SerialPortConfig;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.mapper.SerialPortConfigMapper;
import com.deskmedia.business.system.service.SerialPortConfigService;


import com.deskmedia.enumer.ConfigEncoding;
import com.deskmedia.enumer.ConfigType;
import com.deskmedia.enumer.ConfigUse;
import com.deskmedia.enumer.ConfigEncoding;
import com.deskmedia.enumer.ConfigUse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class SerialPortConfigServiceImpl extends BaseServiceImpl<SerialPortConfigMapper, SerialPortConfig> implements SerialPortConfigService {


    @Autowired
    private SerialPortConfigMapper serialPortConfigMapper;
    @Autowired
    private RoomSerialPortRelMapper roomSerialPortRelMapper;

    @Override
    public void delAll(ArrayList<SerialPortConfig> serialPortConfig) {
        if (CollectionUtils.isEmpty(serialPortConfig)) {
            return;
        }
        for (SerialPortConfig findSerialPortConfig : serialPortConfig) {
//            RoomSerialPortRel roomSerialPortRel = new RoomSerialPortRel();
//            roomSerialPortRel.setSerialPortId(findSerialPortConfig.getPkid());
            roomSerialPortRelMapper.delete(new LambdaQueryWrapperX<RoomSerialPortRel>()
                    .eq(RoomSerialPortRel::getSerialPortId, findSerialPortConfig.getPkid()));
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("list", serialPortConfig);
        serialPortConfigMapper.delAll(param);
    }

    @Override
    public IPage<SerialPortConfig> queryFuzzyPageListByWhere(JSONObject params, int pageNo, int pageSize) {
        IPage<SerialPortConfig> page = new Page<>(pageNo, pageSize);
        return serialPortConfigMapper.selectFuzzyName(page, params);
    }

    @Override
    public Integer modifySerialPortDefaultValue() {
        return serialPortConfigMapper.modifySerialPortDefaultValue();
    }


    @Override
    public void initDefaultSerialPortConfigData() {

        List<Integer> defaultSerialPortUseList = new ArrayList<>();
        defaultSerialPortUseList.add(ConfigUse.rise.getValue());
        defaultSerialPortUseList.add(ConfigUse.table.getValue());
        defaultSerialPortUseList.add(ConfigUse.straw.getValue());

        List<SerialPortConfig> existDefaultSerialPortList = super.list(new LambdaQueryWrapperX<SerialPortConfig>().in(SerialPortConfig::getUses, defaultSerialPortUseList));
        List<Integer> existDefaultSerialPortUseList = existDefaultSerialPortList.stream().map(SerialPortConfig::getUses).collect(Collectors.toList());
        List<SerialPortConfig> addDefaultSerialPortList = new ArrayList<>();

        if (!existDefaultSerialPortUseList.contains(ConfigUse.rise.getValue())) {
            SerialPortConfig serialPortConfig = new SerialPortConfig();
            serialPortConfig.setName("控制升降机");
            serialPortConfig.setUses(ConfigUse.rise.getValue());
            serialPortConfig.setType(1);
            serialPortConfig.setEncoding(ConfigEncoding.UTF8.getValue());
            serialPortConfig.setPort("11");
            serialPortConfig.setIsDefault(1);
            serialPortConfig.setIsEnable(1);
            addDefaultSerialPortList.add(serialPortConfig);
        }


        if (!existDefaultSerialPortUseList.contains(ConfigUse.table.getValue())) {
            SerialPortConfig serialPortConfig = new SerialPortConfig();
            serialPortConfig.setName("控制桌牌");
            serialPortConfig.setUses(ConfigUse.table.getValue());
            serialPortConfig.setType(2);
            serialPortConfig.setEncoding(ConfigEncoding.DEFAULT.getValue());
            serialPortConfig.setPort("12");
            serialPortConfig.setIsDefault(1);
            serialPortConfig.setIsEnable(1);
            addDefaultSerialPortList.add(serialPortConfig);
        }


        if (!existDefaultSerialPortUseList.contains(ConfigUse.straw.getValue())) {
            SerialPortConfig serialPortConfig = new SerialPortConfig();
            serialPortConfig.setName("控制麦秆");
            serialPortConfig.setUses(ConfigUse.straw.getValue());
            serialPortConfig.setType(1);
            serialPortConfig.setEncoding(ConfigEncoding.DEFAULT.getValue());
            serialPortConfig.setPort("13");
            serialPortConfig.setIsDefault(1);
            serialPortConfig.setIsEnable(1);
            addDefaultSerialPortList.add(serialPortConfig);
        }


        super.saveBatch(addDefaultSerialPortList);
    }
}
