package com.deskmedia.business.device.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.device.entity.EquipmentMonitoring;
import com.deskmedia.business.device.entity.EquipmentMonitoringHistory;
import com.deskmedia.business.device.mapper.EquipmentMonitoringMapper;
import com.deskmedia.business.device.service.EquipmentMonitoringHistoryService;
import com.deskmedia.business.device.service.EquipmentMonitoringService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.enumer.ClientType;
import com.deskmedia.enumer.EquMonitoringStatus;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.socket.SocketSend;


import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EquipmentMonitoringServiceImpl extends BaseServiceImpl<EquipmentMonitoringMapper, EquipmentMonitoring> implements EquipmentMonitoringService {

    private static final Logger logger = LoggerFactory.getLogger(EquipmentMonitoringServiceImpl.class);

    @Autowired
    private NodeMapper nodeMapper;

    @Autowired
    private NodeService nodeService;

    @Autowired
    private EquipmentMonitoringMapper equipmentMonitoringMapper;


    @Autowired
    private EquipmentMonitoringHistoryService equipmentMonitoringHistoryService;

    @Autowired
    private WebSocketConfigService webSocketConfigService;

    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Override
    public IPage<EquipmentMonitoring> findPage(JSONObject params, int pageNumber, Integer rows) {
        IPage<EquipmentMonitoring> page = new Page<>(pageNumber, rows);
        IPage<EquipmentMonitoring> list = equipmentMonitoringMapper.findPageByParams(page, params);
        //查询终端别名
        Map<String, String> tempNameMap = new HashMap<>();


        List<String> nodeIds = list.getRecords().stream().filter(e -> e.getNodeId() != null).map(EquipmentMonitoring::getNodeId).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(nodeIds)) {
            params = new JSONObject();
            params.put("nodeIds", nodeIds);
            params.put("inBorrowed", true);
            List<RoomNodeRel> nodeBorrowList = roomNodeRelService.findBRRoomNodeRelPage(null, null, params).getRecords();
            //转map
            tempNameMap = CollectionUtil.isEmpty(nodeBorrowList) ? new HashMap<>() : nodeBorrowList.stream().filter(e -> e.getBorrowReturnRegister() != null).collect(Collectors.toMap(e -> "id" + e.getNodeId(), e -> e.getBorrowReturnRegister().getTempName()));
        }
        //重新赋值
        Map<String, String> finalTempNameMap = tempNameMap;
        list.getRecords().stream().forEach(equMonitoring -> {
            JSONObject moreInfo = JSONObject.parseObject(equMonitoring.getMoreInformation());
            moreInfo.put("tempName", finalTempNameMap.get("id" + equMonitoring.getNodeId()));
            equMonitoring.setMoreInformation(moreInfo.toJSONString());
            equMonitoring.setLastOperateTimeStr(DateUtil.format(equMonitoring.getLastOperateTime(), ConstKit.DEFAULT_DATE_SECOND_FORMAT));
        });
        return list;
    }

    @Override
    public void updateOfftimeEqui() {
        int equ_offline = 0;

        String offlineTime = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.EQUMONITORING_OFFLINE_TIME);

        if (StringUtils.isEmpty(offlineTime)) {
            equ_offline = 10;
        } else {
            equ_offline = Integer.valueOf(offlineTime) * 2;
        }
        //最小有效值：5*2
        if (equ_offline < 10) {
            equ_offline = 10;
        }
        equipmentMonitoringMapper.updateOfftimeEqui(equ_offline);
    }

    @Override
    public void saveEquMonitoringByClient(EquipmentMonitoring equmonitoring, JSONObject params) {
        //关联node表
        Node node = nodeService.findNodeDetailInfoByMac(equmonitoring.getNodeMac());
        if (node == null) {
            logger.info("终端未接入,终端不存在", params.toJSONString());
            equmonitoring.setNodeId(null);
        } else {
            equmonitoring.setNodeId(node.getPkid());
        }
        Date currentDate = new Date();
        //开始赋值
        params.remove("mac");
        params.remove("pass");
        equmonitoring.setStatus(EquMonitoringStatus.inline.getValue());
        equmonitoring.setLastOperateTime(currentDate);
        equmonitoring.setCurrentBattery(params.getString("currentBattery"));
        params.remove("currentBattery");
        equmonitoring.setSerialId(params.getString("serialId"));
        params.remove("serialId");
        equmonitoring.setCpuInfo(params.getString("cpuInfo"));
        params.remove("cpuInfo");
        equmonitoring.setTotalMemory(params.getString("totalMem"));
        params.remove("totalMem");
        equmonitoring.setAvailMemory(params.getString("availMem"));
        params.remove("availMem");
        equmonitoring.setTotalSpace(params.getString("totalSpace"));
        params.remove("totalSpace");
        equmonitoring.setAvailableSpace(params.getString("availableSpace"));
        params.remove("availableSpace");
        equmonitoring.setDisplayMetrics(params.getString("displayMetrics"));
        params.remove("displayMetrics");
        equmonitoring.setReleaseVersion(params.getString("releaseVersion"));
        params.remove("releaseVersion");
        equmonitoring.setTimeStampString(params.getString("timeStampString"));
        params.remove("timeStampString");
        equmonitoring.setLanguage(params.getString("language"));
        params.remove("language");
        equmonitoring.setWifiSsid(params.getString("wifiSsid"));
        params.remove("wifiSsid");
        //客户端不上传网络状态
        //equmonitoring.setNetwork(params.getString("network"));
        params.remove("network");
        //额外字段1，存放上报的鸿蒙设置hmsetting
        equmonitoring.setExt1(params.getString("ext1"));
        params.remove("ext1");
        //全部移除后，多余字段保存到更多信息中
        equmonitoring.setMoreInformation(params.toJSONString());
        //开始保存/修改
        if (BaseEntity.validPrimaryKey(equmonitoring.getPkid())) {
//            update(equmonitoring);
            updateById(equmonitoring);
        } else {
            equmonitoring.setFillTime(currentDate);
            save(equmonitoring);
        }
        if (equmonitoring.getCurrentBattery() != null) {
            //是否充电中
            Boolean bo = params.getBoolean("isCharging");
            //获取电量提醒阈值
            String battery = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.BATTERY_LOW);
            //电量低于阈值，且不处于充电状态
            if (StringUtils.isNotEmpty(battery) && Integer.valueOf(equmonitoring.getCurrentBattery()) <= Integer.valueOf(battery) && (bo == null || !bo)) {
                // 刷新会议通知
                JSONObject socketInfo = new JSONObject();
                socketInfo.put("mac", equmonitoring.getNodeMac());
                if (node != null) {
                    socketInfo.put("nodeNo", node.getNodeNo());
                    socketInfo.put("roomNo", node.getRoomNo());
                } else {
                    socketInfo.put("nodeNo", null);
                    socketInfo.put("roomNo", null);
                }
                String socketDownloadCommand = SocketSend.composeSendInfo("nodeBatteryNotice", socketInfo.toJSONString(), null, null, null, new Integer[]{ClientType.SYSTEM.getValue()});
                //获取websocket配置
                WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(null);
                if (defaultWebSocketConfig == null) {
                    throw new OtherException("未获取到websocket配置");
                }
                // 请求的websocket地址
                String address = defaultWebSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                    // 是开启则获取内部的websocketIP地址
                    address = defaultWebSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, socketDownloadCommand);
            }
        }
    }

    @Override
    public void updateEquMonitoringByClient(EquipmentMonitoring equmonitoring, String nodeIp, String network, String wifissid, String meetingId, String userId, String availMem, JSONObject params) {
        String situationId = params.getString("situationId");
        Date currentDate = new Date();
        String more = equmonitoring.getMoreInformation();
        JSONObject moreInfo;
        //终端IP放入更多信息中
        if (more != null) {
            moreInfo = JSONObject.parseObject(more);
        } else {
            moreInfo = new JSONObject();
        }
        equmonitoring.setSituationId(situationId);
        moreInfo.put("IP", nodeIp);
        equmonitoring.setMoreInformation(moreInfo.toJSONString());
        //最后一次更新时间
        Date lasttime = equmonitoring.getLastOperateTime();
        int equ_offline = 0;
        String offlineTime = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.EQUMONITORING_OFFLINE_TIME);

        if (StringUtils.isEmpty(offlineTime)) {
            equ_offline = 10;
        } else {
            equ_offline = Integer.valueOf(offlineTime) * 2;
        }
        //历史记录更多信息字段保存
        JSONObject his = new JSONObject();
        //预留功能（后续字段直接插入），客户端当前为电量改变时自动上报，网页MDM改变通知上报，调用了新增监控状态的方法
        if (StringUtils.isNotEmpty(params.getString("availableSpace"))) {
            his.put("availableSpace", params.getString("availableSpace"));
        }
        //如果上一次更新前记录是离线的状态，那么需要额外把离线信息记录到历史记录中:最小有效值：5
        if (lasttime != null && System.currentTimeMillis() - lasttime.getTime() > equ_offline * 1000L && equ_offline >= 5) {
            try {
                //中间保存一条之前离线的记录
                Date olddate = new Date(DateUtil.offsetSecond(lasttime, equ_offline).getTime());
                EquipmentMonitoringHistory history = new EquipmentMonitoringHistory(equmonitoring.getPkid(), EquMonitoringStatus.offline.getValue(), equmonitoring.getNetwork(), equmonitoring.getWifiSsid(), olddate, availMem);
                history.setMoreInformation(his.toJSONString());
                equipmentMonitoringHistoryService.save(history);
            } catch (Exception e) {
                logger.info("更新设备监控历史记录表离线数据失败！");
            }
        }
        equmonitoring.setStatus(EquMonitoringStatus.inline.getValue());
        equmonitoring.setNetwork(network);
        equmonitoring.setWifiSsid(wifissid);
        equmonitoring.setLastOperateTime(currentDate);
        equmonitoring.setMeetingId(meetingId);
        equmonitoring.setUserId(userId);
        equmonitoring.setAvailMemory(availMem);
        updateById(equmonitoring);
        //保存一条网络更新记录
        EquipmentMonitoringHistory history = new EquipmentMonitoringHistory(equmonitoring.getPkid(), equmonitoring.getStatus(), equmonitoring.getNetwork(), equmonitoring.getWifiSsid(), currentDate, availMem);
        history.setMoreInformation(his.toJSONString());
        equipmentMonitoringHistoryService.save(history);
    }

}
