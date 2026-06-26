package com.deskmedia.api.user;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import cn.hutool.poi.excel.StyleSet;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.api.meeting.convert.MeetingConvert;
import com.deskmedia.api.meeting.vo.AppointSelectorUsersReqVO;
import com.deskmedia.base.*;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.tenant.service.TenantService;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.service.*;
import com.deskmedia.dto.SelectorUsersDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.dto.UserDataClassDTO;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.business.notice.entity.NoticeSendee;
import com.deskmedia.business.notice.service.NoticeSendeeService;
import com.deskmedia.business.notice.service.NoticeService;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.business.shout.entity.ShoutSever;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.*;


import org.apache.poi.ss.usermodel.CellStyle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description: 用户相关结接口
 *
 * @Author:chenjiacheng
 * @Date:2018/8/24 13:14
 */
@RestController
@RequestMapping("/user")
public class UserApi extends BaseApi {

    @Autowired
    private UserService userService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private NoticeService noticeService;
    @Autowired
    private NoticeSendeeService noticeSendeeService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private UserPositionRelService userPositionRelService;
    @Autowired
    private UserDepartmentRelService userDepartmentRelService;
    @Autowired
    private ModuleService moduleService;
    @Autowired
    private RolePermissRelService rolePermissRelService;
    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private UserFaceDiscernService userFaceDiscernService;
    @Autowired
    private UserDetailService userDetailService;
    @Autowired
    private TenantService tenantService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Autowired
    private LogCenterService logCenterService;

    @Value("${upload.root}")
    private String rootPath;

    @Value("${upload.url}")
    private String uploadUrl;


    @PostMapping("list")
    public ResultBean list(@RequestBody JSONObject params) {
        List<String> userIds = Optional.ofNullable(params.getJSONArray("userIds")).map(arr -> arr.toJavaList(String.class)).orElse(null);

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("userIds", userIds);

        //查询并转为响应结构
        List<User> userList = userService.findListByParams(queryParams);
        Map<Integer, String> userLevelConfigMap = paramConfigSystemService.findUserLevelConfigMap();
        List<JSONObject> userJsonList = userList.stream().map(user -> {
            JSONObject userJson = new JSONObject();
            userJson.put("id", user.getPkid());
            userJson.put("nickName", user.getNickname());
            userJson.put("encryptLevel", user.getEncryptLevel());
            userJson.put("encryptLevelText", userLevelConfigMap.get(user.getEncryptLevel()));
            return userJson;
        }).collect(Collectors.toList());

        return new ResultBean(userJsonList);
    }

    @PostMapping("/info")
    public ResultBean info() {

        User user = currSysUser();
        String deptName = "";
        List<Department> deptList = departmentService.getUserDepts(user.getPkid());
        if (deptList.size() > 0) {
            for (Department item : deptList) {
                deptName += item.getName() + ",";
            }
        }
        if (!StringUtils.isEmpty(deptName)) {
            deptName = deptName.substring(0, deptName.length() - 1);
        }
        JSONObject info = new JSONObject();
        info.put("userName", user.getNickname());
        info.put("userFace", ConstKit.DEFAULT_USER_FACE);
        info.put("cellphone", user.getPhone());
        info.put("company", user.getCompany());
        info.put("department", deptName);
        info.put("uid", user.getPkid());

        return new ResultBean(info);

    }


//    @Log(title = "获取用户选择器列表", event = LogEvent.search, module = MenuEnum.USER_MANAGE)
//    @PostMapping("selectorUsers")
//    public ResultBean selectorUsers(@RequestBody JSONObject params) {
//        JSONObject response = new JSONObject();
//        response.put("userList", new ArrayList<>());
//        response.put("total", 0);
//
//        int pageNo = params.getIntValue("pageNo");
//        int pageSize = params.getIntValue("pageSize");
//        String departmentId = params.getString("departmentId");
//        String search = params.getString("search");
//        Boolean onlyMeetingServiceUser = Optional.ofNullable(params.getBoolean("onlyMeetingServiceUser")).orElse(Boolean.FALSE);
//        Set<String> userIds = new HashSet<>(Optional.ofNullable(params.getJSONArray("userIds")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new));
//
//        //仅获取会务人员
//        if (onlyMeetingServiceUser) {
//            List<Role> roleList = roleService.findListByPermissionIdentify(ConstKit.CONFERENCE_COORDINATOR);
//            List<String> roleIds = roleList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
//            userIds = userService.findListByRoleIds(roleIds).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
//
//            if (CollUtil.isEmpty(userIds)) {
//                return new ResultBean(response);
//            }
//        }
//
//        //用户类型条件
//        List<Integer> userTypes = Arrays.asList(UserType.normal.getValue(),UserType.systemManager.getValue(), UserType.work.getValue(), UserType.clerk.getValue());
//        //用户状态条件
//        List<Integer> userStatuses = Collections.singletonList(UserStatus.normal.getValue());
//
//        Map<String, Object> queryParams = new HashMap<>();
//        queryParams.put("departmentId", departmentId);
//        queryParams.put("userTypes", userTypes);
//        queryParams.put("search", search);
//        queryParams.put("userIds", userIds);
//        queryParams.put("userStatuses", userStatuses);

//        queryParams.put("excludeUserIds", User.ADMIN_IDS);
//
//        IPage<User> page = new Page<>(pageNo, pageSize);
//        IPage<User> userPageList = userService.findPageByParams(page, queryParams);
//
//        IPage<JSONObject> userJsonList = userPageList.convert(e -> {
//            User user = e;
//            JSONObject userJson = new JSONObject();
//            userJson.put("id", user.getPkid());
//            userJson.put("nickName", user.getNickname());
//            userJson.put("encryptLevel", user.getEncryptLevel());
//            userJson.put("encryptLevelText", EncryptLevelEnum.getNameByCode(user.getEncryptLevel()));
//            return userJson;
//        });
//
//        response.put("userList", userJsonList.getRecords());
//        response.put("total", userJsonList.getTotal());
//        return new ResultBean(response);
//    }


    /**
     * 根据部门获取用户列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019-04-23
     */
    @Log(title = "获取用户列表", event = LogEvent.search, module = MenuEnum.USER_MANAGE)
    @PostMapping("/getUserListByDept")
    @PreAuthorize("@ss.hasPermission('user:user:list')")
    public ResultBean getUserListByDept(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String searchVal = params.getString("userSearch");
        String userStatus = params.getString("userStatusSearch");
        String userType = params.getString("userType");
        String deptId = params.getString("deptId");
        Integer userBindStatus = params.getInteger("userBindStatus");
        // 当前登录人员id数据时
        String pkid = currSysUser().getPkid();
        Map<String, Object> condition = new HashMap<>();
        condition.put("searchVal", searchVal);
        condition.put("userType", userType);
        condition.put("userStatus", userStatus);
        condition.put("deptId", deptId);
        // 放入数据中
        condition.put("userId", pkid);
        condition.put("userBindStatus", userBindStatus);
        condition.put("notUserIds", null);
        IPage<User> result = userService.findPageByDept(condition, pageNo, pageSize);
        Map<String, List<UserFaceDiscern>> userFaceMap = userFaceDiscernService.findUserFaceDiscernByUserIds(result.getRecords().stream().map(BaseEntity::getPkid).collect(Collectors.toList())).stream().peek(item -> item.setFaceToken(null)).collect(Collectors.groupingBy(UserFaceDiscern::getUserId));
        result.getRecords().parallelStream().forEach(user -> user.setFaceDiscernCount(Optional.ofNullable(userFaceMap.get(user.getPkid())).orElseGet(ArrayList::new).size()));

        //对用户进行排序
//      result.setList(userService.formatUserListSort(result.getList()));
        return new ResultBean(result);
    }

    @PostMapping("/adminList")
    public ResultBean adminList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String userSearch = params.getString("userSearch");
        Map<String, Object> searchData = new HashMap<>();
        searchData.put("userSearch", userSearch);
        IPage<User> userPage = userService.findUserPage(pageNo, pageSize, searchData);
        for (int i = 0; i < userPage.getRecords().size(); i++) {
            User user = userPage.getRecords().get(i);
            user.setUserRank(positionService.getRKbyUserid(user.getPkid()));
        }
        return new ResultBean(userPage);
    }

    /**
     * 根据部门获取管理员列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019-04-23
     */
    @PostMapping("/adminListByDept")
    public ResultBean adminListByDept(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String userSearch = params.getString("userSearch");
        String deptId = params.getString("deptId");
        Map<String, Object> searchData = new HashMap<>();
        searchData.put("userSearch", userSearch);
        searchData.put("deptId", deptId);
        IPage<User> userPage = userService.findUserPageByDept(pageNo, pageSize, searchData);
        for (int i = 0; i < userPage.getRecords().size(); i++) {
            User user = userPage.getRecords().get(i);
            user.setUserRank(positionService.getRKbyUserid(user.getPkid()));
        }
        return new ResultBean(userPage);
    }

    /**
     * 根据部门获取管理员列表（不分页）
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019-04-23
     */
    @PostMapping("/adminListByDeptAll")
    public ResultBean adminListByDeptAll(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String userSearch = params.getString("userSearch");
        int deptId = params.getIntValue("deptId");
        Map<String, Object> searchData = new HashMap<>();
        searchData.put("userSearch", userSearch);
        searchData.put("deptId", deptId == 0 ? null : deptId);
        IPage<User> userPage = userService.findUserPageByDeptAll(pageNo, pageSize, searchData);
        for (int i = 0; i < userPage.getRecords().size(); i++) {
            User user = userPage.getRecords().get(i);
            user.setUserRank(positionService.getRKbyUserid(user.getPkid()));
        }
        return new ResultBean(userPage);
    }

    @PostMapping("/save")
    public ResultBean saveUser(User user, @RequestParam(required = false) MultipartFile avatar) {

        if (StrUtil.isBlank(user.getUserCode())) {
            return error("请输入用户名");
        }
        boolean userCodeRepetition = userService.validateUserCodeRepetition(user.getUserCode(), user.getPkid());
        if (userCodeRepetition) {
            return error("用户名重复");
        }

        // 如果上传了头像
        if (avatar != null) {
            String url;
            try (InputStream inputStream = avatar.getInputStream()) {
                String ext = avatar.getOriginalFilename().substring(avatar.getOriginalFilename().lastIndexOf(".") + 1);
                //验证格式 只能是图片类型
                if (!Arrays.asList(FileUtils.IMAGE_EXTENSION).contains(ext)) {
                    throw new OtherException("只能上传图片类型的文件");
                }
                url = attachmentService.upload(inputStream, ext, rootPath + FilePathEnum.user_avatar_path.getValue());
                // 头像地址存储到用户中
                user.setAvatarPath(FilePathEnum.user_avatar_path.getValue() + url);
            } catch (OtherException otherException) {
                throw otherException;
            } catch (Exception e) {
                throw new OtherException("上传头像失败", e);
            }

        }


        //获取当前租户信息
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        Tenant tenant = tenantService.getById(contextTenant.getPkid());
        if (StrUtil.isBlank(user.getCompany())) {
            user.setCompany(tenant.getName());
        }

        user = userService.saveUser(user);
        return new ResultBean(user.getPkid());
    }

    @PostMapping("/savenormalUser")
    @PreAuthorize("@ss.hasPermission('user:user:list')")
    public ResultBean savenormalUser(User user, @RequestParam(required = false) MultipartFile avatar) {

        if (StrUtil.isBlank(user.getUserCode())) {
            return error("请输入用户名");
        }
        boolean userCodeRepetition = userService.validateUserCodeRepetition(user.getUserCode(), user.getPkid());
        if (userCodeRepetition) {
            return error("用户名重复");
        }

        // 如果上传了头像
        if (avatar != null) {
            String url;
            try (InputStream inputStream = avatar.getInputStream()) {
                String ext = avatar.getOriginalFilename().substring(avatar.getOriginalFilename().lastIndexOf(".") + 1);
                //验证格式 只能是图片类型
                if (!Arrays.asList(FileUtils.IMAGE_EXTENSION).contains(ext)) {
                    return error("只能上传图片类型的文件");
                }
                url = attachmentService.upload(inputStream, ext, rootPath + FilePathEnum.user_avatar_path.getValue());
                // 头像地址存储到用户中
                user.setAvatarPath(FilePathEnum.user_avatar_path.getValue() + url);
            } catch (OtherException otherException) {
                throw otherException;
            } catch (Exception e) {
                throw new OtherException("上传头像失败", e);
            }
        }

        String userCardNumber = user.getUserCardNumber();
        if (StrUtil.isNotBlank(userCardNumber)) {
//            User userParam = new User();
//            userParam.setUserCardNumber(userCardNumber);
            final User finalUser = user;
            User otherUser = userService.list(new LambdaQueryWrapperX<User>()
                    .eq(User::getUserCardNumber, userCardNumber)).stream().filter(e -> !e.getPkid().equals(finalUser.getPkid())).findAny().orElse(null);
            if (otherUser != null) {
                return error("身份识别卡号已被使用，用户：" + otherUser.getNickname());
            }
        }

        //获取当前租户信息
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        Tenant tenant = tenantService.getById(contextTenant.getPkid());

        if(StrUtil.isNotBlank(user.getUserPwd())){
            user.setUserPwd(MD5Utils.md5(user.getUserPwd()));
        }

        user = userService.savenormalUser(user);
        return new ResultBean(user.getPkid());
    }

    @Log(title = "更改密码", event = LogEvent.edit, module = MenuEnum.USER_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.UserServiceImpl.changPwdLog")
    @PostMapping("/changPwd")
    public ResultBean changPwd(@RequestBody JSONObject params) {
        String userId = params.getString("userId");
        String pwd = params.getString("pwd");
        User oldUser = userService.getById(userId);
        if (oldUser != null) {
            oldUser.setUserPwd(MD5Utils.md5(pwd));
        } else {
            throw new OtherException("无此用户！");
        }
        userService.updateById(oldUser);
        return new ResultBean();
    }

    @Log(title = "自己更改密码", event = LogEvent.edit, module = MenuEnum.USER_MANAGE)
    @PostMapping("/changPwdbyself")
    public ResultBean changPwdbyself(@RequestBody JSONObject params) {
        String userId = params.getString("userId");
        String oldPwd = params.getString("oldPwd");
        String newPwd = params.getString("newPwd");
        if (StringUtils.isEmpty(oldPwd) || StringUtils.isEmpty(newPwd) || StringUtils.isEmpty(userId)) {
            throw new OtherException("数据为空！");
        }
//        User usercheck = new User();
//        usercheck.setPkid(userId);
//        usercheck.setUserPwd(MD5Utils.md5(oldPwd));
        User oldUser = userService.getOne(new LambdaQueryWrapperX<User>()
                .eq(User::getPkid, userId)
                .eq(User::getUserPwd, MD5Utils.md5(oldPwd)));
        if (oldUser != null) {
            oldUser.setPwdEditDate(new Date());
            oldUser.setUserPwd(MD5Utils.md5(newPwd));
        } else {
            throw new OtherException("原密码错误！");
        }
        userService.updateById(oldUser);
        return new ResultBean("修改成功！");
    }

    @Log(title = "删除用户", event = LogEvent.del, module = MenuEnum.USER_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.UserServiceImpl.deleteUserLog")
    @PostMapping("/delete")
    public ResultBean deleteUserByID(@RequestBody JSONObject params) {
        List deleteIds = params.getObject("deleteIds", List.class);

        // 获取所有会议室正在进行中的会议
//        Meeting meeting = new Meeting();
//        meeting.setType(MeetingTypeEnum.ORDINARY.getValue());
//        meeting.setStatus(MeetingStatus.progress.getValue());
        List<Meeting> meetings = meetingService.list(new LambdaQueryWrapperX<Meeting>()
                .eq(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue())
                .eq(Meeting::getStatus, MeetingStatus.progress.getValue()));
        if (!CollectionUtil.isEmpty(meetings)) {
            List<String> meetingIds = meetings.stream().map(Meeting::getPkid).collect(Collectors.toList());
            List<TopicUser> topicUsers = topicUserService.findTopicUserByMeetingIdsAndUserIds(meetingIds, deleteIds);
            if (CollectionUtil.isNotEmpty(topicUsers)) {
                return error("无法删除正在进行会议中的人员");
            }
        }
        userService.deleteByIds(deleteIds);
        return new ResultBean();
    }

    @PostMapping("/validationName")
    public ResultBean validationName(@RequestBody User user) {
        List<User> listuser = userService.list(new LambdaQueryWrapperX<User>()
                .eq(User::getUserCode, user.getUserCode()));
        if (listuser.size() > 0) {
            return new ResultBean(1);
        } else {
            return new ResultBean(0);
        }
    }

    @PostMapping("/get")
    public ResultBean getUserByID(@RequestBody JSONObject params) {
        String userId = params.getString("userId");
        User user = userService.getById(userId);

        // 附加访问ip地址数据
        user.setUploadUrl(uploadUrl);
        //获取用户详细信息
        UserDetail userDetail = userDetailService.findByUserId(user.getPkid());
        user.setUserDetail(userDetail);
        user.setUserSort(User.getRealUserSort(user.getSort()));
        return new ResultBean(user);
    }

    @PostMapping("/getRoleList")
    public ResultBean getRoleList() {
        Map<String, Object> condition = new HashMap<>();
        condition.put("type", ConstKit.DEFAULT_TYPE_ONE);
        List<Role> list = roleService.findRoleListByParams(condition);
        return new ResultBean(list);
    }


    /**
     * 查询普通角色数据
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2021/7/13
     */
    @PostMapping("/getCommonRoleList")
    public ResultBean getCommonRoleList() {
        // 类型参数数据
        Map<String, Object> condition = new HashMap<>();
        // 业务管理，普通角色用于参会人员设置权限
        condition.put("type", RoleType.common.getValue());
        // 根据类型获取角色
        List<Role> list = roleService.findRoleListByParams(condition);
        // 返回数据
        return new ResultBean(list);
    }

    @PostMapping("/getUserRoleList")
    public ResultBean getUserRoleList(@RequestBody JSONObject params) {
        String userId = params.getString("userId");
        Map<String, Object> condition = new HashMap<>();
        condition.put("userId", userId);
        List<RoleUser> list = roleUserService.findRoleUserList(condition);
        ArrayList<String> result = new ArrayList<>();
        list.forEach(item -> result.add(item.getRoleId()));
        return new ResultBean(result);
    }


    /**
     * 获取用户部门列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 17/6/2024 15:42
     */
    @PostMapping("/getUserDepartmentList")
    public ResultBean getDepartmentList(@RequestBody JSONObject params) {
        String userId = params.getString("userId");

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return error("请输入用户id");
        }


//        UserDepartmentRel userDepartmentRel = new UserDepartmentRel();
//        userDepartmentRel.setUserId(userId);
        List<UserDepartmentRel> userDepartmentRels = userDepartmentRelService.list(new LambdaQueryWrapperX<UserDepartmentRel>()
                .eq(UserDepartmentRel::getUserId, userId));
        Set<String> departmentIds = userDepartmentRels.stream().map(UserDepartmentRel::getDepartmentId).collect(Collectors.toSet());

        List<Department> departmentList = departmentService.listByIds(departmentIds);
        departmentList.sort(Comparator.comparingInt(Department::getSort).thenComparing(BaseEntity::getPkid));
        List<JSONObject> deptJsonList = departmentList.stream().map(e -> {
            JSONObject deptJson = new JSONObject();
            deptJson.put("departmentId", e.getPkid());
            deptJson.put("departmentName", e.getName());
            return deptJson;
        }).collect(Collectors.toCollection(LinkedList::new));

        return new ResultBean(deptJsonList);
    }


    /**
     * 获取用户职位列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 17/6/2024 15:42
     */
    @PostMapping("/getUserPositionList")
    public ResultBean getUserPositionList(@RequestBody JSONObject params) {
        String userId = params.getString("userId");

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return error("请输入用户id");
        }

//        UserPositionRel userPositionRel = new UserPositionRel();
//        userPositionRel.setUserId(userId);
        List<UserPositionRel> userPositionRels = userPositionRelService.list(new LambdaQueryWrapperX<UserPositionRel>()
                .eq(UserPositionRel::getUserId, userId));
        Set<String> positionIds = userPositionRels.stream().map(UserPositionRel::getPositionId).collect(Collectors.toSet());

        List<Position> positionList = positionService.listByIds(positionIds);
        positionList.sort(Comparator.comparingInt(Position::getSort).thenComparing(BaseEntity::getPkid));
        List<JSONObject> deptJsonList = positionList.stream().map(e -> {
            JSONObject deptJson = new JSONObject();
            deptJson.put("positionId", e.getPkid());
            deptJson.put("positionName", e.getName());
            return deptJson;
        }).collect(Collectors.toCollection(LinkedList::new));

        return new ResultBean(deptJsonList);
    }

    @Log(title = "为用户分配角色", event = LogEvent.edit, module = MenuEnum.USER_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.UserServiceImpl.setRoleLog")
    @PostMapping("/setRole")
    public ResultBean setRole(@RequestBody JSONObject params) {
        String userId = params.getString("userId");
        List<String> roleIds = Optional.ofNullable(params.getJSONArray("roleIds")).orElseGet(JSONArray::new).toJavaList(String.class);

        roleUserService.SetUserRole(userId, roleIds);
        return new ResultBean();
    }

    /**
     * 批量为用户分配角色
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2022/2/24 14:05:15
     */
    @PostMapping("/setBatchRole")
    public ResultBean setBatchRole(@RequestBody JSONObject params) {
        // 获取人员集合
        List<String> userIds = Optional.ofNullable(params.getJSONArray("userIds")).orElseGet(JSONArray::new).toJavaList(String.class);

        // 获取选中的角色集合
        List<String> roleIds = Optional.ofNullable(params.getJSONArray("roleIds")).orElseGet(JSONArray::new).toJavaList(String.class);

        // 批量为用户分配角色
        roleUserService.setBatchUserRole(userIds, roleIds);
        // 返回数据
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 中控获取人员信息
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/20 13:57
     */
    @PostMapping("/getUserInfo")
    public ResultBean getUserInfo(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        String userID = params.getString("userID");
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        // 查询显示名称方式配置
        ShowNameMethod showNameMethodConfig = paramConfigBusinessService.getShowNameMethodConfig(contextTenant.getPkid());


        if (BaseEntity.validPrimaryKey(userID)) {
            try {
                User userEn = userService.getById(userID);

                if (ObjectUtils.isEmpty(userEn)) {
                    throw new OtherException("人员数据不存在！");
                } else {
                    Map<String, Object> resultData = new HashMap<>();

                    resultData.put("userID", userEn.getPkid());
                    resultData.put("userName", showNameMethodConfig.equals(ShowNameMethod.showName) ? userEn.getUserName() : userEn.getNickname());
                    resultData.put("company", userEn.getCompany());
                    resultData.put("userRank", userEn.getUserRank());
                    resultData.put("phone", userEn.getPhone());
                    resultData.put("userStatus", userEn.getUserStatus());

                    String deptName = "";
                    List<Department> deptList = departmentService.getUserDepts(userID);
                    if (deptList.size() > 0) {
                        for (Department item : deptList) {
                            deptName += item.getName() + ",";
                        }
                    }
                    if (!StringUtils.isEmpty(deptName)) {
                        deptName = deptName.substring(0, deptName.length() - 1);
                    }
                    resultData.put("deptName", deptName);

                    result.setData(resultData);

                }
            } catch (Exception e) {
                throw new OtherException("服务执行出错！", e);
            }
        } else {
            throw new OtherException("传入参数有误！");
        }


        return result;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取人员呼叫服务列表
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/28 17:58
     */
    @PostMapping("/getUserShout")
    public ResultBean getUserShout(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();

        try {
            String meetingID = params.getString("meetingID");
            String userID = params.getString("userID");
            if (BaseEntity.validPrimaryKey(meetingID) && BaseEntity.validPrimaryKey(userID)) {
                List<ShoutSever> shoutList = shoutSeverService.findApiShoutSeverAll(meetingID, userID, null);

                List<Map<String, Object>> resultData = new ArrayList<>();
                shoutList.forEach(shoutEn -> {
                    Map<String, Object> shoutData = new HashMap<>();
                    shoutData.put("pkID", shoutEn.getPkid());

                    String _time = "";
                    if (shoutEn.getCellTime() != null) {
                        _time = new SimpleDateFormat("HH:mm").format(shoutEn.getCellTime());
                    }
                    shoutData.put("opsTime", _time);
                    shoutData.put("content", shoutEn.getMemo());
                    // 附加访问ip地址数据
                    shoutData.put("uploadUrl", uploadUrl);
                    shoutData.put("status", shoutEn.getStatus());
                    shoutData.put("type", shoutEn.getType());


                    resultData.add(shoutData);
                });

                result.setData(resultData);
            }
        } catch (Exception e) {
            throw new OtherException("获取人员呼叫列表服务执行出错！", e);
        }

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取人员通知集合
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/29 9:40
     */
    @PostMapping("/getUserNotice")
    public ResultBean getUserNotice(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();

        try {
            String meetingID = params.getString("meetingID");
            String userID = params.getString("userID");

            if (BaseEntity.validPrimaryKey(meetingID) && BaseEntity.validPrimaryKey(userID)) {
                // 只查询会议通知类型
                List<Notice> noticeList = noticeService.findUserNoticeByMeetingId(userID, meetingID, null, new Integer[]{NoticeType.meeting.getValue()});
                List<Map<String, Object>> resultData = new ArrayList<>();

                noticeList.forEach(notice -> {
                    // 获取人员通知是否已读
                    NoticeSendee noticeSendee = noticeSendeeService.getOneByUserAndNotice(userID, notice.getPkid());

                    if (noticeSendee != null) {
                        Map<String, Object> noticeData = new HashMap<>();
                        noticeData.put("content", notice.getContent());

                        String _time = "";
                        if (notice.getUpdateTime() != null) {
                            _time = new SimpleDateFormat(ConstKit.DEFAULT_DATE_FORMAT).format(noticeSendee.getUpdateTime());
                        }

                        noticeData.put("opsTime", _time);
                        noticeData.put("isRead", noticeSendee.getIsRead());

                        resultData.add(noticeData);
                    }
                });

                result.setData(resultData);
            }
        } catch (Exception e) {
            throw new OtherException("获取人员通知服务执行出错！", e);
        }

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改与会人员身份
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/27 9:42
     */
    @PostMapping("/updateUserRole")
    public ResultBean updateUserRole(@RequestBody JSONObject params) {

        ResultBean result = new ResultBean();

        String meetingID = params.getString("meetingID");
        String topicID = params.getString("topicID");
        UserDataClassDTO userData = params.getObject("userData", UserDataClassDTO.class);
        String newRole = params.getString("newRole");
        String location = params.getString("location");

        if (!ObjectUtils.isEmpty(userData) && BaseEntity.validPrimaryKey(meetingID) && BaseEntity.validPrimaryKey(topicID)) {

            try {

                UserDataClassDTO newUserData = topicUserService.updateUserRole(meetingID, topicID, userData, newRole, location);
                result.setData(newUserData);

            } catch (OtherException e) {
                throw e;
            } catch (Exception e) {
                throw new OtherException("修改人员与会身份服务执行出错！", e);
            }

        } else {

            throw new OtherException("传入参数有误！");
        }

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 中控手动新增临时人员
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/8 9:42
     */
    @Log(title = "中控手动新增临时人员", event = LogEvent.add, module = MenuEnum.USER_MANAGE)
    @PostMapping("/addOrUpdateTempUser")
    public ResultBean addTempUserForCenter(@RequestBody JSONObject params) {
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        ResultBean result = new ResultBean();

//        try {
        String userName = params.getString("userName");
        String userRank = params.getString("userRank");
        String company = params.getString("company");
        String phone = params.getString("phone");

        String roleID = params.getString("roleID");
        String meetingID = params.getString("meetingID");
        String topicID = params.getString("topicID");
        String nodeID = params.getString("nodeID");

        String pkID = params.getString("pkID");
        String userID = params.getString("userID");
        String nodeRelId = params.getString("nodeRelId");

        String location = params.getString("location");
        //用户密级
        Integer encryptLevel = params.getInteger("encryptLevel");

        //判断用户是否有主持控制权限
        Role role = roleService.getById(roleID);
        boolean roleIsAdmin = ConstKit.CHAIRPERSON.equals(role.getCode());
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();

        Map<String, Object> map = new HashMap<>();
        if (BaseEntity.validPrimaryKey(pkID)) {
            // 修改操作
            TopicUser topicUser = topicUserService.getById(pkID);

            userID = topicUser.getUserId();
            User user = userService.getById(userID);
            user.setUserName(userName);
            user.setNickname(userName);
            user.setUserRank(userRank);
            user.setCompany(company);
            user.setPhone(phone);
            user.setUserStatus(systemLevelSwitch ? UserStatus.authorizing.getValue() : UserStatus.normal.getValue());
            userService.updateById(user);

            meetingID = topicUser.getMeetingId();
            topicID = topicUser.getTopicId();
            topicUser.setUser(user);
            topicUser.setRole(roleService.getById(roleID));


            topicUser.setIsAdmin(roleIsAdmin);


            UserDataClassDTO userData = UserDataClassDTO.GetUserData(topicUser);
            topicUserService.updateUserRole(meetingID, topicID, userData, roleID, location);

            map.put("userData", userData);
            map.put("saveLogo", true);
            result.setMsg("保存成功！");
            result.setData(map);
        } else {

            // 新增临时人员
            if (!StringUtils.isEmpty(userName) && BaseEntity.validPrimaryKey(meetingID) && BaseEntity.validPrimaryKey(topicID)) {
                Meeting meeting = meetingService.getById(meetingID);
                User addUser = new User();
                if (BaseEntity.validPrimaryKey(userID)) {
                    addUser = userService.getById(userID);
                } else {
                    addUser.setCompany(company);
                    addUser.setNickname(userName);
                    addUser.setUserName(userName);
                    addUser.setPhone(phone);
                    addUser.setUserType(UserType.temp.getValue());
                    addUser.setUserStatus(systemLevelSwitch ? UserStatus.authorizing.getValue() : UserStatus.normal.getValue());
                    addUser.setUserRank(userRank);
                    addUser.setEncryptLevel(encryptLevel);
                    // 临时用户默认密码123456
                    addUser.setUserPwd(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD));
                    addUser.setPwdEditDate(new Date());
                    addUser.setSort(User.DEFAULT_SORT);
                }


                TopicUser addTopicUser = new TopicUser();
                addTopicUser.setMeetingId(meetingID);
                addTopicUser.setTopicId(topicID);
                addTopicUser.setNodeId(nodeID);

                if (role != null) {
                    addTopicUser.setRole(role);
                    addTopicUser.setParticipantsType(roleID);
                }

                Boolean isAdded = topicUserService.addTempUserForCenter(addUser, addTopicUser, FilePathEnum.layout_template_path.getValue(), rootPath);

                if (isAdded) {
                    result.setMsg("新增成功！");

                    addTopicUser.setIsAdmin(roleIsAdmin);

                    User user = addTopicUser.getUser();
                    // 查询显示名称方式配置
                    ShowNameMethod showNameMethodConfig = paramConfigBusinessService.getShowNameMethodConfig(contextTenant.getPkid());

                    //判断是否是配置的名称 是则都显示用户姓名 不是则都显示昵称
                    user.setUserName(showNameMethodConfig.equals(ShowNameMethod.showName) ? user.getUserName() : user.getNickname());
                    user.setNickname(showNameMethodConfig.equals(ShowNameMethod.showName) ? user.getUserName() : user.getNickname());
                    addTopicUser.setUser(user);

                    UserDataClassDTO userDataClassDTO = UserDataClassDTO.GetUserData(addTopicUser);
                    String userName1 = userDataClassDTO.userName;
                    //判断人员的名称与昵称是否大于10位，是则截取省略
                    userDataClassDTO.userName = userName1.length() > 10 ? userName1.substring(0, 10) + "……" : userName1;
                    map.put("userData", userDataClassDTO);
                    map.put("saveLogo", false);
                    result.setData(map);
                } else {
                    result.setCode(ConstKit.FAIL);
                    result.setMsg("新增失败！");
                }

            } else {
                result.setCode(ConstKit.FAIL);
                result.setMsg("传入参数有误！");
            }
        }

//        } catch (Exception e) {
//            throw new OtherException("新增临时与会人员服务执行出错！", e);
//        }

        return result;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取人员最大sort
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("findUserMaxSort")
    public ResultBean findUserMaxSort() {

        return new ResultBean(userService.selectNextMaxSort());
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 角色权限
     *
     * @return
     * @Author:Ldx
     * @Date:2018/12/11 15:38
     */
    @PostMapping("/getUserModules")
    public ResultBean findModuleList() {

        JSONArray moduleJson = JSONArray.parseArray(JSONObject.toJSONString(moduleService.findModuleListByUserId(currSysUser().getPkid())));

        return new ResultBean(moduleJson);
    }

    /**
     * 检查昵称是否重复
     *
     * @param nickName
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019-03-04
     */
    @GetMapping("/check")
    public ResultBean checkNickName(String id, String nickName) {
        if (!StringUtils.isEmpty(nickName)) {
            User oldUser = userService.getById(id);
            User findUser = userService.findUserByNickName(nickName);
            if (findUser != null) {
                if (id == null || !oldUser.getNickname().equals(nickName)) {
                    throw new OtherException("用户已存在");
                }
            }
        }
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据昵称模糊查询临时人员
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2019/3/8 16:22
     */
    @GetMapping("/getUsersByName")
    public ResultBean getUserByName(String nickName) {
        ResultBean result = new ResultBean();
        if (!StringUtils.isEmpty(nickName)) {
            List<User> users = userService.getUsersByName(nickName);
            result.setData(users);
        }

        return result;
    }

    /**
     * 检查来宾昵称
     *
     * @param nickName
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019-04-11
     */
    @GetMapping("/guestNameCheck")
    public ResultBean guestNameCheck(String nickName) {
        if (!StringUtils.isEmpty(nickName)) {
            User findUser = userService.findUserByNickName(nickName);
            if (findUser != null) {
                throw new OtherException("用户已存在");
            }
        }
        return new ResultBean();
    }


    /**
     * 下载人员导入模板
     *
     * @param request
     * @param response
     * @return void
     * @author yezhendong
     * @date 2019-04-28
     */
    @RequestMapping("/downloadTemplate")
    @PreAuthorize("@ss.hasPermission('user:user:list')")
    public void downloadTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {

        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();

        List<Map<String, String>> dataMap = new ArrayList<>();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        Map<String, String> value = new LinkedHashMap<>();
        value.put("name", "");
        value.put("userCode", "");
        value.put("company", "");
        value.put("dpts", "");
        value.put("grouprank", "");
        value.put("userRank", "");
        // 人员手机号
        value.put("phone", "");
        if (systemLevelSwitch) {
            // 密级默认为非密
            value.put("encryptLevel", "非密");
        }
        dataMap.add(value);

        // 定义单元格背景色
        StyleSet style = writer.getStyleSet();
        // 第二个参数表示是否也设置头部单元格背景
        CellStyle headCellStyle = style.getHeadCellStyle();
        headCellStyle.setFillBackgroundColor((short) 13);
        writer.addHeaderAlias("name", "名称");
        writer.addHeaderAlias("userCode", "人员账户");
        writer.addHeaderAlias("company", "隶属公司");
        writer.addHeaderAlias("dpts", "部门");
        writer.addHeaderAlias("grouprank", "职位");
        writer.addHeaderAlias("userRank", "职务名称");
        // 人员手机号
        writer.addHeaderAlias("phone", "手机号");
        if (systemLevelSwitch) {
            ParamConfigSystem systemLevel = paramConfigSystemService.findOne(SystemParamConfig.SYSTEM_LEVEL.name());
            TreeMap<Integer, String> userLevelConfigMap = MapUtil.sort(paramConfigSystemService.findUserLevelConfigMap());
            SystemParamConfig.SystemLevelConfig systemLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.SYSTEM_LEVEL_CONFIG), SystemParamConfig.SystemLevelConfig.class);
            SystemParamConfig.SystemLevelOptionConfig systemLevelOptionConfig = systemLevelConfig.getLevelConfigOptinosList().stream().filter(e -> e.getOptionValue().toString().equals(systemLevel.getConfigValue())).findAny().orElse(null);
            List<String> allowUserLevelNames = Arrays.stream(systemLevelOptionConfig.getAllowUserValue().split(",")).map(e -> userLevelConfigMap.get(Integer.valueOf(e))).collect(Collectors.toList());
            writer.addHeaderAlias("encryptLevel", "人员级别("+CollUtil.join(allowUserLevelNames, "、")+")");
            writer.setColumnWidth(7, 36);
        }

        response.setContentType("application/vnd.ms-excel;charset=utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("人员导入模板.xlsx", "utf-8"));
        ServletOutputStream out = response.getOutputStream();
        writer.write(dataMap);
        //out为OutputStream，需要写出到的目标流
        writer.flush(out);
        // 关闭writer，释放内存
        writer.close();
    }

    /**
     * 验证导入的人员
     *
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019-04-28
     */
    @PostMapping("/validationImportUser")
    @PreAuthorize("@ss.hasPermission('user:user:list')")
    public ResultBean validationImportUser(@RequestParam(required = false) MultipartFile file) {

        if (file == null) {
            throw new OtherException("请选择要导入的文件");
        }

        Tenant contextTenant = SystemContextHelper.getContextTenant();

        //获取文件后缀
        String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
        //验证后缀是否支持人员导入
        if (!Arrays.asList(FileUtils.USER_IMPORT_EXTENSION).contains(ext)) {
            throw new OtherException(MessageFormat.format("不支持的文件格式，请选择{0}文件", ArrayUtil.join(FileUtils.USER_IMPORT_EXTENSION, ",")));
        }


        // 获取密级开关配置
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        JSONArray userDataArray = new JSONArray();

        ParamConfigSystem systemLevel = paramConfigSystemService.findOne(SystemParamConfig.SYSTEM_LEVEL.name());
        TreeMap<Integer, String> userLevelConfigMap = MapUtil.sort(paramConfigSystemService.findUserLevelConfigMap());
        SystemParamConfig.SystemLevelConfig systemLevelConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.SYSTEM_LEVEL_CONFIG), SystemParamConfig.SystemLevelConfig.class);
        SystemParamConfig.SystemLevelOptionConfig systemLevelOptionConfig = systemLevelConfig.getLevelConfigOptinosList().stream().filter(e -> e.getOptionValue().toString().equals(systemLevel.getConfigValue())).findAny().orElse(null);
        List<String> allowUserLevelNames = Arrays.stream(systemLevelOptionConfig.getAllowUserValue().split(",")).map(e -> userLevelConfigMap.get(Integer.valueOf(e))).collect(Collectors.toList());

        try {
            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());
            List<Map<String, Object>> users = reader.readAll();
            //判断是否有人员
            if (users == null || users.isEmpty()) {
                throw new OtherException("未获取到人员数据，请检查文件");
            }

            //验证用户名是否存在
            List<String> importUserNames = users.parallelStream().map(e -> MapUtil.getStr(e, "名称")).filter(StrUtil::isNotBlank).collect(Collectors.toList());
            if (CollUtil.isEmpty(importUserNames)) {
                throw new OtherException("未获取到人员数据，请检查文件");
            }
            List<String> importUserCodes = users.parallelStream().map(e -> Optional.ofNullable(MapUtil.getStr(e, "人员账户")).filter(StrUtil::isNotBlank).orElse(PinyinUtil.getPinyin(Optional.ofNullable(MapUtil.getStr(e, "名称")).filter(StrUtil::isNotBlank).orElse(""), ""))).collect(Collectors.toList());
            Map<String, User> existUserCodeMap = userService.list(new LambdaQueryWrapperX<User>().in(User::getUserCode, importUserCodes)).stream().collect(Collectors.toMap(User::getUserCode, e -> e, (e1, e2) -> e1));
            Map<String, User> existUserNicknameMap = userService.list(new LambdaQueryWrapperX<User>().in(User::getNickname, importUserNames)).stream().collect(Collectors.toMap(User::getUserCode, e -> e, (e1, e2) -> e1));

            Set<String> departmentNames = users.stream().map(e -> MapUtil.getStr(e, "部门")).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
            Set<String> positionNames = users.stream().map(e -> MapUtil.getStr(e, "职位")).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
            List<String> existDepartmentNames = CollUtil.isEmpty(departmentNames) ? Collections.emptyList() : departmentService.lambdaQuery().in(Department::getName, departmentNames).list().stream().filter(e -> DepartmentStatus.normal.getValue().equals(e.getStatus()) || !systemLevelSwitch).map(Department::getName).collect(Collectors.toList());
            List<String> existPositionNames = CollUtil.isEmpty(positionNames) ? Collections.emptyList() : positionService.lambdaQuery().in(Position::getName, positionNames).list().stream().filter(e -> PositionStatus.normal.getValue().equals(e.getStatus()) || !systemLevelSwitch).map(Position::getName).collect(Collectors.toList());

            for (Map<String, Object> userMap : users) {
                // 验证导入的模板是否是人员列表模板
                boolean verification = false;
                // 声明一个ArrayList集合，用于存放导入的列表表头
                List<String> keyNumberName = new ArrayList<>();
                // 循环组装数据
                for (Map.Entry vo : userMap.entrySet()) {
                    //得到导入的列表表头
                    String key = (String) vo.getKey();
                    // 放入集合中
                    keyNumberName.add(key);
                }
                // 验证模板
                if (keyNumberName.size() >= 7 && "名称".equals(keyNumberName.get(0)) && "人员账户".equals(keyNumberName.get(1))  && "隶属公司".equals(keyNumberName.get(2)) &&
                        "部门".equals(keyNumberName.get(3)) && "职位".equals(keyNumberName.get(4)) &&
                        "职务名称".equals(keyNumberName.get(5)) && "手机号".equals(keyNumberName.get(6))) {
                    verification = true;
                }
                String name = MapUtil.getStr(userMap, "名称");
                String userCode = MapUtil.getStr(userMap, "人员账户");
                // 人员账户 自动生成
                userCode = StrUtil.isBlank(userCode) ? PinyinUtil.getPinyin(Optional.ofNullable(name).orElse(""), "") : userCode;
                String company = MapUtil.getStr(userMap, "隶属公司");
                String dpts = MapUtil.getStr(userMap, "部门");
                String grouprank = MapUtil.getStr(userMap, "职位");
                String userRank = MapUtil.getStr(userMap, "职务名称");
                // 人员手机号
                String phone = MapUtil.getStr(userMap, "手机号");
                String encryptLevelString = MapUtil.getStr(userMap, "人员级别("+CollUtil.join(allowUserLevelNames, "、")+")");

                //根据部门名称查询部门是否存在
                boolean deptIsExistByDeptName = existDepartmentNames.contains(dpts);
                //根据职位名称查询职位是否存在
                boolean postsIsExistByDeptName = existPositionNames.contains(grouprank);
                // 效验手机号
                boolean mobile = StringUtils.isEmpty(phone) || ValidateUtils.isMobile(phone);

                //是否合法
                Boolean isSucceed = true;

                //不合法提示
                String errorMsg = null;


                if (!verification) {
                    isSucceed = false;
                    errorMsg = "请检查模板是否正确";
                } else if (StringUtils.isEmpty(name) || org.apache.commons.lang3.StringUtils.isBlank(name)) {
                    isSucceed = false;
                    errorMsg = "请检查人员姓名是否输入";
                } else if (name.length() > 15) {
                    isSucceed = false;
                    errorMsg = "人员姓名最多输入15个字";
                } else if (StringUtils.isEmpty(userCode)) {
                    isSucceed = false;
                    errorMsg = "请检查人员账户是否输入";
                } else if (!StringUtils.isEmpty(dpts) && !deptIsExistByDeptName) {
                    isSucceed = false;
                    errorMsg = "请检查部门是否存在";
                } else if (!StringUtils.isEmpty(grouprank) && !postsIsExistByDeptName) {
                    isSucceed = false;
                    errorMsg = "请检查职位是否存在";
                } else if (!mobile) {
                    isSucceed = false;
                    errorMsg = "请检查人员手机号格式是否正确";
                }

                if (isSucceed && !StringUtils.isEmpty(name)) {
                    // 根据人员账号查询人员信息
                    User user = existUserNicknameMap.get(name);
                    // 判断人员账户不等于空
                    if (user != null) {
                        // 则提示
                        isSucceed = false;
                        errorMsg = "名称重复";
                    }
                    if (importUserNames.stream().filter(name::equals).count() != 1) {
                        // 则提示
                        isSucceed = false;
                        errorMsg = "EXCEL中名称重复";
                    }
                }

                if (isSucceed && !StringUtils.isEmpty(userCode)) {
                    // 根据人员账号查询人员信息
                    User user = existUserCodeMap.get(userCode);
                    // 判断人员账户不等于空
                    if (user != null) {
                        // 则提示
                        isSucceed = false;
                        errorMsg = "账户已存在";
                    }

                    if (importUserCodes.stream().filter(userCode::equals).count() != 1) {
                        // 则提示
                        isSucceed = false;
                        errorMsg = "EXCEL中账户重复";
                    }
                }



                if (isSucceed && !StringUtils.isEmpty(phone)) {
                    // 验证手机号码是否存在
                    Integer mobileInfo = userService.getValidMobileInfo(phone);
                    // 判断人员手机号码不等于空
                    if (mobileInfo > 0) {
                        // 则提示
                        isSucceed = false;
                        errorMsg = "该手机号码已被绑定，请更换";
                    } else {
                        // 否则判断人员模板数据
                        if (userDataArray.size() > 0) {
                            // 循环获取数据
                            for (int i = 0; i < userDataArray.size(); i++) {
                                // 获取每个数据
                                JSONObject find = userDataArray.getJSONObject(i);
                                // 判断人员账户信息与获取人员账户信息是否一样
                                if (phone.equals(find.getString("phone"))) {
                                    // 则提示
                                    isSucceed = false;
                                    errorMsg = "EXCEL中手机号码重复";
                                    break;
                                }
                            }
                        }
                    }
                }

                if (systemLevelSwitch) {

                    Map<String, Integer> userLevelInverseMap = MapUtil.inverse(userLevelConfigMap);
                    // 判断数据不为空并且填写的数据是密级枚举类中的名称
                    if (encryptLevelString != null && allowUserLevelNames.contains(encryptLevelString) && userLevelInverseMap.containsKey(encryptLevelString)) {
                        // 判断密级设置的值是否有效
                        Integer valueByCode = userLevelInverseMap.get(encryptLevelString);
                        // 判断数据是否等于空
                        if (valueByCode == null) {
                            // 是则验证不通过
                            isSucceed = false;
                            errorMsg = "请检查级别是否正确";
                        }
                    } else {
                        isSucceed = false;
                        errorMsg = "请检查级别是否正确";
                    }
                }

                JSONObject userDataJson = new JSONObject();

                userDataJson.put("name", name);
                // 人员账户
                userDataJson.put("userCode", userCode);
                userDataJson.put("company", company);
                userDataJson.put("dpts", dpts);
                userDataJson.put("grouprank", grouprank);
                userDataJson.put("userRank", userRank);
                // 人员手机号
                userDataJson.put("phone", phone);
                userDataJson.put("isSucceed", isSucceed);
                userDataJson.put("errorMsg", errorMsg);
                userDataJson.put("encryptLevel", encryptLevelString);
                userDataArray.add(userDataJson);
            }
        } catch (IOException e) {
            throw new OtherException("文件导入失败", e);
        }
        return new ResultBean(userDataArray);
    }

    /**
     * 导入人员
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019-04-28
     */
    @PostMapping("/importUser")
    @PreAuthorize("@ss.hasPermission('user:user:list')")
    @Log(title = "导入用户", event = LogEvent.add, module = MenuEnum.USER_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.UserServiceImpl.importUserLog")
    public ResultBean importUser(@RequestBody JSONObject params) {

        JSONArray importData = params.getJSONArray("importData");

        if (importData == null || importData.isEmpty()) {
            throw new OtherException("未获取到要导入的人员信息");
        }

        //获取当前租户信息
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        Tenant tenant = tenantService.getById(contextTenant.getPkid());

        Map<String, Integer> userLevelMap = MapUtil.inverse(paramConfigSystemService.findUserLevelConfigMap());
        String userDefaultPassword = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD);
        for (int i = 0; i < importData.size(); i++) {
            JSONObject userDataJson = importData.getJSONObject(i);
            String name = userDataJson.getString("name");
            // 人员账户
            String userCode = userDataJson.getString("userCode");
            String company = userDataJson.getString("company");
            String dpts = userDataJson.getString("dpts");
            String grouprank = userDataJson.getString("grouprank");
            String userRank = userDataJson.getString("userRank");
            // 人员手机号
            String phone = userDataJson.getString("phone");
            Integer encryptLevel;
            try {
                String encryptLevelString = userDataJson.getString("encryptLevel");
                encryptLevel = userLevelMap.get(encryptLevelString);
            } catch (NumberFormatException e) {
                encryptLevel = 1;
            }

            // 解析部门和职位
            dpts = departmentService.getDptsByDeptName(dpts);
            grouprank = positionService.getPostsByDeptName(grouprank);

            User user = Optional.ofNullable(userService.findOneByUserCode(userCode)).orElseGet(User::new);
            if(BaseEntity.validPrimaryKey(user.getPkid())){
                continue;
            }
            user.setUserName(name);
            user.setNickname(name);
            // 人员拼音
            user.setUserNamePinyin(ChineseToSpellUtil.getFullSpell(name));
            // 人员账户
            user.setUserCode(userCode);
            user.setCompany(company);
            user.setDpts(dpts);
            user.setGrouprank(grouprank);
            user.setUserRank(userRank);
            // 人员手机号
            user.setPhone(phone);
            user.setEncryptLevel(encryptLevel);
            // 临时用户默认序号
            user.setSort(ConstKit.USER_SORT);

            if (StrUtil.isBlank(user.getCompany())) {
                user.setCompany(tenant.getName());
            }


            // 保存人员
            user.setUserPwd(StrUtil.isEmpty(user.getUserPwd()) ? userDefaultPassword : user.getUserPwd());
            userService.savenormalUser(user);
        }

        return new ResultBean();
    }


    /**
     * 检查手机号是否重复
     *
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/7/20 16:31
     */
    @PostMapping("/check/phone")
    public ResultBean checkPhone(@RequestBody JSONObject params) {

        String id = params.getString("id");
        String phone = params.getString("phone");

        if (!StringUtils.isEmpty(phone)) {

//            User findUser = new User();
//            findUser.setPhone(phone);
            User findUser = userService.getOne(new LambdaQueryWrapperX<User>()
                    .eq(User::getPhone, phone));

            if (findUser != null) {
                if (id == null) {
                    return error("手机号已被使用");
                }

                if (!id.equals(findUser.getPkid())) {
                    return error("手机号已被使用");
                }


            }
        }
        return success("");
    }

    /**
     * 人员名称生成拼音
     *
     * @param userName
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2021/6/22
     */
    @GetMapping("/generateThePinyin")
    public ResultBean generateThePinyin(String userName) {
        // 获取人员名称全拼
        String fullSpell = ChineseToSpellUtil.getFullSpell(userName);
        // 返回数据
        return new ResultBean(fullSpell);
    }

    /**
     * 人员账户添加验证重复，修改验证除当前id的人员重复
     *
     * @param user
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2021/6/22
     */
    @PostMapping("/validationCode")
    public ResultBean validationCode(@RequestBody User user) {

        if (StrUtil.isBlank(user.getUserCode())) {
            return error("请输入用户名");
        }
        boolean userCodeRepetition = userService.validateUserCodeRepetition(user.getUserCode(), user.getPkid());

        if (userCodeRepetition) {
            // 是则返回数据1
            return new ResultBean(1);
        } else {
            // 否则返回数据0
            return new ResultBean(0);
        }
    }

    /**
     * 获取当前会议室管理人员
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2023年1月31日15:07:57
     */
    @PostMapping("/getRoomAdmin")
    public ResultBean getRoomAdmin(@RequestBody JSONObject params) {

        String roomNo = params.getString("roomNo");

        //获取当前会议室的管理人员
//        RoomUserRel roomUserRel = new RoomUserRel();
//        roomUserRel.setRoomNo(roomNo);
        List<RoomUserRel> roomUserRels = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .eq(RoomUserRel::getRoomNo, roomNo));
        //过滤获取人员id列表
        List<String> userIds = roomUserRels.stream().map(RoomUserRel::getUserId).collect(Collectors.toList());
        //通过人员id获取人员信息
        List<User> userList = userService.findUserListByUserIds(userIds);
        return new ResultBean(userList);
    }

    @PostMapping("/test")
    public ResultBean test(@RequestBody JSONObject name) {
        return new ResultBean(name.toJSONString());
    }

    /**
     * 转发文件时的拦截接口
     * @return
     */
    @GetMapping("/getUser")
    public ResultBean getUser(){
        return new ResultBean("拦截到请求");
    }

    /**
     * 获取登录超过次数限制的用户列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author huyl
     * @date 2022-06-06
     */
    @PostMapping("/unbind-secure-login")
    public ResultBean getUnbindSecureLogin(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        // 当前登录人员id数据时
        String pkid = currSysUser().getPkid();
        Map<String, Object> condition = new HashMap<>();
        condition.put("outTime", "1");
        // 放入数据中
        condition.put("userId", pkid);
        IPage<User> result;
        result = userService.getUserByOutTime(condition, pageNo, pageSize);
        return new ResultBean(result);
    }

    @Log(title = "解绑登录超过次数限制的用户", event = LogEvent.edit, module = MenuEnum.USER_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.UserServiceImpl.changeUnbindSecureLoginLog")
    @PostMapping("/change-unbind-secure-login")
    public ResultBean changeUnbindSecureLogin(HttpServletRequest request, @RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        String userId = params.getString("userId");
        if (BaseEntity.validPrimaryKey(userId)) {
            result.setData(userService.updateUnbindSecureLogin(userId));
            result.setCode(0);
        } else {
            result.setMsg("缺少必要参数");
            result.setCode(1);
        }
        return result;
    }



    @PostMapping("languageList")
    public ResultBean languageList() {
        List<JSONObject> languageList = new ArrayList<>();
        UserLanguageEnum[] values = UserLanguageEnum.values();
        for (UserLanguageEnum value : values) {
            JSONObject languageJson = new JSONObject();
            languageJson.put("name", value.getName());
            languageJson.put("value", value.getValue());
            languageList.add(languageJson);
        }
        return new ResultBean(languageList);
    }

    /**
     * 修改用户状态
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2025-05-14 15:31
     */
    @Log(title = "修改用户状态", event = LogEvent.edit, module = MenuEnum.USER_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.UserServiceImpl.updateUserStatusLog")
    @PostMapping("updateStatus")
    public ResultBean updateStatus(@RequestBody JSONObject params) {
        List<String> userIds = Optional.ofNullable(params.getJSONArray("userIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        Integer status = params.getInteger("status");
        String authorizedRemark = params.getString("authorizedRemark");

        List<User> userList = new ArrayList<>();
        for (String userId : userIds) {
            User user = new User();
            user.setPkid(userId);
            user.setUserStatus(status);
            user.setAuthorizedRemark(authorizedRemark);
            userList.add(user);
        }
        userService.updateBatchById(userList);
        return success("操作成功");
    }

    /**
     * 批量授权用户
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2025-05-14 15:31
     */
    @PostMapping("batchAuthorize")
    public ResultBean batchAuthorize(@RequestBody JSONObject params) {
        Integer status = params.getInteger("status");
        String authorizedRemark = params.getString("authorizedRemark");
        userService.updateBatchAuthorize(status, authorizedRemark);
        return success("操作成功");
    }
}
