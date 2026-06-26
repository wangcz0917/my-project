package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.navigation.entity.Navigation;
import com.deskmedia.business.navigation.mapper.NavigationMapper;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.*;
import com.deskmedia.business.room.mapper.BoardroomMapper;
import com.deskmedia.business.room.mapper.PublicNodeBoardroomMapper;
import com.deskmedia.business.room.service.*;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.business.system.mapper.TcpConfigMapper;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.BoardroomDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.exception.OtherException;


import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BoardroomServiceImpl extends BaseServiceImpl<BoardroomMapper, Boardroom> implements BoardroomService {

    @Autowired
    private BoardroomMapper boardroomMapper;
    @Autowired
    private RoomSerialPortRelService roomSerialPortRelService;
    @Autowired
    private RoomApRelService roomApRelService;
    @Autowired
    private RoomTcpRelService roomTcpRelService;
    @Autowired
    private RoomWebSocketRelService roomWebSocketRelService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private NavigationMapper navigationMapper;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private TcpConfigMapper tcpConfigMapper;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private PublicNodeBoardroomMapper publicNodeBoardroomMapper;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Value("${upload.root}")
    private String rootPath;


    @Override
    public IPage<Boardroom> findPage(Map<String, Object> params, int pageNo, int pageSize) {
        IPage<Boardroom> page = new Page<>(pageNo, pageSize);
        return boardroomMapper.findBoardroomListByParams(page, params);
    }

    @Override
    public IPage<Boardroom> findPage(BoardroomDTO boardroomDTO) {
        // 获取会议室分页数据
        IPage<Boardroom> page = new Page<>(boardroomDTO.getPageNo(), boardroomDTO.getPageSize());
        IPage<Boardroom> pageData = boardroomMapper.findBoardroomListByParams(page, null);
        Set<String> roomNos = pageData.getRecords().stream().map(Boardroom::getRoomNo).collect(Collectors.toSet());
        boardroomDTO.getMeetingDTO().setRoomNos(roomNos);
        // 获取会议数据
        List<Meeting> meetings = meetingService.findMeetingListByMeetingDTO(boardroomDTO.getMeetingDTO());
        List<String> meetingIds = meetings.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取每个会议所在的会议室
        Map<String, Set<String>> meetingRoomNosMap = roomMeetingService.findRoomMeetingListByMeetingIds(meetingIds).stream().collect(Collectors.groupingBy(RoomMeeting::getRoomNo, Collectors.mapping(RoomMeeting::getMeetingId, Collectors.toSet())));
        //隐藏保密会议名
        meetingService.shadowSecrecyMeetingName(meetings);

        for (Boardroom boardroom : pageData.getRecords()) {
            Set<String> meetingIdList = meetingRoomNosMap.get(boardroom.getRoomNo());
            if (CollectionUtil.isNotEmpty(meetingIdList)) {
                boardroom.setMeetingList(meetings.stream().filter(meeting -> meetingIdList.contains(meeting.getPkid())).collect(Collectors.toList()));
            }
        }

        return pageData;
    }

    @Override
    public List<Boardroom> findBoardroomListByParams(Map<String, Object> params) {
        IPage<Boardroom> page = new Page<>(0, -1);
        return boardroomMapper.findBoardroomListByParams(page, params).getRecords();
    }


    @Override
    public void saveRelServer(Boardroom.RelServerDTO relServerDTO) {
        roomSerialPortRelService.saveRoomSPRelList(relServerDTO);
        roomTcpRelService.saveRoomTcpRelList(relServerDTO);
        roomWebSocketRelService.saveRoomWebSocketRelList(relServerDTO);
        roomApRelService.saveRoomApRelList(relServerDTO);
    }


    @Override
    public Boardroom findInitBoardroom(Integer[] inStatus, String[] roomNos, Boolean isAll) {
        return boardroomMapper.findInitBoardroom(inStatus, roomNos, isAll);
    }

    @Override
    public void deleteByIds(Set<String> ids) {
        if(CollUtil.isEmpty(ids)){
            return;
        }
        List<Boardroom> boardroomList = super.listByIds(ids);
        Set<String> boardroomIds = boardroomList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        Set<String> boardroomNos = boardroomList.stream().map(Boardroom::getRoomNo).collect(Collectors.toSet());

        //删除会议室自身
        super.removeByIds(boardroomIds);


        //删除会议
        List<RoomMeeting> roomMeetingList = roomMeetingService.findRoomMeetingListByRoomNos(new ArrayList<>(boardroomNos));
        Set<String> meetingIds = roomMeetingList.stream().map(RoomMeeting::getMeetingId).collect(Collectors.toSet());
        meetingService.deleteByIds(meetingIds);

        //删除终端
        List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                .in(RoomNodeRel::getRoomNo, boardroomNos));
        Set<String> roomNodeRelIds = roomNodeRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        roomNodeRelService.deleteByIds(roomNodeRelIds);

        //删除会议室管理人员
        List<String> deleteRoomNos = boardroomList.stream().map(Boardroom::getRoomNo).collect(Collectors.toList());
        List<RoomUserRel> roomUserRelList = roomUserRelService.findByRoomNos(deleteRoomNos);
        roomUserRelService.removeByIds(roomUserRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toList()));
        //删除会议室参数配置
        paramConfigBusinessService.remove(new LambdaQueryWrapperX<ParamConfigBusiness>()
                .in(ParamConfigBusiness::getBusinessId, ids));

        //IO操作用其他线程完成
        new Thread(() -> {
            // 删除该会议室的前后屏模板文件
            layoutTemplateService.deleteLayoutTemp(ids.toArray(new String[ids.size()]), FilePathEnum.layout_template_path.getValue(), rootPath);
        }).start();
    }


    @Override
    public Boardroom findBoardroomByMeetingId(String meetingId) {
        return boardroomMapper.findBoardroomByMeetingId(meetingId);
    }

    @Override
    public void saveBoardRoomAndAddMeetingTemplate(Boardroom boardroom, User user) {

        Tenant contextTenant = SystemContextHelper.getContextTenant();

        if (boardroom.getType() != null && boardroom.getType().equals(BoardroomTypeEnum.PT.getCode())) {
            // 获取普通会议向导
//            Navigation easyNavigationTemp = new Navigation();
//            // 出厂设置普通会议
//            easyNavigationTemp.setIsDefault(true);
            List<Navigation> easyNavigationList = navigationMapper.selectList(new LambdaQueryWrapperX<Navigation>()
                    .eq(Navigation::getIsDefault, true));
            // 判空
            if (easyNavigationList != null && easyNavigationList.size() > 0) {

                for (Navigation easyNavigation : easyNavigationList) {
                    // 创建自定义向导会议模板
                    JSONObject easyMeetingTemplateJson = generateNavTemplate(easyNavigation.getNavigationName(), easyNavigation.getPkid(), easyNavigation.getImgUrl());
                    //将普通会议设为默认
                    easyMeetingTemplateJson.put("isDefault", 1);
                    //默认设置为关闭的功能
                    easyMeetingTemplateJson.put("isMeetingDatumDelete", MeetingIsMeetingDatumDeleteEnum.DISABLED.getCode());
                    easyMeetingTemplateJson.put("blueToothSwitch", MeetingBlueToothSwitchEnum.DISABLED.getCode());
                    easyMeetingTemplateJson.put("fileControlOpen", -1);
                    meetingTemplateService.saveMeetingTemplate(easyMeetingTemplateJson, user, contextTenant);
                }
            }
        } else {
            // 获取简易版会议向导
//            Navigation easyNavigationTemp = new Navigation();
//            // 出厂设置向导
//            easyNavigationTemp.setIsDefault(true);
            List<Navigation> easyNavigationList = navigationMapper.selectList(new LambdaQueryWrapperX<Navigation>()
                    .eq(Navigation::getIsDefault, true));
            // 判空
            if (easyNavigationList != null && easyNavigationList.size() > 0) {

                for (int i = 0; i < easyNavigationList.size(); i++) {

                    Navigation easyNavigation = easyNavigationList.get(i);
                    // 创建自定义向导会议模板
                    JSONObject easyMeetingTemplateJson = generateNavTemplate(easyNavigation.getNavigationName(), easyNavigation.getPkid(), easyNavigation.getImgUrl());
                    //设置第一个会议模板为默认会议模板
                    if (i == 0) {
                        easyMeetingTemplateJson.put("isDefault", 1);
                    }
                    //判断当前会议是不是自动开关会议
                    if (easyNavigation.getNavigationName().contains(ConstKit.AUTOMEETING)) {
                        // 自动开关模板默认设置为开
                        easyMeetingTemplateJson.put("autoControl", ConstKit.DEFAULT_TYPE_ONE);
                    }
                    //默认设置为关闭的功能
                    easyMeetingTemplateJson.put("isMeetingDatumDelete", MeetingIsMeetingDatumDeleteEnum.DISABLED.getCode());
                    easyMeetingTemplateJson.put("blueToothSwitch", MeetingBlueToothSwitchEnum.DISABLED.getCode());
                    easyMeetingTemplateJson.put("fileControlOpen", -1);
                    meetingTemplateService.saveMeetingTemplate(easyMeetingTemplateJson, user, contextTenant);
                }
            }
        }
    }

    /**
     * 生成模板JSON
     *
     * @param templateName
     * @param navId
     * @param imgUrl
     * @return com.alibaba.fastjson.JSONObject
     * @author yezhendong
     * @date 2019/8/9
     */
    private JSONObject generateNavTemplate(String templateName, String navId, String imgUrl) {
        JSONObject meetingTemplateJson = new JSONObject();
        meetingTemplateJson.put("templateName", templateName);
        meetingTemplateJson.put("isDefault", ConstKit.DEFAULT_TYPE_ZERO);
        meetingTemplateJson.put("navigationId", navId);
        meetingTemplateJson.put("isSecretLevelt", ConstKit.DEFAULT_TYPE_ZERO);
        meetingTemplateJson.put("isTopicType", ConstKit.DEFAULT_TYPE_ZERO);
        if (imgUrl != null && (!"".equals(imgUrl))) {
            meetingTemplateJson.put("iconPath", imgUrl);
        }
        return meetingTemplateJson;
    }

    /**
     * 查询是否有这个会议室
     *
     * @param roomNo
     * @param inStatus
     * @return com.deskmedia.core.room.entity.Boardroom
     * @author YangAoDi
     * @date 2019/4/12 14:27
     */
    @Override
    public Boardroom getWhetherConferenceRoom(String roomNo, Integer[] inStatus) {
        return boardroomMapper.getWhetherConferenceRoom(roomNo, inStatus);
    }

    @Override
    public List<Boardroom> findBoardroomsByMeetingId(String meetingId) {
        return boardroomMapper.findBoardroomsByMeetingId(meetingId);
    }


    @Override
    public void updateDingCallBackRoom(Boardroom boardroom) {
        boardroomMapper.updateById(boardroom);
        // 添加普通设备信息
        if (StringUtils.isNotEmpty(boardroom.getPublicNodeIds())) {
//            Example example = new Example(PublicNodeBoardroom.class);
//            example.and().andEqualTo("boardroomId");
            publicNodeBoardroomMapper.delete(new LambdaQueryWrapperX<PublicNodeBoardroom>()
                    .eq(PublicNodeBoardroom::getBoardroomId, boardroom.getPkid()));
            addPublicNodeBoardroom(boardroom.getPublicNodeIds(), boardroom.getPkid());
        }
    }

    @Override
    public void updateRoom(Boardroom boardroom, User user) {

        super.updateById(boardroom);

        //清空原设备关联
//        Example example = new Example(PublicNodeBoardroom.class);
//        example.and().andEqualTo("boardroomId", boardroom.getPkid());
        publicNodeBoardroomMapper.delete(new LambdaQueryWrapperX<PublicNodeBoardroom>()
                .eq(PublicNodeBoardroom::getBoardroomId, boardroom.getPkid()));

        // 添加普通设备信息
        if (StringUtils.isNotEmpty(boardroom.getPublicNodeIds())) {
            addPublicNodeBoardroom(boardroom.getPublicNodeIds(), boardroom.getPkid());
        }

        //处理当前会议室的管理人员
        {
            Set<String> managementIdSet = Arrays.asList(Optional.ofNullable(boardroom.getManagementIds()).orElse("").split(",")).stream().filter(StrUtil::isNotBlank).collect(Collectors.toSet());
//            RoomUserRel roomUserRel = new RoomUserRel();
//            roomUserRel.setRoomNo(boardroom.getRoomNo());
            List<RoomUserRel> existsRoomUserRelList = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                    .eq(RoomUserRel::getRoomNo, boardroom.getRoomNo()));
            Set<String> existsRoomUserIds = existsRoomUserRelList.stream().map(RoomUserRel::getUserId).collect(Collectors.toSet());
            //删除当前会议室的管理人员
            List<RoomUserRel> deleteRoomUserRelList = existsRoomUserRelList.stream().filter(e -> !managementIdSet.contains(e.getUserId())).collect(Collectors.toList());
            roomUserRelService.removeByIds(deleteRoomUserRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));

            //添加会议室管理人员
            List<RoomUserRel> roomUserRelList = new ArrayList<>();
            for (String managementId : managementIdSet) {
                //忽略已存在的
                if (existsRoomUserIds.contains(managementId)) {
                    continue;
                }
                RoomUserRel roomUserRel1 = new RoomUserRel();
                roomUserRel1.setRoomNo(boardroom.getRoomNo());
                roomUserRel1.setUserId(managementId);
                roomUserRelList.add(roomUserRel1);
            }
            roomUserRelService.saveBatch(roomUserRelList);
        }


    }

    private void addPublicNodeBoardroom(String publicNodeIds, String pkid) {
        for (String e : publicNodeIds.split(",")) {
            if (StringUtils.isNotEmpty(e)) {
                PublicNodeBoardroom item = new PublicNodeBoardroom();
                item.setBoardroomId(pkid);
                item.setPublicNodeId(e);
                publicNodeBoardroomMapper.insert(item);
            }
        }
    }

    @Override
    public void addRoom(Boardroom boardroom, User currSysUser, String basePath) {

        boardroom.setSelfPrimaryKey();
        boardroom.setRoomNo(boardroom.getPkid());
        //设置默认背景图
        boardroom.setLayoutBackgroundPath(Boardroom.DEFAULT_NODE_LAYOUT_BACKGROUND_PATH);
        //插入
        super.save(boardroom);

        //添加会议室管理人员
        if (StringUtils.isNotEmpty(boardroom.getManagementIds())) {
            List<String> userIdList = new ArrayList<>(Arrays.asList(boardroom.getManagementIds().split(",")));
            List<RoomUserRel> roomUserRelList = new ArrayList<>();
            for (String managementId : userIdList) {
                RoomUserRel roomUserRel = new RoomUserRel();
                roomUserRel.setRoomNo(boardroom.getRoomNo());
                roomUserRel.setUserId(managementId);
                roomUserRelList.add(roomUserRel);
            }
            roomUserRelService.saveBatch(roomUserRelList);
        }

        // 添加普通设备信息
        if (StringUtils.isNotEmpty(boardroom.getPublicNodeIds())) {
            addPublicNodeBoardroom(boardroom.getPublicNodeIds(), boardroom.getPkid());
        }

        //业务参数配置-会议室参数配置
        try {
            //为新的会议模板添加默认配置
            List<ParamConfigBusiness> paramConfigBusinessList = ParamConfigBusiness.generateDefaultParamConfigBusinessList(boardroom.getPkid(), ParamConfigBusinessType.boardroom);
            paramConfigBusinessService.saveListBeforeDeduplication(paramConfigBusinessList);
        } catch (Exception e) {
            throw new OtherException("生成默认配置失败", e);
        }

    }


    @Override
    public Boardroom findBoardroomByRoomNo(String roomNo) {
        return boardroomMapper.selectOne(new LambdaQueryWrapperX<Boardroom>()
                .eq(Boardroom::getRoomNo, roomNo)
                .eq(Boardroom::getStatus, BoardRoomStatus.enabled.getValue()));
    }

    @Override
    public List<Boardroom> findBoardroomList(List<String> roomNos, List<BoardRoomStatus> statuses) {
        return boardroomMapper.findBoardroomList(roomNos, statuses);
    }


    @Override
    public Boardroom findBoardRoomOrIsTableConfigById(String id) {
        // 查询会议室信息
        Boardroom boardroom = this.getById(id);
        // 查询会议室下对应的桌牌配置
        TcpConfig tcpConfig = tcpConfigMapper.findTcpByRoomId(boardroom.getPkid(), ConfigUse.table_service.getValue());
        // 放入是否配置桌牌数据中
        boardroom.setHasTableConfig(tcpConfig != null);
        // 返回数据
        return boardroom;
    }



    @Override
    public void initDefaultBoardroomData() {

        Boardroom boardroom = new Boardroom();
        long count = super.count();
        if (count != 0) {
            return;
        }
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        //默认租户的默认会议室ID固定，方便对接
        if(contextTenant.getPkid().equals(Tenant.DEFAULT_TENANT_ID)){
            boardroom.setPkid(Boardroom.DEFAULT_TENANT_DEFAULT_ROOM_ID);
        }else{
            boardroom.setSelfPrimaryKey();
        }
        boardroom.setRoomNo(boardroom.getPkid());
        boardroom.setRoomName("默认会议室");
        boardroom.setMaxUserNum(50);
        boardroom.setType(BoardroomTypeEnum.PT.getCode());
        boardroom.setStatus(BoardRoomStatus.enabled.getValue());
        boardroom.setCanAudit(false);
        super.save(boardroom);

        try {
            //为新的会议模板添加默认配置
            List<ParamConfigBusiness> paramConfigBusinessList = ParamConfigBusiness.generateDefaultParamConfigBusinessList(boardroom.getPkid(), ParamConfigBusinessType.boardroom);
            paramConfigBusinessService.saveListBeforeDeduplication(paramConfigBusinessList);
        } catch (Exception e) {
            throw new OtherException("生成默认配置失败", e);
        }

    }
}

