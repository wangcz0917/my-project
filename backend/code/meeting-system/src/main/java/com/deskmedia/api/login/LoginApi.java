package com.deskmedia.api.login;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.codec.Base64Encoder;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ByteUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.api.login.convert.AuthConvert;
import com.deskmedia.api.login.vo.AuthParamConfigReqVO;
import com.deskmedia.base.*;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.Menu;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.*;
import com.deskmedia.dto.EnumInfoDTO;
import com.deskmedia.dto.MenuDTO;
import com.deskmedia.entity.LicenseVerifyParam;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.UserStatus;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.mdmcontrol.MdmControlItemValueTypeEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.license.LicenseVerify;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.*;
import com.google.code.kaptcha.Producer;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.sql.Timestamp;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.deskmedia.utils.EnumInfoUtils.getEnumValueMap;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统登录
 *
 * @Author:yhb
 * @Date:2018/8/23 11:49
 */
@RestController
@RequestMapping
public class LoginApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(LoginApi.class);

    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.url}")
    private String uploadUrl;


    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private UserService userService;
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private Producer captchaProducer;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RoleUserService roleUserService;
    @Resource
    private RoleService roleService;
    @Resource
    private RoleMenuService roleMenuService;
    @Resource
    private MenuService menuService;
    @Resource
    private ParamConfigSystemService paramConfigSystemService;
    @Resource
    private ParamConfigBusinessService paramConfigBusinessService;
    @Resource
    private DepartmentService departmentService;
    @Autowired
    private ThreadPoolTaskScheduler autoUserUnlockThreadPool;

    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    /**
     * 登陆接口 授权码验证
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/3/12
     */
    //@Log(title = "登录操作", event = LogEvent.login, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/login")
    @PermitAll
    public ResultBean login(HttpServletRequest request, @RequestBody JSONObject params, HttpSession session) throws FileNotFoundException {

        long differDay = 0;
        String ipAdrress = IPAdrressUtil.getIpAdrress(request);

        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        boolean systemInitialized = paramConfigSystemService.findSystemInitialized();

        try {


            LicenseVerifyParam param = new LicenseVerifyParam();
            LicenseVerify licenseVerify = new LicenseVerify();


            //公钥别名
            param.setPublicAlias(ConstKit.LICENSE_PUBLIC_ALIAS);
            //公钥密码
            param.setStorePass(ConstKit.LICENSE_STORE_PASS);
            //公钥文件
            param.setPublicKeysStorePath(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
            //授权文件
            param.setLicensePath(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
            //下载临时文件到本地
            if (minioEnabled) {
                String publicKeysPath = uploadRoot + FilePathEnum.license_public_keys_file_path.getValue();
                String licensesPath = uploadRoot + FilePathEnum.license_private_keys_file_path.getValue();
                fileUtils.downMinioFile(publicKeysPath);
                fileUtils.downMinioFile(licensesPath);
                licenseVerify.install(param);
            }

            //校验证书是否有效
            Map<String, Object> verifyResult = licenseVerify.verify(param);

            //验证结果
            boolean result = MapUtil.getBool(verifyResult, "result");

            //到期时间
            Date expiryTime = MapUtil.get(verifyResult, "expiryTime", Date.class);
            if (!result) {

                return new ResultBean().setMsg("您的授权无效，请核查服务器是否取得授权或重新申请授权").setCode(ConstKit.LICENSE_ERROR_CODE);
            }

            //计算到期时间差 如果到期事件为空表示 无限期
            differDay = expiryTime == null ? Integer.MAX_VALUE : DateUtil.between(new Date(), expiryTime, DateUnit.DAY, false);

            if (differDay < 0) {

                return new ResultBean().setMsg("您的授权无效，请核查服务器是否取得授权或重新申请授权").setCode(ConstKit.LICENSE_ERROR_CODE);
            }

            // 授权有期限时检查服务器时间是否被回滚
            if (expiryTime != null) {
                LogCenter logCenter = logCenterService.getRecentLoginLog();
                Date nowDate = new Date();
                // 24小时的毫秒数
                long plusTime = 86400000;
                //上一次登录在期限前24小时之外可以随意修改时间
                if (logCenter != null && logCenter.getCreateTime().getTime() + plusTime > expiryTime.getTime() && logCenter.getCreateTime().getTime() > (nowDate.getTime() + 1000)) {
                    return new ResultBean().setMsg("服务器时间不正确，请设置正确").setCode(ConstKit.LICENSE_ERROR_CODE);
                }
            }


        } catch (Exception e) {
            throw new OtherException("授权验证失败", e);
        }

        String userName = params.getString("userName");
        String password = params.getString("password");
        String captchaKey = params.getString("captchaKey");
        String captchaText = params.getString("captchaText");

        password = Base64Decoder.decodeStr(password);

        if (StrUtil.isEmpty(userName)) {

            throw new OtherException("请输入用户名");
        }

        if (StrUtil.isEmpty(password)) {

            throw new OtherException("请输入密码");
        }

        SystemParamConfig.VerificationCodeConfig value = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.VERIFICATION_CODE)).map(e -> JSONObject.parseObject(e, SystemParamConfig.VerificationCodeConfig.class)).orElse(SystemParamConfig.VerificationCodeConfig.defaultConfig);

        // 若未开启校验码则直接跳过
        if (value.getIsOpenDrawing()) {
            if (StrUtil.isEmpty(captchaText)) {
                throw new OtherException("请输入验证码");
            }
            String storedCaptcha = stringRedisTemplate.opsForValue().get(captchaKey);
            if (StrUtil.isEmpty(storedCaptcha)) {
                throw new OtherException("验证码已过期");
            }
            if (value.getIsOpenStrongCheck()) {
                // 若开启强校验，则开启大小写验证
                if (!storedCaptcha.equals(captchaText)) {
                    throw new OtherException("验证码错误");
                }
            } else {
                // 否则只验证数字字母是否一致
                if (!storedCaptcha.equalsIgnoreCase(captchaText)) {
                    throw new OtherException("验证码错误");
                }
            }
        }

        String token;

        String msg;
        StringBuffer errorLogInfo = new StringBuffer("");
        User userByName = userService.findOneByUserCode(userName);
        try {

            UserDetails userDetails = userDetailsService.loadUserByUsername(userName);
            String userCode = userDetails.getUsername();
            User user = userService.findOneByUserCode(userDetails.getUsername());

            //获取用户成功，设置上下文用户和租户信息
            SystemContextHelper.setContextUser(userByName);
            SystemContextHelper.setContextTenant(new Tenant(userByName.getTenantId()));

            ParamConfigSystem configSystem = paramConfigSystemService.findOne(SystemParamConfig.SYSTEM_INITIALIZED_FLAG.name());
            if(!User.ADMIN_IDS.contains(user.getPkid()) && !BooleanUtil.toBoolean(configSystem.getConfigValue())){
                return error("初始化系统中，请联系管理员");
            }

            SystemParamConfig.LoginDeviceConfig loginDeviceConfig = null;

            if (User.DEFAULT_XT_ADMIN_ID.equals(user.getPkid())) {
                loginDeviceConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.XTADMIN_LOGIN_DEVICE_CONFIG), SystemParamConfig.LoginDeviceConfig.class);
            }
            if (User.DEFAULT_SQ_ADMIN_ID.equals(user.getPkid())) {
                loginDeviceConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.SQADMIN_LOGIN_DEVICE_CONFIG), SystemParamConfig.LoginDeviceConfig.class);
            }
            if (User.DEFAULT_SJ_ADMIN_ID.equals(user.getPkid())) {
                loginDeviceConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.SJADMIN_LOGIN_DEVICE_CONFIG), SystemParamConfig.LoginDeviceConfig.class);
            }

            if (loginDeviceConfig != null && systemLevelSwitch && systemInitialized) {

                boolean allowLogin = true;
                List<String> confineIpList = Arrays.asList(loginDeviceConfig.getDeviceIp().split(","));
                if(StrUtil.isNotBlank(loginDeviceConfig.getDeviceIp()) && !confineIpList.contains(ipAdrress)){
                    allowLogin = false;
                }

                Set<String> macAddresses = ServerInfoUtils.getInetAddresses().stream().map(ServerInfoUtils::getMacByInetAddress).collect(Collectors.toSet());
                Set<String> confineMacAddresses = new HashSet<>(Arrays.asList(loginDeviceConfig.getDeviceMac().split(",")));
                if(StrUtil.isNotBlank(loginDeviceConfig.getDeviceMac()) && !CollUtil.containsAny(confineMacAddresses, macAddresses)){
                    allowLogin = false;
                }

                if(!allowLogin){
                    errorLogInfo.append("用户：" + userName + "登录失败");
                    errorLogInfo.append(MessageFormat.format("    错误信息：登录设备不符合要求, 当前登录设备IP：{0}，当前登录MAC：{1}，限定设备IP：{2}。限定设备MAC：{3}。", ipAdrress, null, loginDeviceConfig.getDeviceIp(), loginDeviceConfig.getDeviceMac()));
                    logCenterService.insertLog(request, null, userByName.getPkid(), LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录失败", errorLogInfo.toString());
                    return error("登录失败，错误码：" + LoginFailCodeEnum.USER_DEVICE_DENY.getValue());
                }
            }

            //用户过期时间戳
            Long oldTimeStamp = 0L;
            if (user.getOutTime() != null) {
                oldTimeStamp = user.getOutTime().getTime();
            }
            Long lockMinutes = Long.parseLong(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_LOGIN_FAIL_LOCK_TIME));
            if(user.getUserStatus().equals(UserStatus.lock.getValue())){
                if (new Date().getTime() - oldTimeStamp < lockMinutes * 60 * 1000) {
                    errorLogInfo.append("用户：" + userName + "登录失败");
                    errorLogInfo.append("    错误信息：登录失败次数过多，请联系管理员解绑");
                    logCenterService.insertLog(request, null, userByName.getPkid(), LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录失败", errorLogInfo.toString());
                    return error("登录失败，错误码：" + LoginFailCodeEnum.USER_LOCK.getValue());
                }
                //超出锁定时间
                else{
                    user.setUserStatus(UserStatus.normal.getValue());
                }
            }

            if (!passwordEncoder.matches(password, userDetails.getPassword())) {

                Tenant tenant = new Tenant();
                tenant.setPkid(user.getTenantId());
                SystemContextHelper.setContextTenant(tenant);
                Integer integer = addFailNum(session, user, lockMinutes);
                if (integer < 0) {
                    errorLogInfo.append("用户：" + userName + "登录失败");
                    errorLogInfo.append("    错误信息：登录失败次数过多，请联系管理员解绑");
                    logCenterService.insertLog(request, null, userByName.getPkid(), LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录失败", errorLogInfo.toString());
                    // 第五次登录失败抛出的异常
                    return error("登录失败，错误码：" + LoginFailCodeEnum.USER_LOCK.getValue());
                } else {
                    errorLogInfo.append("用户：" + userName + "登录失败");
                    errorLogInfo.append("    错误信息：用户名或密码错误");
                    logCenterService.insertLog(request, null, userByName.getPkid(), LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录失败", errorLogInfo.toString());
                    // 前四次登录失败抛出的异常
                    return error("登录失败，错误码：" + LoginFailCodeEnum.USER_INCORRECT.getValue());
                }
            }

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            if (!UserStatus.normal.getValue().equals(user.getUserStatus())) {

                String errorMsg = "登录失败";
                Integer errorCode = null;

                if(UserStatus.authorizing.getValue().equals(user.getUserStatus())){
                    errorMsg = "账号待授权";
                    errorCode = LoginFailCodeEnum.USER_NOT_AUTHORIZING.getValue();
                }else if(UserStatus.unauthorized.getValue().equals(user.getUserStatus())){
                    errorMsg = "账号未授权";
                    errorCode = LoginFailCodeEnum.USER_NOT_AUTHORIZED.getValue();
                }else if(UserStatus.lock.getValue().equals(user.getUserStatus())){
                    errorMsg = "账号被锁定";
                    errorCode = LoginFailCodeEnum.USER_LOCK.getValue();
                }else if(UserStatus.disable.getValue().equals(user.getUserStatus())){
                    errorMsg = "账号被禁用";
                    errorCode = LoginFailCodeEnum.USER_DISABLE.getValue();
                }

                errorLogInfo.append("用户：" + userName + "登录失败");
                errorLogInfo.append("    错误信息：" + errorMsg);
                logCenterService.insertLog(request, null, userByName.getPkid(), LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录失败", errorLogInfo.toString());

                return error("登录失败，错误码：" + errorCode);
            }

            //获取登陆超时时间
            Long userLoginExpire = Integer.parseInt(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_LOGIN_EXPIRE)) * 60L * 1000L;
            String logBackupPath = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.LOG_BACKUP_PATH);
            String logBackupSize = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.LOG_BACKUP_SIZE);
            Map<String, Object> claims = new HashMap<>();
            claims.put("sub", userDetails.getUsername());
            claims.put("id", user.getPkid());
            claims.put("created", new Date());
            token = JwtUtils.generateToken(claims, userLoginExpire);

            if (StringUtils.isNotBlank(token)) {
                JSONObject info = new JSONObject();

                boolean pwdExpired = false;
                if(user.getPwdEditDate() != null){
                    long betweenedDay = DateUtil.betweenDay(user.getPwdEditDate(), new Date(), true);
                    ParamConfigSystem userPasswordExpire = paramConfigSystemService.findOne(SystemParamConfig.USER_PASSWORD_EXPIRE.name());
                    pwdExpired = betweenedDay > Long.parseLong(userPasswordExpire.getConfigValue());
                }else{
                    pwdExpired = true;
                }
                boolean logBackupSizeOver = false;
                if(User.DEFAULT_XT_ADMIN_ID.equals(user.getPkid())){
                    File file = new File(logBackupPath);
                    long freeSpace = file.getFreeSpace();
                    logBackupSizeOver = freeSpace < (Long.parseLong(logBackupSize) *  1024L * 1024L);
                }


                info.put("authCode", token);
                info.put("userName", user.getNickname());
                info.put("userId", user.getPkid());
                info.put("avatar", user.getAvatarPath());
                // 返回头像请求的地址前缀，附加访问ip地址数据
                info.put("uploadUrl", uploadUrl);
                // 把过期时间也传过去
                info.put("deadLine", differDay);
                info.put("userType", user.getUserType());
                //当前用户所属的租户id
                info.put("tenantId", user.getTenantId());
                info.put("encryptLevel", user.getEncryptLevel());
                info.put("pwdExpired", pwdExpired);
                info.put("logBackupSizeOver", logBackupSizeOver);

                // 登录成功则移除该用户的错误记录
                stringRedisTemplate.delete(userCode + "loginNumber");
                // 清空用户超时时间，并将锁定状态改为正常
                userService.updateUnbindSecureLogin(user.getPkid());
                errorLogInfo.append("用户：" + userName + "登录成功");
                logCenterService.insertLog(request, null, userByName.getPkid(), LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录成功", errorLogInfo.toString());
                return new ResultBean(info);

            } else {
                errorLogInfo.append("用户：" + userName + "登录失败");
                logCenterService.insertLog(request, null, userByName.getPkid(), LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录失败", errorLogInfo.toString());
                return error("登录失败");
            }

        } catch (OtherException e) {
            msg = e.getMessage();
            logger.error(msg, e);
        } catch (UsernameNotFoundException usernameNotFoundException) {
            errorLogInfo.append("用户：" + userName + "登录失败");
            errorLogInfo.append("    错误信息：账号不存在");
            logCenterService.insertLog(request, null, null, LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录失败", errorLogInfo.toString());
            msg = "登录失败，错误码：" + LoginFailCodeEnum.USER_NOT_EXIST.getValue();
        } catch (Exception e) {
            errorLogInfo.append("用户：" + userName + "登录失败");
            errorLogInfo.append("    错误信息：系统错误");
            logCenterService.insertLog(request, null, null, LogEvent.login, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "登录失败", errorLogInfo.toString());
            msg = "登录失败，系统错误，请联系管理员";
            logger.error(msg, e);
        } finally {
            if (minioEnabled) {
                File file = new File(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
                File newFile = new File(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
                if (file.isFile() && file.exists()) {
                    file.delete();
                }
                if (newFile.isFile() && newFile.exists()) {
                    newFile.delete();
                }
            }
        }

        throw new OtherException(msg);
    }

    // 记录用户登录错误次数
    public Integer addFailNum(HttpSession session, User user, Long lockMinutes) {
        // 从数据库中获取登录失败次数限制
        String loginNumber = paramConfigSystemService.findOne(SystemParamConfig.USER_LOGIN_FAIL_TIME.name()).getConfigValue();
        Integer retryMaxCount = (Integer) SystemParamConfig.USER_LOGIN_FAIL_TIME.getValue();
        int num = 0;

        // 默认使用redis
        if (true) {
            String s = stringRedisTemplate.opsForValue().get(user.getUserCode() + "loginNumber");
            JSONObject jsonObject = null;

            if (StrUtil.isBlank(s)) {
                jsonObject = new JSONObject();
            } else {
                jsonObject = JSONObject.parseObject(s);
                num = (int) jsonObject.get("num");
                if (null != loginNumber && !("").equals(loginNumber)) {
                    retryMaxCount = Integer.valueOf(loginNumber);
                }
                // 若错误次数达到 retryMaxCount 次，则将num重置并锁定用户
                if (retryMaxCount - num <= 1) {
                    num = 0;
                    user.setUserStatus(UserStatus.lock.getValue());
                    Date date = new Date();
                    user.setOutTime(new Timestamp(date.getTime()));
                    userService.updateById(user);
                    jsonObject.put("num", num);
                    stringRedisTemplate.opsForValue().set(user.getUserCode() + "loginNumber", jsonObject.toJSONString(), lockMinutes, TimeUnit.MINUTES);
                    return -1;
                }
            }
            jsonObject.put("num", num += 1);
            stringRedisTemplate.opsForValue().set(user.getUserCode() + "loginNumber", jsonObject.toJSONString(), lockMinutes, TimeUnit.MINUTES);

        } else {
            Object o = session.getServletContext().getAttribute(user.getUserCode());
            HashMap<String, Object> map = null;
            if (o == null) {
                map = new HashMap<String, Object>();
            } else {
                map = (HashMap<String, Object>) o;
                num = (int) map.get("num");
                if (null != loginNumber && !("").equals(loginNumber)) {
                    retryMaxCount = Integer.valueOf(loginNumber);
                }
                // 若错误次数达到 retryMaxCount 次，则将num重置并锁定用户
                if (retryMaxCount - num <= 1) {
                    num = 0;
                    user.setUserStatus(UserStatus.lock.getValue());
                    Date date = new Date();
                    user.setOutTime(new Timestamp(date.getTime()));
                    userService.updateById(user);
                    map.put("num", num);
                    session.getServletContext().setAttribute(user.getUserCode(), map);
                    return -1;
                }
            }
            map.put("num", num += 1);
            session.getServletContext().setAttribute(user.getUserCode(), map);
        }
        return num;
    }

    @PostMapping("/captcha")
    @PermitAll
    public ResultBean getCaptcha(HttpServletResponse response) throws IOException {
        JSONObject info = new JSONObject();

        // 生成UUID作为验证码的唯一标识符
        String captchaId = UUID.randomUUID().toString();

        // 生成验证码文本
        String capText = captchaProducer.createText();
        // 将验证码文本存储到Redis中，使用UUID作为key
        stringRedisTemplate.opsForValue().set(captchaId, capText, 300, TimeUnit.SECONDS);
        // 创建验证码图片
        BufferedImage bi = captchaProducer.createImage(capText);
        // 转换图片流
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(bi, "jpg", outputStream);
        Base64Encoder encoder = new Base64Encoder();
        String str = "data:image/jpeg;base64,"; // 固定图片url前缀
        String base64Image = str + encoder.encode(outputStream.toByteArray());

        info.put("captchaKey", captchaId);
        info.put("captchaImg", base64Image);
        return new ResultBean(info);
    }

    @PostMapping("/permissionInfo")
    public ResultBean permissionInfo() {
        User currSysUser = currSysUser();
        if (currSysUser == null) {
            return error("获取用户信息失败");
        }
        String deptNames = departmentService.getUserDepts(currSysUser.getPkid()).stream().map(Department::getName).collect(Collectors.joining(","));
        currSysUser.setDeptNames(deptNames);
        // 获取用户角色
        Set<String> roleIds = roleUserService.getRoleIdsByUserId(currSysUser.getPkid());
        if (CollectionUtil.isEmpty(roleIds)) {
            return new ResultBean(AuthConvert.INSTANCE.convert(currSysUser, Collections.emptySet(), Collections.emptySet(), Collections.emptyList()));
        }
        Set<String> roleCodes = roleService.listByIds(roleIds).stream().map(Role::getCode).collect(Collectors.toSet());
        // 获取用户权限
        // 1.3 获得菜单列表
        Set<String> menuIds = roleMenuService.getRoleMenuListByRoleId(roleIds);
        if (CollectionUtil.isEmpty(menuIds)) {
            return new ResultBean(AuthConvert.INSTANCE.convert(currSysUser, roleCodes, Collections.emptySet(), Collections.emptyList()));
        }
        MenuDTO menuDTO = new MenuDTO();
        menuDTO.setMenuIds(menuIds);
        menuDTO.setStatus(MenuStatusEnum.available.getValue());
        List<Menu> menuList = menuService.getMenuList(menuDTO);
        Set<String> permissionList = menuList.stream().map(Menu::getPermission).filter(permission -> !permission.isEmpty()).collect(Collectors.toSet());
        return new ResultBean(AuthConvert.INSTANCE.convert(currSysUser, roleCodes, permissionList, menuList));
    }

    /**
     * 登陆接口 授权码验证
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/3/12
     */
    @Log(title = "登录操作", event = LogEvent.login, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/login_user_code")
    @PermitAll
    public ResultBean loginByUserCode(@RequestBody JSONObject params) throws FileNotFoundException {

        long differDay = 0;

        try {

            LicenseVerifyParam param = new LicenseVerifyParam();

            //公钥别名
            param.setPublicAlias(ConstKit.LICENSE_PUBLIC_ALIAS);
            //公钥密码
            param.setStorePass(ConstKit.LICENSE_STORE_PASS);
            //公钥文件
            param.setPublicKeysStorePath(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
            //授权文件
            param.setLicensePath(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
            //下载临时文件到本地
            if (minioEnabled) {
                String publicKeysPath = uploadRoot + FilePathEnum.license_public_keys_file_path.getValue();
                String licensesPath = uploadRoot + FilePathEnum.license_private_keys_file_path.getValue();
                fileUtils.downMinioFile(publicKeysPath);
                fileUtils.downMinioFile(licensesPath);
            }
            LicenseVerify licenseVerify = new LicenseVerify();

            //校验证书是否有效
            Map<String, Object> verifyResult = licenseVerify.verify(param);

            //验证结果
            boolean result = MapUtil.getBool(verifyResult, "result");

            //到期时间
            Date expiryTime = MapUtil.get(verifyResult, "expiryTime", Date.class);
            if (!result) {

                return new ResultBean().setMsg("您的授权无效，请核查服务器是否取得授权或重新申请授权").setCode(ConstKit.LICENSE_ERROR_CODE);
            }

            //计算到期时间差 如果到期事件为空表示 无限期
            differDay = expiryTime == null ? Integer.MAX_VALUE : DateUtil.between(new Date(), expiryTime, DateUnit.DAY, false);

            if (differDay < 0) {

                return new ResultBean().setMsg("您的授权无效，请核查服务器是否取得授权或重新申请授权").setCode(ConstKit.LICENSE_ERROR_CODE);
            }

            // 授权有期限时检查服务器时间是否被回滚
            if (expiryTime != null) {
                LogCenter logCenter = logCenterService.getRecentLoginLog();
                Date nowDate = new Date();
                // 24小时的毫秒数
                long plusTime = 86400000;
                //上一次登录在期限前24小时之外可以随意修改时间
                if (logCenter != null && logCenter.getCreateTime().getTime() + plusTime > expiryTime.getTime() && logCenter.getCreateTime().getTime() > (nowDate.getTime() + 1000)) {
                    return new ResultBean().setMsg("服务器时间不正确，请设置正确").setCode(ConstKit.LICENSE_ERROR_CODE);
                }
            }


        } catch (Exception e) {
            throw new OtherException("授权验证失败", e);
        }

        String userCode = params.getString("userName");
        String tk = params.getString("token");
        if (StrUtil.isEmpty(userCode) || StrUtil.isEmpty(tk)) {
            throw new OtherException("参数为空！");
        }
        //tk= URLDecoder.decode(tk);
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);//获取年份
        int month = cal.get(Calendar.MONTH) + 1;//获取月份
        int day = cal.get(Calendar.DATE);//获取日
        String tk2 = userCode + ConstKit.HUIGUAN_OA_LOGIN_KEY + year + (month > 9 ? month : "0" + month) + (day > 9 ? day : "0" + day);
        //System.out.println("token:"+MD5Utils.md5(tk2));
        if (!tk.equals(MD5Utils.md5(tk2))) {
            throw new OtherException("不被允许！");
        }
        User userLogin = Optional.ofNullable(userService.findOneByUserCode(userCode)).orElseGet(User::new);
        if (userLogin == null || userLogin.getUserName() == null || userLogin.getUserPwd() == null) {
            throw new OtherException("账号不存在");
        }
        String userName = userLogin.getUserCode();
        String password = userLogin.getUserPwd();

        if (StrUtil.isEmpty(userName)) {

            throw new OtherException("请输入用户名");
        }

        if (StrUtil.isEmpty(password)) {

            throw new OtherException("请输入密码");
        }

        String token;

        String msg;

        try {

            UserDetails userDetails = userDetailsService.loadUserByUsername(userName);
            if (!passwordEncoder.matches(password, userDetails.getPassword())) {
                throw new OtherException("密码不正确");
            }
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            //获取登陆超时时间
            Long userLoginExpire = Integer.parseInt(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_LOGIN_EXPIRE)) * 60L * 1000L;

            User user = userService.findOneByUserCode(userCode);
            Map<String, Object> claims = new HashMap<>();
            claims.put("sub", userDetails.getUsername());
            claims.put("id", user.getPkid());
            claims.put("created", new Date());
            token = JwtUtils.generateToken(claims, userLoginExpire);

            if (StringUtils.isNotBlank(token)) {

                JSONObject info = new JSONObject();

                info.put("authCode", token);
                info.put("userName", user.getNickname());
                info.put("userId", user.getPkid());
                info.put("avatar", user.getAvatarPath());
                // 把过期时间也传过去
                info.put("deadLine", differDay);

                return new ResultBean(info);

            } else {
                throw new OtherException("登录失败");
            }

        } catch (OtherException e) {
            msg = e.getMessage();
        } catch (UsernameNotFoundException usernameNotFoundException) {
            msg = usernameNotFoundException.getMessage();
        } finally {
            if (minioEnabled) {
                File file = new File(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
                File newFile = new File(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
                if (file.isFile() && file.exists()) {
                    file.delete();
                }
                if (newFile.isFile() && newFile.exists()) {
                    newFile.delete();
                }
            }
        }

        throw new OtherException(msg);
    }

    @Log(title = "退出操作", event = LogEvent.login, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/logout")
    @PermitAll
    public ResultBean logout() {

        return new ResultBean();
    }

    /**
     * 上传激活码文件
     *
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/4/8
     */
    @PostMapping("uploadLicense")
    @PermitAll
    public ResultBean upload(@RequestParam(required = false) MultipartFile file) {

        //文件不能为空
        if (file == null) {
            throw new OtherException("文件不能为空");
        }
        try (InputStream inputStream = file.getInputStream()) {

            String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);

            //验证格式 只能是激活码类型的文件
            if (!Arrays.asList(FileUtils.LICENSE_EXTENSION).contains(ext)) {
                throw new OtherException("只能上传激活码类型的文件");
            }

            attachmentService.upload(inputStream, "lic", "license", uploadRoot + FilePathEnum.license_store_path.getValue());


            try {


                logger.info("++++++++ 开始安装证书 ++++++++");

                LicenseVerifyParam param = new LicenseVerifyParam();

                //公钥别名
                param.setPublicAlias(ConstKit.LICENSE_PUBLIC_ALIAS);
                //公钥密码
                param.setStorePass(ConstKit.LICENSE_STORE_PASS);
                //公钥文件
                param.setPublicKeysStorePath(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
                //授权文件
                param.setLicensePath(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
                //下载临时文件到本地
                if (minioEnabled) {
                    String publicKeysPath = uploadRoot + FilePathEnum.license_public_keys_file_path.getValue();
                    String licensesPath = uploadRoot + FilePathEnum.license_private_keys_file_path.getValue();
                    fileUtils.downMinioFile(publicKeysPath);
                    fileUtils.downMinioFile(licensesPath);
                }
                LicenseVerify licenseVerify = new LicenseVerify();
                //安装证书
                licenseVerify.install(param);

                logger.info("++++++++ 证书安装结束 ++++++++");

            } catch (Exception e) {

                throw new OtherException("重新安装证书失败", e);
            }

        } catch (OtherException otherException) {

            throw otherException;

        } catch (Exception e) {

            throw new OtherException("上传激活码类型的文件失败", e);
        }

        return new ResultBean();
    }

    @PostMapping("config")
    public ResultBean config(@RequestBody @Valid AuthParamConfigReqVO paramConfig) {

        if (CollectionUtil.isEmpty(paramConfig.getSystemConfigList()) && CollectionUtil.isEmpty(paramConfig.getBusinessConfigList())) {
            return error("参数配置不能为空");
        }

        List<ParamConfigSystem> paramConfigSystemList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(paramConfig.getSystemConfigList())) {
            // 获取系统参数配置
            paramConfigSystemList = paramConfigSystemService.findList(paramConfig.getSystemConfigList());
        }
        List<ParamConfigBusiness> paramConfigBusinessList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(paramConfig.getBusinessConfigList())) {
            for (AuthParamConfigReqVO.BusinessConfigVO businessConfigVO : paramConfig.getBusinessConfigList()) {
                paramConfigBusinessList.addAll(paramConfigBusinessService.findList(businessConfigVO.getBusinessId(), businessConfigVO.getConfigNos()));
            }
        }

        List<EnumInfoDTO> enumInfoDTOList = new ArrayList<>();
        //会议状态（meetingStatus）
        enumInfoDTOList.add(getEnumValueMap("meetingStatus", MeetingStatus.class));
        //议题状态（topicStatus）
        enumInfoDTOList.add(getEnumValueMap("topicStatus", MeetingTopicStatus.class));
        //投票状态（voteStatus）
        enumInfoDTOList.add(getEnumValueMap("voteStatus", VoteStatus.class));
        //投票类型（voteType）
        enumInfoDTOList.add(getEnumValueMap("voteType", VoteItemTypeEnum.class));
        //终端类型（nodeType）
        enumInfoDTOList.add(getEnumValueMap("nodeType", NodeTypeEnum.class));
        //呼叫状态（szoutStatus）
        enumInfoDTOList.add(getEnumValueMap("shoutStatus", ShoutStatus.class));
        //呼叫类型（shoutType）
        enumInfoDTOList.add(getEnumValueMap("shoutType", ShoutType.class));
        //文件格式类型（fileModel）
        enumInfoDTOList.add(getEnumValueMap("fileModel", FileFormatModel.class));
        //用户性别（userSex）
        enumInfoDTOList.add(getEnumValueMap("userSex", MeetingStatus.class));
        //切图结果（slicingResult）
        enumInfoDTOList.add(getEnumValueMap("slicingResult", MeetingStatus.class));
        //切图状态（cropStatus）
        enumInfoDTOList.add(getEnumValueMap("cropStatus", FileProcessStatusEnum.class));
        //文件操作限制（datumAllowOpt）
        enumInfoDTOList.add(getEnumValueMap("datumAllowOpt", DatumAllowOpt.class));
        //注册类型
        enumInfoDTOList.add(getEnumValueMap("clientType", ClientType.class));
        //会议提醒类型
        enumInfoDTOList.add(getEnumValueMap("remindType", NotificationMethod.class));
        //会议预约状态
        enumInfoDTOList.add(getEnumValueMap("meetingAppointStatus", MeetingAppointStatus.class));
        //会议审核状态状态
        enumInfoDTOList.add(getEnumValueMap("meetingAuditStatus", MeetingAuditStatus.class));
        //通知类型
        enumInfoDTOList.add(getEnumValueMap("noticeType", NoticeType.class));
        //热词类型
        enumInfoDTOList.add(getEnumValueMap("voiceHotWordType", VoiceHotWordType.class));
        //热词状态
        enumInfoDTOList.add(getEnumValueMap("voiceHotWordStatus", VoiceHotWordStatus.class));
        //平板运行系统枚举
        enumInfoDTOList.add(getEnumValueMap("runningSystemVersion", RunningSystemVersion.class));
        //用户类型枚举
        enumInfoDTOList.add(getEnumValueMap("userType", UserType.class));
        //拓展信息分组类型枚举
        enumInfoDTOList.add(getEnumValueMap("extendFieldUseType", ExtendFieldUseType.class));
        //拓展信息属性类型枚举
        enumInfoDTOList.add(getEnumValueMap("extendFieldDataType", ExtendFieldDataType.class));
        //业务参数配置类型
        enumInfoDTOList.add(getEnumValueMap("paramConfigBusinessType", ParamConfigBusinessType.class));
        //文件处理方式
        enumInfoDTOList.add(getEnumValueMap("fileProcessMethodEnum", FileProcessMethodEnum.class));
        //离线页面类型
        enumInfoDTOList.add(getEnumValueMap("offlinePageType", OfflinePageType.class));
        //终端操作系统枚举
        enumInfoDTOList.add(getEnumValueMap("nodeSystemEnum", NodeSystemEnum.class));
        //文件格式操作限制枚举
        enumInfoDTOList.add(getEnumValueMap("fileFormatLimitOpt", FileFormatLimitOpt.class));
        // mdm控制项值类型
        enumInfoDTOList.add(getEnumValueMap("mdmItemValueTypeEnum", MdmControlItemValueTypeEnum.class));
        // 会议室状态
        enumInfoDTOList.add(getEnumValueMap("boardRoomStatus", BoardRoomStatus.class));


        return new ResultBean(AuthConvert.INSTANCE.convert(paramConfigSystemList, paramConfigBusinessList, uploadUrl, enumInfoDTOList));
    }
}
