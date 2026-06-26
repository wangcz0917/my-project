package com.deskmedia.api.system;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.api.system.convert.SystemConvert;
import com.deskmedia.api.system.vo.RoleAssignRoleMenuReqVO;
import com.deskmedia.api.system.vo.RoleMenuListReqVO;
import com.deskmedia.api.system.vo.RoleMenuSaveReqVO;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.service.*;
import com.deskmedia.dto.MenuDTO;
import com.deskmedia.dto.RoleMenuDTO;
import com.deskmedia.enumer.MenuStatusEnum;
import com.deskmedia.enumer.RoleType;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.enumer.module.ModuleCatagroyEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 角色管理
 *
 * @Author:chenjiacheng
 * @Date:2018/9/10 10:15
 */
@RestController
@RequestMapping("/role")
public class RoleApi extends BaseApi {

    @Autowired
    private RoleService roleService;
    @Autowired
    private ModuleService moduleService;
    @Autowired
    private RoleRoomRelService roleRoomRelService;
    @Resource
    private MenuService menuService;
    @Resource
    private RoleMenuService roleMenuService;

    /**
     * Created with IntelliJ IDEA.
     * Description: 角色列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/list")
    public ResultBean list(@RequestBody Role role) {

        Map map = new HashMap();
        map.put("type", role.getType());

        return new ResultBean(roleService.findRoleListByParams(map));
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 角色类型列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/permissions")
    public ResultBean roleTypes(@RequestBody JSONObject params) {

        JSONArray menuArray = new JSONArray();

        //获取角色拥有的所有权限名
        List<String> permissionIdList = roleService.findRolePermissionIdList(params.getString("roleId"));

        // 模块类型
        Integer moduleType = params.getInteger("moduleType");
        // 判断如果模块类别是业务管理角色类型
        if (RoleType.common.getValue().equals(moduleType)) {
            // 则属于系统管理模块的，公用类型，特殊
            moduleType = RoleType.system.getValue();
        }

        //获取所有模块及模块对应的权限
        List<Module> moduleList = moduleService.findEnableModuleList(moduleType);

        //封装为JSON
        moduleList.forEach(module -> {

            JSONObject menuJson = new JSONObject();

            //模块权限
            JSONArray permissionArray = new JSONArray();
            //角色权限
            JSONArray rolePermissionArray = new JSONArray();

            //获取权限列表
            List<Permission> permissions = module.getPermissions();

            permissions.forEach(permission -> {


                JSONObject permissionJson = new JSONObject();

                permissionJson.put("id", permission.getPkid());
                permissionJson.put("name", permission.getName());
                permissionJson.put("identity", permission.getIdentity());

                permissionArray.add(permissionJson);


                //判断用户是否有这个权限
                if (permissionIdList.contains(permission.getPkid().toString())) {
                    rolePermissionArray.add(permission.getPkid());
                }

            });


            List<String> collect = permissions.stream().map(e -> module.getNo() + "_" + e.getIdentity()).collect(Collectors.toList());

            menuJson.put("name", module.getName());
            menuJson.put("moduleNo", module.getNo());
            menuJson.put("rolePermissionArray", rolePermissionArray);
            menuJson.put("permissionArray", permissionArray);
            menuJson.put("collect", collect);
            menuJson.put("checkAll", permissionArray.size() == rolePermissionArray.size());
            menuArray.add(menuJson);

        });

        return new ResultBean(menuArray);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 修改角色
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "修改角色", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/updataRolePermissio")
    public ResultBean updataRolePermissio(@RequestBody JSONObject params) {

        roleService.updateRolePermission(params);

        return new ResultBean(params);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除角色
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "删除角色", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/del")
    public ResultBean del(@RequestBody JSONObject param) {

        List<String> roleIds = Optional.ofNullable(param.getJSONArray("roleIds")).orElseGet(JSONArray::new).toJavaList(String.class);

        // 判空
        if (CollUtil.isEmpty(roleIds)) {
            return error("请选择需要删除项！");
        }
        // 遍历对象
        for (String obj : roleIds) {
            if (obj == null) {
                continue;
            }
            // 查询s
            Role thisRole = this.roleService.getById(obj);
            // 判断
            if (thisRole != null && thisRole.getIsDefault()) {
                return error("默认角色无法删除");
            }
        }
        roleService.delAll(roleIds);

        return new ResultBean().setMsg("删除成功");
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取前端角色
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2018/11/12 15:38
     */
    @PostMapping("/frontRoleList")
    public ResultBean frontRoleList() {

        Map<String, Object> params = new HashMap<>();

        //获取前端角色
        params.put("type", ConstKit.DEFAULT_TYPE_TWO);

        return new ResultBean(roleService.findRoleListByParams(params));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存角色的会议室
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2018/11/12 15:38
     */
    @PostMapping("/updateRoleRoomRel")
    public ResultBean updateRoleRoomRel(@RequestBody RoleRoomRel roleRoomRel) {
        if (roleRoomRel == null) {
            return error("请选择角色！");
        }
        roleRoomRelService.updateRoleRoomRel(roleRoomRel);
        return success("修改成功");
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取角色的会议室
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2018/11/12 15:38
     */
    @PostMapping("/getRoleRoomRel")
    public ResultBean getRoleRoomRel(@RequestBody RoleRoomRel roleRoomRel) {
        if (roleRoomRel == null) {
            return error("请选择角色！");
        }
        List<RoleRoomRel> list = roleRoomRelService.list(new LambdaQueryWrapperX<RoleRoomRel>()
                .eq(RoleRoomRel::getRoleId, roleRoomRel.getRoleId())
                .eq(RoleRoomRel::getUserId, roleRoomRel.getUserId()));
        return new ResultBean(list);
    }

    @PostMapping("/menu-list")
    public ResultBean menuList(@RequestBody @Valid RoleMenuListReqVO roleMenuListReqVO) {
        MenuDTO menuDTO = SystemConvert.INSTANCE.convertMenuDTO(roleMenuListReqVO);
        List<Menu> menuList = menuService.getMenuList(menuDTO);
        List<Menu> systemMenuList = menuList.stream().filter(menu -> ModuleCatagroyEnum.system_manage.value == menu.getCategory()).collect(Collectors.toList());
        List<Menu> clientMenuList = menuList.stream().filter(menu -> ModuleCatagroyEnum.front_manage.value == menu.getCategory()).collect(Collectors.toList());
        return new ResultBean(SystemConvert.INSTANCE.convertRoleMenuListRespVO(systemMenuList, clientMenuList));
    }

    @PostMapping("/menu-save")
    public ResultBean menuSave(@RequestBody @Valid RoleMenuSaveReqVO roleMenuSaveReqVO) {
        MenuDTO menuDTO = SystemConvert.INSTANCE.convertMenuDTO(roleMenuSaveReqVO);
        menuService.saveMenu(menuDTO);
        return new ResultBean();
    }

    @PostMapping("/menu-info/{id}")
    public ResultBean menuInfo(@PathVariable("id") String id) {
        Menu menu = menuService.getById(id);
        return new ResultBean(SystemConvert.INSTANCE.convertRoleMenuRespVO(menu));
    }

    @PostMapping("/menu-del/{id}")
    public ResultBean menuDel(@PathVariable("id") String id) {
        menuService.removeById(id);
        return new ResultBean();
    }

    @PostMapping("/menu/{id}")
    public ResultBean roleMenu(@PathVariable("id") String id) {
        Set<String> menuIds = roleMenuService.getRoleMenuListByRoleId(Collections.singleton(id));
        // 获取所有菜单项
        MenuDTO menuDTO = new MenuDTO();
        menuDTO.setStatus(MenuStatusEnum.available.getValue());
        List<Menu> menuList = menuService.getMenuList(menuDTO);
        List<Menu> systemMenuList = menuList.stream().filter(menu -> ModuleCatagroyEnum.system_manage.value == menu.getCategory()).collect(Collectors.toList());
        List<Menu> clientMenuList = menuList.stream().filter(menu -> ModuleCatagroyEnum.front_manage.value == menu.getCategory()).collect(Collectors.toList());
        return new ResultBean(SystemConvert.INSTANCE.convertRoleMenuPermissionRespVO(systemMenuList, clientMenuList, menuIds));
    }

    @PostMapping("/assign-role-menu")
    public ResultBean assignRoleMenu(@RequestBody RoleAssignRoleMenuReqVO roleAssignRoleMenuReqVO) {
        RoleMenuDTO roleMenuDTO = SystemConvert.INSTANCE.convertRoleMenuDTO(roleAssignRoleMenuReqVO);
        roleMenuService.assignRoleMenu(roleMenuDTO);
        return new ResultBean();
    }

    @PostMapping("/validata-code/{code}")
    public ResultBean validataCode(@PathVariable("code") String code) {
        // 判断当前code是否存在
        if (StringUtils.isBlank(code)) {
            return error("请输入角色编码");
        }
        List<Role> list = roleService.list(new LambdaQueryWrapperX<Role>().eq(Role::getCode, code));
        if (CollUtil.isNotEmpty(list)) {
            return error("角色编码已存在");
        }
        return new ResultBean();
    }

}
