package com.deskmedia.business.mqtt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.IMqttABSituation;


import java.util.List;

public interface IMqttABSituationService extends BaseService<IMqttABSituation> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取场景列表
     * @Author:yuanlingxiang
     * @Date:2023/4/10 16:04
     */
    IPage<IMqttABSituation> findIMqttABSituationPage(JSONObject params, Integer pageNo, Integer pageSize);

    public List<IMqttABSituation> findByIds(List<String> ids);

    ResultBean addSituation(JSONObject params);

    ResultBean editSituation(JSONObject params);

    void deleteSituation(String ids);

    //根据终端获取所在场景
    public List<IMqttABSituation> findIMqttABSituationByNode(JSONObject params);

    //根据安全扫描获取所在场景
    public List<IMqttABSituation> findIMqttABSituationByScanSafe(JSONObject params);

    /**
     * 获取终端当前生效的场景
     * @param mac
     * @return
     */
    public IMqttABSituation findEffectiveSituationInfo(String mac);

    /**
     * 修正场景状态
     * @param isSendMQ 是否发送通知
     */
    public Integer autoUnEffectiveSituation(boolean isSendMQ);
}
