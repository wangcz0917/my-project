package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.business.nodelayout.service.RoomNodeLayoutService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.mapper.RoomNodeRelMapper;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.room.service.RoomTcpRelService;
import com.deskmedia.business.system.mapper.TcpConfigMapper;
import com.deskmedia.dto.NodeSaveDTO;
import com.deskmedia.dto.RoomNodeSaveDTO;
import com.deskmedia.dto.TablePlateInfoDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.BoardroomParamConfig;
import com.deskmedia.utils.IPAdrressUtil;


import org.apache.ibatis.annotations.Update;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
public class RoomNodeRelServiceImpl extends BaseServiceImpl<RoomNodeRelMapper, RoomNodeRel> implements RoomNodeRelService {


    @Autowired
    private RoomNodeRelMapper roomNodeRelMapper;
    @Autowired
    private NodeMapper nodeMapper;
    @Autowired
    private TcpConfigMapper tcpConfigMapper;
    @Autowired
    private RoomNodeLayoutService roomNodeLayoutService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private RoomTcpRelService roomTcpRelService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;


    @Override
    public RoomNodeRel findRoomNodeRelByNodeIdAndRoomNo(String nodeId, String roomNo) {
        return roomNodeRelMapper.findRoomNodeRelByNodeIdAndRoomNo(nodeId, roomNo);
    }


    @Override
    public List<Map<String, Object>> getRoomNode(String RoomNo) {
        return roomNodeRelMapper.getRoomNode(RoomNo);
    }


    @Override
    public List<RoomNodeRel> findListByRoomNoAndNodeIds(String roomNo, List<String> nodeIds) {
        return roomNodeRelMapper.findListByRoomNoAndNodeIds(roomNo, nodeIds);
    }

    @Override
    public List<String> getListForAuthorizedByRoomNo(String roomNo) {
        return roomNodeRelMapper.getListForAuthorizedByRoomNo(roomNo);
    }


    @Override
    public void saveRoomNodeRel(Node node, List<Boardroom> boardroomList) {

        List<RoomNodeRel> roomNodeRelList = new ArrayList<>();

        for (Boardroom boardroom : boardroomList) {
//            RoomNodeRel roomNodeParam = new RoomNodeRel();
//            roomNodeParam.setNodeId(node.getPkid());
//            roomNodeParam.setRoomNo(boardroom.getRoomNo());
            RoomNodeRel roomNodeRel = Optional.ofNullable(this.getOne(new LambdaQueryWrapperX<RoomNodeRel>()
                    .eq(RoomNodeRel::getNodeId, node.getPkid())
                    .eq(RoomNodeRel::getRoomNo, boardroom.getRoomNo()))).orElseGet(RoomNodeRel::new);
            if (roomNodeRel.getPkid() == null) {
                roomNodeRel.setNodeId(node.getPkid());
                roomNodeRel.setRoomNo(boardroom.getRoomNo());
                roomNodeRel.setIsEnable(true);
                roomNodeRel.setSort(99);
                roomNodeRelList.add(roomNodeRel);
            }

        }
        super.saveBatch(roomNodeRelList);
    }

    @Override
    public List<RoomNodeRel> findEnableRoomNodeRelByMac(String mac) {
        return roomNodeRelMapper.findEnableRoomNodeRelByMac(mac);
    }

    @Override
    public List<String> getBigScreenNodeRelIds(String meetingId) {
        List<RoomNodeRel> roomNodeRels = roomNodeRelMapper.findRoomNodeRelsByNodeTypeAndMeetingId(meetingId, NodeTypeEnum.bigScreen.getValue());
        List<String> bigScreenNodeRelIds = new ArrayList<>();
        if (roomNodeRels != null && !roomNodeRels.isEmpty()) {
            bigScreenNodeRelIds = roomNodeRels.stream().map(RoomNodeRel::getPkid).collect(Collectors.toList());
        }
        return bigScreenNodeRelIds;
    }


    @Override
    public List<TablePlateInfoDTO> getRoomNodesByRoomNoAndNodeType(String roomNo, List<Integer> nodeTypes) {
        return roomNodeRelMapper.getRoomNodesByRoomNoAndNodeType(roomNo, nodeTypes);
    }

    @Override
    public List<RoomNodeRel> findRoomNodeRelByRoomNo(String roomNo) {
        return roomNodeRelMapper.findRoomNodeRelByRoomNo(roomNo);
    }

    @Override
    public List<TablePlateInfoDTO> getRoomNodesByRoomNoAndNodeIds(String roomNo, List<Integer> nodeTypes, List<String> nodeIds) {
        return roomNodeRelMapper.getRoomNodesByRoomNoAndNodeIds(roomNo, nodeTypes, nodeIds);
    }


    @Override
    public void deleteByIds(Set<String> ids) {

        //删除会议室终端管理
        super.removePhysicalByIds(ids);
        //删除终端布局信息
        roomNodeLayoutService.removePhysicalByFieldValues(RoomNodeLayout.Fields.roomNodeId, ids);
    }


    @Override
    public IPage<RoomNodeRel> findBRRoomNodeRelPage(Integer pageNo, Integer pageSize, Map<String, Object> params) {
        IPage<RoomNodeRel> page = new Page<>(0, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return roomNodeRelMapper.findAllBorrowReturnNode(page, params);
    }

    @Override
    public List<RoomNodeRel> findByIds(List<String> ids) {
        return roomNodeRelMapper.findByIds(ids);
    }


    @Override
    public IPage<Node> findRoomNodePage(Integer pageNum, Integer pageSize, String tenantId, String roomNo, Map<String, Object> sqlCondition) {
        IPage<Node> page = new Page<>(pageNum, pageSize);
        return roomNodeRelMapper.findRoomNodePage(page, tenantId, roomNo, sqlCondition);
    }


    @Override
    public void updateRoomNodeDisable(String roomNo, Set<String> nodeIds) {


        List<RoomNodeRel> roomNodeRelList = this.findListByRoomNoAndNodeIds(roomNo, new ArrayList<>(nodeIds));
        Set<String> roomNodeRelIds = roomNodeRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        Set<String> relatedRoomNodeIds = roomNodeRelList.stream().map(RoomNodeRel::getRelatedRoomNodeId).filter(BaseEntity::validPrimaryKey).collect(Collectors.toSet());

        if (CollUtil.isEmpty(roomNodeRelIds)) {
            return;
        }

        List<RoomNodeRel> relatedRoomNodeRelList = this.listByIds(relatedRoomNodeIds);
        Set<String> relatedNodeIds = relatedRoomNodeRelList.stream().map(RoomNodeRel::getNodeId).filter(BaseEntity::validPrimaryKey).collect(Collectors.toSet());
        List<Node> nodeList = nodeService.listByIds(Stream.concat(nodeIds.stream(), relatedNodeIds.stream()).collect(Collectors.toSet()));

        //取消当前会议室终端的授权
//        RoomNodeRel roomNodeRelUpdate = new RoomNodeRel();
//        roomNodeRelUpdate.setIsEnable(false);
//        Weekend<RoomNodeRel> roomNodeRelWeekend = Weekend.of(RoomNodeRel.class);
//        WeekendCriteria<RoomNodeRel, Object> roomNodeRelObjectWeekendCriteria = roomNodeRelWeekend.weekendCriteria();
//        roomNodeRelObjectWeekendCriteria.andIn(BaseEntity::getPkid, roomNodeRelIds);
//        this.updateByExample(roomNodeRelUpdate, roomNodeRelWeekend);
        this.update(new LambdaUpdateWrapper<RoomNodeRel>()
                .in(BaseEntity::getPkid, roomNodeRelIds).set(RoomNodeRel::getIsEnable, false));


        //解除参会人员终端绑定
        Map<String, Object> params = new HashMap<>();
        params.put("nodeIds", nodeIds);
        params.put("meetingRoomNos", Collections.singletonList(roomNo));
        topicUserService.updateNodeIdToNullByParam(params);

        this.updateRelatedRoomNodeIdToNull(roomNodeRelIds);
        this.deleteByIds(Stream.concat(roomNodeRelIds.stream(), relatedRoomNodeIds.stream()).collect(Collectors.toSet()));

        //仅在会议室内使用的，禁用后直接删除
        Set<Integer> onlyInRoomNodeTypes = NodeTypeEnum.ONLY_IN_ROOM_NODE_TYPES.parallelStream().map(NodeTypeEnum::getValue).collect(Collectors.toSet());
        Set<String> onlyInRoomNodeIds = nodeList.parallelStream().filter(e -> onlyInRoomNodeTypes.contains(e.getNodeType())).map(BaseEntity::getPkid).collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(onlyInRoomNodeIds)) {
            nodeService.deleteByNodeIds(onlyInRoomNodeIds);
        }

    }

    @Override
    public void updateRoomNodeEnable(String roomNo, Set<String> nodeIds) {

        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);

        //获取终端信息
        List<Node> nodeList = nodeService.listByIds(nodeIds);
        //获取会议室终端信息
//        Weekend<RoomNodeRel> roomNodeRelWeekend = Weekend.of(RoomNodeRel.class);
//        WeekendCriteria<RoomNodeRel, Object> roomNodeRelWeekendCriteria = roomNodeRelWeekend.weekendCriteria();
//        roomNodeRelWeekendCriteria.andIn(RoomNodeRel::getNodeId, nodeIds);
//        roomNodeRelWeekendCriteria.andEqualTo(RoomNodeRel::getRoomNo, roomNo);
        List<RoomNodeRel> currentRoomNodeList = super.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .in(RoomNodeRel::getNodeId, nodeIds)
                .eq(RoomNodeRel::getRoomNo, roomNo));
        Map<String, RoomNodeRel> roomNodeRelMap = currentRoomNodeList.stream().collect(Collectors.toMap(RoomNodeRel::getNodeId, e -> e, (e1, e2) -> e1));

        Map<Integer, NodeTypeEnum> nodeTypeEnumMap = Arrays.stream(NodeTypeEnum.values()).collect(Collectors.toMap(NodeTypeEnum::getValue, e -> e, (e1, e2) -> e1));

        //会议室桌牌配置
        BoardroomParamConfig.TableConfig tableConfig = Optional.ofNullable(paramConfigBusinessService.findOne(boardroom.getPkid(), BoardroomParamConfig.TABLE_CONFIG.name())).map(ParamConfigBusiness::getConfigValue).map(e -> JSONObject.parseObject(e, BoardroomParamConfig.TableConfig.class)).orElseGet(() -> BoardroomParamConfig.TableConfig.defaultTableConfig);
        //终端自动绑定
        boolean nodeAutomaticBind = BooleanUtil.toBoolean(tableConfig.getNodeAutomaticBind());


        for (Node node : nodeList) {


            //升降器，自动生成桌牌
            String roomTableNodeRelId = null;
            if (nodeAutomaticBind && NodeTypeEnum.elevator.getValue().equals(node.getNodeType())) {
                RoomNodeRel roomTableNodeRel = this.saveAutoCreateTable(tableConfig, roomNo, node);
                roomTableNodeRelId = roomTableNodeRel.getPkid();
            }

            NodeTypeEnum nodeTypeEnum = Optional.ofNullable(nodeTypeEnumMap.get(node.getNodeType())).orElse(NodeTypeEnum.elevator);

            RoomNodeRel roomNodeRel = Optional.ofNullable(roomNodeRelMap.get(node.getPkid())).orElseGet(RoomNodeRel::new);

            NodeSaveDTO nodeSaveDTO = new NodeSaveDTO();
            nodeSaveDTO.setNodeId(node.getPkid());
            //不更新终端信息
            nodeSaveDTO.setIsUpdateNodeFlag(false);

            RoomNodeSaveDTO roomNodeSaveDTO = new RoomNodeSaveDTO();
            roomNodeSaveDTO.setRoomNo(roomNo);
            roomNodeSaveDTO.setNodeInfo(nodeSaveDTO);
            roomNodeSaveDTO.setLayoutNodeStyle(nodeTypeEnum.getLayoutElementIconEnum().getStyle());
            roomNodeSaveDTO.setLayoutChairStyle(RoomNodeLayoutIconEnum.layoutChair.getStyle());
            roomNodeSaveDTO.setRoomNodeId(roomNodeRel.getPkid());
            roomNodeSaveDTO.setIsEnable(true);
            roomNodeSaveDTO.setRelevanceRoomNodeId(roomTableNodeRelId);
            this.saveRoomNode(roomNodeSaveDTO);

        }


    }

    public RoomNodeRel saveAutoCreateTable(BoardroomParamConfig.TableConfig tableConfig, String roomNo, Node node) {

        NodeSaveDTO tableNodeSaveDTO = new NodeSaveDTO();
        String tableNodeIp = tableConfig.getTableNetworkSegment().replace("*", Optional.ofNullable(IPAdrressUtil.getIpLast(node.getNodeIp())).orElse("1"));
        tableNodeSaveDTO.setNodeNo(node.getNodeNo());
        tableNodeSaveDTO.setNodeStatus(NodeStatus.notStarted.getValue());
        tableNodeSaveDTO.setEqNo(node.getNodeNo());
        tableNodeSaveDTO.setNodeIp(tableNodeIp);
        Integer tableNodeType = tableConfig.getTableNodeType();
        if(tableNodeType != null){
            NodeTypeEnum nodeTypeEnum = NodeTypeEnum.getType(tableNodeType);
            tableNodeSaveDTO.setNodeType(nodeTypeEnum.getValue());
            tableNodeSaveDTO.setSystemType(nodeTypeEnum.getDefaultSystem().getValue());
        }else{
            tableNodeSaveDTO.setNodeType(NodeTypeEnum.tablePlate.getValue());
            tableNodeSaveDTO.setSystemType(NodeTypeEnum.tablePlate.getDefaultSystem().getValue());
        }


        NodeSaveDTO.NodeDetailInfo nodeDetailInfo = new NodeSaveDTO.NodeDetailInfo();
        nodeDetailInfo.setNodePort(tableConfig.getTableDefaultPort());
        tableNodeSaveDTO.setNodeDetailInfo(nodeDetailInfo);

        RoomNodeSaveDTO roomTableNodeSaveDTO = new RoomNodeSaveDTO();
        roomTableNodeSaveDTO.setRoomNo(roomNo);
        roomTableNodeSaveDTO.setNodeInfo(tableNodeSaveDTO);
        roomTableNodeSaveDTO.setLayoutNodeStyle(NodeTypeEnum.tablePlate.getLayoutElementIconEnum().getStyle());
        roomTableNodeSaveDTO.setRoomNodeId(null);
        roomTableNodeSaveDTO.setIsEnable(true);
        RoomNodeRel roomTableNodeRel = this.saveRoomNode(roomTableNodeSaveDTO);
        return roomTableNodeRel;
    }


    @Override
    public RoomNodeRel saveRoomNode(RoomNodeSaveDTO roomNodeSaveDTO) {

        //先保存终端信息
        Node node = nodeService.saveNode(roomNodeSaveDTO.getNodeInfo());

        NodeTypeEnum nodeTypeEnum = NodeTypeEnum.getType(node.getNodeType());

        //获取会议室终端信息
        String roomNo = roomNodeSaveDTO.getRoomNo();
        //与会议室其他终端进行关联
        String relevanceRoomNodeId = roomNodeSaveDTO.getRelevanceRoomNodeId();
        RoomNodeRel roomNodeRel = Optional.ofNullable(roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(node.getPkid(), roomNo)).orElseGet(RoomNodeRel::new);

        //保存会议室终端关联信息
        roomNodeRel.setRoomNo(roomNo);
        roomNodeRel.setNodeId(node.getPkid());
        roomNodeRel.setSort(roomNodeSaveDTO.getSort());
        roomNodeRel.setRelatedRoomNodeId(relevanceRoomNodeId);
        roomNodeRel.setLayoutTemplateId(roomNodeSaveDTO.getFrontTemplateId());
        //默认启用状态
        if (roomNodeSaveDTO.getIsEnable() != null) {
            roomNodeRel.setIsEnable(roomNodeSaveDTO.getIsEnable());
        } else {
            roomNodeRel.setIsEnable(BaseEntity.validPrimaryKey(roomNodeRel.getPkid()) ? roomNodeRel.getIsEnable() : true);
        }

        //删除被关联会议室终端现有的关联关系
        if (BaseEntity.validPrimaryKey(relevanceRoomNodeId)) {
            roomNodeRelService.updateRelatedRoomNodeIdToNull(Collections.singleton(relevanceRoomNodeId));
        }

        roomNodeRelService.saveOrUpdate(roomNodeRel);


        //不允许在多会议室授权的终端，应该取消他们在其他会议室的授权
        if (!Node.ALLOW_MULTI_ROOM_AUTH_TYPES.contains(node.getNodeType())) {
            List<RoomNodeRel> otherRoomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                    .eq(RoomNodeRel::getNodeId, node.getPkid())).stream().filter(e -> !e.getRoomNo().equals(roomNo)).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(otherRoomNodeRelList)) {
                Set<String> otherRoomNodeRelIds = otherRoomNodeRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
//                SqlCriteriaHelper<RoomNodeRel> criteriaHelper1 = SqlCriteriaHelper.custom(RoomNodeRel.class);
//                criteriaHelper1.andIn(BaseEntity::getPkid, otherRoomNodeRelIds);
//                Example.Builder builder1 = Example.builder(RoomNodeRel.class);
//                builder1.where(criteriaHelper1);
//                RoomNodeRel otherRoomNodeRel = new RoomNodeRel();
//                otherRoomNodeRel.setIsEnable(false);
//                roomNodeRelService.updateByExampleSelective(otherRoomNodeRel, builder1.build());
                roomNodeRelService.update(new LambdaUpdateWrapper<RoomNodeRel>()
                        .in(BaseEntity::getPkid, otherRoomNodeRelIds)
                        .set(RoomNodeRel::getIsEnable, false));
            }
        }


        //保存会议室终端布局信息-终端布局
        roomNodeLayoutService.saveNodeLayout(roomNodeRel.getPkid(), null, roomNodeSaveDTO.getLayoutNodeStyle(), RoomNodeLayoutIconEnum.Type.device);

        //保存会议室终端布局信息-终端座位布局
        if (nodeTypeEnum.getHasChair()) {
            roomNodeLayoutService.saveNodeLayout(roomNodeRel.getPkid(), null, roomNodeSaveDTO.getLayoutChairStyle(), RoomNodeLayoutIconEnum.Type.chair);
        }
        //没有座位的终端，删除终端座位布局
        else {

//            Weekend<RoomNodeLayout> roomNodeLayoutWeekend = Weekend.of(RoomNodeLayout.class);
//            WeekendCriteria<RoomNodeLayout, Object> roomNodeLayoutObjectWeekendCriteria = roomNodeLayoutWeekend.weekendCriteria();
//            roomNodeLayoutObjectWeekendCriteria.andEqualTo(RoomNodeLayout::getLayoutType, RoomNodeLayoutIconEnum.Type.chair.name());
//            roomNodeLayoutObjectWeekendCriteria.andEqualTo(RoomNodeLayout::getRoomNodeId, roomNodeRel.getPkid());
//            roomNodeLayoutService.deleteByExample(roomNodeLayoutWeekend);
            roomNodeLayoutService.remove(new LambdaQueryWrapperX<RoomNodeLayout>()
                    .eq(RoomNodeLayout::getLayoutType, RoomNodeLayoutIconEnum.Type.chair.name())
                    .eq(RoomNodeLayout::getRoomNodeId, roomNodeRel.getPkid()));
        }


        return roomNodeRel;
    }


    @Override
    public void updateRelatedRoomNodeIdToNull(Set<String> relatedRoomNodeIds) {
        if (CollUtil.isEmpty(relatedRoomNodeIds)) {
            return;
        }
        roomNodeRelMapper.updateRelatedRoomNodeIdToNull(relatedRoomNodeIds);
    }
}
