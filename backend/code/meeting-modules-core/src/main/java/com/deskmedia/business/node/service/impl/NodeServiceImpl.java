package com.deskmedia.business.node.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.entity.*;
import com.deskmedia.business.node.mapper.NodeDetailMapper;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.node.service.*;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.business.nodelayout.service.RoomNodeLayoutService;
import com.deskmedia.business.other.entity.TimingNode;
import com.deskmedia.business.other.service.impl.TimingNodeService;
import com.deskmedia.business.other.service.impl.WebService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.ApConfig;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.mapper.AreaMapper;
import com.deskmedia.business.room.mapper.BoardroomMapper;
import com.deskmedia.business.room.mapper.RoomNodeRelMapper;
import com.deskmedia.business.room.service.ApConfigService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.system.mapper.TcpConfigMapper;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.tenant.entity.TenantNode;
import com.deskmedia.business.tenant.service.TenantNodeService;
import com.deskmedia.dto.NodeDataClassDTO;
import com.deskmedia.dto.NodeSaveDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.IPAdrressUtil;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NodeServiceImpl extends BaseServiceImpl<NodeMapper, Node> implements NodeService {

    @Autowired
    private NodeMapper nodeMapper;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private NodeDetailMapper nodeDetailMapper;
    @Autowired
    private RoomNodeLayoutService roomNodeLayoutService;
    @Autowired
    private BoardroomMapper boardroomMapper;
    @Autowired
    private TcpConfigMapper tcpConfigMapper;
    @Autowired
    private AreaMapper areaMapper;
    @Autowired
    private RoomNodeRelMapper roomNodeRelMapper;
    @Autowired
    private WebService webService;
    @Autowired
    private ApConfigService apConfigService;
    @Autowired
    private TenantNodeService tenantNodeService;
    @Autowired
    private TimingNodeService timingNodeService;
    @Autowired
    private NodeDetailService nodeDetailService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    @Override
    public Node insertNodeApply(String nodeMac, String nodeIP, Integer nodeType, Integer nodeSystemType) {
        //终端信息
        Node node = new Node();
        node.setNodeType(nodeType);
        node.setMac(nodeMac);
        node.setNodeIp(nodeIP);
        node.setDeviceNo(IPAdrressUtil.getIpLast(nodeIP));
        node.setNodeStatus(NodeStatus.progress.getValue());
        node.setNodeNo(node.getDeviceNo());
        node.setSystemType(nodeSystemType);
        super.save(node);

        NodeDetail nodeDetail = new NodeDetail();
        nodeDetail.setNodeId(node.getPkid());
        //默认流媒体
        nodeDetail.setSignalType(SignalType.stream.getValue());
        nodeDetail.setLive(Node.generateLiveNo());
        nodeDetailService.saveNodeDetail(nodeDetail);

        return node;
    }

    @Override
    public void saveNodeLayout(List<NodeDataClassDTO> nodeLayoutList, String roomNo) {

        for (int i = 0, len = nodeLayoutList.size(); i < len; i++) {

            //获取终端数据
            NodeDataClassDTO nodeDataClassDTO = nodeLayoutList.get(i);

            //获取终端ID
            String nodeId = nodeDataClassDTO.getNodeId();

            NodeDataClassDTO.Os osEnum = NodeDataClassDTO.getOsEnum(nodeDataClassDTO.getOs());

            //根据不同的操作类型 执行相应的操作 os:DEL_,ADD_,EDIT_
            switch (osEnum) {

                //删除该终端
                case DEL_: {
                    //删除终端
                    delRoomNode(nodeId, roomNo);

                    break;
                }

                //添加终端
                case ADD_: {
                    //获取终端信息
                    Node node = super.getById(nodeId);

                    //终端信息不能为空
                    if (node != null) {

                        //修改终端状态为 未启动
                        node.setNodeStatus(NodeStatus.notStarted.getValue());
                        super.updateById(node);


                    }

                    break;
                }
                //修改终端
                case EDIT_: {

                    //获取终端信息
                    Node node = super.getById(nodeId);
                    //终端信息不能为空
                    if (node == null) {
                        continue;
                    }
                    NodeTypeEnum nodeTypeEnum = NodeTypeEnum.getType(node.getNodeType());
                    //获取会议室终端信息
                    RoomNodeRel roomNodeRel = roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(nodeId, roomNo);
                    if (roomNodeRel == null) {
                        continue;
                    }

//                    RoomNodeLayout nodeLayoutCond = new RoomNodeLayout();
//                    nodeLayoutCond.setRoomNodeId(roomNodeRel.getPkid());
//                    List<RoomNodeLayout> nodeLayouts = roomNodeLayoutService.queryListByWhere(nodeLayoutCond);
                    List<RoomNodeLayout> nodeLayouts = roomNodeLayoutService.list(new LambdaQueryWrapperX<RoomNodeLayout>()
                            .eq(RoomNodeLayout::getRoomNodeId, roomNodeRel.getPkid()));
                    if (CollUtil.isNotEmpty(nodeLayouts)) {
                        for (RoomNodeLayout roomNodeLayout : nodeLayouts) {
                            if (RoomNodeLayoutIconEnum.Type.device.name().equals(roomNodeLayout.getLayoutType())) {
                                roomNodeLayout.setLayoutPoint(nodeDataClassDTO.getLayoutDevicePoint());
                                roomNodeLayoutService.updateById(roomNodeLayout);
                            } else if (RoomNodeLayoutIconEnum.Type.chair.name().equals(roomNodeLayout.getLayoutType())) {
                                roomNodeLayout.setLayoutPoint(nodeDataClassDTO.getLayoutChairPoint());
                                roomNodeLayoutService.updateById(roomNodeLayout);
                            }
                        }
                    } else {

                        //保存会议室终端布局信息-终端布局
                        roomNodeLayoutService.saveNodeLayout(roomNodeRel.getPkid(), nodeDataClassDTO.getLayoutDevicePoint(), RoomNodeLayoutIconEnum.layoutNode.getStyle(), RoomNodeLayoutIconEnum.Type.device);
                        //保存会议室终端布局信息-终端座位布局
                        if (nodeTypeEnum.getHasChair()) {
                            roomNodeLayoutService.saveNodeLayout(roomNodeRel.getPkid(), nodeDataClassDTO.getLayoutChairPoint(), RoomNodeLayoutIconEnum.layoutChair.getStyle(), RoomNodeLayoutIconEnum.Type.chair);
                        }
                    }

                    break;
                }

                default:

            }

        }

    }

    /**
     * 删除指定会议室的终端，并不真正的把终端本身删除
     *
     * @param nodeId
     * @param roomNo
     * @author chenjc
     * @date 2024/1/5 14:43
     */
    private void delRoomNode(String nodeId, String roomNo) {


        RoomNodeRel currRoomNode = roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(nodeId, roomNo);
        //为空说明已经删除了
        if (currRoomNode == null) {
            return;
        }
        //删除终端关联
        roomNodeRelService.removeById(currRoomNode.getPkid());

        //删除终端布局
//        RoomNodeLayout nodeLayoutCond = new RoomNodeLayout();
//        nodeLayoutCond.setRoomNodeId(currRoomNode.getPkid());
//        roomNodeLayoutService.delete(nodeLayoutCond);
        roomNodeLayoutService.remove(new LambdaQueryWrapperX<RoomNodeLayout>()
                .eq(RoomNodeLayout::getRoomNodeId, currRoomNode.getPkid()));
    }


    @Override
    public Node saveNode(NodeSaveDTO nodeSaveDto) {

        Tenant contextTenant = SystemContextHelper.getContextTenant();

        //修改终端时，验证终端是否存在
        Node node = Optional.ofNullable(super.getById(nodeSaveDto.getNodeId())).orElseGet(Node::new);

        //不更新终端信息终端
        if (BaseEntity.validPrimaryKey(node.getPkid()) && !nodeSaveDto.getIsUpdateNodeFlag()) {
            return node;
        }

        if (BaseEntity.validPrimaryKey(nodeSaveDto.getNodeId()) && node.getPkid() == null) {
            throw new OtherException("未获取到终端信息");
        }

        if (!Node.NONE_MAC_TYPES.contains(nodeSaveDto.getNodeType())) {
            if (StrUtil.isBlank(nodeSaveDto.getMac())) {
                throw new OtherException("请输入MAC地址");
            }

//            Node existNodeMac = super.findByFieldValues(Node.Fields.mac, Collections.singletonList(nodeSaveDto.getMac())).stream().findAny().orElse(null);
            Node existNodeMac = super.list(new LambdaQueryWrapperX<Node>()
                    .eq(Node::getMac, nodeSaveDto.getMac())).stream().findAny().orElse(null);
            if (existNodeMac != null && !existNodeMac.getPkid().equals(node.getPkid())) {
                throw new OtherException("MAC地址重复");
            }
        }

        NodeTypeEnum nodeTypeEnum = NodeTypeEnum.getType(nodeSaveDto.getNodeType());
        if (nodeTypeEnum == null) {
            throw new OtherException("请输入正确的终端类型");
        }

        Integer nodeSystemType = nodeSaveDto.getSystemType();
        if (nodeSystemType == null) {
            throw new OtherException("请输入终端系统类型");
        }

        BaseEnum baseEnum = BaseEnum.getEnumByValue(NodeSystemEnum.class, nodeSystemType);
        if (baseEnum == null) {
            throw new OtherException("请输入正确的终端系统类型");
        }


        //保存终端基本信息
        node.setNodeNo(Optional.ofNullable(nodeSaveDto.getNodeNo()).orElse(node.getNodeNo()));
        node.setDeviceNo(Optional.ofNullable(nodeSaveDto.getEqNo()).orElse(node.getDeviceNo()));
        node.setMac(Optional.ofNullable(nodeSaveDto.getMac()).orElse(node.getMac()));
        node.setNodeIp(Optional.ofNullable(nodeSaveDto.getNodeIp()).orElse(node.getNodeIp()));
        node.setNodeStatus(Optional.ofNullable(nodeSaveDto.getNodeStatus()).orElse(node.getNodeStatus()));
        node.setNodeType(Optional.ofNullable(nodeSaveDto.getNodeType()).orElse(node.getNodeType()));
        node.setMikeNo(Optional.ofNullable(nodeSaveDto.getMikeNo()).orElse(node.getMikeNo()));
        node.setSystemType(Optional.ofNullable(nodeSaveDto.getSystemType()).orElse(node.getSystemType()));
        this.saveOrUpdate(node);

        //保存终端详细信息
        NodeSaveDTO.NodeDetailInfo nodeDetailInfo = Optional.ofNullable(nodeSaveDto.getNodeDetailInfo()).orElseGet(NodeSaveDTO.NodeDetailInfo::new);
        List<Integer> signalTypes = Optional.ofNullable(nodeDetailInfo.getSignalTypes()).orElseGet(ArrayList::new);

        NodeDetail nodeDetail = Optional.ofNullable(nodeDetailService.findByNodeId(node.getPkid())).orElseGet(NodeDetail::new);
        nodeDetail.setNodeId(node.getPkid());
        nodeDetail.setSignalType(signalTypes.stream().reduce(Integer::sum).orElse(SignalType.stream.getValue()));
        if (signalTypes.contains(SignalType.stream.getValue())) {
            nodeDetail.setLive(StrUtil.isBlank(nodeDetailInfo.getLive()) ? Node.generateLiveNo() : nodeDetailInfo.getLive());
        }
        nodeDetail.setVgaPort(nodeDetailInfo.getVgaPort1());
        nodeDetail.setVgaPort2(nodeDetailInfo.getVgaPort2());

        if(nodeDetailInfo.getNodePort() != null){
            nodeDetail.setNodePort(nodeDetailInfo.getNodePort());
        }

        nodeDetailService.saveNodeDetail(nodeDetail);

        //将终端关联到到当前租户下
        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);
        TenantNode tenantNodeParam = new TenantNode();
        tenantNodeParam.setTenantId(tenantId);
        tenantNodeParam.setNodeId(node.getPkid());
        TenantNode tenantNode = Optional.ofNullable(tenantNodeService.getOne(new LambdaQueryWrapperX<TenantNode>()
                        .eq(TenantNode::getTenantId, tenantId)
                        .eq(TenantNode::getNodeId, node.getPkid())))
                .orElseGet(TenantNode::new);
        //默认已授权
        tenantNode.setTenantId(tenantId);
        tenantNode.setNodeId(node.getPkid());
        if (nodeTypeEnum.getNeedPermit()) {
            tenantNode.setPermitStatus(BaseEntity.validPrimaryKey(tenantNode.getPkid()) ? tenantNode.getPermitStatus() : true);
        }
        //不需要授权
        else {
            tenantNode.setPermitStatus(true);
        }

        //授权终端时验证租户的最大终端授权数量
        if(tenantNode.getPermitStatus() && Node.TENANT_NODE_PERMIT_MAX_TYPE.contains(node.getNodeType())){
            Boolean overMax = tenantNodeService.checkSystemNodePermitOverMax();
            if(overMax){
                tenantNode.setPermitStatus(false);
            }
        }
        tenantNodeService.saveOrUpdate(tenantNode);



        /*如果不是升降机与pad那么清空座位上人员 ===》解决中途更改设备类型，人员锁死问题*/
        Integer[] array = {NodeTypeEnum.elevator.getValue(), NodeTypeEnum.pad.getValue()};
        List<Integer> arr = Arrays.asList(array);
        if (!arr.contains(node.getNodeType())) {
            Map<String, Object> params = new HashMap<>();
            params.put("nodeIds", Collections.singletonList(node.getPkid()));
            topicUserService.updateNodeIdToNullByParam(params);
        }

        //没有椅子的终端
        if (!nodeTypeEnum.getHasChair()) {
//            List<RoomNodeRel> roomNodeRelList = roomNodeRelService.findByFieldValues(RoomNodeRel.Fields.nodeId, Collections.singleton(node.getPkid()));
            List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                    .eq(RoomNodeRel::getNodeId, node.getPkid()));
            Set<String> roomNodeRelIds = roomNodeRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            if (CollUtil.isNotEmpty(roomNodeRelIds)) {
//                Weekend<RoomNodeLayout> roomNodeLayoutWeekend = Weekend.of(RoomNodeLayout.class);
//                WeekendCriteria<RoomNodeLayout, Object> roomNodeLayoutObjectWeekendCriteria = roomNodeLayoutWeekend.weekendCriteria();
//                roomNodeLayoutObjectWeekendCriteria.andIn(RoomNodeLayout::getRoomNodeId, roomNodeRelIds);
//                roomNodeLayoutObjectWeekendCriteria.andEqualTo(RoomNodeLayout::getLayoutType, RoomNodeLayoutIconEnum.Type.chair);
//                roomNodeLayoutService.deleteByExample(roomNodeLayoutWeekend);
                roomNodeLayoutService.remove(new LambdaQueryWrapperX<RoomNodeLayout>()
                        .in(RoomNodeLayout::getRoomNodeId, roomNodeRelIds)
                        .eq(RoomNodeLayout::getLayoutType, RoomNodeLayoutIconEnum.Type.chair));
            }
        }

        return node;
    }


    @Override
    public Node findNodeByNodeNoAndRoomNoAndNodeTypes(String nodeNo, String roomNo, List<Integer> types) {
        return nodeMapper.findNodeByNodeNoAndRoomNoAndNodeTypes(nodeNo, roomNo, types);
    }
    @Override
    public Node findNodeByMeetingIdAndNodeTypes(String meetingId, List<Integer> types) {
        return nodeMapper.findNodeByMeetingIdAndNodeTypes( meetingId, types);
    }

    @Override
    public List<Node> findNodeByNode(String nodeNo) {
        List<Node> nodeList = nodeMapper.findNodeByNode(nodeNo);
        // 终端类型根据枚举获取信息
        nodeList.forEach(item -> {
            item.setNodeTypeName(NodeTypeEnum.getTypeStr(item.getNodeType()));
        });
        return nodeList;
    }

    @Override
    public Integer findNodeMaxSort(String roomNo) {
        return nodeMapper.findNodeMaxSort(roomNo);
    }

    @Override
    public Integer findCountNode() {
        return nodeMapper.findCountNode();
    }


    @Override
    public Node findNodeDetailInfoByMac(String mac) {
        return nodeMapper.findNodeDetailInfoByMac(mac);
    }


    @Override
    public List<Node> selectByRoomBoardroomId(String roomNo) {
//        Example roomNodeRelExample = new Example(RoomNodeRel.class);
//        roomNodeRelExample.or().andEqualTo("roomNo", roomNo);
//        List<RoomNodeRel> roomNodeRelList = roomNodeRelMapper.selectByExample(roomNodeRelExample);
        List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .eq(RoomNodeRel::getRoomNo, roomNo));
        if (roomNodeRelList.isEmpty()) {
            return Collections.emptyList();
        } else {
//            Example example = new Example(Node.class);
//            example.and().andIn("pkid", roomNodeRelList.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toList()));
//            return nodeMapper.selectByExample(example);
            return nodeMapper.selectBatchIds(roomNodeRelList.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toList()));
        }
    }


    @Override
    public String getNodeIdByMac(String mac) {
        return nodeMapper.getNodeIdByMac(mac);
    }


    @Override
    public IPage<Node> findNodePageListByTypeEnumsAndNotNodeIds(Integer pageSize, Integer pageNum, Integer[] nodeTypes, List<String> nodeIds, String searchVal) {
        IPage<Node> page = new Page<>(pageNum, pageSize);
        // 根据条件查询终端集合数据
        IPage<Node> nodePage = nodeMapper.findNodePageListByTypeEnumsAndNotNodeIds(page, nodeTypes, nodeIds, searchVal);
        List<Node> nodeList = nodePage.getRecords();
        // 终端类型根据枚举获取信息
        nodeList.forEach(item -> {
            item.setNodeTypeName(NodeTypeEnum.getTypeStr(item.getNodeType()));
        });
        // 返回数据
        return nodePage;
    }


    @Override
    public List<Node> selectAllWiFiTablePlate(String roomNo) {
        Boardroom boardroom = boardroomMapper.findBoardroomByRoomNo(roomNo);
        String tenantId = SystemContextHelper.getContextTenant().getPkid();
        if (boardroom == null) {
            throw new OtherException("获取会议室信息失败");
        }
        // 获取当前会议室下的基站信息
        List<ApConfig> apConfigs = apConfigService.findApConfigByRoomId(boardroom.getPkid());
        // 判断当前会议室绑定的基站信息是否为空
        if (CollectionUtil.isEmpty(apConfigs)) {
            // 为空则抛出异常信息
            throw new OtherException("当前会议室未绑定基站信息");
        }
        for (ApConfig item : apConfigs) {
            String result = HttpRequest.get(item.getRouterIp() + ConstKit.WiFi_EInk_Device_Interface).execute().body();
            JSONArray jsonArray = JSONArray.parseArray(JSONObject.parse(result).toString());
            for (Object object : jsonArray) {
                JSONObject jsonObj = (JSONObject) object;
                String mac = jsonObj.getString("mac");
                String power = jsonObj.getString("power");
                int routerId = jsonObj.getIntValue("routerid");
                String rssi = jsonObj.getString("rssi");
                Date lastOperateTime = DateUtil.parse(jsonObj.getString("lastOpreateTime"));

                // 如果已存在则修改，不存在则新增
                Node wifiInkScreenNode = super.getOne(new LambdaQueryWrapperX<Node>()
                        .eq(Node::getMac, mac));
                if (wifiInkScreenNode == null) {
                    wifiInkScreenNode = new Node();
                    wifiInkScreenNode.setMac(mac);
                    wifiInkScreenNode.setNodeIp("0.0.0.0");
                    wifiInkScreenNode.setRouterId(routerId);
                    wifiInkScreenNode.setNodeNo("99");
                    wifiInkScreenNode.setDeviceNo("99");
                    wifiInkScreenNode.setNodeType(NodeTypeEnum.wifiTablePlate.getValue());
                    wifiInkScreenNode.setNodeStatus(NodeStatus.notStarted.getValue());
                    super.save(wifiInkScreenNode);
                } else {
                    wifiInkScreenNode.setRouterId(routerId);
                    super.updateById(wifiInkScreenNode);
                }


                //关联WiFi墨水屏终端租户下
//                TenantNode tenantNodeParam = tenantNodeService.queryOne(TenantNode.builder().tenantId(tenantId).nodeId(wifiInkScreenNode.getPkid()).build());
                TenantNode tenantNodeParam = tenantNodeService.getOne(new LambdaQueryWrapperX<TenantNode>()
                        .eq(TenantNode::getTenantId, tenantId)
                        .eq(TenantNode::getNodeId, wifiInkScreenNode.getPkid()));
                if (tenantNodeParam == null) {
                    //关联终端租户下
                    TenantNode tenantNode = new TenantNode();
                    tenantNode.setTenantId(tenantId);
                    tenantNode.setNodeId(wifiInkScreenNode.getPkid());
                    //默认已授权
                    tenantNode.setPermitStatus(true);
                    tenantNodeService.save(tenantNode);
                }

                RoomNodeRel existsRoomNodeRel = roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(wifiInkScreenNode.getPkid(), roomNo);
                if (existsRoomNodeRel == null) {
                    // 关联终端绑定会议室
                    RoomNodeRel roomNodeRel = new RoomNodeRel();
                    roomNodeRel.setRoomNo(roomNo);
                    roomNodeRel.setNodeId(wifiInkScreenNode.getPkid());
                    //默认已启用
                    roomNodeRel.setIsEnable(true);
                    roomNodeRel.setSort(99);
                    roomNodeRelService.save(roomNodeRel);
                    //保存会议室终端布局信息-终端布局
                    roomNodeLayoutService.saveNodeLayout(roomNodeRel.getPkid(), null, NodeTypeEnum.wifiTablePlate.getLayoutElementIconEnum().getStyle(), RoomNodeLayoutIconEnum.Type.device);
                    //保存会议室终端布局信息-终端座位布局
                    roomNodeLayoutService.saveNodeLayout(roomNodeRel.getPkid(), null, RoomNodeLayoutIconEnum.layoutChair.getStyle(), RoomNodeLayoutIconEnum.Type.chair);
                }



            }
        }

        return new ArrayList<>();
    }

    @Override
    public IPage<Node> findNodeListByRoomNoAndType(Integer pageNo, Integer pageSize, String roomNo, Integer nodeType) {
        IPage<Node> page = new Page<>(pageNo, pageSize);
        return nodeMapper.findNodeListByRoomNoAndType(page, roomNo, nodeType);
    }

    @Override
    public List<Map<String, Object>> findNodeListByNodeIds(List<String> nodeIds, String roomNo, Boolean groupBy) {
        return nodeMapper.findNodeListByNodeIds(nodeIds, roomNo, groupBy);
    }

    @Override
    public void deleteByNodeIds(Set<String> nodeIds) {

        //会议室终端关联信息
//        List<RoomNodeRel> roomNodeRelList = roomNodeRelService.findByFieldValues(RoomNodeRel.Fields.nodeId, nodeIds);
        List<RoomNodeRel> roomNodeRelList = roomNodeRelService.listByIds(nodeIds);
        Set<String> roomNodeRelIds = roomNodeRelList.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toSet());
        //终端所在的会议室编号
        Set<String> meetingRoomNos = roomNodeRelList.stream().map(RoomNodeRel::getRoomNo).collect(Collectors.toSet());

        //解除参会人员终端绑定
        Map<String, Object> params = new HashMap<>();
        params.put("nodeIds", nodeIds);
        params.put("meetingRoomNos", meetingRoomNos);
        topicUserService.updateNodeIdToNullByParam(params);
        //删除会议室终端关联
//        roomNodeRelService.deleteByFieldValues(RoomNodeRel.Fields.nodeId, nodeIds);
        //删除定时任务关联终端信息
//        timingNodeService.deleteByFieldValues(TimingNode.Fields.nodeId, nodeIds);
        //删除升降器终端信息
//        nodeDetailService.deleteByFieldValues(NodeDetail.Fields.nodeId, nodeIds);
        //删除租户终端关联
//        tenantNodeService.deleteByFieldValues(TenantNode.Fields.nodeId, nodeIds);
        //删除会议室终端关联
        roomNodeRelService.remove(new LambdaQueryWrapperX<RoomNodeRel>()
                .in(RoomNodeRel::getNodeId, nodeIds));
        //删除定时任务关联终端信息
        timingNodeService.remove(new LambdaQueryWrapperX<TimingNode>()
                .in(TimingNode::getNodeId, nodeIds));
        //删除升降器终端信息
        nodeDetailService.remove(new LambdaQueryWrapperX<NodeDetail>()
                .in(NodeDetail::getNodeId, nodeIds));
        //删除租户终端关联
        tenantNodeService.remove(new LambdaQueryWrapperX<TenantNode>()
                .in(TenantNode::getNodeId, nodeIds));

        //删除终端
        super.removeByIds(nodeIds);

        if (CollUtil.isNotEmpty(roomNodeRelIds)) {
            //删除会议室终端布局信息
//            roomNodeLayoutService.deleteByFieldValues(RoomNodeLayout.Fields.roomNodeId, roomNodeRelIds);
            roomNodeLayoutService.remove(new LambdaQueryWrapperX<RoomNodeLayout>()
                    .in(RoomNodeLayout::getRoomNodeId, roomNodeRelIds));
            //置空关联的会议室终端id
            roomNodeRelService.updateRelatedRoomNodeIdToNull(roomNodeRelIds);
        }
    }

    /**
     * 清除终端指定身份卡ID
     *
     * @param cardIDs
     * @return
     **/
    @Override
    public void updateNodeByBrEquCardID(List<String> cardIDs) {
        if (!CollectionUtils.isEmpty(cardIDs)) {
            nodeMapper.updateNodeByBrEquCardID(cardIDs);
        }
    }

    @Override
    public IPage<Node> findListParams(IPage<Node> page, Map<String, Object> param) {
        return nodeMapper.findNodePage(page, param);
    }

    @Override
    public List<Node> findByIds(List<String> nodeIds) {
        if (CollUtil.isEmpty(nodeIds)) {
            return new ArrayList<>();
        }
        return nodeMapper.findByIds(nodeIds);
    }
}
