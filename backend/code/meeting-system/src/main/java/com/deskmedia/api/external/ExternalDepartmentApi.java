package com.deskmedia.api.external;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.UserDepartmentRel;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.UserDepartmentRelService;
import com.deskmedia.exception.OtherException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description:  部门对接接口
 *
 * @Author:zhouxiong
 * @Date:2022年6月16日16:47:36
 */
@Slf4j
@RestController
@RequestMapping("/external/departmenet")
public class ExternalDepartmentApi extends BaseApi {

    private static Logger logger = LoggerFactory.getLogger(ExternalDepartmentApi.class);

    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private UserDepartmentRelService userDepartmentRelService;

    /**
     * 保存部门
     * @return 
     * @author zhouxiong
     * @date 2022/6/27
     */
    @PostMapping("/save")
    public ResultBean save(@RequestBody JSONObject params) {
        logger.info("OA创建部门接口传入参数："+params);
        //部门的接入id
        String deptGuid = params.getString("deptGuid");
        //部门名称
        String deptNmae = params.getString("deptName");
        //父部门id
        String parentDeptGuId = params.getString("parentDeptGuId");
        //部门序号
        Integer sort = params.getInteger("sort");

        if (StringUtils.isEmpty(deptGuid)){
            return error("部门id不能为空");
        }

        if (StringUtils.isEmpty(deptNmae)){
            return error("部门名称不能为空");
        }

        if (sort > Department.DEFAULT_DEPARTMENT_SORT){
            return error("部门最大序号为9999");
        }

        Department department = departmentService.getOne(new LambdaQueryWrapperX<Department>().eq(Department::getExternalKey, deptGuid));

        if (department!=null){
            return error("已存在当前对接部门id的部门");
        }

        if (org.springframework.util.StringUtils.isEmpty(parentDeptGuId)) {
            department = new Department();
            department.setParentId(Department.DEPARTMENT_TOP_ID);
            department.setParentExternalKey(Department.DEPARTMENT_TOP_ID);
            department.setPath("/");
            department.setName(deptNmae);
            department.setSort(sort);
            department.setExternalKey(deptGuid);
        }else {

            //获取父部门信息
            Department parDepartment = departmentService.getOne(new LambdaQueryWrapperX<Department>().eq(Department::getExternalKey, parentDeptGuId));

            if (parDepartment != null) {
                department = new Department();
                department.setName(deptNmae);
                department.setSort(sort);
                department.setExternalKey(deptGuid);
                department.setParentExternalKey(parentDeptGuId);
                department.setParentId(parDepartment.getPkid());
                department.setPath(parDepartment.getPath() + department.getParentId() + "/");
            } else {
                return error("未查询到父部门数据！");
            }
        }
        departmentService.save(department);

        return new ResultBean(department.getExternalKey()).setMsg("部门保存成功");
    }
    /**
     * 修改部门
     * @return
     * @author zhouxiong
     * @date 2022年8月17日18:01:38
     */
    @PostMapping("/update")
    public ResultBean update(@RequestBody JSONObject params) {
        logger.info("OA修改部门接口传入参数："+params);
        //部门的接入id
        String deptGuid = params.getString("deptGuid");
        //部门名称
        String deptName = params.getString("deptName");
        //部门序号
        Integer sort = params.getInteger("sort");

        if (StringUtils.isEmpty(deptGuid)){
            return error("部门id不能为空");
        }

        if (StringUtils.isEmpty(deptName)){
            return error("部门名称不能为空");
        }

        if (sort > Department.DEFAULT_DEPARTMENT_SORT){
            return error("部门最大序号为9999");
        }

        Department department = departmentService.getOne(new LambdaQueryWrapperX<Department>().eq(Department::getExternalKey, deptGuid));

        if (department==null){
            return error("未查询到部门信息！");
        }

        department.setName(deptName);
        department.setSort(sort);

        departmentService.updateById(department);
        return new ResultBean(deptGuid).setMsg("部门修改成功");
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取部门列表
     * @Author:zhouxiong
     * @Date:2022年6月27日16:43:54
     */
    @PostMapping("/list")
    public ResultBean list(@RequestBody JSONObject params) {
        logger.info("调用OA查找部门列表信息接口");
        String parentDeptGuId = Optional.ofNullable(params.getString("parentDeptGuId")).orElse(Department.DEPARTMENT_TOP_ID);

        List<Department> departmentList = departmentService.lambdaQuery().eq(Department::getParentExternalKey, parentDeptGuId).orderByAsc(Department::getSort).list();

        List<JSONObject> departmentJsonList = departmentList.stream().map(e -> {
            JSONObject departmentJson = new JSONObject();
            departmentJson.put("externalKey", e.getExternalKey());
            departmentJson.put("parentExternalKey", e.getParentExternalKey());
            departmentJson.put("name", e.getName());
            departmentJson.put("sort", e.getSort());
            return departmentJson;
        }).collect(Collectors.toList());
        return new ResultBean(departmentJsonList);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除部门
     * @Author:zhouxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/delete")
    public ResultBean deleteMeetingTopicByID(@RequestBody JSONObject params) {
        logger.info("OA删除部门接口传入参数："+params);
        String deptGuid = params.getString("deptGuid");
        if (StringUtils.isEmpty(deptGuid)) {
            return error("部门id不能为空！");
        }
        ResultBean result = new ResultBean();
        try {
            Department department = departmentService.getOne(new LambdaQueryWrapperX<Department>().eq(Department::getExternalKey, deptGuid));
            if (department == null) {
                return error("未查询到对应部门信息！");
            }
            Department department1 = new Department();
            department1.setPath("/" + department.getPkid());
            List<Department> departmentList = departmentService.findDptson(department1);
            if (departmentList.size() > 0) {
                return error("该部门下有子部门，请先删除子部门");
            } else {
                departmentService.deleteDepartment(department);
            }
        } catch (Exception e) {
            throw new OtherException("删除部门执行出错！", e);
        }
        result.setData(deptGuid);
        result.setMsg("删除成功");
        return result;
    }


}

