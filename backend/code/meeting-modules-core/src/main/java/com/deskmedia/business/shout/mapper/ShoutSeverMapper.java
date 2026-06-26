package com.deskmedia.business.shout.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.shout.entity.ShoutSever;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface ShoutSeverMapper extends BaseMapper<ShoutSever> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取用户在该会议下的所有呼叫
     *
     * @param meetingId
     * @param userId
     * @param status 呼叫处理状态
     * @return java.util.List<com.deskmedia.core.shout.entity.ShoutSever>
     * @Author:chenjiacheng
     * @Date:2018/7/18 10:40
     */
    public List<ShoutSever> findApiShoutSeverAll(@Param("meetingId") String meetingId, @Param("userId") String userId, @Param("status") Integer status);

    /**
     * Created with IntelliJ IDEA.
     * Description:
     *
     * @param meetingId
     * @param userId
     * @param defineShoutId
     * @return java.util.List<com.deskmedia.core.shout.entity.ShoutSever>
     * @Author:chenjiacheng
     * @Date:2018/7/18 11:12
     */
    public ShoutSever findApiShoutSeverByMeetingIdAndUserIdAndDefineId(@Param("meetingId") String meetingId, @Param("userId") String userId, @Param("defineShoutId") String defineShoutId);


    /**
     * Created with IntelliJ IDEA.
     * Description:
     *
     * @param meetingId
     * @param userId
     * @param defineShoutId
     * @return java.util.List<com.deskmedia.core.shout.entity.ShoutSever>
     * @Author:chenjiacheng
     * @Date:2018/7/18 11:12
     */
    public List<ShoutSever> findApiShoutSeverAllByMeetingIdAndUserIdAndDefineId(@Param("meetingId") String meetingId, @Param("userId") String userId, @Param("defineShoutId") String defineShoutId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取未处理的呼叫
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/18 14:52
     */
    public List<ShoutSever> getUntreatedShoutList(Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取呼叫服务列表
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/12 18:09
     */
    public IPage<Map<String, Object>> findShoutSeverPage(IPage<Map<String, Object>> page, Map<String, Object> params);

    /**
     * Description: 批量删除会议呼叫服务
     * @Author Lidx -> 2018/12/7 16:25
     */
    void delAll(Map<String,Object> param);

    /**
     * Description: 通过人员id批量删除会议呼叫服务
     *
     * @Author Lidx -> 2018/12/7 16:25
     */
    void delUserIdAll(Map<String, Object> param);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取用户指定的呼叫信息 如果没有指定则获取最新未处理的呼叫
     * @Author:chenjiacheng
     * @Date:2018/12/17 9:39
     * @return
     */
    ShoutSever getUserShoutSever(@Param("meetingId") String meetingId, @Param("userId") String userId, @Param("shoutId") String shoutId, @Param("status") Integer status);

    /**
     * 根据会议meetingId删除呼叫的内容
     * @param meetingId
     * @return void
     * @author YangAoDi
     * @date 2019/6/24 9:52
     */
    void delContentOfCallByPkId(@Param("meetingId") String meetingId);

    /**
     * 删除用户发送的呼叫
     * @Author chenjiacheng
     * @Date 2019/7/8 14:15
     * @param meetingId
     * @param userId
     * @param defineId
     * @return void
     */
    void delShoutSever(@Param("meetingId") String meetingId, @Param("userId") String userId, @Param("defineId") String defineId);

    /**
     * 根据会议meetingId在更改会议状态为结束时，呼叫的内容修改为已处理
     * @param meetingId
     */
    void updateContentOfCallByMeetingId(@Param("meetingId") String meetingId);
}
