package com.deskmedia.business.user.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.Department;

import java.util.List;
import java.util.Map;

public interface DepartmentService extends BaseService<Department> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据人员ID获取所属部门集合
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/21 17:14
     */
    List<Department> getUserDepts(String userID);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据部门ID获取当前部门与子部门集合
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/25 17:32
     */
    List<Department> getDeptsAndChildByID(String deptID);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取部门集合按层级，排序号排序
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/26 17:30
     */
    List<Department> getDeptList();

    List<Department> getDeptListById(String depId);

    /**
     * 部门集合按层级数据生成
     * @param deptList
     * @param parentID
     * @return
     */
    List<Map<String, Object>> getDeptTree(List<Department> deptList, String parentID);
    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有子部门
     *
     * @param department
     * @return com.deskmedia.core.user.entity.Position
     * @Author:CHENJH
     * @Date:2018/10/19 16:01
     */
    List<Department> findDptson(Department department);

    void deleteByDepartmentList(List<Department> departments);

    /**
     * 得到当前部门编号所有的子部门编号
     *
     * @param deptId
     * @return
     * @Author:huangqiang
     */
    List<String> findDeptChildIdByDeptId(String deptId);

    /**
     * 根据部门名获取子部门到父部门的数组
     *
     * @param deptName
     * @return java.lang.String
     * @author yezhendong
     * @date 2019-04-28
     */
    String getDptsByDeptName(String deptName);

    /**
     * 更新排序
     *
     * @param departments
     * @return void
     * @author yezhendong
     * @date 2019-07-15
     */
    void editDepartment(Department department);

    /**
     * 根据部门名称查询部门是否存在
     *
     * @param deptName
     * @return boolean
     * @author YangAoDi
     * @date 2019/8/8 11:16
     */
    boolean getDeptIsExistByDeptName(String deptName);



    /**
     * 获取所有子部门id
     *
     * @return
     */
    List<String> getChildrenIds(String departmentId);

    List<Map<String, Object>> selectList();

    /**
     * 清空部门表
     */
    void clearDepartment();

    /**
     * 钉钉添加部门信息
     *
     * @param dingDeptId
     * @param accessToken
     */
    void dingCallBackAddDeptInfo(String dingDeptId, String accessToken);

    /**
     * 钉钉修改部门信息
     *
     * @param deptIdArrayUpdate
     * @param accessToken
     */
    void dingCallBackUpdateDeptInfo(JSONArray deptIdArrayUpdate, String accessToken);

    /**
     * 钉钉删除部门信息
     *
     * @param deptIdArrayDel
     * @param accessToken
     */
    void dingCallBackDelDeptInfo(JSONArray deptIdArrayDel, String accessToken);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据人员ID获取所属部门列表并进行排序
     *
     * @param
     * @return
     * @Author:zhouxiong
     * @Date: 2022年6月2日11:02:23
     */
    List<Department> getDeptListByUserId(String userId);

    String saveDepartment(Department department);

    /*
    获取用户领导的ids
     */
    List<String> getUserLeaderUserIds(String userId);

    List<Department> findByIds(List<String> ids);

    List<Department> findByParentIds(List<String> parentIds);


    List<Department> findByParam(Map<String, Object> params);


    void deleteDepartment(Department department);


    public List<String> addDepartmentLog(JSONObject params);

    public List<String> delDepartmentLog(JSONObject params);


    void updateAuthorize(Integer status, String authorizedRemark, List<String> ids);
}
