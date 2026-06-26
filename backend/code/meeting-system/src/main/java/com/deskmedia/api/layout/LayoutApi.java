package com.deskmedia.api.layout;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import cn.hutool.poi.excel.StyleSet;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.nodelayout.entity.RoomNodeLayout;
import com.deskmedia.business.nodelayout.service.RoomNodeLayoutService;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.screenlayout.service.impl.LayoutTemplateServiceImpl;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RolePermissRelService;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.LayoutImportUserData;
import com.deskmedia.dto.NodeDataClassDTO;
import com.deskmedia.dto.UserDataClassDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.UUIDUtils;
import org.apache.poi.ss.usermodel.CellStyle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/layout")
public class LayoutApi extends BaseApi {
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private LayoutTemplateServiceImpl layoutTemplateService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private UserService userService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private RoomNodeLayoutService roomNodeLayoutService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;


    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.url}")
    private String uploadUrl;


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取中控终端布局数据
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/18 13:40
     */
    @PostMapping("/getNodeLayout")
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


    @PostMapping("/getUserLayout")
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
                Map<String, User> userMap = userService.findByIds(new ArrayList<>(topicUserList.parallelStream().map(TopicUser::getUserId).collect(Collectors.toSet()))).stream().collect(Collectors.toMap(BaseEntity::getPkid, u -> u, (u1, u2) -> u1));

                //获取议题用户的参会人员角色信息
                Map<String, Role> roleMap = new HashMap<>();
                // 解决当topicUserList为空时的sql语法错误
                if (topicUserList.size() > 0) {
                    roleMap = roleService.listByIds(new ArrayList<>(topicUserList.parallelStream().map(TopicUser::getParticipantsType).collect(Collectors.toSet()))).stream().collect(Collectors.toMap(BaseEntity::getPkid, r -> r, (r1, r2) -> r1));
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

                resultData.sort(Comparator.comparing((UserDataClassDTO e) -> Optional.ofNullable(e.getSort()).orElse(User.DEFAULT_SORT)).thenComparing(UserDataClassDTO::getUserID));
                result.setData(resultData);
            }
        } catch (Exception e) {
            throw new OtherException("服务执行出错！", e);
        }
        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存中控人员布局数据
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/12 10:42
     */
    @Log(title = "保存中控人员布局数据", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.TopicUserServiceImpl.saveUserLayoutLog")
    @PostMapping("/saveUserLayout")
    public ResultBean saveUserLayout(@RequestBody JSONObject params) {

        try {

            JSONArray layoutArr = params.getJSONArray("layoutData");
            String meetingId = params.getString("meetingID");
            String topicID = params.getString("topicID");
            String location = params.getString("location");
            if (layoutArr.size() > 0 && BaseEntity.validPrimaryKey(meetingId)) {
                List<UserDataClassDTO> userLayoutList = layoutArr.toJavaList(UserDataClassDTO.class);
                //刷新桌牌
                layoutTemplateService.refreshTableNode(userLayoutList, meetingId, topicID, FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);
                //保存人员布局
                topicUserService.saveUserLayout(userLayoutList, meetingId, topicID, FilePathEnum.layout_template_path.getValue(), uploadRoot, location, uploadUrl);
            }
        } catch (Exception e) {
            throw new OtherException("保存人员布局服务执行出错！", e);
        }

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
    @PostMapping("/addUserLayout")
    public ResultBean addUserLayout(@RequestBody JSONObject params) {
        // 会议id
        String meetingId = params.getString("meetingId");
        // 判断会议id为空
        if (StringUtils.isEmpty(meetingId)) {
            throw new OtherException("未获取到会议id！");
        }
        // 议题id
        String topicId = params.getString("topicId");
        // 判断议题id为空
        if (StringUtils.isEmpty(topicId)) {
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
        // 获取当前会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        // 添加中控人员布局
        List<UserDataClassDTO> resultData = topicUserService.addUserLayout(boardroom.getRoomNo(), meetingId, topicId, userIds, FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);
        // 返回数据
        return new ResultBean(resultData);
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
    @PostMapping("/deleteUserLayout")
    public ResultBean deleteUserLayout(@RequestBody JSONObject params) {
        // 会议id
        String meetingId = params.getString("meetingId");
        // 判断会议id为空
        if (StringUtils.isEmpty(meetingId)) {
            throw new OtherException("未获取到会议id！");
        }
        // 议题id
        String topicId = params.getString("topicId");
        // 判断议题id为空
        if (StringUtils.isEmpty(topicId)) {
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
        // 获取当前会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        // 添加中控人员布局
        topicUserService.deleteUserLayout(boardroom.getRoomNo(), meetingId, topicId, userIds, FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);
        // 返回数据
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存终端布局数据
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/12 10:43
     */
    @Log(title = "保存终端布局数据", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/saveNodeLayout")
    public ResultBean saveNodeLayout(@RequestBody JSONObject params) {
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang.StringUtils.isBlank(roomNo)) {
            return error("未获取到会议室编号");
        }
        //操作当前会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        JSONArray layoutArr = params.getJSONArray("layoutData");

        if (layoutArr != null && layoutArr.size() > 0) {

            List<NodeDataClassDTO> nodeLayoutList = layoutArr.toJavaList(NodeDataClassDTO.class);

            // 获取会议室正在进行中的会议
            Meeting meeting = meetingService.findProceedMeetingByRoomNo(roomNo);

            // 正在进行中的会议无法删除终端
            if (meeting != null && meeting.getStatus() != null && MeetingStatus.progress.getValue().equals(meeting.getStatus())) {
                long count = nodeLayoutList.stream().filter(nodeDataClass -> NodeDataClassDTO.Os.DEL_.name().equals(nodeDataClass.getOs())).count();
                if (count != 0) {
                    throw new OtherException("正在进行会议中的会议室无法删除终端");
                }
            }

            nodeService.saveNodeLayout(nodeLayoutList, boardroom.getRoomNo());
        }

        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取终端类型
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/12 10:44
     */
    @PostMapping("/getNodeType")
    public ResultBean getNodeType() {
        ResultBean result = new ResultBean();

        try {
            // 获取终端类型集合
            NodeTypeEnum[] values = NodeTypeEnum.values();

            List<Map<String, Object>> typeData = new ArrayList<>();
            List<Map<String, Object>> others = new ArrayList<>();
            for (NodeTypeEnum nodeTypeEnum : values) {
                Map<String, Object> typeMap = new HashMap<>();
                typeMap.put("name", nodeTypeEnum.getName());
                typeMap.put("id", nodeTypeEnum.getValue());
                typeMap.put("defaultSystem", nodeTypeEnum.getDefaultSystem().getValue());
                //  升降机类型置顶
                if (nodeTypeEnum.getName().contains("升降机")) {
                    typeData.add(typeMap);
                } else {
                    others.add(typeMap);
                }
            }
            typeData.addAll(others);
            result.setData(typeData);

        } catch (Exception e) {
            throw new OtherException("获取终端相关数据服务执行出错！", e);
        }

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 验证导入人员数据是否合法 如：角色和终端
     *
     * @Author:chenjiacheng
     * @Date:2018/11/21 13:16
     */
    @PostMapping("/validationImportUser")
    public ResultBean validationImportUser(@RequestParam(name = "meetingID", required = false) String meetingId, @RequestParam(name = "topicID", required = false) String topicId, @RequestParam(required = false) MultipartFile file, String roomNo) {

        Boardroom boardroom = gethandleCurrentRoom(roomNo);

        if (file == null) {

            throw new OtherException("请选择要导入的文件");
        }

        //获取文件后缀
        String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);

        //验证后缀是否支持人员导入
        if (!Arrays.asList(FileUtils.USER_IMPORT_EXTENSION).contains(ext)) {

            throw new OtherException(MessageFormat.format("不支持的文件格式，请选择{0}文件", ArrayUtil.join(FileUtils.USER_IMPORT_EXTENSION, ",")));
        }

        //获取密级开关配置
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();


        JSONArray userDataArray = new JSONArray();

        try {

            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());

            List<Map<String, Object>> users = reader.readAll();

            //判断是否有人员
            if (users == null || users.isEmpty()) {
                throw new OtherException("未获取到人员数据，请检查文件");
            }

            Meeting meeting = meetingService.getById(meetingId);

            List<SystemParamConfig.UserLevelOptionConfig> userLevelOptionList = new ArrayList<>();
            if(systemLevelSwitch){
                ParamConfigSystem systemLevel = paramConfigSystemService.findOne(SystemParamConfig.SYSTEM_LEVEL.name());
                SystemParamConfig.MeetingLevelConfig meetingLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.MEETING_LEVEL_CONFIG), SystemParamConfig.MeetingLevelConfig.class);
                SystemParamConfig.SystemLevelConfig systemLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.SYSTEM_LEVEL_CONFIG), SystemParamConfig.SystemLevelConfig.class);
                SystemParamConfig.UserLevelConfig userLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_LEVEL_CONFIG), SystemParamConfig.UserLevelConfig.class);
                List<String> systemAllowUserValues = StrUtil.split(systemLevelConfig.getLevelConfigOptinosList().stream().filter(e -> systemLevel.getConfigValue().equals(e.getOptionValue().toString())).map(SystemParamConfig.SystemLevelOptionConfig::getAllowUserValue).findAny().orElse(""), ",");
                List<String> meetingAllowUserValues = StrUtil.split(meetingLevelConfig.getLevelConfigOptinosList().stream().filter(e -> meeting.getEncryptLevel().equals(e.getOptionValue())).map(SystemParamConfig.MeetingLevelOptionConfig::getAllowUserValue).findAny().orElse(""), ",");
                userLevelOptionList = userLevelConfig.getLevelConfigOptinosList().stream().filter(e -> systemAllowUserValues.contains(e.getOptionValue().toString()) && meetingAllowUserValues.contains(e.getOptionValue().toString())).sorted((e1, e2) -> e1.getOptionValue().compareTo(e2.getOptionValue())).collect(Collectors.toList());
            }

            List<String> selectUsers = new ArrayList<>();
            List<String> selectNos = new ArrayList<>();
            List<String> selectNames = new ArrayList<>();
            for (Map<String, Object> userMap : users) {
                //验证导入的模板是否是中控模板
                boolean verification = false;
                //声明一个String数组，用于存放导入的列表表头
                String[] keyNumberName = new String[4];
                //声明一个数量，用于存入对应的数组中
                int count = 0;
                for (Map.Entry vo : userMap.entrySet()) {
                    //得到导入的列表表头
                    String key = (String) vo.getKey();
                    //存放数组中
                    keyNumberName[count] = key;
                    //数量自加加
                    count++;
                    //判断数量是否大于了数组的最大值
                    if (count >= 4) {
                        //是则停止循环
                        break;
                    }
                }
                if ("座位编号".equals(keyNumberName[0]) && "名称".equals(keyNumberName[1]) && "参会身份".equals(keyNumberName[2]) && "职务名称".equals(keyNumberName[3])) {
                    verification = true;
                }

                String nodeNo = MapUtil.getStr(userMap, "座位编号");
                String name = MapUtil.getStr(userMap, "名称");
                String roleName = MapUtil.getStr(userMap, "参会身份");
                String userRank = MapUtil.getStr(userMap, "职务名称");
                String encryptLevelString;
                if (meeting.getEncryptLevel() != null && CollUtil.isNotEmpty(userLevelOptionList)) {
                    String userAvailableLevelNames = CollUtil.join(userLevelOptionList.stream().map(SystemParamConfig.UserLevelOptionConfig::getOptionName).collect(Collectors.toList()), "、");
                    encryptLevelString = MapUtil.getStr(userMap, "人员密级("+userAvailableLevelNames+")");
                } else {
                    encryptLevelString = null;
                }

                //是否合法
                Boolean isSucceed = true;

                //不合法提示
                String errorMsg = null;

                //获取终端信息
                List<Integer> nodeTypes = new ArrayList<>();
                nodeTypes.add(NodeTypeEnum.elevator.getValue());
                nodeTypes.add(NodeTypeEnum.pad.getValue());
                Node node = nodeService.findNodeByNodeNoAndRoomNoAndNodeTypes(nodeNo, boardroom.getRoomNo(), nodeTypes);

                //获取角色信息
                Role role = new Role();
                role.setName(roleName);

                List<Role> roles = roleService.list(new LambdaQueryWrapperX<Role>()
                        .eq(Role::getName, roleName));
                role = CollectionUtil.isEmpty(roles) ? null : roles.get(0);

                if (!verification) {
                    isSucceed = false;
                    errorMsg = "请检查模板是否正确";
                } else if (StringUtils.isEmpty(name) || org.apache.commons.lang3.StringUtils.isBlank(name)) {

                    isSucceed = false;
                    errorMsg = "请检查人员姓名是否输入";

                } else if (node == null) {

                    isSucceed = false;
                    errorMsg = "请检查编号对应终端是否存在";

                } else if (role == null) {

                    isSucceed = false;
                    errorMsg = "请检查角色是否存在";
                } else {
                    //根据昵称查询会议中是否有此人
                    List<TopicUser> topicUsers = topicUserService.
                            findTopicUserByMeetingIdAndTopicIdAndNickname(meetingId, topicId, name, selectUsers);
                    if (CollectionUtil.isNotEmpty(topicUsers)) {
                        TopicUser topicUser = topicUsers.get(0);
                        if (BaseEntity.validPrimaryKey(topicUser.getNodeId())) {
                            isSucceed = false;
                            errorMsg = "人员已入座";
                        } else {
                            isSucceed = false;
                            errorMsg = "该会议已存在当前人员";
                        }
                        selectUsers.add(topicUser.getUserId());
                    }
                }

                if (systemLevelSwitch) {
                    SystemParamConfig.UserLevelOptionConfig userLevelOptionConfig = userLevelOptionList.stream().filter(e -> e.getOptionName().equals(encryptLevelString)).findAny().orElse(null);

                    // 判断数据不为空并且填写的数据是密级枚举类中的名称
                    if (encryptLevelString != null && userLevelOptionConfig != null) {
                        // 判断密级设置的值是否有效
                        Integer valueByCode = userLevelOptionConfig.getOptionValue();
                        // 判断数据是否等于空
                        if (valueByCode == null) {
                            // 是则验证不通过
                            isSucceed = false;
                            errorMsg = "请检查密级是否正确";
                        }
                    } else {
                        isSucceed = false;
                        errorMsg = "请检查密级是否正确";
                    }
                }


                JSONObject userDataJson = new JSONObject();

                userDataJson.put("nodeNo", nodeNo);
                userDataJson.put("roomNodeRelId", node == null ? null : node.getRoomNodeRelId());
                userDataJson.put("name", name);
                userDataJson.put("roleName", roleName);
                userDataJson.put("userRank", userRank);
                userDataJson.put("nodeId", node == null ? null : node.getPkid());
                userDataJson.put("roleId", role == null ? null : role.getPkid());
                userDataJson.put("isSucceed", isSucceed);
                userDataJson.put("errorMsg", errorMsg);
                userDataJson.put("encryptLevel", encryptLevelString);
                if (selectNos.contains(nodeNo)) {
                    userDataJson.put("isSucceed", false);
                    userDataJson.put("errorMsg", "重复导入相同终端！");
                } else {
                    selectNos.add(nodeNo);
                }
                if (selectNames.contains(name) && isSucceed) {
                    userDataJson.put("isSucceed", false);
                    userDataJson.put("errorMsg", "重复导入人员名称！");
                } else {
                    selectNames.add(name);
                }

                userDataArray.add(userDataJson);
            }


        } catch (IOException e) {

            throw new OtherException("文件导入失败", e);
        }

        return new ResultBean(userDataArray);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 导入人员并按照座位编号入坐
     *
     * @Author:chenjiacheng
     * @Date:2018/11/21 13:16
     */
    @PostMapping("/importUser")
    public ResultBean importUser(@RequestBody JSONObject params) {

        if (params.isEmpty()) {
            throw new OtherException("未获取导入信息");
        }

        LayoutImportUserData layoutImportUserData = params.toJavaObject(LayoutImportUserData.class);


        String meetingId = layoutImportUserData.getMeetingId();

        String topicId = layoutImportUserData.getTopicId();


        List<LayoutImportUserData.ImportData> importData = layoutImportUserData.getImportData();


        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }

        if (topicId == null) {
            throw new OtherException("未获取到议题信息");
        }

        if (importData == null || importData.isEmpty()) {
            throw new OtherException("未获取到要导入的人员信息");
        }

        String msg;

        //当前时间
        Date nowDate = new Date();

        //导入失败的终端编号
        List<String> errorNodeNos = new ArrayList<>();

        //等待导入的参会人员
        List<TopicUser> topicUsers = new ArrayList<>();

        //议题列表
        List<MeetingTopic> meetingTopics = new ArrayList<>();


        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);

        //如果最小单位是议题则获取单个议题 否则获取会议下所有议题
        if (isMeetingUnit) {
            //获取会议下所有议题
            meetingTopics = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                    .eq(MeetingTopic::getMeetingId, meetingId));

        } else {

            meetingTopics.add(meetingTopicService.getById(topicId));
        }

        SystemParamConfig.UserLevelConfig userLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_LEVEL_CONFIG), SystemParamConfig.UserLevelConfig.class);

        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();

        // 已选中人员
        List<String> selectedUserIds = new ArrayList<>();

        Map<String, Role> roleMap = roleService.getMapByIds(importData.stream().map(LayoutImportUserData.ImportData::getRoleId).collect(Collectors.toSet()));

        Role defaultRole = roleService.getOne(new LambdaQueryWrapperX<Role>() .eq(Role::getType, RoleType.customer.getValue()).eq(Role::getIsDefault, true));

        for (int i = 0; i < importData.size(); i++) {

            LayoutImportUserData.ImportData userDataJson = importData.get(i);

            String nodeId = userDataJson.getNodeId();

            String roleId = userDataJson.getRoleId();

            String nodeNo = userDataJson.getNodeNo();

            String name = userDataJson.getName();

            String userRank = userDataJson.getUserRank();

            String encryptLevelString = userDataJson.getEncryptLevel();

            Integer encryptLevel = StrUtil.isBlank(encryptLevelString) ? null : userLevelConfig.getLevelConfigOptinosList().stream().filter(e -> e.getOptionName().equals(encryptLevelString)).map(SystemParamConfig.UserLevelOptionConfig::getOptionValue).findAny().orElse(null);

            //获取终端信息
            Node node = nodeService.getById(nodeId);

            //终端不能为空
            if (node == null) {

                errorNodeNos.add(nodeNo);
                continue;
            }

            //获取角色信息
            Role role = roleMap.getOrDefault(roleId, defaultRole);

            //根据昵称查询会议中是否有此人
            List<TopicUser> topicUserList = topicUserService.findTopicUserByMeetingIdAndTopicIdAndNickname(meetingId, topicId, name, selectedUserIds);
            // 过滤有座位的人
            topicUserList = topicUserList.parallelStream().filter(topicUser -> BaseEntity.invalidPrimaryKey(topicUser.getNodeId())).collect(Collectors.toList());
            if (topicUserList.size() > 0) {
                // 会议中有这个人没入座，直接拖过来
                TopicUser topicUser = topicUserList.get(0);
                topicUser.setNodeId(nodeId);
                topicUserService.updateById(topicUser);
                selectedUserIds.add(topicUser.getUserId());
            } else {
                //根据姓名或昵称获取人员
                User user = userService.findNormalUserByNickName(name, selectedUserIds);

                if (user == null) {
                    user = new User();
                    user.setUserName(name);
                    user.setNickname(name);
                    user.setExternalKey(UUIDUtils.getUUID());
                    user.setUserType(UserType.temp.getValue());
                    user.setUserStatus(systemLevelSwitch ? UserStatus.authorizing.getValue() : UserStatus.normal.getValue());
                    user.setUserRank(userRank);
                    user.setEncryptLevel(encryptLevel);
                    // 临时用户默认序号
                    user.setSort(User.DEFAULT_SORT);
                } else {
                    selectedUserIds.add(user.getPkid());
                }

                if (meetingTopics != null && !meetingTopics.isEmpty()) {

                    for (MeetingTopic meetingTopic : meetingTopics) {

                        //终端上如果有人，同步议题座位时会导致座位上由2个人 @叶振东
                        if (BaseEntity.validPrimaryKey(nodeId)) {
                            //查询终端上是否存在用户
//                            TopicUser topicUserN = new TopicUser();
//                            topicUserN.setNodeId(nodeId);
//                            topicUserN.setTopicId(topicId);
                            TopicUser topicUser = topicUserService.getOne(new LambdaQueryWrapperX<TopicUser>()
                                    .eq(TopicUser::getNodeId, nodeId)
                                    .eq(TopicUser::getTopicId, topicId));
                            //如果终端上有人则起立，让出座位
                            if (topicUser != null) {
                                topicUser.setNodeId(null);
                                topicUser.setUserLayoutPoint("0.0,0.0");
                                topicUserService.updateById(topicUser);
                            }

                        }

                        // 新增
                        TopicUser topicuser = new TopicUser();
                        topicuser.setMeetingId(meetingId);
                        topicuser.setTopicId(meetingTopic.getPkid());
                        topicuser.setUserId(user == null ? null : user.getPkid());
                        topicuser.setUser(user);
                        topicuser.setNodeId(UserStatus.normal.getValue().equals(user.getUserStatus()) ? nodeId : null);
                        // 创建时间
                        topicuser.setCreateTime(new Date());

                        //由于前端只有两个角色（主持人/非主持人） 所以数字0没有实际意义
                        topicuser.setParticipantsType(role.getPkid());
                        topicuser.setUserSignStatus(UserSignTypeEnum.Absent.getValue());
                        topicUsers.add(topicuser);
                    }
                }
            }
        }

        topicUserService.importUser(topicUsers);
        // 刷新前屏布局
        new Thread(() -> {
            // 生成人员前后屏
            layoutTemplateService.createLayoutTemp(topicUsers, new ArrayList<>(), meetingId, topicId, FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);

        }).start();

        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有会议室终端
     *
     * @param
     * @return
     * @Author:chenjh
     * @Date: 2018/12/4 10:43
     */
    @PostMapping("/getRoomNode")
    public ResultBean getRoomNode(@RequestBody JSONObject params) {
        //当前操作的会议室
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang.StringUtils.isBlank(roomNo)) {
            return error("会议室编号不能为空");
        }
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        List<Map<String, Object>> roomNodes = roomNodeRelService.getRoomNode(boardroom.getRoomNo());
        return new ResultBean(roomNodes);
    }


//    @PostMapping("/getLayoutModel")
//    public ResultBean getLayoutModel(@RequestBody JSONObject params) {
//        int pageNo = params.getIntValue("pageNo");
//        int pageSize = params.getIntValue("pageSize");
//
//        Map<String, Boolean> order = new HashMap<>();
//        order.put("PType", true);
//        PageHelper.startPage(pageNo, pageSize);
//        List<ControlLayoutPattern> list = controlLayoutPatternService.queryByWhereAndOrderBy(ControlLayoutPattern.class, order, new ControlLayoutPattern());
//
//        return new ResultBean(new IPage<>(list));
//    }


    /**
     * 功能描述: 下载已排好位的参会人员
     *
     * @param:
     * @return:
     * @auther:
     * @date:
     */
    @RequestMapping("/downloadUserRowSeatTemplate")
    public void downloadUserRowSeatTemplate(String meetingId, String roomNo, HttpServletResponse response) throws IOException {
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        List<String> nodeNos = roomNodeRelService.getListForAuthorizedByRoomNo(boardroom.getRoomNo());
        List<Map<String, String>> dataMap = new ArrayList<>();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        try {

            Meeting meeting = meetingService.getById(meetingId);

            List<SystemParamConfig.UserLevelOptionConfig> userLevelOptionList = new ArrayList<>();
            boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
            if(systemLevelSwitch){
                ParamConfigSystem systemLevel = paramConfigSystemService.findOne(SystemParamConfig.SYSTEM_LEVEL.name());
                SystemParamConfig.MeetingLevelConfig meetingLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.MEETING_LEVEL_CONFIG), SystemParamConfig.MeetingLevelConfig.class);
                SystemParamConfig.SystemLevelConfig systemLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.SYSTEM_LEVEL_CONFIG), SystemParamConfig.SystemLevelConfig.class);
                SystemParamConfig.UserLevelConfig userLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_LEVEL_CONFIG), SystemParamConfig.UserLevelConfig.class);
                List<String> systemAllowUserValues = StrUtil.split(systemLevelConfig.getLevelConfigOptinosList().stream().filter(e -> systemLevel.getConfigValue().equals(e.getOptionValue().toString())).map(SystemParamConfig.SystemLevelOptionConfig::getAllowUserValue).findAny().orElse(""), ",");
                List<String> meetingAllowUserValues = StrUtil.split(meetingLevelConfig.getLevelConfigOptinosList().stream().filter(e -> meeting.getEncryptLevel().equals(e.getOptionValue())).map(SystemParamConfig.MeetingLevelOptionConfig::getAllowUserValue).findAny().orElse(""), ",");
                userLevelOptionList = userLevelConfig.getLevelConfigOptinosList().stream().filter(e -> systemAllowUserValues.contains(e.getOptionValue().toString()) && meetingAllowUserValues.contains(e.getOptionValue().toString())).sorted((e1, e2) -> e1.getOptionValue().compareTo(e2.getOptionValue())).collect(Collectors.toList());
            }


            //获取前端默认角色
            Role defaultRole = roleService.findDefaultRoleByType(RoleType.customer.getValue());

            //默认角色名称
            String defaultRoleName = defaultRole == null ? "" : defaultRole.getName();

            for (int i = 0; i < nodeNos.size(); i++) {
                Map<String, String> value = new LinkedHashMap<>();
                value.put("nodeNo", nodeNos.get(i));
                value.put("name", "");
                value.put("roleName", defaultRoleName);
                value.put("userRank", "");
                if (meeting.getEncryptLevel() != null && CollUtil.isNotEmpty(userLevelOptionList)) {
                    // 模板填入会议密级状态
                    value.put("encryptLevel", CollUtil.getLast(userLevelOptionList).getOptionName());
                }
                dataMap.add(value);
            }

            // 定义单元格背景色
            StyleSet style = writer.getStyleSet();
            // 第二个参数表示是否也设置头部单元格背景
            CellStyle headCellStyle = style.getHeadCellStyle();
            headCellStyle.setFillBackgroundColor((short) 13);
            writer.addHeaderAlias("nodeNo", "座位编号");
            writer.addHeaderAlias("name", "名称");
            writer.addHeaderAlias("roleName", "参会身份");
            writer.addHeaderAlias("userRank", "职务名称");
            if (meeting.getEncryptLevel() != null && CollUtil.isNotEmpty(userLevelOptionList)) {
                String userAvailableLevelNames = CollUtil.join(userLevelOptionList.stream().map(SystemParamConfig.UserLevelOptionConfig::getOptionName).collect(Collectors.toList()), "、");
                writer.addHeaderAlias("encryptLevel", "人员密级("+userAvailableLevelNames+")");
                writer.setColumnWidth(4, 36);
            }
            response.setContentType("application/vnd.ms-excel;charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("编排座位.xlsx", "utf-8"));
            ServletOutputStream out = response.getOutputStream();
            writer.write(dataMap);
            //out为OutputStream，需要写出到的目标流
            writer.flush(out);
        } finally {
            writer.close();
        }
    }
}
