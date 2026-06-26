package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserListRequest extends BaseRequest{

    /**
     * 搜素条件-匹配用户姓名和昵称
     */
    @RequestField(describe = "搜素条件")
    private String search;

    /**
     * 搜索条件-部门id
     * @author chenjc
     * @date 2024/3/20 10:02
     */
    @RequestField(describe = "部门id")
    private String departmentId;

}
