package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.*;
import com.deskmedia.business.mqtt.mapper.IMqttMessageMapper;
import com.deskmedia.business.mqtt.mapper.IMqttMessageReadMapper;
import com.deskmedia.business.mqtt.service.*;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.mapper.RoomNodeRelMapper;
import com.deskmedia.enumer.IMqttMessageTypeEnum;
import com.deskmedia.utils.StringTools;


import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttMessageServiceImpl extends BaseServiceImpl<IMqttMessageMapper, IMqttMessage> implements IMqttMessageService {

    private static final Logger logger = LoggerFactory.getLogger(IMqttMessageServiceImpl.class);

    @Resource
    private IMqttMessageMapper imqttMessageMapper;
    @Resource
    private IMqttMessageReadMapper imqttMessageReadMapper;
    @Resource
    private IMqttMessageReadService imqttMessageReadService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private IMqttABSituationNodeService imqttABSituationNodeService;
    @Autowired
    private RoomNodeRelMapper roomNodeRelMapper;
    @Resource
    private IMqttUserGroupRelService imqttUserGroupRelService;
    @Autowired
    private IMqttNodeService imqttNodeService;

    @Override
    public IPage<IMqttMessage> findIMqttMessagePage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttMessage> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttMessageMapper.findIMqttMessageParams(page, params);
    }

    @Override
    public IMqttMessage saveIMqttMessage(IMqttMessage imqttMessage) {
        //保存
        if (imqttMessage != null) {
            Date date = new Date();
            imqttMessage.setUpdateTime(date);
            save(imqttMessage);
            //系统消息才加阅读通知
            if (imqttMessage.getType().equals(IMqttMessageTypeEnum.SYSTEM.getCode())) {
                //查询需要通知的终端
                List<String> nodeMacs = findNodeMacByIMqttMessageId(imqttMessage.getPkid());
                //消息中无法查询指定终端，默认所有终端
                if (nodeMacs == null) {
                    List<IMqttNode> nodeList = imqttNodeService.list();
                    List<String> newList = nodeList.stream().map(IMqttNode::getClientId).collect(Collectors.toList());
                    nodeMacs = CollectionUtil.isNotEmpty(newList) ? newList : new ArrayList<>();
                }
                //根据场景下的终端进行通知
                List<IMqttMessageRead> messageList = new ArrayList<>();
                nodeMacs.forEach(mac -> {
                    IMqttMessageRead read = new IMqttMessageRead();
                    read.setMqttMessageId(imqttMessage.getPkid());
                    read.setReceiverMac(mac);
                    read.setIsRead(false);
                    read.setUpdateTime(date);
                    messageList.add(read);
                });
                if (CollectionUtil.isNotEmpty(messageList)) {
                    //保存未读消息
                    imqttMessageReadMapper.insert(messageList);
                    return imqttMessage;
                }
            }
        }
        return new IMqttMessage();
    }

    //查询消息所属终端的mac，返回null代表所有mac都满足
    @Override
    public List<String> findNodeMacByIMqttMessageId(String imqttMessageId) {
        if (imqttMessageId == null) {
            return new ArrayList<>();
        }
        IMqttMessage imqttMessage = getById(imqttMessageId);
        if (imqttMessage != null) {
            //消息存在归属
            if (imqttMessage.getSituationId() != null || StringUtils.isNotEmpty(imqttMessage.getRoomNo()) || imqttMessage.getUserGroupId() != null) {
                List<Map<String, Object>> nodeList = findNodesByIMqttMessage(imqttMessage);
                if (CollectionUtil.isNotEmpty(nodeList)) {
                    List<String> newList = nodeList.stream().map(map -> map.get("mac") == null ? null : map.get("mac").toString()).filter(StrUtil::isNotEmpty).collect(Collectors.toList());
                    return CollectionUtil.isNotEmpty(newList) ? newList : new ArrayList<>();
                } else {
                    return new ArrayList<>();
                }
            } else {
                //null代表所有人
                return null;
            }
        } else {
            return new ArrayList<>();
        }
    }

    //查询消息所属终端
    private List<Map<String, Object>> findNodesByIMqttMessage(IMqttMessage imqttMessage) {
        if (imqttMessage != null) {
            //以下为判断顺序，人员分组->场景->会议室
            //存在人员分组
            if (imqttMessage.getUserGroupId() != null) {
                //查询人员分组下的终端
                List<IMqttUserGroupRel> userGroupList = imqttUserGroupRelService.findRelByGroupAndNodes(new ArrayList() {{
                    add(imqttMessage.getUserGroupId());
                }}, null);
                //查询实际存在的终端
                if (CollectionUtil.isNotEmpty(userGroupList)) {
                    List<String> nodeIds = userGroupList.stream().map(IMqttUserGroupRel::getNodeId).collect(Collectors.toList());
                    return nodeService.findNodeListByNodeIds(nodeIds, null, true);
                } else {
                    return new ArrayList<>();
                }
            }
            //存在场景
            if (imqttMessage.getSituationId() != null) {
                //查询场景终端
                List<IMqttABSituationNode> situationNodeList = imqttABSituationNodeService.findRelBySituationsAndNodes(new ArrayList() {{
                    add(imqttMessage.getSituationId());
                }}, null);
                //查询实际存在的终端
                if (CollectionUtil.isNotEmpty(situationNodeList)) {
                    List<String> nodeIds = situationNodeList.stream().map(IMqttABSituationNode::getNodeId).collect(Collectors.toList());
                    return nodeService.findNodeListByNodeIds(nodeIds, null, true);
                } else {
                    return new ArrayList<>();
                }
            }
            //存在会议室
            if (StringUtils.isNotEmpty(imqttMessage.getRoomNo())) {
                //查询会议室下的终端
                List<RoomNodeRel> roomNodeList = roomNodeRelMapper.findRoomNodeRelByRoomNo(imqttMessage.getRoomNo());
                //查询实际存在的终端
                if (CollectionUtil.isNotEmpty(roomNodeList)) {
                    List<String> nodeIds = roomNodeList.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toList());
                    return nodeService.findNodeListByNodeIds(nodeIds, null, true);
                } else {
                    return new ArrayList<>();
                }
            }
            return new ArrayList<>();
        } else {
            return new ArrayList<>();
        }
    }

    @Override
    public void deleteIMqttMessages(String ids) {
        if (StringUtils.isNotEmpty(ids)) {
            List<String> list = StringTools.converStringToList(ids);
            removeByIds(list);
            //查询需要删除阅读记录
            List<IMqttMessageRead> readList = imqttMessageReadMapper.findIdsByMessageIds(list);
            if (CollectionUtil.isNotEmpty(readList)) {
                List<String> readIds = readList.stream().map(IMqttMessageRead::getPkid).collect(Collectors.toList());
                imqttMessageReadService.removeByIds(readIds);
            }
        }
    }
}
