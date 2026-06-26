package com.deskmedia.api.navigation;


import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.vote.entity.Vote;
import com.deskmedia.business.vote.entity.VoteExclude;
import com.deskmedia.business.vote.entity.VoteItem;
import com.deskmedia.enumer.VoteItemTypeEnum;
import com.deskmedia.business.vote.service.VoteExcludeService;
import com.deskmedia.business.vote.service.VoteItemService;
import com.deskmedia.business.vote.service.VoteService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议向导投票API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation/vote")
public class NavigationVoteApi extends BaseApi {

    @Autowired
    private VoteService voteService;
    @Autowired
    private VoteItemService voteItemService;
    @Resource
    private VoteExcludeService voteExcludeService;

    /**
     * Created with IntelliJ IDEA.
     * Description: 所有会议投票
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/list")
    public ResultBean list(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }

        JSONArray meetingTopicArray = new JSONArray();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("meetingIds", Collections.singletonList(meetingId));
        List<Vote> voteList = voteService.findListByParams(params);

        if (voteList != null) {

            voteList.forEach(vote -> {

                JSONObject meetingTopicJson = new JSONObject();

                meetingTopicJson.put("pkid", vote.getPkid());
                meetingTopicJson.put("title", vote.getTitle());
                meetingTopicJson.put("type", vote.getItemType().equals(VoteItemTypeEnum.DEFAULT.getValue()) ? "默认项" : "自定义");
                meetingTopicJson.put("doneType", vote.getDoneType() == 0 ? "首次生效" : "末次生效");
                meetingTopicArray.add(meetingTopicJson);
            });
        }
        return new ResultBean(meetingTopicArray);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导投票信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping(value = "/info")
    public ResultBean info(@RequestBody JSONObject params) {

        String voteId = params.getString("voteId");

        Vote vote = voteService.getById(voteId);

        if (vote == null) {

            throw new OtherException("未获取到投票信息");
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

        //获取不参加投票的用户
        List<String> excludeUserIds = Optional.ofNullable(voteExcludeService.list(new LambdaQueryWrapperX<VoteExclude>()
                .eq(VoteExclude::getVoteId, vote.getPkid()))).orElseGet(ArrayList::new).stream().map(VoteExclude::getUserId).collect(Collectors.toList());
        voteJson.put("excludeUserIds", excludeUserIds);

        voteJson.put("voteItems", voteItemArray);


        List<VoteItem> voteItems = voteItemService.list(new LambdaQueryWrapperX<VoteItem>()
                .eq(VoteItem::getVoteId, vote.getPkid()));

        if (CollUtil.isNotEmpty(voteItems)) {
            Collections.sort(voteItems);
            voteItems.forEach(voteItem -> {

                JSONObject voteItemJson = new JSONObject();
                voteItemJson.put("pkid", voteItem.getPkid());
                voteItemJson.put("itemName", voteItem.getItemName());
                voteItemJson.put("sort", voteItem.getSort());
                voteItemJson.put("isDefault", voteItem.getIsDefault());
                voteItemJson.put("isDelete", false);

                voteItemArray.add(voteItemJson);
            });
        }

        return new ResultBean(voteJson);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导添加投票
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "会议向导添加投票", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE)
    @PostMapping(value = "/save")
    public ResultBean save(@RequestBody Vote vote) {

        voteService.saveVote(vote, currSysUser());

        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导删除投票
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "会议向导删除投票", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/del")
    public ResultBean del(@RequestBody JSONObject param) {

        List<String> meetingVoteIds = Optional.ofNullable(param.getJSONArray("meetingVoteIds")).orElseGet(JSONArray::new).toJavaList(String.class);

        voteService.deleteByIds(new HashSet<>(meetingVoteIds));

        return new ResultBean();
    }

}
