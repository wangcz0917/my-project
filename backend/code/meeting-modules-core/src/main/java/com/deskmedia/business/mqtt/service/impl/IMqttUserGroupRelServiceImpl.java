package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttUserGroupRel;
import com.deskmedia.business.mqtt.mapper.IMqttUserGroupRelMapper;
import com.deskmedia.business.mqtt.service.IMqttUserGroupRelService;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import com.deskmedia.business.user.service.BorrowReturnRegisterService;
import com.deskmedia.enumer.BorrowReturnRegisterStatusEnum;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttUserGroupRelServiceImpl extends BaseServiceImpl<IMqttUserGroupRelMapper, IMqttUserGroupRel> implements IMqttUserGroupRelService {

    @Resource
    private IMqttUserGroupRelMapper imqttUserGroupRelMapper;
    @Autowired
    private BorrowReturnRegisterService borrowReturnRegisterService;

    @Override
    public IPage<IMqttUserGroupRel> findIMqttUserGroupRelPage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttUserGroupRel> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttUserGroupRelMapper.findIMqttUserGroupRelParams(page, params);
    }

    @Override
    public List<IMqttUserGroupRel> findRelByGroupAndNodes(List<String> groupIds, List<String> nodeIds) {
        if (CollectionUtil.isEmpty(groupIds) && CollectionUtil.isEmpty(nodeIds)) {
            return new ArrayList<>();
        }
        return imqttUserGroupRelMapper.findRelByGroupAndNodes(groupIds, nodeIds);
    }

    @Override
    public void saveRelByGroupAndNodes(String groupId, String nodeIds) {
        List<IMqttUserGroupRel> list = new ArrayList<>();
        if (groupId != null && StringUtils.isNotEmpty(nodeIds)) {
            //当前组员
            List<IMqttUserGroupRel> thisGroup = findRelByGroupAndNodes(Arrays.asList(groupId), null);
            List<String> groupRelNodeIdList = thisGroup.stream().map(IMqttUserGroupRel::getNodeId).collect(Collectors.toList());
            //开始处理userId
            String[] nodeIdArray = nodeIds.split(",");
            //去重转int
            List<String> nodeIdList = Arrays.stream(nodeIdArray).distinct().collect(Collectors.toList());
            //传入的终端是否已领用
            List<BorrowReturnRegister> inBorrow = borrowReturnRegisterService.selectRecordsByNodes(BorrowReturnRegisterStatusEnum.inborrow.getValue(), Arrays.asList(nodeIdArray));
            if (CollectionUtil.isNotEmpty(inBorrow)) {
                List<String> checkBorrowNodeList = inBorrow.stream().map(BorrowReturnRegister::getNodeId).collect(Collectors.toList());
                for (String id : nodeIdList) {
                    //如果是组员
                    if (groupRelNodeIdList.contains(id)) {
                        continue;
                    }
                    //已领用的才能使用
                    if (checkBorrowNodeList.contains(id)) {
                        IMqttUserGroupRel rel = new IMqttUserGroupRel();
                        rel.setNodeId(id);
                        rel.setGroupId(groupId);
                        list.add(rel);
                    }
                }
            }
        }
        if (list.size() > 0) {
            //保存
            saveBatch(list);
        }
    }

    @Override
    public void deleteUserGroupRelList(List<String> nodeIds) {
        imqttUserGroupRelMapper.deleteUserGroupRelList(nodeIds);
    }
}
