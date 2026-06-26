package com.deskmedia.api.taskTopic;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.tasktopic.service.TaskTopicTemplateRelService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.dto.TaskTopicDTO;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.TaskTopicDetailsEnum;
import com.deskmedia.enumer.TaskTopicStatusEnum;
import com.deskmedia.enumer.UserType;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.tasktopic.entity.TaskTopicDatum;
import com.deskmedia.business.tasktopic.entity.TaskTopicDetails;
import com.deskmedia.business.tasktopic.service.TaskTopicDatumService;
import com.deskmedia.business.tasktopic.service.TaskTopicDetailsService;
import com.deskmedia.business.tasktopic.service.TaskTopicService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 任务议题Controller层
 * @Author YangAoDi
 * @Date 2022-02-17
 */
@Slf4j
@RestController
@RequestMapping("/taskTopic")
public class TaskTopicApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(TaskTopicApi.class);

    @Autowired
    private TaskTopicService taskTopicService;
    @Autowired
    private com.deskmedia.business.tasktopic.service.TaskTopicDatumService TaskTopicDatumService;
    @Autowired
    private TaskTopicDetailsService taskTopicDetailsService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private TaskTopicDatumService taskTopicDatumService;
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private TaskTopicTemplateRelService taskTopicTemplateRelService;
    @Autowired
    private MeetingService meetingService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;
    @Value("${upload.root}")
    private String rootPath;

    /**
     * 添加和修改议题和资料
     *
     * @param param
     * @param request
     * @param files
     * @return com.deskmedia.base.ResultBean
     * @author dengjunpeng
     * @date 2022/2/21
     */
    @RequestMapping("saveOrEdit")
    public ResultBean savetaskTopic(HttpServletRequest request, @RequestParam(required = false) MultipartFile[] files, TaskTopicDTO param) {

        ResultBean result = new ResultBean();

        //保存任务议题信息
        JSONObject obj = taskTopicService.saveTaskTopic(param, currSysUser());
        if (obj.getBoolean("status")) {

            List<String> topicDatumObjecetIds = new ArrayList<>();

            List<String> rmTopicDatumIds = param.getRmTopicDatumIds();

            if (CollectionUtils.isNotEmpty(rmTopicDatumIds)) {
                topicDatumObjecetIds.addAll(rmTopicDatumIds);

                //遍历删除文件
                topicDatumObjecetIds.forEach(id -> {

                    TaskTopicDatum taskTopicDatum = taskTopicDatumService.getById(id);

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

                //删除文件数据
                TaskTopicDatumService.removeByIds(topicDatumObjecetIds);
            }


            if (ArrayUtil.isNotEmpty(files)) {
                //上传资料
                List<DatumUploadFileDTO> uploadFileInfoList = datumUploadService.findUploadFileInfoList(files, MapUtil.getStr(obj, "taskTopicId"), uploadRoot, FilePathEnum.uploadFile_task_topic_datumFile.getValue(), checkPwdExtensionList);

                //新增资料文件
                TaskTopicDatumService.saveMeetingDatumAll(param, uploadFileInfoList, currSysUser(), MapUtil.getStr(obj, "taskTopicId"));
            }
        }
        result.setCode(!obj.getBoolean("status") ? ConstKit.FAIL : ConstKit.SUCCESS);
        result.setMsg(obj.getString("msg"));
        return result;
    }


    /**
     * 添加修改任务议题详情
     *
     * @param param
     * @return com.deskmedia.base.ResultBean
     * @author dengjunpeng
     * @date 2022/2/21
     */
    @RequestMapping("saveOrEditTaskTopicDetail")
    public ResultBean saveOrEditTaskTopicDetail(@RequestBody JSONObject param) {

        ResultBean result = new ResultBean();

        JSONObject jsonObject = taskTopicDetailsService.saveTaskTopicDetails(param, currSysUser());

        result.setCode(!jsonObject.getBoolean("status") ? ConstKit.FAIL : ConstKit.SUCCESS);
        result.setMsg(jsonObject.getString("msg"));

        return result;
    }


    /**
     * 审核
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author dengjunpeng
     * @date 2022/2/23
     */
    @PostMapping("audit")
    public ResultBean audit(@RequestBody JSONObject params) {

        Date currentDate = new Date();

        //任务议题id
        String taskTopicId = params.getString("taskTopicId");
        //审核状态
        Integer auditStatus = params.getInteger("auditStatus");
        //审核备注
        String approvalRemarks = params.getString("approvalRemarks");

        if (taskTopicId == null) {
            return error("任务议题id不能为空");
        }
        if (auditStatus == null) {
            return error("审核结果不能为空");
        }

        User user = currSysUser();

        //根据id获取任务议题
        TaskTopic taskTopic = taskTopicService.getById(taskTopicId);

        //只有会议秘书才能审核，并且会议秘书自己创建的会议不能自己审核
        //判断登录人员是否是会议秘书
        if (auditStatus.equals(TaskTopicStatusEnum.adopt.getValue()) || auditStatus.equals(TaskTopicStatusEnum.auditRefused.getValue())) {
            //判断当前用户是否是会议秘书
            boolean isSecretary = roleUserService.findUserToRolePermission(user.getPkid(), ConstKit.CONFERENCE_SECRETARY);

            //判断当前用户是否是admin
            if (!isSecretary && !(UserType.superManager.getValue().equals(user.getUserType()))) {
                throw new OtherException("暂无权限审核");
            }

            //验证预约是否已经审批过
            if (!(taskTopic.getStatus().equals(TaskTopicStatusEnum.edit.getValue()) || taskTopic.getStatus().equals(TaskTopicStatusEnum.audit.getValue()))) {
                throw new OtherException("任务议题审批已结束");
            }
        }

        //设置审核信息
        taskTopic.setStatus(auditStatus);
        taskTopic.setApprovalRemarks(approvalRemarks);

        // 更新审核状态 新逻辑 loongya

        taskTopicService.updateById(taskTopic);
        // 返回数据
        return new ResultBean();
    }


    /**
     * 获取任务议题列表
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("taskTopicList")
    public ResultBean taskTopicList(@RequestBody JSONObject params) {

        Integer pageNo = params.getIntValue("pageNo");
        Integer pageSize = params.getIntValue("pageSize");

        //当前登录人员id
        String currUserId = currSysUser().getPkid();

        params.put("userId", currUserId);

        //查询议题列表信息
        JSONObject taskTopics = taskTopicService.getTaskTopicListByUserId(pageNo, pageSize, params);

        return new ResultBean(taskTopics);
    }

    /**
     * 任务分配页面获取任务议题列表信息
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("getTaskTopicListByAssignedTasksTopic")
    public ResultBean getTaskTopicListByAssignedTasksTopic(@RequestBody JSONObject params) {

        Integer pageNo = params.getIntValue("pageNo");
        Integer pageSize = params.getIntValue("pageSize");

        //当前登录人员id
        String currUserId = currSysUser().getPkid();

        params.put("userId", currUserId);

        params.put("status", TaskTopicStatusEnum.organizedMeeting.getValue());

        JSONObject taskTopics = taskTopicService.getDisTaskTopicListByUserId(pageNo, pageSize, params);

        return new ResultBean(taskTopics);
    }

    /**
     * 获取可以组会的任务议题列表（已采纳，已组会）
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("getAdoptTaskTopicList")
    public ResultBean getAdoptTaskTopicList(@RequestBody JSONObject params) {

        Integer pageNo = params.getIntValue("pageNo");
        Integer pageSize = params.getIntValue("pageSize");

        String meetingId = params.getString("meetingId");

        //当前登录人员id
        String currUserId = currSysUser().getPkid();

        params.put("userId", currUserId);

        JSONObject taskTopics = taskTopicService.getAdoptTaskTopicListUserId(pageNo, pageSize, params);

        return new ResultBean(taskTopics);
    }

    /**
     * 获取任务列表
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("taskList")
    public ResultBean taskList(@RequestBody JSONObject params) {

        JSONObject result = new JSONObject();

        Integer pageNo = params.getIntValue("pageNo");
        Integer pageSize = params.getIntValue("pageSize");

        //当前登录人员id
        String currUserId = currSysUser().getPkid();

        params.put("userId", currUserId);

        IPage<TaskTopicDetails> tasks = taskTopicDetailsService.getTaskListByUserId(pageNo, pageSize, params);

        result.put("tasks", tasks);
        result.put("total", tasks.getTotal());

        return new ResultBean(result);
    }

    /**
     * 根据任务议题id获取任务议题详情
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("gettaskTopicByTopicId")
    public ResultBean gettaskTopicByTopicId(@RequestBody JSONObject params) {

        String taskTopicId = params.getString("taskTopicId");

        TaskTopic taskTopics = taskTopicService.getTaskTopicByTaskTopicId(taskTopicId);

        return new ResultBean(taskTopics);
    }

    /**
     * 根据任务id获取任务详情
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("gettaskByTaskId")
    public ResultBean gettaskByTaskId(@RequestBody JSONObject params) {

        JSONObject result = new JSONObject();

        //获取任务id
        String taskId = params.getString("taskId");

        TaskTopicDetails taskTopicDetails = taskTopicDetailsService.getById(taskId);

        //获取关联的任务议题信息
        TaskTopic taskTopic = taskTopicService.getById(taskTopicDetails.getTaskTopicId());

        String resultStr = JSON.toJSONString(taskTopicDetails);

        result = JSON.parseObject(resultStr);

        result.put("createTime", taskTopicDetails.getCreateTime());

        result.put("taskAbortTime", taskTopicDetails.getTaskAbortTime());

        result.put("taskTopicName", taskTopic.getTopicName());

        return new ResultBean(result);
    }

    /**
     * 根据任务议题id获取历史会议信息
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("getMeetingInfoByTaskTopicId")
    public ResultBean getMeetingInfoByTaskTopicId(@RequestBody JSONObject params) {

        String taskTopicId = params.getString("taskTopicId");

        JSONArray meetingList = taskTopicService.getMeetingInfoByTaskTopicId(taskTopicId);

        return new ResultBean(meetingList);
    }

    /**
     * 根据任务议题id获取任务信息
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("getTaskInfoByTaskTopicId")
    public ResultBean getTaskInfoByTaskTopicId(@RequestBody JSONObject params) {

        JSONObject result = new JSONObject();

        //获取参数
        Integer pageNo = params.getIntValue("pageNo");
        Integer pageSize = params.getIntValue("pageSize");

        IPage<TaskTopicDetails> taskTopicDetailsList = taskTopicDetailsService.getTaskInfoByTaskTopicId(pageNo, pageSize, params);

        result.put("taskTopicDetailsList", taskTopicDetailsList.getRecords());
        result.put("total", taskTopicDetailsList.getTotal());

        return new ResultBean(result);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务议题
     *
     * @Author:zhouxiong
     * @Date:2022年2月18日17:12:37
     */
    @PostMapping("/deleteTaskTopic")
    public ResultBean deleteTaskTopic(@RequestBody JSONObject params) {

        //获取删除议题id
        String deleteId = params.getString("deleteId");
        if (StrUtil.isEmpty(deleteId)) {
            return error("请选择需要删除项！");
        }
        String[] deleteIdArray = deleteId.split(",");
        List<String> deleteIdstrList = Arrays.asList(deleteIdArray);

        //调用议题删除方法
        taskTopicService.delAllTaskTopic(deleteIdstrList, rootPath);
        return new ResultBean().setMsg("删除成功");
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除任务
     *
     * @Author:zhouxiong
     * @Date:2022年2月18日17:12:37
     */
    @PostMapping("/deleteTask")
    public ResultBean deleteTaskByID(@RequestBody JSONObject params) {

        //获取删除任务id
        String deleteId = params.getString("deleteId");
        if (StrUtil.isEmpty(deleteId)) {
            return error("请选择需要删除项！");
        }
        String[] deleteIdArray = deleteId.split(",");
        List<String> deleteIdstrList = Arrays.asList(deleteIdArray);

        //调用任务删除方法
        taskTopicDetailsService.delTasksByTaskIds(deleteIdstrList);
        return new ResultBean().setMsg("删除成功");
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改议题状态
     *
     * @Author:zhouxiong
     * @Date:2022年2月18日17:12:37
     */
    @PostMapping("/updateTaskTopicStatus")
    public ResultBean updateTaskTopicStatus(@RequestBody JSONObject params) {

        //获取议题id
        String taskTopicIds = params.getString("taskTopicId");

        String[] taskTopicIdList = taskTopicIds.split(",");
        Integer status = params.getInteger("status");

        if (StrUtil.isBlank(taskTopicIds)) {
            return error("未获取到任务议题信息");
        }

        //如果议题修改状态为已结束，则查找议题下是否有未完成的任务
        if (status.equals(TaskTopicStatusEnum.completed.getValue())) {

            List<String> endTaskTopicIds = Arrays.asList(taskTopicIdList);
            //获取当前议题下的任务
            List<TaskTopicDetails> taskTopicDetails = taskTopicDetailsService.getTasksByTaskTopicIds(endTaskTopicIds);

            //判断当前议题下的任务是否全部完成
            if (CollectionUtils.isNotEmpty(taskTopicDetails)) {

                //获取为完成的任务
                List<TaskTopicDetails> taskTopicDetailsList = taskTopicDetails.stream().filter(taskTopicDetails1 -> taskTopicDetails1.getStatus().equals(TaskTopicDetailsEnum.unfinished.getValue())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(taskTopicDetailsList)) {
                    return error("当前议题下存在未完成的任务");
                }
            }
        }

        //逐个修改议题状态
        for (String taskTopicId : taskTopicIdList) {
            //获取议题信息
            TaskTopic taskTopic = taskTopicService.getById(taskTopicId);
            taskTopic.setStatus(status);
            taskTopicService.updateById(taskTopic);
        }

        return new ResultBean().setMsg("状态已修改");
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改任务状态
     *
     * @Author:zhouxiong
     * @Date:2022年2月18日17:12:37
     */
    @PostMapping("/updateTaskStatus")
    public ResultBean updateTaskStatus(@RequestBody JSONObject params) {

        String taskId = params.getString("taskId");

        Integer status = params.getInteger("status");

        if (taskId == null) {
            return error("未获取到任务信息");
        }

        TaskTopicDetails taskTopicDetails = taskTopicDetailsService.getById(taskId);

        taskTopicDetails.setStatus(status);

        taskTopicDetailsService.updateById(taskTopicDetails);


        return new ResultBean().setMsg("状态已修改");
    }

    /**
     * 获取待审批的任务列表
     *
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年2月17日18:28:48
     */
    @RequestMapping("approvalTaskTopicList")
    public ResultBean approvalTaskList() {

        //当前登录人员id
        String currUserId = currSysUser().getPkid();

        JSONObject params = new JSONObject();

        params.put("userId", currUserId);

        JSONObject taskTopics = taskTopicService.getapprovalTaskListByUserId(params);

        return new ResultBean(taskTopics);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改会议下议题状态为已组会
     *
     * @Author:zhouxiong
     * @Date:2022年2月18日17:12:37
     */
    @PostMapping("/updateTaskTopicStatusByMeetingId")
    public ResultBean updateTaskTopicStatusByMeetingId(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");

        if (meetingId == null) {
            return error("未获取到会议信息");
        }

        taskTopicService.updateTaskTopicLIstByMeetingId(meetingId);

        return new ResultBean().setMsg("状态已修改");
    }

}

