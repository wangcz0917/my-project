package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttScanSafeGroupRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/4/19.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttScanSafeGroupRelMapper extends BaseMapper<IMqttScanSafeGroupRel> {

    public IPage<IMqttScanSafeGroupRel> findIMqttScanSafeGroupRelParams(IPage<IMqttScanSafeGroupRel> page, JSONObject params);

    List<IMqttScanSafeGroupRel> findRelByGroupAndScans(@Param("groupIds") List<String> groupIds, @Param("scanSafeIds") List<String> scanSafeIds);

    /**
     * 批量删除安全扫描时，删除分组记录
     *
     * @param scanSafeIds
     * @return void
     * @author yuanlx
     * @date 2023年4月24日13:46:41
     */
    void deleteScanSafeGroupRelList(@Param("scanSafeIds") List<String> scanSafeIds);
}
