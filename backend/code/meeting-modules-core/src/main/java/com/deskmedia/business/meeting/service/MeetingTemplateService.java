package com.deskmedia.business.meeting.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingTemplate;
import com.deskmedia.business.navigation.entity.Navigation;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.MeetingTemplateDTO;


import java.util.List;
import java.util.Map;
import java.util.Set;

public interface MeetingTemplateService extends BaseService<MeetingTemplate> {


    /**
     * 获取会议模板列表
     *
     * @param sqlParams
     * @param pageNo
     * @param pageSize
     * @return com.github.pagehelper.IPage<com.deskmedia.business.meeting.entity.MeetingTemplate>
     * @author chenjc
     * @date 20/6/2024 17:04
     */
    IPage<MeetingTemplate> findMeetingTemplatePage(Map<String, Object> sqlParams, int pageNo, Integer pageSize);

    List<MeetingTemplate> findMeetingTemplateListByParams(Map<String, Object> sqlParams);


    List<MeetingTemplate> findMeetingTemplateListByDTO(MeetingTemplateDTO meetingTemplateDTO);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除投票
     *
     * @param meetingTemplateIds
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/8/28 18:51
     */
    void delAll(Set<String> meetingTemplateIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存会议模板
     *
     * @param params
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/6 9:36
     */
    Map<String, Object> saveMeetingTemplate(JSONObject params, User creater, Tenant tenant);

    /**
     * 根据会议向导初始化会议模板
     *
     * @param tenant
     * @return void
     * @author chenjc
     * @date 2024-10-15 09:14
     */
    void initDefaultMeetingTemplateData(Tenant tenant);

}
