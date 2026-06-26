package com.deskmedia.business.vote.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.device.entity.CommandName;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.vote.entity.*;
import com.deskmedia.business.vote.mapper.VoteHistoryMapper;
import com.deskmedia.business.vote.service.VoteCommentService;
import com.deskmedia.business.vote.service.VoteExcludeService;
import com.deskmedia.business.vote.service.VoteHistoryService;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.enumer.UserSignTypeEnum;
import com.deskmedia.enumer.VoteItemTypeEnum;
import com.deskmedia.enumer.VoteMultiple;
import com.deskmedia.utils.ColorRandom;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.checkerframework.checker.nullness.Opt.orElseGet;

@Service
public class VoteHistoryServiceImpl extends BaseServiceImpl<VoteHistoryMapper, VoteHistory> implements VoteHistoryService {

    private static final Logger logger = LoggerFactory.getLogger(VoteHistoryServiceImpl.class);

    @Autowired
    private VoteHistoryMapper voteHistoryMapper;

    @Autowired
    private NodeMapper nodeMapper;
    @Autowired
    private VoteItemServiceImpl voteItemService;
    @Autowired
    private VoteService voteService;
    @Resource
    private VoteExcludeService voteExcludeService;
    @Resource
    private TopicUserService topicUserService;
    @Resource
    private VoteCommentService voteCommentService;
    @Override
    public List<VoteHistory> findVoteHistoryByVoteIdAndUserId(String voteId, String userId) {
        return voteHistoryMapper.findVoteHistoryByVoteIdAndUserId(voteId, userId);
    }

    @Override
    public Integer findCountVoteHistoryByVoteIdAndItemId(String voteId, String itemId, List<String> askOffAndExcludeUserIds) {
        return voteHistoryMapper.findCountVoteHistoryByVoteIdAndItemId(voteId, itemId, askOffAndExcludeUserIds);
    }

    @Override
    public void confirmVote(String userId, String nodeId, Vote vote, List<String> voteItemIds, List<Integer> itemScores, String commentContent) {

        //最后一次投票有效
        if (vote.getDoneType() == 1) {

            //删除当前用户投票记录
//            voteHistoryMapper.delete(new VoteHistory() {{
//                setVoteUserId(userId);
//                setVoteId(vote.getPkid());
//            }});
            voteHistoryMapper.delete(new LambdaQueryWrapperX<VoteHistory>()
                    .eq(VoteHistory::getVoteUserId, userId)
                    .eq(VoteHistory::getVoteId, vote.getPkid()));
        }
        //首次有效
        else {

            synchronized (this) {
//                VoteHistory voteHistory = new VoteHistory();
//                voteHistory.setVoteId(vote.getPkid());
//                voteHistory.setVoteUserId(userId);
//                Integer userVoteCount = super.queryCount(voteHistory);
                long userVoteCount = super.count(new LambdaQueryWrapperX<VoteHistory>()
                        .eq(VoteHistory::getVoteUserId, userId)
                        .eq(VoteHistory::getVoteId, vote.getPkid()));
                //说明用户已经投过票了，避免重复投票
                if (userVoteCount != 0) {
                    return;
                }
            }
        }

        //添加投票记录
        for (int i = 0, len = voteItemIds.size(); i < len; i++) {

            //投票项ID
            String itemId = voteItemIds.get(i);
            //投票项的得分
            Integer itemScore = null;
            //未投票的项得分为null
            if(i < itemScores.size()){
                itemScore = itemScores.get(i);
            }

            //投票项不能为空
            if (itemId == null) {
                continue;
            }

            //评分投票，投票项必须对应一个得分，为对应的项不计入投票
            if(VoteItemTypeEnum.SCORING.getValue().equals(vote.getItemType()) && itemScore == null){
                continue;
            }

            VoteHistory voteHistory = new VoteHistory();
            voteHistory.setVoteId(vote.getPkid());
            voteHistory.setVoteUserId(userId);
            voteHistory.setNodeId(nodeId);
            voteHistory.setVoteItemId(itemId);
            voteHistory.setScore(itemScore != null ? new BigDecimal(itemScore) : null);
            save(voteHistory);
        }
        LambdaQueryChainWrapper<VoteComment> voteCommentLambdaQueryChainWrapper = voteCommentService.lambdaQuery().eq(VoteComment::getVoteId, vote.getPkid()).eq(VoteComment::getUserId, userId);
        if(StrUtil.isNotBlank(commentContent)){
            VoteComment voteComment = Optional.ofNullable(voteCommentLambdaQueryChainWrapper.one()).orElseGet(VoteComment::new);
            voteComment.setVoteId(vote.getPkid());
            voteComment.setUserId(userId);
            voteComment.setContent(commentContent);
            voteCommentService.saveOrUpdate(voteComment);
        }else{
            voteCommentService.remove(voteCommentLambdaQueryChainWrapper.getWrapper());
        }
    }


    @Override
    public void saveVoteHistoryScoringList(String userId, String nodeId, Vote vote, List<VoteHistory> voteHistoryList) {
        // 最后一次投票有效
        if (vote.getDoneType() == 1) {
            // 删除当前用户投票记录
//            voteHistoryMapper.delete(new VoteHistory() {{
//                setVoteUserId(userId);
//                setVoteId(vote.getPkid());
//            }});
            voteHistoryMapper.delete(new LambdaQueryWrapperX<VoteHistory>()
                    .eq(VoteHistory::getVoteUserId, userId)
                    .eq(VoteHistory::getVoteId, vote.getPkid()));
        }
        // 添加投票记录
        for (VoteHistory voteHistory : voteHistoryList) {
            voteHistory.setVoteUserId(userId);
            voteHistory.setNodeId(nodeId);
            save(voteHistory);
        }
    }

    @Override
    public JSONObject getViewResultsListByVoteId(String voteId) {
        // 返回的数据对象
        JSONObject voteJson = new JSONObject();
        // 项目集合名称对象
        ArrayList<String> listStr = new ArrayList<>();
        // 项目的投票数量与项目名称对应的集合数据
        JSONArray voteHistoryArray = new JSONArray();
        // 根据投票id查询投票信息
        Vote vote = voteService.getById(voteId);
        // 获取不参与当前投票的人员
        List<String> excludeUserIds = voteExcludeService.list(new LambdaQueryWrapperX<VoteExclude>()
                .eq(VoteExclude::getVoteId, voteId)).stream().map(VoteExclude::getUserId).collect(Collectors.toList());
        // 获取当前投票关联的议题下请假人员
        List<String> askOffUserIds = topicUserService.findTopicUserByTopicIdAndSignType(vote.getTopicId(), UserSignTypeEnum.AskOff.getValue()).stream().map(TopicUser::getUserId).collect(Collectors.toList());
        // 合并不参与投票和请假的用户id
        List<String> askOffAndExcludeUserIds = Stream.of(excludeUserIds, askOffUserIds).flatMap(Collection::stream).distinct().collect(Collectors.toList());

        // 判断投票的类型是否是打分模式
        if (vote.getIsMultiple() == VoteMultiple.rate.getValue()) {
            // 查询投票的项目
            List<VoteItem> voteItems = voteItemService.findVoteItemListByVoteId(voteId);
            // 循环每个投票的项目计算出得分
            for (VoteItem voteItem : voteItems) {
                // 根据投票id与投票项目id查询投票的所有记录
                List<VoteHistory> voteHistoryList = voteHistoryMapper.findVoteHistoryListByVoteId(voteId, voteItem.getPkid());
                // 计算过的分数对象
                BigDecimal sum = new BigDecimal("0.00");
                // 判断是否是去掉高低分求平均值的模式并且投票的数据大于1
                if ("1".equals(vote.getExt3()) && voteHistoryList.size() > 1) {
                    // 是则去掉一个最低分
                    voteHistoryList.remove(0);
                    // 是则去掉一个最高分分
                    voteHistoryList.remove(voteHistoryList.size() - 1);
                    // 循环累加投票的得分
                    for (VoteHistory voteHistory : voteHistoryList) {
                        // 分数累加
                        sum = sum.add(voteHistory.getScore());
                    }
                    // 是则得出共有几人投票数据
                    BigDecimal bigDecimal = new BigDecimal(voteHistoryList.size());
                    // 分数的累加除以投票人数，保留两位小数，四舍五入的形式
                    if (voteHistoryList.size() != 0) {
                        sum = sum.divide(bigDecimal, 2, RoundingMode.HALF_UP);
                    }
                    // 判断是否是去掉高低分求平均值的模式并且投票的数据小于等于1
                } else if ("1".equals(vote.getExt3()) && voteHistoryList.size() <= 1) {
                    // 则默认总分数为零，去掉一个最高与最低都没有数据了
                    sum = new BigDecimal("0.00");
                } else {
                    // 循环累加投票的得分
                    for (VoteHistory voteHistory : voteHistoryList) {
                        // 分数累加
                        sum = sum.add(voteHistory.getScore());
                    }
                }
                // 单个项目的投票数量对象
                JSONObject voteHistoryJson = new JSONObject();
                // 投票的分数
                voteHistoryJson.put("value", sum);
                // 投票项目的名称
                voteHistoryJson.put("name", voteItem.getItemName());
                // 随机颜色对象
                JSONObject tempColor = new JSONObject();
                // 放入随机颜色
                tempColor.put("color", "#" + ColorRandom.getRandColorCode());
                // 模式对象
                JSONObject normal = new JSONObject();
                // 颜色对象放入模式中
                normal.put("normal", tempColor);
                // 模式放入单个项目的投票数量对象
                voteHistoryJson.put("itemStyle", normal);
                // 增加项目集合名称
                listStr.add(voteItem.getItemName());
                // 单个项目的投票数量对象放入集合中
                voteHistoryArray.add(voteHistoryJson);
            }
            // 所有项目数据放入返回的对象中
            voteJson.put("voteItems", listStr);
            // 所有投票数据放入返回的对象中
            voteJson.put("voteHistory", voteHistoryArray);

        } else {
            List<VoteItem> listVoteItem = voteItemService.findVoteItemByVoteId(voteId);
            if (vote.getItemType().equals(VoteItemTypeEnum.DEFAULT.getValue())) {
                listStr.add("赞成");
                listStr.add("反对");
                listStr.add("弃权");
            } else {
                listVoteItem.forEach(item -> listStr.add(item.getItemName()));
            }
            voteJson.put("voteItems", listStr);
            voteJson.put("voteHistory", voteHistoryArray);
            List<Map<String, Object>> list = voteItemService.findVoteItemHistoryByVoteId(voteId, askOffAndExcludeUserIds);
            if (listStr.size() > 0) {
                for (Integer i = 0; i < listStr.size(); i++) {
                    JSONObject voteHistoryJson = new JSONObject();
                    Integer sum = 0;
                    for (Integer j = 0; j < list.size(); j++) {
                        if (listStr.get(i).equals(list.get(j).get("ItemName").toString())) {
                            sum += Integer.parseInt(list.get(j).get("count").toString());
                        }
                    }
                    voteHistoryJson.put("value", sum);
                    voteHistoryJson.put("name", listStr.get(i));
                    JSONObject tempColor = new JSONObject();
                    tempColor.put("color", "#" + ColorRandom.getRandColorCode());
                    JSONObject normal = new JSONObject();
                    normal.put("normal", tempColor);
                    voteHistoryJson.put("itemStyle", normal);
                    voteHistoryArray.add(voteHistoryJson);
                }
            }
        }
        return voteJson;
    }

    @Override
    public List<String> findExistVoteIdsByUserIdAndVoteIds(List<String> voteIdList, String userId) {
        if (CollUtil.isEmpty(voteIdList)) {
            return new ArrayList<>();
        }
        return voteHistoryMapper.findExistVoteIdsByUserIdAndVoteIds(voteIdList, userId);
    }


    @Override
    public IPage<VoteHistory> findVoteHistoryListByVoteIdAndAskOffAndExcludeUserIds(String voteId, List<String> askOffAndExcludeUserIds, Integer pageNo, Integer pageSize) {
        IPage<VoteHistory> page = new Page<>(pageNo, pageSize);
        return voteHistoryMapper.findVoteHistoryListByVoteIdAndAskOffAndExcludeUserIds(page, voteId, askOffAndExcludeUserIds);
    }

}
