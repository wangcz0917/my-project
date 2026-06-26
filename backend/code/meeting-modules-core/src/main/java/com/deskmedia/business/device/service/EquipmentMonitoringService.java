package com.deskmedia.business.device.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.device.entity.EquipmentMonitoring;


public interface EquipmentMonitoringService extends BaseService<EquipmentMonitoring> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取设备监控详情列表
     * @Author:chenjiacheng
     * @Date:2018/10/12 15:41
     */
    IPage<EquipmentMonitoring> findPage(JSONObject params, int pageNumber, Integer rows);
    /**
     * Created with IntelliJ IDEA.
     * Description: 将超过时间未更新的记录处理为离线
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/10/10 16:41
     */
    public void updateOfftimeEqui();

    /**
     * 保存平板监控状态
     * @param equmonitoring nodeMac 与 pkid 会取用
     * @param params
     */
    public void saveEquMonitoringByClient(EquipmentMonitoring equmonitoring, JSONObject params);
    /**
     * 修改平板监控状态
     * @param equmonitoring 当前监控纪录
     * @param nodeIp
     * @param network
     * @param wifissid
     * @param meetingId
     * @param userId
     * @param params 其余参数，用于保存到额外信息中
     */
    public void updateEquMonitoringByClient(EquipmentMonitoring equmonitoring, String nodeIp, String network, String wifissid, String meetingId, String userId, String availMem, JSONObject params);
}
