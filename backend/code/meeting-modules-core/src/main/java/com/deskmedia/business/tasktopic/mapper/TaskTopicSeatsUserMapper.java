package com.deskmedia.business.tasktopic.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.tasktopic.entity.TaskTopicSeatsUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Description 任务议题与列席人员关联的Mapper
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Mapper
public interface TaskTopicSeatsUserMapper extends BaseMapper<TaskTopicSeatsUser> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取当前任务议题的汇报人
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicSeatsUser> getSeatsUserByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据议题id获取当前任务议题的列席人员
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicSeatsUser> getTaskTopicSeatsUserByTaskTopicId(@Param(value = "topicId") String topicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的列席人员
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delSeatsUserByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);


    /**
     *
     * @param taskTopicId
     * @param
     * @return void
     * @author dengjunpeng
     * @date 2022/2/21
     */
    void deleteByTaskTopicIdAndUserIds(@Param("taskTopicId")String taskTopicId);
}