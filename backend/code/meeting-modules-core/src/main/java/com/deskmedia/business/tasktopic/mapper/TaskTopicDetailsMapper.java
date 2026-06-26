package com.deskmedia.business.tasktopic.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.tasktopic.entity.TaskTopicDetails;
import com.deskmedia.scheduler.task.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Description 任务详情Mapper
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Mapper
public interface TaskTopicDetailsMapper extends BaseMapper<TaskTopicDetails> {
    /**
     * Created with IntelliJ IDEA.
     * Description: 通过人员id获取当前用户的任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     */
    IPage<TaskTopicDetails> getTaskListByUserId(IPage<TaskTopicDetails> page, JSONObject param);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过人员id获取当前用户的任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     */
    IPage<TaskTopicDetails> getTaskInfoByTaskTopicId(IPage<TaskTopicDetails> page, JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过议题id获取当前用户的任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     */
    List<TaskTopicDetails> getTaskInfoByTaskTopicIds(JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前任务议题的任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     */
    List<TaskTopicDetails> getTasksByTaskTopicIds(JSONObject param);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前用户创建的任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     */
    List<TaskTopicDetails> getTasksByCreator(@Param(value = "userId") String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     */
    void delTasksByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     */
    void delTasksByTaskIds(@Param(value = "taskIds") List<String> taskIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据用户id获取用户创建、发起、操作的任务议题任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月28日15:03:23
     */
    List<TaskTopicDetails> findTaskTopicDetailsListByCreator(@Param("userId") String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据用户id获取用户创建议题任务
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月28日15:03:23
     */
    List<TaskTopicDetails> findTaskListByCreator(@Param("userId") String userId);
}