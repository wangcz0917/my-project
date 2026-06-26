package com.deskmedia.business.meeting.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.tasktopic.entity.TaskTopic;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.MeetingTopicDTO;
import com.deskmedia.dto.TopicStatusUpdateControlDTO;
import com.deskmedia.enumer.MeetingTopicStatus;
import com.deskmedia.exception.OtherException;
import io.swagger.models.auth.In;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface MeetingTopicService extends BaseService<MeetingTopic> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取正在进行的议题
     *
     * @param meetingId
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @Author:chenjiacheng
     * @Date:2018/7/17 16:04
     */
    MeetingTopic findProceedTmeetingtopic(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议下所有会议议题
     *
     * @param meetingId
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:chenjiacheng
     * @Date:2018/7/19 16:01
     */
    List<MeetingTopic> findApiMeetingTopicByMeetingId(String meetingId);

    /**
     * 根据会议id查询所有议题集合以序号、id排序
     *
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingTopic>
     * @author yangaodi
     * @date 2022/4/2 17:22:46
     */
    List<MeetingTopic> findMeetingTopicSortByMeetingId(String meetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 切换会议
     *
     * @param meetingId
     * @param topicId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/7/19 14:39
     */
    void switchMeetingTopic(String meetingId, String topicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取会议下全部议题
     *
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @Author:chenjiacheng
     * @Date:2018/7/17 16:04
     */
    List<MeetingTopic> findMeetingTopicByParams(MeetingTopicDTO params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 修改两个议题的排序
     *
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/8/28 19:56
     */
    void meetingTopicSort(String beforeTopicId, String afterTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取会议下全部议题
     *
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @Author:guoxiognxiong
     * @Date:2018/7/17 16:04
     */
    IPage<MeetingTopic> findMeetingTopicPage(MeetingTopicDTO meetingTopicDTO, int pageNo, Integer pageSize);

    /**
     * Created with IntelliJ IDEA.
     * Description: 添加默认议题如果存在议题则不添加
     *
     * @param meetingId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/4 18:51
     */
    void addDefaultTopic(String meetingId, String userId);

    /**
     * 只复制议题
     *
     * @param tempMeetingId
     * @param newMeetingId
     * @return void
     * @author yezhendong
     * @date 2019/8/27
     */
    void copyMeetingTopicOnly(String tempMeetingId, String newMeetingId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 将模板会议下的议题复制到新会议下
     *
     * @param tempMeetingId
     * @param newMeetingId
     * @param checkUser
     * @param checkData
     * @param checkVote
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/5 10:54
     */
    void copyMeetingTopicInfo(String tempMeetingId, String newMeetingId, Boolean checkUser, Boolean checkData, Boolean checkVote);

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存议题
     *
     * @return void
     * @Author:guoxiognxiong
     * @Date:2018/9/5 10:54
     */
    void saveTopic(MeetingTopic topic);

    Integer findMeetingTopicMaxSort(String meetingId);


    /**
     * Description: 拖动后修改sort
     *
     * @param topicIds
     * @param pageNo
     * @param pageSize
     */
    void updateSortList(List<String> topicIds, Integer pageNo, Integer pageSize);

    /**
     * 功能描述: 添加会议议题或者修改会议议题
     * 以及添加议题属性值或者修改议题属性值
     *
     * @auther: huangqiang
     * @date: 2018-12-11
     */
    MeetingTopic mergeTopicAndTpvalue(HttpServletRequest request, MeetingTopicDTO meetingTopicDTO);



    /**
     * 通过会议编号查找所有话题 按照排序号和主键排序
     *
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingTopic>
     * @author yhb
     * @date 2019/3/4
     */
    List<MeetingTopic> getSortedMeetingTopicsByMeetingId(String meetingId);

    /**
     * description 切换议题
     *
     * @param meetingId
     * @param topicId
     * @return
     * @author ldx
     * @date 2019/5/5 13:54
     */
    String switchTopic(String meetingId, String topicId);


    /**
     * 修改议题信息
     *
     * @param meetingId
     * @param topicId
     * @param status
     * @return void
     * @Author chenjiacheng
     * @Date 2019/7/10 14:31
     */
    void updateMeetingTopicStatus(String meetingId, String topicId, TopicStatusUpdateControlDTO controlDTO) throws OtherException;


    /**
     * 添加一个议题
     *
     * @param meetingId
     * @param creator
     * @return void
     * @author yezhendong
     * @date 2019/8/27
     */
    void addNewMeetingTopic(String meetingId, User creator, String tempMeetingId, Boolean checkUser, Boolean checkData, Boolean checkVote);


    /**
     * 获取会议下全部议题
     *
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingTopic>
     * @author chenjiacheng
     * @since 2020/6/9 15:17
     */
    List<MeetingTopic> findAllMeetingTopicByMeetingId(String meetingId);


    /**
     * 根据会议id与参加的议题id集合查询议题数据，用于主持人切换
     *
     * @param meetingId
     * @param topicIds
     * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingTopic>
     * @author yangaodi
     * @date 2022/2/18 9:47:10
     */
    List<MeetingTopic> findTopicListByMeetingIdAndTopicId(String meetingId, List<String> topicIds);

    /**
     * 删除议题获取删除议题下的会议资料id集合
     *
     * @param ids
     * @return java.util.List<java.lang.Long>
     * @author yangaodi
     * @date 2022/3/10 13:53:02
     */
    void deleteByIds(Set<String> ids);

    /**
     * 获取会议下全部议题
     *
     * @param taskTopicId
     * @return com.deskmedia.core.meeting.entity.MeetingTopic
     * @author zhouxiong
     * @since 2022年2月18日09:17:37
     */
    List<MeetingTopic> findMeetingTopicBytaskTopicId(String taskTopicId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 将任务议题批量添加无纸化议题
     *
     * @return
     * @Author:zhouxiong
     * @Date:2022年2月17日16:04:41
     */
    void addTopicListByTaskTopic(List<TaskTopic> taskTopics, JSONObject param);

    /**
     * 功能描述: 添加会议议题或者修改会议议题
     * 以及添加议题属性值或者修改议题属性值
     * 对接接口
     *
     * @auther: zhouxiong
     * @date: 2022年7月6日19:35:00
     */
    MeetingTopic externalMergeTopicAndTpvalue(JSONObject parms, User user);

    /**
     * 创建议题
     *
     * @param params
     * @param currUser
     * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingTopic>
     * @author zhouxiong
     * @since 2022年6月17日15:48:31
     */
    MeetingTopic createExternalMeetingTopic(JSONObject params, User currUser);

    List<MeetingTopic> findMeetingTopicByIds(List<String> topicIds);


    void updateMeetingTopicStatusByIds(List<String> meetingTopicIds, MeetingTopicStatus status);

    void createTopicFlow(String meetingId, String topicId);

    /**
     * 给会议添加默认议题
     *
     * @param meeting
     * @author chenjc
     * @date 2024/1/16 16:04
     */
    MeetingTopic createDefaultMeetingTopic(Meeting meeting);

    /**
     * 校验用户是否有权限操作议题
     *
     * @param topicIds
     * @return
     */
    Boolean validateUserTopicOperationPermission(Set<String> topicIds);

    /**
     * 校验用户是否参加议题
     *
     * @param topicIds
     * @return
     */
    Boolean validateUserAttendTopicPermission(Set<String> topicIds);


    public List<String> delMeetingTopicLog(JSONObject params);

    public List<String> delTopicLog(JSONObject params);

    public List<String> meetingUserSaveLog(JSONObject params);

}
