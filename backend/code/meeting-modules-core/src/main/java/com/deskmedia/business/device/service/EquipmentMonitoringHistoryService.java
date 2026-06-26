package com.deskmedia.business.device.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.device.entity.EquipmentMonitoringHistory;


public interface EquipmentMonitoringHistoryService extends BaseService<EquipmentMonitoringHistory> {
    /**
     * Created with IntelliJ IDEA.
     * Description: 获取设备监控详情记录（根据pkid查询）
     * @Author:chenjiacheng
     * @Date:2018/10/12 15:41
     */
    IPage<EquipmentMonitoringHistory> findPage(JSONObject params, int pageNumber, Integer rows);
    /**
     * Created with IntelliJ IDEA.
     * Description: 将超过指定时间的记录清除
     * @param day
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/10/10 16:41
     */
    public void deleteEqumonitoringhistoryByDay(Integer day);
    /**
     * Created with IntelliJ IDEA.
     * Description: 查询历史表共有多少记录（大于默认指定天数的记录）
     * @return Integer
     * @Author:chenjiacheng
     * @Date:2018/10/10 16:41
     */
    public Integer equmonitoringhistoryCount(Integer day);
}
