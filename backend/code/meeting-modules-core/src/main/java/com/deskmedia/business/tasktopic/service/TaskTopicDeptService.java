package com.deskmedia.business.tasktopic.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.tasktopic.entity.TaskTopicDept;

import java.util.List;

/**
 * @Description 任务议题与呈报部门关联的Service接口层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
public interface TaskTopicDeptService extends BaseService<TaskTopicDept> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有任务议题下的部门信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDept> getTaskTopicListByTaskTopicIds(List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据议题id获取任务议题下的部门信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDept> getTopicDeptByTaskTopicId(String taskTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的呈报部门
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delTaskTopicListByTaskTopicIds(List<String> taskTopicIds);

    void deleteByTaskTopicIdAndDeptId(String taskTopicId);
}
