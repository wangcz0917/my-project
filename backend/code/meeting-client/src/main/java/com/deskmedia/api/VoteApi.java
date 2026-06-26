package com.deskmedia.api;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.deskmedia.api.request.*;
import com.deskmedia.api.response.VoteCommentListResponse;
import com.deskmedia.api.response.VoteListResponse;
import com.deskmedia.api.response.VoteResultResponse;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.vote.entity.*;
import com.deskmedia.business.vote.service.*;
import com.deskmedia.enumer.VoteAMethod;
import com.deskmedia.enumer.VoteDefaultItem;
import com.deskmedia.enumer.VoteItemTypeEnum;
import com.deskmedia.enumer.VoteStatus;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 投票模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("vote")
public class VoteApi extends BaseApi {

    @Autowired
    private VoteService voteService;
    @Autowired
    private VoteItemService voteItemService;
    @Autowired
    private VoteHistoryService voteHistoryService;
    @Autowired
    private TopicUserService topicUserService;
    @Resource
    private VoteExcludeService voteExcludeService;
    @Resource
    private VoteCommentService voteCommentService;
    /**
     * 获取投票列表
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/12/26 16:21
     */
    @Log(title = "获取投票列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list")
    public ResultBean list(@RequestBody VoteListRequest request){

        List<VoteListResponse> responses = new ArrayList<>();

        String userId = request.getUserId();
        String meetingId = request.getMeetingId();
        Set<String> topicIds = request.getTopicIds();

        if(BaseEntity.invalidPrimaryKey(meetingId)){
            return fail("请输入会议id");
        }



        Map<String, Object> queryMap = new HashMap<>();
        queryMap.put("meetingIds", Collections.singleton(meetingId));
        queryMap.put("topicIds", topicIds);
        queryMap.put("excludeUserIds", Collections.singleton(userId));

        List<Vote> voteList = voteService.findListByParams(queryMap);

        //获取投票主键集合
        List<String> voteIds = voteList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());

        //获取投票项列表
        List<VoteItem> voteItemList = voteItemService.findVoteItemByVoteIds(voteIds);
        Map<String, List<VoteItem>> voteItemMap = voteItemList.parallelStream().collect(Collectors.groupingBy(VoteItem::getVoteId));

        //获取投票排除人员
        List<VoteExclude> voteExcludeList = voteExcludeService.findVoteExcludeByVoteIds(voteIds);
        //这些投票是否排除列表
        Map<String, List<VoteExclude>> voteExcludeMap = voteExcludeList.parallelStream().collect(Collectors.groupingBy(VoteExclude::getVoteId));

        //获取用户投票记录
        List<String> userVoteHistory = new ArrayList<>();

        //如果用户id存在，则对数据进行限制
        if(BaseEntity.validPrimaryKey(userId)){
            userVoteHistory = voteHistoryService.findExistVoteIdsByUserIdAndVoteIds(voteIds, request.getUserId());
        }

        for (Vote vote : voteList) {


            //获取当前投票的投票项列表
            List<VoteItem> itemList = voteItemMap.getOrDefault(vote.getPkid(), new ArrayList<>());

            //获取当前投票的排除用户id列表
            List<String> voteExcludeUserIds = voteExcludeMap.getOrDefault(vote.getPkid(), new ArrayList<>()).parallelStream().map(VoteExclude::getUserId).collect(Collectors.toList());
            VoteListResponse response = VoteListResponse.entityTo(vote);
            response.setItems(VoteListResponse.entityTo(itemList));
            response.setExcludeUserIds(voteExcludeUserIds);
            response.setIsHadVoted(userVoteHistory.contains(vote.getPkid()));

            responses.add(response);

        }

        return ok(responses);
    }


    /**
     * 获取投票结果
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/12/26 16:21
     */
    @Log(title = "获取投票结果", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("result")
    public ResultBean result(@RequestBody VoteResultRequest request) {
        List<VoteResultResponse> responses = new ArrayList<>();
        String voteUserId = request.getVoteUserId();

        if(StrUtil.isBlank(request.getVoteId())){
            return fail("请输入投票id");
        }

        Vote vote = voteService.getById(request.getVoteId());
        if(vote == null){
            return fail("未获取到投票信息");
        }


        //获取投票项列表
        List<VoteItem> voteItemList = voteItemService.findVoteItemListByVoteId(request.getVoteId());

        //获取这些投票项的结果列表
        LambdaQueryWrapperX<VoteHistory> voteHistoryQuery = new LambdaQueryWrapperX<VoteHistory>().eq(VoteHistory::getVoteId, request.getVoteId());
        //指定某一用户的投票结果
        if(BaseEntity.validPrimaryKey(voteUserId)){
            voteHistoryQuery.eq(VoteHistory::getVoteUserId, voteUserId);
        }

        List<VoteHistory> voteHistoryList = voteHistoryService.list(voteHistoryQuery);
        //按照投票项分组
        Map<String, List<VoteHistory>> voteHistoryGroupMap = voteHistoryList.parallelStream().filter(o->StrUtil.isNotBlank(o.getVoteItemId())).collect(Collectors.groupingBy(VoteHistory::getVoteItemId));

        for (VoteItem voteItem : voteItemList) {
            //当前投票项的投票列表
            List<VoteHistory> voteHistories = voteHistoryGroupMap.getOrDefault(voteItem.getPkid(), new ArrayList<>());
            VoteResultResponse voteResultResponse = new VoteResultResponse();
            voteResultResponse.setTopicId(vote.getTopicId());
            voteResultResponse.setVoteId(vote.getPkid());
            voteResultResponse.setItemId(voteItem.getPkid());
            voteResultResponse.setUserIds(voteHistories.stream().map(VoteHistory::getVoteUserId).collect(Collectors.toList()));
            voteResultResponse.setItemScores(voteHistories.stream().filter(e -> e.getScore() != null).map(e -> e.getScore().intValue()).collect(Collectors.toList()));
            responses.add(voteResultResponse);
        }

        //统计自定义投票中弃权项的投票记录（只有自定义投票并且默认投票项是弃权才会产生）
        if(VoteItemTypeEnum.CUSTOM.getValue().equals(vote.getItemType()) && vote.getMethod().intValue() == VoteAMethod.NonVoting.getValue()){
            VoteResultResponse abandonResultResponse = new VoteResultResponse();
            abandonResultResponse.setTopicId(vote.getTopicId());
            abandonResultResponse.setVoteId(vote.getPkid());
            abandonResultResponse.setItemId(String.valueOf(VoteDefaultItem.QQ.getValue()));
            abandonResultResponse.setUserIds(voteHistoryGroupMap.getOrDefault(abandonResultResponse.getItemId(), new ArrayList<>()).stream().map(VoteHistory::getVoteUserId).collect(Collectors.toList()));
            responses.add(abandonResultResponse);
        }

        return ok(responses);
    }


    /**
     * 用户确定投票
     *
     * @return com.deskmedia.base.ResultBean<java.lang.Boolean>
     * @Author chenjiacheng
     * @Date 2019/7/8 11:08
     */
    @Log(title = "用户确定投票", event = LogEvent.add, module = MenuEnum.CLIENT)
    @PostMapping("determine")
    public ResultBean determine(@RequestBody VoteDetermineRequest request) {

        String voteId = request.getVoteId();
        String userId = request.getUserId();
        String nodeId = request.getNodeId();
        List<String> itemIds = request.getItemIds();
        List<Integer> itemScores = Optional.ofNullable(request.getItemScores()).orElse(Collections.EMPTY_LIST);
        String voteComment = request.getVoteComment();
        if (BaseEntity.invalidPrimaryKey(voteId)) {
            return fail("投票id不能为空");
        }

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return fail("用户id不能为空");
        }

        if (BaseEntity.invalidPrimaryKey(nodeId)) {
            return fail("终端id不能为空");
        }

        if (CollectionUtil.isEmpty(itemIds)) {
            return fail("请选择投票项");
        }


        //获取投票信息
        Vote vote = voteService.getById(request.getVoteId());

        //投票信息不能为空
        if (vote == null) {
            return fail("未获取到投票信息");
        }

        //判断投票状态
        if (!VoteStatus.progress.getValue().equals(vote.getStatus())) {
            return fail("该投票不在进行中！");
        }


        //获取当前用户投票记录
        List<VoteHistory> voteHistories = voteHistoryService.findVoteHistoryByVoteIdAndUserId(vote.getPkid(), userId);
        if (voteHistories != null && !voteHistories.isEmpty() && vote.getDoneType() == 0) {
            return fail("您已投过票，不能重复投票");
        }

        voteHistoryService.confirmVote(userId, nodeId, vote, itemIds, itemScores, voteComment);

        return ok();
    }








    /**
     * 修改投票信息
     *
     * @Author chenjiacheng
     * @Date 2019/7/8 11:32
     * @extra 如需修改其他信息 请将在service层拓展该方法
     */
    @Log(title = "修改投票信息", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("update")
    public ResultBean update(@RequestBody VoteUpdateRequest request) {

        String voteId = request.getVoteId();
        Integer status = request.getStatus();
        BaseEnum anEnum = BaseEnum.getEnumByValue(VoteStatus.class, status);

        if (voteId == null) {
            return fail("投票id不能为空");
        }

        if (status == null) {
            return fail("投票状态不能为空");
        }

        if(anEnum == null){
            return fail("未知的投票状态，请检查参数");
        }

        Vote vote = voteService.getById(voteId);

        if(vote == null){
            return fail("未获取到投票信息");
        }


        //修改为指定的投票状态
        voteService.changeStatus(voteId, status);

        //进行中的定时投票进行后台定时
        Vote timingVote = voteService.getById(voteId);
        if (timingVote.getTiming() > 0 && vote.getTopicId() != null && timingVote.getStatus().equals(VoteStatus.progress.getValue())) {
            voteService.voteTiming(timingVote, vote.getTopicId(), vote.getMeetingId());
        }else {
            // 取消投票或者完成投票移除map中的定时投票
            voteService.cancelVoteTiming(vote.getMeetingId());
        }

        return ok();
    }



    /**
     * 获取投票评议列表
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-12-18 11:38
     */
    @Log(title = "获取投票评议列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("comment/list")
    public ResultBean commentList(@RequestBody VoteCommentListRequest request) {

        List<String> voteIds = request.getVoteIds();
        List<String> userIds = request.getUserIds();


        if (CollUtil.isEmpty(voteIds) || CollUtil.isEmpty(userIds)) {
            return ok(Collections.emptyList());
        }

        LambdaQueryChainWrapper<VoteComment> query = voteCommentService.lambdaQuery();
        query.in(VoteComment::getVoteId, voteIds);

        if(CollUtil.isNotEmpty(userIds)){
            query.in(VoteComment::getUserId, userIds);
        }
        query.orderByDesc(BaseEntity::getCreateTime);

        List<VoteCommentListResponse> responses = query.list().stream().map(VoteCommentListResponse::entityTo).collect(Collectors.toList());
        return ok(responses);
    }

}
