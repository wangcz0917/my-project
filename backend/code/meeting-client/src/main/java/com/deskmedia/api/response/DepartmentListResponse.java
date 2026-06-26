package com.deskmedia.api.response;

import com.deskmedia.business.user.entity.Department;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class DepartmentListResponse extends BaseResponse{
    private String id;
    private String parentId;
    private String name;


    public static DepartmentListResponse entityTo(Department department){
        DepartmentListResponse response = new DepartmentListResponse();
        response.setId(department.getPkid());
        response.setParentId(department.getParentId());
        response.setName(department.getName());
        return response;
    }

}
