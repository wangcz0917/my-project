package com.deskmedia.api.user;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.Position;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.DepartmentStatus;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import lombok.experimental.Accessors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dept")
public class DepartmentApi extends BaseApi {
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private UserService userService;

    /**
     * 获取部门列表
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/1 13:51
     */
    @PostMapping("getDepartmentList")
    @Log(title = "查询部门", event = LogEvent.search, module = MenuEnum.USER_MANAGE)
    public ResultBean getDepartmentList(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        try {

            Map map = new HashMap();
            String depId = Optional.ofNullable(params.getString("depId")).orElse(Department.DEPARTMENT_TOP_ID);
            //兼容达梦数据库
            if("0".equals(depId)){
                depId = Department.DEPARTMENT_TOP_ID;
            }
            List<Department> departmentList = departmentService.getDeptListById(depId);
            //获取下级部门列表
            List<String> departmentIds = departmentList.parallelStream().map(Department::getPkid).collect(Collectors.toList());
            Map<String, List<Department>> departmentChildrenMap = departmentService.findByParentIds(departmentIds).parallelStream().collect(Collectors.groupingBy(Department::getParentId));
            departmentList.forEach(d -> d.setChildren(departmentChildrenMap.get(d.getPkid())));


            if (departmentList.size() > 0) {
                map.put("data", getPstTree(departmentList));
                map.put("total",departmentList.size());
                result.setData(map);
            } else {
                map.put("data", null);
                map.put("total",0);
                result.setData(map);
            }

        } catch (Exception e) {
            throw new OtherException("获取部门集合-服务执行出错！", e);
        }

        return result;
    }


    private List<Map<String, Object>> getPstTree(List<Department> deptList) {
        List<Map<String, Object>> treeData = new ArrayList<>();

        deptList.forEach(item -> {

            Map<String, Object> mapData = new HashMap<>();
            User directorUser = Optional.ofNullable(item.getDirectorUser()).orElseGet(User::new);

            mapData.put("id", item.getPkid());
            mapData.put("title", item.getName());
            mapData.put("text", item.getName());
            mapData.put("sort", item.getSort());
            mapData.put("status", item.getStatus());
            mapData.put("authorizedRemark", item.getAuthorizedRemark());
            mapData.put("authorizedContent", item.getAuthorizedContent());
            mapData.put("childTotal", Optional.ofNullable(item.getChildren()).map(List::size).orElse(0));
            mapData.put("directorId", directorUser.getPkid());
            mapData.put("directorName", directorUser.getNickname());


            treeData.add(mapData);
        });

        return treeData;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除部门
     *
     * @param department
     * @return
     * @Author:CHENJH
     */
    @PostMapping("/delDepartment")
    @PreAuthorize("@ss.hasPermission('user:department:list')")
    @Log(title = "删除部门", event = LogEvent.del, module = MenuEnum.DEPARTMENT_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.DepartmentServiceImpl.delDepartmentLog")
    public ResultBean delDepartment(@RequestBody Department department) {
        if (StringUtils.isEmpty(department.getPkid())) {
            throw new OtherException("id不能为空！");
        }
        ResultBean result = new ResultBean();
        try {
            departmentService.deleteDepartment(department);
        } catch (Exception e) {
            throw new OtherException("删除部门执行出错！", e);
        }
        result.setData("成功");

        return result;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 修改部门
     *
     * @param params
     * @return
     * @Author:CHENJH
     */
    @PostMapping("/editDepartment")
    @PreAuthorize("@ss.hasPermission('user:department:list')")
    public ResultBean editDepartment(@RequestBody Department department) {
        if (department == null || BaseEntity.invalidPrimaryKey(department.getPkid())) {
            return error("数据不能为空！");
        }
        try {
            // 更新父节点和排序
            departmentService.editDepartment(department);
        } catch (Exception e) {
            throw new OtherException("修改部门执行出错！", e);
        }

        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 增加部门
     *
     * @param department
     * @return
     * @Author:CHENJH
     */
    @PostMapping("/addDepartment")
    @PreAuthorize("@ss.hasPermission('user:department:list')")
    @Log(title = "增加部门", event = LogEvent.add, module = MenuEnum.DEPARTMENT_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.DepartmentServiceImpl.addDepartmentLog")
    public ResultBean addDepartment(@RequestBody Department department) {

        ResultBean result = new ResultBean();
        try {
            if (StringUtils.isEmpty(department.getParentId())) {
                department.setParentId(Department.DEPARTMENT_TOP_ID);
                department.setPath("/");
                department.setDepth(1);
            } else {
                Department position1 = departmentService.getById(department.getParentId());
                if (position1 != null) {
                    department.setPath(position1.getPath() + department.getParentId() + "/");
                    department.setDepth(position1.getDepth() + 1);
                    department.setDirectorId(department.getDirectorId());
                } else {
                    throw new OtherException("无此id数据！");
                }
            }

            //部门状态置为授权中
            boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
            if(systemLevelSwitch){
                department.setAuthorizedContent(JSONObject.toJSONString(new Department.AuthorizedContent().setIsCreate(true)));
                department.setStatus(DepartmentStatus.authorizing.getValue());
            }else{
                department.setStatus(DepartmentStatus.normal.getValue());
            }
            String id = departmentService.saveDepartment(department);
            result.setData(id);
        } catch (Exception e) {
            throw new OtherException("增加部门执行出错！", e);
        }

        return result;
    }


    /**
     * 修改部门主管
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/6/1 9:45
     */
    @PostMapping("edit/director")
    public ResultBean editDirector(@RequestBody JSONObject params) {

        String departmentId = params.getString("departmentId");
        String userId = params.getString("userId");

        if (departmentId == null) {
            return error("请选择要修改的部门id");
        }

        //获取部门信息
        Department department = departmentService.getById(departmentId);

        //未获取到部门信息
        if (department == null) {
            return error("未获取到部门信息，请刷新后重试");
        }

        try {

            //部门状态置为授权中
            boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
            if(systemLevelSwitch){
                department.setStatus(DepartmentStatus.authorizing.getValue());
            }else{
                department.setStatus(DepartmentStatus.normal.getValue());
            }

            //设置部门主管
            department.setDirectorId(userId);
            departmentService.updateById(department);
            return success("修改部门主管成功");
        } catch (Exception e) {
            return error("修改部门主管失败");
        }

    }


    /**
     * 批量授权职位
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2025-05-14 15:31
     */
    @PostMapping("authorize")
    public ResultBean authorize(@RequestBody JSONObject params) {
        List<String> ids = Optional.ofNullable(params.getJSONArray("ids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        Integer status = params.getInteger("status");
        String authorizedRemark = params.getString("authorizedRemark");
        departmentService.updateAuthorize(status, authorizedRemark, ids);
        return success("操作成功");
    }
}
