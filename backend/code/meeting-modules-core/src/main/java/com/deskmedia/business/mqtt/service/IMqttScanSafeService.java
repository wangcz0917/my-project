package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.IMqttScanSafe;


import java.util.List;

public interface IMqttScanSafeService extends BaseService<IMqttScanSafe> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取安全扫描列表
     * @Author:yuanlingxiang
     * @Date:2023/4/18 16:04
     */
    IPage<IMqttScanSafe> findIMqttScanSafePage(JSONObject params, Integer pageNo, Integer pageSize);

    public List<IMqttScanSafe> findByIds(List<String> ids);

    void deleteScanSafe(String ids);

    /**
     * 验证安全扫描是否可以删除
     * @param scanSafeIds
     * @return
     */
    public ResultBean checkMqttScanSafe(String scanSafeIds);
}
