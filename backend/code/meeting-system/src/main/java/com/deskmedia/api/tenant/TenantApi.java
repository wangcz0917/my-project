package com.deskmedia.api.tenant;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.*;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.tenant.service.TenantService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("tenant")
public class TenantApi extends BaseApi {

    @Autowired
    private TenantService tenantService;

    @Value("${upload.root}")
    private String uploadRoot;

    @PostMapping("/editCurrentTenant")
    public ResultBean editCurrentTenant(@RequestBody JSONObject params) {

        String tenantId = params.getString("tenantId");
        if (BaseEntity.invalidPrimaryKey(tenantId)) {
            return error("请输入租户id");
        }

        Tenant tenant = tenantService.getById(tenantId);
        if (tenant == null) {
            return error("未获取到租户信息");
        }


        User contextUser = SystemContextHelper.getContextUser();
        //只有指定人员可以切换租户
        List<String> allowSwitchTenant = Arrays.asList(User.DEFAULT_SUPER_ADMIN_ID, User.DEFAULT_XT_ADMIN_ID, User.DEFAULT_SQ_ADMIN_ID, User.DEFAULT_SJ_ADMIN_ID);
        if (allowSwitchTenant.contains(contextUser.getPkid())) {
            return new ResultBean(tenant);
        } else {
            return error("您没有修改权限");
        }

    }

    /**
     * 租户列表
     *
     * @param params
     */
    @PostMapping("list")
    public ResultBean list(@RequestBody JSONObject params) {

        String tenantName = params.getString("tenantName");
        Map<String, Object> sqlCondition = new HashMap<>();
        sqlCondition.put("tenantName", tenantName);
        List<Tenant> tenantNodeList = tenantService.findList(sqlCondition);
        return new ResultBean(tenantNodeList);
    }

    /**
     * 租户列表
     *
     * @param params
     */
    @Log(title = "获取租户分页列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("page")
    public ResultBean page(@RequestBody JSONObject params) {

        Integer pageNum = params.getIntValue("pageNum");
        Integer pageSize = params.getIntValue("pageSize");
        String tenantName = params.getString("tenantName");

        Map<String, Object> sqlCondition = new HashMap<>();
        sqlCondition.put("tenantName", tenantName);
        IPage<Tenant> tenantNodePage = tenantService.findPage(pageNum, pageSize, sqlCondition);
        return new ResultBean(tenantNodePage);
    }

    /**
     * 添加租户
     *
     * @param params
     */
    @Log(title = "添加租户", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("save")
    public ResultBean save(@RequestBody JSONObject params) {
        String id = params.getString("id");
        String name = params.getString("name");
        if (StrUtil.isBlank(name)) {
            return error("请输入租户名称");
        }

        Tenant validTenantName = tenantService.list(new LambdaQueryWrapperX<Tenant>()
                .eq(Tenant::getName, name)).stream().findAny().orElse(null);
        if (validTenantName != null) {
            //判断租户名称是否已被使用
            if (BaseEntity.invalidPrimaryKey(id)) {
                return error("租户名称已被使用");
            }
        }

        Tenant tenant = new Tenant();

        //修改租户信息
        if (BaseEntity.validPrimaryKey(id)) {
            tenant = tenantService.getById(id);
            //验证要修改的租户是否存在
            if (tenant == null) {
                return error("未获取到租户信息");
            }
        }
        tenant.setName(name);

        tenantService.saveTenant(uploadRoot, tenant);

        return new ResultBean("保存成功");
    }


    /**
     * 删除租户
     *
     * @param params
     */
    @Log(title = "删除租户", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("delete")
    public ResultBean delete(@RequestBody JSONObject params) {

        List<String> tenantIds = Optional.ofNullable(params.getJSONArray("ids")).map(jsonArray -> jsonArray.toJavaList(String.class)).orElseGet(ArrayList::new);

        if (CollUtil.isEmpty(tenantIds)) {
            return error("请选择要删除的租户");
        }

        tenantService.deleteByIds(new HashSet<>(tenantIds));

        return new ResultBean("删除成功");
    }

}
