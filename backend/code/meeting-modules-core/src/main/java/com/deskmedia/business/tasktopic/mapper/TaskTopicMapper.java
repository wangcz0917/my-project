package com.deskmedia.business.tasktopic.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Description 任务议题Mapper
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Mapper
public interface TaskTopicMapper extends BaseMapper<TaskTopic> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过人员id获取当前用户发起和创建的任务议题(会议秘书和普通用户查询语句不同，会议秘书查询需要增加isadmin字段)
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    IPage<TaskTopic> getTaskTopicListByUserId(IPage<TaskTopic> page, JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取已采纳的任务议题
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    IPage<TaskTopic> getAdoptTaskTopicListUserId(IPage<TaskTopic> page,@Param("params") JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delTaskTopicByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过议题id列表获取任务议题信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopic> getTaskTopicListByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);

    /**
     * 根据id集合查询任务议题
     * @param taskTopicIds
     * @return java.util.List<com.deskmedia.core.tasktopic.entity.TaskTopic>
     * @author dengjunpeng
     * @date 2022/2/25
     */
    List<TaskTopic> queryTaskTopicByIds(@Param("taskTopicIds") List<String> taskTopicIds);
    /**
     * Created with IntelliJ IDEA.
     * Description: 通过议题id列表获取已组会任务议题信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopic> getTaskTopicListByTaskTopicIdsAndStatus(@Param(value = "currUserId") String currUserId,@Param(value = "status") Integer status);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据用户id获取用户创建、发起、操作的任务议题
     * @Author:zhouxiong
     * @Date:2022年2月28日14:43:06
     * @return
     */
    List<TaskTopic> findTaskTopicListByCreator(@Param(value = "userId") String userId);
}