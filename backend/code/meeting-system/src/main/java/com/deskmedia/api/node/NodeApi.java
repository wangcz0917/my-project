package com.deskmedia.api.node;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.SymmetricAlgorithm;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.device.entity.EquipmentMonitoring;
import com.deskmedia.business.device.entity.EquipmentMonitoringHistory;
import com.deskmedia.business.device.service.EquipmentMonitoringHistoryService;
import com.deskmedia.business.device.service.EquipmentMonitoringService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.mqtt.service.IMqttNodeService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.entity.NodeDetail;
import com.deskmedia.business.node.service.NodeDetailService;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.business.nodelayout.service.RoomNodeLayoutService;
import com.deskmedia.business.other.service.impl.TimingNodeService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.tenant.entity.TenantNode;
import com.deskmedia.business.tenant.service.TenantNodeService;
import com.deskmedia.business.tenant.service.TenantService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.NodeSaveDTO;
import com.deskmedia.dto.RoomNodeSaveDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.vo.NodeVO;
import com.deskmedia.vo.RoomNodeVO;


import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("node")
public class NodeApi extends BaseApi {

    @Autowired
    private NodeService nodeService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private RoomNodeLayoutService roomNodeLayoutService;
    @Autowired
    private NodeDetailService nodeDetailService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private TimingNodeService timingNodeService;
    @Autowired
    private EquipmentMonitoringService equipmentMonitoringService;
    @Autowired
    private EquipmentMonitoringHistoryService equipmentMonitoringHistoryService;
    @Autowired
    private IMqttNodeService imqttNodeService;
    @Autowired
    private TenantService tenantService;
    @Autowired
    private TenantNodeService tenantNodeService;
    @Autowired
    private UserService userService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    /**
     * 终端列表
     *
     * @param params
     */
    @PostMapping("page")
    public ResultBean page(@RequestBody JSONObject params) {

        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        Integer permitStatus = params.getInteger("permitStatus");
        Integer nodeType = params.getInteger("nodeType");

        String search = params.getString("search");
        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);

        Map<String, Object> param = new HashMap<>();
        param.put("search", search);
        param.put("tenantId", tenantId);
        param.put("permitStatus", permitStatus);

        if (nodeType != null && !nodeType.equals(-1)) {
            param.put("nodeTypes", Collections.singletonList(nodeType));
        }

        //根据状态获取当前租户下所有终端
//        TenantNode tenantNodeParam = new TenantNode();
//        tenantNodeParam.setTenantId(tenantId);
//        tenantNodeParam.setPermitStatus(true);
        List<TenantNode> tenantNodeList = tenantNodeService.list(new LambdaQueryWrapperX<TenantNode>()
                .eq(TenantNode::getPermitStatus, true)
                .eq(TenantNode::getTenantId, tenantId));
        Map<String, TenantNode> tenantNodeMap = tenantNodeList.parallelStream().collect(Collectors.toMap(TenantNode::getNodeId, item -> item, (item1, item2) -> item1));

        //未授权
        if (permitStatus.equals(0)) {
            param.put("excludeNodeIds", tenantNodeMap.keySet());
        }
        //已授权
        else if (permitStatus.equals(1)) {
            param.put("includeNodeIds", tenantNodeMap.keySet());
        }


        IPage<Node> page = new Page<>(pageNum, pageSize);
        IPage<Node> nodeIPage = nodeService.findListParams(page, param);
        Set<String> nodeIds = nodeIPage.getRecords().stream().map(BaseEntity::getPkid).collect(Collectors.toSet());

        IPage<JSONObject> IPage = nodeIPage.convert(node -> {
            JSONObject nodeJson = new JSONObject();
            nodeJson.put("id", node.getPkid());
            nodeJson.put("nodeNo", node.getNodeNo());
            nodeJson.put("nodeIp", node.getNodeIp());
            nodeJson.put("mac", node.getMac());
            nodeJson.put("permitStatus", node.getPermitStatus());
            nodeJson.put("nodeTypeText", NodeTypeEnum.getTypeStr(node.getNodeType()));
            nodeJson.put("nodeType", node.getNodeType());
            nodeJson.put("systemTypeText", Optional.ofNullable(NodeSystemEnum.getByValue(node.getSystemType())).map(NodeSystemEnum::getName).orElse("其他"));
            return nodeJson;

        });


        if (CollUtil.isNotEmpty(nodeIds)) {

            //获取终端所在会议室集合
            LambdaQueryWrapperX<RoomNodeRel> roomNodeRelLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
            roomNodeRelLambdaQueryWrapperX.in(RoomNodeRel::getNodeId, nodeIds);
            roomNodeRelLambdaQueryWrapperX.eq(RoomNodeRel::getIsEnable, true);

            List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(roomNodeRelLambdaQueryWrapperX);
            if (CollUtil.isNotEmpty(roomNodeRelList)) {
                Set<String> nodeRoomNos = roomNodeRelList.stream().map(RoomNodeRel::getRoomNo).collect(Collectors.toSet());
                Map<String, Boardroom> boardroomMap = boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                        .in(Boardroom::getRoomNo, nodeRoomNos)).stream().collect(Collectors.toMap(Boardroom::getRoomNo, e -> e, (e1, e2) -> e1));
                roomNodeRelList.parallelStream().forEach(roomNodeRel -> roomNodeRel.setBoardroom(boardroomMap.get(roomNodeRel.getRoomNo())));
                Map<String, List<RoomNodeRel>> roomNodeRelMap = roomNodeRelList.stream().collect(Collectors.groupingBy(RoomNodeRel::getNodeId));
                //设置每个终端的会议室信息
                IPage.getRecords().parallelStream().forEach(nodeJson -> nodeJson.put("roomNames", Optional.ofNullable(roomNodeRelMap.get(Optional.ofNullable(nodeJson.getString("id")).orElse(BaseEntity.PRIMARY_KEY_INVALID_VALUE))).orElseGet(ArrayList::new).stream().map(e -> Optional.ofNullable(e.getBoardroom()).map(Boardroom::getRoomName).orElse(null)).filter(StrUtil::isNotBlank).collect(Collectors.toList())));
            }


        }


        return new ResultBean(IPage);
    }


    /**
     * 终端授权
     *
     * @param params
     */
    @Log(title = "终端授权", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("updatePermit")
    public ResultBean updatePermit(@RequestBody JSONObject params) {

        User user = Optional.ofNullable(userService.getById(SystemContextHelper.getContextUser().getPkid())).orElseGet(User::new);

        String nodeId = params.getString("nodeId");
        String tenantId = params.getString("tenantId");
        Boolean permitStatus = params.getBoolean("permitStatus");

        if (BaseEntity.invalidPrimaryKey(nodeId)) {
            return error("请输入终端id");
        }

        if (BaseEntity.invalidPrimaryKey(tenantId)) {
            return error("请输入租户id");
        } else {
            Tenant tenant = tenantService.getById(tenantId);
            if (tenant == null) {
                return error("未获取到租户信息");
            }
        }

        if (permitStatus == null) {
            return error("请输入正确的终端授权状态");
        }

        //授权终端时验证是否在其他组织授权
        if (permitStatus) {
//            TenantNode tenantNodeParam = new TenantNode();
//            tenantNodeParam.setNodeId(nodeId);
//            tenantNodeParam.setPermitStatus(true);
            TenantNode otherTenantNode = tenantNodeService.list(new LambdaQueryWrapperX<TenantNode>()
                    .eq(TenantNode::getNodeId, nodeId)
                    .eq(TenantNode::getPermitStatus, true)).stream().findAny().orElse(null);
            if (otherTenantNode != null) {
                Tenant otherTenant = Optional.ofNullable(tenantService.getById(otherTenantNode.getTenantId())).orElseGet(Tenant::new);
                return error("该终端已授权至其他租户，租户名：" + otherTenant.getName());
            }
        }
        Node node = nodeService.getById(nodeId);

        //授权终端时验证租户的最大终端授权数量
        if(permitStatus && Node.TENANT_NODE_PERMIT_MAX_TYPE.contains(node.getNodeType())){
            Boolean overMax = tenantNodeService.checkSystemNodePermitOverMax();
            if(overMax){
                return error("授权失败，终端最大授权数量");
            }
        }



        if (node == null) {
            return error("未获取到终端信息");
        }

        Tenant tenant = tenantService.getById(tenantId);

        if (tenant == null) {
            return error("未获取到租户信息");
        }

        tenantNodeService.updateNodePermitStatus(tenantId, nodeId, permitStatus);
        return success("更新成功");
    }


    @PostMapping("getNodeInfo")
    public ResultBean getNodeInfo(@RequestBody JSONObject params) {

        String nodeId = params.getString("nodeId");
        if (BaseEntity.invalidPrimaryKey(nodeId)) {
            return error("请输入终端id");
        }
        Node node = nodeService.getById(nodeId);
        if (node == null) {
            return error("未获取到终端信息");
        }


        NodeVO nodeVO = NodeVO.entityTo(node);
        NodeDetail nodeDetail = nodeDetailService.findByNodeId(node.getPkid());
        if (nodeDetail != null) {
            NodeVO.NodeDetailInfo nodeDetailInfo = NodeVO.entityTo(nodeDetail);
            nodeVO.setNodeDetailInfo(nodeDetailInfo);
        }

        return new ResultBean(nodeVO);
    }

    @PostMapping("getRoomNodeInfo")
    public ResultBean getRoomNodeInfo(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        String nodeId = params.getString("nodeId");
        if (BaseEntity.invalidPrimaryKey(roomNo)) {
            return error("请输入会议室编号");
        }
        if (BaseEntity.invalidPrimaryKey(nodeId)) {
            return error("请输入终端id");
        }
        RoomNodeRel roomNodeRel = roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(nodeId, roomNo);

        if (roomNodeRel == null) {
            return error("未获取到会议室终端信息");
        }

        RoomNodeVO roomNodeVO = new RoomNodeVO();
        roomNodeVO.setRoomNodeId(roomNodeRel.getPkid());

        //根据关联的前屏模板id查询模板的数据
        LayoutTemplate frontLayoutTemplate = Optional.ofNullable(layoutTemplateService.getById(roomNodeRel.getLayoutTemplateId())).orElseGet(LayoutTemplate::new);
        if (BaseEntity.validPrimaryKey(frontLayoutTemplate.getPkid())) {
            RoomNodeVO.FrontTemplateInfo frontTemplateInfo = new RoomNodeVO.FrontTemplateInfo();
            frontTemplateInfo.setId(frontLayoutTemplate.getPkid());
            frontTemplateInfo.setTempName(frontLayoutTemplate.getTempName());
            roomNodeVO.setFrontTemplateInfo(frontTemplateInfo);
        }

        //查询终端关联的会议室终端信息
        String relatedRoomNodeId = roomNodeRel.getRelatedRoomNodeId();
        if (BaseEntity.validPrimaryKey(relatedRoomNodeId)) {
            RoomNodeRel beRoomNodeRel = roomNodeRelService.getById(relatedRoomNodeId);
            if (beRoomNodeRel != null) {
                Node beNode = nodeService.getById(beRoomNodeRel.getNodeId());
                if (beNode != null) {
                    RoomNodeVO.RelevanceRoomNodeInfo relevanceRoomNodeInfo = new RoomNodeVO.RelevanceRoomNodeInfo();
                    relevanceRoomNodeInfo.setRoomNodeId(beRoomNodeRel.getPkid());
                    relevanceRoomNodeInfo.setNodeId(beNode.getPkid());
                    relevanceRoomNodeInfo.setNodeNo(beNode.getNodeNo());
                    roomNodeVO.setRelevanceRoomNodeInfo(relevanceRoomNodeInfo);
                }
            }
        }

        //获取会议室终端布局信息
//        RoomNodeLayout layoutCond = new RoomNodeLayout();
//        layoutCond.setRoomNodeId(roomNodeRel.getPkid());
        List<RoomNodeLayout> layouts = roomNodeLayoutService.list(new LambdaQueryWrapperX<RoomNodeLayout>()
                .eq(RoomNodeLayout::getRoomNodeId, roomNodeRel.getPkid()));

        for (RoomNodeLayout layout : layouts) {
            if (RoomNodeLayoutIconEnum.Type.device.name().equals(layout.getLayoutType())) {
                roomNodeVO.setLayoutNodeStyle(layout.getLayoutStyle());
            }
            if (RoomNodeLayoutIconEnum.Type.chair.name().equals(layout.getLayoutType())) {
                roomNodeVO.setLayoutChairStyle(layout.getLayoutStyle());
            }
        }

        return new ResultBean(roomNodeVO);
    }

    /**
     * 保存终端信息
     *
     * @param nodeSaveDto
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 21/6/2024 14:19
     */
    @PostMapping("saveNode")
    public ResultBean saveNode(@RequestBody NodeSaveDTO nodeSaveDto) {
        try {
            nodeService.saveNode(nodeSaveDto);
            return success("保存成功");
        } catch (Exception e) {
            throw new OtherException("新增终端服务执行出错！", e);
        }
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存会议室终端信息
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/12 11:08
     */
    @Log(title = "保存会议室终端信息", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("saveRoomNode")
    public ResultBean saveRoomNode(@RequestBody RoomNodeSaveDTO roomNodeSaveDTO) {

        String roomNo = roomNodeSaveDTO.getRoomNo();
        if (org.apache.commons.lang3.StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }

        roomNodeRelService.saveRoomNode(roomNodeSaveDTO);

        return success("保存成功");
    }


    /**
     * 删除终端
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/12 17:27
     */
    @Log(title = "删除终端", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("delete")
    public ResultBean delete(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        Set<String> nodeIds = new HashSet<>(Optional.ofNullable(params.getJSONArray("nodeIds")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new));

        if (CollUtil.isEmpty(nodeIds)) {
            return error("请选择要删除的终端");
        }

        //验证是否在其他租户授权
        List<TenantNode> permitTenantNodeList = tenantNodeService.list(new LambdaQueryWrapperX<TenantNode>()
                .in(TenantNode::getNodeId, nodeIds));
        TenantNode permitTenantNode = permitTenantNodeList.parallelStream().filter(Objects::nonNull).filter(TenantNode::getPermitStatus).findFirst().orElse(null);
        if (permitTenantNode != null) {
            Tenant tenant = tenantService.getById(permitTenantNode.getTenantId());
            return error("终端已在租户中授权，租户名：" + tenant.getName());
        }


        //验证是否在其他会议室启用
        List<RoomNodeRel> enableRoomNodeList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .in(RoomNodeRel::getNodeId, nodeIds));
        RoomNodeRel enableRoomNode = enableRoomNodeList.parallelStream().filter(RoomNodeRel::getIsEnable).findAny().orElse(null);
        if (enableRoomNode != null) {
            Boardroom enableBoardroom = boardroomService.findBoardroomByRoomNo(enableRoomNode.getRoomNo());
            return error("终端已在会议室中启用，会议室名：" + enableBoardroom.getRoomName());
        }

        //验证终端是否在正在进行的会议中
        List<Meeting> progressMeetingList = meetingService.findProgressListByNodeIds(new ArrayList<>(nodeIds));
        if (CollUtil.isNotEmpty(progressMeetingList)) {
            return error("终端正在会议中使用无法删除");
        }

        //删除终端
        nodeService.deleteByNodeIds(nodeIds);

        return result;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取终端最大sort
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("findNodeMaxSort")
    public ResultBean findNodeMaxSort(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang3.StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        return new ResultBean(nodeService.findNodeMaxSort(boardroom.getRoomNo()));
    }


    /**
     * 获取未在当前会议室下授权的终端
     *
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2021/12/10 9:16:20
     */
    @PostMapping("getTypeOrRoomNode")
    public ResultBean getTypeOrRoomNode(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        Integer pageSize = (params.getInteger("pageSize") != null ? params.getInteger("pageNum") : Integer.MAX_VALUE);
        Integer pageNum = (params.getInteger("pageNum") != null ? params.getInteger("pageNum") : 1);
        String searchVal = params.getString("searchVal");
        if (org.apache.commons.lang3.StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        // 获取缓存中会议室编号信息
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        // 查询寻的终端类型数组
        Integer[] nodeTypes = {NodeTypeEnum.elevator.getValue(), NodeTypeEnum.bigScreen.getValue(), NodeTypeEnum.pad.getValue(), NodeTypeEnum.doorPlate.getValue()};

        // 查询根据当前会议室编号查询终端集合数据
        List<String> nodeIds = new ArrayList<>();
        List<RoomNodeRel> roomNodeRels = roomNodeRelService.findRoomNodeRelByRoomNo(boardroom.getRoomNo());
        if (CollectionUtil.isNotEmpty(roomNodeRels)) {
            nodeIds = roomNodeRels.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toList());
        }

        // 查询根据终端枚举类型数组查询终端集合数据
        IPage<Node> nodeList = nodeService.findNodePageListByTypeEnumsAndNotNodeIds(pageSize, pageNum, nodeTypes, nodeIds, searchVal);

        // 返回数据
        return new ResultBean(nodeList);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有终端 并获取本会议室下的终端
     *
     * @Author:chenjh
     * @Date:2018/12/5 10:04
     */
    @PostMapping("getNodeAndInRoom")
    public ResultBean getNodeAndInRoom(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang3.StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        Map<String, Object> map = new HashMap<>();
        List<Node> nodeList = nodeService.list();
        // 查询会议室下对应的终端数据集合对象
        List<RoomNodeRel> roomNodeRels = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .eq(RoomNodeRel::getRoomNo, boardroom.getRoomNo()));
        nodeList.forEach(node -> {
            if (StringUtils.isEmpty(node.getMac())) {
                node.setMac("无");
            }
            // 筛选出对的数据
            List<RoomNodeRel> roomNodeRel1 = roomNodeRels.stream().filter(roomNodeRel2 -> roomNodeRel2.getNodeId().equals(node.getPkid())).collect(Collectors.toList());
            // 判断数据不为空
            if (roomNodeRel1.size() > 0) {
                // 获取关联的id放入终端中
                node.setRoomNodeRelId(roomNodeRel1.get(0).getPkid());
            }
        });
        map.put("Nodelist", nodeList);
//        RoomNodeRel roomNodeRel = new RoomNodeRel();
//        roomNodeRel.setRoomNo(boardroom.getRoomNo());
//        roomNodeRel.setIsEnable(true);
        List<RoomNodeRel> list = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .eq(RoomNodeRel::getRoomNo, boardroom.getRoomNo())
                .eq(RoomNodeRel::getIsEnable, true));
        Iterator iterator = list.iterator();
        while (iterator.hasNext()) {
            RoomNodeRel roomNodeRelcheck = (RoomNodeRel) iterator.next();
            Node node = nodeService.getById(roomNodeRelcheck.getNodeId());
            if (node == null) {
                iterator.remove();
            }
        }
        map.put("NodeInRoom", list);
        return new ResultBean(map);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据终端编号查询终端
     *
     * @Author:chenjh
     * @Date:2018/12/5 10:04
     */
    @PostMapping("getNodeByNodeNo")
    public ResultBean getNodeByNodeNo(@RequestBody JSONObject params) {
        String NodeNo = params.getString("NodeNo");
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang3.StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        List<Node> nodeList = nodeService.findNodeByNode(NodeNo);
        // 查询根据当前会议室编号查询终端集合数据
        List<RoomNodeRel> roomNodeRels = roomNodeRelService.findRoomNodeRelByRoomNo(boardroom.getRoomNo());
        //如果当前会议存在终端，过滤掉当前会议室已存在的终端
        if (CollectionUtil.isNotEmpty(roomNodeRels)) {
            List<String> roomNodeIds = roomNodeRels.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toList());
            nodeList = nodeList.stream().filter(node -> !roomNodeIds.contains(node.getPkid())).collect(Collectors.toList());
        }
        return new ResultBean(nodeList);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 验证终端MAC
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/validationNodeMac")
    public ResultBean validationNodeMac(@RequestBody Node node) {

        String nodeId = node.getPkid();
        String mac = node.getMac();
        Node existNode = nodeService.getOne(new LambdaQueryWrapperX<Node>()
                .eq(Node::getMac, mac));
        JSONObject info = new JSONObject();

        if (existNode == null) {
            info.put("status", 0);
        } else if (nodeId == null) {
            info.put("status", 1);
        } else if (existNode.getPkid().equals(nodeId)) {
            info.put("status", 0);
        } else {
            info.put("status", 1);
        }

        return new ResultBean(info);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 验证终端编号
     *
     * @return com.deskmedia.base.ResultBean
     */
    @PostMapping("/validationNodeNo")
    public ResultBean validationEqNo(@RequestBody Node node) {
        String nodeId = node.getPkid();
        JSONObject info = new JSONObject();
        if (StringUtils.isEmpty(node.getNodeNo())) {
            info.put("status", 1);
            info.put("msg", "终端编号不能为空");
            return new ResultBean(info);
        }
        List<Node> nodeInfo = nodeService.list(new LambdaQueryWrapperX<Node>()
                .eq(Node::getNodeNo, node.getNodeNo()));
        if (nodeInfo == null) {
            info.put("status", 0);
            info.put("msg", "ok");
            return new ResultBean(info);
        }
        //所有查询到的id
        List<String> nodeIds = nodeInfo.stream().map(Node::getPkid).collect(Collectors.toList());
        if (nodeId == null) {
            info.put("status", 1);
            info.put("msg", "设备Id为空");
        } else if (nodeIds.contains(nodeId)) {
            info.put("status", 0);
            info.put("msg", "终端编号未改变");
        } else {
            info.put("status", 1);
            info.put("msg", "终端编号重复");
        }
        return new ResultBean(info);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 生成终端最大数量码
     *
     * @Author:chenjiacheng
     * @Date:2019/4/1 14:51
     */
    @PostMapping("/getNodeNumberCode")
    @PermitAll
    public ResultBean validationNodeMac(String encryptKey, String maxNum) {

        if (StrUtil.isEmpty(encryptKey)) {
            throw new OtherException("请输入密匙");
        }

        //验证密匙是否合法
        if (!ConstKit.NODE_NUMBER_ENCRYPT_KEY.equals(encryptKey)) {
            throw new OtherException("非法密匙");
        }

        if (StrUtil.isEmpty(maxNum)) {
            throw new OtherException("请输入终端数量");
        }

        //是否为整数
        if (!NumberUtil.isInteger(maxNum)) {
            throw new OtherException("最大数量只能是整数");
        }

        //密匙
        byte[] key = SecureUtil.generateKey(SymmetricAlgorithm.DES.getValue(), encryptKey.getBytes()).getEncoded();

        SymmetricCrypto des = new SymmetricCrypto(SymmetricAlgorithm.DES, key);

        //加密为16进制表示
        String encryptHex = des.encryptHex(maxNum);

        return new ResultBean(encryptHex);
    }

    /**
     * 中控获取大屏终端列表
     *
     * @return java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @author yezhendong
     * @date 2019/8/26
     */
    @RequestMapping("getBigScreenNodeRelIds")
    public ResultBean getBigScreenNodeRelIds(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        return new ResultBean(roomNodeRelService.getBigScreenNodeRelIds(meetingId));
    }

    /**
     * 搜索WiFi墨水屏桌牌
     *
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2022/4/24 16:40:07
     */
    @PostMapping("searchWiFiTablePlate")
    public ResultBean searchWiFiTablePlate(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang3.StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        nodeService.selectAllWiFiTablePlate(roomNo);
        return new ResultBean();
    }

    /**
     * 获取门牌列表
     *
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年12月7日13:44:18
     */
    @PostMapping("getDoorplateList")
    public ResultBean getDoorplateList(@RequestBody JSONObject params) {

        //返回数据修改
        JSONArray result = new JSONArray();
        String roomNo = params.getString("roomNo");
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");

        //获取终端信息
        IPage<Node> nodeList = nodeService.findNodeListByRoomNoAndType(pageNo, pageSize, roomNo, NodeTypeEnum.doorPlate.getValue());
        return new ResultBean(nodeList);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取设备监控详情列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @Author:chenjiacheng
     * @Date:2018/10/12 15:41
     */
    @ApiOperation(value = "获取设备监控详情列表", notes = "获取设备监控详情列表")
    @Log(title = "获取设备监控详情列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/equMonitoringList")
    public ResultBean equMonitoringList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        String sort = params.getString("sort");
        String rule = params.getString("rule");
        //不能传数组以外字段，防止注入,默认排序status与lastOperateTime
        List<String> sorts = Arrays.asList("status", "current_battery", "avail_memory", "available_space", "last_operate_time", "network");
        //sort2与sort不能信任外部传入，因为会sql注入
        if (StringUtils.isEmpty(sort)) {
            //设置默认值
            params.put("sort", sorts.get(0));
            params.put("sort2", sorts.get(4));
        } else {
            //前端lastOperateTimeStr就是lastOperateTime；
            if (sort.equals("lastOperateTimeStr")) {
                sort = sorts.get(4);
                params.put("sort", sort);
            }
            //设置默认值
            params.put("sort2", sorts.get(4));
            //传入的sort是否合法
            if (sorts.contains(sort)) {
                //需要字符串转数字排序
                if (sort.equals(sorts.get(1)) || sort.equals(sorts.get(2)) || sort.equals(sorts.get(3)) || sort.equals(sorts.get(5))) {
                    params.put("sort", sort + "+0");
                }
                //sort如果和默认的sort2相同，那么就不用添加第二排序字段
                if (sort.equals(sorts.get(4))) {
                    params.put("sort2", null);
                }
            } else {
                params.put("sort", sorts.get(0));
            }
        }
        if (StringUtils.isEmpty(rule)) {
            //默认是否离线
            params.put("rule", "desc");
        }
        //离线超时设备（客户端60秒会上报，所以要两倍时间验证，防止判断了但数据未更新）
        equipmentMonitoringService.updateOfftimeEqui();
        // 获取分页集合数据
        IPage<EquipmentMonitoring> page = equipmentMonitoringService.findPage(params, pageNo, pageSize);
        // 获取集合数据循环附加访问ip地址数据
        //page.getList().forEach(item -> item.setUploadUrl(uploadUrl));
        // 设置返回数据
        return new ResultBean(page);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取设备监控历史列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @Author:chenjiacheng
     * @Date:2018/10/12 15:41
     */
    @ApiOperation(value = "获取设备监控历史列表", notes = "获取设备监控历史列表")
    @Log(title = "获取设备监控历史列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/equMonitoringHistoryList")
    public ResultBean equMonitoringHistoryList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        // 获取分页集合数据
        IPage<EquipmentMonitoringHistory> page = equipmentMonitoringHistoryService.findPage(params, pageNo, pageSize);
        // 设置返回数据
        return new ResultBean(page);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取设备监控历史列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @Author:chenjiacheng
     * @Date:2018/10/12 15:41
     */
    @ApiOperation(value = "清理设备监控历史表", notes = "清理设备监控历史表")
    @Log(title = "清理设备监控历史表", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/deleteEquMonitoringHistory")
    public ResultBean deleteEquMonitoringHistory(@RequestBody JSONObject params) {
        Integer day = params.getInteger("day");
        if (day > 0) {
            //清理指定记录
            equipmentMonitoringHistoryService.deleteEqumonitoringhistoryByDay(day);
        } else {
            // 抛出异常信息
            throw new OtherException("日期不合法");
        }
        // 设置返回数据
        return new ResultBean();
    }

    @PostMapping("systemList")
    public ResultBean systemList() {
        List<JSONObject> systemJsonList = new ArrayList<>();
        NodeSystemEnum[] values = NodeSystemEnum.values();
        for (NodeSystemEnum value : values) {
            JSONObject systemJson = new JSONObject();
            systemJson.put("name", value.getName());
            systemJson.put("value", value.getValue());
            systemJsonList.add(systemJson);
        }
        return new ResultBean(systemJsonList);
    }

    @PostMapping("typeList")
    public ResultBean typeList() {
        List<JSONObject> typeJsonList = new ArrayList<>();
        NodeTypeEnum[] values = NodeTypeEnum.values();
        for (NodeTypeEnum value : values) {
            JSONObject typeJson = new JSONObject();
            typeJson.put("id", value.getValue());
            typeJson.put("name", value.getName());
            typeJson.put("defaultSystem", value.getDefaultSystem().getValue());
            typeJson.put("defaultLayoutStyle", value.getLayoutElementIconEnum().getStyle());
            typeJson.put("needPermit", value.getNeedPermit());
            typeJsonList.add(typeJson);
        }
        return new ResultBean(typeJsonList);
    }


    @PostMapping("roomNodeLayoutList")
    public ResultBean roomNodeLayoutList() {
        List<JSONObject> typeJsonList = new ArrayList<>();
        RoomNodeLayoutIconEnum[] values = RoomNodeLayoutIconEnum.values();
        for (RoomNodeLayoutIconEnum value : values) {
            JSONObject typeJson = new JSONObject();
            typeJson.put("type", value.getType());
            typeJson.put("style", value.getStyle());
            typeJson.put("describe", value.getDescribe());
            typeJsonList.add(typeJson);
        }
        return new ResultBean(typeJsonList);
    }


    @PostMapping("isHadVoicePickup")
    public ResultBean isHadVoicePickup(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        if(ObjectUtils.isEmpty(meetingId)){
            throw new OtherException("缺少会议参数");
        }
        return new ResultBean(nodeService.findNodeByMeetingIdAndNodeTypes(meetingId, Collections.singletonList(NodeTypeEnum.voicePickup.getValue())));
    }


}
