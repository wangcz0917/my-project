package com.deskmedia.api.external;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.ChineseToSpellUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description:  参会人员对接接口
 *
 * @Author:zhouxiong
 * @Date:2022年6月16日16:47:36
 */
@Slf4j
@RestController
@RequestMapping("/external/consumer")
public class ExternalUserApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(ExternalUserApi.class);

    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private UserService userService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;


    /**
     * 保存人员
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/27
     */
    @PostMapping("/save")
    public ResultBean savenormalUser(@RequestBody JSONObject params) {
        logger.info("OA创建人员接口传入参数：" + params);
        //对接方人员id
        String userGuid = params.getString("userGuid");
        //人员账号
        String userCode = params.getString("userCode");
        //人员名称
        String userName = params.getString("userName");
        //人员昵称
        String nickName = userName;
        //人员密码
        String password = params.getString("password");
        //人员邮箱
        String email = params.getString("email");
        //人员公司名称
        String company = params.getString("company");
        //人员职位名称
        String userRank = params.getString("userRank");
        //人员性别
        Integer userSex = params.getInteger("userSex");
        //电话号码
        String phone = params.getString("phone");
        //人员拼音
        String userNamePinyin = ChineseToSpellUtil.getFullSpell(userName);
        //人员序号
        Integer sort = Optional.ofNullable(params.getInteger("sort")).orElse(User.DEFAULT_USER_SORT);
        //人员密匙
        Integer encryptLevel = null;
        //部门接入方id
        String deptGuids = params.getString("deptGuids");
        //席媒部门id
        List<String> deptPkids = new ArrayList<>();
        //席媒部门id字符串
        String deptPkidStr = "";

        //表单验证规则
        String specialStr = "[\\u4E00-\\u9FFF]+";
        String specialStr1 = "[`~!@#$%^&*()_+<>?:\"{},.\\/;'\\[\\]]";
        String specialStr2 = "[·！#￥（——）：；“”‘、，|《。》？、【】\\[\\]]";
        String specialStr3 = "[·！#￥（——）：；“”‘、，|《。》？、【】\\[\\]]";

        //判断条件
        if (StringUtils.isEmpty(userGuid)) {
            return error("未获取到对接方人员id！");
        } else {
            //人员信息
            User oldUser = userService.getOne(new LambdaQueryWrapperX<User>().eq(User::getExternalKey, userGuid));
            if (oldUser != null) {
                return error("已存在当前对接人员id的人员！");
            }
        }

        //人员账号条件判断
        if (StringUtils.isEmpty(userCode)) {
            return error("未获取到人员账号！");
        } else {
            //人员信息
            User oldUser = userService.getOne(new LambdaQueryWrapperX<User>().eq(User::getUserCode, userCode));
            if (oldUser != null) {
                return error("已存在当前人员账号的人员！");
            }
            if (Pattern.compile(specialStr).matcher(userCode).find()) {
                return error("账户中不能含有汉字！");
            }
            if (userCode.length() > 15) {
                return error("人员账号最多为15个字符");
            }
            if (Pattern.compile(specialStr1).matcher(userCode).find() || Pattern.compile(specialStr2).matcher(userCode).find()) {
                return error("人员账号不能包含特殊字符！");
            }
        }

        if (StringUtils.isEmpty(userName)) {
            return error("未获取到人员名称！");
        } else {

            //是否已存在指定昵称的用户
            Long count = userService.lambdaQuery().eq(User::getNickname, userName).count();
            if (count != 0) {
                //默认在昵称后添加序号
                nickName = nickName + count;
            }
            if (userName.length() > 15) {
                return error("人员名称最多为15个字符");
            }
            if (Pattern.compile(specialStr1).matcher(userName).find() || Pattern.compile(specialStr2).matcher(userName).find()) {
                return error("人员名称不能包含特殊字符！");
            }
        }

        if (StringUtils.isEmpty(phone)) {
            return error("未获取到人员手机号！");
        } else {
            //人员信息
            User oldUser = userService.getOne(new LambdaQueryWrapperX<User>().eq(User::getPhone, phone));
            if (oldUser != null) {
                return error("手机号已被使用！");
            }
        }

        if (StringUtils.isNotEmpty(password) && password.length() < 6) {
            return error("人员密码最少6位！");
        }

        if(sort > User.DEFAULT_USER_SORT){
            return error("用户最大序号为9999");
        }

        //部门信息判断
        if (StringUtils.isNotEmpty(deptGuids)) {

            String[] deptGuidList = deptGuids.split(",");

            //循环查找部门，若不存在对应部门直接返回报错信息
            for (int i = 0; i < deptGuidList.length; i++) {

                Department department = departmentService.getOne(new LambdaQueryWrapperX<Department>().eq(Department::getExternalKey, deptGuidList[i]));
                if (department == null) {
                    return error("未查询到对应部门id的部门信息");
                }

                //部门校验通过后获取席媒部门id
                deptPkids.add(department.getPkid());
            }
        }

        if (CollectionUtil.isNotEmpty(deptPkids)) {
            deptPkidStr = String.join(",", deptPkids);
        }




        //人员信息
        User user = new User();
        user.setExternalKey(userGuid);
        user.setUserCode(userCode);
        user.setUserName(userName);
        user.setNickname(nickName);
        user.setEmail(email);
        user.setCompany(company);
        user.setUserRank(userRank);
        user.setUserSex(userSex);
        user.setPhone(phone);
        user.setUserSort(sort);
        user.setEncryptLevel(encryptLevel);
        user.setUserPwd(password);
        user.setUserNamePinyin(userNamePinyin);
        user.setDpts(deptPkidStr);
        user.setSort(StrUtil.replace(User.DEFAULT_SORT, 8, 12, String.format(User.USER_TOTAL_SORT_FORMAT, sort)));

        user = userService.saveExternalnormalUser(user);
        return new ResultBean(user.getExternalKey());
    }

    /**
     * 修改人员
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/27
     */
    @PostMapping("/update")
    public ResultBean updatenormalUser(@RequestBody JSONObject params) {
        logger.info("OA修改人员接口传入参数：" + params);
        //对接方人员id
        String userGuid = params.getString("userGuid");
        //人员账号
        String userCode = params.getString("userCode");
        //人员名称
        String userName = params.getString("userName");
        String nickName = userName;
        //人员密码
        String password = params.getString("password");
        //人员邮箱
        String email = params.getString("email");
        //人员公司名称
        String company = params.getString("company");
        //人员职位名称
        String userRank = params.getString("userRank");
        //人员性别
        Integer userSex = params.getInteger("userSex");
        //电话号码
        String phone = params.getString("phone");
        //人员拼音
        String userNamePinyin = ChineseToSpellUtil.getFullSpell(userName);
        //人员序号
        Integer sort = params.getInteger("sort");
        //人员密匙
        Integer encryptLevel = null;
        //部门接入方id
        String deptGuids = params.getString("deptGuids");
        //席媒部门id
        List<String> deptPkids = new ArrayList<>();
        //席媒部门id字符串
        String deptPkidStr = "";

        //表单验证规则
        String specialStr = "[\\u4E00-\\u9FFF]+";
        String specialStr1 = "[`~!@#$%^&*()_+<>?:\"{},.\\/;'\\[\\]]";
        String specialStr2 = "[·！#￥（——）：；“”‘、，|《。》？、【】\\[\\]]";
        String specialStr3 = "[·！#￥（——）：；“”‘、，|《。》？、【】\\[\\]]";


        //人员信息
        User user = new User();

        //判断条件
        if (StringUtils.isEmpty(userGuid)) {
            return error("未获取到对接方人员id！");
        } else {
            //人员信息
            user.setExternalKey(userGuid);
            user = userService.getOne(new LambdaQueryWrapperX<User>()
                    .eq(User::getExternalKey, userGuid));
            if (user == null) {
                return error("不存在当前对接人员id的人员！");
            }
        }

        if(sort != null){
            if(sort > User.DEFAULT_USER_SORT){
                return error("用户最大序号为9999");
            }
            user.setSort(StrUtil.replace(Optional.ofNullable(user.getSort()).orElse(User.DEFAULT_SORT), 8, 12, String.format(User.USER_TOTAL_SORT_FORMAT, sort)));
        }

        //人员账号条件判断
        if (StringUtils.isNotBlank(userCode)) {

            //是否已存在指定昵称的用户
            Long count = userService.lambdaQuery().eq(User::getNickname, userName).count();
            if (count != 0) {
                //默认在昵称后添加序号
                nickName = nickName + count;
            }
            if (Pattern.compile(specialStr).matcher(userCode).find()) {
                return error("账户中不能含有汉字！");
            }
            if (userCode.length() > User.USER_CODE_MAX_LENGTH) {
                return error("人员账号最多为15个字符");
            }
            if (Pattern.compile(specialStr1).matcher(userCode).find() || Pattern.compile(specialStr2).matcher(userCode).find()) {
                return error("人员账号不能包含特殊字符！");
            }

        }

        if (StringUtils.isEmpty(userName)) {
            return error("未获取到人员名称！");
        } else {
            //人员信息
            User oldUser = new User();
            oldUser = userService.findUserByNickName(userName);
            if (oldUser != null && !oldUser.getExternalKey().equals(userGuid)) {
                return error("已存在当前人员名称的人员！");
            }
            if (userName.length() > User.USER_NAME_MAX_LENGTH) {
                return error("人员名称最多为15个字符");
            }
            if (Pattern.compile(specialStr1).matcher(userName).find() || Pattern.compile(specialStr2).matcher(userName).find()) {
                return error("人员名称不能包含特殊字符！");
            }
        }

        if (StringUtils.isEmpty(phone)) {
            return error("未获取到人员手机号！");
        } else {
            //人员信息
            User oldUser = userService.getOne(new LambdaQueryWrapperX<User>().eq(User::getPhone, phone));
            if (oldUser != null && !oldUser.getExternalKey().equals(userGuid)) {
                return error("手机号已被使用！");
            }
        }

        if (StringUtils.isNotEmpty(password) && password.length() < User.USER_CODE_MIN_LENGTH) {
            return error("人员密码最少6位！");
        }

        //部门信息判断
        if (StringUtils.isNotEmpty(deptGuids)) {

            String[] deptGuidList = deptGuids.split(",");

            //循环查找部门，若不存在对应部门直接返回报错信息
            for (int i = 0; i < deptGuidList.length; i++) {

                Department department = departmentService.getOne(new LambdaQueryWrapperX<Department>().eq(Department::getExternalKey, deptGuidList[i]));
                if (department == null) {
                    return error("未查询到对应部门id的部门信息");
                }

                //部门校验通过后获取席媒部门id
                deptPkids.add(department.getPkid());
            }
        }

        if (CollectionUtil.isNotEmpty(deptPkids)) {
            deptPkidStr = String.join(",", deptPkids);
        }


        if(StrUtil.isNotBlank(userCode)){
            user.setUserCode(userCode);
        }


        user.setUserName(userName);
        user.setNickname(nickName);
        user.setEmail(email);
        user.setCompany(company);
        user.setUserRank(userRank);
        user.setUserSex(userSex);
        user.setPhone(phone);
        user.setEncryptLevel(encryptLevel);
        user.setUserPwd(password);
        user.setUserNamePinyin(userNamePinyin);
        user.setDpts(deptPkidStr);

        user = userService.saveExternalnormalUser(user);
        return new ResultBean(user.getExternalKey());
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 查找人员
     *
     * @Author:zhouxiong
     * @Date:2022年6月27日16:43:54
     */
    @PostMapping("/info")
    public ResultBean getConsumerInfo(@RequestBody JSONObject params) {
        logger.info("OA查找人员信息接口传入参数：" + params);
        //人员对接接口修改
        String userGuid = params.getString("userGuid");
        //人员名称
        String userName = params.getString("userName");

        //参训参数
        Map<String, Object> param = new HashMap<>();

        param.put("userGuid", userGuid);
        param.put("userName", userName);
        param.put("userStatus", UserStatus.normal.getValue());
        param.put("userTypes", UserType.normal.getValue());

        List<User> users = userService.findExternalUser(param);

        //返回接口
        JSONArray result = new JSONArray();

        if (CollectionUtil.isNotEmpty(users)) {
            for (User user : users) {
                JSONObject userInfo = new JSONObject();

                userInfo.put("userGuid", user.getExternalKey());
                userInfo.put("userName", user.getNickname());
                userInfo.put("phone", user.getPhone());
                userInfo.put("userSex", user.getUserSex());
                userInfo.put("sort", User.getRealUserSort(user.getSort()));
                userInfo.put("email", user.getEmail());
                userInfo.put("company", user.getCompany());
                userInfo.put("userRank", user.getUserRank());
                userInfo.put("pkid", user.getPkid());

                result.add(userInfo);
            }
        }
        return new ResultBean(result);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除人员
     *
     * @Author:zhouxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/delete")
    public ResultBean deleteMeetingTopicByID(@RequestBody JSONObject params) {
        logger.info("OA删除人员接口传入参数：" + params);

        //接入人员id
        List<String> userGuids = null;
        //无纸化人员
        Set<String> userIds = null;
        try{
            userGuids = Optional.ofNullable(params.getJSONArray("userGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
            userIds = userService.lambdaQuery().in(User::getExternalKey, userGuids).list().stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        }catch (Exception e){
            throw new OtherException("请检查参数是否正确。", e);
        }
        userService.deleteByIds(userIds);
        return new ResultBean().setMsg("删除成功！");
    }


}

