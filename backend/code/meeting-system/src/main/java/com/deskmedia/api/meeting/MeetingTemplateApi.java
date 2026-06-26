package com.deskmedia.api.meeting;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.*;


import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTemplate;
import com.deskmedia.business.meeting.entity.MeetingTemplatePrincipal;
import com.deskmedia.business.meeting.service.MeetingDetailService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplatePrincipalService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.enumer.WorkflowRelationTypeEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议模板管理
 *
 * @Author:chenjiacheng
 * @Date:2018/9/5 14:50
 */
@RestController
@RequestMapping("/meeting/template")
public class MeetingTemplateApi extends BaseApi {

    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;

    @Autowired
    private MeetingTemplatePrincipalService meetingTemplatePrincipalService;
    @Autowired
    private MeetingTemplateExtendRelationService meetingTemplateExtendRelationService;


    @Autowired
    private UserService userService;
    @Value("${upload.url}")
    private String uploadUrl;


    /**
     * Created with IntelliJ IDEA.
     * Description: 会议全部模板
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("list")
    public ResultBean list(@RequestBody(required = false) JSONObject params) {

        Tenant contextTenant = SystemContextHelper.getContextTenant();

        Map<String, Object> sqlParams = new HashMap<>();
        sqlParams.put("tenantId", contextTenant.getPkid());
        List<MeetingTemplate> meetingTemplateList = meetingTemplateService.findMeetingTemplateListByParams(sqlParams);

        //获取模板所使用的向导
        Map<String, Meeting> meetingMap = meetingService.getMapByIds(meetingTemplateList.stream().map(MeetingTemplate::getRelMeetingId).collect(Collectors.toSet()));
        meetingTemplateList.stream().filter(e -> meetingMap.get(e.getRelMeetingId()) != null).forEach(e -> e.setMeetingNavigationId(meetingMap.get(e.getRelMeetingId()).getNavigationId()));

        return new ResultBean(meetingTemplateList);

    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议模板列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "会议模板分页列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("page")
    public ResultBean page(@RequestBody JSONObject params) {

        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");


        Tenant contextTenant = SystemContextHelper.getContextTenant();
        Map<String, Object> sqlParams = new HashMap<>();
        sqlParams.put("templateName", params.getString("templateName"));
        sqlParams.put("tenantId", contextTenant.getPkid());

        // 获取分页数据
        IPage<MeetingTemplate> meetingTemplatePage = meetingTemplateService.findMeetingTemplatePage(params, pageNo, pageSize);
        // 获取集合数据循环附加访问地址数据
        meetingTemplatePage.getRecords().forEach(item -> {
            // 设置后台访问ip地址
            item.setUploadUrl(uploadUrl);
        });

        //设置模板的会议消息
        Map<String, Meeting> meetingMap = meetingService.getMapByIds(meetingTemplatePage.getRecords().stream().map(MeetingTemplate::getRelMeetingId).collect(Collectors.toSet()));
        meetingTemplatePage.getRecords().forEach(e -> e.setMeeting(meetingMap.get(e.getRelMeetingId())));

        // 返回数据
        return new ResultBean(meetingTemplatePage);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除会议类型
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "删除会议类型", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/del")
    public ResultBean del(@RequestBody JSONObject param) {

        Set<String> meetingTemplateIds = new HashSet<>(Optional.ofNullable(param.getJSONArray("meetingTemplateIds")).orElse(new JSONArray()).toJavaList(String.class));

        //删除ID不能为空
        if (CollectionUtil.isEmpty(meetingTemplateIds)) {
            throw new OtherException("请选择需要删除项！");
        }

        // 遍历每一个模板，默认模板不允许删除
        for (String templateId : meetingTemplateIds) {

            // 判空
            if (ObjectUtil.isNull(templateId)) {
                continue;
            }

            // 查询
            MeetingTemplate meetingTemplate = meetingTemplateService.getById(templateId);

            // 判断
            if (null != meetingTemplate && meetingTemplate.getIsDefault()) {
                return error("默认模板无法删除");
            }

        }

        // 通过模板ids 删除模板和模板会议
        meetingTemplateService.delAll(meetingTemplateIds);

        return new ResultBean().setMsg("删除成功");
    }

    /**
     * 校验模板名称是否重复
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/4/25
     */
    @PostMapping("/validationTemplateName")
    public ResultBean validationMeetingName(@RequestBody JSONObject params) {
        String meetingId = params.getString("pkid");
        String mName = params.getString("mName");

        Tenant contextTenant = SystemContextHelper.getContextTenant();

//        MeetingTemplate meetingTemplateParam = new MeetingTemplate();
//        meetingTemplateParam.setTenantId(contextTenant.getPkid());
//        meetingTemplateParam.setName(mName);
        MeetingTemplate meetingInfo = meetingTemplateService.list(new LambdaQueryWrapperX<MeetingTemplate>()
                .eq(MeetingTemplate::getName, mName)
                .eq(MeetingTemplate::getTenantId, contextTenant.getPkid())).stream().findFirst().orElse(null);

        JSONObject info = new JSONObject();

        if (meetingInfo == null) {
            info.put("status", 0);
        } else if (meetingId == null) {
            info.put("status", 1);
        } else if (meetingInfo.getPkid().equals(meetingId)) {
            info.put("status", 0);
        } else {
            info.put("status", 1);
        }

        return new ResultBean(info);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议模板信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/info")
    public ResultBean info(@RequestBody JSONObject param) {

        String meetingTemplateId = param.getString("meetingTemplateId");

        MeetingTemplate meetingTemplate = meetingTemplateService.getById(meetingTemplateId);

        if (meetingTemplate == null) {
            throw new OtherException("未获取到会议模板信息");
        }

        //获取会议信息
        Meeting meeting = meetingService.getById(meetingTemplate.getRelMeetingId());
        TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
                .relationType(WorkflowRelationTypeEnum.MEETING_TEMPLATE_ID.getValue())
                .relationId(meetingTemplateId)
                .build();
        List<TblWorkflowRelation> list = tblWorkflowRelationService.getListByTblWorkflowRelation(tblWorkflowRelation);

//        MeetingTemplatePrincipal meetingTemplateRel = MeetingTemplatePrincipal.builder()
//                .templateId(meetingTemplateId)
//                .build();

        List<MeetingTemplatePrincipal> meetingTemplateRels = meetingTemplatePrincipalService.list(new LambdaQueryWrapperX<MeetingTemplatePrincipal>()
                .eq(MeetingTemplatePrincipal::getTemplateId, meetingTemplateId));
        JSONObject info = new JSONObject();

        info.put("pkid", meetingTemplate.getPkid());
        info.put("templateName", meetingTemplate.getName());
        info.put("isDefault", meetingTemplate.getIsDefault() ? "1" : "0");
        info.put("meetingId", meeting == null ? null : meeting.getPkid());
        info.put("iconPath", meetingTemplate.getIconPath());
        // 给meeting赋值 模板编号 和 会议类型（限制为模板）
//        Meeting thismeeting = new Meeting();
//        thismeeting.setMeetingTemplateId(meetingTemplate.getPkid());
//        thismeeting.setType(ConstKit.DEFAULT_TYPE_TWO);

        // 查询所有符合条件的会议
        List<Meeting> meetings = meetingService.list(new LambdaQueryWrapperX<Meeting>()
                .eq(Meeting::getType, ConstKit.DEFAULT_TYPE_TWO)
                .eq(Meeting::getMeetingTemplateId, meetingTemplate.getPkid()));

        info.put("uploadUrl", uploadUrl);
        if (CollectionUtil.isNotEmpty(list)) {
            info.put("tblWorkflowRelationList", list);
        }
        if (CollectionUtil.isNotEmpty(meetingTemplateRels)) {

            MeetingTemplatePrincipal templateRel = meetingTemplateRels.get(0);
            User user = userService.getById(templateRel.getResponsibleUser());
            if (user != null) {
                templateRel.setResponsibleUserName(user.getUserName());
            }
            info.put("templateResponsibleUser", templateRel);
        }

        //查询拓展字段
        List<MeetingTemplateExtendRelation> extendFieldGroupList = meetingTemplateExtendRelationService.findByMeetingTemplateId(meetingTemplate.getPkid());
        List<String> extendFiledGroupIds = extendFieldGroupList.stream().map(MeetingTemplateExtendRelation::getExtendFieldGroupId).collect(Collectors.toList());
        info.put("extendGroupIds", extendFiledGroupIds);

        return new ResultBean(info);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 添加会议模板
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "添加会议模板", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/add")
    public ResultBean add(@RequestBody JSONObject params) {

        User contextUser = SystemContextHelper.getContextUser();
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        //保存会议模板返回会议ID
        Map<String, Object> result = meetingTemplateService.saveMeetingTemplate(params, contextUser, contextTenant);

        return new ResultBean(result);
    }

}
