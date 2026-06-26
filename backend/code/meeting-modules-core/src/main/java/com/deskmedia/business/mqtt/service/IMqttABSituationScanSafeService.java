package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttABSituationScanSafe;


import java.util.List;

public interface IMqttABSituationScanSafeService extends BaseService<IMqttABSituationScanSafe> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取场景安全扫描列表
     * @Author:yuanlingxiang
     * @Date:2023/4/25 16:04
     */
    IPage<IMqttABSituationScanSafe> findIMqttABSituationScanSafePage(JSONObject params, Integer pageNo, Integer pageSize);

    List<IMqttABSituationScanSafe> findRelBySituationsAndScanSafes(List<String> situationIds,List<String> scanSafeIds);

    void saveRelBySituationAndScanSafes(String situation,String scanSafeIds);

    void deleteRelBySituationsAndScanSafes(List<String> situationIds, List<String> scanSafeIds);

    /**
     * 批量删除终端时，删除场景安全扫描记录
     * @param scanSafeIds
     */
    public void deleteSituScanSafeList(List<String> situationIds,List<String> scanSafeIds);
}
