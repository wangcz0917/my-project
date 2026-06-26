package com.deskmedia.api;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.aspose.cad.internal.ab.I;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.api.request.*;
import com.deskmedia.api.response.NoticeUserCountResponse;
import com.deskmedia.api.response.NoticeDetailResponse;
import com.deskmedia.api.response.NoticeListResponse;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.business.notice.service.NoticeSendeeService;
import com.deskmedia.business.notice.service.NoticeService;

import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * 通知模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("notice")
public class NoticeApi extends BaseApi {

    @Autowired
    private NoticeService noticeService;
    @Autowired
    private NoticeSendeeService noticeSendeeService;


    /**
     * 获取用户所有通知信息
     * @param request
     * @return com.deskmedia.base.ResultBean<com.deskmedia.vo.NoticeInfo>
     * @Author chenjiacheng
     * @Date 2019/7/8 15:24
     */
    @Log(title = "获取用户所有通知信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list")
    public ResultBean list(@RequestBody NoticeListRequest request) {

        List<NoticeListResponse> responses = new ArrayList<>();

        // 是否是微信请求
        Boolean isWeChat = request.getIsWeChat() != null ? request.getIsWeChat() : Boolean.FALSE;
        //会议id
        String meetingId = request.getMeetingId();
        //议题id
        String topicId = request.getTopicId();
        //用户id
        String userId = request.getUserId();

        Integer pageNo = request.getPageNo();
        Integer pageSize = request.getPageSize();
        List<Integer> noticeTypes = Optional.ofNullable(request.getNoticeTypes()).orElseGet(ArrayList::new);


        if(StrUtil.isBlank(userId)){
            return fail("请输入用户id");
        }


        //通知列表
        List<Notice> noticeList;


        //分页
        if (pageNo != null && pageSize != null) {
            // 只查询会议通知类型
            IPage<Notice> userNoticeByMeetingId = noticeService.findUserNoticeByMeetingId(userId, meetingId, topicId, pageNo, pageSize, isWeChat ? null : ArrayUtil.toArray(noticeTypes, Integer.class));
            noticeList=userNoticeByMeetingId.getRecords();
        }
        //不分页
        else {
            // 只查询会议通知类型
            noticeList = noticeService.findUserNoticeByMeetingId(userId, meetingId, topicId, isWeChat ? null : ArrayUtil.toArray(noticeTypes, Integer.class));
        }

        for (Notice notice : noticeList) {
            responses.add(NoticeListResponse.entityTo(notice));
        }

        return ok(responses);
    }



    /**
     * 通知详情
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/5/6 14:57
     */
    @PostMapping("detail")
    public ResultBean detail(@RequestBody NoticeDetailRequest request) {
        String noticeId = request.getNoticeId();
        if(BaseEntity.invalidPrimaryKey(noticeId)){
            return fail("请输入通知id");
        }

        Notice notice = noticeService.getById(noticeId);
        if(notice == null){
            return fail("未获取到通知信息");
        }

        //转为响应结构
        NoticeDetailResponse response = NoticeDetailResponse.entityTo(notice);
        return ok(response);
    }



    /**
     * 读取通知
     * @Author chenjiacheng
     * @Date 2019/7/8 15:25
     */
    @PostMapping("read")
    public ResultBean read(@RequestBody NoticeReadRequest request) {

        String userId = request.getUserId();
        List<String> noticeIds = request.getNoticeIds();


        if(BaseEntity.invalidPrimaryKey(userId)){
            return fail("请输入用户id");
        }

        if(CollUtil.isEmpty(noticeIds)){
            return fail("请选择要读取的通知");
        }

        //通知已读
        noticeSendeeService.updateReadByNoticeIds(userId, noticeIds);
        return ok();
    }

    /**
     * 读取所有通知
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/5/6 14:57
     */
    @PostMapping("readAll")
    public ResultBean readAll(@RequestBody NoticeReadAllRequest request) {

        String userId = request.getUserId();
        String meetingId = request.getMeetingId();
        if(BaseEntity.invalidPrimaryKey(userId)){
            return fail("请输入用户id");
        }

        noticeSendeeService.updateReadNotice(meetingId, userId);
        return ok();
    }

    /**
     * 用户通知统计
     * @return com.deskmedia.base.ResultBean
     * @author chenjiacheng
     * @since 2020/5/6 14:57
     */
    @PostMapping("userCount")
    public ResultBean userCount(@RequestBody NoticeUserCountRequest request) {

        String userId = request.getUserId();
        String meetingId = request.getMeetingId();
        String topicId = request.getTopicId();
        List<Integer> noticeTypes = Optional.ofNullable(request.getNoticeTypes()).orElseGet(ArrayList::new);
        if(BaseEntity.invalidPrimaryKey(userId)){
            return fail("请输入用户id");
        }


        //统计用户未读通知
        Integer userUnreadCount = noticeSendeeService.findUserUnreadCount(userId, meetingId, topicId, noticeTypes.toArray(new Integer[0]));
        NoticeUserCountResponse response = new NoticeUserCountResponse();
        response.setUnreadCount(userUnreadCount);
        return ok(response);
    }






}
