package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.IMqttApp;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IMqttAppService extends BaseService<IMqttApp> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取应用全部列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    IPage<IMqttApp> findIMqttAppPage(JSONObject params, Integer pageNo, Integer pageSize);

    ResultBean saveOrUpdateIMqttApp(IMqttApp imqttApp, MultipartFile file, String uploadRoot, String appFile);

    void deleteIMqttApps(String ids,String uploadRoot);

    Integer updateTypeByIds(List<String> ids, Integer aType);

    public List<IMqttApp> findByIds(List<String> ids);
}
