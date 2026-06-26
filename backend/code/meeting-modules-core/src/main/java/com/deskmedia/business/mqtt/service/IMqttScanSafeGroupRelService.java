package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttScanSafeGroupRel;


import java.util.List;

public interface IMqttScanSafeGroupRelService extends BaseService<IMqttScanSafeGroupRel> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取安全扫描分组关联列表
     * @Author:yuanlingxiang
     * @Date:2023/4/19 16:04
     */
    IPage<IMqttScanSafeGroupRel> findIMqttScanSafeGroupRelPage(JSONObject params, Integer pageNo, Integer pageSize);

    List<IMqttScanSafeGroupRel> findRelByGroupAndScans(List<String> groupIds,List<String> scanSafeIds);

    void saveRelByGroupAndScans(String groupId,String scanSafeIds);

    /**
     * 批量删除安全扫描时，删除分组记录
     * @param scanSafeIds
     */
    public void deleteScanSafeGroupRelList(List<String> scanSafeIds);
}
