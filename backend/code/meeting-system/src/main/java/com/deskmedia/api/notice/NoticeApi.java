package com.deskmedia.api.notice;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.enumer.MeetingAuditStatus;
import com.deskmedia.enumer.NoticeType;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.notice.entity.NoticeSendee;
import com.deskmedia.business.notice.service.NoticeSendeeService;
import com.deskmedia.business.notice.service.NoticeService;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.ShowNameMethod;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * Created with IntelliJ IDEA.
 * Description: 通知管理
 *
 * @Author:guoxiongxiong
 * @Date:10:16 2018/9/4
 */
@RestController
@RequestMapping("/notice")
public class NoticeApi extends BaseApi {
    @Autowired
    private NoticeService noticeService;
    @Autowired
    private NoticeSendeeService noticeSendeeService;

    @Log(title = "通知列表", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("page")
    @PreAuthorize("@ss.hasPermission('meeting:notice:list')")
    public ResultBean noticeList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        //管理员只能看见自己发起的通知  @yhb 2019/4/22
        params.put("creator",currSysUser().getPkid());
        // 只查询会议通知类型
        params.put("noticeTypes", new Integer[]{NoticeType.meeting.getValue()});

        return new ResultBean(noticeService.findNoticePage(pageNo, pageSize, params));
    }

    @PostMapping("sendee/page")
    public ResultBean sendeePage(@RequestBody JSONObject params) {

        String noticeId = params.getString("noticeID");
        Integer pageNum = params.getIntValue("pageNum");
        Integer pageSize = params.getIntValue("pageSize");

        JSONObject voteItemData = new JSONObject();

        JSONArray voteItemArray = new JSONArray();

        IPage<NoticeSendee> noticeSendeeIPage = noticeSendeeService.getNoticeSendeeIPageByNoticeId(noticeId, pageNum, pageSize);

        //获取通知接收者信息
        List<NoticeSendee> noticeSendees = noticeSendeeIPage.getRecords();

        if (noticeSendees != null && !noticeSendees.isEmpty()) {

            noticeSendees.forEach(voteItem -> {

                JSONObject voteItemJson = new JSONObject();

                voteItemJson.put("pkid", voteItem.getPkid());
                voteItemJson.put("isRead", voteItem.getIsRead());
                voteItemJson.put("username", voteItem.getUser() == null ? null : voteItem.getUser().getNickname());

                voteItemArray.add(voteItemJson);
            });
        }
        voteItemData.put("array",voteItemArray);
        voteItemData.put("size",noticeSendeeIPage.getSize());
        voteItemData.put("total",noticeSendeeIPage.getTotal());
        return new ResultBean(voteItemData);
    }


    @Log(title = "保存通知信息", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE, methodFullName = "com.deskmedia.business.notice.service.impl.NoticeServiceImpl.saveNoticeLog")
    @PostMapping("/save")
    @PreAuthorize("@ss.hasPermission('meeting:notice:list')")
    public ResultBean saveMeetingTopic(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        String meetingTopicId = params.getString("meetingTopicId");
        Integer sort = params.getInteger("sort");
        String title = params.getString("nTitle");
        String content = params.getString("nContent");
        Integer receiverType = params.getInteger("receiverType");
        List<String> userChecked =  Optional.ofNullable(params.getJSONArray("userValue")).orElseGet(JSONArray::new).toJavaList(String.class);

        noticeService.saveNotice(meetingId,meetingTopicId, sort, title, receiverType, currSysUser(), content, userChecked);
        return new ResultBean();
    }

    @Log(title = "删除通知信息", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/delete")
    @PreAuthorize("@ss.hasPermission('meeting:notice:list')")
    public ResultBean deleteNoticeByID(@RequestBody JSONObject params) {
        String deleteId = params.getString("deleteId");
        String[] deleteIdArray = deleteId.split(",");
        Set<String> deleteIdList = new HashSet<>();
        Collections.addAll(deleteIdList, deleteIdArray);
        noticeService.deleteByIds(deleteIdList);
        return new ResultBean();
    }

    /*@PostMapping("/getTopicUser")
    public ResultBean getTopicUser(@RequestBody JSONObject params) {
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        String topicId = params.getString("topicId");

        // 查询显示名称方式配置
        ShowNameMethod showNameMethodConfig = paramConfigBusinessService.getShowNameMethodConfig(contextTenant.getPkid());
        List<Map<String, Object>> userMapInfoList = topicUserService.findTopicUserMapInfoList(topicId,showNameMethodConfig.equals(ShowNameMethod.showName));

        return new ResultBean(userMapInfoList);
    }*/

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取通知最大sort
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("findNoticeMaxSort")
    public ResultBean findNoticeMaxSort(@RequestBody JSONObject params){

        String meetingId = params.getString("meetingId");

        //会议ID不能为空
        if(meetingId == null){
            return new ResultBean(ConstKit.DEFAULT_SORT);
        }

        return new ResultBean(noticeService.findNoticeMaxSort(meetingId));
    }


    /**
     * 通知统计
     * @author chenjiacheng
     * @since 2020/6/1 13:56
     * @param params
     * @return com.deskmedia.base.ResultBean
     */
    @PostMapping("unread/classify/count")
    public ResultBean unreadClassifyCount(@RequestBody JSONObject params){
        User user = currSysUser();


        //通知提醒类型
        //List<Integer> noticeTypes = Optional.ofNullable(params.getJSONArray("noticeTypes")).orElseGet(JSONArray::new).toJavaList(Integer.class);
        //获取用户每个类型的通知未读数量
        //List<Map<String, Integer>> countMaps = noticeService.findUserNoticeCountByTypes(user.getPkid(), noticeTypes);

        //转为JSON（意义不大，只是为了能直观看到map中有哪些信息）
        /*if(CollectionUtils.isNotEmpty(countMaps)){
            countMaps.forEach((countMap) -> {
                Map<String, Integer> countJson = new HashMap<>();
                countJson.put("type", MapUtils.getInteger(countMap, "type"));
                countJson.put("count", MapUtils.getInteger(countMap, "count"));
                countJsons.add(countJson);
            });
        }*/



        // 返回数据
        Map<String, Object> countJson = new HashMap<>();
        //当前只实时统计待审批的数量，如果需要分类替换为上面部分代码
//        MeetingAuditRecord meetingAuditRecord = new MeetingAuditRecord();
//        meetingAuditRecord.setUserId(user.getPkid());
//        meetingAuditRecord.setStatus(MeetingAuditStatus.wait.getValue());
        //Integer integer = meetingAuditRecordService.queryCountEffective(meetingAuditRecord);
        // 根据审批记录查询对应的会议室信息集合
        //List<RoomMeeting> roomList = meetingAuditRecordService.findMeetingRoomListByAuditRecord(meetingAuditRecord);
        // 所在的会议室编号集合
        //List<String> roomNoList = roomList.stream().map(RoomMeeting::getRoomNo).distinct().collect(Collectors.toList());
        // 根据会议室编号查询会议室id集合数据
        //List<String> roomIds = boardroomService.findPKIDByRoomNos(roomNoList);
        // 放入会议室id集合返回数据中
        //countJson.put("roomIds", roomIds);
        countJson.put("type", MeetingAuditStatus.wait.getValue());
        //countJson.put("count", integer);
        //获取会议预约记录
        return new ResultBean(countJson);
    }

    /**
     * 分类已读通知
     * @author chenjiacheng
     * @since 2020/6/1 13:56
     * @param params
     * @return com.deskmedia.base.ResultBean
     */
    @PostMapping("classify/read")
    public ResultBean classifyRead(@RequestBody JSONObject params){
        User user = currSysUser();
        //通知提醒类型
        List<Integer> noticeTypes = Optional.ofNullable(params.getJSONArray("noticeTypes")).orElseGet(JSONArray::new).toJavaList(Integer.class);
        noticeService.updateNoticeClassifyRead(user.getPkid(), noticeTypes);
        return new ResultBean();
    }

}

