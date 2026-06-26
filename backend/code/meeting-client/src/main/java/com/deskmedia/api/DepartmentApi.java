package com.deskmedia.api;


import cn.hutool.core.util.StrUtil;
import com.deskmedia.api.request.DepartmentListRequest;
import com.deskmedia.api.request.UserCardLoginRequest;
import com.deskmedia.api.response.DepartmentListResponse;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * 部门模块
 * @author chenjc
 * @date 2024/3/19 16:26
 */
@RestController
@RequestMapping("department")
public class DepartmentApi extends BaseApi {


    @Autowired
    private DepartmentService departmentService;

    @Log(title = "部门列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list")
    public ResultBean list(@RequestBody DepartmentListRequest request) {

        String parentId = Optional.ofNullable(request.getParentId()).orElse(Department.DEPARTMENT_TOP_ID);
        String search = request.getSearch();

        Map<String, Object> params = new HashMap<>();
        params.put("parentId", parentId);
        params.put("search", search);

        List<Department> departmentList = departmentService.findByParam(params);

        //转为相应结构
        //使用串行流，防止乱序
        List<DepartmentListResponse> responses = departmentList.stream().map(DepartmentListResponse::entityTo).collect(Collectors.toList());
        return ok(responses);
    }
}
