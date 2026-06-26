package com.deskmedia.api;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.deskmedia.api.request.*;
import com.deskmedia.api.response.*;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.business.nodelayout.service.RoomNodeLayoutService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.PublicNodeBoardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.PublicNodeBoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.enumer.BoardRoomStatus;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 会议室模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("room")
public class RoomApi extends BaseApi {

    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private RoomNodeLayoutService roomNodeLayoutService;
    @Autowired
    private PublicNodeBoardroomService publicNodeBoardroomService;
    @Autowired
    private PublicNodeService publicNodeService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private RoomMeetingService roomMeetingService;


    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final long HOUR = 60 * 60 * 1000;


    /**
     * 获取会议室列表
     * @param request
     * @return
     */
    @Log(title = "获取会议室列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list")
    public ResultBean list(@RequestBody RoomListRequest request){

        ArrayList<RoomListResponse> roomListResponses = new ArrayList<>();
        List<String> roomNos = request.getRoomNos();
        List<String> excludeRoomNos = request.getExcludeRoomNos();
        List<String> publicNodeIds = request.getPublicNodeIds();
        List<Integer> statuses = request.getStatuses();
        Integer maxUserNum = request.getMaxUserNum();

        //设置默认会议室状态
        if(CollUtil.isEmpty(statuses)){
            statuses = Arrays.asList(BoardRoomStatus.enabled.getValue(), BoardRoomStatus.useing.getValue());
        }

        //获取指定会议室列表
        LambdaQueryChainWrapper<Boardroom> query = boardroomService.lambdaQuery().in(Boardroom::getStatus, statuses);
        if(CollUtil.isNotEmpty(roomNos)){
            query.in(Boardroom::getRoomNo, roomNos);
        }
        if(CollUtil.isNotEmpty(excludeRoomNos)){
            query.notIn(BaseEntity::getPkid, excludeRoomNos);
        }
        if(CollUtil.isNotEmpty(publicNodeIds)){
            Set<String> roomNoIds = publicNodeBoardroomService.lambdaQuery().in(PublicNodeBoardroom::getPublicNodeId, publicNodeIds).list().stream().map(PublicNodeBoardroom::getBoardroomId).collect(Collectors.toSet());
            //没有符合条件会议室，则返回空
            if(CollUtil.isEmpty(roomNoIds)){
                return ok(roomListResponses);
            }
            query.in(BaseEntity::getPkid, roomNoIds);
        }
        if(maxUserNum != null){
            query.in(Boardroom::getMaxUserNum, maxUserNum);
        }



        List<Boardroom> boardroomList = query.list();
        //获取每个会议室的配置信息
         for (Boardroom boardroom : boardroomList) {
            RoomListResponse roomListResponse = RoomListResponse.entityTo(boardroom);

            roomListResponses.add(roomListResponse);
        }

        return ok(roomListResponses);

    }


    /**
     * 获取会议室终端信息
     * @param request
     * @return
     */
    @PostMapping("node")
    public ResultBean node(@RequestBody RoomNodeRequest request){

        if(StrUtil.isBlank(request.getNodeId())){
            return fail("请输入终端id");
        }

        if(StrUtil.isBlank(request.getRoomNo())){
            return fail("请输入会议室编号");
        }

        Node node = nodeService.getById(request.getNodeId());
        if(node == null){
            return fail("未获取到终端信息");
        }

        //获取会议室终端关联信息
        RoomNodeRel roomNodeRel = roomNodeRelService.findRoomNodeRelByNodeIdAndRoomNo(request.getNodeId(), request.getRoomNo());
        if(roomNodeRel == null){
            return fail("未获取到会议室终端关联信息");
        }

        RoomNodeResponse response = RoomNodeResponse.entityTo(roomNodeRel, node);
        return ok(response);

    }




    private String getEndTime(String startTime) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        try {
            Date date = sdf.parse(startTime);
            return sdf.format(new Date(date.getTime() + HOUR));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return "";
    }


    private List<String> filterIds(List<String> ids, int size) {
        Map<String, Integer> map = new HashMap<>();
        for (String id : ids) {
            map.put(id, map.getOrDefault(id, 0) + 1);
        }
        List<String> rs = new ArrayList<>();
        for (String key : map.keySet()) {
            if (map.get(key) == size) {
                rs.add(key);
            }
        }
        return rs;
    }

    /**
     * 会议室终端列表
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/8 13:57
     */
    @PostMapping("nodeList")
    public ResultBean nodeList(@RequestBody NodeListRequest request) {

        String roomNo = request.getRoomNo();

        if(StrUtil.isBlank(roomNo)){
            return fail("请输入会议室编号");
        }

//        RoomNodeRel roomNodeRelParam = new RoomNodeRel();
//        roomNodeRelParam.setRoomNo(roomNo);
//        roomNodeRelParam.setIsEnable(true);
        List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .eq(RoomNodeRel::getRoomNo, roomNo)
                .eq(RoomNodeRel::getIsEnable, true));
        //获取会议室终端的终端信息
        List<String> nodeIds = roomNodeRelList.parallelStream().map(RoomNodeRel::getNodeId).collect(Collectors.toList());
        List<Node> nodeList = nodeService.findByIds(nodeIds);


        Map<String, Node> nodeIdToSelfMap = nodeList.parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, node -> node, (node1, node2) -> node1));
        //设置终端信息
        roomNodeRelList.forEach(roomNodeRel -> roomNodeRel.setNode(nodeIdToSelfMap.get(roomNodeRel.getNodeId())));
        //转为响应结构
        List<NodeListResponse> responses = roomNodeRelList.parallelStream().filter(roomNodeRel -> roomNodeRel != null && roomNodeRel.getNode() != null).map(NodeListResponse::entityTo).collect(Collectors.toList());

        return ok(responses);
    }


    /**
     * 会议室终端布局列表
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/8 13:57
     */
    @PostMapping("node/layoutList")
    public ResultBean nodeLayoutList(@RequestBody RoomNodeLayoutListRequest request) {

        List<String> roomNodeIds = request.getRoomNodeIds();
        if(CollUtil.isEmpty(roomNodeIds)){
            return fail("请输入会议室终端id");
        }


        //获取会议室终端布局信息
        List<RoomNodeLayout> roomNodeLayoutList = roomNodeLayoutService.findByRoomNodeIds(roomNodeIds);
        //转为响应结构
        List<RoomNodeLayoutListResponse> responses = roomNodeLayoutList.parallelStream().map(RoomNodeLayoutListResponse::entityTo).collect(Collectors.toList());

        return ok(responses);
    }



    /**
     * 会议室设备列表
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/21 16:13
     */
    @PostMapping("publicNodeList")
    public ResultBean publicNodeList(@RequestBody RoomPublicNodeListRequest request) {

        String roomNo = request.getRoomNo();
        if(StrUtil.isBlank(roomNo)){
            return fail("请输入会议室编号");
        }

        List<PublicNodeBoardroom> nodeBoardroomList = publicNodeBoardroomService.findByRoomNos(Collections.singletonList(roomNo));
        List<String> publicNodeIds = nodeBoardroomList.parallelStream().map(PublicNodeBoardroom::getPublicNodeId).collect(Collectors.toList());
        List<PublicNode> publicNodeList = publicNodeService.listByIds(publicNodeIds);
        //转为响应结构
        List<RoomPublicNodeListResponse> responses = publicNodeList.stream().map(RoomPublicNodeListResponse::entityTo).collect(Collectors.toList());
        return ok(responses);
    }




}
