package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttABSituationNode;
import com.deskmedia.business.mqtt.mapper.IMqttABSituationNodeMapper;
import com.deskmedia.business.mqtt.service.IMqttABSituationNodeService;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import com.deskmedia.business.user.service.BorrowReturnRegisterService;
import com.deskmedia.enumer.BorrowReturnRegisterStatusEnum;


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
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttABSituationNodeServiceImpl extends BaseServiceImpl<IMqttABSituationNodeMapper, IMqttABSituationNode> implements IMqttABSituationNodeService {

    @Resource
    private IMqttABSituationNodeMapper imqttABSituationNodeMapper;
    @Autowired
    private BorrowReturnRegisterService borrowReturnRegisterService;

    @Override
    public IPage<IMqttABSituationNode> findIMqttABSituationNodePage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttABSituationNode> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttABSituationNodeMapper.findIMqttABSituationNodeParams(page, params);
    }

    @Override
    public List<IMqttABSituationNode> findRelBySituationsAndNodes(List<String> situationIds, List<String> nodeIds) {
        if (CollectionUtil.isEmpty(situationIds) && CollectionUtil.isEmpty(nodeIds)) {
            return new ArrayList<>();
        }
        return imqttABSituationNodeMapper.findRelBySituationsAndNodes(situationIds, nodeIds);
    }

    @Override
    public void deleteRelBySituationsAndNodes(List<String> situationIds, List<String> nodeIds) {
        //查询需要删除的记录
        List<IMqttABSituationNode> delList = findRelBySituationsAndNodes(situationIds, nodeIds);
        //先删除所有终端关联
        if (CollectionUtil.isNotEmpty(delList)) {
            List<String> delIds = delList.stream().map(IMqttABSituationNode::getPkid).collect(Collectors.toList());
            removeByIds(delIds);
        }
    }

    @Override
    public void saveRelBySituationAndNodes(String situationId, String nodeIds) {
        List<IMqttABSituationNode> list = new ArrayList<>();
        if (situationId != null && StringUtils.isNotEmpty(nodeIds)) {
            //当前场景下终端
            List<IMqttABSituationNode> thisSituation = findRelBySituationsAndNodes(Collections.singletonList(situationId), null);
            List<String> situationNodeList = thisSituation.stream().map(IMqttABSituationNode::getNodeId).collect(Collectors.toList());
            //开始处理nodeId
            String[] nodeIdArray = nodeIds.split(",");
            //去重转int
            List<String> nodeIdList = Arrays.stream(nodeIdArray).distinct().map(String::valueOf).collect(Collectors.toList());
            //传入的终端是否已领用
            List<BorrowReturnRegister> inBorrow = borrowReturnRegisterService.selectRecordsByNodes(BorrowReturnRegisterStatusEnum.inborrow.getValue(), new ArrayList<>(Arrays.asList(nodeIdArray)));
            if (CollectionUtil.isNotEmpty(inBorrow)) {
                List<String> checkBorrowNodeList = inBorrow.stream().map(BorrowReturnRegister::getNodeId).collect(Collectors.toList());
                for (String id : nodeIdList) {
                    //如果是组员
                    if (situationNodeList.contains(id)) {
                        continue;
                    }
                    //已领用的才能使用
                    if (checkBorrowNodeList.contains(id)) {
                        IMqttABSituationNode rel = new IMqttABSituationNode();
                        rel.setNodeId(id);
                        rel.setSituationId(situationId);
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
    public void deleteSituNodeList(List<String> nodeIds) {
        imqttABSituationNodeMapper.deleteSituNodeList(nodeIds);
    }
}
