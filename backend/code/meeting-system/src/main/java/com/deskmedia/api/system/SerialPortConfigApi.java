package com.deskmedia.api.system;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.system.entity.SerialPortConfig;
import com.deskmedia.enumer.ConfigEncoding;
import com.deskmedia.enumer.ConfigUse;
import com.deskmedia.business.system.service.SerialPortConfigService;
import com.deskmedia.enumer.module.MenuEnum;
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
 * Description: 串口配置
 * @description:
 * @author: Mr.Lidx
 * @create: 2018-12-04 9:20
 */
@RestController
@RequestMapping("/serialPort")
public class SerialPortConfigApi extends BaseApi {
    @Autowired
    private SerialPortConfigService serialPortConfigService;

    /**
     * Description 查询全部串口
     * @Author Lidx -> 2018-12-04 11:57
     * @Return serialPortConfigs
     */
    @Log(title = "查看全部串口", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/findList")
    public ResultBean findSerialPortConfigList() {
        List<SerialPortConfig> serialPortConfigs = serialPortConfigService.list();
        // 过滤掉未启用的配置
        serialPortConfigs = serialPortConfigs.stream()
                .filter(serialPortConfig -> serialPortConfig.getIsEnable() != 0)
                .collect(Collectors.toList());
        List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
        List<Map<String, Object>> configUse = ConfigUse.getAll();
        Map<String,Object> param = new HashMap<String,Object>();
        param.put("serialPortConfigs",serialPortConfigs);
        param.put("configEncoding",configEncoding);
        param.put("configUse",configUse);
        return new ResultBean(param);
    }

    /**
     * Description 根据id查询串口
     * @Author Lidx -> 2018-12-04 9:21
     * @param params
     * @Return
     */
    @PostMapping("/list")
    public ResultBean findSerialPortConfig(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        SerialPortConfig serialPortConfig = serialPortConfigService.getById(pkid);
        List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
        List<Map<String, Object>> configUse = ConfigUse.getAll();
        Map<String,Object> param = new HashMap<String,Object>();
        param.put("serialPortConfig",serialPortConfig);
        param.put("configEncoding",configEncoding);
        param.put("configUse",configUse);
        return new ResultBean(param);
    }

    /**
     * Description 分页查询串口
     * @Author Lidx -> 2018/12/4 9:22
     * @param params
     * @Return 串口ConfigIPage
     */
    @PostMapping("/pageList")
    public ResultBean serialPortConfigList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        IPage<SerialPortConfig> serialPortConfigIPage = serialPortConfigService.queryFuzzyPageListByWhere(params, pageNo, pageSize);
        List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
        List<Map<String, Object>> configUse = ConfigUse.getAll();
        Map<String,Object> param = new HashMap<String,Object>();
        param.put("serialPortConfigIPage",serialPortConfigIPage);
        param.put("configEncoding",configEncoding);
        param.put("configUse",configUse);
        return new ResultBean(param);
    }

    /**
     * Description 添加串口
     * @Author Lidx -> 2018/12/4 9:24
     * @param serialPortConfig
     * @Return
     * @Mender YangAoDi -> 2019/2/26 11:50
     */
    @Log(title = "保存串口", event = LogEvent.add, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/save")
    public ResultBean saveSerialPortConfig(@RequestBody SerialPortConfig serialPortConfig) {
        Integer isDefault = serialPortConfig.getIsDefault();
        if (isDefault==1){
            serialPortConfigService.modifySerialPortDefaultValue();
        }
        serialPortConfigService.save(serialPortConfig);
        return new ResultBean("添加成功");
    }

    /**
     * Description 修改串口
     * @Author Lidx -> 2018/12/4 9:26
     * @param serialPortConfig
     * @Return
     * @Mender YangAoDi -> 2019/2/26 11:50
     */
    @Log(title = "修改串口", event = LogEvent.edit, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/update")
    public ResultBean updateSerialPortConfig(@RequestBody SerialPortConfig serialPortConfig) {
        Integer isDefault = serialPortConfig.getIsDefault();
        if (isDefault==1){
            serialPortConfigService.modifySerialPortDefaultValue();
        }
        serialPortConfigService.updateById(serialPortConfig);
        return new ResultBean("修改成功");
    }

    /**
     * Description 删除串口
     * @Author Lidx -> 2018/12/4 9:27
     * @param serialPortConfig
     * @Return
     */
    @Log(title = "删除串口", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @ResponseBody
    @PostMapping(value="/del",consumes = "application/json")
    public ResultBean delSerialPortConfig(@RequestBody ArrayList<SerialPortConfig> serialPortConfig) {
        // 判空
        if (serialPortConfig == null || serialPortConfig.size() < 1 ) {
            return error("请选择需要删除项！");
        }
        // 遍历对象
        for (SerialPortConfig config :serialPortConfig){
            // 查询
            SerialPortConfig thisConfig = this.serialPortConfigService.getById(config.getPkid());
            // 传空判定
            if ( thisConfig == null ) {
                return error("该项已被删除！");
            }
            // 判断
            if (ConstKit.DEFAULT_TYPE_ONE == thisConfig.getIsDefault()) {
                return error("默认项无法删除");
            }
        }
        // 删除
        serialPortConfigService.delAll(serialPortConfig);
        return new ResultBean().setMsg("删除成功");
    }
}
