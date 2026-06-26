package com.deskmedia.business.param.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.entity.MeetingTemplate;
import com.deskmedia.business.meeting.service.MeetingDatumService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.mapper.ParamConfigBusinessMapper;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.enumer.MeetingUnitEnum;
import com.deskmedia.enumer.ParamConfigBusinessType;
import com.deskmedia.enumer.ShowNameMethod;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 业务参数配置
 *
 * @author chenjc
 * @date 2024/1/17 17:58
 */
@Service
public class ParamConfigBusinessServiceImpl extends BaseServiceImpl<ParamConfigBusinessMapper, ParamConfigBusiness> implements ParamConfigBusinessService {

    @Autowired
    private ParamConfigBusinessMapper paramConfigBusinessMapper;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private MeetingDatumService meetingDatumService;

    @Override
    public List<ParamConfigBusiness> findListByBusinessId(String businessId) {

        if (BaseEntity.invalidPrimaryKey(businessId)) {
            return new ArrayList<>();
        }

//        ParamConfigBusiness param = new ParamConfigBusiness();
//        param.setBusinessId(businessId);
        return super.list(new LambdaQueryWrapperX<ParamConfigBusiness>().eq(ParamConfigBusiness::getBusinessId, businessId));
    }

    @Override
    public List<ParamConfigBusiness> findList(String businessId, List<String> configNos) {

        if (CollUtil.isEmpty(configNos)) {
            return new ArrayList<>();
        }
        return paramConfigBusinessMapper.findAllByBusinessIdAndConfigNos(businessId, configNos);
    }

    @Override
    public List<ParamConfigBusiness> findList(List<String> businessIds, String configNo) {

        if (CollUtil.isEmpty(businessIds) || StrUtil.isBlank(configNo)) {
            return new ArrayList<>();
        }
        return paramConfigBusinessMapper.findAllByBusinessIdsAndConfigNo(businessIds, configNo);
    }

    @Override
    public ParamConfigBusiness findOne(String businessId, String configNo) {

        if (BaseEntity.invalidPrimaryKey(businessId)) {
            return null;
        }

        if (StrUtil.isBlank(configNo)) {
            return null;
        }

        return super.getOne(new LambdaQueryWrapperX<ParamConfigBusiness>().eq(ParamConfigBusiness::getBusinessId, businessId).eq(ParamConfigBusiness::getConfigNo, configNo));
    }

    @Override
    public String findValueOrEnumDefault(String businessId, BaseEnum<String, Object> baseEnum) {

        Enum enums = (Enum) baseEnum;
        ParamConfigBusiness configBusiness = this.findOne(businessId, enums.name());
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
    public void saveParamConfigBusiness(ParamConfigBusiness paramConfig) {

        if (BaseEntity.invalidPrimaryKey(paramConfig.getPkid())) {
            super.save(paramConfig);
        } else {
            super.updateById(paramConfig);
            //修改的是文件加解密配置
            if(MeetingParamConfig.DATUM_ENCRYPT_CONFIG.name().equals(paramConfig.getConfigNo())){
                List<MeetingDatum> meetingDatumList = meetingDatumService.lambdaQuery().eq(MeetingDatum::getMeetingId, paramConfig.getBusinessId()).list();
                meetingDatumService.deleteByIds(meetingDatumList.stream().map(MeetingDatum::getPkid).collect(Collectors.toSet()));
            }

        }
    }

    @Override
    public void createCopyMeetingTemplateParamConfig(String meetingTemplateId, String targetMeetingId) {

        //获取会议模板参数配置
        MeetingTemplate meetingTemplate = meetingTemplateService.getById(meetingTemplateId);
        if (meetingTemplate == null) {
            throw new OtherException("复制参数配置失败，未获取到会议模板");
        }
        //获取会议模板关联的模板会议的参数配置列表
        List<ParamConfigBusiness> templateMeetingParamConfigList = this.findListByBusinessId(meetingTemplate.getRelMeetingId());

        Date nowDate = new Date();
        String nowUserId = SystemContextHelper.getContextUser().getPkid();

        List<ParamConfigBusiness> targetMeetingParamConfigList = new ArrayList<>();
        for (ParamConfigBusiness paramConfigBusiness : templateMeetingParamConfigList) {
            //置空主键
            paramConfigBusiness.setPkid(null);
            //修改配置对应的业务id为目标会议
            paramConfigBusiness.setBusinessId(targetMeetingId);
            //重新设置公共属性
            paramConfigBusiness.setCreateTime(nowDate);
            paramConfigBusiness.setCreator(SystemContextHelper.getContextUser().getPkid());
            paramConfigBusiness.setUpdateTime(nowDate);
            paramConfigBusiness.setUpdater(nowUserId);
            targetMeetingParamConfigList.add(paramConfigBusiness);
        }

        super.saveBatch(targetMeetingParamConfigList);
    }


    @Override
    public void saveListBeforeDeduplication(List<ParamConfigBusiness> paramConfigBusinessList) {

        //假设集合中包含不同的业务配置
        Map<String, List<ParamConfigBusiness>> businessConfigGroup = paramConfigBusinessList.parallelStream().collect(Collectors.groupingBy(ParamConfigBusiness::getBusinessId));
        //库中已存在的配置
        List<ParamConfigBusiness> existParamConfigBusinessList = new ArrayList<>();
        businessConfigGroup.forEach((businessId, configList) -> {
            List<String> configNos = configList.parallelStream().map(ParamConfigBusiness::getConfigNo).collect(Collectors.toList());
            existParamConfigBusinessList.addAll(this.findList(businessId, configNos));
        });

        //每个业务已存在的配置项
        List<String> existBusinessConfigNo = existParamConfigBusinessList.stream().map(e -> e.getBusinessId().concat(e.getConfigNo())).collect(Collectors.toList());
        //将每个业务重复的配置删除
        paramConfigBusinessList.removeIf(a -> existBusinessConfigNo.contains(a.getBusinessId().concat(a.getConfigNo())));

        super.saveBatch(paramConfigBusinessList);
    }

    @Override
    public MeetingUnitEnum getMeetingUnitConfig(String meetingId) {

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            throw new OtherException("获取会议单位时，会议id不能为空");
        }

//        ParamConfigBusiness configBusinessParam = new ParamConfigBusiness();
//        configBusinessParam.setBusinessId(meetingId);
//        configBusinessParam.setBusinessType(ParamConfigBusinessType.meeting.getValue());
//        configBusinessParam.setConfigNo(MeetingParamConfig.MEETING_UNIT.name());
        ParamConfigBusiness paramConfigBusiness = Optional.ofNullable(super.getOne(new LambdaQueryWrapperX<ParamConfigBusiness>()
                        .eq(ParamConfigBusiness::getBusinessId, meetingId)
                        .eq(ParamConfigBusiness::getBusinessType, ParamConfigBusinessType.meeting.getValue())
                        .eq(ParamConfigBusiness::getConfigNo, MeetingParamConfig.MEETING_UNIT.name())))
                .orElseGet(ParamConfigBusiness::new);
        BaseEnum baseEnum = BaseEnum.getEnumByValue(MeetingUnitEnum.class, paramConfigBusiness.getConfigValue());
        if (baseEnum == null) {
            return MeetingUnitEnum.meeting;
        }
        return (MeetingUnitEnum) baseEnum;
    }

    @Override
    public ShowNameMethod getShowNameMethodConfig(String tenantId) {

        if (BaseEntity.invalidPrimaryKey(tenantId)) {
            throw new OtherException("获取名称显示方式时，租户id不能为空");
        }

//        ParamConfigBusiness configBusinessParam = new ParamConfigBusiness();
//        configBusinessParam.setBusinessId(tenantId);
//        configBusinessParam.setBusinessType(ParamConfigBusinessType.tenant.getValue());
//        configBusinessParam.setConfigNo(TenantParamConfig.SHOW_NAME_METHOD.name());
        ParamConfigBusiness paramConfigBusiness = super.getOne(new LambdaQueryWrapperX<ParamConfigBusiness>()
                .eq(ParamConfigBusiness::getBusinessId, tenantId)
                .eq(ParamConfigBusiness::getBusinessType, ParamConfigBusinessType.tenant.getValue())
                .eq(ParamConfigBusiness::getConfigNo, TenantParamConfig.SHOW_NAME_METHOD.name()));

        if (paramConfigBusiness == null || StrUtil.isBlank(paramConfigBusiness.getConfigValue())) {
            return ShowNameMethod.showNickname;
        }

        try {
            return ShowNameMethod.valueOf(paramConfigBusiness.getConfigValue());
        } catch (Exception e) {
            return ShowNameMethod.showNickname;
        }
    }

    @Override
    public void deleteAllByBusinessIdsAndConfigNos(Set<String> businessIds, Set<String> configNos) {

        if (CollUtil.isEmpty(businessIds)) {
            return;
        }

//        Weekend<ParamConfigBusiness> paramConfigBusinessWeekend = Weekend.of(ParamConfigBusiness.class);
//        WeekendCriteria<ParamConfigBusiness, Object> paramConfigBusinessObjectWeekendCriteria = paramConfigBusinessWeekend.weekendCriteria();
//        paramConfigBusinessObjectWeekendCriteria.andIn(ParamConfigBusiness::getBusinessId, businessIds);
        LambdaQueryWrapperX<ParamConfigBusiness> wrapperX = new LambdaQueryWrapperX<>();
        wrapperX.in(ParamConfigBusiness::getBusinessId, businessIds);
        if (CollUtil.isNotEmpty(configNos)) {
//            paramConfigBusinessObjectWeekendCriteria.andIn(ParamConfigBusiness::getConfigNo, configNos);
            wrapperX.in(ParamConfigBusiness::getConfigNo, configNos);
        }
        super.remove(wrapperX);
    }
}
