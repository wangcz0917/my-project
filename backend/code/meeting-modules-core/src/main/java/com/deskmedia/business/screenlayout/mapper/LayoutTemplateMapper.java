package com.deskmedia.business.screenlayout.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.dto.UserLayoutTempInfoDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface LayoutTemplateMapper extends BaseMapper<LayoutTemplate> {


    IPage<LayoutTemplate> findLayoutTemplateByParams(IPage<LayoutTemplate> page, JSONObject params);

    List<LayoutTemplate> findLayoutTemplateByType(Integer type);

    List<LayoutTemplate> findLayoutTemplateByMeetingId(String meetingId);

    /**
     * 获取非后屏的模板
     * @param meetingId
     * @return com.deskmedia.core.screenlayout.entity.LayoutTemplate
     * @author yezhendong
     * @date 2019/11/6
     */
    LayoutTemplate findTemplateByMeetingId(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 将默认布局改为非默认
     *
     * @Author:chenjiacheng
     * @Date:2018/10/31 13:26
     */
    void updateLayoutTemplateNotDefault(Integer type);


    /**
     * 根据会议id获取后屏id
     * @param meetingId
     * @return com.deskmedia.core.screenlayout.entity.LayoutTemplate
     * @author yezhendong
     * @date 2019-04-09
     */
    String getAfterTemplateIdByMeetingId(String meetingId);
    
    /**
     * 查询到默认前后屏幕模板
     * @param
     * @return java.util.List<com.deskmedia.core.screenlayout.entity.LayoutTemplate>
     * @author YangAoDi
     * @date 2019/4/19 9:43
     */
    List<LayoutTemplate> getDefaultScreenTemplate();

    /**
     * 查询默认前屏模板
     * @param
     * @return java.util.List<com.deskmedia.core.screenlayout.entity.LayoutTemplate>
     * @author yezhendong
     * @date 2019-06-18
     */
    LayoutTemplate getDefaultBeforeScreenTemplate();

    /**
     * 查询默认后屏模板
     * @param
     * @return java.util.List<com.deskmedia.core.screenlayout.entity.LayoutTemplate>
     * @author yezhendong
     * @date 2019-06-18
     */
    LayoutTemplate getDefaultAfterScreenTemplate();

	
    /**
     * 查询默认大屏模板
     * @param
     * @return java.util.Map<java.lang.String,java.lang.Object>
     * @author yezhendong
     * @date 2019-06-18
     */
    LayoutTemplate getDefaultBigScreenTemplate();


    /**
     * 获取会议的前屏背景图地址
     * @param meetingId
     * @return java.lang.String
     * @author yezhendong
     * @date 2019-07-23
     */
    String findBackgroundByMeetingId(String meetingId);

    /**
     * 获取前屏与墨水屏的模板数据
     * @param params
     * @return java.util.List<com.deskmedia.core.screenlayout.entity.LayoutTemplate>
     * @author YangAoDi
     * @date 2019/8/9 13:45
     */
    IPage<LayoutTemplate> findScreenTemplateByParams(IPage<LayoutTemplate> page, JSONObject params);

    /**
     * 根据id批量获取
     * @param ids
     * @return
     */
    List<LayoutTemplate> getLayoutTemplateByIds(List<String> ids);

    /**
     * 根据类型查询模板
     * @param tempTypes
     * @return void
     * @author yezhendong
     * @date 2019/11/28
     */
    List<LayoutTemplate> queryLayoutTempByTempTypes(@Param("tempTypes") List<Integer> tempTypes);

    /**
     * 根据类型查询模板
     * @param tempType
     * @return com.deskmedia.core.screenlayout.entity.LayoutTemplate
     * @author yezhendong
     * @date 2020/1/7
     */
    LayoutTemplate getDefaultLayoutTemplate(@Param("tempType") Integer tempType);

    /**
     * 获取会议关联的指定类型的布局模板
     * @param meetingId
     * @param tempType
     * @return com.deskmedia.business.screenlayout.entity.LayoutTemplate
     * @author chenjc
     * @date 2024/4/28 14:40
     */
    LayoutTemplate findTemplateByMeetingIdAndType(@Param("meetingId") String meetingId,  @Param("tempType") Integer tempType);

    /**
     * 查找特殊模板对应的人员/模板数据
     * @param meetingId
     * @param topicId
     * @param userIds
     * @return java.util.List<com.deskmedia.dto.UserLayoutTempInfoDTO>
     * @author zhuzhengshuai
     * @date 2024/9/27
     */
    List<UserLayoutTempInfoDTO> findSpecialLayoutInfos(String meetingId, String topicId, List<String> userIds);

    LayoutTemplate getNewFrontDefaultTemplate();
}
