package com.deskmedia.business.vote.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteExclude;
import com.deskmedia.business.vote.entity.VoteHistory;
import com.deskmedia.business.vote.entity.VoteItem;
import com.deskmedia.business.vote.mapper.VoteHistoryMapper;
import com.deskmedia.business.vote.mapper.VoteItemMapper;
import com.deskmedia.business.vote.mapper.VoteMapper;
import com.deskmedia.business.vote.service.VoteExcludeService;
import com.deskmedia.business.vote.service.VoteHistoryService;
import com.deskmedia.business.vote.service.VoteItemService;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.enumer.*;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.UUIDUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VoteServiceImpl extends BaseServiceImpl<VoteMapper, Vote> implements VoteService {


    @Autowired
    private VoteMapper voteMapper;
    @Autowired
    private VoteHistoryService voteHistoryService;
    @Autowired
    private VoteItemService voteItemService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private VoteItemMapper voteItemMapper;
    @Autowired
    private VoteHistoryMapper voteHistoryMapper;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Resource
    private VoteExcludeService voteExcludeService;

    //    private static ConcurrentHashMap<Integer, ExecutorService> voteScheduleMap = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, ExecutorService> voteScheduleMap = new ConcurrentHashMap<>();


    @Override
    public List<Vote> findListByParams(Map<String, Object> params) {
        return voteMapper.findListByParams(params);
    }

    @Override
    public IPage<Vote> findPageByParams(IPage<Vote> page, Map<String, Object> params) {
        return voteMapper.findPageByParams(page, params);
    }

    @Override
    public void changeStatus(String voteId, Integer voteStatus) {

        synchronized (this) {

            //获取投票信息
            Vote currentVote = voteMapper.selectById(voteId);

            //验证状态是否已经修改
            if (currentVote.getStatus().equals(voteStatus)) {
                return;
            }

            //判断是否将状态修改为开始
            if (VoteStatus.progress.getValue().equals(voteStatus)) {
                //删除所有投票记录
//                voteHistoryService.deletePhysicalByFieldValues(VoteHistory.Fields.voteId, Collections.singleton(currentVote.getPkid()));
                voteHistoryService.removePhysicalByFieldValues(VoteHistory.Fields.voteId, Collections.singleton(currentVote.getPkid()));
                currentVote.setStatus(voteStatus);
                updateById(currentVote);

            } else {

                //判断投票弃权类型
                if (!VoteAMethod.NotCount.getValue().equals(currentVote.getMethod())) {

                    //获取参会用户（过滤掉没座位的用户）
//                    List<TopicUser> topicUsers = topicUserService.findByFieldValues(TopicUser.Fields.topicId, Collections.singletonList(currentVote.getTopicId())).stream().filter(e -> BaseEntity.validPrimaryKey(e.getNodeId())).collect(Collectors.toList());
//                    List<VoteHistory> voteHistoryList = voteHistoryService.findByFieldValues(VoteHistory.Fields.voteId, Collections.singletonList(currentVote.getPkid()));
                    List<TopicUser> topicUsers = topicUserService.list(new LambdaQueryWrapperX<TopicUser>()
                            .eq(TopicUser::getTopicId, currentVote.getTopicId())).stream().filter(e -> BaseEntity.validPrimaryKey(e.getNodeId())).collect(Collectors.toList());
                    List<VoteHistory> voteHistoryList = voteHistoryService.list(new LambdaQueryWrapperX<VoteHistory>()
                            .eq(VoteHistory::getVoteId, currentVote.getPkid()));
                    Set<String> voteHistoryUserIds = voteHistoryList.stream().map(VoteHistory::getVoteUserId).collect(Collectors.toSet());
                    //未投票参会用户
                    List<TopicUser> nonTopicUserList = topicUsers.stream().filter(e -> !voteHistoryUserIds.contains(e.getUserId())).collect(Collectors.toList());
                    //获取请假人员
                    List<TopicUser> askOffTopicUserList = topicUsers.stream().filter(e -> UserSignTypeEnum.AskOff.getValue().equals(e.getUserSignStatus())).collect(Collectors.toList());
                    Set<String> askOffUserIds = askOffTopicUserList.stream().map(TopicUser::getUserId).collect(Collectors.toSet());

                    //获取不参与投票的人员ID
                    List<String> excludeUserIds = voteExcludeService.list(new LambdaQueryWrapperX<VoteExclude>()
                            .eq(VoteExclude::getVoteId, voteId)).stream().map(VoteExclude::getUserId).collect(Collectors.toList());

                    //去除不参与投票用户
                    nonTopicUserList.removeIf(e -> excludeUserIds.contains(e.getUserId()));
                    //去除请假的用户
                    nonTopicUserList.removeIf(e -> askOffUserIds.contains(e.getUserId()));


                    if (CollUtil.isNotEmpty(nonTopicUserList)) {

                        String defaultItemId = null;

                        //自定义投票项
                        if (VoteItemTypeEnum.CUSTOM.getValue().equals(currentVote.getItemType())) {

                            if (currentVote.getMethod().intValue() == VoteAMethod.Default.getValue()) {
                                VoteItem defaultItem = voteItemService.findDefaultItem(currentVote.getPkid());
                                if (defaultItem != null) {
                                    defaultItemId = defaultItem.getPkid();
                                }
                            } else {

                                defaultItemId = String.valueOf(VoteDefaultItem.QQ.getValue());
                            }
                        }
                        //默认投票项
                        else {
                            if(currentVote.getMethod() != null){
                                if (currentVote.getMethod().intValue() == VoteAMethod.Default.getValue() || currentVote.getMethod().intValue() == VoteAMethod.NonVoting.getValue()) {
                                    VoteItem defaultItem = voteItemService.findDefaultItem(currentVote.getPkid());
                                    if (defaultItem != null) {
                                        defaultItemId = defaultItem.getPkid();
                                    }
                                }
                            }
                        }


                        if (BaseEntity.validPrimaryKey(defaultItemId) || String.valueOf(VoteDefaultItem.QQ.getValue()).equals(defaultItemId)) {
                            List<VoteHistory> voteHistories = new ArrayList<>();
                            for (TopicUser topicUser : nonTopicUserList) {
                                VoteHistory voteHistory = new VoteHistory();
                                voteHistory.setVoteId(currentVote.getPkid());
                                voteHistory.setVoteUserId(topicUser.getUserId());
                                voteHistory.setNodeId(topicUser.getNodeId());
                                voteHistory.setVoteItemId(defaultItemId);
                                voteHistories.add(voteHistory);
                            }
                            voteHistoryService.saveBatch(voteHistories);
                        }
                    }
                }

                currentVote.setStatus(voteStatus);
                updateById(currentVote);
                updateTotalNum(currentVote.getMeetingId(), voteId);
            }

        }


    }

    @Override
    public Vote findApiByVoteId(String voteId) {


        return voteMapper.selectById(voteId);
    }

    @Override
    public void deleteByIds(Set<String> ids) {

        if (CollectionUtil.isEmpty(ids)) {
            return;
        }


        super.removeByIds(ids);
        voteItemService.remove(new LambdaQueryWrapperX<VoteItem>().in(VoteItem::getVoteId, ids));
        voteHistoryService.remove(new LambdaQueryWrapperX<VoteHistory>().in(VoteHistory::getVoteId, ids));
        voteExcludeService.remove(new LambdaQueryWrapperX<VoteExclude>().in(VoteExclude::getVoteId, ids));
    }


    @Override
    public void updateTotalNum(String meetingId, String voteId) {
        // 获取当前正在进行的议题
        MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
        // 声明人数变量
        Long usercount = 0L;
        if (meetingTopic != null) {
            // 查找当前议题下的议员
            usercount = topicUserService.findCountJoinMeetingUser(meetingId, meetingTopic.getPkid());
        } else {
            // 查找当前会议下的总人数 按照人员去重
            usercount = topicUserService.findCountJoinMeetingUser(meetingId, null);
        }
        List<VoteExclude> voteExcludes = voteExcludeService.list(new LambdaQueryWrapperX<VoteExclude>()
                .eq(VoteExclude::getVoteId, voteId));
        usercount = usercount - voteExcludes.size();
        // 更新总票数
        Vote vote = new Vote();
        vote.setPkid(voteId);
        vote.setTotalNum(Math.toIntExact(usercount));
        this.updateById(vote);
    }

    @Override
    public void updateTotalNumAndChangeStatus(String voteId, Integer voteStatus, String topicId, String meetingId) {

        synchronized (this) {

            Vote vote = getById(voteId);

            //判断状态是否已经更改
            if (vote.getStatus().intValue() == voteStatus.intValue()) {
                return;
            }

            // 更新当前议题的总票数
            updateTotalNum(meetingId, voteId);
            // 更改会议状态
            changeStatus(voteId, voteStatus);
        }

    }


    @Override
    public void saveVote(Vote vote, User user) {

        if (BaseEntity.invalidPrimaryKey(vote.getPkid())) {

            vote.setStatus(VoteStatus.notStarted.getValue());
            vote.setCreator(user.getPkid());
            super.save(vote);

        } else {

            super.updateById(vote);

            //删除原投票项
            voteItemService.remove(new LambdaQueryWrapperX<VoteItem>()
                    .eq(VoteItem::getVoteId, vote.getPkid()));

            // 删除原不参与投票的人员
            voteExcludeService.remove(new LambdaQueryWrapperX<VoteExclude>()
                    .eq(VoteExclude::getVoteId, vote.getPkid()));
        }

        //保存投票项
        if ((VoteItemTypeEnum.CUSTOM.getValue().equals(vote.getItemType()) || VoteItemTypeEnum.SCORING.getValue().equals(vote.getItemType())) && CollUtil.isNotEmpty(vote.getVoteItems())) {

            Iterator<VoteItem> iterator = vote.getVoteItems().iterator();
            int i = 0;
            while (iterator.hasNext()) {
                i++;
                VoteItem voteItem = iterator.next();

                if (voteItem.getIsDelete()) {
                    iterator.remove();
                    continue;
                }
                if (!StringUtils.isEmpty(vote.getMethod()) && vote.getMethod().intValue() == VoteAMethod.Default.getValue()) {
                    // 默认项为空时默认为第一个选项
                    if (StringUtils.isEmpty(vote.getDefaultItemName()) && i == 1) {
                        voteItem.setIsDefault(true);
                    } else {
                        // 弃权方式非默认设置为false
                        voteItem.setIsDefault(!StringUtils.isEmpty(voteItem.getItemName()) && voteItem.getItemName().equals(vote.getDefaultItemName()));
                    }
                }
                //清空记默认时的默认值
                else {
                    if (voteItem.getIsDefault() != null || voteItem.getIsDefault()) {
                        voteItem.setIsDefault(false);
                    }
                }
                voteItem.setPkid(null);
                voteItem.setVoteId(vote.getPkid());
            }

            voteItemService.saveBatch(vote.getVoteItems());
        } else if (VoteItemTypeEnum.DEFAULT.getValue().equals(vote.getItemType())) {
            List<VoteItem> items = new ArrayList<>();
            Iterator<String> iterator = VoteDefaultItem.getallName().iterator();
            int i = 0;
            while (iterator.hasNext()) {
                i++;
                String itemName = iterator.next();
                VoteItem voteItem = new VoteItem();
                voteItem.setItemName(itemName);
                voteItem.setSort(i);
                voteItem.setVoteId(vote.getPkid());
                if (!StringUtils.isEmpty(vote.getMethod()) && VoteAMethod.Default.getValue().equals(vote.getMethod())) {
                    // 默认项为空时默认为第一个选项
                    if (StringUtils.isEmpty(vote.getDefaultItemName()) && i == 1) {
                        voteItem.setIsDefault(true);
                    } else {
                        voteItem.setIsDefault(voteItem.getItemName().equals(vote.getDefaultItemName()));
                    }
                }
                //记弃权
                else {
                    voteItem.setIsDefault(VoteAMethod.NonVoting.getValue().equals(vote.getMethod()) && VoteDefaultItem.QQ.getName().equals(voteItem.getItemName()));
                }
                items.add(voteItem);
            }
            voteItemService.saveBatch(items);

        }

        // 保存排除参与投票的参会人员
        List<VoteExclude> voteExcludes = new ArrayList<>();
        List<String> excludeUserIds = CollectionUtil.isNotEmpty(vote.getExcludeUserIds()) ? vote.getExcludeUserIds() : new ArrayList<>();
        for (String userId : excludeUserIds) {
            VoteExclude voteExclude = new VoteExclude();
            voteExclude.setVoteId(vote.getPkid());
            voteExclude.setUserId(userId);
            voteExcludes.add(voteExclude);
        }
        voteExcludeService.saveBatch(voteExcludes);

    }


    @Override
    public void copyVoteInfo(String tempMeetingId, String newMeetingId, String tempTopicId, String newTopicId) {

        LambdaQueryWrapperX<Vote> wrapperX = new LambdaQueryWrapperX<>();
        if (tempTopicId != null) {
//            voteselect.setTopicId(tempTopicId);
            wrapperX.eq(Vote::getTopicId, tempTopicId);
        } else {
//            voteselect.setMeetingId(tempMeetingId);
            wrapperX.eq(Vote::getMeetingId, tempMeetingId);
        }
        //获取会议下所有投票
        List<Vote> voteList = voteMapper.selectList(wrapperX);

        if (voteList != null) {

            //获取会议信息
            Meeting meeting = meetingService.getById(newMeetingId);

            //当前时间
            Date currDate = new Date();

            for (int i = 0, len = voteList.size(); i < len; i++) {

                Vote oldVote = voteList.get(i);
//                VoteItem voteItemselect = new VoteItem();
//                voteItemselect.setVoteId(oldVote.getPkid());
                //获取原选项
                List<VoteItem> oldVoteItems = voteItemService.list(new LambdaQueryWrapperX<VoteItem>()
                        .eq(VoteItem::getVoteId, oldVote.getPkid()));

                Vote newVote = new Vote();
                //创建新选项
                List<VoteItem> newVoteItems = new ArrayList<>();

                BeanUtils.copyProperties(oldVote, newVote);

                newVote.setPkid(null);
                newVote.setMeetingId(meeting.getPkid());
                newVote.setTopicId(newTopicId);
                newVote.setExternalKey(UUIDUtils.getUUID());
                newVote.setStatus(VoteStatus.notStarted.getValue());

                super.save(newVote);

                //如果选项不为空则复制选项
                if (!(oldVoteItems == null && oldVoteItems.isEmpty())) {

                    Iterator<VoteItem> voteItemIterator = oldVoteItems.iterator();

                    while (voteItemIterator.hasNext()) {

                        VoteItem oldVoteItem = voteItemIterator.next();

                        VoteItem newVoteItem = new VoteItem();

                        //复制属性信息
                        BeanUtils.copyProperties(oldVoteItem, newVoteItem);
                        newVoteItem.setPkid(null);
                        newVoteItem.setVoteId(newVote.getPkid());
                        newVoteItems.add(newVoteItem);
                    }
                }


                if (CollUtil.isNotEmpty(newVoteItems)) {

                    voteItemService.saveBatch(newVoteItems);
                }

            }


        }
    }

    @Override
    public Integer findVoteMaxSort(String meetingId) {
        return voteMapper.findVoteMaxSort(meetingId);
    }

    @Override
    public void editVoteItem(Vote vote) {

        Date currDate = new Date();

        Iterator<VoteItem> iterator = vote.getVoteItems().iterator();

        while (iterator.hasNext()) {

            VoteItem voteItem = iterator.next();

            //删除
            if (voteItem.getIsDelete()) {
                iterator.remove();

                voteItemService.removeById(voteItem.getPkid());

                //删除投票记录
                voteHistoryService.remove(new LambdaQueryWrapperX<VoteHistory>()
                        .eq(VoteHistory::getVoteItemId, voteItem.getPkid()));

            }
            //修改或新增
            else {

                if (BaseEntity.validPrimaryKey(voteItem.getPkid())) {

                    iterator.remove();

                    //更新
                    voteItemService.updateById(voteItem);

                } else {

                    voteItem.setVoteId(vote.getPkid());
                }
            }


        }

        if (vote.getVoteItems() != null && !vote.getVoteItems().isEmpty()) {

            voteItemService.saveBatch(vote.getVoteItems());
        }


        super.updateById(vote);
    }

    @Override
    public List<String> findNotVoteNicknameList(String meetingId, String voteId, String topicId, List<String> excludeUserIds) {
        return voteMapper.findNotVoteNicknameList(meetingId, voteId, topicId, excludeUserIds);
    }


    @Override
    public List<Vote> findVotesByMeetingIds(List<String> meetingIds) {
        return voteMapper.findVotesByMeetingIds(meetingIds);
    }

    @Override
    public void voteTiming(Vote vote, String topicId, String meetingId) {
        //先移除此会议中倒计时的投票
        cancelVoteTiming(meetingId);
        //设置倒计时投票
        ScheduledExecutorService schedule = Executors.newSingleThreadScheduledExecutor();
        schedule.schedule(() -> {
            //获取投票最新的状态，已经是结束了就不用发websocket
            Vote newVote = getById(vote.getPkid());
            int newStatus = newVote.getStatus();
            //voteScheduleMap.remove(vote.getPkid());
            log.info(vote.getTitle() + "结束投票");
            this.updateTotalNumAndChangeStatus(vote.getPkid(), VoteStatus.ended.getValue(), topicId, meetingId);
            JSONObject content = new JSONObject();
            content.put("voteId", vote.getPkid());
            content.put("topicId", vote.getTopicId());
            List<String> excludeUserIds = CollectionUtil.isNotEmpty(vote.getExcludeUserIds()) ? vote.getExcludeUserIds() : new ArrayList<>();
            content.put("excludeUserIds", excludeUserIds);
            List<TopicUser> topicUsers = topicUserService.getTopicUsers(meetingId, topicId);
            String[] topicUserIds = topicUsers.stream().map(BaseEntity::getPkid).toArray(String[]::new);
            WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(meetingId);
            if (webSocketConfig != null && newStatus != VoteStatus.ended.getValue()) {
                // 结束投票
                String socketDownloadCommand = SocketSend.composeSendInfo("voteEnd",
                        content.toJSONString(), null, meetingId, topicUserIds,
                        new Integer[]{ClientType.SYSTEM.getValue(), ClientType.ELEVATOR.getValue(), ClientType.PAD.getValue(), ClientType.PAD_BIG_SCREEN.getValue()});
                // 请求的websocket地址
                String address = webSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == webSocketConfig.getIsOpenInternalAddress()) {
                    // 是开启则获取内部的websocketIP地址
                    address = webSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, socketDownloadCommand);
            } else if (webSocketConfig == null) {
                log.error("未获取到websocket配置");
            }
        }, vote.getTiming(), TimeUnit.SECONDS);
        //voteScheduleMap.put(vote.getPkid(), schedule);
        voteScheduleMap.put(meetingId, schedule);
    }

    @Override
    public void cancelVoteTiming(String meetingId) {
        ExecutorService schedule = voteScheduleMap.get(meetingId);
        if (schedule != null) {
            schedule.shutdownNow();
            //voteScheduleMap.remove(voteId);
            voteScheduleMap.remove(meetingId);
        }
    }

    @Override
    public void updateSortList(JSONObject params) {
        JSONArray voteArr = params.getJSONArray("voteArr");
        Integer pageNo = params.getInteger("pageNo");
        pageNo = (pageNo - 1) * 50;
        List<Vote> updateVoteArrayList = new ArrayList<>();
        for (int i = 0; i < voteArr.size(); i++) {
            Vote vote = new Vote();
            pageNo = pageNo + 1;
            JSONObject job = voteArr.getJSONObject(i);
            vote.setPkid(job.getString("pkid"));
            vote.setSort(pageNo);
            updateVoteArrayList.add(vote);
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("list", updateVoteArrayList);
        voteMapper.updateSortList(param);
    }


    @Override
    public ByteArrayOutputStream exportExcel(Vote vote) {

        if(VoteItemTypeEnum.SCORING.getValue().equals(vote.getItemType())){
            return this.exportScoringExcel(vote);
        }
        //非评分投票
        else{
            return this.exportNormalExcel(vote);
        }
    }

    private ByteArrayOutputStream exportScoringExcel(Vote vote) {

        ByteArrayOutputStream out = new ByteArrayOutputStream();


        Meeting meeting = Optional.ofNullable(meetingService.getById(vote.getMeetingId())).orElseGet(Meeting::new);
        MeetingTopic meetingTopic = Optional.ofNullable(meetingTopicService.getById(vote.getTopicId())).orElseGet(MeetingTopic::new);

        List<VoteItem> itemList = voteItemService.lambdaQuery().eq(VoteItem::getVoteId, vote.getPkid()).orderByAsc(VoteItem::getSort).list();
        Map<String, List<VoteHistory>> voteHistoryMap = voteHistoryService.lambdaQuery().eq(VoteHistory::getVoteId, vote.getPkid()).list().stream().collect(Collectors.groupingBy(VoteHistory::getVoteItemId));


        List<Map<String, String>> exportItemList = new ArrayList<>();
        Double totalItemAverage = 0D;
        List<BigDecimal> eachItemAverageList = new ArrayList<>();
        for (int i = 0; i < itemList.size(); i++) {
            VoteItem voteItem = itemList.get(i);
            List<VoteHistory> voteHistoryList = Optional.ofNullable(voteHistoryMap.get(voteItem.getPkid())).orElseGet(ArrayList::new);
            BigDecimal itemAverage = BigDecimal.ZERO;
            List<BigDecimal> itemScoreList = voteHistoryList.stream().map(e -> Optional.ofNullable(e.getScore()).orElse(BigDecimal.ZERO)).collect(Collectors.toList());
            //计算单项的得分的平均分
            if(CollUtil.isNotEmpty(itemScoreList)){
                itemAverage = itemScoreList.stream().reduce(BigDecimal.ZERO, BigDecimal::add).divide(new BigDecimal(itemScoreList.size()), 2, RoundingMode.HALF_UP);
            }
            Map<String, String> exportItemMap = new HashMap<>();
            int itemIndex = i + 1;
            exportItemMap.put("indexText", "评分项" + itemIndex);
            exportItemMap.put("name", voteItem.getItemName());
            exportItemMap.put("average", String.valueOf(itemAverage.doubleValue()));
            exportItemList.add(exportItemMap);
            eachItemAverageList.add(itemAverage);
        }

        //计算所有项的得分的平均分
        totalItemAverage = eachItemAverageList.stream().reduce(BigDecimal.ZERO, BigDecimal::add).divide(new BigDecimal(eachItemAverageList.size()), 2, RoundingMode.HALF_UP).doubleValue();

        Map<String, Object> map = new HashMap<>();
        map.put("meetingName", meeting.getMeetingName());
        map.put("topicName", meetingTopic.getTitle());
        map.put("voteName", vote.getTitle());
        map.put("anonymousText", Optional.ofNullable(vote.getIsAnonymous()).map(e -> e ? "实名模式" : "匿名模式").orElse(null));
        map.put("voteDontTypeText", Arrays.stream(VoteDoneType.values()).filter(e -> e.getValue().equals(vote.getDoneType())).map(VoteDoneType::getName).findFirst().orElse(null));
        map.put("totalItemAverage", String.valueOf(totalItemAverage.doubleValue()));
        map.put("itemList", exportItemList);

        TemplateEngine engine = TemplateUtil.createEngine(new TemplateConfig(StandardCharsets.UTF_8,"freemarker", TemplateConfig.ResourceMode.CLASSPATH));
        Template template = engine.getTemplate("scoringVoteExportTemplate.ftl");
        template.render(map, out);
        return out;
    }

    private ByteArrayOutputStream exportNormalExcel(Vote vote) {

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        Meeting meeting = Optional.ofNullable(meetingService.getById(vote.getMeetingId())).orElseGet(Meeting::new);
        MeetingTopic meetingTopic = Optional.ofNullable(meetingTopicService.getById(vote.getTopicId())).orElseGet(MeetingTopic::new);

        List<VoteItem> itemList = voteItemService.lambdaQuery().eq(VoteItem::getVoteId, vote.getPkid()).orderByAsc(VoteItem::getSort).list();
        Map<String, List<VoteHistory>> voteHistoryMap = voteHistoryService.lambdaQuery().eq(VoteHistory::getVoteId, vote.getPkid()).list().stream().collect(Collectors.groupingBy(VoteHistory::getVoteItemId));

        List<Map<String, String>> exportItemList = new ArrayList<>();
        for (int i = 0; i < itemList.size(); i++) {
            VoteItem voteItem = itemList.get(i);
            List<VoteHistory> voteHistoryList = Optional.ofNullable(voteHistoryMap.get(voteItem.getPkid())).orElseGet(ArrayList::new);
            Map<String, String> exportItemMap = new HashMap<>();
            int itemIndex = i + 1;
            exportItemMap.put("indexText", "选项" + itemIndex);
            exportItemMap.put("name", voteItem.getItemName());
            exportItemMap.put("itemVoteNum", String.valueOf(voteHistoryList.size()));
            exportItemList.add(exportItemMap);
        }

        //自定义投票，导出添加弃权项
        if(VoteItemTypeEnum.CUSTOM.getValue().equals(vote.getItemType())){
            Map<String, String> abandonItemMap = new HashMap<>();
            abandonItemMap.put("indexText", "选项" + (exportItemList.size() + 1));
            abandonItemMap.put("name", "弃权");
            abandonItemMap.put("itemVoteNum", String.valueOf(Optional.ofNullable(voteHistoryMap.get(String.valueOf(VoteDefaultItem.QQ.getValue()))).orElseGet(ArrayList::new).size()));
            exportItemList.add(abandonItemMap);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("meetingName", meeting.getMeetingName());
        map.put("topicName", meetingTopic.getTitle());
        map.put("voteName", vote.getTitle());

        map.put("multipleText", Optional.ofNullable(vote.getIsMultiple()).map(e -> new Integer(1).equals(e) ? "多选投票" : "单选投票").orElse(null));
        map.put("anonymousText", Optional.ofNullable(vote.getIsAnonymous()).map(e -> e ? "匿名模式" : "实名模式").orElse(null));
        map.put("voteDontTypeText", Arrays.stream(VoteDoneType.values()).filter(e -> e.getValue().equals(vote.getDoneType())).map(VoteDoneType::getName).findFirst().orElse(null));
        map.put("defaultItemText", Arrays.stream(VoteAMethod.values()).filter(e -> e.getValue().equals(vote.getMethod())).map(VoteAMethod::getName).findFirst().orElse(null));
        if(VoteAMethod.Default.getValue().equals(vote.getMethod())){
            map.put("defaultItemText", itemList.parallelStream().filter(VoteItem::getIsDefault).map(VoteItem::getItemName).findFirst().orElse(""));
        }
        map.put("itemList", exportItemList);

        TemplateEngine engine = TemplateUtil.createEngine(new TemplateConfig(StandardCharsets.UTF_8,"freemarker", TemplateConfig.ResourceMode.CLASSPATH));
        Template template = engine.getTemplate("normalVoteExportTemplate.ftl");
        template.render(map, out);
        return out;
    }

}
