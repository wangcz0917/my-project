package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class DepartmentListRequest extends BaseRequest{
    @RequestField(describe = "上级id")
    private String parentId;
    @RequestField(describe = "搜索条件")
    private String search;
}
