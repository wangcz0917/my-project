package com.deskmedia.business.mqtt.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttMdmGroup;
import com.deskmedia.business.mqtt.mapper.IMqttMdmGroupMapper;
import com.deskmedia.business.mqtt.service.IMqttMdmGroupService;
import com.deskmedia.utils.StringTools;


import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttMdmGroupServiceImpl extends BaseServiceImpl<IMqttMdmGroupMapper, IMqttMdmGroup> implements IMqttMdmGroupService {

    @Resource
    private IMqttMdmGroupMapper imqttMdmGroupMapper;

    @Override
    public IPage<IMqttMdmGroup> findIMqttMdmGroupPage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttMdmGroup> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttMdmGroupMapper.findIMqttMdmGroupParams(page, params);
    }

    @Override
    public void deleteIMqttMdmGroups(String ids) {
        if (StringUtils.isNotEmpty(ids)) {
            removeByIds(StringTools.convertString2List(ids));
        }
    }
}
