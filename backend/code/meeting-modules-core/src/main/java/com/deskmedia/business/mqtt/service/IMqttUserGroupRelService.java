package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttUserGroupRel;


import java.util.List;

public interface IMqttUserGroupRelService extends BaseService<IMqttUserGroupRel> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取人员分组关联列表
     * @Author:yuanlingxiang
     * @Date:2023/4/10 16:04
     */
    IPage<IMqttUserGroupRel> findIMqttUserGroupRelPage(JSONObject params, Integer pageNo, Integer pageSize);

    List<IMqttUserGroupRel> findRelByGroupAndNodes(List<String> groupIds,List<String> nodeIds);

    void saveRelByGroupAndNodes(String groupId,String nodeIds);

    /**
     * 批量删除终端时，删除分组记录
     * @param nodeIds
     */
    public void deleteUserGroupRelList(List<String> nodeIds);
}
