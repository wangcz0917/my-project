package com.deskmedia.dto;

import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.Position;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 用户出席信息类
 * @ClassName UserAddendInfo
 * @Description TODO
 * @Author hyl
 * @Date 2021/8/25 13:41
 **/
@Data
@Accessors(chain = true)
public class UserAttendInfoDTO {

    /**
     * 人员id
     */
    private String userId;

    /**
     * 人员姓名
     */
    private String userName;
    /**
     * 人员公司
     */
    private String company;

    /**
     * 部门ID
     */
    private String dptId;
    /**
     * 人员职位
     */
    private String pstName;

    /**
     * 人员出席率
     */
    private Integer attend;

    /**
     * 人员缺席率
     */
    private Integer absent;

    /**attend
     * 人员请假率
     */
    private Integer leave;

    /**attend
     * 人员排序
     */
    private Integer sort;

    /**attend
     * 人员总排序
     */
    private Long userTotalSort;

    /**
     * 部门信息
     */
    private List<Department> departmentList;
    /**
     * 职位信息
     */
    private List<Position> positionList;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getDptId() {
        return dptId;
    }

    public void setDptId(String dptId) {
        this.dptId = dptId;
    }

    public String getPstName() {
        return pstName;
    }

    public void setPstName(String pstName) {
        this.pstName = pstName;
    }

    public Integer getAttend() {
        return attend;
    }

    public void setAttend(Integer attend) {
        this.attend = attend;
    }

    public Integer getAbsent() {
        return absent;
    }

    public void setAbsent(Integer absent) {
        this.absent = absent;
    }

    public Integer getLeave() {
        return leave;
    }

    public void setLeave(Integer leave) {
        this.leave = leave;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Long getUserTotalSort() {
        return userTotalSort;
    }

    public void setUserTotalSort(Long userTotalSort) {
        this.userTotalSort = userTotalSort;
    }

    public List<Department> getDepartmentList() {
        return departmentList;
    }

    public void setDepartmentList(List<Department> departmentList) {
        this.departmentList = departmentList;
    }

    public List<Position> getPositionList() {
        return positionList;
    }

    public void setPositionList(List<Position> positionList) {
        this.positionList = positionList;
    }
}
