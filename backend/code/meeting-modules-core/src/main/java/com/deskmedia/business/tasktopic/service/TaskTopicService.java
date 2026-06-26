package com.deskmedia.business.tasktopic.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.TaskTopicDTO;

import java.util.List;

/**
 * @Description 任务议题的Service接口层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
public interface TaskTopicService extends BaseService<TaskTopic> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取任务议题列表
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    JSONObject getTaskTopicListByUserId(int pageNo, int pageSize, JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过人员id获取待审批的任务议题
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    JSONObject getapprovalTaskListByUserId(JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过会议类型获取当前用户发起和创建的任务议题
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    JSONObject getTaskTopicListByMeetingType(JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 已采纳的任务议题
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    JSONObject getAdoptTaskTopicListUserId(int pageNo, int pageSize, JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过议题id获取当前用户发起和创建的任务议题
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    TaskTopic getTaskTopicByTaskTopicId(String taskTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据任务议题id获取历史会议信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    JSONArray getMeetingInfoByTaskTopicId(String taskTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据任务议题删除议题
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delAllTaskTopic( List<String> deleteId,String rootPath);


    JSONObject saveTaskTopic(TaskTopicDTO param, User currSysUser);
    /**
     * Created with IntelliJ IDEA.
     * Description: 通过议题id列表获取任务议题信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopic> getTaskTopicListByTaskTopicIds(List<String> taskTopicIds);


    /**
     * Created with IntelliJ IDEA.
     * Description: 通过会议id获取当前用户发起和创建的任务议题
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    JSONObject getTaskTopicListByMeetingId( String meetingId);

    /**
     * 根据id集合查询任务议题
     * @param taskTopicIds
     * @return java.util.List<com.deskmedia.core.tasktopic.entity.TaskTopic>
     * @author dengjunpeng
     * @date 2022/2/25
     */
    List<TaskTopic> queryTaskTopicByIds(List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description:  修改会议下议题状态为已组会
     * @Author:zhouxiong
     * @Date:2022年2月28日14:43:06
     * @return
     */
    void updateTaskTopicLIstByMeetingId(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 任务分配页面获取任务议题列表信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    JSONObject getDisTaskTopicListByUserId(int pageNo, int pageSize, JSONObject params);

}
