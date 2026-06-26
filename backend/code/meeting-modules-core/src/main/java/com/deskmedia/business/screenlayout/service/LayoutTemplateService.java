package com.deskmedia.business.screenlayout.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.UserDataClassDTO;
import com.deskmedia.enumer.FilePathEnum;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface LayoutTemplateService extends BaseService<LayoutTemplate> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取前后屏模板列表
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:guoxiongxiong
     * @Date:2018/7/17 16:01
     */
    IPage<LayoutTemplate> findLayoutTemplatePage(JSONObject params, int pageNo, Integer pageSize);

    LayoutTemplate getLayoutTempAllByTempId(String id);

    List<LayoutTemplate> findLayoutTemplateByMeetingId(String meetingId);

    String SaveSreen(String pkid, String temName, Integer temType, Integer temDefault, List<String> element);

    void delAll(ArrayList<String> layoutTempId);

    /**
     * Created with IntelliJ IDEA.
     * Description:保存修改前后屏模板
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:chenjh
     * @Date:2018/7/17 16:01
     */
    void addOrEditSreen(JSONArray TempSchemes, LayoutTemplate layoutTemplate, String rootPath, String backgroundPath, String previewPath, String tempSavPath, String uploadUrl);

    /**
     * 根据会议id获取后屏id
     *
     * @param meetingId
     * @return com.deskmedia.core.screenlayout.entity.LayoutTemplate
     * @author yezhendong
     * @date 2019-04-09
     */
    public String getAfterTemplateIdByMeetingId(String meetingId);

    /**
     * 只生成调动人员的前屏
     *
     * @param meetingId
     * @param imgSavePath
     * @param rootPath
     * @return void
     * @author yezhendong
     * @date 2019-04-30
     */
    void createLayoutTemp(List<TopicUser> editUsers, List<String> noPeopleNodeIds, String meetingId, String topicId, String imgSavePath, String rootPath, String uploadUrl);

    /**
     * 客户端切换会议/议题刷新前屏/桌牌
     *
     * @param
     * @return
     * @author yezhendong
     * @date 2019-05-09
     */
    void refreshTablePlate(String meetingId, Boolean start, String uploadUrl) throws IOException;

    /**
     * 查询到默认前后屏幕模板
     *
     * @param
     * @return java.util.List<com.deskmedia.core.screenlayout.entity.LayoutTemplate>
     * @author YangAoDi
     * @date 2019/4/19 9:43
     */
    public List<LayoutTemplate> getDefaultScreenTemplate();

    /**
     * 获取一个大屏模板
     *
     * @param
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author yezhendong
     * @date 2019-06-27
     */
    LayoutTemplate getDefaultBigScreenTemplate();

    /**
     * 获取一个带元素的大屏模板
     *
     * @param
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author yezhendong
     * @date 2019-06-27
     */
    Map<String, Object> getDefaultBigScreenLayoutTemplate();

    /**
     * 来宾生成前屏/桌牌图片并刷新
     *
     * @param meetingId
     * @param topicUser
     * @return void
     * @author yezhendong
     * @date 2019-07-22
     */
    void createScreenAndRefresh(String meetingId, TopicUser topicUser, String imgSavePath, String rootPath) throws Exception;

    /**
     * 得到默认的前屏数据，如没有默认的，指定一个
     *
     * @return
     * @author YangAoDi
     * @date 2019/7/30 18:02
     */
    LayoutTemplate getDefaultBeforeScreenTemplate();

    /**
     * 获取前屏与墨水屏的模板数据
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return com.github.pagehelper.IPage<com.deskmedia.core.screenlayout.entity.LayoutTemplate>
     * @author YangAoDi
     * @date 2019/8/9 13:41
     */
    IPage<LayoutTemplate> findScreenTemplatePage(JSONObject params, int pageNo, Integer pageSize);

    /**
     * 删除会议时删除前后屏/桌牌图片
     *
     * @param meetingIds
     * @param imgSavePath
     * @param rootPath
     * @return void
     * @author yezhendong
     * @date 2019/8/16
     */
    void deleteLayoutTemp(String[] meetingIds, String imgSavePath, String rootPath);

    /**
     * 根据类型查询模板
     *
     * @param tempTypes
     * @return void
     * @author yezhendong
     * @date 2019/11/28
     */
    List<LayoutTemplate> queryLayoutTempByTempTypes(List<Integer> tempTypes);

    /**
     * 复制会议时复制前后屏/桌牌图片
     *
     * @param oldMeetingId
     * @param newMeetingId
     * @param imgSavePath
     * @return void
     * @author yezhendong
     * @date 2019/8/16
     */
    void copyLayoutTemp(String oldMeetingId, String newMeetingId, String imgSavePath);

    /**
     * 模板数据转成桌牌数据
     *
     * @param user
     * @param layoutTemplate
     * @return com.alibaba.fastjson.JSONObject
     * @author yezhendong
     * @date 2019/11/25
     */
    JSONObject transferLayoutTempToData(User user, LayoutTemplate layoutTemplate);

    /**
     * 查看桌牌背景数据
     *
     * @param layoutTempId
     * @return com.alibaba.fastjson.JSONObject
     * @author yezhendong
     * @date 2019/11/25
     */
    JSONObject viewBackgroundData(String layoutTempId);

    /**
     * 根据类型获取系统默认布局模板
     *
     * @param tempType
     * @return com.deskmedia.business.screenlayout.entity.LayoutTemplate
     * @author chenjc
     * @date 2024/4/28 14:41
     */
    LayoutTemplate findDefaultTemplateByTempType(Integer tempType);

    /**
     * 获取会议关联的指定类型的布局模板
     *
     * @param meetingId
     * @param tempType
     * @return com.deskmedia.business.screenlayout.entity.LayoutTemplate
     * @author chenjc
     * @date 2024/4/28 14:40
     */
    LayoutTemplate findTemplateByMeetingIdAndType(String meetingId, Integer tempType);


    /**
     * 异步执行刷新桌牌
     *
     * @param meetingId 会议id
     * @param isStart   是否开始会议，用于结束会议刷空白桌牌
     * @return void
     * @author yangaodi
     * @date 2021/12/14 15:02:50
     */
    void asynchronousExecutionRefreshTablePlate(String meetingId, boolean isStart, String uploadUrl);

    /**
     * 获取新款前屏默认模板
     *
     * @param
     * @return com.deskmedia.core.entity.LayoutTemplate
     * @author zhuzhengshuai
     * @date 2024/9/23
     */
    LayoutTemplate getNewFrontDefaultTemplate();


    /**
     * 初始化基础数据，布局模板
     *
     * @author chenjc
     * @date 2024-10-09 17:50
     */
    void initDefaultLayoutTemplateData();

     void refreshTableNode(List<UserDataClassDTO> userLayoutList, String meetingId, String topicId, String imgSavePath, String rootPath, String uploadUrl);
}
