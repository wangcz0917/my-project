package com.deskmedia.business.tasktopic.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.tasktopic.entity.TaskTopicReporter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Description 任务议题与传达或汇报人关联的Mapper
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Mapper
public interface TaskTopicReporterMapper extends BaseMapper<TaskTopicReporter> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前任务议题的汇报人
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicReporter> getReporterNameByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据议题Id获取当前任务议题的汇报人
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicReporter> getTaskTopicReporterByTaskTopicId(@Param(value = "topicId") String topicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的汇报人
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delReporterNameByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);
}