package com.deskmedia.api.system;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.service.PermissionService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.UUIDUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

import static com.deskmedia.utils.EnumInfoUtils.getEnumValueMap;

/**
 * Created with IntelliJ IDEA.
 * Description: 权限管理
 *
 * @Author:chenjiacheng
 * @Date:2018/9/10 10:15
 */
@RestController
@RequestMapping("/permission")
public class PermissionApi extends BaseApi {

    @Autowired
    private PermissionService permissionService;

    /**
     * Created with IntelliJ IDEA.
     * Description: 权限列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/list")
    public ResultBean list(@RequestBody JSONObject params) {

        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");

        return new ResultBean(permissionService.findPermissionPage(pageNo, pageSize, params));
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 保存权限
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "保存权限", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/save")
    public ResultBean save(@RequestBody Permission permission) {

        if (BaseEntity.invalidPrimaryKey(permission.getPkid())) {

            permission.setExternalKey(UUIDUtils.getUUID());
            permissionService.save(permission);

        } else {
            permissionService.updateById(permission);
        }

        return new ResultBean();
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 权限信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/info")
    public ResultBean info(@RequestBody JSONObject param) {

        Permission permission = permissionService.getById(param.getString("permissionId"));

        return new ResultBean(permission);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除权限
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "删除权限", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/del")
    public ResultBean del(@RequestBody JSONObject param) {

        List<String> permissionIds = Optional.ofNullable(param.getJSONArray("permissionIds")).orElseGet(JSONArray::new).toJavaList(String.class);

        permissionService.delAll(permissionIds);

        return new ResultBean();
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 验证权限标识
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/validationPermissionIdentity")
    public ResultBean validationPermissionIdentity(@RequestBody Permission permission) {

        String permissionId = permission.getPkid();

        permission.setPkid(null);
        Permission meetingInfo = permissionService.getOne(new LambdaQueryWrapperX<Permission>()
                .eq(Permission::getIdentity, permission.getIdentity()));

        JSONObject info = new JSONObject();

        if (meetingInfo == null) {
            info.put("status", 0);
        } else if (permissionId == null) {
            info.put("status", 1);
        } else if (meetingInfo.getPkid().equals(permissionId)) {
            info.put("status", 0);
        } else {
            info.put("status", 1);
        }

        return new ResultBean(info);
    }


}
