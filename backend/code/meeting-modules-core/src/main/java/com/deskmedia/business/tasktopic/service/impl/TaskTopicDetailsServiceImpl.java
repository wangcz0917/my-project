package com.deskmedia.business.tasktopic.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.tasktopic.entity.TaskTopicDetails;
import com.deskmedia.business.tasktopic.mapper.TaskTopicDetailsMapper;
import com.deskmedia.business.tasktopic.service.TaskTopicDetailsService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.enumer.TaskTopicDetailsEnum;
import com.deskmedia.enumer.UserType;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @Description 任务详情的Service业务层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Service
public class TaskTopicDetailsServiceImpl extends BaseServiceImpl<TaskTopicDetailsMapper, TaskTopicDetails> implements TaskTopicDetailsService {

    @Autowired
    private TaskTopicDetailsMapper taskTopicDetailsMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private RoleUserService roleUserService;

    @Override
    public IPage<TaskTopicDetails> getTaskListByUserId(int pageNo, int pageSize, JSONObject param) {

        Integer currUserId = param.getInteger("userId");

        //查找当前人员信息
        User currUser = userMapper.selectById(currUserId);
        //判断当前用户是否是超级管理员
        if (UserType.superManager.getValue().equals(currUser.getUserType())) {
            param.put("userId", "");
        }
        IPage<TaskTopicDetails> page = new Page<>(pageNo, pageSize);
        return taskTopicDetailsMapper.getTaskListByUserId(page, param);
    }

    @Override
    public IPage<TaskTopicDetails> getTaskInfoByTaskTopicId(int pageNo, int pageSize, JSONObject params) {
        IPage<TaskTopicDetails> page = new Page<>(pageNo, pageSize);
        return taskTopicDetailsMapper.getTaskInfoByTaskTopicId(page, params);
    }

    @Override
    public List<TaskTopicDetails> getTaskInfoByTaskTopicId(JSONObject params) {
        IPage<TaskTopicDetails> page = new Page<>(1, -1);
        return taskTopicDetailsMapper.getTaskInfoByTaskTopicId(page, params).getRecords();
    }

    @Override
    public List<TaskTopicDetails> getTaskInfoByTaskTopicIds(JSONObject params) {
        return taskTopicDetailsMapper.getTaskInfoByTaskTopicIds(params);
    }

    @Override
    public List<TaskTopicDetails> getTasksByTaskTopicIds(List<String> taskTopicIds) {
        JSONObject param = new JSONObject();
        param.put("taskTopicIds", taskTopicIds);
        return taskTopicDetailsMapper.getTasksByTaskTopicIds(param);
    }

    @Override
    public List<TaskTopicDetails> getTasksByCreator(String userId) {
        return taskTopicDetailsMapper.findTaskListByCreator(userId);
    }

    @Override
    public void delTasksByTaskTopicIds(List<String> taskTopicIds) {
        taskTopicDetailsMapper.delTasksByTaskTopicIds(taskTopicIds);
    }

    @Override
    public void delTasksByTaskIds(List<String> taskIds) {
        taskTopicDetailsMapper.delTasksByTaskIds(taskIds);
    }

    @Override
    public JSONObject saveTaskTopicDetails(JSONObject param, User user) {
        String taskTopicDetailsId = param.getString("taskTopicDetailsId");
        //任务议题id
        String taskTopicId = param.getString("taskTopicId");
        //任务名称
        String taskDetailsName = param.getString("taskDetailsName");
        //执行人id
        String executorUserId = param.getString("executorUserId");
        //任务进度
        Double completeSchedule = param.getDouble("completeSchedule");
        //执行详情
        String taskDetailsContent = param.getString("taskDetailsContent");
        //任务截止时间
        Date taskAbortTime = param.getDate("taskAbortTime");
        //完成进度情况说明
        String completeScheduleDescription = param.getString("completeScheduleDescription");
        //备注
        String taskMemo = param.getString("taskMemo");

        TaskTopicDetails taskTopicDetails = new TaskTopicDetails();

        JSONObject jsonObject = new JSONObject();

        User userType = null;

        try {
            if (taskTopicDetailsId == null) {
                taskTopicDetails.setTaskDetailsName(taskDetailsName);
                taskTopicDetails.setTaskTopicId(taskTopicId);
                taskTopicDetails.setExecutorUserId(executorUserId);

                taskTopicDetails.setCompleteSchedule(completeSchedule);
                taskTopicDetails.setTaskDetailsContent(taskDetailsContent);

                taskTopicDetails.setTaskAbortTime(taskAbortTime);
                taskTopicDetails.setCompleteScheduleDescription(completeScheduleDescription);
                taskTopicDetails.setTaskMemo(taskMemo);
                taskTopicDetails.setStatus(TaskTopicDetailsEnum.unfinished.getValue());
                taskTopicDetails.setCreateTime(new Date());
                taskTopicDetails.setFillUserId(user.getPkid());

                this.save(taskTopicDetails);

                jsonObject.put("status", true);
                jsonObject.put("msg", "保存成功");

            } else {
                TaskTopicDetails taskTopicDetailsById = this.getById(taskTopicDetailsId);
                if (taskTopicDetailsById != null) {
                    taskTopicDetailsById.setTaskDetailsName(taskDetailsName);
                    taskTopicDetailsById.setTaskTopicId(taskTopicId);
                    taskTopicDetailsById.setExecutorUserId(executorUserId);

                    taskTopicDetailsById.setCompleteSchedule(completeSchedule);
                    taskTopicDetailsById.setTaskDetailsContent(taskDetailsContent);

                    taskTopicDetailsById.setTaskAbortTime(taskAbortTime);
                    taskTopicDetailsById.setCompleteScheduleDescription(completeScheduleDescription);
                    taskTopicDetailsById.setTaskMemo(taskMemo);


                    taskTopicDetailsById.setFillUserId(user.getPkid());

                    this.updateById(taskTopicDetailsById);

                    jsonObject.put("status", true);
                    jsonObject.put("msg", "编辑成功");
                }
            }
        } catch (Exception e) {
            jsonObject.put("status", false);
            jsonObject.put("msg", "操作异常");
        }
        return jsonObject;
    }

    @Override
    public void updateTaskTopicDetailsListCreator(String userId, User user) {

        //获取用户创建或发起的任务
        List<TaskTopicDetails> taskTopicDetails = taskTopicDetailsMapper.findTaskTopicDetailsListByCreator(userId);
        if (taskTopicDetails != null && taskTopicDetails.size() != 0) {
            for (TaskTopicDetails taskTopicDetail : taskTopicDetails) {
                if (taskTopicDetail.getCreator() != null && taskTopicDetail.getCreator().equals(userId)) {
                    taskTopicDetail.setCreator(user.getPkid());
                }

                if (taskTopicDetail.getFillUserId() != null && taskTopicDetail.getFillUserId().equals(userId)) {
                    taskTopicDetail.setFillUserId(user.getPkid());
                }
                this.updateById(taskTopicDetail);
            }
        }
    }
}
