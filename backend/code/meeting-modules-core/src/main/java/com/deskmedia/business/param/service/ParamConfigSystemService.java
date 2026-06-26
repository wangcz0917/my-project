package com.deskmedia.business.param.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.param.entity.ParamConfigSystem;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 业务参数配置
 * @author chenjc
 * @date 2024/1/17 17:58
 */
public interface ParamConfigSystemService extends BaseService<ParamConfigSystem> {

    List<ParamConfigSystem> findList(Set<String> configNos);

    ParamConfigSystem findOne(String configNo);
    
    /**
     * 根据业务id和配置参数枚举获取配置值，如果数据库中没有配置则返回枚举中指定的默认值
     * @param baseEnum
     * @return java.lang.String
     * @author chenjc
     * @date 2024-09-09 16:46
     */
    String findValueOrEnumDefault(BaseEnum<String, Object> baseEnum);

    void saveParamConfigSystem(ParamConfigSystem paramConfig);

    void initializeDatabase();

    /**
     * 获取系统等级开关是否开启
     */
    boolean findSystemLevelSwitch();

    /**
     * 获取系统是否初始化完成
     */
    boolean findSystemInitialized();

    String getMeetingEncryptName(Integer targetValue);

    String getUserEncryptName(Integer targetValue);

    Integer getMeetingEncryptCode(String name);

    Integer getUserEncryptCode(String name);

    public Map<Integer, String> findSystemLevelConfigMap();
    public Map<Integer, String> findMeetingLevelConfigMap();
    public Map<Integer, String> findUserLevelConfigMap();

    public void updateSystemInitializedFlag();

    void authorize(ParamConfigSystem configBusiness);
}
