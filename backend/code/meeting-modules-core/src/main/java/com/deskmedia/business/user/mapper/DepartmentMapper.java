package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.Department;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据人员ID获取所属部门集合
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/21 17:14
     */
    public List<Department> getUserDepts(@Param("userId") String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据部门ID获取当前部门与子部门集合
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/25 17:32
     */
    public List<Department> getDeptsByID(@Param("deptId") String deptId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取部门集合按层级，排序号排序
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/26 17:30
     */
    public List<Department> getDeptList();


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取部门子集
     *
     * @param department
     * @return com.deskmedia.core.user.entity.Department
     * @Author:chenjh
     * @Date:2018/10/19 16:01
     */
    public List<Department> findDptson(Department department);

    /**
     * 得到当前部门编号所有的子部门编号
     * @param deptId
     * @Author:huangqiang
     * @return
     */
    List<String> findDeptChildIdByDeptId(String deptId);

    /**
     * 根据部门名称查询部门是否存在
     * @param deptName
     * @return boolean
     * @author YangAoDi
     * @date 2019/8/8 11:16
     */
    boolean getDeptIsExistByDeptName(String deptName);

    //清空部门表
    void clearDepartment();

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据人员ID获取所属部门集合
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/21 17:14
     */
    public List<Department> getDeptListByUserId(@Param("userId") String userId);

    List<Department> findByIds(@Param("ids") List<String> ids);
    List<Department> findByParentIds(@Param("parentIds") List<String> parentIds);

    List<Department> findByParam(@Param("params") Map<String, Object> params);

}
