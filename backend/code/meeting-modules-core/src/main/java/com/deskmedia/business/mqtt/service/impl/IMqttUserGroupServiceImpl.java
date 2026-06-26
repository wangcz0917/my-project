package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttUserGroup;
import com.deskmedia.business.mqtt.entity.IMqttUserGroupRel;
import com.deskmedia.business.mqtt.mapper.IMqttUserGroupMapper;
import com.deskmedia.business.mqtt.service.IMqttUserGroupRelService;
import com.deskmedia.business.mqtt.service.IMqttUserGroupService;
import com.deskmedia.utils.StringTools;


import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttUserGroupServiceImpl extends BaseServiceImpl<IMqttUserGroupMapper, IMqttUserGroup> implements IMqttUserGroupService {

    @Resource
    private IMqttUserGroupMapper imqttUserGroupMapper;

    @Resource
    private IMqttUserGroupRelService imqttUserGroupRelService;

    @Override
    public IPage<IMqttUserGroup> findIMqttUserGroupPage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttUserGroup> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttUserGroupMapper.findIMqttUserGroupParams(page, params);
    }

    @Override
    public void deleteIMqttUserGroups(String ids) {
        if (StringUtils.isNotEmpty(ids)) {
            List<String> list = StringTools.converStringToList(ids);
            removeByIds(list);
            //查询需要删除的记录
            List<IMqttUserGroupRel> delList = imqttUserGroupRelService.findRelByGroupAndNodes(list, null);
            if (CollectionUtil.isNotEmpty(delList)) {
                List<String> delIds = delList.stream().map(IMqttUserGroupRel::getPkid).collect(Collectors.toList());
                imqttUserGroupRelService.removeByIds(delIds);
            }
        }
    }
}
