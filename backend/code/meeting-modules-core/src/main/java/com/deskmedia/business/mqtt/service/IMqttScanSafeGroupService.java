package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttScanSafeGroup;


public interface IMqttScanSafeGroupService extends BaseService<IMqttScanSafeGroup> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取安全扫描分组列表
     * @Author:yuanlingxiang
     * @Date:2023/4/19 16:04
     */
    IPage<IMqttScanSafeGroup> findIMqttScanSafeGroupPage(JSONObject params, Integer pageNo, Integer pageSize);

    public void deleteIMqttScanSafeGroups(String ids);

    public void deleteIMqttScanSafeGroupRelByGroups(String ids);
}
