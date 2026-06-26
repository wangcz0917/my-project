package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttMdmGroup;


public interface IMqttMdmGroupService extends BaseService<IMqttMdmGroup> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取MDM分组列表
     * @Author:yuanlingxiang
     * @Date:2023/4/17 16:04
     */
    IPage<IMqttMdmGroup> findIMqttMdmGroupPage(JSONObject params, Integer pageNo, Integer pageSize);

    void deleteIMqttMdmGroups(String ids);
}
