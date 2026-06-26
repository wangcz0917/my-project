package com.deskmedia.business.meeting.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface MeetingTemplateMapper extends BaseMapper<MeetingTemplate> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取会议模板列表
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2018/10/31 16:36
     */
    IPage<MeetingTemplate> findMeetingTemplateListByParams(IPage<MeetingTemplate> page, @Param("params") Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 将租户的所有默认模板改为非默认
     * @Author:chenjiacheng
     * @Date:2018/11/26 14:31
     */
    void updateMeetingTemplateNotDefault(@Param("tenantId") String tenantId);

}
