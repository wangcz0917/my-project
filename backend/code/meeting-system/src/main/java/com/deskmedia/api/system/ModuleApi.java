package com.deskmedia.api.system;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.Module;
import com.deskmedia.business.user.service.ModuleService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.UUIDUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Created with IntelliJ IDEA.
 * Description: 模块管理
 *
 * @Author:chenjiacheng
 * @Date:2018/9/10 10:15
 */
@RestController
@RequestMapping("/module")
public class ModuleApi extends BaseApi {

    @Autowired
    private ModuleService moduleService;


    /**
     * Created with IntelliJ IDEA.
     * Description: 模块列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/all")
    public ResultBean all() {

        List<Module> moduleList = moduleService.findEnableModuleList(null);

        return new ResultBean(moduleList);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 模块列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/list")
    public ResultBean list(@RequestBody JSONObject params) {

        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");

        IPage<Module> moduleIPage = moduleService.findModulePage(pageNo, pageSize, params);

        return new ResultBean(moduleIPage);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 模块列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "保存模块", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/save")
    public ResultBean save(@RequestBody Module module) {

        Date cuuDate = new Date();

        if (BaseEntity.invalidPrimaryKey(module.getPkid())) {

            //获取模块管理最大排序号
            Integer moduleMaxSort = moduleService.findModuleMaxSort();

            module.setExternalKey(UUIDUtils.getUUID());
            module.setSort(moduleMaxSort);
            moduleService.save(module);

        } else {
            moduleService.updateById(module);
        }

        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 模块信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/info")
    public ResultBean info(@RequestBody JSONObject param) {

        Module module = moduleService.getById(param.getString("moduleId"));

        return new ResultBean(module);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除模块
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "删除模块", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/del")
    public ResultBean del(@RequestBody JSONObject param) {

        List<String> moduleIds =  Optional.ofNullable(param.getJSONArray("moduleIds")).orElseGet(JSONArray::new).toJavaList(String.class);
        moduleService.delAll(moduleIds);

        return new ResultBean();
    }

}
