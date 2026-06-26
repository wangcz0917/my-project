package com.deskmedia.business.shout.service.xml;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.mapper.MeetingTopicMapper;
import com.deskmedia.business.meeting.mapper.TopicUserMapper;
import com.deskmedia.business.shout.entity.ShoutDefine;
import com.deskmedia.business.shout.entity.ShoutSever;
import com.deskmedia.business.shout.mapper.ShoutSeverMapper;
import com.deskmedia.business.shout.service.ShoutDefineService;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.enumer.ShoutType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ShoutSeverServiceImpl extends BaseServiceImpl<ShoutSeverMapper, ShoutSever> implements ShoutSeverService {


    @Autowired
    private ShoutSeverMapper shoutSeverMapper;
    @Autowired
    private ShoutDefineService shoutDefineService;
    @Autowired
    private TopicUserMapper topicUserMapper;
    @Autowired
    private MeetingTopicMapper meetingTopicMapper;

    @Override
    public List<ShoutSever> findApiShoutSeverAll(String meetingId, String userId, Integer status) {
        return shoutSeverMapper.findApiShoutSeverAll(meetingId, userId, status);
    }

    @Override
    public ShoutSever findApiShoutSeverByMeetingIdAndUserIdAndDefineId(String meetingId, String userId, String defineShoutId) {
        return shoutSeverMapper.findApiShoutSeverByMeetingIdAndUserIdAndDefineId(meetingId, userId, defineShoutId);
    }

    @Override
    public void delShoutSever(String meetingId, String userId, String defineId) {
        //删除用户指定会议下发送所有的该类型请求
        shoutSeverMapper.delShoutSever(meetingId, userId, defineId);
    }

    @Override
    public List<ShoutSever> getUntreatedShoutList(String meetingId) {
        Map<String, Object> params = new HashMap<>();
        params.put("meetingId", meetingId);

        return shoutSeverMapper.getUntreatedShoutList(params);
    }

    @Override
    public List<ShoutSever> getUntreatedShoutList(String meetingId, String userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("meetingId", meetingId);
        params.put("userId", userId);

        return shoutSeverMapper.getUntreatedShoutList(params);
    }

    @Override
    public IPage<Map<String, Object>> findShoutSeverPage(int pageNo, int pageSize, Map<String, Object> params) {
        IPage<Map<String, Object>> page = new Page<>(pageNo, pageSize);
        return shoutSeverMapper.findShoutSeverPage(page, params);
    }

    @Override
    public List<String> delShouts(List<String> delShoutIdList) {

        List<String> userIds = new ArrayList<>();

        String meetingId = null;

        for (String delShoutId : delShoutIdList) {
            ShoutSever shoutSever = super.getById(delShoutId);
            if (shoutSever != null) {
                if (meetingId == null) {
                    meetingId = shoutSever.getMeetingId();
                }
                super.removeById(shoutSever.getPkid());

                userIds.add(shoutSever.getUserId());
            }
        }
        MeetingTopic meetingTopic = meetingTopicMapper.findProceedTmeetingtopic(meetingId);
        return topicUserMapper.getTopicUserIdsByUserIds(meetingId, meetingTopic.getPkid(), userIds);
    }

    @Override
    public void sendDiyShoutSever(ShoutSever shoutSever, ShoutType shoutType) {

        //1.获取手写类型的呼叫服务项
        //2.如果没有手写呼叫服务则添加一条
        //3.如果存在则与本次呼叫绑定
        List<ShoutDefine> shoutDefines = shoutDefineService.findDefineShoutByType(shoutType.getValue());

        ShoutDefine shoutDefine = null;

        if (shoutDefines == null || shoutDefines.isEmpty()) {

            shoutDefine = new ShoutDefine();
            shoutDefine.setName(shoutType.getName() + "呼叫");
            shoutDefine.setType(shoutType.getValue());
            shoutDefine.setContent(shoutType.getName() + "呼叫");
            shoutDefineService.save(shoutDefine);
        } else {
            shoutDefine = shoutDefines.get(0);
        }

        shoutSever.setDefineId(shoutDefine.getPkid());

        //保存呼叫
        super.save(shoutSever);
    }


    @Override
    public ShoutSever getUserShoutSever(String meetingId, String userId, String shoutId, Integer status) {
        return shoutSeverMapper.getUserShoutSever(meetingId, userId, shoutId, status);
    }

    @Override
    public void delContentOfCallByPkId(String meetingId) {
        shoutSeverMapper.delContentOfCallByPkId(meetingId);
    }

    @Override
    public void updateContentOfCallByMeetingId(String meetingId) {
        shoutSeverMapper.updateContentOfCallByMeetingId(meetingId);
    }

}
