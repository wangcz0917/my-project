package com.deskmedia.business.tasktopic.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.tasktopic.entity.TaskTopicSeatsUser;
import com.deskmedia.business.tasktopic.mapper.TaskTopicSeatsUserMapper;
import com.deskmedia.business.tasktopic.service.TaskTopicSeatsUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description 任务议题与列席人员关联的Service业务层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Service
public class TaskTopicSeatsUserServiceImpl extends BaseServiceImpl<TaskTopicSeatsUserMapper, TaskTopicSeatsUser> implements TaskTopicSeatsUserService {

    @Autowired
    private TaskTopicSeatsUserMapper taskTopicSeatsUserMapper;

    @Override
    public List<TaskTopicSeatsUser> getSeatsUserByTaskTopicIds(List<String> taskTopicIds) {
        return taskTopicSeatsUserMapper.getSeatsUserByTaskTopicIds(taskTopicIds);
    }

    @Override
    public List<TaskTopicSeatsUser> getTaskTopicSeatsUserByTaskTopicId(String topicId) {
        return taskTopicSeatsUserMapper.getTaskTopicSeatsUserByTaskTopicId(topicId);
    }

    @Override
    public void delSeatsUserByTaskTopicIds(List<String> taskTopicIds) {
        taskTopicSeatsUserMapper.delSeatsUserByTaskTopicIds(taskTopicIds);
    }

    @Override
    public void deleteByTaskTopicIdAndUserIds(String taskTopicId) {
        taskTopicSeatsUserMapper.deleteByTaskTopicIdAndUserIds(taskTopicId);
    }
}
