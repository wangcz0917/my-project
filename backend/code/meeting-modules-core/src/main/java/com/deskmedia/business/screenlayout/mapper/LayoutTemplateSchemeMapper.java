package com.deskmedia.business.screenlayout.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateScheme;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface LayoutTemplateSchemeMapper extends BaseMapper<LayoutTemplateScheme> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据前后屏模板ID获取方案
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:guoxiongxiong
     * @Date:2018/7/17 16:01
     */
    public List<LayoutTemplateScheme> findTempSchemeByTempID(@Param("tempId") String tempId);

    void deleteBytempId(@Param("tempId") String tempId);

    /**
     * 查询布局方案信息
     * @param tempIds
     * @return java.util.List<com.deskmedia.business.screenlayout.entity.LayoutTemplateScheme>
     * @author zhuzhengshuai
     * @date 2024/9/26
     */
    List<LayoutTemplateScheme> findTempSchemeByTempIds(@Param("tempIds") List<String> tempIds);
}
