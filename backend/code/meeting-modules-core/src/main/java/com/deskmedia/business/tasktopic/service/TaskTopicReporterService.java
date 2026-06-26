package com.deskmedia.business.tasktopic.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.tasktopic.entity.TaskTopicReporter;

import java.util.List;

/**
 * @Description 任务议题与传达或汇报人关联的Service接口层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
public interface TaskTopicReporterService extends BaseService<TaskTopicReporter> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前任务议题的汇报人
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicReporter> getReporterNameByTaskTopicIds(List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据议题Id获取当前任务议题的汇报人
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicReporter> getTaskTopicReporterByTaskTopicId(String topicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的汇报人
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delReporterNameByTaskTopicIds( List<String> taskTopicIds);

}
