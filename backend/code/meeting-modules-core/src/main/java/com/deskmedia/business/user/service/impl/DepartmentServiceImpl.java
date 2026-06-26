package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.mapper.DepartmentMapper;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.UserDepartmentRelService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dingding.DingHelper;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.dingtalk.api.response.OapiV2DepartmentGetResponse;

import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class DepartmentServiceImpl extends BaseServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private DingHelper dingHelper;
    @Autowired
    private LogCenterService logCenterService;

    @Resource
    private UserDepartmentRelService userDepartmentRelService;

    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Override
    public List<Department> getUserDepts(String userID) {
        return departmentMapper.getUserDepts(userID);
    }

    @Override
    public List<Department> getDeptsAndChildByID(String deptID) {
        return departmentMapper.getDeptsByID(deptID);
    }

    @Override
    public List<Department> getDeptList() {
        return departmentMapper.getDeptList();
    }

    @Override
    public List<Department> getDeptListById(String depId) {

        List<Department> departmentList = departmentService.lambdaQuery().eq(Department::getParentId, depId).orderByAsc(Department::getSort).list();
        Set<String> directorIds = departmentList.stream().map(Department::getDirectorId).collect(Collectors.toSet());
        if(CollUtil.isNotEmpty(directorIds)){
            Map<String, User> userMap = userService.getMapByIds(directorIds);
            departmentList.forEach(e -> e.setDirectorUser(userMap.get(e.getDirectorId())));
        }
        return departmentList;
    }

    @Override
    public List<Map<String, Object>> getDeptTree(List<Department> deptList, String parentID) {
        List<Map<String, Object>> treeData = new ArrayList<>();
        List<Department> childList = new ArrayList<>();
        deptList.stream().sorted(Comparator.comparing(Department::getSort, Comparator.nullsLast(Integer::compareTo))).forEach(item -> {
            if (item.getParentId().equals(parentID)) {
                childList.add(item);
            }
        });
        if (childList.size() > 0) {
            childList.forEach(item -> {
                Map<String, Object> mapData = new HashMap<>();
                mapData.put("title", item.getName());
                mapData.put("expand", item.getDepth() < 2);
                mapData.put("id", item.getPkid());
//                mapData.put("children", getDeptTree(deptList, item.getPkid()));
                mapData.put("children", null);
                Integer size = departmentService.getDeptListById(item.getPkid()).size();
                //Integer size = getDeptTree(deptList, item.getPkid()).size();
                mapData.put("isHaveChildren", size > 0);
                mapData.put("total", size);
                treeData.add(mapData);
            });
        }
        return treeData;
    }

    @Override
    public List<Department> findDptson(Department department) {

        return departmentMapper.findDptson(department);
    }

    @Override
    public void deleteByDepartmentList(List<Department> departments) {
        Set<String> deleteIds = departments.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        if (CollUtil.isEmpty(deleteIds)) {
            return;
        }
        super.removeByIds(deleteIds);
    }

    @Override
    public List<String> findDeptChildIdByDeptId(String deptId) {
        return departmentMapper.findDeptChildIdByDeptId(deptId);
    }

    @Override
    public String getDptsByDeptName(String deptName) {
        List<String> depts = new ArrayList<>();
        Department department;
        // 修改查询部门的时候有多个重复的部门则默认第一个部门
        List<Department> select = departmentMapper.selectList(new LambdaQueryWrapperX<Department>()
                .eq(Department::getName, deptName));
        if (select != null && select.size() > 0) {
            department = select.get(0);
        } else {
            department = null;
        }
        if (department != null) {
            // 遍历父id直到为0
            while (department != null) {
                depts.add(department.getPkid());
                department = departmentMapper.selectById(department.getParentId());
            }
            return StringUtils.join(depts.toArray(), ",");
        } else {
            return "";
        }
    }

    @Override
    public void editDepartment(Department department) {


        User contextUser = SystemContextHelper.getContextUser();

        //部门状态置为授权中
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();



        StringBuffer authorizedContentMsg = new StringBuffer();
        Department.AuthorizedContent authorizedContent = new Department.AuthorizedContent();
        Department oldDepartment = super.getById(department.getPkid());

        Map<String, User> directUserMap = userService.getMapByIds(Arrays.asList(department.getDirectorId(), oldDepartment.getDirectorId()));

        if(!oldDepartment.getName().equals(department.getName())){
            authorizedContent.setName(department.getName());
            authorizedContentMsg.append("部门名称由：“"+oldDepartment.getName()+"”修改为：“"+department.getName()+"”；\n");
        }
        if(!oldDepartment.getSort().equals(department.getSort())){
            authorizedContent.setSort(department.getSort());
            authorizedContentMsg.append("部门序号由：“"+oldDepartment.getSort()+"”修改为：“"+department.getSort()+"”；\n");

        }

        String oldDirectUserName = Optional.ofNullable(directUserMap.get(oldDepartment.getDirectorId())).map(User::getNickname).orElse("无");
        String newDirectUserName = Optional.ofNullable(directUserMap.get(department.getDirectorId())).map(User::getNickname).orElse("无");
        if(!oldDirectUserName.equals(newDirectUserName)){
            authorizedContent.setDirectorId(department.getDirectorId());
            authorizedContentMsg.append("部门领导由：“"+oldDirectUserName+"”修改为：“"+newDirectUserName+"”；\n");
        }

        if(systemLevelSwitch){
            //只更新状态
            super.lambdaUpdate().set(Department::getStatus, PositionStatus.authorizing.getValue()).set(Department::getAuthorizedContent, JSONObject.toJSONString(authorizedContent)).eq(BaseEntity::getPkid, department.getPkid()).update();
        }else{
            super.updateById(department);
            //修改人员表中的部门排序
            List<UserDepartmentRel> userDepartmentRelList = userDepartmentRelService.lambdaQuery().eq(UserDepartmentRel::getDepartmentId, department.getPkid()).list();
            userService.resetUserDepartmentSort(userDepartmentRelList.stream().map(UserDepartmentRel::getUserId).collect(Collectors.toList()));
        }

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.DEPARTMENT_MANAGE.getPermission(), "修改部门信息", authorizedContentMsg.toString());
    }

    @Override
    public boolean getDeptIsExistByDeptName(String deptName) {
        return departmentMapper.getDeptIsExistByDeptName(deptName);
    }


    @Override
    public List<String> getChildrenIds(String id) {
//        Example example = new Example(Department.class);
//        example.and().andEqualTo("isDel", SysConst.NO_IS_DEL).andEqualTo("id", id);
        Department department = departmentMapper.selectById(id);
        List<String> ids = Lists.newLinkedList();
        if (department != null) {
            ids.add(id);
            getChildrenIds(id, ids);
        }
        return ids;
    }

    @Override
    public List<Map<String, Object>> selectList() {
//        Example example = new Example(Department.class);
//        example.and().andEqualTo("deleted", SysConst.NO_IS_DEL).andEqualTo("parentId", 0);
        List<Department> list = departmentMapper.selectList(new LambdaQueryWrapperX<Department>().eq(Department::getParentId, 0));
        List<Map<String, Object>> result = new LinkedList<>();
        if (null != list) {
            for (Department dptItem : list) {
                Map<String, Object> dptMap = new HashMap<>();
                dptMap.put("id", dptItem.getPkid());
                dptMap.put("guid", dptItem.getExternalKey());
                dptMap.put("text", dptItem.getName());
                dptMap.put("title", dptItem.getName());
                dptMap.put("expand", true);
                dptMap.put("children", getChildren(dptItem));
                result.add(dptMap);
            }
        }

        return result;
    }

    private List<Map<String, Object>> getChildren(Department parentDpt) {
//        Example example = new Example(Department.class);
//        example.and().andEqualTo("parentId", parentDpt.getPkid()).andEqualTo("deleted", SysConst.NO_IS_DEL);
        List<Department> childrenDpt = departmentMapper.selectList(new LambdaQueryWrapperX<Department>()
                .eq(Department::getParentId, parentDpt.getPkid()));
        List<Map<String, Object>> result = new LinkedList<>();
        for (Department dptItem : childrenDpt) {
            Map<String, Object> dptMap = new HashMap<>();
            dptMap.put("id", dptItem.getPkid());
            dptMap.put("guid", dptItem.getExternalKey());
            dptMap.put("text", dptItem.getName());
            dptMap.put("title", dptItem.getName());
            dptMap.put("expand", true);
            dptMap.put("children", getChildren(dptItem));
            result.add(dptMap);
        }

        return result;
    }

    /**
     * 获取子部门id
     *
     * @param id  父级id
     * @param ids 储存数组
     */
    private void getChildrenIds(String id, List<String> ids) {
//        Example example = new Example(Department.class);
//        example.and().andEqualTo("deleted", SysConst.NO_IS_DEL).andEqualTo("parentId", id);
        List<Department> list = departmentMapper.selectList(new LambdaQueryWrapperX<Department>()
                .eq(Department::getParentId, id));
        list.forEach(item -> {
            ids.add(item.getPkid());
            getChildrenIds(item.getPkid(), ids);
        });
    }


    @Override
    public void clearDepartment() {
        departmentMapper.clearDepartment();
    }


    @Override
    public void dingCallBackAddDeptInfo(String dingDeptId, String accessToken) {
        //判断本地是否有这个部门
//        Department localDepartment = departmentMapper.selectOne(new Department() {{
//            setDingId(Long.valueOf(dingDeptId));
//        }});
        Department localDepartment = departmentMapper.selectOne(new LambdaQueryWrapperX<Department>()
                .eq(Department::getDingId, Long.valueOf(dingDeptId)));
        if (ObjectUtils.isEmpty(localDepartment)) {
            //新增部门
            Department department = new Department();
            //获取钉钉部门详情
            OapiV2DepartmentGetResponse.DeptGetResponse dingDepartment = dingHelper.getDetailDingDeptByDeptId(dingDeptId, accessToken);
            //部门名称
            department.setName(dingDepartment.getName());
            //钉钉部门id
            department.setDingId(Long.valueOf(dingDeptId));
            //父级部门
            Integer parentId = !ObjectUtils.isEmpty(dingDepartment.getParentId()) ? Math.toIntExact(dingDepartment.getParentId()) : 0;
            //通过parentId查到PKId
            Department department1 = departmentMapper.selectOne(new LambdaQueryWrapperX<Department>()
                    .eq(Department::getDingId, parentId));
            //父级部门
            department.setParentId(department1.getPkid());
            department.setDingParentId(Long.valueOf(parentId));
            if (ObjectUtils.isEmpty(department1.getPkid())) {
                department.setParentId(Department.DEPARTMENT_TOP_ID);
                department.setPath("/");
                department.setDepth(1);
            } else {
                Department position1 = super.getById(department1.getPkid());
                if (position1 != null) {
                    department.setPath(position1.getPath() + department1.getPkid() + "/");
                    department.setDepth(position1.getDepth() + 1);
                } else {
                    //没有父id数据，这个部门就是根目录
                    department.setParentId(Department.DEPARTMENT_TOP_ID);
                    department.setDepth(1);
                }
            }
            departmentMapper.insert(department);
        } else {
            throw new OtherException("该部门已存在");
        }
    }

    @Override
    public void dingCallBackUpdateDeptInfo(JSONArray deptIdArrayUpdate, String accessToken) {
        if (!ObjectUtils.isEmpty(deptIdArrayUpdate)) {
            for (Object DingDeptId : deptIdArrayUpdate) {
                String dingDeptId = String.valueOf(DingDeptId);
                Department localDepartment = departmentMapper.selectOne(new LambdaQueryWrapperX<Department>()
                        .eq(Department::getDingId, Long.valueOf(dingDeptId)));
                if (!ObjectUtils.isEmpty(localDepartment)) {
                    //获取钉钉部门详情
                    OapiV2DepartmentGetResponse.DeptGetResponse dingDepartment = dingHelper.getDetailDingDeptByDeptId(dingDeptId, accessToken);
                    //获取钉钉的部门领导id取第一个
                    List<String> deptManagerUseridList = dingDepartment.getDeptManagerUseridList();
                    String dingDirector = "";
                    if (!ObjectUtils.isEmpty(deptManagerUseridList) && deptManagerUseridList.size() > 0) {
                        dingDirector = deptManagerUseridList.get(0);
                    }
                    localDepartment.setDingDirectorId(!"".equals(dingDirector) ? dingDirector : null);
                    Integer parentId = !ObjectUtils.isEmpty(dingDepartment.getParentId()) ? Math.toIntExact(dingDepartment.getParentId()) : 0;
                    //通过parentId查到PKId
                    Department department1 = departmentMapper.selectOne(new LambdaQueryWrapperX<Department>()
                            .eq(Department::getDingId, parentId));
                    //父级部门
                    localDepartment.setParentId(department1.getPkid());
                    //部门名称
                    localDepartment.setName(dingDepartment.getName());
                    localDepartment.setDingId(dingDepartment.getDeptId());
                    localDepartment.setDingParentId(dingDepartment.getParentId());
                    //更新部门信息
                    departmentMapper.updateById(localDepartment);
                } else {
                    throw new OtherException("该部门不存在");
                }
            }
        } else {
            throw new OtherException("该部门不存在");
        }
    }

    @Override
    public void dingCallBackDelDeptInfo(JSONArray deptIdArrayDel, String accessToken) {
        if (!ObjectUtils.isEmpty(deptIdArrayDel)) {
            for (Object DingDeptId : deptIdArrayDel) {

                String dingDeptId = String.valueOf(DingDeptId);
                Department localDepartment = departmentMapper.selectOne(new LambdaQueryWrapperX<Department>()
                        .eq(Department::getDingId, Long.valueOf(dingDeptId)));
                if (!ObjectUtils.isEmpty(localDepartment)) {
                    departmentMapper.deleteById(localDepartment.getPkid());
                    userDepartmentRelService.deleteByDptID(localDepartment.getPkid());
                } else {
                    throw new OtherException("该部门不存在");
                }
            }
        } else {
            throw new OtherException("该部门不存在");
        }
    }

    @Override
    public List<Department> getDeptListByUserId(String userId) {
        return departmentMapper.getDeptListByUserId(userId);
    }

    @Override
    public String saveDepartment(Department department) {
        departmentMapper.insert(department);
        return department.getPkid();
    }

    @Override
    public List<String> getUserLeaderUserIds(String userId) {
        //查找用户属于哪个部门
        List<UserDepartmentRel> userDepartmentRels = userDepartmentRelService.list(new LambdaQueryWrapperX<UserDepartmentRel>().eq(UserDepartmentRel::getUserId, userId));
        List<String> departmentIds = userDepartmentRels.stream().map(UserDepartmentRel::getDepartmentId).collect(Collectors.toList());
        List<String> directorIds = Lists.newArrayList();
        for (String depId : departmentIds) {
            Department department = this.getById(depId);
            directorIds.add(department.getDirectorId());
        }
        return directorIds;
    }

    @Override
    public List<Department> findByIds(List<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return departmentMapper.findByIds(ids);
    }

    @Override
    public List<Department> findByParentIds(List<String> parentIds) {
        if (CollUtil.isEmpty(parentIds)) {
            return new ArrayList<>();
        }
        return departmentMapper.findByParentIds(parentIds);
    }

    @Override
    public List<Department> findByParam(Map<String, Object> params) {
        return departmentMapper.findByParam(params);
    }

    @Override
    public void deleteDepartment(Department department) {

        Department existsDept = departmentService.getById(department.getPkid());
        if (existsDept == null) {
            throw new OtherException("未获取到部门信息");
        }
        Department departmentParam = new Department();
        departmentParam.setPath("/" + department.getPkid());
        List<Department> departmentList = departmentService.findDptson(departmentParam);
        departmentList.add(existsDept);


        List<String> departmentIds = departmentList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        List<UserDepartmentRel> userDepartmentRelList = userDepartmentRelService.lambdaQuery().in(UserDepartmentRel::getDepartmentId, departmentIds).list();
        super.removeByIds(departmentIds);
        userDepartmentRelService.removePhysicalByIds(userDepartmentRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toList()));
        userService.resetUserDepartmentSort(userDepartmentRelList.stream().map(UserDepartmentRel::getUserId).collect(Collectors.toList()));
    }


    public List<String> addDepartmentLog(JSONObject params){
        Department department = JSONObject.parseObject(params.toString(), Department.class);
        List<String> list = new ArrayList<>();
        String title = "新增部门";
        String data = "新增部门"+department.getName();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> delDepartmentLog(JSONObject params){
        Department department = JSONObject.parseObject(params.toString(), Department.class);
        List<String> list = new ArrayList<>();
        String title = "删除部门";
        String data = "删除部门"+this.getById(department.getPkid()).getName();
        list.add(title);
        list.add(data);
        return list;
    }


    @Override
    public void updateAuthorize(Integer status, String authorizedRemark, List<String> ids) {

        User contextUser = SystemContextHelper.getContextUser();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        List<Department> departmentList;
        if(CollUtil.isEmpty(ids)){
            departmentList = super.lambdaQuery().eq(Department::getStatus, PositionStatus.authorizing.getValue()).list();
        }else{
            departmentList = super.listByIds(ids);
        }
        if(CollUtil.isEmpty(departmentList)){
            return;
        }
        List<String> departmentNames = departmentList.stream().map(Department::getName).collect(Collectors.toList());
        String logInfo = MessageFormat.format("授权部门：{0}，授权状态：{1}，授权备注：{2}", CollUtil.join(departmentNames, "、"), DepartmentStatus.getNameByValue(status), authorizedRemark);
        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.DEPARTMENT_MANAGE.getPermission(), "批量授权部门", logInfo);

        Set<String> departmentIds = departmentList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());

        for (Department department : departmentList) {
            department.setAuthorizedRemark(authorizedRemark);
            department.setStatus(status);
            if(DepartmentStatus.normal.getValue().equals(status)){
                Department.AuthorizedContent authorizedContent = JSONObject.parseObject(department.getAuthorizedContent(), Department.AuthorizedContent.class);
                if(!Optional.ofNullable(authorizedContent.getIsCreate()).orElse(Boolean.FALSE)){
                    department.setName(authorizedContent.getName());
                    department.setSort(authorizedContent.getSort());
                    department.setDirectorId(authorizedContent.getDirectorId());
                }
                //第一次授权后置为空
                else{
                    department.setAuthorizedContent(null);
                }

            }
        }
        super.updateBatchById(departmentList);

        if(DepartmentStatus.normal.getValue().equals(status)){
            //修改人员表中的部门排序
            List<UserDepartmentRel> userDepartmentRelList = userDepartmentRelService.lambdaQuery().in(UserDepartmentRel::getDepartmentId, departmentIds).list();
            userService.resetUserDepartmentSort(userDepartmentRelList.stream().map(UserDepartmentRel::getUserId).collect(Collectors.toList()));
        }
    }



}


