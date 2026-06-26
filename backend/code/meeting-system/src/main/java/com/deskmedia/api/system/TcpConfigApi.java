package com.deskmedia.api.system;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.enumer.ConfigEncoding;
import com.deskmedia.enumer.ConfigUse;
import com.deskmedia.business.system.service.TcpConfigService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.iotKeyBoard.InitializeIotKeyBoard;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;

import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * Description: TcpConfig配置
 *
 * @description:
 * @author: Mr.Lidx
 * @create: 2018-12-03 14:53
 */
@RestController
@RequestMapping("/tcpConfig")
public class TcpConfigApi extends BaseApi {
    @Autowired
    private TcpConfigService tcpConfigService;
    @Autowired
    private InitializeIotKeyBoard initializeIotKeyBoard;

    // 创建单个执行线程
    private static final ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(1, new BasicThreadFactory.Builder().namingPattern("ping-tot-keyBoard-%d").daemon(Boolean.TRUE).build());

    /**
     * Description 分页查询Tcp
     *
     * @param params
     * @Author Lidx -> 2018/12/3 16:40
     * @Return TcpConfigIPage
     */
    @PostMapping("/pageList")
    public ResultBean TcpConfigList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        IPage<TcpConfig> tcpConfigIPage = tcpConfigService.queryFuzzyPageListByWhere(params, pageNo, pageSize);
        List<TcpConfig> tcpConfigs = tcpConfigIPage.getRecords();
        tcpConfigs = tcpConfigs.stream()
                .filter(tcpConfig -> tcpConfig.getUses() == null || !ConfigUse.table_service.getValue().equals(tcpConfig.getUses()))
                .collect(Collectors.toList());
        tcpConfigIPage.setRecords(tcpConfigs);
        List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
        List<Map<String, Object>> configUse = ConfigUse.getAll();
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("tcpConfigIPage", tcpConfigIPage);
        param.put("configEncoding", configEncoding);
        param.put("configUse", configUse);
        return new ResultBean(param);
    }

    /**
     * Description 删除Tcp
     *
     * @param tcpConfig
     * @Author Lidx -> 2018/12/3 17:08
     * @Return
     */
    @Log(title = "删除Tcp", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @ResponseBody
    @PostMapping(value = "/del", consumes = "application/json")
    public ResultBean delTcpConfig(@RequestBody ArrayList<TcpConfig> tcpConfig) {
        // 判空
        if (CollUtil.isEmpty(tcpConfig)) {
            return error("请选择需要删除项！");
        }
        // 循环判断 默认配置不可删除
        for (TcpConfig config : tcpConfig) {
            // 查询
            TcpConfig thisConfig = this.tcpConfigService.getById(config.getPkid());
            // 传空判定
            if (thisConfig == null) {
                return error("该项已被删除！");
            }
            // 判断
            if (ConstKit.DEFAULT_TYPE_ONE == thisConfig.getIsDefault()) {
                return error("默认配置无法删除");
            }
            // 判断删除的类型是否是iot按键板类型
            if (ConfigUse.iotKeyboard.getValue().equals(thisConfig.getUses())) {
                // 是则停止监听线程
                initializeIotKeyBoard.interruptThread(ConstKit.IOT_KEY_BOARD.concat(thisConfig.getPkid()));
            }
        }
        // 删除
        tcpConfigService.delAll(tcpConfig);
        return success("删除成功");
    }

    /**
     * Description 根据id查询Tcp
     *
     * @param params
     * @Author Lidx -> 2018/12/3 16:45
     * @Return
     */
    @PostMapping("/list")
    public ResultBean findTcpConfig(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        TcpConfig tcpConfig = tcpConfigService.getById(pkid);
        List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
        List<Map<String, Object>> configUse = ConfigUse.getAll();
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("tcpConfig", tcpConfig);
        param.put("configEncoding", configEncoding);
        param.put("configUse", configUse);
        return new ResultBean(param);
    }

    /**
     * Description 查询全部Tcp
     *
     * @Author Lidx -> 2018-12-04 12:4
     * @Return tcpConfigs
     */
    @PostMapping("/findList")
    public ResultBean findTcpConfigList() {
        List<TcpConfig> tcpConfigs = tcpConfigService.list();
        // 过滤掉未启用的配置和桌牌配置
        tcpConfigs = tcpConfigs.stream()
                .filter(tcpConfig -> tcpConfig.getIsEnable() != 0 && !ConfigUse.table_service.getValue().equals(tcpConfig.getUses()))
                .collect(Collectors.toList());
        List<Map<String, Object>> configEncoding = ConfigEncoding.queryAll();
        List<Map<String, Object>> configUse = ConfigUse.getAll();
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("tcpConfigs", tcpConfigs);
        param.put("configEncoding", configEncoding);
        param.put("configUse", configUse);
        return new ResultBean(param);
    }

    /**
     * 获取桌牌
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/11/6
     */
    @PostMapping("/findTablePlateList")
    public ResultBean findTablePlateList() {
        List<TcpConfig> tcpConfigs = tcpConfigService.list();
        // 过滤掉未启用的配置和桌牌配置
        tcpConfigs = tcpConfigs.stream()
                .filter(tcpConfig -> tcpConfig.getIsEnable() != 0 && ConfigUse.table_service.getValue().equals(tcpConfig.getUses()))
                .collect(Collectors.toList());
        return new ResultBean(tcpConfigs);
    }

    /**
     * Description 添加Tcp
     *
     * @param tcpConfig
     * @Author Lidx -> 2018/12/3 16:40
     * @Return
     * @Mender YangAoDi -> 2019/2/26 11:30
     */
    @Log(title = "保存Tcp", event = LogEvent.add, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/save")
    public ResultBean saveTcpConfig(@RequestBody TcpConfig tcpConfig) {
        // 为空设置默认
        if (ConfigUse.table_service.getValue().equals(tcpConfig.getUses()) && tcpConfig.getPort() == null) {
            tcpConfig.setPort(ConstKit.TABLE_PLATE_PORT);
        }
        Integer isDefault = tcpConfig.getIsDefault();
        if (isDefault == 1) {
            tcpConfigService.modifyTcpDefaultValue();
        }
        tcpConfigService.save(tcpConfig);
        return new ResultBean("添加成功");
    }

    /**
     * Description 修改Tcp
     *
     * @param tcpConfig
     * @Author Lidx -> 2018/12/3 17:08
     * @Return
     * @Mender YangAoDi -> 2019/2/26 11:30
     */
    @Log(title = "修改Tcp", event = LogEvent.add, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/update")
    public ResultBean updateTcpConfig(@RequestBody TcpConfig tcpConfig) {
        // 为空设置默认
        if (ConfigUse.table_service.getValue().equals(tcpConfig.getUses()) && tcpConfig.getPort() == null) {
            tcpConfig.setPort(ConstKit.TABLE_PLATE_PORT);
        }
        Integer isDefault = tcpConfig.getIsDefault();
        if (isDefault == 1) {
            tcpConfigService.modifyTcpDefaultValue();
        }
        tcpConfigService.updateById(tcpConfig);

        // 判断是否是iot按键板类型配置
        if (ConfigUse.iotKeyboard.getValue().equals(tcpConfig.getUses())) {

            // 异步线程执行中断与重新执行监听操作业务
            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    // 是则先中断之前的线程
                    initializeIotKeyBoard.interruptThread(ConstKit.IOT_KEY_BOARD.concat(tcpConfig.getPkid()));
                    // 停止之后先判断是否启用
                    if (ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(tcpConfig.getIsEnable())) {
                        // 是则重新执行监听线程
                        initializeIotKeyBoard.executionThread(tcpConfig);
                    }
                }
            };
            // 提交执行线程
            scheduledExecutorService.submit(runnable);
        }
        return new ResultBean("修改成功");
    }

    /**
     * Description 分页查询桌牌配置
     *
     * @param params
     * @Author Lidx -> 2018/12/3 16:40
     * @Return TcpConfigIPage
     */
    @PostMapping("/tablePlateList")
    public ResultBean tablePlateList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        // 只查询桌牌
        params.put("tUse", ConfigUse.table_service.getValue());
        IPage<TcpConfig> tablePlateIPage = tcpConfigService.queryFuzzyPageListByWhere(params, pageNo, pageSize);
        return new ResultBean(tablePlateIPage);
    }
}
