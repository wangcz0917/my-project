package com.deskmedia.business.tasktopic.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.tasktopic.entity.TaskTopicDetails;
import com.deskmedia.business.user.entity.User;


import java.util.List;

/**
 * @Description 任务详情的Service接口层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
public interface TaskTopicDetailsService extends BaseService<TaskTopicDetails> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过人员id获取当前用户的任务
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    IPage<TaskTopicDetails> getTaskListByUserId(int pageNo, int pageSize, JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过任务议题id获取任务
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    IPage<TaskTopicDetails> getTaskInfoByTaskTopicId(int pageNo, int pageSize, JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 客户端通过任务议题id获取任务，不做分页限制
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDetails> getTaskInfoByTaskTopicId( JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 客户端通过任务议题id获取任务，不做分页限制
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDetails> getTaskInfoByTaskTopicIds( JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前任务议题的任务
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDetails> getTasksByTaskTopicIds(List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前用户创建的任务
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDetails> getTasksByCreator(String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的任务
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delTasksByTaskTopicIds(List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delTasksByTaskIds( List<String> taskIds);

    JSONObject saveTaskTopicDetails(JSONObject param, User currSysUser);

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改任务议题任务列表创建人和發起人
     * @Author:zhouxiong
     * @Date:2022年2月28日15:03:23
     * @return
     */
    public void updateTaskTopicDetailsListCreator(String userId,User user);
}
