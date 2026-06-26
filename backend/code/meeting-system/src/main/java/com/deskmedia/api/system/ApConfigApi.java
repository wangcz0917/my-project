package com.deskmedia.api.system;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.room.entity.ApConfig;
import com.deskmedia.business.room.service.ApConfigService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;

import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("apConfig")
public class ApConfigApi extends BaseApi {

    @Autowired
    private ApConfigService apConfigService;

    @ApiOperation(value = "获取基站信息分页数据", notes = "获取基站信息分页数据")
    @PostMapping("/pageList")
    @Log(title = "获取基站列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    public ResultBean pageList(@RequestBody JSONObject params) {
        int pageNum = params.getIntValue("pageNum");
        int pageSize = params.getIntValue("pageSize");
        IPage<ApConfig> apConfigIPage = apConfigService.findApConfigIPage(pageNum, pageSize);
        return new ResultBean(apConfigIPage);
    }

    @ApiOperation(value = "搜索基站", notes = "搜索基站")
    @PostMapping("/searchApConfigInfo")
    @Log(title = "搜索基站", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    public ResultBean searchApConfigInfo() {
        apConfigService.searchApConfigInfo();
        return new ResultBean();
    }

    @ApiOperation(value = "删除基站信息", notes = "删除基站信息")
    @ResponseBody
    @PostMapping(value = "/delApConfigInfo", consumes = "application/json")
    @Log(title = "删除基站信息", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    public ResultBean delApConfigInfo(@RequestBody ArrayList<ApConfig> apConfigs) {
        // 判空
        if (apConfigs == null || apConfigs.size() < 1) {
            return error("请选择需要删除项！");
        }
        // 遍历对象
        for (ApConfig config : apConfigs) {
            // 查询
            ApConfig thisConfig = apConfigService.getById(config.getPkid());
            // 传空判定
            if (thisConfig == null) {
                return error("该项已被删除！");
            }
        }
        // 删除
        apConfigService.delAll(apConfigs);
        return new ResultBean().setMsg("删除成功");
    }

    @PostMapping("/findList")
    public ResultBean findApConfigList() {
        return new ResultBean(apConfigService.list());
    }
}
