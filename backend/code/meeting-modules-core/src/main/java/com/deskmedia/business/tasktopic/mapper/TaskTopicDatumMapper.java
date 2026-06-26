package com.deskmedia.business.tasktopic.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.tasktopic.entity.TaskTopicDatum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Description 任务议题资料Mapper
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Mapper
public interface TaskTopicDatumMapper extends BaseMapper<TaskTopicDatum> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过任务议题id获取文件
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDatum> gettaskTopicDatumsByTaskTopicId(@Param(value = "taskTopicId") String taskTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过任务议题id获取文件
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDatum> gettaskTopicDatumsByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的文件
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delTaskTopicDatumByTaskTopicIds(@Param(value = "taskTopicIds") List<String> taskTopicIds);


    /**
     * 根据会议资料名称获取当前议题下的资料信息
     * @Author:dengjunpeng
     * @param taskTopicId
     * @param fileName
     * @param fileNameSimilar
     * @param fileNameExt
     * @return java.util.List<com.deskmedia.core.meeting.entity.Datum>
     */
    List<TaskTopicDatum> findMeetingDatumByFileNameAndTopicId(@Param("taskTopicId") String taskTopicId, @Param("fileName") String fileName, @Param("fileNameSimilar") String fileNameSimilar, @Param("fileNameExt") String fileNameExt);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据用户id获取用户创建、发起、操作的任务议题文件
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDatum> findTaskTopicDatumListByCreator(@Param("userId") String userId);
}