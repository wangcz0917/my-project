package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.mqtt.entity.IMqttFile;


public interface IMqttFileService extends BaseService<IMqttFile> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取文件全部列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    IPage<IMqttFile> findIMqttFilePage(JSONObject params, Integer pageNo, Integer pageSize);

    void deleteIMqttFiles(String ids);
}
