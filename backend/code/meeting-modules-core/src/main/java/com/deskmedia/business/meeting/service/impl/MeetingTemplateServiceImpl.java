package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.mdmcontrol.service.MdmControlMeetingRelService;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.mapper.MeetingTemplateMapper;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.navigation.entity.Navigation;
import com.deskmedia.business.navigation.entity.NavigationSetting;
import com.deskmedia.business.navigation.service.NavigationService;
import com.deskmedia.business.navigation.service.NavigationSettingService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.dto.MeetingTemplateDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.UUIDUtils;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class MeetingTemplateServiceImpl extends BaseServiceImpl<MeetingTemplateMapper, MeetingTemplate> implements MeetingTemplateService {

    @Autowired
    private MeetingTemplateMapper meetingTemplateMapper;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private ExtendFieldGroupService extendFieldGroupService;
    @Autowired
    private ExtendFieldGroupRelationService extendFieldGroupRelationService;
    @Autowired
    private MeetingTemplateExtendRelationService meetingTemplateExtendRelationService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private MeetingTemplatePrincipalService meetingTemplatePrincipalService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MdmControlMeetingRelService mdmControlMeetingRelService;
    @Autowired
    private NavigationService navigationService;
    @Autowired
    private NavigationSettingService navigationSettingService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private MeetingLayoutTempService meetingLayoutTempService;


    @Override
    public IPage<MeetingTemplate> findMeetingTemplatePage(Map<String, Object> sqlParams, int pageNo, Integer pageSize) {
        IPage<MeetingTemplate> page = new Page<>(pageNo, pageSize);
        return meetingTemplateMapper.findMeetingTemplateListByParams(page, sqlParams);
    }

    @Override
    public List<MeetingTemplate> findMeetingTemplateListByParams(Map<String, Object> sqlParams) {
        IPage<MeetingTemplate> page = new Page<>(1, -1);
        return meetingTemplateMapper.findMeetingTemplateListByParams(page, sqlParams).getRecords();
    }

    @Override
    public List<MeetingTemplate> findMeetingTemplateListByDTO(MeetingTemplateDTO meetingTemplateDTO) {

        List<MeetingTemplate> meetingTemplateList = meetingTemplateMapper.selectList(new LambdaQueryWrapperX<MeetingTemplate>()
                .likeIfPresent(MeetingTemplate::getName, meetingTemplateDTO.getName())
                .eq(MeetingTemplate::getTenantId, meetingTemplateDTO.getTenantId())
                .orderByDesc(MeetingTemplate::getIsDefault)
                .orderByAsc(MeetingTemplate::getSort, BaseEntity::getCreateTime));

        //获取模板所使用的向导
        Map<String, Meeting> meetingMap = meetingService.getMapByIds(meetingTemplateList.stream().map(MeetingTemplate::getRelMeetingId).collect(Collectors.toSet()));
        meetingTemplateList.stream().filter(e -> meetingMap.get(e.getRelMeetingId()) != null).forEach(e -> e.setMeetingNavigationId(meetingMap.get(e.getRelMeetingId()).getNavigationId()));
        Set<String> navigationIds = meetingTemplateList.stream().map(MeetingTemplate::getMeetingNavigationId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(navigationIds)) {
            List<Navigation> navigations = navigationService.listByIds(navigationIds);

            //获取向导配置项
            Map<String, List<NavigationSetting>> navigationSettingListMap = navigationSettingService.list(new LambdaQueryWrapperX<NavigationSetting>()
                    .in(NavigationSetting::getNavigationId, navigations.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()))
                    .orderByAsc(NavigationSetting::getSort)).stream().collect(Collectors.groupingBy(NavigationSetting::getNavigationId));

            //向导配置项
            for (MeetingTemplate meetingTemplate : meetingTemplateList) {
                List<NavigationSetting> navigationSettings = navigationSettingListMap.get(meetingTemplate.getMeetingNavigationId());
                //获取向导项配置信息
                if (navigationSettings != null) {
                    for (NavigationSetting navigationSetting : navigationSettings) {
                        NavigationItemEnum itemEnum = BaseEnum.getEnumByValue(NavigationItemEnum.class, navigationSetting.getNavigationItemId());
                        if (itemEnum != null) {
                            navigationSetting.setNavigationItemName(itemEnum.getName());
                        }
                    }
                }
                meetingTemplate.setNavigationSettings(navigationSettings);
            }
        }
        return meetingTemplateList;
    }

    @Override
    public void delAll(Set<String> meetingTemplateIds) {

        if (meetingTemplateIds == null) {
            return;
        }

        List<MeetingTemplate> meetingTemplateList = super.listByIds(meetingTemplateIds);
        Set<String> templateMeetingIds = meetingTemplateList.stream().map(MeetingTemplate::getRelMeetingId).collect(Collectors.toSet());

        // 删除模板会议
        this.delTemplateMeetingByTemplateId(meetingTemplateIds);
        super.removeByIds(meetingTemplateIds);


        //删除mdm控制信息
        mdmControlMeetingRelService.deleteByMeetingIds(templateMeetingIds);
        //删除配置信息
        paramConfigBusinessService.deleteAllByBusinessIdsAndConfigNos(templateMeetingIds, null);

    }

    @Override
    public Map<String, Object> saveMeetingTemplate(JSONObject params, User creater, Tenant tenant) {


        String pkid = params.getString("pkid");
        String name = params.getString("templateName");
        String iconPath = params.getString("iconPath");
        Integer isDefault = params.getInteger("isDefault");
        String navigationId = params.getString("navigationId");
        //拓展字段分组id列表
        List<String> extendGroupIds = Optional.ofNullable(params.getJSONArray("extendGroupIds")).map(arrayJson -> arrayJson.toJavaList(String.class)).orElseGet(ArrayList::new);
        //使用了拓展字段分组
        List<ExtendFieldGroup> extendFieldGroupList = null;
        if (CollUtil.isNotEmpty(extendGroupIds)) {
            extendFieldGroupList = extendFieldGroupService.findExtendFieldGroupByGroupIds(extendGroupIds);
            //验证类型是否重复
            Set<Integer> extendFieldGroupUseTypeList = extendFieldGroupList.parallelStream().map(ExtendFieldGroup::getUseType).collect(Collectors.toSet());
            if (extendFieldGroupUseTypeList.size() != extendFieldGroupList.size()) {
                throw new OtherException("不同类型的拓展信息分组只能使用一种");
            }
        }


        Date currDate = new Date();

        MeetingTemplate meetingTemplate = meetingTemplateMapper.selectById(pkid);

        //如果为空则创建
        if (meetingTemplate == null) {
            meetingTemplate = new MeetingTemplate();
            meetingTemplate.setCreator(creater.getPkid());
            meetingTemplate.setSort(99);
        }

        //获取模板对应的模板会议
        Meeting meeting = meetingService.getById(meetingTemplate.getRelMeetingId());

        if (meeting == null) {

            meeting = new Meeting();
            meeting.setCreateTime(currDate);
            meeting.setStatus(MeetingStatus.disable.getValue());
            meeting.setType(ConstKit.DEFAULT_TYPE_TWO);
            meeting.setCreator(creater.getPkid());
            meeting.setSort(99);
            meeting.setNavigationId(navigationId);
            meeting.setMeetingTemplateId(meetingTemplate.getPkid());
            meeting.setExternalKey(UUIDUtils.getUUID());
            meeting.setEncryptLevel(CollUtil.getLast(SystemParamConfig.MeetingLevelOptionConfig.meetingLevelOptionConfig).getOptionValue());
        }


        meeting.setMeetingName(name);

        //获取会议详细信息
        MeetingDetail meetingDetail = Optional.ofNullable(meetingDetailService.findByMeetingId(meeting.getPkid())).orElseGet(MeetingDetail::new);


        //新增会议信息
        MeetingTopic defaultMeetingTopic = null;
        if (BaseEntity.invalidPrimaryKey(meeting.getPkid())) {
            meetingService.save(meeting);
            //新增会议详细信息
            meetingDetailService.saveMeetingDetail(meeting.getPkid(), meetingDetail);
            //新增默认议题
            defaultMeetingTopic = meetingTopicService.createDefaultMeetingTopic(meeting);

        } else {//更新会议信息
            meetingService.updateById(meeting);
            //新增会议详细信息
            meetingDetailService.saveMeetingDetail(meeting.getPkid(), meetingDetail);
        }

        meetingTemplate.setRelMeetingId(meeting.getPkid());
        meetingTemplate.setName(name);
        meetingTemplate.setIconPath(StrUtil.isEmpty(iconPath) ? meetingTemplate.getIconPath() : iconPath);
        meetingTemplate.setIsDefault(isDefault == 1);


        //判断是否时默认模板
        if (meetingTemplate.getIsDefault()) {

            //将其他默认模板改为非默认
            meetingTemplateMapper.updateMeetingTemplateNotDefault(tenant.getPkid());
        }


        //新增会议模板信息
        if (BaseEntity.invalidPrimaryKey(meetingTemplate.getPkid())) {
            super.save(meetingTemplate);
            // 会议表更新会议模板编号
            meeting.setMeetingTemplateId(meetingTemplate.getPkid());
            meetingService.updateById(meeting);

        } else {//更新会议模板信息
            super.updateById(meetingTemplate);

        }


        HashMap<String, Object> result = new HashMap<>();

        result.put("meetingId", meeting.getPkid());
        result.put("meetingTemplateId", meetingTemplate.getPkid());

        if (params.get("flowManageIds") != null) {
            TblWorkflowRelation tblWorkflowRelationData = TblWorkflowRelation.builder()
                    .relationId(meetingTemplate.getPkid())
                    .build();
            //处理方式为先全删再添加
            tblWorkflowRelationService.remove(new LambdaQueryWrapperX<TblWorkflowRelation>()
                    .eq(TblWorkflowRelation::getRelationId, meetingTemplate.getPkid()));
            List<TblWorkflowRelation> list = new ArrayList<>();
            JSONArray jsonArray = params.getJSONArray("flowManageIds");
            // 遍历 JSONArray
            for (int i = 0; i < jsonArray.size(); i++) {
                // 获取数组中的每个元素（JSONObject）
                String flowManageId = jsonArray.getString(i);
                TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
                        .relationType(WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue())
                        .workflowId(flowManageId)
                        .relationId(meetingTemplate.getPkid())
                        .build();
                list.add(tblWorkflowRelation);
            }
            tblWorkflowRelationService.saveBatch(list);
            result.put("TblWorkflowRelationList", list);
        }

        if (params.get("templateResponsibleUser") != null) {
            MeetingTemplatePrincipal meetingTemplateRel;
            LambdaQueryWrapperX<MeetingTemplatePrincipal> queryWrapper = new LambdaQueryWrapperX<>();
            queryWrapper.eq(MeetingTemplatePrincipal::getTemplateId, meetingTemplate.getPkid());
            long count = meetingTemplatePrincipalService.count(queryWrapper);
            if (count > 0) {
                meetingTemplateRel = meetingTemplatePrincipalService.getOne(queryWrapper);
//                meetingTemplateRel.setPkid(list.get(0).getPkid());
//                meetingTemplateRel.setTemplateId(list.get(0).getTemplateId());
                meetingTemplateRel.setResponsibleUser(params.getString("templateResponsibleUser"));
                meetingTemplatePrincipalService.updateById(meetingTemplateRel);
            } else {
                meetingTemplateRel = MeetingTemplatePrincipal.builder()
                        .templateId(meetingTemplate.getPkid())
                        .responsibleUser(params.getString("templateResponsibleUser"))
                        .build();
                meetingTemplatePrincipalService.save(meetingTemplateRel);
            }

        }

        //拓展字段-会议模板
        {
            //创建会议模板与拓展字段关联
            meetingTemplateExtendRelationService.saveMeetingTemplateExtendRelation(meetingTemplate.getPkid(), extendFieldGroupList);
            //默认议题关联会议模板选择的议题拓展分组
            //只有在创建会议模板时才会产生默认议题
            if (defaultMeetingTopic != null) {
                extendFieldGroupRelationService.saveTopicExtendFieldGroupRelation(defaultMeetingTopic);
            }

        }

        //业务参数配置-会议配置
        {

            try {
                //为新的会议模板添加默认配置
                List<ParamConfigBusiness> paramConfigBusinessList = ParamConfigBusiness.generateDefaultParamConfigBusinessList(meeting.getPkid(), ParamConfigBusinessType.meeting);
                paramConfigBusinessService.saveListBeforeDeduplication(paramConfigBusinessList);
            } catch (Exception e) {
                throw new OtherException("生成默认配置失败", e);
            }
        }

        return result;
    }


    /**
     * 通过模板编号删除模板会议
     *
     * @return void
     * @author yhb
     * @date 2019/2/16 0016
     */
    public void delTemplateMeetingByTemplateId(Set<String> templateIds) {
        ArrayList<String> meetingList = new ArrayList<String>();
        // 遍历传入的每一个模板编号
        for (String templateId : templateIds) {
            // 给meeting赋值 模板编号 和 会议类型（限制为模板）
//            Meeting meeting = new Meeting();
//            meeting.setMeetingTemplateId(templateId);
//            meeting.setType(ConstKit.DEFAULT_TYPE_TWO);

            // 查询所有符合条件的会议
//            List<Meeting> meetings = meetingService.queryListByWhere(meeting);
            List<Meeting> meetings = meetingService.list(new LambdaQueryWrapperX<Meeting>()
                    .eq(Meeting::getMeetingTemplateId, templateId)
                    .eq(Meeting::getType, ConstKit.DEFAULT_TYPE_TWO));
            // 循环赋值
            for (Meeting findMeeting : meetings) {
                meetingList.add(String.valueOf(findMeeting.getPkid()));
            }
            // 如果没有模板会议
            if (CollectionUtils.isEmpty(meetingList)) {
                return;
            }
            // 删除
            meetingService.deleteByIds(new HashSet<>(meetingList));

        }
    }

    @Override
    public void initDefaultMeetingTemplateData(Tenant tenant) {

        long count = super.count();
        if(count == 0){

            List<Navigation> navigationList = navigationService.list(new LambdaQueryWrapperX<Navigation>()
                    .in(Navigation::getNavigationName, Arrays.asList("典型会议", "临时会议", "自定义会议")));

            List<MeetingTemplate> defaultMeetingTemplateList = new ArrayList<>();
            List<Meeting> defaultTemplateMeetingList = new ArrayList<>();
            List<MeetingTopic> defaultMeetingTopicList = new ArrayList<>();

            for (Navigation navigation : navigationList) {

                MeetingTemplate meetingTemplate = new MeetingTemplate();
                meetingTemplate.setSelfPrimaryKey();
                meetingTemplate.setTenantId(tenant.getPkid());
                meetingTemplate.setName(navigation.getNavigationName() + "类型");
                meetingTemplate.setIconPath(navigation.getImgUrl());
                meetingTemplate.setSort(navigation.getSort());
                //设置典型会议为默认模板
                meetingTemplate.setIsDefault(navigation.getNavigationName().equals("典型会议"));

                Meeting templateMeeting = new Meeting();
                templateMeeting.setSelfPrimaryKey();
                templateMeeting.setTenantId(tenant.getPkid());
                templateMeeting.setStatus(MeetingStatus.prepare.getValue());
                templateMeeting.setNavigationId(navigation.getPkid());
                templateMeeting.setMeetingName(navigation.getNavigationName());
                templateMeeting.setType(MeetingTypeEnum.TEMPLATE.getValue());
                templateMeeting.setSort(1);
                templateMeeting.setEncryptLevel(CollUtil.getLast(SystemParamConfig.MeetingLevelOptionConfig.meetingLevelOptionConfig).getOptionValue());
                templateMeeting.setRemindType(0);

                MeetingTopic meetingTopic = new MeetingTopic();
                meetingTopic.setSelfPrimaryKey();
                meetingTopic.setMeetingId(templateMeeting.getPkid());
                meetingTopic.setCreateType(2);
                meetingTopic.setStatus(MeetingTopicStatus.regular.getValue());
                meetingTopic.setSort(1);
                meetingTopic.setRowSeat(false);
                meetingTopic.setTitle("默认议题");

                try {
                    //为新的模板会议添加默认配置
                    List<ParamConfigBusiness> paramConfigBusinessList = ParamConfigBusiness.generateDefaultParamConfigBusinessList(templateMeeting.getPkid(), ParamConfigBusinessType.meeting);
                    paramConfigBusinessService.saveListBeforeDeduplication(paramConfigBusinessList);
                } catch (Exception e) {
                    throw new OtherException("生成默认配置失败", e);
                }

                meetingTemplate.setRelMeetingId(templateMeeting.getPkid());
                defaultMeetingTemplateList.add(meetingTemplate);
                templateMeeting.setMeetingTemplateId(meetingTemplate.getPkid());
                defaultTemplateMeetingList.add(templateMeeting);
                defaultMeetingTopicList.add(meetingTopic);
            }

            super.saveBatch(defaultMeetingTemplateList);
            meetingService.saveBatch(defaultTemplateMeetingList);
            meetingTopicService.saveBatch(defaultMeetingTopicList);

            //为模板会议绑定前后屏模板
            LayoutTemplate layoutTemplateFront = layoutTemplateService.list(new LambdaQueryWrapperX<LayoutTemplate>().eq(LayoutTemplate::getIsDefault, 1)
                    .eq(LayoutTemplate::getTempType, LayoutTemplateTypeEnum.front.getValue())).stream().findFirst().orElse(null);


            List<MeetingLayoutTemp> meetingLayoutTempList = new ArrayList<>();

            for (Meeting meeting : defaultTemplateMeetingList) {

                if(layoutTemplateFront != null){
                    MeetingLayoutTemp meetingLayoutTemp = new MeetingLayoutTemp();
                    meetingLayoutTemp.setTemplateId(layoutTemplateFront.getPkid());
                    meetingLayoutTemp.setMeetingId(meeting.getPkid());
                    meetingLayoutTempList.add(meetingLayoutTemp);
                }


            }
            meetingLayoutTempService.saveBatch(meetingLayoutTempList);
        }



    }
}
