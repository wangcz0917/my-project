package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttABSituationScanSafe;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/4/25.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttABSituationScanSafeMapper extends BaseMapper<IMqttABSituationScanSafe> {

    public IPage<IMqttABSituationScanSafe> findIMqttABSituationScanSafeParams(IPage<IMqttABSituationScanSafe> page, JSONObject params);

    List<IMqttABSituationScanSafe> findRelBySituationsAndScanSafes(@Param("situationIds") List<String> situationIds, @Param("scanSafeIds") List<String> scanSafeIds);

    /**
     * 批量删除终端时，删除场景安全扫描记录
     *
     * @param scanSafeIds
     * @return void
     * @author yuanlx
     * @date 2023年4月25日13:46:41
     */
    void deleteSituScanSafeList(@Param("situationIds") List<String> situationIds, @Param("scanSafeIds") List<String> scanSafeIds);
}
