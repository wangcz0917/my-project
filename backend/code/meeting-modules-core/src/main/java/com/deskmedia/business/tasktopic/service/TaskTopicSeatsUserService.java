package com.deskmedia.business.tasktopic.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.tasktopic.entity.TaskTopicSeatsUser;

import java.util.List;

/**
 * @Description 任务议题与列席人员关联的Service接口层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
public interface TaskTopicSeatsUserService extends BaseService<TaskTopicSeatsUser> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前任务议题的列席人员
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicSeatsUser> getSeatsUserByTaskTopicIds(List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据议题id获取当前任务议题的列席人员
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicSeatsUser> getTaskTopicSeatsUserByTaskTopicId(String topicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的列席人员
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delSeatsUserByTaskTopicIds( List<String> taskTopicIds);

    void deleteByTaskTopicIdAndUserIds(String taskTopicId);
}
