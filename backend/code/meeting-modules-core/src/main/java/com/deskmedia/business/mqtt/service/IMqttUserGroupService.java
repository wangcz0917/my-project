package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttUserGroup;


public interface IMqttUserGroupService extends BaseService<IMqttUserGroup> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取人员分组列表
     * @Author:yuanlingxiang
     * @Date:2023/4/10 16:04
     */
    IPage<IMqttUserGroup> findIMqttUserGroupPage(JSONObject params, Integer pageNo, Integer pageSize);

    void deleteIMqttUserGroups(String ids);
}
