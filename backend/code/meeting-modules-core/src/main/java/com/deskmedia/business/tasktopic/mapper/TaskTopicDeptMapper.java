package com.deskmedia.business.tasktopic.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.tasktopic.entity.TaskTopicDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Description 任务议题与呈报部门关联的Mapper
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Mapper
public interface TaskTopicDeptMapper extends BaseMapper<TaskTopicDept> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有任务议题下的部门信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDept> getTaskTopicListByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据议题id获取任务议题下的部门信息
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDept> getTopicDeptByTaskTopicId(@Param(value = "taskTopicId") String taskTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的呈报部门
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delTaskTopicListByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);

    void deleteByTaskTopicIdAndDeptId(@Param("taskTopicId") String taskTopicId);
}