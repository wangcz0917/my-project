package com.deskmedia.business.tasktopic.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.tasktopic.entity.TaskTopicDatum;
import com.deskmedia.business.tasktopic.mapper.TaskTopicDatumMapper;
import com.deskmedia.business.tasktopic.service.TaskTopicDatumService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.dto.TaskTopicDTO;
import com.deskmedia.enumer.DatumStatus;
import com.deskmedia.enumer.DatumUsage;
import com.deskmedia.utils.FileUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Description 任务议题资料的Service业务层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Service
public class TaskTopicDatumServiceImpl extends BaseServiceImpl<TaskTopicDatumMapper, TaskTopicDatum> implements TaskTopicDatumService {

    @Autowired
    private TaskTopicDatumMapper taskTopicDatumMapper;

    @Autowired
    private FileUtils fileUtils;

    @Override
    public List<TaskTopicDatum> gettaskTopicDatumsByTaskTopicId(String taskTopicId) {
        return taskTopicDatumMapper.gettaskTopicDatumsByTaskTopicId(taskTopicId);
    }

    @Override
    public List<TaskTopicDatum> gettaskTopicDatumsByTaskTopicIds(List<String> taskTopicIds) {
        return taskTopicDatumMapper.gettaskTopicDatumsByTaskTopicIds(taskTopicIds);
    }

    @Override
    public void delTaskTopicDatumByTaskTopicIds(List<String> taskTopicIds,String rootPath) {

        //查询议题下的文件信息
        List<TaskTopicDatum> taskTopicData = taskTopicDatumMapper.gettaskTopicDatumsByTaskTopicIds(taskTopicIds);

        //过滤获取文件id
        List<String> taskTopicDatumIds = taskTopicData.stream().map(TaskTopicDatum::getPkid).collect(Collectors.toList());

        //循环删除文件
        taskTopicDatumIds.forEach(id -> {

            TaskTopicDatum taskTopicDatum = this.getById(id);

            if (taskTopicDatum != null) {
                // 查询文件的地址
                String initPath = taskTopicDatum.getFileRealPath();
                String path = initPath.substring(0, initPath.lastIndexOf("/") + 1);
                File file = new File(rootPath + path);
                // 当文件存在时，删除文件
                if (file.exists()) {
                    fileUtils.delete(rootPath + path);
                }
            }

        });

        taskTopicDatumMapper.delTaskTopicDatumByTaskTopicIds(taskTopicIds);
    }


    @Override
    public void saveMeetingDatumAll(TaskTopicDTO param, List<DatumUploadFileDTO> uploadFileInfoList, User user, String taskTopicId){

        //当前时间
        Date currDate = new Date();

        uploadFileInfoList.forEach((fileInfo) -> {

            TaskTopicDatum datum = new TaskTopicDatum();

            String fileNameExt = fileInfo.getSuffix();
            String fileName = fileInfo.getSourceName().replace("." + fileNameExt, "");

            String fileNameSimilar = fileName + "(";

            List<TaskTopicDatum> datumList = taskTopicDatumMapper.findMeetingDatumByFileNameAndTopicId(taskTopicId, fileName + "." + fileNameExt, fileNameSimilar, fileNameExt);

            if (datumList.size() == 0) {
                fileName = fileName + "." + fileNameExt;
            } else {
                //获得最后一个相同名称的文件名
                String fileNameSim = datumList.get(datumList.size() - 1).getFileName();
                //截去文件名称
                fileNameSim = fileNameSim.substring(fileNameSim.indexOf(fileName) + fileName.length());
                //截去文件格式名称
                fileNameSim = fileNameSim.replace("." + fileNameExt, "");
                if (StringUtils.isEmpty(fileNameSim) || "".equals(fileNameSim)) {
                    fileName = fileName + "(" + datumList.size() + ")." + fileNameExt;
                } else {
                    fileNameSim = fileNameSim.replace("(", "");
                    fileNameSim = fileNameSim.replace(")", "");
                    fileName = fileName + "(" + (Integer.valueOf(fileNameSim) + 1) + ")." + fileNameExt;
                }
            }
            datum.setTaskTopicId(taskTopicId);
            datum.setFileName(fileName);
            datum.setStatus(DatumStatus.normal.getValue());
            datum.setFileInitPath(fileInfo.getPath());
            datum.setFileRealPath(fileInfo.getPath());
            datum.setFileFormat(fileInfo.getFileFormatId());
            datum.setFileSize(fileInfo.getSize());
            datum.setFileExt(fileInfo.getSuffix());
//            datum.setFileMemo(datumMemo);
            datum.setFileUsage(DatumUsage.common.getValue());
            datum.setHasPassword(false);

            //保存文件资料
            this.save(datum);
        });

    }

    @Override
    public void updateTaskTopicDatumListCreator(String userId,User user) {
        List<TaskTopicDatum> taskTopicData = taskTopicDatumMapper.findTaskTopicDatumListByCreator(userId);
        //将任务议题创建者改为被继承者
        if(CollectionUtils.isNotEmpty(taskTopicData)){
            for (TaskTopicDatum taskTopicDatum : taskTopicData){
                if (taskTopicDatum.getCreator()!=null && taskTopicDatum.getCreator().equals(userId)){
                    taskTopicDatum.setCreator(user.getPkid());
                }

                if (taskTopicDatum.getFillUserId()!=null && taskTopicDatum.getFillUserId().equals(userId)){
                    taskTopicDatum.setFillUserId(user.getPkid());
                }
                this.updateById(taskTopicDatum);
            }
        }
    }
}
