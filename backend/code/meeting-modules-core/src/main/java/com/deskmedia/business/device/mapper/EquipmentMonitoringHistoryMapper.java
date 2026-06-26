package com.deskmedia.business.device.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.device.entity.EquipmentMonitoringHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface EquipmentMonitoringHistoryMapper extends BaseMapper<EquipmentMonitoringHistory> {
    /**
     * 根据pkid查询
     * @param params
     * @return
     */
    IPage<EquipmentMonitoringHistory> findPageByParams(IPage<EquipmentMonitoringHistory> page, JSONObject params);
    /**
     * Created with IntelliJ IDEA.
     * Description: 将超过指定时间的记录清除
     * @param day
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/10/10 16:41
     */
    public void deleteEqumonitoringhistoryByDay(@Param("day") Integer day);

    /**
     * 查询历史表共有多少记录（大于默认指定天数的记录）
     * @return
     */
    public Integer equmonitoringhistoryOuttimeCount(@Param("day") Integer day);
}
