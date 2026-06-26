package com.deskmedia.business.tasktopic.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.tasktopic.entity.TaskTopicReporter;
import com.deskmedia.business.tasktopic.mapper.TaskTopicReporterMapper;
import com.deskmedia.business.tasktopic.service.TaskTopicReporterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description 任务议题与传达或汇报人关联的Service业务层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Service
public class TaskTopicReporterServiceImpl extends BaseServiceImpl<TaskTopicReporterMapper, TaskTopicReporter> implements TaskTopicReporterService {

    @Autowired
    private TaskTopicReporterMapper taskTopicReporterMapper;

    @Override
    public List<TaskTopicReporter> getReporterNameByTaskTopicIds(List<String> taskTopicIds) {
        return taskTopicReporterMapper.getReporterNameByTaskTopicIds(taskTopicIds);
    }

    @Override
    public List<TaskTopicReporter> getTaskTopicReporterByTaskTopicId(String topicId) {
        return taskTopicReporterMapper.getTaskTopicReporterByTaskTopicId(topicId);
    }

    @Override
    public void delReporterNameByTaskTopicIds(List<String> taskTopicIds) {
        taskTopicReporterMapper.delReporterNameByTaskTopicIds(taskTopicIds);
    }
}
