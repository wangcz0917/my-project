package com.deskmedia.api.vote;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.vote.entity.*;
import com.deskmedia.business.vote.service.*;
import com.deskmedia.enumer.*;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.StringUtil;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Created with IntelliJ IDEA.
 * Description: 投票管理
 *
 * @Author:guoxiongxiong
 * @Date:16:38 2018/9/4
 */
@RestController
@RequestMapping("/vote")
public class VoteApi extends BaseApi {
    @Autowired
    private VoteService voteService;

    @Autowired
    private VoteItemService voteItemService;

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private VoteHistoryService voteHistoryService;
    @Autowired
    private UserService userService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Resource
    private VoteExcludeService voteExcludeService;
    @Resource
    private TopicUserService topicUserService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private VoteCommentService voteCommentService;


    @Value("${upload.root}")
    private String uploadRoot;

    @Log(title = "获取投票列表", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("page")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean page(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");


        Map<String, Object> queryParams = new HashMap<>();
        String voteSearch = params.getString("voteSearch");
        String meetingId = params.getString("meetingId");
        String topicId = params.getString("topicId");

        queryParams.put("voteSearch", voteSearch);
        queryParams.put("meetingId", meetingId);
        queryParams.put("topicId", topicId);

        // 转换成Integer类型
        Integer isTiming = params.getInteger("isTiming");
        queryParams.put("isTiming", isTiming);
        //管理员只能看见自己创建的投票  @yhb 2019/4/22
        queryParams.put("creator", currSysUser().getPkid());

        // 当前登录人员信息
        User user = currSysUser();
        // 除了自己创建的以外，会议室管理员还能看到自己管理的会议室下所有投票
        List<String> roomNos = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                .eq(RoomUserRel::getUserId, user.getPkid())).stream().map(RoomUserRel::getRoomNo).collect(Collectors.toList());

        // 若不是会议室管理员则判断是否有会议权限
        if (roomNos.isEmpty()) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        // 判断当前人员是否是超级管理员
        if (UserType.superManager.getValue().equals(user.getUserType()) || roomNos.size() > 0) {
            // 移除创建人查询条件，查询所有的投票
            queryParams.remove("creator");
        }

        IPage<Vote> page = new Page<>(pageNo, pageSize);
        IPage<Vote> votePage = voteService.findPageByParams(page, queryParams);

        for (Vote vote : votePage.getRecords()) {
            // 获取不参与当前投票的用户ID
            List<String> excludeUserIds = voteExcludeService.list(new LambdaQueryWrapperX<VoteExclude>()
                    .eq(VoteExclude::getVoteId, vote.getPkid())).stream().map(VoteExclude::getUserId).collect(Collectors.toList());
            vote.setExcludeUserIds(excludeUserIds);
        }
        return new ResultBean(votePage);
    }

    @Log(title = "删除投票", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/delete")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean deleteVoteByID(@RequestBody JSONObject params) {
        String deleteId = params.getString("deleteId");
        // 判空
        if (StringUtil.isEmpty(deleteId)) {
            throw new OtherException("请选择需要删除项");
        }
        String[] deleteIdArray = deleteId.split(",");
        Set<String> deleteIdList = new HashSet<>();
        Collections.addAll(deleteIdList, deleteIdArray);
        Set<String> deleteMeetingId = new HashSet<>();

        // 遍历
        for (String obj : deleteIdList) {
            // 判空
            if (null == obj) {
                continue;
            }
            // 查询
            Vote thisVote = this.voteService.getById(obj);
            deleteMeetingId.add(thisVote.getMeetingId());
            // 判定
            if (thisVote != null && VoteStatus.progress.getValue().equals(thisVote.getStatus())) {
                return error("正在进行中的投票无法删除");
            }
        }

        //验证是否有会议访问资格
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(deleteMeetingId);
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }
        voteService.deleteByIds(deleteIdList);
        return new ResultBean().setMsg("删除成功");
    }

    @Log(title = "保存投票", event = LogEvent.add, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/save")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean saveVote(@RequestBody Vote vote) {
        if (BaseEntity.validPrimaryKey(vote.getMeetingId())) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(vote.getMeetingId()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }
        String pkId = vote.getPkid();
        // 如果时修改
        if (pkId != null) {
            // 查询
            Vote thisVote = this.voteService.getById(pkId);
            // 判空
            if (thisVote == null) {
                return error("该投票不存在");
            }
            // 判断状态
            if (VoteStatus.progress.getValue().equals(thisVote.getStatus())) {
                return error("正在投票，不能修改");
            }
        }
        voteService.saveVote(vote, currSysUser());
        return new ResultBean();
    }

    @PostMapping("/get")
    public ResultBean getVote(@RequestBody JSONObject params) {
        String voteId = params.getString("voteId");
        Vote vote = voteService.getById(voteId);
        if (vote == null) {
            return new ResultBean();
        }
        JSONObject voteJson = new JSONObject();
        JSONArray voteItemArray = new JSONArray();
        voteJson.put("pkid", vote.getPkid());
        // 会议id
        voteJson.put("meetingId", vote.getMeetingId());
        // 议题id
        voteJson.put("topicId", vote.getTopicId());
        voteJson.put("vTitle", vote.getTitle());
        voteJson.put("vItemType", vote.getItemType());
        voteJson.put("doneType", vote.getDoneType());
        voteJson.put("isAnonymous", vote.getIsAnonymous());
        voteJson.put("isMultiple", vote.getIsMultiple());
        voteJson.put("sort", vote.getSort());
        voteJson.put("timing", vote.getTiming());
        voteJson.put("AMethod", vote.getMethod());
        voteJson.put("ext1", Integer.valueOf(vote.getExt1() == null ? "0" : vote.getExt1()));
        voteJson.put("ext2", Integer.valueOf(vote.getExt2() == null ? "0" : vote.getExt2()));
        voteJson.put("ext3", Integer.valueOf(vote.getExt3() == null ? "0" : vote.getExt3()));

        if (BaseEntity.validPrimaryKey(vote.getMeetingId())) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(vote.getMeetingId()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        List<VoteItem> voteItems = voteItemService.findVoteItemListByVoteId(vote.getPkid());
        if (CollUtil.isNotEmpty(voteItems)) {

            voteItems.forEach(voteItem -> {

                JSONObject voteItemJson = new JSONObject();
                voteItemJson.put("pkid", voteItem.getPkid());
                voteItemJson.put("itemName", voteItem.getItemName());
                voteItemJson.put("sort", voteItem.getSort());
                voteItemJson.put("isDefault", voteItem.getIsDefault());
                voteItemJson.put("updateTime", voteItem.getUpdateTime());

                voteItemArray.add(voteItemJson);
            });
        }
        voteJson.put("voteItems", voteItemArray);
        //获取不参加投票的用户
        List<String> excludeUserIds = Optional.ofNullable(voteExcludeService.list(new LambdaQueryWrapperX<VoteExclude>()
                .eq(VoteExclude::getVoteId, vote.getPkid()))).orElseGet(ArrayList::new).stream().map(VoteExclude::getUserId).collect(Collectors.toList());
        voteJson.put("excludeUserIds", excludeUserIds);

        return new ResultBean(voteJson);
    }

    @Log(title = "获取投票结果", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/getVoteResult")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean getNoticeSendee(@RequestBody JSONObject params) {
        String voteID = params.getString("voteID");
        Integer pageSize = params.getIntValue("pageSize");
        Integer pageNum = params.getIntValue("pageNum");

        Vote vote = voteService.getById(voteID);

        if (vote == null) {
            return new ResultBean();
        }

        if (BaseEntity.validPrimaryKey(vote.getMeetingId())) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(vote.getMeetingId()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        JSONObject voteItemData = new JSONObject();
        JSONArray voteItemArray = new JSONArray();
        // 获取不参与当前投票的人员
        List<String> excludeUserIds = voteExcludeService.list(new LambdaQueryWrapperX<VoteExclude>()
                .eq(VoteExclude::getVoteId, voteID)).stream().map(VoteExclude::getUserId).collect(Collectors.toList());
        // 获取当前投票关联的议题下请假人员
        List<String> askOffUserIds = topicUserService.findTopicUserByTopicIdAndSignType(vote.getTopicId(), UserSignTypeEnum.AskOff.getValue()).stream().map(TopicUser::getUserId).collect(Collectors.toList());
        // 合并不参与投票和请假的用户id
        List<String> askOffAndExcludeUserIds = Stream.of(excludeUserIds, askOffUserIds).flatMap(Collection::stream).distinct().collect(Collectors.toList());

        IPage<VoteHistory> IPage = voteHistoryService.findVoteHistoryListByVoteIdAndAskOffAndExcludeUserIds(vote.getPkid(), askOffAndExcludeUserIds, pageNum, pageSize);

        List<VoteHistory> voteHistories = IPage.getRecords();
        if (voteHistories.size() > 0) {
            voteHistories.forEach(voteHistory -> {
                JSONObject voteItemJson = new JSONObject();
                voteItemJson.put("voteName", vote.getTitle());
                if (!vote.getIsAnonymous()) {
                    User user = userService.getById(voteHistory.getVoteUserId());
                    voteItemJson.put("userName", user == null ? "" : user.getUserName());
                } else {
                    voteItemJson.put("userName", "匿名");
                }
                //if (vote.getvItemType() == 1) {
                //    voteItemJson.put("itemName", (voteHistory.getVoteItemId() == -1) ? "反对" : (voteHistory.getVoteItemId() == 0 ? "弃权" : "赞同"));
                //} else {
                if (BaseEntity.invalidPrimaryKey(voteHistory.getVoteItemId())) {
                    voteItemJson.put("itemName", "弃权");
                } else {
                    VoteItem voteItem = voteItemService.getById(voteHistory.getVoteItemId());
                    voteItemJson.put("itemName", voteItem.getItemName());
                }
                // 分数
                voteItemJson.put("score", voteHistory.getScore());
                //}

                Node node = Optional.ofNullable(nodeService.getById(voteHistory.getNodeId())).orElseGet(Node::new);
                voteItemJson.put("nodeName", node.getNodeNo());
                voteItemJson.put("updateTime", voteHistory.getUpdateTime());
                voteItemJson.put("itemId", voteHistory.getVoteItemId());
                voteItemArray.add(voteItemJson);
            });
        }
        voteItemData.put("array", voteItemArray);
        voteItemData.put("size", IPage.getSize());
        voteItemData.put("total", IPage.getTotal());
        return new ResultBean(voteItemData);
    }

    @Log(title = "开始投票", event = LogEvent.edit, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/changeStatus")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean changeStatus(@RequestBody JSONObject params) {
        String voteID = params.getString("voteID");
        String meetingId = params.getString("meetingID");
        Integer status = params.getInteger("val");

        Meeting meeting = meetingService.getById(meetingId);
        if (meeting == null) {
            return error("未获取到会议信息");
        }

        if (BaseEntity.validPrimaryKey(meeting.getPkid())) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meeting.getPkid()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        VoteStatus voteStatus = BaseEnum.getEnumByValue(VoteStatus.class, status);
        if (voteStatus == null) {
            return error("请输入正确的投票状态");
        }

        //开始投票验证会议状态
        if (VoteStatus.progress.equals(voteStatus)) {
            if (!MeetingStatus.progress.getValue().equals(meeting.getStatus())) {
                return error("请先开始会议");
            }
        }

        if (!StringUtils.isEmpty(meetingId) && !StringUtils.isEmpty(voteID) && status.intValue() != 1) {
            voteService.updateTotalNum(meetingId, voteID);
        }
        // 查询正在进行的会议
//        MeetingTopic meetingTopic = new MeetingTopic();
//        meetingTopic.setMeetingId(meetingId);
//        meetingTopic.setStatus(MeetingTopicStatus.progress.getValue());
        List<MeetingTopic> meetingTopics = this.meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                .eq(MeetingTopic::getMeetingId, meetingId)
                .eq(MeetingTopic::getStatus, MeetingTopicStatus.progress.getValue()));
        MeetingTopic topic = null;
        if (meetingTopics == null || meetingTopics.size() == 0) {
            List<MeetingTopic> meetingTopicsOderBySortAndIdByMeetingId = meetingTopicService.getSortedMeetingTopicsByMeetingId(meetingId);
            if (meetingTopicsOderBySortAndIdByMeetingId != null && meetingTopicsOderBySortAndIdByMeetingId.size() > 0) {
                voteService.changeStatus(voteID, status);
                topic = meetingTopicsOderBySortAndIdByMeetingId.get(0);
            }
        } else {
            voteService.changeStatus(voteID, status);
            topic = meetingTopics.get(0);
        }


        Vote vote = voteService.getById(voteID);

        if (VoteStatus.progress.getValue() == status.intValue()) {
            //结束前一个的定时投票的定时器
            voteService.cancelVoteTiming(meetingId);
        }

        if (vote.getTiming() > 0) {
            if (VoteStatus.progress.getValue() == status.intValue()) {
                // 定时投票
                voteService.voteTiming(vote, topic.getPkid(), meetingId);
            } else {
                //取消投票或者完成投票移除map中的定时投票
                voteService.cancelVoteTiming(meetingId);
            }
        }

        // 如果是取消投票，清空投票历史记录
        if (VoteStatus.canceled.getValue() == status.intValue()) {
//            VoteHistory voteHistory = new VoteHistory();
//            voteHistory.setVoteId(voteID);
            voteHistoryService.remove(new LambdaQueryWrapperX<VoteHistory>()
                    .eq(VoteHistory::getVoteId, voteID));
        }

        return new ResultBean(vote);
    }

    @PostMapping("/getVoteChart")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean getVoteChart(@RequestBody JSONObject params) {
        String voteID = params.getString("voteID");
        Vote vote = voteService.getById(voteID);

        if (vote == null) {
            return new ResultBean();
        }

        if (BaseEntity.validPrimaryKey(vote.getMeetingId())) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(vote.getMeetingId()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        JSONObject voteJson = voteHistoryService.getViewResultsListByVoteId(voteID);
        return new ResultBean(voteJson);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取投票最大sort
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("/findVoteMaxSort")
    public ResultBean findVoteMaxSort(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");

        //会议ID不能为空
        if (meetingId == null) {
            return new ResultBean(ConstKit.DEFAULT_SORT);
        }

        //验证是否有会议访问资格
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }
        return new ResultBean(voteService.findVoteMaxSort(meetingId));
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据投票ID获取投票项
     *
     * @Author:chenjiacheng
     * @Date:2018/11/23 9:07
     */
    @RequestMapping("/findVoteItem")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean findVoteItem(@RequestBody JSONObject params) {

        String voteId = params.getString("voteId");

        //投票项ID不能为空
        if (voteId == null) {
            throw new OtherException("获取投票信息失败，请刷新后重试");
        }

        Vote vote = voteService.getById(voteId);
        if (BaseEntity.validPrimaryKey(vote.getMeetingId())) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(vote.getMeetingId()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        List<VoteItem> voteItems = voteItemService.findVoteItemByVoteId(voteId);

        return new ResultBean(voteItems);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 修改投票项
     *
     * @Author:chenjiacheng
     * @Date:2018/11/23 9:10
     */
    @PostMapping("/editVoteItem")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean editVoteItem(@RequestBody JSONObject params) {

        String voteId = params.getString("voteId");

        //投票项ID不能为空
        if (voteId == null) {
            throw new OtherException("获取投票信息失败，请刷新后重试");
        }

        //获取投票项
        Vote vote = voteService.findApiByVoteId(voteId);

        //投票不能为空
        if (voteId == null) {
            throw new OtherException("获取投票信息失败，请刷新后重试");
        }

        JSONArray items = params.getJSONArray("items");

        //投票项不能为空
        if (items == null || items.isEmpty()) {
            throw new OtherException("修改失败，未获取到投票项");
        }

        if (BaseEntity.validPrimaryKey(vote.getMeetingId())) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(vote.getMeetingId()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        }

        List<VoteItem> itemList = items.toJavaList(VoteItem.class);
        vote.setVoteItems(itemList);

        voteService.editVoteItem(vote);

        return new ResultBean();
    }

    /**
     * 更新投票排序
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/9/27
     */
    @PostMapping("updateSort")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean updateSort(@RequestBody JSONObject params) {
        voteService.updateSortList(params);
        return new ResultBean("修改成功");
    }




    /**
     * 导入投票
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-12-10 17:25
     */
    @PostMapping("importExcel")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean importExcel(@RequestParam(required = false) String topicId, @RequestParam(required = false) Integer itemType,  @RequestParam(required = false) MultipartFile file) {

        if(topicId == null){
            return error("请选择议题");
        }
        if(file == null){
            return error("请选择要导入的投票信息");
        }

        //默认投票类型
        VoteItemTypeEnum voteItemTypeEnum = Arrays.stream(VoteItemTypeEnum.values()).filter(e -> e.getValue().equals(itemType)).findFirst().orElse(null);

        if(voteItemTypeEnum == null){
            return error("请选择要导入的投票类型");
        }

        String voteTitle = null;
        Boolean isAnonymous = null;
        Integer voteTimer = null;
        Integer voteDefaultMethod = null;
        Integer voteDontType = null;
        Integer isMultiple = null;
        List<String> itemList = null;
        String voteDefaultItemStr = null;

        Map<String, Boolean> isAnonymousMap = new HashMap<>();
        isAnonymousMap.put("匿名评分", true);
        isAnonymousMap.put("实名评分", false);

        Map<String, Integer> isMultipleMap = new HashMap<>();
        isMultipleMap.put("多选投票", 1);
        isMultipleMap.put("单选投票", 0);

        try(InputStream inputStream = file.getInputStream()){
            ExcelReader reader = ExcelUtil.getReader(inputStream);
            voteTitle = Optional.ofNullable(reader.readCellValue(1, 0)).map(Object::toString).orElse("");
            String voteMode = Optional.ofNullable(reader.readCellValue(1, 1)).map(Object::toString).orElse("");
            String voteTimerStr = Optional.ofNullable(reader.readCellValue(1, 2)).map(Object::toString).orElse("0");
            String voteDefaultMethodStr = Optional.ofNullable(reader.readCellValue(1, 3)).map(Object::toString).orElse("");
            String voteDontTypeStr = Optional.ofNullable(reader.readCellValue(3, 1)).map(Object::toString).orElse("");
            String voteItemTypeStr = Optional.ofNullable(reader.readCellValue(3, 2)).map(Object::toString).orElse("");
            String voteDefaultItemIndexNameStr = Optional.ofNullable(reader.readCellValue(3, 3)).map(Object::toString).orElse("");

            isAnonymous = isAnonymousMap.get(voteMode);
            isMultiple = isMultipleMap.get(voteItemTypeStr);
            voteTimer =  Integer.valueOf(voteTimerStr);
            voteDontType = Arrays.stream(VoteDoneType.values()).filter(e -> e.getName().equals(voteDontTypeStr)).map(VoteDoneType::getValue).findFirst().orElse(null);
            voteDefaultMethod = Arrays.stream(VoteAMethod.values()).filter(e -> e.getName().equals(voteDefaultMethodStr)).map(VoteAMethod::getValue).findFirst().orElse(null);


            int itemStartLine = 4;
            if(voteItemTypeEnum.equals(VoteItemTypeEnum.SCORING)){
                itemStartLine = 3;
            }

            itemList = reader.readColumn(1, itemStartLine).stream().filter(Objects::nonNull).map(Object::toString).filter(e -> StrUtil.isNotBlank(StrUtil.trim(e))).collect(Collectors.toList());


            List<String> itemIndexNameList = reader.readColumn(0, itemStartLine).stream().filter(Objects::nonNull).map(Object::toString).filter(e -> StrUtil.isNotBlank(StrUtil.trim(e))).collect(Collectors.toList());

            if(StrUtil.isNotBlank(voteDefaultItemIndexNameStr)){
                for (int i = 0; i < itemIndexNameList.size(); i++) {
                    if(voteDefaultItemIndexNameStr.equals(itemIndexNameList.get(i))){
                        voteDefaultItemStr = itemIndexNameList.get(i);
                    }
                }
            }


        } catch (IOException e) {
            throw new OtherException("解析文件失败，请检查文件内容！", e);
        }


        if(StrUtil.isBlank(voteTitle)){
            return error("请输入投票标题");
        }
        if(isAnonymous == null){
            return error("请选择投票模式");
        }
        if(voteDontType == null){
            return error("请选择有效类型");
        }

        //普通投票才验证的参数
        if(VoteItemTypeEnum.CUSTOM.equals(voteItemTypeEnum) && isMultiple == null){
            return error("请选择选项模式");
        }
        //普通投票才验证的参数
        if(VoteItemTypeEnum.CUSTOM.equals(voteItemTypeEnum) && voteDefaultMethod == null){
            return error("请选择未投票默认类型");
        }
        if(VoteItemTypeEnum.CUSTOM.equals(voteItemTypeEnum) && VoteAMethod.Default.getValue().equals(voteDefaultMethod) && StrUtil.isBlank(voteDefaultItemStr)){
            return error("请选择默认投票项");
        }

        if(voteTimer == null || voteTimer < 0){
            return error("请输入投票定时时间");
        }
        if(CollUtil.isEmpty(itemList)){
            return error("请输入投票项");
        }else{
            if(itemList.size() > 100){
                return error("投票项数量不能超过100个！");
            }
        }
        List<VoteItem> voteItemList = new ArrayList<>();
        for (int i = 0; i < itemList.size(); i++) {
            String itemName = itemList.get(i);
            VoteItem voteItem = new VoteItem();
            voteItem.setItemName(itemName);
            voteItem.setSort(i);
            voteItem.setIsDefault(itemName.equals(voteDefaultItemStr));
            voteItemList.add(voteItem);
        }

        Long count = voteService.lambdaQuery().eq(Vote::getTopicId, topicId).count() + 1;

        Vote vote = new Vote();
        vote.setTitle(voteTitle);
        vote.setDoneType(voteDontType);
        vote.setIsMultiple(isMultiple);
        vote.setIsAnonymous(isAnonymous);
        vote.setItemType(voteItemTypeEnum.getValue());
        vote.setMethod(voteDefaultMethod);
        vote.setTiming(voteTimer);
        vote.setSort(count.intValue());

        MeetingTopic meetingTopic = meetingTopicService.getById(topicId);
        vote.setMeetingId(meetingTopic.getMeetingId());
        vote.setTopicId(meetingTopic.getPkid());
        vote.setVoteItems(voteItemList);
        voteService.saveVote(vote, currSysUser());

        return new ResultBean("导入成功");
    }

    /**
     * 下载普通投票导入模板
     * @param request
     * @param response
     * @author chenjc
     * @date 2024-12-16 15:34
     */
    @PostMapping("customVoteTemplate")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public void customVoteTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {



        final File faceZipFile = FileUtil.file(uploadRoot.concat(FilePathEnum.vote_import_template_path.getValue()).concat("/customVoteTemplate.xlsx"));
        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=投票导入模板.xlsx");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        try (FileInputStream inputStream = new FileInputStream(faceZipFile);
             OutputStream out = response.getOutputStream()) {
            byte[] bytes = new byte[1024];
            int readLen = -1;
            while ((readLen = inputStream.read(bytes)) != -1) {
                out.write(bytes, 0, readLen);
                out.flush();
            }
        }
    }

    /**
     * 下载评分投票导入模板
     * @param request
     * @param response
     * @author chenjc
     * @date 2024-12-16 15:34
     */
    @PostMapping("scoringVoteTemplate")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public void scoringVoteTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {

        final File faceZipFile = FileUtil.file(uploadRoot.concat(FilePathEnum.vote_import_template_path.getValue()).concat("/scoringVoteTemplate.xlsx"));
        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=评分投票导入模板.xlsx");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        try (FileInputStream inputStream = new FileInputStream(faceZipFile);
             OutputStream out = response.getOutputStream()) {
            byte[] bytes = new byte[1024];
            int readLen = -1;
            while ((readLen = inputStream.read(bytes)) != -1) {
                out.write(bytes, 0, readLen);
                out.flush();
            }
        }
    }

    /**
     * 获取投票评议列表
     * @param param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-12-18 11:38
     */
    @PostMapping("comment/list")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public ResultBean commentList(@RequestBody JSONObject param) {

        List<String> voteIds = Optional.ofNullable(param.getJSONArray("voteIds")).map(e -> e.toJavaList(String.class)).orElse(null);


        if (CollUtil.isEmpty(voteIds)) {
            return new ResultBean(Collections.emptyList());
        }

        LambdaQueryChainWrapper<VoteComment> query = voteCommentService.lambdaQuery();
        query.in(VoteComment::getVoteId, voteIds);
        query.orderByDesc(BaseEntity::getCreateTime);

        List<VoteComment> list = query.list();
        Map<String, User> userMap = userService.getMapByIds(list.stream().map(VoteComment::getUserId).collect(Collectors.toSet()));
        list.parallelStream().filter(e -> userMap.get(e.getUserId()) != null).forEach(e -> e.setCommentUserName(userMap.get(e.getUserId()).getNickname()));

        return new ResultBean(list);
    }

    /**
     * 导出投票信息
     * @param param
     * @param response
     * @author chenjc
     * @date 2024-12-16 15:34
     */
    @PostMapping("exportExcel")
    @PreAuthorize("@ss.hasPermission('meeting:vote:list')")
    public void exportExcel(@RequestBody JSONObject param, HttpServletResponse response) throws IOException {

        Vote vote = Optional.ofNullable(voteService.getById(param.getString("voteId"))).orElseGet(Vote::new);
        String exportFileTitle = Optional.ofNullable(vote.getTitle()).orElse("未知的投票");

        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename="+exportFileTitle+".xls");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        try(OutputStream out = response.getOutputStream();
            ByteArrayOutputStream outputStream = voteService.exportExcel(vote)){
            outputStream.writeTo(out);
        }
    }

}

