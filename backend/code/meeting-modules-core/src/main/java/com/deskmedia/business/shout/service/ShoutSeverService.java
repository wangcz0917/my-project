package com.deskmedia.business.shout.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.shout.entity.ShoutSever;
import com.deskmedia.enumer.ShoutType;

import java.util.List;
import java.util.Map;

public interface ShoutSeverService extends BaseService<ShoutSever> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取用户在该会议下的所有呼叫
     *
     * @param meetingId
     * @param userId
     * @param status 为空表示全部状态
     * @return java.util.List<com.deskmedia.core.shout.entity.ShoutSever>
     * @Author:chenjiacheng
     * @Date:2018/7/18 10:40
     */
    List<ShoutSever> findApiShoutSeverAll(String meetingId, String userId, Integer status);


    /**
     * Created with IntelliJ IDEA.
     * Description:
     *
     * @param meetingId
     * @param userId
     * @param defineId
     * @return com.deskmedia.core.shout.entity.ShoutSever
     * @Author:chenjiacheng
     * @Date:2018/7/18 11:12
     */
    ShoutSever findApiShoutSeverByMeetingIdAndUserIdAndDefineId(String meetingId, String userId, String defineId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除用户呼叫
     *
     * @param meetingId
     * @param userId
     * @param defineId
     * @return int
     * @Author:chenjiacheng
     * @Date:2018/7/20 11:35
     */
    void delShoutSever(String meetingId, String userId, String defineId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取未处理的呼叫
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/18 14:46
     */
    List<ShoutSever> getUntreatedShoutList(String meetingId);

    List<ShoutSever> getUntreatedShoutList(String meetingId, String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取呼叫服务列表
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/12 18:09
     */
    IPage<Map<String, Object>> findShoutSeverPage(int pageNo, int pageSize, Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除多个或单个呼叫
     *
     * @param
     * @return 呼叫人员ID列表
     * @Author:yangjh
     * @Date: 2018/10/13 10:56
     */
    List<String> delShouts(List<String> delShoutIdList);


    /**
     * Created with IntelliJ IDEA.
     * Description: 保存自定义呼叫
     * @Author:chenjiacheng
     * @Date:2018/11/30 10:26
     */
    void sendDiyShoutSever(ShoutSever shoutSever, ShoutType shoutType);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取用户指定的呼叫信息 如果没有指定则获取最新未处理的呼叫
     * @Author:chenjiacheng
     * @Date:2018/12/17 9:39
     * @return
     */
    ShoutSever getUserShoutSever(String meetingId,String userId, String shoutId, Integer status);

    /**
     * 根据会议meetingId删除呼叫的内容
     * @param meetingId
     * @return void
     * @author YangAoDi
     * @date 2019/6/24 9:52
     */
    void delContentOfCallByPkId(String meetingId);

    /**
     * 根据会议meetingId在更改会议状态为结束时，呼叫的内容修改为已处理
     * @param meetingId
     */
    void updateContentOfCallByMeetingId(String meetingId);
}
