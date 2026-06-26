package com.deskmedia.api.system;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.business.room.entity.*;
import com.deskmedia.business.room.service.*;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.MeetingTypeEnum;
import com.deskmedia.enumer.NodeTypeEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


@RestController
@RequestMapping("boardroom")
public class BoardRoomApi extends BaseApi {

    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private PublicNodeBoardroomService publicNodeBoardroomService;
    @Autowired
    private PublicNodeService publicNodeService;
    @Autowired
    private AreaService areaService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private RoomMeetingService roomMeetingService;

    @Autowired
    private RoomWebSocketRelService roomWebSocketRelService;
    @Autowired
    private RoomTcpRelService roomTcpRelService;
    @Autowired
    private RoomSerialPortRelService roomSerialPortRelService;
    @Autowired
    private RoomApRelService roomApRelService;


    @Value("${upload.root}")
    private String rootPath;
    @Value("${upload.url}")
    private String uploadUrl;


    /**
     * 获取会议室分页列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/5/14 17:06
     */
    @PostMapping("page")
    public ResultBean page(@RequestBody JSONObject params) {
        String search = params.getString("search");

        Integer pageSize = params.getInteger("pageSize");
        Integer pageNo = params.getInteger("pageNo");
        Map<String, Object> pageParams = new HashMap<>();
        pageParams.put("search", search);
        IPage<Boardroom> page = boardroomService.findPage(pageParams, pageNo, pageSize);

        //转为响应结构
        List<JSONObject> boardroomJsonList = new ArrayList<>();
        for (Boardroom boardroom : page.getRecords()) {
            JSONObject boardroomJson = new JSONObject();
            boardroomJson.put("id", boardroom.getPkid());
            boardroomJson.put("roomNo", boardroom.getRoomNo());
            boardroomJson.put("roomName", boardroom.getRoomName());
            boardroomJson.put("canAudit", boardroom.getCanAudit());
            boardroomJson.put("status", boardroom.getStatus());
            boardroomJson.put("updateTime", boardroom.getUpdateTime() == null ? 0 : boardroom.getUpdateTime().getTime());
            boardroomJson.put("ext1", boardroom.getExt1());
            boardroomJsonList.add(boardroomJson);
        }
        Page<JSONObject> resultPage = new Page<>();
        resultPage.setTotal(page.getTotal());
        resultPage.setRecords(boardroomJsonList);

        return new ResultBean(resultPage);
    }


    /**
     * 获取会议室列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/5/14 17:06
     */
    @PostMapping("list")
//    @PreAuthorize("@ss.hasPermission('meeting:list:list')")
    public ResultBean list(@RequestBody JSONObject params) {

        String search = params.getString("search");
        String areaId = params.getString("areaId");
        List<Integer> statuses = Optional.ofNullable(params.getJSONArray("statuses")).map(e -> e.toJavaList(Integer.class)).orElseGet(ArrayList::new);

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("search", search);
        queryParams.put("statuses", statuses);
        queryParams.put("areaId", areaId);

        List<Boardroom> boardroomList = boardroomService.findBoardroomListByParams(queryParams);

        //转为响应结构
        List<JSONObject> boardroomJsonList = new ArrayList<>();
        for (Boardroom boardroom : boardroomList) {
            JSONObject boardroomJson = new JSONObject();
            boardroomJson.put("id", boardroom.getPkid());
            boardroomJson.put("roomNo", boardroom.getRoomNo());
            boardroomJson.put("roomName", boardroom.getRoomName());
            boardroomJsonList.add(boardroomJson);
        }

        return new ResultBean(boardroomJsonList);
    }


    @PostMapping("/info")
    public ResultBean info(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);

        // 获取基础设备
//        PublicNodeBoardroom publicNodeBoardroom = new PublicNodeBoardroom();
//        publicNodeBoardroom.setBoardroomId(boardroom.getPkid());
        List<PublicNodeBoardroom> publicNodeBoardroomList = publicNodeBoardroomService.list(new LambdaQueryWrapperX<PublicNodeBoardroom>()
                .eq(PublicNodeBoardroom::getBoardroomId, boardroom.getPkid()));
        boardroom.setPublicNodeIds(CollUtil.join(publicNodeBoardroomList.stream().map(PublicNodeBoardroom::getPublicNodeId).collect(Collectors.toSet()), ","));

        return new ResultBean(boardroom);
    }


    @Log(title = "删除会议室", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/delroom")
    public ResultBean delroom(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        String[] ids = params.getString("IDs").split(",");
        // 判空
        if (ids == null || ids.length == 0) {
            return error("请选择需要删除项！");
        }

        Set<String> roomIds = CollUtil.set(false, ids);

        List<Boardroom> boardroomList = boardroomService.listByIds(roomIds);
        Set<String> roomNos = boardroomList.stream().map(Boardroom::getRoomNo).collect(Collectors.toSet());

        Map<String, Object> queryMeetingParams = new HashMap<>();
        queryMeetingParams.put("roomNos", roomNos);
        queryMeetingParams.put("statuses", Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
        queryMeetingParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
        Meeting ongoingMeeting = meetingService.findMeetingListByParams(queryMeetingParams).stream().findAny().orElse(null);

        if (ongoingMeeting != null) {
            return error("正在进行中的会议无法删除");
        }

        // 删除会议室
        boardroomService.deleteByIds(roomIds);

        return result.setMsg("删除成功");
    }

    @PostMapping("/getroominfobyid")
    public ResultBean getroominfobyid(@RequestBody Boardroom param) {
        ResultBean result = new ResultBean();
        if (!StringUtils.isEmpty(param.getPkid())) {
            // 根据会议室id查询会议室信息和是否配置桌牌数据
            Boardroom boardroom = boardroomService.findBoardRoomOrIsTableConfigById(param.getPkid());
            // 获取基础设备
//            PublicNodeBoardroom publicNodeBoardroom = new PublicNodeBoardroom();
//            publicNodeBoardroom.setBoardroomId(param.getPkid());
            List<PublicNodeBoardroom> publicNodeBoardroomList = publicNodeBoardroomService.list(new LambdaQueryWrapperX<PublicNodeBoardroom>()
                    .eq(PublicNodeBoardroom::getBoardroomId, boardroom.getPkid()));
            boardroom.setPublicNodeIds(CollUtil.join(publicNodeBoardroomList.stream().map(PublicNodeBoardroom::getPublicNodeId).collect(Collectors.toSet()), ","));

            //获取会议室楼层的信息
            if(BaseEntity.validPrimaryKey(boardroom.getAreaId())){
                Area area = areaService.getById(boardroom.getAreaId());
                String areaPath = Optional.ofNullable(area).map(Area::getAreaPath).orElse(null);
                if(StrUtil.isNotBlank(areaPath)){
                    String[] areaIdPathArray = areaPath.split("/");
                    boardroom.setAreaIds(IntStream.range(1, areaIdPathArray.length).mapToObj(e -> areaIdPathArray[e]).collect(Collectors.toList()));
                }
            }

            /*// 获取会议室对应的升降命令配置
            BoardroomConfiguration boardroomConfiguration = boardroomConfigurationService.getBoardroomConfigurationByRoomIdConfigNo(boardroom.getPkid(), ConstKit.RISE_FALL_COMMAND);
            // 升降命令配置默认标准款升降命令
            String riseFallCommand = ConstKit.STANDARD_RISE_FALL_COMMAND;
            // 判断配置数据不为空
            if (ObjectUtil.isNotNull(boardroomConfiguration)) {
                // 获取配置数据
                riseFallCommand = boardroomConfiguration.getConfigurationValue();
            }
            // 设置是否是全铝款的升降命令
            item.setHasAluminum(ConstKit.ALUMINUM_RISE_FALL_COMMAND.equals(riseFallCommand));*/


            // 设置返回数据
            result.setData(boardroom);
        } else {
            throw new OtherException("id不能为空");
        }
        return result;
    }


    @Log(title = "保存会议室", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/saveroom")
    public ResultBean saveroom(@RequestBody Boardroom boardroom) {
        ResultBean result = new ResultBean();
        if (BaseEntity.invalidPrimaryKey(boardroom.getPkid())) {
            boardroomService.addRoom(boardroom, currSysUser(), rootPath + FilePathEnum.layout_template_path.getValue());
        } else {
            boardroomService.updateRoom(boardroom, currSysUser());
        }
        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议室最大sort
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("findBoardroomMaxSort")
    public ResultBean findBoardroomMaxSort() {
        return new ResultBean(boardroomService.selectNextMaxSort());
    }


    /**
     * Description: 保存会议参数
     *
     * @Author Lidx -> 2018/12/5 10:14
     * @Return ResultBean
     */
    @PostMapping("saveRelServer")
    public ResultBean saveRelServer(@RequestBody Boardroom.RelServerDTO relServerDTO) {
        boardroomService.saveRelServer(relServerDTO);
        return new ResultBean("保存成功");
    }

    /**
     * Description: 查看会议参数
     *
     * @Author Lidx -> 2018/12/5 10:15
     * @Return ResultBean
     */
    @PostMapping("findRelServer")
    public ResultBean findRelServer(@RequestBody JSONObject params) {
        String roomId = params.getString("roomId");

        //查询该会议的webSocket
//        RoomWebSocketRel findRoomWebSocketRel = new RoomWebSocketRel();
//        findRoomWebSocketRel.setRoomId(roomId);
        List<RoomWebSocketRel> roomWebSocketRelList = roomWebSocketRelService.list(new LambdaQueryWrapperX<RoomWebSocketRel>()
                .eq(RoomWebSocketRel::getRoomId, roomId));
        //查询该会议的tcp
//        RoomTcpRel findRoomTcpRel = new RoomTcpRel();
//        findRoomTcpRel.setRoomId(roomId);
        List<RoomTcpRel> roomTcpRelList = roomTcpRelService.list(new LambdaQueryWrapperX<RoomTcpRel>()
                .eq(RoomTcpRel::getRoomId, roomId));
        //查询该会议的串口
//        RoomSerialPortRel findRoomSerialPortRel = new RoomSerialPortRel();
//        findRoomSerialPortRel.setRoomId(roomId);
        List<RoomSerialPortRel> roomSerialPortRelList = roomSerialPortRelService.list(new LambdaQueryWrapperX<RoomSerialPortRel>()
                .eq(RoomSerialPortRel::getRoomId, roomId));
        // 查询此会议室的基站信息
//        RoomApRel findRoomApRel = new RoomApRel();
//        findRoomApRel.setRoomId(roomId);
        List<RoomApRel> roomApRelList = roomApRelService.list(new LambdaQueryWrapperX<RoomApRel>()
                .eq(RoomApRel::getRoomId, roomId));

        Boardroom.RelServerDTO relServerDTO = new Boardroom.RelServerDTO();
        relServerDTO.setWebSocKetIds(roomWebSocketRelList.parallelStream().map(RoomWebSocketRel::getWebSocketId).collect(Collectors.toSet()));
        relServerDTO.setTcpIds(roomTcpRelList.parallelStream().map(RoomTcpRel::getTcpId).collect(Collectors.toSet()));
        relServerDTO.setSerialPortIds(roomSerialPortRelList.parallelStream().map(RoomSerialPortRel::getSerialPortId).collect(Collectors.toSet()));
        relServerDTO.setTableApIds(roomApRelList.parallelStream().map(RoomApRel::getApId).collect(Collectors.toSet()));
        return new ResultBean(relServerDTO);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前操作的会议室
     *
     * @Author:chenjiacheng
     * @Date:2018/12/11 14:00
     */
    @PostMapping("/findCurrBoardRoom")
    public ResultBean findCurrBoardRoom(@RequestBody JSONObject params) {

        String roomNo = params.getString("roomNo");
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        return new ResultBean(boardroom);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 修改当前操作的会议室
     *
     * @Author:chenjiacheng
     * @Date:2018/12/11 14:00
     */
    @PostMapping("/editCurrBoardRoom")
    public ResultBean editCurrBoardRoom(@RequestBody JSONObject params) {

        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang3.StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }

        //获取缓存中的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);

        return new ResultBean(boardroom);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 校验会议室编号
     *
     * @Author:chenjh
     * @Date:2018/12/20 14:00
     */
    @PostMapping("/checkRoomNo")
    public ResultBean checkRoomNo(@RequestBody Boardroom boardroom) {

        String boardroomId = boardroom.getPkid();

        boardroom.setPkid(null);
        boardroom = boardroomService.getOne(new LambdaQueryWrapperX<Boardroom>()
                .eq(Boardroom::getRoomNo, boardroom.getRoomNo()));

        JSONObject info = new JSONObject();

        if (boardroom == null || boardroom.getPkid().equals(boardroomId)) {
            info.put("status", 0);
        } else {
            info.put("status", 1);
        }

        return new ResultBean(info);
    }

    /**
     * 保存会议室升降机配置
     *
     * @param boardroom
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/11/11
     */
    @PostMapping("saveLiftConfig")
    public ResultBean saveLiftConfig(@RequestBody Boardroom boardroom) {
        boardroomService.updateById(boardroom);
        return new ResultBean();
    }


    /**
     * 会议室终端列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 1/8/2024 14:06
     */
    @PostMapping("node/list")
    public ResultBean nodeList(@RequestBody JSONObject params) {

        Integer pageNum = params.getIntValue("pageNo");
        Integer pageSize = params.getIntValue("pageSize");
        String roomNo = params.getString("roomNo");
        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);
        String search = params.getString("search");
        Integer enableStatus = params.getInteger("nodeJoinStatus");

        List<Integer> nodeTypes = Optional.ofNullable(params.getJSONArray("nodeTypes")).map(e -> e.toJavaList(Integer.class)).orElseGet(ArrayList::new);

        if (StrUtil.isBlank(roomNo)) {
            return error("请输入会议室编号");
        }

        Map<String, Object> sqlCondition = new HashMap<>();
        sqlCondition.put("search", search);
        sqlCondition.put("enableStatus", enableStatus);
        sqlCondition.put("nodeTypes", nodeTypes);

        IPage<Node> orgNodePage = roomNodeRelService.findRoomNodePage(pageNum, pageSize, tenantId, roomNo, sqlCondition);

        for (Node node : orgNodePage.getRecords()) {
            node.setNodeTypeName(NodeTypeEnum.getTypeStr(node.getNodeType()));
        }

        return new ResultBean(orgNodePage);
    }


    /**
     * 会议室终端启用
     *
     * @param params
     */
    @PostMapping("node/enabled")
    public ResultBean nodeEnabled(@RequestBody JSONObject params) {

        String roomNo = params.getString("roomNo");
        Set<String> nodeIds = new HashSet<>(Optional.ofNullable(params.getJSONArray("nodeIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new));

        if (BaseEntity.invalidPrimaryKey(roomNo)) {
            return error("请输入会议室id");
        }


        List<Node> nodeList = nodeService.listByIds(nodeIds);
        Map<String, Node> nodeMap = nodeList.stream().collect(Collectors.toMap(BaseEntity::getPkid, e -> e, (e1, e2) -> e1));

        if (CollUtil.isEmpty(nodeList)) {
            return error("请选择要启用的终端");
        }


        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if (boardroom == null) {
            return error("未获取到会议室信息");
        }

        //不允许在多会议室中使用的终端列表，需要验证终端是否已在其他会议室启用
        List<Node> singleRoomNodeList = nodeList.stream().filter(node -> !Node.ALLOW_MULTI_ROOM_AUTH_TYPES.contains(node.getNodeType())).collect(Collectors.toList());
        Set<String> singleRoomNodeIds = singleRoomNodeList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(singleRoomNodeIds)) {

//            Weekend<RoomNodeRel> roomNodeRelWeekend = Weekend.of(RoomNodeRel.class);
//            WeekendCriteria<RoomNodeRel, Object> roomNodeRelWeekendCriteria = roomNodeRelWeekend.weekendCriteria();
//            roomNodeRelWeekendCriteria.andIn(RoomNodeRel::getNodeId, singleRoomNodeIds);
//            roomNodeRelWeekendCriteria.andEqualTo(RoomNodeRel::getIsEnable, true);
            List<RoomNodeRel> otherRoomNodeList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                    .in(RoomNodeRel::getNodeId, singleRoomNodeIds)
                    .eq(RoomNodeRel::getIsEnable, true));

            for (RoomNodeRel otherRoomNode : otherRoomNodeList) {
                //已在其他会议室中启用
                if (!otherRoomNode.getRoomNo().equals(roomNo)) {
                    Node node = nodeMap.get(otherRoomNode.getNodeId());
                    Boardroom otherRoom = boardroomService.findBoardroomByRoomNo(otherRoomNode.getRoomNo());
                    return error(MessageFormat.format("终端{0}已在{1}下使用", node.getNodeNo(), otherRoom.getRoomName()));
                }
            }
        }

        roomNodeRelService.updateRoomNodeEnable(roomNo, nodeIds);

        return success("操作成功");
    }

    /**
     * 会议室终端禁用
     *
     * @param params
     */
    @PostMapping("node/disabled")
    public ResultBean nodeDisabled(@RequestBody JSONObject params) {

        String roomNo = params.getString("roomNo");
        Set<String> nodeIds = new HashSet<>(Optional.ofNullable(params.getJSONArray("nodeIds")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new));

        if (BaseEntity.invalidPrimaryKey(roomNo)) {
            return error("请输入会议室id");
        }

        if (CollUtil.isEmpty(nodeIds)) {
            return error("请输入终端id");
        }


        Map<String, Object> ongoingMeetingParams = new HashMap<>();
        ongoingMeetingParams.put("roomNos", Collections.singletonList(roomNo));
        ongoingMeetingParams.put("statuses", Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
        ongoingMeetingParams.put("type", MeetingTypeEnum.ORDINARY.getValue());

        //当前会议室有进行的会议
        Meeting proceedOrPreparedMeeting = meetingService.findMeetingListByParams(ongoingMeetingParams).stream().findFirst().orElse(null);
        if (proceedOrPreparedMeeting != null) {
            return error("当前会议室正在使用，无法禁用终端");
        }

        roomNodeRelService.updateRoomNodeDisable(roomNo, nodeIds);

        return success("操作成功");
    }


    /**
     * 获取会议室选择的设备列表
     *
     * @param params
     */
    @PostMapping("publicNodes")
    public ResultBean publicNodes(@RequestBody JSONObject params) {

        //会议室编号
        List<String> roomNos = Optional.ofNullable(params.getJSONArray("roomNos")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new);

        //获取会议室关联的设备
        List<PublicNodeBoardroom> nodeBoardroomList = publicNodeBoardroomService.findByRoomNos(roomNos);
        Map<String, PublicNode> publicNodeMap = publicNodeService.getMapByIds(nodeBoardroomList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toSet()));

        //转为响应结构
        List<JSONObject> publicNodeJsonList = new ArrayList<>();
        for (PublicNodeBoardroom publicNodeBoardroom : nodeBoardroomList) {
            PublicNode publicNode = publicNodeMap.get(publicNodeBoardroom.getPublicNodeId());
            if (publicNode == null) {
                continue;
            }

            JSONObject publicNodeJson = new JSONObject();
            publicNodeJson.put("publicNodeId", publicNode.getNodeName());
            publicNodeJson.put("publicNodeName", publicNode.getNodeName());
            publicNodeJson.put("publicNodeIcon", StrUtil.isBlank(publicNode.getImg()) ? null : uploadUrl.concat(publicNode.getImg()));

            publicNodeJsonList.add(publicNodeJson);
        }


        return new ResultBean(publicNodeJsonList);
    }

}
