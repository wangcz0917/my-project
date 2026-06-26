package com.deskmedia.business.device.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.device.entity.EquipmentMonitoring;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface EquipmentMonitoringMapper extends BaseMapper<EquipmentMonitoring> {

    /**
     * 排序字段传入时必须判断，防止注入
     * @param params
     * @return
     */
    IPage<EquipmentMonitoring> findPageByParams(IPage<EquipmentMonitoring> page, JSONObject params);
    /**
     * Created with IntelliJ IDEA.
     * Description: 将超过指定时间未更新的记录处理为离线
     * @param second
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/10/10 16:41
     */
    public void updateOfftimeEqui(@Param("second") Integer second);
}
