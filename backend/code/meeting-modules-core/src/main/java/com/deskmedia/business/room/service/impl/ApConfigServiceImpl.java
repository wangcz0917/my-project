package com.deskmedia.business.room.service.impl;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.ApConfig;
import com.deskmedia.business.room.mapper.ApConfigMapper;
import com.deskmedia.business.room.service.ApConfigService;
import com.deskmedia.enumer.config.SystemParamConfig;


import groovy.util.logging.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ApConfigServiceImpl extends BaseServiceImpl<ApConfigMapper, ApConfig> implements ApConfigService {

    private static final Logger logger = LoggerFactory.getLogger(ApConfigServiceImpl.class);

    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Autowired
    private ApConfigMapper apConfigMapper;

    @Override
    public IPage<ApConfig> findApConfigIPage(Integer pageNum, Integer pageSize) {
        IPage<ApConfig> page = new Page<>(pageNum, pageSize);
        return this.page(page);
    }

    @Override
    public void searchApConfigInfo() {
        // 获取基站服务器IP
        String apServerIp = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.WIFI_EINK_SERVICE_IP);

        logger.info("获取基站服务器IP为：" + apServerIp);
        // 调用第三方接口搜索基站
        String result = HttpRequest.get(apServerIp + ConstKit.WiFi_EInk_BaseStation_Interface).execute().body();
        logger.info("获取到的基站数据：" + result);
        List<ApConfig> apConfigs = JSONArray.parseArray(JSONObject.parse(result).toString(), ApConfig.class);
        for (ApConfig item : apConfigs) {
            // 判断ip地址数据不为空
            if (StringUtils.isNotEmpty(item.getRouterIp())) {
                // 设置本地tomcat服务ip地址
                item.setRouterIp(apServerIp);
                // 设置ip地址请求前缀
//                item.setRouterIp("http://".concat(item.getRouterIp()));
            }

            // 根据routerId查询当前基站有没有获取过
            ApConfig apConfig = apConfigMapper.findApConfigInfoByRouterId(item.getRouterId());
            // 如果没有，则新增基站信息.否则做修改操作
            if (apConfig == null) {
                this.save(item);
            } else {
                item.setPkid(apConfig.getPkid());
                this.updateById(item);
            }
        }
    }

    @Override
    public void delAll(ArrayList<ApConfig> apConfigs) {
        if (CollectionUtils.isEmpty(apConfigs)) {
            return;
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("list", apConfigs);
        apConfigMapper.delAll(param);
    }

    @Override
    public List<ApConfig> findApConfigByRoomId(String roomId) {
        return apConfigMapper.findApConfigByRoomId(roomId);
    }
}
