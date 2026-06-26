package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.IMqttABSituation;
import com.deskmedia.business.mqtt.entity.IMqttABSituationNode;
import com.deskmedia.business.mqtt.entity.IMqttNode;
import com.deskmedia.business.mqtt.mapper.IMqttNodeMapper;
import com.deskmedia.business.mqtt.service.*;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import com.deskmedia.business.user.service.BorrowReturnRegisterService;
import com.deskmedia.enumer.BorrowReturnRegisterStatusEnum;
import com.deskmedia.enumer.IMqttABSituationStatusEnum;
import com.deskmedia.enumer.IMqttABSituationTypeEnum;
import com.deskmedia.mqtt.Command;
import com.deskmedia.utils.StringTools;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttNodeServiceImpl extends BaseServiceImpl<IMqttNodeMapper, IMqttNode> implements IMqttNodeService {

    private static final Logger logger = LoggerFactory.getLogger(IMqttNodeServiceImpl.class);

    @Resource
    private IMqttNodeMapper imqttNodeMapper;
    @Autowired
    private BorrowReturnRegisterService borrowReturnRegisterService;
    @Resource
    private IMqttUserGroupRelService imqttUserGroupRelService;
    @Autowired
    private IMqttMessageReadService imqttMessageReadService;
    @Autowired
    private IMqttABSituationService imqttABSituationService;
    @Autowired
    private IMqttABSituationNodeService imqttABSituationNodeService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private NodeService nodeService;

    @Override
    public void updateInsertMqttNode(String ClientId, int status) {
        //当前人员是否存在
        if (ClientId != null) {
//            IMqttNode newNode = new IMqttNode();
//            newNode.setClientId(ClientId);
//            newNode = imqttNodeMapper.selectOne(newNode);
            IMqttNode newNode = imqttNodeMapper.selectOne(new LambdaQueryWrapperX<IMqttNode>()
                    .eq(IMqttNode::getClientId, ClientId));
            Date date = new Date();
            if (newNode == null) {
                //新增
                IMqttNode mqttNode = new IMqttNode();
                mqttNode.setClientId(ClientId);
                mqttNode.setStatus(status);
                mqttNode.setUpdateTime(date);
                save(mqttNode);
            } else {
                //修改
                newNode.setUpdateTime(date);
                newNode.setStatus(status);
                updateById(newNode);
            }
        }
    }

    @Override
    public IPage<IMqttNode> findIMqttNodePage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttNode> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttNodeMapper.findIMqttNodeParams(page, params);
    }

    @Override
    public ResultBean findIMqttNode(String pkid) {
        return new ResultBean(getById(pkid));
    }

    @Override
    public void updateMqttConfig(JSONObject params) {

        //根据编号获取配置项
        List<ParamConfigSystem> paramConfigSystemList = paramConfigSystemService.findList(Command.PARA_NOS);
        // 不为空则修改数据
        paramConfigSystemList.stream().forEach(paraConfigItem -> {
            String param = params.getString(paraConfigItem.getConfigNo());
            if (param != null && !param.equals(paraConfigItem.getConfigValue())) {
                paramConfigSystemService.updateById(paraConfigItem);
            }
        });
    }

    @Override
    public void deleteMqttNode(List<String> nodeIds) {
        //删除领用记录
        borrowReturnRegisterService.deleteBorrowList(nodeIds);
        //删除人员分组记录
        imqttUserGroupRelService.deleteUserGroupRelList(nodeIds);
        //删除阅读记录
        imqttMessageReadService.deleteMessageReadList(nodeIds);
        //删除场景终端记录
        imqttABSituationNodeService.deleteSituNodeList(nodeIds);
    }

    @Override
    public ResultBean checkMqttNode(String roomNodeIds) {
        Map<String, Object> map = new HashMap<>();
        //字符串转list
        List<String> roomNodeIdList = StringTools.converStringToList(roomNodeIds);
        if (CollectionUtil.isEmpty(roomNodeIdList)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        //查询会议室终端
        List<RoomNodeRel> roomNodeList = roomNodeRelService.findByIds(roomNodeIdList);
        if (CollectionUtil.isEmpty(roomNodeList)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("会议室终端为空！");
        }
        //授权中的删除，场景应用要解除
        List<String> nodeIdList = roomNodeList.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(nodeIdList)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("终端不存在！");
        }
        //授权中的终端(需要提示，提示后通知刷新客户端)
        map.put("inPermit", roomNodeList.stream().filter(RoomNodeRel::getIsEnable).map(RoomNodeRel::getNodeId).collect(Collectors.toList()));
        //查询终端与会议室终端，一个终端有多个会议室终端
        List<Map<String, Object>> nodeMapList = nodeService.findNodeListByNodeIds(nodeIdList, null, null);
        if (CollectionUtil.isEmpty(nodeMapList)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("终端不存在！");
        }
        //map转node对象
        List<Node> nodeList = nodeMapList.stream().map(node -> {
            Node n = new Node();
            n.setPkid(StrUtil.isEmpty(MapUtil.getStr(node, "nodeId")) ? "0" : node.get("nodeId").toString());
            n.setMac(node.get("mac") == null ? null : node.get("mac").toString());
            n.setNodeNo(node.get("nodeNo") == null ? null : node.get("nodeNo").toString());
            n.setNodeType(node.get("nodeType") == null ? null : Integer.valueOf(node.get("nodeType").toString()));
            return n;
        }).collect(Collectors.toList());
        //查询是否最后一个，大于一随便删，所以授权/取消授权也要提示一下
        List<String> newList = nodeList.stream().map(Node::getPkid).collect(Collectors.toList());

        //统计数量
        Map<String, Long> countMap = newList.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        //需要验证删除是否会删除进行中场景等信息,如果关联终端大于一，不会删除实体node
        List<String> checkNodeIds = nodeIdList.stream().filter(id -> {
            return countMap.get(id) == null || countMap.get(id) <= 1;
        }).collect(Collectors.toList());
        //返回对照信息
        Map<String, Node> nodeMap = nodeList.stream().collect(Collectors.toMap(node -> "node" + node.getPkid(), v -> v, (p1, p2) -> p1));
        map.put("nodeMap", nodeMap);
        //如果所有终端都还有其它会议室终端
        if (CollectionUtil.isEmpty(checkNodeIds)) {
            return new ResultBean(map);
        }
        //传入的终端是否已领用
        List<BorrowReturnRegister> inBorrow = borrowReturnRegisterService.selectRecordsByNodes(BorrowReturnRegisterStatusEnum.inborrow.getValue(), checkNodeIds);
        map.put("inBorrow", inBorrow.stream().map(BorrowReturnRegister::getNodeId).collect(Collectors.toList()));
        //场景终端查询，终端参与的场景（不论是否进行中）
        JSONObject params = new JSONObject();
        params.put("sType", IMqttABSituationTypeEnum.NORMAL.getCode());
        params.put("sStatus", new ArrayList<Integer>() {{
            add(IMqttABSituationStatusEnum.FINISHED.getCode());
        }});
        params.put("nodeIds", checkNodeIds);
        //终端参与的所有场景
        List<IMqttABSituation> situs = imqttABSituationService.findIMqttABSituationByNode(params);
        //所有场景的id
        List<String> situIds = situs.stream().map(IMqttABSituation::getPkid).collect(Collectors.toList());
        //所有场景终端
        List<IMqttABSituationNode> situNodes = imqttABSituationNodeService.findRelBySituationsAndNodes(situIds, null);
        //查找场景中的选择删除终端
        List<String> situNodeIdList = situNodes.stream().filter(node -> checkNodeIds.contains(node.getNodeId())).map(IMqttABSituationNode::getNodeId).distinct().collect(Collectors.toList());
        map.put("inSituation", situNodeIdList);
        return new ResultBean(map);
    }
}
