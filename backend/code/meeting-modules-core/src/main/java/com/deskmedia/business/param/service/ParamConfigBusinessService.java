package com.deskmedia.business.param.service;

import com.deskmedia.base.BaseEnum;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.enumer.MeetingUnitEnum;
import com.deskmedia.enumer.ShowNameMethod;

import java.util.List;
import java.util.Set;

/**
 * 业务参数配置
 * @author chenjc
 * @date 2024/1/17 17:58
 */
public interface ParamConfigBusinessService extends BaseService<ParamConfigBusiness> {

    List<ParamConfigBusiness> findListByBusinessId(String businessId);
    List<ParamConfigBusiness> findList(String businessId, List<String> configNos);
    List<ParamConfigBusiness> findList(List<String> businessIds, String configNo);

    ParamConfigBusiness findOne(String businessId, String configNo);
    
    /**
     * 根据业务id和配置参数枚举获取配置值，如果数据库中没有配置则返回枚举中指定的默认值
     * @param businessId
     * @param baseEnum
     * @return java.lang.String
     * @author chenjc
     * @date 2024-09-09 16:46
     */
    String findValueOrEnumDefault(String businessId, BaseEnum<String, Object> baseEnum);

    void saveParamConfigBusiness(ParamConfigBusiness paramConfig);

    /**
     * 将会议模板中会议参数配置，复制到目标会议中
     * @param meetingTemplateId 会议模板id
     * @param targetMeetingId 目标会议id
     * @return void
     * @author chenjc
     * @date 2024/1/18 18:57
     */
    void createCopyMeetingTemplateParamConfig(String meetingTemplateId, String targetMeetingId);


    /**
     * 保存业务参数配置，保存前检查如果有已存在的配置项则忽略重复的
     * @param paramConfigBusinessList
     * @return void
     * @author chenjc
     * @date 2024/3/16 9:40
     */
    void saveListBeforeDeduplication(List<ParamConfigBusiness> paramConfigBusinessList);


    /**
     * 获取会议单位 默认会议单位
     * @param meetingId
     * @return com.deskmedia.enumer.MeetingUnitEnum
     * @author chenjc
     * @date 2024/3/26 16:46
     */
    MeetingUnitEnum getMeetingUnitConfig(String meetingId);

    /**
     * 获取名称显示方式 默认显示昵称
     * @param tenantId
     * @return com.deskmedia.enumer.ShowNameMethod
     * @author chenjc
     * @date 2024-09-14 10:40
     */
    ShowNameMethod getShowNameMethodConfig(String tenantId);

    /**
     * 删除业务的相关配置项
     * @param businessIds
     * @param configNos 为空则删除全部配置
     * @return void
     * @author chenjc
     * @date 13/8/2024 11:09
     */
    void deleteAllByBusinessIdsAndConfigNos(Set<String> businessIds, Set<String> configNos);

}
