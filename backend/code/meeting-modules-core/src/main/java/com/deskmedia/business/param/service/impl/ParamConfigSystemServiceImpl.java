package com.deskmedia.business.param.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.deskmedia.base.*;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.mapper.ParamConfigSystemMapper;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.Menu;
import com.deskmedia.business.user.entity.RoleMenu;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.MenuService;
import com.deskmedia.business.user.service.RoleMenuService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.ParamConfigSystemAuthorizedStatus;
import com.deskmedia.enumer.UserStatus;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.DefaultRolePermissionEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.deskmedia.enumer.config.SystemParamConfig.SYSTEM_LEVEL;

/**
 * 业务参数配置
 *
 * @author chenjc
 * @date 2024/1/17 17:58
 */
@Slf4j
@Service
public class ParamConfigSystemServiceImpl extends BaseServiceImpl<ParamConfigSystemMapper, ParamConfigSystem> implements ParamConfigSystemService {

    @Autowired
    private ParamConfigSystemMapper paramConfigSystemMapper;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private UserService userService;
    @Autowired
    private MenuService menuService;
    @Autowired
    private RoleMenuService roleMenuService;

    @Override
    public List<ParamConfigSystem> findList(Set<String> configNos) {

        if (CollUtil.isEmpty(configNos)) {
            return new ArrayList<>();
        }

//        Weekend<ParamConfigSystem> paramConfigSystemWeekend = Weekend.of(ParamConfigSystem.class);
//        WeekendCriteria<ParamConfigSystem, Object> paramConfigSystemObjectWeekendCriteria = paramConfigSystemWeekend.weekendCriteria();
//        paramConfigSystemObjectWeekendCriteria.andIn(ParamConfigSystem::getConfigNo, configNos);
        return super.list(new LambdaQueryWrapperX<ParamConfigSystem>()
                .in(ParamConfigSystem::getConfigNo, configNos));
    }


    @Override
    public ParamConfigSystem findOne(String configNo) {
        if (StrUtil.isBlank(configNo)) {
            return null;
        }

//        ParamConfigSystem param = new ParamConfigSystem();
//        param.setConfigNo(configNo);
        return super.getOne(new LambdaQueryWrapperX<ParamConfigSystem>()
                .eq(ParamConfigSystem::getConfigNo, configNo));
    }

    @Override
    public String findValueOrEnumDefault(BaseEnum<String, Object> baseEnum) {

        Enum enums = (Enum) baseEnum;
        ParamConfigSystem configBusiness = this.findOne(enums.name());
        if (configBusiness == null) {
            if (baseEnum.getValue() == null) {
                return null;
            }
            return baseEnum.getValue().toString();
        }

        if (StrUtil.isBlank(configBusiness.getConfigValue())) {
            if (baseEnum.getValue() == null) {
                return null;
            }
            return baseEnum.getValue().toString();
        }

        return configBusiness.getConfigValue();
    }

    @Override
    public void saveParamConfigSystem(ParamConfigSystem paramConfig) {
        User contextUser = SystemContextHelper.getContextUser();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        ParamConfigSystem oldParamConfig = super.getById(paramConfig.getPkid());
        if (BaseEntity.invalidPrimaryKey(paramConfig.getPkid())) {
            super.save(paramConfig);
        } else {
            super.updateById(paramConfig);
        }

        if(paramConfig.getConfigNo().equals(SystemParamConfig.API_PARAM_EXPLAIN.name())){
            ConstKit.ApiParamExplainMap = JSONObject.parseObject(paramConfig.getConfigValue()).getInnerMap().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().toString()));
        }


        //记录操作日志
        SystemParamConfig systemParamConfig = SystemParamConfig.valueOf(paramConfig.getConfigNo());
        String configName = paramConfig.getConfigName();
        String newConfigValue = paramConfig.getConfigValue();
        String oldConfigValue = Optional.ofNullable(oldParamConfig).map(ParamConfigSystem::getConfigValue).orElse(null);
        //只针对需要授权的参数需要将参数转为中文，其余的参数不需要转换
        if(systemParamConfig.getNeedAuthorize()){
            newConfigValue = paramConfig.getAuthorizedValue();
            //将系统等级配置记录为中文
            if (paramConfig.getConfigNo().equals(SystemParamConfig.SYSTEM_LEVEL.name())) {
                Map<Integer, String> systemLevelConfigMap = paramConfigSystemService.findSystemLevelConfigMap();
                newConfigValue = systemLevelConfigMap.get(Integer.valueOf(newConfigValue));
                oldConfigValue = systemLevelConfigMap.get(Integer.valueOf(oldConfigValue));
            }
            else{
                newConfigValue = this.replaceJsonKey(newConfigValue);
                oldConfigValue = this.replaceJsonKey(oldConfigValue);
            }
        }
        String logMemo = MessageFormat.format("修改参数配置：{0}，原配置内容：{1}，新配置内容：{2}", configName, oldConfigValue, newConfigValue);
        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "修改参数配置", logMemo);

    }

    @Override
    public void initializeDatabase() {
        log.info("初始化基础数据，系统参数配置，开始");
        Map<String, ParamConfigSystem> existParamConfigSystemMap = super.list().parallelStream().collect(Collectors.toMap(ParamConfigSystem::getConfigNo, e -> e, (e1, e2) -> e1));
        List<ParamConfigSystem> addConfigList = new ArrayList<>();
        Stream.of(SystemParamConfig.values()).forEach(systemParamConfig -> {
            ParamConfigSystem existParamConfigSystem = existParamConfigSystemMap.get(systemParamConfig.name());
            if (existParamConfigSystem == null) {
                ParamConfigSystem addConfig = new ParamConfigSystem();
                addConfig.setConfigNo(systemParamConfig.name());
                addConfig.setConfigName(systemParamConfig.getName());
                addConfig.setConfigValue(Optional.ofNullable(systemParamConfig.getValue()).map(Object::toString).orElse(null));
                addConfig.setAuthorizedStatus(ParamConfigSystemAuthorizedStatus.normal.getValue());
                addConfigList.add(addConfig);
            }
        });
        super.saveBatch(addConfigList);
        log.info("初始化基础数据，系统参数配置，开始");
    }


    @Override
    public boolean findSystemLevelSwitch() {
        ParamConfigSystem configSystem = this.findOne(SystemParamConfig.SYSTEM_LEVEL_SWITCH.name());
        String configValue = configSystem.getConfigValue();
        if(StrUtil.isNotBlank(configValue)){
            return BooleanUtil.toBoolean(configValue);
        }
        return false;
    }

    @Override
    public boolean findSystemInitialized() {
        ParamConfigSystem configSystem = this.findOne(SystemParamConfig.SYSTEM_INITIALIZED_FLAG.name());
        String configValue = configSystem.getConfigValue();
        if(StrUtil.isNotBlank(configValue)){
            return BooleanUtil.toBoolean(configValue);
        }
        return false;
    }

    @Override
    public String getMeetingEncryptName(Integer targetValue) {
        ParamConfigSystem paramConfigSystem = this.findOne(SystemParamConfig.MEETING_LEVEL_CONFIG.name());
        String jsonStr = paramConfigSystem.getConfigValue();
        JSONObject jsonObject = JSON.parseObject(jsonStr);
        JSONArray optionsList = jsonObject.getJSONArray("levelConfigOptinosList");

        // 遍历查找对应的 optionName
        String optionName = "";
        for (int i = 0; i < optionsList.size(); i++) {
            JSONObject option = optionsList.getJSONObject(i);
            if (option.getInteger("optionValue") == targetValue) {
                optionName = option.getString("optionName");
                break;
            }
        }
        return optionName;
    }

    @Override
    public String getUserEncryptName(Integer targetValue) {
        ParamConfigSystem paramConfigSystem = this.findOne("USER_LEVEL_CONFIG");
        String jsonStr = paramConfigSystem.getConfigValue();
        JSONObject jsonObject = JSON.parseObject(jsonStr);
        JSONArray optionsList = jsonObject.getJSONArray("levelConfigOptinosList");

        // 遍历查找对应的 optionName
        String optionName = "";
        for (int i = 0; i < optionsList.size(); i++) {
            JSONObject option = optionsList.getJSONObject(i);
            if (option.getInteger("optionValue") == targetValue) {
                optionName = option.getString("optionName");
                break;
            }
        }
        return optionName;
    }

    @Override
    public Integer getMeetingEncryptCode(String name) {
        ParamConfigSystem paramConfigSystem = this.findOne(SystemParamConfig.MEETING_LEVEL_CONFIG.name());
        String jsonStr = paramConfigSystem.getConfigValue();
        JSONObject jsonObject = JSON.parseObject(jsonStr);
        JSONArray optionsList = jsonObject.getJSONArray("levelConfigOptinosList");

        Integer value = null;
        for (int i = 0; i < optionsList.size(); i++) {
            JSONObject option = optionsList.getJSONObject(i);
            if (Objects.equals(option.getString("optionName"), name)) {
                value = option.getInteger("optionValue");
                break;
            }
        }
        return value;
    }

    @Override
    public Integer getUserEncryptCode(String name) {
        ParamConfigSystem paramConfigSystem = this.findOne("USER_LEVEL_CONFIG");
        String jsonStr = paramConfigSystem.getConfigValue();
        JSONObject jsonObject = JSON.parseObject(jsonStr);
        JSONArray optionsList = jsonObject.getJSONArray("levelConfigOptinosList");

        Integer value = null;
        for (int i = 0; i < optionsList.size(); i++) {
            JSONObject option = optionsList.getJSONObject(i);
            if (Objects.equals(option.getString("optionName"), name)) {
                value = option.getInteger("optionValue");
                break;
            }
        }
        return value;
    }




    @Override
    public Map<Integer, String> findSystemLevelConfigMap() {
        //获取系统密级配置数据
        Map<Integer, String> systemLevelMap = JSONObject.parseObject(this.findValueOrEnumDefault(SystemParamConfig.SYSTEM_LEVEL_CONFIG), SystemParamConfig.SystemLevelConfig.class).getLevelConfigOptinosList().stream().collect(Collectors.toMap(SystemParamConfig.SystemLevelOptionConfig::getOptionValue, SystemParamConfig.SystemLevelOptionConfig::getOptionName));
        return  systemLevelMap;
    }

    @Override
    public Map<Integer, String> findMeetingLevelConfigMap() {
        //获取系统密级配置数据
        Map<Integer, String> meetingLevelMap = JSONObject.parseObject(this.findValueOrEnumDefault(SystemParamConfig.MEETING_LEVEL_CONFIG), SystemParamConfig.MeetingLevelConfig.class).getLevelConfigOptinosList().stream().collect(Collectors.toMap(SystemParamConfig.MeetingLevelOptionConfig::getOptionValue, SystemParamConfig.MeetingLevelOptionConfig::getOptionName));
        return  meetingLevelMap;
    }

    @Override
    public Map<Integer, String> findUserLevelConfigMap() {

        //获取会议密级配置数据
        Map<Integer, String> userLevelMap = JSONObject.parseObject(this.findValueOrEnumDefault(SystemParamConfig.USER_LEVEL_CONFIG), SystemParamConfig.UserLevelConfig.class).getLevelConfigOptinosList().stream().collect(Collectors.toMap(SystemParamConfig.UserLevelOptionConfig::getOptionValue, SystemParamConfig.UserLevelOptionConfig::getOptionName));
        return  userLevelMap;
    }

    @Override
    public void authorize(ParamConfigSystem paramConfig) {
        User contextUser = SystemContextHelper.getContextUser();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        ParamConfigSystem oldParamConfig = super.getById(paramConfig.getPkid());

        this.updateById(paramConfig);
        //系统等级开关参数关闭时将所有需要审核的参数设置为通过，并设置系统初始化完成
        if (SystemParamConfig.SYSTEM_LEVEL_SWITCH.name().equals(paramConfig.getConfigNo()) && !BooleanUtil.toBoolean(paramConfig.getConfigValue())) {
            List<String> needAuthorizeParamName = Arrays.stream(SystemParamConfig.values()).filter(e -> e.getNeedAuthorize() != null && e.getNeedAuthorize()).map(e -> e.name()).collect(Collectors.toList());
            super.update(new LambdaUpdateWrapper<ParamConfigSystem>().set(ParamConfigSystem::getAuthorizedStatus, ParamConfigSystemAuthorizedStatus.normal.getValue()).set(ParamConfigSystem::getAuthorizedValue, null).in(ParamConfigSystem::getConfigNo, needAuthorizeParamName));
        }
        this.updateSystemInitializedFlag();

        //记录操作日志
        SystemParamConfig systemParamConfig = SystemParamConfig.valueOf(paramConfig.getConfigNo());
        String configName = paramConfig.getConfigName();
        String newConfigValue = paramConfig.getConfigValue();
        String oldConfigValue = Optional.ofNullable(oldParamConfig).map(ParamConfigSystem::getConfigValue).orElse(null);
        //只针对需要授权的参数需要将参数转为中文，其余的参数不需要转换
        if(systemParamConfig.getNeedAuthorize()){
            //将系统等级配置记录为中文
            if (paramConfig.getConfigNo().equals(SystemParamConfig.SYSTEM_LEVEL.name())) {
                Map<Integer, String> systemLevelConfigMap = paramConfigSystemService.findSystemLevelConfigMap();
                newConfigValue = systemLevelConfigMap.get(Integer.valueOf(newConfigValue));
                oldConfigValue = systemLevelConfigMap.get(Integer.valueOf(oldConfigValue));
            }
            else{
                newConfigValue = this.replaceJsonKey(newConfigValue);
                oldConfigValue = this.replaceJsonKey(oldConfigValue);
            }
        }
        String authorizedStatusText = ParamConfigSystemAuthorizedStatus.getStatusStr(paramConfig.getAuthorizedStatus());
        String logMemo = MessageFormat.format("参数授权：参数名{0}，授权状态：{1}，授权意见：{2}，原配置内容：{3}，新配置内容：{4}", configName, authorizedStatusText, paramConfig.getAuthorizedRemark(), oldConfigValue, newConfigValue);
        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.SYSTEM_MANAGE.getPermission(), "参数授权", logMemo);

    }

    public void updateSystemInitializedFlag(){

        //验证系统参数是否初始化完成
        long uninitializedParamCount = super.lambdaQuery().in(ParamConfigSystem::getConfigNo, Stream.of(SystemParamConfig.values()).filter(SystemParamConfig::getNeedAuthorize).map(SystemParamConfig::name).collect(Collectors.toList())).list().stream().filter(e -> !ParamConfigSystemAuthorizedStatus.normal.getValue().equals(e.getAuthorizedStatus())).count();
        if(uninitializedParamCount > 0){
            return;
        }

        ParamConfigSystem configSystem = this.findOne(SystemParamConfig.SYSTEM_INITIALIZED_FLAG.name());
        configSystem.setConfigValue(Boolean.toString(true));
        super.updateById(configSystem);
        //如果关闭系统等级则将admin禁用，同时为系统管理员开放常用参数配置
        boolean systemLevelSwitch = this.findSystemLevelSwitch();
        if(!systemLevelSwitch){
            userService.update(new LambdaUpdateWrapper<User>().set(User::getUserStatus, UserStatus.disable.getValue()).eq(User::getPkid, User.DEFAULT_SUPER_ADMIN_ID));
            List<String> allowXtadminMenuPermissions = Arrays.asList(MenuEnum.CONFIG_MANAGE_BASE, MenuEnum.CONFIG_MANAGE_WEBSOCKET, MenuEnum.CONFIG_MANAGE_TCP, MenuEnum.CONFIG_MANAGE_COM, MenuEnum.CONFIG_MANAGE_WIFI_BASE_STATION, MenuEnum.CONFIG_MANAGE_CLIENT).stream().map(MenuEnum::getPermission).collect(Collectors.toList());
            List<Menu> MenuList = menuService.lambdaQuery().in(Menu::getPermission, allowXtadminMenuPermissions).list();
            Set<String> xtadminExistMenuIds = roleMenuService.lambdaQuery().eq(RoleMenu::getRoleId, DefaultRolePermissionEnum.xt_admin.getId()).list().stream().map(RoleMenu::getMenuId).collect(Collectors.toSet());
            List<RoleMenu> roleMenuList = MenuList.stream().filter(e -> !xtadminExistMenuIds.contains(e.getPkid())).map(e -> new RoleMenu().setRoleId(DefaultRolePermissionEnum.xt_admin.getId()).setMenuId(e.getPkid())).collect(Collectors.toList());
            roleMenuService.saveBatch(roleMenuList);
        }

    }

    /**
     * 将参数配置内容解释为中文信息
     * @date 2025-06-20 15:46
     */
    private String replaceJsonKey(String configValue){

        //针对部分JSON结构配置，需将key译为中文
        try{

            for (String key : ConstKit.ApiParamExplainMap.keySet()) {
                configValue = configValue.replaceAll(key, ConstKit.ApiParamExplainMap.get(key));
            }
            return configValue;
        }catch (Exception e){
        }
        return configValue;
    }
}
