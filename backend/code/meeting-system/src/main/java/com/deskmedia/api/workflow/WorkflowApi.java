package com.deskmedia.api.workflow;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.assignment.entity.TblAssignment;
import com.deskmedia.business.assignment.entity.TblAssignmentRelation;
import com.deskmedia.business.assignment.service.TblAssignmentRelationService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.workflow.dto.TblWorkflowApprovalDTO;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.business.workflow.entity.TblWorkflowManage;
import com.deskmedia.business.workflow.entity.TblWorkflowNode;
import com.deskmedia.business.workflow.entity.TblWorkflowRelation;
import com.deskmedia.business.workflow.service.TblWorkflowApprovalService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.business.workflow.service.TblWorkflowNodeService;
import com.deskmedia.business.workflow.service.TblWorkflowRelationService;
import com.deskmedia.enumer.*;
import org.apache.commons.compress.utils.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("workflow")
public class WorkflowApi extends BaseApi {
    private static final Logger logger = LoggerFactory.getLogger(WorkflowApi.class);

    @Autowired
    private TblWorkflowApprovalService tblWorkflowApprovalService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private TblWorkflowNodeService tblWorkflowNodeService;
    @Autowired
    private TblWorkflowRelationService tblWorkflowRelationService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private TblAssignmentRelationService tblAssignmentRelationService;


    /**
     * 查询流程模板列表
     *
     * @param params
     * @return
     */
    @PostMapping("/getWorkflowModelList")
    public ResultBean getWorkflowModelList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo") == 0 ? 1 : params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize") == 0 ? 10 : params.getIntValue("pageSize");

        String search = params.getString("search");

        Map<String, Object> sqlParams = new HashMap<>();
        sqlParams.put("search", search);
        sqlParams.put("isWorkflowTemplate", true);

        IPage<TblWorkflowManage> tblWorkflowManageList = tblWorkflowManageService.findPage(pageNo, pageSize, sqlParams);
        return new ResultBean(tblWorkflowManageList);
    }

    /**
     * 查询流程列表
     *
     * @param params
     * @return
     */
    @PostMapping("/getWorkflowList")
    public ResultBean getWorkflowList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo") == 0 ? 1 : params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize") == 0 ? 10 : params.getIntValue("pageSize");
        String creator = params.getString("creator");
//        TblWorkflowManage tblWorkflowManage = TblWorkflowManage.builder()
//                .isWorkflowTemplate(false)
//                .build();
//        if (creator != null) {
//            tblWorkflowManage.setCreator(creator);
//        }
        IPage<TblWorkflowManage> page = new Page<>(pageNo, pageSize);
        IPage<TblWorkflowManage> tblWorkflowManageList = tblWorkflowManageService.page(page, new LambdaQueryWrapperX<TblWorkflowManage>()
                .eq(TblWorkflowManage::getIsWorkflowTemplate, false)
                .eq(creator != null, TblWorkflowManage::getCreator, creator));
        return new ResultBean(tblWorkflowManageList);
    }

    /**
     * 新增流程，不包括节点
     *
     * @param params
     * @return
     */
    @PostMapping("/addWorkflow")
    public ResultBean addWorkflow(@RequestBody JSONObject params) {
        TblWorkflowManage tblWorkflowManage = TblWorkflowManage.builder()
                .workflowName(params.getString("workflowName"))
                .workflowType(params.getInteger("workflowType"))
                .isWorkflowTemplate(params.getBoolean("isWorkflowTemplate"))
                .workflowStatus(params.getInteger("workflowStatus"))
                .workflowNodeEncryptLevel(params.getString("workflowNodeEncryptLevel"))
                .build();
        boolean res = tblWorkflowManageService.save(tblWorkflowManage);
        return new ResultBean(res);
    }

    /**
     * 只修改流程，不对节点进行修改
     *
     * @param params
     * @return
     */
    @PostMapping("/modifyWorkflow")
    public ResultBean modifyWorkflowModel(@RequestBody JSONObject params) {
        TblWorkflowManage tblWorkflowManage = TblWorkflowManage.builder()
                .workflowName(params.getString("workflowName"))
                .workflowType(params.getInteger("workflowType"))
                .isWorkflowTemplate(params.getBoolean("isWorkflowTemplate"))
                .workflowStatus(params.getInteger("workflowStatus"))
                .workflowNodeEncryptLevel(params.getString("workflowNodeEncryptLevel"))
                .build();
        tblWorkflowManage.setPkid(params.getString("workflowId"));
        boolean res = tblWorkflowManageService.updateById(tblWorkflowManage);
        return new ResultBean(res);
    }

    /**
     * 暂定删除流程模版，仅删除流程模版，删除先判断节点是否还存在，如果节点还有，则无法删除
     *
     * @param params
     * @return
     */
    @PostMapping("/deleteWorkflow")
    public ResultBean deleteWorkflow(@RequestBody JSONObject params) {
        String id = params.getString("workflowId");
//        TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                .workflowId(id)
//                .build();
        long count = tblWorkflowNodeService.count(new LambdaQueryWrapperX<TblWorkflowNode>()
                .eq(TblWorkflowNode::getWorkflowId, id));
        if (count > 0) {
            return new ResultBean().fail("请先删除节点");
        }
        boolean res = tblWorkflowManageService.removeById(id);
        return new ResultBean(res);
    }

    /**
     * 批量删除流程模板
     *
     * @param params
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/deleteAllWorkflow")
    public ResultBean deleteAllWorkflow(@RequestBody JSONObject params) {
        List<String> workflowIds = params.getJSONArray("workflowIds").toJavaList(String.class);
        for (String workflowId : workflowIds) {
//            TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                    .workflowId(workflowId)
//                    .build();
            tblWorkflowNodeService.remove(new LambdaQueryWrapperX<TblWorkflowNode>()
                    .eq(TblWorkflowNode::getWorkflowId, workflowId));
        }
        boolean res = tblWorkflowManageService.removeByIds(workflowIds);
        return new ResultBean(res);
    }

    /**
     * 查询流程节点列表
     *
     * @param params
     * @return
     */
    @PostMapping("/getWorkNodeList")
    public ResultBean getWorkNodeList(@RequestBody JSONObject params) {
        String workflowId = params.getString("workflowId");
//        TblWorkflowNode tblWorkflowManage = TblWorkflowNode.builder()
//                .workflowId(workflowId)
//                .build();
        List<TblWorkflowNode> tblWorkflowNodeList = tblWorkflowNodeService.list(new LambdaQueryWrapperX<TblWorkflowNode>()
                .eq(TblWorkflowNode::getWorkflowId, workflowId));
        return new ResultBean(tblWorkflowNodeList);
    }

    /**
     * 批量插入节点
     *
     * @param params
     * @return
     */
    @PostMapping("/addWorkflowNodeList")
    public ResultBean addWorkflowNodeList(@RequestBody JSONObject params) {
        List<TblWorkflowNode> tblWorkflowNodeList = null;
        try {
            tblWorkflowNodeList = JSON.parseArray(params.getString("workflowNodeList"), TblWorkflowNode.class);
        } catch (Exception e) {
            return new ResultBean("参数错误");
        }
        boolean res = tblWorkflowNodeService.saveBatch(tblWorkflowNodeList);
        return new ResultBean(res);
    }

    /**
     * 批量修改节点
     *
     * @param params
     * @return
     */
    @PostMapping("/modifyWorkflowNodeList")
    public ResultBean modifyWorkflowNodeList(@RequestBody JSONObject params) {
        List<TblWorkflowNode> tblWorkflowNodeList = null;
        try {
            tblWorkflowNodeList = JSON.parseArray(params.getString("workflowNodeList"), TblWorkflowNode.class);
        } catch (Exception e) {
            return new ResultBean("参数错误");
        }
        Integer res = tblWorkflowNodeService.batchUpdateWorkflowNode(tblWorkflowNodeList);
        return new ResultBean(res);
    }


    /**
     * 修改节点
     *
     * @param params
     * @return
     */
    @PostMapping("/modifyWorkflowNode")
    public ResultBean modifyWorkflowNode(@RequestBody JSONObject params) {
        TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
                .workflowId(params.getString("workflowId"))
                .workflowNodeSequence(params.getInteger("workflowNodeSequence"))
                .workflowNodeName(params.getString("workflowNodeName"))
                .workflowNodeAction(params.getInteger("workflowNodeAction"))
                .workflowNodeUser(params.getString("workflowNodeUser"))
                .workflowNodeType(params.getInteger("workflowNodeType"))
                .build();
        tblWorkflowNode.setPkid(params.getString("workflowNodeId"));
        boolean res = tblWorkflowNodeService.updateById(tblWorkflowNode);
        return new ResultBean(res);
    }

    /**
     * 删除节点
     *
     * @param params
     * @return
     */
    @PostMapping("/deleteWorkflowNode")
    public ResultBean deleteWorkflowNode(@RequestBody JSONObject params) {
        String pkid = params.getString("workflowNodeId");
        if (pkid == null) {
            return new ResultBean("节点id不可为空");
        }
        boolean res = tblWorkflowNodeService.removeById(pkid);
        return new ResultBean(res);
    }

    /**
     * 删除流程全部节点
     *
     * @param params
     * @return
     */
    @PostMapping("/deleteAllWorkflowNode")
    public ResultBean deleteAllWorkflowNode(@RequestBody JSONObject params) {
        String workflowId = params.getString("workflowId");
        if (workflowId == null) {
            return new ResultBean().fail("节点id不可为空");
        }
//        TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                .workflowId(workflowId)
//                .build();
        boolean res = tblWorkflowNodeService.remove(new LambdaQueryWrapperX<TblWorkflowNode>()
                .eq(TblWorkflowNode::getWorkflowId, workflowId));
        return new ResultBean(res);
    }

    /**
     * 新增全部流程
     *
     * @param params
     * @return
     */
    @PostMapping("/addAllWorkflow")
    public ResultBean addAllWorkflow(@RequestBody JSONObject params) {
        TblWorkflowManage tblWorkflowManage = null;
        List<TblWorkflowNode> tblWorkflowNodeList = null;

        try {
            tblWorkflowManage = JSON.parseObject(params.getString("tblWorkflowManage"), TblWorkflowManage.class);
            tblWorkflowNodeList = JSON.parseArray(params.getString("workflowNodeList"), TblWorkflowNode.class);
        } catch (Exception e) {
            return new ResultBean("参数错误");
        }
        tblWorkflowManageService.insertAllWorkflow(tblWorkflowManage, tblWorkflowNodeList);
        return new ResultBean();
    }

    /**
     * 更新全部流程模版
     *
     * @param params
     * @return
     */
    @PostMapping("/modifyAllWorkflow")
    public ResultBean modifyAllWorkflow(@RequestBody JSONObject params) {
        TblWorkflowManage tblWorkflowManage = null;
        List<TblWorkflowNode> tblWorkflowNodeList = null;
        try {
            tblWorkflowManage = JSON.parseObject(params.getString("tblWorkflowManage"), TblWorkflowManage.class);
            tblWorkflowNodeList = JSON.parseArray(params.getString("workflowNodeList"), TblWorkflowNode.class);
        } catch (Exception e) {
            return new ResultBean("参数错误");
        }
        tblWorkflowManageService.updateAllWorkflow(tblWorkflowManage, tblWorkflowNodeList);
        return new ResultBean();
    }

    /**
     * 查询审批列表
     *
     * @param params
     * @return
     */
    @PostMapping("/getWorkApprovalList")
    public ResultBean getWorkApprovalList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo") == 0 ? 1 : params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize") == 0 ? 10 : params.getIntValue("pageSize");
        String workflowId = params.getString("workflowId");
        String workflowNodeId = params.getString("workflowNodeId");
        String approvalUser = params.getString("approvalUser");
        //超管可以看到所有
        // 当前登录人员id
        String userId = currSysUser().getPkid();
        if ("1".equals(userId)) {
            approvalUser = null;
        }
        IPage<TblWorkflowApprovalDTO> page = new Page<>(pageNo, pageSize);
        Integer workflowApprovalStatus = params.getInteger("workflowApprovalStatus");
        IPage<TblWorkflowApprovalDTO> tblWorkflowApprovalList = tblWorkflowApprovalService.getWorkApprovalList(page, workflowId, workflowNodeId, approvalUser, workflowApprovalStatus, null);
        return new ResultBean(tblWorkflowApprovalList);
    }

    /**
     * 流程审批
     *
     * @param params
     * @return
     */
    @PostMapping("/modifyWorkApproval")
    public ResultBean modifyWorkApproval(@RequestBody JSONObject params) {

        tblWorkflowApprovalService.modifyWorkApproval(params);
        return new ResultBean();
    }

    /**
     * 查询创建者的全部流程，不包括节点
     *
     * @param params
     * @return
     */
    @PostMapping("/getAllWorkflowByCreator")
    public ResultBean getAllWorkflowByCreator(@RequestBody JSONObject params) {
        String creator = params.getString("creator");
        int pageNo = params.getIntValue("pageNo") == 0 ? 1 : params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize") == 0 ? 10 : params.getIntValue("pageSize");
//        TblWorkflowManage tblWorkflowManage = TblWorkflowManage.builder()
//                .isWorkflowTemplate(false)
//                .build();
//        tblWorkflowManage.setCreator(creator);
        IPage<TblWorkflowManage> page = new Page<>(pageNo, pageSize);
        IPage<TblWorkflowManage> tblWorkflowManageList = tblWorkflowManageService.page(page, new LambdaQueryWrapperX<TblWorkflowManage>()
                .eq(TblWorkflowManage::getCreator, creator)
                .eq(TblWorkflowManage::getIsWorkflowTemplate, false));
        return new ResultBean(tblWorkflowManageList);
    }

    /**
     * 根据流程id增删改全部节点
     *
     * @param params
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/modifyAllWorkflowNodeList")
    public ResultBean modifyAllWorkflowNodeList(@RequestBody JSONObject params) {
        String workFlowId = params.getString("workflowId");
//        TblWorkflowNode tblWorkflowNode = TblWorkflowNode.builder()
//                .workflowId(workFlowId)
//                .build();
        tblWorkflowNodeService.remove(new LambdaQueryWrapperX<TblWorkflowNode>()
                .eq(TblWorkflowNode::getWorkflowId, workFlowId));
        List<TblWorkflowNode> tblWorkflowNodeList = JSON.parseArray(params.getString("workflowNodeList"), TblWorkflowNode.class);
        boolean result = tblWorkflowNodeService.saveBatch(tblWorkflowNodeList);
        return new ResultBean(result);
    }

    /**
     * 查询创建者的全部流程，不包括节点
     *
     * @param params
     * @return
     */
    @PostMapping("/getIsApprovalUser")
    public ResultBean getIsApprovalUser(@RequestBody JSONObject params) {
        String topicId = params.getString("topicId");

        //修改 校验是否有当前议题的权限
        Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(topicId));
        if (!topicPermission) {
            return error("您没有权限");
        }
//        TblWorkflowRelation tblWorkflowRelation = TblWorkflowRelation.builder()
//                .relationId(topicId)
//                .build();
        List<TblWorkflowRelation> relations = tblWorkflowRelationService.list(new LambdaQueryWrapperX<TblWorkflowRelation>()
                .eq(TblWorkflowRelation::getRelationId, topicId));
        if (CollectionUtil.isNotEmpty(relations)) {
            List<TblWorkflowNode> nodes = tblWorkflowNodeService.selectWorkflowNodeByWorkflowId(relations.get(0).getWorkflowId());
            for (TblWorkflowNode node : nodes) {
                if (node.getWorkflowNodeType() != null) {
                    if (node.getWorkflowNodeType().equals(WorkflowNodeTypeEnum.PARTICIPANT_SELECTION.getValue())) {
                        return new ResultBean(true);
                    }
                }
            }
        }
        return new ResultBean(false);
    }


    /**
     * 根据关联id获取全部审批节点
     *
     * @param params
     * @return
     */
    @PostMapping("relationNodeList")
    public ResultBean relationNodeList(@RequestBody JSONObject params) {
        String relationId = params.getString("relationId");
        Integer relationType = params.getInteger("relationType");
        Integer workflowType = params.getInteger("workflowType");
        String workflowId = params.getString("workflowId");

        if (BaseEntity.invalidPrimaryKey(relationId)) {
            return error("请输入业务关联id");
        }

        WorkflowRelationTypeEnum workflowRelationTypeEnum = WorkflowRelationTypeEnum.getEnumByValue(relationType);
        if (workflowRelationTypeEnum == null) {
            return error("请输入正确的关联类型");
        }

        WorkflowTypeEnum workflowTypeEnum = WorkflowTypeEnum.getEnumByValue(workflowType);
        if (workflowTypeEnum == null) {
            return error("请输入正确的流程类型");
        }
        String isEnableMeetingSecretLevel = "0";
        Integer encryptLevel;
        if (relationType.equals(WorkflowRelationTypeEnum.MEETING_ID.getValue())){
            Meeting meeting = meetingService.getById(relationId);
            encryptLevel = meeting.getEncryptLevel();
            String businessId = meeting.getTenantId();
            //List<ParamConfigBusiness> paramConfigBusinessList = paramConfigBusinessService.findList(businessId, Collections.singletonList("ENABLE_MEETING_SECRET_LEVEL"));
            Set<String> set = new HashSet<>();
            set.add("SYSTEM_LEVEL_SWITCH");
            List<ParamConfigSystem> paramConfigSystemList = paramConfigSystemService.findList(set);

            if (CollectionUtil.isNotEmpty(paramConfigSystemList)){
                if (paramConfigSystemList.get(0).getConfigValue().equals("true")){
                    isEnableMeetingSecretLevel = "1";
                }
            }
        } else {
            encryptLevel = null;
        }

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("relationType", relationType);
        queryParams.put("workflowType", String.valueOf(workflowType));
        queryParams.put("relationId", relationId);
        if (workflowId != null) {
            queryParams.put("workflowId", workflowId);
        }

        if (relationType==2){
            TblAssignmentRelation tblAssignmentRelation =tblAssignmentRelationService.lambdaQuery()
                    .eq(TblAssignmentRelation::getAssignmentId, relationId)
                    .eq(TblAssignmentRelation::getRelationType, 2)
                    .list().stream().findFirst().orElseGet(TblAssignmentRelation::new);
            queryParams.put("relationId", tblAssignmentRelation.getRelationId());
            queryParams.put("relationType", "4");
        }

        if (relationType==2&&workflowType==2){
            TblAssignmentRelation tblAssignmentRelation =tblAssignmentRelationService.lambdaQuery()
                    .eq(TblAssignmentRelation::getAssignmentId, relationId)
                    .eq(TblAssignmentRelation::getRelationType, 5)
                    .list().stream().findFirst().orElseGet(TblAssignmentRelation::new);
            TblWorkflowApproval tblWorkflowApproval = tblWorkflowApprovalService.getById(tblAssignmentRelation.getRelationId());
            queryParams = new HashMap<>();
            queryParams.put("workflowId", tblWorkflowApproval.getWorkflowId());
        }

        TblWorkflowRelation tblWorkflowRelations = tblWorkflowRelationService.findListByParams(queryParams).stream().findFirst().orElse(null);
        if (tblWorkflowRelations == null) {
            return error("未获取到流程关联信息");
        }


        workflowId = tblWorkflowRelations.getWorkflowId();
        List<TblWorkflowNode> nodeList = tblWorkflowNodeService.selectWorkflowNodeByWorkflowId(workflowId);

        if (CollectionUtil.isNotEmpty(nodeList) && !"0".equals(isEnableMeetingSecretLevel) && encryptLevel != null) {
            boolean hasDuplicates = nodeList.stream()
                    .collect(Collectors.groupingBy(TblWorkflowNode::getWorkflowNodeSequence))
                    .values()
                    .stream()
                    .anyMatch(list -> list.size() > 1);
            if (hasDuplicates){
                nodeList = nodeList.stream()
                        .filter(node -> !node.getWorkflowNodeAction().equals(1) || node.getWorkflowNodeBranch().equals(encryptLevel))
                        .collect(Collectors.toList());
            }
        }else {
            nodeList = nodeList.stream()
                    .filter(node -> !node.getWorkflowNodeAction().equals(1) || node.getWorkflowNodeBranch().equals(5))
                    .collect(Collectors.toList());
        }

        Map<String, List<TblWorkflowApproval>> nodeApprovalMap = tblWorkflowApprovalService.list(new LambdaQueryWrapperX<TblWorkflowApproval>()
                .in(TblWorkflowApproval::getWorkflowNodeId, nodeList.stream().map(TblWorkflowNode::getPkid).collect(Collectors.toSet()))).stream().collect(Collectors.groupingBy(TblWorkflowApproval::getWorkflowNodeId));

        for (TblWorkflowNode tblWorkflowNode : nodeList) {
            List<TblWorkflowApproval> approvalList = nodeApprovalMap.get(tblWorkflowNode.getPkid());
            if (CollUtil.isNotEmpty(approvalList)) {
                tblWorkflowNode.setTblWorkflowApproval(approvalList.get(0));
            }
        }
        return new ResultBean(nodeList);

    }


    /**
     * 查询审批列表
     *
     * @param params
     * @return
     */
    @PostMapping("/getWorkApprovalCount")
    public ResultBean getWorkApprovalCount(@RequestBody JSONObject params) {
        String approvalUser = params.getString("approvalUser");
        //超管可以看到所有
        // 当前登录人员id
        String userId = currSysUser().getPkid();
        if ("1".equals(userId)) {
            approvalUser = null;
        }
        Map<String, Integer> map = new HashMap<>();
        map.put("all", tblWorkflowApprovalService.countApproval(null, null, approvalUser, WorkflowApprovalStatusEnum.APPROVED.getValue(), null));
        map.put("assignment", tblWorkflowApprovalService.countApproval(null, null, approvalUser, WorkflowApprovalStatusEnum.APPROVED.getValue(), WorkflowRelationTypeEnum.TOPIC_ID.getValue()));
        map.put("meeting", tblWorkflowApprovalService.countApproval(null, null, approvalUser, WorkflowApprovalStatusEnum.APPROVED.getValue(), WorkflowRelationTypeEnum.MEETING_ID.getValue()));
        map.put("taskTopic", tblWorkflowApprovalService.countApproval(null, null, approvalUser, WorkflowApprovalStatusEnum.APPROVED.getValue(), WorkflowRelationTypeEnum.TASK_TOPIC_ID.getValue()));
        map.put("Minutes", 0);

        return new ResultBean(map);
    }


}
