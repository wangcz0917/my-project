package com.deskmedia.api.system;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.*;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.enumer.ConfigEncoding;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Description: webSocket配置
 *
 * @description:
 * @author: Mr.Lidx
 * @create: 2018-12-03 14:53
 */
@RestController
@RequestMapping("/webSocket")
public class WebSocketApi extends BaseApi {
    @Autowired
    private WebSocketConfigService webSocketConfigService;

    /**
     * Description 查询全部webSocKet
     *
     * @Author Lidx -> 2018-12-04 12:4
     * @Return webSocketConfigs
     */
    @Log(title = "查看全部webSocKet", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/findList")
    public ResultBean findWebSocketConfigList() {
        List<WebSocketConfig> webSocketConfigs = webSocketConfigService.list();
        // 过滤掉未启用的配置
        webSocketConfigs = webSocketConfigs.stream()
                .filter(webSocketConfig -> webSocketConfig.getIsEnable() != 0)
                .collect(Collectors.toList());
        List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("webSocketConfigs", webSocketConfigs);
        param.put("configEncoding", configEncoding);
        return new ResultBean(param);
    }

    /**
     * Description 根据id查询webSocket
     *
     * @param params
     * @Author Lidx -> 2018/12/3 16:45
     * @Return
     */
    @PostMapping("/list")
    public ResultBean findWebSocketConfig(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        if (BaseEntity.validPrimaryKey(pkid)) {
            WebSocketConfig webSocketConfig = webSocketConfigService.getById(pkid);
            List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("webSocketConfig", webSocketConfig);
            param.put("configEncoding", configEncoding);
            return new ResultBean(param);
        }
        return new ResultBean();
    }

    /**
     * Description 分页查询webSocket
     *
     * @param params
     * @Author Lidx -> 2018/12/3 16:40
     * @Return webSocketConfigIPage
     */
    @PostMapping("/pageList")
    public ResultBean WebSocketConfigList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        IPage<WebSocketConfig> webSocketConfigIPage = webSocketConfigService.queryFuzzyPageListByWhere(params, pageNo, pageSize);
        List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("webSocketConfigIPage", webSocketConfigIPage);
        param.put("configEncoding", configEncoding);
        return new ResultBean(param);
    }

    /**
     * Description 添加WebSocket
     *
     * @param webSocketConfig
     * @Author Lidx -> 2018/12/3 16:40
     * @Return
     * @Mender YangAoDi -> 2019/2/26 11:20
     */
    @Log(title = "保存WebSocket", event = LogEvent.add, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/save")
    public ResultBean saveWebSocketConfig(@RequestBody WebSocketConfig webSocketConfig) {
        Integer isDefault = webSocketConfig.getIsDefault();
        if (isDefault == 1) {
            webSocketConfigService.modifyWebSocketDefaultValue();
        }
        webSocketConfigService.save(webSocketConfig);
        return new ResultBean("添加成功");
    }

    /**
     * Description 修改WebSocket
     *
     * @param webSocketConfig
     * @Author Lidx -> 2018/12/3 17:08
     * @Return
     * @Mender YangAoDi -> 2019/2/26 11:20
     */
    @Log(title = "修改WebSocket", event = LogEvent.edit, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/update")
    public ResultBean updateWebSocketConfig(@RequestBody WebSocketConfig webSocketConfig) {
        Integer isDefault = webSocketConfig.getIsDefault();
        if (isDefault == 1) {
            webSocketConfigService.modifyWebSocketDefaultValue();
        }
        webSocketConfigService.updateById(webSocketConfig);
        return new ResultBean("修改成功");
    }

    /**
     * Description 删除WebSocket
     *
     * @param webSocketConfig
     * @Author Lidx -> 2018/12/3 17:08
     * @Return
     */
    @Log(title = "修改WebSocket", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @ResponseBody
    @PostMapping(value = "/del", consumes = "application/json")
    public ResultBean delWebSocketConfig(@RequestBody ArrayList<WebSocketConfig> webSocketConfig) {
        if (webSocketConfig == null || webSocketConfig.size() < 1) {
            throw new OtherException("请选择需要删除项！");
        }
        for (WebSocketConfig config : webSocketConfig) {
            String thisId = config.getPkid();
            WebSocketConfig thisConfig = this.webSocketConfigService.getById(thisId);
            // 传空判定
            if (thisConfig == null) {
                return error("该项已被删除！");
            }
            if (thisConfig.getIsDefault() != null && thisConfig.getIsDefault() == ConstKit.DEFAULT_TYPE_ONE) {
                return error("默认配置不能删除");
            }
        }
        webSocketConfigService.delAll(webSocketConfig);
        return new ResultBean().setMsg("删除成功");
    }


    @PostMapping(value = "default")
    public ResultBean webSocketDefault() {
        Object webSocketConfig = webSocketConfigService.list(new LambdaQueryWrapperX<WebSocketConfig>()
                .orderByDesc(WebSocketConfig::getIsDefault)).stream().findFirst().orElse(null);
        if (webSocketConfig == null) {
            return error("未获取到websocket配置信息");
        }
        return new ResultBean(webSocketConfig);
    }
}
