package com.deskmedia.api;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.api.request.*;
import com.deskmedia.api.response.*;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.*;
import com.deskmedia.business.device.service.DeviceControlService;
import com.deskmedia.business.device.service.EquipmentMonitoringService;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.entity.NodeDetail;
import com.deskmedia.business.node.service.NodeDetailService;
import com.deskmedia.business.tenant.entity.TenantNode;
import com.deskmedia.business.tenant.service.TenantNodeService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.device.entity.EquipmentMonitoring;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.enumer.*;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.IPAdrressUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 终端模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@Slf4j
@RestController
@RequestMapping("node")
public class NodeApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(NodeApi.class);

    @Autowired
    private NodeService nodeService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private EquipmentMonitoringService equipmentMonitoringService;
    @Autowired
    private TenantNodeService tenantNodeService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private NodeDetailService nodeDetailService;
    @Autowired
    private DeviceControlService deviceControlService;




    /**
     * Created with IntelliJ IDEA.
     * Description: 获取终端授权许可号
     * 该接口会根据会议室编号验证终端是否授权，如果会议室编号存在
     * 则判断终端在该会议室下有没有授权，如果会议室编号不存在则验证该终端有没有在任意会议室授权
     * 如果终端只在一个会议室授权则将会议室编号更新至许可号（token）中
     * 如果指定了会议室则将会议室编号保存至许可号（token）中
     * 如果终端已授权则返回终端基础信息（不包含会议室终端信息）
     *
     * @return com.deskmedia.base.ResultBean<java.lang.String>
     * @Author chenjiacheng
     * @Date 2019/7/1 14:10
     */
    @Log(title = "获取终端授权许可号", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("auth")
    public ResultBean auth(HttpServletRequest httpServletRequest, @RequestBody NodeAuthRequest request) {

        if (StrUtil.isEmpty(request.getNodeMac())) {
            return fail("请输入终端MAC地址");
        }


        //获取终端信息
        Node node = nodeService.getOne(new LambdaQueryWrapperX<Node>()
                .eq(Node::getMac, request.getNodeMac()));
        if (node == null) {
            return fail("未获取到终端信息，请先申请终端接入").setCode(ConstKit.NOT_PERMISSIONS);
        }

        //获取终端在所有租户下的关联列表
        List<TenantNode> tenantNodes = tenantNodeService.findListByNodeIds(Collections.singletonList(node.getPkid()));

        //获取终端在租户下的授权信息
        //当前业务终端只会在一个租户下授权
        TenantNode tenantPermitNode = tenantNodes.stream().filter((TenantNode::getPermitStatus)).findAny().orElse(null);

        //如果终端在任何租户下都没有授过权
        if (tenantPermitNode == null) {
            return fail("该终端已申请接入，请等待授权").setCode(ConstKit.NOT_PERMISSIONS);
        }


        //获取终端所属的会议室列表（终端属于多个会议室或不属于任何会议室）
//        RoomNodeRel enableRoomNodeRelParam = new RoomNodeRel();
//        enableRoomNodeRelParam.setNodeId(node.getPkid());
//        enableRoomNodeRelParam.setIsEnable(true);
        List<RoomNodeRel> enableRoomNodeRel = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .eq(RoomNodeRel::getNodeId, node.getPkid())
                .eq(RoomNodeRel::getIsEnable, true));

        //终端授权信息
        AuthInfo authInfo = new AuthInfo();
        //设置终端ID
        authInfo.setNodeId(node.getPkid());
        //设置租户信息
        authInfo.setTenantId(tenantPermitNode.getTenantId());
        //设置终端mac地址
        authInfo.setNodeMac(node.getMac());
        //终端授权码
        updateAuthInfo(authInfo);
        NodeAuthResponse response = NodeAuthResponse.entityTo(node);
        response.setRoomNos(enableRoomNodeRel.parallelStream().map(RoomNodeRel::getRoomNo).collect(Collectors.toSet()));
        response.setTenantId(tenantPermitNode.getTenantId());
        return ok(response);
    }


    /**
     * 终端申请接入
     * 如果没有指定会议室则向全部会议室申请授权
     *
     * @param servletRequest
     * @return com.deskmedia.base.ResultBean
     * @Author chenjiacheng
     * @Date 2019/7/1 14:31
     */
    @Log(title = "终端申请接入", event = LogEvent.add, module = MenuEnum.CLIENT)
    @PostMapping("apply")
    public synchronized ResultBean apply(HttpServletRequest servletRequest, @RequestBody NodeApplyRequest request) {

        //终端IP地址
        String nodeIp = StrUtil.isNotEmpty(request.getNodeIp()) ? request.getNodeIp() : IPAdrressUtil.getIpAdrress(servletRequest);

        if (StrUtil.isEmpty(request.getNodeMac())) {
            return fail("请输入终端MAC地址");
        }

        //获取终端信息
        Node node = nodeService.getOne(new LambdaQueryWrapperX<Node>()
                .eq(Node::getMac, request.getNodeMac()));

        //验证终端是否已经申请接入
        if (node == null) {


            //默认升降器类型
            Integer nodeType = Optional.ofNullable(request.getNodeType()).orElse(NodeTypeEnum.elevator.getValue());
            Integer nodeSystemType = Optional.ofNullable(request.getNodeSystemType()).orElse(NodeTypeEnum.getType(nodeType).getDefaultSystem().getValue());
            //终端信息
            node = nodeService.insertNodeApply(request.getNodeMac(), nodeIp, nodeType, nodeSystemType);


        } else {

            //获取终端在所有租户下的关联列表
            List<TenantNode> tenantNodes = tenantNodeService.findListByNodeIds(Collections.singletonList(node.getPkid()));
            //获取终端在租户下的授权信息
            //当前业务终端只会在一个租户下授权
            TenantNode orgPermitNode = tenantNodes.stream().filter((TenantNode::getPermitStatus)).findAny().orElse(null);
            //如果终端在任何租户下都没有授过权
            if (orgPermitNode != null) {
                return ok("该终端已申请接入，请等待授权");
            }
        }

        logger.info("客户端申请授权成功");

        NodeApplyResponse response = NodeApplyResponse.entityTo(node);
        return new ResultBean(response).setMsg("该终端已申请接入，请等待授权");
    }


    /**
     * 保存设备状态数据,客户端接口，第三方接口
     *
     * @param params
     * @return
     */
    @PostMapping("/saveEquMonitoring")
    public ResultBean saveEquMonitoring(HttpServletRequest request, @RequestBody JSONObject params) {
        String mac = params.getString("mac");
        String pass = params.getString("pass");
        if (StringUtils.isEmpty(mac)) {
            logger.info("终端mac不能为空", params.toJSONString());
            return ok();
        }
        //头数据中是否能保存
        String isSave = request.getHeader("pass");
        boolean isSRC = false;
        if (StringUtils.isNotEmpty(isSave)) {
            isSRC = pass.equals(isSave);
        }
        //两种条件满足其一
        if (!validateEncryKey(pass) && !isSRC) {
            logger.info("密钥：", params.getString("pass") + " 不通过");
            return ok();
        }
        EquipmentMonitoring equmonitoring = new EquipmentMonitoring();
        equmonitoring.setNodeMac(mac);
        //查询是否保存过
        List<EquipmentMonitoring> list = equipmentMonitoringService.list(new LambdaQueryWrapperX<EquipmentMonitoring>()
                .eq(EquipmentMonitoring::getNodeMac, mac));
        //保存过就赋值
        if (CollectionUtil.isNotEmpty(list)) {
            equmonitoring = list.get(0);
        }
        //保存状态监控
        equipmentMonitoringService.saveEquMonitoringByClient(equmonitoring, params);
        return ok();
    }

    /**
     * 保存设备状态中的网络状态
     *
     * @param params
     * @return
     */
    @PostMapping("/updateEquMonitoringNetwork")
    public ResultBean updateEquMonitoringNetwork(HttpServletRequest request, @RequestBody JSONObject params) {
        //当前入座的信息
        AuthInfo auth = getAuthInfo();
        String mid = auth == null ? null : auth.getMeetingId();
        String uid = auth == null ? null : auth.getUserId();
        //上传的网络信息
        String network = params.getString("network");
        String mac = params.getString("mac");
        String wifissid = params.getString("wifiSsid");
        String availMem = params.getString("availMem");
        if (StringUtils.isEmpty(mac)) {
            logger.info("终端mac不能为空", params.toJSONString());
            return ok();
        }
        if (StringUtils.isEmpty(network)) {
            logger.info("终端network不能为空", params.toJSONString());
            return ok();
        }
        EquipmentMonitoring equmonitoring = new EquipmentMonitoring();
        equmonitoring.setNodeMac(mac);
        //查询是否保存过
        List<EquipmentMonitoring> list = equipmentMonitoringService.list(new LambdaQueryWrapperX<EquipmentMonitoring>()
                .eq(EquipmentMonitoring::getNodeMac, mac));
        //保存过就赋值
        if (CollectionUtil.isNotEmpty(list)) {
            equmonitoring = list.get(0);
            //终端IP地址
            String nodeIp = IPAdrressUtil.getIpAdrress(request);
            equipmentMonitoringService.updateEquMonitoringByClient(equmonitoring, nodeIp, network, wifissid, mid, uid, availMem, params);
        } else {
            logger.info(mac + " 未保存过，无法自动更新网络延迟", params.toJSONString());
        }
        return ok();
    }


    /**
     * 获取终端同屏参数
     *
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/25 11:17
     */
    @PostMapping("sameScreenParam")
    public ResultBean sameScreenParam(@RequestBody NodeSameScreenRequest request) {

        String meetingId = request.getMeetingId();
        String sendNodeId = request.getSendNodeId();
        List<String> receiveNodeIds = request.getReceiveNodeIds();

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }

        //获取发送方终端信息
        if (BaseEntity.invalidPrimaryKey(sendNodeId)) {
            return fail("请输入发送方终端id");
        }

        Node sendNode = nodeService.getById(sendNodeId);
        if (sendNode == null) {
            return fail("未获取到发送方终端信息");
        }

        //被同屏的终端列表
        List<Node> passiveSameScreenNodeList = new ArrayList<>();

        //准备被同屏终端列表
        {
            //如果指定了被同屏的终端
            if (CollUtil.isNotEmpty(receiveNodeIds)) {
                passiveSameScreenNodeList.addAll(nodeService.findByIds(receiveNodeIds));
                if (CollUtil.isEmpty(passiveSameScreenNodeList)) {
                    return fail("未获取到被同屏终端信息");
                }
            }

            //没有指定被同屏终端，则同屏所有参会终端
            if (CollUtil.isEmpty(receiveNodeIds)) {

                //获取会议下已经安排人的终端
                List<String> sittingNodeIds = new ArrayList<>();
                if (BaseEntity.validPrimaryKey(meetingId)) {
//                    TopicUser topicUserParam = new TopicUser();
//                    topicUserParam.setMeetingId(meetingId);
                    sittingNodeIds.addAll(topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                            .eq(TopicUser::getMeetingId, meetingId)).parallelStream().filter(topicUser -> BaseEntity.validPrimaryKey(topicUser.getNodeId())).map(TopicUser::getNodeId).collect(Collectors.toSet()));
                }

                passiveSameScreenNodeList.addAll(nodeService.findByIds(sittingNodeIds));
                if (CollUtil.isEmpty(passiveSameScreenNodeList)) {
                    return fail("未获取到符合条件的终端，请检查参会人员是否已入座");
                }
            }
        }

        //获取发送方终端系统类型
        BaseEnum baseEnumTemp1 = BaseEnum.getEnumByValue(NodeSystemEnum.class, sendNode.getSystemType());
        if (baseEnumTemp1 == null) {
            return fail("未获取到发送方终端系统类型");
        }
        NodeSystemEnum sendNodeSystemEnum = (NodeSystemEnum) baseEnumTemp1;
        List<NodeSameScreenProtocolEnum> sendSupportProtocols = new ArrayList<>(sendNodeSystemEnum.getSendSameScreenProtocols());
        Set<Integer> nodeSystemTypeSet = passiveSameScreenNodeList.parallelStream().map(Node::getSystemType).collect(Collectors.toSet());
        List<NodeSystemEnum> nodeSystemEnumList = nodeSystemTypeSet.parallelStream().map(systemType -> BaseEnum.getEnumByValue(NodeSystemEnum.class, systemType)).filter(Objects::nonNull).map(baseEnum -> baseEnum).collect(Collectors.toList());

        //以发送方能发送的同屏协议为基础，再根据被同屏终端的操作系统所支持的同屏协议的交集，获取优先级最高的同屏协议
        for (NodeSystemEnum systemTypeEnum : nodeSystemEnumList) {
            sendSupportProtocols.retainAll(systemTypeEnum.getReceiveSameScreenProtocols());
        }

        //获取最终发送的同屏协议
        /*NodeSameScreenProtocolEnum optimalProtocol = sendSupportProtocols.stream().min(Comparator.comparingInt(NodeSameScreenProtocolEnum::getSort)).orElse(null);
        if (optimalProtocol == null) {
            return fail("当前终端无法兼容其他终端的同屏协议");
        }*/
        //WEBRTC未实现，暂时固定RTMP
        NodeSameScreenProtocolEnum optimalProtocol = NodeSameScreenProtocolEnum.RTMP;

        //将终端对应的系统名称列表
        List<Integer> systemNameList = nodeSystemEnumList.stream().map(NodeSystemEnum::getValue).collect(Collectors.toList());
        //拼装响应结构
        NodeSameScreenResponse response = new NodeSameScreenResponse();
        response.setSameScreenProtocol(optimalProtocol.getValue());
        response.setSystemTypeList(systemNameList);

        return ok(response);
    }


    /**
     * 会议室终端详情
     *
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/8 13:57
     */
    @PostMapping("detail")
    public ResultBean detail(@RequestBody RoomNodeDetailRequest request) {

        String nodeId = request.getNodeId();

        if (StrUtil.isBlank(nodeId)) {
            return fail("请输入终端id");
        }

        //获取到终端信息
        Node node = nodeService.getById(nodeId);
        if (node == null) {
            return fail("未获取到终端信息");
        }

//        NodeDetail nodeDetailParam = new NodeDetail();
//        nodeDetailParam.setNodeId(node.getPkid());
        NodeDetail nodeDetail = nodeDetailService.list(new LambdaQueryWrapperX<NodeDetail>()
                .eq(NodeDetail::getNodeId, nodeId)).stream().findFirst().orElse(null);

        //转为响应结构
        RoomNodeDetailResponse response = RoomNodeDetailResponse.entityTo(node);
        //设置升降器信息
        response.setNodeDetailInfo(RoomNodeDetailResponse.entityTo(nodeDetail));
        return ok(response);
    }


    /**
     * 终端控制
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 30/7/2024 19:44
     */
    @PostMapping("control")
    public ResultBean control(@RequestBody NodeControlRequest request) {

        Set<String> roomNos = request.getRoomNos();
        if(CollUtil.isEmpty(roomNos)){
            return fail("请输入会议室编号");
        }

        NodeControlRequest.Action action = NodeControlRequest.getAction(request.getAction());
        if(action == null){
            return fail("请输入正确的控制指令");
        }

        String signalType = null;

        if(NodeControlRequest.Action.rise.equals(action)){
            signalType = "rise";
        }
        else if (NodeControlRequest.Action.decline.equals(action)) {
            signalType = "decline";
        }
        else if (NodeControlRequest.Action.stop.equals(action)) {
            signalType = "stop";
        }

        Set<String> nodeIds = Optional.ofNullable(request.getNodeIds()).orElseGet(HashSet::new);

        List<Boardroom> boardroomList = boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                .in(Boardroom::getRoomNo, roomNos));
        for (Boardroom boardroom : boardroomList) {

            try{

                if(NodeControlRequest.Action.rise.equals(action) || NodeControlRequest.Action.decline.equals(action) || NodeControlRequest.Action.stop.equals(action)){

                    if(StrUtil.isBlank(signalType)){
                        return fail("请输入正确的控制指令");
                    }
                    deviceControlService.sendSignal(boardroom, signalType, "all", new ArrayList<>(nodeIds));
                }
                else if(NodeControlRequest.Action.power_on.equals(action)){

                    Set<String> startNodeIds = new HashSet<>();
                    if(CollUtil.isEmpty(nodeIds)){
                        List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                                .eq(RoomNodeRel::getRoomNo, boardroom.getRoomNo()));
                        Set<String> enableNodeIds = roomNodeRelList.parallelStream().filter(RoomNodeRel::getIsEnable).map(RoomNodeRel::getNodeId).collect(Collectors.toSet());
                        startNodeIds.addAll(enableNodeIds);
                    }else{
                        startNodeIds.addAll(nodeIds);
                    }
                    deviceControlService.startup(boardroom.getRoomNo(), new ArrayList<>(startNodeIds));
                }
                else if(NodeControlRequest.Action.power_off.equals(action)){
                    deviceControlService.shutdown(boardroom, new ArrayList<>(nodeIds));
                }

            }catch (Exception e){
                log.error("设备控制失败", e);
            }

        }


        return ok();
    }



    @PostMapping("isHadVoicePickup")
    public ResultBean isHadVoicePickup(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        if(ObjectUtils.isEmpty(meetingId)){
            throw new OtherException("缺少会议室参数");
        }
        return new ResultBean(nodeService.findNodeByMeetingIdAndNodeTypes(meetingId, Collections.singletonList(NodeTypeEnum.voicePickup.getValue())));
    }
}