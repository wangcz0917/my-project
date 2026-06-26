package com.deskmedia.business.tasktopic.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.tasktopic.entity.TaskTopicDept;
import com.deskmedia.business.tasktopic.mapper.TaskTopicDeptMapper;
import com.deskmedia.business.tasktopic.service.TaskTopicDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description 任务议题与呈报部门关联的Service业务层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Service
public class TaskTopicDeptServiceImpl extends BaseServiceImpl<TaskTopicDeptMapper, TaskTopicDept> implements TaskTopicDeptService {

    @Autowired
    private TaskTopicDeptMapper taskTopicDeptMapper;

    @Override
    public List<TaskTopicDept> getTaskTopicListByTaskTopicIds( List<String> taskTopicIds) {
        return taskTopicDeptMapper.getTaskTopicListByTaskTopicIds(taskTopicIds);
    }

    @Override
    public List<TaskTopicDept> getTopicDeptByTaskTopicId(String taskTopicId) {
        return taskTopicDeptMapper.getTopicDeptByTaskTopicId(taskTopicId);
    }

    @Override
    public void delTaskTopicListByTaskTopicIds(List<String> taskTopicIds) {
        taskTopicDeptMapper.delTaskTopicListByTaskTopicIds(taskTopicIds);
    }

    @Override
    public void deleteByTaskTopicIdAndDeptId(String taskTopicId) {
        taskTopicDeptMapper.deleteByTaskTopicIdAndDeptId(taskTopicId);
    }
}
