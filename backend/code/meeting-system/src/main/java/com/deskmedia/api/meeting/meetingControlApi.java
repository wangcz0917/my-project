package com.deskmedia.api.meeting;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.entity.NodeDetail;
import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.business.node.service.NodeDetailService;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.business.nodelayout.service.RoomNodeLayoutService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.*;
import com.deskmedia.business.room.service.*;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.TcpConfigService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.*;
import com.deskmedia.dto.MeetingStatusUpdateControlDTO;
import com.deskmedia.dto.NodeDataClassDTO;
import com.deskmedia.dto.UserDataClassDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FormatUtils;
import com.deskmedia.vo.NodeVO;
import com.deskmedia.vo.RoomNodeVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/meeting-control")
public class meetingControlApi extends BaseApi {

    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private UserService userService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private PublicNodeBoardroomService publicNodeBoardroomService;
    @Autowired
    private AreaService areaService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private RoomNodeLayoutService roomNodeLayoutService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private NodeDetailService nodeDetailService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private PublicNodeService publicNodeService;
    @Autowired
    private TcpConfigService tcConfigService;

    @Value("${upload.url}")
    private String uploadUrl;
    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${voice.host}")
    public String voiceHost;
    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前会议室所有会议，按状态、时间排
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/14 11:46
     */
    @PostMapping("/get-all")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean getAll(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("会议室编号不能为空");
        }
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        // 当前登录人员id
        String userId = currSysUser().getPkid();
        // 当前部门人员Id
        List<String> userIds = new ArrayList<>();
        try {
            //查找当前会议室的管理人员
//            RoomUserRel roomUserRel = new RoomUserRel();
//            roomUserRel.setRoomNo(boardroom.getRoomNo());
            //当前登录人员信息
            User contextUser = SystemContextHelper.getContextUser();

            Map<String, Object> queryParams = new HashMap<>();
            List<String> roomUserRelIds = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                    .eq(RoomUserRel::getRoomNo, roomNo)).stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
            //非超管或系统管理员或会议室管理员只查看自己相关的会议
            if (!UserType.superManager.getValue().equals(contextUser.getUserType()) && !roomUserRelIds.contains(contextUser.getPkid())) {
                queryParams.put("meetingOwnUserId", contextUser.getPkid());
            }

            queryParams.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
            queryParams.put("statuses", Arrays.asList(MeetingStatus.notStarted.getValue(), MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
            queryParams.put("type", MeetingTypeEnum.ORDINARY.getValue());

            List<Meeting> meetingList = meetingService.findMeetingListByParams(queryParams);

            if (CollUtil.isNotEmpty(meetingList)) {
                Map<String, List<Meeting>> meetingMap = new LinkedHashMap<>();
                List<Meeting> otherMeeting = new ArrayList<>();

                meetingList.forEach(meetingEn -> {
                    if (meetingEn.getOpenTime() == null) {
                        otherMeeting.add(meetingEn);
                        return;
                    }
                    String mapKey = new SimpleDateFormat("yyyy-MM-dd").format(meetingEn.getOpenTime());
                    if (meetingMap.containsKey(mapKey)) {
                        if (meetingMap.get(mapKey) == null) {
                            meetingMap.put(mapKey, new ArrayList<>());
                        }
                        meetingMap.get(mapKey).add(meetingEn);
                    } else {
                        List<Meeting> meetings = new ArrayList<>();
                        meetings.add(meetingEn);
                        meetingMap.put(mapKey, meetings);
                    }
                });

                if (otherMeeting.size() > 0) {
                    meetingMap.put("#", otherMeeting);
                }

                List<Map<String, Object>> resultData = new ArrayList<>();
                for (Map.Entry<String, List<Meeting>> item : meetingMap.entrySet()) {
                    Map<String, Object> tempData = new HashMap<>();

                    tempData.put("meetingDate", item.getKey());

                    String week = "";
                    if (!"#".equals(item.getKey())) {
                        try {
                            Date date = new SimpleDateFormat("yyyy-MM-dd").parse(item.getKey());
                            week = new SimpleDateFormat("EEEE", Locale.SIMPLIFIED_CHINESE).format(date);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }

                    tempData.put("week", week);

                    List<Map<String, Object>> meetings = new ArrayList<>();
                    item.getValue().forEach(meeting -> {
                        Map<String, Object> meetingData = new HashMap<>();

                        //获取创建人信息
                        User creator = userService.getById(meeting.getCreator());

                        meetingData.put("meetingID", meeting.getPkid());
                        meetingData.put("meetingName", FormatUtils.formatMeetingName(meeting.getMeetingName()));
                        meetingData.put("creator", creator != null ? creator.getUserName() : "未知");
                        meetingData.put("meetingStatus", meeting.getStatus());
                        SimpleDateFormat dataFormat = new SimpleDateFormat("HH:mm");

                        String _time = "未知";
                        if (meeting.getOpenTime() != null) {
                            _time = dataFormat.format(meeting.getOpenTime()) + " — "
                                    + (meeting.getCloseTime() != null ? dataFormat.format(meeting.getCloseTime()) : "待定");
                        }

                        meetingData.put("meetingTime", _time);

                        meetings.add(meetingData);
                    });

                    tempData.put("meetings", meetings);

                    resultData.add(tempData);
                }

                result.setData(resultData);
            } else {
                return error("当前会议室无会议");
            }
        } catch (Exception e) {
            throw new OtherException("服务执行出错！", e);
        }

        return result;
    }

    @PostMapping("system-list")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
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

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据会议室id获取会议信息
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/14 11:46
     */
    @PostMapping("/get-room-info-by-id")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean getroominfobyid(@RequestBody Boardroom param) {
        ResultBean result = new ResultBean();
        if (!org.springframework.util.StringUtils.isEmpty(param.getPkid())) {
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

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取前端角色
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2018/11/12 15:38
     */
    @PostMapping("/front-role-list")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean frontRoleList() {

        Map<String, Object> params = new HashMap<>();

        //获取前端角色
        params.put("type", ConstKit.DEFAULT_TYPE_TWO);

        return new ResultBean(roleService.findRoleListByParams(params));
    }

    @PostMapping("type-list")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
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

    /**
     * 获取部门列表
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/1 13:51
     */
    @PostMapping("get-department-list")
    @Log(title = "查询部门", event = LogEvent.search, module = MenuEnum.USER_MANAGE)
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean getDepartmentList(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        try {

            Map map = new HashMap();
            String depId = Optional.ofNullable(params.getString("depId")).orElse(Department.DEPARTMENT_TOP_ID);
            List<Department> departmentList = departmentService.getDeptListById(depId);
            //获取下级部门列表
            List<String> departmentIds = departmentList.parallelStream().map(Department::getPkid).collect(Collectors.toList());
            Map<String, List<Department>> departmentChildrenMap = departmentService.findByParentIds(departmentIds).parallelStream().collect(Collectors.groupingBy(Department::getParentId));
            departmentList.forEach(d -> d.setChildren(departmentChildrenMap.get(d.getPkid())));


            if (departmentList.size() > 0) {
                map.put("data", getPstTree(departmentList));
                map.put("total",departmentList.size());
                result.setData(map);
            } else {
                map.put("data", null);
                map.put("total",0);
                result.setData(map);
            }

        } catch (Exception e) {
            throw new OtherException("获取部门集合-服务执行出错！", e);
        }

        return result;
    }

    private List<Map<String, Object>> getPstTree(List<Department> deptList) {
        List<Map<String, Object>> treeData = new ArrayList<>();

        deptList.forEach(item -> {

            Map<String, Object> mapData = new HashMap<>();
            User directorUser = Optional.ofNullable(item.getDirectorUser()).orElseGet(User::new);

            mapData.put("title", item.getName());
            mapData.put("text", item.getName());
            mapData.put("sort", item.getSort());
            mapData.put("id", item.getPkid());
            mapData.put("childTotal", Optional.ofNullable(item.getChildren()).map(List::size).orElse(0));
            mapData.put("directorId", directorUser.getPkid());
            mapData.put("directorName", directorUser.getNickname());

            treeData.add(mapData);
        });

        return treeData;
    }

    @PostMapping("room-node-layout-list")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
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

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取中控终端布局数据
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/18 13:40
     */
    @PostMapping("/get-node-layout")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean getNodeLayout(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang.StringUtils.isEmpty(roomNo)) {
            //操作当前会议
            return error("会议室编号不能为空");
        }
        ResultBean result = new ResultBean();
        try {

//            Weekend<RoomNodeRel> roomNodeRelWeekend = Weekend.of(RoomNodeRel.class);
//            WeekendCriteria<RoomNodeRel, Object> roomNodeRelWeekendCriteria = roomNodeRelWeekend.weekendCriteria();
//            roomNodeRelWeekendCriteria.andEqualTo(RoomNodeRel::getIsEnable, true);
//            roomNodeRelWeekendCriteria.andEqualTo(RoomNodeRel::getRoomNo, roomNo);
            List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                    .eq(RoomNodeRel::getIsEnable, true)
                    .eq(RoomNodeRel::getRoomNo, roomNo));

            //获取关联终端设备信息
            List<String> relatedRoomIds = roomNodeRelList.stream().map(RoomNodeRel::getRelatedRoomNodeId).collect(Collectors.toList());
            List<String> tableNodeIds = new ArrayList<>();
            if(relatedRoomIds.size()>0){
                List<String> finalRelatedRoomNodeIds = relatedRoomIds;
                List<String> nodeIds = roomNodeRelList.stream().filter(roomNodeRel -> finalRelatedRoomNodeIds.contains(roomNodeRel.getPkid())).map(RoomNodeRel::getNodeId).collect(Collectors.toList());
                //获取被关联的桌牌类型设备
                List<Node> relatedRoomNodes = nodeService.list(new LambdaQueryWrapperX<Node>().in(Node::getPkid, nodeIds)
                        .in(Node::getNodeType, Node.ALL_TABLEPLATE_TYPES)
                );
                tableNodeIds = relatedRoomNodes.stream().map(Node::getPkid).collect(Collectors.toList());
            }

            Set<String> roomNodeRelIds = roomNodeRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            Set<String> nodeIds = roomNodeRelList.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toSet());
            Map<String, Node> nodeMap = nodeService.getMapByIds(nodeIds);

            Map<String, List<RoomNodeLayout>> roomNodeLayoutListMap = new HashMap<>();
            if(roomNodeRelIds.size()>0){
                roomNodeLayoutListMap = roomNodeLayoutService.list(new LambdaQueryWrapperX<RoomNodeLayout>()
                        .in(RoomNodeLayout::getRoomNodeId, roomNodeRelIds)).stream().collect(Collectors.groupingBy(RoomNodeLayout::getRoomNodeId));
            }

            List<NodeDataClassDTO> roomNodeDataList = new ArrayList<>();

            for (RoomNodeRel roomNodeRel : roomNodeRelList) {
                String nodeId = roomNodeRel.getNodeId();
                Node node = nodeMap.get(nodeId);
                if (node == null || tableNodeIds.contains(nodeId)) {
                    continue;
                }

                List<RoomNodeLayout> roomNodeLayoutList = Optional.ofNullable(roomNodeLayoutListMap.get(roomNodeRel.getPkid())).orElseGet(ArrayList::new);
                RoomNodeLayout layoutDevice = roomNodeLayoutList.stream().filter(e -> e.getLayoutType().equals(RoomNodeLayoutIconEnum.Type.device.name())).findAny().orElse(null);
                RoomNodeLayout layoutChair = roomNodeLayoutList.stream().filter(e -> e.getLayoutType().equals(RoomNodeLayoutIconEnum.Type.chair.name())).findAny().orElse(null);

                NodeDataClassDTO nodeDataClassDTO = new NodeDataClassDTO();
                nodeDataClassDTO.setRoomNodeId(roomNodeRel.getPkid());
                nodeDataClassDTO.setNodeId(node.getPkid());
                nodeDataClassDTO.setNodeNo(node.getNodeNo());
                nodeDataClassDTO.setLayoutDevicePoint(Optional.ofNullable(layoutDevice).map(RoomNodeLayout::getLayoutPoint).orElse("0"));
                nodeDataClassDTO.setLayoutDeviceStyle(Optional.ofNullable(layoutDevice).map(RoomNodeLayout::getLayoutStyle).orElse(null));
                nodeDataClassDTO.setLayoutChairPoint(Optional.ofNullable(layoutChair).map(RoomNodeLayout::getLayoutPoint).orElse("0"));
                nodeDataClassDTO.setLayoutChairStyle(Optional.ofNullable(layoutChair).map(RoomNodeLayout::getLayoutStyle).orElse(null));
                nodeDataClassDTO.setOs(NodeDataClassDTO.Os.INIT.name());
                roomNodeDataList.add(nodeDataClassDTO);
            }
            result.setData(roomNodeDataList);

        } catch (Exception e) {
            throw new OtherException("服务执行出错！", e);
        }

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 中控获取会议信息
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/13 15:24
     */
    @PostMapping("/get-meeting-info")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean getMeetingInfo(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        Meeting meeting;
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("会议室编号不能为空");
        }
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        String meetingID = params.getString("meetingID");

        if (BaseEntity.invalidPrimaryKey(meetingID)) {
            Map<String, Object> progressMeetingParams = new HashMap<>();
            progressMeetingParams.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
            progressMeetingParams.put("statuses", Arrays.asList(MeetingStatus.progress.getValue(), MeetingStatus.prepare.getValue()));
            progressMeetingParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
            Meeting ongoingMeeting = meetingService.findMeetingListByParams(progressMeetingParams).stream().findFirst().orElse(null);

            if (!ObjectUtils.isEmpty(ongoingMeeting)) {
                boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(ongoingMeeting.getPkid()));
                if (!browseQualifiedForUser) {
                    return error("您没有权限");
                }
                meeting = ongoingMeeting;
            } else {

                // 获取正在操作的会议
                Meeting currMeeting = meetingService.getById(meetingID);
                // 如果无正在进行的会议 去数据库找最新的会议
                if (null == currMeeting || BaseEntity.invalidPrimaryKey(currMeeting.getPkid())) {
                    // 未开始的最新会议
                    Map<String, Object> notStartedMeetingParams = new HashMap<>();
                    notStartedMeetingParams.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
                    notStartedMeetingParams.put("statuses", Collections.singletonList(MeetingStatus.notStarted.getValue()));
                    notStartedMeetingParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
                    currMeeting = meetingService.findMeetingListByParams(notStartedMeetingParams).stream().findFirst().orElse(null);
                }
                // 如果无未开始的会议 去数据库中找已结束的会议
                if (ObjectUtils.isEmpty(currMeeting)) {
                    // 查询已结束的会议数据
                    Map<String, Object> endedMeetingParams = new HashMap<>();
                    endedMeetingParams.put("roomNos", Collections.singletonList(boardroom.getRoomNo()));
                    endedMeetingParams.put("statuses", Collections.singletonList(MeetingStatus.ended.getValue()));
                    endedMeetingParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
                    currMeeting = meetingService.findMeetingListByParams(endedMeetingParams).stream().findFirst().orElse(null);
                }

                if (ObjectUtils.isEmpty(currMeeting)) {
                    throw new OtherException("请重新选择会议!");
                } else {
                    meeting = currMeeting;
                    boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meeting.getPkid()));
                    if (!browseQualifiedForUser) {
                        return error("您没有权限");
                    }
                }
            }
        } else {
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingID));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
            Meeting _meeting = meetingService.getById(meetingID);
            if (!ObjectUtils.isEmpty(_meeting)) {
                meeting = _meeting;
            } else {
                return error("请重新选择会议");
            }
        }

        //根据会议配置隐藏会议名
        meetingService.shadowSecrecyMeetingName(Collections.singletonList(meeting));

        User thisUser = currSysUser();
        List<String> roomNos = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .eq(RoomUserRel::getUserId, thisUser.getPkid())).stream().map(RoomUserRel::getRoomNo).collect(Collectors.toList());
        //当前人员是否为超级管理员,会议管理员或会议发起人、创建人才有查看当前会议的权限。
        if (!UserType.superManager.getValue().equals(thisUser.getUserType())
                && !StringUtils.equals(thisUser.getPkid(), meeting.getCreator())
                && !StringUtils.equals(thisUser.getPkid(), meeting.getOriginator())
                && 0 >= roomNos.size())
        {
            return error("当前会议室没有您可操作的会议");
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("meetingID", meeting.getPkid());
        resultMap.put("meetingStatus", meeting.getStatus());
        resultMap.put("meetingName", FormatUtils.formatMeetingName(meeting.getMeetingName()));
        resultMap.put("meetingType", meeting.getType());

        String _time = "未知";
        if (meeting.getOpenTime() != null) {
            _time = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(meeting.getOpenTime()) +
                    " — " + (meeting.getCloseTime() != null ? new SimpleDateFormat("HH:mm").format(meeting.getCloseTime()) : "待定");
        }

        //获取会议详细信息
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);

        //获取创建人信息
        User user = userService.getById(meeting.getCreator());

        resultMap.put("meetingTime", _time);
        resultMap.put("creator", user != null ? user.getUserName() : "未知");
        resultMap.put("creatorId", meeting.getCreator());

        //获取会议所在会议室的编号
        List<RoomMeeting> meetingBelongToRoomList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meeting.getPkid()));
        Set<String> meetingBelongToRoomNos = meetingBelongToRoomList.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet());
        resultMap.put("meetingRoomNos", meetingBelongToRoomNos);
        resultMap.put("publicNodeIds", meetingDetail.getPublicNodeIds());
        resultMap.put("encryptLevel", meeting.getEncryptLevel());
        resultMap.put("originator", meeting.getOriginator());
        result.setData(resultMap);

        return result;
    }

    /**
     * 通过topic来获取参会人员
     *
     * @param params
     * @return
     */
    @PostMapping("topic-list")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean topicList(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return error("请输入会议id");
        }

        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }

        List<MeetingTopic> meetingTopicList = meetingTopicService.getSortedMeetingTopicsByMeetingId(meetingId);

        //转为响应结构
        List<JSONObject> meetingTopicJsonList = new ArrayList<>();
        for (MeetingTopic meetingTopic : meetingTopicList) {
            JSONObject meetingTopicJson = new JSONObject();
            meetingTopicJson.put("id", meetingTopic.getPkid());
            meetingTopicJson.put("title", meetingTopic.getTitle());
            meetingTopicJson.put("status", meetingTopic.getStatus());
            meetingTopicJsonList.add(meetingTopicJson);
        }

        return new ResultBean(meetingTopicJsonList);
    }

    @PostMapping("topic-datum-list")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean topicDatumList(@RequestBody JSONObject params) {

        List<String> topicIds = Optional.ofNullable(params.getJSONArray("topicIds")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new);

        if (CollUtil.isEmpty(topicIds)) {
            return error("请输入议题id");
        }

        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("topicIds", topicIds);
        List<MeetingDatum> meetingDatumList = meetingDatumService.findMeetingDatumListByParams(queryParam);

        //获取资料信息
        List<Datum> datumList = meetingDatumList.parallelStream().filter(Objects::nonNull).map(MeetingDatum::getDatum).collect(Collectors.toList());
        //获取文件格式
        Map<String, FileFormat> fileFormatMap = fileFormatService.getMapByIds(datumList.parallelStream().map(Datum::getFileFormatId).collect(Collectors.toSet()));

        //转为响应结构
        List<JSONObject> datumJsonList = new ArrayList<>();
        for (MeetingDatum meetingDatum : meetingDatumList) {

            Datum datum = meetingDatum.getDatum();
            if (datum == null) {
                continue;
            }

            FileFormat fileFormat = fileFormatMap.get(datum.getFileFormatId());
            JSONObject datumJson = new JSONObject();
            datumJson.put("meetingId", meetingDatum.getMeetingId());
            datumJson.put("topicId", meetingDatum.getTopicId());
            datumJson.put("meetingDatumId", meetingDatum.getPkid());
            datumJson.put("datumId", datum.getPkid());
            datumJson.put("catalogueId", meetingDatum.getCatalogueId());
            datumJson.put("datumTitle", datum.getTitle());
            datumJson.put("fileExt", datum.getFileExt());
            datumJson.put("fileFormatIcon", Optional.ofNullable(fileFormat).map(e -> uploadUrl + e.getSmallIcon()).orElse(null));
            datumJson.put("fileFormatLimitOperate", Optional.ofNullable(fileFormat).map(FileFormat::getLimitOperate).orElse(null));
            datumJson.put("processStatus", meetingDatum.getProcessStatus());
            datumJson.put("filePath", StrUtil.isBlank(datum.getInitPath()) ? null : uploadUrl.concat(datum.getInitPath()));
            datumJson.put("processResult", meetingDatum.getProcessResult());
            datumJson.put("processMethod", meetingDatum.getProcessMethod());
            datumJsonList.add(datumJson);
        }

        return new ResultBean(datumJsonList);
    }

    @PostMapping("/get-user-layout")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean getUserLayout(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang.StringUtils.isBlank(roomNo)) {
            return error("会议室编号不能为空");
        }
        Tenant contextTenant = SystemContextHelper.getContextTenant();

        ResultBean result = new ResultBean();
        try {
            String meetingId = params.getString("meetingID");
            String topicId = params.getString("topicID");

            if (StrUtil.isNotEmpty(meetingId)) {

                boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
                if (!browseQualifiedForUser) {
                    return error("您没有权限");
                }

                if (BaseEntity.invalidPrimaryKey(topicId)) {
                    MeetingTopic proTopicEn = meetingTopicService.findProceedTmeetingtopic(meetingId);
                    if (ObjectUtils.isEmpty(proTopicEn)) {
                        throw new OtherException("当前会议无议题！");
                    } else {
                        topicId = proTopicEn.getPkid();
                    }
                }

                List<UserDataClassDTO> resultData = new ArrayList<>();

//                TopicUser topicUserParam = new TopicUser();
//                topicUserParam.setMeetingId(meetingId);
//                topicUserParam.setTopicId(topicId);
                List<TopicUser> topicUserList = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                        .eq(TopicUser::getMeetingId, meetingId)
                        .eq(TopicUser::getTopicId, topicId));
                //获取议题用户的参会人员信息
                Map<String, User> userMap = userService.findByIds(
                                new ArrayList<>(topicUserList.parallelStream().map(TopicUser::getUserId).collect(Collectors.toSet())))
                        .stream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));

                //获取议题用户的参会人员角色信息
                Map<String, Role> roleMap = new HashMap<>();
                // 查询条件为空时，listByIds会出现语法异常，因此这里做额外的判断处理
                if(topicUserList.size() > 0){
                    roleMap = roleService.listByIds(
                                    new ArrayList<>(topicUserList.parallelStream().map(TopicUser::getParticipantsType).collect(Collectors.toSet())))
                            .stream().collect(Collectors.toMap(BaseEntity::getPkid, r -> r, (r1, r2) -> r1));
                }
                //设置议题用户的参会人员信息
                topicUserList.parallelStream().forEach(topicUser -> topicUser.setUser(userMap.get(topicUser.getUserId())));
                //设置议题用户的参会人员角色信息
                Map<String, Role> finalRoleMap = roleMap;
                topicUserList.parallelStream().forEach(topicUser -> topicUser.setRole(finalRoleMap.get(topicUser.getParticipantsType())));

                // 获取当前会议未处理的呼叫
                UserDataClassDTO._shoutList = shoutSeverService.getUntreatedShoutList(meetingId);

                //查询显示名称方式配置
                ShowNameMethod showNameMethodConfig = paramConfigBusinessService.getShowNameMethodConfig(contextTenant.getPkid());

                //获取具有主持控制的角色
                Role roleByCode = roleService.getRoleByCode(ConstKit.CHAIRPERSON);

                topicUserList.forEach(item -> {

                    User user = item.getUser();

                    if (user != null) {

                        boolean roleIsAdmin = roleByCode.getPkid().equals(item.getParticipantsType());

                        //判断是否是配置的名称 是则都显示用户姓名 不是则都显示昵称
                        user.setUserName(showNameMethodConfig.equals(ShowNameMethod.showName) ? user.getUserName() : user.getNickname());
                        user.setNickname(showNameMethodConfig.equals(ShowNameMethod.showName) ? user.getUserName() : user.getNickname());

                        //判断人员的名称与昵称是否大于10位，是则截取省略
                        user.setUserName(user.getUserName().length() > 10 ? user.getUserName().substring(0, 10) + "……" : user.getUserName());
                        user.setNickname(user.getNickname().length() > 10 ? user.getNickname().substring(0, 10) + "……" : user.getNickname());

                        item.setIsAdmin(roleIsAdmin);

                        resultData.add(UserDataClassDTO.GetUserDataAndUserSort(item));
                    }

                });

                //按照排序号排序
                resultData.sort(Comparator.comparing((UserDataClassDTO e) -> Optional.ofNullable(e.getSort()).orElse(User.DEFAULT_SORT)).thenComparing(UserDataClassDTO::getUserID));

                result.setData(resultData);
            }
        } catch (Exception e) {
            throw new OtherException("服务执行出错！", e);
        }
        return result;
    }

    @PostMapping("get-node-info")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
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

    @PostMapping("get-room-node-info")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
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

    @Log(title = "更改会议状态", event = LogEvent.edit, module = MenuEnum.MEETING_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingServiceImpl.updateMeetingStatusLog")
    @PostMapping("/update-mStatus")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean updateMeetingStatus(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();

        try {

            String meetingId = params.getString("meetingId");
            Integer meetingStatus = params.getInteger("meetingStatus");
            // 判空
            if (BaseEntity.invalidPrimaryKey(meetingId)) {
                return error("会议id不能为空");
            }

            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }

            //验证会议状态参数合法性
            MeetingStatus meetingStatusEnum = BaseEnum.getEnumByValue(MeetingStatus.class, meetingStatus);
            if (meetingStatusEnum == null) {
                return error("请输入正确的会议状态");
            }

            // 查找原来的会议状态
            Meeting oldMeeting = meetingService.getById(meetingId);
            // 原来的会议状态
            if (oldMeeting == null) {
                return error("未获取到会议信息");
            }
            //验证会议所在会议室是否被占用
            List<RoomMeeting> meetingBelongToRoomList = roomMeetingService.findRoomMeetingListByMeetingIds(Collections.singletonList(meetingId));

            //将会议所在会议室中正在进行中/预开始的会议全部结束
            for (RoomMeeting roomMeeting : meetingBelongToRoomList) {
                Meeting proceedMeetingInTargetRoom = meetingService.findProceedMeetingByRoomNo(roomMeeting.getRoomNo());
                if (proceedMeetingInTargetRoom != null) {

//                    if(meetingStatus.equals(MeetingStatus.ended.getValue()) || meetingStatus.equals(MeetingStatus.progress.getValue())){
                    try{
                        Map<String, Object> vocieParams = new HashMap<>();
                        vocieParams.put("meetingId", proceedMeetingInTargetRoom.getPkid());
                        Map<String, String> headers = cn.hutool.core.map.MapUtil.of(
                                "Auth_code", authCode.get()
                        );
                        /*关闭麦克风*/
                        if(!ObjectUtils.isEmpty(proceedMeetingInTargetRoom.getPkid())){
                            Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomMeeting.getRoomNo());
                            if(!ObjectUtils.isEmpty(boardroom)){
                                List<TcpConfig> tcpConfigs = tcConfigService.findRoomTCPConfig(boardroom.getPkid(), ConfigUse.speakHost.getValue());
                                if(!ObjectUtils.isEmpty(tcpConfigs)){
                                    vocieParams.put("ip", tcpConfigs.get(0).getIp());
                                    vocieParams.put("port", tcpConfigs.get(0).getPort());
                                }
                            }

                        }
                        HttpUtil.createPost(voiceHost + "/mic/closeAllByMeetingId").addHeaders(headers).form(vocieParams).execute().body();
                    }catch (Exception e){
                        System.out.println("请求结束语音识别失败："+e.getMessage());
                    }
//                    }

                }
            }

            MeetingStatusUpdateControlDTO controlDTO = new MeetingStatusUpdateControlDTO();
            controlDTO.setIsRefreshTable(true);
            meetingService.updateMeetingStatus(oldMeeting.getPkid(), meetingStatusEnum, controlDTO);



        } catch (OtherException otherException) {
            throw otherException;
        } catch (Exception e) {
            throw new OtherException("修改会议状态服务执行出错！", e);
        }

        return result;
    }

    @PostMapping(value = "list")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean list(@RequestBody JSONObject params) {

        //会议开始时间
        String openTime = params.getString("openTime");
        //会议结束时间
        String closeTime = params.getString("closeTime");

        //会议室编号
        List<String> roomNos = Optional.ofNullable(params.getJSONArray("roomNos")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new);
        //会议状态
        List<Integer> meetingStatusesList = Optional.ofNullable(params.getJSONArray("meetingStatuses")).map(arr -> arr.toJavaList(Integer.class)).orElseGet(ArrayList::new);

        //获取符合条件的会议
        Map<String, Object> meetingListParams = new HashMap<>();
        meetingListParams.put("roomNos", roomNos);
        meetingListParams.put("openDate", openTime);
        meetingListParams.put("closeDate", closeTime);
        meetingListParams.put("statuses", meetingStatusesList);
        meetingListParams.put("type", MeetingTypeEnum.ORDINARY.getValue());
        // 当前登录人员信息
        User contextUser = currSysUser();

        //查找当前会议室的管理人员
        List<String> roomUserRelIds = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .in(RoomUserRel::getRoomNo, roomNos)).stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
        //非超管或系统管理员或会议室管理员只查看自己相关的会议
        if (!UserType.superManager.getValue().equals(contextUser.getUserType()) && !roomUserRelIds.contains(contextUser.getPkid())) {
            meetingListParams.put("meetingOwnUserId", contextUser.getPkid());
        }
        List<Meeting> meetingList = meetingService.findMeetingListByParams(meetingListParams);
        List<String> meetingIds = meetingList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取每个会议所在的会议室
        Map<String, Set<String>> meetingRoomNosMap = roomMeetingService.findRoomMeetingListByMeetingIds(meetingIds).stream().collect(Collectors.groupingBy(RoomMeeting::getMeetingId, Collectors.mapping(RoomMeeting::getRoomNo, Collectors.toSet())));

        //隐藏保密会议名
        meetingService.shadowSecrecyMeetingName(meetingList);
        //转为响应结构
        List<JSONObject> meetingJsonList = new ArrayList<>();
        for (Meeting meeting : meetingList) {
            //当前会议所在会议室
            Set<String> meetingRoomNos = meetingRoomNosMap.get(meeting.getPkid());
            JSONObject meetingJson = new JSONObject();
            meetingJson.put("id", meeting.getPkid());
            meetingJson.put("name", meeting.getMeetingName());
            meetingJson.put("status", meeting.getStatus());
            meetingJson.put("openTime", meeting.getOpenTime() == null ? 0 : meeting.getOpenTime().getTime());
            meetingJson.put("closeTime", meeting.getCloseTime() == null ? 0 : meeting.getCloseTime().getTime());
            meetingJson.put("roomNos", meetingRoomNos);
            meetingJsonList.add(meetingJson);
        }

        return new ResultBean(meetingJsonList);
    }

    @RequestMapping(value = "/public-node/list", method = RequestMethod.POST)
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean publicNodeList(@RequestBody JSONObject param) {

        List<String> publicNodeIds = Optional.ofNullable(param.getJSONArray("publicNodeIds")).map(array -> array.toJavaList(String.class)).orElseGet(ArrayList::new);
        Map<String, Object> sqlParam = new HashMap<>();
        sqlParam.put("ids", publicNodeIds);
        List<PublicNode> publicNodes = publicNodeService.findListByParam(sqlParam);

        //转为响应结构
        List<JSONObject> publicNodeJsonList = new ArrayList<>();
        for (PublicNode publicNode : publicNodes) {
            JSONObject publicNodeJson = new JSONObject();
            publicNodeJson.put("id", publicNode.getPkid());
            publicNodeJson.put("nodeName", publicNode.getNodeName());
            publicNodeJson.put("smallImg", publicNode.getSmallImg());
            publicNodeJson.put("img", publicNode.getImg());
            publicNodeJson.put("uploadUrl", uploadUrl);
            publicNodeJsonList.add(publicNodeJson);
        }

        return new ResultBean(publicNodeJsonList);
    }

    /**
     * 删除中控人员布局
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2021/9/8 16:39:35
     */
    @Log(title = "删除中控人员布局", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/delete-user-layout")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean deleteUserLayout(@RequestBody JSONObject params) {
        // 会议id
        String meetingId = params.getString("meetingId");
        // 判断会议id为空
        if (org.springframework.util.StringUtils.isEmpty(meetingId)) {
            throw new OtherException("未获取到会议id！");
        }
        // 议题id
        String topicId = params.getString("topicId");
        // 判断议题id为空
        if (org.springframework.util.StringUtils.isEmpty(topicId)) {
            throw new OtherException("未获取到议题id！");
        }
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang.StringUtils.isBlank(roomNo)) {
            return error("未获取到会议室编号");
        }
        // 人员集合id
        List<String> userIds = Optional.ofNullable(params.getJSONArray("userIds")).orElseGet(JSONArray::new).toJavaList(String.class);
        // 判断人员集合数据是否为空
        if (userIds.isEmpty()) {
            throw new OtherException("未获取到人员集合id！");
        }
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }
        // 获取当前会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        // 添加中控人员布局
        topicUserService.deleteUserLayout(boardroom.getRoomNo(), meetingId, topicId, userIds, FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);
        // 返回数据
        return new ResultBean();
    }

    /**
     * 添加中控人员布局
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2021/9/8 16:39:27
     */
    @Log(title = "添加中控人员布局", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/add-user-layout")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean addUserLayout(@RequestBody JSONObject params) {
        // 会议id
        String meetingId = params.getString("meetingId");
        // 判断会议id为空
        if (org.springframework.util.StringUtils.isEmpty(meetingId)) {
            throw new OtherException("未获取到会议id！");
        }
        // 议题id
        String topicId = params.getString("topicId");
        // 判断议题id为空
        if (org.springframework.util.StringUtils.isEmpty(topicId)) {
            throw new OtherException("未获取到议题id！");
        }
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang.StringUtils.isBlank(roomNo)) {
            return error("未获取到会议室编号");
        }
        // 人员集合id
        List<String> userIds = Optional.ofNullable(params.getJSONArray("userIds")).orElseGet(JSONArray::new).toJavaList(String.class);
        // 判断人员集合数据是否为空
        if (userIds.isEmpty()) {
            throw new OtherException("未获取到人员集合id！");
        }
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }
        // 获取当前会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        // 添加中控人员布局
        List<UserDataClassDTO> resultData = topicUserService.addUserLayout(boardroom.getRoomNo(), meetingId, topicId, userIds, FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);
        // 返回数据
        return new ResultBean(resultData);
    }

    /**
     * 中控刷新桌牌调用方法
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/12/19
     */
    @PostMapping("refresh-table-plate")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean refreshTablePlate(String meetingId, boolean isStart) {
        if(meetingId == null) {
            throw new OtherException("会议id不为空");
        }
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }
        // 刷新桌牌
        layoutTemplateService.asynchronousExecutionRefreshTablePlate(meetingId, isStart, uploadUrl);
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改与会人员身份
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/27 9:42
     */
    @PostMapping("/update-user-role")
    @PreAuthorize("@ss.hasPermission('meeting:control:list')")
    public ResultBean updateUserRole(@RequestBody JSONObject params) {

        ResultBean result = new ResultBean();

        String meetingID = params.getString("meetingID");
        String topicID = params.getString("topicID");
        UserDataClassDTO userData = params.getObject("userData", UserDataClassDTO.class);
        String newRole = params.getString("newRole");
        String location = params.getString("location");

        if (!ObjectUtils.isEmpty(userData) && BaseEntity.validPrimaryKey(meetingID) && BaseEntity.validPrimaryKey(topicID)) {
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingID));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
            try {

                UserDataClassDTO newUserData = topicUserService.updateUserRole(meetingID, topicID, userData, newRole, location);
                result.setData(newUserData);

            } catch (OtherException e) {
                throw e;
            } catch (Exception e) {
                throw new OtherException("修改人员与会身份服务执行出错！", e);
            }

        } else {

            throw new OtherException("传入参数有误！");
        }

        return result;
    }


}
