package com.deskmedia.business.tasktopic.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.tasktopic.entity.TaskTopicDatum;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.dto.TaskTopicDTO;

import java.util.List;

/**
 * @Description 任务议题资料的Service接口层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
public interface TaskTopicDatumService extends BaseService<TaskTopicDatum> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过任务议题id获取文件
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDatum> gettaskTopicDatumsByTaskTopicId(String taskTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 通过任务议题id获取文件
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    List<TaskTopicDatum> gettaskTopicDatumsByTaskTopicIds(List<String> taskTopicIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题关联的文件
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void delTaskTopicDatumByTaskTopicIds( List<String> taskTopicIds,String rootPath);

    void saveMeetingDatumAll(TaskTopicDTO param, List<DatumUploadFileDTO> uploadFileInfoList, User user, String taskTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改任务议题文件列表创建人和发起人
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     * @return
     */
    void updateTaskTopicDatumListCreator(String userId,User user);
}
